package com.groid.cinematics.compat.ydtwo.twisted.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
 * Draws {@link TwistedFx}: the Twisted Warden's fight, all of it textures and drawn light, no particles. Other mods' art first: Block
 * Factory's soul sprites, shockwaves and rings; Legendary Monsters' ground and ghostly souls; EEEAB's soul fire strips; Hadean Breathe's
 * floor cracks; the game's own sonic boom for its beams. Whatever is not installed falls back to the next, down to the sonic boom.
 */
public final class TwistedFxClient {
    private static final String BFB = "block_factorys_bosses", LEG = "legendary_monsters", EE = "eeeabsmobs", HAD = "hadean_breathe";
    private static final ResourceLocation BOOM0 = new ResourceLocation("textures/particle/sonic_boom_0.png");
    private static final ResourceLocation SHOCK = rl(BFB, "textures/particle/shockwave.png"), SHOCK_L = rl(BFB, "textures/particle/shockwave_large.png"),
            GLOW = rl(EE, "textures/particle/glow.png"), RADIAL = rl(EE, "textures/particle/radial_opacity_ring.png");
    private static final ResourceLocation[] RINGS = frames(BFB, "textures/particle/ring_", 1, 8), SOUL = frames(BFB, "textures/particle/soul_", 1, 16),
            GROUND = frames(LEG, "textures/particle/ground_soul_", 0, 3), GHOST = frames(LEG, "textures/particle/ghostly_soul_", 0, 11),
            FIRE = frames(EE, "textures/particle/strip_soul_fire_", 1, 12), BOOM = frames("minecraft", "textures/particle/sonic_boom_", 0, 15),
            CRACKS = {RINGS[2], RINGS[5], RINGS[7]};
    public static final int TEAL = 0x1890F0, PALE = 0x9CDCFF, DEEP = 0x0060C0;

    private record Fx(int kind, int entity, Vec3 a, Vec3 b, long start, int life, float size, long seed) {}

    private static final List<Fx> ALL = new ArrayList<>();
    private static final Map<ResourceLocation, Boolean> HAVE = new HashMap<>();
    private static boolean registered;

    private TwistedFxClient() {}

    private static ResourceLocation rl(String ns, String path) {
        return new ResourceLocation(ns, path);
    }

    private static ResourceLocation[] frames(String ns, String prefix, int from, int to) {
        ResourceLocation[] r = new ResourceLocation[to - from + 1];
        for (int i = from; i <= to; i++) r[i - from] = rl(ns, prefix + i + ".png");
        return r;
    }

    /** {@code want} if its mod is installed, else {@code instead}. */
    public static ResourceLocation have(ResourceLocation want, ResourceLocation instead) {
        return HAVE.computeIfAbsent(want, w -> Minecraft.getInstance().getResourceManager().getResource(w).isPresent()) ? want : instead;
    }

    /** Frame {@code k} (0 to 1) of an animation, or the sonic boom's. */
    public static ResourceLocation frame(ResourceLocation[] sheet, float k) {
        ResourceLocation f = sheet[Mth.clamp((int) (k * sheet.length), 0, sheet.length - 1)];
        return have(f, BOOM[Mth.clamp((int) (k * BOOM.length), 0, BOOM.length - 1)]);
    }

    public static void add(TwistedFx.Msg m) {
        var level = Minecraft.getInstance().level;
        if (level == null || ALL.size() > 500) return;
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(TwistedFxClient.class);
        }
        if (m.kind() == TwistedFx.ANIM) {
            TwistedPose.play(m.entity(), (int) m.size(), (int) m.bx());
            return;
        }
        if (m.kind() == TwistedFx.BEAM) ALL.removeIf(f -> f.kind == TwistedFx.BEAM && f.entity == m.entity() && m.entity() >= 0 && f.a.distanceToSqr(m.ax(), m.ay(), m.az()) < 0.25);
        ALL.add(new Fx(m.kind(), m.entity(), new Vec3(m.ax(), m.ay(), m.az()), new Vec3(m.bx(), m.by(), m.bz()), level.getGameTime(), Math.max(1, m.life()), m.size(), level.random.nextLong()));
    }

    // ------------------------------------------------------------------ drawing helpers (also the cutscene's)

    public static ResourceLocation crack(int i) {
        return CRACKS[Math.floorMod(i, CRACKS.length)];
    }

    public static ResourceLocation radial() {
        return RADIAL;
    }

    public static ResourceLocation shock() {
        return have(SHOCK_L, have(SHOCK, RADIAL));
    }

    public static ResourceLocation ghost(float k) {
        return frame(GHOST, k);
    }

    public static ResourceLocation soul(float k) {
        return frame(SOUL, k);
    }

    public static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** 0 right at the camera, 1 from {@code far} blocks out: what lands on you is not drawn over your eyes. */
    private static float away(Vec3 cam, Vec3 at, double far) {
        return (float) Mth.clamp((cam.distanceTo(at) - 0.8) / far, 0, 1);
    }

    private static int fade(int col, float k) {
        return ((int) (((col >>> 24) & 255) * k) << 24) | (col & 0xFFFFFF);
    }

    /** A flat textured square on the floor, turned by {@code rot}. */
    public static void decal(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 c, double r, double rot, int col) {
        if (((col >>> 24) & 255) < 2 || r <= 0.01) return;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Vec3[] p = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            double a = rot + Math.PI / 4 + i * Math.PI / 2;
            p[i] = c.add(Math.cos(a) * r * 1.41421, 0, Math.sin(a) * r * 1.41421);
        }
        Draw.quadUv(vc, pose, cam, p[0], p[1], p[2], p[3], col, 0, 0, 1, 1);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    /** A camera-facing sprite. */
    public static void flare(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 at, float r, float spin, int col) {
        col = fade(col, away(cam, at, r * 1.5 + 1));
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, r, spin, col);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    private static Vec3 side(Vec3 cam, Vec3 a, Vec3 b, double width) {
        Vec3 d = b.subtract(a), toCam = cam.subtract(a.add(b).scale(0.5));
        Vec3 s = d.cross(toCam);
        if (s.lengthSqr() < 1e-8) return null;
        return s.normalize().scale(width / 2);
    }

    /** A camera-facing textured strip a to b, v along its length. */
    public static void texRibbon(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, double width, int col, float u0, float v0, float u1, float v1) {
        Vec3 s = side(cam, a, b, width);
        if (s == null) return;
        Draw.quadUv(vc, pose, cam, a.subtract(s), a.add(s), b.add(s), b.subtract(s), col, u0, v0, u1, v1);
    }

    /** A camera-facing glow strip, {@code core} in the middle fading to {@code edge}. */
    public static void ribbon(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, double width, int core, int edge) {
        Vec3 s = side(cam, a, b, width);
        if (s == null) return;
        Draw.quad(vc, pose, cam, a.add(s), b.add(s), b, a, edge, edge, core, core);
        Draw.quad(vc, pose, cam, a, b, b.subtract(s), a.subtract(s), core, core, edge, edge);
    }

    // ------------------------------------------------------------------ the effects

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ALL.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            ALL.clear();
            return;
        }
        float now = mc.level.getGameTime() + event.getPartialTick();
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        for (Iterator<Fx> it = ALL.iterator(); it.hasNext(); ) {
            Fx f = it.next();
            float age = now - f.start;
            if (age >= f.life) {
                it.remove();
                continue;
            }
            if (age < 0) continue;
            float k = age / f.life;
            Entity e = f.entity >= 0 ? mc.level.getEntity(f.entity) : null;
            switch (f.kind) {
                case TwistedFx.RING -> ring(pose, buf, cam, f.a, f.size, k, f.seed);
                case TwistedFx.BURST -> burst(pose, buf, cam, f, k);
                                                                case TwistedFx.BEAM -> beam(pose, buf, cam, f, age, k);
                case TwistedFx.SPIKE -> spike(pose, buf, cam, f, age, k);
                case TwistedFx.CRACK -> {
                    float a = k < 0.15F ? k / 0.15F : 1F - Mth.clamp((k - 0.5F) / 0.5F, 0F, 1F);
                    for (int i = 0; i < 3; i++)
                        decal(pose, buf, cam, have(CRACKS[i], RADIAL), f.a.add(0, 0.05 + i * 0.004, 0), f.size * (0.7 + 0.3 * i) * Math.min(1F, 0.3F + k * 4), f.seed % 6 + i * 2.1, argb(a * 0.9F, i == 0 ? PALE : TEAL));
                }
                case TwistedFx.PULL -> pull(pose, buf, cam, f, age, k);
                case TwistedFx.CHARGE -> charge(pose, buf, cam, f, e, age, k);
                case TwistedFx.LOCK -> lock(pose, buf, camera, cam, f, e, age, k);
                default -> {}
            }
        }
    }

    private static void ring(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 at, float size, float k, long seed) {
        float r = 0.6F + (size - 0.6F) * (1F - (1F - k) * (1F - k));
        float a = 1F - k;
        decal(pose, buf, cam, have(SHOCK_L, RADIAL), at.add(0, 0.08, 0), r, 0, argb(0.9F * a, 0xCFEAFF));
        decal(pose, buf, cam, have(SHOCK, RADIAL), at.add(0, 0.09, 0), r * 0.9, seed % 5, argb(0.8F * a, TEAL));
        decal(pose, buf, cam, frame(RINGS, k), at.add(0, 0.1, 0), r * 0.97, 0, argb(0.6F * a, PALE));
    }

    private static void burst(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float k) {
        flare(pose, buf, cam, frame(SOUL, k), f.a, f.size * 0.7F, (float) (f.seed % 6), argb(1F, 0xCFEAFF));
        flare(pose, buf, cam, have(GLOW, BOOM0), f.a, f.size * (0.6F + k), 0F, argb(0.6F * (1F - k), TEAL));
        flare(pose, buf, cam, frame(GHOST, k), f.a.add(0, f.size * 0.2F * k, 0), f.size * 0.5F, 0F, argb(0.8F * (1F - k), PALE));
    }

    /** The game's sonic boom stretched down it, glow round it, a sprite where it leaves and where it lands. */
    private static void beam(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float age, float k) {
        float fade = 1F - k * k;
        ResourceLocation tex = frame(BOOM, Math.min(1F, age / Math.max(1, f.life)));
        VertexConsumer g = buf.getBuffer(CineRenderTypes.glow());
        ribbon(g, pose, cam, f.a, f.b, f.size * 0.9, argb(0.5F * fade, TEAL), argb(0F, DEEP));
        ribbon(g, pose, cam, f.a, f.b, f.size * 0.35, argb(0.9F * fade, PALE), argb(0.3F * fade, TEAL));
        buf.endBatch(CineRenderTypes.glow());
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        float len = (float) f.a.distanceTo(f.b);
        int segs = Math.max(1, (int) (len / (f.size * 1.6)));
        for (int i = 0; i < segs; i++) {
            Vec3 s0 = f.a.lerp(f.b, i / (double) segs), s1 = f.a.lerp(f.b, (i + 1) / (double) segs);
            texRibbon(vc, pose, cam, s0, s1, f.size * 1.5, argb(fade, 0xFFFFFF), 0, 0, 1, 1);
        }
        buf.endBatch(CineRenderTypes.additive(tex));
        flare(pose, buf, cam, tex, f.b, f.size * 1.6F, age, argb(fade, PALE));
        flare(pose, buf, cam, have(GLOW, tex), f.a, f.size * 1.4F, 0F, argb(0.6F * fade, TEAL));
    }

    /** A column of souls out of the floor: EEEAB's soul fire strip standing up, a ring at its foot, a sprite at its head. */
    private static void spike(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float age, float k) {
        float rise = Math.min(1F, age / 3F), a = 1F - Mth.clamp((k - 0.5F) / 0.5F, 0F, 1F);
        Vec3 base = f.a, top = f.a.add(0, f.size * rise, 0);
        ResourceLocation tex = frame(FIRE, k);
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        texRibbon(vc, pose, cam, base, top, f.size * 0.5, argb(away(cam, base.add(0, f.size / 2, 0), 2.5F) * a, PALE), 0, 1, 1, 0);
        buf.endBatch(CineRenderTypes.additive(tex));
        decal(pose, buf, cam, have(SHOCK, RADIAL), base.add(0, 0.08, 0), 0.5 + 2.2 * k, 0, argb(0.9F * a, TEAL));
        flare(pose, buf, cam, frame(GROUND, k), base.add(0, 0.5, 0), 2.4F * (1F - k * 0.5F), 0F, argb(0.8F * a, 0xCFEAFF));
        flare(pose, buf, cam, frame(SOUL, k), top, 1.4F * a, age * 0.2F, argb(0.8F * a, PALE));
    }

    /** Souls spiralling in to the maw from all round, rings falling in on it. */
    private static void pull(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float age, float k) {
        RandomSource r = RandomSource.create(f.seed);
        float in = Math.min(1F, age / 6F) * (1F - Mth.clamp((k - 0.9F) / 0.1F, 0F, 1F));
        for (int i = 0; i < 36; i++) {
            float u = (r.nextFloat() + age * (0.025F + 0.03F * k)) % 1F;
            double ang = r.nextDouble() * Math.PI * 2 + u * 5, rad = f.size * (1F - u) * (0.4 + 0.6 * r.nextDouble()), h = (r.nextDouble() - 0.3) * 6 * (1 - u);
            Vec3 p = f.a.add(Math.cos(ang) * rad, h - 2.5 * (1 - u), Math.sin(ang) * rad);
            flare(pose, buf, cam, frame(GHOST, (u * 3F + i * 0.1F) % 1F), p, 0.5F + 0.8F * u, (float) ang, argb(0.8F * u * in, i % 3 == 0 ? PALE : TEAL));
        }
        for (int i = 0; i < 3; i++) {
            float u = (age * 0.05F + i / 3F) % 1F;
            flare(pose, buf, cam, frame(RINGS, u), f.a, f.size * (1F - u) * 0.35F, age * 0.04F + i, argb(0.6F * u * in, TEAL));
        }
    }

    /** Power gathering at the maw (on the entity at b's offset: forward, up, right). */
    private static void charge(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, Entity e, float age, float k) {
        Vec3 at = f.a;
        if (e != null) {
            float yaw = e instanceof LivingEntity l ? Mth.lerp(Minecraft.getInstance().getFrameTime(), l.yBodyRotO, l.yBodyRot) : e.getYRot();
            Vec3 fwd = Vec3.directionFromRotation(0, yaw), right = new Vec3(-fwd.z, 0, fwd.x);
            at = e.getPosition(Minecraft.getInstance().getFrameTime()).add(fwd.scale(f.b.x)).add(0, f.b.y, 0).add(right.scale(f.b.z));
        }
        float s = f.size * (0.3F + 0.9F * k);
        flare(pose, buf, cam, frame(SOUL, k), at, s, age * 0.1F, argb(1F, 0xCFEAFF));
        flare(pose, buf, cam, have(GLOW, BOOM0), at, s * 2.6F, 0F, argb(0.5F, TEAL));
        RandomSource r = RandomSource.create(f.seed + (long) (age / 2) * 71);
        for (int i = 0; i < 3 + (int) (5 * k); i++) {
            Vec3 from = at.add((r.nextDouble() - 0.5) * 9, (r.nextDouble() - 0.5) * 6, (r.nextDouble() - 0.5) * 9);
            flare(pose, buf, cam, frame(GHOST, r.nextFloat()), from.lerp(at, 0.5 * k), 0.6F, 0F, argb(0.7F, PALE));
        }
    }

    /** A ring turning under them and four brackets closing. */
    private static void lock(PoseStack pose, MultiBufferSource.BufferSource buf, Camera camera, Vec3 cam, Fx f, Entity e, float age, float k) {
        if (e == null) return;
        Vec3 feet = e.getPosition(Minecraft.getInstance().getFrameTime());
        float a = Math.min(1F, age / 3F) * Math.min(1F, (f.life - age) / 3F);
        if (e == Minecraft.getInstance().getCameraEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        var l = camera.getLeftVector();
        var u = camera.getUpVector();
        Vec3 left = new Vec3(l.x(), l.y(), l.z()), up = new Vec3(u.x(), u.y(), u.z()), c = feet.add(0, e.getBbHeight() * 0.5, 0);
        double half = e.getBbHeight() * 0.75 * (1.6 - 0.6 * k), arm = half * 0.35;
        int col = argb(a, k > 0.7F ? PALE : TEAL);
        VertexConsumer g = buf.getBuffer(CineRenderTypes.glow());
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                Vec3 corner = c.add(left.scale(sx * half)).add(up.scale(sy * half));
                ribbon(g, pose, cam, corner, corner.subtract(left.scale(sx * arm)), 0.09, col, col);
                ribbon(g, pose, cam, corner, corner.subtract(up.scale(sy * arm)), 0.09, col, col);
            }
        }
        buf.endBatch(CineRenderTypes.glow());
    }
}
