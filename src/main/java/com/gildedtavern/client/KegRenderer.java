package com.gildedtavern.client;

import com.gildedtavern.blockentity.KegBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.elifian.chaoslib.common.api.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class KegRenderer extends GeoBlockRenderer<KegBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;

    public KegRenderer(BlockEntityRendererProvider.Context context) {
        super(new KegModel());
        this.itemRenderer = context.getItemRenderer();
        this.entityRenderDispatcher = context.getEntityRenderer();
    }

    @Override
    protected boolean hasStaticAdditionsToRender(KegBlockEntity be) {
        return be.getBrewTotal() > 0 || be.hasServings();
    }

    @Override
    protected void renderCustomAdditions(
            PoseStack poseStack,
            KegBlockEntity be,
            MultiBufferSource buffer,
            float partialTick,
            int packedLight,
            int packedOverlay
    ) {
        Quaternionf cameraOrientation = entityRenderDispatcher.cameraOrientation();
        int brewTotal = be.getBrewTotal();
        if (brewTotal > 0) {
            float ratio = Mth.clamp((float) be.getBrewTicks() / brewTotal, 0.0F, 1.0F);
            WorldRenderHelper.renderBillboardBar(
                    poseStack,
                    buffer,
                    cameraOrientation,
                    0.5D,
                    1.25D,
                    0.5D,
                    0.56F,
                    0.075F,
                    ratio,
                    0xFFF59E0B
            );
            return;
        }

        int servings = be.getServings();
        ItemStack drink = be.getResultDrink();
        if (servings > 0 && !drink.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5D, 1.34D, 0.5D);
            poseStack.mulPose(cameraOrientation);
            poseStack.scale(0.38F, 0.38F, 0.38F);
            itemRenderer.renderStatic(
                    drink,
                    ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT,
                    packedOverlay,
                    poseStack,
                    buffer,
                    be.getLevel(),
                    0
            );
            poseStack.popPose();

            renderServingsPips(poseStack, buffer, cameraOrientation, servings);
        }
    }

    private static void renderServingsPips(
            PoseStack poseStack,
            MultiBufferSource buffer,
            Quaternionf cameraOrientation,
            int servings
    ) {
        int maxServings = KegBlockEntity.MAX_SERVINGS;
        float pipSize = 0.075F;
        float gap = 0.025F;
        float totalW = maxServings * pipSize + (maxServings - 1) * gap;
        float startX = -totalW * 0.5F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.09D, 0.5D);
        poseStack.mulPose(cameraOrientation);

        VertexConsumer consumer = buffer.getBuffer(RenderType.textBackground());
        Matrix4f matrix = poseStack.last().pose();
        WorldRenderHelper.drawQuad(
                matrix,
                consumer,
                startX - 0.03F,
                -pipSize * 0.5F - 0.025F,
                startX + totalW + 0.03F,
                pipSize * 0.5F + 0.025F,
                0.0F,
                0xCC18100A
        );

        for (int i = 0; i < maxServings; i++) {
            float x0 = startX + i * (pipSize + gap);
            float x1 = x0 + pipSize;
            int color = i < servings ? 0xFFFFD147 : 0xCC3C2E22;
            WorldRenderHelper.drawQuad(
                    matrix,
                    consumer,
                    x0,
                    -pipSize * 0.5F,
                    x1,
                    pipSize * 0.5F,
                    0.002F,
                    color
            );
        }

        poseStack.popPose();
    }
}
