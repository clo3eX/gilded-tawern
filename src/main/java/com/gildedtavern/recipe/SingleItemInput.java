package com.gildedtavern.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class SingleItemInput implements Container {
    private ItemStack item;

    public SingleItemInput(ItemStack item) {
        this.item = item;
    }

    public ItemStack item() {
        return item;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return item.isEmpty();
    }

    @Override
    public ItemStack getItem(int index) {
        return index == 0 ? item : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        if (index != 0 || item.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        return item.split(count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        if (index != 0) {
            return ItemStack.EMPTY;
        }
        ItemStack old = item;
        item = ItemStack.EMPTY;
        return old;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        if (index == 0) {
            item = stack;
        }
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        item = ItemStack.EMPTY;
    }
}
