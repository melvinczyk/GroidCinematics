package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.HashSet;
import java.util.Set;

/**
 * Magma Watcher (Dwemer Ruin hazard; Ember &amp; Icicle's Magma Watcher, ported whole): a molten core caged between two jaws of forge rock, the
 * Dwemer's furnace-heart left running. It never moves. It heats (the core rises and shudders, the upper jaw lifts, a second and a half),
 * then vents: a ring of fire runs out across the floor from it to seven blocks; whoever is on the ground where the ring passes burns. After
 * a vent it cools for three seconds, its core sunk and open: it takes double. Answer: jump the ring as it reaches you, then hit it cooling.
 */
public class MagmaWatcher extends Kin {
    private static final double MAX_R = 7;
    private final Set<Integer> burnt = new HashSet<>();

    public MagmaWatcher(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("heat", "heat", 30, 70, 0, 9, 10, true, e -> true, (tg, t) -> {
            if (t == 0) sound(SoundEvents.BLAZE_AMBIENT, 1.4f, 0.5f);
            if (t % 3 == 0) particles(ParticleTypes.LAVA, position().add(0, 1.6, 0), 2, 0.4, 0.05);
        }, "vent");
        move("vent", "vent", 16, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 0) {
                burnt.clear();
                sound(SoundEvents.FIRECHARGE_USE, 1.6f, 0.5f);
            }
            double r = 1 + (MAX_R - 1) * t / 14.0;
            if (t > 14 || !(level() instanceof ServerLevel s)) return;
            int n = (int) (r * 7);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                s.sendParticles(ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + 0.15, getZ() + Math.sin(a) * r, 1, 0.05, 0.05, 0.05, 0.01);
            }
            for (LivingEntity e : foes(position(), MAX_R + 1)) {
                double d = e.position().subtract(position()).horizontalDistance();
                if (Math.abs(d - r) < 0.8 && e.onGround() && Math.abs(e.getY() - getY()) < 1.5 && burnt.add(e.getId())) {
                    e.hurt(damageSources().mobAttack(this), 6);
                    e.setSecondsOnFire(3);
                }
            }
        }, "cooling");
        move("cooling", "cooling", 60, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t % 10 == 0) particles(ParticleTypes.SMOKE, position().add(0, 1.2, 0), 3, 0.3, 0.02);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 16);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if ("cooling".equals(doing())) amount *= 2f;
        return super.hurt(src, amount);
    }

    @Override
    public boolean fireImmune() {
        return true;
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
        return 0xFF8A30;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("iddle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.LAVA_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }
}
