package net.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Function;
import java.util.function.Supplier;

public final class AttachmentType<T> {
    private final Function<Object, T> factory;
    private final Object codec;
    private final Object syncCodec;
    private final boolean copyOnDeath;

    private AttachmentType(Function<Object, T> factory, Object codec, Object syncCodec, boolean copyOnDeath) {
        this.factory = factory;
        this.codec = codec;
        this.syncCodec = syncCodec;
        this.copyOnDeath = copyOnDeath;
    }

    public T createDefault() {
        return this.factory.apply(null);
    }

    /**
     * 以附着对象作为工厂参数创建默认值（GeckoMaidEntity.TYPE 这类写法需要）。
     */
    public T createDefault(Object holder) {
        return this.factory.apply(holder);
    }

    public Object codec() {
        return codec;
    }

    public Object syncCodec() {
        return syncCodec;
    }

    public boolean copyOnDeath() {
        return copyOnDeath;
    }

    public static <T> Builder<T> builder(Supplier<T> factory) {
        return new Builder<>(holder -> factory.get());
    }

    public static <T> Builder<T> builder(Function<Object, T> factory) {
        return new Builder<>(factory);
    }

    public static <T> Builder<T> serialize(Codec<T> codec) {
        return new Builder<T>(holder -> null).serialize(codec);
    }

    public static <T> Builder<T> serialize(MapCodec<T> codec) {
        return new Builder<T>(holder -> null).serialize(codec);
    }

    public static final class Builder<T> {
        private Function<Object, T> factory;
        private Object codec;
        private Object syncCodec;
        private boolean copyOnDeath;

        private Builder(Function<Object, T> factory) {
            this.factory = factory;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(MapCodec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(Codec<T> codec, Supplier<T> factory) {
            this.codec = codec;
            this.factory = holder -> factory.get();
            return this;
        }

        public <B> Builder<T> sync(StreamCodec<B, T> codec) {
            this.syncCodec = codec;
            return this;
        }

        public Builder<T> copyOnDeath() {
            this.copyOnDeath = true;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this.factory, this.codec, this.syncCodec, this.copyOnDeath);
        }
    }
}
