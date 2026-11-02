package com.groid.cinematics.added.devourer.client.overlay;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class BossQuoteOverlay
implements IGuiOverlay {
    public static final BossQuoteOverlay INSTANCE = new BossQuoteOverlay();
    private static final float CHAR_STAGGER = 0.04f;
    private static final float CHAR_FADE_IN = 0.22f;
    private static final float LINE_2_START = 1.2f;
    private static final float SLAM_DURATION = 0.16f;
    private static final float HOLD_UNTIL = 7.0f;
    private static final float FADE_OUT = 1.0f;
    private static final float CHAR_PUNCH = 0.7f;
    private static final float CHAR_PUNCH_DECAY = 14.0f;
    private static final float SLAM_START_SCALE = 3.0f;
    private static final float SLAM_FLASH_DECAY = 5.0f;
    private static final float SHAKE_PIXELS = 3.5f;
    private static final float SHAKE_DECAY = 9.0f;
    private static final float SHAKE_FREQUENCY = 55.0f;
    private static final float BAND_PULSE_PERIOD = 2.4f;
    private static final float BAND_PULSE_DEPTH = 0.35f;
    private static final float SHINE_PERIOD = 2.4f;
    private static final float SHINE_HALF_WIDTH = 0.14f;
    private static final float SHINE_STRENGTH = 0.85f;
    private static final int TINT_CYAN_R = 102;
    private static final int TINT_CYAN_G = 255;
    private static final int TINT_CYAN_B = 232;
    private static final int TINT_MAGENTA_R = 217;
    private static final int TINT_MAGENTA_G = 91;
    private static final int TINT_MAGENTA_B = 255;
    private static final int OUTLINE_RGB = 1312810;
    private static final float TAUNT_HOLD_BASE = 2.6f;
    private static final float TAUNT_HOLD_PER_CHAR = 0.075f;
    private static final float TAUNT_HOLD_IMPACT_BONUS = 1.8f;
    private static final float TAUNT_HOLD_MAX = 9.0f;
    private static final float TAUNT_FADE_OUT = 0.6f;
    private static final float TAUNT_SLAM_TIME = 0.08f;
    private static final int TAUNT_IMPACT_R = 255;
    private static final int TAUNT_IMPACT_G = 74;
    private static final int TAUNT_IMPACT_B = 90;
    private static volatile long startMillis = 0L;
    private static volatile long tauntStartMillis = 0L;
    private static String tauntText = "";
    private static boolean tauntImpact = false;
    private static boolean tauntTremble = false;
    private static volatile long titleStartMillis = 0L;
    private static final float TITLE_TOP_REVEAL = 1.1f;
    private static final float TITLE_BOTTOM_SLAM = 1.35f;
    private static final float TITLE_HOLD = 4.6f;
    private static final float TITLE_FADE = 1.2f;
    private static final float TITLE_TOP_SPACING = 6.0f;
    private static final float TITLE_BOTTOM_SPACING = 5.0f;
    private static volatile long deathTauntStartMillis = 0L;
    private static String deathTauntText = "";
    private static final float DEATH_HOLD = 2.0f;
    private static final float DEATH_FADE_OUT = 0.5f;
    private static final float DEATH_SLAM = 0.18f;
    private static final float DEATH_BASE_SCALE = 1.8f;
    public static final long DEATH_TAUNT_TOTAL_MS = 2500L;

    private static String line1() {
        return Component.translatable((String)"dog.quote.line1").getString();
    }

    private static String line2Lead() {
        return Component.translatable((String)"dog.quote.line2.lead").getString();
    }

    private static String line2Word() {
        return Component.translatable((String)"dog.quote.line2.impact").getString();
    }

    private static float slamTime() {
        return 1.2f + (float)BossQuoteOverlay.line2Lead().length() * 0.04f + 0.35f;
    }

    private static String titleTop() {
        return Component.translatable((String)"dog.title.epithet").getString();
    }

    private static String titleBottom() {
        return Component.translatable((String)"dog.title.name").getString();
    }

    private BossQuoteOverlay() {
    }

    public static void trigger() {
        startMillis = Util.getMillis();
    }

    public static void triggerTaunt(String text, boolean impact) {
        BossQuoteOverlay.triggerTaunt(text, impact, false);
    }

    public static void triggerTaunt(String text, boolean impact, boolean tremble) {
        tauntText = text;
        tauntImpact = impact;
        tauntTremble = tremble;
        tauntStartMillis = Util.getMillis();
    }

    public static void triggerDeathTaunt(String text) {
        deathTauntText = text;
        deathTauntStartMillis = Util.getMillis();
    }

    public static void triggerTitleCard() {
        titleStartMillis = Util.getMillis();
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        this.renderTitleCard(gui, graphics, screenWidth, screenHeight);
        this.renderTaunt(gui, graphics, screenWidth, screenHeight);
        this.renderDeathTaunt(gui, graphics, screenWidth, screenHeight);
        long start = startMillis;
        if (start == 0L) {
            return;
        }
        float t = (float)(Util.getMillis() - start) / 1000.0f;
        if (t > 8.0f) {
            startMillis = 0L;
            return;
        }
        float fadeOut = t > 7.0f ? 1.0f - (t - 7.0f) / 1.0f : 1.0f;
        Font font = gui.getFont();
        int line2Y = screenHeight - 96;
        int line1Y = line2Y - 14;
        String line1 = BossQuoteOverlay.line1();
        String lead = BossQuoteOverlay.line2Lead();
        String word = BossQuoteOverlay.line2Word();
        float slamTime = BossQuoteOverlay.slamTime();
        float sinceLand = t - (slamTime + 0.16f);
        float shakeY = 0.0f;
        if (sinceLand > 0.0f) {
            shakeY = 3.5f * (float)(Math.exp(-9.0f * sinceLand) * Math.sin(55.0f * sinceLand));
        }
        float line1Progress = BossQuoteOverlay.lineProgress(t, 0.0f, line1.length());
        float line2Progress = BossQuoteOverlay.lineProgress(t, 1.2f, lead.length() + word.length());
        float slamFlash = BossQuoteOverlay.slamFlash(t);
        float pulse1 = 1.0f + 0.35f * (float)Math.sin((double)t * 2.6179937739617682);
        float pulse2 = 1.0f + 0.35f * (float)Math.sin((double)t * 2.6179937739617682 + Math.PI);
        if (line1Progress > 0.0f) {
            BossQuoteOverlay.drawGlowBand(graphics, font.width(line1), screenWidth, (float)line1Y + shakeY, 9076664, 22.0f * pulse1 * line1Progress * fadeOut);
        }
        if (line2Progress > 0.0f) {
            float bandAlpha = (30.0f * pulse2 + 90.0f * slamFlash) * line2Progress * fadeOut;
            BossQuoteOverlay.drawGlowBand(graphics, font.width(lead + word), screenWidth, (float)line2Y + shakeY, BossQuoteOverlay.blend(11816447, 0xFFFFFF, slamFlash * 0.7f), bandAlpha);
        }
        BossQuoteOverlay.drawPunchLine(graphics, font, line1, t, 0.0f, fadeOut, screenWidth, (float)line1Y + shakeY, true);
        BossQuoteOverlay.drawLine2(graphics, font, t, fadeOut, screenWidth, (float)line2Y + shakeY, lead, word, slamTime);
    }

    private void renderTaunt(ForgeGui gui, GuiGraphics graphics, int screenWidth, int screenHeight) {
        String text;
        float hold;
        long start = tauntStartMillis;
        if (start == 0L) {
            return;
        }
        float t = (float)(Util.getMillis() - start) / 1000.0f;
        if (t > (hold = Math.min(9.0f, 2.6f + (float)(text = tauntText).length() * 0.075f + (tauntImpact ? 1.8f : 0.0f))) + 0.6f) {
            tauntStartMillis = 0L;
            return;
        }
        float fadeOut = t > hold ? 1.0f - (t - hold) / 0.6f : 1.0f;
        Font font = gui.getFont();
        float baseY = screenHeight - 110;
        if (!tauntImpact) {
            float progress = BossQuoteOverlay.lineProgress(t, 0.0f, text.length());
            float pulse = 1.0f + 0.35f * (float)Math.sin((double)t * 2.6179937739617682);
            if (progress > 0.0f) {
                BossQuoteOverlay.drawGlowBand(graphics, font.width(text), screenWidth, baseY, 9076664, 24.0f * pulse * progress * fadeOut);
            }
            BossQuoteOverlay.drawPunchLine(graphics, font, text, t, 0.0f, fadeOut, screenWidth, baseY, false);
            return;
        }
        float sinceSlam = t - 0.08f;
        if (sinceSlam <= 0.0f) {
            return;
        }
        float sinceLand = sinceSlam - 0.16f;
        float shakeY = sinceLand > 0.0f ? 3.5f * (float)(Math.exp(-9.0f * sinceLand) * Math.sin(55.0f * sinceLand)) : 0.0f;
        float flash = sinceLand > 0.0f ? (float)Math.exp(-5.0f * sinceLand) : 1.0f;
        float trembleX = 0.0f;
        float trembleY = 0.0f;
        if (tauntTremble && sinceLand > 0.0f) {
            int frame = (int)(Util.getMillis() / 60L);
            trembleX = (BossQuoteOverlay.jitterHash(frame, 3) - 0.5f) * 4.0f;
            trembleY = (BossQuoteOverlay.jitterHash(frame, 7) - 0.5f) * 3.0f;
            if (BossQuoteOverlay.jitterHash(frame / 6, 11) > 0.8f) {
                trembleX *= 2.2f;
                trembleY *= 2.2f;
            }
        }
        float bandAlpha = (34.0f + 110.0f * flash) * fadeOut;
        int crimson = 16730714;
        BossQuoteOverlay.drawGlowBand(graphics, font.width(text), screenWidth, baseY + shakeY + trembleY * 0.4f, BossQuoteOverlay.blend(11740218, 0xFFFFFF, flash * 0.7f), bandAlpha);
        float p = Mth.clamp((float)(sinceSlam / 0.16f), (float)0.0f, (float)1.0f);
        float scale = 1.0f + 2.0f * (1.0f - p) * (1.0f - p);
        int rgb = BossQuoteOverlay.blend(crimson, 0xFFFFFF, flash);
        rgb = BossQuoteOverlay.applyShine(rgb, text.length() / 2, text.length(), t, 0.0f, 1.0f);
        BossQuoteOverlay.drawGlyph(graphics, font, text, (float)screenWidth / 2.0f + trembleX, baseY + 4.0f + shakeY + trembleY, scale, rgb, (int)(p * p * fadeOut * 255.0f));
    }

    private static float jitterHash(int a, int salt) {
        int h = a * 374761393 + salt * 668265263;
        h = (h ^ h >> 13) * 1274126177;
        h ^= h >> 16;
        return (float)(h & Integer.MAX_VALUE) / 2.1474836E9f;
    }

    public static void renderDeathTauntOverScreen(GuiGraphics graphics, int screenWidth, int screenHeight) {
        Gui gui;
        if (deathTauntStartMillis != 0L && (gui = Minecraft.getInstance().gui) instanceof ForgeGui) {
            ForgeGui forgeGui = (ForgeGui)gui;
            INSTANCE.renderDeathTaunt(forgeGui, graphics, screenWidth, screenHeight);
        }
    }

    private void renderDeathTaunt(ForgeGui gui, GuiGraphics graphics, int screenWidth, int screenHeight) {
        long start = deathTauntStartMillis;
        if (start == 0L) {
            return;
        }
        float t = (float)(Util.getMillis() - start) / 1000.0f;
        if (t > 2.5f) {
            deathTauntStartMillis = 0L;
            return;
        }
        float fadeOut = t > 2.0f ? 1.0f - (t - 2.0f) / 0.5f : 1.0f;
        Font font = gui.getFont();
        String text = deathTauntText;
        float cx = (float)screenWidth / 2.0f;
        float cy = (float)screenHeight * 0.42f;
        float p = Mth.clamp((float)(t / 0.18f), (float)0.0f, (float)1.0f);
        float scale = 1.8f * (1.0f + 2.0f * (1.0f - p) * (1.0f - p));
        float sinceLand = t - 0.18f;
        float shakeY = sinceLand > 0.0f ? 3.5f * (float)(Math.exp(-9.0f * sinceLand) * Math.sin(55.0f * sinceLand)) : 0.0f;
        float flash = sinceLand > 0.0f ? (float)Math.exp(-5.0f * sinceLand) : 1.0f;
        int crimson = 16730714;
        BossQuoteOverlay.drawGlowBand(graphics, (int)((float)font.width(text) * 1.8f), screenWidth, cy + shakeY, BossQuoteOverlay.blend(11740218, 0xFFFFFF, flash * 0.7f), (44.0f + 120.0f * flash) * fadeOut);
        int rgb = BossQuoteOverlay.blend(crimson, 0xFFFFFF, flash);
        BossQuoteOverlay.drawGlyph(graphics, font, text, cx, cy + 4.0f + shakeY, scale, rgb, (int)(p * p * fadeOut * 255.0f));
    }

    private static float lineProgress(float t, float lineStart, int length) {
        return Mth.clamp((float)((t - lineStart) / ((float)length * 0.04f + 0.22f)), (float)0.0f, (float)1.0f);
    }

    private static float slamFlash(float t) {
        float sinceLand = t - (BossQuoteOverlay.slamTime() + 0.16f);
        if (sinceLand < 0.0f) {
            return 0.0f;
        }
        return (float)Math.exp(-5.0f * sinceLand);
    }

    private void renderTitleCard(ForgeGui gui, GuiGraphics graphics, int screenWidth, int screenHeight) {
        long start = titleStartMillis;
        if (start == 0L) {
            return;
        }
        float t = (float)(Util.getMillis() - start) / 1000.0f;
        if (t > 5.8f) {
            titleStartMillis = 0L;
            return;
        }
        float fadeOut = t > 4.6f ? 1.0f - (t - 4.6f) / 1.2f : 1.0f;
        Font font = gui.getFont();
        int cx = screenWidth / 2;
        float topY = (float)screenHeight * 0.34f;
        float bottomY = (float)screenHeight * 0.56f;
        String top = BossQuoteOverlay.titleTop();
        String bottom = BossQuoteOverlay.titleBottom();
        float topReveal = Mth.clamp((float)(t / 1.1f), (float)0.0f, (float)1.0f);
        float topPulse = 1.0f + 0.3f * (float)Math.sin((double)t * 2.6179938779914944);
        BossQuoteOverlay.drawGlowBand(graphics, (int)(BossQuoteOverlay.spacedWidth(font, top, 1.0f, 6.0f) * 0.4f), screenWidth, topY, 4878264, 18.0f * topPulse * topReveal * fadeOut);
        this.drawSpacedTitle(graphics, font, top, cx, topY, 1.0f, 6.0f, fadeOut, topReveal, t, 0.0f);
        if (t >= 1.35f) {
            float slamP = Mth.clamp((float)((t - 1.35f) / 0.18f), (float)0.0f, (float)1.0f);
            float scale = 2.0f + 3.0f * (1.0f - slamP) * (1.0f - slamP);
            float sinceLand = t - 1.53f;
            float flash = sinceLand < 0.0f ? 1.0f : (float)Math.exp(-6.0f * sinceLand);
            float shake = sinceLand > 0.0f ? 4.0f * (float)(Math.exp(-9.0f * sinceLand) * Math.sin(48.0f * sinceLand)) : 0.0f;
            float bandAlpha = (26.0f + 120.0f * flash) * fadeOut;
            BossQuoteOverlay.drawGlowBand(graphics, (int)(BossQuoteOverlay.spacedWidth(font, bottom, 2.0f, 5.0f) * 0.4f), screenWidth, bottomY + shake, BossQuoteOverlay.blend(8007632, 0xFFFFFF, flash * 0.7f), bandAlpha);
            this.drawSpacedTitle(graphics, font, bottom, cx, bottomY + shake, scale, 5.0f, fadeOut, 1.0f, t, flash * 0.55f);
        }
    }

    private static float spacedWidth(Font font, String text, float scale, float spacing) {
        float sum = 0.0f;
        for (int i = 0; i < text.length(); ++i) {
            sum += (float)font.width(String.valueOf(text.charAt(i))) * scale + spacing;
        }
        return sum - spacing;
    }

    private void drawSpacedTitle(GuiGraphics graphics, Font font, String text, int cx, float cy, float scale, float spacing, float alphaMul, float reveal, float t, float flash) {
        float total = BossQuoteOverlay.spacedWidth(font, text, scale, spacing);
        float x = (float)cx - total / 2.0f;
        for (int i = 0; i < text.length(); ++i) {
            String ch = String.valueOf(text.charAt(i));
            float charWidth = (float)font.width(ch) * scale;
            float charShown = reveal * (float)text.length() - (float)i;
            int alpha = (int)(255.0f * alphaMul * Mth.clamp((float)charShown, (float)0.0f, (float)1.0f));
            if (alpha >= 10) {
                int rgb = BossQuoteOverlay.blend(BossQuoteOverlay.tintColor(i, text.length(), t), 0xFFFFFF, flash);
                float wave = (float)Math.sin((double)t * 2.0 + (double)i * 0.5) * 1.5f * scale;
                BossQuoteOverlay.drawGlyph(graphics, font, ch, x + charWidth / 2.0f, cy + wave, scale, rgb, alpha);
            }
            x += charWidth + spacing;
        }
    }

    private static void drawGlowBand(GuiGraphics graphics, int textWidth, int screenWidth, float centerBaseY, int rgb, float alpha) {
        int stepAlpha;
        int a = (int)alpha;
        if (a < 4) {
            return;
        }
        int cx = screenWidth / 2;
        int halfWidth = textWidth / 2 + 14;
        int edge = 22;
        int top = (int)centerBaseY - 9;
        int mid = (int)centerBaseY + 4;
        int bottom = (int)centerBaseY + 17;
        int core = a << 24 | rgb;
        int clear = rgb;
        int x1 = cx - halfWidth;
        int x2 = cx + halfWidth;
        graphics.fillGradient(x1, top, x2, mid, clear, core);
        graphics.fillGradient(x1, mid, x2, bottom, core, clear);
        for (int i = 1; i <= 3 && (stepAlpha = (int)((float)a * (1.0f - (float)i / 3.5f))) >= 4; ++i) {
            int stepColor = stepAlpha << 24 | rgb;
            int inset = edge * i / 3;
            int shrink = 3 * i;
            graphics.fillGradient(x1 - inset, top + shrink, x1 - inset + edge / 3, mid, clear, stepColor);
            graphics.fillGradient(x1 - inset, mid, x1 - inset + edge / 3, bottom - shrink, stepColor, clear);
            graphics.fillGradient(x2 + inset - edge / 3, top + shrink, x2 + inset, mid, clear, stepColor);
            graphics.fillGradient(x2 + inset - edge / 3, mid, x2 + inset, bottom - shrink, stepColor, clear);
        }
    }

    private static void drawPunchLine(GuiGraphics graphics, Font font, String text, float t, float lineStart, float fadeOut, int screenWidth, float baseY, boolean muted) {
        if (t < lineStart) {
            return;
        }
        float x = (float)(screenWidth - font.width(text)) / 2.0f;
        for (int i = 0; i < text.length(); ++i) {
            String ch = String.valueOf(text.charAt(i));
            float charWidth = font.width(ch);
            float sinceReveal = t - (lineStart + (float)i * 0.04f);
            if (sinceReveal > 0.0f) {
                float alpha = Mth.clamp((float)(sinceReveal / 0.22f), (float)0.0f, (float)1.0f) * fadeOut;
                float scale = 1.0f + 0.7f * (float)Math.exp(-14.0f * sinceReveal);
                int rgb = muted ? 12107460 : BossQuoteOverlay.tintColor(i, text.length(), t);
                rgb = BossQuoteOverlay.applyShine(rgb, i, text.length(), t, lineStart, muted ? 0.4f : 1.0f);
                BossQuoteOverlay.drawGlyph(graphics, font, ch, x + charWidth / 2.0f, baseY + 4.0f, scale, rgb, (int)(alpha * 255.0f));
            }
            x += charWidth;
        }
    }

    private static void drawLine2(GuiGraphics graphics, Font font, float t, float fadeOut, int screenWidth, float baseY, String lead, String word, float slamTime) {
        float lineX;
        if (t < 1.2f) {
            return;
        }
        String full = lead + word;
        float x = lineX = (float)(screenWidth - font.width(full)) / 2.0f;
        for (int i = 0; i < lead.length(); ++i) {
            String ch = String.valueOf(lead.charAt(i));
            float charWidth = font.width(ch);
            float sinceReveal = t - (1.2f + (float)i * 0.04f);
            if (sinceReveal > 0.0f) {
                float alpha = Mth.clamp((float)(sinceReveal / 0.22f), (float)0.0f, (float)1.0f) * fadeOut;
                float scale = 1.0f + 0.7f * (float)Math.exp(-14.0f * sinceReveal);
                int rgb = BossQuoteOverlay.tintColor(i, full.length(), t);
                rgb = BossQuoteOverlay.applyShine(rgb, i, full.length(), t, 1.2f, 1.0f);
                BossQuoteOverlay.drawGlyph(graphics, font, ch, x + charWidth / 2.0f, baseY + 4.0f, scale, rgb, (int)(alpha * 255.0f));
            }
            x += charWidth;
        }
        float sinceSlam = t - slamTime;
        if (sinceSlam <= 0.0f) {
            return;
        }
        float p = Mth.clamp((float)(sinceSlam / 0.16f), (float)0.0f, (float)1.0f);
        float scale = 1.0f + 2.0f * (1.0f - p) * (1.0f - p);
        float alpha = p * p * fadeOut;
        float flash = p < 1.0f ? 1.0f : (float)Math.exp(-5.0f * (sinceSlam - 0.16f));
        int rgb = BossQuoteOverlay.blend(14244863, 0xFFFFFF, flash);
        rgb = BossQuoteOverlay.applyShine(rgb, lead.length() + word.length() / 2, full.length(), t, 1.2f, 1.0f);
        float wordCenterX = lineX + (float)font.width(lead) + (float)font.width(word) / 2.0f;
        BossQuoteOverlay.drawGlyph(graphics, font, word, wordCenterX, baseY + 4.0f, scale, rgb, (int)(alpha * 255.0f));
    }

    private static void drawGlyph(GuiGraphics graphics, Font font, String text, float cx, float cy, float scale, int rgb, int alpha) {
        if (alpha < 10) {
            return;
        }
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0.0f);
        pose.scale(scale, scale, 1.0f);
        float x = (float)(-font.width(text)) / 2.0f;
        float y = -4.0f;
        int outlineAlpha = (int)((float)alpha * 0.9f);
        if (outlineAlpha >= 10) {
            int outline = outlineAlpha << 24 | 0x14082A;
            graphics.drawString(font, text, x + 1.0f, y, outline, false);
            graphics.drawString(font, text, x - 1.0f, y, outline, false);
            graphics.drawString(font, text, x, y + 1.0f, outline, false);
            graphics.drawString(font, text, x, y - 1.0f, outline, false);
        }
        graphics.drawString(font, text, x, y, alpha << 24 | rgb, false);
        pose.popPose();
    }

    private static int applyShine(int rgb, int index, int length, float t, float lineStart, float strength) {
        float local = t - lineStart;
        if (local <= 0.0f) {
            return rgb;
        }
        float sweep = local % 2.4f / 2.4f * 1.56f - 0.28f;
        float d = Math.abs((float)index / (float)Math.max(1, length - 1) - sweep);
        if (d >= 0.14f) {
            return rgb;
        }
        float shine = 1.0f - d / 0.14f;
        return BossQuoteOverlay.blend(rgb, 0xFFFFFF, shine * shine * 0.85f * strength);
    }

    private static int blend(int from, int to, float factor) {
        float f = Mth.clamp((float)factor, (float)0.0f, (float)1.0f);
        int r = (int)Mth.lerp((float)f, (float)(from >> 16 & 0xFF), (float)(to >> 16 & 0xFF));
        int g = (int)Mth.lerp((float)f, (float)(from >> 8 & 0xFF), (float)(to >> 8 & 0xFF));
        int b = (int)Mth.lerp((float)f, (float)(from & 0xFF), (float)(to & 0xFF));
        return r << 16 | g << 8 | b;
    }

    private static int tintColor(int index, int length, float t) {
        float phase = (float)index / (float)Math.max(1, length - 1) + t * 0.15f;
        float f = Math.abs((phase % 1.0f + 1.0f) % 1.0f * 2.0f - 1.0f);
        int r = (int)Mth.lerp((float)f, (float)102.0f, (float)217.0f);
        int g = (int)Mth.lerp((float)f, (float)255.0f, (float)91.0f);
        int b = (int)Mth.lerp((float)f, (float)232.0f, (float)255.0f);
        return r << 16 | g << 8 | b;
    }
}

