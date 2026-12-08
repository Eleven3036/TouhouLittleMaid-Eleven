package com.github.tartaricacid.touhoulittlemaid.inventory.handler;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * 把原版 {@link Container} 包装成 NeoForge 的 {@link ResourceHandler}。
 * <p>
 * 移植端没有 NeoForge 的方块能力实现，原版箱子/桶等容器必须由模组自己注册，
 * 否则无线 IO 在 shift 右键时拿不到容器能力，也就无法绑定坐标。
 */
public class VanillaContainerResourceHandler implements ResourceHandler<ItemResource> {
    private final Container container;
    private final @Nullable Direction direction;
    private final int @Nullable [] slots;

    public VanillaContainerResourceHandler(Container container, @Nullable Direction direction) {
        this.container = container;
        this.direction = direction;
        if (container instanceof WorldlyContainer worldly && direction != null) {
            this.slots = worldly.getSlotsForFace(direction);
        } else {
            this.slots = null;
        }
    }

    private int slot(int index) {
        if (this.slots != null) {
            if (index < 0 || index >= this.slots.length) {
                throw new IndexOutOfBoundsException("Slot " + index + " out of bounds");
            }
            return this.slots[index];
        }
        return index;
    }

    @Override
    public int size() {
        return this.slots != null ? this.slots.length : this.container.getContainerSize();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(this.container.getItem(this.slot(index)));
    }

    @Override
    public int getAmountAsInt(int index) {
        return this.container.getItem(this.slot(index)).getCount();
    }

    @Override
    public int getCapacityAsInt(int index, ItemResource resource) {
        this.slot(index);
        int resourceMax = resource == null || resource.isEmpty() ? 64 : resource.getMaxStackSize();
        return Math.min(this.container.getMaxStackSize(), resourceMax);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource == null || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        int slot = this.slot(index);
        ItemStack stack = resource.toStack(1);
        if (this.container instanceof WorldlyContainer worldly && this.direction != null
                && !worldly.canPlaceItemThroughFace(slot, stack, this.direction)) {
            return 0;
        }
        ItemStack current = this.container.getItem(slot);
        if (!current.isEmpty() && !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int max = Math.min(this.container.getMaxStackSize(), resource.getMaxStackSize());
        int inserted = Math.min(amount, Math.max(0, max - current.getCount()));
        if (inserted <= 0) {
            return 0;
        }
        ItemStack original = current.copy();
        this.container.setItem(slot, current.isEmpty()
                ? resource.toStack(inserted)
                : current.copyWithCount(current.getCount() + inserted));
        this.container.setChanged();
        Transaction.addRollback(transaction, () -> {
            this.container.setItem(slot, original);
            this.container.setChanged();
        });
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource == null || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        int slot = this.slot(index);
        ItemStack current = this.container.getItem(slot);
        if (current.isEmpty() || !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        if (this.container instanceof WorldlyContainer worldly && this.direction != null
                && !worldly.canTakeItemThroughFace(slot, current, this.direction)) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        ItemStack original = current.copy();
        this.container.setItem(slot, extracted >= current.getCount()
                ? ItemStack.EMPTY
                : current.copyWithCount(current.getCount() - extracted));
        this.container.setChanged();
        Transaction.addRollback(transaction, () -> {
            this.container.setItem(slot, original);
            this.container.setChanged();
        });
        return extracted;
    }
}
