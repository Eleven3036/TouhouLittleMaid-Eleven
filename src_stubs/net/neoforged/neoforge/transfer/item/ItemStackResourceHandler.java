package net.neoforged.neoforge.transfer.item;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 单个物品堆的资源处理器抽象（相当于一个槽位）。
 */
public abstract class ItemStackResourceHandler implements ResourceHandler<ItemResource> {
    protected abstract ItemStack getStack();

    protected abstract void setStack(ItemStack stack);

    protected boolean isValid(ItemResource resource) {
        return true;
    }

    protected int getCapacity(ItemResource resource) {
        return resource == null || resource.isEmpty() ? 64 : resource.getMaxStackSize();
    }

    protected void onRootCommit(ItemStack originalState) {
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public ItemResource getResource(int index) {
        checkIndex(index);
        return ItemResource.of(getStack());
    }

    @Override
    public int getAmountAsInt(int index) {
        checkIndex(index);
        return getStack().getCount();
    }

    @Override
    public int getCapacityAsInt(int index, ItemResource resource) {
        checkIndex(index);
        return getCapacity(resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        checkIndex(index);
        if (resource == null || resource.isEmpty() || amount <= 0 || !isValid(resource)) {
            return 0;
        }
        ItemStack current = getStack();
        if (!current.isEmpty() && !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int capacity = Math.min(getCapacity(resource), resource.getMaxStackSize());
        int inserted = Math.min(amount, Math.max(0, capacity - current.getCount()));
        if (inserted <= 0) {
            return 0;
        }
        ItemStack original = current.copy();
        setStack(current.isEmpty()
                ? resource.toStack(inserted)
                : current.copyWithCount(current.getCount() + inserted));
        Transaction.addRollback(transaction, () -> setStack(original));
        Transaction.addCommit(transaction, () -> onRootCommit(original));
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        checkIndex(index);
        if (resource == null || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        ItemStack current = getStack();
        if (current.isEmpty() || !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        if (extracted <= 0) {
            return 0;
        }
        ItemStack original = current.copy();
        setStack(extracted >= current.getCount() ? ItemStack.EMPTY : current.copyWithCount(current.getCount() - extracted));
        Transaction.addRollback(transaction, () -> setStack(original));
        Transaction.addCommit(transaction, () -> onRootCommit(original));
        return extracted;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        checkIndex(index);
        return isValid(resource);
    }

    private void checkIndex(int index) {
        if (index != 0) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for single-slot handler");
        }
    }
}
