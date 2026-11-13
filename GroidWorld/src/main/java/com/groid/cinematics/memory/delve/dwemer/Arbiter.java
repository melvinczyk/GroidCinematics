package com.groid.cinematics.memory.delve.dwemer;

import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.HashSet;
import java.util.Set;

/**
 * Dwarven Arbiter (Dwemer Ruin miniboss): a two-thirds Centurion with a steam lance on each arm and a boiler on its back. Alternating thrusts that
 * re-aim between them; a charge locked onto where you will be; a scalding breath that sweeps after you at a walking pace; a ground smash; a whirl;
 * a fog it slips away in. When its pressure builds the tank glows: hit it hard in that window and it is stunned, or it blows a steam nova.
 */
public class Arbiter extends Construct {
    private boolean leftNext = true;
    private float pressureTaken;
    private Vec3 chargeDir;
    private final Set<Integer> chargeHit = new HashSet<>();

    public Arbiter(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("thrust", "lance_thrust_l", 18, 8, 0, 4.6, 7, false, e -> true, (tg, t) -> thrust(tg, t));
        move("thrust_r", "lance_thrust_r", 18, 8, 0, 4.6, 0, false, e -> true, (tg, t) -> thrust(tg, t));
        move("lance_charge", "lance_charge", 28, 130, 5, 15, 4, false, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 8) {
                track(tg);
                getNavigation().stop();
            }
            if (t == 8) {
                chargeDir = tg == null ? facing() : lead(tg, 8).subtract(position()).multiply(1, 0, 1).normalize();
                chargeHit.clear();
                sound(ModSounds.DWARVEN_CENTURION_ATTACK_2, 1.2f, 0.8f);
            }
            if (t >= 8 && t <= 22 && chargeDir != null) {
                dashTowards(chargeDir, 0.85);
                particles(ParticleTypes.CLOUD, position().add(0, 0.4, 0), 2, 0.3, 0.02);
                for (LivingEntity e : foes(position().add(chargeDir.scale(1.2)), 1.8))
                    if (chargeHit.add(e.getId())) strike(e, dmg() * 1.3f, 1.8);
                if (horizontalCollision) {
                    stopMove();
                    start("stunned", tg);
                }
            }
        });
        move("steam_breath", "steam_breath", 36, 150, 0, 7, 4, true, e -> true, (tg, t) -> {
            if (t < 12) track(tg);
            else if (tg != null) turnTowards(tg.position(), 4);           // follows you at a walking pace: run round it
            if (t == 12) sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.5f);
            if (t >= 12 && t <= 30) {
                Vec3 mouth = position().add(0, 2.0, 0).add(facing().scale(0.6));
                for (int i = 1; i <= 6; i++) particles(ParticleTypes.CLOUD, mouth.add(facing().scale(i)), 2, 0.12 * i, 0.02);
                if (t % 2 == 0) {
                    hitArcNoKnock(6, 22, 2);
                }
            }
        });
        move("smash", "power_attack", 30, 80, 0, 4, 4, true, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 16) {
                Vec3 at = position().add(facing().scale(1.6));
                sound(SoundEvents.GENERIC_EXPLODE, 0.7f, 1.3f);
                particles(ParticleTypes.POOF, at, 20, 1.2, 0.04);
                hitAround(at, 3, dmg() * 1.2f, 1.2);
            }
        });
        move("whirl", "whirl", 28, 170, 0, 4, 3, true, e -> foes(position(), 4).size() > 1 || getHealth() < getMaxHealth() * 0.4f, (tg, t) -> {
            if (t >= 6 && t <= 24 && t % 4 == 2) {
                sound(ModSounds.SWING, 1, 0.7f + t * 0.02f);
                hitAround(position(), 3.8, dmg() * 0.6f, 0.9);
            }
        });
        move("vent_fog", "vent_fog", 28, 260, 0, 64, 3, true, e -> getHealth() < getMaxHealth() * 0.7f, (tg, t) -> {
            if (t == 6) {
                sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.4f);
                addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 70, 0, false, false));
                addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 1, false, false));
            }
            if (t >= 6) {
                particles(ParticleTypes.CLOUD, position().add(0, 1.4, 0), 14, 2.4, 0.03);
                if (t % 6 == 0) for (LivingEntity e : foes(position(), 5)) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            }
        });
        move("overpressure", "overpressure", 60, 380, 0, 64, 5, true, e -> getHealth() < getMaxHealth() * 0.55f, (tg, t) -> {
            if (t == 0) pressureTaken = 0;
            if (t % 10 == 0) sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.5f, 0.5f + t / 60f);
            particles(ParticleTypes.SMOKE, position().add(0, 2.6, 0.5), 2, 0.2, 0.02);
            if (pressureTaken >= 16) {                                      // the tank cracked in time: stunned, and open to harm
                sound(SoundEvents.ITEM_BREAK, 1.5f, 0.5f);
                particles(ParticleTypes.CLOUD, position().add(0, 2.4, 0.5), 30, 0.6, 0.15);
                stopMove();
                start("stunned", tg);
                return;
            }
            if (t == 59) {
                sound(SoundEvents.GENERIC_EXPLODE, 1.5f, 0.6f);
                particles(ParticleTypes.EXPLOSION, position().add(0, 1.4, 0), 6, 1.5, 0);
                particles(ParticleTypes.CLOUD, position().add(0, 1.4, 0), 60, 2.5, 0.2);
                hitAround(position(), 5.5, dmg() * 1.5f, 1.6);
            }
        });
        move("stunned", "stunned", 50, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t % 8 == 0) particles(ParticleTypes.CLOUD, position().add(0, 2.4, 0.5), 3, 0.3, 0.03);
        });
        cool("overpressure", 200);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 260).add(Attributes.ARMOR, 14).add(Attributes.ARMOR_TOUGHNESS, 6)
                .add(Attributes.ATTACK_DAMAGE, 11).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    private float dmg() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    /** One lance, then the other: the second re-aims at where you went, and they keep alternating. */
    private void thrust(LivingEntity tg, int t) {
        if (t < 8) track(tg);
        if (t == 9) {
            sound(ModSounds.DWARVEN_CENTURION_ATTACK_1, 1, leftNext ? 1 : 1.15f);
            hitArc(4.6, 25, dmg(), 0.8);
        }
        if (t == 17) {
            leftNext = !leftNext;
            if (random.nextFloat() < 0.6f && tg != null && distanceTo(tg) < 4.6) {
                stopMove();
                start(leftNext ? "thrust" : "thrust_r", tg);
            }
        }
    }

    private void hitArcNoKnock(double range, double half, float damage) {
        for (LivingEntity e : foes(position(), range + 1)) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > range || to.lengthSqr() < 0.01) continue;
            if (Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(facing()))))) > half) continue;
            if (e.hurt(damageSources().mobAttack(this), damage)) e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if ("overpressure".equals(doing())) pressureTaken += amount;
        if ("stunned".equals(doing())) amount *= 1.5f;
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 3.5;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 48;
    }
}
