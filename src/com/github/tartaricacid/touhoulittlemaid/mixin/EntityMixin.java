package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.event.maid.MaidPortalSoulHandler;
import com.github.tartaricacid.touhoulittlemaid.mixin.accessor.EntityAccessor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(
            method = "positionRider(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    protected void positionRider(Entity passenger, Entity.MoveFunction callback, CallbackInfo ci) {
        if (passenger instanceof EntityMaid maid && maid.getVehicle() instanceof Player player) {
            Vec3 position = player.position();
            float radians = (float) -Math.toRadians(player.yBodyRot);
            Vec3 offset = position.add(new Vec3(0, 0, 0.75).yRot(radians));
            double yOffset = 0.15;
            if (player.isDescending()) {
                yOffset = yOffset - 0.3;
            }
            callback.accept(passenger, offset.x(), offset.y() + yOffset, offset.z());
            ci.cancel();
        }
    }

    /**
     * 修改为在 Entity.move() 中 collide() 调用的前后设置 inPhysicalCheck 标志
     * 以避免其它 mod 对 collide() 的修改导致 inPhysicalCheck 永久卡在 true 的问题
     */
    @Inject(
            method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;")
    )
    private void beforeCollide(MoverType type, Vec3 movement, CallbackInfo ci) {
        if ((Object) this instanceof EntityBroom broom) {
            broom.inPhysicalCheck = true;
        }
    }

    @Inject(
            method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", shift = At.Shift.AFTER)
    )
    private void afterCollide(MoverType type, Vec3 movement, CallbackInfo ci) {
        if ((Object) this instanceof EntityBroom broom) {
            broom.inPhysicalCheck = false;
        }
    }

    /**
     * 玩家通过传送门跨维度前：跟随状态的女仆自动收进玩家身上的魂符，
     * 没有空魂符则原地坐下并取消跟随。
     */
    @Inject(
            method = "teleportToPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/portal/TeleportTransition;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/world/entity/Entity;"
            )
    )
    private void tlmStoreFollowingMaidsOnPortal(ServerLevel originLevel, TeleportTransition transition,
                                                CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && transition.newLevel() != originLevel) {
            MaidPortalSoulHandler.onPlayerEnterPortal(player, originLevel);
        }
    }

    @Inject(
            method = "getBoundingBox",
            at = @At("RETURN"),
            cancellable = true
    )
    @SuppressWarnings("ConstantConditions")
    private void onGetBoundingBox(CallbackInfoReturnable<AABB> cir) {
        if ((Object) this instanceof EntityBroom broom && broom.inPhysicalCheck) {
            cir.setReturnValue(broom.getPhysicalBoundingBox());
        }
    }

    /**
     * 26.3 的 {@code startRiding} 会对载具实体类型做 {@code canSerialize()} 校验，玩家类型为 false，
     * 导致女仆无法骑到玩家身上。这里对「女仆骑玩家」直接走强制挂载流程，完全不依赖该校验。
     */
    @Inject(
            method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void tlmForceMaidRidePlayer(Entity vehicle, boolean force, boolean causeGameEvent,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof EntityMaid maid) || !(vehicle instanceof Player)) {
            return;
        }
        if (maid.getVehicle() == vehicle) {
            cir.setReturnValue(false);
            return;
        }
        if (!force && !((EntityAccessor) vehicle).tlmCanAddPassenger(maid)) {
            cir.setReturnValue(false);
            return;
        }
        if (maid.isPassenger()) {
            maid.stopRiding();
        }
        maid.setPose(Pose.STANDING);
        ((EntityAccessor) maid).tlmSetVehicle(vehicle);
        ((EntityAccessor) vehicle).tlmAddPassenger(maid);
        cir.setReturnValue(true);
    }

    @WrapOperation(
            method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/EntityType;canSerialize()Z"
            )
    )
    @SuppressWarnings("ConstantConditions")
    private boolean allowMaidToRide(EntityType<?> instance, Operation<Boolean> original) {
        // 也许不止玩家实体类型在构建时调用了noSave（即canSerialize为false）
        // 因此这里暂时注释掉玩家类型判断，以防不兼容其他实体
        if (/*instance == EntityType.PLAYER && */(Entity) (Object) this instanceof EntityMaid) {
            return true;
        } else {
            return original.call(instance);
        }
    }
}
