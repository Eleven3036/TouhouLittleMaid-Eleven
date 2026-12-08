package net.minecraft.world.item;

import java.util.function.Consumer;

/**
 * 26.3 中 {@link CreativeModeTab.Output} 变为 protected，外部包无法直接书写该类型。
 * 该类位于原版包内（protected 同时具备包内可见性），把该类型转换为公开的
 * {@link Consumer} 视图，供模组的创造模式标签页继续使用。
 */
public final class CreativeTabBridge {
    public interface Filler {
        void fill(CreativeModeTab.ItemDisplayParameters params, Consumer<ItemStack> output);
    }

    private CreativeTabBridge() {
    }

    public static CreativeModeTab.Builder displayItems(CreativeModeTab.Builder builder, Filler filler) {
        return builder.displayItems((params, output) -> filler.fill(params, output::accept));
    }
}
