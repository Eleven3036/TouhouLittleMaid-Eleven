package net.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 方块能力（capability）描述符及最小注册表。
 */
public final class BlockCapability<T, C> {
    private static final Map<BlockCapability<?, ?>, Map<Block, ProviderEntry<?>>> PROVIDERS =
            new IdentityHashMap<>();

    private final Identifier name;
    private final Class<T> type;

    private BlockCapability(Identifier name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    public static <T, C> BlockCapability<T, C> createSided(Identifier name, Class<T> type) {
        return new BlockCapability<>(name, type);
    }

    public static <T> BlockCapability<T, Void> create(Identifier name, Class<T> type) {
        return new BlockCapability<>(name, type);
    }

    public Identifier name() {
        return name;
    }

    public Class<T> type() {
        return type;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public T getCapability(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity,
                           @Nullable C context) {
        Map<Block, ProviderEntry<?>> map = PROVIDERS.get(this);
        if (map == null) {
            return null;
        }
        ProviderEntry<T> entry = (ProviderEntry<T>) map.get(state.getBlock());
        if (entry == null) {
            return null;
        }
        return entry.provider.get(level, pos, state, blockEntity, context);
    }

    @SuppressWarnings("unchecked")
    <B extends Block> void registerFor(B block, BlockProvider<T, C> provider) {
        Map<Block, ProviderEntry<?>> map = PROVIDERS.computeIfAbsent(this, key -> new HashMap<>());
        map.put(block, new ProviderEntry<>((level, pos, state, be, ctx) ->
                provider.get(level, pos, state, be, (C) ctx)));
    }

    @FunctionalInterface
    public interface BlockProvider<T, C> {
        T get(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, C context);
    }

    @FunctionalInterface
    private interface RawBlockProvider<T> {
        T get(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, Object context);
    }

    private record ProviderEntry<T>(RawBlockProvider<T> provider) {
    }
}
