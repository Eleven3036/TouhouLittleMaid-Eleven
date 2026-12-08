package net.neoforged.neoforge.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.block.state.BlockState;

public final class EventHooks {
    private EventHooks() {
    }

    public static boolean onEntityDestroyBlock(Entity entity, BlockPos pos, BlockState state) {
        return true;
    }

    public static void finalizeMobSpawn(Mob mob, ServerLevel level, DifficultyInstance difficulty,
                                        EntitySpawnReason reason, Object spawnData) {
        finalizeMobSpawn(mob, level, difficulty, reason, spawnData, false);
    }

    public static void finalizeMobSpawn(Mob mob, ServerLevel level, DifficultyInstance difficulty,
                                        EntitySpawnReason reason, Object spawnData, boolean isSpawner) {
        // 26.3 没有 NeoForge 的 FinalizeSpawnEvent，直接调用原版 finalizeSpawn
        mob.finalizeSpawn(level, difficulty, reason, (SpawnGroupData) spawnData);
    }
}
