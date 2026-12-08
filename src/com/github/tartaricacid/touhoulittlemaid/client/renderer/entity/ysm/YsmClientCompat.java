package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.ysm;

import com.github.tartaricacid.touhoulittlemaid.fabric.PortPlatform;

public final class YsmClientCompat {
    public static final String YSM_MOD_ID = "yes_steve_model";
    private static Boolean loaded;

    private YsmClientCompat() {
    }

    public static boolean isLoaded() {
        if (loaded == null) {
            loaded = PortPlatform.isModLoaded(YSM_MOD_ID);
        }
        return loaded;
    }
}
