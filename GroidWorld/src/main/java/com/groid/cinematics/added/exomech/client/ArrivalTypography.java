/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.Font$DisplayMode
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.ShowcaseRules;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

final class ArrivalTypography {
    private static String[] first = new String[0];
    private static String[] second = new String[0];
    private static String lastFirst = "";
    private static String lastSecond = "";

    ArrivalTypography() {
    }

    static void render(GuiGraphics g, Font font, float age) {
      if (true) return;   // GROID: no text on screen
        float alpha;
        String a = Component.translatable((String)"hud.starmech.prelude.line1").getString();
        String b = Component.translatable((String)"hud.starmech.prelude.line2").getString();
        if (!a.equals(lastFirst)) {
            lastFirst = a;
            first = ArrivalTypography.glyphs(a);
        }
        if (!b.equals(lastSecond)) {
            lastSecond = b;
            second = ArrivalTypography.glyphs(b);
        }
        if ((alpha = ShowcaseRules.preludeAlpha(age)) < 0.01f) {
            return;
        }
        float wanted = Mth.clamp((float)((float)g.guiHeight() / 160.0f), (float)1.8f, (float)2.7f);
        float scale = Math.min(wanted, ((float)g.guiWidth() - 32.0f) / Math.max(ArrivalTypography.length(font, first), ArrivalTypography.length(font, second)));
        float centerY = (float)g.guiHeight() / 2.0f;
        float lineGap = 18.0f * scale;
        float dissolve = Mth.clamp((float)((age - 100.0f) / 40.0f), (float)0.0f, (float)1.0f);
        float revealed = ShowcaseRules.preludeReveal(age, first.length + second.length);
        ArrivalTypography.line(g, font, first, (float)g.guiWidth() / 2.0f, centerY - lineGap / 2.0f - 4.0f * scale, scale, alpha, dissolve, Mth.clamp((float)(revealed / (float)(first.length + 2)), (float)0.0f, (float)1.0f));
        ArrivalTypography.line(g, font, second, (float)g.guiWidth() / 2.0f, centerY + lineGap / 2.0f - 4.0f * scale, scale, alpha, dissolve, Mth.clamp((float)((revealed - (float)first.length) / (float)(second.length + 2)), (float)0.0f, (float)1.0f));
        g.flush();
    }

    static String[] glyphs(String text) {
        return (String[])text.codePoints().mapToObj(c -> new String(Character.toChars(c))).toArray(String[]::new);
    }

    static float length(Font font, String[] glyphs) {
        float total = 0.0f;
        for (String glyph : glyphs) {
            total += (float)font.width(glyph) + 0.5f;
        }
        return Math.max(1.0f, total - 0.5f);
    }

    static void line(GuiGraphics g, Font font, String[] glyphs, float center, float y, float scale, float alpha, float dissolve, float reveal) {
        g.pose().pushPose();
        g.pose().translate((float)Math.round(center), (float)Math.round(y), 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        float x = -ArrivalTypography.length(font, glyphs) / 2.0f;
        for (int i = 0; i < glyphs.length; ++i) {
            float progress = (float)i / (float)Math.max(1, glyphs.length - 1);
            float opacity = alpha * Mth.clamp((float)(reveal * (float)(glyphs.length + 2) - (float)i), (float)0.0f, (float)1.0f) * (1.0f - Mth.clamp((float)(dissolve * 1.7f - (1.0f - Math.abs(progress * 2.0f - 1.0f)) * 0.7f), (float)0.0f, (float)1.0f));
            if (opacity > 0.02f) {
                int a = (int)(opacity * 255.0f) << 24;
                float dx = Math.round(x + (progress - 0.5f) * dissolve * dissolve * 10.0f);
                float dy = -Math.round(dissolve * dissolve * 3.0f);
                ArrivalTypography.draw(g, font, glyphs[i], dx - 0.6f, dy, a | 0x17758B);
                ArrivalTypography.draw(g, font, glyphs[i], dx + 0.6f, dy, a | 0x17758B);
                ArrivalTypography.draw(g, font, glyphs[i], dx, dy - 0.6f, a | 0x17758B);
                ArrivalTypography.draw(g, font, glyphs[i], dx, dy + 0.6f, a | 0x17758B);
                ArrivalTypography.draw(g, font, glyphs[i], dx, dy, a | 0x75E9FA);
            }
            x += (float)font.width(glyphs[i]) + 0.5f;
        }
        g.pose().popPose();
    }

    private static void draw(GuiGraphics g, Font font, String text, float x, float y, int color) {
        font.drawInBatch(text, x, y, color, false, g.pose().last().pose(), (MultiBufferSource)g.bufferSource(), Font.DisplayMode.NORMAL, 0, 0xF000F0);
    }
}

