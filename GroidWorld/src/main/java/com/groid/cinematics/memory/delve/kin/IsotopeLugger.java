package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Isotope Lugger (Toxic Caves defender): a hunched worker behind a lead-lined cask. From the front the cask takes the blow (a third gets
 * through; arrows stop in it) but every hit on it climbs the cask's charge, its window flaring brighter. The third overloads it: the cask
 * bursts into a pool of waste at its feet that burns everything standing in it, its own side and itself included, and it reels. Answer:
 * turn its cask on its friends (shoot it when they crowd round), or go round it.
 */
public class IsotopeLugger extends Kin {
    private final Pools pools = new Pools(this, ParticleTypes.ITEM_SLIME);
    private int charge;
    private boolean burst;

    public IsotopeLugger(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("shove", "shove", 16, 24, 0, 2.8, 8, true, e -> true, (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 8) {
                sound(SoundEvents.ANVIL_LAND, 0.7f, 0.6f);
                hitArc(2.8, 55, dmg(), 1.1);
            }
        });
        move("stagger", "stagger", 60, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 24);
    }

    private boolean guarding() {
        return !burst && getTarget() != null && !staggered() && !busy();
    }

    private boolean fromFront(Entity by) {
        if (by == null) return false;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() > 0.01 && to.normalize().dot(facing()) > 0.35;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || !guarding() || !fromFront(src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity()))
            return super.hurt(src, amount);
        charge++;
        sound(SoundEvents.ANVIL_PLACE, 0.6f, 1.2f + charge * 0.2f);
        particles(ParticleTypes.ITEM_SLIME, position().add(0, 1.0, 0).add(facing().scale(0.8)), 4 * charge, 0.2, 0.05);
        if (charge >= 3) {
            burst = true;
            sound(SoundEvents.GENERIC_EXPLODE, 0.8f, 1.4f);
            particles(ParticleTypes.SNEEZE, position().add(0, 1.0, 0), 30, 0.8, 0.1);
            pools.add(position(), 3.2, 140, 2, e -> true);
            stagger(60);
            return super.hurt(src, amount);
        }
        if (src.getDirectEntity() instanceof Projectile) return false;
        return super.hurt(src, amount * 0.33f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        pools.tick();
        if (!burst && charge > 0 && tickCount % 10 == 0) particles(ParticleTypes.ITEM_SLIME, position().add(0, 1.0, 0).add(facing().scale(0.8)), charge, 0.15, 0);
    }

    @Override
    protected boolean hasClip(String move) {
        return "stagger".equals(move);
    }

    @Override
    protected int tint() {
        return 0x8FD13A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (moving) return raw("walk");
        return raw(!burst && getTarget() != null ? "guard" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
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
