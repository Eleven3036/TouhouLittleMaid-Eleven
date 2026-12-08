package net.neoforged.neoforge.transfer;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 通用资源槽位访问接口的最小实现。
 * 数量统一使用 int，便于与项目源码保持一致。
 */
public interface ResourceHandler<T extends Resource> {
    int size();

    T getResource(int index);

    int getAmountAsInt(int index);

    default int getCapacityAsInt(int index, T resource) {
        return Integer.MAX_VALUE;
    }

    int insert(int index, T resource, int amount, TransactionContext transaction);

    int extract(int index, T resource, int amount, TransactionContext transaction);

    default int insert(T resource, int amount, TransactionContext transaction) {
        int inserted = 0;
        for (int i = 0; i < size() && inserted < amount; i++) {
            inserted += insert(i, resource, amount - inserted, transaction);
        }
        return inserted;
    }

    default int extract(T resource, int amount, TransactionContext transaction) {
        int extracted = 0;
        for (int i = 0; i < size() && extracted < amount; i++) {
            if (!resource.equals(getResource(i))) {
                continue;
            }
            extracted += extract(i, resource, amount - extracted, transaction);
        }
        return extracted;
    }

    default boolean isValid(int index, T resource) {
        return true;
    }

    /**
     * 兼容 NeoForge 的 {@code ResourceHandler.asClass()} 用法。
     */
    @SuppressWarnings("unchecked")
    static <T extends Resource> Class<ResourceHandler<T>> asClass() {
        return (Class<ResourceHandler<T>>) (Class<?>) ResourceHandler.class;
    }
}
