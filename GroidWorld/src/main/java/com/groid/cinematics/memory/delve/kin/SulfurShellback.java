package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Sulfur Shellback (Toxic Caves support): a slow crawler under a sulfur crust round a living vent. It crouches among its allies and fumes:
 * a yellow haze five blocks round in which every foe shrugs off blows (Resistance). Crouched, its crust turns a third of every blow, but a
 * heavy one (6+) cracks the vent: the haze dies, it reels, and it cannot fume again for ten seconds. Answer: one big hit, then the rest.
 */
public class SulfurShellback extends Kin {
    public SulfurShellback(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("fume", "fume", 100, 60, 0, 20, 10, true, e -> !level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(5), m -> m != this && friend(m)).isEmpty(), (tg, t) -> {
            if (t == 0) sound(SoundEvents.FIRE_EXTINGUISH, 1.0f, 0.4f);
            if (t % 3 == 0) {
                particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, position().add(0, 1.6, 0), 1, 0.1, 0.02);
                for (int i = 0; i < 3; i++) {
                    double a = random.nextDouble() * Math.PI * 2, r = random.nextDouble() * 5;
                    particles(ParticleTypes.WAX_ON, position().add(Math.cos(a) * r, 0.3 + random.nextDouble(), Math.sin(a) * r), 1, 0.1, 0);
                }
            }
            if (t % 20 == 0)
                for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(5), m -> m != this && m.isAlive() && friend(m)))
                    m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 0));
        });
        move("bite", "attack", 8, 20, 0, 2.2, 6, true, e -> true, (tg, t) -> {
            if (t < 3) track(tg);
            if (t == 4) hitArc(2.2, 50, dmg(), 0.4);
        });
        move("crack", "crack", 60, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t % 4 == 0) particles(ParticleTypes.WAX_OFF, position().add(0, 1.6, 0), 3, 0.3, 0.05);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.18).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || !"fume".equals(doing())) return super.hurt(src, amount);
        if (amount >= 6) {
            sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.4f, 0.6f);
            particles(ParticleTypes.WAX_OFF, position().add(0, 1.6, 0), 16, 0.5, 0.1);
            boolean hit = super.hurt(src, amount);
            stagger(60);
            cool("fume", 200);
            return hit;
        }
        sound(SoundEvents.CALCITE_HIT, 1.0f, 0.8f);
        return super.hurt(src, amount * 0.67f);
    }

    @Override
    protected boolean hasClip(String move) {
        return "crack".equals(move) || "stagger".equals(move);
    }

    @Override
    protected void stagger(int ticks) {
        stopMove();
        staggerUntil = tickCount + ticks;
        start("crack", getTarget());
    }

    @Override
    protected double preferredRange() {
        return 4;
    }

    @Override
    protected int tint() {
        return 0xD8C048;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.TURTLE_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.CALCITE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_BLOCK_BREAK;
    }
}
