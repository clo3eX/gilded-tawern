package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.recipe.CuttingBoardRecipe;
import com.gildedtavern.recipe.KegRecipe;
import com.gildedtavern.recipe.StoveRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, GildedTavernMod.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, GildedTavernMod.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CuttingBoardRecipe>> CUTTING_SERIALIZER =
            SERIALIZERS.register("cutting", CuttingBoardRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StoveRecipe>> STOVE_SERIALIZER =
            SERIALIZERS.register("stove_cooking", StoveRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<KegRecipe>> KEG_SERIALIZER =
            SERIALIZERS.register("keg_brewing", KegRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CuttingBoardRecipe>> CUTTING_TYPE =
            TYPES.register("cutting", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "cutting")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<StoveRecipe>> STOVE_TYPE =
            TYPES.register("stove_cooking", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "stove_cooking")));
    public static final DeferredHolder<RecipeType<?>, RecipeType<KegRecipe>> KEG_TYPE =
            TYPES.register("keg_brewing", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "keg_brewing")));

    private ModRecipes() {
    }
}
