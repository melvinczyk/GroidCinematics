package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.entity.royal.QueenEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.worldgen.thoraxis.ThoraxisUndersideManager;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ManticoreEntity extends Monster implements GeoEntity, GlimmerEcho, com.groid.cinematics.added.antarchy.brain.BrainBoss, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder, com.groid.cinematics.added.beast.HuntActor {
   private static final UUID GLIMMER_DAMAGE_ID = UUID.fromString("6f1d2c3a-8b4e-4d7f-9a21-5c3e7b9d0f42");
   private static final int BASE_XP_REWARD = 12;
   private static final String GLIMMER_ECHO_OWNER_KEY = "GlimmerEchoOwner";
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(ManticoreEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
   private static final RawAnimation BITE_ANIM = RawAnimation.begin().thenPlay("bite");
   private static final RawAnimation FLY_BITE_ANIM = RawAnimation.begin().thenPlay("fly_bite");
   private static final RawAnimation STING_ANIM = RawAnimation.begin().thenPlay("sting");
   private static final RawAnimation FLY_START_ANIM = RawAnimation.begin().thenPlay("fly_start");
   private static final RawAnimation FLY_LAND_ANIM = RawAnimation.begin().thenPlay("fly_land");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private @Nullable UUID summonerId;
   private @Nullable UUID playerSummonerId;
   private int lostSummonerTicks;
   private int takeoffCooldown;
   private int stingCooldown;
   private boolean wasFlyingLastTick;
   private @Nullable UUID glimmerEchoOwner;
   private @Nullable BlockPos lastSummonerPos;

   // GROID: its mind (ManticoreBrain, docs/beasts/ANTARCHY.md) and its clips, on their own controller
   final ManticoreBrain brain = new ManticoreBrain(this);
   private static final RawAnimation VOLLEY_ANIM = RawAnimation.begin().thenPlay("volley");
   private static final RawAnimation POUNCE_ANIM = RawAnimation.begin().thenPlay("pounce");

   public ManticoreEntity(EntityType<? extends ManticoreEntity> type, Level level) {
      super(type, level);
      this.moveControl = new FlyingMoveControl(this, 10, true);
      this.xpReward = 12;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(GLIMMER_ECHO, false);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 0 : 12;
   }

   public void setGlimmerEchoOwner(@Nullable UUID owner) {
      this.glimmerEchoOwner = owner;
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.manticore.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isGlimmerEcho() ? BuiltInLootTables.EMPTY : super.getDefaultLootTable();
   }

   public boolean fireImmune() {
      return true;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.manticoreHealth()).add(Attributes.MOVEMENT_SPEED, 0.55D).add(Attributes.FLYING_SPEED, 2.6D).add(Attributes.ATTACK_DAMAGE, AntarchySettings.manticoreAttackDamage()).add(Attributes.FOLLOW_RANGE, 28.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
   }

   public static boolean canSpawn(EntityType<ManticoreEntity> type, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.MOB_SUMMONED) {
         if (pos.getY() < 0 && level.getDifficulty() != Difficulty.PEACEFUL) {
            if (ThoraxisUndersideManager.isUndersideCeilingSpawn(type, level, pos)) {
               return true;
            } else {
               BlockState below = level.getBlockState(pos.below());
               boolean floorSupport = !below.is(Blocks.BEDROCK) && below.isFaceSturdy(level, pos.below(), Direction.UP);
               return floorSupport && level.isEmptyBlock(pos) && Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random);
            }
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   protected PathNavigation createNavigation(Level level) {
      FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
      navigation.setCanOpenDoors(false);
      navigation.setCanFloat(true);
      navigation.setCanPassDoors(true);
      return navigation;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new ManticoreEntity.ManticoreAttackGoal(this));
      this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.9D));
      this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::canTargetEntity));
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, AntarchySettings.manticoreHealth());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public void markQueenSummoned(UUID queenId) {
      this.summonerId = queenId;
      this.playerSummonerId = null;
      this.lostSummonerTicks = 0;
      this.setPersistenceRequired();
   }

   public void markPlayerSummoned(UUID playerId) {
      this.playerSummonerId = playerId;
      this.summonerId = null;
      this.lostSummonerTicks = 0;
      this.setPersistenceRequired();
   }

   public boolean isSummonedBy(UUID queenId) {
      return queenId.equals(this.summonerId);
   }

   public boolean isQueenSummoned() {
      return this.summonerId != null;
   }

   public boolean isPlayerSummoned() {
      return this.playerSummonerId != null;
   }

   public boolean isAlliedTo(Entity entity) {
      return entity != null && this.playerSummonerId != null && entity.getUUID().equals(this.playerSummonerId) ? true : super.isAlliedTo(entity);
   }

   public static int countSummonedBy(ServerLevel level, UUID queenId) {
      int count = 0;

      for(Entity entity : level.getAllEntities()) {
         if (entity instanceof ManticoreEntity manticore) {
            if (manticore.isAlive() && manticore.isSummonedBy(queenId)) {
               ++count;
            }
         }
      }

      return count;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return this.summonerId == null && this.playerSummonerId == null && super.removeWhenFarAway(distanceToClosestPlayer);
   }

   public boolean requiresCustomPersistence() {
      return this.summonerId != null || this.playerSummonerId != null || super.requiresCustomPersistence();
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.isGlimmerEcho()) {
            GlimmerEchoes.tickAmbient(this, 8, 3);
            if (GlimmerEchoes.tickOwnedSummon(this, this.glimmerEchoOwner)) {
               return;
            }
         }

         this.tickQueenSummonInversionRule();
         boolean flying = !this.onGround();
         if (flying != this.wasFlyingLastTick) {
            this.triggerAnim("controller", flying ? "fly_start" : "fly_land");
            this.wasFlyingLastTick = flying;
         }

         if (flying && this.tickCount % 16 == 0) {
            this.playSound((SoundEvent)AntarchySoundEvents.MANTICORE_FLY.get(), 0.65F, 0.9F + this.random.nextFloat() * 0.2F);
         }

         if (this.takeoffCooldown > 0) {
            --this.takeoffCooldown;
         }

         if (this.stingCooldown > 0) {
            --this.stingCooldown;
         }

         this.tickQueenSummonCleanup();
         this.tickPlayerSummonCleanup();
         this.tickPlayerSummonTarget();
         this.tickQueenSummonTarget();
         LivingEntity target = this.getTarget();
         this.brain.tick(target);
         if (this.brain.busy()) this.brain.tickMove(target);     // GROID: a brain move has the body
         if (target != null && target.isAlive() && !this.brain.busy()) {
            if (this.onGround() && this.takeoffCooldown <= 0 && this.distanceToSqr(target) > 6.0D && this.distanceToSqr(target) > 144.0D) {     // GROID: it takes wing only to cover ground
               this.takeoff();
            }

            if (!this.isPlayerSummoned() && !this.isQueenSummoned() && this.tickCount % 40 == 0) {
               this.spreadSwarmTarget(target);
            }
         }

      }
   }

   private void tickPlayerSummonTarget() {
      if (this.playerSummonerId != null) {
         Level entity$t = this.level();
         if (entity$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)entity$t;
            Entity entity = serverLevel.getEntity(this.playerSummonerId);
            if (entity instanceof Player) {
               Player player = (Player)entity;
               if (player.isAlive()) {
                  LivingEntity target = player.getLastHurtMob();
                  if (target == null || !target.isAlive() || !this.canTargetEntity(target)) {
                     target = player.getLastHurtByMob();
                  }

                  if (target != null && target.isAlive() && this.canTargetEntity(target)) {
                     if (this.getTarget() != target) {
                        this.setTarget(target);
                     }
                  } else if (this.getTarget() != null && !this.canTargetEntity(this.getTarget())) {
                     this.setTarget((LivingEntity)null);
                  }

                  return;
               }
            }

            return;
         }
      }

   }

   private void tickQueenSummonTarget() {
      if (this.summonerId != null) {
         Level entity$t = this.level();
         if (entity$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)entity$t;
            Entity entity = serverLevel.getEntity(this.summonerId);
            if (entity instanceof QueenEntity) {
               QueenEntity queen = (QueenEntity)entity;
               if (queen.isAlive()) {
                  LivingEntity attacker = this.getLastHurtByMob();
                  if (attacker instanceof Player && attacker.isAlive() && this.canTargetEntity(attacker) && this.tickCount - this.getLastHurtByMobTimestamp() <= 100) {
                     if (this.getTarget() != attacker) {
                        this.setTarget(attacker);
                     }

                     return;
                  }

                  LivingEntity target = queen.getTarget();
                  if (target != null && target.isAlive() && this.canTargetEntity(target)) {
                     if (this.getTarget() != target) {
                        this.setTarget(target);
                     }
                  } else if (this.getTarget() != null) {
                     this.setTarget((LivingEntity)null);
                  }

                  return;
               }
            }

            return;
         }
      }

   }

   private boolean canTargetEntity(LivingEntity target) {
      if (target != null && target != this && !this.isAlliedTo(target) && !target.isAlliedTo(this)) {
         if (this.playerSummonerId == null) {
            return true;
         } else {
            Level entity$t = this.level();
            if (entity$t instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)entity$t;
               Entity entity = serverLevel.getEntity(this.playerSummonerId);
               if (!(entity instanceof Player)) {
                  return false;
               } else {
                  Player player = (Player)entity;
                  return target == player.getLastHurtMob() || target == player.getLastHurtByMob();
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void setTarget(@Nullable LivingEntity target) {
      super.setTarget(target != null && !this.canTargetEntity(target) ? null : target);
   }

   private void tickQueenSummonCleanup() {
      if (this.summonerId != null) {
         Level summoner$t = this.level();
         if (summoner$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)summoner$t;
            Entity summoner = serverLevel.getEntity(this.summonerId);
            if (summoner instanceof QueenEntity) {
               QueenEntity queen = (QueenEntity)summoner;
               if (queen.isAlive()) {
                  this.lostSummonerTicks = 0;
                  this.lastSummonerPos = queen.blockPosition();
                  return;
               }
            }

            if (this.lastSummonerPos != null && !serverLevel.hasChunkAt(this.lastSummonerPos)) {
               return;
            }

            if (++this.lostSummonerTicks > 200) {
               this.discard();
            }

            return;
         }
      }

   }

   private void tickPlayerSummonCleanup() {
      if (this.playerSummonerId != null) {
         Level summoner$t = this.level();
         if (summoner$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)summoner$t;
            Entity summoner = serverLevel.getEntity(this.playerSummonerId);
            if (summoner instanceof Player) {
               Player player = (Player)summoner;
               if (player.isAlive()) {
                  this.lostSummonerTicks = 0;
                  return;
               }
            }

            if (++this.lostSummonerTicks > 200) {
               this.discard();
            }

            return;
         }
      }

   }

   public static void discardSummonedBy(ServerLevel level, UUID queenId) {
      List<ManticoreEntity> summoned = new ArrayList();

      for(Entity entity : level.getAllEntities()) {
         if (entity instanceof ManticoreEntity manticore) {
            if (manticore.isAlive() && manticore.isSummonedBy(queenId)) {
               summoned.add(manticore);
            }
         }
      }

      for(ManticoreEntity manticore : summoned) {
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, manticore.getX(), manticore.getY() + (double)manticore.getBbHeight() * 0.5D, manticore.getZ(), 24, 0.5D, 0.5D, 0.5D, 0.1D);
         manticore.discard();
      }

   }

   private void takeoff() {
      this.takeoffCooldown = 40;
      this.setDeltaMovement(this.getDeltaMovement().add(oppositeGravity(this).scale(0.55D)));
      this.hasImpulse = true;
      LivingEntity target = this.getTarget();
      if (target != null) {
         Vec3 above = target.position().add(oppositeGravity(this).scale(3.0D));
         this.getMoveControl().setWantedPosition(above.x, above.y, above.z, 1.2D);
      }

   }

   private void spreadSwarmTarget(LivingEntity currentTarget) {
      List<Player> nearbyPlayers = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(this.getAttributeValue(Attributes.FOLLOW_RANGE)), (playerx) -> playerx.isAlive() && this.canAttack(playerx));
      if (nearbyPlayers.size() >= 2) {
         List<ManticoreEntity> swarm = this.level().getEntitiesOfClass(ManticoreEntity.class, this.getBoundingBox().inflate(32.0D), (manticorex) -> manticorex != this && manticorex.isAlive());
         Player bestPlayer = null;
         int bestLoad = Integer.MAX_VALUE;

         for(Player player : nearbyPlayers) {
            int load = 0;

            for(ManticoreEntity manticore : swarm) {
               if (manticore.getTarget() == player) {
                  ++load;
               }
            }

            if (load < bestLoad) {
               bestLoad = load;
               bestPlayer = player;
            }
         }

         int currentLoad = 0;

         for(ManticoreEntity manticore : swarm) {
            if (manticore.getTarget() == currentTarget) {
               ++currentLoad;
            }
         }

         if (bestPlayer != null && bestPlayer != currentTarget && currentLoad - bestLoad >= 2) {
            this.setTarget(bestPlayer);
         }

      }
   }

   private static Vec3 oppositeGravity(Entity entity) {
      return GravityApi.isGravityInverted(entity) ? new Vec3(0.0D, -1.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
   }

   private void tickQueenSummonInversionRule() {
      if (this.isQueenSummoned() && !this.canUseQueenSummonInversion()) {
         if (this.hasEffect((MobEffect)AntarchyObjects.INVERTED_EFFECT.get())) {
            this.removeEffect((MobEffect)AntarchyObjects.INVERTED_EFFECT.get());
         }

         if (GravityApi.isGravityInverted(this) && GravityApi.isGravityForced(this)) {
            GravityApi.setGravityDirection(this, GravityDirection.DOWN, false);
         }

         this.setNoGravity(false);
      }
   }

   private boolean canUseQueenSummonInversion() {
      return ThoraxisUndersideManager.isThoraxis(this.level()) && this.getY() < 4.0D;
   }

   void performSting(LivingEntity enemy) {
      this.swing(InteractionHand.MAIN_HAND);
      this.playSound((SoundEvent)AntarchySoundEvents.MANTICORE_BITE.get(), 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner);
      if (enemy.hurt(this.damageSources().mobAttack(this), damage)) {
         enemy.addEffect(new MobEffectInstance(MobEffects.POISON, AntarchySettings.manticoreStingPoisonTicks(), 0), this);
      }

      this.stingCooldown = this.isGlimmerEcho() ? Math.max(10, (int)Math.round(60.0D * Math.max(0.0D, AntarchySettings.glimmerQueenCooldownMultiplier()))) : 60;
      this.triggerAnim("controller", "sting");
   }

   boolean stingReady() {
      return this.stingCooldown <= 0;
   }

   public boolean doHurtTarget(Entity target) {
      float multiplier = GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner);
      AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
      boolean scaled = multiplier != 1.0F && attackDamage != null;
      if (scaled) {
         attackDamage.removeModifier(GLIMMER_DAMAGE_ID);
         attackDamage.addTransientModifier(new AttributeModifier(GLIMMER_DAMAGE_ID, "manticore_glimmer_damage", (double)multiplier - 1.0D, Operation.MULTIPLY_TOTAL));
      }

      boolean hurt;
      try {
         hurt = super.doHurtTarget(target);
      } finally {
         if (scaled) {
            attackDamage.removeModifier(GLIMMER_DAMAGE_ID);
         }

      }

      if (hurt) {
         this.playSound((SoundEvent)AntarchySoundEvents.MANTICORE_BITE.get(), 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
         this.triggerAnim("controller", this.onGround() ? "bite" : "fly_bite");
      }

      return hurt;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.MANTICORE_IDLE.get();
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound((SoundEvent)AntarchySoundEvents.MANTICORE_WALK.get(), 0.55F, 0.9F + this.random.nextFloat() * 0.2F);
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      return this.isQueenSummoned() && effectInstance.getEffect() == AntarchyObjects.INVERTED_EFFECT.get() ? this.canUseQueenSummonInversion() : super.canBeAffected(effectInstance);
   }

   public boolean isInWall() {
      return false;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.summonerId != null) {
         tag.putUUID("QueenSummoner", this.summonerId);
      }

      if (this.lastSummonerPos != null) {
         tag.putLong("QueenSummonerPos", this.lastSummonerPos.asLong());
      }

      if (this.playerSummonerId != null) {
         tag.putUUID("PlayerSummoner", this.playerSummonerId);
      }

      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      if (this.glimmerEchoOwner != null) {
         tag.putUUID("GlimmerEchoOwner", this.glimmerEchoOwner);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.summonerId = tag.hasUUID("QueenSummoner") ? tag.getUUID("QueenSummoner") : null;
      this.playerSummonerId = tag.hasUUID("PlayerSummoner") ? tag.getUUID("PlayerSummoner") : null;
      this.lastSummonerPos = tag.contains("QueenSummonerPos") ? BlockPos.of(tag.getLong("QueenSummonerPos")) : null;
      this.lostSummonerTicks = 0;
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.glimmerEchoOwner = tag.hasUUID("GlimmerEchoOwner") ? tag.getUUID("GlimmerEchoOwner") : null;
   }

   // ---- GROID: the brain's hands (ManticoreBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      float pre = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      if (hurt && !this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
      return hurt;
   }

   boolean brainCanBite(@Nullable LivingEntity t) {
      return t != null && this.distanceToSqr(t) <= (double)(this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + t.getBbWidth()) + 2.0D && this.hasLineOfSight(t);
   }

   void brainBite(@Nullable LivingEntity t) {
      if (t != null) {
         this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
         this.doHurtTarget(t);
      }
   }

   boolean brainCanSting(@Nullable LivingEntity t) {
      return this.brainCanBite(t) && this.stingReady();     // in the air too: it is mostly on the wing
   }

   void brainSting(@Nullable LivingEntity t) {
      if (t != null) this.performSting(t);
   }

   void brainClip(String name) {
      this.triggerAnim("brain_action", name);
   }

   boolean brainFoe(LivingEntity e) {
      return e != this && e.isAlive() && this.canAttack(e) && !this.isAlliedTo(e) && !(e instanceof ManticoreEntity);
   }

   DamageSource brainDamage() {
      return this.damageSources().mobAttack(this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "controller", 3, this::locomotionPredicate)).triggerableAnim("bite", BITE_ANIM).triggerableAnim("fly_bite", FLY_BITE_ANIM).triggerableAnim("sting", STING_ANIM).triggerableAnim("fly_start", FLY_START_ANIM).triggerableAnim("fly_land", FLY_LAND_ANIM)});
      controllers.add(new AnimationController<>(this, "brain_action", 2, state -> PlayState.STOP).triggerableAnim("volley", VOLLEY_ANIM).triggerableAnim("pounce", POUNCE_ANIM));
         com.groid.cinematics.added.beast.HuntActor.register(this, controllers);
   }

   private PlayState locomotionPredicate(AnimationState<ManticoreEntity> state) {
      if (!this.onGround()) {
         return state.setAndContinue(FLY_ANIM);
      } else {
         return state.isMoving() ? state.setAndContinue(WALK_ANIM) : state.setAndContinue(IDLE_ANIM);
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   private static class ManticoreAttackGoal extends MeleeAttackGoal {
      private final ManticoreEntity manticore;

      ManticoreAttackGoal(ManticoreEntity manticore) {
         super(manticore, 1.6D, true);
         this.manticore = manticore;
      }

      @Override
      public void tick() {
         // GROID: after a run of moves it breaks off to the target's blind side (then a pounce or a volley fits)
         if (this.manticore.brain.mind.intent() == com.groid.cinematics.added.antarchy.brain.Mind.Intent.REPOSITION && this.manticore.getTarget() != null) {
            net.minecraft.world.phys.Vec3 side = this.manticore.brain.read.blindSide(8.0D);
            this.manticore.getNavigation().moveTo(side.x, side.y, side.z, 1.5D);
            return;
         }
         super.tick();
      }

      protected void checkAndPerformAttack(LivingEntity enemy, double distance) {
         if (this.isTimeToAttack() && this.manticore.brain.act(enemy)) {
            this.resetAttackCooldown();     // GROID: the brain picks (bite, sting, quills, pounce)
         }
      }
   }

   // GROID: hit zones on the model's own bones (added/beast/BeastParts), wounds and breaks (added/beast/Hunt): docs/beasts/ANTARCHY.md, "The Hunt for the small ten"
   private final com.groid.cinematics.added.beast.BeastParts groidParts = com.groid.cinematics.added.beast.BeastParts.of(this);

   public com.groid.cinematics.added.beast.BeastParts groid$parts() {
      return this.groidParts;
   }

   @Override
   public boolean isMultipartEntity() {
      return this.groidParts != null;
   }

   @Override
   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      return this.groidParts == null ? null : this.groidParts.parts();
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      if (this.groidParts != null) this.groidParts.setIds(id);
   }

   @Override
   public boolean isPickable() {
      return this.groidParts == null && super.isPickable();   // the zones take the hits
   }
}
