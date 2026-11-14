package com.groid.cinematics.memory.delve.kin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Stymphalian Harpy (Labyrinth of Asterion flyer, ranged): a bronze-feathered bird that keeps its distance overhead and sweeps its wings
 * forward to shed a fan of five bronze feathers (its wings rise first). Answer: strafe across the fan, or shoot it down.
 */
public class StymphalianHarpy extends Flier {
    public StymphalianHarpy(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("volley", "volley", 20, 50, 3, 18, 6, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 4) sound(SoundEvents.PHANTOM_FLAP, 1.4f, 1.4f);
            if (t == 10 && tg != null) {
                Vec3 to = lead(tg, 8).subtract(getEyePosition());
                for (int i = -2; i <= 2; i++) {
                    Vec3 d = to.yRot((float) Math.toRadians(i * 9));
                    Arrow a = new Arrow(level(), this);
                    a.setPos(getX(), getEyeY() - 0.3, getZ());
                    a.shoot(d.x, d.y + d.horizontalDistance() * 0.08, d.z, 1.5f, 2f);
                    a.setBaseDamage(dmg() * 0.5);
                    a.pickup = AbstractArrow.Pickup.DISALLOWED;
                    level().addFreshEntity(a);
                }
                sound(SoundEvents.ARROW_SHOOT, 1.2f, 0.7f);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.55).add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected double preferredRange() {
        return 8;
    }

    @Override
    protected double hover() {
        return 3.5;
    }

    @Override
    protected int tint() {
        return 0xE0752A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("fly");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_IMITATE_PHANTOM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }
}
