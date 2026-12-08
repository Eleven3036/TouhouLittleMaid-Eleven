package com.github.tartaricacid.touhoulittlemaid.datagen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.timeline.Timeline;

/**
 * Port stub: datagen 包被排除编译，主代码及 datagen\tag 仍引用其中的常量。
 */
public final class TimelinesProvider {
    private TimelinesProvider() {
    }

    public static final ResourceKey<Timeline> MAID_SCHEDULE = ResourceKey.create(
            net.minecraft.core.registries.Registries.TIMELINE,
            Identifier.fromNamespaceAndPath("touhou_little_maid_eleven", "maid_schedule"));
}
