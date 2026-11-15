package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.258: Rathalos' moves that make things (docs/beasts/RATHALOS.md). Its fire is real: every fireball is a burning lump of magma
 * ({@link BlockProp#ember}) that bursts into a pillar of fire where it lands; its breath drops burning embers along the line its jaws sweep; its
 * landings throw up the real ground ({@link BlockProp#debris}). Never particles alone. Timings are its clips' authored seconds at the move tempo
 * (1.7): {@link #T}.
 */
public final class RathalosMoves {
    private RathalosMoves() {}

    /** Authored seconds to ticks at the move tempo. */
    static int T(double s) {
        return (int) Math.round(s * 20 / 1.7);
    }

    /** One fireball (a lump of burning magma) from its jaws at where its prey will be, turned {@code deg} off the line. */
    static void spit(ServerLevel level, Mob mob, double deg, double size) {
        LivingEntity t = mob.getTarget();
        Vec3 m = AnjanathMoves.mouth(mob);
        Vec3 lead = t != null ? t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(12)) : m.add(BeastBody.forward(mob).scale(14)).add(0, -3, 0);
        Vec3 aim = lead.subtract(m);
        double yaw = Math.atan2(aim.z, aim.x) + Math.toRadians(deg);
        double dist = Math.sqrt(aim.x * aim.x + aim.z * aim.z), time = Mth.clamp(dist / 1.1, 8, 26);
        double vh = dist / time, vy = (aim.y + 0.5 * 0.045 * time * time) / time;
        for (int i = 0; i < size; i++)   // a big one is a cluster of lumps flying together
            BlockProp.ember(level, mob, m.add((level.random.nextDouble() - 0.5) * 0.6, (level.random.nextDouble() - 0.5) * 0.6, 0),
                    new Vec3(Math.cos(yaw) * vh, vy, Math.sin(yaw) * vh));
        level.sendParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 30, 0.5, 0.5, 0.5, 0.08);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, m.x, m.y, m.z, 8, 0.4, 0.4, 0.4, 0.02);
        level.playSound(null, BlockPos.containing(m), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.5F, 0.55F);
    }

    /** Fireball: one big fireball. */
    public static void fireball(Mob mob) {
        if (mob.level() instanceof ServerLevel level) spit(level, mob, 0, 3);
    }

    /** Backstep Fireball: a wingbeat carries it back (now), then it spits down at its prey (the impact). */
    public static void backstep(Mob mob) {
        Vec3 back = BeastBody.forward(mob).scale(-0.55);
        BeastKit.push(mob, new Vec3(back.x, 0.25, back.z), T(0.7));
        gust(mob, 7, 1.2);
    }

    /** Crown Inferno: three fireballs fanned left, centre, right (the impact is the first; the others on its clip's next two throws). */
    public static void crown(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        spit(level, mob, -22, 3);
        BeastKit.later(level, T(0.55), () -> { if (mob.isAlive()) spit(level, mob, 0, 3); });
        BeastKit.later(level, T(1.1), () -> { if (mob.isAlive()) spit(level, mob, 22, 3); });
        mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, T(1.4), 1, false, false));
    }

    /** Fire Breath: burning embers fall from its jaws all along the line they sweep, each bursting into fire on the ground. */
    public static void breath(Mob mob) {
        sweep(mob, T(0.9));
    }

    /** Inferno Breath: the long sweep, the ground set burning in a wide arc. */
    public static void inferno(Mob mob) {
        sweep(mob, T(1.6));
    }

    private static void sweep(Mob mob, int ticks) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int k = 0; k < ticks; k += 2) {
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive()) return;
                Vec3 m = AnjanathMoves.mouth(mob);
                Vec3 f = BeastBody.forward(mob);
                BlockProp.ember(level, mob, m.add(f.scale(1.0)), f.scale(0.35 + level.random.nextDouble() * 0.25).add(0, -0.05, 0));
                level.sendParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 14, 0.6, 0.3, 0.6, 0.06);
            });
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3.0F, 0.4F);
    }

    /** A wingbeat's gust: everyone within {@code r} thrown out, and the ground's dust and loose blocks with them. */
    static void gust(Mob mob, double r, double k) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (Player p : level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(r, 3, r), q -> q.isAlive() && !q.isSpectator())) {
            Vec3 out = p.position().subtract(mob.position()).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.01 ? BeastBody.forward(mob) : out.normalize();
            p.push(out.x * k, 0.35 * k, out.z * k);
            p.hurtMarked = true;
        }
        Vec3 c = mob.position();
        level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.3, c.z, 40, r * 0.4, 0.2, r * 0.4, 0.15);
        for (int i = 0; i < 8; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, d = 2 + level.random.nextDouble() * (r - 2);
            Vec3 o = new Vec3(Math.cos(a), 0, Math.sin(a));
            AnjanathMoves.fling(level, mob, c.x + o.x * d, c.z + o.z * d, o.scale(0.4 * k).add(0, 0.35, 0), 0.4F + level.random.nextFloat() * 0.3F);
        }
    }

    /** Wing Gale: the great downstroke. */
    public static void gale(Mob mob) {
        gust(mob, 11, 2.2);
        if (mob.level() instanceof ServerLevel level) level.playSound(null, mob.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 3.0F, 0.6F);
    }

    /** A heavy landing (the wing slam, the pounce, the backflip): the ground breaks and is thrown up round it. */
    static void crash(Mob mob, Vec3 c, int n, double r) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, d = 1.5 + level.random.nextDouble() * r;
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
            AnjanathMoves.fling(level, mob, c.x + out.x * d, c.z + out.z * d, out.scale(0.15 + level.random.nextDouble() * 0.25).add(0, 0.5 + level.random.nextDouble() * 0.4, 0),
                    0.5F + level.random.nextFloat() * 0.5F);
        }
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.55F);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 30F, 0.6F, 10);
    }

    public static void wingSlam(Mob mob) {
        crash(mob, mob.position(), 18, 5);
    }

    /** Talon Pounce (the take-off): it lands talons first and the ground breaks. */
    public static void pounce(Mob mob) {
        if (mob.level() instanceof ServerLevel level)
            BeastKit.later(level, T(0.55), () -> { if (mob.isAlive()) crash(mob, mob.position().add(BeastBody.forward(mob).scale(2)), 12, 3.5); });
    }

    /** Flame Backflip: the club came over (the impact); as it lands it spits three fireballs in a fan, and the ground breaks where it comes down. */
    public static void backflip(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, T(0.55), () -> {
            if (!mob.isAlive()) return;
            crash(mob, mob.position(), 12, 4);
            for (int i = -1; i <= 1; i++) spit(level, mob, 18 * i, 2);
        });
    }

    // ---------------------------------------------------------------------------------------------------------------- Sky Dive

    private static final java.util.Map<java.util.UUID, Vec3> DIVE = new java.util.HashMap<>();

    /** Sky Dive, at its start: where its prey stands is marked; at the top of its leap (its clip carries it ~22 blocks up) it glides over the mark. */
    public static void skyStart(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 to = t != null ? t.position() : mob.position().add(BeastBody.forward(mob).scale(10));
        DIVE.put(mob.getUUID(), to);
        BeastKit.later(level, T(0.8), () -> gust(mob, 9, 1.6));
        int glide = T(3.4) - T(2.3);
        BeastKit.later(level, T(2.3), () -> {
            if (!mob.isAlive()) return;
            LivingEntity q = mob.getTarget();
            Vec3 aim = q != null && q.isAlive() ? q.position() : DIVE.getOrDefault(mob.getUUID(), to);   // it adjusts at the top of its leap
            DIVE.put(mob.getUUID(), aim);
            Vec3 d = aim.subtract(mob.position()).multiply(1, 0, 1);
            BeastKit.push(mob, d.scale(1.0 / Math.max(1, glide)), glide);
        });
    }

    /** Sky Dive, the impact: talons first, burning: a crater of thrown ground, a ring of fire pillars, poison and fire on whoever is near. */
    public static void skyImpact(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        DIVE.remove(mob.getUUID());
        Vec3 c = mob.position();
        crash(mob, c, 24, 6);
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5;
            Vec3 at = c.add(Math.cos(a) * 5, 0, Math.sin(a) * 5);
            BeastKit.later(level, 2 + i % 3, () -> {
                BlockPos g = AnjanathMoves.ground(level, at.x, mob.getY(), at.z);
                if (g != null) BlockProp.pillar(level, mob, new Vec3(at.x, g.getY() + 1, at.z), 0.9F, 30);
            });
        }
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(7, 3, 7), q -> q.isAlive() && !q.isSpectator())) {
            p.setSecondsOnFire(5);
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
        }
    }

    /** Charging Bite: a driving step into each of its three snaps. */
    public static void rush(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int k = 0; k < 3; k++)
            BeastKit.later(level, 1 + T(0.4) * k, () -> {
                LivingEntity t = mob.getTarget();
                Vec3 dir = t != null ? new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize() : BeastBody.forward(mob);
                BeastKit.push(mob, dir.scale(0.8), 3);
            });
    }

    /** Its poisoned talons and tail spikes (Rathalos' poison). */
    public static void poison(LivingEntity v) {
        v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
    }

    static boolean hurt(Mob mob, LivingEntity v, BeastDamage.Move m) {
        return mob.level() instanceof ServerLevel level && BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, m);
    }
}
