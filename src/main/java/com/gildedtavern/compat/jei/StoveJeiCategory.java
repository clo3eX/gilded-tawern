package com.gildedtavern.compat.jei;

import com.gildedtavern.recipe.StoveRecipe;
import com.gildedtavern.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class StoveJeiCategory implements IRecipeCategory<StoveRecipe> {
    private final IDrawable icon;

    public StoveJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.STOVE.get()));
    }

    @Override
    public RecipeType<StoveRecipe> getRecipeType() {
        return GildedTavernJeiPlugin.STOVE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.gilded_tavern.stove");
    }

    @Override
    public int getWidth() {
        return 140;
    }

    @Override
    public int getHeight() {
        return 46;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, StoveRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 14).addIngredients(recipe.ingredient());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 14).addItemStack(recipe.result());
    }

    @Override
    public void draw(StoveRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Component cookText = Component.translatable("compat.gilded_tavern.cook_burn",
                recipe.cookTime() / 20, recipe.burnTime() / 20);
        guiGraphics.drawString(Minecraft.getInstance().font, cookText, 36, 18, 0xFF404040, false);
    }
}
