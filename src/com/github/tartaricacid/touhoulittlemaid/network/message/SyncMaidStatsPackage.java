package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.entity.data.StatsData;
import com.github.tartaricacid.touhoulittlemaid.network.client.SyncMaidStatsPackageProxy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

/**
 * 同步女仆的饥饿度、好感度、经验与雷击状态。
 * <p>
 * 原版依赖 NeoForge 附件自动同步，本移植版的内存附件没有同步能力，
 * 客户端会一直读到默认值，表现为好感度条为空、经验为 0。
 */
public record SyncMaidStatsPackage(int entityId, StatsData stats) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncMaidStatsPackage> TYPE =
            new CustomPacketPayload.Type<>(modLoc("sync_maid_stats"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncMaidStatsPackage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncMaidStatsPackage::entityId,
            StatsData.STREAM_CODEC, SyncMaidStatsPackage::stats,
            SyncMaidStatsPackage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncMaidStatsPackage message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> SyncMaidStatsPackageProxy.handle(message));
        }
    }
}
