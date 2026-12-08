package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.api.mixin.IBlockBurningCacheMixin;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Block.class)
@SuppressWarnings("all")
public abstract class BlockBurningCache extends BlockBehaviour implements ItemLike, IBlockExtension, IBlockBurningCacheMixin {
    @Unique
    public Boolean touhou_little_maid_eleven$isBurning = null;
    @Unique
    public Boolean touhou_little_maid_eleven$cannotCache = null;

    public BlockBurningCache(Properties properties) {
        super(properties);
    }

    @Override
    public void touhou_little_maid_eleven$setBurning(boolean isBurning) {
        touhou_little_maid_eleven$isBurning = isBurning;
    }

    @Override
    public Boolean touhou_little_maid_eleven$isBurning() {
        return touhou_little_maid_eleven$isBurning;
    }

    @Override
    public void touhou_little_maid_eleven$setCannotCache(boolean cannotCache) {
        touhou_little_maid_eleven$cannotCache = cannotCache;
    }

    @Override
    public Boolean touhou_little_maid_eleven$cannotCache() {
        return touhou_little_maid_eleven$cannotCache;
    }
}
