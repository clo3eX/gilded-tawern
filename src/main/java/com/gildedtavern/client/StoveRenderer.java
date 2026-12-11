package com.gildedtavern.client;

import com.gildedtavern.block.StoveBlock;
import com.gildedtavern.blockentity.StoveBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.elifian.chaoslib.common.api.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class StoveRenderer extends GeoBlockRenderer<StoveBlockEntity> {
    private static final float[][] SLOT_OFFSETS = {
            {-0.22F, -0.22F},
            {0.22F, -0.22F},
            {-0.22F, 0.22F},
            {0.22F, 0.22F}
    };

    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;

    public StoveRenderer(BlockEntityRendererProvider.Context context) {
        super(new StoveModel());
        this.itemRenderer = context.getItemRenderer();
        this.entityRenderDispatcher = context.getEntityRenderer();
    }

    @Override
    protected boolean hasStaticAdditionsToRender(StoveBlockEntity be) {
        return be.hasAnyCookingSlot();
    }

    @Override
    protected void renderCustomAdditions(
            PoseStack poseStack,
            StoveBlockEntity be,
            MultiBufferSource buffer,
            float partialTick,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = be.getBlockState();
        Direction facing = state.hasProperty(StoveBlock.FACING)
                ? state.getValue(StoveBlock.FACING)
                : Direction.NORTH;
        float facingYRot = WorldRenderHelper.facingRotationY(facing);
        Level level = be.getLevel();
        float time = level != null ? level.getGameTime() + partialTick : partialTick;

        for (int i = 0; i < StoveBlockEntity.SLOT_COUNT; i++) {
            ItemStack stack = be.getSlot(i);
            if (stack.isEmpty()) {
                continue;
            }

            float ox = SLOT_OFFSETS[i][0];
            float oz = SLOT_OFFSETS[i][1];

            poseStack.pushPose();
            poseStack.translate(0.5F, 1.02F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(facingYRot));
            poseStack.translate(ox, 0.0F, oz);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.35F, 0.35F, 0.35F);

            itemRenderer.renderStatic(
                    stack,
                    ItemDisplayContext.FIXED,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    buffer,
                    level,
                    i
            );
            poseStack.popPose();

            int cookTotal = be.getCookTotal(i);
            int cookTicks = be.getCookTicks(i);
            int burnTotal = be.getBurnTotal(i);
            int burnTicks = be.getBurnTicks(i);

            if (cookTotal > 0) {
                float rad = (float) Math.toRadians(-facingYRot);
                float cos = Mth.cos(rad);
                float sin = Mth.sin(rad);
                double wx = 0.5D + (ox * cos - oz * sin);
                double wz = 0.5D + (ox * sin + oz * cos);

                if (cookTicks < cookTotal) {
                    float ratio = Mth.clamp((float) cookTicks / cookTotal, 0.0F, 1.0F);
                    WorldRenderHelper.renderBillboardBar(
                            poseStack,
                            buffer,
                            entityRenderDispatcher.cameraOrientation(),
                            wx,
                            1.22D,
                            wz,
                            0.32F,
                            0.055F,
                            ratio,
                            0xFF3FD14E
                    );
                } else if (burnTotal > 0) {
                    float burnRatio = Mth.clamp((float) burnTicks / burnTotal, 0.0F, 1.0F);
                    float pulse = 0.5F + 0.5F * Mth.sin(time * (0.35F + 0.45F * burnRatio));
                    int baseWarn = WorldRenderHelper.lerpColor(0xFFFFAA00, 0xFFFF2222, burnRatio);
                    int pulsedColor = WorldRenderHelper.lerpColor(baseWarn, 0xFFFFFFFF, pulse * 0.35F);
                    WorldRenderHelper.renderBillboardBar(
                            poseStack,
                            buffer,
                            entityRenderDispatcher.cameraOrientation(),
                            wx,
                            1.22D,
                            wz,
                            0.32F,
                            0.055F,
                            Math.max(0.08F, burnRatio),
                            pulsedColor
                    );
                }
            }
        }
    }
}
