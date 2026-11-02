package com.groid.cinematics.added.devourer.client.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.atmosphere.DogAtmosphere;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import org.joml.Matrix4f;

public final class BossRadarOverlay
implements IGuiOverlay {
    public static final BossRadarOverlay INSTANCE = new BossRadarOverlay();
    private static final float RADIUS = 72.0f;
    private static final int SEGMENT_STRIDE = 4;
    private static final int RESCAN_INTERVAL_TICKS = 20;
    private static final float TRACE_WIDTH = 2.0f;
    private static final float HEAD_DOT_RADIUS = 3.2f;
    private static final float CHARGE_LINE_BLOCKS = 60.0f;
    private static final float LOCK_TICKS = 8.0f;
    private static final float TRAJECTORY_FADE_TICKS = 30.0f;
    private static final int TRAJECTORY_STEPS = 24;
    private static final float TELL_LOCK_WIDTH = 1.4f;
    private static final float TELL_SURGE_WIDTH = 2.8f;
    private static final float LOCK_R = 0.78f;
    private static final float LOCK_G = 0.55f;
    private static final float LOCK_B = 1.0f;
    private static final float SURGE_R = 1.0f;
    private static final float SURGE_G = 0.93f;
    private static final float SURGE_B = 0.98f;
    private static final float HEIGHT_TINT_RANGE = 40.0f;
    private static final int RING_SEGMENTS = 36;
    private static final float RIM_R = 0.55f;
    private static final float RIM_G = 0.3f;
    private static final float RIM_B = 0.85f;
    private static final float RIM_A = 0.16f;
    private static final float BODY_R = 0.62f;
    private static final float BODY_G = 0.34f;
    private static final float BODY_B = 0.92f;
    private static final float BODY_P2_R = 0.95f;
    private static final float BODY_P2_G = 0.34f;
    private static final float BODY_P2_B = 0.58f;
    private static final float ABOVE_R = 1.0f;
    private static final float ABOVE_G = 0.72f;
    private static final float ABOVE_B = 0.3f;
    private static final float LEVEL_R = 1.0f;
    private static final float LEVEL_G = 1.0f;
    private static final float LEVEL_B = 1.0f;
    private static final float BELOW_R = 0.4f;
    private static final float BELOW_G = 0.75f;
    private static final float BELOW_B = 1.0f;
    private final List<DevourerSegmentEntity> segments = new ArrayList<DevourerSegmentEntity>();
    private int rescanAtTick = Integer.MIN_VALUE;
    private final float[] scratch = new float[2];
    private DevourerHeadEntity.ChargeTell lastTell = DevourerHeadEntity.ChargeTell.NONE;
    private float lockStartTicks = 0.0f;
    private double trajectoryX;
    private double trajectoryZ;
    private double trajectoryDirX;
    private double trajectoryDirZ;
    private float trajectoryEndTicks = Float.MAX_VALUE;

    private BossRadarOverlay() {
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        float headB;
        float headG;
        float headR;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.options.hideGui || !((Boolean)DogConfig.CLIENT.bossRadarEnabled.get()).booleanValue()) {
            return;
        }
        DevourerHeadEntity boss = DogAtmosphere.trackedBoss();
        if (boss == null || !boss.isAlive()) {
            this.segments.clear();
            return;
        }
        DevourerPhase phase = boss.getPhase();
        if (phase == DevourerPhase.INTRO || phase == DevourerPhase.DEVOUR || phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DYING) {
            return;
        }
        float size = ((Double)DogConfig.CLIENT.bossRadarSize.get()).floatValue();
        float radius = 72.0f * size;
        float range = ((Integer)DogConfig.CLIENT.bossRadarRange.get()).intValue();
        float scale = radius / range;
        float deadZone = ((Double)DogConfig.CLIENT.bossRadarDeadZone.get()).floatValue() * size;
        float opacity = ((Double)DogConfig.CLIENT.bossRadarOpacity.get()).floatValue();
        float centreX = (float)screenWidth * 0.5f;
        float centreY = (float)screenHeight * 0.5f;
        this.refreshSegments(minecraft, player, boss);
        float yaw = player.getViewYRot(partialTick) * ((float)Math.PI / 180);
        float sin = Mth.sin((float)yaw);
        float cos = Mth.cos((float)yaw);
        double originX = Mth.lerp((double)partialTick, (double)player.xo, (double)player.getX());
        double originY = Mth.lerp((double)partialTick, (double)player.yo, (double)player.getY());
        double originZ = Mth.lerp((double)partialTick, (double)player.zo, (double)player.getZ());
        boolean phaseTwo = boss.isPhaseTwo();
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableCull();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        BossRadarOverlay.ring(buffer, matrix, centreX, centreY, radius, 1.0f * size, 0.55f, 0.3f, 0.85f, 0.16f * opacity);
        float bodyR = phaseTwo ? 0.95f : 0.62f;
        float bodyG = phaseTwo ? 0.34f : 0.34f;
        float bodyB = phaseTwo ? 0.58f : 0.92f;
        float halfWidth = 1.0f * size;
        float limit = radius - halfWidth;
        int count = this.segments.size();
        float prevX = 0.0f;
        float prevY = 0.0f;
        float prevAlpha = 0.0f;
        boolean prevValid = false;
        for (int i = 0; i < count; i += 4) {
            DevourerSegmentEntity segment = this.segments.get(i);
            float alpha = 0.0f;
            float px = 0.0f;
            float py = 0.0f;
            boolean valid = false;
            if (!segment.isRemoved()) {
                double dx = Mth.lerp((double)partialTick, (double)segment.xo, (double)segment.getX()) - originX;
                double dz = Mth.lerp((double)partialTick, (double)segment.zo, (double)segment.getZ()) - originZ;
                BossRadarOverlay.project(this.scratch, deadZone, scale, sin, cos, dx, dz, halfWidth);
                px = this.scratch[0];
                py = this.scratch[1];
                valid = Mth.sqrt((float)(px * px + py * py)) <= limit;
                alpha = (0.35f + 0.45f * (1.0f - (float)i / (float)Math.max(1, count))) * opacity;
            }
            if (valid) {
                if (prevValid) {
                    BossRadarOverlay.line(buffer, matrix, centreX + prevX, centreY + prevY, centreX + px, centreY + py, halfWidth, bodyR, bodyG, bodyB, (alpha + prevAlpha) * 0.5f);
                }
                BossRadarOverlay.quad(buffer, matrix, centreX + px - halfWidth, centreY + py - halfWidth, centreX + px + halfWidth, centreY + py + halfWidth, bodyR, bodyG, bodyB, alpha);
            }
            prevX = px;
            prevY = py;
            prevAlpha = alpha;
            prevValid = valid;
        }
        double headX = Mth.lerp((double)partialTick, (double)boss.xo, (double)boss.getX()) - originX;
        double headY = Mth.lerp((double)partialTick, (double)boss.yo, (double)boss.getY()) - originY;
        double headZ = Mth.lerp((double)partialTick, (double)boss.zo, (double)boss.getZ()) - originZ;
        float height = Mth.clamp((float)((float)headY / 40.0f), (float)-1.0f, (float)1.0f);
        if (height >= 0.0f) {
            headR = Mth.lerp((float)height, (float)1.0f, (float)1.0f);
            headG = Mth.lerp((float)height, (float)1.0f, (float)0.72f);
            headB = Mth.lerp((float)height, (float)1.0f, (float)0.3f);
        } else {
            headR = Mth.lerp((float)(-height), (float)1.0f, (float)0.4f);
            headG = Mth.lerp((float)(-height), (float)1.0f, (float)0.75f);
            headB = Mth.lerp((float)(-height), (float)1.0f, (float)1.0f);
        }
        float headDot = 3.2f * size;
        BossRadarOverlay.project(this.scratch, deadZone, scale, sin, cos, headX, headZ, headDot);
        float hx = this.scratch[0];
        float hy = this.scratch[1];
        float headLength = Mth.sqrt((float)(hx * hx + hy * hy));
        float headLimit = radius - headDot;
        if (headLength > headLimit && headLength > 0.0f) {
            hx = hx / headLength * headLimit;
            hy = hy / headLength * headLimit;
        }
        this.drawChargeTell(buffer, matrix, boss, player, partialTick, centreX + hx, centreY + hy, centreX, centreY, radius, sin, cos, scale, size, opacity, originX, originZ);
        BossRadarOverlay.quad(buffer, matrix, centreX + hx - headDot, centreY + hy - headDot, centreX + hx + headDot, centreY + hy + headDot, headR, headG, headB, opacity);
        tesselator.end();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private void refreshSegments(Minecraft minecraft, LocalPlayer player, DevourerHeadEntity boss) {
        if (player.tickCount < this.rescanAtTick && !this.segments.isEmpty()) {
            return;
        }
        this.rescanAtTick = player.tickCount + 20;
        this.segments.clear();
        if (minecraft.level == null) {
            return;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            DevourerSegmentEntity segment;
            if (!(entity instanceof DevourerSegmentEntity) || (segment = (DevourerSegmentEntity)entity).isRemoved()) continue;
            this.segments.add(segment);
        }
        this.segments.sort((a, b) -> Integer.compare(a.getSegmentIndex(), b.getSegmentIndex()));
    }

    private static void project(float[] out, float deadZone, float scale, float sin, float cos, double dx, double dz, float halfSize) {
        float forward = (float)(-dx * (double)sin + dz * (double)cos);
        float right = (float)(-dx * (double)cos - dz * (double)sin);
        float px = right * scale;
        float py = -forward * scale;
        float floor = deadZone + halfSize;
        float length = Mth.sqrt((float)(px * px + py * py));
        if (deadZone > 0.0f && length < floor) {
            if (length < 1.0E-4f) {
                px = 0.0f;
                py = -floor;
            } else {
                px = px / length * floor;
                py = py / length * floor;
            }
        }
        out[0] = px;
        out[1] = py;
    }

    private void drawChargeTell(BufferBuilder buffer, Matrix4f matrix, DevourerHeadEntity boss, LocalPlayer player, float partialTick, float fromX, float fromY, float centreX, float centreY, float radius, float sin, float cos, float scale, float size, float opacity, double originX, double originZ) {
        float yaw;
        boolean surging;
        DevourerHeadEntity.ChargeTell tell = boss.getChargeTell();
        float now = (float)player.tickCount + partialTick;
        boolean bl = surging = tell == DevourerHeadEntity.ChargeTell.SURGE;
        if (tell == DevourerHeadEntity.ChargeTell.LOCK && this.lastTell != DevourerHeadEntity.ChargeTell.LOCK) {
            this.lockStartTicks = now;
        }
        if (surging && this.lastTell != DevourerHeadEntity.ChargeTell.SURGE) {
            yaw = Mth.lerp((float)partialTick, (float)boss.yRotO, (float)boss.getYRot()) * ((float)Math.PI / 180);
            this.trajectoryX = Mth.lerp((double)partialTick, (double)boss.xo, (double)boss.getX());
            this.trajectoryZ = Mth.lerp((double)partialTick, (double)boss.zo, (double)boss.getZ());
            this.trajectoryDirX = -Mth.sin((float)yaw);
            this.trajectoryDirZ = Mth.cos((float)yaw);
            this.trajectoryEndTicks = Float.MAX_VALUE;
        }
        if (!surging && this.lastTell == DevourerHeadEntity.ChargeTell.SURGE) {
            this.trajectoryEndTicks = now;
        }
        this.lastTell = tell;
        this.drawTrajectory(buffer, matrix, now, centreX, centreY, radius, sin, cos, scale, size, opacity, originX, originZ);
        if (tell != DevourerHeadEntity.ChargeTell.LOCK) {
            return;
        }
        yaw = Mth.lerp((float)partialTick, (float)boss.yRotO, (float)boss.getYRot()) * ((float)Math.PI / 180);
        double worldX = -Mth.sin((float)yaw);
        double worldZ = Mth.cos((float)yaw);
        float forward = (float)(-worldX * (double)sin + worldZ * (double)cos);
        float right = (float)(-worldX * (double)cos - worldZ * (double)sin);
        float grow = Mth.clamp((float)((now - this.lockStartTicks) / 8.0f), (float)0.0f, (float)1.0f);
        float length = 60.0f * scale * grow;
        if (length < 0.5f) {
            return;
        }
        BossRadarOverlay.line(buffer, matrix, fromX, fromY, fromX + right * length, fromY - forward * length, 0.7f * size, 0.78f, 0.55f, 1.0f, (0.3f + 0.35f * grow) * opacity);
    }

    private void drawTrajectory(BufferBuilder buffer, Matrix4f matrix, float now, float centreX, float centreY, float radius, float sin, float cos, float scale, float size, float opacity, double originX, double originZ) {
        float faded;
        if (this.trajectoryDirX == 0.0 && this.trajectoryDirZ == 0.0) {
            return;
        }
        if (this.trajectoryEndTicks != Float.MAX_VALUE && now < this.trajectoryEndTicks - 30.0f) {
            this.trajectoryDirX = 0.0;
            this.trajectoryDirZ = 0.0;
            return;
        }
        float f = faded = now >= this.trajectoryEndTicks ? 1.0f - Mth.clamp((float)((now - this.trajectoryEndTicks) / 30.0f), (float)0.0f, (float)1.0f) : 1.0f;
        if (faded <= 0.0f) {
            this.trajectoryDirX = 0.0;
            this.trajectoryDirZ = 0.0;
            return;
        }
        float alpha = 0.95f * faded * opacity;
        float half = 1.4f * size;
        float limit = radius - half;
        float prevX = 0.0f;
        float prevY = 0.0f;
        boolean prevInside = false;
        for (int i = 0; i <= 24; ++i) {
            boolean inside;
            double along = 60.0 * ((double)i / 24.0);
            double dx = this.trajectoryX + this.trajectoryDirX * along - originX;
            double dz = this.trajectoryZ + this.trajectoryDirZ * along - originZ;
            float right = (float)(-dx * (double)cos - dz * (double)sin);
            float px = right * scale;
            float forward = (float)(-dx * (double)sin + dz * (double)cos);
            float py = -forward * scale;
            boolean bl = inside = Mth.sqrt((float)(px * px + py * py)) <= limit;
            if (inside && prevInside) {
                BossRadarOverlay.line(buffer, matrix, centreX + prevX, centreY + prevY, centreX + px, centreY + py, half, 1.0f, 0.93f, 0.98f, alpha);
            }
            prevX = px;
            prevY = py;
            prevInside = inside;
        }
    }

    private static void line(BufferBuilder buffer, Matrix4f matrix, float x0, float y0, float x1, float y1, float halfWidth, float r, float g, float b, float a) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = Mth.sqrt((float)(dx * dx + dy * dy));
        if (length < 1.0E-4f) {
            return;
        }
        float nx = -dy / length * halfWidth;
        float ny = dx / length * halfWidth;
        buffer.vertex(matrix, x0 + nx, y0 + ny, 0.0f).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1 + nx, y1 + ny, 0.0f).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1 - nx, y1 - ny, 0.0f).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x0 - nx, y0 - ny, 0.0f).color(r, g, b, a).endVertex();
    }

    private static void quad(BufferBuilder buffer, Matrix4f matrix, float x0, float y0, float x1, float y1, float r, float g, float b, float a) {
        buffer.vertex(matrix, x0, y1, 0.0f).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1, y1, 0.0f).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1, y0, 0.0f).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x0, y0, 0.0f).color(r, g, b, a).endVertex();
    }

    private static void ring(BufferBuilder buffer, Matrix4f matrix, float cx, float cy, float radius, float width, float r, float g, float b, float a) {
        float step = 0.17453294f;
        float inner = radius - width;
        for (int i = 0; i < 36; ++i) {
            float t0 = (float)i * step;
            float t1 = (float)(i + 1) * step;
            float c0 = Mth.cos((float)t0);
            float s0 = Mth.sin((float)t0);
            float c1 = Mth.cos((float)t1);
            float s1 = Mth.sin((float)t1);
            buffer.vertex(matrix, cx + c0 * inner, cy + s0 * inner, 0.0f).color(r, g, b, a).endVertex();
            buffer.vertex(matrix, cx + c1 * inner, cy + s1 * inner, 0.0f).color(r, g, b, a).endVertex();
            buffer.vertex(matrix, cx + c1 * radius, cy + s1 * radius, 0.0f).color(r, g, b, a).endVertex();
            buffer.vertex(matrix, cx + c0 * radius, cy + s0 * radius, 0.0f).color(r, g, b, a).endVertex();
        }
    }
}

