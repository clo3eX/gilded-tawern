package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.StoveBlockEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class StoveModel extends GeoModel<StoveBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/stove.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/stove_geo.png");
    private static final ResourceLocation EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/stove_geo_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/stove.animation.json");

    @Override
    public ResourceLocation getModelResource(StoveBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(StoveBlockEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(StoveBlockEntity animatable) {
        return ANIMATION;
    }

    @Override
    protected List<GeoRenderPass<StoveBlockEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<StoveBlockEntity>builder("embers")
                        .when(StoveBlockEntity::isHeated)
                        .liveBones(AnimatedBoneSelection.of("embers"))
                        .liveEmissiveTexture(EMISSIVE)
                        .liveEmissiveStrength(be -> be.hasAnyBurningSlot() ? 1.0D : 0.75D)
                        .liveTint(be -> be.hasAnyBurningSlot() ? 0xFFFF4500 : 0xFFFFB347)
                        .liveColorTransition(0.18F)
                        .build()
        );
    }
}
