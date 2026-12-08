package net.neoforged.neoforge.transfer.item;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * 把资源处理器的某个槽位包装成原版 {@link Slot}。
 */
public class ResourceHandlerSlot extends Slot {
    private static final Container EMPTY_CONTAINER = new Container() {
        @Override
        public int getContainerSize() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public ItemStack getItem(int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setItem(int index, ItemStack stack) {
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
        }
    };

    private final ResourceHandler<ItemResource> handler;
    private final IndexModifier<ItemResource> modifier;
    private final int slotIndex;

    public ResourceHandlerSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> modifier,
                               int index, int xPosition, int yPosition) {
        super(EMPTY_CONTAINER, index, xPosition, yPosition);
        this.handler = handler;
        this.modifier = modifier;
        this.slotIndex = index;
    }

    public int getSlotIndex() {
        return this.slotIndex;
    }

    public ResourceHandler<ItemResource> getHandler() {
        return this.handler;
    }

    @Override
    public ItemStack getItem() {
        return ItemUtil.getStack(this.handler, this.slotIndex);
    }

    @Override
    public boolean hasItem() {
        return !this.handler.getResource(this.slotIndex).isEmpty();
    }

    @Override
    public void set(ItemStack stack) {
        ItemStack value = stack == null ? ItemStack.EMPTY : stack;
        this.modifier.modify(this.slotIndex, ItemResource.of(value), value.isEmpty() ? 0 : value.getCount());
    }

    @Override
    public void setByPlayer(ItemStack stack) {
        set(stack);
        setChanged();
    }

    @Override
    public void setByPlayer(ItemStack stack, ItemStack previousStack) {
        setByPlayer(stack);
    }

    @Override
    public int getMaxStackSize() {
        ItemResource resource = this.handler.getResource(this.slotIndex);
        if (resource.isEmpty()) {
            return 64;
        }
        return Math.max(1, Math.min(64, this.handler.getCapacityAsInt(this.slotIndex, resource)));
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return Math.max(1, Math.min(getMaxStackSize(), stack.getMaxStackSize()));
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return this.handler.isValid(this.slotIndex, ItemResource.of(stack));
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }

    @Override
    public ItemStack remove(int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            ItemResource resource = this.handler.getResource(this.slotIndex);
            if (resource.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            int extracted = this.handler.extract(this.slotIndex, resource, amount, transaction);
            transaction.commit();
            return extracted <= 0 ? ItemStack.EMPTY : resource.toStack(extracted);
        }
    }
}
