package com.gildedtavern.recipe;

import com.gildedtavern.registry.ModRecipes;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

public record CuttingBoardRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, int chops)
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
        return ModRecipes.CUTTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CUTTING_TYPE.get();
    }

    static ItemStack parseResult(JsonObject json) {
        JsonObject resultObj = GsonHelper.getAsJsonObject(json, "result");
        String itemKey = resultObj.has("item")
                ? GsonHelper.getAsString(resultObj, "item")
                : GsonHelper.getAsString(resultObj, "id");
        ResourceLocation itemId = ResourceLocation.tryParse(itemKey);
        if (itemId == null) {
            throw new JsonSyntaxException("Invalid result item id: " + itemKey);
        }
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null || item == Items.AIR) {
            throw new JsonSyntaxException("Unknown result item: " + itemId);
        }
        int count = GsonHelper.getAsInt(resultObj, "count", 1);
        return new ItemStack(item, Math.max(1, count));
    }

    public static final class Serializer implements RecipeSerializer<CuttingBoardRecipe> {
        @Override
        public CuttingBoardRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"));
            ItemStack result = parseResult(json);
            int chops = Mth.clamp(GsonHelper.getAsInt(json, "chops", 4), 1, 16);
            return new CuttingBoardRecipe(recipeId, ingredient, result, chops);
        }

        @Nullable
        @Override
        public CuttingBoardRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buf) {
            Ingredient ingredient = Ingredient.fromNetwork(buf);
            ItemStack result = buf.readItem();
            int chops = buf.readVarInt();
            return new CuttingBoardRecipe(recipeId, ingredient, result, chops);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, CuttingBoardRecipe recipe) {
            recipe.ingredient().toNetwork(buf);
            buf.writeItem(recipe.result());
            buf.writeVarInt(recipe.chops());
        }
    }
}
