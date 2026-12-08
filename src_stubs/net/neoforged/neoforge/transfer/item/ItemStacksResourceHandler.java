package net.neoforged.neoforge.transfer.item;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.StacksResourceHandler;

/**
 * 以 ItemStack 列表为基础的物品资源处理器。
 */
public class ItemStacksResourceHandler extends StacksResourceHandler<ItemStack, ItemResource> {
    public ItemStacksResourceHandler(int size) {
        super(size);
    }

    public ItemStacksResourceHandler(NonNullList<ItemStack> stacks) {
        super(stacks);
    }
}
