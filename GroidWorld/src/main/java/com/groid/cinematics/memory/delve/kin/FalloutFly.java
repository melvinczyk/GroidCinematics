package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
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

/**
 * Fallout Fly (Toxic Caves flyer): a cave fly swollen on the waste. It buzzes over you, marks the floor where you stand (a green ring that
 * tightens), and drops a glob from its sac there: a splash of acid and a small pool that lingers. Fragile. Answer: keep moving off the
 * mark, swat it when it dips to drop.
 */
public class FalloutFly extends Flier {
    private final Pools pools = new Pools(this, ParticleTypes.ITEM_SLIME);
    private Vec3 mark;

    public FalloutFly(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("drop", "drop", 18, 50, 0, 6, 10, true, e -> true, (tg, t) -> {
            if (t == 0 && tg != null) {
                mark = tg.position();
                sound(SoundEvents.SLIME_SQUISH, 1.0f, 1.4f);
            }
            if (mark == null) return;
            if (t < 12) ring(mark, 1.6, t / 12.0);
            if (t == 12) {
                line(ParticleTypes.ITEM_SLIME, position(), mark.add(0, 0.2, 0), 0.4);
                sound(SoundEvents.SLIME_BLOCK_FALL, 1.2f, 0.7f);
                particles(ParticleTypes.ITEM_SLIME, mark.add(0, 0.2, 0), 16, 0.6, 0.1);
                for (LivingEntity e : foes(mark, 1.6))
                    if (e.hurt(damageSources().mobAttack(this), dmg())) e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                pools.add(mark, 1.3, 80, 1, e -> !friend(e) && e != this);
                mark = null;
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.55).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) pools.tick();
    }

    @Override
    protected double hover() {
        return 3.0;
    }

    @Override
    protected double preferredRange() {
        return 1.5;
    }

    @Override
    protected int tint() {
        return 0x8FD13A;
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
        return SoundEvents.BEE_LOOP_AGGRESSIVE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SLIME_HURT_SMALL;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH_SMALL;
    }
}
