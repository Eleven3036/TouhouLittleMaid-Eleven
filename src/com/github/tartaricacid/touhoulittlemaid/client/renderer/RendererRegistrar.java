package com.github.tartaricacid.touhoulittlemaid.client.renderer;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * 26.3 中 EntityRenderers/BlockEntityRenderers 的 register 为私有，NeoForge 才将其开放。
 * 这里用反射调用同一私有方法，行为与原先一致。
 */
public final class RendererRegistrar {
    private RendererRegistrar() {
    }

    public static <T extends Entity> void registerEntity(EntityType<? extends T> type,
                                                         EntityRendererProvider<T> provider) {
        try {
            var method = EntityRenderers.class.getDeclaredMethod("register", EntityType.class, EntityRendererProvider.class);
            method.setAccessible(true);
            method.invoke(null, type, provider);
        } catch (Throwable ignored) {
        }
    }

    public static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntity(
            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        try {
            var method = BlockEntityRenderers.class.getDeclaredMethod("register", BlockEntityType.class, BlockEntityRendererProvider.class);
            method.setAccessible(true);
            method.invoke(null, type, provider);
        } catch (Throwable ignored) {
        }
    }
}
