package com.gildedtavern.network;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class TavernPayloads {
    private static final String PROTOCOL_VERSION = "1";
    private static final double MAX_INTERACT_DIST_SQR = 64.0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GildedTavernMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    private static boolean registered = false;

    private TavernPayloads() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        CHANNEL.registerMessage(
                packetId++,
                ToggleTavernPayload.class,
                ToggleTavernPayload::encode,
                ToggleTavernPayload::decode,
                TavernPayloads::handleToggle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                packetId++,
                PurchaseUpgradePayload.class,
                PurchaseUpgradePayload::encode,
                PurchaseUpgradePayload::decode,
                TavernPayloads::handlePurchaseUpgrade,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                packetId++,
                WithdrawCoinsPayload.class,
                WithdrawCoinsPayload::encode,
                WithdrawCoinsPayload::decode,
                TavernPayloads::handleWithdrawCoins,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    private static void handleToggle(ToggleTavernPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && isInRange(player, payload.signPos())
                    && player.level().getBlockEntity(payload.signPos()) instanceof TavernSignBlockEntity sign) {
                sign.toggleOpen();
            }
        });
        context.setPacketHandled(true);
    }

    private static void handlePurchaseUpgrade(PurchaseUpgradePayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && isInRange(player, payload.signPos())
                    && player.level().getBlockEntity(payload.signPos()) instanceof TavernSignBlockEntity sign) {
                sign.purchaseUpgrade(payload.upgradeBit());
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleWithdrawCoins(WithdrawCoinsPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && isInRange(player, payload.signPos())
                    && player.level().getBlockEntity(payload.signPos()) instanceof TavernSignBlockEntity sign) {
                sign.withdrawCoins(player, payload.amount());
            }
        });
        context.setPacketHandled(true);
    }

    private static boolean isInRange(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos) && player.distanceToSqr(Vec3.atCenterOf(pos)) <= MAX_INTERACT_DIST_SQR;
    }

    public record ToggleTavernPayload(BlockPos signPos) {
        public static void encode(ToggleTavernPayload msg, FriendlyByteBuf buf) {
            buf.writeBlockPos(msg.signPos());
        }

        public static ToggleTavernPayload decode(FriendlyByteBuf buf) {
            return new ToggleTavernPayload(buf.readBlockPos());
        }
    }

    public record PurchaseUpgradePayload(BlockPos signPos, int upgradeBit) {
        public static void encode(PurchaseUpgradePayload msg, FriendlyByteBuf buf) {
            buf.writeBlockPos(msg.signPos());
            buf.writeVarInt(msg.upgradeBit());
        }

        public static PurchaseUpgradePayload decode(FriendlyByteBuf buf) {
            return new PurchaseUpgradePayload(buf.readBlockPos(), buf.readVarInt());
        }
    }

    public record WithdrawCoinsPayload(BlockPos signPos, int amount) {
        public static void encode(WithdrawCoinsPayload msg, FriendlyByteBuf buf) {
            buf.writeBlockPos(msg.signPos());
            buf.writeVarInt(msg.amount());
        }

        public static WithdrawCoinsPayload decode(FriendlyByteBuf buf) {
            return new WithdrawCoinsPayload(buf.readBlockPos(), buf.readVarInt());
        }
    }
}
