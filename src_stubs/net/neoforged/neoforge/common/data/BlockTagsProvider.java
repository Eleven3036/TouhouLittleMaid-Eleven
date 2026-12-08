package net.neoforged.neoforge.common.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

/**
 * Port stub: NeoForge 的 BlockTagsProvider 在 26.3 的标签系统重构后已不存在。
 * 仅用于让旧版数据生成代码通过编译，真实数据生成逻辑未实现。
 */
public abstract class BlockTagsProvider {
    protected BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
    }

    protected abstract void addTags(HolderLookup.Provider provider);

    protected Appender tag(TagKey<Block> key) {
        return new Appender();
    }

    public static class Appender {
        public Appender add(TagEntry entry) {
            return this;
        }

        public Appender add(TagEntry... entries) {
            return this;
        }

        public Appender add(Block... blocks) {
            return this;
        }

        public Appender addTag(TagKey<Block> key) {
            return this;
        }
    }
}
