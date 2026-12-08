package com.github.tartaricacid.touhoulittlemaid.mixin;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 移植端没有 NeoForge 的骑乘事件，这里手动补上（女仆可骑乘开关依赖它）。
 */
@Mixin(Entity.class)
public class EntityMountMixin {
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("HEAD"), cancellable = true)
    private void tlmFireEntityMount(Entity vehicle, boolean force, boolean suppress, CallbackInfoReturnable<Boolean> cir) {
        EntityMountEvent event = new EntityMountEvent((Entity) (Object) this, vehicle, true);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            cir.setReturnValue(false);
        }
    }
}
