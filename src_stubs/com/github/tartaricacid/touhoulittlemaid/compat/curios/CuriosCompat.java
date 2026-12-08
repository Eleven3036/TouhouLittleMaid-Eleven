package com.github.tartaricacid.touhoulittlemaid.compat.curios;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.MenuProvider;

/**
 * 编译期占位。真实实现位于 compat 包（构建时被排除）。
 * 由于当前构建不包含 Curios 依赖，这里始终返回“未加载”，即 Curios 兼容逻辑不生效。
 */
public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static boolean isLoadedOrEnable() {
        return false;
    }

    public static void init() {
    }

    public static void registerScreen(Object event) {
    }

    public static void clientUpdatePage(int page) {
    }

    public static void clientResetPage() {
    }

    public static MenuProvider create(EntityMaid maid) {
        // Curios 未加载时回退到普通背包界面，避免返回 null 导致 openMenu NPE
        return maid.getMaidBackpackType().getGuiProvider(maid.getId());
    }
}
