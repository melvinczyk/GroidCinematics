package com.groid.cinematics.geckolib.host;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.EnumSet;

/**
 * The Kept Legionary: the host's line. When you come near it raises its tower shield (the seal on its face) and lays its sword
 * over the rim, and then:
 * <ul>
 * <li><b>the wall</b>: blows and arrows from in front glance off the shield (85% less, arrows deflected); three or more guarding
 * side by side do not give ground either (no knockback);</li>
 * <li><b>breaking it</b>: an axe (anything that disables a shield), a blow from behind or the flank, or a heavy charge throws the shield
 * wide: it reels for {@link #STAGGER} ticks and takes half again as much;</li>
 * <li>from behind the shield it <b>thrusts</b> over the rim (reach 4) and, if you crowd it, <b>bashes</b> you back with the shield.</li>
 * </ul>
 */
public class KeptLegionary extends KeptMob {
    public static final int THRUST_AT = 9, BASH_AT = 8, STAGGER = 40, SLASH_AT = 9;
    private static final EntityDataAccessor<Boolean> GUARD = SynchedEntityData.defineId(KeptLegionary.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation GUARD_LOOP = loop("kept_legionary", "guard");
    private int staggeredUntil, strikeAt = -1, nextThrust, nextBash;
    private String strike = "";

    public KeptLegionary(EntityType<? extends Monster> type, Level level) {
        super(type, level, "kept_legionary");
        xpReward = 15;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(60, 12, 9, 0.25).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GUARD, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Fight());
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack", "thrust", "bash", "stagger", "raise_shield", "lower_shield"};
    }

    public boolean guarding() {
        return entityData.get(GUARD);
    }

    private void guard(boolean on) {
        if (on == guarding()) return;
        entityData.set(GUARD, on);
        act(on ? "raise_shield" : "lower_shield");
        if (on) sound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.6F);
    }

    @Nullable
    @Override
    protected RawAnimation holdLoop() {
        return guarding() ? GUARD_LOOP : null;
    }

    /** How many others stand in the wall with it (guarding, within 4.5 blocks). */
    public int wall() {
        return level().getEntitiesOfClass(KeptLegionary.class, getBoundingBox().inflate(4.5, 1, 4.5), o -> o != this && o.guarding() && o.isAlive()).size();
    }

    private boolean fromFront(DamageSource src) {
        Vec3 from = src.getSourcePosition();
        if (from == null) return false;
        Vec3 to = from.subtract(position()).multiply(1, 0, 1);
        if (to.lengthSqr() < 1e-4) return true;
        Vec3 face = Vec3.directionFromRotation(0, yBodyRot);
        return to.normalize().dot(face) > Math.cos(Math.toRadians(70));
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide() || !guarding() || src.is(DamageTypeTags.BYPASSES_SHIELD) || !fromFront(src))
            return super.hurt(src, tickCount < staggeredUntil ? amount * 1.5F : amount);
        Entity by = src.getDirectEntity();
        // an axe throws the shield wide
        if (src.getEntity() instanceof LivingEntity le && le.getMainHandItem().getItem() instanceof AxeItem) {
            breakGuard();
            return super.hurt(src, amount * 1.5F);
        }
        // arrows and bolts glance off the seal
        if (by instanceof Projectile p) {
            p.setDeltaMovement(p.getDeltaMovement().scale(-0.25).add(0, 0.2, 0));
            sound(SoundEvents.SHIELD_BLOCK, 1F, 0.8F + random.nextFloat() * 0.3F);
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.3, getZ(), 6, 0.3, 0.3, 0.3, 0.02);
            return false;
        }
        sound(SoundEvents.SHIELD_BLOCK, 1F, 0.6F + random.nextFloat() * 0.2F);
        server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.2, getZ(), 4, 0.25, 0.3, 0.25, 0.02);
        if (amount >= 18) {                              // something heavy enough to buckle it
            breakGuard();
            return super.hurt(src, amount);
        }
        return super.hurt(src, amount * 0.15F);
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (guarding() && wall() >= 2) return;           // the wall holds its ground
        super.knockback(guarding() ? strength * 0.3 : strength, x, z);
    }

    private void breakGuard() {
        entityData.set(GUARD, false);
        staggeredUntil = tickCount + STAGGER;
        strikeAt = -1;
        play("stagger", STAGGER);
        sound(SoundEvents.SHIELD_BREAK, 1.2F, 0.7F);
        server().sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.2, getZ(), 12, 0.4, 0.4, 0.4, 0.05);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || strikeAt < 0 || tickCount < strikeAt) return;
        strikeAt = -1;
        LivingEntity t = getTarget();
        float yaw = yBodyRot;
        switch (strike) {
            case "thrust" -> {
                for (LivingEntity v : inArc(4.2, 30, yaw)) {
                    doHurtTarget(v);
                    v.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                }
                sound(SoundEvents.PLAYER_ATTACK_STRONG, 1F, 0.6F);
            }
            case "bash" -> {
                for (LivingEntity v : inArc(2.8, 70, yaw)) {
                    v.hurt(damageSources().mobAttack(this), 6);
                    Vec3 away = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                    v.push(away.x * 1.4, 0.35, away.z * 1.4);
                    v.hurtMarked = true;
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                }
                sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.45F);
                server().sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + Math.cos(Math.toRadians(yaw + 90)) * 1.4, getY() + 1, getZ() + Math.sin(Math.toRadians(yaw + 90)) * 1.4, 1, 0, 0, 0, 0);
            }
            case "attack" -> {
                for (LivingEntity v : inArc(3.6, 60, yaw)) doHurtTarget(v);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 0.6F);
            }
            default -> {}
        }
        if (t != null && !t.isAlive()) setTarget(null);
    }

    /** The legionary's whole fight: guard up as you come, advance behind the wall, thrust over it, bash you off it. */
    private final class Fight extends Goal {
        Fight() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public void stop() {
            guard(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            double d = distanceTo(t);
            boolean reeling = tickCount < staggeredUntil;
            if (busy()) {
                getNavigation().stop();
                return;
            }
            if (!reeling) guard(d < 14);
            if (tickCount % 10 == 0) getNavigation().moveTo(t, guarding() ? 0.75 : 1.05);
            if (d > 4.4 || !hasLineOfSight(t)) return;
            getNavigation().stop();
            yBodyRot = yHeadRot;
            if (guarding() && d < 2.6 && tickCount >= nextBash) {
                strike = "bash";
                strikeAt = tickCount + BASH_AT;
                nextBash = tickCount + 70 + random.nextInt(30);
                play("bash", 20);
            } else if (guarding() && tickCount >= nextThrust) {
                strike = "thrust";
                strikeAt = tickCount + THRUST_AT;
                nextThrust = tickCount + 28 + random.nextInt(14);
                play("thrust", 20);
            } else if (!guarding() && d < 3.6 && tickCount >= nextThrust) {
                strike = "attack";
                strikeAt = tickCount + SLASH_AT;
                nextThrust = tickCount + 26;
                play("attack", 20);
            }
        }
    }
}
