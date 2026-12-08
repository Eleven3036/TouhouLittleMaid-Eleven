package net.minecraft.data.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.concurrent.CompletableFuture;

/**
 * Port stub: 26.3 移除了通用 KeyTagProvider。
 * 仅用于让旧版数据生成代码通过编译。
 */
public abstract class KeyTagProvider<T> {
    protected KeyTagProvider(PackOutput output, ResourceKey<? extends Registry<T>> registryKey,
                             CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
    }

    protected abstract void addTags(HolderLookup.Provider provider);

    protected Appender<T> tag(TagKey<T> key) {
        return new Appender<>();
    }

    public static class Appender<T> {
        public Appender<T> add(ResourceKey<T> key) {
            return this;
        }

        @SafeVarargs
        public final Appender<T> add(ResourceKey<T>... keys) {
            return this;
        }
    }
}
