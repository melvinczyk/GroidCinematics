/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerBossEvent
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.BossEvent$BossBarOverlay
 *  net.minecraft.world.DifficultyInstance
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.AreaEffectCloud
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.MobType
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.projectile.ThrownPotion
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraftforge.network.NetworkHooks
 *  net.minecraftforge.network.PlayMessages$SpawnEntity
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.groid.cinematics.added.mechmonstrosity.entity;

import javax.annotation.Nullable;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import com.groid.cinematics.added.mechmonstrosity.procedures.AnimationsLOOPProcedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.AnimationsProcedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.MBDIEProcedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.MBTICKProcedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.MechMonstrositySCProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MechMonstrosityEntity
extends Monster
implements GeoEntity {
    public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(MechMonstrosityEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(MechMonstrosityEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(MechMonstrosityEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    public static final EntityDataAccessor<String> ANIM_NAME = SynchedEntityData.defineId(MechMonstrosityEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> ANIM_SEQ = SynchedEntityData.defineId(MechMonstrosityEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    /** Animations that loop until the server ends them (the others play once and fall back to idle or walk). */
    private static final java.util.Set<String> LOOPED = java.util.Set.of("A04", "A06");
    public String animationprocedure = "empty";
    public double lastAnimData;
    private int clientSeq = -1;
    private String playing;
    private int playingSince;
    public final com.groid.cinematics.added.mechmonstrosity.combat.MechDirector director = new com.groid.cinematics.added.mechmonstrosity.combat.MechDirector();
    private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public MechMonstrosityEntity(PlayMessages.SpawnEntity packet, Level world) {
        this((EntityType<MechMonstrosityEntity>)((EntityType)MechmonstrosityModEntities.MECH_MONSTROSITY.get()), world);
    }

    public MechMonstrosityEntity(EntityType<MechMonstrosityEntity> type, Level world) {
        super(type, world);
        this.xpReward = 200;
        this.setNoAi(false);
        this.setPersistenceRequired();
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SHOOT, false);
        this.entityData.define(ANIMATION, "undefined");
        this.entityData.define(TEXTURE, "mechbehemoth");
        this.entityData.define(ANIM_NAME, "");
        this.entityData.define(ANIM_SEQ, 0);
    }

    public void setTexture(String texture) {
        this.entityData.set(TEXTURE, texture);
    }

    public String getTexture() {
        return (String)this.entityData.get(TEXTURE);
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
        this.targetSelector.addGoal(2, (Goal)new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>((Mob)this, net.minecraft.world.entity.player.Player.class, 10, false, false, e -> true));
        this.targetSelector.addGoal(3, (Goal)new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>((Mob)this, net.minecraft.world.entity.LivingEntity.class, 10, false, false, e -> e.getTags().contains("mechtarget")));   // dev: a tagged mob stands in for a player
    }

    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public SoundEvent getHurtSound(DamageSource ds) {
        return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.hurt"));
    }

    public SoundEvent getDeathSound() {
        return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(""));
    }

    public boolean hurt(DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud) {
            return false;
        }
        if (source.is(DamageTypes.FALL)) {
            return false;
        }
        if (source.is(DamageTypes.CACTUS)) {
            return false;
        }
        if (source.is(DamageTypes.DROWN)) {
            return false;
        }
        if (source.is(DamageTypes.LIGHTNING_BOLT)) {
            return false;
        }
        if (source.is(DamageTypes.FALLING_ANVIL)) {
            return false;
        }
        if (source.is(DamageTypes.DRAGON_BREATH)) {
            return false;
        }
        if (source.is(DamageTypes.WITHER)) {
            return false;
        }
        if (source.getMsgId().equals("witherSkull")) {
            return false;
        }
        if (!source.is(DamageTypes.FELL_OUT_OF_WORLD) && amount > 20.0f) {
            return super.hurt(source, 20.0f);
        }
        return super.hurt(source, amount);
    }

    public void die(DamageSource source) {
        super.die(source);
        MBDIEProcedure.execute((LevelAccessor)this.level(), (Entity)this);
    }

    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        MechMonstrositySCProcedure.execute((Entity)this);
        return retval;
    }

    public void baseTick() {
        super.baseTick();
        MBTICKProcedure.execute((LevelAccessor)this.level(), (Entity)this);
        com.groid.cinematics.added.mechmonstrosity.combat.MechAnimBridge.tick(this);
        this.director.tick(this);
        this.refreshDimensions();
    }

    public EntityDimensions getDimensions(Pose p_33597_) {
        return super.getDimensions(p_33597_).scale(2.8f);
    }

    public boolean canChangeDimensions() {
        return false;
    }

    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    public void customServerAiStep() {
        super.customServerAiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
    }

    public static void init() {
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.6);
        builder = builder.add(Attributes.MAX_HEALTH, 600.0);
        builder = builder.add(Attributes.ARMOR, 10.0);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 10.0);
        builder = builder.add(Attributes.FOLLOW_RANGE, 100.0);
        builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 100.0);
        return builder;
    }

    /** Starts an animation on every client (server side): they play it once, or loop it for {@link #LOOPED}. */
    public void playAnim(String name) {
        this.animationprocedure = name;
        this.entityData.set(ANIM_NAME, name);
        this.entityData.set(ANIM_SEQ, this.entityData.get(ANIM_SEQ) + 1);
    }

    public String currentAnim() {
        return this.entityData.get(ANIM_NAME);
    }

    private PlayState mainPredicate(AnimationState<MechMonstrosityEntity> state) {
        AnimationController<MechMonstrosityEntity> c = state.getController();
        int seq = this.entityData.get(ANIM_SEQ);
        if (seq != this.clientSeq) {
            this.clientSeq = seq;
            String n = this.entityData.get(ANIM_NAME);
            this.playing = n.isEmpty() || n.equals("idle") || n.equals("walk") ? null : n;
            this.playingSince = this.tickCount;
            c.forceAnimationReset();
        }
        if (this.playing != null) {
            boolean loop = LOOPED.contains(this.playing);
            if (!loop && this.tickCount - this.playingSince > 3 && c.hasAnimationFinished()) {
                this.playing = null;
            } else {
                return state.setAndContinue(loop ? RawAnimation.begin().thenLoop(this.playing) : RawAnimation.begin().thenPlay(this.playing));
            }
        }
        return state.setAndContinue(RawAnimation.begin().thenLoop(this.walkAnimation.speed() > 0.04f ? "walk" : "idle"));
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime == 1) {
            this.remove(Entity.RemovalReason.KILLED);
            this.dropExperience();
        }
    }

    public String getSyncedAnimation() {
        return (String)this.entityData.get(ANIMATION);
    }

    public void setAnimation(String animation) {
        this.entityData.set(ANIMATION, animation);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 6, this::mainPredicate)});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

