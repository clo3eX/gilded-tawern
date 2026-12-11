package com.gildedtavern.client;

import com.gildedtavern.entity.CopperBusboyEntity;
import com.gildedtavern.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.elifian.chaoslib.common.api.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CopperBusboyRenderer extends GeoEntityRenderer<CopperBusboyEntity> {
    private final ItemRenderer itemRenderer;

    public CopperBusboyRenderer(EntityRendererProvider.Context context) {
        super(context, new CopperBusboyModel());
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(
            CopperBusboyEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);

        int plates = Math.min(8, entity.getCarriedPlates());
        if (plates > 0) {
            ItemStack dirtyPlate = new ItemStack(ModItems.DIRTY_PLATE.get());
            for (int i = 0; i < plates; i++) {
                poseStack.pushPose();
                poseStack.translate(0.0D, entity.getBbHeight() + 0.14D + i * 0.032D, 0.0D);
                poseStack.mulPose(Axis.YP.rotationDegrees(i * 15.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.scale(0.42F, 0.42F, 0.42F);
                itemRenderer.renderStatic(
                        dirtyPlate,
                        ItemDisplayContext.FIXED,
                        packedLight,
                        OverlayTexture.NO_OVERLAY,
                        poseStack,
                        buffer,
                        entity.level(),
                        entity.getId() + i
                );
                poseStack.popPose();
            }
        }
    }
}
