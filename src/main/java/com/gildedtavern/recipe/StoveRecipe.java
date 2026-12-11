package com.gildedtavern.recipe;

import com.gildedtavern.registry.ModRecipes;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record StoveRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, int cookTime, int burnTime)
        implements Recipe<SingleItemInput> {
    @Override
    public boolean matches(SingleItemInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleItemInput input, RegistryAccess registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(ingredient);
        return list;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STOVE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.STOVE_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<StoveRecipe> {
        @Override
        public StoveRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"));
            ItemStack result = CuttingBoardRecipe.parseResult(json);
            int cookTime = Math.max(1, GsonHelper.getAsInt(json, "cook_time", 200));
            int burnTime = Math.max(cookTime, GsonHelper.getAsInt(json, "burn_time", 300));
            return new StoveRecipe(recipeId, ingredient, result, cookTime, burnTime);
        }

        @Nullable
        @Override
        public StoveRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buf) {
            Ingredient ingredient = Ingredient.fromNetwork(buf);
            ItemStack result = buf.readItem();
            int cookTime = buf.readVarInt();
            int burnTime = buf.readVarInt();
            return new StoveRecipe(recipeId, ingredient, result, cookTime, burnTime);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, StoveRecipe recipe) {
            recipe.ingredient().toNetwork(buf);
            buf.writeItem(recipe.result());
            buf.writeVarInt(recipe.cookTime());
            buf.writeVarInt(recipe.burnTime());
        }
    }
}
