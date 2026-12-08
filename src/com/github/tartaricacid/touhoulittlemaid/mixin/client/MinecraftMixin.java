package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidCarryPackage;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 抱着女仆时，Alt + 右键任意位置即可放下。
 * <p>
 * 女仆被放在身前较低的位置，正常右键射线很难打中她，所以这里在右键使用入口统一拦截，
 * 不再依赖「射线命中女仆」。
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void tlmReleaseCarriedMaid(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        boolean carrying = false;
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof EntityMaid) {
                carrying = true;
                break;
            }
        }
        if (!carrying) {
            return;
        }
        boolean alt = InputConstants.isKeyDown(InputConstants.KEY_LALT)
                || InputConstants.isKeyDown(InputConstants.KEY_RALT);
        if (!alt) {
            return;
        }
        TouhouLittleMaid.LOGGER.info("[TLM-carry] client request release");
        ClientPacketDistributor.sendToServer(new MaidCarryPackage(MaidCarryPackage.RELEASE_ID));
        ci.cancel();
    }
}
