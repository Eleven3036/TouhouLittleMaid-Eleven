package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3 移植端没有 NeoForge 的耕地踩踏事件，这里手动补上（女仆不踩坏耕地）。
 */
@Mixin(FarmlandBlock.class)
public class FarmlandBlockMixin {
    @Inject(method = "fallOn", at = @At("HEAD"), cancellable = true)
    private void tlmPreventMaidTrample(Level level, BlockState state, BlockPos pos, Entity entity,
                                       double fallDistance, CallbackInfo ci) {
        if (entity instanceof EntityMaid) {
            BlockEvent.FarmlandTrampleEvent event =
                    new BlockEvent.FarmlandTrampleEvent(level, pos, state, (float) fallDistance, entity);
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        }
    }
}
