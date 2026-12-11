package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.recipe.CuttingBoardRecipe;
import com.gildedtavern.recipe.KegRecipe;
import com.gildedtavern.recipe.StoveRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, GildedTavernMod.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, GildedTavernMod.MOD_ID);

    public static final RegistryObject<RecipeSerializer<CuttingBoardRecipe>> CUTTING_SERIALIZER =
            SERIALIZERS.register("cutting", CuttingBoardRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<StoveRecipe>> STOVE_SERIALIZER =
            SERIALIZERS.register("stove_cooking", StoveRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<KegRecipe>> KEG_SERIALIZER =
            SERIALIZERS.register("keg_brewing", KegRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<CuttingBoardRecipe>> CUTTING_TYPE =
            TYPES.register("cutting", () -> RecipeType.simple(new ResourceLocation(GildedTavernMod.MOD_ID, "cutting")));
    public static final RegistryObject<RecipeType<StoveRecipe>> STOVE_TYPE =
            TYPES.register("stove_cooking", () -> RecipeType.simple(new ResourceLocation(GildedTavernMod.MOD_ID, "stove_cooking")));
    public static final RegistryObject<RecipeType<KegRecipe>> KEG_TYPE =
            TYPES.register("keg_brewing", () -> RecipeType.simple(new ResourceLocation(GildedTavernMod.MOD_ID, "keg_brewing")));

    private ModRecipes() {
    }
}
