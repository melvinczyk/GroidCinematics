package com.groid.cine.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The scripted camera, as Papon's cutscenes do it: a client-only marker entity is made the camera entity and placed each tick
 * from the scene's shot (interpolated between ticks like any entity), with letterbox bars, the HUD and hand hidden and the
 * player held. Cuts jump; anything else eases. A shot whose view of its subject is walled off is moved round it; any shot whose eye
 * would be inside a block, or so close to one that the near plane cuts into it, is drawn forward along its aim until it is clear.
 * In the director's view ({@link CineDebug}) the shot is worked out the same way but only drawn, never looked through.
 */
public final class CineCamera {
    @Nullable private static Marker camera;
    private static boolean active;
    @Nullable private static CameraType savedType;
    /** What the view was through before the scene took it (the player, or the one a mod put it on, as Groid World's battle view does). */
    @Nullable private static net.minecraft.world.entity.Entity savedEntity;
    private static float bars, barsO;
    private static float fov = 70, fovO = 70;
    private static float roll, rollO;
    /** The fallback angle picked for the current shot, kept until the next cut so the camera does not hop. */
    private static int unblockPick;
    /** The scene tick no angle at all was clear in: not searched for again until the next (a camera placed every frame asked 400 rays a frame). */
    private static int noWayAt = Integer.MIN_VALUE;

    private CineCamera() {}

    public static boolean isActive() {
        return active;
    }

    public static float bars(float partial) {
        return Mth.lerp(partial, barsO, bars);
    }

    public static float fov() {
        return fov;
    }

    public static float roll() {
        return roll;
    }

    /** The lens at this frame: a zoom moves between ticks as the camera does. */
    static float fov(float partial) {
        return Mth.lerp(partial, fovO, fov);
    }

    static float roll(float partial) {
        return Mth.lerp(partial, rollO, roll);
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        barsO = bars;
        fovO = fov;
        rollO = roll;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        Shot shot = null;
        if (c != null && s != null && mc.level != null && mc.player != null && mc.player.isAlive()) {
            shot = s.shot(c);
            if (shot != null && !shot.free()) shot = unblock(mc, shot);
            if (shot != null && !untouched(c, s, shot)) shot = clearOf(mc, outOfSubject(shot));
        }
        if (shot != null && CineDebug.director()) {
            // drawn where it would be, not looked through
            if (active) stop(mc);
            CineDebug.camera(mc, shot);
        } else if (shot != null) {
            // a camera made in a level the player has since left (a ferry, a respawn) is made again in this one
            if (active && camera != null && camera.level() != mc.level) stop(mc);
            if (!active) start(mc, shot);
            move(shot);
            if (camera != null) CineDebug.camera(mc, new Shot(camera.position(), shot.lookAt(), fov, roll, shot.cut(), shot.free(), shot.exact()));
        } else if (active) {
            stop(mc);
        }
        bars = Mth.clamp(bars + (active ? 0.12F : -0.15F), 0, 1);
    }

    private static void start(Minecraft mc, Shot shot) {
        active = true;
        savedType = mc.options.getCameraType();
        savedEntity = mc.getCameraEntity();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        camera = new Marker(EntityType.MARKER, mc.level);
        place(shot, true);
        fov = fovO = shot.fov();
        mc.setCameraEntity(camera);
    }

    static void stop(Minecraft mc) {
        active = false;
        // back to what it was through, unless that is gone or the server has since put the view elsewhere
        net.minecraft.world.entity.Entity back = savedEntity != null && savedEntity.isAlive() && savedEntity.level() == mc.level ? savedEntity : mc.player;
        savedEntity = null;
        if (mc.getCameraEntity() == camera && back != null) mc.setCameraEntity(back);
        if (savedType != null) mc.options.setCameraType(savedType);
        savedType = null;
        camera = null;
        fov = fovO = 70;
        roll = rollO = 0;
    }

    /**
     * Each frame, before the world is drawn: a script with a per-frame camera ({@link CineScript#frameShot}) puts it exactly there, old and new
     * positions alike, so the entity interpolation adds nothing of its own.
     */
    static void frame(float partial) {
        if (!active || camera == null) return;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        if (c == null || s == null) return;
        Shot shot = s.frameShot(c, partial);
        if (shot == null) return;
        // an exact shot that is not free (indoors: a crypt, a gate) is still kept off the walls
        if (!shot.free()) shot = unblock(Minecraft.getInstance(), shot);
        pin(untouched(c, s, shot) ? shot : clearOf(Minecraft.getInstance(), outOfSubject(shot)));
    }

    /** Left exactly where the script put it ({@link CineScript#untouched}). */
    static boolean untouched(SceneCtx c, CineScript s, Shot shot) {
        return shot.free() && shot.exact() && s.untouched(c);
    }

    private static void pin(Shot shot) {
        place(shot, true);
        fov = fovO = shot.fov();
        roll = rollO = shot.roll();
    }

    private static void move(Shot shot) {
        if (camera == null) return;
        if (shot.exact()) {
            pin(shot.free() ? shot : unblock(Minecraft.getInstance(), shot));
            return;
        }
        // a cut is a cut whether or not its tick was seen: a shot far from the camera, or facing elsewhere, is jumped to
        boolean cut = shot.cut() || jumped(shot);
        if (cut) unblockPick = 0;
        place(shot, cut);
        if (cut) fov = fovO = shot.fov();
        else fov += (shot.fov() - fov) * 0.3F;
        roll += (shot.roll() - roll) * 0.4F;
    }

    private static boolean jumped(Shot shot) {
        if (shot.eye().distanceTo(camera.position()) > 4.0) return true;
        Vec3 look = shot.lookAt().subtract(shot.eye());
        if (look.lengthSqr() < 1e-6) return false;
        return look.normalize().dot(Vec3.directionFromRotation(camera.getXRot(), camera.getYRot())) < 0.55;
    }

    private static void place(Shot shot, boolean cut) {
        Vec3 eye = shot.eye();
        Vec3 d = shot.lookAt().subtract(eye);
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG);
        Entity c = camera;
        float prevYaw = c.getYRot();
        // keep yaw continuous so the interpolation never spins the long way round
        yaw = prevYaw + Mth.wrapDegrees(yaw - prevYaw);
        if (cut) {
            c.setPos(eye.x, eye.y, eye.z);
            c.xo = eye.x;
            c.yo = eye.y;
            c.zo = eye.z;
            c.xOld = eye.x;
            c.yOld = eye.y;
            c.zOld = eye.z;
            c.setYRot(yaw);
            c.setXRot(pitch);
            c.yRotO = yaw;
            c.xRotO = pitch;
        } else {
            c.xo = c.getX();
            c.yo = c.getY();
            c.zo = c.getZ();
            c.xOld = c.getX();
            c.yOld = c.getY();
            c.zOld = c.getZ();
            c.yRotO = c.getYRot();
            c.xRotO = c.getXRot();
            Vec3 now = c.position().lerp(eye, 0.5);
            // easing between two clear places can still pass through a wall: the step is kept clear too
            now = clearOf(Minecraft.getInstance(), new Shot(now, shot.lookAt(), shot.fov(), false)).eye();
            c.setPos(now.x, now.y, now.z);
            // aim from where the camera is now, at what it should look at
            Vec3 d2 = shot.lookAt().subtract(now);
            float y2 = (float) (Mth.atan2(d2.z, d2.x) * Mth.RAD_TO_DEG) - 90F;
            float p2 = (float) -(Mth.atan2(d2.y, Math.sqrt(d2.x * d2.x + d2.z * d2.z)) * Mth.RAD_TO_DEG);
            y2 = c.getYRot() + Mth.wrapDegrees(y2 - c.getYRot());
            c.setYRot(c.getYRot() + (y2 - c.getYRot()) * 0.6F);
            c.setXRot(c.getXRot() + (p2 - c.getXRot()) * 0.6F);
        }
    }

    // ------------------------------------------------------------------ keeping the subject in view

    /**
     * If a wall stands between the shot's camera and what it looks at: the same shot turned round its target a twelfth of a
     * turn at a time either way, then craned up, then nearer; failing all of that, just in front of whatever is in the way.
     * The pick sticks until the next cut.
     */
    private static Shot unblock(Minecraft mc, Shot s) {
        Vec3 rel = s.eye().subtract(s.lookAt());
        if (rel.lengthSqr() < 1e-4) return s;
        SceneCtx c = ClientScenes.ctx();
        int now = c == null ? Integer.MIN_VALUE : c.t();
        if (now != noWayAt || now == Integer.MIN_VALUE) {
            Shot round = around(mc, s, rel);
            if (round != null) return round;
            noWayAt = now;
        }
        Vec3 hit = firstHit(mc, s.lookAt(), s.eye());
        Vec3 back = rel.normalize();
        Vec3 in = hit.subtract(back.scale(0.5));
        if (in.distanceTo(s.lookAt()) < 0.8) in = s.lookAt().add(back.scale(0.8));
        return new Shot(in, s.lookAt(), s.fov(), s.roll(), s.cut(), false);
    }

    /** The first clear angle on the subject from the one picked last, or null. */
    @Nullable
    private static Shot around(Minecraft mc, Shot s, Vec3 rel) {
        int i = 0;
        // round it a twelfth of a turn at a time, then higher, then nearer: in a cluttered hall (a gate of pillars and blades) the high
        // and near views are often the only clear ones
        for (double scale : new double[]{1.0, 0.8, 0.6, 0.45}) {
            for (double lift : new double[]{0, 3, 6}) {
                for (int k = 0; k < 12; k++, i++) {
                    if (i < unblockPick) continue;
                    double a = Math.toRadians(30 * ((k + 1) / 2) * (k % 2 == 0 ? -1 : 1));
                    Vec3 r = new Vec3(rel.x * Math.cos(a) - rel.z * Math.sin(a), rel.y, rel.x * Math.sin(a) + rel.z * Math.cos(a)).scale(scale);
                    Vec3 eye = s.lookAt().add(r).add(0, lift, 0);
                    if (clearWithMargin(mc, s.lookAt(), eye)) {
                        boolean changed = i != unblockPick;
                        unblockPick = i;
                        return i == 0 ? s : new Shot(eye, s.lookAt(), s.fov(), s.roll(), s.cut() || changed, false);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Clear from the target to the eye, and half a block past it (the near plane must not dip into a wall); and from a block over and under
     * the target too, so a sword, a pillar or a ledge across part of the subject counts as in the way.
     */
    private static boolean clearWithMargin(Minecraft mc, Vec3 from, Vec3 eye) {
        Vec3 past = eye.add(eye.subtract(from).normalize().scale(0.5));
        if (firstHit(mc, from, past) != past) return false;
        for (double dy : new double[]{0.9, -0.8}) {
            Vec3 f = from.add(0, dy, 0);
            if (firstHit(mc, f, eye) != eye) return false;
        }
        return true;
    }

    /** How far from any block face the eye is kept: the near plane (0.05) and a little more, so no wall is cut open in front of the lens. */
    private static final double MARGIN = 0.2;

    /**
     * The shot with its eye clear of blocks: unchanged if it is (nearly always), else moved forward along its aim, a quarter block at a time, to
     * the first place the lens has room; failing that (a camera walled in all the way to its subject), lifted up to three blocks.
     */
    static Shot clearOf(Minecraft mc, Shot s) {
        if (mc.level == null || roomy(mc, s.eye())) return s;
        Vec3 d = s.lookAt().subtract(s.eye());
        double len = d.length();
        if (len > 1e-3) {
            Vec3 step = d.scale(0.25 / len);
            Vec3 p = s.eye();
            for (double t = 0.25; t < len - 0.5; t += 0.25) {
                p = p.add(step);
                if (roomy(mc, p)) return moved(s, p);
            }
        }
        for (double up = 0.5; up <= 3; up += 0.5) {
            Vec3 p = s.eye().add(0, up, 0);
            if (roomy(mc, p)) return moved(s, p);
        }
        return s;
    }

    /**
     * A boss made of parts (a long body: the Leviathan, a serpent) has its parts' boxes close round the body: an eye inside one sees the inside of
     * the model. It is drawn back along its aim, half a block at a time, until it is out of every part.
     */
    static Shot outOfSubject(Shot s) {
        SceneCtx c = ClientScenes.ctx();
        Entity e = c == null ? null : c.subject();
        if (e == null || !e.isMultipartEntity() || e.getParts() == null) return s;
        Vec3 back = s.eye().subtract(s.lookAt());
        if (back.lengthSqr() < 1e-6) return s;
        back = back.normalize().scale(0.5);
        Vec3 eye = s.eye();
        for (int i = 0; i < 64 && insideParts(e, eye); i++) eye = eye.add(back);
        return eye == s.eye() ? s : moved(s, eye);
    }

    static boolean insideParts(Entity e, Vec3 eye) {
        if (!e.isMultipartEntity() || e.getParts() == null) return false;
        for (var part : e.getParts()) if (part.getBoundingBox().inflate(0.3).contains(eye)) return true;
        return false;
    }

    private static boolean roomy(Minecraft mc, Vec3 eye) {
        return !mc.level.getBlockCollisions(null, new AABB(eye, eye).inflate(MARGIN)).iterator().hasNext();
    }

    private static Shot moved(Shot s, Vec3 eye) {
        return new Shot(eye, s.lookAt(), s.fov(), s.roll(), s.cut(), s.free(), s.exact());
    }

    private static Vec3 firstHit(Minecraft mc, Vec3 from, Vec3 to) {
        var hit = mc.level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, null));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }
}
