package net.neoforged.neoforge.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public interface IShearable {
    default boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
        return true;
    }

    default List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos, int fortune) {
        return List.of();
    }

    default List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
        return onSheared(player, item, level, pos, 0);
    }
}
