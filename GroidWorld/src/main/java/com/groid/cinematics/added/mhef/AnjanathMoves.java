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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.254: what Anjanath's new moves do at their blow, beyond the blow itself (BeastKits.mhef has the moves, tools/anjanath_anims.py their clips;
 * owner, 2026-11-14: "a true fire beast": blocks go everywhere, fire pillars come out of the ground). Every effect is a body or a thing ({@link BlockProp}),
 * never particles alone.
 */
public final class AnjanathMoves {
    private AnjanathMoves() {}

    /** The ground's top block at x, z near y (null over a drop or in the air). */
    private static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 2, z).mutable();
        for (int i = 0; i < 7; i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.isSolidRender(level, p) && !s.hasBlockEntity()) return p.immutable();
        }
        return null;
    }

    private static Vec3 feet(Mob mob) {
        BeastBody.Profile p = BeastBody.of(mob);
        return mob.position().add(BeastBody.forward(mob).scale(-(p == null ? 2 : p.back() * 0.22)));
    }

    private static Vec3 mouth(Mob mob) {
        Vec3 h = BeastKit.zone(mob, "head");
        return h != null ? h : mob.position().add(BeastBody.forward(mob).scale(5));
    }

    /** A chunk of the real ground at (x, z), flung with {@code vel}. */
    private static void fling(ServerLevel level, Mob mob, double x, double z, Vec3 vel, float size) {
        BlockPos g = ground(level, x, mob.getY(), z);
        if (g == null) return;
        BlockProp.debris(level, mob, level.getBlockState(g), new Vec3(x, g.getY() + 1.05, z), vel, size);
    }

    // ---------------------------------------------------------------------------------------------------------------- the moves

    /** Twin Fang Rush: a step forward into each of its three bites (now, and 4 and 8 ticks on), toward its prey. */
    public static void rush(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int k = 0; k < 3; k++)
            BeastKit.later(level, 1 + k * 4, () -> {
                LivingEntity t = mob.getTarget();
                Vec3 dir = t != null ? new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize() : BeastBody.forward(mob);
                BeastKit.push(mob, dir.scale(0.7), 3);
            });
    }

    /** Quake Stomp: the ground cracks round its feet and chunks of it burst up and rain back down. */
    public static void quake(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = feet(mob);
        int n = 22;
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = 2.5 + level.random.nextDouble() * 4.5;
            double x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.15 + level.random.nextDouble() * 0.25);
            fling(level, mob, x, z, out.add(0, 0.55 + level.random.nextDouble() * 0.45, 0), 0.6F + level.random.nextFloat() * 0.5F);
        }
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** Ground Plow: it drives its jaw into the earth and charges, a fan of the ground flung ahead; whoever it reaches is rammed. */
    public static void plow(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        java.util.Set<java.util.UUID> hit = new java.util.HashSet<>();
        Vec3 dir = BeastBody.forward(mob);
        BeastKit.push(mob, dir.scale(0.75), 14);
        for (int k = 0; k < 14; k++) {
            int tick = k;
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive()) return;
                Vec3 m = mouth(mob);
                for (int j = 0; j < 2; j++) {
                    double side = (level.random.nextDouble() - 0.5) * 3.0;
                    Vec3 sv = new Vec3(-dir.z, 0, dir.x).scale(side * 0.12);
                    fling(level, mob, m.x + dir.x * 1.5 - dir.z * side, m.z + dir.z * 1.5 + dir.x * side,
                            dir.scale(0.45 + level.random.nextDouble() * 0.3).add(sv).add(0, 0.5 + level.random.nextDouble() * 0.3, 0), 0.5F + level.random.nextFloat() * 0.4F);
                }
                for (Player p : level.getEntitiesOfClass(Player.class, new AABB(m, m).inflate(2.2, 1.6, 2.2), q -> q.isAlive() && !q.isSpectator())) {
                    if (!hit.add(p.getUUID())) continue;
                    if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.CHARGE)) {
                        p.setDeltaMovement(dir.x * 1.6, 0.7, dir.z * 1.6);
                        p.hurtMarked = true;
                    }
                }
                if (tick % 3 == 0) com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, mob.position(), 26F, 0.35F, 6);
            });
        }
    }

    /** Magma Pillars: it breathes into the ground before it and a line of magma pillars bursts out, marching at its prey. */
    public static void magmaLine(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 m = mouth(mob);
        Vec3 dir = t != null ? new Vec3(t.getX() - m.x, 0, t.getZ() - m.z).normalize() : BeastBody.forward(mob);
        for (int i = 0; i < 7; i++) {
            double d = 2.0 + i * 2.6;
            Vec3 at = m.add(dir.scale(d));
            BeastKit.later(level, 1 + i * 3, () -> {
                BlockPos g = ground(level, at.x, mob.getY(), at.z);
                if (g != null) BlockProp.pillar(level, mob, new Vec3(at.x, g.getY() + 1, at.z), 1.0F, 40);
            });
        }
    }

    /** Inferno Ring (enraged): three rings of pillars burst out round it, one after the other, spreading outward. */
    public static void infernoRing(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position();
        int[][] rings = {{4, 8, 0}, {7, 12, 6}, {10, 16, 12}};
        for (int[] ring : rings) {
            double off = level.random.nextDouble();
            for (int i = 0; i < ring[1]; i++) {
                double a = (i + off) * Math.PI * 2 / ring[1];
                Vec3 at = c.add(Math.cos(a) * ring[0], 0, Math.sin(a) * ring[0]);
                BeastKit.later(level, 1 + ring[2], () -> {
                    BlockPos g = ground(level, at.x, mob.getY(), at.z);
                    if (g != null) BlockProp.pillar(level, mob, new Vec3(at.x, g.getY() + 1, at.z), 0.85F, 30);
                });
            }
        }
    }

    /** Burning Tail Slam: each slam of its tail bursts a pillar where the tail strikes (this slam, and the second {@code next} ticks on). */
    public static void tailPillars(Mob mob, int next) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Runnable one = () -> {
            Vec3 tip = BeastKit.zone(mob, "tail_tip");
            if (tip == null) return;
            BlockPos g = ground(level, tip.x, mob.getY(), tip.z);
            if (g != null) BlockProp.pillar(level, mob, new Vec3(tip.x, g.getY() + 1, tip.z), 1.1F, 35);
        };
        one.run();
        BeastKit.later(level, next, one);
    }

    /** Ember Volley: three lumps of magma spat in an arc where its fleeing prey is going to be. */
    public static void volley(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        Vec3 m = mouth(mob);
        Vec3 lead = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(18));   // where it will be when the lump lands
        for (int i = -1; i <= 1; i++) {
            Vec3 aim = lead.subtract(m);
            double yaw = Math.atan2(aim.z, aim.x) + Math.toRadians(14 * i);
            double dist = Math.sqrt(aim.x * aim.x + aim.z * aim.z), time = Mth.clamp(dist / 0.85, 12, 30);
            double vh = dist / time, vy = (aim.y + 0.5 * 0.045 * time * time) / time;
            BlockProp.ember(level, mob, m, new Vec3(Math.cos(yaw) * vh, vy, Math.sin(yaw) * vh));
        }
        level.playSound(null, BlockPos.containing(m), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    /** Sail Flare (enraged): its sails flare white-hot; the blast (the move's ring) throws everyone back, a ring of small pillars bursts out, and it is faster. */
    public static void flare(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, false));
        mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, false, false));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            Vec3 at = mob.position().add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5);
            BlockPos g = ground(level, at.x, mob.getY(), at.z);
            if (g != null) BlockProp.pillar(level, mob, new Vec3(at.x, g.getY() + 1, at.z), 0.7F, 20);
        }
        Vec3 c = mob.position().add(0, mob.getBbHeight() * 0.7, 0);
        level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 120, 3, 2, 3, 0.15);
        level.playSound(null, mob.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3.0F, 0.4F);
        for (Player p : level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(7), q -> q.isAlive() && !q.isSpectator())) p.setSecondsOnFire(5);
    }

    /** Grapple Drag: if its jaws closed on its prey, it drags it backward along the ground, burning, for a second, then flings it. */
    public static void grapple(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 h = mouth(mob);
        if (t == null || t.position().add(0, 1, 0).distanceTo(h) > 5.0) return;
        Vec3 back = BeastBody.forward(mob).scale(-1);
        BeastKit.push(mob, back.scale(0.32), 24);
        for (int k = 0; k < 24; k++) {
            int tick = k;
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive() || !t.isAlive()) return;
                Vec3 jaw = mouth(mob);
                BlockPos g = ground(level, jaw.x, mob.getY(), jaw.z);
                double y = g == null ? t.getY() : g.getY() + 1.0;
                t.teleportTo(jaw.x, y, jaw.z);
                t.setDeltaMovement(Vec3.ZERO);
                t.hurtMarked = true;
                level.sendParticles(ParticleTypes.FLAME, jaw.x, y + 0.6, jaw.z, 6, 0.4, 0.3, 0.4, 0.02);
                if (tick % 8 == 0) {
                    BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.COMBO);
                    t.setSecondsOnFire(3);
                }
                if (tick == 23) {   // the fling
                    Vec3 f = BeastBody.forward(mob);
                    BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.GRAB);
                    t.setDeltaMovement(f.x * 1.8, 0.9, f.z * 1.8);
                    t.hurtMarked = true;
                }
            });
        }
    }
}
