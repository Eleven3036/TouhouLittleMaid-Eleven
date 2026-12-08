package net.neoforged.neoforge.network.event;

import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * 编译期兼容 + Fabric 注册入口。
 * NeoForge 事件总线会调用 {@code NetworkHandler#register}；当前桩保留相同入口。
 */
public class RegisterPayloadHandlersEvent extends Event {
    private final String version;

    public RegisterPayloadHandlersEvent() {
        this("1.0.0");
    }

    public RegisterPayloadHandlersEvent(String version) {
        this.version = version;
    }

    public PayloadRegistrar registrar(String version) {
        // 事件本身不强制版本；保留参数以匹配源码调用。
        return new PayloadRegistrar(version);
    }

    public String getVersion() {
        return version;
    }
}
