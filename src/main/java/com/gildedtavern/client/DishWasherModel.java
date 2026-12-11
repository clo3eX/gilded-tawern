package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class DishWasherModel extends GeoModel<DishWasherBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/dish_washer.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/dish_washer_geo.png");
    private static final ResourceLocation EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/block/dish_washer_geo_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/dish_washer.animation.json");

    @Override
    public ResourceLocation getModelResource(DishWasherBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(DishWasherBlockEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(DishWasherBlockEntity animatable) {
        return ANIMATION;
    }

    @Override
    protected List<GeoRenderPass<DishWasherBlockEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<DishWasherBlockEntity>builder("wash_foam")
                        .when(DishWasherBlockEntity::isActivelyWashing)
                        .liveBones(AnimatedBoneSelection.of("brush"))
                        .liveEmissiveTexture(EMISSIVE)
                        .liveEmissiveStrength(0.7F)
                        .liveTint(0xFF38BDF8)
                        .liveColorTransition(0.2F)
                        .build()
        );
    }
}
