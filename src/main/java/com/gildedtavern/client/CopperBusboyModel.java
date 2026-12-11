package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.entity.CopperBusboyEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class CopperBusboyModel extends GeoModel<CopperBusboyEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/copper_busboy.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/copper_busboy.png");
    private static final ResourceLocation EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/copper_busboy_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/copper_busboy.animation.json");

    @Override
    public ResourceLocation getModelResource(CopperBusboyEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CopperBusboyEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CopperBusboyEntity animatable) {
        return ANIMATION;
    }

    @Override
    public boolean useEmissiveLayer() {
        return true;
    }

    @Override
    public boolean shouldRenderEmissive(CopperBusboyEntity animatable) {
        return animatable.isBoosted();
    }

    @Override
    public ResourceLocation getEmissiveTextureResource(CopperBusboyEntity animatable) {
        return EMISSIVE;
    }

    @Override
    protected List<GeoRenderPass<CopperBusboyEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<CopperBusboyEntity>builder("boost_core")
                        .when(CopperBusboyEntity::isBoosted)
                        .liveBones(AnimatedBoneSelection.all())
                        .liveEmissiveTexture(EMISSIVE)
                        .liveEmissiveStrength(0.9F)
                        .liveTint(0xFFFFC107)
                        .liveColorTransition(0.15F)
                        .build()
        );
    }
}
