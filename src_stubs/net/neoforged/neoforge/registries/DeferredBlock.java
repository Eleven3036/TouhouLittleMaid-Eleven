package net.neoforged.neoforge.registries;

import net.minecraft.world.level.block.Block;

public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> {
    public DeferredBlock(String modId, String name) {
        super(modId, name);
    }
}
