package com.gildedtavern.recipe;

import com.gildedtavern.registry.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record KegRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result, int brewTime, int servings)
        implements Recipe<MultiItemInput> {
    @Override
    public boolean matches(MultiItemInput input, Level level) {
        List<ItemStack> nonEmpty = new ArrayList<>();
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                nonEmpty.add(stack);
            }
        }
        if (nonEmpty.size() != ingredients.size()) {
            return false;
        }
        return matchRecursive(0, nonEmpty, new boolean[nonEmpty.size()]);
    }

    private boolean matchRecursive(int ingredientIdx, List<ItemStack> stacks, boolean[] used) {
        if (ingredientIdx == ingredients.size()) {
            return true;
        }
        Ingredient ingredient = ingredients.get(ingredientIdx);
        for (int i = 0; i < stacks.size(); i++) {
            if (!used[i] && ingredient.test(stacks.get(i))) {
                used[i] = true;
                if (matchRecursive(ingredientIdx + 1, stacks, used)) {
                    return true;
                }
                used[i] = false;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(MultiItemInput input, RegistryAccess registries) {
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
        return ingredients;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.KEG_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.KEG_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<KegRecipe> {
        @Override
        public KegRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            JsonArray arr = GsonHelper.getAsJsonArray(json, "ingredients");
            if (arr.isEmpty() || arr.size() > 3) {
                throw new JsonParseException("Keg recipe must have between 1 and 3 ingredients");
            }
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (JsonElement element : arr) {
                ingredients.add(Ingredient.fromJson(element));
            }
            ItemStack result = CuttingBoardRecipe.parseResult(json);
            int brewTime = Math.max(1, GsonHelper.getAsInt(json, "brew_time", 360));
            int servings = Mth.clamp(GsonHelper.getAsInt(json, "servings", 4), 1, 16);
            return new KegRecipe(recipeId, ingredients, result, brewTime, servings);
        }

        @Nullable
        @Override
        public KegRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(count, Ingredient.EMPTY);
            for (int i = 0; i < count; i++) {
                ingredients.set(i, Ingredient.fromNetwork(buf));
            }
            ItemStack result = buf.readItem();
            int brewTime = buf.readVarInt();
            int servings = buf.readVarInt();
            return new KegRecipe(recipeId, ingredients, result, brewTime, servings);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, KegRecipe recipe) {
            buf.writeVarInt(recipe.ingredients().size());
            for (Ingredient ingredient : recipe.ingredients()) {
                ingredient.toNetwork(buf);
            }
            buf.writeItem(recipe.result());
            buf.writeVarInt(recipe.brewTime());
            buf.writeVarInt(recipe.servings());
        }
    }
}
