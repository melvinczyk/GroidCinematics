package com.groid.cinematics.compat.legendary.paladin;

import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.miauczel.legendary_monsters.Particle.custom.SoulSweepParticle;
import net.miauczel.legendary_monsters.Particle.custom.SoulSweepRedParticle;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.FallingSoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.SoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.SoulPillarEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownPhantomDaggerEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntConsumer;

/**
 * What the Paladin's blades share: his beats at the holder's pace, and his blows as he deals them (his sweep, his arcs, his soul pillars,
 * blades and daggers). The player's animations are his own clips retargeted at {@link #SPEED} (tools/paladin_retarget.py), so a beat of his
 * at tick {@code t} of a clip lands at {@link #beat}(t) of the holder's move, with the animation.
 */
final class PaladinMoves {
    /** The holder's pace over his (tools/gen_power_anims.py PALADIN_SPEED). */
    static final float SPEED = 1.25F;
    /** The blades' weight over the mod's own numbers. */
    static final float WEIGHT = 1.4F;

    private PaladinMoves() {}

    /** His tick {@code t} of a clip, at the holder's pace. */
    static int beat(int t) {
        return Math.round(t / SPEED);
    }

    static ParticleOptions particle(String name, ParticleOptions fallback) {
        var t = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("legendary_monsters", name));
        return t instanceof ParticleOptions o ? o : fallback;
    }

    /** {@code each} runs at every tick from {@code from} (inclusive) to {@code to} (exclusive): one task alive at a time. */
    static void every(ServerPlayer p, int from, int to, IntConsumer each) {
        Powers.at(p, from, new Runnable() {
            int t = from;

            @Override
            public void run() {
                each.accept(t);
                if (++t < to) Powers.at(p, 1, this);
            }
        });
    }

    /** His sweep (createSweep): the wide arc round him, blue or red; {@code back} his reversed one; {@code over} his overhead one. */
    static void sweep(ServerLevel level, ServerPlayer p, boolean red, boolean back, boolean over) {
        float yaw = (float) Math.toRadians(-p.yBodyRot + (over ? 90F : back ? 20F : 180F));
        float pitch = over ? (float) Math.toRadians(-p.getXRot() + 180F) : (back ? -1 : 1) * (float) Math.atan2(3, 1);
        ParticleOptions arc = red ? new SoulSweepRedParticle.SweepData(2F, yaw, pitch) : new SoulSweepParticle.SweepData(2F, yaw, pitch);
        level.sendParticles(arc, p.getX(), p.getY() + p.getBbHeight() / 2 + 1, p.getZ(), 0, 0, 0, 0, 0);
        Powers.sound(level, p.position(), over ? "legendary_monsters:heavy_swing" : "legendary_monsters:posessed_paladin_swing", 1F, 0.75F);
    }

    /** His dash (calculatedDash): a shove along the holder's facing. */
    static void dash(ServerPlayer p, double speed) {
        Vec3 d = Vec3.directionFromRotation(0, p.getYRot());
        p.setDeltaMovement(d.x * speed, Math.max(p.getDeltaMovement().y, 0.05), d.z * speed);
        p.hurtMarked = true;
    }

    /**
     * His arc of a blow, where the holder is: everything within {@code reach} ahead (within {@code arc} degrees; 360: all round) is cut,
     * checked every tick from two before the beat to two after, wherever the holder has got to (a moving holder cuts all along the way);
     * each foe once.
     */
    static void swing(ServerLevel level, ServerPlayer p, int at, double reach, float arc, float dmg, double push, double lift, boolean red) {
        Set<UUID> hit = new HashSet<>();
        double cos = Math.cos(Math.toRadians(arc / 2));
        every(p, Math.max(0, at - 2), at + 3, t -> {
            Vec3 c = p.position(), face = Vec3.directionFromRotation(0, p.getYRot());
            for (LivingEntity v : Powers.foes(p, c, reach + v(p), 3)) {
                Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
                if (arc < 360 && to.lengthSqr() > 0.6 && to.normalize().dot(face) < cos) continue;
                if (!hit.add(v.getUUID())) continue;
                Powers.hit(p, v, dmg, c, push, lift);
                Vec3 b = v.getBoundingBox().getCenter();
                level.sendParticles(particle(red ? "soul_strike_red" : "soul_strike", ParticleTypes.SOUL_FIRE_FLAME), b.x, b.y, b.z, 1, 0, 0, 0, 0);
            }
            if (t == at) Powers.shake(level, c, 8, 0.15F, 8);
        });
    }

    /** How far the holder is moving this tick (a fast holder reaches further). */
    private static double v(ServerPlayer p) {
        return p.getDeltaMovement().horizontalDistance();
    }

    /** His sword driven down ahead: soul pillars in a line from {@code from}, and everything along a 1.5-wide line {@code range} long is cut. */
    static void lineSlam(ServerLevel level, ServerPlayer p, double range, float dmg, int pillars, boolean red) {
        Vec3 c = p.position(), f = Vec3.directionFromRotation(0, p.getYRot());
        Powers.sound(level, c, "legendary_monsters:powerful_sword_impact2", 1F, 1F);
        Powers.shake(level, c, 12, 0.35F, 10);
        for (int i = 0; i < pillars; i++) pillar(level, p, c.add(f.scale(3 + i * 1.25)), i, red);
        for (LivingEntity v : Powers.foes(p, c.add(f.scale(range / 2)), range / 2 + 1.5, 3)) {
            Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
            double along = to.dot(f), across = to.subtract(f.scale(along)).length();
            if (along < -0.5 || along > range + 1 || across > 1.5 + v.getBbWidth() / 2) continue;
            Powers.hit(p, v, dmg, c, 0.4, 0.7);
        }
        level.sendParticles(particle(red ? "soul_explosion_red" : "soul_explosion", ParticleTypes.SOUL), c.x + f.x * 2, c.y + 0.2, c.z + f.z * 2, 1, 0, 0, 0, 0);
    }

    /** One of his soul pillars at {@code at} (on the floor there), {@code delay} ticks on. */
    static void pillar(ServerLevel level, ServerPlayer p, Vec3 at, int delay, boolean red) {
        Double y = PaladinPower.floorY(level, at.x, at.z, p.getY() - 3, p.getY() + 2);
        if (y == null) return;
        level.addFreshEntity(Powers.own(new SoulPillarEntity(level, at.x, y, at.z, (float) Math.toRadians(p.getYRot() + 90F), delay, p, 20,
                8F * WEIGHT, red), p));
    }

    /** His zigzag of blades out ahead (strikeZigzagXBlades): {@code n} blades, a block and a half apart. */
    static void zigzag(ServerLevel level, ServerPlayer p, int n, float dmg, boolean flip, boolean red) {
        float yaw = p.getYRot();
        Vec3 c = p.position(), dir = Vec3.directionFromRotation(0, yaw), side = new Vec3(-dir.z, 0, dir.x);
        for (int i = 0; i < n; i++) {
            double zig = Math.sin(i * 1.3 + (flip ? Math.PI : 0)) * 2;
            Vec3 at = c.add(dir.scale(1.5 + i * 1.4)).add(side.scale(zig));
            blade(level, p, at.x, at.z, (yaw + 90) * Mth.DEG_TO_RAD, i, false, dmg, red);
        }
    }

    static void blade(ServerLevel level, ServerPlayer p, double x, double z, float rot, int delay, boolean falling, float dmg, boolean red) {
        Double y = PaladinPower.floorY(level, x, z, p.getY() - 3, p.getY() + 2);
        if (y == null) return;
        level.addFreshEntity(Powers.own(falling ? new FallingSoulBladeEntity(level, x, y, z, rot, delay, p, dmg, red)
                : new SoulBladeEntity(level, x, y, z, rot, delay, p, dmg, red), p));
    }

    /** His ring on the ground where the blade went in (spawnCircleParticle): soul fire in a circle. */
    static void ring(ServerLevel level, Vec3 c, double r, boolean red) {
        ParticleOptions o = red ? particle("red_soul_flame", ParticleTypes.SOUL_FIRE_FLAME) : ParticleTypes.SOUL_FIRE_FLAME;
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI * 2 / 40;
            level.sendParticles(o, c.x + Math.cos(a) * r, c.y + 0.1, c.z + Math.sin(a) * r, 1, 0, 0.02, 0, 0.01);
        }
    }

    /** His phantom daggers (throwDaggers): {@code n} in a {@code spread}-degree fan at {@code target} (or ahead), coming back to the hand. */
    @SuppressWarnings("unchecked")
    static void daggers(ServerLevel level, ServerPlayer p, LivingEntity target, int n, float spread, float dmg, boolean red) {
        Vec3 o = p.position().add(0, p.getBbHeight() / 2, 0);
        Vec3 aim = target != null && target.isAlive() ? target.getBoundingBox().getCenter().subtract(o) : p.getLookAngle();
        double yaw = Math.atan2(aim.z, aim.x), flat = Math.sqrt(aim.x * aim.x + aim.z * aim.z), pitch = Math.atan2(aim.y, flat);
        var type = (EntityType<? extends ThrownPhantomDaggerEntity>) net.miauczel.legendary_monsters.entity.ModEntities.THROWN_PHANTOM_DAGGER.get();
        for (int i = 0; i < n; i++) {
            double a = yaw + Math.toRadians(spread) * (n == 1 ? 0 : (i / (double) (n - 1) - 0.5));
            Vec3 d = new Vec3(Math.cos(a) * Math.cos(pitch), Math.sin(pitch), Math.sin(a) * Math.cos(pitch));
            ThrownPhantomDaggerEntity dagger = new ThrownPhantomDaggerEntity(type, level);
            dagger.setPos(o.x + d.x, o.y, o.z + d.z);
            dagger.setOwner(p);
            dagger.setReturnEntity(p);
            dagger.setReturnTick(10 + (int) Math.min(20, flat));
            dagger.setDamage(dmg);
            dagger.setRed(red);
            dagger.shoot(d.x, d.y, d.z, 1.6F, 0F);
            level.addFreshEntity(Powers.own(dagger, p));
        }
        Powers.sound(level, o, "legendary_monsters:dagger_throw", 1F, 0.75F);
    }

    /** His leap at a foe (jumpTowardsPosition): up, and across to where it stands (or ahead). */
    static void leap(ServerPlayer p, LivingEntity target, double up) {
        Vec3 d = target != null && target.isAlive() ? target.position().subtract(p.position()).multiply(1, 0, 1)
                : Vec3.directionFromRotation(0, p.getYRot()).scale(6);
        double len = Math.min(d.length(), 10);
        Vec3 dir = d.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getYRot()) : d.normalize();
        p.setDeltaMovement(dir.x * len * 0.11, up, dir.z * len * 0.11);
        p.hurtMarked = true;
    }
}
