package com.gildedtavern;

import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.TavernWaveManager;
import com.gildedtavern.gametest.TavernGameTests;
import com.gildedtavern.network.TavernPayloads;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModBlocks;
import com.gildedtavern.registry.ModCreativeTabs;
import com.gildedtavern.registry.ModEntities;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModMenus;
import com.gildedtavern.registry.ModRecipes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GildedTavernMod.MOD_ID)
public class GildedTavernMod {
    public static final String MOD_ID = "gilded_tavern";

    public GildedTavernMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GildedTavernConfig.SPEC);

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModRecipes.TYPES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(TavernGameTests::registerGameTests);

        TavernPayloads.register();
        TavernSignBlockEntity.waveTickHook = TavernWaveManager::tick;
    }
}
