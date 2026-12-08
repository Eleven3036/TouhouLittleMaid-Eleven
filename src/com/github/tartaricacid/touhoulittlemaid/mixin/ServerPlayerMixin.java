package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentCompat;
import net.neoforged.neoforge.attachment.AttachmentType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 玩家死亡重生时，原版会创建新的 ServerPlayer 实体。
 * 内存附件不会自动复制，这里手动把女仆数量、灵力、聊天令牌带到新实体上。
 */
@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "restoreFrom(Lnet/minecraft/server/level/ServerPlayer;Z)V", at = @At("TAIL"))
    private void tlmCopyAttachments(ServerPlayer oldPlayer, boolean keepInventory, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        tlmCopy(self, oldPlayer, InitDataAttachment.MAID_NUM);
        tlmCopy(self, oldPlayer, InitDataAttachment.POWER_NUM);
        tlmCopy(self, oldPlayer, InitDataAttachment.CHAT_TOKENS);
    }

    @Unique
    private static <T> void tlmCopy(ServerPlayer target, ServerPlayer source, java.util.function.Supplier<AttachmentType<T>> type) {
        T data = AttachmentCompat.getExistingDataOrNull(source, type);
        if (data != null) {
            AttachmentCompat.setData(target, type, data);
        }
    }
}
