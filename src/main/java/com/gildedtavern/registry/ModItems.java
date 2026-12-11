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
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GildedTavernMod.MOD_ID);

    public static final DeferredItem<BlockItem> TAVERN_SIGN = ITEMS.registerSimpleBlockItem("tavern_sign", ModBlocks.TAVERN_SIGN);
    public static final DeferredItem<BlockItem> DINING_TABLE = ITEMS.registerSimpleBlockItem("dining_table", ModBlocks.DINING_TABLE);
    public static final DeferredItem<BlockItem> CUTTING_BOARD = ITEMS.registerSimpleBlockItem("cutting_board", ModBlocks.CUTTING_BOARD);
    public static final DeferredItem<BlockItem> STOVE = ITEMS.registerSimpleBlockItem("stove", ModBlocks.STOVE);
    public static final DeferredItem<BlockItem> KEG = ITEMS.registerSimpleBlockItem("keg", ModBlocks.KEG);
    public static final DeferredItem<BlockItem> DISH_WASHER = ITEMS.registerSimpleBlockItem("dish_washer", ModBlocks.DISH_WASHER);
    public static final DeferredItem<BlockItem> TAVERN_THRESHOLD = ITEMS.registerSimpleBlockItem("tavern_threshold", ModBlocks.TAVERN_THRESHOLD);
    public static final DeferredItem<BlockItem> MENU_BOARD = ITEMS.registerSimpleBlockItem("menu_board", ModBlocks.MENU_BOARD);

    public static final DeferredItem<Item> TAVERN_COIN = ITEMS.register("tavern_coin",
            () -> new TavernCoinItem(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> KITCHEN_KNIFE = ITEMS.register("kitchen_knife",
            () -> new KitchenKnifeItem(new Item.Properties().stacksTo(1).durability(256)));
    public static final DeferredItem<Item> CLEAN_PLATE = ITEMS.register("clean_plate",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> DIRTY_PLATE = ITEMS.register("dirty_plate",
            () -> new DirtyPlateItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> EMPTY_MUG = ITEMS.register("empty_mug",
            () -> new EmptyMugItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> BURNT_SLAG = ITEMS.register("burnt_slag",
            () -> new BurntSlagItem(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> SERVING_TRAY = ITEMS.register("serving_tray",
            () -> new ServingTrayItem(new Item.Properties().stacksTo(1), 3));
    public static final DeferredItem<Item> GOLDEN_SERVING_TRAY = ITEMS.register("golden_serving_tray",
            () -> new ServingTrayItem(new Item.Properties().stacksTo(1), 5));
    public static final DeferredItem<Item> COPPER_BUSBOY_KEY = ITEMS.register("copper_busboy_key",
            () -> new CopperBusboyKeyItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> SLICED_POTATO = ITEMS.register("sliced_potato",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> SLICED_BEEF = ITEMS.register("sliced_beef",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> SLICED_PORKCHOP = ITEMS.register("sliced_porkchop",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> CHOPPED_MUSHROOMS = ITEMS.register("chopped_mushrooms",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> SLICED_SALMON = ITEMS.register("sliced_salmon",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> SLICED_CHICKEN = ITEMS.register("sliced_chicken",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> CHOPPED_MUTTON = ITEMS.register("chopped_mutton",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> NETHER_SPICE_MIX = ITEMS.register("nether_spice_mix",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> CHOPPED_CHORUS = ITEMS.register("chopped_chorus",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> GOLDEN_VEGGIE_MEDLEY = ITEMS.register("golden_veggie_medley",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> BLAZE_STEAK_CUT = ITEMS.register("blaze_steak_cut",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> MINERS_ROOT_MIX = ITEMS.register("miners_root_mix",
            () -> new Item(new Item.Properties().stacksTo(64)));
    public static final DeferredItem<Item> SLICED_GOLDEN_APPLE = ITEMS.register("sliced_golden_apple",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<Item> ROASTED_POTATOES = registerDish("roasted_potatoes",
            6, 0.6F, 2, List.of());
    public static final DeferredItem<Item> HERBED_STEAK = registerDish("herbed_steak",
            9, 0.8F, 5, List.of(effect(MobEffects.DAMAGE_BOOST, 600, 0)));
    public static final DeferredItem<Item> CRISPY_BACON_PLATTER = registerDish("crispy_bacon_platter",
            9, 0.8F, 5, List.of(effect(MobEffects.REGENERATION, 200, 0)));
    public static final DeferredItem<Item> GOLDEN_MUSHROOM_SOUP = registerDish("golden_mushroom_soup",
            7, 0.7F, 4, List.of(effect(MobEffects.NIGHT_VISION, 1200, 0)));
    public static final DeferredItem<Item> SEARED_SALMON_FILLET = registerDish("seared_salmon_fillet",
            8, 0.75F, 4, List.of(effect(MobEffects.WATER_BREATHING, 900, 0)));
    public static final DeferredItem<Item> GLAZED_CHICKEN_SKEWER = registerDish("glazed_chicken_skewer",
            7, 0.65F, 3, List.of(effect(MobEffects.MOVEMENT_SPEED, 600, 0)));
    public static final DeferredItem<Item> TAVERN_SHEPHERDS_PIE = registerDish("tavern_shepherds_pie",
            10, 0.85F, 6, List.of(effect(MobEffects.ABSORPTION, 1200, 0)));
    public static final DeferredItem<Item> SPICY_NETHER_STEW = registerDish("spicy_nether_stew",
            8, 0.75F, 7, List.of(effect(MobEffects.FIRE_RESISTANCE, 1800, 0)));
    public static final DeferredItem<Item> ENDER_PUDDING = registerDish("ender_pudding",
            8, 0.7F, 8, List.of(effect(MobEffects.SLOW_FALLING, 600, 0)));
    public static final DeferredItem<Item> ROYAL_GILDED_FEAST = registerDish("royal_gilded_feast",
            12, 1.0F, 12, List.of(
                    effect(MobEffects.REGENERATION, 400, 1),
                    effect(MobEffects.ABSORPTION, 2400, 1)));
    public static final DeferredItem<Item> BLAZE_SEARED_STEAK = registerDish("blaze_seared_steak",
            11, 0.95F, 10, List.of(
                    effect(MobEffects.FIRE_RESISTANCE, 1800, 0),
                    effect(MobEffects.DAMAGE_BOOST, 600, 1)));
    public static final DeferredItem<Item> MINERS_ROAST = registerDish("miners_roast",
            9, 0.85F, 7, List.of(
                    effect(MobEffects.DIG_SPEED, 1200, 1),
                    effect(MobEffects.NIGHT_VISION, 1200, 0)));
    public static final DeferredItem<Item> GOLDEN_APPLE_PIE = registerDish("golden_apple_pie",
            10, 1.0F, 14, List.of(
                    effect(MobEffects.ABSORPTION, 2400, 1),
                    effect(MobEffects.REGENERATION, 300, 1)));

    public static final DeferredItem<Item> BERRY_MORS = registerDrink("berry_mors",
            3, 0.4F, 2, List.of(effect(MobEffects.MOVEMENT_SPEED, 400, 0)));
    public static final DeferredItem<Item> GOLDEN_MEAD = registerDrink("golden_mead",
            4, 0.5F, 4, List.of(effect(MobEffects.REGENERATION, 240, 0)));
    public static final DeferredItem<Item> AMBER_ALE = registerDrink("amber_ale",
            4, 0.5F, 3, List.of(effect(MobEffects.DAMAGE_RESISTANCE, 600, 0)));
    public static final DeferredItem<Item> CRIMSON_MULLED_WINE = registerDrink("crimson_mulled_wine",
            5, 0.6F, 6, List.of(
                    effect(MobEffects.FIRE_RESISTANCE, 1200, 0),
                    effect(MobEffects.DAMAGE_BOOST, 600, 0)));
    public static final DeferredItem<Item> DRAGON_BREATH_ALE = registerDrink("dragon_breath_ale",
            6, 0.7F, 12, List.of(
                    effect(MobEffects.DAMAGE_BOOST, 600, 1),
                    effect(MobEffects.REGENERATION, 300, 0)));
    public static final DeferredItem<Item> BERRY_HONEY_CIDER = registerDrink("berry_honey_cider",
            4, 0.55F, 6, List.of(
                    effect(MobEffects.MOVEMENT_SPEED, 600, 1),
                    effect(MobEffects.REGENERATION, 240, 0)));
    public static final DeferredItem<Item> DWARVEN_STOUT = registerDrink("dwarven_stout",
            5, 0.65F, 8, List.of(
                    effect(MobEffects.DIG_SPEED, 1200, 0),
                    effect(MobEffects.DAMAGE_RESISTANCE, 600, 1)));

    public static final DeferredItem<Item> TAVERN_PATRON_SPAWN_EGG = ITEMS.register("tavern_patron_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TAVERN_PATRON, 0x8B5A2B, 0xE6C229, new Item.Properties()));
    public static final DeferredItem<Item> COPPER_BUSBOY_SPAWN_EGG = ITEMS.register("copper_busboy_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.COPPER_BUSBOY, 0xC86D44, 0x52B788, new Item.Properties()));

    private ModItems() {
    }

    private static EffectEntry effect(Holder<MobEffect> effect, int duration, int amplifier) {
        return new EffectEntry(() -> new MobEffectInstance(effect, duration, amplifier), 1.0F);
    }

    private static DeferredItem<Item> registerDish(String name, int nutrition, float saturationMod, int coinValue, List<EffectEntry> effects) {
        return ITEMS.register(name, () -> {
            FoodProperties.Builder food = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationModifier(saturationMod)
                    .usingConvertsTo(DIRTY_PLATE.get());
            for (EffectEntry entry : effects) {
                food.effect(entry.supplier(), entry.probability());
            }
            return new TavernConsumableItem(new Item.Properties().stacksTo(16).food(food.build()), coinValue, false);
        });
    }

    private static DeferredItem<Item> registerDrink(String name, int nutrition, float saturationMod, int coinValue, List<EffectEntry> effects) {
        return ITEMS.register(name, () -> {
            FoodProperties.Builder food = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationModifier(saturationMod)
                    .alwaysEdible()
                    .usingConvertsTo(EMPTY_MUG.get());
            for (EffectEntry entry : effects) {
                food.effect(entry.supplier(), entry.probability());
            }
            return new TavernConsumableItem(new Item.Properties().stacksTo(16).food(food.build()), coinValue, true);
        });
    }

    private record EffectEntry(Supplier<MobEffectInstance> supplier, float probability) {
    }
}
