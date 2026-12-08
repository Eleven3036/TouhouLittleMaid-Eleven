package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.api.mixin.IPlayerMixin;
import com.github.tartaricacid.touhoulittlemaid.data.ChatTokensAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.MaidNumAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.PowerAttachment;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentCompat;
import net.neoforged.neoforge.attachment.AttachmentType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin implements IPlayerMixin {
    @Unique
    private long removeVehicleTimestamp = -1L;

    @Inject(method = "removeVehicle()V", at = @At("HEAD"))
    private void tlmRemoveVehicle(CallbackInfo ci) {
        removeVehicleTimestamp = Util.getMillis();
    }

    @Override
    public boolean tlmInRemoveVehicleCooldown() {
        // 三秒冷却时间
        return Util.getMillis() - removeVehicleTimestamp < 3000;
    }

    @Inject(method = "wantsToStopRiding()Z", at = @At("HEAD"), cancellable = true)
    private void tlmWantsToStopRiding(CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (player.isShiftKeyDown() && player.getVehicle() instanceof EntityBroom) {
            cir.setReturnValue(false);
        }
    }

    /**
     * 内存附件没有自动持久化能力，这里手动写入玩家存档。
     */
    @Inject(method = "addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V", at = @At("TAIL"))
    private void tlmSaveAttachments(ValueOutput output, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        output.store("tlm_maid_num", codecOf(InitDataAttachment.MAID_NUM.get()),
                AttachmentCompat.getData(player, InitDataAttachment.MAID_NUM));
        output.store("tlm_power", codecOf(InitDataAttachment.POWER_NUM.get()),
                AttachmentCompat.getData(player, InitDataAttachment.POWER_NUM));
        output.store("tlm_chat_tokens", codecOf(InitDataAttachment.CHAT_TOKENS.get()),
                AttachmentCompat.getData(player, InitDataAttachment.CHAT_TOKENS));
    }

    @Inject(method = "readAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
    private void tlmReadAttachments(ValueInput input, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        input.read("tlm_maid_num", codecOf(InitDataAttachment.MAID_NUM.get()))
                .ifPresent(data -> AttachmentCompat.setData(player, InitDataAttachment.MAID_NUM, data));
        input.read("tlm_power", codecOf(InitDataAttachment.POWER_NUM.get()))
                .ifPresent(data -> AttachmentCompat.setData(player, InitDataAttachment.POWER_NUM, data));
        input.read("tlm_chat_tokens", codecOf(InitDataAttachment.CHAT_TOKENS.get()))
                .ifPresent(data -> AttachmentCompat.setData(player, InitDataAttachment.CHAT_TOKENS, data));
    }

    @SuppressWarnings("unchecked")
    @Unique
    private static <T> Codec<T> codecOf(AttachmentType<T> type) {
        Object codec = type.codec();
        if (codec instanceof MapCodec<?> mapCodec) {
            return ((MapCodec<T>) mapCodec).codec();
        }
        return (Codec<T>) codec;
    }
}
