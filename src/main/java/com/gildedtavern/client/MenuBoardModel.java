package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.MenuBoardBlockEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class MenuBoardModel extends GeoModel<MenuBoardBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/menu_board.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/menu_board_geo.png");
    private static final ResourceLocation EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/menu_board_geo_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/menu_board.animation.json");

    @Override
    public ResourceLocation getModelResource(MenuBoardBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(MenuBoardBlockEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(MenuBoardBlockEntity animatable) {
        return ANIMATION;
    }

    @Override
    protected List<GeoRenderPass<MenuBoardBlockEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<MenuBoardBlockEntity>builder("featured_frame")
                        .when(be -> !be.getFeaturedDish().isEmpty())
                        .liveBones(AnimatedBoneSelection.of("board"))
                        .liveEmissiveTexture(EMISSIVE)
                        .liveEmissiveStrength(0.6F)
                        .liveTint(0xFFFFD166)
                        .liveColorTransition(0.15F)
                        .build()
        );
    }
}
