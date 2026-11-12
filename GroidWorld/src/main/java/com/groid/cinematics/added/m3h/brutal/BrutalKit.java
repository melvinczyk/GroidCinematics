package com.groid.cinematics.added.m3h.brutal;

import com.groid.cinematics.added.m3h.M3hBoot;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: what the M3H monsters' brutal moves are built from (docs/proposals/M3H_BRUTAL_ATTACKS.md), in the originals' manner: an animation, and blows queued at
 * set seconds into it (scaled with it by M3hBoot.SPEED). The world effects (honey, ice walls, gas, fire, mines, thrown slabs) are each used by one monster;
 * blocks placed are always put back as they were.
 */
public final class BrutalKit {
    private BrutalKit() {}

    // ---- timing ---------------------------------------------------------------------------------------------------------------------------------------

    /** Plays a one-shot (the original's setAnimation) for {@code seconds} of its own clock, held still as the originals hold a monster in a move. */
    public static void play(LivingEntity e, String anim, double seconds) {
        try {
            e.getClass().getMethod("setAnimation", String.class).invoke(e, anim);
        } catch (ReflectiveOperationException ignored) {
            // not an M3H body
        }
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks(seconds), 10, false, false));
    }

    /** Server ticks for {@code seconds} of an animation at M3hBoot.SPEED. */
    public static int ticks(double seconds) {
        return Math.max(1, (int) Math.round(seconds * 20 / M3hBoot.SPEED));
    }

    /** Runs {@code work} {@code seconds} into the move (on the animation's clock), if the monster is still alive then. */
    public static void at(LivingEntity e, double seconds, Runnable work) {
        M3hBoot.queueServerWork(Math.max(1, (int) Math.round(seconds * 20)), () -> {
            if (e.isAlive()) work.run();
        });
    }

    /** Runs {@code work} each server tick for {@code seconds} of move time from {@code from} (the tick index passed in): a dash's push, a beam's sweep. */
    public static void every(LivingEntity e, double from, double seconds, IntConsumer work) {
        int start = ticks(from), n = ticks(seconds);
        for (int i = 0; i < n; i++) {
            int k = i;
            M3hBoot.queueServerTicks(start + i, () -> {
                if (e.isAlive()) work.accept(k);
            });
        }
    }

    /** Runs {@code work} every {@code every} seconds from {@code from} to {@code to} (the index passed in). */
    public static void each(LivingEntity e, double from, double to, double every, IntConsumer work) {
        int i = 0;
        for (double t = from; t <= to + 1e-6; t += every) {
            int k = i++;
            at(e, t, () -> work.accept(k));
        }
    }

    // ---- geometry ---------------------------------------------------------------------------------------------------------------------------------------

    public static LivingEntity target(LivingEntity e) {
        return e instanceof Mob m ? m.getTarget() : null;
    }

    /** A point {@code fwd} ahead of its body (scaled with it), {@code up} above its feet. */
    public static Vec3 ahead(LivingEntity e, double fwd, double up) {
        float r = e.yBodyRot * Mth.DEG_TO_RAD;
        return e.position().add(-Mth.sin(r) * fwd, up, Mth.cos(r) * fwd);
    }

    public static Vec3 dirTo(Entity from, Vec3 to) {
        Vec3 d = new Vec3(to.x - from.getX(), 0, to.z - from.getZ());
        return d.lengthSqr() < 1e-6 ? Vec3.directionFromRotation(0, from.getYRot()) : d.normalize();
    }

    public static void face(LivingEntity e, Vec3 at) {
        float yaw = (float) (Mth.atan2(at.z - e.getZ(), at.x - e.getX()) * Mth.RAD_TO_DEG) - 90F;
        e.setYRot(yaw);
        e.yBodyRot = yaw;
        e.yHeadRot = yaw;
        com.groid.cinematics.added.m3h.M3hDirector.relock(e);
    }

    public static double ground(ServerLevel l, double x, double z) {
        return l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    public static double size(LivingEntity e) {
        return e.getBbWidth() * 0.5;
    }

    // ---- blows ----------------------------------------------------------------------------------------------------------------------------------------

    /** A blow: everything but M3H monsters within {@code r} (scaled) of {@code c} takes {@code dmg} (times M3hBoot.power), thrown {@code kb} away and {@code lift} up. */
    public static List<LivingEntity> hit(LivingEntity e, Vec3 c, double r, float dmg, double kb, double lift, Consumer<LivingEntity> also) {
        List<LivingEntity> hits = new ArrayList<>();
        double rr = r * M3hBoot.SCALE;
        for (LivingEntity v : e.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(rr + 2), x -> x != e && x.isAlive() && !isM3h(x))) {
            if (v.getBoundingBox().distanceToSqr(c) > rr * rr) continue;
            if (v instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (dmg > 0 && v.hurt(e.damageSources().mobAttack(e), dmg * M3hBoot.power(e))) {
                Vec3 away = dirTo(e, v.position()).scale(kb);
                v.setDeltaMovement(v.getDeltaMovement().add(away.x, lift, away.z));
                v.hurtMarked = true;
            }
            if (also != null) also.accept(v);
            hits.add(v);
        }
        return hits;
    }

    public static boolean isM3h(Entity e) {
        return e.getType().builtInRegistryHolder().key().location().getPath().startsWith("m3h_");
    }

    /** Hits along a segment {@code a}-{@code b}, {@code r} either side. */
    public static void hitLine(LivingEntity e, Vec3 a, Vec3 b, double r, float dmg, double kb, double lift, Consumer<LivingEntity> also) {
        double len = a.distanceTo(b);
        int n = Math.max(1, (int) (len / (r * M3hBoot.SCALE)));
        java.util.Set<LivingEntity> done = new java.util.HashSet<>();
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.lerp(b, i / (double) n);
            for (LivingEntity v : hit(e, p, r, 0, 0, 0, null)) {
                if (!done.add(v)) continue;
                v.invulnerableTime = 0;
                if (v.hurt(e.damageSources().mobAttack(e), dmg * M3hBoot.power(e))) {
                    Vec3 away = dirTo(e, v.position()).scale(kb);
                    v.setDeltaMovement(v.getDeltaMovement().add(away.x, lift, away.z));
                    v.hurtMarked = true;
                }
                if (also != null) also.accept(v);
            }
        }
    }

    public static Consumer<LivingEntity> effect(net.minecraft.world.effect.MobEffect fx, int ticks, int amp) {
        return v -> v.addEffect(new MobEffectInstance(fx, ticks, amp));
    }

    // ---- presence -------------------------------------------------------------------------------------------------------------------------------------

    public static ServerLevel sl(Entity e) {
        return (ServerLevel) e.level();
    }

    public static void fx(Entity e, ParticleOptions p, Vec3 at, int n, double spread, double speed) {
        sl(e).sendParticles(p, at.x, at.y, at.z, n, spread, spread * 0.5, spread, speed);
    }

    public static void blockFx(Entity e, BlockState s, Vec3 at, int n, double spread) {
        fx(e, new BlockParticleOption(ParticleTypes.BLOCK, s), at, n, spread, 0.3);
    }

    public static void sound(Entity e, SoundEvent s, float vol, float pitch) {
        e.level().playSound(null, e.getX(), e.getY(), e.getZ(), s, SoundSource.HOSTILE, vol, pitch);
    }

    public static void soundAt(Entity e, Vec3 at, SoundEvent s, float vol, float pitch) {
        e.level().playSound(null, at.x, at.y, at.z, s, SoundSource.HOSTILE, vol, pitch);
    }

    // ---- world --------------------------------------------------------------------------------------------------------------------------------------

    /** Sets a block for {@code seconds} (move time) if what is there now is air or replaceable, then puts the old one back if ours is still there. */
    public static void temp(LivingEntity e, BlockPos p, BlockState s, double seconds) {
        ServerLevel l = sl(e);
        BlockState old = l.getBlockState(p);
        if (!old.isAir() && !old.canBeReplaced()) return;
        l.setBlock(p, s, 3);
        M3hBoot.queueServerWork((int) Math.round(seconds * 20), () -> {
            if (l.getBlockState(p).is(s.getBlock())) l.setBlock(p, old, 3);
        });
    }

    /** Swaps the ground block (the solid one under {@code p}) for {@code s} for a while, then puts it back. */
    public static void tempGround(LivingEntity e, BlockPos top, BlockState s, double seconds) {
        ServerLevel l = sl(e);
        BlockPos p = top.below();
        BlockState old = l.getBlockState(p);
        if (old.isAir() || old.hasBlockEntity() || old.getDestroySpeed(l, p) < 0 || old.is(net.minecraft.tags.BlockTags.WITHER_IMMUNE)) return;
        l.setBlock(p, s, 3);
        M3hBoot.queueServerWork((int) Math.round(seconds * 20), () -> {
            if (l.getBlockState(p).is(s.getBlock())) l.setBlock(p, old, 3);
        });
    }

    /** The top of the ground at x, z: the first air above solid. */
    public static BlockPos top(Entity e, double x, double z) {
        return BlockPos.containing(x, ground(sl(e), x, z), z);
    }

    /** Breaks the soft blocks in a box ahead (only with mobGriefing; never anything harder than {@code hardness} or wither-proof). */
    public static void smash(LivingEntity e, Vec3 c, int r, int h, float hardness) {
        ServerLevel l = sl(e);
        if (!l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = BlockPos.containing(c);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-r, 0, -r), o.offset(r, h, r))) {
            BlockState s = l.getBlockState(p);
            if (s.isAir() || s.is(net.minecraft.tags.BlockTags.WITHER_IMMUNE)) continue;
            float d = s.getDestroySpeed(l, p);
            if (d >= 0 && d <= hardness) l.destroyBlock(p, false, e);
        }
    }

    /**
     * Throws a block (a torn-up slab, a boulder) in an arc to land at {@code at} after about {@code flight} ticks; when it comes down it bursts ({@code land}),
     * and whatever it set down is cleared.
     */
    public static void hurl(LivingEntity e, Vec3 from, Vec3 at, BlockState s, int flight, Consumer<Vec3> land) {
        ServerLevel l = sl(e);
        FallingBlockEntity b = FallingBlockEntity.fall(l, BlockPos.containing(from), s);
        b.dropItem = false;
        b.setHurtsEntities(2.0F, 40);
        double g = 0.04, t = flight;
        Vec3 d = at.subtract(b.position());
        b.setDeltaMovement(d.x / t, (d.y + 0.5 * g * t * t) / t, d.z / t);
        b.hurtMarked = true;
        watchFall(e, b, s, land, 0);
    }

    private static void watchFall(LivingEntity e, FallingBlockEntity b, BlockState s, Consumer<Vec3> land, int age) {
        M3hBoot.queueServerTicks(1, () -> {
            if (b.isRemoved() || b.onGround() || age > 120) {
                Vec3 p = b.position();
                BlockPos bp = b.blockPosition();
                if (sl(e).getBlockState(bp).is(s.getBlock())) sl(e).setBlock(bp, Blocks.AIR.defaultBlockState(), 3);
                if (!b.isRemoved()) b.discard();
                land.accept(p);
                return;
            }
            watchFall(e, b, s, land, age + 1);
        });
    }

    /** Holds {@code v} at a point the monster carries ({@code where}) every tick for {@code seconds}: a grab. Ends early if either dies. */
    public static void hold(LivingEntity e, LivingEntity v, double seconds, java.util.function.Supplier<Vec3> where) {
        int n = ticks(seconds);
        for (int i = 0; i < n; i++) {
            M3hBoot.queueServerTicks(1 + i, () -> {
                if (!e.isAlive() || !v.isAlive()) return;
                Vec3 w = where.get();
                v.teleportTo(w.x, w.y, w.z);
                v.setDeltaMovement(Vec3.ZERO);
                v.hurtMarked = true;
                v.fallDistance = 0;
            });
        }
    }
}
