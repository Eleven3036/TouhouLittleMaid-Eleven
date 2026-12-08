package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.item.AbstractStoreMaidItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3 移除了 Forge 的 Item#onEntityItemUpdate 钩子，这里补回，
 * 让装有女仆的魂符掉落物保持永久存在、发光且免疫伤害。
 */
@Mixin(ItemEntity.class)
public class ItemEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void tlmStoreMaidItemTick(CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        ItemStack stack = self.getItem();
        if (stack.getItem() instanceof AbstractStoreMaidItem storeMaidItem) {
            storeMaidItem.onEntityItemUpdate(stack, self);
        }
    }
}
