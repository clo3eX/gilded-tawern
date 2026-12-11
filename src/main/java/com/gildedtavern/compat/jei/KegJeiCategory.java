package com.gildedtavern.compat.jei;

import com.gildedtavern.recipe.KegRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class KegJeiCategory implements IRecipeCategory<KegRecipe> {
    private final IDrawable icon;

    public KegJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.KEG.get()));
    }

    @Override
    public RecipeType<KegRecipe> getRecipeType() {
        return GildedTavernJeiPlugin.KEG_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.gilded_tavern.keg");
    }

    @Override
    public int getWidth() {
        return 148;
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
    public void setRecipe(IRecipeLayoutBuilder builder, KegRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.ingredients();
        for (int i = 0; i < ingredients.size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + i * 18, 12).addIngredients(ingredients.get(i));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 120, 12).addItemStack(recipe.result());
    }

    @Override
    public void draw(KegRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Component text = Component.translatable("compat.gilded_tavern.brew_servings",
                recipe.brewTime() / 20, recipe.servings());
        guiGraphics.drawString(Minecraft.getInstance().font, text, 66, 16, 0xFF404040, false);
    }
}
