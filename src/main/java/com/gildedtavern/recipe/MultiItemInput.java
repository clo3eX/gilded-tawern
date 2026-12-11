package com.gildedtavern.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.Arrays;
import java.util.List;

public record MultiItemInput(List<ItemStack> items) implements RecipeInput {
    public MultiItemInput(ItemStack... stacks) {
        this(Arrays.asList(stacks));
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < items.size() ? items.get(index) : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return items.size();
    }
}
