package net.neoforged.neoforge.client.extensions.common;

import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;

public class RegisterClientExtensionsEvent extends Event {
    public void registerBlock(IClientBlockExtensions extensions, Block... blocks) {
    }
}
