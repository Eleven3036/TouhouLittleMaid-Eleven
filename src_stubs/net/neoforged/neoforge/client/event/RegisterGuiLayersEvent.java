package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.gui.GuiLayer;

/**
 * HUD 图层注册事件（Fabric 适配）。
 *
 * <p>26.3 移除了 LayeredDraw，Fabric 的 {@code HudElementRegistry} 提供等价的
 * 按 id 插入能力，这里把 NeoForge 的 above/below 语义映射过去。</p>
 */
public class RegisterGuiLayersEvent extends Event {
    public void registerAbove(Identifier above, Identifier id, GuiLayer layer) {
        HudElementRegistry.attachElementAfter(above, id, layer::render);
    }

    public void registerBelow(Identifier below, Identifier id, GuiLayer layer) {
        HudElementRegistry.attachElementBefore(below, id, layer::render);
    }
}
