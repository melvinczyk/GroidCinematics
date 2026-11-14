package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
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
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Lodestone Shulker (Magnetic Caves ranged): a shulker grown a galena shell round a polarity core. Shut, its shell turns four fifths of every
 * blow. It lifts its lid to fire: a slow orb of the field drifts after you for three seconds (magnetized: you are slowed and stung when it
 * reaches you). Answer: strike while the lid is up; outpace or break line with the orb.
 */
public class LodestoneShulker extends Kin {
    private static final DustParticleOptions ORB_R = new DustParticleOptions(new Vector3f(1f, 0.3f, 0.3f), 1.4f);
    private static final DustParticleOptions ORB_B = new DustParticleOptions(new Vector3f(0.3f, 0.5f, 1f), 1.4f);
    private record Orb(Vec3[] at, LivingEntity tg, int born) {}
    private final List<Orb> orbs = new ArrayList<>();

    public LodestoneShulker(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("fire", "open", 30, 50, 0, 16, 10, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t == 2) sound(SoundEvents.SHULKER_OPEN, 1.0f, 0.8f);
            if (t == 14 && tg != null) {
                orbs.add(new Orb(new Vec3[]{position().add(0, 0.9, 0)}, tg, tickCount));
                sound(SoundEvents.SHULKER_SHOOT, 1.0f, 0.8f);
            }
            if (t == 29) sound(SoundEvents.SHULKER_CLOSE, 1.0f, 0.8f);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 20);
    }

    private boolean open() {
        return "fire".equals(doing());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !(level() instanceof ServerLevel s)) return;
        orbs.removeIf(o -> {
            if (tickCount - o.born() > 60 || o.tg() == null || !o.tg().isAlive()) return true;
            Vec3 to = o.tg().position().add(0, o.tg().getBbHeight() * 0.5, 0).subtract(o.at()[0]);
            if (to.length() < 0.7) {
                if (o.tg().hurt(damageSources().mobAttack(this), dmg())) o.tg().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                sound(SoundEvents.SHULKER_BULLET_HIT, 1.0f, 0.8f);
                return true;
            }
            o.at()[0] = o.at()[0].add(to.normalize().scale(0.28));
            Vec3 p = o.at()[0];
            s.sendParticles(ORB_R, p.x, p.y + 0.1, p.z, 2, 0.05, 0.05, 0.05, 0);
            s.sendParticles(ORB_B, p.x, p.y - 0.1, p.z, 2, 0.05, 0.05, 0.05, 0);
            return false;
        });
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && !open()) {
            sound(SoundEvents.SHULKER_HURT_CLOSED, 1.0f, 0.8f);
            return super.hurt(src, amount * 0.2f);
        }
        return super.hurt(src, amount);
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
        return 0x4F8CF0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHULKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SHULKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHULKER_DEATH;
    }
}
