package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Repulsor (Magnetic Caves disruptor): a teletor turned to push. It draws its magnets back and they shiver for a second (a ring opens round
 * it), then the emitter fires a repelling blast: everyone within six blocks is thrown back hard and stung. Answer: close the gap after the
 * blast, keep a wall at your back's other side, or step out of the ring as it opens.
 */
public class Repulsor extends Kin {
    public Repulsor(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("charge", "charge", 20, 90, 0, 6, 10, true, e -> true, (tg, t) -> {
            ring(position(), 6.0, 1 - t / 20.0);
            if (t % 5 == 0) sound(SoundEvents.BEACON_AMBIENT, 1.0f, 1.4f + t / 40f);
        }, "repel");
        move("repel", "repel", 12, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t != 2) return;
            sound(SoundEvents.GENERIC_EXPLODE, 0.8f, 1.6f);
            particles(ParticleTypes.SONIC_BOOM, position().add(0, 1.4, 0), 1, 0, 0);
            for (LivingEntity e : foes(position(), 6)) {
                Vec3 away = e.position().subtract(position()).multiply(1, 0, 1);
                if (away.lengthSqr() < 1e-3) away = facing();
                away = away.normalize().scale(1.9);
                if (e.hurt(damageSources().mobAttack(this), dmg())) {
                    e.push(away.x, 0.45, away.z);
                    e.hurtMarked = true;
                }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected double preferredRange() {
        return 3.5;
    }

    @Override
    protected int tint() {
        return 0xC03040;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEACON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }
}
