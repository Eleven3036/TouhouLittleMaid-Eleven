package com.github.tartaricacid.touhoulittlemaid.network.client;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncMaidStatsPackage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentCompat;

import static com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment.STATS;

public final class SyncMaidStatsPackageProxy {
    public static void handle(SyncMaidStatsPackage message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(message.entityId());
        if (entity instanceof EntityMaid maid) {
            AttachmentCompat.setData(maid, STATS, message.stats());
        }
    }
}
