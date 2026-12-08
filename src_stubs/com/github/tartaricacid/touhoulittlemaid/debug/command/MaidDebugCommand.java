package com.github.tartaricacid.touhoulittlemaid.debug.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;

/**
 * Port stub: debug 包被排除编译。
 */
public final class MaidDebugCommand {
    private MaidDebugCommand() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return LiteralArgumentBuilder.literal("tlm_debug");
    }
}
