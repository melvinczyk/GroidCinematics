package com.groid.cinematics.added.devourer.client.overlay;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.sound.DogMusicAnalysis;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class CosmicBossBar
implements IGuiOverlay {
    public static final CosmicBossBar INSTANCE = new CosmicBossBar();
    private static final int BAR_W = 186;
    private static final int BAR_H = 12;
    private static final int PASSIVE = 4178687;
    private static final int AGGRESSIVE = 15876052;
    private static final int LASER = 8004320;
    private static final int VOID = 656400;
    private static final int MAGENTA = 15411400;
    private static final int VIOLET = 7877320;
    private static final int CYAN = 5954815;
    private static final int WHITE = 0xFFFFFF;
    private static final int VOID_BG = 656400;
    private static final int CHIP = 15980799;
    private static final float HALO_BREATH_PERIOD_SECONDS = 1.6f;
    private static final int HALO_RINGS = 3;
    private static final float HALO_RING_PERIOD_SECONDS = 1.1f;
    private static final float HALO_REACH_BASE = 5.0f;
    private static final float HALO_REACH_BEAT = 16.0f;
    private static final float HALO_ALPHA_BASE = 70.0f;
    private static final float HALO_ALPHA_BEAT = 150.0f;
    private static final float RIFT_OPEN = 0.3f;
    private static final float RIFT_HOLD_END = 0.85f;
    private static final float RIFT_FADE_END = 1.5f;
    private static final float DESC_START = 0.5f;
    private static final float DESC_END = 1.4f;
    private static final float INTRO_END = 1.55f;
    private static volatile long lastEventMs = 0L;
    private static volatile int slotY = 12;
    private static volatile float eventProgress = 1.0f;
    private static float displayed = -1.0f;
    private static float ghost = -1.0f;
    private static long lastDrawMs = 0L;
    private static long introStartMs = 0L;
    private static int prevTint = -1;
    private static int curTint = -1;
    private static float alphaMul = 1.0f;
    private static final int P2_BRIGHT = 16725432;
    private static final int P2_BODY = 9052105;
    private static final int P2_BASE = 1180170;
    private static final int P2_FRAME = 1705232;
    private static final int P2_CHIP = 16767472;
    private static final int P2_GOUGE = 16751583;
    private static final int P2_SEAM = 0xFFF5FF;
    private static final int P2_CRACK_RIM = 4855091;
    private static final int P2_LASER_BODY = 4854136;
    private static final int ENRAGE_RED = 0xFF2A2A;
    private static final int DEAD_GRAY = 3813956;
    private static final int ANALYZER_SLOT_PX = 3;
    private static final int ANALYZER_COLUMN_PX = 2;
    private static final float ANALYZER_REACH_PX = 26.0f;
    private static final float ANALYZER_SIDE_REACH = 0.55f;
    private static final int ANALYZER_MIN_PX = 1;
    private static final float ANALYZER_ROOT_ALPHA = 205.0f;
    private static final float ANALYZER_TIP_ALPHA = 40.0f;
    private static final float ANALYZER_FLOOR_ALPHA = 0.35f;
    private static final float ANALYZER_LOUDNESS_WEIGHT = 0.55f;
    private static final int ANALYZER_ROOT_COLOR = 16725432;
    private static final int ANALYZER_TIP_COLOR = 0xFFF5FF;
    private static final String[] SKULL = new String[]{".######.", "########", "##.##.##", "########", ".######.", ".#.##.#."};
    private static final int SKULL_SCALE = 1;
    private static final int SKULL_TEXT_GAP = 3;
    private static final int SKULL_WARN_AT = 1;
    private static final float T_FRACTURE_END = 0.35f;
    private static final float T_SHATTER_END = 0.75f;
    private static final float T_SLAM_END = 0.87f;
    private static final float T_DIGITS_START = 1.15f;
    private static final float T_DIGITS_END = 1.6f;
    private static final float T_IGNITE_END = 1.9f;
    private static boolean p2Seen = false;
    private static long p2StartMs = 0L;
    private static float lastActual = -1.0f;
    private static long recoilStartMs = -10000L;
    private static long bigHitMs = -10000L;
    private static long frameFlashMs = -10000L;
    private static int lastPlayerHurtTime = 0;
    private static long glintStartMs = -10000L;
    private static long nextGlintMs = 0L;
    private static long stressStartMs = -10000L;
    private static long nextStressMs = 0L;
    private static final boolean[] notchCrossed = new boolean[10];
    private static final long[] notchFlareMs = new long[10];

    private static String bossName() {
        return Component.translatable((String)"entity.groidcinematics.devourer_head").getString();
    }

    private CosmicBossBar() {
    }

    @SubscribeEvent
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        Component name = event.getBossEvent().getName();
        if (name == null || !name.getString().contains(CosmicBossBar.bossName())) {
            return;
        }
        event.setCanceled(true);
        slotY = event.getY();
        eventProgress = event.getBossEvent().getProgress();
        lastEventMs = Util.getMillis();
    }

    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int screenWidth, int screenHeight) {
        long now = Util.getMillis();
        if (now - lastEventMs > 200L) {
            return;
        }
        try {
            this.draw(g, gui.getFont(), screenWidth, now);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void draw(GuiGraphics g, Font font, int screenWidth, long now) {
        int nameCol;
        float riftAlpha;
        float grow;
        int hurt;
        int cx = screenWidth / 2;
        DevourerHeadEntity head = CosmicBossBar.findHead(Minecraft.getInstance());
        if (head != null && head.getPhase() == DevourerPhase.DYING) {
            return;
        }
        float actual = Mth.clamp((float)(head != null ? head.getHealth() / head.getMaxHealth() : eventProgress), (float)0.0f, (float)1.0f);
        int phaseTint = head != null ? CosmicBossBar.tintFor(head.getPhase()) : 15876052;
        boolean enraged = head != null && head.isEnraged();
        boolean phase2 = head != null && head.isPhaseTwo();
        boolean transitioning = head != null && head.getPhase() == DevourerPhase.TRANSITION;
        float dt = lastDrawMs == 0L ? 0.0f : Mth.clamp((float)((float)(now - lastDrawMs) / 1000.0f), (float)0.0f, (float)0.1f);
        boolean freshSpawn = lastDrawMs == 0L || now - lastDrawMs > 500L;
        lastDrawMs = now;
        if (freshSpawn) {
            introStartMs = now;
            displayed = 0.0f;
            ghost = 0.0f;
            prevTint = phaseTint;
            curTint = phaseTint;
            lastActual = actual;
            p2Seen = phase2;
            p2StartMs = phase2 ? now - 60000L : 0L;
            Arrays.fill(notchCrossed, false);
            Arrays.fill(notchFlareMs, -10000L);
            nextGlintMs = now + 3000L;
            nextStressMs = now + 10000L;
        }
        if (phase2 && !p2Seen) {
            p2Seen = true;
            p2StartMs = now;
        }
        if (curTint == -1) {
            prevTint = phaseTint;
            curTint = phaseTint;
        } else if (phaseTint != curTint) {
            prevTint = curTint;
            curTint = phaseTint;
        }
        if (lastActual >= 0.0f && actual < lastActual - 5.0E-4f) {
            float lost = lastActual - actual;
            if (lost >= 0.01f) {
                recoilStartMs = now;
            }
            if (lost >= 0.04f) {
                bigHitMs = now;
            }
        }
        lastActual = actual;
        LocalPlayer player = Minecraft.getInstance().player;
        int n = hurt = player != null ? player.hurtTime : 0;
        if (hurt > lastPlayerHurtTime && hurt >= 9) {
            frameFlashMs = now;
            nextGlintMs = now;
        }
        lastPlayerHurtTime = hurt;
        ghost = (displayed += (actual - displayed) * (1.0f - (float)Math.exp(-dt * 7.0f))) < ghost ? (ghost += (displayed - ghost) * (1.0f - (float)Math.exp(-dt * (phase2 ? 6.0f : 3.0f)))) : displayed;
        if (transitioning && !phase2) {
            this.drawFlatline(g, font, cx, now);
            return;
        }
        if (phase2) {
            this.drawPhase2(g, font, cx, now, head, enraged);
            return;
        }
        float time = (float)now / 1000.0f;
        float introT = (float)(now - introStartMs) / 1000.0f;
        if (introT < 0.3f) {
            grow = CosmicBossBar.easeOut(introT / 0.3f);
            riftAlpha = 1.0f;
        } else if (introT < 1.5f) {
            grow = 1.0f;
            riftAlpha = introT < 0.85f ? 1.0f : 1.0f - (introT - 0.85f) / 0.65f;
        } else {
            grow = 1.0f;
            riftAlpha = 0.0f;
        }
        float yShift = 0.0f;
        alphaMul = 1.0f;
        if (introT < 1.55f) {
            float desc = CosmicBossBar.easeOutBack(Mth.clamp((float)((introT - 0.5f) / 0.9f), (float)0.0f, (float)1.0f));
            yShift = Mth.lerp((float)desc, (float)-32.0f, (float)0.0f);
            alphaMul = Mth.clamp((float)((introT - 0.5f) / 0.35f), (float)0.0f, (float)1.0f);
        }
        int nameY = slotY;
        int barTop = slotY + 11;
        int left = cx - 93;
        int right = left + 186;
        int barBot = barTop + 12;
        if (riftAlpha > 0.01f) {
            CosmicBossBar.drawRift(g, cx, (barTop + barBot) / 2, grow, riftAlpha, time);
        }
        if (introT < 0.16f) {
            int fa = (int)(150.0f * (1.0f - introT / 0.16f));
            g.fill(left - 30, barTop - 8, right + 30, barBot + 8, CosmicBossBar.argbRaw(fa, 0xFFFFFF));
        }
        g.pose().pushPose();
        g.pose().translate(0.0f, yShift, 0.0f);
        CosmicBossBar.drawHalo(g, left, barTop, right, barBot, time, curTint);
        g.fill(left - 1, barTop - 1, right + 1, barBot + 1, CosmicBossBar.argb(230, enraged ? CosmicBossBar.pulseRed(time) : curTint));
        g.fill(left, barTop, right, barBot, CosmicBossBar.argb(235, 656400));
        int ghostW = (int)(186.0f * ghost);
        int fillW = (int)(186.0f * displayed);
        if (ghostW > 0) {
            g.fill(left, barTop, left + ghostW, barBot, CosmicBossBar.argb(200, 15980799));
        }
        CosmicBossBar.drawGradientFill(g, left, barTop, barBot, fillW);
        if (fillW > 0) {
            CosmicBossBar.drawShine(g, left, barTop, fillW, 12, time);
        }
        for (int k = 1; k < 10; ++k) {
            int nx = left + 186 * k / 10;
            g.fill(nx, barTop, nx + 1, barBot, CosmicBossBar.argb(70, 656400));
        }
        if (enraged) {
            int rc = CosmicBossBar.pulseRed(time);
            g.fill(left - 1, barTop - 1, right + 1, barTop, CosmicBossBar.argb(200, rc));
            g.fill(left - 1, barBot, right + 1, barBot + 1, CosmicBossBar.argb(200, rc));
        }
        if ((nameCol = CosmicBossBar.textAlpha() | CosmicBossBar.lighten(curTint, 0.6f) & 0xFFFFFF) >>> 24 > 4) {
            g.drawCenteredString(font, (Component)Component.literal((String)CosmicBossBar.bossName()), cx, nameY, nameCol);
            if (head != null && head.getDeathBudget() >= 0) {
                CosmicBossBar.drawDeathBadge(g, font, left, nameY, head.getDeathBudget(), false);
            }
        }
        String hp = head != null ? String.format("%,d / %,d", Mth.ceil((float)head.getHealth()), (int)head.getMaxHealth()) : (int)(actual * 100.0f) + "%";
        int hpCol = CosmicBossBar.textAlpha() | 0xFFFFFF;
        if (hpCol >>> 24 > 4) {
            g.drawCenteredString(font, hp, cx, barTop + 2, hpCol);
        }
        g.pose().popPose();
    }

    private void drawFlatline(GuiGraphics g, Font font, int cx, long now) {
        int barTop = slotY + 11;
        int left = cx - 93;
        int right = left + 186;
        int barBot = barTop + 12;
        alphaMul = 1.0f;
        g.fill(left - 1, barTop - 1, right + 1, barBot + 1, CosmicBossBar.argbRaw(160, CosmicBossBar.darken(3813956, 0.5f)));
        g.fill(left, barTop, right, barBot, CosmicBossBar.argbRaw(220, 656400));
        int fillW = (int)(186.0f * displayed);
        if (fillW > 0) {
            g.fill(left, barTop, left + fillW, barBot, CosmicBossBar.argbRaw(230, 3813956));
        }
        g.drawCenteredString(font, (Component)Component.literal((String)CosmicBossBar.bossName()), cx, slotY, 1715089988);
        String hp = String.format("%,d", Mth.ceil((float)(displayed * 100.0f))) + "%";
        g.drawCenteredString(font, hp, cx, barTop + 2, 0x66FFFFFF);
    }

    private void drawPhase2(GuiGraphics g, Font font, int cx, long now, DevourerHeadEntity head, boolean enraged) {
        long glintAge;
        boolean lowHp;
        float tt = (float)(now - p2StartMs) / 1000.0f;
        float time = (float)now / 1000.0f;
        int nameY = slotY;
        int barTop = slotY + 11;
        int left = cx - 93;
        int right = left + 186;
        int barBot = barTop + 12;
        alphaMul = 1.0f;
        if (tt < 0.35f) {
            int jolt = 0;
            for (int c = 0; c < 3; ++c) {
                float[] fArray = new float[]{0.0f, 0.1f, 0.22f};
                float landAt = fArray[c];
                if (!(tt >= landAt) || !(tt < landAt + 0.06f)) continue;
                jolt = 3;
            }
            g.pose().pushPose();
            g.pose().translate(0.0f, (float)jolt, 0.0f);
            g.fill(left - 1, barTop - 1, right + 1, barBot + 1, CosmicBossBar.argbRaw(160, CosmicBossBar.darken(3813956, 0.5f)));
            g.fill(left, barTop, right, barBot, CosmicBossBar.argbRaw(220, 656400));
            int fillW = (int)(186.0f * displayed);
            if (fillW > 0) {
                g.fill(left, barTop, left + fillW, barBot, CosmicBossBar.argbRaw(230, 3813956));
            }
            for (int c = 0; c < 3; ++c) {
                float[] fArray = new float[]{0.0f, 0.1f, 0.22f};
                float landAt = fArray[c];
                if (!(tt >= landAt)) continue;
                CosmicBossBar.drawFractureCrack(g, left, barTop, barBot, c, 255);
            }
            g.pose().popPose();
            return;
        }
        if (tt < 0.75f) {
            float st = (tt - 0.35f) / 0.4f;
            int alpha = (int)(230.0f * Math.max(0.0f, 1.0f - st * 2.2f));
            if (alpha > 4) {
                int shards = 8;
                for (int s = 0; s < shards; ++s) {
                    int sx0 = left + 186 * s / shards;
                    int sx1 = left + 186 * (s + 1) / shards - 1;
                    float drift = ((float)sx0 + (float)(sx1 - sx0) / 2.0f - (float)cx) * 0.35f * st;
                    float drop = (20.0f + CosmicBossBar.hash(s, 41) * 25.0f) * st * st;
                    g.fill((int)((float)sx0 + drift), (int)((float)barTop + drop), (int)((float)sx1 + drift), (int)((float)barBot + drop), CosmicBossBar.argbRaw(alpha, s % 3 == 0 ? CosmicBossBar.darken(3813956, 0.3f) : 3813956));
                }
            }
            return;
        }
        float slamY = tt < 0.87f ? Mth.lerp((float)Math.min((tt - 0.75f) / 0.12f, 1.0f), (float)-30.0f, (float)0.0f) : 0.0f;
        float squash = 1.0f;
        if (tt >= 0.85f && tt < 1.07f) {
            float sq = Mth.clamp((float)((tt - 0.85f) / 0.22f), (float)0.0f, (float)1.0f);
            squash = 1.0f - 0.08f * (1.0f - sq);
        }
        float slamFlare = tt < 1.25f ? Mth.clamp((float)(1.0f - (tt - 0.75f) / 0.5f), (float)0.0f, (float)1.0f) : 0.0f;
        float digitsProgress = Mth.clamp((float)((tt - 1.15f) / 0.45000005f), (float)0.0f, (float)1.0f);
        float ignite = Mth.clamp((float)((tt - 1.6f) / 0.29999995f), (float)0.0f, (float)1.0f);
        boolean steady = tt >= 1.9f;
        boolean laser = head.getPhase() == DevourerPhase.LASER;
        boolean calm = head.getPhase() == DevourerPhase.PASSIVE || head.getPhase() == DevourerPhase.IDLE;
        int bright = 16725432;
        int body = 9052105;
        int seamCol = 0xFFF5FF;
        int seamGlow = 16725432;
        if (calm) {
            bright = CosmicBossBar.lerpColor(bright, 5954815, 0.35f);
            body = CosmicBossBar.lerpColor(body, 5954815, 0.35f);
        } else if (laser) {
            body = 4854136;
            bright = CosmicBossBar.lerpColor(bright, 5954815, 0.5f);
            seamCol = 15268863;
            seamGlow = 5954815;
        }
        if (enraged) {
            bright = CosmicBossBar.lerpColor(bright, 0xFF2A2A, 0.6f);
            body = CosmicBossBar.lerpColor(body, 0xFF2A2A, 0.45f);
        }
        boolean bl = lowHp = displayed < 0.3f;
        if (steady && now >= nextStressMs) {
            stressStartMs = now;
            nextStressMs = now + 8000L + (long)(CosmicBossBar.hash((int)(now / 1000L), 51) * 6000.0f);
        }
        boolean stressY = now - stressStartMs < 100L;
        float recoilX = 0.0f;
        long recoilAge = now - recoilStartMs;
        if (recoilAge < 80L) {
            recoilX = -2.0f * (float)recoilAge / 80.0f;
        } else if (recoilAge < 230L) {
            float rt = (float)(recoilAge - 80L) / 150.0f;
            recoilX = -2.0f * (1.0f - rt) + 0.7f * Mth.sin((float)(rt * (float)Math.PI));
        }
        boolean seamSpike = recoilAge < 120L;
        g.pose().pushPose();
        g.pose().translate(recoilX, slamY + (stressY ? 1.0f : 0.0f), 0.0f);
        if (squash != 1.0f) {
            float centerY = (float)barTop + 6.0f;
            g.pose().translate(0.0f, centerY * (1.0f - squash), 0.0f);
            g.pose().scale(1.0f, squash, 1.0f);
        }
        CosmicBossBar.drawAnalyzer(g, left, barTop, right, barBot, enraged);
        g.fill(left - 3, barTop - 3, right + 3, barBot + 3, CosmicBossBar.argbRaw(255, 1705232));
        int innerA = 200;
        if (CosmicBossBar.hash((int)(now / 50L), 31) < 0.04f) {
            innerA = 60;
        }
        int innerCol = bright;
        if (now - frameFlashMs < 100L) {
            innerA = 255;
            innerCol = enraged ? 0xFF2A2A : 16725432;
        }
        CosmicBossBar.drawRectOutline(g, left - 2, barTop - 2, right + 2, barBot + 2, CosmicBossBar.argbRaw(innerA, innerCol));
        g.fill(left, barTop, right, barBot, CosmicBossBar.argbRaw(217, 1180170));
        g.fillGradient(left, barTop, right, barTop + 3, CosmicBossBar.argbRaw(150, 0), 0);
        int ghostW = (int)(186.0f * ghost);
        int fillW = (int)(186.0f * displayed);
        if (ghostW > fillW) {
            g.fill(left + fillW, barTop, left + ghostW, barBot, CosmicBossBar.argbRaw(166, 16767472));
        }
        if (fillW > 0) {
            int topBand = barTop + Math.max(2, 2);
            int lowBand = barBot - Math.max(3, 3);
            g.fill(left, barTop, left + fillW, topBand, CosmicBossBar.argbRaw(255, bright));
            g.fillGradient(left, topBand, left + fillW, lowBand, CosmicBossBar.argbRaw(255, body), CosmicBossBar.argbRaw(255, CosmicBossBar.darken(body, 0.25f)));
            g.fill(left, lowBand, left + fillW, barBot, CosmicBossBar.argbRaw(255, 1180170));
            for (int band = 0; band < 3; ++band) {
                int bandX = left + Math.floorMod((int)((float)(band * 61) - time * 10.0f), Math.max(1, fillW));
                int bandEnd = Math.min(bandX + 24, left + fillW);
                g.fill(bandX, barTop, bandEnd, barBot, CosmicBossBar.argbRaw(20, bright));
            }
        }
        CosmicBossBar.drawP2Cracks(g, left, barTop, right, barBot, time, slamFlare, laser, enraged, now);
        if (steady && now >= nextGlintMs) {
            glintStartMs = now;
            nextGlintMs = now + 2500L + (long)(CosmicBossBar.hash((int)(now / 100L), 61) * 2000.0f);
        }
        if ((glintAge = now - glintStartMs) < 350L && fillW > 0) {
            int gx = left + (int)((float)fillW * ((float)glintAge / 350.0f));
            for (int dx = -9; dx <= 9; ++dx) {
                int x = gx + dx;
                if (x < left || x >= left + fillW) continue;
                g.fill(x, barTop, x + 1, barBot, CosmicBossBar.argbRaw((int)(170.0f * (1.0f - (float)Math.abs(dx) / 9.0f)), 0xFFF5FF));
            }
        }
        for (int k = 1; k < 10; ++k) {
            int tilt;
            int gx = left + 186 * k / 10;
            int n = tilt = (k & 1) == 0 ? 2 : -2;
            if (!notchCrossed[k] && displayed < (float)k / 10.0f) {
                CosmicBossBar.notchCrossed[k] = true;
                CosmicBossBar.notchFlareMs[k] = now;
            }
            long flareAge = now - notchFlareMs[k];
            int col = 16751583;
            int a = 115;
            if (flareAge < 250L) {
                col = 0xFFF5FF;
                a = 255;
            } else if (flareAge < 850L) {
                float f = (float)(flareAge - 250L) / 600.0f;
                col = CosmicBossBar.lerpColor(0xFFF5FF, 16751583, f);
                a = (int)Mth.lerp((float)f, (float)255.0f, (float)138.0f);
            } else if (notchCrossed[k]) {
                a = 138;
            }
            CosmicBossBar.drawLine(g, gx, barTop - 1, gx + tilt, barBot + 1, CosmicBossBar.argbRaw(a, col));
            CosmicBossBar.drawLine(g, gx + 1, barTop - 1, gx + 1 + tilt, barBot + 1, CosmicBossBar.argbRaw(a / 2, col));
        }
        if (fillW > 1 && (ignite > 0.0f || steady)) {
            float jitterAmp = lowHp || enraged ? 2.0f : 1.0f;
            int jitter = Math.round((CosmicBossBar.hash((int)(now / 83L), 71) - 0.5f) * 2.0f * jitterAmp);
            int seamX = Mth.clamp((int)(left + fillW + jitter), (int)(left + 1), (int)(right - 1));
            float glowScale = seamSpike ? 2.0f : 1.0f;
            int reach = (int)(4.0f * glowScale);
            for (int dx = -reach; dx <= reach; ++dx) {
                int x = seamX + dx;
                if (x <= left || x >= right) continue;
                g.fill(x, barTop, x + 1, barBot, CosmicBossBar.argbRaw((int)(110.0f * (1.0f - (float)Math.abs(dx) / (float)(reach + 1)) * ignite), seamGlow));
            }
            g.fill(seamX - 1, barTop, seamX + 1, barBot, CosmicBossBar.argbRaw((int)(230.0f * ignite), seamCol));
        }
        if (ignite > 0.0f && ignite < 1.0f && fillW > 0) {
            int px = left + (int)((float)fillW * ignite);
            g.fill(Math.max(left, px - 3), barTop - 1, Math.min(left + fillW, px + 3), barTop + 2, CosmicBossBar.argbRaw(255, 0xFFF5FF));
        }
        long sparkAge = now - bigHitMs;
        if (tt >= 0.75f && tt < 1.15f) {
            sparkAge = (long)((tt - 0.75f) * 1000.0f);
        }
        if (sparkAge < 400L) {
            float sp = (float)sparkAge / 400.0f;
            for (int s = 0; s < 3; ++s) {
                float sxr = CosmicBossBar.hash(s + (int)(bigHitMs % 977L), 81);
                int sx = left + (int)(sxr * 186.0f);
                int sy = barTop - 3 - (int)((8.0f + CosmicBossBar.hash(s, 82) * 4.0f) * sp * (2.0f - sp));
                g.fill(sx + (int)(sp * (sxr - 0.5f) * 14.0f), sy, sx + 2 + (int)(sp * (sxr - 0.5f) * 14.0f), sy + 2, CosmicBossBar.argbRaw((int)(255.0f * (1.0f - sp)), CosmicBossBar.lerpColor(0xFFF5FF, 16725432, sp)));
            }
        }
        if (enraged) {
            int ra = (int)(255.0f * (0.5f + 0.5f * Mth.sin((float)(time * 10.471975f))));
            g.fill(left - 2, barTop - 2, right + 2, barTop - 1, CosmicBossBar.argbRaw(ra, 0xFF2A2A));
            g.fill(left - 2, barBot + 1, right + 2, barBot + 2, CosmicBossBar.argbRaw(ra, 0xFF2A2A));
        }
        g.drawCenteredString(font, (Component)Component.literal((String)CosmicBossBar.bossName()), cx, nameY, 0xFF000000 | CosmicBossBar.lighten(bright, 0.55f));
        if (head.getDeathBudget() >= 0) {
            CosmicBossBar.drawDeathBadge(g, font, left, nameY, head.getDeathBudget(), enraged);
        }
        String hp = String.format("%,d / %,d", Mth.ceil((float)head.getHealth()), (int)head.getMaxHealth());
        CosmicBossBar.drawP2Numerals(g, font, cx, barTop + 2, hp, digitsProgress, lowHp, now);
        g.pose().popPose();
    }

    private static void drawDeathBadge(GuiGraphics g, Font font, int left, int nameY, int budget, boolean enraged) {
        int color = budget <= 1 ? 0xFF2A2A : (enraged ? 16751583 : 15980799);
        int skullHeight = SKULL.length * 1;
        Objects.requireNonNull(font);
        int top = nameY + (9 - skullHeight) / 2;
        for (int row = 0; row < SKULL.length; ++row) {
            String line = SKULL[row];
            for (int col = 0; col < line.length(); ++col) {
                if (line.charAt(col) != '#') continue;
                int x = left + col * 1;
                int y = top + row * 1;
                g.fill(x, y, x + 1, y + 1, CosmicBossBar.argbRaw(255, color));
            }
        }
        int textX = left + SKULL[0].length() * 1 + 3;
        g.drawString(font, "x" + budget, textX, nameY, 0xFF000000 | color, true);
    }

    private static void drawAnalyzer(GuiGraphics g, int left, int barTop, int right, int barBot, boolean enraged) {
        float scale = ((Double)DogConfig.CLIENT.bossBarSpectrumIntensity.get()).floatValue();
        if (scale <= 0.0f || !DogMusicAnalysis.isActive()) {
            return;
        }
        float loudness = DogMusicAnalysis.loudness();
        float reachScale = scale * Mth.lerp((float)0.55f, (float)1.0f, (float)loudness);
        int rootColor = enraged ? CosmicBossBar.lerpColor(16725432, 0xFF2A2A, 0.6f) : 16725432;
        int tipColor = enraged ? CosmicBossBar.lerpColor(0xFFF5FF, 0xFF2A2A, 0.35f) : 0xFFF5FF;
        int halfSlots = 31;
        int sideSlots = Math.max(1, (barBot - barTop) / 3);
        int totalSlots = halfSlots + sideSlots;
        int cx = (left + right) / 2;
        int root = rootColor;
        int tip = tipColor;
        float reach = reachScale;
        g.drawManaged(() -> {
            int length;
            float level;
            int slot;
            for (slot = 0; slot < halfSlots; ++slot) {
                level = CosmicBossBar.sampleSpectrum((float)slot / (float)(totalSlots - 1));
                length = CosmicBossBar.columnLength(level, reach, 1.0f);
                if (length <= 0) continue;
                int offset = slot * 3;
                int rootAlpha = CosmicBossBar.analyzerAlpha(0.0f, level);
                int tipAlpha = CosmicBossBar.analyzerAlpha(1.0f, level);
                if (rootAlpha < 4) continue;
                for (int dir = -1; dir <= 1; dir += 2) {
                    int x = dir < 0 ? cx - offset - 2 : cx + offset;
                    g.fillGradient(x, barTop - length, x + 2, barTop, CosmicBossBar.argbRaw(tipAlpha, tip), CosmicBossBar.argbRaw(rootAlpha, root));
                    g.fillGradient(x, barBot, x + 2, barBot + length, CosmicBossBar.argbRaw(rootAlpha, root), CosmicBossBar.argbRaw(tipAlpha, tip));
                }
            }
            for (slot = 0; slot < sideSlots; ++slot) {
                level = CosmicBossBar.sampleSpectrum((float)(halfSlots + slot) / (float)(totalSlots - 1));
                length = CosmicBossBar.columnLength(level, reach, 0.55f);
                int y = barTop + slot * 3;
                CosmicBossBar.drawAnalyzerRow(g, left, y, length, level, root, tip, false);
                CosmicBossBar.drawAnalyzerRow(g, right, y, length, level, root, tip, true);
            }
        });
    }

    private static float sampleSpectrum(float t) {
        int index = Math.round(Mth.clamp((float)t, (float)0.0f, (float)1.0f) * 127.0f);
        return DogMusicAnalysis.spectrum(index);
    }

    private static int columnLength(float level, float reachScale, float edgeScale) {
        if (level <= 0.0f) {
            return 0;
        }
        return Math.max(1, Math.round(level * 26.0f * reachScale * edgeScale));
    }

    private static void drawAnalyzerRow(GuiGraphics g, int edgeX, int y, int length, float level, int rootColor, int tipColor, boolean rightward) {
        float f;
        int alpha;
        for (int i = 0; i < length && (alpha = CosmicBossBar.analyzerAlpha(f = length <= 1 ? 0.0f : (float)i / (float)(length - 1), level)) >= 4; ++i) {
            int x = rightward ? edgeX + i : edgeX - 1 - i;
            g.fill(x, y, x + 1, y + 2, CosmicBossBar.argbRaw(alpha, CosmicBossBar.lerpColor(rootColor, tipColor, f)));
        }
    }

    private static int analyzerAlpha(float f, float level) {
        float body = 0.35f + 0.65f * level;
        return (int)Math.min(255.0f, Mth.lerp((float)f, (float)205.0f, (float)40.0f) * body);
    }

    private static void drawFractureCrack(GuiGraphics g, int left, int barTop, int barBot, int index, int alpha) {
        float fraction = (new float[]{0.22f, 0.8f, 0.51f})[index];
        int cxx = left + (int)(186.0f * fraction);
        int spread = index == 2 ? 4 : 2;
        int y = barTop - 2;
        int x = cxx;
        int step = 0;
        while (y < barBot + 2) {
            int ny = y + 3;
            int nx = cxx + (int)((CosmicBossBar.hash(index * 7 + step, 91) - 0.5f) * 2.0f * (float)spread);
            CosmicBossBar.drawLine(g, x, y, nx, ny, CosmicBossBar.argbRaw(alpha, 656400));
            CosmicBossBar.drawLine(g, x + 1, y, nx + 1, ny, CosmicBossBar.argbRaw((int)((float)alpha * 0.9f), 0xFFF5FF));
            x = nx;
            y = ny;
            ++step;
        }
    }

    private static void drawHalo(GuiGraphics g, int left, int barTop, int right, int barBot, float time, int tint) {
        float scale = ((Double)DogConfig.CLIENT.bossBarHaloIntensity.get()).floatValue();
        if (scale <= 0.0f) {
            return;
        }
        float punch = DogMusicAnalysis.punch(DogMusicAnalysis.Band.BASS, 1.6f);
        float reach = 5.0f + 16.0f * punch;
        float peakAlpha = (70.0f + 150.0f * punch) * scale;
        float cycle = time / 1.1f;
        for (int r = 0; r < 3; ++r) {
            float progress = (cycle + (float)r / 3.0f) % 1.0f;
            float spread = reach * progress;
            int alpha = (int)(peakAlpha * (1.0f - progress) * (1.0f - progress));
            if (alpha < 3) continue;
            int dy = 1 + (int)spread;
            int dx = dy * 2;
            g.fill(left - dx, barTop - dy, right + dx, barBot + dy, CosmicBossBar.argb(alpha, tint));
        }
    }

    private static void drawP2Cracks(GuiGraphics g, int left, int barTop, int right, int barBot, float time, float slamFlare, boolean laser, boolean enraged, long now) {
        for (int c = 0; c < 3; ++c) {
            int baseX;
            float fraction = (new float[]{0.2f, 0.52f, 0.82f})[c];
            float period = 1.8f + (float)c * 0.4f;
            float pulse = 0.4f + 0.45f * (0.5f + 0.5f * Mth.sin((float)(time * ((float)Math.PI * 2) / period + (float)c * 2.1f)));
            float glow = Math.max(pulse, slamFlare);
            int lightCol = slamFlare > 0.5f ? 0xFFF5FF : (laser ? 5954815 : CosmicBossBar.lerpColor(0xFFF5FF, 5954815, 0.35f));
            if (enraged) {
                lightCol = CosmicBossBar.lerpColor(lightCol, 0xFF2A2A, 0.4f);
            }
            int x = baseX = left + (int)(186.0f * fraction);
            int y = barTop;
            int seg = 0;
            while (y < barBot) {
                int ny = Math.min(y + 4, barBot);
                int nx = baseX + (int)((CosmicBossBar.hash(c * 13 + seg, 95) - 0.5f) * 6.0f);
                CosmicBossBar.drawLine(g, x - 1, y, nx - 1, ny, CosmicBossBar.argbRaw(150, 4855091));
                CosmicBossBar.drawLine(g, x + 1, y, nx + 1, ny, CosmicBossBar.argbRaw(150, 4855091));
                CosmicBossBar.drawLine(g, x, y, nx, ny, CosmicBossBar.argbRaw((int)(200.0f * glow), lightCol));
                if (c == 1 && seg == 1) {
                    CosmicBossBar.drawLine(g, x, y, x + 5, y + 4, CosmicBossBar.argbRaw((int)(140.0f * glow), lightCol));
                }
                x = nx;
                y = ny;
                ++seg;
            }
        }
        for (int hairline = 0; hairline < 8; ++hairline) {
            int hx = left + (int)(CosmicBossBar.hash(hairline, 97) * 186.0f);
            int hy = barTop + (int)(CosmicBossBar.hash(hairline, 98) * 8.0f);
            int dx = (int)((CosmicBossBar.hash(hairline, 99) - 0.5f) * 10.0f);
            CosmicBossBar.drawLine(g, hx, hy, hx + dx, hy + 3, CosmicBossBar.argbRaw(70, 4855091));
        }
    }

    private static void drawP2Numerals(GuiGraphics g, Font font, int cx, int y, String text, float digitsProgress, boolean tremble, long now) {
        if (digitsProgress <= 0.0f) {
            return;
        }
        int width = font.width(text);
        int x = cx - width / 2;
        int visibleFromRight = Mth.ceil((float)((float)text.length() * digitsProgress));
        int firstVisible = text.length() - visibleFromRight;
        for (int i = 0; i < text.length(); ++i) {
            if (i < firstVisible) {
                x += font.width(String.valueOf(text.charAt(i)));
                continue;
            }
            String ch = String.valueOf(text.charAt(i));
            int ox = 0;
            int oy = 0;
            if (tremble) {
                ox = Math.round((CosmicBossBar.hash((int)(now / 125L) * 31 + i, 101) - 0.5f) * 2.0f);
                oy = Math.round((CosmicBossBar.hash((int)(now / 125L) * 31 + i, 102) - 0.5f) * 2.0f);
            }
            g.drawString(font, ch, x + ox - 1, y + oy, 1851448575, false);
            g.drawString(font, ch, x + ox + 1, y + oy, 1851448575, false);
            g.drawString(font, ch, x + ox, y + oy, -2561, false);
            x += font.width(ch);
        }
    }

    private static void drawRectOutline(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        g.fill(x0, y0, x1, y0 + 1, color);
        g.fill(x0, y1 - 1, x1, y1, color);
        g.fill(x0, y0, x0 + 1, y1, color);
        g.fill(x1 - 1, y0, x1, y1, color);
    }

    private static void drawGradientFill(GuiGraphics g, int left, int barTop, int barBot, int fillW) {
        if (fillW <= 0) {
            return;
        }
        int mid = barTop + 6;
        int slices = 24;
        for (int i = 0; i < slices; ++i) {
            int sx0 = left + 186 * i / slices;
            int sx1 = left + 186 * (i + 1) / slices;
            if (sx0 >= left + fillW) break;
            sx1 = Math.min(sx1, left + fillW);
            int c = CosmicBossBar.lerpColor(prevTint, curTint, ((float)i + 0.5f) / (float)slices);
            g.fillGradient(sx0, barTop, sx1, mid, CosmicBossBar.argb(255, CosmicBossBar.lighten(c, 0.45f)), CosmicBossBar.argb(255, c));
            g.fillGradient(sx0, mid, sx1, barBot, CosmicBossBar.argb(255, c), CosmicBossBar.argb(255, CosmicBossBar.darken(c, 0.45f)));
        }
    }

    private static void drawRift(GuiGraphics g, int cx, int cy, float grow, float alpha, float time) {
        float f;
        int x;
        int halfW = (int)(123.0f * grow);
        if (halfW < 2) {
            return;
        }
        float maxHH = 13.0f * grow;
        int a = (int)(255.0f * alpha);
        int cyy = cy + (int)(Mth.sin((float)(time * 40.0f)) * 1.3f * alpha);
        for (int i = 3; i >= 1; --i) {
            g.fill(cx - halfW - i * 5, cyy - (int)maxHH - i * 3, cx + halfW + i * 5, cyy + (int)maxHH + i * 3, CosmicBossBar.argbRaw((int)((float)a * 0.14f / (float)i), 656400));
        }
        for (x = -halfW; x <= halfW; ++x) {
            f = (float)x / (float)halfW;
            float env = (float)Math.sqrt(Math.max(0.0f, 1.0f - f * f));
            float jag = (CosmicBossBar.hash(x, 7) - 0.5f) * 5.0f * env;
            float hh = Math.max(0.5f, maxHH * env + jag);
            int xc = cx + x;
            int topY = cyy - (int)hh;
            int botY = cyy + (int)hh;
            g.fill(xc, topY, xc + 1, botY, CosmicBossBar.argbRaw((int)((float)a * 0.88f), 656400));
            int rim = CosmicBossBar.lerpColor(CosmicBossBar.lerpColor(15411400, 7877320, Math.abs(f)), 5954815, env * env);
            rim = CosmicBossBar.lerpColor(rim, 0xFFFFFF, env * 0.5f);
            g.fill(xc, topY - 1, xc + 1, topY + 1, CosmicBossBar.argbRaw(a, rim));
            g.fill(xc, botY - 1, xc + 1, botY + 1, CosmicBossBar.argbRaw(a, rim));
        }
        for (x = -halfW; x <= halfW; ++x) {
            f = (float)x / (float)halfW;
            if (Math.abs(f) > 0.9f) continue;
            int xc = cx + x;
            g.fill(xc, cyy - 1, xc + 1, cyy + 1, CosmicBossBar.argbRaw((int)((float)a * (1.0f - Math.abs(f))), 0xFFFFFF));
        }
        CosmicBossBar.drawCrackle(g, cx - halfW, cyy, -1, a, time);
        CosmicBossBar.drawCrackle(g, cx + halfW, cyy, 1, a, time);
        for (int e = 0; e < 9; ++e) {
            float life = CosmicBossBar.frac(time * 0.6f + (float)e * 0.131f);
            float ang = CosmicBossBar.hash(e, 11) * 6.283f;
            float dist = life * ((float)halfW * 0.5f + 12.0f);
            int ex = cx + (int)(Math.cos(ang) * (double)dist);
            int ey = cyy + (int)(Math.sin(ang) * (double)dist * (double)0.4f - (double)(life * 7.0f));
            int fa = (int)((float)a * (1.0f - life));
            if (fa < 10) continue;
            int col = CosmicBossBar.hash(e, 12) > 0.5f ? 5954815 : 15411400;
            g.fill(ex, ey, ex + 2, ey + 2, CosmicBossBar.argbRaw(fa, col));
        }
    }

    private static void drawCrackle(GuiGraphics g, int sx, int sy, int dir, int a, float time) {
        int x = sx;
        int y = sy;
        int steps = 6;
        int seedShift = (int)(time * 12.0f);
        for (int i = 0; i < steps; ++i) {
            int nx = x + dir * (3 + (int)(CosmicBossBar.hash(i + seedShift, 20) * 4.0f));
            int ny = y + (int)((CosmicBossBar.hash(i + seedShift, 21) - 0.5f) * 9.0f);
            int fa = (int)((float)a * (1.0f - (float)i / (float)steps));
            CosmicBossBar.drawLine(g, x, y, nx, ny, CosmicBossBar.argbRaw(fa, (i & 1) == 0 ? 5954815 : 0xFFFFFF));
            if (CosmicBossBar.hash(i + seedShift, 22) > 0.6f) {
                CosmicBossBar.drawLine(g, x, y, x + dir * 4, y + (int)((CosmicBossBar.hash(i, 23) - 0.5f) * 11.0f), CosmicBossBar.argbRaw((int)((float)fa * 0.6f), 7877320));
            }
            x = nx;
            y = ny;
        }
    }

    private static void drawShine(GuiGraphics g, int left, int barTop, int fillW, int h, float time) {
        int center = left + (int)(CosmicBossBar.frac(time * 0.5f) * (float)fillW);
        int color = CosmicBossBar.lighten(curTint, 0.85f);
        for (int dx = -6; dx <= 6; ++dx) {
            int x = center + dx;
            if (x < left || x >= left + fillW) continue;
            g.fill(x, barTop, x + 1, barTop + h, CosmicBossBar.argb((int)(90.0f * (1.0f - (float)Math.abs(dx) / 6.0f)), color));
        }
    }

    private static void drawLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int guard = 0;
        boolean steep = dy > dx;
        int px = x0;
        int py = y0;
        int runX = x0;
        int runY = y0;
        while (true) {
            if (px == x1 && py == y1 || guard++ > 200) {
                CosmicBossBar.flushRun(g, runX, runY, px, py, color);
                return;
            }
            int e2 = 2 * err;
            int nx = px;
            int ny = py;
            if (e2 > -dy) {
                err -= dy;
                nx += sx;
            }
            if (e2 < dx) {
                err += dx;
                ny += sy;
            }
            if (steep ? nx != px : ny != py) {
                CosmicBossBar.flushRun(g, runX, runY, px, py, color);
                runX = nx;
                runY = ny;
            }
            px = nx;
            py = ny;
        }
    }

    private static void flushRun(GuiGraphics g, int ax, int ay, int bx, int by, int color) {
        g.fill(Math.min(ax, bx), Math.min(ay, by), Math.max(ax, bx) + 1, Math.max(ay, by) + 1, color);
    }

    private static DevourerHeadEntity findHead(Minecraft mc) {
        if (mc.level == null) {
            return null;
        }
        for (Entity e : mc.level.entitiesForRendering()) {
            DevourerHeadEntity head;
            if (!(e instanceof DevourerHeadEntity) || !(head = (DevourerHeadEntity)e).isAlive() || head.getPhase() == DevourerPhase.DEVOUR) continue;
            return head;
        }
        return null;
    }

    private static int tintFor(DevourerPhase phase) {
        return switch (phase) {
            case AGGRESSIVE, MAELSTROM -> 15876052;
            case LASER, DYING -> 8004320;
            default -> 4178687;
        };
    }

    private static int pulseRed(float time) {
        return CosmicBossBar.lighten(14684208, (0.5f + 0.5f * Mth.sin((float)(time * 8.0f))) * 0.5f);
    }

    private static int argb(int alpha, int rgb) {
        return CosmicBossBar.argbRaw((int)((float)alpha * alphaMul), rgb);
    }

    private static int argbRaw(int alpha, int rgb) {
        return Mth.clamp((int)alpha, (int)0, (int)255) << 24 | rgb & 0xFFFFFF;
    }

    private static int textAlpha() {
        return Mth.clamp((int)((int)(255.0f * alphaMul)), (int)0, (int)255) << 24;
    }

    private static int lerpColor(int a, int b, float f) {
        int r = (int)Mth.lerp((float)f, (float)(a >> 16 & 0xFF), (float)(b >> 16 & 0xFF));
        int g = (int)Mth.lerp((float)f, (float)(a >> 8 & 0xFF), (float)(b >> 8 & 0xFF));
        int bl = (int)Mth.lerp((float)f, (float)(a & 0xFF), (float)(b & 0xFF));
        return r << 16 | g << 8 | bl;
    }

    private static int lighten(int rgb, float f) {
        int r = (int)Mth.lerp((float)f, (float)(rgb >> 16 & 0xFF), (float)255.0f);
        int g = (int)Mth.lerp((float)f, (float)(rgb >> 8 & 0xFF), (float)255.0f);
        int b = (int)Mth.lerp((float)f, (float)(rgb & 0xFF), (float)255.0f);
        return r << 16 | g << 8 | b;
    }

    private static int darken(int rgb, float f) {
        int r = (int)((float)(rgb >> 16 & 0xFF) * (1.0f - f));
        int g = (int)((float)(rgb >> 8 & 0xFF) * (1.0f - f));
        int b = (int)((float)(rgb & 0xFF) * (1.0f - f));
        return r << 16 | g << 8 | b;
    }

    private static float ease(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    private static float easeOut(float t) {
        float u = 1.0f - t;
        return 1.0f - u * u * u;
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        float u = t - 1.0f;
        return 1.0f + c3 * u * u * u + c1 * u * u;
    }

    private static float frac(float v) {
        return v - (float)Mth.floor((float)v);
    }

    private static float hash(int a, int salt) {
        int h = a * 374761393 + salt * 668265263;
        h = (h ^ h >> 13) * 1274126177;
        h ^= h >> 16;
        return (float)(h & Integer.MAX_VALUE) / 2.1474836E9f;
    }
}

