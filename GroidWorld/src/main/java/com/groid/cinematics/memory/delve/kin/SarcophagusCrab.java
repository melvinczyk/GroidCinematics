package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Sarcophagus Crab (Cursed Tomb miniboss; wave 2's model): a giant crab wearing a sarcophagus lid for a shell. The lid turns blows from
 * behind (they land at 60%); its face is soft (blows land x1.25). It slams both claws down ahead of it (a ring tightens first), kicks what
 * stands at its side, and throws a ring of cursed sand: where it lands (a ring tightens on you) you are rooted and weakened. At half health
 * it heaves the lid and throws its sand twice as often. Answer: fight it face to face between its slams, keep moving off the sand.
 */
public class SarcophagusCrab extends Kin {
    private Vec3 mark;
    private boolean roused;

    public SarcophagusCrab(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("smash", "smash", 52, 70, 0, 5, 8, true, e -> true, (tg, t) -> {
            if (t < 12) track(tg);
            Vec3 at = position().add(facing().scale(2.8));
            if (t >= 12 && t < 30) ring(at, 2.4, (t - 12) / 18.0);
            if (t == 30) {
                sound(SoundEvents.GENERIC_EXPLODE, 1.0f, 0.7f);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), at, 40, 1.2, 0.2);
                hitAround(at, 2.4, dmg() * 1.3f, 1.2);
            }
        });
        move("kick", "kick", 14, 24, 0, 3.6, 6, true, e -> true, (tg, t) -> {
            if (t == 7) hitAround(position(), 3.6, dmg() * 0.8f, 1.4);
        });
        move("sand", " throw", 40, 160, 3, 18, 6, true, e -> true, (tg, t) -> sand(tg, t, 24));
        move("sand_fast", " throw", 40, 80, 3, 18, 0, true, e -> roused, (tg, t) -> sand(tg, t, 24));
        move("rouse", "tossing", 32, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 10) sound(SoundEvents.RAVAGER_ROAR, 1.6f, 0.6f);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 280).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 32);
    }

    private void sand(LivingEntity tg, int t, int at) {
        if (tg != null && t < at - 16) track(tg);
        if (t == at - 16 && tg != null) {
            mark = tg.position();
            sound(SoundEvents.SAND_BREAK, 1.6f, 0.6f);
            line(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), position().add(0, 2.2, 0), mark.add(0, 1.5, 0), 0.8);
        }
        if (mark == null) return;
        if (t > at - 16 && t < at) ring(mark, 2.2, (t - (at - 16)) / 16.0);
        if (t == at) {
            particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), mark.add(0, 0.3, 0), 30, 1.0, 0.1);
            particles(ParticleTypes.SOUL, mark.add(0, 0.3, 0), 8, 0.8, 0.02);
            for (LivingEntity e : foes(mark, 2.2)) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
            }
            mark = null;
        }
    }

    private double facingDot(Entity by) {
        if (by == null) return 0;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() < 0.01 ? 0 : to.normalize().dot(facing());
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        if (!roused && getHealth() <= getMaxHealth() * 0.5f) {
            roused = true;
            start("rouse", target);
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide) return super.hurt(src, amount);
        double d = facingDot(src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity());
        if (d < -0.35) {
            sound(SoundEvents.STONE_HIT, 1.2f, 0.7f);
            return super.hurt(src, amount * 0.6f);
        }
        return super.hurt(src, d > 0.5 ? amount * 1.25f : amount);
    }

    @Override
    protected double preferredRange() {
        return 3.0;
    }

    @Override
    protected int tint() {
        return 0xD8B060;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected String deathAnim() {
        return "idle";
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.TURTLE_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }
}
