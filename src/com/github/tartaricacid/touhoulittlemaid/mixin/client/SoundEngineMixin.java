package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.api.client.sound.ICustomSoundBuffer;
import com.github.tartaricacid.touhoulittlemaid.client.sound.data.MaidSoundInstance;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.blaze3d.audio.SoundBuffer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * 女仆音效包的声音数据不在 sounds.json 里，需要像 NeoForge 的 PlaySoundSourceEvent 那样，
 * 在声音通道启动后把自定义 SoundBuffer 挂上去，否则只能播放 sounds.json 中的静音占位音频。
 */
@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Shadow
    @Final
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
            at = @At("HEAD"), cancellable = true)
    private void tlmSkipMaidSound(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (!(sound instanceof MaidSoundInstance maidSound)) {
            return;
        }
        EntityMaid maid = maidSound.getMaid();
        if (maid == null) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
            return;
        }
        double soundFrequency = maid.getConfigManager().getSoundFreq()
                * MaidConfig.GLOBAL_MAID_SOUND_FREQUENCY.get() / 100;
        if (soundFrequency < 1 && !maidSound.isTestSound() && Math.random() > soundFrequency) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }

    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
            at = @At("RETURN"))
    private void tlmAttachCustomSoundBuffer(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (cir.getReturnValue() != SoundEngine.PlayResult.STARTED) {
            return;
        }
        if (!(sound instanceof ICustomSoundBuffer custom)) {
            return;
        }
        SoundBuffer soundBuffer = custom.getSoundBuffer();
        if (soundBuffer == null) {
            return;
        }
        ChannelAccess.ChannelHandle handle = this.instanceToChannel.get(sound);
        if (handle == null) {
            return;
        }
        handle.execute(channel -> {
            channel.attachStaticBuffer(soundBuffer);
            channel.play();
        });
    }
}
