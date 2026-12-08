package net.neoforged.neoforge.network.handling;

/**
 * 编译期兼容层：旧版 NeoForge 的 IPayloadContext.flow() 返回 vanilla PacketFlow，
 * 该枚举带有 isServerbound()/isClientbound()。而当前 Minecraft 26.3 的 PacketFlow
 * 已移除这两个判定方法，因此改用本枚举承载方向信息。
 */
public enum PayloadFlow {
    SERVERBOUND,
    CLIENTBOUND;

    public boolean isServerbound() {
        return this == SERVERBOUND;
    }

    public boolean isClientbound() {
        return this == CLIENTBOUND;
    }
}
