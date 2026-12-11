package com.gildedtavern.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record TrayContents(List<ItemStack> items) {
    public static final int MAX_CAPACITY = 5;
    public static final TrayContents EMPTY = new TrayContents(List.of());

    public TrayContents {
        List<ItemStack> sanitized = new ArrayList<>(MAX_CAPACITY);
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                sanitized.add(stack.copyWithCount(1));
                if (sanitized.size() >= MAX_CAPACITY) {
                    break;
                }
            }
        }
        items = List.copyOf(sanitized);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean isFull() {
        return items.size() >= MAX_CAPACITY;
    }

    public int size() {
        return items.size();
    }

    public TrayContents addItem(ItemStack stack) {
        if (isFull() || stack.isEmpty()) {
            return this;
        }
        List<ItemStack> next = new ArrayList<>(items);
        next.add(stack.copyWithCount(1));
        return new TrayContents(next);
    }

    public TrayContents removeAt(int index) {
        if (index < 0 || index >= items.size()) {
            return this;
        }
        List<ItemStack> next = new ArrayList<>(items);
        next.remove(index);
        return new TrayContents(next);
    }

    public TrayContents rotate() {
        if (items.size() <= 1) {
            return this;
        }
        List<ItemStack> next = new ArrayList<>(items);
        Collections.rotate(next, -1);
        return new TrayContents(next);
    }

    public ListTag toTag() {
        ListTag list = new ListTag();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                list.add(stack.save(new CompoundTag()));
            }
        }
        return list;
    }

    public static TrayContents fromTag(ListTag list) {
        if (list.isEmpty()) {
            return EMPTY;
        }
        List<ItemStack> parsed = new ArrayList<>(MAX_CAPACITY);
        for (int i = 0; i < list.size() && parsed.size() < MAX_CAPACITY; i++) {
            Tag entry = list.get(i);
            if (entry instanceof CompoundTag compound) {
                ItemStack stack = ItemStack.of(compound);
                if (!stack.isEmpty()) {
                    parsed.add(stack);
                }
            }
        }
        return new TrayContents(parsed);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TrayContents other) || this.items.size() != other.items.size()) {
            return false;
        }
        for (int i = 0; i < this.items.size(); i++) {
            if (!ItemStack.matches(this.items.get(i), other.items.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (ItemStack stack : this.items) {
            result = 31 * result + stack.getItem().hashCode();
        }
        return result;
    }
}
