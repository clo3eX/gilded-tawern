package com.gildedtavern.client;

import com.gildedtavern.entity.PatronState;
import com.gildedtavern.entity.PatronVariant;
import com.gildedtavern.entity.TavernPatronEntity;
import com.gildedtavern.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.elifian.chaoslib.common.api.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public class TavernPatronRenderer extends GeoEntityRenderer<TavernPatronEntity> {
    private static final float ICON_STEP = 0.36F;
    private static final float ICON_SCALE = 0.30F;

    private final ItemRenderer itemRenderer;

    public TavernPatronRenderer(EntityRendererProvider.Context context) {
        super(context, new TavernPatronModel());
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(
            TavernPatronEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);

        if (entity.getVariant() == PatronVariant.MYSTERY_CRITIC) {
            renderCriticEmblem(entity, partialTick, poseStack, buffer);
        }

        if (entity.getPatronState() == PatronState.WAITING_FOR_ORDER) {
            renderOrderHud(entity, poseStack, buffer);
        }
    }

    private void renderCriticEmblem(TavernPatronEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffer) {
        double distSqr = this.entityRenderDispatcher.distanceToSqr(entity);
        if (distSqr > 1024.0D) {
            return;
        }
        float bob = Mth.sin((entity.tickCount + partialTick) * 0.15F) * 0.05F;
        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() + 1.05D + bob, 0.0D);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.scale(0.32F, 0.32F, 0.32F);
        itemRenderer.renderStatic(
                new ItemStack(ModItems.TAVERN_COIN.get()),
                ItemDisplayContext.FIXED,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );
        poseStack.popPose();
    }

    private void renderOrderHud(TavernPatronEntity entity, PoseStack poseStack, MultiBufferSource buffer) {
        int orderCount = entity.getOrderCount();
        int filledMask = entity.getFilledMask();
        List<ItemStack> pendingItems = new ArrayList<>(3);
        for (int i = 0; i < orderCount; i++) {
            if ((filledMask & (1 << i)) == 0) {
                ItemStack order = entity.getOrderItem(i);
                if (!order.isEmpty()) {
                    pendingItems.add(order);
                }
            }
        }
        if (pendingItems.isEmpty()) {
            return;
        }

        double distSqr = this.entityRenderDispatcher.distanceToSqr(entity);
        if (distSqr > 1024.0D) {
            return;
        }

        Quaternionf cameraOrientation = this.entityRenderDispatcher.cameraOrientation();
        float hudY = entity.getBbHeight() + 0.65F;
        int itemCount = pendingItems.size();
        float panelHalfW = Math.max(0.40F, itemCount * ICON_STEP * 0.5F + 0.08F);

        poseStack.pushPose();
        poseStack.translate(0.0D, hudY, 0.0D);
        poseStack.mulPose(cameraOrientation);

        VertexConsumer bgConsumer = buffer.getBuffer(RenderType.textBackground());
        Matrix4f mat = poseStack.last().pose();
        WorldRenderHelper.drawQuad(mat, bgConsumer, -panelHalfW, -0.18F, panelHalfW, 0.22F, -0.02F, 0xBB1E140D);
        WorldRenderHelper.drawQuad(mat, bgConsumer, -panelHalfW + 0.02F, -0.16F, panelHalfW - 0.02F, 0.20F, -0.015F, 0xCC3B2819);

        float startX = -((itemCount - 1) * ICON_STEP) * 0.5F;
        for (int i = 0; i < itemCount; i++) {
            poseStack.pushPose();
            poseStack.translate(startX + i * ICON_STEP, 0.02F, 0.02F);
            poseStack.scale(ICON_SCALE, ICON_SCALE, ICON_SCALE);
            itemRenderer.renderStatic(
                    pendingItems.get(i),
                    ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    entity.level(),
                    entity.getId() * 7 + i
            );
            poseStack.popPose();
        }
        poseStack.popPose();

        int maxPatience = entity.getMaxPatience();
        float ratio = maxPatience > 0 ? Mth.clamp((float) entity.getPatience() / maxPatience, 0.0F, 1.0F) : 0.0F;
        int barColor = ratio > 0.6F ? 0xFF3FD14E : (ratio >= 0.3F ? 0xFFFACC15 : 0xFFEF4444);

        WorldRenderHelper.renderBillboardBar(
                poseStack,
                buffer,
                cameraOrientation,
                0.0D,
                hudY - 0.24D,
                0.0D,
                Math.max(0.68F, panelHalfW * 1.7F),
                0.075F,
                ratio,
                barColor
        );
    }
}
