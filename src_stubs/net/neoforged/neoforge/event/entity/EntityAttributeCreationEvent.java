package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.bus.api.Event;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 实体属性注册事件（Fabric 适配）。
 *
 * <p>NeoForge 会为每个实体类型写入 {@code DefaultAttributes}。26.3 中该映射为私有
 * {@code SUPPLIERS}，这里先收集到可写 Map，事件 post 完成后由 {@link #flush()} 通过反射写入。</p>
 */
public class EntityAttributeCreationEvent extends Event {
    private final Map<EntityType<? extends LivingEntity>, AttributeSupplier> attributes = new LinkedHashMap<>();

    public EntityAttributeCreationEvent() {
    }

    public void put(EntityType<? extends LivingEntity> entityType, AttributeSupplier attributes) {
        this.attributes.put(entityType, attributes);
    }

    public int size() {
        return attributes.size();
    }

    /**
     * 把收集到的属性写入原版 {@code DefaultAttributes.SUPPLIERS}。
     *
     * @return 实际写入的条目数
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public int flush() {
        if (attributes.isEmpty()) {
            return 0;
        }
        try {
            Field field = DefaultAttributes.class.getDeclaredField("SUPPLIERS");
            field.setAccessible(true);
            Map suppliers = (Map) field.get(null);
            suppliers.putAll(attributes);
            return attributes.size();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("无法写入 DefaultAttributes.SUPPLIERS", e);
        }
    }
}
