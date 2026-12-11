package com.gildedtavern.blockentity;

import com.gildedtavern.block.StoveBlock;
import com.gildedtavern.item.ServingTrayItem;
import com.gildedtavern.recipe.SingleItemInput;
import com.gildedtavern.recipe.StoveRecipe;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModRecipes;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class StoveBlockEntity extends BlockEntity implements GeoBlockEntity {
    public static final int SLOT_COUNT = 4;

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.stove.idle");
    private static final RawAnimation LIT_ANIM = RawAnimation.begin().thenLoop("animation.stove.lit");
    private static final RawAnimation SIZZLE_ANIM = RawAnimation.begin().thenLoop("animation.stove.sizzle");

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);
    private final GeoTransientSyncState transientSyncState = new GeoTransientSyncState();

    private final NonNullList<ItemStack> slots = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final int[] cookTicks = new int[SLOT_COUNT];
    private final int[] cookTotal = new int[SLOT_COUNT];
    private final int[] burnTicks = new int[SLOT_COUNT];
    private final int[] burnTotal = new int[SLOT_COUNT];
    private int fuelTicks = 0;

    private boolean fastStoveCached = false;
    private int upgradeCheckCooldown = 0;

    public StoveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STOVE.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, 0, state -> {
            if (!isHeated()) {
                return state.setAndContinue(IDLE_ANIM);
            }
            return state.setAndContinue(hasAnyCookingSlot() ? SIZZLE_ANIM : LIT_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public boolean hasLivePose() {
        return isHeated();
    }

    @Override
    public Object getPoseKey() {
        return (isHeated() ? 1 : 0) | (hasAnyCookingSlot() ? 2 : 0) | (hasAnyBurningSlot() ? 4 : 0);
    }

    @Override
    public GeoTransientSyncState getTransientState() {
        return transientSyncState;
    }

    public boolean hasAnyCookingSlot() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!slots.get(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasAnyBurningSlot() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (cookTotal[i] > 0 && cookTicks[i] >= cookTotal[i] && burnTotal[i] > 0 && burnTicks[i] > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isHeated() {
        if (fuelTicks > 0) {
            return true;
        }
        return level != null && level.getBlockState(worldPosition.below()).is(ModTags.Blocks.HEAT_SOURCES);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StoveBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        boolean heated = be.isHeated();
        if (be.fuelTicks > 0) {
            be.fuelTicks--;
        }
        if (state.hasProperty(StoveBlock.LIT) && state.getValue(StoveBlock.LIT) != heated) {
            sl.setBlock(pos, state.setValue(StoveBlock.LIT, heated), Block.UPDATE_ALL);
        }
        if (be.upgradeCheckCooldown <= 0) {
            be.fastStoveCached = TavernSignBlockEntity.hasUpgradeNearby(sl, pos, TavernSignBlockEntity.UPGRADE_FAST_STOVE);
            be.upgradeCheckCooldown = 20;
        } else {
            be.upgradeCheckCooldown--;
        }

        boolean changed = false;
        boolean activelyCooking = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = be.slots.get(i);
            if (stack.isEmpty()) {
                if (be.cookTicks[i] != 0 || be.cookTotal[i] != 0 || be.burnTicks[i] != 0 || be.burnTotal[i] != 0) {
                    be.resetSlotTimers(i);
                    changed = true;
                }
                continue;
            }
            if (heated) {
                if (be.cookTotal[i] > 0 && be.cookTicks[i] < be.cookTotal[i]) {
                    activelyCooking = true;
                    be.cookTicks[i]++;
                    if (be.fastStoveCached && sl.getGameTime() % 3 == 0 && be.cookTicks[i] < be.cookTotal[i]) {
                        be.cookTicks[i]++;
                    }
                    if (be.cookTicks[i] >= be.cookTotal[i]) {
                        SingleItemInput input = new SingleItemInput(stack);
                        Optional<RecipeHolder<StoveRecipe>> recipeOpt = sl.getRecipeManager()
                                .getRecipeFor(ModRecipes.STOVE_TYPE.get(), input, sl);
                        if (recipeOpt.isPresent()) {
                            StoveRecipe recipe = recipeOpt.get().value();
                            be.slots.set(i, recipe.assemble(input, sl.registryAccess()));
                            be.cookTicks[i] = be.cookTotal[i];
                            be.burnTicks[i] = 0;
                            be.burnTotal[i] = Math.max(20, recipe.burnTime() - recipe.cookTime());
                            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                    pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                                    4, 0.2, 0.08, 0.2, 0.02);
                            changed = true;
                        } else {
                            be.resetSlotTimers(i);
                            changed = true;
                        }
                    }
                } else if (be.cookTotal[i] > 0 && be.cookTicks[i] >= be.cookTotal[i] && be.burnTotal[i] > 0) {
                    activelyCooking = true;
                    be.burnTicks[i]++;
                    if (be.burnTicks[i] > be.burnTotal[i] / 2 && sl.getGameTime() % 10 == 0) {
                        sl.sendParticles(ParticleTypes.SMOKE,
                                pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                                2, 0.15, 0.05, 0.15, 0.01);
                    }
                    if (be.burnTicks[i] >= be.burnTotal[i]) {
                        be.slots.set(i, new ItemStack(ModItems.BURNT_SLAG.get()));
                        be.resetSlotTimers(i);
                        sl.sendParticles(ParticleTypes.LARGE_SMOKE,
                                pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                                10, 0.2, 0.1, 0.2, 0.03);
                        sl.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.0F);
                        changed = true;
                    }
                }
            } else {
                if (be.cookTicks[i] > 0 && be.cookTicks[i] < be.cookTotal[i] && sl.getGameTime() % 4 == 0) {
                    be.cookTicks[i]--;
                }
            }
        }

        if (changed) {
            be.sync();
        } else if (activelyCooking) {
            be.setChanged();
            GeoBlockTransientSyncHelper.request(be.transientSyncState);
            GeoBlockTransientSyncHelper.flushIfNeeded(be, be.transientSyncState, sl.getGameTime(), be::sync);
        }
    }

    private void resetSlotTimers(int slot) {
        cookTicks[slot] = 0;
        cookTotal[slot] = 0;
        burnTicks[slot] = 0;
        burnTotal[slot] = 0;
    }

    public boolean tryInsertIngredient(ItemStack stack, @Nullable Player player) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        Optional<RecipeHolder<StoveRecipe>> recipeOpt = level.getRecipeManager()
                .getRecipeFor(ModRecipes.STOVE_TYPE.get(), new SingleItemInput(stack), level);
        if (recipeOpt.isEmpty()) {
            return false;
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (slots.get(i).isEmpty()) {
                StoveRecipe recipe = recipeOpt.get().value();
                slots.set(i, stack.copyWithCount(1));
                cookTicks[i] = 0;
                cookTotal[i] = recipe.cookTime();
                burnTicks[i] = 0;
                burnTotal[i] = 0;
                if (player == null || !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                sync();
                return true;
            }
        }
        return false;
    }

    public boolean addFuel(ItemStack stack, @Nullable Player player) {
        if (stack.isEmpty()) {
            return false;
        }
        int burnTime = stack.getBurnTime(RecipeType.SMELTING);
        if (burnTime <= 0) {
            return false;
        }
        fuelTicks += burnTime;
        if (player == null || !player.getAbilities().instabuild) {
            ItemStack remainder = stack.getCraftingRemainingItem();
            stack.shrink(1);
            if (!remainder.isEmpty() && player != null) {
                if (stack.isEmpty()) {
                    player.getInventory().add(remainder);
                } else if (!player.getInventory().add(remainder)) {
                    player.drop(remainder, false);
                }
            }
        }
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.5F, 1.1F);
        }
        sync();
        return true;
    }

    public boolean collectFinishedToTray(ItemStack tray) {
        boolean collected = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (isSlotFinished(i) && ServingTrayItem.tryAddItem(tray, slots.get(i))) {
                slots.set(i, ItemStack.EMPTY);
                resetSlotTimers(i);
                collected = true;
            }
        }
        if (collected) {
            sync();
        }
        return collected;
    }

    public ItemStack extractItem() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!slots.get(i).isEmpty() && (isSlotFinished(i) || slots.get(i).is(ModItems.BURNT_SLAG.get()))) {
                ItemStack extracted = slots.get(i);
                slots.set(i, ItemStack.EMPTY);
                resetSlotTimers(i);
                sync();
                return extracted;
            }
        }
        for (int i = SLOT_COUNT - 1; i >= 0; i--) {
            if (!slots.get(i).isEmpty()) {
                ItemStack extracted = slots.get(i);
                slots.set(i, ItemStack.EMPTY);
                resetSlotTimers(i);
                sync();
                return extracted;
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean isSlotFinished(int slot) {
        return slot >= 0 && slot < SLOT_COUNT && !slots.get(slot).isEmpty()
                && cookTotal[slot] > 0 && cookTicks[slot] >= cookTotal[slot];
    }

    public ItemStack getSlot(int slot) {
        return slot >= 0 && slot < SLOT_COUNT ? slots.get(slot) : ItemStack.EMPTY;
    }

    public int getCookTicks(int slot) {
        return cookTicks[slot];
    }

    public int getCookTotal(int slot) {
        return cookTotal[slot];
    }

    public int getBurnTicks(int slot) {
        return burnTicks[slot];
    }

    public int getBurnTotal(int slot) {
        return burnTotal[slot];
    }

    public int getFuelTicks() {
        return fuelTicks;
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = slots.get(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                slots.set(i, ItemStack.EMPTY);
            }
        }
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
        ContainerHelper.saveAllItems(tag, slots, registries);
        tag.putIntArray("CookTicks", cookTicks);
        tag.putIntArray("CookTotal", cookTotal);
        tag.putIntArray("BurnTicks", burnTicks);
        tag.putIntArray("BurnTotal", burnTotal);
        tag.putInt("FuelTicks", fuelTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        slots.clear();
        ContainerHelper.loadAllItems(tag, slots, registries);
        loadIntArray(tag.getIntArray("CookTicks"), cookTicks);
        loadIntArray(tag.getIntArray("CookTotal"), cookTotal);
        loadIntArray(tag.getIntArray("BurnTicks"), burnTicks);
        loadIntArray(tag.getIntArray("BurnTotal"), burnTotal);
        fuelTicks = Math.max(0, tag.getInt("FuelTicks"));
    }

    private static void loadIntArray(int[] source, int[] dest) {
        int len = Math.min(source.length, dest.length);
        for (int i = 0; i < len; i++) {
            dest[i] = Math.max(0, source[i]);
        }
        for (int i = len; i < dest.length; i++) {
            dest[i] = 0;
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
}
