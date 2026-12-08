package net.neoforged.neoforge.registries;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DeferredItem<T extends Item> extends DeferredHolder<Item, T> {
    public DeferredItem(String modId, String name) {
        super(modId, name);
    }

    public static <T extends Item> DeferredItem<T> createItem(Identifier id) {
        return new DeferredItem<>(id.getNamespace(), id.getPath());
    }

    public ItemStack toStack() {
        return new ItemStack(get());
    }


}
