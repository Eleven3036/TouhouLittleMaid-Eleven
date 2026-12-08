package net.neoforged.neoforge.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 网络分发的 Fabric 适配层。
 *
 * <p>使用 Fabric 的 {@link ServerPlayNetworking#send} 完成实际发送，语义保持与 NeoForge
 * 同名方法一致（追踪实体/附近玩家/指定玩家）。payload 必须已在 Fabric
 * {@code PayloadTypeRegistry} 中注册，否则运行时会抛异常。</p>
 */
public final class PacketDistributor {
    private static final double DEFAULT_TRACKING_RANGE = 256.0;

    private PacketDistributor() {
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player == entity) {
                continue;
            }
            if (player.distanceToSqr(entity) <= DEFAULT_TRACKING_RANGE * DEFAULT_TRACKING_RANGE) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
        sendToPlayersTrackingEntity(entity, payload);
        if (entity instanceof ServerPlayer player) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y,
                                         double z, double distance, CustomPacketPayload payload) {
        double distanceSqr = distance * distance;
        for (ServerPlayer player : level.players()) {
            if (player == excluded) {
                continue;
            }
            if (player.distanceToSqr(x, y, z) <= distanceSqr) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
