package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.fx.Actor;
import com.groid.cinematics.cinema.fx.ActorPose;
import com.groid.cinematics.cinema.fx.ActorSwing;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.cinema.fx.PlayerActor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * The opening's shared kit (docs/HELVAR_OPENING.md): the song's beat grid, the ground under a client-only body, the actors (Helvar, his host,
 * the four players, the two he took), a flat colour stage, and the anime touches drawn over the frame (speed lines, a colour wash).
 * Everything is sampled from song time ({@code s}: ticks from the start of the song, between ticks included), so a part filmed on its own
 * and the full run give the same frame at the same moment of the song.
 */
final class OpeningKit {
    /** One beat of "Faint" (135.0 BPM, fitted to the track), in ticks; the grid is counted from the drums coming in. */
    static final float BEAT = com.groid.cinematics.compat.bfb.helvar.HelvarOpening.BEAT;
    static final float GRID0 = com.groid.cinematics.compat.bfb.helvar.HelvarOpening.DRUMS;

    private OpeningKit() {}

    /** Song tick of beat {@code n} (0: the drums, 0:15.75; 34.5: the verse; 80: the chorus). */
    static float beat(float n) {
        return GRID0 + n * BEAT;
    }

    static float ramp(float t, float a, float b) {
        return HelvarFx.ramp(t, a, b);
    }

    static float smooth(float k) {
        return HelvarFx.smooth(Mth.clamp(k, 0F, 1F));
    }

    /** {@code k} 0..1 with a slow start and a hard stop (a camera thrown at something). */
    static float in(float k) {
        k = Mth.clamp(k, 0F, 1F);
        return k * k * k;
    }

    /** {@code k} 0..1, fast then settling. */
    static float out(float k) {
        k = Mth.clamp(k, 0F, 1F);
        return 1F - (1F - k) * (1F - k) * (1F - k);
    }

    /** Where {@code s} falls among {@code edges} (ascending): -1 before the first, the index of the last edge passed otherwise. */
    static int cut(float s, float... edges) {
        int i = -1;
        while (i + 1 < edges.length && s >= edges[i + 1]) i++;
        return i;
    }

    // ------------------------------------------------------------------ the ground

    private static final Map<Long, Double> GROUND = new HashMap<>();

    /** The top of the ground under {@code x z}, looked for from a little above {@code near} down (the Nether has a roof). */
    static double ground(double x, double z, double near) {
        var level = Minecraft.getInstance().level;
        if (level == null) return near;
        int bx = Mth.floor(x), bz = Mth.floor(z), by = Mth.floor(near);
        long k = ((long) bx << 38) ^ ((long) (bz & 0x3FFFFFF) << 12) ^ (by >> 3 & 0xFFF);
        Double hit = GROUND.get(k);
        if (hit != null) return hit;
        double y = near;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int yy = by + 7; yy > by - 24; yy--) {
            p.set(bx, yy - 1, bz);
            var below = level.getBlockState(p);
            p.set(bx, yy, bz);
            var at = level.getBlockState(p);
            if (!below.getCollisionShape(level, p.below()).isEmpty() && at.getCollisionShape(level, p).isEmpty()) {
                y = yy;
                break;
            }
        }
        GROUND.put(k, y);
        return y;
    }

    static Vec3 onGround(Vec3 p) {
        return new Vec3(p.x, ground(p.x, p.z, p.y), p.z);
    }

    static void forget() {
        GROUND.clear();
        PILES.clear();
        CAST_SEEN.clear();
    }

    // ------------------------------------------------------------------ the staged cast (real mobs, HelvarOpeningStage)

    private static final Map<String, Entity> CAST_SEEN = new HashMap<>();
    private static long castFrame = -1;

    /** The real mob cast as {@code name} ({@code op:<name>}), alive, or null. Looked up once a frame. */
    @Nullable
    static Entity cast(String name) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        long now = mc.level.getGameTime() * 1000 + (long) (mc.getFrameTime() * 999);
        if (now != castFrame) {
            castFrame = now;
            CAST_SEEN.clear();
            for (Entity e : mc.level.entitiesForRendering()) {
                var n = e.getCustomName();
                if (n == null || !e.isAlive()) continue;
                String s = n.getString();
                if (s.startsWith("op:")) CAST_SEEN.put(s.substring(3), e);
            }
        }
        return CAST_SEEN.get(name);
    }

    /** Every alive cast member whose name starts with {@code prefix}. */
    static java.util.List<Entity> castAll(String prefix) {
        cast("");
        java.util.List<Entity> out = new java.util.ArrayList<>();
        for (var en : CAST_SEEN.entrySet()) if (en.getKey().startsWith(prefix)) out.add(en.getValue());
        return out;
    }

    /** Where a cast member is between ticks. */
    static Vec3 where(Entity e, float partial) {
        return e.getPosition(partial);
    }

    /** True if {@code e} is one of the staged cast and meant to be seen (the stand-ins are not). */
    static boolean onStage(Entity e) {
        var n = e.getCustomName();
        if (n == null) return false;
        String s = n.getString();
        return s.startsWith("op:") && !s.equals("op:hidden");
    }

    /** The pile of bones he sits on in his hall (the world's own is hidden with the rest): its place there, found once by {@code key}. */
    private static final Map<String, Vec3[]> PILES = new HashMap<>();

    static void pile(String key, Vec3 seat, float yaw, float time, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        Vec3[] found = PILES.get(key);
        if (found == null) {
            found = new Vec3[]{onGround(seat), new Vec3(yaw, 0, 0)};
            var level = Minecraft.getInstance().level;
            var t = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("block_factorys_bosses", "pile_of_bones"));
            double best = 24 * 24;
            if (level != null) for (Entity e : level.entitiesForRendering()) {
                if (e.getType() != t) continue;
                double d = e.position().distanceToSqr(seat);
                if (d < best) {
                    best = d;
                    found = new Vec3[]{e.position(), new Vec3(e.getYRot(), 0, 0)};
                }
            }
            PILES.put(key, found);
        }
        Entity pile = Ghost.actor("block_factorys_bosses:pile_of_bones", "op_pile_" + key);
        if (pile != null) Actor.draw(pile, found[0], (float) found[1].x, 1F, time, Actor.light(found[0].add(0, 1, 0)), 0F, ps, buffers, cam, null);
    }

    // ------------------------------------------------------------------ his host

    static final String LEGIONARY = "groidcinematics:kept_legionary", ARCHER = "groidcinematics:kept_archer", STANDARD = "groidcinematics:standard_bearer",
            DRUMMER = "groidcinematics:dirge_drummer", CAVALIER = "groidcinematics:kept_cavalier", CHARRED = "groidcinematics:charred_knight",
            MUTANT = "groidcinematics:mutant_soul_knight", ZOMBIE = "groidcinematics:soul_zombie", SOUL_KNIGHT = "block_factorys_bosses:soul_knight_wither_skeleton",
            WITHER = "minecraft:wither_skeleton";

    /** An actor of his host (a vanilla wither skeleton stands in for a unit whose mod is missing). */
    @Nullable
    static Entity unit(String type, String key) {
        Entity e = Ghost.actor(type, "op_" + key);
        if (e == null) e = Ghost.actor(WITHER, "op_" + key + "_w");
        return e;
    }

    /** Light enough to read a body by in the dark: the world's own, never under {@code min} block light. */
    static int light(Vec3 at, int min) {
        return Actor.lit(at, min);
    }

    /**
     * A unit at {@code at} facing {@code yaw}, at actor time {@code time}: walked {@code walked} (limb clock) at stride {@code stride}, its
     * arm {@code swing} through a swing (below 0: none), pitched over {@code tilt}.
     */
    static void unit(String type, String key, Vec3 at, float yaw, float time, float walked, float stride, float swing, float tilt,
                     PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        Entity e = unit(type, key);
        if (e == null) return;
        float frac = time - (float) Math.floor(time);
        if (e instanceof net.minecraft.world.entity.LivingEntity l) l.noCulling = true;
        Actor.draw(e, at, yaw, 1F, time, light(at, 7), tilt, ps, buffers, cam, ent -> {
            Actor.walk(ent, walked, stride, frac);
            Actor.swing(ent, swing);
        });
    }

    // ------------------------------------------------------------------ Helvar

    static final String HELVAR = "block_factorys_bosses:underworld_knight";
    /** Block Factory's seated pose draws his body this far from his feet (his own frame: back, up, right; measured, see HelvarTableau). */
    private static final double BODY_BACK = 20.4, BODY_UP = 7.63, BODY_RIGHT = 0.83, SEAT_FRONT = 0.8, SEAT_UP = 3.9;
    static final float THRONE_SCALE = 1.6F;

    @Nullable
    static UnderworldKnightEntity helvar(String key) {
        return Ghost.actor(HELVAR, "op_helvar_" + key) instanceof UnderworldKnightEntity h ? h : null;
    }

    /** Helvar posed {@code f} with his feet at {@code feet}, facing {@code yaw}. */
    static void helvar(String key, Vec3 feet, float yaw, HelvarAnims.Frame f, float time, int light, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        UnderworldKnightEntity h = helvar(key);
        if (h == null) return;
        h.noCulling = true;
        HelvarStage.echo(h, f);
        try {
            Actor.draw(h, feet, yaw, 1F, time, light, 0F, ps, buffers, cam, null);
        } finally {
            HelvarStage.endEcho();
        }
    }

    /** Where his feet go for him to sit on the drawn throne whose seat is at {@code a} (the throne itself at {@link #throneAt}). */
    static Vec3 seatedFeet(Vec3 a, Vec3 front) {
        Vec3 right = new Vec3(-front.z, 0, front.x);
        return a.add(front.scale(SEAT_FRONT + BODY_BACK)).subtract(right.scale(BODY_RIGHT)).add(0, SEAT_UP - BODY_UP, 0);
    }

    static Vec3 throneAt(Vec3 a, Vec3 front) {
        return a.add(front.scale(1.5 * THRONE_SCALE));
    }

    /** His eyes, from his bones as last drawn, or where they are when he sits on a throne at {@code a}. */
    static Vec3 eyes(String key, Vec3 a, Vec3 front) {
        UnderworldKnightEntity h = helvar(key);
        if (h != null) {
            Vec3 e = HelvarStage.eyes(h);
            if (e.distanceToSqr(a) < 400) return e;
        }
        return a.add(front.scale(0.9)).add(0, 8.0, 0);
    }

    /** His visor alight: two cold points, and the glow they cast. */
    static void visor(PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 eyes, Vec3 front, Vec3 right, float k, float size) {
        if (k <= 0.01F) return;
        Vec3 side = right.scale(0.34), fwd = front.scale(0.45);
        HelvarFx.light(ps, buffers, cam, eyes.add(fwd).add(side), 0.55F * size, HelvarFx.argbA(0x7FE8FF, 0.95F * k), HelvarFx.FLARE, 0);
        HelvarFx.light(ps, buffers, cam, eyes.add(fwd).subtract(side), 0.55F * size, HelvarFx.argbA(0x7FE8FF, 0.95F * k), HelvarFx.FLARE, 0);
        HelvarFx.light(ps, buffers, cam, eyes.add(fwd), 2.8F * size, HelvarFx.argbA(0x38B8FF, 0.25F * k), HelvarFx.GLOW, 0);
        buffers.endBatch();
    }

    // ------------------------------------------------------------------ the four

    /** The four, in the order their introductions play; each one's colour (their gear's): ember, sculk, paladin gold, Orion's soul blue. */
    static final String[] CAST = {"Zerobarbecue117", "mysteriousmex21", "blindhustler", "melvin0czyk"};
    static final int[] COLOR = {0xE8401C, 0x10B6A8, 0xF2C25A, 0x3A7CFF};

    /** One of the four at {@code at} facing {@code yaw}, at actor time {@code time}, posed {@code pose} over their own limbs (null: their own). */
    static void player(String name, Vec3 at, float yaw, float time, float walked, float stride, float swing, @Nullable ActorPose pose, float headYaw,
                       float headPitch, float tilt, int light, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        PlayerActor p = PlayerActor.get(name);
        if (p == null) return;
        float frac = time - (float) Math.floor(time);
        p.noCulling = true;
        if (pose != null) ActorPose.set(p, pose);
        try {
            Actor.draw(p, at, yaw, 1F, time, light, tilt, ps, buffers, cam, e -> {
                Actor.walk(e, walked, stride, frac);
                Actor.swing(e, swing);
                Actor.look(e, headYaw, headPitch);
            });
        } finally {
            ActorPose.clear();
        }
    }

    /** Ticks a fighter gives each attack of their combo ({@link #fighter}). */
    static final float SWING = 15;

    /**
     * One of the four ({@code who}: 0..3) fighting with their own weapon's attacks in turn, as Better Combat plays them
     * ({@link com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves}): {@code t} ticks into the fight, a new attack every {@link #SWING}.
     * {@code block}: their shield up instead.
     */
    static void fighter(int who, Vec3 at, float yaw, float t, float time, boolean block, int light, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        var moves = com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves.plan(who).moves();
        int n = (int) Math.floor(t / SWING);
        var m = moves[Math.floorMod(n, moves.length)];
        PlayerActor p = PlayerActor.get(CAST[who]);
        if (p != null) {
            ActorSwing.set(p, block ? null : m.anim(), (t - n * SWING) * m.rate());
            p.block(block);
        }
        try {
            player(CAST[who], at, yaw, time, 0, 0, -1, null, 0, -6, 0, light, ps, buffers, cam);
        } finally {
            if (p != null) {
                ActorSwing.set(p, null, 0);
                p.block(false);
            }
        }
    }

    /** Ticks since the blade of {@link #fighter}'s current attack landed ({@code t} as given it; negative before). */
    static float landed(int who, float t) {
        var moves = com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves.plan(who).moves();
        int n = (int) Math.floor(t / SWING);
        var m = moves[Math.floorMod(n, moves.length)];
        return (t - n * SWING) - (m.hit() - m.at());
    }

    /** One of the four walking at {@code at}, their weapon in its own held pose (Better Combat's; none for a plain blade). */
    static void walker(int who, Vec3 at, float yaw, float time, float walked, int light, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        String pose = com.groid.cinematics.compat.bfb.helvar.HelvarOpeningMoves.plan(who).pose();
        PlayerActor p = PlayerActor.get(CAST[who]);
        if (p != null) ActorSwing.set(p, pose, time);
        try {
            player(CAST[who], at, yaw, time, walked, 0.9F, -1, null, 0, 0, 0, light, ps, buffers, cam);
        } finally {
            if (p != null) ActorSwing.set(p, null, 0);
        }
    }

    /** Their sword work (degrees, the model's own axes: an arm's x negative is forward and up). */
    static final ActorPose GUARD = ActorPose.of().rightArm(-55, -18, 0).leftArm(-38, 32, 0).body(0, -10, 0).head(4, 8, 0);
    static final ActorPose WIND = ActorPose.of().rightArm(-168, 24, 32).leftArm(-72, 26, -8).body(-4, 26, 0).head(-6, -14, 0).rightLeg(16, 0, 4).leftLeg(-22, 0, -4);
    static final ActorPose STRIKE = ActorPose.of().rightArm(-36, -58, 6).leftArm(24, 0, -26).body(14, -36, 0).head(10, 22, 0).rightLeg(-34, 0, 0).leftLeg(26, 0, 0);
    static final ActorPose THRUST = ActorPose.of().rightArm(-96, -4, 0).leftArm(30, 0, -34).body(14, -16, 0).head(-6, 10, 0).rightLeg(-38, 0, 0).leftLeg(28, 0, 0);
    static final ActorPose HERO = ActorPose.of().rightArm(-14, 0, 14).leftArm(8, 0, -18).body(0, 0, 0).head(-10, 0, 0).rightLeg(0, 0, 6).leftLeg(0, 0, -6);
    static final ActorPose BLADE_UP = ActorPose.of().rightArm(-92, -6, 0).leftArm(-30, 30, 0).head(-4, -6, 0);

    /** A pose between the keys {@code poses} at times {@code times} (actor time), smoothly. */
    static ActorPose poseAt(float t, float[] times, ActorPose[] poses) {
        if (t <= times[0]) return poses[0];
        for (int i = 0; i < times.length - 1; i++) {
            if (t <= times[i + 1]) return ActorPose.lerp(poses[i], poses[i + 1], smooth((t - times[i]) / Math.max(0.01F, times[i + 1] - times[i])));
        }
        return poses[poses.length - 1];
    }

    // ------------------------------------------------------------------ the Paladin and the Enforcer

    static boolean paladin() {
        return ModList.get().isLoaded("legendary_monsters");
    }

    static boolean enforcer() {
        return ModList.get().isLoaded("hadean_breathe");
    }

    // ------------------------------------------------------------------ the stage

    /** A flat colour all round {@code c} ({@code r} blocks): {@code top} overhead and high on the walls, {@code bottom} on the floor and low. */
    static void backdrop(Vec3 c, double r, int top, int bottom, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        var vc = buffers.getBuffer(RenderType.debugQuads());
        int t = 0xFF000000 | top, b = 0xFF000000 | bottom;
        double y0 = c.y + 0.01, y1 = c.y + r;
        Vec3 f00 = new Vec3(c.x - r, y0, c.z - r), f10 = new Vec3(c.x + r, y0, c.z - r), f11 = new Vec3(c.x + r, y0, c.z + r), f01 = new Vec3(c.x - r, y0, c.z + r);
        Vec3 up = new Vec3(0, y1 - y0, 0);
        Vec3 c00 = f00.add(up), c10 = f10.add(up), c11 = f11.add(up), c01 = f01.add(up);
        Draw.quad(vc, ps, cam, f00, f10, f11, f01, b, b, b, b);
        Draw.quad(vc, ps, cam, c00, c10, c11, c01, t, t, t, t);
        Draw.quad(vc, ps, cam, f00, f10, c10, c00, b, b, t, t);
        Draw.quad(vc, ps, cam, f10, f11, c11, c10, b, b, t, t);
        Draw.quad(vc, ps, cam, f11, f01, c01, c11, b, b, t, t);
        Draw.quad(vc, ps, cam, f01, f00, c00, c01, b, b, t, t);
        buffers.endBatch(RenderType.debugQuads());
    }

    /** A colour times {@code k} (0 black). */
    static int shade(int rgb, float k) {
        int r = Math.min(255, (int) (((rgb >> 16) & 255) * k)), g = Math.min(255, (int) (((rgb >> 8) & 255) * k)), b = Math.min(255, (int) ((rgb & 255) * k));
        return (r << 16) | (g << 8) | b;
    }

    // ------------------------------------------------------------------ over the frame

    /** Anime speed lines: thin wedges from the edges toward the middle, {@code k} strong, in {@code rgb}, changing every tick ({@code seed}). */
    static void speedLines(GuiGraphics g, int w, int h, float k, int rgb, long seed) {
        if (k <= 0.01F) return;
        RandomSource rnd = RandomSource.create(seed);
        float cx = w * 0.5F, cy = h * 0.5F, far = (float) Math.hypot(cx, cy) * 1.05F;
        int r = (rgb >> 16) & 255, gg = (rgb >> 8) & 255, b = rgb & 255;
        Matrix4f m = g.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        int n = 70;
        for (int i = 0; i < n; i++) {
            float a = (i + rnd.nextFloat()) / n * Mth.TWO_PI;
            float da = 0.004F + rnd.nextFloat() * 0.012F;
            float in = far * (0.42F + rnd.nextFloat() * 0.3F);
            int alpha = (int) (Mth.clamp(k, 0, 1) * (120 + rnd.nextInt(110)));
            bb.vertex(m, cx + Mth.cos(a) * in, cy + Mth.sin(a) * in, 0).color(r, gg, b, 0).endVertex();
            bb.vertex(m, cx + Mth.cos(a - da) * far, cy + Mth.sin(a - da) * far, 0).color(r, gg, b, alpha).endVertex();
            bb.vertex(m, cx + Mth.cos(a + da) * far, cy + Mth.sin(a + da) * far, 0).color(r, gg, b, alpha).endVertex();
        }
        BufferUploader.drawWithShader(bb.end());
        RenderSystem.enableCull();
    }

    /** The whole frame washed with {@code rgb} at {@code a} (a freeze frame's colour, an impact's white). */
    static void wash(GuiGraphics g, int w, int h, int rgb, float a) {
        if (a <= 0.004F) return;
        g.fill(0, 0, w, h, ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF));
    }

    /** The scene's frame from song time: {@code at(f, r, u)} round the anchor. */
    static Vec3 at(SceneCtx c, double f, double r, double u) {
        return c.at(f, r, u);
    }
}
