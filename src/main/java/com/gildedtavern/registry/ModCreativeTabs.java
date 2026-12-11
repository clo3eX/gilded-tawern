package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GildedTavernMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> GILDED_TAVERN_TAB =
            CREATIVE_TABS.register("gilded_tavern", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gilded_tavern"))
                    .icon(() -> new ItemStack(ModItems.TAVERN_SIGN.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.TAVERN_SIGN.get());
                        output.accept(ModItems.DINING_TABLE.get());
                        output.accept(ModItems.CUTTING_BOARD.get());
                        output.accept(ModItems.STOVE.get());
                        output.accept(ModItems.KEG.get());
                        output.accept(ModItems.DISH_WASHER.get());
                        output.accept(ModItems.TAVERN_THRESHOLD.get());
                        output.accept(ModItems.MENU_BOARD.get());

                        output.accept(ModItems.TAVERN_COIN.get());
                        output.accept(ModItems.KITCHEN_KNIFE.get());
                        output.accept(ModItems.SERVING_TRAY.get());
                        output.accept(ModItems.GOLDEN_SERVING_TRAY.get());
                        output.accept(ModItems.COPPER_BUSBOY_KEY.get());
                        output.accept(ModItems.CLEAN_PLATE.get());
                        output.accept(ModItems.DIRTY_PLATE.get());
                        output.accept(ModItems.EMPTY_MUG.get());
                        output.accept(ModItems.BURNT_SLAG.get());

                        output.accept(ModItems.SLICED_POTATO.get());
                        output.accept(ModItems.SLICED_BEEF.get());
                        output.accept(ModItems.SLICED_PORKCHOP.get());
                        output.accept(ModItems.CHOPPED_MUSHROOMS.get());
                        output.accept(ModItems.SLICED_SALMON.get());
                        output.accept(ModItems.SLICED_CHICKEN.get());
                        output.accept(ModItems.CHOPPED_MUTTON.get());
                        output.accept(ModItems.NETHER_SPICE_MIX.get());
                        output.accept(ModItems.CHOPPED_CHORUS.get());
                        output.accept(ModItems.GOLDEN_VEGGIE_MEDLEY.get());
                        output.accept(ModItems.BLAZE_STEAK_CUT.get());
                        output.accept(ModItems.MINERS_ROOT_MIX.get());
                        output.accept(ModItems.SLICED_GOLDEN_APPLE.get());

                        output.accept(ModItems.ROASTED_POTATOES.get());
                        output.accept(ModItems.HERBED_STEAK.get());
                        output.accept(ModItems.CRISPY_BACON_PLATTER.get());
                        output.accept(ModItems.GOLDEN_MUSHROOM_SOUP.get());
                        output.accept(ModItems.SEARED_SALMON_FILLET.get());
                        output.accept(ModItems.GLAZED_CHICKEN_SKEWER.get());
                        output.accept(ModItems.TAVERN_SHEPHERDS_PIE.get());
                        output.accept(ModItems.SPICY_NETHER_STEW.get());
                        output.accept(ModItems.ENDER_PUDDING.get());
                        output.accept(ModItems.ROYAL_GILDED_FEAST.get());
                        output.accept(ModItems.BLAZE_SEARED_STEAK.get());
                        output.accept(ModItems.MINERS_ROAST.get());
                        output.accept(ModItems.GOLDEN_APPLE_PIE.get());

                        output.accept(ModItems.BERRY_MORS.get());
                        output.accept(ModItems.GOLDEN_MEAD.get());
                        output.accept(ModItems.AMBER_ALE.get());
                        output.accept(ModItems.CRIMSON_MULLED_WINE.get());
                        output.accept(ModItems.DRAGON_BREATH_ALE.get());
                        output.accept(ModItems.BERRY_HONEY_CIDER.get());
                        output.accept(ModItems.DWARVEN_STOUT.get());

                        output.accept(ModItems.TAVERN_PATRON_SPAWN_EGG.get());
                        output.accept(ModItems.COPPER_BUSBOY_SPAWN_EGG.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
