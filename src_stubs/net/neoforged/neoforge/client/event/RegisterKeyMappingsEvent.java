package net.neoforged.neoforge.client.event;

import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.Event;

/**
 * 按键映射注册事件（Fabric 适配）。
 *
 * <p>26.3 中 {@link KeyMapping} 的构造器会自行登记到 {@code KeyMapping.ALL}，
 * 因此这里只需补登记自定义分类；重复登记分类会被忽略。</p>
 */
public class RegisterKeyMappingsEvent extends Event {
    public void registerCategory(KeyMapping.Category category) {
        try {
            KeyMapping.Category.register(category.id());
        } catch (IllegalArgumentException ignored) {
            // 已存在同名分类，复用即可
        }
    }

    public void register(KeyMapping keyMapping) {
        // 构造 KeyMapping 时已完成登记，这里保留入口以匹配 NeoForge 语义。
    }
}
