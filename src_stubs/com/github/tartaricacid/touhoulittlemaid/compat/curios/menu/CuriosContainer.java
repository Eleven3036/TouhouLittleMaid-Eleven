package com.github.tartaricacid.touhoulittlemaid.compat.curios.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class CuriosContainer extends AbstractContainerMenu {
    public static final MenuType<CuriosContainer> TYPE = null;

    public CuriosContainer(int id, Inventory inventory) {
        super(null, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
