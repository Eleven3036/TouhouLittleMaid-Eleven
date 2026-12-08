package net.neoforged.neoforge.transfer.item;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 玩家主物品栏（36 格，含快捷栏）的资源处理器包装。
 */
public final class PlayerInventoryWrapper {
    private final Player player;

    private PlayerInventoryWrapper(Player player) {
        this.player = player;
    }

    public static PlayerInventoryWrapper of(Player player) {
        return new PlayerInventoryWrapper(player);
    }

    public ResourceHandler<ItemResource> getMainSlots() {
        return new InventoryResourceHandler(this.player.getInventory());
    }

    /**
     * 玩家主物品栏的资源处理器实现。
     */
    public static final class InventoryResourceHandler implements ResourceHandler<ItemResource> {
        private static final int MAIN_SLOTS = 36;
        private final Inventory inventory;

        public InventoryResourceHandler(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public int size() {
            return MAIN_SLOTS;
        }

        private void checkIndex(int index) {
            if (index < 0 || index >= MAIN_SLOTS) {
                throw new IndexOutOfBoundsException("Index " + index + " out of bounds for player inventory");
            }
        }

        @Override
        public ItemResource getResource(int index) {
            checkIndex(index);
            return ItemResource.of(this.inventory.getItem(index));
        }

        @Override
        public int getAmountAsInt(int index) {
            checkIndex(index);
            return this.inventory.getItem(index).getCount();
        }

        @Override
        public int getCapacityAsInt(int index, ItemResource resource) {
            checkIndex(index);
            return resource == null || resource.isEmpty() ? 64 : resource.getMaxStackSize();
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            checkIndex(index);
            if (resource == null || resource.isEmpty() || amount <= 0) {
                return 0;
            }
            ItemStack current = this.inventory.getItem(index);
            if (!current.isEmpty() && !ItemResource.of(current).equals(resource)) {
                return 0;
            }
            int capacity = Math.min(64, resource.getMaxStackSize());
            int inserted = Math.min(amount, Math.max(0, capacity - current.getCount()));
            if (inserted <= 0) {
                return 0;
            }
            ItemStack original = current.copy();
            this.inventory.setItem(index, current.isEmpty()
                    ? resource.toStack(inserted)
                    : current.copyWithCount(current.getCount() + inserted));
            Transaction.addRollback(transaction, () -> this.inventory.setItem(index, original));
            return inserted;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            checkIndex(index);
            if (resource == null || resource.isEmpty() || amount <= 0) {
                return 0;
            }
            ItemStack current = this.inventory.getItem(index);
            if (current.isEmpty() || !ItemResource.of(current).equals(resource)) {
                return 0;
            }
            int extracted = Math.min(amount, current.getCount());
            if (extracted <= 0) {
                return 0;
            }
            ItemStack original = current.copy();
            this.inventory.setItem(index, extracted >= current.getCount()
                    ? ItemStack.EMPTY
                    : current.copyWithCount(current.getCount() - extracted));
            Transaction.addRollback(transaction, () -> this.inventory.setItem(index, original));
            return extracted;
        }
    }
}
