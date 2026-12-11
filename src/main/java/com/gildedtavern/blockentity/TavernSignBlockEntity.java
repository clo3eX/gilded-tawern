package com.gildedtavern.blockentity;

import com.gildedtavern.GildedTavernConfig;
import com.gildedtavern.block.TavernSignBlock;
import com.gildedtavern.entity.TavernEventManager;
import com.gildedtavern.menu.TavernSignMenu;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModBlocks;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModTags;
import dev.elifian.chaoslib.common.animatable.cache.AnimatableInstanceCache;
import dev.elifian.chaoslib.common.animatable.state.GeoTransientSyncState;
import dev.elifian.chaoslib.common.animatable.sync.GeoBlockTransientSyncHelper;
import dev.elifian.chaoslib.common.api.animatable.GeoBlockEntity;
import dev.elifian.chaoslib.common.api.animation.AnimatableManager;
import dev.elifian.chaoslib.common.api.animation.AnimationController;
import dev.elifian.chaoslib.common.api.animation.RawAnimation;
import dev.elifian.chaoslib.common.util.ChaosLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;

public class TavernSignBlockEntity extends BlockEntity implements MenuProvider, GeoBlockEntity {
    public static final int UPGRADE_AUTO_WASHER = 1;
    public static final int UPGRADE_FAST_STOVE = 2;
    public static final int UPGRADE_COZY_DECOR = 4;
    public static final int UPGRADE_VIP_RECEPTION = 8;

    public static final int COST_AUTO_WASHER = 15;
    public static final int COST_FAST_STOVE = 20;
    public static final int COST_COZY_DECOR = 25;
    public static final int COST_VIP_RECEPTION = 35;

    private static final RawAnimation OPEN_SWAY_ANIM = RawAnimation.begin().thenLoop("animation.tavern_sign.sway");
    private static final RawAnimation CLOSED_ANIM = RawAnimation.begin().thenLoop("animation.tavern_sign.closed");

    public static volatile BiConsumer<ServerLevel, TavernSignBlockEntity> waveTickHook;

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);
    private final GeoTransientSyncState transientSyncState = new GeoTransientSyncState();

    private boolean open = false;
    private float rating = 3.0F;
    private int treasury = 0;
    private int servedCount = 0;
    private int missedCount = 0;
    private int upgrades = 0;
    private int comboStreak = 0;
    private TavernEventType activeEvent = TavernEventType.NONE;
    private int eventTicksRemaining = 0;
    private int nextEventCooldown = 28800;

    private final List<UUID> activePatronUuids = new ArrayList<>();
    private final List<BlockPos> discoveredTables = new ArrayList<>();
    private final List<BlockPos> discoveredThresholds = new ArrayList<>();
    private final List<BlockPos> discoveredMenuBoards = new ArrayList<>();
    private final Map<UUID, int[]> partyTrackers = new HashMap<>();
    private int cozyDecorCount = 0;
    private int discoveryCooldown = 0;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> open ? 1 : 0;
                case 1 -> Math.round(rating * 100.0F);
                case 2 -> treasury;
                case 3 -> servedCount;
                case 4 -> missedCount;
                case 5 -> upgrades;
                case 6 -> comboStreak;
                case 7 -> activeEvent.ordinal();
                case 8 -> eventTicksRemaining;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> open = value != 0;
                case 1 -> rating = Mth.clamp(value / 100.0F, 1.0F, 5.0F);
                case 2 -> treasury = Math.max(0, value);
                case 3 -> servedCount = Math.max(0, value);
                case 4 -> missedCount = Math.max(0, value);
                case 5 -> upgrades = value & 15;
                case 6 -> comboStreak = Math.max(0, value);
                case 7 -> activeEvent = TavernEventType.byId(value);
                case 8 -> eventTicksRemaining = Math.max(0, value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return TavernSignMenu.DATA_COUNT;
        }
    };

    public TavernSignBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TAVERN_SIGN.get(), pos, state);
        if (state.hasProperty(TavernSignBlock.OPEN)) {
            this.open = state.getValue(TavernSignBlock.OPEN);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, 0, state ->
                state.setAndContinue(open ? OPEN_SWAY_ANIM : CLOSED_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public boolean hasLivePose() {
        return open;
    }

    @Override
    public Object getPoseKey() {
        return open;
    }

    @Override
    public GeoTransientSyncState getTransientState() {
        return transientSyncState;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TavernSignBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        if (state.hasProperty(TavernSignBlock.OPEN) && state.getValue(TavernSignBlock.OPEN) != be.open) {
            sl.setBlock(pos, state.setValue(TavernSignBlock.OPEN, be.open), Block.UPDATE_ALL);
        }
        if (be.discoveryCooldown <= 0) {
            be.refreshDiscovery(sl);
            be.discoveryCooldown = 40;
        } else {
            be.discoveryCooldown--;
        }
        TavernEventManager.tick(sl, be);
        BiConsumer<ServerLevel, TavernSignBlockEntity> hook = waveTickHook;
        if (hook != null) {
            hook.accept(sl, be);
        }
    }

    public void refreshDiscovery(Level level) {
        discoveredTables.clear();
        discoveredThresholds.clear();
        discoveredMenuBoards.clear();
        cozyDecorCount = 0;
        int radius = GildedTavernConfig.tavernRadius();
        int minChunkX = SectionPos.blockToSectionCoord(worldPosition.getX() - radius);
        int maxChunkX = SectionPos.blockToSectionCoord(worldPosition.getX() + radius);
        int minChunkZ = SectionPos.blockToSectionCoord(worldPosition.getZ() - radius);
        int maxChunkZ = SectionPos.blockToSectionCoord(worldPosition.getZ() + radius);

        int minY = Math.max(level.getMinBuildHeight(), worldPosition.getY() - radius);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, worldPosition.getY() + radius);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!isWithinRadius(be.getBlockPos(), radius)) {
                        continue;
                    }
                    if (be instanceof DiningTableBlockEntity) {
                        discoveredTables.add(be.getBlockPos().immutable());
                    } else if (be instanceof MenuBoardBlockEntity) {
                        discoveredMenuBoards.add(be.getBlockPos().immutable());
                    }
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int secIdx = 0; secIdx < sections.length; secIdx++) {
                    LevelChunkSection section = sections[secIdx];
                    if (section.hasOnlyAir()) {
                        continue;
                    }
                    boolean hasDecor = section.maybeHas(s -> s.is(ModTags.Blocks.COZY_DECOR));
                    boolean hasThreshold = section.maybeHas(s -> s.is(ModBlocks.TAVERN_THRESHOLD.get()));
                    if (!hasDecor && !hasThreshold) {
                        continue;
                    }
                    int sectionMinY = level.getMinBuildHeight() + (secIdx << 4);
                    int sectionMaxY = sectionMinY + 15;
                    if (sectionMaxY < minY || sectionMinY > maxY) {
                        continue;
                    }
                    int startY = Math.max(minY, sectionMinY);
                    int endY = Math.min(maxY, sectionMaxY);
                    int baseX = SectionPos.sectionToBlockCoord(cx);
                    int baseZ = SectionPos.sectionToBlockCoord(cz);
                    for (int y = startY; y <= endY; y++) {
                        for (int lx = 0; lx < 16; lx++) {
                            int wx = baseX + lx;
                            if (Math.abs(wx - worldPosition.getX()) > radius) {
                                continue;
                            }
                            for (int lz = 0; lz < 16; lz++) {
                                int wz = baseZ + lz;
                                if (Math.abs(wz - worldPosition.getZ()) > radius) {
                                    continue;
                                }
                                BlockState bs = section.getBlockState(lx, y & 15, lz);
                                if (bs.is(ModTags.Blocks.COZY_DECOR)) {
                                    cozyDecorCount++;
                                }
                                if (bs.is(ModBlocks.TAVERN_THRESHOLD.get())) {
                                    discoveredThresholds.add(new BlockPos(wx, y, wz));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isWithinRadius(BlockPos pos, int radius) {
        return Math.abs(pos.getX() - worldPosition.getX()) <= radius
                && Math.abs(pos.getY() - worldPosition.getY()) <= radius
                && Math.abs(pos.getZ() - worldPosition.getZ()) <= radius;
    }

    public static Optional<TavernSignBlockEntity> findNearestOpenSign(Level level, BlockPos origin, int radius) {
        TavernSignBlockEntity nearest = null;
        double bestDist = Double.MAX_VALUE;
        int minChunkX = SectionPos.blockToSectionCoord(origin.getX() - radius);
        int maxChunkX = SectionPos.blockToSectionCoord(origin.getX() + radius);
        int minChunkZ = SectionPos.blockToSectionCoord(origin.getZ() - radius);
        int maxChunkZ = SectionPos.blockToSectionCoord(origin.getZ() + radius);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof TavernSignBlockEntity sign && sign.isOpen()) {
                        BlockPos pos = sign.getBlockPos();
                        if (Math.abs(pos.getX() - origin.getX()) <= radius
                                && Math.abs(pos.getY() - origin.getY()) <= radius
                                && Math.abs(pos.getZ() - origin.getZ()) <= radius) {
                            double dist = pos.distSqr(origin);
                            if (dist < bestDist) {
                                bestDist = dist;
                                nearest = sign;
                            }
                        }
                    }
                }
            }
        }
        return Optional.ofNullable(nearest);
    }

    public static boolean hasUpgradeNearby(Level level, BlockPos pos, int upgradeBit) {
        int radius = GildedTavernConfig.tavernRadius();
        int minChunkX = SectionPos.blockToSectionCoord(pos.getX() - radius);
        int maxChunkX = SectionPos.blockToSectionCoord(pos.getX() + radius);
        int minChunkZ = SectionPos.blockToSectionCoord(pos.getZ() - radius);
        int maxChunkZ = SectionPos.blockToSectionCoord(pos.getZ() + radius);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof TavernSignBlockEntity sign && sign.hasUpgrade(upgradeBit)) {
                        BlockPos signPos = sign.getBlockPos();
                        if (Math.abs(signPos.getX() - pos.getX()) <= radius
                                && Math.abs(signPos.getY() - pos.getY()) <= radius
                                && Math.abs(signPos.getZ() - pos.getZ()) <= radius) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public List<BlockPos> findAvailableTables(Level level) {
        if (discoveredTables.isEmpty()) {
            refreshDiscovery(level);
        }
        List<BlockPos> available = new ArrayList<>();
        for (BlockPos tablePos : discoveredTables) {
            if (level.isLoaded(tablePos)
                    && level.getBlockEntity(tablePos) instanceof DiningTableBlockEntity table
                    && table.isAvailableForPatron()) {
                available.add(tablePos);
            }
        }
        return available;
    }

    public List<List<BlockPos>> findAdjacentTableClusters(Level level, int minSize, int maxSize) {
        List<BlockPos> available = findAvailableTables(level);
        Set<BlockPos> availableSet = new HashSet<>(available);
        Set<BlockPos> visited = new HashSet<>();
        List<List<BlockPos>> clusters = new ArrayList<>();

        for (BlockPos start : available) {
            if (!visited.add(start)) {
                continue;
            }
            List<BlockPos> cluster = new ArrayList<>();
            Queue<BlockPos> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty() && cluster.size() < maxSize) {
                BlockPos current = queue.poll();
                cluster.add(current);
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    BlockPos neighbor = current.relative(dir);
                    if (availableSet.contains(neighbor) && visited.add(neighbor)) {
                        queue.add(neighbor);
                    }
                }
            }
            if (cluster.size() >= minSize) {
                clusters.add(cluster);
            }
        }
        return clusters;
    }

    public Optional<DiningTableBlockEntity> findAvailableTable(Level level, BlockPos fromPos) {
        return findAvailableTables(level).stream()
                .min(Comparator.comparingDouble(p -> p.distSqr(fromPos)))
                .map(level::getBlockEntity)
                .filter(DiningTableBlockEntity.class::isInstance)
                .map(DiningTableBlockEntity.class::cast);
    }

    public int countAvailableTables(Level level) {
        return findAvailableTables(level).size();
    }

    public boolean hasThresholds() {
        return !discoveredThresholds.isEmpty();
    }

    public List<BlockPos> getDiscoveredThresholds() {
        return discoveredThresholds;
    }

    @Nullable
    public BlockPos pickNearestThreshold(BlockPos fromPos) {
        return discoveredThresholds.stream()
                .min(Comparator.comparingDouble(p -> p.distSqr(fromPos)))
                .orElse(null);
    }

    public List<ItemStack> getFeaturedDishes(Level level) {
        if (discoveredMenuBoards.isEmpty()) {
            return List.of();
        }
        List<ItemStack> featured = new ArrayList<>();
        for (BlockPos pos : discoveredMenuBoards) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof MenuBoardBlockEntity board) {
                ItemStack dish = board.getFeaturedDish();
                if (!dish.isEmpty()) {
                    featured.add(dish);
                }
            }
        }
        return featured;
    }

    public boolean isFeaturedDish(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (ItemStack featured : getFeaturedDishes(level)) {
            if (ItemStack.isSameItem(featured, stack)) {
                return true;
            }
        }
        return false;
    }

    public void registerParty(UUID partyId, int memberCount) {
        partyTrackers.put(partyId, new int[]{memberCount, 0, 0});
    }

    public void recordPartyMemberServed(UUID partyId, int baseCoins) {
        int[] tracker = partyTrackers.get(partyId);
        if (tracker == null) {
            return;
        }
        tracker[1]++;
        tracker[2] += baseCoins;
        if (tracker[1] >= tracker[0]) {
            partyTrackers.remove(partyId);
            int partyBonus = Math.max(2, Math.round(tracker[2] * 0.5F));
            treasury += partyBonus;
            rating = Mth.clamp(rating + 0.20F, 1.0F, 5.0F);
            sync();
        }
    }

    public void discardParty(UUID partyId) {
        partyTrackers.remove(partyId);
    }

    public float getComboTipMultiplier() {
        return Math.min(2.0F, 1.0F + comboStreak * 0.1F);
    }

    public void recordServed(int baseCoinValue, int tipCoins) {
        servedCount++;
        comboStreak += hasUpgrade(UPGRADE_VIP_RECEPTION) ? 2 : 1;
        treasury = Math.max(0, treasury + Math.max(0, baseCoinValue));
        float bonus = hasUpgrade(UPGRADE_COZY_DECOR) ? 0.03F : 0.0F;
        rating = Mth.clamp(rating + 0.10F + bonus, 1.0F, 5.0F);
        sync();
    }

    public void recordDirectServed(int baseCoinValue, int tipCoins) {
        recordServed(baseCoinValue + Math.max(0, tipCoins), 0);
    }

    public void recordMissed() {
        missedCount++;
        comboStreak = 0;
        rating = Mth.clamp(rating - 0.25F, 1.0F, 5.0F);
        sync();
    }

    public void applyRatingDelta(float delta) {
        rating = Mth.clamp(rating + delta, 1.0F, 5.0F);
        sync();
    }

    public void addTreasuryCoins(int coins) {
        if (coins > 0) {
            treasury = Math.max(0, treasury + coins);
            sync();
        }
    }

    public static int getUpgradeCost(int upgradeBit) {
        return switch (upgradeBit) {
            case UPGRADE_AUTO_WASHER -> COST_AUTO_WASHER;
            case UPGRADE_FAST_STOVE -> COST_FAST_STOVE;
            case UPGRADE_COZY_DECOR -> COST_COZY_DECOR;
            case UPGRADE_VIP_RECEPTION -> COST_VIP_RECEPTION;
            default -> -1;
        };
    }

    public boolean purchaseUpgrade(int upgradeBit) {
        int cost = getUpgradeCost(upgradeBit);
        if (cost < 0 || hasUpgrade(upgradeBit) || treasury < cost) {
            return false;
        }
        treasury -= cost;
        upgrades |= upgradeBit;
        sync();
        return true;
    }

    public void withdrawCoins(Player player, int requestedAmount) {
        if (treasury <= 0) {
            return;
        }
        int amount = requestedAmount <= 0 ? treasury : Math.min(requestedAmount, treasury);
        treasury -= amount;
        int remaining = amount;
        while (remaining > 0) {
            int stackSize = Math.min(64, remaining);
            ItemStack coins = new ItemStack(ModItems.TAVERN_COIN.get(), stackSize);
            if (!player.getInventory().add(coins)) {
                player.drop(coins, false);
            }
            remaining -= stackSize;
        }
        sync();
    }

    public void dropContents(Level level, BlockPos pos) {
        int remaining = treasury;
        while (remaining > 0) {
            int stackSize = Math.min(64, remaining);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ModItems.TAVERN_COIN.get(), stackSize));
            remaining -= stackSize;
        }
        treasury = 0;
    }

    public void startEvent(TavernEventType type, int durationTicks) {
        this.activeEvent = type;
        this.eventTicksRemaining = Math.max(0, durationTicks);
        sync();
    }

    public void clearActiveEvent() {
        this.activeEvent = TavernEventType.NONE;
        this.eventTicksRemaining = 0;
        sync();
    }

    public TavernEventType getActiveEvent() {
        return activeEvent;
    }

    public int getEventTicksRemaining() {
        return eventTicksRemaining;
    }

    public void setEventTicksRemaining(int ticks) {
        this.eventTicksRemaining = Math.max(0, ticks);
        setChanged();
    }

    public int getNextEventCooldown() {
        return nextEventCooldown;
    }

    public void setNextEventCooldown(int cooldown) {
        this.nextEventCooldown = Math.max(0, cooldown);
    }

    public void resetNextEventCooldown(RandomSource random) {
        this.nextEventCooldown = 24000 + random.nextInt(24001);
    }

    public boolean isRushHourActive() {
        return activeEvent == TavernEventType.RUSH_HOUR && eventTicksRemaining > 0;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
        if (level != null) {
            BlockState state = getBlockState();
            if (state.hasProperty(TavernSignBlock.OPEN) && state.getValue(TavernSignBlock.OPEN) != open) {
                level.setBlock(worldPosition, state.setValue(TavernSignBlock.OPEN, open), Block.UPDATE_ALL);
            }
        }
        GeoBlockTransientSyncHelper.request(transientSyncState);
        sync();
    }

    public void toggleOpen() {
        setOpen(!open);
    }

    public float getRating() {
        return rating;
    }

    public int getTreasury() {
        return treasury;
    }

    public int getServedCount() {
        return servedCount;
    }

    public int getMissedCount() {
        return missedCount;
    }

    public int getUpgrades() {
        return upgrades;
    }

    public int getComboStreak() {
        return comboStreak;
    }

    public boolean hasUpgrade(int upgradeBit) {
        return (upgrades & upgradeBit) != 0;
    }

    public int getCozyDecorCount() {
        return cozyDecorCount;
    }

    public boolean hasCozyDecor() {
        return cozyDecorCount > 0 || hasUpgrade(UPGRADE_COZY_DECOR);
    }

    public List<UUID> getActivePatronUuids() {
        return activePatronUuids;
    }

    public List<BlockPos> getDiscoveredTables() {
        return discoveredTables;
    }

    public ContainerData getData() {
        return data;
    }

    public void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Open", open);
        tag.putFloat("Rating", rating);
        tag.putInt("Treasury", treasury);
        tag.putInt("ServedCount", servedCount);
        tag.putInt("MissedCount", missedCount);
        tag.putInt("Upgrades", upgrades);
        tag.putInt("ComboStreak", comboStreak);
        tag.putInt("ActiveEvent", activeEvent.ordinal());
        tag.putInt("EventTicksRemaining", eventTicksRemaining);
        tag.putInt("NextEventCooldown", nextEventCooldown);
        ListTag patronList = new ListTag();
        for (UUID uuid : activePatronUuids) {
            patronList.add(NbtUtils.createUUID(uuid));
        }
        tag.put("ActivePatrons", patronList);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        open = tag.getBoolean("Open");
        rating = tag.contains("Rating") ? Mth.clamp(tag.getFloat("Rating"), 1.0F, 5.0F) : 3.0F;
        treasury = Math.max(0, tag.getInt("Treasury"));
        servedCount = Math.max(0, tag.getInt("ServedCount"));
        missedCount = Math.max(0, tag.getInt("MissedCount"));
        upgrades = tag.getInt("Upgrades") & 15;
        comboStreak = Math.max(0, tag.getInt("ComboStreak"));
        activeEvent = TavernEventType.byId(tag.getInt("ActiveEvent"));
        eventTicksRemaining = Math.max(0, tag.getInt("EventTicksRemaining"));
        nextEventCooldown = tag.contains("NextEventCooldown") ? Math.max(0, tag.getInt("NextEventCooldown")) : 28800;
        activePatronUuids.clear();
        if (tag.contains("ActivePatrons", Tag.TAG_LIST)) {
            ListTag patronList = tag.getList("ActivePatrons", Tag.TAG_INT_ARRAY);
            for (Tag entry : patronList) {
                if (entry instanceof IntArrayTag) {
                    activePatronUuids.add(NbtUtils.loadUUID(entry));
                }
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.gilded_tavern.tavern_sign");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new TavernSignMenu(containerId, playerInventory, this, data);
    }
}
