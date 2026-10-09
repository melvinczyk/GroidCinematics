package com.groid.cinematics.legendary.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Withered Beast: Legendary Monsters' Withered Abomination, made one of Helvar's (its body and moves are that mod's; the
 * soul colours are ours). Up close it sweeps an arm through everything in front of it (the sweep lands 13 ticks in, as the
 * Abomination's does); army/Abilities makes it slam both arms down ({@code act("slam")}, landing at tick 24 with the wither ring).
 * Nothing here touches Legendary Monsters' classes: only the renderer does (legendary/host/BeastRenderer).
 */
public class WitheredBeast extends Monster implements HostEntities.Acts {
    static final byte EV_SLAM = 90, EV_SWEEP_L = 91, EV_SWEEP_R = 92;
    private static final int SWEEP_HIT = 13, DEATH_TICKS = 55;
    public final AnimationState idle = new AnimationState(), slam = new AnimationState(), sweepLeft = new AnimationState(),
            sweepRight = new AnimationState(), death = new AnimationState();
    private int sweepIn = -1, busyUntil;

    public WitheredBeast(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setMaxUpStep(1.5F);
        xpReward = 40;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.ARMOR, 14).add(Attributes.ATTACK_DAMAGE, 16)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Sweep(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && super.canBeAffected(effect);
    }

    @Override
    public void act(String move) {
        if ("slam".equals(move)) {
            busyUntil = tickCount + 40;
            getNavigation().stop();
            level().broadcastEntityEvent(this, EV_SLAM);
        }
    }

    /** Busy with a move: the walk is held while it plays. */
    public boolean busy() {
        return slam.isStarted() || sweepLeft.isStarted() || sweepRight.isStarted();
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EV_SLAM -> start(slam, 48);
            case EV_SWEEP_L -> start(sweepLeft, 30);
            case EV_SWEEP_R -> start(sweepRight, 30);
            default -> super.handleEntityEvent(id);
        }
    }

    private void start(AnimationState s, int length) {
        idle.stop();
        s.start(tickCount);
        busyUntil = tickCount + length;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (tickCount > busyUntil) {
                slam.stop();
                sweepLeft.stop();
                sweepRight.stop();
            }
            idle.animateWhen(!walkAnimation.isMoving() && !busy() && isAlive(), tickCount);
            if (random.nextInt(4) == 0)
                level().addParticle(ParticleTypes.SOUL, getRandomX(0.8), getY() + 1.2 + random.nextDouble() * 1.4, getRandomZ(0.8), 0, 0.02, 0);
            return;
        }
        if (sweepIn > 0 && --sweepIn == 0) sweepHit();
    }

    private void sweepHit() {
        if (!(level() instanceof ServerLevel level)) return;
        Vec3 o = position(), f = Vec3.directionFromRotation(0, yBodyRot);
        level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2F, 0.5F);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.5, 1.5, 4.5), v -> v != this && v instanceof Player)) {
            Vec3 to = v.position().subtract(o).multiply(1, 0, 1);
            if (to.length() > 5.6 || (to.length() > 0.8 && to.normalize().dot(f) < Math.cos(Math.toRadians(75)))) continue;
            doHurtTarget(v);
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
        }
        for (int i = 0; i < 16; i++) {
            double a = Math.toRadians(yBodyRot - 75 + 150 * i / 15.0);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() - Math.sin(a) * 3.8, getY() + 0.6, getZ() + Math.cos(a) * 3.8, 1, 0, 0.05, 0, 0.01);
        }
    }

    @Override
    protected void tickDeath() {
        if (++deathTime == 1 && level().isClientSide()) {
            idle.stop();
            death.start(tickCount);
        }
        if (deathTime >= DEATH_TICKS && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.45F + random.nextFloat() * 0.1F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.6F;
    }

    /** One arm through everything in front of it; the sweep lands {@link #SWEEP_HIT} ticks after the windup starts. */
    private static final class Sweep extends Goal {
        private final WitheredBeast beast;
        private int cooldown;

        Sweep(WitheredBeast beast) {
            this.beast = beast;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = beast.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = beast.getTarget();
            if (t == null) return;
            beast.getLookControl().setLookAt(t, 30F, 30F);
            if (beast.tickCount < beast.busyUntil) {
                beast.getNavigation().stop();
                return;
            }
            double d = beast.distanceTo(t);
            if (d > 3.8) {
                if (beast.tickCount % 10 == 0) beast.getNavigation().moveTo(t, 1.0);
                return;
            }
            if (--cooldown > 0) return;
            cooldown = 34;
            beast.getNavigation().stop();
            beast.busyUntil = beast.tickCount + 30;
            beast.sweepIn = SWEEP_HIT;
            beast.level().broadcastEntityEvent(beast, beast.random.nextBoolean() ? EV_SWEEP_L : EV_SWEEP_R);
            beast.playSound(SoundEvents.WITHER_SKELETON_AMBIENT, 1.6F, 0.4F);
        }
    }
}
