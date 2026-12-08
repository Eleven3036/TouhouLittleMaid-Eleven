package net.neoforged.neoforge.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class Tags {
    private Tags() {
    }

    public static final class Items {
        private Items() {
        }

        public static final TagKey<Item> SEEDS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "seeds"));
        public static final TagKey<Item> TOOLS_SHEAR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/shear"));
        public static final TagKey<Item> TOOLS_SHIELD = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/shield"));
        public static final TagKey<Item> TOOLS_CROSSBOW = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/crossbow"));
        public static final TagKey<Item> TOOLS_BOW = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/bow"));
        public static final TagKey<Item> TOOLS_FISHING_ROD = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/fishing_rod"));
        public static final TagKey<Item> TOOLS_TRIDENT = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/trident"));
        public static final TagKey<Item> GEMS_DIAMOND = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "gems/diamond"));
    }
}
