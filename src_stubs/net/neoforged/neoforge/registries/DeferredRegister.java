package net.neoforged.neoforge.registries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;

/**
 * Fabric 侧的最小 DeferredRegister 兼容实现。
 * 声明阶段只收集条目，调用 register(IEventBus) 时才真正写入原版注册表。
 */
public class DeferredRegister<T> {
    protected final Registry<T> registry;
    protected final String modId;
    private final List<Entry<T>> entries = new ArrayList<>();

    protected DeferredRegister(Registry<T> registry, String modId) {
        this.registry = registry;
        this.modId = modId;
    }

    public static <T> DeferredRegister<T> create(net.minecraft.resources.ResourceKey<? extends Registry<T>> key, String modId) {
        return new DeferredRegister<>(resolveRegistry(key), modId);
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> resolveRegistry(net.minecraft.resources.ResourceKey<? extends Registry<T>> key) {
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

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modId) {
        return new DeferredRegister<>(registry, modId);
    }

    public static Items createItems(String modId) {
        return new Items(modId);
    }

    public static DataComponents createDataComponents(net.minecraft.resources.ResourceKey<? extends Registry<net.minecraft.core.component.DataComponentType<?>>> key, String modId) {
        return new DataComponents(modId);
    }

    public static Blocks createBlocks(String modId) {
        return new Blocks(modId);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        DeferredHolder<T, I> holder = new DeferredHolder<>(modId, name);
        entries.add(new Entry<>(name, () -> {
            I value = supplier.get();
            holder.bind(value);
            return value;
        }, holder));
        return holder;
    }

    public void register(IEventBus bus) {
        for (Entry<T> entry : entries) {
            if (entry.done) {
                continue;
            }
            T value = entry.supplier.get();
            if (value instanceof net.minecraft.network.syncher.EntityDataSerializer<?> serializer) {
                net.minecraft.network.syncher.EntityDataSerializers.registerSerializer(serializer);
            } else if (registry != null) {
                Registry.register(registry, Identifier.fromNamespaceAndPath(modId, entry.name), value);
                // 绑定注册表 Holder，保证 toHolder() 返回可序列化的 Registry Reference
                net.minecraft.core.Holder<T> holder = registry.wrapAsHolder(value);
                entry.holder.bindHolder(holder);
                // 26.3 的 PoiTypes 只在 bootstrap 时把原版 POI 的方块状态写入映射表，
                // 模组注册的 POI 类型必须手动补登记，否则女仆床/娱乐方块等永远找不到 POI
                if (value instanceof net.minecraft.world.entity.ai.village.poi.PoiType poiType) {
                    registerPoiBlockStates(holder, poiType);
                }
            }
            entry.done = true;
        }
    }

    protected Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(modId, name);
    }

    /**
     * 反射调用 PoiTypes#registerBlockStates，把模组 POI 类型的方块状态写进 TYPE_BY_STATE。
     * 原版只在 PoiTypes.bootstrap 中处理内置 POI，NeoForge 通过注册表钩子补齐，Fabric 没有。
     */
    @SuppressWarnings("unchecked")
    private static <T> void registerPoiBlockStates(net.minecraft.core.Holder<T> holder,
                                                   net.minecraft.world.entity.ai.village.poi.PoiType poiType) {
        try {
            java.lang.reflect.Method method = net.minecraft.world.entity.ai.village.poi.PoiTypes.class
                    .getDeclaredMethod("registerBlockStates", net.minecraft.core.Holder.class, java.util.Set.class);
            method.setAccessible(true);
            method.invoke(null, holder, poiType.matchingStates());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to register POI block states for " + poiType, e);
        }
    }

    public static class DataComponents extends DeferredRegister<net.minecraft.core.component.DataComponentType<?>> {
        protected DataComponents(String modId) {
            // 之前传 null 导致数据组件类型根本没有注册进原版注册表，
            // 物品栈同步/存档时会报 "Unregistered component: [unregistered]"
            super(BuiltInRegistries.DATA_COMPONENT_TYPE, modId);
        }
    }

    private static final class Entry<T> {
        private final String name;
        private final Supplier<T> supplier;
        private final DeferredHolder<T, ?> holder;
        private boolean done;

        private Entry(String name, Supplier<T> supplier, DeferredHolder<T, ?> holder) {
            this.name = name;
            this.supplier = supplier;
            this.holder = holder;
        }
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String modId) {
            super(BuiltInRegistries.ITEM, modId);
        }

        public <I extends Item> DeferredItem<I> register(String name, Function<Identifier, ? extends I> factory) {
            DeferredItem<I> holder = new DeferredItem<>(modId, name);
            this.register(name, () -> {
                I value = factory.apply(this.id(name));
                holder.bind(value);
                return value;
            });
            return holder;
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> supplier) {
            DeferredItem<I> holder = new DeferredItem<>(modId, name);
            super.registerNamed(holder, name, supplier);
            return holder;
        }
    }

    public static class Blocks extends DeferredRegister<Block> {        protected Blocks(String modId) {
            super(BuiltInRegistries.BLOCK, modId);
        }

        public <B extends Block> DeferredBlock<B> register(String name, Function<Identifier, ? extends B> factory) {
            DeferredBlock<B> holder = new DeferredBlock<>(modId, name);
            super.register(name, () -> {
                B value = factory.apply(this.id(name));
                holder.bind(value);
                return value;
            });
            return holder;
        }

        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> supplier) {
            DeferredBlock<B> holder = new DeferredBlock<>(modId, name);
            super.registerNamed(holder, name, supplier);
            return holder;
        }
    }

    private <I extends T> void registerNamed(DeferredHolder<T, I> holder, String name, Supplier<? extends I> supplier) {
        entries.add(new Entry<>(name, () -> {
            I value = supplier.get();
            holder.bind(value);
            return value;
        }, holder));
    }
}
