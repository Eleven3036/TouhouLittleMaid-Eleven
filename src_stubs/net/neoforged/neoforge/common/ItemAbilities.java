package net.neoforged.neoforge.common;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;

public final class ItemAbilities {
    private ItemAbilities() {
    }

    public static final ItemAbility SHEARS_HARVEST = ItemAbility.get("shears_harvest");
    public static final ItemAbility SHEARS_DIG = ItemAbility.get("shears_dig");
    public static final ItemAbility FISHING_ROD_CAST = ItemAbility.get("fishing_rod_cast");
    public static final ItemAbility SWORD_SWEEP = ItemAbility.get("sword_sweep");
    public static final ItemAbility AXE_DIG = ItemAbility.get("axe_dig");
    public static final ItemAbility SHOVEL_DIG = ItemAbility.get("shovel_dig");
    public static final ItemAbility PICKAXE_DIG = ItemAbility.get("pickaxe_dig");
    public static final ItemAbility HOE_DIG = ItemAbility.get("hoe_dig");

    /**
     * 26.3 原版不再提供 ItemStack#canPerformAction，这里基于物品标签做等价适配。
     */
    public static boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        if (ability == SHEARS_HARVEST || ability == SHEARS_DIG) {
            return stack.is(Tags.Items.TOOLS_SHEAR);
        }
        if (ability == FISHING_ROD_CAST) {
            return stack.getItem() instanceof FishingRodItem;
        }
        if (ability == SWORD_SWEEP) {
            return stack.is(ItemTags.SWORDS);
        }
        if (ability == AXE_DIG) {
            return stack.is(ItemTags.AXES);
        }
        if (ability == SHOVEL_DIG) {
            return stack.is(ItemTags.SHOVELS);
        }
        if (ability == PICKAXE_DIG) {
            return stack.is(ItemTags.PICKAXES);
        }
        if (ability == HOE_DIG) {
            return stack.is(ItemTags.HOES);
        }
        return false;
    }
}
