package com.gildedtavern;

import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.TavernWaveManager;
import com.gildedtavern.gametest.TavernGameTests;
import com.gildedtavern.network.TavernPayloads;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModBlocks;
import com.gildedtavern.registry.ModCreativeTabs;
import com.gildedtavern.registry.ModDataComponents;
import com.gildedtavern.registry.ModEntities;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModMenus;
import com.gildedtavern.registry.ModRecipes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(GildedTavernMod.MOD_ID)
public class GildedTavernMod {
    public static final String MOD_ID = "gilded_tavern";

    public GildedTavernMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, GildedTavernConfig.SPEC);

        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModRecipes.TYPES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(TavernPayloads::register);
        modEventBus.addListener(TavernGameTests::registerGameTests);

        TavernSignBlockEntity.waveTickHook = TavernWaveManager::tick;
    }
}
