package com.github.tartaricacid.touhoulittlemaid.entity.passive;

import net.neoforged.neoforge.attachment.AttachmentCompat;

import com.github.tartaricacid.touhoulittlemaid.entity.data.StatsData;
import com.github.tartaricacid.touhoulittlemaid.entity.favorability.FavorabilityManager;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncMaidStatsPackage;
import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;

import static com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment.STATS;

/**
 * 女仆状态管理类，主要维护一些非 Attribute 的属性，比如饥饿度、好感度、经验值等
 */
@MaidManagerDef(alias = "statsManager", exposeView = true)
public class MaidStatsManager {
    private static final String STRUCTURE_SPAWN_TAG = "StructureSpawn";
    private static final String STATS_DATA_TAG = "StatsData";

    /**
     * 女仆现在可以在前哨站生成，那么会打上这个标签
     */
    public boolean structureSpawn = false;

    private final EntityMaid maid;

    public MaidStatsManager(EntityMaid entityMaid) {
        this.maid = entityMaid;
    }

    private StatsData getStatsData() {
        return AttachmentCompat.getData(this.maid, STATS);
    }

    private void setStatsData(StatsData data) {
        AttachmentCompat.setData(this.maid, STATS, data);
        // 内存附件没有自动同步能力，服务端变化后需要手动推送给附近追踪该女仆的玩家
        if (this.maid.level() instanceof ServerLevel) {
            PacketDistributor.sendToPlayersTrackingEntity(this.maid,
                    new SyncMaidStatsPackage(this.maid.getId(), data));
        }
    }

    public int getHunger() {
        return this.getStatsData().hunger();
    }

    public void setHunger(int hunger) {
        this.setStatsData(this.getStatsData().withHunger(hunger));
    }

    public int getFavorability() {
        return this.getStatsData().favorability();
    }

    public void setFavorability(int favorability) {
        this.setStatsData(this.getStatsData().withFavorability(favorability));
    }

    public int getExperience() {
        return this.getStatsData().experience();
    }

    public void setExperience(int experience) {
        this.setStatsData(this.getStatsData().withExperience(experience));
    }

    public boolean isStruckByLightning() {
        return this.getStatsData().struckByLightning();
    }

    public void setStruckByLightning(boolean isStruck) {
        this.setStatsData(this.getStatsData().withStruckByLightning(isStruck));
    }

    public boolean isStructureSpawn() {
        return structureSpawn;
    }

    void read(ValueInput input) {
        input.read(STRUCTURE_SPAWN_TAG, Codec.BOOL).ifPresent(v -> this.structureSpawn = v);
        Optional<StatsData> saved = input.read(STATS_DATA_TAG, StatsData.CODEC);
        StatsData data;
        if (saved.isPresent()) {
            data = saved.get();
        } else {
            // 旧存档迁移：早期移植版未持久化 StatsData，好感度会丢失，
            // 但最大生命是原版属性、一直有持久化，这里按最大生命反推等级避免数据不一致
            data = FavorabilityManager.migrateStats(this.maid.getAttributeBaseValue(Attributes.MAX_HEALTH));
        }
        AttachmentCompat.setData(this.maid, STATS, data);
    }

    void save(ValueOutput output) {
        output.store(STRUCTURE_SPAWN_TAG, Codec.BOOL, this.structureSpawn);
        output.store(STATS_DATA_TAG, StatsData.CODEC, this.getStatsData());
    }

    public interface View {
        MaidStatsManager getStatsManager();

        default int getHunger() {
            return getStatsManager().getHunger();
        }

        default void setHunger(int hunger) {
            getStatsManager().setHunger(hunger);
        }

        default int getFavorability() {
            return getStatsManager().getFavorability();
        }

        default void setFavorability(int favorability) {
            getStatsManager().setFavorability(favorability);
        }

        default int getExperience() {
            return getStatsManager().getExperience();
        }

        default void setExperience(int experience) {
            getStatsManager().setExperience(experience);
        }

        default boolean isStruckByLightning() {
            return getStatsManager().isStruckByLightning();
        }

        default void setStruckByLightning(boolean isStruck) {
            getStatsManager().setStruckByLightning(isStruck);
        }

        default boolean isStructureSpawn() {
            return getStatsManager().isStructureSpawn();
        }
    }
}
