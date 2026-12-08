package net.neoforged.neoforge.event;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

/**
 * Port stub for the 26.3 compatibility layer (NeoForge event not present).
 */
public class RegisterCommandsEvent {
    private final CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }
}
