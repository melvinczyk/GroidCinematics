package com.groid.cinematics.bfb.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A Cavalier's mount: a warhorse's skeleton in wither bone, barded in Helvar's plate, a soul fire in its ribs and for its mane.
 * It goes where it is sent (army/Abilities drives it; its rider never steers it), never throws its rider, and rears before the
 * rider's cut ({@code act("rear")}). Hooves and mane shed soul fire as it runs.
 */
public class WitherSteed extends Monster implements GeoEntity, HostEntities.Acts {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.wither_steed.idle"),
            WALK = RawAnimation.begin().thenLoop("animation.wither_steed.walk"), GALLOP = RawAnimation.begin().thenLoop("animation.wither_steed.gallop"),
            REAR = RawAnimation.begin().thenPlay("animation.wither_steed.rear"), DEATH = RawAnimation.begin().thenPlayAndHold("animation.wither_steed.death");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WitherSteed(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setMaxUpStep(1.1F);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ARMOR, 10).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 9);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && super.canBeAffected(effect);
    }

    /** It is driven, not ridden: its rider's own AI never takes the reins. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.55;
    }

    @Override
    public void act(String move) {
        triggerAnim("act", move);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) return;
        boolean moving = getDeltaMovement().horizontalDistanceSqr() > 0.004;
        if (moving && random.nextInt(2) == 0) {                     // soul fire off its hooves
            double a = Math.toRadians(yBodyRot), side = random.nextBoolean() ? 0.25 : -0.25, back = random.nextBoolean() ? 0.55 : -0.55;
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() - Math.sin(a) * back + Math.cos(a) * side, getY() + 0.12,
                    getZ() + Math.cos(a) * back + Math.sin(a) * side, 0, 0.02, 0);
        }
        if (random.nextInt(moving ? 3 : 12) == 0) {                 // and its mane
            double a = Math.toRadians(yBodyRot);
            level().addParticle(ParticleTypes.SOUL, getX() - Math.sin(a) * 0.9, getY() + 2.2, getZ() + Math.cos(a) * 0.9, 0, 0.03, 0);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_HORSE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.1F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(getDeltaMovement().horizontalDistanceSqr() > 0.04 ? SoundEvents.HORSE_GALLOP : SoundEvents.HORSE_STEP_WOOD, 0.4F, 0.7F);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "move", 5, s -> {
            if (isDeadOrDying()) return s.setAndContinue(DEATH);
            if (s.isMoving()) {
                float speed = walkAnimation.speed();
                boolean gallop = speed > 0.55F || getDeltaMovement().horizontalDistanceSqr() > 0.045;
                s.getController().setAnimationSpeed(gallop ? 1 : Math.max(0.7, Math.min(1.6, speed * 2.2)));
                return s.setAndContinue(gallop ? GALLOP : WALK);
            }
            s.getController().setAnimationSpeed(1);
            return s.setAndContinue(IDLE);
        }));
        controllers.add(new AnimationController<>(this, "act", 3, s -> PlayState.STOP).triggerableAnim("rear", REAR));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
