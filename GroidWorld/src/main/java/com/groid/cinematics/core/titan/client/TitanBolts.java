package com.groid.cinematics.core.titan.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * A titan's breath standing up out of the ground (Dagonzilla's pillars) or coming down out of the sky (Tremorzilla's bolts),
 * drawn with that titan's own beam: its mod's beam renderer, textures and end model ({@link Look}, registered by each titan's
 * client side, so nothing here needs either mod). Before it fires, the same beam as a short stub on the ground marks the spot,
 * its end model flaring as it grows. The server sends them ({@code CineNetwork.TitanBolt}) and does the damage itself.
 */
public final class TitanBolts {
    public static final int DAGON = 0, TREMOR = 1, DRAGON = 2;
    /** How long a bolt burns once it fires; it reaches full length in {@link #RISE} ticks and thins out over the last {@link #FADE}. */
    private static final float LIFE = 12, RISE = 3, FADE = 5;

    /** Draws the titan's beam along +Z from the pose's origin: {@code width} across, {@code length} long. */
    public interface Look {
        void draw(Entity by, PoseStack pose, MultiBufferSource source, float partial, float width, float length);
    }

    private record Bolt(int kind, int by, Vec3 at, long fire, int delay, float width, float height, boolean down) {}

    private static final Map<Integer, Look> LOOKS = new HashMap<>();
    private static final List<Bolt> BOLTS = new ArrayList<>();
    private static boolean registered;

    private TitanBolts() {}

    public static void look(int kind, Look look) {
        LOOKS.put(kind, look);
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(TitanBolts.class);
        }
    }

    /** From the server: a bolt of titan {@code by}'s breath at {@code at} (the ground), firing {@code delay} ticks from now. */
    public static void add(int kind, int by, double x, double y, double z, int delay, float width, float height, boolean down) {
        var level = Minecraft.getInstance().level;
        if (level == null || !LOOKS.containsKey(kind) || BOLTS.size() > 800) return;
        BOLTS.add(new Bolt(kind, by, new Vec3(x, y, z), level.getGameTime() + delay, Math.max(1, delay), width, height, down));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BOLTS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            BOLTS.clear();
            return;
        }
        float partial = event.getPartialTick();
        float now = mc.level.getGameTime() + partial;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        for (Iterator<Bolt> it = BOLTS.iterator(); it.hasNext(); ) {
            Bolt b = it.next();
            float t = now - b.fire;
            if (t >= LIFE) {
                it.remove();
                continue;
            }
            Entity by = mc.level.getEntity(b.by);
            Look look = LOOKS.get(b.kind);
            if (by == null || look == null) continue;
            if (t < 0) {
                // the mark: a stub of its beam on the ground, its end flaring wider as the moment comes
                float u = Mth.clamp(1F + t / b.delay, 0F, 1F);
                draw(look, by, pose, source, partial, cam, b.at, false, b.width * (0.25F + 0.45F * u), 1.6F + 0.6F * u);
                continue;
            }
            float rise = Math.min(1F, t / RISE), thin = t > LIFE - FADE ? 1F - (t - (LIFE - FADE)) / FADE : 1F;
            float width = Math.max(0.05F, b.width * thin);
            if (b.down) draw(look, by, pose, source, partial, cam, b.at.add(0, b.height, 0), true, width, b.height * rise);
            else draw(look, by, pose, source, partial, cam, b.at, false, width, b.height * rise);
        }
        source.endBatch();
    }

    /** The beam from {@code from}, straight up (or down), placed as the titans' renderers place theirs. */
    private static void draw(Look look, Entity by, PoseStack pose, MultiBufferSource source, float partial, Vec3 cam, Vec3 from, boolean down,
                             float width, float length) {
        if (length <= 0.05F) return;
        pose.pushPose();
        pose.translate(from.x - cam.x, from.y - cam.y, from.z - cam.z);
        // as Alex's Caves and Ben's Titans turn their beams onto the line: about Y, then X, then a quarter turn round it
        float xRot = down ? Mth.PI : 0F;
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.mulPose(Axis.XP.rotationDegrees((-Mth.HALF_PI + xRot) * Mth.RAD_TO_DEG));
        pose.mulPose(Axis.ZP.rotationDegrees(45F));
        look.draw(by, pose, source, partial, width, length);
        pose.popPose();
    }
}
