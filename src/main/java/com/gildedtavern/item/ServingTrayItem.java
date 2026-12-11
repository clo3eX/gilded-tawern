package com.gildedtavern.item;

import com.gildedtavern.registry.ModDataComponents;
import com.gildedtavern.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ServingTrayItem extends Item {
    private final int maxCapacity;

    public ServingTrayItem(Properties properties) {
        this(properties, 3);
    }

    public ServingTrayItem(Properties properties, int maxCapacity) {
        super(properties);
        this.maxCapacity = Math.clamp(maxCapacity, 1, TrayContents.MAX_CAPACITY);
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public static int getMaxCapacity(ItemStack tray) {
        return tray.getItem() instanceof ServingTrayItem item ? item.getMaxCapacity() : 3;
    }

    public static TrayContents getContents(ItemStack tray) {
        return tray.getOrDefault(ModDataComponents.TRAY_CONTENTS.get(), TrayContents.EMPTY);
    }

    public static void setContents(ItemStack tray, TrayContents contents) {
        if (contents.isEmpty()) {
            tray.remove(ModDataComponents.TRAY_CONTENTS.get());
        } else {
            tray.set(ModDataComponents.TRAY_CONTENTS.get(), contents);
        }
    }

    public static boolean canHold(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModTags.Items.TAVERN_DISHES);
    }

    public static boolean tryAddItem(ItemStack tray, ItemStack dish) {
        if (!canHold(dish)) {
            return false;
        }
        int capacity = getMaxCapacity(tray);
        TrayContents contents = getContents(tray);
        if (contents.isFull(capacity)) {
            return false;
        }
        setContents(tray, contents.addItem(dish, capacity));
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && maxCapacity >= 5 && isSelected
                && entity instanceof Player player && level.getGameTime() % 20 == 0
                && !getContents(stack).isEmpty()) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 0, true, false));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            TrayContents contents = getContents(stack);
            if (player.isShiftKeyDown() && contents.size() > 1) {
                contents = contents.rotate();
                setContents(stack, contents);
            }
            if (contents.isEmpty()) {
                player.displayClientMessage(Component.translatable("item.gilded_tavern.serving_tray.empty"), true);
            } else {
                MutableComponent summary = Component.translatable("item.gilded_tavern.serving_tray.summary_prefix",
                        contents.size(), maxCapacity);
                for (int i = 0; i < contents.size(); i++) {
                    if (i > 0) {
                        summary.append(", ");
                    }
                    summary.append(contents.items().get(i).getHoverName());
                }
                player.displayClientMessage(summary, true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        TrayContents contents = getContents(stack);
        if (contents.isEmpty()) {
            tooltipComponents.add(Component.translatable("item.gilded_tavern.serving_tray.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltipComponents.add(Component.translatable("item.gilded_tavern.serving_tray.header",
                contents.size(), maxCapacity).withStyle(ChatFormatting.GOLD));
        for (ItemStack item : contents.items()) {
            tooltipComponents.add(Component.translatable("item.gilded_tavern.serving_tray.entry", item.getHoverName())
                    .withStyle(ChatFormatting.YELLOW));
        }
    }
}
