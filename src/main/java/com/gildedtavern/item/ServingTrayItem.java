package com.gildedtavern.item;

import com.gildedtavern.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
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
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ServingTrayItem extends Item {
    private static final String TAG_TRAY_ITEMS = "TrayItems";
    private final int maxCapacity;

    public ServingTrayItem(Properties properties) {
        this(properties, 3);
    }

    public ServingTrayItem(Properties properties, int maxCapacity) {
        super(properties);
        this.maxCapacity = Math.max(1, Math.min(TrayContents.MAX_CAPACITY, maxCapacity));
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public static int getMaxCapacity(ItemStack tray) {
        if (tray.getItem() instanceof ServingTrayItem trayItem) {
            return trayItem.getMaxCapacity();
        }
        return 3;
    }

    public static TrayContents getContents(ItemStack tray) {
        CompoundTag tag = tray.getTag();
        if (tag == null || !tag.contains(TAG_TRAY_ITEMS, Tag.TAG_LIST)) {
            return TrayContents.EMPTY;
        }
        return TrayContents.fromTag(tag.getList(TAG_TRAY_ITEMS, Tag.TAG_COMPOUND));
    }

    public static void setContents(ItemStack tray, TrayContents contents) {
        if (contents.isEmpty()) {
            CompoundTag tag = tray.getTag();
            if (tag != null) {
                tag.remove(TAG_TRAY_ITEMS);
                if (tag.isEmpty()) {
                    tray.setTag(null);
                }
            }
        } else {
            tray.getOrCreateTag().put(TAG_TRAY_ITEMS, contents.toTag());
        }
    }

    public static boolean canHold(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModTags.Items.TAVERN_DISHES);
    }

    public static boolean tryAddItem(ItemStack tray, ItemStack dish) {
        if (!canHold(dish)) {
            return false;
        }
        TrayContents contents = getContents(tray);
        int cap = getMaxCapacity(tray);
        if (contents.size() >= cap) {
            return false;
        }
        setContents(tray, contents.addItem(dish));
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && maxCapacity >= 5 && entity instanceof Player player) {
            boolean holding = isSelected || player.getOffhandItem() == stack;
            if (holding && level.getGameTime() % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false, false));
            }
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
                        contents.size(), getMaxCapacity(stack));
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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        TrayContents contents = getContents(stack);
        int cap = getMaxCapacity(stack);
        if (contents.isEmpty()) {
            tooltipComponents.add(Component.translatable("item.gilded_tavern.serving_tray.empty").withStyle(ChatFormatting.GRAY));
            tooltipComponents.add(Component.translatable("item.gilded_tavern.serving_tray.capacity_hint", cap).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltipComponents.add(Component.translatable("item.gilded_tavern.serving_tray.header",
                contents.size(), cap).withStyle(ChatFormatting.GOLD));
        for (ItemStack item : contents.items()) {
            tooltipComponents.add(Component.literal(" - ").append(item.getHoverName()).withStyle(ChatFormatting.YELLOW));
        }
    }
}
