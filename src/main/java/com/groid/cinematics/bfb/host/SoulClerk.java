package com.groid.cinematics.bfb.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

/**
 * Helvar's scribe of the kept: a hooded, crowned wraith that drifts above the ground with a bone quill and his ledger. It never
 * comes to blows; it keeps its distance (10 to 18 blocks) and, when army/Abilities says so, reaches out and draws a soul out of
 * you ({@code act("steal")}) and writes it in.
 */
public class SoulClerk extends Monster implements GeoEntity, HostEntities.Acts {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.soul_clerk.idle"),
            MOVE = RawAnimation.begin().thenLoop("animation.soul_clerk.move"), STEAL = RawAnimation.begin().thenPlay("animation.soul_clerk.steal"),
            DEATH = RawAnimation.begin().thenPlayAndHold("animation.soul_clerk.death");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SoulClerk(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new KeepDistance(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24F));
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
    public boolean causeFallDamage(float distance, float mult, DamageSource source) {
        return false;
    }

    @Override
    public void act(String move) {
        triggerAnim("act", move);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide() && random.nextInt(3) == 0)        // what trails from its robe
            level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.5), getY() + 0.25 + random.nextDouble() * 0.3,
                    getRandomZ(0.5), 0, -0.01, 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SOUL_ESCAPE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.55F + random.nextFloat() * 0.1F;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "move", 6, s -> {
            if (isDeadOrDying()) return s.setAndContinue(DEATH);
            return s.setAndContinue(s.isMoving() ? MOVE : IDLE);
        }));
        controllers.add(new AnimationController<>(this, "act", 4, s -> PlayState.STOP).triggerableAnim("steal", STEAL));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** Never close enough to be struck, never so far it cannot reach you. */
    private static final class KeepDistance extends Goal {
        private final SoulClerk clerk;
        private int repath;

        KeepDistance(SoulClerk clerk) {
            this.clerk = clerk;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = clerk.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity t = clerk.getTarget();
            if (t == null) return;
            clerk.getLookControl().setLookAt(t, 30F, 30F);
            if (--repath > 0) return;
            repath = 10;
            double d = clerk.distanceTo(t);
            if (d < 10) {
                var away = DefaultRandomPos.getPosAway(clerk, 12, 5, t.position());
                if (away != null) clerk.getNavigation().moveTo(away.x, away.y, away.z, 1.15);
            } else if (d > 18) clerk.getNavigation().moveTo(t, 0.9);
            else clerk.getNavigation().stop();
        }
    }
}
