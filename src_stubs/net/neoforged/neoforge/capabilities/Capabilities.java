package net.neoforged.neoforge.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * NeoForge 标准能力常量集（仅项目实际用到的物品搬运能力）。
 */
public final class Capabilities {
    private Capabilities() {
    }

    public static final class Item {
        private Item() {
        }

        public static final EntityCapability<ResourceHandler<ItemResource>, Direction> ENTITY =
                EntityCapability.createSided(Identifier.fromNamespaceAndPath("neoforge", "item_entity"),
                        ResourceHandler.asClass());

        public static final BlockCapability<ResourceHandler<ItemResource>, Direction> BLOCK =
                BlockCapability.createSided(Identifier.fromNamespaceAndPath("neoforge", "item_block"),
                        ResourceHandler.asClass());

        public static EntityCapability<ResourceHandler<ItemResource>, Direction> entity() {
            return ENTITY;
        }

        public static BlockCapability<ResourceHandler<ItemResource>, Direction> block() {
            return BLOCK;
        }
    }
}
