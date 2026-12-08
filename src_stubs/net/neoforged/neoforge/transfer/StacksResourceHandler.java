package net.neoforged.neoforge.transfer;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 基于 {@link NonNullList<ItemStack>} 的资源处理器基类。
 * <p>
 * 源码里只使用了物品堆，因此内部固定使用 ItemStack 存储，第二个泛型参数仅为匹配
 * {@code StacksResourceHandler<?, ItemResource>} 的写法。
 */
public abstract class StacksResourceHandler<S, T extends Resource> implements ResourceHandler<T> {
    protected final NonNullList<ItemStack> stacks;

    protected StacksResourceHandler(int size) {
        this(NonNullList.withSize(size, ItemStack.EMPTY));
    }

    protected StacksResourceHandler(NonNullList<ItemStack> stacks) {
        this.stacks = stacks;
    }

    @Override
    public int size() {
        return this.stacks.size();
    }

    @SuppressWarnings("unchecked")
    @Override
    public T getResource(int index) {
        validateSlotIndex(index);
        return (T) ItemResource.of(this.stacks.get(index));
    }

    @Override
    public int getAmountAsInt(int index) {
        validateSlotIndex(index);
        return this.stacks.get(index).getCount();
    }

    @Override
    public int getCapacityAsInt(int index, T resource) {
        return getCapacity(index, resource);
    }

    /**
     * 直接设置槽位内容，不经过事务。用于 UI 槽位等直接修改场景。
     */
    public void set(int index, T resource, int amount) {
        validateSlotIndex(index);
        ItemStack previous = this.stacks.get(index);
        ItemStack next = isEmpty(resource) || amount <= 0
                ? ItemStack.EMPTY
                : ((ItemResource) resource).toStack(amount);
        this.stacks.set(index, next);
        onContentsChanged(index, previous);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        validateSlotIndex(index);
        if (isEmpty(resource) || amount <= 0) {
            return 0;
        }
        if (!isValid(index, resource)) {
            return 0;
        }
        ItemStack current = this.stacks.get(index);
        if (!current.isEmpty() && !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int capacity = Math.min(getCapacity(index, resource), ((ItemResource) resource).getMaxStackSize());
        if (current.isEmpty()) {
            capacity = Math.min(capacity, 64);
        }
        int inserted = Math.min(amount, Math.max(0, capacity - current.getCount()));
        if (inserted <= 0) {
            return 0;
        }
        ItemStack original = current.copy();
        setStackSilently(index, current.isEmpty()
                ? ((ItemResource) resource).toStack(inserted)
                : current.copyWithCount(current.getCount() + inserted));
        Transaction.addRollback(transaction, () -> setStackSilently(index, original));
        onContentsChanged(index, original);
        return inserted;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        validateSlotIndex(index);
        if (isEmpty(resource) || amount <= 0) {
            return 0;
        }
        ItemStack current = this.stacks.get(index);
        if (current.isEmpty() || !ItemResource.of(current).equals(resource)) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        if (extracted <= 0) {
            return 0;
        }
        ItemStack original = current.copy();
        setStackSilently(index, extracted >= current.getCount() ? ItemStack.EMPTY : current.copyWithCount(current.getCount() - extracted));
        Transaction.addRollback(transaction, () -> setStackSilently(index, original));
        onContentsChanged(index, original);
        return extracted;
    }

    @Override
    public boolean isValid(int index, T resource) {
        return true;
    }

    protected int getCapacity(int index, T resource) {
        return isEmpty(resource) ? 64 : ((ItemResource) resource).getMaxStackSize();
    }

    private static boolean isEmpty(Resource resource) {
        return resource == null || (resource instanceof ItemResource itemResource && itemResource.isEmpty());
    }

    protected void onContentsChanged(int slot, ItemStack previousStack) {
    }

    protected void validateSlotIndex(int index) {
        if (index < 0 || index >= this.stacks.size()) {
            throw new RuntimeException("Slot " + index + " not in valid range - [0," + this.stacks.size() + ")");
        }
    }

    protected void setStackSilently(int index, ItemStack stack) {
        this.stacks.set(index, stack == null ? ItemStack.EMPTY : stack);
    }

    public List<ItemStack> copyToList() {
        List<ItemStack> copies = new ArrayList<>(this.stacks.size());
        for (ItemStack stack : this.stacks) {
            copies.add(stack.copy());
        }
        return copies;
    }

    public void serialize(ValueOutput output) {
        output.store("Items", ItemStack.OPTIONAL_CODEC.listOf(), copyToList());
    }

    public void deserialize(ValueInput input) {
        input.read("Items", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(list -> {
            for (int i = 0; i < this.stacks.size(); i++) {
                ItemStack previous = this.stacks.get(i);
                ItemStack next = i < list.size() ? list.get(i) : ItemStack.EMPTY;
                this.stacks.set(i, next == null ? ItemStack.EMPTY : next);
                onContentsChanged(i, previous);
            }
        });
    }
}
