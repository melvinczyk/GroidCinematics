package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.beast.fx.Cfx;
import com.groid.cinematics.added.m3h.entity.WeakThunderboltEntity;
import com.groid.cinematics.added.mhef.BlockProp;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.258: what Khezu's moves do beyond their blows (BeastKits has the moves, tools/khezu_anims.py their clips; docs/beasts/KHEZU.md).
 * Every effect is its body or a real thing: the ground's own blocks ({@link BlockProp} debris), the mod's own {@link WeakThunderboltEntity} (the
 * spat bolts) and its Shock Shield entity. Particles only decorate. The Wild Assault stays the mod's own procedure (its clip is ours).
 */
public final class KhezuMoves {
    private KhezuMoves() {}

    private static int at(double secs) {
        return Math.max(1, (int) Math.round(secs * 20 / M3hCombat.TEMPO));
    }

    private static Vec3 zone(Mob mob, String name, double fwd) {
        Vec3 z = BeastKit.zone(mob, name);
        return z != null ? z : mob.position().add(BeastBody.forward(mob).scale(fwd));
    }

    private static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 2, z).mutable();
        for (int i = 0; i < 7; i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.isSolidRender(level, p) && !s.hasBlockEntity()) return p.immutable();
        }
        return null;
    }

    private static void fling(ServerLevel level, Mob mob, double x, double z, Vec3 vel, float size) {
        BlockPos g = ground(level, x, mob.getY(), z);
        if (g == null) return;
        BlockProp.debris(level, mob, level.getBlockState(g), new Vec3(x, g.getY() + 1.05, z), vel, size);
    }

    /** The ground cracked open round {@code c}: n chunks of it flung out and up from a ring r0..r1. */
    private static void crater(ServerLevel level, Mob mob, Vec3 c, int n, double r0, double r1, double up) {
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = r0 + level.random.nextDouble() * (r1 - r0);
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.10 + level.random.nextDouble() * 0.2);
            fling(level, mob, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, out.add(0, up + level.random.nextDouble() * 0.3, 0), 0.45F + level.random.nextFloat() * 0.4F);
        }
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
    }

    /** Static spitting off the ground in a ring of radius r round c (decoration for a blow that has already landed). */
    private static void sparks(ServerLevel level, Vec3 c, double r) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 0.3, c.z, (int) (14 + r * 10), r * 0.5, 0.25, r * 0.5, 0.08);
        Cfx.spawn(level, Cfx.Kind.RING, c.add(0, 0.15, 0), 0xCFE8FF, (float) (r * 2), 0);
    }

    private static void hurtNear(ServerLevel level, Mob mob, Vec3 c, double r, BeastDamage.Move m, double knock, double up, boolean paralyse) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, 2.0, r), q -> q.isAlive() && !q.isSpectator() && !q.isCreative())) {
            if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, m)) {
                if (paralyse) p.addEffect(new MobEffectInstance(M3hMobEffects.PARALYZED.get(), 50, 0, true, false));
                if (knock > 0 || up > 0) {
                    Vec3 out = new Vec3(p.getX() - c.x, 0, p.getZ() - c.z);
                    out = out.lengthSqr() < 1e-4 ? Vec3.ZERO : out.normalize();
                    p.setDeltaMovement(out.x * knock, up, out.z * knock);
                    p.hurtMarked = true;
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the moves

    /** Wing Clap: the wings meet in front of it: a crack of current between them, the air thrown out. */
    public static void clap(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 a = zone(mob, "right_wing", 4), b = zone(mob, "left_wing", 4);
        Vec3 c = a.add(b).scale(0.5);
        sparks(level, c, 2.2);
        level.playSound(null, BlockPos.containing(c), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.6F);
        hurtNear(level, mob, c, 2.4, BeastDamage.Move.WAVE, 1.1, 0.35, false);
    }

    /** Pale Stamp: each foot that comes down cracks the ground and spits static. */
    public static void stamp(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 l = zone(mob, "left_leg", 1), r = zone(mob, "right_leg", 1);
        crater(level, mob, l, 7, 0.7, 2.2, 0.4);
        sparks(level, l, 2.5);
        BeastKit.later(level, at(0.5), () -> {
            if (!mob.isAlive()) return;
            crater(level, mob, r, 7, 0.7, 2.2, 0.4);
            sparks(level, r, 2.5);
            hurtNear(level, mob, mob.position(), 3.6, BeastDamage.Move.SLAM, 0.9, 0.45, false);
        });
    }

    /** Belly Flop: the ground rings under its chest: a crater and a ring of current. */
    public static void flop(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = zone(mob, "body", 3);
        crater(level, mob, c, 16, 1.2, 4.2, 0.55);
        sparks(level, c, 4.0);
        hurtNear(level, mob, c, 4.5, BeastDamage.Move.SLAM, 1.4, 0.55, false);
    }

    /** Thunder Nova: the ground bursts round it and the ring of current paralyses what it catches. */
    public static void nova(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = mob.position();
        crater(level, mob, c, 22, 1.5, 7.5, 0.6);
        for (int i = 0; i < 3; i++) sparks(level, c, 3.0 + i * 2.5);
        level.playSound(null, mob.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 3.0F, 1.1F);
        hurtNear(level, mob, c, 8.0, BeastDamage.Move.WAVE, 1.6, 0.6, true);
    }

    /** Shock Shield: it breaks out of its curled ball and the shield of current stands round it (the mod's own entity). */
    public static void shield(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Entity e = ((EntityType<?>) M3hEntities.SHOCK_SHIELD.get()).spawn(level, BlockPos.containing(mob.getX(), mob.getY(), mob.getZ()), MobSpawnType.MOB_SUMMONED);
        if (e != null) e.setYRot(level.random.nextFloat() * 360F);
        sparks(level, mob.position(), 3.0);
    }

    private static void bolt(ServerLevel level, Mob mob) {
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        Vec3 from = BeastKit.zone(mob, "head") != null ? BeastKit.zone(mob, "head") : mob.getEyePosition();
        Vec3 d = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(from).normalize();
        WeakThunderboltEntity b = new WeakThunderboltEntity(M3hEntities.WEAK_THUNDERBOLT.get(), level);
        b.setOwner(mob);
        b.setBaseDamage(BeastDamage.amount(mob, BeastDamage.Move.SHOT) / 2.2);
        b.setSilent(true);
        b.setPos(from.x, from.y, from.z);
        b.shoot(d.x, d.y, d.z, 2.0F, 0.0F);
        level.addFreshEntity(b);
        level.playSound(null, mob.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.5F, 1.3F);
    }

    /** Thunder Bolts: three bolts spat as the head thrusts, 0.17 authored seconds apart (its clip's three thrusts). */
    public static void spit(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        bolt(level, mob);
        for (int i = 1; i <= 2; i++) BeastKit.later(level, at(0.17 * i), () -> {
            if (mob.isAlive()) bolt(level, mob);
        });
    }

    /** Wing Clap, Stamp and the rest have no more to them; the Static Leap lands in the kit's own blast. */
    public static void cyclone(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        sparks(level, mob.position(), 5.0);
    }
}
