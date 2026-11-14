package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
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
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Rod Slinger (Toxic Caves ranged): a waste handler that keeps its distance and throws spent fuel rods. A rod sticks where it lands and
 * pulses every two seconds: a green ring tightens on it, then a burst of radiation (damage, poison) round it. Walk over a rod between
 * pulses and you kick it over. At most three of its rods stand at once. Close in and it hops back.
 */
public class RodSlinger extends Kin {
    private record Rod(Vec3 at, int born) {}

    private final List<Rod> rods = new ArrayList<>();

    public RodSlinger(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("throw", "throw", 20, 40, 3.5, 16, 8, true, e -> hasLineOfSight(e), (tg, t) -> {
            track(tg);
            if (t == 12 && tg != null) {
                Vec3 land = lead(tg, 14);
                land = new Vec3(land.x, tg.getY(), land.z);
                sound(SoundEvents.TRIDENT_THROW, 0.8f, 1.3f);
                line(ParticleTypes.HAPPY_VILLAGER, position().add(0, 2.0, 0), land.add(0, 0.3, 0), 0.6);
                if (rods.size() >= 3) rods.remove(0);
                rods.add(new Rod(land, tickCount));
                sound(SoundEvents.CHAIN_PLACE, 1.0f, 0.7f);
            }
        });
        move("backstep", "backstep", 12, 60, 0, 3.5, 10, false, e -> true, (tg, t) -> {
            if (t == 2 && tg != null) {
                dashTowards(position().subtract(tg.position()), 0.6);
                setDeltaMovement(getDeltaMovement().add(0, 0.3, 0));
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !(level() instanceof ServerLevel s)) return;
        rods.removeIf(r -> tickCount - r.born() > 240);
        for (int i = rods.size() - 1; i >= 0; i--) {
            Rod r = rods.get(i);
            int age = tickCount - r.born();
            if (age % 10 == 0) s.sendParticles(ParticleTypes.GLOW, r.at().x, r.at().y + 0.6, r.at().z, 1, 0.05, 0.2, 0.05, 0);
            int phase = age % 40;
            if (phase >= 30) ring(r.at(), 2.5, (phase - 30) / 10.0);
            if (phase == 39) {
                sound(SoundEvents.BEACON_DEACTIVATE, 0.6f, 1.8f);
                s.sendParticles(ParticleTypes.HAPPY_VILLAGER, r.at().x, r.at().y + 0.3, r.at().z, 12, 1.2, 0.1, 1.2, 0);
                for (LivingEntity e : foes(r.at(), 2.5))
                    if (e.hurt(damageSources().magic(), 2)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                continue;
            }
            for (LivingEntity e : foes(r.at(), 0.9)) {                     // kicked over
                sound(SoundEvents.CHAIN_BREAK, 1.0f, 1.0f);
                rods.remove(i);
                break;
            }
        }
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        rods.clear();
    }

    @Override
    protected double preferredRange() {
        return 9;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 6) {
            Vec3 away = position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(4);
            getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.1);
            return;
        }
        super.approach(target, dist);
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
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
