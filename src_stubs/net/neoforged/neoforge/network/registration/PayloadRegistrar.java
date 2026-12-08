package net.neoforged.neoforge.network.registration;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.PayloadFlow;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * NeoForge {@code PayloadRegistrar} 的 Fabric 适配实现。
 *
 * <p>注册流程：先用 Fabric {@link PayloadTypeRegistry} 注册 payload 类型，再用
 * {@code registerGlobalReceiver} 注册接收器，最后把 Fabric 的 Context 包装成
 * {@link IPayloadContext} 交给业务 handler。</p>
 *
 * <p>注意：本类同时引用客户端与服务端 Fabric API。服务端只调用 playToServer 时不应加载
 * 客户端类（JVM 延迟解析）；若后续出现类加载问题，可把 playToClient 拆到 client 专用类。</p>
 */
public final class PayloadRegistrar {
    private final String version;

    public PayloadRegistrar(String version) {
        this.version = version;
    }

    public String version() {
        return version;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type,
                                                                       StreamCodec<? extends ByteBuf, T> codec,
                                                                       PayloadHandler<T> handler) {
        PayloadTypeRegistry.serverboundPlay().register(type, (StreamCodec) codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                handler.handle(payload, new ServerPayloadContext(context)));
        return this;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type,
                                                                       StreamCodec<? extends ByteBuf, T> codec,
                                                                       PayloadHandler<T> handler) {
        PayloadTypeRegistry.clientboundPlay().register(type, (StreamCodec) codec);
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                handler.handle(payload, new ClientPayloadContext(context)));
        return this;
    }

    @FunctionalInterface
    public interface PayloadHandler<T extends CustomPacketPayload> {
        void handle(T payload, IPayloadContext context);
    }

    private record ServerPayloadContext(ServerPlayNetworking.Context context) implements IPayloadContext {
        @Override
        public Player player() {
            return context.player();
        }

        @Override
        public PayloadFlow flow() {
            return PayloadFlow.SERVERBOUND;
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> supplier) {
            CompletableFuture<T> future = new CompletableFuture<>();
            Runnable task = () -> {
                try {
                    future.complete(supplier.get());
                } catch (Throwable throwable) {
                    future.completeExceptionally(throwable);
                }
            };
            // NeoForge 的 enqueueWork 语义是在服务端主线程执行；
            // 之前用 ForkJoinPool 会把 setModelId 等实体修改跑到异步线程，导致同步失效
            var server = context.player().level().getServer();
            if (server == null || server.isSameThread()) {
                task.run();
            } else {
                server.execute(task);
            }
            return future;
        }

        @Override
        public CompletableFuture<Void> enqueueWork(Runnable runnable) {
            return this.enqueueWork(() -> {
                runnable.run();
                return null;
            });
        }

        @Override
        public void reply(CustomPacketPayload payload) {
            context.responseSender().sendPacket(payload);
        }

        @Override
        public void disconnect(Component reason) {
            context.player().connection.disconnect(reason);
        }
    }

    private record ClientPayloadContext(ClientPlayNetworking.Context context) implements IPayloadContext {
        @Override
        public Player player() {
            return context.player();
        }

        @Override
        public PayloadFlow flow() {
            return PayloadFlow.CLIENTBOUND;
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> supplier) {
            CompletableFuture<T> future = new CompletableFuture<>();
            Runnable task = () -> {
                try {
                    future.complete(supplier.get());
                } catch (Throwable throwable) {
                    future.completeExceptionally(throwable);
                }
            };
            // 客户端 payload 的处理需要回到客户端主线程（渲染线程）
            net.minecraft.client.Minecraft.getInstance().execute(task);
            return future;
        }

        @Override
        public CompletableFuture<Void> enqueueWork(Runnable runnable) {
            return this.enqueueWork(() -> {
                runnable.run();
                return null;
            });
        }

        @Override
        public void reply(CustomPacketPayload payload) {
            context.responseSender().sendPacket(payload);
        }

        @Override
        public void disconnect(Component reason) {
            // TODO: 客户端断开连接适配（需要 Minecraft#getConnection 访问），当前保持 no-op。
        }
    }
}
