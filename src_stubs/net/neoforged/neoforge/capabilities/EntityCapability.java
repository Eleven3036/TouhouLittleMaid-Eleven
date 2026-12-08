package net.neoforged.neoforge.capabilities;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 实体能力（capability）描述符及最小注册表。
 *
 * <p>真实实现：按 {@link EntityType} 保存 provider，{@link #getCapability} 会查询并调用。
 * 目前只做精确类型匹配（项目范围内已足够）。</p>
 */
public final class EntityCapability<T, C> {
    private static final Map<EntityCapability<?, ?>, Map<EntityType<?>, ProviderEntry<?>>> PROVIDERS =
            new IdentityHashMap<>();

    private final Identifier name;
    private final Class<T> type;

    private EntityCapability(Identifier name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    public static <T, C> EntityCapability<T, C> createSided(Identifier name, Class<T> type) {
        return new EntityCapability<>(name, type);
    }

    public static <T> EntityCapability<T, Void> create(Identifier name, Class<T> type) {
        return new EntityCapability<>(name, type);
    }

    public Identifier name() {
        return name;
    }

    public Class<T> type() {
        return type;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public T getCapability(Entity entity, @Nullable C context) {
        Map<EntityType<?>, ProviderEntry<?>> map = PROVIDERS.get(this);
        if (map == null) {
            return null;
        }
        ProviderEntry<T> entry = (ProviderEntry<T>) map.get(entity.getType());
        if (entry == null) {
            return null;
        }
        return entry.provider.get(entity, context);
    }

    @SuppressWarnings("unchecked")
    <S extends Entity> void registerFor(EntityType<S> entityType, EntityProvider<T, S, C> provider) {
        Map<EntityType<?>, ProviderEntry<?>> map =
                PROVIDERS.computeIfAbsent(this, key -> new HashMap<>());
        map.put(entityType, new ProviderEntry<>((entity, ctx) -> provider.get((S) entity, (C) ctx)));
    }

    @FunctionalInterface
    public interface EntityProvider<T, E extends Entity, C> {
        T get(E entity, C context);
    }

    @FunctionalInterface
    private interface RawEntityProvider<T> {
        T get(Entity entity, Object context);
    }

    private record ProviderEntry<T>(RawEntityProvider<T> provider) {
    }
}
