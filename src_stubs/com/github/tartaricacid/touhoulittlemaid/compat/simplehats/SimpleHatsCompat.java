package com.github.tartaricacid.touhoulittlemaid.compat.simplehats;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;

/**
 * 编译期占位。真实实现位于 compat 包（构建时被排除）。
 */
public final class SimpleHatsCompat {
    private SimpleHatsCompat() {
    }

    public static void init() {
    }

    public static boolean isHatItem(ItemStack stack) {
        return false;
    }

    public static void extract(ItemStackRenderState renderState, ItemStack stack) {
    }

    public static void submit(ItemStackRenderState renderState, PoseStack poseStack, Object submitNode, Object camera) {
    }
}
