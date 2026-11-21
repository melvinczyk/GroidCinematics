package com.groid.cinematics.added.archaion.entities;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.ai.SleepingState;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODBodySlamAction;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODInterceptShootAction;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODRollAction;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODShootAction;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODSmashGroundAction;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODSpawnArchaicsAction;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODSwingSpinAction;
import com.groid.cinematics.added.archaion.entities.ai.controls.look.LastOfDeepslateLookControl;
import com.groid.cinematics.added.archaion.entities.ai.controls.move.ACMoveControl;
import com.groid.cinematics.added.archaion.entities.ai.controls.pathnav.LargeEntityPathNavigation;
import com.groid.cinematics.added.archaion.entities.ai.goals.GoToTargetGoal;
import com.groid.cinematics.added.archaion.entities.ai.goals.LODAttackableRandomTargetGoal;
import com.groid.cinematics.added.archaion.entities.ai.systems.ArchaicRaid;
import com.groid.cinematics.added.archaion.misc.LODTheme;
import com.groid.cinematics.added.archaion.network.ACNetwork;
import com.groid.cinematics.added.archaion.network.BossBarDataOutput;
import com.groid.cinematics.added.archaion.network.s2c.BossMusicPacket;
import com.groid.cinematics.added.archaion.registry.ACEffects;
import com.groid.cinematics.added.archaion.registry.ACEntityDataSerializers;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import java.util.Map;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LastOfDeepslate
extends Monster
implements ACEntity<LastOfDeepslate>,
PowerableMob {
    public static final EntityDataAccessor<SleepingState> SLEEPING_STATE = SynchedEntityData.defineId(LastOfDeepslate.class, (EntityDataSerializer)((EntityDataSerializer)ACEntityDataSerializers.SLEEPING_STATE.get()));
    public static final EntityDataAccessor<Boolean> HAS_CHARGED_ARCHAICS = SynchedEntityData.defineId(LastOfDeepslate.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> ECHO_CHARGES_FED = SynchedEntityData.defineId(LastOfDeepslate.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> RAID_PHASE = SynchedEntityData.defineId(LastOfDeepslate.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public final EntityAnimationManager animationManager = new EntityAnimationManager((Entity)this);
    public final ActionManager<LastOfDeepslate> attackManager = new ActionManager<LastOfDeepslate>(this);
    public final ACAnimation deathAnim = new ACAnimation((Entity)this);
    public final ACAnimation wakingAnim = new ACAnimation((Entity)this);
    public final ACAnimation shootAnim = new ACAnimation((Entity)this);
    public final ACAnimation smashGroundAnim = new ACAnimation((Entity)this);
    public final ACAnimation swingSpinAnim = new ACAnimation((Entity)this);
    public final ACAnimation interceptShootAnim = new ACAnimation((Entity)this);
    public final ACAnimation rollingAnim = new ACAnimation((Entity)this);
    public final ACAnimation spawnArchaicsAnim = new ACAnimation((Entity)this);
    public final ACAnimation bodySlamAnim = new ACAnimation((Entity)this);
    public final ServerBossEvent bossEvent;
    public final ArchaicRaid archaicSystem = new ArchaicRaid(this);
    public int shootingCooldown = 0;
    public int wakingStartTick = 0;
    public boolean deathAnimationPlayed = false;
    public LODTheme musicPhase = LODTheme.PHASE_1;

    public LastOfDeepslate(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setMaxUpStep(1.5f);
        this.moveControl = new ACMoveControl<LastOfDeepslate>(this);
        this.navigation = new LargeEntityPathNavigation((Mob)this, level);
        this.lookControl = new LastOfDeepslateLookControl((Mob)this);
        this.bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
        this.attackManager.addAction((ManagedAction<LastOfDeepslate>)new LODSmashGroundAction(this), 100);
        this.attackManager.addAction((ManagedAction<LastOfDeepslate>)new LODSwingSpinAction(this), 150);
        this.attackManager.addAction((ManagedAction<LastOfDeepslate>)new LODShootAction(this), 150);
        this.attackManager.addAction((ManagedAction<LastOfDeepslate>)new LODInterceptShootAction(this), 500);
        this.attackManager.addAction((ManagedAction<LastOfDeepslate>)new LODRollAction(this), action -> ((LastOfDeepslate)action.entity).getArchaicSystem().getPhasesTriggered() < 2 ? 40 : 70);
        this.attackManager.setPriorityAction(new LODSpawnArchaicsAction(this));
        this.attackManager.addAction((ManagedAction<LastOfDeepslate>)new LODBodySlamAction(this), 100);
    }

    public ArchaicRaid getArchaicSystem() {
        return this.archaicSystem;
    }

    public ServerBossEvent getBossEvent() {
        return this.bossEvent;
    }

    public void sendBossMusic(LODTheme theme) {
        for (ServerPlayer player : this.bossEvent.getPlayers()) {
            ACNetwork.sendToPlayer(player, new BossMusicPacket(theme));
        }
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(1, (Goal)new GoToTargetGoal((Mob)this, 1.25f, this.getBbWidth() * 1.5f));
        this.goalSelector.addGoal(2, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 0.0f));
        this.targetSelector.addGoal(1, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
        this.targetSelector.addGoal(2, (Goal)new LODAttackableRandomTargetGoal((Mob)this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 600.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 35.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.ARMOR, 15.0).add(Attributes.KNOCKBACK_RESISTANCE, 2.0);
    }

    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public EntityAnimationManager getAnimationManager() {
        return this.animationManager;
    }

    @Override
    public List<ActionManager<LastOfDeepslate>> getActionManagers() {
        return List.of(this.attackManager);
    }

    public boolean isPushable() {
        return false;
    }

    protected void pushEntities() {
    }

    @Override
    public float getRotationFreedom() {
        return 0.15f;
    }

    public boolean canAttack(LivingEntity target) {
        if (this.archaicSystem.isOwnedArchaic(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            this.archaicSystem.tick();
            if (this.shootingCooldown > 0) {
                --this.shootingCooldown;
            }
            SleepingState currentState = this.getSleepingState();
            int curWakingTick = this.tickCount - this.wakingStartTick;
            if (currentState == SleepingState.WAKING) {
                if (curWakingTick == 45) {
                    this.playSound((SoundEvent)ACSounds.LOD_ACTIVATE_SMASH.get(), 3.0f, 1.0f);
                    for (ServerPlayer player : ((ServerLevel)this.level()).getPlayers(p -> this.getSensing().hasLineOfSight((Entity)p) || this.distanceTo((Entity)p) < 512.0f)) {
                        this.addBossBarPlayer(this.bossEvent, player, 0);
                    }
                    this.sendPhaseSwitchMessage();
                }
                if (curWakingTick >= 80) {
                    this.setSleepingState(SleepingState.AWAKE);
                    this.setNoAi(false);
                }
            }
        } else if (this.getSleepingState() != SleepingState.SLEEPING && !this.isRemoved()) {
            ParticleEmitterInfo info;
            if (this.tickCount % 8 == 0) {
                info = new ParticleEmitterInfo(Archaion.prefix("lod_aura"));
                AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position().add(this.getDeltaMovement().scale(3.0)).add(0.0, 0.5, 0.0)).scale(1.25f));
            }
            if (this.tickCount % 20 == 0 && this.getPhase() == 2) {
                info = new ParticleEmitterInfo(Archaion.prefix("lod_smoking"));
                AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position().add(0.0, 3.0, 0.0)).scale(1.5f));
            }
        }
    }

    public void sendPhaseSwitchMessage() {
        this.getBossEvent().getPlayers().forEach(player -> {
            if (player.level().dimension() == com.groid.cinematics.memory.MemoryRealm.DIM) return;   // GROID: no words on screen in a memory
            int phase = this.archaicSystem.getPhasesTriggered();
            String key = String.format("misc.groidcinematics.last_of_deepslate.phase_%s_notifier", phase + 1);   // GROID: the port's namespace (was the raw key)
            int color = switch (phase) {
                case 2 -> 16775017;
                case 1 -> 46079;
                default -> 0x59FFF9;
            };
            player.sendSystemMessage((Component)Component.translatable((String)key).withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(color)));
        });
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (!this.deathAnimationPlayed) {
            if (this.getSleepingState() != SleepingState.AWAKE) {
                this.setSleepingState(SleepingState.AWAKE);
            }
            this.bossEvent.getPlayers().forEach(player -> ACNetwork.sendToPlayer(player, new BossMusicPacket(LODTheme.STOP)));
            this.deathAnim.forceStart();
            this.deathAnimationPlayed = true;
        }
        if (this.deathTime >= 60 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent((Entity)this, (byte)60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public boolean isNoAi() {
        return super.isNoAi() || this.getSleepingState() != SleepingState.AWAKE;
    }

    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.getSleepingState() == SleepingState.AWAKE) {
            this.addBossBarPlayer(this.bossEvent, player, 0);
        }
    }

    @Override
    public void writeBossBarData(BossBarDataOutput output) {
        this.archaicSystem.writeBossBarData(output);
    }

    @Override
    public void addBossBarPlayer(ServerBossEvent bossEvent, ServerPlayer player, int bossIdx, Map<String, Integer> values) {
        ACEntity.super.addBossBarPlayer(bossEvent, player, bossIdx, values);
        ACNetwork.sendToPlayer(player, new BossMusicPacket(this.musicPhase));
    }

    @Override
    public void removeBossBarPlayer(ServerBossEvent bossEvent, ServerPlayer player) {
        ACEntity.super.removeBossBarPlayer(bossEvent, player);
        ACNetwork.sendToPlayer(player, new BossMusicPacket(LODTheme.STOP));
    }

    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.removeBossBarPlayer(this.bossEvent, player);
    }

    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    public boolean fireImmune() {
        return true;
    }

    public boolean hurt(DamageSource source, float damage) {
        float threshold;
        if (this.getSleepingState() != SleepingState.AWAKE) {
            return false;
        }
        if (this.attackManager.getCurrentAction() instanceof LODSpawnArchaicsAction) {
            return false;
        }
        int aliveArchaics = this.archaicSystem.countChargedArchaics();
        if ((damage *= this.archaicSystem.getArchaicProtectionMultiplier(aliveArchaics)) > (threshold = this.getMaxHealth() * 0.04f)) {
            damage *= this.getAntiBurstMultiplier(damage, threshold);
        }
        if (aliveArchaics > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            damage = Math.min(damage, this.getHealth() - 1.0f);
        }
        return super.hurt(source, damage);
    }

    public float getAntiBurstMultiplier(float damage, float threshold) {
        int players = Math.max(1, this.archaicSystem.countNearbyPlayers());
        float floor = Math.max(0.05f, 0.2f - 0.03f * (float)(players - 1));
        float excess = damage - threshold;
        return floor + (1.0f - floor) / (1.0f + excess / threshold);
    }

    public boolean doHurtTarget(Entity target) {
        boolean result = super.doHurtTarget(target);
        if (result && target instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)target;
            int phases = this.archaicSystem.getPhasesTriggered();
            int amplifier = phases >= 2 ? 1 : (phases == 1 ? 0 : -1);
            if (amplifier >= 0) {
                living.addEffect(new MobEffectInstance(ACEffects.ARMOR_BREAK.get(), 200, amplifier));
            }
        }
        return result;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SLEEPING_STATE, SleepingState.SLEEPING);
        this.entityData.define(HAS_CHARGED_ARCHAICS, false);
        this.entityData.define(ECHO_CHARGES_FED, 0);
        this.entityData.define(RAID_PHASE, 0);
    }

    public boolean hasChargedArchaics() {
        return (Boolean)this.entityData.get(HAS_CHARGED_ARCHAICS);
    }

    public boolean isPowered() {
        return this.hasChargedArchaics();
    }

    public int getEchoChargesFed() {
        return (Integer)this.entityData.get(ECHO_CHARGES_FED);
    }

    public void setEchoChargesFed(int echoChargesFed) {
        this.entityData.set(ECHO_CHARGES_FED, echoChargesFed);
    }

    public void setHasChargedArchaics(boolean hasChargedArchaics) {
        this.entityData.set(HAS_CHARGED_ARCHAICS, hasChargedArchaics);
    }

    public int getPhase() {
        return (Integer)this.entityData.get(RAID_PHASE);
    }

    public void setPhase(int phase) {
        this.entityData.set(RAID_PHASE, phase);
    }

    public SleepingState getSleepingState() {
        return (SleepingState)((Object)this.entityData.get(SLEEPING_STATE));
    }

    public void setSleepingState(SleepingState state) {
        this.entityData.set(SLEEPING_STATE, state);
    }

    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        if (input.contains("sleepState")) {
            this.setSleepingState(SleepingState.values()[input.getInt("sleepState")]);
        }
        this.archaicSystem.load(input);
        this.setPhase(this.archaicSystem.getPhasesTriggered());
        this.setEchoChargesFed(input.getInt("echoChargesFed"));
        LODTheme lODTheme = this.musicPhase = input.getBoolean("finalThemeStarted") ? LODTheme.PHASE_3 : LODTheme.fromPhase(input.getInt("musicPhase"));
        if (!(this.attackManager.getCurrentAction() instanceof LODSpawnArchaicsAction)) {
            this.attackManager.stopCurrentAction();
        }
    }

    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putInt("sleepState", this.getSleepingState().ordinal());
        this.archaicSystem.save(output);
        output.putInt("echoChargesFed", this.getEchoChargesFed());
        output.putInt("musicPhase", this.musicPhase.ordinal() + 1);
    }

    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.getSleepingState() == SleepingState.SLEEPING && stack.is(net.minecraft.world.item.Items.ECHO_SHARD)) {
            stack.shrink(1);
            this.feedEchoCharge();
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public void feedEchoCharge() {
        this.setEchoChargesFed(this.getEchoChargesFed() + 1);
        this.playSound((SoundEvent)ACSounds.LOD_AMBIENT.get(), 3.0f, 1.0f);
        int requiredEchoCharges = 4;
        if (this.getEchoChargesFed() >= requiredEchoCharges) {
            this.beginWaking();
        }
        this.playSound((SoundEvent)ACSounds.LOD_ECHO_CHARGE_INTERACT.get(), 3.0f, 1.0f);
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_feed_charge"));
        AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position().add(this.getDeltaMovement().scale(3.0)).add(0.0, 0.5, 0.0)).scale(1.75f));
    }

    private void beginWaking() {
        this.setSleepingState(SleepingState.WAKING);
        this.playSound((SoundEvent)ACSounds.LOD_ACTIVATE.get(), 3.0f, 1.0f);
        this.wakingAnim.forceStart();
        this.wakingStartTick = this.tickCount;
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.getSleepingState() != SleepingState.AWAKE) {
            return null;
        }
        return (SoundEvent)ACSounds.LOD_AMBIENT.get();
    }

    protected float getSoundVolume() {
        return 3.0f;
    }

    protected SoundEvent getDeathSound() {
        return (SoundEvent)ACSounds.LOD_DEATH.get();
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return (SoundEvent)ACSounds.LOD_HURT.get();
    }

    protected void playStepSound(BlockPos pos, BlockState blockState) {
        super.playStepSound(pos, blockState);
        this.playSound((SoundEvent)ACSounds.LOD_STEP.get(), 1.0f, 1.0f);
    }

    public float getSecondsToDisableBlocking() {
        return 7.5f;
    }

    /** GROID: 1.21's EntityType eyeHeight, which 1.20.1 has no builder call for. */
    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return 5.0f;
    }
}
