package net.neoforged.neoforge.transfer;

import java.util.function.Predicate;

import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 资源处理器的通用操作。
 */
public final class ResourceHandlerUtil {
    private ResourceHandlerUtil() {
    }

    /**
     * 先补齐已有堆叠，再填充空槽位。
     */
    public static int insertStacking(ResourceHandler<ItemResource> handler, ItemResource resource, int amount,
                                     TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        int inserted = 0;
        for (int i = 0; i < handler.size() && inserted < amount; i++) {
            ItemResource current = handler.getResource(i);
            if (!current.isEmpty() && current.equals(resource)) {
                inserted += handler.insert(i, resource, amount - inserted, transaction);
            }
        }
        for (int i = 0; i < handler.size() && inserted < amount; i++) {
            if (handler.getResource(i).isEmpty()) {
                inserted += handler.insert(i, resource, amount - inserted, transaction);
            }
        }
        return inserted;
    }

    /**
     * 把 from 中满足 filter 的资源移动到 to。
     */
    public static void move(ResourceHandler<ItemResource> from, ResourceHandler<ItemResource> to,
                            Predicate<ItemResource> filter, int maxAmount, TransactionContext parent) {
        try (Transaction transaction = Transaction.open(parent)) {
            int moved = 0;
            for (int i = 0; i < from.size() && moved < maxAmount; i++) {
                ItemResource resource = from.getResource(i);
                if (resource.isEmpty() || !filter.test(resource)) {
                    continue;
                }
                int amount = Math.min(from.getAmountAsInt(i), maxAmount - moved);
                if (amount <= 0) {
                    continue;
                }
                int extracted = from.extract(i, resource, amount, transaction);
                if (extracted <= 0) {
                    continue;
                }
                moved += insertStacking(to, resource, extracted, transaction);
            }
            transaction.commit();
        }
    }
}
