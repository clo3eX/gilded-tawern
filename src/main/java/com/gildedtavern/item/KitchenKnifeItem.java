package com.gildedtavern.item;

import com.gildedtavern.block.CuttingBoardBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class KitchenKnifeItem extends Item {
    public KitchenKnifeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !(state.getBlock() instanceof CuttingBoardBlock);
    }
}
