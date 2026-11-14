package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Coppersmith (Copper Works support): the Works' smith, an illager in goggles and a copper apron. It keeps to the back and waxes the
 * fighting constructs and foes near it: hands out over one, a wax-on shimmer, and that ally shrugs off blows (Resistance) for ten seconds.
 * A Patina Warden it waxes stops weathering a while. Up close it swings its hammer. Answer: kill the smith first; it is soft.
 */
public class Coppersmith extends Kin {
    public Coppersmith(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("wax", "wax", 20, 100, 0, 20, 10, true, e -> ward() != null, (tg, t) -> {
            Mob m = ward();
            if (m == null) return;
            getLookControl().setLookAt(m, 30, 30);
            if (t == 12) {
                sound(SoundEvents.HONEYCOMB_WAX_ON, 1.2f, 1.0f);
                line(ParticleTypes.WAX_ON, position().add(0, 1.4, 0), m.position().add(0, m.getBbHeight() * 0.6, 0), 0.4);
                particles(ParticleTypes.WAX_ON, m.position().add(0, m.getBbHeight() * 0.6, 0), 14, 0.5, 0.05);
                m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
                if (m instanceof PatinaWarden w) w.wax(200);
            }
        });
        move("hammer", "hammer", 16, 20, 0, 2.8, 8, true, e -> true, (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 9) {
                sound(SoundEvents.ANVIL_PLACE, 0.6f, 1.4f);
                hitArc(2.8, 55, dmg(), 0.6);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ARMOR, 2).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 24);
    }

    /** The hardest-pressed ally within eight blocks not already waxed. */
    private Mob ward() {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(8), m -> m != this && m.isAlive() && friend(m) && m.getTarget() != null
                && !m.hasEffect(MobEffects.DAMAGE_RESISTANCE)).stream()
                .min((a, b) -> Float.compare(a.getHealth() / a.getMaxHealth(), b.getHealth() / b.getMaxHealth())).orElse(null);
    }

    @Override
    protected double preferredRange() {
        return 6;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 4 && ward() != null) {
            Vec3 away = position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(4);
            getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.1);
            return;
        }
        super.approach(target, dist);
    }

    @Override
    protected int tint() {
        return 0xD0703A;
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
        return SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }
}
