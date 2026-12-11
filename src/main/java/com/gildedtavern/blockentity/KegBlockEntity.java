package com.gildedtavern.blockentity;

import com.gildedtavern.item.EmptyMugItem;
import com.gildedtavern.item.ServingTrayItem;
import com.gildedtavern.recipe.KegRecipe;
import com.gildedtavern.recipe.MultiItemInput;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModRecipes;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class KegBlockEntity extends BlockEntity implements GeoBlockEntity {
    public static final int INPUT_SLOTS = 3;
    public static final int MAX_SERVINGS = 4;

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.keg.idle");
    private static final RawAnimation BREW_ANIM = RawAnimation.begin().thenLoop("animation.keg.brew");
    private static final RawAnimation POUR_ANIM = RawAnimation.begin().thenPlay("animation.keg.pour");

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);
    private final GeoTransientSyncState transientSyncState = new GeoTransientSyncState();

    private final NonNullList<ItemStack> inputs = NonNullList.withSize(INPUT_SLOTS, ItemStack.EMPTY);
    private int brewTicks = 0;
    private int brewTotal = 0;
    private ItemStack resultDrink = ItemStack.EMPTY;
    private int servings = 0;

    public KegBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KEG.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, 0, state ->
                state.setAndContinue(brewTotal > 0 ? BREW_ANIM : IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public boolean hasLivePose() {
        return brewTotal > 0 || servings > 0;
    }

    @Override
    public Object getPoseKey() {
        return (brewTotal > 0 ? 1 : 0) | (servings << 1);
    }

    @Override
    public GeoTransientSyncState getTransientState() {
        return transientSyncState;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KegBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        if (be.servings == 0 && be.resultDrink.isEmpty() && be.brewTotal > 0) {
            be.brewTicks++;
            if (be.brewTicks >= be.brewTotal) {
                MultiItemInput input = new MultiItemInput(be.inputs);
                Optional<RecipeHolder<KegRecipe>> recipeOpt = sl.getRecipeManager()
                        .getRecipeFor(ModRecipes.KEG_TYPE.get(), input, sl);
                if (recipeOpt.isPresent()) {
                    KegRecipe recipe = recipeOpt.get().value();
                    be.resultDrink = recipe.assemble(input, sl.registryAccess()).copyWithCount(1);
                    be.servings = recipe.servings();
                    for (int i = 0; i < INPUT_SLOTS; i++) {
                        be.inputs.set(i, ItemStack.EMPTY);
                    }
                    be.brewTicks = 0;
                    be.brewTotal = 0;
                    sl.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.9F, 1.0F);
                    sl.sendParticles(ParticleTypes.BUBBLE_POP,
                            pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                            8, 0.25, 0.15, 0.25, 0.02);
                    be.sync();
                } else {
                    be.brewTicks = 0;
                    be.brewTotal = 0;
                    be.sync();
                }
            } else {
                be.setChanged();
                GeoBlockTransientSyncHelper.request(be.transientSyncState);
                GeoBlockTransientSyncHelper.flushIfNeeded(be, be.transientSyncState, sl.getGameTime(), be::sync);
            }
        }
    }

    public boolean tryInsertIngredient(ItemStack stack, @Nullable Player player) {
        if (level == null || stack.isEmpty() || servings > 0 || !resultDrink.isEmpty() || brewTotal > 0) {
            return false;
        }
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (inputs.get(i).isEmpty()) {
                inputs.set(i, stack.copyWithCount(1));
                if (player == null || !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                tryStartBrew();
                sync();
                return true;
            }
        }
        return false;
    }

    public void tryStartBrew() {
        if (level == null || servings > 0 || !resultDrink.isEmpty()) {
            return;
        }
        Optional<RecipeHolder<KegRecipe>> recipeOpt = level.getRecipeManager()
                .getRecipeFor(ModRecipes.KEG_TYPE.get(), new MultiItemInput(inputs), level);
        if (recipeOpt.isPresent()) {
            brewTotal = recipeOpt.get().value().brewTime();
            brewTicks = 0;
        }
    }

    public boolean pourMug(@Nullable Player player, ItemStack mugStack) {
        if (servings <= 0 || resultDrink.isEmpty() || mugStack.isEmpty() || !(mugStack.getItem() instanceof EmptyMugItem)) {
            return false;
        }
        ItemStack poured = resultDrink.copyWithCount(1);
        if (player == null || !player.getAbilities().instabuild) {
            mugStack.shrink(1);
        }
        servings--;
        if (servings <= 0) {
            servings = 0;
            resultDrink = ItemStack.EMPTY;
        }
        if (player != null) {
            if (!player.getInventory().add(poured)) {
                player.drop(poured, false);
            }
        } else if (level != null) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), poured);
        }
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.9F, 1.0F);
            if (!level.isClientSide) {
                GeoAnimationSync.trigger(this, POUR_ANIM, AnimationPlaybackController.BlendMode.OVERRIDE);
            }
        }
        sync();
        return true;
    }

    public boolean pourToTray(ItemStack tray) {
        if (servings <= 0 || resultDrink.isEmpty()) {
            return false;
        }
        if (!ServingTrayItem.tryAddItem(tray, resultDrink)) {
            return false;
        }
        servings--;
        if (servings <= 0) {
            servings = 0;
            resultDrink = ItemStack.EMPTY;
        }
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.9F, 1.0F);
            if (!level.isClientSide) {
                GeoAnimationSync.trigger(this, POUR_ANIM, AnimationPlaybackController.BlendMode.OVERRIDE);
            }
        }
        sync();
        return true;
    }

    public ItemStack extractInput() {
        if (brewTotal > 0 || !resultDrink.isEmpty() || servings > 0) {
            return ItemStack.EMPTY;
        }
        for (int i = INPUT_SLOTS - 1; i >= 0; i--) {
            if (!inputs.get(i).isEmpty()) {
                ItemStack extracted = inputs.get(i);
                inputs.set(i, ItemStack.EMPTY);
                sync();
                return extracted;
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean hasServings() {
        return servings > 0 && !resultDrink.isEmpty();
    }

    public ItemStack getInput(int slot) {
        return slot >= 0 && slot < INPUT_SLOTS ? inputs.get(slot) : ItemStack.EMPTY;
    }

    public int getBrewTicks() {
        return brewTicks;
    }

    public int getBrewTotal() {
        return brewTotal;
    }

    public ItemStack getResultDrink() {
        return resultDrink;
    }

    public int getServings() {
        return servings;
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack stack = inputs.get(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                inputs.set(i, ItemStack.EMPTY);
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
        ContainerHelper.saveAllItems(tag, inputs, registries);
        tag.putInt("BrewTicks", brewTicks);
        tag.putInt("BrewTotal", brewTotal);
        if (!resultDrink.isEmpty()) {
            tag.put("ResultDrink", resultDrink.save(registries));
        }
        tag.putInt("Servings", servings);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inputs.clear();
        ContainerHelper.loadAllItems(tag, inputs, registries);
        brewTicks = Math.max(0, tag.getInt("BrewTicks"));
        brewTotal = Math.max(0, tag.getInt("BrewTotal"));
        resultDrink = tag.contains("ResultDrink")
                ? ItemStack.parseOptional(registries, tag.getCompound("ResultDrink"))
                : ItemStack.EMPTY;
        servings = Math.clamp(tag.getInt("Servings"), 0, MAX_SERVINGS);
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
