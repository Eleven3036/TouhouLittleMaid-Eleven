package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import org.spongepowered.asm.mixin.Mixin;

/**
 * TODO port: 26.3 字体渲染重写为 PreparedTextBuilder，Font#drawInBatch 与
 * MultiBufferSource 已被移除，此处的 DisplayMode 修改暂时无等价注入点。
 * 先保留 Mixin 壳，待新的 gizmo 文本渲染 API 确认后再实现。
 */
@Mixin(targets = "net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives$Group")
public abstract class DrawableGizmoPrimitives$GroupMixin {
}
