package com.gildedtavern.compat.emi;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.recipe.CuttingBoardRecipe;
import com.gildedtavern.recipe.KegRecipe;
import com.gildedtavern.recipe.StoveRecipe;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModRecipes;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EmiEntrypoint
public class GildedTavernEmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory CUTTING_CATEGORY = new EmiRecipeCategory(
            new ResourceLocation(GildedTavernMod.MOD_ID, "cutting"),
            EmiStack.of(ModItems.CUTTING_BOARD.get())
    );
    public static final EmiRecipeCategory STOVE_CATEGORY = new EmiRecipeCategory(
            new ResourceLocation(GildedTavernMod.MOD_ID, "stove_cooking"),
            EmiStack.of(ModItems.STOVE.get())
    );
    public static final EmiRecipeCategory KEG_CATEGORY = new EmiRecipeCategory(
            new ResourceLocation(GildedTavernMod.MOD_ID, "keg_brewing"),
            EmiStack.of(ModItems.KEG.get())
    );

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(CUTTING_CATEGORY);
        registry.addCategory(STOVE_CATEGORY);
        registry.addCategory(KEG_CATEGORY);

        registry.addWorkstation(CUTTING_CATEGORY, EmiStack.of(ModItems.CUTTING_BOARD.get()));
        registry.addWorkstation(CUTTING_CATEGORY, EmiStack.of(ModItems.KITCHEN_KNIFE.get()));
        registry.addWorkstation(STOVE_CATEGORY, EmiStack.of(ModItems.STOVE.get()));
        registry.addWorkstation(KEG_CATEGORY, EmiStack.of(ModItems.KEG.get()));

        RecipeManager manager = registry.getRecipeManager();
        for (CuttingBoardRecipe recipe : manager.getAllRecipesFor(ModRecipes.CUTTING_TYPE.get())) {
            registry.addRecipe(new CuttingEmiRecipe(recipe));
        }
        for (StoveRecipe recipe : manager.getAllRecipesFor(ModRecipes.STOVE_TYPE.get())) {
            registry.addRecipe(new StoveEmiRecipe(recipe));
        }
        for (KegRecipe recipe : manager.getAllRecipesFor(ModRecipes.KEG_TYPE.get())) {
            registry.addRecipe(new KegEmiRecipe(recipe));
        }
    }

    private record CuttingEmiRecipe(CuttingBoardRecipe recipe) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return CUTTING_CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(EmiIngredient.of(recipe.ingredient()));
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(recipe.result()));
        }

        @Override
        public int getDisplayWidth() {
            return 120;
        }

        @Override
        public int getDisplayHeight() {
            return 38;
        }

        @Override
        public @Nullable Recipe<?> getBackingRecipe() {
            return recipe;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(EmiIngredient.of(recipe.ingredient()), 8, 10);
            widgets.addText(Component.translatable("screen.gilded_tavern.recipe.cutting", recipe.chops()),
                    34, 15, 0x404040, false);
            widgets.addSlot(EmiStack.of(recipe.result()), 92, 10).recipeContext(this);
        }
    }

    private record StoveEmiRecipe(StoveRecipe recipe) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return STOVE_CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(EmiIngredient.of(recipe.ingredient()));
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(recipe.result()));
        }

        @Override
        public int getDisplayWidth() {
            return 136;
        }

        @Override
        public int getDisplayHeight() {
            return 38;
        }

        @Override
        public @Nullable Recipe<?> getBackingRecipe() {
            return recipe;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(EmiIngredient.of(recipe.ingredient()), 8, 10);
            widgets.addText(Component.translatable("compat.gilded_tavern.cook_burn",
                            recipe.cookTime() / 20, recipe.burnTime() / 20),
                    32, 15, 0x404040, false);
            widgets.addSlot(EmiStack.of(recipe.result()), 108, 10).recipeContext(this);
        }
    }

    private record KegEmiRecipe(KegRecipe recipe) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return KEG_CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return recipe.ingredients().stream().map(EmiIngredient::of).toList();
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(recipe.result()));
        }

        @Override
        public int getDisplayWidth() {
            return 146;
        }

        @Override
        public int getDisplayHeight() {
            return 38;
        }

        @Override
        public @Nullable Recipe<?> getBackingRecipe() {
            return recipe;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            List<EmiIngredient> inputs = getInputs();
            for (int i = 0; i < inputs.size(); i++) {
                widgets.addSlot(inputs.get(i), 6 + i * 18, 10);
            }
            widgets.addText(Component.translatable("compat.gilded_tavern.brew_servings",
                            recipe.brewTime() / 20, recipe.servings()),
                    64, 15, 0x404040, false);
            widgets.addSlot(EmiStack.of(recipe.result()), 120, 10).recipeContext(this);
        }
    }
}
