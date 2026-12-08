package net.neoforged.neoforge.transfer.item;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 物品相关便捷方法。
 */
public final class ItemUtil {
    private ItemUtil() {
    }

    public static ItemStack getStack(ResourceHandler<ItemResource> handler, int index) {
        ItemResource resource = handler.getResource(index);
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return resource.toStack(handler.getAmountAsInt(index));
    }

    /**
     * 向指定槽位插入物品，返回剩余物品堆。
     */
    public static ItemStack insertItemReturnRemaining(ResourceHandler<ItemResource> handler, int index,
                                                      ItemStack stack, boolean simulate,
                                                      @javax.annotation.Nullable TransactionContext parent) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction transaction = Transaction.open(parent)) {
            int inserted = handler.insert(index, ItemResource.of(stack), stack.getCount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
            int leftover = stack.getCount() - inserted;
            return leftover <= 0 ? ItemStack.EMPTY : stack.copyWithCount(leftover);
        }
    }

    /**
     * 向整个处理器插入物品，返回剩余物品堆。
     */
    public static ItemStack insertItemReturnRemaining(ResourceHandler<ItemResource> handler, ItemStack stack,
                                                      boolean simulate,
                                                      @javax.annotation.Nullable TransactionContext parent) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction transaction = Transaction.open(parent)) {
            int inserted = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
            int leftover = stack.getCount() - inserted;
            return leftover <= 0 ? ItemStack.EMPTY : stack.copyWithCount(leftover);
        }
    }
}
