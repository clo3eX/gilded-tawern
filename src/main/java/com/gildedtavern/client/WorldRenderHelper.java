package com.gildedtavern.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

final class WorldRenderHelper {
    private static final int DEFAULT_BG_COLOR = 0xCC18100A;
    private static final int DEFAULT_TRACK_COLOR = 0xDD2E2318;

    private WorldRenderHelper() {
    }

    static float facingRotationY(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        };
    }

    static void renderBillboardBar(
            PoseStack poseStack,
            MultiBufferSource buffer,
            Quaternionf cameraOrientation,
            double x,
            double y,
            double z,
            float width,
            float height,
            float progress,
            int fillArgb
    ) {
        renderBillboardBar(poseStack, buffer, cameraOrientation, x, y, z, width, height, progress, fillArgb, DEFAULT_BG_COLOR, DEFAULT_TRACK_COLOR);
    }

    static void renderBillboardBar(
            PoseStack poseStack,
            MultiBufferSource buffer,
            Quaternionf cameraOrientation,
            double x,
            double y,
            double z,
            float width,
            float height,
            float progress,
            int fillArgb,
            int bgArgb,
            int trackArgb
    ) {
        float clamped = Mth.clamp(progress, 0.0F, 1.0F);
        float halfW = width * 0.5F;
        float halfH = height * 0.5F;
        float pad = Math.min(0.018F, height * 0.35F);

        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(cameraOrientation);

        VertexConsumer consumer = buffer.getBuffer(RenderType.textBackground());
        Matrix4f matrix = poseStack.last().pose();

        drawQuad(matrix, consumer, -halfW - pad, -halfH - pad, halfW + pad, halfH + pad, 0.0F, bgArgb);
        drawQuad(matrix, consumer, -halfW, -halfH, halfW, halfH, 0.001F, trackArgb);
        if (clamped > 0.001F) {
            float fillRight = -halfW + width * clamped;
            drawQuad(matrix, consumer, -halfW, -halfH, fillRight, halfH, 0.002F, fillArgb);
        }

        poseStack.popPose();
    }

    static void drawQuad(
            Matrix4f matrix,
            VertexConsumer consumer,
            float x0,
            float y0,
            float x1,
            float y1,
            float z,
            int argb
    ) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        consumer.vertex(matrix, x0, y0, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
        consumer.vertex(matrix, x1, y0, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
        consumer.vertex(matrix, x1, y1, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
        consumer.vertex(matrix, x0, y1, z).color(r, g, b, a).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }

    static int lerpColor(int colorA, int colorB, float t) {
        float clamped = Mth.clamp(t, 0.0F, 1.0F);
        int aA = (colorA >>> 24) & 0xFF;
        int rA = (colorA >>> 16) & 0xFF;
        int gA = (colorA >>> 8) & 0xFF;
        int bA = colorA & 0xFF;

        int aB = (colorB >>> 24) & 0xFF;
        int rB = (colorB >>> 16) & 0xFF;
        int gB = (colorB >>> 8) & 0xFF;
        int bB = colorB & 0xFF;

        int a = Math.round(Mth.lerp(clamped, aA, aB));
        int r = Math.round(Mth.lerp(clamped, rA, rB));
        int g = Math.round(Mth.lerp(clamped, gA, gB));
        int b = Math.round(Mth.lerp(clamped, bA, bB));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
