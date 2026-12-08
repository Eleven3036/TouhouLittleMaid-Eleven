package com.github.tartaricacid.touhoulittlemaid.network.message;

import net.neoforged.neoforge.attachment.AttachmentCompat;

import com.github.tartaricacid.touhoulittlemaid.entity.data.ConfigData;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskData;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment.CONFIG;
import static com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment.TASK;
import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

/**
 * 双向同步女仆的配置与任务数据（工作模式、日程、家范围）。
 * <p>
 * 原版依赖 NeoForge 附件自动同步，本移植版的内存附件没有同步能力，
 * 客户端会一直读到默认值，表现为重启/GUI 显示回默认。
 */
public record MaidSubConfigPackage(int id, ConfigData configData, TaskData taskData) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MaidSubConfigPackage> TYPE = new CustomPacketPayload.Type<>(modLoc("maid_sub_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MaidSubConfigPackage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, MaidSubConfigPackage::id,
            ConfigData.STREAM_CODEC, MaidSubConfigPackage::configData,
            TaskData.STREAM_CODEC, MaidSubConfigPackage::taskData,
            MaidSubConfigPackage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MaidSubConfigPackage message, IPayloadContext context) {
        boolean serverbound = context.flow().isServerbound();
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(message.id);
            if (!(entity instanceof EntityMaid maid)) {
                return;
            }
            if (serverbound) {
                // 客户端只允许提交配置开关，任务与日程由服务端逻辑写入
                if (player instanceof ServerPlayer sender && maid.isOwnedBy(sender)) {
                    AttachmentCompat.setData(maid, CONFIG, message.configData);
                }
            } else {
                AttachmentCompat.setData(maid, CONFIG, message.configData);
                AttachmentCompat.setData(maid, TASK, message.taskData);
            }
        });
    }
}
