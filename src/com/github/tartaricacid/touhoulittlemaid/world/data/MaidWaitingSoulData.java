package com.github.tartaricacid.touhoulittlemaid.world.data;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 记录「穿传送门时因玩家没有魂符而被留在原地等待」的女仆。
 * 只记录 uuid + 所属玩家 + 维度 + 坐标，维度内区块卸载后也能按坐标重新加载找回，
 * 因此支持跨维度自动收回。
 */
public class MaidWaitingSoulData extends SavedData {
    private static final Identifier IDENTIFIER = IdentifierUtil.modLoc("waiting_soul_maids");

    public record WaitEntry(UUID maidId, UUID ownerId, String dimension, BlockPos pos) {
        public static final Codec<WaitEntry> CODEC = RecordCodecBuilder.create(ins -> ins.group(
                UUIDUtil.CODEC.fieldOf("MaidId").forGetter(WaitEntry::maidId),
                UUIDUtil.CODEC.fieldOf("OwnerId").forGetter(WaitEntry::ownerId),
                Codec.STRING.fieldOf("Dimension").forGetter(WaitEntry::dimension),
                BlockPos.CODEC.fieldOf("Pos").forGetter(WaitEntry::pos)
        ).apply(ins, WaitEntry::new));
    }

    public static final Codec<MaidWaitingSoulData> CODEC = RecordCodecBuilder.create(ins -> ins.group(
            WaitEntry.CODEC.listOf().fieldOf("WaitingMaids")
                    .forGetter(o -> new ArrayList<>(o.waiting.values()))
    ).apply(ins, MaidWaitingSoulData::new));

    private final Map<UUID, WaitEntry> waiting = new HashMap<>();

    private MaidWaitingSoulData() {
    }

    private MaidWaitingSoulData(List<WaitEntry> entries) {
        for (WaitEntry entry : entries) {
            this.waiting.put(entry.maidId(), entry);
        }
    }

    public static SavedDataType<@NotNull MaidWaitingSoulData> factory() {
        return new SavedDataType<@NotNull MaidWaitingSoulData>(IDENTIFIER, MaidWaitingSoulData::new, CODEC,
                DataFixTypes.ENTITY_CHUNK);
    }

    @Nullable
    public static MaidWaitingSoulData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            ServerLevel overWorld = serverLevel.getServer().getLevel(Level.OVERWORLD);
            if (overWorld == null) {
                return null;
            }
            SavedDataStorage storage = overWorld.getDataStorage();
            return storage.computeIfAbsent(MaidWaitingSoulData.factory());
        }
        return null;
    }

    public void add(EntityMaid maid) {
        EntityReference<LivingEntity> owner = maid.getOwnerReference();
        if (owner == null) {
            return;
        }
        UUID maidId = maid.getUUID();
        this.waiting.put(maidId, new WaitEntry(maidId, owner.getUUID(),
                maid.level().dimension().identifier().toString(), maid.blockPosition()));
        this.setDirty();
    }

    public void remove(UUID maidId) {
        if (this.waiting.remove(maidId) != null) {
            this.setDirty();
        }
    }

    public Map<UUID, WaitEntry> entries() {
        return this.waiting;
    }
}
