package com.groid.cinematics.compat.eeeab.realm.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.compat.eeeab.realm.RealmFx;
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
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Draws {@link RealmFx}: the Realm Warden's electricity, all of it textures and drawn light, no particles. Its own mod's art first
 * (EEEAB's guardian laser sheet, surge columns, volt explosions, rings, flares, guardian sparks); Cataclysm's lightning storm and
 * lightning explosion sprites and Legendary Monsters' lightning when those mods are there, EEEAB's otherwise. Bolts are jagged
 * camera-facing ribbons re-struck every two ticks, branching, a white core in a cyan sheath with the lightning sprites along them.
 * Overloaded ({@link RealmFx#RED}) it is all red, and has three more: the gathering star, the supernova, the geysers out of the floor
 * ({@link RealmArt}'s art: Alex's Caves' tectonic beam, Legendary Monsters' red soul explosions, Hadean Breathe's cracks, the coral bolts).
 */
public final class RealmFxClient {
    private static final String E = "eeeabsmobs";
    private static final ResourceLocation LASER = rl(E, "textures/entity/effect/guardian_laser.png"), RING = rl(E, "textures/particle/big_ring.png"),
            THUMP = rl(E, "textures/particle/thump_ring.png"), GLOW = rl(E, "textures/particle/glow.png"), STAR = rl(E, "textures/particle/cross_flash.png"),
            RADIAL = rl(E, "textures/particle/radial_opacity_ring.png");
    private static final ResourceLocation[] SURGE = frames(E, "textures/particle/surge_", 1, 11), VOLT = frames(E, "textures/particle/volt_explosion_", 2, 12),
            SPARK = {rl(E, "textures/particle/guardian_spark_1.png"), rl(E, "textures/particle/guardian_spark_2.png"), rl(E, "textures/particle/guardian_spark_3.png"),
                    rl(E, "textures/particle/guardian_spark_4.png"), rl(E, "textures/particle/guardian_spark_6.png"), rl(E, "textures/particle/guardian_spark_8.png")};
    private static final ResourceLocation[] STORM = frames("cataclysm", "textures/particle/lightning_storm_", 0, 7),
            BLAST = frames("cataclysm", "textures/particle/lightning_explosion_", 0, 7), ZAP = frames("cataclysm", "textures/particle/lightning_zap_", 0, 6),
            ECLIPSE = frames("legendary_monsters", "textures/particle/eclipse_bolt_", 0, 8);
    public static final int CYAN = 0x7FE8FF, PALE = 0xE6FCFF, DEEP = 0x2E9CFF, HOT = 0xFFF2C8, FLAME = 0xFFA040;
    /** The colours drawn now: the waking's blue, or the overload's red ({@link #palette}). */
    private static int cyan = CYAN, pale = PALE, deep = DEEP;
    private static boolean red;

    private record Fx(int kind, int entity, Vec3 a, Vec3 b, long start, int life, float size, long seed) {}

    private static final List<Fx> ALL = new ArrayList<>();
    private static final Map<ResourceLocation, Boolean> HAVE = new HashMap<>();
    private static boolean registered;

    private RealmFxClient() {}

    private static ResourceLocation rl(String ns, String path) {
        return new ResourceLocation(ns, path);
    }

    private static ResourceLocation[] frames(String ns, String prefix, int from, int to) {
        ResourceLocation[] r = new ResourceLocation[to - from + 1];
        for (int i = from; i <= to; i++) r[i - from] = rl(ns, prefix + i + ".png");
        return r;
    }

    /** {@code want} if its mod is installed, else {@code instead}. */
    private static ResourceLocation have(ResourceLocation want, ResourceLocation instead) {
        return HAVE.computeIfAbsent(want, w -> Minecraft.getInstance().getResourceManager().getResource(w).isPresent()) ? want : instead;
    }

    /** Draw in the overload's red (or back to blue): also for the cutscenes, set before and reset after. */
    public static void palette(boolean overload) {
        red = overload;
        cyan = overload ? RealmArt.RED : CYAN;
        pale = overload ? RealmArt.ROSE : PALE;
        deep = overload ? RealmArt.BLOOD : DEEP;
    }

    public static void add(RealmFx.Msg m) {
        var level = Minecraft.getInstance().level;
        if (level == null || ALL.size() > 600) return;
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(RealmFxClient.class);
        }
        if ((m.kind() & ~RealmFx.RED) == RealmFx.ANIM) {
            RealmPose.play(m.entity(), (int) m.size(), (int) m.bx());
            return;
        }
        // a beam re-sent each tick replaces the last one of the same caster
        if ((m.kind() & ~RealmFx.RED) == RealmFx.BEAM) ALL.removeIf(f -> (f.kind & ~RealmFx.RED) == RealmFx.BEAM && f.entity == m.entity() && m.entity() >= 0);
        ALL.add(new Fx(m.kind(), m.entity(), new Vec3(m.ax(), m.ay(), m.az()), new Vec3(m.bx(), m.by(), m.bz()), level.getGameTime(), Math.max(1, m.life()), m.size(),
                level.random.nextLong()));
    }

    /** Also used by the cutscene: the same art, drawn straight. */
    public static void bolt(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 a, Vec3 b, float width, long seed, float alpha, boolean branches) {
        RandomSource r = RandomSource.create(seed);
        List<Vec3[]> segs = new ArrayList<>();
        jag(r, a, b, Math.max(4, (int) (a.distanceTo(b) / 1.1)), 0.18 * a.distanceTo(b) / 6 + 0.25, segs);
        if (branches) {
            int n = 1 + r.nextInt(3);
            for (int i = 0; i < n && !segs.isEmpty(); i++) {
                Vec3 from = segs.get(r.nextInt(segs.size()))[1];
                Vec3 dir = b.subtract(a).normalize().scale(1.2 + r.nextDouble() * 2).add((r.nextDouble() - 0.5) * 2.5, (r.nextDouble() - 0.5) * 2.5, (r.nextDouble() - 0.5) * 2.5);
                jag(r, from, from.add(dir), 3, 0.35, segs);
            }
        }
        alpha *= Math.min(away(cam, a, 1.5), away(cam, b, 1.5)) * 0.85F + 0.15F;
        VertexConsumer g = buf.getBuffer(CineRenderTypes.glow());
        for (Vec3[] s : segs) {
            ribbon(g, pose, cam, s[0], s[1], width * 2.4F, argb(0.28F * alpha, deep), argb(0F, deep));
            ribbon(g, pose, cam, s[0], s[1], width * 1.1F, argb(0.7F * alpha, cyan), argb(0F, cyan));
            ribbon(g, pose, cam, s[0], s[1], width * 0.35F, argb(alpha, pale), argb(0.6F * alpha, pale));
        }
        buf.endBatch(CineRenderTypes.glow());
        // the lightning sprites laid along it
        ResourceLocation tex = have(STORM[(int) (seed & 7)], SPARK[(int) (seed % SPARK.length + SPARK.length) % SPARK.length]);
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        for (Vec3[] s : segs) {
            float near = Math.min(away(cam, s[0], 3), away(cam, s[1], 3));
            if (near > 0.05F) texRibbon(vc, pose, cam, s[0], s[1], width * 3F, argb(0.9F * alpha * near, cyan), 0, 0, 1, 1);
        }
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    private static void jag(RandomSource r, Vec3 a, Vec3 b, int n, double amp, List<Vec3[]> out) {
        Vec3 d = b.subtract(a);
        Vec3 up = Math.abs(d.normalize().y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 p1 = d.cross(up).normalize(), p2 = d.cross(p1).normalize();
        Vec3 prev = a;
        for (int i = 1; i <= n; i++) {
            Vec3 q = a.add(d.scale(i / (double) n));
            if (i < n) q = q.add(p1.scale((r.nextDouble() - 0.5) * 2 * amp)).add(p2.scale((r.nextDouble() - 0.5) * 2 * amp));
            out.add(new Vec3[]{prev, q});
            prev = q;
        }
    }

    private static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** A camera-facing strip a to b, {@code width} across, centre colour {@code core} fading to {@code edge}. */
    public static void ribbon(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, double width, int core, int edge) {
        Vec3 side = side(cam, a, b, width);
        if (side == null) return;
        Draw.quad(vc, pose, cam, a.add(side), b.add(side), b, a, edge, edge, core, core);
        Draw.quad(vc, pose, cam, a, b, b.subtract(side), a.subtract(side), core, core, edge, edge);
    }

    /** A camera-facing textured strip, u across its width. */
    private static void texRibbon(VertexConsumer vc, PoseStack pose, Vec3 cam, Vec3 a, Vec3 b, double width, int col, float u0, float v0, float u1, float v1) {
        Vec3 side = side(cam, a, b, width);
        if (side == null) return;
        Draw.quadUv(vc, pose, cam, a.subtract(side), a.add(side), b.add(side), b.subtract(side), col, u0, v0, u1, v1);
    }

    private static Vec3 side(Vec3 cam, Vec3 a, Vec3 b, double width) {
        Vec3 d = b.subtract(a), toCam = cam.subtract(a.add(b).scale(0.5));
        Vec3 s = d.cross(toCam);
        if (s.lengthSqr() < 1e-8) return null;
        return s.normalize().scale(width / 2);
    }

    /** A camera-facing square with a sub-rectangle of its texture. */
    private static void sprite(VertexConsumer vc, PoseStack pose, Camera camera, Vec3 cam, Vec3 at, float r, int col, float u0, float v0, float u1, float v1) {
        Vector3f l = camera.getLeftVector(), u = camera.getUpVector();
        Vec3 left = new Vec3(l.x(), l.y(), l.z()).scale(r), up = new Vec3(u.x(), u.y(), u.z()).scale(r);
        Draw.quadUv(vc, pose, cam, at.add(left).subtract(up), at.subtract(left).subtract(up), at.subtract(left).add(up), at.add(left).add(up), col, u0, v1, u1, v0);
    }

    private static void decal(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 c, double r, double rot, int col) {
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

    /** 0 right at the camera, 1 from {@code far} blocks out: what lands on you is not drawn over your eyes. */
    private static float away(Vec3 cam, Vec3 at, double far) {
        return (float) Mth.clamp((cam.distanceTo(at) - 0.8) / far, 0, 1);
    }

    private static int fade(int col, float k) {
        return ((int) (((col >>> 24) & 255) * k) << 24) | (col & 0xFFFFFF);
    }

    private static void flare(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, ResourceLocation tex, Vec3 at, float r, float spin, int col) {
        col = fade(col, away(cam, at, r * 1.5 + 1));
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, r, spin, col);
        buf.endBatch(CineRenderTypes.additive(tex));
    }

    // ------------------------------------------------------------------ drawing

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ALL.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            ALL.clear();
            return;
        }
        float partial = event.getPartialTick();
        float now = mc.level.getGameTime() + partial;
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
            palette((f.kind & RealmFx.RED) != 0);
            switch (f.kind & ~RealmFx.RED) {
                case RealmFx.BOLT -> {
                    float a = age < 2 ? 1F : 1F - Mth.clamp((k - 0.4F) / 0.6F, 0F, 1F);
                    bolt(pose, buf, cam, f.a, f.b, f.size, f.seed + (long) (age / 2) * 31, a, true);
                    flare(pose, buf, cam, GLOW, f.b, 1.2F * f.size * 6, 0F, argb(0.5F * a, cyan));
                }
                case RealmFx.BEAM -> beam(pose, buf, camera, cam, f, age);
                case RealmFx.RING -> {
                    float r = 0.6F + (f.size - 0.6F) * (1F - (1F - k) * (1F - k));
                    float a = 1F - k;
                    decal(pose, buf, cam, RING, f.a.add(0, 0.08, 0), r, 0, argb(0.9F * a, cyan));
                    decal(pose, buf, cam, THUMP, f.a.add(0, 0.09, 0), r * 0.92, age * 0.05, argb(0.6F * a, pale));
                }
                case RealmFx.BURST -> {
                    if (red) {
                        // the overload's: Legendary Monsters' red soul explosion
                        flare(pose, buf, cam, RealmArt.have(RealmArt.frame(RealmArt.SOUL_RED, k), GLOW), f.a, f.size * 0.7F, (float) (f.seed % 6), argb(1F, 0xFFFFFF));
                        flare(pose, buf, cam, have(BLAST[Math.min(BLAST.length - 1, (int) (k * BLAST.length))], GLOW), f.a, f.size * 0.5F, 0F, argb(0.9F * (1F - k), cyan));
                        flare(pose, buf, cam, GLOW, f.a, f.size * (0.6F + k), 0F, argb(0.7F * (1F - k), cyan));
                        flare(pose, buf, cam, STAR, f.a, f.size * 0.9F * (1F - k), k * 2, argb(0.9F * (1F - k), pale));
                        break;
                    }
                    ResourceLocation v = VOLT[Math.min(VOLT.length - 1, (int) (k * VOLT.length))];
                    flare(pose, buf, cam, v, f.a, f.size * 0.6F, (float) (f.seed % 6), argb(1F, 0xFFFFFF));
                    ResourceLocation bl = have(BLAST[Math.min(BLAST.length - 1, (int) (k * BLAST.length))], v);
                    flare(pose, buf, cam, bl, f.a, f.size * 0.5F, 0F, argb(0.9F * (1F - k), cyan));
                    flare(pose, buf, cam, GLOW, f.a, f.size * (0.6F + k), 0F, argb(0.7F * (1F - k), cyan));
                    flare(pose, buf, cam, STAR, f.a, f.size * 0.9F * (1F - k), k * 2, argb(0.9F * (1F - k), pale));
                }
                case RealmFx.LANE -> lane(pose, buf, cam, f, age, k);
                case RealmFx.DISC -> {
                    float pulse = 0.6F + 0.4F * Mth.sin(age * (0.5F + 1.2F * k));
                    decal(pose, buf, cam, RADIAL, f.a.add(0, 0.06, 0), f.size, 0, argb(0.35F * k * pulse, cyan));
                    decal(pose, buf, cam, RING, f.a.add(0, 0.07, 0), f.size * (1.25F - 0.25F * k), age * 0.03, argb(0.85F * pulse, k > 0.75F ? pale : cyan));
                    decal(pose, buf, cam, RING, f.a.add(0, 0.075, 0), f.size * (1F - 0.85F * k), 0, argb(0.7F, pale));
                }
                case RealmFx.CHARGE -> charge(pose, buf, camera, cam, f, e, age, k);
                case RealmFx.ARCS -> {
                    if (e == null) break;
                    float a = Math.min(1F, (1F - k) * 3F);
                    RandomSource r = RandomSource.create(f.seed + (long) (age / 2) * 977);
                    int n = 2 + (int) (f.size * 4);
                    double w = e.getBbWidth() * 0.6, h = e.getBbHeight();
                    Vec3 p = e.getPosition(partial);
                    for (int i = 0; i < n; i++) {
                        Vec3 s = p.add((r.nextDouble() - 0.5) * 2 * w, r.nextDouble() * h, (r.nextDouble() - 0.5) * 2 * w);
                        Vec3 t = s.add((r.nextDouble() - 0.5) * 2.2, (r.nextDouble() - 0.5) * 2.2, (r.nextDouble() - 0.5) * 2.2);
                        bolt(pose, buf, cam, s, t, 0.07F, r.nextLong(), a, false);
                    }
                }
                case RealmFx.LOCK -> lock(pose, buf, camera, cam, f, e, age, k, partial);
                case RealmFx.THRUST -> thrust(pose, buf, cam, e, f, age, k, partial);
                case RealmFx.STRIKE -> {
                    if (red) {
                        // the overload's: red power out of the floor, a red bolt down into it
                        float a = 1F - k;
                        RealmArt.geyser(pose, buf, cam, f.a, f.size * (k < 0.15F ? k / 0.15F : 1F), a, age, f.seed, true);
                        bolt(pose, buf, cam, f.a.add(0, f.size + 5, 0), f.a, 0.12F, f.seed + (long) age, a, false);
                        decal(pose, buf, cam, RealmArt.have(RealmArt.PULSE, RING), f.a.add(0, 0.08, 0), 0.5 + 2.4 * k, 0, argb(0.9F * a, 0xFFFFFF));
                        break;
                    }
                    ResourceLocation tex = SURGE[Math.min(SURGE.length - 1, (int) (k * SURGE.length))];
                    Vec3 base = f.a, top = f.a.add(0, f.size, 0);
                    VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(tex));
                    texRibbon(vc, pose, cam, base, top, f.size * 0.45, argb(away(cam, base.add(0, f.size / 2, 0), 2.5F), pale), 0, 1, 1, 0);
                    buf.endBatch(CineRenderTypes.additive(tex));
                    bolt(pose, buf, cam, top.add(0, 6, 0), base, 0.12F, f.seed + (long) age, 1F - k, false);
                    decal(pose, buf, cam, RING, base.add(0, 0.08, 0), 0.5 + 2.2 * k, 0, argb(0.9F * (1F - k), cyan));
                    flare(pose, buf, cam, GLOW, base.add(0, 0.3, 0), 2.2F * (1F - k), 0F, argb(0.6F * (1F - k), cyan));
                }
                case RealmFx.STAR -> star(pose, buf, cam, f, e, age, k, partial);
                case RealmFx.SUPERNOVA -> supernova(pose, buf, cam, f, age, k);
                case RealmFx.GEYSER -> geyser(pose, buf, cam, f, age);
                default -> {}
            }
        }
        palette(false);
    }

    /** A red star gathering: a white-hot core in a red corona, rings falling in on it, lightning reaching in from all round. */
    private static void star(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, Entity e, float age, float k, float partial) {
        Vec3 at = e != null ? onBody(e, f.b, partial) : f.a;
        float grow = 0.25F + 0.75F * k * k;
        float r = f.size * grow, pulse = 0.9F + 0.1F * Mth.sin(age * (0.8F + 2F * k));
        flare(pose, buf, cam, GLOW, at, r * 2.6F * pulse, 0F, argb(0.55F, RealmArt.BLOOD));
        flare(pose, buf, cam, GLOW, at, r * 1.4F * pulse, 0F, argb(0.85F, RealmArt.RED));
        flare(pose, buf, cam, RealmArt.have(RealmArt.BFB_LIGHT, GLOW), at, r * 0.9F, 0F, argb(1F, 0xFFF0E8));
        flare(pose, buf, cam, RealmArt.have(RealmArt.BFB_STAR, STAR), at, r * 2.2F, age * 0.05F, argb(0.8F, RealmArt.ROSE));
        flare(pose, buf, cam, STAR, at, r * 3.2F * (0.6F + 0.4F * k), -age * 0.03F, argb(0.5F, RealmArt.RED));
        // rings falling in on it, faster as it nears
        for (int i = 0; i < 3; i++) {
            float u = ((age * (0.04F + 0.08F * k)) + i / 3F) % 1F;
            flare(pose, buf, cam, RealmArt.have(RealmArt.PULSE, RING), at, r * (4.5F - 3.5F * u), i, argb(0.8F * u, 0xFFFFFF));
        }
        RandomSource rs = RandomSource.create(f.seed + (long) (age / 2) * 71);
        for (int i = 0; i < 2 + (int) (5 * k); i++) {
            Vec3 from = at.add((rs.nextDouble() - 0.5) * 9 * (1 - 0.4 * k), (rs.nextDouble() - 0.5) * 7, (rs.nextDouble() - 0.5) * 9 * (1 - 0.4 * k));
            bolt(pose, buf, cam, from, at, 0.07F, rs.nextLong(), 0.85F, false);
        }
        // a red pool of light on the floor under it, closing
        Vec3 floor = new Vec3(at.x, f.a.y, at.z);
        if (e != null) floor = new Vec3(at.x, e.getY() + 0.06, at.z);
        decal(pose, buf, cam, RADIAL, floor.add(0, 0.06, 0), r * 3, 0, argb(0.45F * k, RealmArt.RED));
    }

    /** The star bursting: a white flash going red, a dome of light thrown up, red rings racing out across the floor, lightning outward. */
    private static void supernova(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float age, float k) {
        float out = 1F - (1F - k) * (1F - k) * (1F - k);
        float a = 1F - k;
        Vec3 floor = f.a;
        flare(pose, buf, cam, RealmArt.have(RealmArt.BFB_LIGHT, GLOW), floor.add(0, 2, 0), Math.min(4F, f.size * (0.2F + 0.3F * out)), 0F, argb(a * a, 0xFFFFFF));
        flare(pose, buf, cam, GLOW, floor.add(0, 2, 0), Math.min(6F, f.size * (0.3F + 0.4F * out)), 0F, argb(0.5F * a, RealmArt.RED));
        flare(pose, buf, cam, RealmArt.have(RealmArt.frame(RealmArt.SOUL_RED, k), GLOW), floor.add(0, 2.5, 0), Math.min(5F, f.size * 0.4F), 0F, argb(1F, 0xFFFFFF));
        RealmArt.dome(pose, buf, cam, floor, f.size * out, argb(0.4F * a, RealmArt.ROSE));
        RealmArt.dome(pose, buf, cam, floor, f.size * out * 0.7, argb(0.3F * a, RealmArt.RED));
        decal(pose, buf, cam, RealmArt.have(RealmArt.PULSE, RING), floor.add(0, 0.08, 0), f.size * out, age * 0.02, argb(0.95F * a, 0xFFFFFF));
        decal(pose, buf, cam, RING, floor.add(0, 0.09, 0), f.size * out * 0.85, 0, argb(0.8F * a, RealmArt.RED));
        decal(pose, buf, cam, THUMP, floor.add(0, 0.1, 0), f.size * Math.min(1F, out * 1.3F), 0, argb(0.6F * a, RealmArt.ROSE));
        decal(pose, buf, cam, RealmArt.have(RealmArt.CRACK, RADIAL), floor.add(0, 0.05, 0), Math.min(f.size * 0.6, 8), f.seed % 6, argb(Math.min(1F, 3 * a), 0xFFFFFF));
        if (age < 10) {
            RandomSource rs = RandomSource.create(f.seed + (long) (age / 2) * 5);
            for (int i = 0; i < 8; i++) {
                double ang = rs.nextDouble() * Math.PI * 2;
                Vec3 to = floor.add(Math.cos(ang) * f.size * out, 0.3 + rs.nextDouble() * 3, Math.sin(ang) * f.size * out);
                bolt(pose, buf, cam, floor.add(0, 1.5, 0), to, 0.14F, rs.nextLong(), 1F - age / 10F, true);
            }
        }
    }

    /** Power out of the floor: Hadean Breathe's crack glowing red for its warning, then the coral bolt erupting. */
    private static void geyser(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float age) {
        float warn = (float) f.b.x;
        Vec3 at = f.a.add(0, 0.06, 0);
        if (age < warn) {
            float u = age / Math.max(1F, warn);
            float pulse = 0.6F + 0.4F * Mth.sin(age * (0.6F + 1.6F * u));
            decal(pose, buf, cam, RealmArt.have(RealmArt.CRACK, RADIAL), at, 0.8 + 0.6 * u, f.seed % 6, argb((0.5F + 0.5F * u) * pulse, 0xFFFFFF));
            decal(pose, buf, cam, RealmArt.have(RealmArt.CRACK, RADIAL), at.add(0, 0.005, 0), 0.8 + 0.6 * u, f.seed % 6, argb(0.6F * u * pulse, cyan));
            decal(pose, buf, cam, GLOW, at.add(0, 0.01, 0), 1.2 + 0.5 * u, 0, argb(0.3F * u, cyan));
            return;
        }
        float t = age - warn, life = Math.max(1F, f.life - warn);
        float rise = Math.min(1F, t / 3F), a = 1F - Mth.clamp((t / life - 0.55F) / 0.45F, 0F, 1F);
        RealmArt.geyser(pose, buf, cam, f.a, f.size * rise, a, age, f.seed, red);
        decal(pose, buf, cam, RealmArt.have(RealmArt.CRACK, RADIAL), at, 1.6, f.seed % 6, argb(a, 0xFFFFFF));
        if (t < 8) {
            float b = 1F - t / 8F;
            decal(pose, buf, cam, RealmArt.have(RealmArt.PULSE, RING), at.add(0, 0.02, 0), 0.6 + 2.2 * (1F - b), 0, argb(b, 0xFFFFFF));
            flare(pose, buf, cam, RealmArt.have(RealmArt.frame(RealmArt.PILLAR_RED, t / 8F), GLOW), f.a.add(0, f.size * 0.45, 0), f.size * 0.55F, 0F, argb(b, 0xFFFFFF));
        }
    }

    /** The guardian laser's sheet: a flare where it leaves and where it lands, the beam's profile between, and lightning wound round it. */
    private static void beam(PoseStack pose, MultiBufferSource.BufferSource buf, Camera camera, Vec3 cam, Fx f, float age) {
        int frame = Mth.clamp((int) (age * 2) + 4, 0, 5);
        float fade = age < f.life - 1 ? 1F : 1F - (age - (f.life - 1));
        if (red) {
            // the overload's: Alex's Caves' tectonic beam, red-hot, in place of the guardian laser
            ResourceLocation in = RealmArt.have(RealmArt.BEAM_RED, LASER);
            VertexConsumer rc = buf.getBuffer(CineRenderTypes.additive(in));
            float sc = -age * 0.25F;
            texRibbon(rc, pose, cam, f.a, f.b, f.size * 1.1, argb(fade, 0xFF6050), 0F, sc, 1F, sc + (float) f.a.distanceTo(f.b) / 3F);
            texRibbon(rc, pose, cam, f.a, f.b, f.size * 0.5, argb(fade, 0xFFFFFF), 0F, sc, 1F, sc + (float) f.a.distanceTo(f.b) / 3F);
            buf.endBatch(CineRenderTypes.additive(in));
            long tick = (long) age;
            bolt(pose, buf, cam, f.a, f.b, 0.1F * f.size, f.seed + tick * 13, fade, false);
            flare(pose, buf, cam, have(ZAP[(int) (tick % ZAP.length)], GLOW), f.b, f.size * 1.3F, (float) (tick % 4) * 1.57F, argb(fade, pale));
            flare(pose, buf, cam, GLOW, f.b, f.size * 2.6F, 0F, argb(0.5F * fade, cyan));
            flare(pose, buf, cam, GLOW, f.a, f.size * 1.8F, 0F, argb(0.7F * fade, cyan));
            return;
        }
        VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(LASER));
        float v = 0.5F + 0.03125F * 4;
        texRibbon(vc, pose, cam, f.a, f.b, f.size, argb(fade, 0xFFFFFF), 0F, v, 0.078125F, v + 0.03125F);
        texRibbon(vc, pose, cam, f.a, f.b, f.size * 0.55, argb(fade, 0xFFFFFF), 0F, v, 0.078125F, v + 0.03125F);
        float u0 = 0.0625F * frame;
        sprite(vc, pose, camera, cam, f.a, f.size * 1.1F, argb(fade, 0xFFFFFF), u0, 0F, u0 + 0.0625F, 0.5F);
        sprite(vc, pose, camera, cam, f.b, f.size * 1.4F, argb(fade, 0xFFFFFF), u0, 0F, u0 + 0.0625F, 0.5F);
        buf.endBatch(CineRenderTypes.additive(LASER));
        long tick = (long) age;
        bolt(pose, buf, cam, f.a, f.b, 0.1F * f.size, f.seed + tick * 13, fade, false);
        bolt(pose, buf, cam, f.a, f.b, 0.06F * f.size, f.seed + tick * 29 + 7, 0.8F * fade, false);
        ResourceLocation hit = have(ZAP[(int) (tick % ZAP.length)], SPARK[(int) (tick % SPARK.length)]);
        flare(pose, buf, cam, hit, f.b, f.size * 1.3F, (float) (tick % 4) * 1.57F, argb(fade, pale));
        flare(pose, buf, cam, GLOW, f.b, f.size * 2.6F, 0F, argb(0.5F * fade, cyan));
    }

    private static void lane(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Fx f, float age, float k) {
        Vec3 a = f.a.add(0, 0.07, 0), b = f.b.add(0, 0.07, 0);
        Vec3 d = b.subtract(a);
        if (d.horizontalDistanceSqr() < 1e-4) return;
        Vec3 side = new Vec3(-d.z, 0, d.x).normalize().scale(f.size / 2);
        float in = Math.min(1F, age / 4F);
        VertexConsumer g = buf.getBuffer(CineRenderTypes.glow());
        int fill = argb(0.16F * in, cyan), clear = argb(0F, cyan);
        Draw.quad(g, pose, cam, a.add(side), b.add(side), b, a, clear, clear, fill, fill);
        Draw.quad(g, pose, cam, a, b, b.subtract(side), a.subtract(side), fill, fill, clear, clear);
        int rim = argb((0.7F + 0.3F * Mth.sin(age * 1.4F)) * in, cyan);
        Draw.strip(g, pose, cam, a.add(side), b.add(side), 0.12, rim, argb(0F, cyan));
        Draw.strip(g, pose, cam, a.subtract(side), b.subtract(side), 0.12, rim, argb(0F, cyan));
        // chevrons running down it, faster as it nears
        double len = d.length();
        Vec3 fwd = d.normalize();
        for (int i = 0; i < (int) (len / 2.5); i++) {
            double t = ((age * (0.25 + 0.6 * k) + i * 2.5) % len);
            Vec3 c = a.add(fwd.scale(t));
            int col = argb(0.8F * in, pale);
            Draw.strip(g, pose, cam, c.add(side.scale(0.8)), c.add(fwd.scale(0.8)), 0.14, col, argb(0F, pale));
            Draw.strip(g, pose, cam, c.subtract(side.scale(0.8)), c.add(fwd.scale(0.8)), 0.14, col, argb(0F, pale));
        }
        buf.endBatch(CineRenderTypes.glow());
    }

    private static Vec3 onBody(Entity e, Vec3 local, float partial) {
        float yaw = e instanceof LivingEntity l ? Mth.lerp(partial, l.yBodyRotO, l.yBodyRot) : e.getYRot();
        Vec3 fwd = Vec3.directionFromRotation(0, yaw);
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x);
        return e.getPosition(partial).add(fwd.scale(local.x)).add(0, local.y, 0).add(right.scale(local.z));
    }

    /** Power gathering: the laser sheet's flare growing, a turning star, bolts reaching in to it. b is the point on its body (forward, up, right) when on an entity. */
    private static void charge(PoseStack pose, MultiBufferSource.BufferSource buf, Camera camera, Vec3 cam, Fx f, Entity e, float age, float k) {
        Vec3 at = e != null ? onBody(e, f.b, Minecraft.getInstance().getFrameTime()) : f.a;
        int frame = Mth.clamp((int) (k * 6), 0, 5);
        float u0 = 0.0625F * frame;
        float s = f.size * (0.4F + 0.8F * k);
        if (red) flare(pose, buf, cam, RealmArt.have(RealmArt.BFB_LIGHT, GLOW), at, s, 0F, argb(1F, 0xFFE8E0));
        else {
            VertexConsumer vc = buf.getBuffer(CineRenderTypes.additive(LASER));
            sprite(vc, pose, camera, cam, at, s, argb(1F, 0xFFFFFF), u0, 0F, u0 + 0.0625F, 0.5F);
            buf.endBatch(CineRenderTypes.additive(LASER));
        }
        flare(pose, buf, cam, STAR, at, s * 1.6F, age * 0.08F, argb(0.8F, pale));
        flare(pose, buf, cam, GLOW, at, s * 3F, 0F, argb(0.45F, cyan));
        RandomSource r = RandomSource.create(f.seed + (long) (age / 2) * 71);
        int n = 2 + (int) (4 * k);
        for (int i = 0; i < n; i++) {
            Vec3 from = at.add((r.nextDouble() - 0.5) * 6, (r.nextDouble() - 0.5) * 4, (r.nextDouble() - 0.5) * 6);
            bolt(pose, buf, cam, from, at, 0.06F, r.nextLong(), 0.8F, false);
        }
    }

    /** A target lock: a ring turning under them and four brackets closing on them. */
    private static void lock(PoseStack pose, MultiBufferSource.BufferSource buf, Camera camera, Vec3 cam, Fx f, Entity e, float age, float k, float partial) {
        if (e == null) return;
        Vec3 feet = e.getPosition(partial);
        float in = Math.min(1F, age / 3F), out = Math.min(1F, (f.life - age) / 3F);
        float a = in * out;
        decal(pose, buf, cam, RING, feet.add(0, 0.08, 0), 1.8 - 0.8 * k, age * 0.1, argb(0.9F * a, cyan));
        Vector3f l = camera.getLeftVector(), u = camera.getUpVector();
        Vec3 left = new Vec3(l.x(), l.y(), l.z()), up = new Vec3(u.x(), u.y(), u.z());
        Vec3 c = feet.add(0, e.getBbHeight() * 0.5, 0);
        double half = (e.getBbHeight() * 0.75) * (1.6 - 0.6 * k), arm = half * 0.35;
        if (e == Minecraft.getInstance().getCameraEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        boolean locked = k > 0.7F;
        int col = argb(a, locked ? pale : cyan);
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

    /** The booster on its back firing: a hot cone pushing out behind it, a flare at the mouth. */
    private static void thrust(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Entity e, Fx f, float age, float k, float partial) {
        if (e == null) return;
        Vec3 mouth = onBody(e, new Vec3(-1.1, e.getBbHeight() * 0.74, 0), partial);
        float yaw = e instanceof LivingEntity l ? Mth.lerp(partial, l.yBodyRotO, l.yBodyRot) : e.getYRot();
        Vec3 back = Vec3.directionFromRotation(0, yaw).scale(-1).add(0, 0.35, 0).normalize();
        float a = Math.min(1F, age / 2F) * Math.min(1F, (f.life - age) / 3F);
        float flick = 0.8F + 0.2F * Mth.sin(age * 2.9F) + 0.1F * Mth.sin(age * 6.3F);
        float len = (1.6F + 1.8F * f.size) * flick;
        Vec3 tip = mouth.add(back.scale(len));
        VertexConsumer g = buf.getBuffer(CineRenderTypes.glow());
        ribbon(g, pose, cam, mouth, tip, 0.9 + 0.3 * f.size, argb(0.95F * a, HOT), argb(0F, FLAME));
        ribbon(g, pose, cam, mouth, mouth.add(back.scale(len * 0.55)), 0.45, argb(a, 0xFFFFFF), argb(0F, HOT));
        buf.endBatch(CineRenderTypes.glow());
        flare(pose, buf, cam, GLOW, mouth, 1.3F + 0.5F * f.size, 0F, argb(0.7F * a, FLAME));
        flare(pose, buf, cam, STAR, mouth, 0.9F * flick, age * 0.2F, argb(0.7F * a, HOT));
    }

    /** The eclipse bolt sprite sheet from Legendary Monsters, for the cutscene's strikes; EEEAB's surge without it. */
    public static ResourceLocation strikeSprite(int frame) {
        return have(ECLIPSE[Math.floorMod(frame, ECLIPSE.length)], SURGE[Math.floorMod(frame, SURGE.length)]);
    }
}
