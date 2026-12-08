package com.github.tartaricacid.touhoulittlemaid.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.3 移植端没有 NeoForge 的潜在生成事件，这里手动补上（妖精女仆自然生成依赖它）。
 */
@Mixin(NaturalSpawner.class)
public class NaturalSpawnerMixin {
    @Inject(method = "mobsAt", at = @At("RETURN"), cancellable = true)
    private static void tlmFirePotentialSpawns(ServerLevel level, StructureManager structureManager,
                                               ChunkGenerator generator, MobCategory category, BlockPos pos,
                                               CallbackInfoReturnable<WeightedList<MobSpawnSettings.SpawnerData>> cir) {
        WeightedList<MobSpawnSettings.SpawnerData> original = cir.getReturnValue();
        List<Weighted<MobSpawnSettings.SpawnerData>> list = new ArrayList<>(original.unwrap());
        LevelEvent.PotentialSpawns event = new LevelEvent.PotentialSpawns(level, category, list);
        NeoForge.EVENT_BUS.post(event);
        if (list.size() != original.unwrap().size()) {
            cir.setReturnValue(WeightedList.of(list));
        }
    }
}
