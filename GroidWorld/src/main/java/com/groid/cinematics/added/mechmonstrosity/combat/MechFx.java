package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** GROID: what the new Mech Monstrosity attacks share: where its parts are, beams and arcs drawn in particles, hit tests along a line, turning and sound. */
public final class MechFx {
    public static final DustParticleOptions CYAN = new DustParticleOptions(new Vector3f(0.25f, 0.95f, 1.0f), 1.3f);
    public static final DustParticleOptions CYAN_CORE = new DustParticleOptions(new Vector3f(0.9f, 1.0f, 1.0f), 1.9f);
    public static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.45f, 0.6f, 1.0f), 1.1f);
    public static final DustParticleOptions AMBER = new DustParticleOptions(new Vector3f(1.0f, 0.75f, 0.2f), 0.8f);

    private MechFx() {}

    /** Horizontal direction the boss faces. */
    public static Vec3 forward(Entity e) {
        double yaw = Math.toRadians(e.getYRot());
        return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
    }

    /** Horizontal direction to the boss's right (as seen from behind it, facing forward... the side its right arm hangs). */
    public static Vec3 right(Entity e) {
        Vec3 f = forward(e);
        return new Vec3(-f.z, 0, f.x);
    }

    /** A point on the boss: {@code side} blocks to its right, {@code up} above its feet, {@code fwd} ahead. */
    public static Vec3 at(Entity e, double side, double up, double fwd) {
        return e.position().add(right(e).scale(side)).add(forward(e).scale(fwd)).add(0, up, 0);
    }

    /** The cyan eye on its chest. */
    public static Vec3 eye(Entity e) {
        return at(e, 0, 3.5, 1.5);
    }

    /** Turns the boss toward a point, at most {@code step} degrees this tick (smoothly: the old rotation is kept for the renderer to blend from). */
    public static void face(MechMonstrosityEntity boss, Vec3 to, float step) {
        double dx = to.x - boss.getX(), dz = to.z - boss.getZ();
        float want = (float) (Mth.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float yaw = Mth.approachDegrees(boss.getYRot(), want, step);
        setYaw(boss, yaw);
    }

    public static void setYaw(MechMonstrosityEntity boss, float yaw) {
        boss.yRotO = boss.getYRot();
        boss.yBodyRotO = boss.yBodyRot;
        boss.yHeadRotO = boss.yHeadRot;
        boss.setYRot(yaw);
        boss.setYBodyRot(yaw);
        boss.setYHeadRot(yaw);
    }

    public static void sound(ServerLevel level, Vec3 at, SoundEvent s, float vol, float pitch) {
        level.playSound(null, at.x, at.y, at.z, s, SoundSource.HOSTILE, vol, pitch);
    }

    public static void particle(ServerLevel level, ParticleOptions p, Vec3 at, int n, double spread, double speed) {
        level.sendParticles(p, at.x, at.y, at.z, n, spread, spread, spread, speed);
    }

    /** A straight beam of particles. */
    public static void line(ServerLevel level, ParticleOptions p, Vec3 a, Vec3 b, double step) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 1.0e-4) return;
        Vec3 n = d.scale(1.0 / len);
        for (double s = 0; s < len; s += step) level.sendParticles(p, a.x + n.x * s, a.y + n.y * s, a.z + n.z * s, 1, 0, 0, 0, 0);
    }

    /** A jagged bolt of particles from {@code a} to {@code b}. */
    public static void arc(ServerLevel level, ParticleOptions p, Vec3 a, Vec3 b, double jitter, Random rng) {
        Vec3 d = b.subtract(a);
        int segs = Math.max(3, (int) (d.length() / 1.4));
        Vec3 prev = a;
        for (int i = 1; i <= segs; i++) {
            Vec3 pt = a.add(d.scale(i / (double) segs));
            if (i < segs) pt = pt.add((rng.nextDouble() - 0.5) * jitter, (rng.nextDouble() - 0.5) * jitter, (rng.nextDouble() - 0.5) * jitter);
            line(level, p, prev, pt, 0.35);
            prev = pt;
        }
    }

    /** The first solid point along a ray, or its end. */
    public static Vec3 rayEnd(ServerLevel level, Entity from, Vec3 a, Vec3 b) {
        HitResult h = level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, from));
        return h.getType() == HitResult.Type.MISS ? b : h.getLocation();
    }

    /** Living things (never the boss, never the creative or spectating) touched by the segment a-b, widened by {@code r}. */
    public static List<LivingEntity> along(ServerLevel level, MechMonstrosityEntity boss, Vec3 a, Vec3 b, double r) {
        List<LivingEntity> out = new ArrayList<>();
        AABB box = new AABB(a, b).inflate(r + 1);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, v -> v != boss && v.isAlive() && hittable(v)))
            if (e.getBoundingBox().inflate(r).clip(a, b).isPresent() || e.getBoundingBox().inflate(r).contains(a)) out.add(e);
        return out;
    }

    /** Players and creatures the boss may hurt (not its own machines, not creative or spectating players). */
    public static boolean hittable(LivingEntity e) {
        if (e instanceof MechMonstrosityEntity || e.getType().toString().contains("mech_")) return false;
        if (e instanceof net.minecraft.world.entity.player.Player p) return !p.isCreative() && !p.isSpectator();
        return true;
    }

    /** One hit that lands even if the victim was just hit (the boss's rapid fire). */
    public static boolean hurt(MechMonstrosityEntity boss, LivingEntity victim, float amount) {
        victim.invulnerableTime = 0;
        return victim.hurt(boss.damageSources().mobAttack(boss), amount);
    }

    public static List<LivingEntity> victimsAround(ServerLevel level, MechMonstrosityEntity boss, Vec3 c, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), v -> v != boss && v.isAlive() && hittable(v) && v.position().distanceTo(c) <= r + v.getBbWidth() * 0.5);
    }
}
