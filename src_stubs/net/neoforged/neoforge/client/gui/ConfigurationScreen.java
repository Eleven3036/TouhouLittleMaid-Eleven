package net.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;

/**
 * 配置界面工厂桩。真实界面尚未迁移，当前退回传入的父界面。
 */
public class ConfigurationScreen implements IConfigScreenFactory {
    private final ModContainer container;
    private final Screen parent;

    public ConfigurationScreen(ModContainer container, Screen parent) {
        this.container = container;
        this.parent = parent;
    }

    @Override
    public Screen createScreen(ModContainer container, Screen modListScreen) {
        return modListScreen != null ? modListScreen : this.parent;
    }

    public ModContainer getContainer() {
        return container;
    }
}
