package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.attachment.AttachmentType;

public final class NeoForgeRegistries {
    public static final ResourceKey<Registry<EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "entity_data_serializers"));

    public static final class Keys {
        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = null;

        private Keys() {
        }
    }

    private NeoForgeRegistries() {
    }
}
