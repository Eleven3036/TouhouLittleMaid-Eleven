package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;

import java.util.function.Supplier;

/**
 * 实体/方块实体渲染器注册事件（Fabric 适配）。
 *
 * <p>直接落到 Fabric 的渲染注册 API；26.3 的原生私有注册方法由 Fabric 负责桥接。</p>
 */
public class EntityRenderersEvent extends Event {
    public static class RegisterRenderers extends EntityRenderersEvent {
        public <T extends Entity> void registerEntity(EntityType<? extends T> type,
                                                      EntityRendererProvider<T> provider) {
            EntityRendererRegistry.register(type, provider);
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        public <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntity(
                BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
            BlockEntityRendererRegistry.register((BlockEntityType) type, provider);
        }
    }

    public static class RegisterLayerDefinitions extends EntityRenderersEvent {
        public void registerLayerDefinition(ModelLayerLocation location,
                                            Supplier<LayerDefinition> supplier) {
            ModelLayerRegistry.registerModelLayer(location, supplier::get);
        }
    }
}
