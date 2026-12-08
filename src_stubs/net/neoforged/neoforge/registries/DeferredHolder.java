package net.neoforged.neoforge.registries;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * Port stub: 26.3 中 Holder 为 sealed，DeferredHolder 不能再实现 Holder。
 * 这里保留 Supplier 语义，供注册体系的最小兼容使用。
 */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final String modId;
    private final String name;
    private T value;
    private Holder<T> registryHolder;

    public DeferredHolder(String modId, String name) {
        this.modId = modId;
        this.name = name;
    }

    public void bind(T value) {
        this.value = value;
    }

    @SuppressWarnings("unchecked")
    public void bindHolder(Holder<?> holder) {
        this.registryHolder = (Holder<T>) holder;
    }

    @Override
    public T get() {
        return value;
    }

    public T value() {
        return value;
    }

    public boolean isBound() {
        return value != null;
    }

    public Identifier getId() {
        return Identifier.fromNamespaceAndPath(modId, name);
    }

    /**
     * 26.3 中 Holder 为 sealed，DeferredHolder 无法再实现它。
     * 需要 Holder 的调用点统一改为使用此方法。
     * <p>
     * 注册完成后必须返回注册表引用的 Holder，不能返回 {@link Holder#direct}：
     * 属性等数据在序列化时要求 Holder 必须能在注册表中找到（Direct holder 会报
     * "Unregistered holder in ResourceKey[minecraft:attribute]"）。
     */
    public Holder<T> toHolder() {
        if (this.registryHolder != null) {
            return this.registryHolder;
        }
        return Holder.direct(get());
    }

    public Identifier getKey() {
        return getId();
    }
}
