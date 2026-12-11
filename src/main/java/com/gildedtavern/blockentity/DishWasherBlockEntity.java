package com.gildedtavern.blockentity;

import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModItems;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DishWasherBlockEntity extends BlockEntity implements GeoBlockEntity {
    public static final int MAX_PLATES = 16;
    public static final int WASH_TIME = 20;

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.dish_washer.idle");
    private static final RawAnimation WASH_ANIM = RawAnimation.begin().thenLoop("animation.dish_washer.wash");

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);
    private final GeoTransientSyncState transientSyncState = new GeoTransientSyncState();

    private int dirtyPlates = 0;
    private int cleanPlates = 0;
    private int washProgress = 0;

    private boolean autoWasherCached = false;
    private int upgradeCheckCooldown = 0;
    private int manualWashGraceTicks = 0;

    public DishWasherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISH_WASHER.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, 0, state ->
                state.setAndContinue(washProgress > 0 ? WASH_ANIM : IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public boolean hasLivePose() {
        return washProgress > 0;
    }

    @Override
    public Object getPoseKey() {
        return washProgress > 0;
    }

    @Override
    public GeoTransientSyncState getTransientState() {
        return transientSyncState;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DishWasherBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        if (be.manualWashGraceTicks > 0) {
            be.manualWashGraceTicks--;
        }
        if (be.upgradeCheckCooldown <= 0) {
            be.autoWasherCached = TavernSignBlockEntity.hasUpgradeNearby(sl, pos, TavernSignBlockEntity.UPGRADE_AUTO_WASHER);
            be.upgradeCheckCooldown = 20;
        } else {
            be.upgradeCheckCooldown--;
        }

        boolean canAutoWash = be.dirtyPlates > 0
                && be.cleanPlates < MAX_PLATES
                && be.autoWasherCached
                && sl.hasNeighborSignal(pos)
                && hasAdjacentWater(sl, pos);

        if (canAutoWash) {
            be.washProgress++;
            if (be.washProgress >= WASH_TIME) {
                be.completeSingleWash(sl, pos);
            } else {
                be.setChanged();
                GeoBlockTransientSyncHelper.request(be.transientSyncState);
                GeoBlockTransientSyncHelper.flushIfNeeded(be, be.transientSyncState, sl.getGameTime(), be::sync);
            }
        } else if (be.washProgress > 0 && be.manualWashGraceTicks <= 0) {
            be.washProgress = 0;
            be.sync();
        }
    }

    private static boolean hasAdjacentWater(Level level, BlockPos pos) {
        if (level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return true;
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(pos.relative(dir)).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    private void completeSingleWash(ServerLevel sl, BlockPos pos) {
        dirtyPlates--;
        cleanPlates++;
        washProgress = 0;
            sl.sendParticles(ParticleTypes.SPLASH,
                pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                8, 0.25, 0.1, 0.25, 0.05);
        sl.playSound(null, pos, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.BLOCKS, 0.6F, 1.3F);
        GeoBlockTransientSyncHelper.request(transientSyncState);
        sync();
    }

    public boolean isActivelyWashing() {
        return washProgress > 0;
    }

    public int insertDirtyPlates(ItemStack stack, @Nullable Player player) {
        if (stack.isEmpty() || dirtyPlates >= MAX_PLATES) {
            return 0;
        }
        int toInsert = Math.min(stack.getCount(), MAX_PLATES - dirtyPlates);
        dirtyPlates += toInsert;
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(toInsert);
        }
        sync();
        return toInsert;
    }

    public boolean manualWashStep() {
        if (level == null || dirtyPlates <= 0 || cleanPlates >= MAX_PLATES) {
            return false;
        }
        manualWashGraceTicks = 40;
        washProgress += 5;
        if (level instanceof ServerLevel sl) {
            if (washProgress >= WASH_TIME) {
                completeSingleWash(sl, worldPosition);
            } else {
                sl.sendParticles(ParticleTypes.BUBBLE,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.85, worldPosition.getZ() + 0.5,
                        4, 0.2, 0.05, 0.2, 0.02);
                sl.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.4F);
                sync();
            }
        }
        return true;
    }

    public int extractCleanPlates(Player player) {
        if (cleanPlates <= 0) {
            return 0;
        }
        int extracted = cleanPlates;
        int remaining = extracted;
        while (remaining > 0) {
            int count = Math.min(16, remaining);
            ItemStack stack = new ItemStack(ModItems.CLEAN_PLATE.get(), count);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            remaining -= count;
        }
        cleanPlates = 0;
        sync();
        return extracted;
    }

    public int getDirtyPlates() {
        return dirtyPlates;
    }

    public void setDirtyPlates(int dirtyPlates) {
        this.dirtyPlates = Math.clamp(dirtyPlates, 0, MAX_PLATES);
        sync();
    }

    public int getCleanPlates() {
        return cleanPlates;
    }

    public void setCleanPlates(int cleanPlates) {
        this.cleanPlates = Math.clamp(cleanPlates, 0, MAX_PLATES);
        sync();
    }

    public int getWashProgress() {
        return washProgress;
    }

    public void dropContents(Level level, BlockPos pos) {
        int remainingDirty = dirtyPlates;
        while (remainingDirty > 0) {
            int count = Math.min(16, remainingDirty);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ModItems.DIRTY_PLATE.get(), count));
            remainingDirty -= count;
        }
        dirtyPlates = 0;

        int remainingClean = cleanPlates;
        while (remainingClean > 0) {
            int count = Math.min(16, remainingClean);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ModItems.CLEAN_PLATE.get(), count));
            remainingClean -= count;
        }
        cleanPlates = 0;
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
        tag.putInt("DirtyPlates", dirtyPlates);
        tag.putInt("CleanPlates", cleanPlates);
        tag.putInt("WashProgress", washProgress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        dirtyPlates = Math.clamp(tag.getInt("DirtyPlates"), 0, MAX_PLATES);
        cleanPlates = Math.clamp(tag.getInt("CleanPlates"), 0, MAX_PLATES);
        washProgress = Math.clamp(tag.getInt("WashProgress"), 0, WASH_TIME);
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
