package com.gildedtavern.block;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.TavernOrderTarget;
import com.gildedtavern.item.ServingTrayItem;
import com.gildedtavern.item.TrayContents;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModTags;
import com.mojang.serialization.MapCodec;
import dev.elifian.chaoslib.common.api.particle.ChaosBreakParticleProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DiningTableBlock extends BaseEntityBlock implements ChaosBreakParticleProvider {
    public static final MapCodec<DiningTableBlock> CODEC = simpleCodec(DiningTableBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 12, 0, 16, 16, 16),
            Block.box(5, 2, 5, 11, 12, 11),
            Block.box(3, 0, 3, 13, 2, 13)
    );

    public DiningTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public ResourceLocation getBreakParticleTexture(BlockState state, BlockGetter level, BlockPos pos) {
        return ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/dining_table_top.png");
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof DiningTableBlockEntity table)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (stack.getItem() instanceof ServingTrayItem) {
            TrayContents contents = ServingTrayItem.getContents(stack);
            if (contents.isEmpty()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                List<ItemStack> remaining = new ArrayList<>();
                boolean changed = false;

                TavernOrderTarget target = null;
                if (table.getSeatedPatronUuid() != null
                        && sl.getEntity(table.getSeatedPatronUuid()) instanceof TavernOrderTarget candidate
                        && candidate.isWaitingForOrder()) {
                    target = candidate;
                }

                for (ItemStack trayItem : contents.items()) {
                    if (target != null && target.tryDeliverItem(trayItem)) {
                        changed = true;
                    } else {
                        remaining.add(trayItem);
                    }
                }

                if (table.getTableMeal().isEmpty() && !remaining.isEmpty()) {
                    table.setTableMeal(remaining.remove(0));
                    changed = true;
                }

                if (changed) {
                    ServingTrayItem.setContents(stack, new TrayContents(remaining));
                    sl.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.1F);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.is(ModTags.Items.TAVERN_DISHES)) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                if (table.getSeatedPatronUuid() != null
                        && sl.getEntity(table.getSeatedPatronUuid()) instanceof TavernOrderTarget target
                        && target.isWaitingForOrder()
                        && target.tryDeliverItem(stack)) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    sl.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.2F);
                    return ItemInteractionResult.SUCCESS;
                }
                if (table.getTableMeal().isEmpty()) {
                    table.setTableMeal(stack.copyWithCount(1));
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    sl.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.1F);
                    return ItemInteractionResult.SUCCESS;
                }
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof DiningTableBlockEntity table)) {
            return InteractionResult.PASS;
        }

        if (table.getTipCoins() > 0) {
            if (!level.isClientSide) {
                int remaining = table.getTipCoins();
                while (remaining > 0) {
                    int count = Math.min(64, remaining);
                    giveOrDrop(player, new ItemStack(ModItems.TAVERN_COIN.get(), count));
                    remaining -= count;
                }
                table.setTipCoins(0);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (table.getDirtyPlates() > 0) {
            if (!level.isClientSide) {
                int remaining = table.getDirtyPlates();
                while (remaining > 0) {
                    int count = Math.min(16, remaining);
                    giveOrDrop(player, new ItemStack(ModItems.DIRTY_PLATE.get(), count));
                    remaining -= count;
                }
                table.setDirtyPlates(0);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!table.getTableMeal().isEmpty()) {
            if (!level.isClientSide) {
                giveOrDrop(player, table.getTableMeal().copy());
                table.setTableMeal(ItemStack.EMPTY);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof DiningTableBlockEntity table) {
                table.dropContents(level, pos);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DiningTableBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.DINING_TABLE.get(), DiningTableBlockEntity::serverTick);
    }
}
