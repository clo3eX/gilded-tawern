package com.gildedtavern.client;

import com.gildedtavern.block.DishWasherBlock;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import com.gildedtavern.registry.ModItems;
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

public class DishWasherRenderer extends GeoBlockRenderer<DishWasherBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;

    public DishWasherRenderer(BlockEntityRendererProvider.Context context) {
        super(new DishWasherModel());
        this.itemRenderer = context.getItemRenderer();
        this.entityRenderDispatcher = context.getEntityRenderer();
    }

    @Override
    protected boolean hasStaticAdditionsToRender(DishWasherBlockEntity be) {
        return be.getDirtyPlates() > 0 || be.getCleanPlates() > 0 || be.getWashProgress() > 0;
    }

    @Override
    protected void renderCustomAdditions(
            PoseStack poseStack,
            DishWasherBlockEntity be,
            MultiBufferSource buffer,
            float partialTick,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = be.getBlockState();
        Direction facing = state.hasProperty(DishWasherBlock.FACING)
                ? state.getValue(DishWasherBlock.FACING)
                : Direction.NORTH;
        float facingYRot = WorldRenderHelper.facingRotationY(facing);
        Level level = be.getLevel();

        int dirtyCount = Math.min(8, be.getDirtyPlates());
        if (dirtyCount > 0) {
            ItemStack dirtyPlate = new ItemStack(ModItems.DIRTY_PLATE.get());
            renderPlateStack(dirtyPlate, dirtyCount, -0.22F, 0.72F, 0.04F, facingYRot, poseStack, buffer, packedLight, packedOverlay, level, 0);
        }

        int cleanCount = Math.min(8, be.getCleanPlates());
        if (cleanCount > 0) {
            ItemStack cleanPlate = new ItemStack(ModItems.CLEAN_PLATE.get());
            renderPlateStack(cleanPlate, cleanCount, 0.24F, 0.90F, 0.04F, facingYRot, poseStack, buffer, packedLight, packedOverlay, level, 20);
        }

        int washProgress = be.getWashProgress();
        if (washProgress > 0) {
            float ratio = Mth.clamp((float) washProgress / DishWasherBlockEntity.WASH_TIME, 0.0F, 1.0F);
            WorldRenderHelper.renderBillboardBar(
                    poseStack,
                    buffer,
                    entityRenderDispatcher.cameraOrientation(),
                    0.5D,
                    1.22D,
                    0.5D,
                    0.56F,
                    0.075F,
                    ratio,
                    0xFF38BDF8
            );
        }
    }

    private void renderPlateStack(
            ItemStack plateStack,
            int count,
            float localX,
            float baseY,
            float localZ,
            float facingYRot,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            Level level,
            int seedOffset
    ) {
        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            poseStack.translate(0.5F, baseY + i * 0.028F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(facingYRot));
            poseStack.translate(localX, 0.0F, localZ);
            poseStack.mulPose(Axis.YP.rotationDegrees(i * 14.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.36F, 0.36F, 0.36F);
            itemRenderer.renderStatic(
                    plateStack,
                    ItemDisplayContext.FIXED,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    buffer,
                    level,
                    seedOffset + i
            );
            poseStack.popPose();
        }
    }
}
