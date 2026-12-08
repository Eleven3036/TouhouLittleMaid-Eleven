package net.neoforged.neoforge.attachment;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * 用静态工具方法模拟 NeoForge 注入到 Entity/Level/ItemStack 上的 getData/setData。
 * <p>
 * 这是纯内存实现（WeakHashMap 弱引用持有者），不负责持久化；后续会替换为 Fabric Attachment API。
 */
public final class AttachmentCompat {
    // Entity.hashCode() 依赖 getId()，在实体 NBT 反序列化阶段会抛 "ID before assignment"，
    // 因此这里必须用基于引用身份的 IdentityHashMap，不能使用依赖 hashCode/equals 的 WeakHashMap。
    private static final Map<Object, Map<AttachmentType<?>, Object>> DATA =
            Collections.synchronizedMap(new IdentityHashMap<>());

    private AttachmentCompat() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T getData(Object holder, AttachmentType<T> type) {
        if (holder == null || type == null) {
            return null;
        }
        synchronized (DATA) {
            Map<AttachmentType<?>, Object> values = DATA.computeIfAbsent(holder, key -> new IdentityHashMap<>());
            return (T) values.computeIfAbsent(type, key -> type.createDefault(holder));
        }
    }

    public static <T> T getData(Object holder, Supplier<AttachmentType<T>> type) {
        return getData(holder, type.get());
    }

    /**
     * 仅在已存在数据时返回，不会创建默认值。
     */
    @SuppressWarnings("unchecked")
    public static <T> T getExistingDataOrNull(Object holder, AttachmentType<T> type) {
        if (holder == null || type == null) {
            return null;
        }
        synchronized (DATA) {
            Map<AttachmentType<?>, Object> values = DATA.get(holder);
            return values == null ? null : (T) values.get(type);
        }
    }

    public static <T> T getExistingDataOrNull(Object holder, Supplier<AttachmentType<T>> type) {
        return getExistingDataOrNull(holder, type.get());
    }

    public static <T> T setData(Object holder, AttachmentType<T> type, T value) {
        if (holder == null || type == null) {
            return value;
        }
        synchronized (DATA) {
            DATA.computeIfAbsent(holder, key -> new IdentityHashMap<>()).put(type, value);
        }
        return value;
    }

    public static <T> T setData(Object holder, Supplier<AttachmentType<T>> type, T value) {
        return setData(holder, type.get(), value);
    }

    public static void removeData(Object holder, AttachmentType<?> type) {
        if (holder == null || type == null) {
            return;
        }
        synchronized (DATA) {
            Map<AttachmentType<?>, Object> values = DATA.get(holder);
            if (values != null) {
                values.remove(type);
            }
        }
    }
}
