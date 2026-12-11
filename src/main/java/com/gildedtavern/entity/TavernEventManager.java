package com.gildedtavern.entity;

import com.gildedtavern.blockentity.TavernEventType;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class TavernEventManager {
    public static final int RUSH_HOUR_DURATION_TICKS = 3600;
    public static final int MYSTERY_CRITIC_TIMEOUT_TICKS = 3600;

    private TavernEventManager() {
    }

    public static void tick(ServerLevel level, TavernSignBlockEntity sign) {
        if (sign.getActiveEvent() != TavernEventType.NONE) {
            int remaining = sign.getEventTicksRemaining() - 1;
            if (remaining <= 0) {
                sign.clearActiveEvent();
            } else {
                sign.setEventTicksRemaining(remaining);
            }
            return;
        }

        if (!sign.isOpen() || sign.countAvailableTables(level) <= 0) {
            return;
        }

        int cooldown = sign.getNextEventCooldown();
        if (cooldown <= 0) {
            sign.resetNextEventCooldown(level.random);
            return;
        }

        if (cooldown == 1) {
            TavernEventType next = level.random.nextBoolean() ? TavernEventType.RUSH_HOUR : TavernEventType.MYSTERY_CRITIC;
            triggerEvent(level, sign, next);
            sign.resetNextEventCooldown(level.random);
        } else {
            sign.setNextEventCooldown(cooldown - 1);
        }
    }

    public static boolean triggerEvent(ServerLevel level, TavernSignBlockEntity sign, TavernEventType type) {
        if (type == TavernEventType.NONE) {
            sign.clearActiveEvent();
            return true;
        }

        if (type == TavernEventType.RUSH_HOUR) {
            sign.startEvent(TavernEventType.RUSH_HOUR, RUSH_HOUR_DURATION_TICKS);
            broadcastNearby(level, sign.getBlockPos(),
                    Component.translatable("event.gilded_tavern.rush_hour.start").withStyle(ChatFormatting.GOLD),
                    SoundEvents.BELL_RESONATE);
            return true;
        }

        if (type == TavernEventType.MYSTERY_CRITIC) {
            if (sign.countAvailableTables(level) <= 0) {
                return false;
            }
            BlockPos spawnPos = TavernWaveManager.resolvePatronSpawnPos(level, sign);
            if (spawnPos == null) {
                return false;
            }
            TavernPatronEntity critic = ModEntities.TAVERN_PATRON.get().create(level);
            if (critic == null) {
                return false;
            }
            critic.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            critic.setVariant(PatronVariant.MYSTERY_CRITIC);
            critic.setHomeSignPos(sign.getBlockPos());
            critic.setSpawnPos(spawnPos);
            critic.setEntryWaypointPos(sign.pickNearestThreshold(spawnPos));
            critic.setPatronState(PatronState.SEEKING_TABLE);

            if (level.addFreshEntity(critic)) {
                sign.getActivePatronUuids().add(critic.getUUID());
                sign.startEvent(TavernEventType.MYSTERY_CRITIC, MYSTERY_CRITIC_TIMEOUT_TICKS);
                broadcastNearby(level, sign.getBlockPos(),
                        Component.translatable("event.gilded_tavern.mystery_critic.start").withStyle(ChatFormatting.YELLOW),
                        SoundEvents.EXPERIENCE_ORB_PICKUP);
                return true;
            }
        }
        return false;
    }

    public static void broadcastNearby(ServerLevel level, BlockPos origin, Component message, net.minecraft.sounds.SoundEvent sound) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(origin) <= 2304.0D) {
                player.sendSystemMessage(message);
                level.playSound(null, player.blockPosition(), sound, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
        }
    }
}
