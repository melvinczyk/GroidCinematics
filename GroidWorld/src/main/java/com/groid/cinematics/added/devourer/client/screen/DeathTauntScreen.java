package com.groid.cinematics.added.devourer.client.screen;

import com.groid.cinematics.added.devourer.client.overlay.BossQuoteOverlay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;

public class DeathTauntScreen
extends Screen {
    public DeathTauntScreen() {
        super(CommonComponents.EMPTY);
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        BossQuoteOverlay.renderDeathTauntOverScreen(graphics, this.width, this.height);
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean isPauseScreen() {
        return false;
    }
}

