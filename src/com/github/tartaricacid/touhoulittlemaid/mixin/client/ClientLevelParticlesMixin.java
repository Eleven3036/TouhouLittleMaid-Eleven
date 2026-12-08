package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityAltar;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 祭坛本体只渲染存放到上面的方块，破坏/挖掘粒子也要用存放方块的外观。
 * <p>
 * 对应原本的 BlockAltarExtensions（NeoForge 的 IClientBlockExtensions，移植端没有该机制）。
 */
@Mixin(ClientLevel.class)
public class ClientLevelParticlesMixin {
    @Unique
    private static final ThreadLocal<Boolean> TLM_RENDERING_ALTAR_PARTICLE = ThreadLocal.withInitial(() -> false);

    @Inject(method = "addDestroyBlockEffect", at = @At("HEAD"), cancellable = true)
    private void tlmAltarDestroyEffect(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (TLM_RENDERING_ALTAR_PARTICLE.get()) {
            return;
        }
        ClientLevel level = (ClientLevel) (Object) this;
        BlockState storageState = tlmAltarStorageState(level, pos, state);
        if (storageState != state) {
            TLM_RENDERING_ALTAR_PARTICLE.set(true);
            try {
                level.addDestroyBlockEffect(pos, storageState);
            } finally {
                TLM_RENDERING_ALTAR_PARTICLE.set(false);
            }
            ci.cancel();
        }
    }

    @Inject(method = "addBreakingBlockEffects", at = @At("HEAD"), cancellable = true)
    private void tlmAltarBreakingEffects(BlockPos pos, Direction side, boolean flag, CallbackInfo ci) {
        ClientLevel level = (ClientLevel) (Object) this;
        BlockState storageState = tlmAltarStorageState(level, pos, level.getBlockState(pos));
        if (storageState == level.getBlockState(pos)) {
            return;
        }
        tlmSpawnCrackParticles(level, pos, storageState, side);
        ci.cancel();
    }

    @Unique
    private static BlockState tlmAltarStorageState(ClientLevel level, BlockPos pos, BlockState state) {
        if (state.getBlock() != InitBlocks.ALTAR.get()) {
            return state;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof BlockEntityAltar altar) {
            BlockState storageState = altar.getStorageState();
            if (storageState != null && !storageState.isAir()) {
                return storageState;
            }
        }
        return state;
    }

    @Unique
    private static void tlmSpawnCrackParticles(ClientLevel level, BlockPos pos, BlockState state, Direction side) {
        if (state.getRenderShape() == RenderShape.INVISIBLE) {
            return;
        }
        AABB aabb = state.getShape(level, pos).bounds();
        RandomSource random = level.getRandom();
        for (int i = 0; i < 4; i++) {
            double x = pos.getX() + random.nextDouble() * (aabb.maxX - aabb.minX - 0.2) + 0.1 + aabb.minX;
            double y = pos.getY() + random.nextDouble() * (aabb.maxY - aabb.minY - 0.2) + 0.1 + aabb.minY;
            double z = pos.getZ() + random.nextDouble() * (aabb.maxZ - aabb.minZ - 0.2) + 0.1 + aabb.minZ;
            if (side == Direction.DOWN) {
                y = pos.getY() + aabb.minY - 0.1;
            }
            if (side == Direction.UP) {
                y = pos.getY() + aabb.maxY + 0.1;
            }
            if (side == Direction.NORTH) {
                z = pos.getZ() + aabb.minZ - 0.1;
            }
            if (side == Direction.SOUTH) {
                z = pos.getZ() + aabb.maxZ + 0.1;
            }
            if (side == Direction.WEST) {
                x = pos.getX() + aabb.minX - 0.1;
            }
            if (side == Direction.EAST) {
                x = pos.getX() + aabb.maxX + 0.1;
            }
            TerrainParticle particle = new TerrainParticle(level, x, y, z, 0, 0, 0, state);
            particle.setPower(0.2F);
            Minecraft.getInstance().particleEngine.add(particle);
        }
    }
}
