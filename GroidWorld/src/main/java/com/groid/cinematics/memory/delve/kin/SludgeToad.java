package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Sludge Toad (Toxic Caves, new): a squat toad with a glowing throat sac. It swells the sac for over a second (it grows, a green ring
 * closes round it), then bursts it: a cloud of toxic gas stays round it for five seconds (poison, nausea at its heart). Up close it lashes
 * with its head. Answer: back off while it swells and wait out the cloud; hit it while the sac is empty.
 */
public class SludgeToad extends Kin {
    public SludgeToad(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("inflate", "inflate", 24, 160, 0, 6, 8, true, e -> true, (tg, t) -> {
            ring(position(), 3.5, t / 24.0);
            if (t % 6 == 0) sound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.0f, 0.6f + t / 40f);
            if (t == 23) start("burst", tg);
        }, null);
        move("burst", "burst", 12, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t != 1) return;
            sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 1.4f, 0.6f);
            particles(ParticleTypes.SNEEZE, position().add(0, 0.6, 0), 40, 1.2, 0.05);
            AreaEffectCloud c = new AreaEffectCloud(level(), getX(), getY(), getZ());
            c.setOwner(this); c.setRadius(3.5f); c.setRadiusOnUse(0); c.setDuration(100); c.setRadiusPerTick(-0.01f); c.setWaitTime(0);
            c.setFixedColor(0x6AD83A);
            c.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
            c.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            level().addFreshEntity(c);
        });
        move("lick", "lick", 10, 20, 0, 2.6, 6, true, e -> true, (tg, t) -> {
            if (t == 4) { sound(SoundEvents.FROG_TONGUE, 1.0f, 0.7f); hitArc(2.8, 50, dmg(), 0.4); }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource src) {
        return src.is(net.minecraft.world.damagesource.DamageTypes.MAGIC) && src.getEntity() == this || super.isInvulnerableTo(src);
    }

    @Override
    protected double preferredRange() {
        return 2.0;
    }

    @Override
    protected int tint() {
        return 0x6AD83A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FROG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.FROG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }
}
