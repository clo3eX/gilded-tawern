package com.gildedtavern.entity.ai;

import com.gildedtavern.GildedTavernConfig;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.PatronState;
import com.gildedtavern.entity.TavernPatronEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;

public class FindFreeTableGoal extends Goal {
    private static final int MAX_SEEK_TICKS = 400;

    private final TavernPatronEntity patron;
    private int seekTicks;
    private int repathCooldown;

    public FindFreeTableGoal(TavernPatronEntity patron) {
        this.patron = patron;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return patron.getPatronState() == PatronState.SEEKING_TABLE;
    }

    @Override
    public boolean canContinueToUse() {
        return patron.getPatronState() == PatronState.SEEKING_TABLE;
    }

    @Override
    public void start() {
        seekTicks = 0;
        repathCooldown = 0;
        if (patron.getSpawnPos() == null) {
            patron.setSpawnPos(patron.blockPosition());
        }
        if (patron.level() instanceof ServerLevel sl) {
            if (patron.getHomeSignPos() == null) {
                TavernSignBlockEntity.findNearestOpenSign(sl, patron.blockPosition(), GildedTavernConfig.tavernRadius())
                        .ifPresent(sign -> patron.setHomeSignPos(sign.getBlockPos()));
            }
            if (patron.getTargetTablePos() == null) {
                findAndClaimTable(sl);
            }
        }
    }

    @Override
    public void tick() {
        if (!(patron.level() instanceof ServerLevel sl)) {
            return;
        }
        seekTicks++;
        if (seekTicks > MAX_SEEK_TICKS) {
            patron.releaseTargetTable(sl);
            patron.setLeaveTicks(200);
            patron.setPatronState(PatronState.LEAVING_ANGRY);
            return;
        }

        BlockPos waypoint = patron.getEntryWaypointPos();
        if (waypoint != null && !patron.hasPassedWaypoint()) {
            if (patron.blockPosition().distSqr(waypoint) <= 4.0D) {
                patron.setPassedWaypoint(true);
                repathCooldown = 0;
            } else {
                if (repathCooldown <= 0 || patron.getNavigation().isDone()) {
                    patron.getNavigation().moveTo(waypoint.getX() + 0.5D, waypoint.getY(), waypoint.getZ() + 0.5D, 1.0D);
                    repathCooldown = 15;
                } else {
                    repathCooldown--;
                }
                return;
            }
        }

        BlockPos tablePos = patron.getTargetTablePos();
        BlockPos seatPos = patron.getSeatPos();
        if (tablePos == null || seatPos == null) {
            if (seekTicks % 20 == 0) {
                findAndClaimTable(sl);
            }
            return;
        }

        if (!sl.isLoaded(tablePos) || !(sl.getBlockEntity(tablePos) instanceof DiningTableBlockEntity table)
                || !patron.getUUID().equals(table.getSeatedPatronUuid())) {
            patron.setTargetTablePos(null);
            patron.setSeatPos(null);
            findAndClaimTable(sl);
            return;
        }

        Optional<BlockPos> currentSeat = table.findSeatPosition();
        if (currentSeat.isEmpty()) {
            patron.releaseTargetTable(sl);
            findAndClaimTable(sl);
            return;
        }
        if (!currentSeat.get().equals(seatPos)) {
            seatPos = currentSeat.get().immutable();
            patron.setSeatPos(seatPos);
        }

        Vec3 seatCenter = Vec3.atBottomCenterOf(seatPos).add(0.0D, 0.5D, 0.0D);
        double distSqr = patron.position().distanceToSqr(seatCenter);
        double dx = patron.getX() - seatCenter.x;
        double dz = patron.getZ() - seatCenter.z;
        double horizDistSqr = dx * dx + dz * dz;

        if (distSqr <= 1.35D * 1.35D || (horizDistSqr <= 1.2D * 1.2D && Math.abs(patron.getY() - seatCenter.y) <= 1.5D)) {
            patron.getNavigation().stop();
            Vec3 delta = seatCenter.subtract(patron.position());
            if (sl.noCollision(patron, patron.getBoundingBox().move(delta))) {
                patron.moveTo(seatCenter.x, seatCenter.y, seatCenter.z, patron.getYRot(), patron.getXRot());
            }
            Vec3 tableCenter = Vec3.atCenterOf(tablePos);
            patron.getLookControl().setLookAt(tableCenter.x, tableCenter.y + 0.3D, tableCenter.z);

            TavernSignBlockEntity sign = patron.resolveHomeSign(sl);
            float rating = sign != null ? sign.getRating() : 3.0F;
            boolean cozy = sign != null && sign.hasCozyDecor();
            boolean rushHour = sign != null && sign.isRushHourActive();
            patron.generateOrder(patron.getRandom(), rating, cozy, rushHour,
                    sign != null ? sign.getFeaturedDishes(sl) : java.util.List.of());
            patron.setPatronState(PatronState.WAITING_FOR_ORDER);
            return;
        }

        if (repathCooldown <= 0 || patron.getNavigation().isDone()) {
            patron.getNavigation().moveTo(seatCenter.x, seatPos.getY(), seatCenter.z, 1.0D);
            repathCooldown = 15;
        } else {
            repathCooldown--;
        }
    }

    private void findAndClaimTable(ServerLevel level) {
        Optional<DiningTableBlockEntity> candidate = Optional.empty();
        TavernSignBlockEntity sign = patron.resolveHomeSign(level);
        if (sign != null) {
            candidate = sign.findAvailableTable(level, patron.blockPosition());
        } else {
            candidate = findNearestAvailableTable(level, patron.blockPosition(), GildedTavernConfig.tavernRadius());
        }

        if (candidate.isEmpty()) {
            return;
        }

        DiningTableBlockEntity table = candidate.get();
        Optional<BlockPos> seat = table.findSeatPosition();
        if (seat.isEmpty()) {
            return;
        }

        table.setSeatedPatronUuid(patron.getUUID());
        patron.setTargetTablePos(table.getBlockPos().immutable());
        patron.setSeatPos(seat.get().immutable());
        BlockPos s = seat.get();
        patron.getNavigation().moveTo(s.getX() + 0.5D, s.getY(), s.getZ() + 0.5D, 1.0D);
    }

    private static Optional<DiningTableBlockEntity> findNearestAvailableTable(ServerLevel level, BlockPos origin, int radius) {
        DiningTableBlockEntity nearest = null;
        double bestDist = Double.MAX_VALUE;
        int minChunkX = SectionPos.blockToSectionCoord(origin.getX() - radius);
        int maxChunkX = SectionPos.blockToSectionCoord(origin.getX() + radius);
        int minChunkZ = SectionPos.blockToSectionCoord(origin.getZ() - radius);
        int maxChunkZ = SectionPos.blockToSectionCoord(origin.getZ() + radius);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof DiningTableBlockEntity table && table.isAvailableForPatron()) {
                        BlockPos pos = table.getBlockPos();
                        if (Math.abs(pos.getX() - origin.getX()) <= radius
                                && Math.abs(pos.getY() - origin.getY()) <= radius
                                && Math.abs(pos.getZ() - origin.getZ()) <= radius) {
                            double dist = pos.distSqr(origin);
                            if (dist < bestDist) {
                                bestDist = dist;
                                nearest = table;
                            }
                        }
                    }
                }
            }
        }
        return Optional.ofNullable(nearest);
    }
}
