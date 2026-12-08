package com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.ysm;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.IAnimationPredicate;
import com.elfmcys.yesstevemodel.geckolib3.core.controller.CompositeAnimationController;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.molang.runtime.ExpressionEvaluator;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * 让 YSM 玩家模型在抱着女仆时播放抱人动作。
 * <p>
 * 26.3 的 openysm 没有实现 CarryOn/TLM 的抱人兼容（相关类是空实现），
 * 因此这里直接给玩家自己的 YSM 动画实体补一个专属动画控制器：
 * 玩家身上坐着女仆时播放模型自带的 {@code carryon:princess}，没有则退回
 * {@code carryon:entity}。
 */
public final class YsmCarryPoseHandler {
    private static final String CARRY_PRINCESS = "carryon:princess";
    private static final String CARRY_ENTITY = "carryon:entity";
    private static final String CONTROLLER_NAME = "tlm.carry";

    private YsmCarryPoseHandler() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        for (Player player : minecraft.level.players()) {
            if (!(player.getFirstPassenger() instanceof EntityMaid)) {
                continue;
            }
            install(player);
        }
    }

    private static void install(Player player) {
        PlayerCapability.get(player).ifPresent(capability -> {
            if (capability.getAnimationData().getAnimationControllerByName(CONTROLLER_NAME) != null) {
                return;
            }
            // 重置控制器可以让新加的控制器在下一帧一起完成初始化
            capability.clearAnimationControllers();
            capability.addAnimationController(
                    new CompositeAnimationController<>(capability, CONTROLLER_NAME, 0.1F, new CarryPredicate()));
            com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid.LOGGER.info(
                    "[TLM-YSM] installed maid carry controller for {}", player.getName().getString());
        });
    }

    private static final class CarryPredicate implements IAnimationPredicate<PlayerCapability> {
        @Override
        public PlayState predicate(AnimationEvent<PlayerCapability> event, ExpressionEvaluator<?> evaluator) {
            Player player = event.getAnimatable().entity;
            if (player.getFirstPassenger() instanceof EntityMaid) {
                if (event.getAnimatable().getAnimation(CARRY_PRINCESS) != null) {
                    return IAnimationPredicate.playLoopAnimation(event, CARRY_PRINCESS);
                }
                if (event.getAnimatable().getAnimation(CARRY_ENTITY) != null) {
                    return IAnimationPredicate.playLoopAnimation(event, CARRY_ENTITY);
                }
            }
            return PlayState.STOP;
        }
    }
}
