package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;

import java.util.function.Consumer;

/**
 * 通用注册事件（Fabric 适配）。
 *
 * <p>按 registry key 解析 26.3 的 {@link BuiltInRegistries}，订阅者拿到的 helper
 * 会直接写入真实注册表。</p>
 */
public class RegisterEvent extends Event {
    public RegisterEvent() {
    }

    public <T> void register(ResourceKey<? extends Registry<T>> registryKey, Consumer<RegistryHelper<T>> consumer) {
        Registry<T> registry = resolveRegistry(registryKey);
        if (registry == null) {
            return;
        }
        consumer.accept(new RegistryHelper<T>() {
            @Override
            public <I extends T> void register(net.minecraft.resources.Identifier id, I value) {
                Registry.register(registry, id, value);
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> resolveRegistry(ResourceKey<? extends Registry<T>> key) {
        for (java.lang.reflect.Field field : BuiltInRegistries.class.getFields()) {
            if (!Registry.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                Object value = field.get(null);
                if (value instanceof Registry<?> registry && registry.key().equals(key)) {
                    return (Registry<T>) registry;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }

    public interface RegistryHelper<T> {
        <I extends T> void register(net.minecraft.resources.Identifier id, I value);
    }
}
