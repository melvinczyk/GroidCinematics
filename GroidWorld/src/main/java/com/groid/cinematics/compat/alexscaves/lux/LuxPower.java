package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The Bone King's armor</b> (the Luxtructosaurus's set). Its wearer fights as the Titan does:
 * <ul>
 * <li><b>Primordial Breath</b>: the Titan's spew of flame, a cone along the look for two and a half seconds; what it touches burns.</li>
 * <li><b>Titan Stomp</b>: its leap, then the landing: the ground erupts in rings of magma round them, throwing and burning all on it.</li>
 * <li><b>Wrath of the Mountain</b> (third key): its roar, and tephra rains on every foe near. Drawn, not the mod's own tephra: that
 * one's blast breaks blocks.</li>
 * <li><b>Primordial Meteor</b> (fourth key): one great stone called down on where they aim: marked, falling, and a blast that throws
 * everything near and leaves the ground erupting. Breaks nothing.</li>
 * <li>Always: fire and lava do not hurt them, and they take no fall from their own leap.</li>
 * </ul>
 */
public final class LuxPower extends ArmorPower {
    private static final int BREATH_TICKS = 50;

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 160 : slot == Powers.ULTIMATE ? 480 : slot == Powers.THIRD ? 600 : 700;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) {
            Powers.loop(p, "boros_breath");
            Powers.sound(level, p.position(), "alexscaves:luxtructosaurus_breath", 1.2F, 1.1F);
            u.data.put("breath", BREATH_TICKS);
            return true;
        }
        if (slot == Powers.THIRD) return wrath(level, p);
        if (slot == Powers.FOURTH) return meteor(level, p);
        Powers.anim(p, "realm_smash");
        Powers.sound(level, p.position(), "alexscaves:luxtructosaurus_jump", 1.1F, 1.2F);
        Powers.at(p, 6, () -> {
            p.setDeltaMovement(p.getDeltaMovement().x * 0.3, 1.35, p.getDeltaMovement().z * 0.3);
            p.hurtMarked = true;
            Vec3 c = p.position();
            level.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 0.2, c.z, 20, 0.6, 0.1, 0.6, 0.05);
            u.data.put("stomp", 1);
            u.data.put("stompAt", level.getGameTime());
        });
        u.noFallUntil = level.getGameTime() + 20 * 8;
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (u.get("breath") != null) breath(level, p, u);
        Integer stomp = u.get("stomp");
        if (stomp == null) return;
        long since = level.getGameTime() - (Long) u.get("stompAt");
        Powers.noKick(p);
        if (stomp == 1 && (since > 9 && p.getDeltaMovement().y < 0.15 || since > 30)) {
            u.data.put("stomp", 2);
            Vec3 look = p.getLookAngle();
            p.setDeltaMovement(look.x * 0.4, -2.2, look.z * 0.4);
            p.hurtMarked = true;
        } else if (stomp == 2) {
            level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 0.5, p.getZ(), 3, 0.2, 0.3, 0.2, 0.01);
            if (p.onGround() || p.isInWater() || since > 80) {
                u.data.remove("stomp");
                stomp(level, p);
            }
        }
    }

    @Override
    public float hurt(ServerPlayer p, DamageSource source, float amount, Powers.Use u) {
        if (source.is(DamageTypeTags.IS_FIRE)) {
            p.clearFire();
            return 0;
        }
        return amount;
    }

    /** One tick of the spew: the Titan's flame thrown along the look, burning what is in the cone. */
    private static void breath(ServerLevel level, ServerPlayer p, Powers.Use u) {
        int left = u.get("breath");
        if (left <= 0 || !p.isAlive()) {
            u.data.remove("breath");
            Powers.stopLoop(p);
            return;
        }
        u.data.put("breath", left - 1);
        Vec3 look = p.getLookAngle();
        Vec3 mouth = p.getEyePosition().add(look.scale(0.5)).add(0, -0.2, 0);
        for (int i = 0; i < 4; i++) {
            Vec3 v = look.scale(0.6 + level.random.nextDouble() * 0.35).add((level.random.nextDouble() - 0.5) * 0.2, (level.random.nextDouble() - 0.5) * 0.2, (level.random.nextDouble() - 0.5) * 0.2);
            level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 0, v.x, v.y, v.z, 1.0);
            if (i == 0) level.sendParticles(ACParticleRegistry.TEPHRA_FLAME.get(), mouth.x, mouth.y, mouth.z, 0, v.x * 0.7, v.y * 0.7, v.z * 0.7, 1.0);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, mouth.x + look.x * 3, mouth.y + look.y * 3, mouth.z + look.z * 3, 2, 0.5, 0.4, 0.5, 0.02);
        if (left % 10 == 0) Powers.sound(level, mouth, "alexscaves:luxtructosaurus_breath", 0.7F, 1.1F + level.random.nextFloat() * 0.2F);
        if (left % 4 != 0) return;
        for (LivingEntity v : Powers.foes(p, mouth, 9, 4)) {
            Vec3 to = v.getBoundingBox().getCenter().subtract(mouth);
            if (to.length() > 8.5 || to.normalize().dot(look) < 0.78 || !p.hasLineOfSight(v)) continue;
            if (Powers.hit(p, v, 4.5F, mouth, 0.15, 0.05)) v.setSecondsOnFire(6);
        }
    }

    /** The landing: magma bursts from the ground in rings round them, everything on it struck, thrown and set alight. */
    private static void stomp(ServerLevel level, ServerPlayer p) {
        Vec3 c = p.position();
        Powers.anim(p, "realm_slam");
        Powers.sound(level, c, "alexscaves:luxtructosaurus_attack_stomp", 1.6F, 1.1F);
        Powers.sound(level, c, "alexscaves:luxtructosaurus_stomp", 1.4F, 1.0F);
        Powers.shake(level, c, 16, 1.0F, 24);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.3, c.z, 1, 0, 0, 0, 0);
        Set<UUID> hit = new HashSet<>();
        for (int k = 1; k <= 7; k++) {
            int ring = k;
            Powers.at(p, k * 2, () -> {
                int n = Math.max(6, Math.round(4F * ring));
                for (int i = 0; i < n; i++) {
                    float a = (float) (i * Math.PI * 2 / n + ring * 0.3);
                    Vec3 at = Powers.floor(level, c.add(Mth.cos(a) * ring * 1.2, 0, Mth.sin(a) * ring * 1.2));
                    level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.1, at.z, 2, 0.2, 0.1, 0.2, 0);
                    level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 4, 0.15, 0.5, 0.15, 0.06);
                    level.sendParticles(ACParticleRegistry.TEPHRA_SMALL.get(), at.x, at.y + 0.2, at.z, 1, 0.2, 0.2, 0.2, 0.1);
                }
                for (LivingEntity v : Powers.foes(p, c, ring * 1.2 + 0.8, 2.5)) {
                    if (v.position().subtract(c).horizontalDistance() < ring * 1.2 - 1.4 || !hit.add(v.getUUID())) continue;
                    if (Powers.hit(p, v, 18F - ring, c, 0.6, 0.8)) v.setSecondsOnFire(5);
                }
            });
        }
    }

    /** The roar, then tephra falls from the sky on every foe near, three stones each. */
    private static boolean wrath(ServerLevel level, ServerPlayer p) {
        List<LivingEntity> foes = Powers.foes(p, p.position(), 20, 10);
        if (foes.isEmpty()) return false;
        Powers.anim(p, "roaring_roar");
        Powers.sound(level, p.position(), "alexscaves:luxtructosaurus_roar", 1.5F, 1.1F);
        Powers.shake(level, p.position(), 12, 0.6F, 30);
        Vec3 e = p.getEyePosition();
        level.sendParticles(ACParticleRegistry.LUXTRUCTOSAURUS_ASH.get(), e.x, e.y + 1, e.z, 30, 2, 1.5, 2, 0.05);
        Powers.at(p, 12, () -> Powers.sound(level, p.position(), "alexscaves:luxtructosaurus_summon", 1.4F, 1F));
        int k = 0;
        for (LivingEntity v : foes) {
            if (k++ >= 8) break;
            for (int i = 0; i < 3; i++) {
                int n = i;
                Powers.at(p, 14 + k * 3 + i * 7, () -> {
                    Vec3 target = v.position().add(n == 0 ? 0 : (level.random.nextDouble() - 0.5) * 3, 0, n == 0 ? 0 : (level.random.nextDouble() - 0.5) * 3);
                    tephra(level, p, Powers.floor(level, target));
                });
            }
        }
        return true;
    }

    /** One stone: a burning streak down from the sky, then its blast where it lands. Breaks nothing. */
    private static void tephra(ServerLevel level, ServerPlayer p, Vec3 land) {
        Powers.sound(level, land, "alexscaves:tephra_whistle", 1F, 1F);
        int fall = 12;
        for (int t = 0; t < fall; t++) {
            double h = 18.0 * (1 - (t + 1) / (double) fall);
            Powers.at(p, t, () -> {
                level.sendParticles(ACParticleRegistry.TEPHRA.get(), land.x, land.y + h, land.z, 1, 0.1, 0.1, 0.1, 0);
                level.sendParticles(ACParticleRegistry.TEPHRA_FLAME.get(), land.x, land.y + h + 0.6, land.z, 3, 0.2, 0.4, 0.2, 0.02);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, land.x, land.y + h + 1.2, land.z, 2, 0.2, 0.3, 0.2, 0.01);
            });
        }
        Powers.at(p, fall, () -> {
            Powers.sound(level, land, "alexscaves:tephra_hit", 1.4F, 1F);
            Powers.shake(level, land, 6, 0.4F, 8);
            level.sendParticles(ParticleTypes.EXPLOSION, land.x, land.y + 0.5, land.z, 2, 0.4, 0.2, 0.4, 0);
            level.sendParticles(ParticleTypes.LAVA, land.x, land.y + 0.2, land.z, 8, 0.8, 0.2, 0.8, 0);
            level.sendParticles(ParticleTypes.FLAME, land.x, land.y + 0.4, land.z, 20, 1.2, 0.4, 1.2, 0.08);
            for (LivingEntity v : Powers.foes(p, land, 2.8, 2.5))
                if (Powers.hit(p, v, 10F, land, 0.5, 0.4)) v.setSecondsOnFire(5);
        });
    }

    /** The fourth move: the ground marked where they aim, then one great stone down out of the sky on a slant, and its blast. */
    private static boolean meteor(ServerLevel level, ServerPlayer p) {
        // the foe under the crosshair, else the nearest foe in front, else where they aim
        LivingEntity aimed = Powers.aimed(p, 32);
        if (aimed == null) aimed = Powers.foes(p, p.position(), 24, 8).stream()
                .filter(v -> v.position().subtract(p.position()).normalize().dot(p.getLookAngle()) > 0.3)
                .min(java.util.Comparator.comparingDouble(v -> v.distanceToSqr(p))).orElse(null);
        Vec3 land = Powers.floor(level, aimed != null ? aimed.position() : Powers.aimPoint(p, 20));
        Powers.anim(p, "roaring_roar");
        Powers.sound(level, p.position(), "alexscaves:luxtructosaurus_summon", 1.5F, 0.8F);
        Powers.sound(level, land, "alexscaves:tephra_whistle", 2F, 0.6F);
        Vec3 dir = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z).normalize();
        Vec3 sky = land.add(dir.scale(-14)).add(0, 30, 0);
        int fall = 30;
        for (int t = 0; t < fall; t++) {
            double k = (t + 1) / (double) fall;
            Vec3 at = sky.lerp(land, k * k);
            Powers.at(p, t, () -> {
                // the mark on the ground, a ring tightening
                double r = 4.5 * (1 - k) + 1;
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI / 5 + k * 3;
                    level.sendParticles(ParticleTypes.FLAME, land.x + Math.cos(a) * r, land.y + 0.1, land.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
                level.sendParticles(ACParticleRegistry.TEPHRA.get(), at.x, at.y, at.z, 3, 0.4, 0.4, 0.4, 0);
                level.sendParticles(ACParticleRegistry.TEPHRA_FLAME.get(), at.x, at.y + 0.8, at.z, 8, 0.6, 0.8, 0.6, 0.03);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.5, at.z, 4, 0.5, 0.6, 0.5, 0.01);
                level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 1, 0.4, 0.4, 0.4, 0);
            });
        }
        Powers.at(p, fall, () -> {
            Powers.sound(level, land, "alexscaves:tephra_hit", 2F, 0.6F);
            Powers.sound(level, land, "alexscaves:luxtructosaurus_attack_stomp", 1.8F, 0.8F);
            Powers.shake(level, land, 22, 1.2F, 30);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, land.x, land.y + 0.5, land.z, 2, 0.6, 0.2, 0.6, 0);
            level.sendParticles(ParticleTypes.LAVA, land.x, land.y + 0.3, land.z, 30, 2, 0.4, 2, 0);
            level.sendParticles(ParticleTypes.FLAME, land.x, land.y + 0.5, land.z, 80, 3, 0.6, 3, 0.15);
            level.sendParticles(ACParticleRegistry.LUXTRUCTOSAURUS_ASH.get(), land.x, land.y + 2, land.z, 40, 3, 2, 3, 0.05);
            for (LivingEntity v : Powers.foes(p, land, 6, 4)) {
                double d = v.position().distanceTo(land);
                if (Powers.hit(p, v, (float) (26 - d * 2.5), land, 1.2, 0.9)) v.setSecondsOnFire(8);
            }
        });
        // the ground keeps erupting round the crater
        for (int k = 1; k <= 4; k++) {
            int n = k;
            Powers.at(p, fall + n * 6, () -> {
                for (int i = 0; i < 8; i++) {
                    double a = level.random.nextDouble() * Math.PI * 2, r = 1.5 + level.random.nextDouble() * 4;
                    Vec3 at = Powers.floor(level, land.add(Math.cos(a) * r, 0, Math.sin(a) * r));
                    level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.1, at.z, 2, 0.2, 0.1, 0.2, 0);
                    level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 5, 0.15, 0.6, 0.15, 0.08);
                }
                for (LivingEntity v : Powers.foes(p, land, 5.5, 3))
                    if (Powers.hit(p, v, 3F, land, 0.1, 0.3)) v.setSecondsOnFire(4);
            });
        }
        return true;
    }
}
