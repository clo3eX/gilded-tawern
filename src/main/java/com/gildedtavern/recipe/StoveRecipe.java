package com.gildedtavern.recipe;

import com.gildedtavern.registry.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record StoveRecipe(Ingredient ingredient, ItemStack result, int cookTime, int burnTime) implements Recipe<SingleItemInput> {
    @Override
    public boolean matches(SingleItemInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleItemInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(ingredient);
        return list;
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
        public static final MapCodec<StoveRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(StoveRecipe::ingredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(StoveRecipe::result),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("cook_time", 200).forGetter(StoveRecipe::cookTime),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("burn_time", 300).forGetter(StoveRecipe::burnTime)
        ).apply(instance, StoveRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, StoveRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, StoveRecipe::ingredient,
                ItemStack.STREAM_CODEC, StoveRecipe::result,
                ByteBufCodecs.VAR_INT, StoveRecipe::cookTime,
                ByteBufCodecs.VAR_INT, StoveRecipe::burnTime,
                StoveRecipe::new
        );

        @Override
        public MapCodec<StoveRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StoveRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
