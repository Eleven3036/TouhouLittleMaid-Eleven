package com.github.tartaricacid.touhoulittlemaid.event;


import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber
public final class EnterServerEvent {
    /**
     * 玩家进入世界：仅通过 give_smart_slab_config 触发器发放一次「魂符（初始化）」，
     * 不再额外发放装有女仆的魂符，避免同一个存档里一次给予两个魂符。
     */
    @SubscribeEvent
    public static void onAttachCapabilityEvent(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            InitTrigger.GIVE_SMART_SLAB_CONFIG.get().trigger(serverPlayer);
            InitTrigger.GIVE_PATCHOULI_BOOK_CONFIG.get().trigger(serverPlayer);
        }
    }
}
