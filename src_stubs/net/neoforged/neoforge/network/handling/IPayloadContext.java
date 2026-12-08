package net.neoforged.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * 编译期兼容层，覆盖 classpath 中 NeoForge 26.3 的 IPayloadContext。
 * 旧版源码依赖 flow().isServerbound()/isClientbound()，而 26.3 的 PacketFlow 已无此方法。
 * 收发目前仍由 classpath 的 NeoForge 网络类提供；Fabric 运行时适配尚未接通（TODO）。
 */
public interface IPayloadContext {
    Player player();

    PayloadFlow flow();

    <T> CompletableFuture<T> enqueueWork(Supplier<T> supplier);

    CompletableFuture<Void> enqueueWork(Runnable runnable);

    void reply(CustomPacketPayload payload);

    void disconnect(Component reason);
}
