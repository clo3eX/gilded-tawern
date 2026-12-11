package com.gildedtavern.blockentity;

import com.gildedtavern.recipe.CuttingBoardRecipe;
import com.gildedtavern.recipe.SingleItemInput;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CuttingBoardBlockEntity extends BlockEntity {
    public static final int REQUIRED_CHOPS_DEFAULT = 4;

    private ItemStack item = ItemStack.EMPTY;
    private int chopProgress = 0;
    private int maxChops = REQUIRED_CHOPS_DEFAULT;

    public CuttingBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUTTING_BOARD.get(), pos, state);
    }

    public boolean tryInsertItem(ItemStack stack, @Nullable Player player) {
        if (level == null || !item.isEmpty() || stack.isEmpty()) {
            return false;
        }
        SingleItemInput input = new SingleItemInput(stack);
        Optional<RecipeHolder<CuttingBoardRecipe>> recipe = level.getRecipeManager()
                .getRecipeFor(ModRecipes.CUTTING_TYPE.get(), input, level);
        if (recipe.isEmpty()) {
            return false;
        }
        item = stack.copyWithCount(1);
        chopProgress = 0;
        maxChops = recipe.get().value().chops();
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        sync();
        return true;
    }

    public boolean chop(@Nullable Player player, ItemStack knife) {
        if (level == null || item.isEmpty()) {
            return false;
        }
        SingleItemInput input = new SingleItemInput(item);
        Optional<RecipeHolder<CuttingBoardRecipe>> recipeOpt = level.getRecipeManager()
                .getRecipeFor(ModRecipes.CUTTING_TYPE.get(), input, level);
        if (recipeOpt.isEmpty()) {
            return false;
        }
        CuttingBoardRecipe recipe = recipeOpt.get().value();
        maxChops = recipe.chops();
        chopProgress++;

        if (level instanceof ServerLevel sl) {
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, item),
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.15, worldPosition.getZ() + 0.5,
                    6, 0.1, 0.05, 0.1, 0.05);
        }
        level.playSound(null, worldPosition, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.8F, 1.15F);

        if (chopProgress >= maxChops) {
            item = recipe.assemble(input, level.registryAccess());
            chopProgress = 0;
            if (player != null && !player.getAbilities().instabuild) {
                knife.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        sync();
        return true;
    }

    public ItemStack extractItem() {
        if (item.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack extracted = item;
        item = ItemStack.EMPTY;
        chopProgress = 0;
        maxChops = REQUIRED_CHOPS_DEFAULT;
        sync();
        return extracted;
    }

    public ItemStack getItem() {
        return item;
    }

    public int getChopProgress() {
        return chopProgress;
    }

    public int getMaxChops() {
        return maxChops;
    }

    public void dropContents(Level level, BlockPos pos) {
        if (!item.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), item);
            item = ItemStack.EMPTY;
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
        if (!item.isEmpty()) {
            tag.put("Item", item.save(registries));
        }
        tag.putInt("ChopProgress", chopProgress);
        tag.putInt("MaxChops", maxChops);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        item = tag.contains("Item") ? ItemStack.parseOptional(registries, tag.getCompound("Item")) : ItemStack.EMPTY;
        chopProgress = Math.max(0, tag.getInt("ChopProgress"));
        maxChops = tag.contains("MaxChops") ? Math.max(1, tag.getInt("MaxChops")) : REQUIRED_CHOPS_DEFAULT;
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
