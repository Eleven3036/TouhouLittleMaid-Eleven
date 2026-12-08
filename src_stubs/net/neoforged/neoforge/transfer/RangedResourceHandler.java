package net.neoforged.neoforge.transfer;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 把资源处理器的某一段索引范围暴露为独立的处理器。
 */
public final class RangedResourceHandler<T extends Resource> implements ResourceHandler<T> {
    private final ResourceHandler<T> delegate;
    private final int from;
    private final int to;

    private RangedResourceHandler(ResourceHandler<T> delegate, int from, int to) {
        this.delegate = delegate;
        this.from = Math.max(0, from);
        this.to = Math.min(delegate.size(), to);
    }

    public static <T extends Resource> RangedResourceHandler<T> of(ResourceHandler<T> handler, int from, int to) {
        return new RangedResourceHandler<>(handler, from, to);
    }

    private int map(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size());
        }
        return index + this.from;
    }

    @Override
    public int size() {
        return Math.max(0, this.to - this.from);
    }

    @Override
    public T getResource(int index) {
        return this.delegate.getResource(map(index));
    }

    @Override
    public int getAmountAsInt(int index) {
        return this.delegate.getAmountAsInt(map(index));
    }

    @Override
    public int getCapacityAsInt(int index, T resource) {
        return this.delegate.getCapacityAsInt(map(index), resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        return this.delegate.insert(map(index), resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        return this.delegate.extract(map(index), resource, amount, transaction);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return this.delegate.isValid(map(index), resource);
    }
}
