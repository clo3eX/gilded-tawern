package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.item.BurntSlagItem;
import com.gildedtavern.item.CopperBusboyKeyItem;
import com.gildedtavern.item.DirtyPlateItem;
import com.gildedtavern.item.EmptyMugItem;
import com.gildedtavern.item.KitchenKnifeItem;
import com.gildedtavern.item.ServingTrayItem;
import com.gildedtavern.item.TavernCoinItem;
import com.gildedtavern.item.TavernConsumableItem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GildedTavernMod.MOD_ID);

    public static final RegistryObject<Item> TAVERN_SIGN = ITEMS.register("tavern_sign",
            () -> new BlockItem(ModBlocks.TAVERN_SIGN.get(), new Item.Properties()));
    public static final RegistryObject<Item> DINING_TABLE = ITEMS.register("dining_table",
            () -> new BlockItem(ModBlocks.DINING_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CUTTING_BOARD = ITEMS.register("cutting_board",
            () -> new BlockItem(ModBlocks.CUTTING_BOARD.get(), new Item.Properties()));
    public static final RegistryObject<Item> STOVE = ITEMS.register("stove",
            () -> new BlockItem(ModBlocks.STOVE.get(), new Item.Properties()));
    public static final RegistryObject<Item> KEG = ITEMS.register("keg",
            () -> new BlockItem(ModBlocks.KEG.get(), new Item.Properties()));
    public static final RegistryObject<Item> DISH_WASHER = ITEMS.register("dish_washer",
            () -> new BlockItem(ModBlocks.DISH_WASHER.get(), new Item.Properties()));
    public static final RegistryObject<Item> TAVERN_THRESHOLD = ITEMS.register("tavern_threshold",
            () -> new BlockItem(ModBlocks.TAVERN_THRESHOLD.get(), new Item.Properties()));
    public static final RegistryObject<Item> MENU_BOARD = ITEMS.register("menu_board",
            () -> new BlockItem(ModBlocks.MENU_BOARD.get(), new Item.Properties()));

    public static final RegistryObject<Item> TAVERN_COIN = ITEMS.register("tavern_coin",
            () -> new TavernCoinItem(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> KITCHEN_KNIFE = ITEMS.register("kitchen_knife",
            () -> new KitchenKnifeItem(new Item.Properties().stacksTo(1).durability(256)));
    public static final RegistryObject<Item> CLEAN_PLATE = ITEMS.register("clean_plate",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> DIRTY_PLATE = ITEMS.register("dirty_plate",
            () -> new DirtyPlateItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> EMPTY_MUG = ITEMS.register("empty_mug",
            () -> new EmptyMugItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> BURNT_SLAG = ITEMS.register("burnt_slag",
            () -> new BurntSlagItem(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SERVING_TRAY = ITEMS.register("serving_tray",
            () -> new ServingTrayItem(new Item.Properties().stacksTo(1), 3));
    public static final RegistryObject<Item> GOLDEN_SERVING_TRAY = ITEMS.register("golden_serving_tray",
            () -> new ServingTrayItem(new Item.Properties().stacksTo(1), 5));
    public static final RegistryObject<Item> COPPER_BUSBOY_KEY = ITEMS.register("copper_busboy_key",
            () -> new CopperBusboyKeyItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> SLICED_POTATO = ITEMS.register("sliced_potato",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SLICED_BEEF = ITEMS.register("sliced_beef",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SLICED_PORKCHOP = ITEMS.register("sliced_porkchop",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> CHOPPED_MUSHROOMS = ITEMS.register("chopped_mushrooms",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SLICED_SALMON = ITEMS.register("sliced_salmon",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SLICED_CHICKEN = ITEMS.register("sliced_chicken",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> CHOPPED_MUTTON = ITEMS.register("chopped_mutton",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> NETHER_SPICE_MIX = ITEMS.register("nether_spice_mix",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> CHOPPED_CHORUS = ITEMS.register("chopped_chorus",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> GOLDEN_VEGGIE_MEDLEY = ITEMS.register("golden_veggie_medley",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> BLAZE_STEAK_CUT = ITEMS.register("blaze_steak_cut",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MINERS_ROOT_MIX = ITEMS.register("miners_root_mix",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SLICED_GOLDEN_APPLE = ITEMS.register("sliced_golden_apple",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ROASTED_POTATOES = registerDish("roasted_potatoes",
            6, 0.6F, 2, List.of());
    public static final RegistryObject<Item> HERBED_STEAK = registerDish("herbed_steak",
            9, 0.8F, 5, List.of(effect(MobEffects.DAMAGE_BOOST, 600, 0)));
    public static final RegistryObject<Item> CRISPY_BACON_PLATTER = registerDish("crispy_bacon_platter",
            9, 0.8F, 5, List.of(effect(MobEffects.REGENERATION, 200, 0)));
    public static final RegistryObject<Item> GOLDEN_MUSHROOM_SOUP = registerDish("golden_mushroom_soup",
            7, 0.7F, 4, List.of(effect(MobEffects.NIGHT_VISION, 1200, 0)));
    public static final RegistryObject<Item> SEARED_SALMON_FILLET = registerDish("seared_salmon_fillet",
            8, 0.75F, 4, List.of(effect(MobEffects.WATER_BREATHING, 900, 0)));
    public static final RegistryObject<Item> GLAZED_CHICKEN_SKEWER = registerDish("glazed_chicken_skewer",
            7, 0.65F, 3, List.of(effect(MobEffects.MOVEMENT_SPEED, 600, 0)));
    public static final RegistryObject<Item> TAVERN_SHEPHERDS_PIE = registerDish("tavern_shepherds_pie",
            10, 0.85F, 6, List.of(effect(MobEffects.ABSORPTION, 1200, 0)));
    public static final RegistryObject<Item> SPICY_NETHER_STEW = registerDish("spicy_nether_stew",
            8, 0.75F, 7, List.of(effect(MobEffects.FIRE_RESISTANCE, 1800, 0)));
    public static final RegistryObject<Item> ENDER_PUDDING = registerDish("ender_pudding",
            8, 0.7F, 8, List.of(effect(MobEffects.SLOW_FALLING, 600, 0)));
    public static final RegistryObject<Item> ROYAL_GILDED_FEAST = registerDish("royal_gilded_feast",
            12, 1.0F, 12, List.of(
                    effect(MobEffects.REGENERATION, 400, 1),
                    effect(MobEffects.ABSORPTION, 2400, 1)));
    public static final RegistryObject<Item> BLAZE_SEARED_STEAK = registerDish("blaze_seared_steak",
            10, 0.9F, 9, List.of(
                    effect(MobEffects.DAMAGE_BOOST, 900, 1),
                    effect(MobEffects.FIRE_RESISTANCE, 1200, 0)));
    public static final RegistryObject<Item> MINERS_ROAST = registerDish("miners_roast",
            10, 0.85F, 8, List.of(
                    effect(MobEffects.DIG_SPEED, 1200, 1),
                    effect(MobEffects.NIGHT_VISION, 1200, 0)));
    public static final RegistryObject<Item> GOLDEN_APPLE_PIE = registerDish("golden_apple_pie",
            11, 0.9F, 10, List.of(
                    effect(MobEffects.REGENERATION, 300, 1),
                    effect(MobEffects.ABSORPTION, 1800, 0)));

    public static final RegistryObject<Item> BERRY_MORS = registerDrink("berry_mors",
            3, 0.4F, 2, List.of(effect(MobEffects.MOVEMENT_SPEED, 400, 0)));
    public static final RegistryObject<Item> GOLDEN_MEAD = registerDrink("golden_mead",
            4, 0.5F, 4, List.of(effect(MobEffects.REGENERATION, 240, 0)));
    public static final RegistryObject<Item> AMBER_ALE = registerDrink("amber_ale",
            4, 0.5F, 3, List.of(effect(MobEffects.DAMAGE_RESISTANCE, 600, 0)));
    public static final RegistryObject<Item> CRIMSON_MULLED_WINE = registerDrink("crimson_mulled_wine",
            5, 0.6F, 6, List.of(
                    effect(MobEffects.FIRE_RESISTANCE, 1200, 0),
                    effect(MobEffects.DAMAGE_BOOST, 600, 0)));
    public static final RegistryObject<Item> DRAGON_BREATH_ALE = registerDrink("dragon_breath_ale",
            5, 0.65F, 8, List.of(
                    effect(MobEffects.DAMAGE_BOOST, 900, 0),
                    effect(MobEffects.NIGHT_VISION, 1800, 0)));
    public static final RegistryObject<Item> BERRY_HONEY_CIDER = registerDrink("berry_honey_cider",
            4, 0.55F, 5, List.of(
                    effect(MobEffects.MOVEMENT_SPEED, 800, 1),
                    effect(MobEffects.REGENERATION, 160, 0)));
    public static final RegistryObject<Item> DWARVEN_STOUT = registerDrink("dwarven_stout",
            6, 0.7F, 7, List.of(
                    effect(MobEffects.DAMAGE_RESISTANCE, 1200, 1),
                    effect(MobEffects.DIG_SPEED, 900, 0)));

    public static final RegistryObject<Item> TAVERN_PATRON_SPAWN_EGG = ITEMS.register("tavern_patron_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TAVERN_PATRON, 0x8B5A2B, 0xE6C229, new Item.Properties()));
    public static final RegistryObject<Item> COPPER_BUSBOY_SPAWN_EGG = ITEMS.register("copper_busboy_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.COPPER_BUSBOY, 0xC86D44, 0x52B788, new Item.Properties()));

    private ModItems() {
    }

    private static EffectEntry effect(MobEffect effect, int duration, int amplifier) {
        return new EffectEntry(() -> new MobEffectInstance(effect, duration, amplifier), 1.0F);
    }

    private static RegistryObject<Item> registerDish(String name, int nutrition, float saturationMod, int coinValue, List<EffectEntry> effects) {
        return ITEMS.register(name, () -> {
            FoodProperties.Builder food = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationMod(saturationMod);
            for (EffectEntry entry : effects) {
                food.effect(entry.supplier(), entry.probability());
            }
            return new TavernConsumableItem(new Item.Properties().stacksTo(16).food(food.build()), coinValue, false);
        });
    }

    private static RegistryObject<Item> registerDrink(String name, int nutrition, float saturationMod, int coinValue, List<EffectEntry> effects) {
        return ITEMS.register(name, () -> {
            FoodProperties.Builder food = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationMod(saturationMod)
                    .alwaysEat();
            for (EffectEntry entry : effects) {
                food.effect(entry.supplier(), entry.probability());
            }
            return new TavernConsumableItem(new Item.Properties().stacksTo(16).food(food.build()), coinValue, true);
        });
    }

    private record EffectEntry(Supplier<MobEffectInstance> supplier, float probability) {
    }
}
