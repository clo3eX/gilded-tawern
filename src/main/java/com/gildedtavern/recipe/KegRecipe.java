package com.gildedtavern.recipe;

import com.gildedtavern.registry.ModRecipes;
import com.mojang.serialization.DataResult;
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

import java.util.ArrayList;
import java.util.List;

public record KegRecipe(NonNullList<Ingredient> ingredients, ItemStack result, int brewTime, int servings) implements Recipe<MultiItemInput> {
    @Override
    public boolean matches(MultiItemInput input, Level level) {
        List<ItemStack> nonEmpty = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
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
    public ItemStack assemble(MultiItemInput input, HolderLookup.Provider registries) {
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
        return ingredients;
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
        public static final MapCodec<KegRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.listOf().flatXmap(list -> {
                    if (list.isEmpty() || list.size() > 3) {
                        return DataResult.error(() -> "Keg recipe must have between 1 and 3 ingredients");
                    }
                    NonNullList<Ingredient> nonNull = NonNullList.create();
                    nonNull.addAll(list);
                    return DataResult.success(nonNull);
                }, list -> DataResult.success(List.copyOf(list))).fieldOf("ingredients").forGetter(KegRecipe::ingredients),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(KegRecipe::result),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("brew_time", 360).forGetter(KegRecipe::brewTime),
                ExtraCodecs.intRange(1, 16).optionalFieldOf("servings", 4).forGetter(KegRecipe::servings)
        ).apply(instance, KegRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, KegRecipe> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public KegRecipe decode(RegistryFriendlyByteBuf buf) {
                int count = ByteBufCodecs.VAR_INT.decode(buf);
                NonNullList<Ingredient> ingredients = NonNullList.withSize(count, Ingredient.EMPTY);
                for (int i = 0; i < count; i++) {
                    ingredients.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
                }
                ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
                int brewTime = ByteBufCodecs.VAR_INT.decode(buf);
                int servings = ByteBufCodecs.VAR_INT.decode(buf);
                return new KegRecipe(ingredients, result, brewTime, servings);
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, KegRecipe recipe) {
                ByteBufCodecs.VAR_INT.encode(buf, recipe.ingredients().size());
                for (Ingredient ingredient : recipe.ingredients()) {
                    Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
                }
                ItemStack.STREAM_CODEC.encode(buf, recipe.result());
                ByteBufCodecs.VAR_INT.encode(buf, recipe.brewTime());
                ByteBufCodecs.VAR_INT.encode(buf, recipe.servings());
            }
        };

        @Override
        public MapCodec<KegRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KegRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
