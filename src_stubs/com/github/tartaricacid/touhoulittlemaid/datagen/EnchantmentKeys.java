package com.github.tartaricacid.touhoulittlemaid.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * 编译期占位：原类位于 datagen 包，构建时被排除，这里提供主代码引用所需的最小 API。
 */
public final class EnchantmentKeys {
    private EnchantmentKeys() {
    }

    public static final ResourceKey<Enchantment> SPEEDY = key("speedy");
    public static final ResourceKey<Enchantment> IMPEDING = key("impeding");
    public static final ResourceKey<Enchantment> ENDERS_ENDER = key("enders_ender");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT,
                Identifier.fromNamespaceAndPath("touhou_little_maid_eleven", name));
    }

    public static int getEnchantmentLevel(RegistryAccess access, ResourceKey<Enchantment> key, ItemStack stack) {
        return access.lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }

    public static Holder<Enchantment> getEnchantmentHolder(RegistryAccess access, ResourceKey<Enchantment> key) {
        return access.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }
}
