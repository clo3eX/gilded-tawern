package com.gildedtavern.client;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.entity.PatronVariant;
import com.gildedtavern.entity.TavernPatronEntity;
import dev.elifian.chaoslib.common.api.model.GeoModel;
import dev.elifian.chaoslib.common.api.model.render.GeoRenderPass;
import dev.elifian.chaoslib.common.model.AnimatedBoneSelection;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class TavernPatronModel extends GeoModel<TavernPatronEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "geo/tavern_patron.geo.json");
    private static final ResourceLocation CRITIC_EMISSIVE =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/mystery_critic_emissive.png");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "animations/tavern_patron.animation.json");

    @Override
    public ResourceLocation getModelResource(TavernPatronEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(TavernPatronEntity animatable) {
        return animatable.getVariant().textureLocation();
    }

    @Override
    public ResourceLocation getAnimationResource(TavernPatronEntity animatable) {
        return ANIMATION;
    }

    @Override
    public boolean useEmissiveLayer() {
        return true;
    }

    @Override
    public boolean shouldRenderEmissive(TavernPatronEntity animatable) {
        PatronVariant variant = animatable.getVariant();
        return variant == PatronVariant.MYSTERY_CRITIC || variant == PatronVariant.VIP_KNIGHT || variant == PatronVariant.MAGE;
    }

    @Override
    public ResourceLocation getEmissiveTextureResource(TavernPatronEntity animatable) {
        return CRITIC_EMISSIVE;
    }

    @Override
    protected List<GeoRenderPass<TavernPatronEntity>> createRenderPasses() {
        return List.of(
                GeoRenderPass.<TavernPatronEntity>builder("patron_aura")
                        .when(p -> p.getVariant() == PatronVariant.MYSTERY_CRITIC
                                || p.getVariant() == PatronVariant.VIP_KNIGHT
                                || p.getVariant() == PatronVariant.MAGE)
                        .liveBones(AnimatedBoneSelection.all())
                        .liveEmissiveTexture(CRITIC_EMISSIVE)
                        .liveEmissiveStrength(p -> p.getVariant() == PatronVariant.MYSTERY_CRITIC ? 1.0D : 0.35D)
                        .liveTint(p -> switch (p.getVariant()) {
                            case MYSTERY_CRITIC -> 0xFFFFD700;
                            case MAGE -> 0xFF9D4EDD;
                            default -> 0xFFFDE68A;
                        })
                        .liveColorTransition(0.15F)
                        .build()
        );
    }
}
