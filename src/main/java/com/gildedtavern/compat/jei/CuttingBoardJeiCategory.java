package com.gildedtavern.compat.jei;

import com.gildedtavern.recipe.CuttingBoardRecipe;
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

public class CuttingBoardJeiCategory implements IRecipeCategory<CuttingBoardRecipe> {
    private final IDrawable icon;

    public CuttingBoardJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.CUTTING_BOARD.get()));
    }

    @Override
    public RecipeType<CuttingBoardRecipe> getRecipeType() {
        return GildedTavernJeiPlugin.CUTTING_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.gilded_tavern.cutting_board");
    }

    @Override
    public int getWidth() {
        return 120;
    }

    @Override
    public int getHeight() {
        return 42;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CuttingBoardRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 12).addIngredients(recipe.ingredient());
        builder.addSlot(RecipeIngredientRole.CATALYST, 42, 4).addItemStack(new ItemStack(ModItems.KITCHEN_KNIFE.get()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 12).addItemStack(recipe.result());
    }

    @Override
    public void draw(CuttingBoardRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Component text = Component.translatable("screen.gilded_tavern.recipe.cutting", recipe.chops());
        guiGraphics.drawString(Minecraft.getInstance().font, text, 38, 28, 0xFF404040, false);
    }
}
