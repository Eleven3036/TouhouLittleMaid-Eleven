package net.neoforged.neoforge.transfer;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 将多个资源处理器合并为一个连续索引的处理器。
 */
public class CombinedResourceHandler<T extends Resource> implements ResourceHandler<T> {
    private final ResourceHandler<? extends T>[] handlers;
    private final int[] offsets;

    @SafeVarargs
    public CombinedResourceHandler(ResourceHandler<? extends T>... handlers) {
        this.handlers = handlers;
        this.offsets = new int[handlers.length + 1];
        for (int i = 0; i < handlers.length; i++) {
            this.offsets[i + 1] = this.offsets[i] + handlers[i].size();
        }
    }

    @Override
    public int size() {
        return this.offsets[this.handlers.length];
    }

    public int getHandlerCount() {
        return this.handlers.length;
    }

    /**
     * 返回拥有该全局索引的子处理器。
     */
    @SuppressWarnings("unchecked")
    public ResourceHandler<T> getHandlerFromIndex(int index) {
        int sub = findSubHandler(index);
        return (ResourceHandler<T>) this.handlers[sub];
    }

    protected int findSubHandler(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size());
        }
        for (int i = 0; i < this.handlers.length; i++) {
            if (index < this.offsets[i + 1]) {
                return i;
            }
        }
        throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size());
    }

    protected int localIndex(int index) {
        int sub = findSubHandler(index);
        return index - this.offsets[sub];
    }

    @Override
    public T getResource(int index) {
        return getHandlerFromIndex(index).getResource(localIndex(index));
    }

    @Override
    public int getAmountAsInt(int index) {
        return getHandlerFromIndex(index).getAmountAsInt(localIndex(index));
    }

    @Override
    public int getCapacityAsInt(int index, T resource) {
        return getHandlerFromIndex(index).getCapacityAsInt(localIndex(index), resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        return getHandlerFromIndex(index).insert(localIndex(index), resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        return getHandlerFromIndex(index).extract(localIndex(index), resource, amount, transaction);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return getHandlerFromIndex(index).isValid(localIndex(index), resource);
    }
}
