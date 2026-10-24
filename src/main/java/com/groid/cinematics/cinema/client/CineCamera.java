package com.groid.cinematics.cinema.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The scripted camera, as Papon's cutscenes do it: a client-only marker entity is made the camera entity and placed each tick
 * from the scene's shot (interpolated between ticks like any entity), with letterbox bars, the HUD and hand hidden and the
 * player held. Cuts jump; anything else eases. A shot whose view of its subject is walled off is moved round it.
 */
public final class CineCamera {
    @Nullable private static Marker camera;
    private static boolean active;
    @Nullable private static CameraType savedType;
    private static float bars, barsO;
    private static float fov = 70;
    private static float roll;
    /** The fallback angle picked for the current shot, kept until the next cut so the camera does not hop. */
    private static int unblockPick;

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

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        barsO = bars;
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        Shot shot = null;
        if (c != null && s != null && mc.level != null && mc.player != null && mc.player.isAlive()) {
            shot = s.shot(c);
            if (shot != null && !shot.free()) shot = unblock(mc, shot);
        }
        if (shot != null) {
            if (!active) start(mc, shot);
            move(shot);
        } else if (active) {
            stop(mc);
        }
        bars = Mth.clamp(bars + (active ? 0.12F : -0.15F), 0, 1);
    }

    private static void start(Minecraft mc, Shot shot) {
        active = true;
        savedType = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        camera = new Marker(EntityType.MARKER, mc.level);
        place(shot, true);
        fov = shot.fov();
        mc.setCameraEntity(camera);
    }

    static void stop(Minecraft mc) {
        active = false;
        if (mc.player != null) mc.setCameraEntity(mc.player);
        if (savedType != null) mc.options.setCameraType(savedType);
        savedType = null;
        camera = null;
        fov = 70;
        roll = 0;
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
        pin(shot);
    }

    private static void pin(Shot shot) {
        place(shot, true);
        fov = shot.fov();
        roll = shot.roll();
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
        if (cut) fov = shot.fov();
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
        Vec3 hit = firstHit(mc, s.lookAt(), s.eye());
        Vec3 back = rel.normalize();
        Vec3 in = hit.subtract(back.scale(0.5));
        if (in.distanceTo(s.lookAt()) < 0.8) in = s.lookAt().add(back.scale(0.8));
        return new Shot(in, s.lookAt(), s.fov(), s.roll(), s.cut(), false);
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

    private static Vec3 firstHit(Minecraft mc, Vec3 from, Vec3 to) {
        var hit = mc.level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, null));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }
}
