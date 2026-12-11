package com.gildedtavern.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;

import java.util.List;

public class TavernConsumableItem extends Item {
    private final int coinValue;
    private final boolean drink;

    public TavernConsumableItem(Properties properties, int coinValue, boolean drink) {
        super(properties);
        this.coinValue = coinValue;
        this.drink = drink;
    }

    public int getCoinValue() {
        return coinValue;
    }

    public boolean isDrink() {
        return drink;
    }

    public static int getCoinValue(ItemStack stack) {
        return stack.getItem() instanceof TavernConsumableItem consumable ? consumable.coinValue : 0;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return drink ? UseAnim.DRINK : UseAnim.EAT;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return drink ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.gilded_tavern.consumable.value", coinValue)
                .withStyle(ChatFormatting.GOLD));
    }
}
