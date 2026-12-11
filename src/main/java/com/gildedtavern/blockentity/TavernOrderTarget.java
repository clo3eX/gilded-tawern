package com.gildedtavern.blockentity;

import net.minecraft.world.item.ItemStack;

public interface TavernOrderTarget {
    boolean isWaitingForOrder();

    boolean tryDeliverItem(ItemStack stack);

    boolean isPatronActiveState();
}
