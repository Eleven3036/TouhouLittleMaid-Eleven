package com.github.tartaricacid.touhoulittlemaid.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 26.3 移植端没有 NeoForge 的物品使用完成事件，这里手动补上。
 * <p>
 * 依赖它的功能：女仆喝堆叠药水时返还玻璃瓶。
 */
@Mixin(LivingEntity.class)
public class LivingEntityUseItemMixin {
    @Redirect(method = "completeUsingItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack tlmFireUseItemFinish(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack original = stack.copy();
        int duration = stack.getUseDuration(entity);
        ItemStack result = stack.finishUsingItem(level, entity);
        LivingEntityUseItemEvent.Finish event =
                new LivingEntityUseItemEvent.Finish(entity, original, duration, result);
        NeoForge.EVENT_BUS.post(event);
        return event.getResultStack();
    }
}
