package com.gildedtavern.client;

import com.gildedtavern.block.CuttingBoardBlock;
import com.gildedtavern.blockentity.CuttingBoardBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;

    public CuttingBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.entityRenderDispatcher = context.getEntityRenderer();
    }

    @Override
    public void render(
            CuttingBoardBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack stack = be.getItem();
        if (stack.isEmpty()) {
            return;
        }

        BlockState state = be.getBlockState();
        Direction facing = state.hasProperty(CuttingBoardBlock.FACING)
                ? state.getValue(CuttingBoardBlock.FACING)
                : Direction.NORTH;

        int progress = be.getChopProgress();
        float tilt = progress > 0 ? (progress % 2 == 0 ? 7.5F : -7.5F) : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.09F + (progress > 0 ? 0.015F : 0.0F), 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(WorldRenderHelper.facingRotationY(facing)));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        if (tilt != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(tilt));
        }
        poseStack.scale(0.5F, 0.5F, 0.5F);

        itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                packedOverlay,
                poseStack,
                buffer,
                be.getLevel(),
                0
        );
        poseStack.popPose();

        int maxChops = be.getMaxChops();
        if (progress > 0 && maxChops > 0) {
            float ratio = (float) progress / maxChops;
            WorldRenderHelper.renderBillboardBar(
                    poseStack,
                    buffer,
                    entityRenderDispatcher.cameraOrientation(),
                    0.5D,
                    0.42D,
                    0.5D,
                    0.52F,
                    0.075F,
                    ratio,
                    0xFF55DD55
            );
        }
    }
}
