package com.github.tartaricacid.touhoulittlemaid.compat.patchouli;

import com.github.tartaricacid.touhoulittlemaid.fabric.PortPlatform;
import net.neoforged.neoforge.common.NeoForge;
import vazkii.patchouli.client.book.ClientBookRegistry;

public class PatchouliCompat {
    public static void init() {
        MultiblockRegistry.init();
        if (PortPlatform.isClient()) {
            NeoForge.EVENT_BUS.register(new OpenDefaultBook());
        }
    }
}