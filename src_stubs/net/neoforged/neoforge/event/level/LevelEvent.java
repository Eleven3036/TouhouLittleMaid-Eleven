package net.neoforged.neoforge.event.level;

import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.Event;

import java.util.List;

public abstract class LevelEvent extends Event {
    private final Level level;

    public LevelEvent(Level level) {
        this.level = level;
    }

    public Level getLevel() {
        return level;
    }

    public static class PotentialSpawns extends LevelEvent {
        private final MobCategory mobCategory;
        private final List<Weighted<MobSpawnSettings.SpawnerData>> spawnerDataList;

        public PotentialSpawns(Level level, MobCategory mobCategory,
                               List<Weighted<MobSpawnSettings.SpawnerData>> spawnerDataList) {
            super(level);
            this.mobCategory = mobCategory;
            this.spawnerDataList = spawnerDataList;
        }

        public MobCategory getMobCategory() {
            return mobCategory;
        }

        public List<Weighted<MobSpawnSettings.SpawnerData>> getSpawnerDataList() {
            return spawnerDataList;
        }

        public void addSpawnerData(Weighted<MobSpawnSettings.SpawnerData> data) {
            spawnerDataList.add(data);
        }
    }
}
