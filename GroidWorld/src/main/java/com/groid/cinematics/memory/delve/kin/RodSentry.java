package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Rod Sentry (Copper Works hazard): a lightning rod on a copper pedestal, woken. It never moves. It marks the ground where you stand (a blue
 * ring tightening for two seconds while the rod shivers and its cap brightens), then calls the bolt down on that spot. Answer: keep moving
 * when the ring closes; break the sentry (it is not tough) when you can reach it.
 */
public class RodSentry extends Kin {
    private Vec3 mark;

    public RodSentry(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("call", "charge", 50, 60, 0, 18, 10, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t == 0 && tg != null) {
                mark = tg.position();
                sound(SoundEvents.BEACON_POWER_SELECT, 1.0f, 1.6f);
            }
            if (mark == null) return;
            if (t < 40) {
                ring(mark, 1.8, t / 40.0);
                if (t % 4 == 0) particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 1.9, 0), 3, 0.15, 0.05);
            }
            if (t == 40 && level() instanceof ServerLevel s) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(s);
                if (bolt != null) {
                    bolt.moveTo(mark);
                    bolt.setVisualOnly(true);
                    s.addFreshEntity(bolt);
                }
                for (LivingEntity e : foes(mark, 1.8))
                    if (e.hurt(damageSources().lightningBolt(), 8)) e.setSecondsOnFire(2);
                mark = null;
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        getNavigation().stop();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    protected int tint() {
        return 0x6FB8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COPPER_BREAK;
    }
}
