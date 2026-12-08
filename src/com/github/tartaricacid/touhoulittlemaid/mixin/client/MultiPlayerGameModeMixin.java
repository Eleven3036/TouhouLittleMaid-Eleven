package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidCarryPackage;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Alt + 右键女仆时发抱起的网络包，并取消原版交互（避免同时打开女仆界面）。
 * <p>
 * 另外：当女仆已经被自己抱在手上时，潜行 + 右键也可以直接放下（避免女仆贴在身前时射线打不中）。
 * 注意仅在「自己正抱着该女仆」时拦截潜行右键，普通女仆的潜行右键仍保留原版的坐下/站起功能。
 */
@Mixin(value = MultiPlayerGameMode.class, priority = 900)
public class MultiPlayerGameModeMixin {
    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void tlmCarryMaid(Player player, Entity target, EntityHitResult hitResult, InteractionHand hand,
                              CallbackInfoReturnable<InteractionResult> cir) {
        if (hand != InteractionHand.MAIN_HAND || !(target instanceof EntityMaid maid)) {
            return;
        }
        boolean alt = InputConstants.isKeyDown(InputConstants.KEY_LALT)
                || InputConstants.isKeyDown(InputConstants.KEY_RALT);
        boolean carriedBySelf = maid.getVehicle() == player;
        if (!alt && !(carriedBySelf && player.isShiftKeyDown())) {
            return;
        }
        TouhouLittleMaid.LOGGER.info("[TLM-carry] client send, id={}, alt={}, carried={}",
                maid.getId(), alt, carriedBySelf);
        ClientPacketDistributor.sendToServer(new MaidCarryPackage(target.getId()));
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
