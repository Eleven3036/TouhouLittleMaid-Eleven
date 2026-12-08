package com.github.tartaricacid.touhoulittlemaid.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 移植端没有 NeoForge 的实体交互事件，这里手动补上。
 * <p>
 * 依赖它的功能：椅子放到船上、实体 ID 复制物品。
 */
@Mixin(Player.class)
public class PlayerInteractOnMixin {
    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void tlmFireEntityInteract(Entity target, InteractionHand hand, Vec3 hitVec,
                                       CallbackInfoReturnable<InteractionResult> cir) {
        PlayerInteractEvent.EntityInteract event =
                new PlayerInteractEvent.EntityInteract((Player) (Object) this, hand, target);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
