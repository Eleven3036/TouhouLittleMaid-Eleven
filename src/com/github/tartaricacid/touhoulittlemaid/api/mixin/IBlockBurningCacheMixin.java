package com.github.tartaricacid.touhoulittlemaid.api.mixin;

@SuppressWarnings("all")
public interface IBlockBurningCacheMixin {
    Boolean touhou_little_maid_eleven$isBurning();

    void touhou_little_maid_eleven$setBurning(boolean isBurning);

    Boolean touhou_little_maid_eleven$cannotCache();

    void touhou_little_maid_eleven$setCannotCache(boolean cannotCache);
}
