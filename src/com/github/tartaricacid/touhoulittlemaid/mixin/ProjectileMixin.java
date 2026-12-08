package com.github.tartaricacid.touhoulittlemaid.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 移植端没有 NeoForge 的投射物命中事件，这里手动补上（女仆弓箭友伤豁免依赖它）。
 */
@Mixin(Projectile.class)
public class ProjectileMixin {
    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
    private void tlmFireProjectileImpact(HitResult hitResult, CallbackInfoReturnable<ProjectileDeflection> cir) {
        ProjectileImpactEvent event = new ProjectileImpactEvent((Projectile) (Object) this, hitResult);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            cir.setReturnValue(ProjectileDeflection.NONE);
        }
    }
}
