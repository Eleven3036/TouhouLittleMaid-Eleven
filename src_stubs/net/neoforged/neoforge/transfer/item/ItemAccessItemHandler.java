package net.neoforged.neoforge.transfer.item;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 把物品上的容器组件（{@code DataComponents.CONTAINER}）暴露为资源处理器。
 */
public class ItemAccessItemHandler implements ResourceHandler<ItemResource> {
    protected final ItemAccess access;
    private final DataComponentType<ItemContainerContents> component;
    private final int size;

    public ItemAccessItemHandler(ItemAccess access, DataComponentType<ItemContainerContents> component, int size) {
        this.access = access;
        this.component = component;
        this.size = size;
    }

    @Override
    public int size() {
        return this.size;
    }

    protected NonNullList<ItemStack> contents() {
        NonNullList<ItemStack> list = NonNullList.withSize(this.size, ItemStack.EMPTY);
        ItemStack holder = this.access.getStack();
        if (!holder.isEmpty()) {
            ItemContainerContents contents = holder.get(this.component);
            if (contents != null) {
                contents.copyInto(list);
            }
        }
        return list;
    }

    protected void save(NonNullList<ItemStack> list) {
        ItemStack holder = this.access.getStack();
        if (holder.isEmpty()) {
            return;
        }
        ItemStack updated = holder.copy();
        updated.set(this.component, ItemContainerContents.fromItems(list));
        this.access.setStack(updated);
    }

    private NonNullList<ItemStack> copyOf(NonNullList<ItemStack> list) {
        NonNullList<ItemStack> copy = NonNullList.withSize(list.size(), ItemStack.EMPTY);
        for (int i = 0; i < list.size(); i++) {
            copy.set(i, list.get(i).copy());
        }
        return copy;
    }

    @Override
    public ItemResource getResource(int index) {
        checkIndex(index);
        return ItemResource.of(contents().get(index));
    }

    @Override
    public int getAmountAsInt(int index) {
        checkIndex(index);
        return contents().get(index).getCount();
    }

    @Override
    public int getCapacityAsInt(int index, ItemResource resource) {
        checkIndex(index);
        return getCapacity(index, resource);
    }

    protected int getCapacity(int index, ItemResource resource) {
        return resource == null || resource.isEmpty() ? 64 : resource.getMaxStackSize();
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        checkIndex(index);
        if (resource == null || resource.isEmpty() || amount <= 0 || !isValid(index, resource)) {
            return 0;
        }
        NonNullList<ItemStack> list = contents();
        ItemStack current = list.get(index);
        if (!current.isEmpty() && !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int capacity = Math.min(getCapacity(index, resource), resource.getMaxStackSize());
        int inserted = Math.min(amount, Math.max(0, capacity - current.getCount()));
        if (inserted <= 0) {
            return 0;
        }
        NonNullList<ItemStack> before = copyOf(list);
        list.set(index, current.isEmpty()
                ? resource.toStack(inserted)
                : current.copyWithCount(current.getCount() + inserted));
        save(list);
        Transaction.addRollback(transaction, () -> save(before));
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        checkIndex(index);
        if (resource == null || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        NonNullList<ItemStack> list = contents();
        ItemStack current = list.get(index);
        if (current.isEmpty() || !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        if (extracted <= 0) {
            return 0;
        }
        NonNullList<ItemStack> before = copyOf(list);
        list.set(index, extracted >= current.getCount() ? ItemStack.EMPTY : current.copyWithCount(current.getCount() - extracted));
        save(list);
        Transaction.addRollback(transaction, () -> save(before));
        return extracted;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        checkIndex(index);
        return resource != null && !resource.isEmpty();
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + this.size);
        }
    }
}
