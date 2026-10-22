package com.groid.cinematics.dragon;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * <b>The Waking</b>, the server's half: the dragon held through the scene and acted on its beats (the client films it,
 * {@code client.DragonWakingScript}). It sleeps on, opens its eyes, raises itself (bbv's Cutscene clip), turns to the intruders, roars
 * (its crystals' wards flare), and steps down off the portal toward them; the fight starts there, on the ground, as bbv's does.
 */
public final class DragonWaking {
    public static final String KEY = "dragon_waking";

    /** The beats, in scene ticks; the client's camera keys off the same numbers. */
    public static final int EYES = 70, RISE = 110, TURN = 200, ROAR = 250, STEP = 330, SHOULDER = 370, LEN = 420;

    private DragonWaking() {}

    /** False when scenes are off: the fight just starts. */
    static boolean start(DragonBrain b, Vec3 toward) {
        if (!CineConfig.ENABLED.get()) return false;
        Vec3 d = toward.subtract(b.home);
        float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
        ActiveScene s = SceneManager.start(b.level, KEY, b.home, yaw, LEN, (sc, t) -> tick(b, sc, t), () -> {
            if (b.stage == DragonBrain.Stage.WAKING) b.begin();
        });
        s.setSubject(b.dragon);
        return true;
    }

    /** The scene's front as the dragon's flat facing. */
    static Vec3 front(ActiveScene s) {
        return Vec3.directionFromRotation(0, s.yaw);
    }

    private static void tick(DragonBrain b, ActiveScene s, int t) {
        if (!b.dragon.isAlive()) {
            s.stop();
            return;
        }
        Vec3 front = front(s);
        if (t == 0) {
            b.grounded = true;
            b.eyes = false;
            b.faceInstant(b.home.subtract(front.scale(10)));
            b.anim("ground_idle", 0.35F);
        }
        if (t < STEP) {
            b.dragon.setPos(b.home.x, b.home.y, b.home.z);
            b.vel = Vec3.ZERO;
        }
        if (t == 30) b.sound(SoundEvents.ENDER_DRAGON_AMBIENT, 4F, 0.5F);
        if (t == EYES) {
            b.eyes = true;
            b.anim("ground_idle", 0.5F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 3F, 0.45F);
        }
        if (t == RISE) {
            b.anim("cutscene", 1F);
            b.sound(SoundEvents.ENDER_DRAGON_AMBIENT, 5F, 0.6F);
        }
        if (t >= TURN && t < ROAR) {
            // it swings round to face whoever came
            b.face(b.home.add(front.scale(30)), 3.5F);
            if (t % 16 == 0) b.sound(SoundEvents.RAVAGER_STEP, 4F, 0.4F);
        }
        if (t == ROAR) {
            b.anim("roar", 0.9F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 12F, 0.5F);
            b.shake(b.home, 1.4F);
        }
        if (t == ROAR + 18) {
            // the wards answer the roar
            for (DragonCrystals.Pillar p : b.crystals.pillars()) {
                if (p.crystal == null) continue;
                b.particles(ParticleTypes.END_ROD, p.top.add(0, 1, 0), 50, 2.2, 0.12);
                b.sound(p.top, SoundEvents.BEACON_ACTIVATE, 3F, 0.7F);
            }
        }
        if (t >= STEP) {
            // down off the portal, toward them
            b.walk(b.home.add(front.scale(40)), 0.3);
            if (t == STEP) b.anim("walk_new", 0.8F);
            if (t % 20 == STEP % 20) b.shake(b.pos(), 0.4F);
        }
    }
}
