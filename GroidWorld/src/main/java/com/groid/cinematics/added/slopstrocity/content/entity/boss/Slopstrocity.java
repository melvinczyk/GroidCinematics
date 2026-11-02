package com.groid.cinematics.added.slopstrocity.content.entity.boss;

import com.groid.cinematics.added.slopstrocity.api.vfx.ScreenShakeEffect;
import com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.hostile.AnimatableAttackGoal;
import com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.hostile.BandaidMoveToTargetGoal;
import com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.slopstrocity.SlopstrocityLeapChequeAttackGoal;
import com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.slopstrocity.SlopstrocityRollingBlunderAttackGoal;
import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableBoss;
import com.groid.cinematics.added.slopstrocity.content.entity.misc.WrappedFallingBlockEntity;
import com.groid.cinematics.added.slopstrocity.content.entity.projectile.SlopstrocitySpit;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocitySoundEvents;
import com.groid.cinematics.added.slopstrocity.util.ClientUtil;
import com.groid.cinematics.added.slopstrocity.util.EntityUtil;
import com.groid.cinematics.added.slopstrocity.util.MathUtil;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Slopstrocity
extends AnimatableBoss {
    public static final byte SLOP_SLAM_ATTACK_ID = 1;
    public static final byte SLOP_SPIT_ATTACK_ID = 2;
    public static final byte SLOP_STOMP_ATTACK_ID = 3;
    public static final byte ROLLING_BLUNDER_ATTACK_ID = 4;
    public static final byte LEAP_CHEQUE_ATTACK_ID = 5;
    public static final byte SLOPPY_CLEANUP_ATTACK_ID = 6;
    public static final int SLOP_SPIT_PROJECTILE_COUNT = 5;
    public static final double SLOP_SPIT_VOLLEY_ARC = 67.0;
    public static final double SLOP_SPIT_VOLLEY_RADIUS = 9.0;
    public static final double SLOP_SPIT_VOLLEY_LIFT = 1.0;
    public static final double SLOP_SPIT_Y_MOVEMENT_MULTIPLIER = 0.52;
    public static final double SLOP_SPIT_VELOCITY = 0.05;
    public static final double SLOP_SPIT_INACCURACY = 0.0;
    public static final String IDLE_ANIM = "Idle";
    public static final String DEATH_ANIM = "Death";
    public static final String SLOP_SLAM_ATTACK_ANIM = "Slop Slam Attack";
    public static final String SLOP_SPIT_ATTACK_ANIM = "Slop Spit Attack";
    public static final String SLOP_STOMP_LEFT_ATTACK_ANIM = "Slop Stomp Attack (Left)";
    public static final String SLOP_STOMP_RIGHT_ATTACK_ANIM = "Slop Stomp Attack (Right)";
    public static final String ROLLING_BLUNDER_ATTACK_ANIM = "Rolling Blunder Attack";
    public static final String LEAP_CHEQUE_START_ATTACK_ANIM = "Leap Cheque Attack (Start)";
    public static final String LEAP_CHEQUE_LOOP_ATTACK_ANIM = "Leap Cheque Attack (Loop)";
    public static final String LEAP_CHEQUE_END_ATTACK_ANIM = "Leap Cheque Attack (End)";
    public static final String SLOPPY_CLEANUP_LEFT_ATTACK_ANIM = "Sloppy Cleanup Attack (Left)";
    public static final String SLOPPY_CLEANUP_RIGHT_ATTACK_ANIM = "Sloppy Cleanup Attack (Right)";
    public static final String DOOZY_ANIM = "Doozy";
    public static final String UNDOOZY_ANIM = "Un-Doozy";
    private static final EntityDataAccessor<Integer> TOPSY_TURVY_TICKS = SynchedEntityData.defineId(Slopstrocity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TOPSY_TURVY_DURATION = SynchedEntityData.defineId(Slopstrocity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ROLLING_BLUNDER_TICKS = SynchedEntityData.defineId(Slopstrocity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final List<RegistryObject<SoundEvent>> IDLE_SOUND_EVENTS = List.of(SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_1, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_2, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_3,
            SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_4, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_5, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_6, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_7,
            SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_8, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_9, SlopstrocitySoundEvents.SLOPSTROCITY_IDLE_10);
    private final AnimationState idleAnimState = this.wrapState("Idle");
    private final AnimationState deathAnimState = this.wrapState("Death");
    private final AnimationState slopSlamAttackAnimState = this.wrapState("Slop Slam Attack");
    private final AnimationState slopSpitAttackAnimState = this.wrapState("Slop Spit Attack");
    private final AnimationState slopStompLeftAttackAnimState = this.wrapState("Slop Stomp Attack (Left)");
    private final AnimationState slopStompRightAttackAnimState = this.wrapState("Slop Stomp Attack (Right)");
    private final AnimationState rollingBlunderAttackAnimState = this.wrapState("Rolling Blunder Attack");
    private final AnimationState leapChequeStartAttackAnimState = this.wrapState("Leap Cheque Attack (Start)");
    private final AnimationState leapChequeLoopAttackAnimState = this.wrapState("Leap Cheque Attack (Loop)");
    private final AnimationState leapChequeEndAttackAnimState = this.wrapState("Leap Cheque Attack (End)");
    private final AnimationState sloppyCleanupLeftAttackAnimState = this.wrapState("Sloppy Cleanup Attack (Left)");
    private final AnimationState sloppyCleanupRightAttackAnimState = this.wrapState("Sloppy Cleanup Attack (Right)");
    private final AnimationState doozyAnimState = this.wrapState("Doozy");
    private final AnimationState undoozyAnimState = this.wrapState("Un-Doozy");
    private final ServerBossEvent bossEvent = this.createBossEvent((Component)Component.translatable((String)"entity.groidcinematics.slopstrocity").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
    private double aeOffset = 1.0;
    private double maxAEOffset = 1.0;
    private Runnable curQuakeCall = () -> {};
    private boolean kickoffQuake = false;
    private OptionalDouble baseQuakeYaw = OptionalDouble.empty();
    private Optional<BlockPos> baseQuakePos = Optional.empty();
    private Optional<AABB> baseQuakeAabb = Optional.empty();
    private final LongOpenHashSet quakedColumns = new LongOpenHashSet();
    private final BlockPos.MutableBlockPos quakeScanPos = new BlockPos.MutableBlockPos();
    private boolean loopedRollingBlunder = false;
    private boolean endedRollingBlunder = false;
    private boolean topsyTurvied = false;

    public Slopstrocity(EntityType<? extends AnimatableBoss> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
        this.setMaxUpStep(1.0F);   // GROID: 1.21's Attributes.STEP_HEIGHT
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.FOLLOW_RANGE, 55.0).add(Attributes.ARMOR, 20.0).add(Attributes.MAX_HEALTH, 500.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TOPSY_TURVY_TICKS, 0);
        this.entityData.define(TOPSY_TURVY_DURATION, 0);
        this.entityData.define(ROLLING_BLUNDER_TICKS, 0);
    }

    public int getTopsyTurvyTicks() {
        return (Integer)this.entityData.get(TOPSY_TURVY_TICKS);
    }

    public void setTopsyTurvyTicks(int topsyTurvyTicks) {
        this.entityData.set(TOPSY_TURVY_TICKS, topsyTurvyTicks);
    }

    public void incrementTopsyTurvyTicks(int incr) {
        this.setTopsyTurvyTicks(this.getTopsyTurvyTicks() + incr);
    }

    public int getTopsyTurvyDuration() {
        return (Integer)this.entityData.get(TOPSY_TURVY_DURATION);
    }

    public void setTopsyTurvyDuration(int topsyTurvyDuration) {
        this.entityData.set(TOPSY_TURVY_DURATION, topsyTurvyDuration);
    }

    public int getRollingBlunderTicks() {
        return (Integer)this.entityData.get(ROLLING_BLUNDER_TICKS);
    }

    public void setRollingBlunderTicks(int rollingBlunderTicks) {
        this.entityData.set(ROLLING_BLUNDER_TICKS, rollingBlunderTicks);
    }

    public void incrementRollingBlunderTicks(int incr) {
        this.setRollingBlunderTicks(this.getRollingBlunderTicks() + incr);
    }

    public boolean isDoozy() {
        return this.getTopsyTurvyDuration() > 0 && this.getTopsyTurvyTicks() < this.getTopsyTurvyDuration();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!this.level().isClientSide()) {
            return;
        }
        if (Objects.equals(key, ATTACK_ID) && (Byte)this.entityData.get(key) == 4 && this.getRollingBlunderTicks() == 0 && !this.loopedRollingBlunder) {
            this.loopedRollingBlunder = true;
            ClientUtil.enqueueRollingBlunderLoop(this);
        }
        if (Objects.equals(key, ROLLING_BLUNDER_TICKS) && (Integer)this.entityData.get(key) == 40 && !this.endedRollingBlunder) {
            this.endedRollingBlunder = true;
            ClientUtil.enqueueRollingBlunderOutro(this);
        }
        if (Objects.equals(key, TOPSY_TURVY_TICKS) && (Integer)this.entityData.get(key) == 1 && !this.topsyTurvied) {
            this.topsyTurvied = true;
            ClientUtil.enqueueTopsyTurvy(this);
        }
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, (Goal)new BandaidMoveToTargetGoal((Mob)this, 1.4){

            @Override
            public boolean canUse() {
                return super.canUse() && !Slopstrocity.this.isDoozy();
            }

            @Override
            public boolean canContinueToUse() {
                return super.canContinueToUse() && !Slopstrocity.this.isDoozy();
            }
        }.satisfactoryDist(4.5));
        this.goalSelector.addGoal(2, (Goal)new WaterAvoidingRandomStrollGoal((PathfinderMob)this, 1.1){

            public boolean canUse() {
                return super.canUse() && !Slopstrocity.this.isDoozy();
            }

            public boolean canContinueToUse() {
                return super.canContinueToUse() && !Slopstrocity.this.isDoozy();
            }
        });
        this.goalSelector.addGoal(0, new AnimatableAttackGoal<Slopstrocity>(this, (ObjectArrayList<String>)ObjectArrayList.of(new String[]{SLOP_SLAM_ATTACK_ANIM}), 48.8, true, (byte)1).attackArc(360.0).potentialTargetRadius(12.0).attackFrame(22.8, 25.0).attackTickCooldown(4.0).initiationRange(7.0).performDefaultAttack(false).additionalStartConditions(animatable -> !animatable.isDoozy() && animatable.random.nextDouble() >= 0.85).actionOnStart((animatable, target, potentialTargets, curTick) -> animatable.stopAnimation(IDLE_ANIM)).actionOnAttack((animatable, target, potentialTargets, curTick) -> {
            new ScreenShakeEffect(animatable.blockPosition(), 27.5, 0.0108f, 49.5f, 1.1f).enqueue(animatable.level());
            if (curTick == 23.0) {
                this.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_SLOP_SLAM_ATTACK.get());
                this.initializeQuake(4.0, 20.0, () -> this.causeAestheticEarthquake(this.aeOffset, 360.0f, 1.0 + this.aeOffset * 0.235));
            }
            this.hurtTargets((Slopstrocity)animatable, (LivingEntity)target, (List<LivingEntity>)potentialTargets);
        }).actionOnEnd((animatable, target, potentialTargets, curTick) -> animatable.playAnimation(IDLE_ANIM, true)));
        this.goalSelector.addGoal(0, new AnimatableAttackGoal<Slopstrocity>(this, (ObjectArrayList<String>)ObjectArrayList.of(new String[]{SLOP_STOMP_LEFT_ATTACK_ANIM, SLOP_STOMP_RIGHT_ATTACK_ANIM}), 58.4, true, (byte)3).attackArc(360.0).potentialTargetRadius(10.0).attackFrame(30.8, 33.4).attackTickCooldown(4.0).initiationRange(9.0).performDefaultAttack(false).additionalStartConditions(animatable -> !animatable.isDoozy() && animatable.random.nextDouble() >= 0.84).actionOnStart((animatable, target, potentialTargets, curTick) -> animatable.stopAnimation(IDLE_ANIM)).actionOnAttack((animatable, target, potentialTargets, curTick) -> {
            new ScreenShakeEffect(animatable.blockPosition(), 23.5, 0.0088f, 45.5f, 1.0f).enqueue(animatable.level());
            if (curTick == 31.0) {
                this.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_SLOP_STOMP_ATTACK.get());
                this.initializeQuake(4.0, 18.0, () -> this.causeAestheticEarthquake(this.aeOffset, 360.0f, 1.0 + this.aeOffset * 0.19));
            }
            this.hurtTargets((Slopstrocity)animatable, (LivingEntity)target, (List<LivingEntity>)potentialTargets);
        }).actionOnEnd((animatable, target, potentialTargets, curTick) -> animatable.playAnimation(IDLE_ANIM, true)));
        this.goalSelector.addGoal(0, (Goal)new SlopstrocityRollingBlunderAttackGoal(this, 1.45));
        this.goalSelector.addGoal(0, (Goal)new SlopstrocityLeapChequeAttackGoal(this));
        this.goalSelector.addGoal(0, new AnimatableAttackGoal<Slopstrocity>(this, (ObjectArrayList<String>)ObjectArrayList.of(new String[]{SLOPPY_CLEANUP_LEFT_ATTACK_ANIM, SLOPPY_CLEANUP_RIGHT_ATTACK_ANIM}), 39.2, true, (byte)6).attackArc(100.0).potentialTargetRadius(6.0).attackFrame(17.6, 18.0).attackTickCooldown(4.0).initiationRange(9.0).performDefaultAttack(false).additionalStartConditions(animatable -> !animatable.isDoozy() && animatable.random.nextDouble() >= 0.91).actionOnStart((animatable, target, potentialTargets, curTick) -> animatable.stopAnimation(IDLE_ANIM)).actionOnAttack((animatable, target, potentialTargets, curTick) -> {
            new ScreenShakeEffect(animatable.blockPosition(), 67.9, 0.0151f, 44.5f, 1.112f).enqueue(animatable.level());
            this.initializeQuake(4.0, 16.0, () -> this.causeAestheticEarthquake(this.aeOffset, (float)Math.min(180.0, this.aeOffset * 13.0), 1.0 + this.aeOffset * 0.15));
            this.hurtTargets((Slopstrocity)animatable, (LivingEntity)target, (List<LivingEntity>)potentialTargets);
        }).actionOnEnd((animatable, target, potentialTargets, curTick) -> animatable.playAnimation(IDLE_ANIM, true)));
        this.goalSelector.addGoal(0, new AnimatableAttackGoal<Slopstrocity>(this, (ObjectArrayList<String>)ObjectArrayList.of(new String[]{SLOP_SPIT_ATTACK_ANIM}), 40.0, true, (byte)2).attackArc(100.0).potentialTargetRadius(6.0).attackFrame(17.6, 18.0).attackTickCooldown(80.0).initiationRange(16.0).additionalStartConditions(animatable -> !animatable.isDoozy() && (animatable.random.nextDouble() >= 0.92 || animatable.getTarget() != null && (double)animatable.getTarget().distanceTo((Entity)animatable) >= 14.0 && this.random.nextDouble() >= 0.35)).actionOnStart((animatable, target, potentialTargets, curTick) -> animatable.stopAnimation(IDLE_ANIM)).actionOnAttack((animatable, target, potentialTargets, curTick) -> {
            new ScreenShakeEffect(animatable.blockPosition(), 50.9, 0.01754f, 40.5f, 1.121f).enqueue(animatable.level());
            EntityUtil.spitVolley((LivingEntity)animatable, 5, 67.0, 9.0, 1.0, 0.52, 0.05, 0.0, mouthPos -> {
                SlopstrocitySpit spit = new SlopstrocitySpit((LivingEntity)animatable, Vec3.ZERO, animatable.level());
                spit.setPos(mouthPos.x, mouthPos.y, mouthPos.z);
                return spit;
            });
            this.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_SLOP_SPIT_ATTACK.get());
        }).actionOnEnd((animatable, target, potentialTargets, curTick) -> animatable.playAnimation(IDLE_ANIM, true)));
        this.targetSelector.addGoal(0, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[]{Slopstrocity.class}).setAlertOthers(new Class[]{Slopstrocity.class}));
        this.targetSelector.addGoal(1, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
        this.targetSelector.addGoal(1, (Goal)new NearestAttackableTargetGoal((Mob)this, IronGolem.class, true));
    }

    /** GROID: Forge's hook for 1.21's onRemovedFromLevel. */
    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (this.getRemovalReason() == Entity.RemovalReason.UNLOADED_TO_CHUNK || this.getRemovalReason() == Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            return;
        }
        new ScreenShakeEffect(this.blockPosition(), 67.98, 0.00748f, 129.5f, 1.345f).enqueue(this.level());
        for (int i = 0; i < 10; ++i) {
            float xOffset = (this.getRandom().nextFloat() - 0.5f) * 8.0f;
            float yOffset = (this.getRandom().nextFloat() - 0.5f) * 4.0f;
            float zOffset = (this.getRandom().nextFloat() - 0.5f) * 8.0f;
            this.level().addParticle((ParticleOptions)ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)xOffset, this.getY() + 2.0 + (double)yOffset, this.getZ() + (double)zOffset, 0.0, 0.0, 0.0);
        }
        this.playSound((SoundEvent)SoundEvents.GENERIC_EXPLODE, 1.0f, this.getRandom().nextFloat() + 0.67f);
    }

    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        ItemStack slimeBlocks = Items.SLIME_BLOCK.getDefaultInstance();
        ItemStack moreSlimeBlocks = Items.SLIME_BLOCK.getDefaultInstance();
        ItemStack diamondBlocks = Items.DIAMOND.getDefaultInstance();
        slimeBlocks.setCount(64);
        moreSlimeBlocks.setCount(64);
        diamondBlocks.setCount(7);
        ItemEntity spawnedSlimeBlocks = this.spawnAtLocation(slimeBlocks);
        ItemEntity spawnedMoreSlimeBlocks = this.spawnAtLocation(slimeBlocks);
        ItemEntity spawnedDiamondBlocks = this.spawnAtLocation(diamondBlocks);
        if (spawnedSlimeBlocks != null) {
            spawnedSlimeBlocks.push(0.0, this.random.nextDouble(), 0.0);
        }
        if (spawnedMoreSlimeBlocks != null) {
            spawnedMoreSlimeBlocks.push(0.0, this.random.nextDouble(), 0.0);
        }
        if (spawnedDiamondBlocks != null) {
            spawnedDiamondBlocks.push(0.0, this.random.nextDouble(), 0.0);
        }
    }

    @Override
    protected void tickClientAnimations() {
        if (!(this.isMoving() || this.isDoozy() || this.isFunctionallyAnimatingAttack() || this.isDeadOrDying())) {
            this.playAnimation(IDLE_ANIM);
            this.stopAnimation(DOOZY_ANIM);
            this.stopAnimation(UNDOOZY_ANIM);
            this.loopedRollingBlunder = false;
            this.endedRollingBlunder = false;
            this.topsyTurvied = false;
        } else if (this.isDoozy()) {
            if (this.getTopsyTurvyTicks() >= this.getTopsyTurvyDuration() - 5) {
                this.stopAnimation(DOOZY_ANIM);
                this.playAnimation(UNDOOZY_ANIM, true);
                this.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_BEARINGS_CAUGHT.get(), 1.0f, Mth.clamp((float)(this.random.nextFloat() + 0.5f), (float)1.0f, (float)1.4f));
            } else {
                this.playAnimation(DOOZY_ANIM, true);
            }
        } else {
            this.stopAnimation(DOOZY_ANIM);
            this.stopAnimation(UNDOOZY_ANIM);
        }
        if (this.isDeadOrDying()) {
            this.playAnimation(DEATH_ANIM, true);
        } else {
            this.stopAnimation(DEATH_ANIM);
        }
    }

    @Override
    protected void tickServerAnimations() {
        if (this.kickoffQuake) {
            if (this.curQuakeCall != null) {
                this.curQuakeCall.run();
            }
            double d = this.aeOffset;
            this.aeOffset = d + 1.0;
            if (d > this.maxAEOffset) {
                this.kickoffQuake = false;
            }
        }
        if (this.getTopsyTurvyDuration() > 0) {
            this.incrementTopsyTurvyTicks(1);
            if (this.getTopsyTurvyTicks() >= this.getTopsyTurvyDuration()) {
                this.setTopsyTurvyTicks(0);
                this.setTopsyTurvyDuration(0);
                this.stopAnimation(DOOZY_ANIM);
                this.stopAnimation(UNDOOZY_ANIM);
            }
        }
    }

    @Override
    protected void tickGeneralClient() {
    }

    @Override
    public void die(DamageSource pDamageSource) {
        super.die(pDamageSource);
        if (!this.level().isClientSide()) {
            this.setTopsyTurvyTicks(0);
            this.setTopsyTurvyDuration(0);
        }
    }

    @Override
    public boolean isFunctionallyAnimatingAttack() {
        return false;
    }

    protected float getSoundVolume() {
        return 4.0f;
    }

    @NotNull
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return (SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_HURT.get();
    }

    @NotNull
    protected SoundEvent getDeathSound() {
        return (SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_SPLOOGE.get();
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
        super.playStepSound(pos, state);
        if (!this.isAttacking()) {
            this.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_STEP.get(), 0.67f, Math.min(0.45f, this.random.nextFloat()));
        }
    }

    @Override
    public int getDeathDuration() {
        return 40;
    }

    public boolean hasLineOfSight(Entity pEntity) {
        return (double)this.distanceTo(pEntity) <= this.getAttributeValue(Attributes.FOLLOW_RANGE) && (super.hasLineOfSight(pEntity) || Math.abs(pEntity.getY() - this.getY()) <= 8.0);
    }

    protected int calculateFallDamage(float pFallDistance, float pDamageMultiplier) {
        return 0;
    }

    @NotNull
    public PushReaction getPistonPushReaction() {
        return PushReaction.DESTROY;
    }

    @Override
    public BossEvent getBossInfo() {
        return this.bossEvent;
    }

    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    public boolean displayFireAnimation() {
        return false;
    }

    protected float getJumpPower() {
        return 0.0f;
    }

    @Override
    public boolean isAttackingStatically() {
        return super.isAttackingStatically() && this.getAttackId() != 4 && this.getAttackId() != 5;
    }

    protected boolean isAffectedByFluids() {
        return false;
    }

    public boolean isPushedByFluid(FluidType type) {
        return false;
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("TopsyTurvyTicks", this.getTopsyTurvyTicks());
        compound.putInt("TopsyTurvyDuration", this.getTopsyTurvyDuration());
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setTopsyTurvyTicks(compound.getInt("TopsyTurvyTicks"));
        this.setTopsyTurvyDuration(compound.getInt("TopsyTurvyDuration"));
    }

    public AnimationState getIdleAnimState() {
        return this.idleAnimState;
    }

    public AnimationState getDeathAnimState() {
        return this.deathAnimState;
    }

    public AnimationState getSlopSlamAttackAnimState() {
        return this.slopSlamAttackAnimState;
    }

    public AnimationState getSlopSpitAttackAnimState() {
        return this.slopSpitAttackAnimState;
    }

    public AnimationState getSlopStompLeftAttackAnimState() {
        return this.slopStompLeftAttackAnimState;
    }

    public AnimationState getSlopStompRightAttackAnimState() {
        return this.slopStompRightAttackAnimState;
    }

    public AnimationState getRollingBlunderAttackAnimState() {
        return this.rollingBlunderAttackAnimState;
    }

    public AnimationState getLeapChequeStartAttackAnimState() {
        return this.leapChequeStartAttackAnimState;
    }

    public AnimationState getLeapChequeLoopAttackAnimState() {
        return this.leapChequeLoopAttackAnimState;
    }

    public AnimationState getLeapChequeEndAttackAnimState() {
        return this.leapChequeEndAttackAnimState;
    }

    public AnimationState getSloppyCleanupLeftAttackAnimState() {
        return this.sloppyCleanupLeftAttackAnimState;
    }

    public AnimationState getSloppyCleanupRightAttackAnimState() {
        return this.sloppyCleanupRightAttackAnimState;
    }

    public AnimationState getDoozyAnimState() {
        return this.doozyAnimState;
    }

    public AnimationState getUndoozyAnimState() {
        return this.undoozyAnimState;
    }

    public double getCurrentAnimatedBlockOffset() {
        return this.aeOffset;
    }

    public void hurtTargets(Slopstrocity animatable, @Nullable LivingEntity target, List<LivingEntity> potentialTargets) {
        if (target != null && !target.noPhysics) {
            this.hurtTargetAngularly(animatable, target);
        }
        for (LivingEntity potentialTarget : potentialTargets) {
            if (potentialTarget == null || potentialTarget instanceof Slopstrocity || potentialTarget.noPhysics || potentialTarget == this || potentialTarget == target) continue;
            this.hurtTargetAngularly(animatable, potentialTarget);
        }
    }

    public void initializeQuake(double initialAEOffset, double maxAEOffset, Runnable quakeCall) {
        this.initializeQuake(initialAEOffset, maxAEOffset, quakeCall, null, null, null);
    }

    public void initializeQuake(double initialAEOffset, double maxAEOffset, Runnable quakeCall, Double baseQuakeYaw, BlockPos baseQuakePos, AABB baseQuakeAabb) {
        if (!this.kickoffQuake) {
            this.kickoffQuake = true;
            this.aeOffset = initialAEOffset;
            this.maxAEOffset = maxAEOffset;
            this.curQuakeCall = quakeCall;
            this.baseQuakeYaw = baseQuakeYaw == null ? OptionalDouble.empty() : OptionalDouble.of(baseQuakeYaw);
            this.baseQuakePos = Optional.ofNullable(baseQuakePos);
            this.baseQuakeAabb = Optional.ofNullable(baseQuakeAabb);
            this.quakedColumns.clear();
        }
    }

    public void causeAestheticEarthquake(double radius, float arc, double intensity) {
        Level curLevel = this.level();
        if (curLevel.isClientSide()) {
            return;
        }
        boolean hasMobGriefing = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        double curYaw = Math.toRadians(this.baseQuakeYaw.orElse(this.getYRot()));
        double facingX = -Math.sin(curYaw);
        double facingZ = Math.cos(curYaw);
        double centerAngle = Math.atan2(facingZ, facingX);
        double arcRad = Math.toRadians(arc);
        int steps = Math.max(1, (int)Math.ceil((double)arc / 10.0));
        double bopVelocity = Math.sqrt(0.08 * intensity) * 1.1;
        int centerX = this.baseQuakePos.map(Vec3i::getX).orElse(this.getBlockX());
        int centerZ = this.baseQuakePos.map(Vec3i::getZ).orElse(this.getBlockZ());
        AABB bossBox = this.baseQuakeAabb.orElse(this.getBoundingBox());
        for (int i = 0; i <= steps; ++i) {
            BlockState targetState;
            BlockPos surface;
            int z;
            double t = (double)i / (double)steps;
            double angle = centerAngle - arcRad / 2.0 + arcRad * t;
            int x = centerX + (int)Math.round(radius * Math.cos(angle));
            if (!this.quakedColumns.add(BlockPos.asLong((int)x, (int)0, (int)(z = centerZ + (int)Math.round(radius * Math.sin(angle))))) || (surface = this.findTopSolidBlock(curLevel, x, z)) == null || (double)x < bossBox.maxX && (double)x + 1.0 > bossBox.minX && (double)z < bossBox.maxZ && (double)z + 1.0 > bossBox.minZ || (targetState = curLevel.getBlockState(surface)).isAir() || targetState.getBlock() == Blocks.BEDROCK) continue;
            this.boingEntitiesInColumn(curLevel, surface, intensity);
            WrappedFallingBlockEntity fallingBlock = new WrappedFallingBlockEntity((EntityType<? extends FallingBlockEntity>)EntityType.FALLING_BLOCK, this.level());
            fallingBlock.setHeld(targetState.hasProperty((Property)BlockStateProperties.WATERLOGGED) ? (BlockState)targetState.setValue((Property)BlockStateProperties.WATERLOGGED, (Comparable)Boolean.FALSE) : targetState);
            fallingBlock.dropItem = false;
            fallingBlock.blocksBuilding = hasMobGriefing;
            fallingBlock.setPos((double)x + 0.5, surface.getY(), (double)z + 0.5);
            fallingBlock.setStartPos(fallingBlock.blockPosition());
            fallingBlock.setDeltaMovement(0.0, bopVelocity, 0.0);
            if (hasMobGriefing) {
                curLevel.setBlock(surface, targetState.getFluidState().createLegacyBlock(), 3);
            }
            curLevel.addFreshEntity((Entity)fallingBlock);
        }
    }

    private void boingEntitiesInColumn(Level level, BlockPos surface, double intensity) {
        double bopHeight = Math.max(2.0, intensity + 1.0);
        AABB targetCol = new AABB((double)surface.getX() - 0.35, (double)surface.getY() + 0.5, (double)surface.getZ() - 0.35, (double)surface.getX() + 1.35, (double)surface.getY() + bopHeight, (double)surface.getZ() + 1.35);
        double upward = 0.55 + 0.15 * intensity;
        for (LivingEntity potentialTarget : level.getEntitiesOfClass(LivingEntity.class, targetCol)) {
            if (potentialTarget == this) continue;
            Vec3 delta = potentialTarget.getDeltaMovement();
            potentialTarget.setDeltaMovement(delta.x, Math.max(delta.y, upward), delta.z);
        }
    }

    @Nullable
    private BlockPos findTopSolidBlock(Level level, int x, int z) {
        BlockPos.MutableBlockPos curPos = this.quakeScanPos.set(x, this.getBlockY() + 4, z);
        while ((double)curPos.getY() > this.getY() - 8.0) {
            BlockState state = level.getBlockState((BlockPos)curPos);
            if (!state.isAir() && !state.getCollisionShape((BlockGetter)level, (BlockPos)curPos).isEmpty()) {
                return curPos;
            }
            curPos.move(Direction.DOWN);
        }
        return null;
    }

    private void hurtTargetAngularly(Slopstrocity animatable, @Nullable LivingEntity target) {
        target.hurt(this.level().damageSources().mobAttack((LivingEntity)animatable), Math.max(5.0f, 37.5f - animatable.distanceTo((Entity)target)));
        double targetAngle = (MathUtil.getAngleBetweenEntities((Entity)animatable, (Entity)target) + 90.0) * Math.PI / 180.0;
        double kbMultiplier = -2.22;
        target.setDeltaMovement(kbMultiplier * Math.cos(targetAngle), target.getDeltaMovement().normalize().y + (this.random.nextDouble() * 2.0 + 0.2), kbMultiplier * Math.sin(targetAngle));
    }
}

