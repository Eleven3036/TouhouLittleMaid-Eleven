package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.bus.api.Event;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 客户端 Tooltip 组件工厂注册事件（Fabric 适配）。
 *
 * <p>26.3 的 {@code ClientTooltipComponent.create} 是硬编码 switch，没有注册表；
 * Fabric 提供 {@link ClientTooltipComponentCallback} 作为等价扩展点。</p>
 */
public class RegisterClientTooltipComponentFactoriesEvent extends Event {
    private static final Map<Class<?>, Function<?, ClientTooltipComponent>> FACTORIES = new LinkedHashMap<>();
    private static boolean callbackRegistered;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends TooltipComponent> void register(Class<T> type, Function<T, ClientTooltipComponent> factory) {
        FACTORIES.put(type, factory);
        if (!callbackRegistered) {
            callbackRegistered = true;
            ClientTooltipComponentCallback.EVENT.register(component -> {
                for (Map.Entry<Class<?>, Function<?, ClientTooltipComponent>> entry : FACTORIES.entrySet()) {
                    if (entry.getKey().isInstance(component)) {
                        return (ClientTooltipComponent) ((Function) entry.getValue()).apply(component);
                    }
                }
                return null;
            });
        }
    }
}
