package com.gildedtavern.entity;

import com.gildedtavern.GildedTavernConfig;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class TavernWaveManager {
    private TavernWaveManager() {
    }

    public static void tick(ServerLevel level, TavernSignBlockEntity sign) {
        List<UUID> active = sign.getActivePatronUuids();
        boolean pruned = active.removeIf(uuid -> {
            Entity entity = level.getEntity(uuid);
            return !(entity instanceof TavernPatronEntity patron) || !patron.isAlive() || !patron.isPatronActiveState();
        });
        if (pruned) {
            sign.setChanged();
        }

        if (!sign.isOpen()) {
            return;
        }

        int baseInterval = GildedTavernConfig.waveIntervalTicks();
        int interval = sign.isRushHourActive() ? Math.max(40, baseInterval / 2) : baseInterval;
        if (level.getGameTime() % interval != 0) {
            return;
        }

        int availableTables = sign.countAvailableTables(level);
        if (availableTables <= 0) {
            return;
        }

        int unseatedSeeking = 0;
        for (UUID uuid : active) {
            if (level.getEntity(uuid) instanceof TavernPatronEntity patron
                    && patron.getPatronState() == PatronState.SEEKING_TABLE
                    && patron.getTargetTablePos() == null) {
                unseatedSeeking++;
            }
        }
        if (availableTables <= unseatedSeeking) {
            return;
        }

        int maxPatrons = GildedTavernConfig.maxPatronsPerSign();
        int ratingTarget = Math.max(1, Math.round(sign.getRating() * 1.5F));
        if (sign.isRushHourActive()) {
            ratingTarget = Math.min(maxPatrons, ratingTarget + 2);
        }
        int targetConcurrent = Math.min(maxPatrons, ratingTarget);
        if (active.size() >= targetConcurrent) {
            return;
        }

        BlockPos spawnPos = resolvePatronSpawnPos(level, sign);
        if (spawnPos == null) {
            return;
        }

        if (!sign.isRushHourActive() && level.random.nextFloat() < 0.25F) {
            List<List<BlockPos>> clusters = sign.findAdjacentTableClusters(level, 2, 3);
            if (!clusters.isEmpty()) {
                List<BlockPos> cluster = clusters.get(level.random.nextInt(clusters.size()));
                int partySize = Math.min(cluster.size(), maxPatrons - active.size());
                if (partySize >= 2) {
                    spawnParty(level, sign, spawnPos, cluster.subList(0, partySize));
                    return;
                }
            }
        }

        spawnSinglePatron(level, sign, spawnPos, null, 0, null);
    }

    private static void spawnParty(ServerLevel level, TavernSignBlockEntity sign, BlockPos spawnPos, List<BlockPos> tableCluster) {
        UUID partyId = UUID.randomUUID();
        int spawned = 0;
        for (BlockPos tablePos : tableCluster) {
            if (level.getBlockEntity(tablePos) instanceof DiningTableBlockEntity table && table.isAvailableForPatron()) {
                if (spawnSinglePatron(level, sign, spawnPos, partyId, tableCluster.size(), table)) {
                    spawned++;
                }
            }
        }
        if (spawned >= 2) {
            sign.registerParty(partyId, spawned);
        }
    }

    private static boolean spawnSinglePatron(
            ServerLevel level,
            TavernSignBlockEntity sign,
            BlockPos spawnPos,
            @Nullable UUID partyId,
            int partySize,
            @Nullable DiningTableBlockEntity preclaimedTable
    ) {
        TavernPatronEntity patron = ModEntities.TAVERN_PATRON.get().create(level);
        if (patron == null) {
            return false;
        }

        patron.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        patron.setVariant(pickVariantForTimeAndRating(level, sign));
        patron.setHomeSignPos(sign.getBlockPos());
        patron.setSpawnPos(spawnPos);
        patron.setEntryWaypointPos(sign.pickNearestThreshold(spawnPos));
        if (partyId != null) {
            patron.setPartyId(partyId);
            patron.setPartySize(partySize);
        }
        if (preclaimedTable != null) {
            Optional<BlockPos> seat = preclaimedTable.findSeatPosition();
            if (seat.isPresent()) {
                preclaimedTable.setSeatedPatronUuid(patron.getUUID());
                patron.setTargetTablePos(preclaimedTable.getBlockPos().immutable());
                patron.setSeatPos(seat.get().immutable());
            }
        }
        patron.setPatronState(PatronState.SEEKING_TABLE);

        if (level.addFreshEntity(patron)) {
            sign.getActivePatronUuids().add(patron.getUUID());
            sign.setChanged();
            return true;
        }
        if (preclaimedTable != null && patron.getUUID().equals(preclaimedTable.getSeatedPatronUuid())) {
            preclaimedTable.setSeatedPatronUuid(null);
        }
        return false;
    }

    @Nullable
    public static BlockPos resolvePatronSpawnPos(ServerLevel level, TavernSignBlockEntity sign) {
        if (sign.hasThresholds()) {
            List<BlockPos> thresholds = sign.getDiscoveredThresholds();
            BlockPos threshold = thresholds.get(level.random.nextInt(thresholds.size()));
            BlockPos nearThreshold = findInRing(level, threshold, level.random, 2, 5, 16);
            if (nearThreshold != null) {
                return nearThreshold;
            }
        }
        return findSpawnPosition(level, sign.getBlockPos(), level.random);
    }

    private static PatronVariant pickVariantForTimeAndRating(ServerLevel level, TavernSignBlockEntity sign) {
        long dayTime = level.getDayTime() % 24000L;
        float rating = sign.getRating();
        boolean vipReception = sign.hasUpgrade(TavernSignBlockEntity.UPGRADE_VIP_RECEPTION);

        int adventurerWeight;
        int minerWeight;
        int farmerWeight;
        int mageWeight;
        int vipWeight;

        if (dayTime < 6000L) {
            farmerWeight = 40;
            minerWeight = 35;
            adventurerWeight = 15;
            mageWeight = 5;
            vipWeight = rating >= 3.5F ? 5 : 0;
        } else if (dayTime < 12000L) {
            adventurerWeight = 30;
            farmerWeight = 25;
            minerWeight = 25;
            mageWeight = rating >= 2.5F ? 15 : 5;
            vipWeight = rating >= 3.5F ? 8 : 0;
        } else {
            adventurerWeight = 30;
            minerWeight = 10;
            farmerWeight = 10;
            mageWeight = 25;
            vipWeight = rating >= 3.0F ? Math.max(10, Math.round((rating - 2.5F) * 20.0F)) : 5;
        }

        if (vipReception) {
            mageWeight *= 2;
            vipWeight = Math.max(12, vipWeight * 2);
        }

        RandomSource random = level.random;
        int total = adventurerWeight + minerWeight + farmerWeight + mageWeight + vipWeight;
        int roll = random.nextInt(total);
        if (roll < adventurerWeight) {
            return PatronVariant.ADVENTURER;
        }
        roll -= adventurerWeight;
        if (roll < minerWeight) {
            return PatronVariant.MINER;
        }
        roll -= minerWeight;
        if (roll < farmerWeight) {
            return PatronVariant.FARMER;
        }
        roll -= farmerWeight;
        if (roll < mageWeight) {
            return PatronVariant.MAGE;
        }
        return PatronVariant.VIP_KNIGHT;
    }

    @Nullable
    private static BlockPos findSpawnPosition(ServerLevel level, BlockPos signPos, RandomSource random) {
        BlockPos outer = findInRing(level, signPos, random, 8, 14, 16);
        if (outer != null) {
            return outer;
        }
        return findInRing(level, signPos, random, 2, 7, 16);
    }

    @Nullable
    private static BlockPos findInRing(ServerLevel level, BlockPos origin, RandomSource random, int minRadius, int maxRadius, int attempts) {
        for (int i = 0; i < attempts; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double dist = minRadius + random.nextDouble() * (maxRadius - minRadius);
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * dist);
            for (int dy = 3; dy >= -3; dy--) {
                BlockPos candidate = new BlockPos(x, origin.getY() + dy, z);
                if (isValidSpawnPos(level, candidate)) {
                    return candidate.immutable();
                }
            }
        }
        return null;
    }

    private static boolean isValidSpawnPos(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        if (below.getCollisionShape(level, pos.below()).isEmpty() || !below.getFluidState().isEmpty()) {
            return false;
        }
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getFluidState(pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                && level.getFluidState(pos.above()).isEmpty();
    }
}
