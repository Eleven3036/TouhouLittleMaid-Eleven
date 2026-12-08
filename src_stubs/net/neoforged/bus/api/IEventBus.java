package net.neoforged.bus.api;

import java.util.ArrayList;
import java.util.List;

public interface IEventBus {
    void register(Object target);

    <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, java.util.function.Consumer<T> consumer);

    default <T extends Event> void addListener(java.util.function.Consumer<T> consumer) {
        addListener(EventPriority.NORMAL, false, consumer);
    }

    <T extends Event> T post(T event);
}
