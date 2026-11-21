package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Frost Seer (Frozen Prison caster; Fights &amp; Frights' Seer in its snow coat, ported whole): a warden's oracle that sees where you will be.
 * It raises both arms and a frost rune closes on the ground where you are going, not where you stand (your path a second and a half on);
 * then ice bursts up there: hurt, frozen and slowed. It keeps its distance and touches you with frost when caught up close.
 * Answer: change direction (or stop) as the rune closes; run it down, it is frail.
 */
public class FrostSeer extends Kin {
    private Vec3 rune;

    public FrostSeer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("foresee", "foresee", 26, 60, 0, 16, 8, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 0 && tg != null) {
                Vec3 v = tg.getDeltaMovement().multiply(1, 0, 1);
                rune = tg.position().add(v.scale(30));
                sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4f, 1.6f);
            }
            if (rune == null) return;
            if (t < 22) {
                ring(rune, 1.6, t / 22.0);
                if (t % 3 == 0) particles(ParticleTypes.SNOWFLAKE, rune.add(0, 0.2, 0), 3, 0.6, 0.01);
            }
            if (t == 22) {
                sound(SoundEvents.GLASS_BREAK, 1.4f, 0.6f);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), rune.add(0, 0.6, 0), 40, 0.6, 0.25);
                for (LivingEntity e : foes(rune, 1.8)) {
                    e.hurt(damageSources().indirectMagic(this, this), 6);
                    e.setTicksFrozen(Math.max(e.getTicksFrozen(), 160));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                }
                rune = null;
            }
        });
        move("touch", "Attack", 10, 20, 0, 2.2, 6, true, e -> true, (tg, t) -> {
            if (t < 3) track(tg);
            if (t == 5 && tg != null && distanceTo(tg) < 2.4 && strike(tg, dmg(), 0.6)) tg.setTicksFrozen(Math.max(tg.getTicksFrozen(), 100));
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 4) {                                                              // keeps its distance
            Vec3 away = position().add(position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(4));
            getNavigation().moveTo(away.x, away.y, away.z, 1.1);
        } else if (dist > 10 || !hasLineOfSight(target)) getNavigation().moveTo(target, 1.0);
        else getNavigation().stop();
    }

    @Override
    protected int tint() {
        return 0x9FD8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "Walk" : "Idle");
    }

    @Override
    protected String deathAnim() {
        return "Death";
    }

    @Override
    protected int deathTicks() {
        return 50;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.GLASS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }
}
