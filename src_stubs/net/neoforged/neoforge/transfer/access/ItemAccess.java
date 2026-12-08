package net.neoforged.neoforge.transfer.access;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 对某个物品堆的可读写访问（物品栏槽位或独立物品堆）。
 */
public abstract class ItemAccess {
    public abstract ItemStack getStack();

    public abstract void setStack(ItemStack stack);

    /**
     * 访问调用者持有的 ItemStack 对象本身。
     */
    public static ItemAccess forStack(ItemStack stack) {
        return new ItemAccess() {
            @Override
            public ItemStack getStack() {
                return stack;
            }

            @Override
            public void setStack(ItemStack newStack) {
                if (newStack == null || newStack.isEmpty()) {
                    stack.setCount(0);
                } else {
                    stack.setCount(newStack.getCount());
                    stack.applyComponents(newStack.getComponentsPatch());
                }
            }
        };
    }

    /**
     * 访问玩家物品栏中的指定槽位。
     */
    public static ItemAccess forPlayerSlot(Player player, int slot) {
        return new ItemAccess() {
            @Override
            public ItemStack getStack() {
                return player.getInventory().getItem(slot);
            }

            @Override
            public void setStack(ItemStack stack) {
                player.getInventory().setItem(slot, stack == null ? ItemStack.EMPTY : stack);
            }
        };
    }
}
