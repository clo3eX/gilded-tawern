package com.gildedtavern.entity.ai;

import com.gildedtavern.GildedTavernConfig;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import com.gildedtavern.entity.CopperBusboyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class BusboyCleanupGoal extends Goal {
    private final CopperBusboyEntity busboy;
    @Nullable
    private BlockPos targetPos;
    private boolean depositing;
    private int rescanCooldown;

    public BusboyCleanupGoal(CopperBusboyEntity busboy) {
        this.busboy = busboy;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!(busboy.level() instanceof ServerLevel sl)) {
            return false;
        }
        if (rescanCooldown > 0) {
            rescanCooldown--;
            return false;
        }
        if (busboy.getCarriedPlates() > 0) {
            BlockPos washerPos = findNearestWasher(sl);
            if (washerPos != null) {
                targetPos = washerPos;
                depositing = true;
                return true;
            }
            if (busboy.getCarriedPlates() >= CopperBusboyEntity.MAX_CARRY_PLATES) {
                rescanCooldown = 20;
                return false;
            }
        }
        BlockPos dirtyTable = findNearestDirtyTable(sl);
        if (dirtyTable != null) {
            targetPos = dirtyTable;
            depositing = false;
            return true;
        }
        rescanCooldown = 20;
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (targetPos == null || !(busboy.level() instanceof ServerLevel sl) || !sl.isLoaded(targetPos)) {
            return false;
        }
        if (depositing) {
            return busboy.getCarriedPlates() > 0
                    && sl.getBlockEntity(targetPos) instanceof DishWasherBlockEntity washer
                    && washer.getDirtyPlates() < DishWasherBlockEntity.MAX_PLATES;
        }
        return busboy.getCarriedPlates() < CopperBusboyEntity.MAX_CARRY_PLATES
                && sl.getBlockEntity(targetPos) instanceof DiningTableBlockEntity table
                && table.getDirtyPlates() > 0;
    }

    @Override
    public void start() {
        if (targetPos != null) {
            busboy.getNavigation().moveTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D,
                    busboy.getActiveMoveSpeed());
        }
    }

    @Override
    public void tick() {
        if (targetPos == null || !(busboy.level() instanceof ServerLevel sl)) {
            return;
        }
        double distSqr = busboy.blockPosition().distSqr(targetPos);
        if (distSqr <= 4.5D) {
            busboy.getNavigation().stop();
            if (depositing) {
                if (sl.getBlockEntity(targetPos) instanceof DishWasherBlockEntity washer) {
                    busboy.tryDepositToWasher(washer);
                }
            } else if (sl.getBlockEntity(targetPos) instanceof DiningTableBlockEntity table) {
                busboy.tryCollectFromTable(table);
            }
            targetPos = null;
        } else if (busboy.tickCount % 10 == 0) {
            busboy.getNavigation().moveTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D,
                    busboy.getActiveMoveSpeed());
        }
    }

    @Override
    public void stop() {
        targetPos = null;
        busboy.getNavigation().stop();
    }

    @Nullable
    private BlockPos findNearestDirtyTable(ServerLevel level) {
        BlockPos origin = busboy.getHomeSignPos() != null ? busboy.getHomeSignPos() : busboy.blockPosition();
        int radius = GildedTavernConfig.tavernRadius();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;

        int minCx = SectionPos.blockToSectionCoord(origin.getX() - radius);
        int maxCx = SectionPos.blockToSectionCoord(origin.getX() + radius);
        int minCz = SectionPos.blockToSectionCoord(origin.getZ() - radius);
        int maxCz = SectionPos.blockToSectionCoord(origin.getZ() + radius);

        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof DiningTableBlockEntity table && table.getDirtyPlates() > 0) {
                        BlockPos pos = be.getBlockPos();
                        if (isWithinRadius(origin, pos, radius)) {
                            double dist = pos.distSqr(busboy.blockPosition());
                            if (dist < bestDist) {
                                bestDist = dist;
                                best = pos.immutable();
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    @Nullable
    private BlockPos findNearestWasher(ServerLevel level) {
        BlockPos origin = busboy.getHomeSignPos() != null ? busboy.getHomeSignPos() : busboy.blockPosition();
        int radius = GildedTavernConfig.tavernRadius();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;

        int minCx = SectionPos.blockToSectionCoord(origin.getX() - radius);
        int maxCx = SectionPos.blockToSectionCoord(origin.getX() + radius);
        int minCz = SectionPos.blockToSectionCoord(origin.getZ() - radius);
        int maxCz = SectionPos.blockToSectionCoord(origin.getZ() + radius);

        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof DishWasherBlockEntity washer && washer.getDirtyPlates() < DishWasherBlockEntity.MAX_PLATES) {
                        BlockPos pos = be.getBlockPos();
                        if (isWithinRadius(origin, pos, radius)) {
                            double dist = pos.distSqr(busboy.blockPosition());
                            if (dist < bestDist) {
                                bestDist = dist;
                                best = pos.immutable();
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    private static boolean isWithinRadius(BlockPos origin, BlockPos pos, int radius) {
        return Math.abs(pos.getX() - origin.getX()) <= radius
                && Math.abs(pos.getY() - origin.getY()) <= radius
                && Math.abs(pos.getZ() - origin.getZ()) <= radius;
    }
}
