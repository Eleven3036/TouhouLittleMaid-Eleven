package net.neoforged.neoforge.common;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SimpleEventBus;

public final class NeoForge {
    public static final IEventBus EVENT_BUS = new SimpleEventBus();
    public static final IEventBus MOD_EVENT_BUS = new SimpleEventBus();

    private NeoForge() {
    }
}
