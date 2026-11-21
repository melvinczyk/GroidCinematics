package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The ledger at dawn (see {@code helvar.eye.Dawn}): for a minute, faint blue script drifts across the sky at the height of the clouds, row on row of marks that are
 * not any alphabet, and among them a tally, in fives, of the kept that fell in the night. No names. It fades in and out and stays where it was written while you walk under it.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LedgerDawnFx {
    private static final int LIFE = 20 * 60, FADE = 100;
    private static int age = -1, kept;
    private static double ax, az;
    private static Matrix4f mat;
    private static BufferBuilder bb;

    private LedgerDawnFx() {}

    public static void start(int count) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        age = 0;
        kept = Mth.clamp(count, 0, 120);
        ax = mc.player.getX();
        az = mc.player.getZ();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || age < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            age = -1;
            return;
        }
        if (!mc.isPaused() && ++age >= LIFE) age = -1;
    }

    private static int hash(int a, int b) {
        int h = a * 0x45D9F3B + b * 0x27D4EB2F + 0x165667B1;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        return h & 0x7FFFFFFF;
    }

    private static void quad(float x1, float z1, float x2, float z2, float x3, float z3, float x4, float z4, float y, float a) {
        bb.vertex(mat, x1, y, z1).color(0.36F, 0.62F, 1F, a).endVertex();
        bb.vertex(mat, x2, y, z2).color(0.36F, 0.62F, 1F, a).endVertex();
        bb.vertex(mat, x3, y, z3).color(0.36F, 0.62F, 1F, a).endVertex();
        bb.vertex(mat, x4, y, z4).color(0.36F, 0.62F, 1F, a).endVertex();
    }

    /** A stroke from (x1, z1) to (x2, z2), {@code w} blocks wide. */
    private static void stroke(float x1, float z1, float x2, float z2, float w, float y, float a) {
        float dx = x2 - x1, dz = z2 - z1, l = Math.max(0.001F, Mth.sqrt(dx * dx + dz * dz)), nx = -dz / l * w * 0.5F, nz = dx / l * w * 0.5F;
        quad(x1 + nx, z1 + nz, x1 - nx, z1 - nz, x2 - nx, z2 - nz, x2 + nx, z2 + nz, y, a);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || age < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;
        float pt = e.getPartialTick(), t = age + pt;
        float fade = Mth.clamp(Math.min(t / FADE, (LIFE - t) / FADE), 0F, 1F);
        if (fade <= 0.01F) return;
        var cam = e.getCamera().getPosition();
        float py = (float) (mc.level.effects().getCloudHeight() - cam.y);
        if (py < 90F) py = 120F;
        mat = e.getPoseStack().last().pose();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        double drift = t * 0.06;
        final int cell = 15, rowGap = 44, reach = 230;
        int row0 = (int) Math.floor(cam.z / rowGap);
        for (int r = -6; r <= 6; r++) {
            int row = row0 + r;
            float z = (float) (row * rowGap - cam.z), rowFade = 1F - Math.abs(z) / reach;
            if (rowFade <= 0F) continue;
            int c0 = (int) Math.floor((cam.x - drift) / cell);
            for (int c = c0 - 16; c <= c0 + 16; c++) {
                int h = hash(c, row);
                if (c % 9 == 0 || (h >> 3) % 7 == 0) continue;                                        // the gaps between words
                float x = (float) (c * cell + drift - cam.x);
                float al = 0.3F * fade * rowFade * (1F - Math.abs(x) / reach);
                if (al <= 0.01F) continue;
                glyph(x, z, h, py, al);
            }
        }
        // the tally, where the player stood when it was written, in fives
        for (int n = 0; n < kept; n++) {
            int group = n / 5, mark = n % 5, line = group / 6, col = group % 6;
            float gx = (float) (ax + col * 22 - 55 + drift * 0.25 - cam.x), gz = (float) (az + 70 + line * 32 - cam.z);
            float al = 0.5F * fade;
            if (mark < 4) stroke(gx + mark * 3.6F, gz - 8, gx + mark * 3.6F, gz + 8, 1.5F, py, al);
            else stroke(gx - 2, gz + 7, gx + 12, gz - 7, 1.5F, py, al);
        }
        Tesselator.getInstance().end();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    /** A mark that is not a letter: two or three strokes in a cell. */
    private static void glyph(float x, float z, int h, float py, float a) {
        int strokes = 1 + (h & 3) % 3;
        for (int i = 0; i < strokes; i++) {
            int s = hash(h, i * 31 + 7);
            float ox = (s % 7) - 3, oz = ((s >> 4) % 7) - 3, len = 3 + (s >> 8) % 6;
            switch ((s >> 12) % 4) {
                case 0 -> stroke(x + ox - len, z + oz, x + ox + len, z + oz, 1.0F, py, a);
                case 1 -> stroke(x + ox, z + oz - len, x + ox, z + oz + len, 1.0F, py, a);
                case 2 -> stroke(x + ox - len * 0.7F, z + oz - len * 0.7F, x + ox + len * 0.7F, z + oz + len * 0.7F, 1.0F, py, a);
                default -> stroke(x + ox, z + oz, x + ox + 1.6F, z + oz + 1.6F, 1.8F, py, a);
            }
        }
    }
}
