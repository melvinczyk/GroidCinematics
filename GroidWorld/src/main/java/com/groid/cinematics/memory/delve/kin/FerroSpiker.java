package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Ferro Spiker (Magnetic Caves ambusher, new): a crawling pool of ferrofluid with a crown of spikes. It sinks into the floor (nothing can hit
 * it there) and slides under you as a black stain; the stain stops and spreads for a second, then it erupts as a column of spikes that hurts
 * and throws you up. Up again it is soft for a while (blows land x1.3) and lashes its crown at anyone close. Answer: keep moving when the
 * stain stops under you, then punish it while it is up.
 */
public class FerroSpiker extends Kin {
    private static final EntityDataAccessor<Boolean> SUNK = SynchedEntityData.defineId(FerroSpiker.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions STAIN = new DustParticleOptions(new Vector3f(0.04f, 0.04f, 0.08f), 2.0f);
    private int sunkAt, upAt;

    public FerroSpiker(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("dive", "dive", 12, 160, 3, 16, 8, true, e -> !sunk(), (tg, t) -> {
            if (t == 2) sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0f, 0.5f);
            if (t == 11) {
                entityData.set(SUNK, true);
                sunkAt = tickCount;
            }
        });
        move("erupt", "erupt", 25, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t < 18) ring(position(), 1.8, t / 18.0);
            if (t % 3 == 0 && t < 18) particles(STAIN, position().add(0, 0.05, 0), 10, 0.9, 0);
            if (t == 18) {
                entityData.set(SUNK, false);
                upAt = tickCount;
                sound(SoundEvents.POINTED_DRIPSTONE_LAND, 1.4f, 0.6f);
                sound(SoundEvents.TRIDENT_HIT_GROUND, 1.0f, 0.5f);
                particles(STAIN, position().add(0, 1.0, 0), 40, 0.6, 0.1);
                particles(ParticleTypes.CRIT, position().add(0, 1.2, 0), 20, 0.5, 0.3);
                for (LivingEntity e : foes(position(), 1.9))
                    if (e.hurt(damageSources().mobAttack(this), dmg() * 1.5f)) {
                        e.push(0, 0.95, 0);
                        e.hurtMarked = true;
                    }
            }
        });
        move("lash", "lash", 12, 30, 0, 2.6, 10, true, e -> !sunk(), (tg, t) -> {
            if (t == 5) {
                sound(SoundEvents.TRIDENT_THROW, 1.0f, 0.6f);
                hitAround(position(), 2.4, dmg(), 0.6);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 24);
    }

    public boolean sunk() {
        return entityData.get(SUNK);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isDeadOrDying() || !sunk() || busy()) return;
        LivingEntity tg = getTarget();
        if (tickCount % 2 == 0) particles(STAIN, position().add(0, 0.05, 0), 3, 0.4, 0);
        if (tg == null) {
            if (tickCount - sunkAt > 100) start("erupt", null);
            return;
        }
        getNavigation().moveTo(tg, 1.9);                                   // a stain is fast
        Vec3 d = tg.position().subtract(position()).multiply(1, 0, 1);
        if ((d.lengthSqr() < 0.8 && tickCount - sunkAt > 20) || tickCount - sunkAt > 120) {
            getNavigation().stop();
            start("erupt", tg);
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (sunk() && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!sunk() && tickCount - upAt < 80) amount *= 1.3f;
        return super.hurt(src, amount);
    }

    @Override
    public boolean isPushable() {
        return !sunk() && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !sunk() && super.isPickable();
    }

    @Override
    protected double preferredRange() {
        return 1.8;
    }

    @Override
    protected int tint() {
        return 0x2A3060;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(sunk() ? "sunk" : moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return sunk() ? null : SoundEvents.HONEY_BLOCK_SLIDE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SUNK, false);
    }
}
