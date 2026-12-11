package com.gildedtavern.item;

import com.gildedtavern.GildedTavernConfig;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.CopperBusboyEntity;
import com.gildedtavern.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CopperBusboyKeyItem extends Item {
    public CopperBusboyKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        CopperBusboyEntity busboy = ModEntities.COPPER_BUSBOY.get().create(sl);
        if (busboy == null) {
            return InteractionResult.PASS;
        }
        busboy.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        TavernSignBlockEntity nearestSign = TavernSignBlockEntity
                .findNearestOpenSign(sl, pos, GildedTavernConfig.tavernRadius())
                .orElse(null);
        if (nearestSign != null) {
            busboy.setHomeSignPos(nearestSign.getBlockPos());
        }
        sl.addFreshEntity(busboy);
        sl.playSound(null, pos, SoundEvents.COPPER_PLACE, SoundSource.NEUTRAL, 0.9F, 1.1F);
        Player player = context.getPlayer();
        if (player == null || !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.gilded_tavern.copper_busboy_key.hint").withStyle(ChatFormatting.GOLD));
    }
}
