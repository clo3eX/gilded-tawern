package com.gildedtavern.entity.ai;

import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.PatronState;
import com.gildedtavern.entity.PatronVariant;
import com.gildedtavern.entity.TavernEventManager;
import com.gildedtavern.entity.TavernPatronEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class WaitForOrderGoal extends Goal {
    private final TavernPatronEntity patron;

    public WaitForOrderGoal(TavernPatronEntity patron) {
        this.patron = patron;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return patron.getPatronState() == PatronState.WAITING_FOR_ORDER;
    }

    @Override
    public boolean canContinueToUse() {
        return patron.getPatronState() == PatronState.WAITING_FOR_ORDER;
    }

    @Override
    public void start() {
        patron.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (!(patron.level() instanceof ServerLevel sl)) {
            return;
        }

        BlockPos tablePos = patron.getTargetTablePos();
        if (tablePos != null) {
            DiningTableBlockEntity table = patron.resolveTargetTable(sl);
            if (table != null) {
                Vec3 tableCenter = Vec3.atCenterOf(tablePos);
                patron.getLookControl().setLookAt(tableCenter.x, tableCenter.y + 0.3D, tableCenter.z);
                ItemStack tableMeal = table.getTableMeal();
                if (!tableMeal.isEmpty() && patron.tryDeliverItem(tableMeal)) {
                    table.setTableMeal(ItemStack.EMPTY);
                    sl.playSound(null, tablePos, SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.2F);
                    if (patron.getPatronState() != PatronState.WAITING_FOR_ORDER) {
                        return;
                    }
                }
            }
        }

        BlockPos seatPos = patron.getSeatPos();
        if (seatPos != null) {
            Vec3 anchor = Vec3.atBottomCenterOf(seatPos).add(0.0D, 0.5D, 0.0D);
            if (patron.position().distanceToSqr(anchor) > 2.25D) {
                patron.getNavigation().moveTo(anchor.x, seatPos.getY(), anchor.z, 1.0D);
            }
        }

        int nextPatience = patron.getPatience() - 1;
        patron.setPatience(nextPatience);
        if (nextPatience <= 0) {
            TavernSignBlockEntity sign = patron.resolveHomeSign(sl);
            if (sign != null) {
                sign.recordMissed();
                if (patron.getPartyId() != null) {
                    sign.discardParty(patron.getPartyId());
                }
                if (patron.getVariant() == PatronVariant.MYSTERY_CRITIC) {
                    sign.applyRatingDelta(-0.50F);
                    sign.clearActiveEvent();
                    TavernEventManager.broadcastNearby(sl, sign.getBlockPos(),
                            Component.translatable("event.gilded_tavern.mystery_critic.fail").withStyle(ChatFormatting.RED),
                            SoundEvents.VILLAGER_NO);
                }
            }
            patron.releaseTargetTable(sl);
            patron.setLeaveTicks(200);
            patron.setPatronState(PatronState.LEAVING_ANGRY);
        }
    }
}
