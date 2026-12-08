package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.Event;

/**
 * 客户端资源重载监听器注册事件（Fabric 适配）。
 *
 * <p>直接落到 Fabric 的 {@link ResourceLoader}，监听器会在后续资源重载时执行。</p>
 */
public class AddClientReloadListenersEvent extends Event {
    public void addListener(Identifier id, PreparableReloadListener listener) {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id, listener);
    }
}
