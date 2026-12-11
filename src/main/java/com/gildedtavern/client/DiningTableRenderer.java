package com.gildedtavern.client;

import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.item.TavernConsumableItem;
import com.gildedtavern.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DiningTableRenderer implements BlockEntityRenderer<DiningTableBlockEntity> {
    private final ItemRenderer itemRenderer;

    public DiningTableRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            DiningTableBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        Level level = be.getLevel();
        ItemStack meal = be.getTableMeal();
        if (!meal.isEmpty()) {
            boolean isDrink = meal.getItem() instanceof TavernConsumableItem consumable && consumable.isDrink();
            poseStack.pushPose();
            if (isDrink) {
                poseStack.translate(0.5F, 1.15F, 0.5F);
                poseStack.scale(0.45F, 0.45F, 0.45F);
            } else {
                poseStack.translate(0.5F, 1.025F, 0.5F);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.scale(0.52F, 0.52F, 0.52F);
            }
            itemRenderer.renderStatic(
                    meal,
                    ItemDisplayContext.FIXED,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    buffer,
                    level,
                    0
            );
            poseStack.popPose();
        }

        int dirtyPlates = be.getDirtyPlates();
        if (dirtyPlates > 0) {
            ItemStack dirtyPlateStack = new ItemStack(ModItems.DIRTY_PLATE.get());
            float offsetX = meal.isEmpty() ? 0.5F : 0.74F;
            float offsetZ = meal.isEmpty() ? 0.5F : 0.28F;
            for (int i = 0; i < dirtyPlates; i++) {
                poseStack.pushPose();
                poseStack.translate(offsetX, 1.022F + i * 0.032F, offsetZ);
                poseStack.mulPose(Axis.YP.rotationDegrees(i * 19.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.scale(0.42F, 0.42F, 0.42F);
                itemRenderer.renderStatic(
                        dirtyPlateStack,
                        ItemDisplayContext.FIXED,
                        packedLight,
                        packedOverlay,
                        poseStack,
                        buffer,
                        level,
                        i + 10
                );
                poseStack.popPose();
            }
        }

        int tipCoins = be.getTipCoins();
        if (tipCoins > 0) {
            ItemStack coinStack = new ItemStack(ModItems.TAVERN_COIN.get());
            int visualCoins = Math.min(5, Math.max(1, (tipCoins + 1) / 2));
            for (int i = 0; i < visualCoins; i++) {
                poseStack.pushPose();
                poseStack.translate(0.24F + (i % 2) * 0.025F, 1.02F + i * 0.022F, 0.72F);
                poseStack.mulPose(Axis.YP.rotationDegrees(i * 35.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.scale(0.32F, 0.32F, 0.32F);
                itemRenderer.renderStatic(
                        coinStack,
                        ItemDisplayContext.FIXED,
                        LightTexture.FULL_BRIGHT,
                        packedOverlay,
                        poseStack,
                        buffer,
                        level,
                        i + 30
                );
                poseStack.popPose();
            }
        }
    }
}
