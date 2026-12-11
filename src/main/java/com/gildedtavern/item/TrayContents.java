package com.gildedtavern.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record TrayContents(List<ItemStack> items) {
    public static final int MAX_CAPACITY = 5;
    public static final TrayContents EMPTY = new TrayContents(List.of());

    public static final Codec<TrayContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.STRICT_CODEC.listOf().fieldOf("items").forGetter(TrayContents::items)
    ).apply(instance, TrayContents::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrayContents> STREAM_CODEC =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_CAPACITY)).map(TrayContents::new, TrayContents::items);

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

    public boolean isFull(int capacity) {
        return items.size() >= Math.min(MAX_CAPACITY, Math.max(1, capacity));
    }

    public boolean isFull() {
        return items.size() >= MAX_CAPACITY;
    }

    public int size() {
        return items.size();
    }

    public TrayContents addItem(ItemStack stack, int capacity) {
        if (isFull(capacity) || stack.isEmpty()) {
            return this;
        }
        List<ItemStack> next = new ArrayList<>(items);
        next.add(stack.copyWithCount(1));
        return new TrayContents(next);
    }

    public TrayContents addItem(ItemStack stack) {
        return addItem(stack, MAX_CAPACITY);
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TrayContents other)) {
            return false;
        }
        return ItemStack.listMatches(this.items, other.items);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashStackList(this.items);
    }
}
