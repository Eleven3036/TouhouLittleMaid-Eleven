package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.Event;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 实体生成位置注册事件（Fabric 适配）。
 *
 * <p>26.3 中 {@code SpawnPlacements#register} 与 {@code DATA_BY_TYPE} 均为私有，
 * 这里先收集，再在 {@link #flush()} 中通过反射写入。</p>
 */
public class RegisterSpawnPlacementsEvent extends Event {
    private final List<PlacementEntry<?>> entries = new ArrayList<>();

    public RegisterSpawnPlacementsEvent() {
    }

    public enum Operation {
        REPLACE,
        ADD
    }

    public <T extends Mob> void register(EntityType<T> entityType, SpawnPlacementType placementType,
                                         Heightmap.Types heightmapType, SpawnPlacements.SpawnPredicate<T> predicate) {
        register(entityType, placementType, heightmapType, predicate, Operation.REPLACE);
    }

    public <T extends Mob> void register(EntityType<T> entityType, SpawnPlacementType placementType,
                                         Heightmap.Types heightmapType, SpawnPlacements.SpawnPredicate<T> predicate,
                                         Operation operation) {
        entries.add(new PlacementEntry<>(entityType, placementType, heightmapType, predicate, operation));
    }

    public int size() {
        return entries.size();
    }

    /**
     * 把收集到的生成位置写入原版 {@code SpawnPlacements.DATA_BY_TYPE}。
     *
     * @return 实际写入的条目数
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public int flush() {
        if (entries.isEmpty()) {
            return 0;
        }
        try {
            Field field = SpawnPlacements.class.getDeclaredField("DATA_BY_TYPE");
            field.setAccessible(true);
            Map dataByType = (Map) field.get(null);
            Class<?> dataType = Class.forName("net.minecraft.world.entity.SpawnPlacements$Data");
            Constructor<?> constructor = dataType.getDeclaredConstructor(
                    Heightmap.Types.class, SpawnPlacementType.class, SpawnPlacements.SpawnPredicate.class);
            constructor.setAccessible(true);
            for (PlacementEntry<?> entry : entries) {
                Object data = constructor.newInstance(entry.heightmapType, entry.placementType, entry.predicate);
                dataByType.put(entry.entityType, data);
            }
            return entries.size();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("无法写入 SpawnPlacements.DATA_BY_TYPE", e);
        }
    }

    private record PlacementEntry<T extends Mob>(EntityType<T> entityType, SpawnPlacementType placementType,
                                                 Heightmap.Types heightmapType,
                                                 SpawnPlacements.SpawnPredicate<T> predicate,
                                                 Operation operation) {
    }
}
