package com.gildedtavern.entity.ai;

import com.gildedtavern.entity.PatronState;
import com.gildedtavern.entity.TavernPatronEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class LeaveTavernGoal extends Goal {
    private final TavernPatronEntity patron;
    @Nullable
    private BlockPos exitTarget;
    private int repathCooldown;

    public LeaveTavernGoal(TavernPatronEntity patron) {
        this.patron = patron;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        PatronState state = patron.getPatronState();
        return state == PatronState.LEAVING_HAPPY || state == PatronState.LEAVING_ANGRY;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        if (patron.level() instanceof ServerLevel sl) {
            patron.releaseTargetTable(sl);
            exitTarget = pickExitTarget(sl);
        }
        repathCooldown = 0;
        if (exitTarget != null) {
            patron.getNavigation().moveTo(exitTarget.getX() + 0.5D, exitTarget.getY(), exitTarget.getZ() + 0.5D, 1.0D);
        }
    }

    @Override
    public void tick() {
        if (!(patron.level() instanceof ServerLevel sl)) {
            return;
        }

        int remaining = patron.getLeaveTicks() - 1;
        patron.setLeaveTicks(remaining);

        if (remaining % 20 == 0) {
            if (patron.getPatronState() == PatronState.LEAVING_HAPPY) {
                sl.sendParticles(ParticleTypes.HEART,
                        patron.getX(), patron.getEyeY() + 0.2D, patron.getZ(),
                        2, 0.25D, 0.2D, 0.25D, 0.02D);
            } else {
                sl.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                        patron.getX(), patron.getEyeY() + 0.2D, patron.getZ(),
                        2, 0.25D, 0.2D, 0.25D, 0.02D);
            }
        }

        boolean arrived = exitTarget != null && patron.blockPosition().distSqr(exitTarget) <= 4.0D;
        boolean navDone = remaining < 180 && patron.getNavigation().isDone();
        if (remaining <= 0 || arrived || navDone) {
            patron.discard();
            return;
        }

        if (repathCooldown <= 0) {
            if (exitTarget != null) {
                patron.getNavigation().moveTo(exitTarget.getX() + 0.5D, exitTarget.getY(), exitTarget.getZ() + 0.5D, 1.0D);
            }
            repathCooldown = 20;
        } else {
            repathCooldown--;
        }
    }

    private BlockPos pickExitTarget(ServerLevel level) {
        BlockPos current = patron.blockPosition();
        BlockPos spawnPos = patron.getSpawnPos();
        if (spawnPos != null && spawnPos.distSqr(current) > 9.0D) {
            return spawnPos;
        }
        BlockPos signPos = patron.getHomeSignPos();
        if (signPos != null && signPos.distSqr(current) > 16.0D) {
            return signPos;
        }

        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = patron.getRandom().nextDouble() * Math.PI * 2.0D;
            double dist = 12.0D + patron.getRandom().nextDouble() * 6.0D;
            int tx = current.getX() + (int) Math.round(Math.cos(angle) * dist);
            int tz = current.getZ() + (int) Math.round(Math.sin(angle) * dist);
            for (int dy = 3; dy >= -3; dy--) {
                BlockPos candidate = new BlockPos(tx, current.getY() + dy, tz);
                if (isWalkableSpot(level, candidate)) {
                    return candidate;
                }
            }
        }
        return current.offset(12, 0, 0);
    }

    private static boolean isWalkableSpot(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        if (below.getCollisionShape(level, pos.below()).isEmpty() || !below.getFluidState().isEmpty()) {
            return false;
        }
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
    }
}
