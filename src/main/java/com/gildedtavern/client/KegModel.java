package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.KegBlockEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class KegModel extends GeoModel<KegBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/keg.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/keg_geo.png");
    private static final ResourceLocation EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/keg_geo_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/keg.animation.json");

    @Override
    public ResourceLocation getModelResource(KegBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(KegBlockEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(KegBlockEntity animatable) {
        return ANIMATION;
    }

    @Override
    protected List<GeoRenderPass<KegBlockEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<KegBlockEntity>builder("tap_glow")
                        .when(KegBlockEntity::hasServings)
                        .liveBones(AnimatedBoneSelection.of("tap"))
                        .liveEmissiveTexture(EMISSIVE)
                        .liveEmissiveStrength(0.65F)
                        .liveTint(0xFFF59E0B)
                        .build()
        );
    }
}
