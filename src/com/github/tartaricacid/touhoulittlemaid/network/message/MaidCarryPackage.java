package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.advancements.maid.TriggerType;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

/**
 * Alt + 右键女仆：公主抱抱起 / 放下。
 * <p>
 * 服务端以「骑乘玩家」的方式实现，渲染层根据 {@code maid.getVehicle() instanceof Player} 播放公主抱姿态。
 * 这里不依赖原版 {@code startRiding} 的默认校验，全部使用 force 模式：
 * <ul>
 *     <li>26.3 的 {@code startRiding} 会对载具实体类型调用 {@code EntityType.canSerialize()}（玩家为 false），
 *     由 {@code EntityMixin#allowMaidToRide} 放行；</li>
 *     <li>{@code force=true} 跳过 {@code canRide}/{@code canAddPassenger} 校验。</li>
 * </ul>
 */
public record MaidCarryPackage(int id) implements CustomPacketPayload {
    /**
     * 特殊 id：放下当前抱着的女仆（不需要知道具体实体 id，避免客户端射线打不中女仆时无法放下）
     */
    public static final int RELEASE_ID = -1;
    public static final CustomPacketPayload.Type<MaidCarryPackage> TYPE = new CustomPacketPayload.Type<>(modLoc("maid_carry"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MaidCarryPackage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, MaidCarryPackage::id,
            MaidCarryPackage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MaidCarryPackage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                Player player = context.player();
                if (!(player instanceof ServerPlayer serverPlayer)) {
                    return;
                }
                // 放下当前抱着的女仆
                if (message.id() == RELEASE_ID) {
                    if (serverPlayer.getFirstPassenger() instanceof EntityMaid carried) {
                        carried.stopRiding();
                        syncPassengers(serverPlayer);
                        TouhouLittleMaid.LOGGER.info("[TLM-carry] released maid {}", carried.getId());
                    }
                    return;
                }
                Entity entity = serverPlayer.level().getEntity(message.id);
                if (!(entity instanceof EntityMaid maid)) {
                    TouhouLittleMaid.LOGGER.info("[TLM-carry] maid not found, id={}", message.id);
                    return;
                }
                if (!maid.isOwnedBy(serverPlayer)) {
                    TouhouLittleMaid.LOGGER.info("[TLM-carry] maid {} is not owned by player", maid.getId());
                    return;
                }
                if (serverPlayer.distanceToSqr(maid) > 64.0D) {
                    TouhouLittleMaid.LOGGER.info("[TLM-carry] maid {} too far", maid.getId());
                    return;
                }

                // 已经抱在手上：再次触发表示放下
                if (maid.getVehicle() == serverPlayer) {
                    maid.stopRiding();
                    syncPassengers(serverPlayer);
                    TouhouLittleMaid.LOGGER.info("[TLM-carry] maid {} released", maid.getId());
                    return;
                }

                // 退出坐垫/椅子/船等载具，并清除待命坐姿，否则 startRiding 会被状态卡住
                if (maid.isPassenger()) {
                    maid.stopRiding();
                }
                if (maid.isMaidInSittingPose()) {
                    maid.setInSittingPose(false);
                }
                if (!maid.getPassengers().isEmpty()) {
                    maid.ejectPassengers();
                }
                // 玩家身上已经有乘客时先清空，否则 canAddPassenger 会失败
                if (!serverPlayer.getPassengers().isEmpty()) {
                    serverPlayer.ejectPassengers();
                }

                // force=true：跳过 canRide/canAddPassenger；canSerialize 由 EntityMixin 放行
                boolean success = maid.startRiding(serverPlayer, true, true);
                TouhouLittleMaid.LOGGER.info("[TLM-carry] maid {} startRiding={}, vehicle={}",
                        maid.getId(), success,
                        maid.getVehicle() == null ? "null" : maid.getVehicle().getId());
                if (success) {
                    if (maid.isHomeModeEnable()) {
                        maid.setHomeModeEnable(false);
                    }
                    // 玩家作为载具时，原版不会把「玩家自己的乘客列表」同步给本人（玩家不追踪自己），
                    // 需要手动补一个 SetPassengers，否则客户端会让女仆停在原地不动。
                    syncPassengers(serverPlayer);
                    InitTrigger.MAID_EVENT.get().trigger(serverPlayer, TriggerType.PICKUP_MAID);
                }
            } catch (Throwable throwable) {
                // enqueueWork 的异常默认会被 future 吞掉，这里显式打印，便于排查
                TouhouLittleMaid.LOGGER.error("[TLM-carry] handle failed", throwable);
            }
        });
    }

    private static void syncPassengers(ServerPlayer player) {
        player.connection.send(new ClientboundSetPassengersPacket(player));
    }
}
