package com.gildedtavern.blockentity;

import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModTags;
import dev.elifian.chaoslib.common.animatable.cache.AnimatableInstanceCache;
import dev.elifian.chaoslib.common.animatable.state.GeoTransientSyncState;
import dev.elifian.chaoslib.common.animatable.sync.GeoBlockTransientSyncHelper;
import dev.elifian.chaoslib.common.api.animatable.GeoBlockEntity;
import dev.elifian.chaoslib.common.api.animation.AnimatableManager;
import dev.elifian.chaoslib.common.api.animation.AnimationController;
import dev.elifian.chaoslib.common.api.animation.AnimationPlaybackController;
import dev.elifian.chaoslib.common.api.animation.RawAnimation;
import dev.elifian.chaoslib.common.network.GeoAnimationSync;
import dev.elifian.chaoslib.common.util.ChaosLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MenuBoardBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final RawAnimation SWAY_ANIM = RawAnimation.begin().thenLoop("animation.menu_board.sway");
    private static final RawAnimation PLACE_ANIM = RawAnimation.begin().thenPlay("animation.menu_board.place");

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);
    private final GeoTransientSyncState transientSyncState = new GeoTransientSyncState();

    private ItemStack featuredDish = ItemStack.EMPTY;

    public MenuBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MENU_BOARD.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, 0, state -> state.setAndContinue(SWAY_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public boolean hasLivePose() {
        return true;
    }

    @Override
    public Object getPoseKey() {
        return featuredDish.isEmpty() ? Boolean.FALSE : featuredDish.getItem();
    }

    @Override
    public GeoTransientSyncState getTransientState() {
        return transientSyncState;
    }

    public boolean trySetDish(ItemStack stack, @Nullable Player player) {
        if (stack.isEmpty() || !stack.is(ModTags.Items.TAVERN_DISHES)) {
            return false;
        }
        if (!featuredDish.isEmpty() && player != null) {
            ItemStack old = featuredDish.copy();
            if (!player.getInventory().add(old)) {
                player.drop(old, false);
            }
        }
        featuredDish = stack.copyWithCount(1);
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        GeoBlockTransientSyncHelper.request(transientSyncState);
        if (level != null && !level.isClientSide) {
            GeoAnimationSync.trigger(this, PLACE_ANIM, AnimationPlaybackController.BlendMode.OVERRIDE);
        }
        sync();
        return true;
    }

    public ItemStack extractDish() {
        if (featuredDish.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack extracted = featuredDish;
        featuredDish = ItemStack.EMPTY;
        GeoBlockTransientSyncHelper.request(transientSyncState);
        sync();
        return extracted;
    }

    public ItemStack getFeaturedDish() {
        return featuredDish;
    }

    public void setFeaturedDish(ItemStack featuredDish) {
        this.featuredDish = featuredDish.isEmpty() ? ItemStack.EMPTY : featuredDish.copyWithCount(1);
        sync();
    }

    public void dropContents(Level level, BlockPos pos) {
        if (!featuredDish.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), featuredDish);
            featuredDish = ItemStack.EMPTY;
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
        if (!featuredDish.isEmpty()) {
            tag.put("FeaturedDish", featuredDish.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        featuredDish = tag.contains("FeaturedDish")
                ? ItemStack.parseOptional(registries, tag.getCompound("FeaturedDish"))
                : ItemStack.EMPTY;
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
