package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.GeckoUpdateManager;
import com.github.tartaricacid.touhoulittlemaid.client.event.CompassRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.MaidAreaRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.ScrollRenderEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.WirelessIORenderEvent;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.RenderContextManager;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(at = @At(value = "HEAD"), method = "render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V")
    private void beforeRenderLevel(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, GpuBufferSlice terrainFog, Vector4f fogColor, boolean shouldRenderSky, boolean isFrozen, CallbackInfo ci) {
        RenderContextManager.setRenderingLevel(true);
    }

    @Inject(at = @At(value = "HEAD"), method = "finalizeGizmoCollection")
    private void tlmRenderGizmos(CallbackInfo ci) {
        // 26.3 用 Gizmos 渲染，替代 NeoForge 的 RenderLevelStageEvent
        WirelessIORenderEvent.render();
        MaidAreaRenderEvent.render();
        CompassRenderEvent.render();
        ScrollRenderEvent.render();
    }

    @Inject(at = @At(value = "RETURN"), method = "render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V")
    private void afterRenderLevel(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, GpuBufferSlice terrainFog, Vector4f fogColor, boolean shouldRenderSky, boolean isFrozen, CallbackInfo ci) {
        GeckoUpdateManager.updateRemaining(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
        RenderContextManager.setRenderingLevel(false);
        GeckoUpdateManager.finalizeFrame();
    }
}
