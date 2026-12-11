package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModEntities;
import com.gildedtavern.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = GildedTavernMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GildedTavernClient {
    private GildedTavernClient() {
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TAVERN_SIGN_MENU.get(), TavernSignScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.TAVERN_SIGN.get(), TavernSignRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CUTTING_BOARD.get(), CuttingBoardRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.STOVE.get(), StoveRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DINING_TABLE.get(), DiningTableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DISH_WASHER.get(), DishWasherRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.KEG.get(), KegRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MENU_BOARD.get(), MenuBoardRenderer::new);
        event.registerEntityRenderer(ModEntities.TAVERN_PATRON.get(), TavernPatronRenderer::new);
        event.registerEntityRenderer(ModEntities.COPPER_BUSBOY.get(), CopperBusboyRenderer::new);
    }
}
