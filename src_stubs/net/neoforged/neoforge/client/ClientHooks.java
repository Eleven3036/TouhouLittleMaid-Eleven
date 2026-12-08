package net.neoforged.neoforge.client;

import net.minecraft.world.entity.Entity;

public final class ClientHooks {
    private ClientHooks() {
    }

    public static boolean isNameplateInRenderDistance(Entity entity, double distanceToCameraSq) {
        return true;
    }
}
