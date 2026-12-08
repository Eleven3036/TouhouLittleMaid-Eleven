package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.block.BlockMaidBed;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 的 LivingEntity#setPosToBed 只接受 AbstractBedBlock，女仆床是 HorizontalDirectionalBlock。
 * 这会导致 baseTick 每 tick 都判定“床不存在”并调用 stopSleeping，表现为躺下秒起。
 * 这里对女仆床补上正确的睡觉高度，让原版逻辑认为床有效。
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntitySleepMixin {
    @Shadow
    private void setPosToBed(double sleepHeight, BlockPos pos) {
        throw new AssertionError();
    }

    @Inject(method = "setPosToBed(Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true)
    private void tlmMaidBedPos(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        BlockState state = self.level().getBlockState(pos);
        if (state.getBlock() instanceof BlockMaidBed) {
            // 0.5625 为床面高度，方法内部会再加 0.125
            this.setPosToBed(0.5625D, pos);
            cir.setReturnValue(true);
        }
    }

    /**
     * LivingEntity#tick 每 tick 会执行
     * if (isSleeping() && !canInteractWithLevel() && !checkBedExists()) stopSleeping();
     * checkBedExists 同样只认 AbstractBedBlock，必须让女仆床也返回 true。
     */
    @Inject(method = "checkBedExists()Z", at = @At("HEAD"), cancellable = true)
    private void tlmMaidBedExists(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        BlockPos pos = self.getSleepingPos().orElse(null);
        if (pos != null && self.level().getBlockState(pos).getBlock() instanceof BlockMaidBed) {
            cir.setReturnValue(true);
        }
    }
}
