package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.TavernEventType;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class TavernSignModel extends GeoModel<TavernSignBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/tavern_sign.geo.json");
    private static final ResourceLocation TEXTURE_OPEN =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/tavern_sign_geo_open.png");
    private static final ResourceLocation TEXTURE_CLOSED =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/tavern_sign_geo_closed.png");
    private static final ResourceLocation EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/tavern_sign_geo_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/tavern_sign.animation.json");

    @Override
    public ResourceLocation getModelResource(TavernSignBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(TavernSignBlockEntity animatable) {
        return animatable.isOpen() ? TEXTURE_OPEN : TEXTURE_CLOSED;
    }

    @Override
    public ResourceLocation getAnimationResource(TavernSignBlockEntity animatable) {
        return ANIMATION;
    }

    @Override
    protected List<GeoRenderPass<TavernSignBlockEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<TavernSignBlockEntity>builder("sign_glow")
                        .when(TavernSignBlockEntity::isOpen)
                        .liveBones(AnimatedBoneSelection.of("board"))
                        .liveEmissiveTexture(EMISSIVE)
                        .liveEmissiveStrength(be -> be.getActiveEvent() != TavernEventType.NONE ? 1.0D : 0.6D)
                        .liveTint(be -> be.getActiveEvent() == TavernEventType.RUSH_HOUR
                                ? 0xFFFF7A00
                                : be.getActiveEvent() == TavernEventType.MYSTERY_CRITIC ? 0xFFFFD700 : 0xFFFFC857)
                        .liveColorTransition(0.15F)
                        .build()
        );
    }
}
