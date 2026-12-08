package com.github.tartaricacid.touhoulittlemaid.entity.passive;

/**
 * 女仆档案管理器，主要管理女仆的模型和音效包等信息
 */
@MaidManagerDef(alias = "profileManager", exposeView = true)
public class MaidProfileManager {
    private final EntityMaid maid;

    public MaidProfileManager(EntityMaid entityMaid) {
        maid = entityMaid;
    }

    public String getModelId() {
        return maid.getSyncedModelId();
    }

    public void setModelId(String modelId) {
        maid.setSyncedModelId(modelId);
    }

    public String getSoundPackId() {
        return maid.getSyncedSoundPackId();
    }

    public void setSoundPackId(String soundPackId) {
        maid.setSyncedSoundPackId(soundPackId);
    }

    public interface View {
        MaidProfileManager getProfileManager();

        default String getModelId() {
            return getProfileManager().getModelId();
        }

        default void setModelId(String modelId) {
            getProfileManager().setModelId(modelId);
        }

        default String getSoundPackId() {
            return getProfileManager().getSoundPackId();
        }

        default void setSoundPackId(String soundPackId) {
            getProfileManager().setSoundPackId(soundPackId);
        }
    }
}
