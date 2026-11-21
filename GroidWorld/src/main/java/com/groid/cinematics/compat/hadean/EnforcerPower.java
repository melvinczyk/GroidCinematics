package com.groid.cinematics.compat.hadean;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import vzling.hadean.breathe.entity.misc.FlameExplodeEntity;
import vzling.hadean.breathe.entity.projectile.FlamesoulSkullEntity;
import vzling.hadean.breathe.init.ModSoundEvent;
import vzling.lib.init.VLMobEffect;
import vzling.lib.particle.HorizontalRippleParticleOptions;
import vzling.lib.particle.SpinTrailParticleOptions;

/**
 * <b>The Enforcer's armor</b> (Hadean Breathe's own set: hood, chestplate, leggings, boots). Ignis's sworn sword fought with fire and his
 * fists; its wearer does too, with the mod's own workings (its skulls and flame bursts already answer to whoever cast them):
 * <ul>
 * <li><b>Flamesoul Skulls</b>: three volleys of three burning skulls in a fan at what the wearer looks at.</li>
 * <li><b>Flame Tornado</b>: his spin. Four seconds as a whirlwind of fire (drawn with his own tornado): everything close is struck over and
 * over, set alight and left reeling, and every blow mends the wearer; they move quicker while it turns.</li>
 * <li><b>Hellfire Uppercut</b> (third key): thrown up on a rising fist, and down again into the ground: rings of his flame bursts break out
 * round where they land.</li>
 * <li><b>Fist Barrage</b> (fourth key): his barrage: a step in, ten blows of his burning fists into whatever is ahead, and the last thrown upward
 * with one of his flame bursts.</li>
 * </ul>
 */
public final class EnforcerPower extends ArmorPower {
    private static final int SPIN = 80;

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 160 : slot == Powers.ULTIMATE ? 500 : slot == Powers.THIRD ? 300 : 260;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) return skulls(level, p);
        if (slot == Powers.FOURTH) return barrage(level, p);
        if (slot == Powers.ULTIMATE) {
            Powers.loop(p, "enforcer_spin");
            level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2F, 0.6F);
            u.data.put("spin", SPIN);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SPIN, 1, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, SPIN + 40, 0, false, false));
            return true;
        }
        return uppercut(level, p, u);
    }

    /**
     * Fist Barrage: his barrage. A step in behind the guard, then his fists driven into whatever is ahead every two ticks (ticks 7 to 25 of
     * enforcer_barrage), each blow leaving his flame on it, and the last thrown upward at tick 30 with one of his flame bursts.
     */
    private static boolean barrage(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "enforcer_barrage");
        level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
        Powers.at(p, 4, () -> {
            Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
            p.setDeltaMovement(f.x * 0.7, 0.05, f.z * 0.7);
            p.hurtMarked = true;
        });
        for (int k = 0; k < 10; k++) {
            int n = k;
            Powers.at(p, 7 + k * 2, () -> {
                Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
                Vec3 fist = p.position().add(f.scale(1.4)).add(0, 1.2, 0);
                level.sendParticles(ParticleTypes.FLAME, fist.x, fist.y, fist.z, 4, 0.2, 0.2, 0.2, 0.04);
                level.sendParticles(ParticleTypes.CRIT, fist.x, fist.y, fist.z, 3, 0.2, 0.2, 0.2, 0.2);
                level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.7F, 0.8F + n * 0.04F);
                for (LivingEntity v : Powers.foes(p, fist, 2.4, 2))
                    if (Powers.hit(p, v, 3F, p.position(), 0.05, 0.02)) v.setSecondsOnFire(2);
            });
        }
        Powers.at(p, 30, () -> {
            Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
            Vec3 c = p.position().add(f.scale(1.6));
            FlameExplodeEntity burst = new FlameExplodeEntity(level, p, 8);
            burst.setPos(c.x, c.y, c.z);
            level.addFreshEntity(Powers.own(burst, p));
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 0.9F);
            for (LivingEntity v : Powers.foes(p, c, 2.6, 2.5)) Powers.hit(p, v, 12F, p.position(), 0.4, 1.2);
        });
        return true;
    }

    private static boolean skulls(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "enforcer_skulls");
        level.playSound(null, p.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.8F, 0.8F);
        LivingEntity aimed = Powers.aimed(p, 32);
        for (int volley = 0; volley < 3; volley++) {
            Powers.at(p, 8 + volley * 4, () -> {
                Vec3 from = p.getEyePosition().add(p.getLookAngle().scale(0.6)).add(0, 0.2, 0);
                Vec3 dir = aimed != null && aimed.isAlive() ? aimed.getBoundingBox().getCenter().subtract(from).normalize() : p.getLookAngle();
                for (int i = 0; i < 3; i++) {
                    Vec3 d = dir.yRot((i - 1) * 25F * (float) Math.PI / 180F);
                    FlamesoulSkullEntity skull = new FlamesoulSkullEntity(p, level, false);
                    skull.setPos(from);
                    skull.shoot(d.x, d.y, d.z, 1.1F, 0F);
                    level.addFreshEntity(Powers.own(skull, p));
                }
                level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9F, 0.8F);
            });
        }
        return true;
    }

    private static boolean uppercut(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "enforcer_uppercut");
        level.playSound(null, p.blockPosition(), ModSoundEvent.HEAVY_SWING.get(), SoundSource.PLAYERS, 1.2F, 0.9F);
        // the rising fist: whatever is just ahead goes up with it
        for (LivingEntity v : Powers.foes(p, p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(1.5)), 2.2, 2))
            Powers.hit(p, v, 10F, p.position(), 0.2, 1.0);
        p.setDeltaMovement(p.getDeltaMovement().x * 0.3, 1.0, p.getDeltaMovement().z * 0.3);
        p.hurtMarked = true;
        u.noFallUntil = level.getGameTime() + 100;
        u.data.put("upAt", level.getGameTime());
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        Integer spin = u.get("spin");
        if (spin != null) spin(level, p, u, spin);
        Long up = u.get("upAt");
        if (up != null) {
            long since = level.getGameTime() - up;
            Powers.noKick(p);
            if (since == 10) {
                // the top: down into the ground
                p.setDeltaMovement(p.getDeltaMovement().x, -1.6, p.getDeltaMovement().z);
                p.hurtMarked = true;
            }
            if (since > 10 && (p.onGround() || since > 60)) {
                u.data.remove("upAt");
                land(level, p);
            }
        }
    }

    private static void spin(ServerLevel level, ServerPlayer p, Powers.Use u, int left) {
        if (left <= 0 || !p.isAlive()) {
            u.data.remove("spin");
            Powers.stopLoop(p);
            return;
        }
        u.data.put("spin", left - 1);
        Vec3 c = p.position();
        // his own fire: flames thrown out of the turn, the trail of the spin
        for (int i = 0; i < 4; i++)
            level.sendParticles(ParticleTypes.FLAME, c.x + (level.random.nextDouble() - 0.5) * 2.5, c.y, c.z + (level.random.nextDouble() - 0.5) * 2.5, 0, 0, 0.5, 0, 1);
        level.sendParticles(new SpinTrailParticleOptions(217, 76, 29, 40, 0.25F, (level.random.nextDouble() - 0.5) * 4.0, 4.0F), c.x, c.y + 1, c.z, 0,
                (level.random.nextDouble() - 0.5) * 2 + p.getDeltaMovement().x, (level.random.nextDouble() - 0.5) * 2, (level.random.nextDouble() - 0.5) * 2 + p.getDeltaMovement().z, 1);
        if (left % 4 == 0) level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_BURN, SoundSource.PLAYERS, 0.7F, 0.6F + level.random.nextFloat() * 0.3F);
        if (left % 6 == 0) Powers.shake(level, c, 6, 0.15F, 4);
        if (left % 4 != 0) return;
        for (LivingEntity v : Powers.foes(p, c, 3.2, 2)) {
            if (!Powers.hit(p, v, 2.5F + v.getMaxHealth() * 0.006F, c, 0, 0)) continue;
            p.heal(0.6F);
            v.setSecondsOnFire(5);
            MobEffectInstance had = v.getEffect(VLMobEffect.VERTIGO.get());
            v.addEffect(new MobEffectInstance(VLMobEffect.VERTIGO.get(), had != null ? had.getDuration() + 5 : 20, 0, false, false));
            v.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static void land(ServerLevel level, ServerPlayer p) {
        Vec3 c = p.position();
        Powers.anim(p, "enforcer_slam");
        level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.7F);
        level.playSound(null, p.blockPosition(), ModSoundEvent.PUNCH.get(), SoundSource.PLAYERS, 1.5F, 0.8F);
        Powers.shake(level, c, 14, 0.9F, 14);
        level.sendParticles(new HorizontalRippleParticleOptions(8F, 15), c.x, c.y + 0.5, c.z, 0, 0, 0, 0, 0);
        for (LivingEntity v : Powers.foes(p, c, 2.6, 2)) Powers.hit(p, v, 12F, c, 0.8, 0.5);
        // his rings of flame bursts, each a little later and wider than the last
        for (int ring = 0; ring < 3; ring++) {
            double off = level.random.nextDouble() * Math.PI, dist = 3.5 + ring * 1.5;
            int life = 20 + ring * 4;
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI * 2 / 16 + off;
                FlameExplodeEntity burst = new FlameExplodeEntity(level, p, life);
                burst.setPos(c.x - Math.sin(a) * dist, c.y, c.z + Math.cos(a) * dist);
                level.addFreshEntity(Powers.own(burst, p));
            }
        }
    }
}
