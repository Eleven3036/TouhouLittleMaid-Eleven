package net.neoforged.fml;

import java.util.function.Supplier;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforgespi.language.IModInfo;

public class ModContainer {
    private final IModInfo modInfo;

    public ModContainer(IModInfo modInfo) {
        this.modInfo = modInfo;
    }

    public IModInfo getModInfo() {
        return modInfo;
    }

    public void registerConfig(ModConfig.Type type, Object spec) {
        if (spec instanceof net.neoforged.fml.config.IConfigSpec configSpec) {
            net.neoforged.fml.config.ConfigTracker.INSTANCE.registerConfig(type, configSpec, getModInfo().getModId());
        }
    }

    public <T> void registerExtensionPoint(Class<? extends T> point, Supplier<? extends T> extension) {
    }

    public <T> void registerExtensionPoint(Class<? extends T> point, java.util.function.BiFunction<ModContainer, net.minecraft.client.gui.screens.Screen, ? extends T> extension) {
    }
}
