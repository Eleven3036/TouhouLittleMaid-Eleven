package net.neoforged.neoforge.common;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

public final class CommonHooks {
    private CommonHooks() {
    }

    public static float onLivingDamagePre(LivingEntity entity, DamageContainer container) {
        return container.getNewDamage();
    }

    public static void onLivingDamagePost(LivingEntity entity, DamageContainer container) {
    }

    @SuppressWarnings("unchecked")
    public static <T> net.minecraft.core.HolderLookup.RegistryLookup<T> resolveLookup(
            net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> key) {
        // TODO port: 26.3 需要从当前 RegistryAccess 解析，这里先返回 null 供编译
        return null;
    }
}
