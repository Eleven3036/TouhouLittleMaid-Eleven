package com.github.tartaricacid.touhoulittlemaid.mixin.accessor;

import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 26.3 中 FenceGateBlock 不再直接持有开启/关闭音效，改为持有 WoodType，
 * 音效由 WoodType#fenceGateOpen / WoodType#fenceGateClose 提供。
 */
@Mixin(FenceGateBlock.class)
public interface FenceGateBlockAccessor {
    @Final
    @Accessor(value = "type", remap = false)
    WoodType tlmType();
}
