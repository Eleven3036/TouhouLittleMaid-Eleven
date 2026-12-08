package net.neoforged.bus.api;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fabric 侧的最小事件总线实现，兼容 NeoForge IEventBus 的常用调用方式。
 */
public class SimpleEventBus implements IEventBus {
    private final List<Listener<?>> listeners = new ArrayList<>();

    @Override
    public void register(Object target) {
        Class<?> owner = target instanceof Class<?> type ? type : target.getClass();
        Object instance = target instanceof Class<?> ? null : target;
        for (Method method : owner.getDeclaredMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || method.getParameterCount() != 1) {
                continue;
            }
            method.setAccessible(true);
            Class<?> eventType = method.getParameterTypes()[0];
            Object receiver = java.lang.reflect.Modifier.isStatic(method.getModifiers()) ? null : instance;
            listeners.add(new Listener<>(eventType, annotation.priority(), annotation.receiveCanceled(),
                    event -> {
                        try {
                            method.invoke(receiver, event);
                        } catch (ReflectiveOperationException e) {
                            throw new RuntimeException(e);
                        }
                    }));
        }
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Consumer<T> consumer) {
        listeners.add(new Listener<>(null, priority, receiveCanceled, event -> consumer.accept((T) event)));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Event> T post(T event) {
        List<Listener<?>> snapshot = new ArrayList<>(listeners);
        snapshot.sort(Comparator.comparingInt(l -> l.priority.ordinal()));
        for (Listener<?> listener : snapshot) {
            if (listener.type != null && !listener.type.isInstance(event)) {
                continue;
            }
            if (event instanceof ICancellableEvent cancellable
                    && cancellable.isCanceled() && !listener.receiveCanceled) {
                continue;
            }
            ((Consumer<Event>) listener.consumer).accept(event);
        }
        return event;
    }

    private static final class Listener<T extends Event> {
        private final Class<?> type;
        private final EventPriority priority;
        private final boolean receiveCanceled;
        private final Consumer<T> consumer;

        private Listener(Class<?> type, EventPriority priority, boolean receiveCanceled, Consumer<T> consumer) {
            this.type = type;
            this.priority = priority;
            this.receiveCanceled = receiveCanceled;
            this.consumer = consumer;
        }
    }
}
