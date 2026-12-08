package com.github.tartaricacid.touhoulittlemaid.event;


import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.util.MaidItemStorageHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.apache.commons.lang3.function.Consumers;

@EventBusSubscriber
public final class EnterServerEvent {
    /**
     * 玩家首次进入世界赠送魂符的标记，会随玩家存档持久化
     */
    private static final String FIRST_JOIN_TAG = "tlm_first_join_maid_soul_v2";

    @SubscribeEvent
    public static void onAttachCapabilityEvent(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            InitTrigger.GIVE_SMART_SLAB_CONFIG.get().trigger(serverPlayer);
            InitTrigger.GIVE_PATCHOULI_BOOK_CONFIG.get().trigger(serverPlayer);
        }
    }

    /**
     * 玩家首次进入世界时，给予一个「装有女仆」的魂符。
     * <p>
     * 女仆数据会写入物品的 MAID_INFO 组件，这样悬浮提示才能渲染出女仆模型。
     * 用实体标签记录，随玩家存档保存，因此每个存档每个玩家只会获得一次。
     */
    public static void onPlayerJoin(ServerPlayer player) {
        if (player.entityTags().contains(FIRST_JOIN_TAG)) {
            return;
        }
        player.addTag(FIRST_JOIN_TAG);

        // 构建一只属于该玩家的女仆，并封装进魂符
        // 不再预设博丽灵梦模型：走和自然生成一致的随机模型逻辑
        ServerLevel level = player.level();
        EntityMaid maid = new EntityMaid(level);
        maid.finalizeSpawn(level, level.getCurrentDifficultyAt(player.blockPosition()), EntitySpawnReason.SPAWN_ITEM_USE, null);
        maid.tame(player);

        ItemStack stack = InitItems.SMART_SLAB_HAS_MAID.get().getDefaultInstance();
        MaidItemStorageHelper.saveMaid(stack, maid, Consumers.nop());
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }
}
