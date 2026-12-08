package net.neoforged.neoforge.common.extensions;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public interface IMenuTypeExtension<T extends AbstractContainerMenu> {
    interface IContainerFactory<T extends AbstractContainerMenu> {
        T create(int windowId, Inventory inventory, RegistryFriendlyByteBuf data);
    }

    static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
        // TODO port: 26.3 用 Fabric 的 ExtendedMenuType 承载额外打开数据（NeuForge IMenuTypeExtension.create 的等价物）
        return new ExtendedMenuType<T, byte[]>(
                (syncId, inv, bytes) -> factory.create(syncId, inv,
                        new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), inv.player.registryAccess())),
                StreamCodec.<RegistryFriendlyByteBuf, byte[]>of(
                        (buf, bytes) -> buf.writeByteArray(bytes),
                        buf -> buf.readByteArray()));
    }

    /**
     * 把 int 写入一段独立的字节数据，供 ExtendedMenuProvider#getScreenOpeningData 使用。
     */
    static byte[] writeInt(int value) {
        ByteBuf buf = Unpooled.buffer();
        try {
            new FriendlyByteBuf(buf).writeInt(value);
            return ByteBufUtil.getBytes(buf);
        } finally {
            buf.release();
        }
    }
}
