package com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitAttribute;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.behavior.CrossbowAttack;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/**
 * 原版的 CrossbowAttack 调用了 BehaviorUtils.canSee，导致射击限制在 16 格内
 * <p>
 * 26.3 中父类的 crossbowState/attackDelay 已改为 private，这里维护自身状态并重写 tick。
 */
public class MaidCrossbowAttack extends CrossbowAttack<EntityMaid, EntityMaid> {
    private int attackDelay;
    private CrossbowState crossbowState = CrossbowState.UNCHARGED;

    private enum CrossbowState {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY_TO_ATTACK
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
        return maid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
                .map(target -> maid.isHolding(this::isCrossbow) && maid.canSee(target))
                .orElse(false);
    }

    @Override
    protected void tick(ServerLevel level, EntityMaid maid, long gameTime) {
        maid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
                .ifPresent(target -> this.crossbowAttack(maid, target));
    }

    private boolean isCrossbow(ItemStack stack) {
        return stack.getItem() instanceof CrossbowItem;
    }

    /**
     * 重写一遍攻击状态机，添加自己的冷却时间判断
     */
    private void crossbowAttack(EntityMaid shooter, LivingEntity target) {
        if (this.crossbowState == CrossbowState.UNCHARGED) {
            shooter.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.crossbowState = CrossbowState.CHARGING;
            shooter.setChargingCrossbow(true);
        } else if (this.crossbowState == CrossbowState.CHARGING) {
            if (!shooter.isUsingItem()) {
                this.crossbowState = CrossbowState.UNCHARGED;
            }

            int useTicks = shooter.getTicksUsingItem();
            ItemStack crossbowStack = shooter.getUseItem();
            if (useTicks >= CrossbowItem.getChargeDuration(crossbowStack, shooter)) {
                shooter.releaseUsingItem();
                this.crossbowState = CrossbowState.CHARGED;
                this.attackDelay = 20 + shooter.getRandom().nextInt(20);
                AttributeInstance attribute = shooter.getAttribute(InitAttribute.MAID_CROSSBOW_ATTACK_SPEED.toHolder());
                if (attribute != null) {
                    this.attackDelay = (int) (this.attackDelay / attribute.getValue());
                }
                shooter.setChargingCrossbow(false);
            }
        } else if (this.crossbowState == CrossbowState.CHARGED) {
            this.attackDelay--;
            if (this.attackDelay <= 0) {
                this.crossbowState = CrossbowState.READY_TO_ATTACK;
            }
        } else if (this.crossbowState == CrossbowState.READY_TO_ATTACK) {
            shooter.performRangedAttack(target, 1.0F);
            this.crossbowState = CrossbowState.UNCHARGED;
        }
    }
}
