package com.gildedtavern.item;

import com.gildedtavern.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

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
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = super.finishUsingItem(stack, level, livingEntity);
        Item containerItem = drink ? ModItems.EMPTY_MUG.get() : ModItems.DIRTY_PLATE.get();
        if (livingEntity instanceof Player player) {
            if (player.getAbilities().instabuild) {
                return result;
            }
            ItemStack returned = new ItemStack(containerItem);
            if (result.isEmpty()) {
                return returned;
            }
            if (!level.isClientSide && !player.getInventory().add(returned)) {
                player.drop(returned, false);
            }
            return result;
        }
        return result.isEmpty() ? new ItemStack(containerItem) : result;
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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.gilded_tavern.consumable.value", coinValue)
                .withStyle(ChatFormatting.GOLD));
    }
}
