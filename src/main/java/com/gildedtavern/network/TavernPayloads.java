package com.gildedtavern.network;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class TavernPayloads {
    private static final double MAX_INTERACT_DIST_SQR = 64.0;

    private TavernPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ToggleTavernPayload.TYPE, ToggleTavernPayload.STREAM_CODEC, TavernPayloads::handleToggle);
        registrar.playToServer(PurchaseUpgradePayload.TYPE, PurchaseUpgradePayload.STREAM_CODEC, TavernPayloads::handlePurchaseUpgrade);
        registrar.playToServer(WithdrawCoinsPayload.TYPE, WithdrawCoinsPayload.STREAM_CODEC, TavernPayloads::handleWithdrawCoins);
    }

    private static void handleToggle(ToggleTavernPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && isInRange(player, payload.signPos())
                    && player.level().getBlockEntity(payload.signPos()) instanceof TavernSignBlockEntity sign) {
                sign.toggleOpen();
            }
        });
    }

    private static void handlePurchaseUpgrade(PurchaseUpgradePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && isInRange(player, payload.signPos())
                    && player.level().getBlockEntity(payload.signPos()) instanceof TavernSignBlockEntity sign) {
                sign.purchaseUpgrade(payload.upgradeBit());
            }
        });
    }

    private static void handleWithdrawCoins(WithdrawCoinsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && isInRange(player, payload.signPos())
                    && player.level().getBlockEntity(payload.signPos()) instanceof TavernSignBlockEntity sign) {
                sign.withdrawCoins(player, payload.amount());
            }
        });
    }

    private static boolean isInRange(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.distanceToSqr(Vec3.atCenterOf(pos)) <= MAX_INTERACT_DIST_SQR;
    }

    public record ToggleTavernPayload(BlockPos signPos) implements CustomPacketPayload {
        public static final Type<ToggleTavernPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "toggle_tavern"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleTavernPayload> STREAM_CODEC =
                StreamCodec.composite(BlockPos.STREAM_CODEC, ToggleTavernPayload::signPos, ToggleTavernPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record PurchaseUpgradePayload(BlockPos signPos, int upgradeBit) implements CustomPacketPayload {
        public static final Type<PurchaseUpgradePayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "purchase_upgrade"));

        public static final StreamCodec<RegistryFriendlyByteBuf, PurchaseUpgradePayload> STREAM_CODEC =
                StreamCodec.composite(
                        BlockPos.STREAM_CODEC, PurchaseUpgradePayload::signPos,
                        ByteBufCodecs.VAR_INT, PurchaseUpgradePayload::upgradeBit,
                        PurchaseUpgradePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record WithdrawCoinsPayload(BlockPos signPos, int amount) implements CustomPacketPayload {
        public static final Type<WithdrawCoinsPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "withdraw_coins"));

        public static final StreamCodec<RegistryFriendlyByteBuf, WithdrawCoinsPayload> STREAM_CODEC =
                StreamCodec.composite(
                        BlockPos.STREAM_CODEC, WithdrawCoinsPayload::signPos,
                        ByteBufCodecs.VAR_INT, WithdrawCoinsPayload::amount,
                        WithdrawCoinsPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
