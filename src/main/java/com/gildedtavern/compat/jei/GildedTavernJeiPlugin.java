package com.gildedtavern.compat.jei;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.recipe.CuttingBoardRecipe;
import com.gildedtavern.recipe.KegRecipe;
import com.gildedtavern.recipe.StoveRecipe;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

@JeiPlugin
public class GildedTavernJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "jei_plugin");

    public static final RecipeType<CuttingBoardRecipe> CUTTING_TYPE =
            RecipeType.create(GildedTavernMod.MOD_ID, "cutting", CuttingBoardRecipe.class);
    public static final RecipeType<StoveRecipe> STOVE_TYPE =
            RecipeType.create(GildedTavernMod.MOD_ID, "stove_cooking", StoveRecipe.class);
    public static final RecipeType<KegRecipe> KEG_TYPE =
            RecipeType.create(GildedTavernMod.MOD_ID, "keg_brewing", KegRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new CuttingBoardJeiCategory(guiHelper),
                new StoveJeiCategory(guiHelper),
                new KegJeiCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        RecipeManager manager = mc.level.getRecipeManager();
        registration.addRecipes(CUTTING_TYPE,
                manager.getAllRecipesFor(ModRecipes.CUTTING_TYPE.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(STOVE_TYPE,
                manager.getAllRecipesFor(ModRecipes.STOVE_TYPE.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(KEG_TYPE,
                manager.getAllRecipesFor(ModRecipes.KEG_TYPE.get()).stream().map(RecipeHolder::value).toList());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.CUTTING_BOARD.get()), CUTTING_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.KITCHEN_KNIFE.get()), CUTTING_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.STOVE.get()), STOVE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.KEG.get()), KEG_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.EMPTY_MUG.get()), KEG_TYPE);
    }
}
