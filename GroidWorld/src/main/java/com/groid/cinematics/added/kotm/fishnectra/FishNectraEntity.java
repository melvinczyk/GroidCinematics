package com.groid.cinematics.added.kotm.fishnectra;

import com.groid.cinematics.added.kotm.KotmBeast;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Kaiju Calamity's Nectra by kodyd, the doc's "Nectra (fish)": a flier with a 600 tick clock that only runs while it hunts, a pinning hex, a sting, a double hit and 40 mana rays. It
 * sinks to the ground when it has nothing to fight. Not ported: taming, riding and the rider's buffs, pollinating crops, the honey block drop, the theme.
 */
public class FishNectraEntity extends KotmBeast {
    private int clock;

    public FishNectraEntity(EntityType<? extends FishNectraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(0.6F);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.ARMOR, 4.0D).add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 12.0D).add(Attributes.FLYING_SPEED, 0.35D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("hex", this::hex);
        moves.put("sting", this::sting);
        moves.put("roar", this::roar);
        moves.put("double", this::doubleHit);
        moves.put("rays", this::rays);
    }

    @Override
    protected String defaultTexture() {
        return "nectra_queen";
    }

    @Override
    protected String loopAnim(boolean moving) {
        return moving || isAggressive() ? "fly" : "idle";
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.LIGHTNING_BOLT) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (!isAggressive()) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x, -0.3D, v.z);
            return;
        }
        clock++;
        switch (clock) {
            case 61 -> hex();
            case 159 -> sting();
            case 269 -> roar();
            case 339 -> doubleHit();
            case 359 -> rays();
            case 599 -> clock = 0;
            default -> {}
        }
    }

    private LivingEntity near(double radius) {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() && distanceTo(t) <= radius + getBbWidth() / 2 && !t.isBlocking() ? t : null;
    }

    /** attack2: 25 ticks in, the target is pinned for three seconds. No damage. */
    private void hex() {
        play("attack2", 31);
        LivingEntity t = getTarget();
        after(10, () -> {
            sound(SoundEvents.BEACON_ACTIVATE, 0.6F, 1.0F);
            server().sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY(), getZ(), 5, 0.2D, 0.2D, 0.2D, 0.5D);
        });
        after(25, () -> {
            if (t == null) return;
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
            level().playSound(null, t.blockPosition(), SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 0.6F);
            server().sendParticles(ParticleTypes.WHITE_ASH, t.getX(), t.getY(), t.getZ(), 20, 0.2D, 0.2D, 0.2D, 0.5D);
        });
    }

    /** attack3: poison and slowness on the target within 6, 15 ticks in. */
    private void sting() {
        play("attack3", 25);
        after(15, () -> {
            LivingEntity t = near(6.0D);
            if (t == null) return;
            sound(SoundEvents.BEE_STING, 2.0F, 0.5F);
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 3));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        });
    }

    /** Roars: regeneration and strength. */
    private void roar() {
        play("roar", 40);
        sound(FishNectraReg.ROAR.get(), 1.0F);
        after(22, () -> {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 2, false, true));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 3, false, true));
        });
    }

    /** attack4: 15, then 16 seven ticks after, if still unguarded. */
    private void doubleHit() {
        play("attack4", 16);
        LivingEntity first = near(6.0D);
        if (first == null) return;
        after(5, () -> {
            first.hurt(hit(), 15.0F);
            after(7, () -> {
                if (first.isBlocking()) return;
                first.invulnerableTime = 0;   // the second hit is its own blow
                first.hurt(hit(), 16.0F);
            });
        });
    }

    /** The ability: 40 mana rays down its line of sight, five ticks apart. */
    private void rays() {
        play("ability", 201);
        sound(FishNectraReg.ABILITY_P.get(), 1.0F);
        for (int i = 0; i < 40; i++) {
            after(i * 5, () -> {
                ManaRay ray = new ManaRay(FishNectraReg.MANA_RAY.get(), level());
                ray.setOwner(this);
                ray.setBaseDamage(5.0D);
                ray.setKnockback(1);
                ray.setPos(getX(), getEyeY() - 0.1D, getZ());
                LivingEntity t = getTarget();
                Vec3 d = t != null ? t.getEyePosition().subtract(getEyePosition()).normalize() : getLookAngle();   // a body this big barely tilts: its look alone shoots over a player's head
                ray.shoot(d.x, d.y, d.z, 1.0F, 0.0F);
                level().addFreshEntity(ray);
            });
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return FishNectraReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return FishNectraReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return FishNectraReg.ROAR.get();
    }
}
