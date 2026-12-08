package net.neoforged.neoforge.client.event;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 特殊模型渲染器注册事件（Fabric 适配）。
 *
 * <p>26.3 使用 {@code SpecialModelRenderers.ID_MAPPER} 保存 id→codec，字段为私有，
 * 这里反射拿到后调用其公开的 {@code put}。</p>
 */
public class RegisterSpecialModelRendererEvent extends Event {
    private static Object idMapper;
    private static Method putMethod;

    public void register(Identifier id, MapCodec<?> codec) {
        try {
            Object mapper = idMapper();
            putMethod.invoke(mapper, id, codec);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("无法注册特殊模型渲染器: " + id, e);
        }
    }

    private static Object idMapper() throws ReflectiveOperationException {
        if (idMapper == null) {
            Field field = SpecialModelRenderers.class.getDeclaredField("ID_MAPPER");
            field.setAccessible(true);
            idMapper = field.get(null);
            putMethod = idMapper.getClass().getMethod("put", Object.class, Object.class);
        }
        return idMapper;
    }
}
