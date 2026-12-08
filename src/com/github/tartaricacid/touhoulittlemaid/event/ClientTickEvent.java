package com.github.tartaricacid.touhoulittlemaid.event;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.ysm.YsmCarryPoseHandler;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.ysm.YsmClientCompat;
import com.github.tartaricacid.touhoulittlemaid.util.PortAccess;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(value = Dist.CLIENT)
public class ClientTickEvent {
    private static int tickCount;
    private static int refreshRate = 60;

    @SubscribeEvent
    public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event) {
        tickCount++;
        refreshRate = PortAccess.refreshRate();
        if (YsmClientCompat.isLoaded()) {
            YsmCarryPoseHandler.tick();
        }
    }

    public static int getTickCount() {
        return tickCount;
    }

    public static int getRefreshRate() {
        return refreshRate;
    }
}
