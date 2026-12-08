package com.github.tartaricacid.touhoulittlemaid.entity.data;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.attachment.AttachmentType;

public record ProfileData(
        String modelId,
        String soundPackId
) {
    private static final String KEY = IdentifierUtil.modLoc("profile").toString();
    /**
     * 女仆实体存档里真正保存模型 id 的键（见 EntityMaid#addAdditionalSaveData）
     */
    private static final String MAID_MODEL_ID_TAG = "tlm_model_id";
    private static final String DEFAULT_MODEL_ID = "touhou_little_maid_eleven:hakurei_reimu";
    private static final String DEFAULT_SOUND_PACK_ID = "touhou_little_maid_eleven";
    private static final String PECO_SOUND_PACK_ID = "littlemaid_peco";
    private static final double PECO_CHANCE = 0.75;

    private static final MapCodec<ProfileData> CODEC = RecordCodecBuilder.mapCodec(ins -> ins.group(
            Codec.STRING.fieldOf("model_id").forGetter(ProfileData::modelId),
            Codec.STRING.optionalFieldOf("sound_pack_id", getInitSoundPackId()).forGetter(ProfileData::soundPackId)
    ).apply(ins, ProfileData::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, ProfileData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ProfileData::modelId,
            ByteBufCodecs.STRING_UTF8, ProfileData::soundPackId,
            ProfileData::new
    );

    public static final AttachmentType<ProfileData> TYPE = AttachmentType
            .builder(() -> new ProfileData(DEFAULT_MODEL_ID, getInitSoundPackId()))
            .serialize(CODEC)
            .sync(STREAM_CODEC)
            .build();

    /**
     * 直接给 NBT 数据设置 model id
     */
    public static void directSetModelId(CompoundTag data, String modelId) {
        // 写进女仆实体存档真正使用的键，保证存档/往返后能读到
        data.putString(MAID_MODEL_ID_TAG, modelId);

        CompoundTag profile = new CompoundTag();
        profile.putString("model_id", modelId);

        CompoundTag attachment = new CompoundTag();
        attachment.put(KEY, profile);

        CompoundTag root = new CompoundTag();
        root.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, attachment);

        data.merge(root);
    }

    /**
     * 直接从 NBT 里读取女仆真实的 model id；读不到则返回 null（不再回退到默认模型，避免错误显示博丽灵梦）
     */
    public static String directGetModelId(CompoundTag data) {
        // 优先读取女仆实体存档里实际保存的模型 id
        var savedModelId = data.getString(MAID_MODEL_ID_TAG);
        if (savedModelId.isPresent() && !savedModelId.get().isBlank()) {
            return savedModelId.get();
        }
        // 兼容旧格式：附件结构中的 profile.model_id
        var attachment = data.getCompound(AttachmentHolder.ATTACHMENTS_NBT_KEY);
        return attachment
                .flatMap(compoundTag -> compoundTag.getCompound(KEY))
                .flatMap(tag -> tag.getString("model_id"))
                .filter(modelId -> !modelId.isBlank())
                .orElse(null);
    }

    private static String getInitSoundPackId() {
        if (Math.random() < PECO_CHANCE) {
            return PECO_SOUND_PACK_ID;
        }
        return DEFAULT_SOUND_PACK_ID;
    }

    public ProfileData withModelId(String modelId) {
        return new ProfileData(modelId, this.soundPackId);
    }

    public ProfileData withSoundPackId(String soundPackId) {
        return new ProfileData(this.modelId, soundPackId);
    }
}
