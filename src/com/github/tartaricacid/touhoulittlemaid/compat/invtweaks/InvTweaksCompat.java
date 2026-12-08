package com.github.tartaricacid.touhoulittlemaid.compat.invtweaks;

import com.github.tartaricacid.touhoulittlemaid.fabric.PortPlatform;

public class InvTweaksCompat {
    public static final String INV_TWEAKS_ID = "invtweaks";
    private static boolean INSTALLED = false;

    public static void init() {
        INSTALLED = PortPlatform.isModLoaded(INV_TWEAKS_ID);
    }

    public static boolean isInstalled() {
        return INSTALLED;
    }
}