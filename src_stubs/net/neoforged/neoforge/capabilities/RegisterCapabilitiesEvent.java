package net.neoforged.neoforge.capabilities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;

/**
 * 能力注册事件（编译期 + 最小运行期注册表）。
 * 真实 NeoForge 会在 mod 初始化阶段投递该事件。
 */
public class RegisterCapabilitiesEvent extends Event {
    public <T, C, E extends Entity> void registerEntity(EntityCapability<T, C> capability, EntityType<E> entityType,
                                                        EntityCapability.EntityProvider<T, E, C> provider) {
        capability.registerFor(entityType, provider);
    }

    public <T, C> void registerBlock(BlockCapability<T, C> capability, Block block,
                                     BlockCapability.BlockProvider<T, C> provider) {
        capability.registerFor(block, provider);
    }
}
