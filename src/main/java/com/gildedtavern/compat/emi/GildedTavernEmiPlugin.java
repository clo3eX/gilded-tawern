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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EmiEntrypoint
public class GildedTavernEmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory CUTTING_CATEGORY = new EmiRecipeCategory(
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "cutting"),
            EmiStack.of(ModItems.CUTTING_BOARD.get())
    );
    public static final EmiRecipeCategory STOVE_CATEGORY = new EmiRecipeCategory(
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "stove_cooking"),
            EmiStack.of(ModItems.STOVE.get())
    );
    public static final EmiRecipeCategory KEG_CATEGORY = new EmiRecipeCategory(
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "keg_brewing"),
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
        for (RecipeHolder<CuttingBoardRecipe> holder : manager.getAllRecipesFor(ModRecipes.CUTTING_TYPE.get())) {
            registry.addRecipe(new CuttingEmiRecipe(holder));
        }
        for (RecipeHolder<StoveRecipe> holder : manager.getAllRecipesFor(ModRecipes.STOVE_TYPE.get())) {
            registry.addRecipe(new StoveEmiRecipe(holder));
        }
        for (RecipeHolder<KegRecipe> holder : manager.getAllRecipesFor(ModRecipes.KEG_TYPE.get())) {
            registry.addRecipe(new KegEmiRecipe(holder));
        }
    }

    private record CuttingEmiRecipe(RecipeHolder<CuttingBoardRecipe> holder) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return CUTTING_CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return holder.id();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(EmiIngredient.of(holder.value().ingredient()));
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(holder.value().result()));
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
        public @Nullable RecipeHolder<?> getBackingRecipe() {
            return holder;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(EmiIngredient.of(holder.value().ingredient()), 8, 10);
            widgets.addText(Component.translatable("screen.gilded_tavern.recipe.cutting", holder.value().chops()),
                    34, 15, 0x404040, false);
            widgets.addSlot(EmiStack.of(holder.value().result()), 92, 10).recipeContext(this);
        }
    }

    private record StoveEmiRecipe(RecipeHolder<StoveRecipe> holder) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return STOVE_CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return holder.id();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(EmiIngredient.of(holder.value().ingredient()));
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(holder.value().result()));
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
        public @Nullable RecipeHolder<?> getBackingRecipe() {
            return holder;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(EmiIngredient.of(holder.value().ingredient()), 8, 10);
            widgets.addText(Component.translatable("compat.gilded_tavern.cook_burn",
                            holder.value().cookTime() / 20, holder.value().burnTime() / 20),
                    32, 15, 0x404040, false);
            widgets.addSlot(EmiStack.of(holder.value().result()), 108, 10).recipeContext(this);
        }
    }

    private record KegEmiRecipe(RecipeHolder<KegRecipe> holder) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return KEG_CATEGORY;
        }

        @Override
        public ResourceLocation getId() {
            return holder.id();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return holder.value().ingredients().stream().map(EmiIngredient::of).toList();
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(holder.value().result()));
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
        public @Nullable RecipeHolder<?> getBackingRecipe() {
            return holder;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            List<EmiIngredient> inputs = getInputs();
            for (int i = 0; i < inputs.size(); i++) {
                widgets.addSlot(inputs.get(i), 6 + i * 18, 10);
            }
            widgets.addText(Component.translatable("compat.gilded_tavern.brew_servings",
                            holder.value().brewTime() / 20, holder.value().servings()),
                    64, 15, 0x404040, false);
            widgets.addSlot(EmiStack.of(holder.value().result()), 120, 10).recipeContext(this);
        }
    }
}
