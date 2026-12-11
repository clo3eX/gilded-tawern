package com.gildedtavern.entity.ai;

import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.PatronState;
import com.gildedtavern.entity.PatronVariant;
import com.gildedtavern.entity.TavernEventManager;
import com.gildedtavern.entity.TavernPatronEntity;
import com.gildedtavern.item.TavernConsumableItem;
import com.gildedtavern.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ConsumeMealGoal extends Goal {
    private final TavernPatronEntity patron;

    public ConsumeMealGoal(TavernPatronEntity patron) {
        this.patron = patron;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return patron.getPatronState() == PatronState.EATING;
    }

    @Override
    public boolean canContinueToUse() {
        return patron.getPatronState() == PatronState.EATING;
    }

    @Override
    public void start() {
        patron.getNavigation().stop();
        if (patron.getEatTicks() <= 0) {
            patron.setEatTicks(100);
        }
    }

    @Override
    public void tick() {
        if (!(patron.level() instanceof ServerLevel sl)) {
            return;
        }

        BlockPos tablePos = patron.getTargetTablePos();
        if (tablePos != null) {
            Vec3 tableCenter = Vec3.atCenterOf(tablePos);
            patron.getLookControl().setLookAt(tableCenter.x, tableCenter.y + 0.3D, tableCenter.z);
        }

        int remaining = patron.getEatTicks() - 1;
        patron.setEatTicks(remaining);

        if (remaining > 0 && remaining % 10 == 0) {
            int orderCount = Math.max(1, patron.getOrderCount());
            ItemStack crumbItem = patron.getOrderItem((remaining / 10) % orderCount);
            if (!crumbItem.isEmpty()) {
                Vec3 mouthPos = patron.position().add(0.0D, patron.getEyeHeight() - 0.15D, 0.0D);
                Vec3 look = patron.getLookAngle().scale(0.35D);
                sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, crumbItem),
                        mouthPos.x + look.x, mouthPos.y + look.y, mouthPos.z + look.z,
                        4, 0.12D, 0.08D, 0.12D, 0.04D);
            }
            sl.playSound(null, patron.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL,
                    0.6F, 0.9F + patron.getRandom().nextFloat() * 0.2F);
        }

        if (remaining <= 0) {
            completeMeal(sl);
        }
    }

    private void completeMeal(ServerLevel level) {
        DiningTableBlockEntity table = patron.resolveTargetTable(level);
        TavernSignBlockEntity sign = patron.resolveHomeSign(level);

        int orderCount = patron.getOrderCount();
        int baseValue = 0;
        for (int i = 0; i < orderCount; i++) {
            ItemStack ordered = patron.getOrderItem(i);
            int val = TavernConsumableItem.getCoinValue(ordered);
            if (sign != null && sign.isFeaturedDish(level, ordered)) {
                val = Math.round(val * 1.5F);
            }
            baseValue += val;
        }
        if (sign != null && sign.isRushHourActive()) {
            baseValue = Math.round(baseValue * 1.3F);
        }

        PatronVariant variant = patron.getVariant();
        float patienceRatio = patron.getMaxPatience() > 0
                ? patron.getPatience() / (float) patron.getMaxPatience()
                : 0.5F;
        float comboMult = sign != null ? sign.getComboTipMultiplier() : 1.0F;
        int tipCoins = Math.max(1, Math.round(baseValue * variant.tipMultiplier() * patienceRatio * 0.5F * comboMult));

        if (table != null) {
            if (sign != null) {
                sign.recordServed(baseValue, tipCoins);
            }
            int addedPlates = Math.max(1, orderCount);
            table.setDirtyPlates(table.getDirtyPlates() + addedPlates);
            table.addTipCoins(tipCoins);
            if (patron.getUUID().equals(table.getSeatedPatronUuid())) {
                table.setSeatedPatronUuid(null);
            }
        } else if (sign != null) {
            sign.recordDirectServed(baseValue, tipCoins);
        }

        if (sign != null && patron.getPartyId() != null) {
            sign.recordPartyMemberServed(patron.getPartyId(), baseValue);
        }

        if (sign != null && variant == PatronVariant.MYSTERY_CRITIC) {
            if (patienceRatio >= 0.5F) {
                sign.applyRatingDelta(0.50F);
                spawnCriticRewardChest(level, sign.getBlockPos());
                TavernEventManager.broadcastNearby(level, sign.getBlockPos(),
                        Component.translatable("event.gilded_tavern.mystery_critic.success").withStyle(ChatFormatting.GOLD),
                        SoundEvents.PLAYER_LEVELUP);
            } else {
                sign.applyRatingDelta(-0.50F);
                TavernEventManager.broadcastNearby(level, sign.getBlockPos(),
                        Component.translatable("event.gilded_tavern.mystery_critic.fail").withStyle(ChatFormatting.RED),
                        SoundEvents.VILLAGER_NO);
            }
            sign.clearActiveEvent();
        }

        patron.setTargetTablePos(null);
        patron.setSeatPos(null);

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                patron.getX(), patron.getEyeY() + 0.2D, patron.getZ(),
                6, 0.3D, 0.2D, 0.3D, 0.05D);

        patron.setLeaveTicks(200);
        patron.setPatronState(PatronState.LEAVING_HAPPY);
    }

    private static void spawnCriticRewardChest(ServerLevel level, BlockPos signPos) {
        ItemStack[] rewards = {
                new ItemStack(ModItems.TAVERN_COIN.get(), 20),
                new ItemStack(Items.GOLDEN_APPLE, 2),
                new ItemStack(Items.BLAZE_ROD, 4),
                new ItemStack(Items.HONEY_BOTTLE, 4),
                new ItemStack(Items.DIAMOND, 2)
        };
        BlockPos chestPos = null;
        for (BlockPos offset : new BlockPos[]{
                signPos.north(), signPos.south(), signPos.east(), signPos.west(), signPos.above()
        }) {
            if (level.isEmptyBlock(offset) && !level.isEmptyBlock(offset.below())) {
                chestPos = offset;
                break;
            }
        }
        if (chestPos != null) {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                for (int i = 0; i < rewards.length; i++) {
                    chest.setItem(i, rewards[i]);
                }
                return;
            }
        }
        for (ItemStack reward : rewards) {
            Containers.dropItemStack(level, signPos.getX() + 0.5D, signPos.getY() + 1.0D, signPos.getZ() + 0.5D, reward);
        }
    }
}
