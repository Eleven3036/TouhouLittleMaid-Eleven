package com.github.tartaricacid.touhoulittlemaid.util;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/**
 * TODO port: 26.3 移除了 BlockBehaviour.simpleCodec，方块不再需要 MapCodec。
 * 这里提供编译期的空实现，真实 codec 行为待后续按 26.3 的方块序列化方案补齐。
 */
public final class PortCodec {
    private PortCodec() {
    }

    public static <B extends BlockBehaviour> MapCodec<B> simpleCodec(Function<BlockBehaviour.Properties, B> factory) {
        return null;
    }
}
