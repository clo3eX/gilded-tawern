package com.gildedtavern.entity;

import com.gildedtavern.GildedTavernConfig;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.TavernOrderTarget;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.ai.ConsumeMealGoal;
import com.gildedtavern.entity.ai.FindFreeTableGoal;
import com.gildedtavern.entity.ai.LeaveTavernGoal;
import com.gildedtavern.entity.ai.WaitForOrderGoal;
import com.gildedtavern.item.ServingTrayItem;
import com.gildedtavern.item.TrayContents;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModTags;
import dev.elifian.chaoslib.common.animatable.cache.AnimatableInstanceCache;
import dev.elifian.chaoslib.common.animatable.sync.GeoTransientAnimationUtil;
import dev.elifian.chaoslib.common.api.animatable.GeoLivingEntity;
import dev.elifian.chaoslib.common.api.animation.AnimatableManager;
import dev.elifian.chaoslib.common.api.animation.AnimationCondition;
import dev.elifian.chaoslib.common.api.animation.AnimationController;
import dev.elifian.chaoslib.common.api.animation.AnimationGraph;
import dev.elifian.chaoslib.common.api.animation.AnimationGraphState;
import dev.elifian.chaoslib.common.api.animation.AnimationPlaybackController;
import dev.elifian.chaoslib.common.api.animation.PlayState;
import dev.elifian.chaoslib.common.api.animation.RawAnimation;
import dev.elifian.chaoslib.common.network.GeoAnimationSync;
import dev.elifian.chaoslib.common.util.ChaosLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TavernPatronEntity extends PathfinderMob implements TavernOrderTarget, GeoLivingEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.tavern_patron.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.tavern_patron.walk");
    private static final RawAnimation SIT_WAIT_ANIM = RawAnimation.begin().thenLoop("animation.tavern_patron.sit_wait");
    private static final RawAnimation EAT_ANIM = RawAnimation.begin().thenLoop("animation.tavern_patron.eat");
    private static final RawAnimation CHEER_ANIM = RawAnimation.begin().thenLoop("animation.tavern_patron.cheer");
    private static final RawAnimation ANGRY_ANIM = RawAnimation.begin().thenLoop("animation.tavern_patron.angry");

    private enum MoveState implements AnimationGraphState<TavernPatronEntity> {
        IDLE(IDLE_ANIM),
        WALK(WALK_ANIM);

        private final RawAnimation anim;

        MoveState(RawAnimation anim) {
            this.anim = anim;
        }

        @Override
        public RawAnimation animation(TavernPatronEntity animatable) {
            return anim;
        }
    }

    private static final AnimationGraph<TavernPatronEntity, MoveState> MOVE_GRAPH =
            AnimationGraph.<TavernPatronEntity, MoveState>builder(MoveState.IDLE)
                    .state(MoveState.WALK)
                    .transition(MoveState.IDLE, MoveState.WALK, AnimationCondition.MOVING, 3)
                    .transition(MoveState.WALK, MoveState.IDLE, AnimationCondition.IDLE, 4)
                    .build();

    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> DATA_ORDER_0 =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> DATA_ORDER_1 =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> DATA_ORDER_2 =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> DATA_ORDER_COUNT =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FILLED_MASK =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PATIENCE =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MAX_PATIENCE =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TRANSIENT_TICKS =
            SynchedEntityData.defineId(TavernPatronEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);
    private final float[] transientAnimBits = new float[2];

    @Nullable
    private BlockPos homeSignPos;
    @Nullable
    private BlockPos targetTablePos;
    @Nullable
    private BlockPos seatPos;
    @Nullable
    private BlockPos spawnPos;
    @Nullable
    private BlockPos entryWaypointPos;
    private boolean passedWaypoint;
    @Nullable
    private UUID partyId;
    private int partySize;
    private int eatTicks;
    private int leaveTicks;
    private boolean variantAssigned;

    public TavernPatronEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_VARIANT, PatronVariant.ADVENTURER.ordinal());
        entityData.define(DATA_STATE, PatronState.SEEKING_TABLE.ordinal());
        entityData.define(DATA_ORDER_0, ItemStack.EMPTY);
        entityData.define(DATA_ORDER_1, ItemStack.EMPTY);
        entityData.define(DATA_ORDER_2, ItemStack.EMPTY);
        entityData.define(DATA_ORDER_COUNT, 0);
        entityData.define(DATA_FILLED_MASK, 0);
        entityData.define(DATA_PATIENCE, 2400);
        entityData.define(DATA_MAX_PATIENCE, 2400);
        entityData.define(DATA_TRANSIENT_TICKS, 0);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, MOVE_GRAPH));
        controllers.add(new AnimationController<>(this, 0, state -> {
            PatronState pState = getPatronState();
            if (pState == PatronState.EATING) {
                return state.setAndContinue(EAT_ANIM);
            }
            if (pState == PatronState.WAITING_FOR_ORDER) {
                return state.setAndContinue(SIT_WAIT_ANIM);
            }
            if (pState == PatronState.LEAVING_HAPPY) {
                return state.setAndContinue(CHEER_ANIM);
            }
            if (pState == PatronState.LEAVING_ANGRY) {
                return state.setAndContinue(ANGRY_ANIM);
            }
            return PlayState.STOP;
        }).priority(10));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ConsumeMealGoal(this));
        this.goalSelector.addGoal(2, new LeaveTavernGoal(this));
        this.goalSelector.addGoal(3, new WaitForOrderGoal(this));
        this.goalSelector.addGoal(4, new FindFreeTableGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, dataTag);
        if (!variantAssigned) {
            PatronVariant[] variants = {
                    PatronVariant.ADVENTURER,
                    PatronVariant.MINER,
                    PatronVariant.MAGE,
                    PatronVariant.FARMER,
                    PatronVariant.VIP_KNIGHT
            };
            setVariant(variants[level.getRandom().nextInt(variants.length)]);
        }
        if (spawnPos == null) {
            spawnPos = blockPosition();
        }
        return data;
    }

    public void generateOrder(RandomSource random, float tavernRating, boolean cozyDecor) {
        generateOrder(random, tavernRating, cozyDecor, false, List.of());
    }

    public void generateOrder(RandomSource random, float tavernRating, boolean cozyDecor, boolean rushHour, List<ItemStack> featuredDishes) {
        PatronVariant variant = getVariant();
        int count = rushHour
                ? Mth.nextInt(random, 1, 2)
                : Mth.nextInt(random, variant.minOrder(), variant.maxOrder());
        if (!rushHour && tavernRating >= 4.0F && count < variant.maxOrder() && random.nextFloat() < 0.4F) {
            count = variant.maxOrder();
        }
        count = Mth.clamp(count, 1, 3);

        for (int i = 0; i < 3; i++) {
            ItemStack item = i < count ? new ItemStack(pickOrderItem(random, tavernRating, variant, featuredDishes)) : ItemStack.EMPTY;
            setOrderItem(i, item);
        }
        entityData.set(DATA_ORDER_COUNT, count);
        entityData.set(DATA_FILLED_MASK, 0);

        int configBase = GildedTavernConfig.basePatronPatienceTicks();
        int scaledBase = Math.round(variant.basePatience() * (configBase / 2400.0F));
        int maxPatience = Math.max(200, scaledBase + (cozyDecor ? 600 : 0));
        entityData.set(DATA_MAX_PATIENCE, maxPatience);
        entityData.set(DATA_PATIENCE, maxPatience);
    }

    private static Item pickOrderItem(RandomSource random, float tavernRating, PatronVariant variant, List<ItemStack> featuredDishes) {
        boolean vip = variant == PatronVariant.VIP_KNIGHT || variant == PatronVariant.MYSTERY_CRITIC;
        int tier1 = Math.max(1, (12 - Math.round(tavernRating * 1.5F)) / (vip ? 2 : 1));
        int tier2 = (tavernRating >= 2.0F ? 5 + Math.round(tavernRating * 2.0F) : 1) * (vip ? 3 : 1);
        int tier3 = (tavernRating >= 3.0F || (vip && tavernRating >= 2.5F))
                ? (4 + Math.round(tavernRating * 2.5F)) * (vip ? 4 : 1) : 0;
        int tier4 = (tavernRating >= 3.8F || (vip && tavernRating >= 3.2F))
                ? (3 + Math.round(tavernRating * 2.0F)) * (vip ? 4 : 1) : 0;

        Item[] items = {
                ModItems.ROASTED_POTATOES.get(),
                ModItems.GLAZED_CHICKEN_SKEWER.get(),
                ModItems.GOLDEN_MUSHROOM_SOUP.get(),
                ModItems.SEARED_SALMON_FILLET.get(),
                ModItems.BERRY_MORS.get(),
                ModItems.AMBER_ALE.get(),
                ModItems.HERBED_STEAK.get(),
                ModItems.CRISPY_BACON_PLATTER.get(),
                ModItems.TAVERN_SHEPHERDS_PIE.get(),
                ModItems.GOLDEN_MEAD.get(),
                ModItems.BERRY_HONEY_CIDER.get(),
                ModItems.MINERS_ROAST.get(),
                ModItems.DWARVEN_STOUT.get(),
                ModItems.SPICY_NETHER_STEW.get(),
                ModItems.ENDER_PUDDING.get(),
                ModItems.CRIMSON_MULLED_WINE.get(),
                ModItems.ROYAL_GILDED_FEAST.get(),
                ModItems.BLAZE_SEARED_STEAK.get(),
                ModItems.GOLDEN_APPLE_PIE.get(),
                ModItems.DRAGON_BREATH_ALE.get()
        };
        int[] baseWeights = {
                tier1, tier1, tier1, tier1, tier1, tier1,
                tier2, tier2, tier2, tier2, tier2,
                tier3, tier3, tier3, tier3, tier3,
                tier4, tier4, tier4, tier4
        };

        int[] weights = new int[items.length];
        int total = 0;
        for (int i = 0; i < items.length; i++) {
            int w = baseWeights[i];
            if (w > 0) {
                for (ItemStack featured : featuredDishes) {
                    if (!featured.isEmpty() && featured.is(items[i])) {
                        w = Math.round(w * 2.5F);
                        break;
                    }
                }
            }
            weights[i] = w;
            total += w;
        }
        if (total <= 0) {
            return items[0];
        }
        int roll = random.nextInt(total);
        int acc = 0;
        for (int i = 0; i < items.length; i++) {
            acc += weights[i];
            if (roll < acc) {
                return items[i];
            }
        }
        return items[0];
    }

    @Override
    public boolean isWaitingForOrder() {
        return getPatronState() == PatronState.WAITING_FOR_ORDER;
    }

    @Override
    public boolean isPatronActiveState() {
        PatronState state = getPatronState();
        return state == PatronState.SEEKING_TABLE
                || state == PatronState.WAITING_FOR_ORDER
                || state == PatronState.EATING;
    }

    public boolean canAcceptItem(ItemStack stack) {
        if (stack.isEmpty() || !isWaitingForOrder()) {
            return false;
        }
        int count = getOrderCount();
        int mask = getFilledMask();
        for (int i = 0; i < count; i++) {
            if ((mask & (1 << i)) == 0 && ItemStack.isSameItem(getOrderItem(i), stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean tryDeliverItem(ItemStack stack) {
        if (stack.isEmpty() || !isWaitingForOrder()) {
            return false;
        }
        int count = getOrderCount();
        if (count <= 0) {
            return false;
        }
        int mask = getFilledMask();
        for (int i = 0; i < count; i++) {
            if ((mask & (1 << i)) == 0 && ItemStack.isSameItem(getOrderItem(i), stack)) {
                int nextMask = mask | (1 << i);
                setFilledMask(nextMask);
                setPatience(Math.min(getMaxPatience(), getPatience() + 300));
                if (nextMask == (1 << count) - 1) {
                    eatTicks = 100;
                    setPatronState(PatronState.EATING);
                    if (!level().isClientSide) {
                        GeoAnimationSync.trigger(this, CHEER_ANIM, AnimationPlaybackController.BlendMode.OVERRIDE);
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!isWaitingForOrder()) {
            return super.mobInteract(player, hand);
        }

        if (held.getItem() instanceof ServingTrayItem) {
            TrayContents contents = ServingTrayItem.getContents(held);
            if (contents.isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!level().isClientSide) {
                List<ItemStack> remaining = new ArrayList<>();
                boolean deliveredAny = false;
                for (ItemStack trayItem : contents.items()) {
                    if (tryDeliverItem(trayItem)) {
                        deliveredAny = true;
                    } else {
                        remaining.add(trayItem);
                    }
                }
                if (deliveredAny) {
                    ServingTrayItem.setContents(held, new TrayContents(remaining));
                    level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.2F);
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }
            return InteractionResult.SUCCESS;
        }

        if (held.is(ModTags.Items.TAVERN_DISHES)) {
            if (!level().isClientSide) {
                if (tryDeliverItem(held)) {
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.2F);
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }
            return canAcceptItem(held) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean isPersistenceRequired() {
        return false;
    }

    @Nullable
    public TavernSignBlockEntity resolveHomeSign(ServerLevel level) {
        if (homeSignPos != null && level.isLoaded(homeSignPos)
                && level.getBlockEntity(homeSignPos) instanceof TavernSignBlockEntity sign) {
            return sign;
        }
        return null;
    }

    @Nullable
    public DiningTableBlockEntity resolveTargetTable(ServerLevel level) {
        if (targetTablePos != null && level.isLoaded(targetTablePos)
                && level.getBlockEntity(targetTablePos) instanceof DiningTableBlockEntity table) {
            return table;
        }
        return null;
    }

    public void releaseTargetTable(ServerLevel level) {
        DiningTableBlockEntity table = resolveTargetTable(level);
        if (table != null && getUUID().equals(table.getSeatedPatronUuid())) {
            table.setSeatedPatronUuid(null);
        }
        targetTablePos = null;
        seatPos = null;
    }

    public PatronVariant getVariant() {
        return PatronVariant.byId(entityData.get(DATA_VARIANT));
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable(getVariant().translationKey());
    }

    public void setVariant(PatronVariant variant) {
        entityData.set(DATA_VARIANT, variant.ordinal());
        this.variantAssigned = true;
    }

    public PatronState getPatronState() {
        return PatronState.byId(entityData.get(DATA_STATE));
    }

    public void setPatronState(PatronState state) {
        entityData.set(DATA_STATE, state.ordinal());
        transientAnimBits[0] = state == PatronState.LEAVING_HAPPY ? 1.0F : 0.0F;
        transientAnimBits[1] = state == PatronState.LEAVING_ANGRY ? 1.0F : 0.0F;
        entityData.set(DATA_TRANSIENT_TICKS, tickCount);
    }

    public ItemStack getOrderItem(int index) {
        return switch (index) {
            case 0 -> entityData.get(DATA_ORDER_0);
            case 1 -> entityData.get(DATA_ORDER_1);
            case 2 -> entityData.get(DATA_ORDER_2);
            default -> ItemStack.EMPTY;
        };
    }

    private void setOrderItem(int index, ItemStack stack) {
        ItemStack copy = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        switch (index) {
            case 0 -> entityData.set(DATA_ORDER_0, copy);
            case 1 -> entityData.set(DATA_ORDER_1, copy);
            case 2 -> entityData.set(DATA_ORDER_2, copy);
            default -> {
            }
        }
    }

    public int getOrderCount() {
        return entityData.get(DATA_ORDER_COUNT);
    }

    public int getFilledMask() {
        return entityData.get(DATA_FILLED_MASK);
    }

    public void setFilledMask(int mask) {
        entityData.set(DATA_FILLED_MASK, mask & 7);
    }

    public int getPatience() {
        return entityData.get(DATA_PATIENCE);
    }

    public void setPatience(int patience) {
        entityData.set(DATA_PATIENCE, Math.max(0, patience));
    }

    public int getMaxPatience() {
        return entityData.get(DATA_MAX_PATIENCE);
    }

    @Nullable
    public BlockPos getHomeSignPos() {
        return homeSignPos;
    }

    public void setHomeSignPos(@Nullable BlockPos homeSignPos) {
        this.homeSignPos = homeSignPos == null ? null : homeSignPos.immutable();
    }

    @Nullable
    public BlockPos getTargetTablePos() {
        return targetTablePos;
    }

    public void setTargetTablePos(@Nullable BlockPos targetTablePos) {
        this.targetTablePos = targetTablePos == null ? null : targetTablePos.immutable();
    }

    @Nullable
    public BlockPos getSeatPos() {
        return seatPos;
    }

    public void setSeatPos(@Nullable BlockPos seatPos) {
        this.seatPos = seatPos == null ? null : seatPos.immutable();
    }

    @Nullable
    public BlockPos getSpawnPos() {
        return spawnPos;
    }

    public void setSpawnPos(@Nullable BlockPos spawnPos) {
        this.spawnPos = spawnPos == null ? null : spawnPos.immutable();
    }

    public int getEatTicks() {
        return eatTicks;
    }

    public void setEatTicks(int eatTicks) {
        this.eatTicks = Math.max(0, eatTicks);
    }

    public int getLeaveTicks() {
        return leaveTicks;
    }

    public void setLeaveTicks(int leaveTicks) {
        this.leaveTicks = Math.max(0, leaveTicks);
    }

    @Nullable
    public BlockPos getEntryWaypointPos() {
        return entryWaypointPos;
    }

    public void setEntryWaypointPos(@Nullable BlockPos entryWaypointPos) {
        this.entryWaypointPos = entryWaypointPos == null ? null : entryWaypointPos.immutable();
    }

    public boolean hasPassedWaypoint() {
        return passedWaypoint;
    }

    public void setPassedWaypoint(boolean passedWaypoint) {
        this.passedWaypoint = passedWaypoint;
    }

    @Nullable
    public UUID getPartyId() {
        return partyId;
    }

    public void setPartyId(@Nullable UUID partyId) {
        this.partyId = partyId;
    }

    public int getPartySize() {
        return partySize;
    }

    public void setPartySize(int partySize) {
        this.partySize = Math.max(0, partySize);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", getVariant().ordinal());
        tag.putBoolean("VariantAssigned", variantAssigned);
        tag.putInt("State", getPatronState().ordinal());
        tag.putInt("OrderCount", getOrderCount());
        tag.putInt("FilledMask", getFilledMask());
        tag.putInt("Patience", getPatience());
        tag.putInt("MaxPatience", getMaxPatience());
        for (int i = 0; i < 3; i++) {
            ItemStack order = getOrderItem(i);
            if (!order.isEmpty()) {
                tag.put("Order" + i, order.save(new CompoundTag()));
            }
        }
        if (homeSignPos != null) {
            tag.put("HomeSignPos", NbtUtils.writeBlockPos(homeSignPos));
        }
        if (targetTablePos != null) {
            tag.put("TargetTablePos", NbtUtils.writeBlockPos(targetTablePos));
        }
        if (seatPos != null) {
            tag.put("SeatPos", NbtUtils.writeBlockPos(seatPos));
        }
        if (spawnPos != null) {
            tag.put("SpawnPos", NbtUtils.writeBlockPos(spawnPos));
        }
        if (entryWaypointPos != null) {
            tag.put("EntryWaypointPos", NbtUtils.writeBlockPos(entryWaypointPos));
        }
        tag.putBoolean("PassedWaypoint", passedWaypoint);
        if (partyId != null) {
            tag.putUUID("PartyId", partyId);
        }
        tag.putInt("PartySize", partySize);
        GeoTransientAnimationUtil.writeFloatBitsArray(tag, "TransientAnimBits", transientAnimBits);
        tag.putInt("EatTicks", eatTicks);
        tag.putInt("LeaveTicks", leaveTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(PatronVariant.byId(tag.getInt("Variant")));
        variantAssigned = tag.getBoolean("VariantAssigned") || tag.contains("Variant");
        setPatronState(PatronState.byId(tag.getInt("State")));
        int orderCount = Mth.clamp(tag.getInt("OrderCount"), 0, 3);
        entityData.set(DATA_ORDER_COUNT, orderCount);
        setFilledMask(tag.getInt("FilledMask"));
        int maxPatience = Math.max(200, tag.contains("MaxPatience") ? tag.getInt("MaxPatience") : 2400);
        entityData.set(DATA_MAX_PATIENCE, maxPatience);
        setPatience(tag.contains("Patience") ? Math.min(maxPatience, tag.getInt("Patience")) : maxPatience);
        for (int i = 0; i < 3; i++) {
            String key = "Order" + i;
            ItemStack parsed = tag.contains(key) ? ItemStack.of(tag.getCompound(key)) : ItemStack.EMPTY;
            setOrderItem(i, parsed);
        }
        homeSignPos = tag.contains("HomeSignPos") ? NbtUtils.readBlockPos(tag.getCompound("HomeSignPos")) : null;
        targetTablePos = tag.contains("TargetTablePos") ? NbtUtils.readBlockPos(tag.getCompound("TargetTablePos")) : null;
        seatPos = tag.contains("SeatPos") ? NbtUtils.readBlockPos(tag.getCompound("SeatPos")) : null;
        spawnPos = tag.contains("SpawnPos") ? NbtUtils.readBlockPos(tag.getCompound("SpawnPos")) : null;
        entryWaypointPos = tag.contains("EntryWaypointPos") ? NbtUtils.readBlockPos(tag.getCompound("EntryWaypointPos")) : null;
        passedWaypoint = tag.getBoolean("PassedWaypoint");
        partyId = tag.hasUUID("PartyId") ? tag.getUUID("PartyId") : null;
        partySize = Math.max(0, tag.getInt("PartySize"));
        GeoTransientAnimationUtil.readFloatBitsArray(tag, "TransientAnimBits", transientAnimBits);
        eatTicks = Math.max(0, tag.getInt("EatTicks"));
        leaveTicks = Math.max(0, tag.getInt("LeaveTicks"));
    }
}
