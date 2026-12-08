package net.neoforged.neoforge.transfer.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.transfer.Resource;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * 物品资源：不含数量的物品堆类型标识（数量由 ResourceHandler 单独管理）。
 */
public final class ItemResource implements Resource {
    public static final ItemResource EMPTY = new ItemResource(ItemStack.EMPTY);

    private final ItemStack stack;

    private ItemResource(ItemStack stack) {
        this.stack = stack;
    }

    public static ItemResource of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return EMPTY;
        }
        return new ItemResource(stack.copyWithCount(1));
    }

    public static ItemResource of(ItemLike item) {
        return of(new ItemStack(item));
    }

    public boolean isEmpty() {
        return this.stack.isEmpty();
    }

    public Item getItem() {
        return this.stack.getItem();
    }

    public ItemStack toStack() {
        return toStack(1);
    }

    public ItemStack toStack(int count) {
        if (isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        return this.stack.copyWithCount(count);
    }

    public boolean test(Predicate<ItemStack> predicate) {
        return !isEmpty() && predicate.test(this.stack.copy());
    }

    public boolean is(Item item) {
        return !isEmpty() && this.stack.is(item);
    }

    public int getMaxStackSize() {
        return isEmpty() ? 64 : this.stack.getMaxStackSize();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ItemResource other)) {
            return false;
        }
        if (isEmpty() || other.isEmpty()) {
            return isEmpty() == other.isEmpty();
        }
        return ItemStack.isSameItemSameComponents(this.stack, other.stack);
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : Objects.hash(this.stack.getItem(), this.stack.getComponents());
    }

    @Override
    public String toString() {
        return "ItemResource[" + this.stack + "]";
    }
}
