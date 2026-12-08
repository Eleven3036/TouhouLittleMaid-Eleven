package com.github.tartaricacid.touhoulittlemaid.debug.target;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/**
 * Port stub: debug 包被排除编译，主代码仍需调用这些入口。
 */
public final class DebugMaidManager {
    private DebugMaidManager() {
    }

    public static void init() {
    }

    @Nullable
    public static ServerPlayer getDebuggingPlayer(EntityMaid maid) {
        return null;
    }

    public static void triggerDebuggingMaid(ServerPlayer player, EntityMaid maid) {
    }

    public static List<EntityMaid> getDebuggingMaid(ServerPlayer player) {
        return Collections.emptyList();
    }
}
