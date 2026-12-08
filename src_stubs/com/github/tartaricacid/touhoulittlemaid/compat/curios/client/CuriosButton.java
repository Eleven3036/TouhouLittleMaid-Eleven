package com.github.tartaricacid.touhoulittlemaid.compat.curios.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class CuriosButton extends Button {
    public CuriosButton(int x, int y, boolean isUp, OnPress onPress) {
        super(x, y, 54, 63, Component.empty(), onPress, DEFAULT_NARRATION);
    }

    @Override
    public void extractContents(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    }
}
