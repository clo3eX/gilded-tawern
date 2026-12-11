package com.gildedtavern.client;

import com.gildedtavern.block.MenuBoardBlock;
import com.gildedtavern.blockentity.MenuBoardBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.elifian.chaoslib.common.api.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class MenuBoardRenderer extends GeoBlockRenderer<MenuBoardBlockEntity> {
    public MenuBoardRenderer(BlockEntityRendererProvider.Context context) {
        super(new MenuBoardModel());
    }

    @Override
    protected boolean hasStaticAdditionsToRender(MenuBoardBlockEntity be) {
        return !be.getFeaturedDish().isEmpty();
    }

    @Override
    protected void renderCustomAdditions(
            PoseStack poseStack,
            MenuBoardBlockEntity be,
            MultiBufferSource buffer,
            float partialTick,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack dish = be.getFeaturedDish();
        if (dish.isEmpty()) {
            return;
        }
        BlockState state = be.getBlockState();
        Direction facing = state.hasProperty(MenuBoardBlock.FACING)
                ? state.getValue(MenuBoardBlock.FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(WorldRenderHelper.facingRotationY(facing)));
        poseStack.translate(0.0D, 0.0D, 0.31D);
        renderFixedDisplayItem(poseStack, buffer, be, dish, 0.0F, 0.0F, 0.0F, 0.45F, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
