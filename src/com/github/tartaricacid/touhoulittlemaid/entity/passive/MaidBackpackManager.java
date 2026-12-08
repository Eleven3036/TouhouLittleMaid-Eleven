package com.github.tartaricacid.touhoulittlemaid.entity.passive;

import com.github.tartaricacid.touhoulittlemaid.api.backpack.IMaidBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BackpackManager;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.EmptyBackpack;
import net.minecraft.resources.Identifier;

@MaidManagerDef(alias = "backpackManager", exposeView = true)
public class MaidBackpackManager {
    private final EntityMaid maid;
    private IMaidBackpack backpack;
    private int backpackDelay = 0;

    MaidBackpackManager(EntityMaid maid) {
        this.maid = maid;
        this.backpack = BackpackManager.getEmptyBackpack();
    }

    public IMaidBackpack getMaidBackpackType() {
        // 使用同步实体数据，保证客户端和服务端都能拿到正确的背包类型
        String id = this.maid.getSyncedBackpackId();
        if (id == null || id.isEmpty()) {
            return BackpackManager.getEmptyBackpack();
        }
        return BackpackManager.findBackpack(Identifier.parse(id)).orElse(BackpackManager.getEmptyBackpack());
    }

    public boolean hasBackpack() {
        IMaidBackpack type = this.getMaidBackpackType();
        return !(type instanceof EmptyBackpack);
    }

    public void setMaidBackpackType(IMaidBackpack backpack) {
        this.backpack = backpack;
        this.maid.setSyncedBackpackId(backpack.getId().toString());
    }

    public void setBackpackDelay() {
        backpackDelay = 20;
    }

    public boolean backpackHasDelay() {
        return backpackDelay > 0;
    }

    void tick() {
        if (backpackDelay > 0) {
            backpackDelay--;
        }
    }

    interface View {
        MaidBackpackManager getBackpackManager();

        default IMaidBackpack getMaidBackpackType() {
            return getBackpackManager().getMaidBackpackType();
        }

        default boolean hasBackpack() {
            return getBackpackManager().hasBackpack();
        }

        default void setMaidBackpackType(IMaidBackpack backpack) {
            getBackpackManager().setMaidBackpackType(backpack);
        }

        default void setBackpackDelay() {
            getBackpackManager().setBackpackDelay();
        }

        default boolean backpackHasDelay() {
            return getBackpackManager().backpackHasDelay();
        }
    }
}
