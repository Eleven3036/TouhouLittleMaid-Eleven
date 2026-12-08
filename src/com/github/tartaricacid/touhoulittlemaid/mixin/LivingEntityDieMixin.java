package com.github.tartaricacid.touhoulittlemaid.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3 移植端没有 NeoForge 的死亡事件，这里手动补上（女仆击杀记录依赖它）。
 */
@Mixin(LivingEntity.class)
public class LivingEntityDieMixin {
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void tlmFireDeath(DamageSource source, CallbackInfo ci) {
        LivingDeathEvent event = new LivingDeathEvent((LivingEntity) (Object) this, source);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
