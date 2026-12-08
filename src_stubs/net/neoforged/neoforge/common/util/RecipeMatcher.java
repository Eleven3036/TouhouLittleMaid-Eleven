package net.neoforged.neoforge.common.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;
import java.util.List;

public final class RecipeMatcher {
    private RecipeMatcher() {
    }

    /**
     * 把每个输入物品匹配到一个未被占用的配方材料上。
     * 返回数组下标为输入物品，值为对应材料下标；无法匹配时返回 null。
     */
    public static int[] findMatches(List<ItemStack> inputs, List<Ingredient> ingredients) {
        if (inputs.size() != ingredients.size()) {
            return null;
        }
        int[] matches = new int[inputs.size()];
        Arrays.fill(matches, -1);
        boolean[] used = new boolean[ingredients.size()];
        if (tryMatch(0, inputs, ingredients, used, matches)) {
            return matches;
        }
        return null;
    }

    private static boolean tryMatch(int inputIndex, List<ItemStack> inputs, List<Ingredient> ingredients,
                                    boolean[] used, int[] matches) {
        if (inputIndex == inputs.size()) {
            return true;
        }
        ItemStack stack = inputs.get(inputIndex);
        for (int i = 0; i < ingredients.size(); i++) {
            if (!used[i] && ingredients.get(i).test(stack)) {
                used[i] = true;
                matches[inputIndex] = i;
                if (tryMatch(inputIndex + 1, inputs, ingredients, used, matches)) {
                    return true;
                }
                used[i] = false;
                matches[inputIndex] = -1;
            }
        }
        return false;
    }
}
