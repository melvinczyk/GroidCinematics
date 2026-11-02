package com.groid.cinematics.added.archaion.client.misc;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.client.misc.ClientBossBarData;
import java.awt.Color;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;

public class BossbarRenderers {
    protected static final ResourceLocation BARS_LOCATION = Archaion.prefix("textures/gui/hud_misc.png");

    public static void renderLastOfDeepslate(CustomizeGuiOverlayEvent.BossEventProgress event) {
        GuiGraphics guiGraphics = event.getGuiGraphics();
        Minecraft mc = Minecraft.getInstance();
        int x = event.getX();
        int y = event.getY();
        float progress = event.getBossEvent().getProgress();
        Map<String, Integer> values = ClientBossBarData.getValues(event.getBossEvent().getId());
        int phaseTriggered = values.getOrDefault("archaicPhase", 0);
        guiGraphics.blit(BARS_LOCATION, x, y, 0.0f, 0.0f, 192, 32, 256, 256);
        float ageInTicks = (float)mc.player.tickCount + event.getPartialTick();
        int segmentWidth = 4;
        int waveMult = phaseTriggered == 1 ? 1 : 3;
        for (int segmentX = 0; segmentX < 192; segmentX += segmentWidth) {
            int width = Math.min(segmentWidth, 192 - segmentX);
            int offsetY = phaseTriggered >= 1 ? (int)(Mth.sin((float)(ageInTicks * (0.075f * (float)waveMult) + (float)segmentX * 0.05f)) * 4.0f) : 0;
            guiGraphics.blit(BARS_LOCATION, x + segmentX, y + offsetY, (float)segmentX, 64.0f, width, 32, 256, 256);
        }
        int fullWidth = (int)(192.0f * progress);
        for (int segmentX = 0; segmentX < fullWidth; segmentX += segmentWidth) {
            int width = Math.min(segmentWidth, fullWidth - segmentX);
            int offsetY = phaseTriggered >= 1 ? (int)(Mth.sin((float)(ageInTicks * (0.075f * (float)waveMult) + (float)segmentX * 0.05f)) * 4.0f) : 0;
            guiGraphics.blit(BARS_LOCATION, x + segmentX, y + offsetY + 1, (float)segmentX, 32.0f, width, 32, 256, 256);
        }
        int raidAlive = values.getOrDefault("archaicRaidAlive", 0);
        int raidTotal = values.getOrDefault("archaicRaidTotal", 0);
        int raidXOffset = 42;
        if (raidTotal > 0 && raidAlive > 0) {
            guiGraphics.blit(BARS_LOCATION, x + raidXOffset, y + 30, 0.0f, 160.0f, 109, 32, 256, 256);
            float raidProgress = Mth.clamp((float)((float)raidAlive / (float)raidTotal), (float)0.0f, (float)1.0f);
            guiGraphics.blit(BARS_LOCATION, x + raidXOffset, y + 30, 0.0f, 128.0f, (int)(109.0f * raidProgress), 32, 256, 256);
        }
        if (values.getOrDefault("hasChargedArchaics", 0) == 1) {
            float yy = Mth.sin((float)(ageInTicks * 0.075f)) * 4.0f;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, yy, 0.0f);
            int shade = (int)(Mth.clamp((float)(0.5f + Mth.cos((float)(ageInTicks * 0.2f))), (float)0.0f, (float)1.0f) * 255.0f);
            int color = 0xFF000000 | shade << 16 | shade << 8 | shade;
            guiGraphics.blit(BARS_LOCATION, x, y, 0.0f, 96.0f, 192, 32, 256, 256);
            guiGraphics.pose().popPose();
        }
        Component name = event.getBossEvent().getName();
        int nameWidth = mc.font.width((FormattedText)name);
        int textX = x + (186 - nameWidth) / 2;
        int textY = y;
        int textColor = new Color(64, 255, 251).getRGB();
        int outlineColor = new Color(4, 30, 134).getRGB();
        for (int xo = -1; xo <= 1; ++xo) {
            for (int yo = -1; yo <= 1; ++yo) {
                if (xo == 0 && yo == 0) continue;
                guiGraphics.drawString(mc.font, name, textX + xo, textY + yo, outlineColor);
            }
        }
        guiGraphics.drawString(mc.font, name, textX, textY, textColor);
        event.setIncrement(42);
    }
}

