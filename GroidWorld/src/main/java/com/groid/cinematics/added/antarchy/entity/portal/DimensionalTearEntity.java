package com.groid.cinematics.added.antarchy.entity.portal;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.entity.ManticoreEntity;
import com.groid.cinematics.added.antarchy.entity.royal.QueenEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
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

public class DimensionalTearEntity extends Entity implements GeoEntity, GlimmerEcho {
   private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(DimensionalTearEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(DimensionalTearEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation ACTIVE_IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation CALM_IDLE_ANIM = RawAnimation.begin().thenLoop("idle2");
   private static final RawAnimation OPENING_ANIM = RawAnimation.begin().thenPlay("opening").thenLoop("idle2");
   private static final RawAnimation CLOSING_ANIM = RawAnimation.begin().thenPlayAndHold("closing");
   private static final int DEFAULT_LIFETIME_TICKS = 24000;
   private static final int OPENING_ANIMATION_TICKS = 20;
   private static final int MANTICORE_EMERGENCE_TICKS = 40;
   private static final int CLOSING_ANIMATION_TICKS = 10;
   private static final int EVENT_WARNING_TICKS = 80;
   private static final int TELEPORT_COOLDOWN_TICKS = 60;
   private static final double PORTAL_RADIUS = 1.35D;
   private static final double EXIT_OFFSET = 2.4D;
   private static final Map<UUID, Long> TELEPORT_COOLDOWNS = new HashMap();
   private static long lastTeleportCooldownCleanupTick = Long.MIN_VALUE;
   private static final Map<UUID, Set<UUID>> QUEEN_TEAR_IDS = new HashMap();
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private UUID linkedTearId;
   private @Nullable DimensionalTearEntity linkedTear;
   private Vec3 linkedFallbackPos = Vec3.ZERO;
   private int ageTicks;
   private int lifetimeTicks = 24000;
   private int eventTicks;
   private int nextEventTicks;
   private DimensionalTearEntity.TearState pendingEvent = DimensionalTearEntity.TearState.NORMAL;
   private @Nullable UUID queenOwnerId;
   private int queenManticoreCount;
   private boolean queenManticoreSpawned;
   private @Nullable UUID staffOwnerId;
   private int staffManticoreCount;
   private boolean staffManticoreSpawned;
   private boolean gauntletVisualOnly;

   public DimensionalTearEntity(EntityType<? extends DimensionalTearEntity> entityType, Level level) {
      super(entityType, level);
      this.setInvulnerable(true);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public static DimensionalTearEntity create(ServerLevel level, Vec3 pos, float yaw, int lifetimeTicks) {
      DimensionalTearEntity tear = new DimensionalTearEntity((EntityType)AntarchyObjects.DIMENSIONAL_TEAR.get(), level);
      tear.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
      tear.lifetimeTicks = lifetimeTicks;
      tear.nextEventTicks = tear.randomEventDelay();
      return tear;
   }

   public static DimensionalTearEntity createGauntletVisual(ServerLevel level, Vec3 pos, float yaw, int lifetimeTicks) {
      DimensionalTearEntity tear = create(level, pos, yaw, lifetimeTicks);
      tear.gauntletVisualOnly = true;
      return tear;
   }

   public static DimensionalTearEntity createQueenManticoreTear(ServerLevel level, Vec3 pos, float yaw, int lifetimeTicks, UUID queenId, int count) {
      DimensionalTearEntity tear = create(level, pos, yaw, lifetimeTicks);
      tear.queenOwnerId = queenId;
      tear.queenManticoreCount = Math.max(0, count);
      ((Set)QUEEN_TEAR_IDS.computeIfAbsent(queenId, (ignored) -> new HashSet())).add(tear.getUUID());
      return tear;
   }

   public static DimensionalTearEntity createStaffSummonTear(ServerLevel level, Vec3 pos, float yaw, int lifetimeTicks, UUID playerId, int count) {
      DimensionalTearEntity tear = create(level, pos, yaw, lifetimeTicks);
      tear.staffOwnerId = playerId;
      tear.staffManticoreCount = Math.max(1, count);
      return tear;
   }

   public void linkTo(DimensionalTearEntity other) {
      this.linkedTearId = other.getUUID();
      this.linkedFallbackPos = other.position();
      this.linkedTear = other;
   }

   protected void defineSynchedData() {
      this.entityData.define(STATE, DimensionalTearEntity.TearState.NORMAL.ordinal());
      this.entityData.define(GLIMMER_ECHO, false);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.tickClientParticles();
      } else {
         ++this.ageTicks;
         cleanupTeleportCooldowns(this.level().getGameTime());
         if (this.ageTicks == 1) {
            this.level().playSound((Player)null, this.blockPosition(), (SoundEvent)AntarchySoundEvents.DIMENSIONAL_TEAR_OPEN.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
         }

         if (this.ageTicks < 20) {
            this.setTearState(DimensionalTearEntity.TearState.OPENING);
         } else if (this.ageTicks >= this.lifetimeTicks - 10) {
            if (this.ageTicks == this.lifetimeTicks - 10) {
               this.level().playSound((Player)null, this.blockPosition(), (SoundEvent)AntarchySoundEvents.DIMENSIONAL_TEAR_CLOSE.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
            }

            this.setTearState(DimensionalTearEntity.TearState.COLLAPSING);
         } else if (this.getTearState() == DimensionalTearEntity.TearState.OPENING || this.getTearState() == DimensionalTearEntity.TearState.COLLAPSING) {
            this.setTearState(DimensionalTearEntity.TearState.NORMAL);
         }

         if (this.ageTicks >= this.lifetimeTicks) {
            if (this.gauntletVisualOnly) {
               this.discard();
            } else {
               this.removeLinkedPair();
            }

         } else if (!this.gauntletVisualOnly) {
            if (this.queenOwnerId != null && this.ageTicks == 40) {
               this.spawnQueenManticores((ServerLevel)this.level());
            }

            if (this.staffOwnerId != null && this.ageTicks == 40) {
               this.spawnStaffManticores((ServerLevel)this.level());
            }

            DimensionalTearEntity linked = this.findLinkedTear();
            if (linked != null && linked.isAlive()) {
               if (this.staffOwnerId == null && this.ageTicks >= 20) {
                  this.tickMobEvent((ServerLevel)this.level());
                  this.tickTeleport(linked);
               }

            } else {
               this.discard();
            }
         }
      }
   }

   private void tickMobEvent(ServerLevel level) {
      DimensionalTearEntity.TearState state = this.getTearState();
      if (state != DimensionalTearEntity.TearState.OPENING && state != DimensionalTearEntity.TearState.COLLAPSING && level.getDifficulty() != Difficulty.PEACEFUL) {
         if (this.eventTicks > 0) {
            --this.eventTicks;
            if (this.eventTicks == 1) {
               this.spawnEmergence(level, this.pendingEvent);
               this.pendingEvent = DimensionalTearEntity.TearState.NORMAL;
               this.setTearState(DimensionalTearEntity.TearState.NORMAL);
               this.nextEventTicks = this.randomEventDelay();
            }

         } else if (this.nextEventTicks > 0) {
            --this.nextEventTicks;
         } else {
            this.pendingEvent = this.random.nextFloat() < AntarchySettings.dimensionalTearLucidEventChance() ? DimensionalTearEntity.TearState.LUCID : DimensionalTearEntity.TearState.UNSTABLE;
            this.eventTicks = 80;
            this.setTearState(this.pendingEvent);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.85F, this.pendingEvent == DimensionalTearEntity.TearState.LUCID ? 1.35F : 0.65F);
         }
      }
   }

   private void spawnEmergence(ServerLevel level, DimensionalTearEntity.TearState eventState) {
      Vec3 exitPos = this.exitPosition();
      TagKey<EntityType<?>> spawnTag = eventState == DimensionalTearEntity.TearState.LUCID ? AntarchyTags.Entities.DIMENSIONAL_TEAR_COMMON_SPAWNS : AntarchyTags.Entities.DIMENSIONAL_TEAR_RARE_SPAWNS;
      Mob mob = this.createTaggedMob(level, spawnTag);
      if (mob != null && level.noCollision(mob, mob.getType().getDimensions().makeBoundingBox(exitPos))) {
         mob.moveTo(exitPos.x, exitPos.y, exitPos.z, this.getYRot(), 0.0F);
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(exitPos)), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
         mob.setDeltaMovement(this.getViewVector(1.0F).scale(0.35D).add(0.0D, 0.08D, 0.0D));
         mob.setNoGravity(true);
         level.addFreshEntity(mob);
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)AntarchySoundEvents.DIMENSIONAL_TEAR_CREATURE_LEAVES.get(), SoundSource.HOSTILE, 0.75F, eventState == DimensionalTearEntity.TearState.LUCID ? 1.15F : 0.9F);
      }
   }

   private void spawnQueenManticores(ServerLevel level) {
      if (!this.queenManticoreSpawned) {
         this.queenManticoreSpawned = true;
         Entity owner = level.getEntity(this.queenOwnerId);
         if (owner instanceof QueenEntity) {
            QueenEntity queen = (QueenEntity)owner;
            if (queen.isAlive()) {
               LivingEntity target = queen.getTarget();

               for(int i = 0; i < this.queenManticoreCount && ManticoreEntity.countSummonedBy(level, queen.getUUID()) < queen.manticoreCap(); ++i) {
                  ManticoreEntity manticore = (ManticoreEntity)((EntityType)AntarchyObjects.MANTICORE.get()).create(level);
                  if (manticore == null) {
                     break;
                  }

                  Vec3 exit = this.exitPosition().add(0.0D, 0.8D + (double)i * 0.35D, 0.0D);
                  manticore.moveTo(exit.x, exit.y, exit.z, this.getYRot(), 0.0F);
                  if (!level.noCollision(manticore)) {
                     manticore.discard();
                  } else {
                     manticore.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(exit)), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
                     manticore.markQueenSummoned(queen.getUUID());
                     GlimmerEchoes.markSummon(queen, manticore);
                     if (target != null && target.isAlive()) {
                        manticore.setTarget(target);
                     }

                     manticore.setDeltaMovement(this.getViewVector(1.0F).scale(0.7D).add(0.0D, 0.18D, 0.0D));
                     manticore.setNoGravity(false);
                     level.addFreshEntity(manticore);
                  }
               }

               return;
            }
         }

      }
   }

   private void spawnStaffManticores(ServerLevel level) {
      if (!this.staffManticoreSpawned) {
         this.staffManticoreSpawned = true;
         Entity owner = level.getEntity(this.staffOwnerId);
         if (owner instanceof Player) {
            Player player = (Player)owner;
            if (player.isAlive()) {
               for(int i = 0; i < this.staffManticoreCount; ++i) {
                  ManticoreEntity manticore = (ManticoreEntity)((EntityType)AntarchyObjects.MANTICORE.get()).create(level);
                  if (manticore != null) {
                     Vec3 exit = this.exitPosition().add(0.0D, 0.8D + (double)i * 0.35D, 0.0D);
                     manticore.moveTo(exit.x, exit.y, exit.z, this.getYRot(), 0.0F);
                     if (!level.noCollision(manticore)) {
                        manticore.discard();
                     } else {
                        manticore.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(exit)), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
                        manticore.markPlayerSummoned(player.getUUID());
                        if (player.getLastHurtMob() != null && player.getLastHurtMob().isAlive()) {
                           manticore.setTarget(player.getLastHurtMob());
                        }

                        manticore.setDeltaMovement(this.getViewVector(1.0F).scale(0.7D).add(0.0D, 0.18D, 0.0D));
                        manticore.setNoGravity(false);
                        level.addFreshEntity(manticore);
                     }
                  }
               }

               return;
            }
         }

      }
   }

   public static void discardQueenOwnedTears(ServerLevel level, UUID queenId) {
      Set<UUID> tearIds = (Set)QUEEN_TEAR_IDS.remove(queenId);
      if (tearIds != null) {
         for(UUID tearId : tearIds) {
            Entity entity = level.getEntity(tearId);
            if (entity instanceof DimensionalTearEntity) {
               DimensionalTearEntity tear = (DimensionalTearEntity)entity;
               tear.discard();
            }
         }

      }
   }

   private @Nullable Mob createTaggedMob(ServerLevel level, TagKey<EntityType<?>> tag) {
      return (Mob)BuiltInRegistries.ENTITY_TYPE.getTag(tag).flatMap((entityTypes) -> entityTypes.getRandomElement(this.random)).map(Holder::value).map((entityType) -> entityType.create(level)).filter((entity) -> entity instanceof Mob).map((entity) -> (Mob)entity).orElse((Object)null);
   }

   private void tickTeleport(DimensionalTearEntity linked) {
      AABB area = this.getBoundingBox().inflate(1.35D);

      for(Entity entity : this.level().getEntities(this, area, this::canTeleportEntity)) {
         this.teleportEntity(entity, linked);
      }

   }

   private boolean canTeleportEntity(Entity entity) {
      if (entity.isAlive() && !(entity instanceof DimensionalTearEntity) && !entity.isPassenger() && !entity.isVehicle()) {
         UUID uuid = entity.getUUID();
         long gameTime = this.level().getGameTime();
         long cooldownUntil = TELEPORT_COOLDOWNS.getOrDefault(uuid, 0L);
         if (cooldownUntil <= gameTime) {
            TELEPORT_COOLDOWNS.remove(uuid);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void teleportEntity(Entity entity, DimensionalTearEntity destination) {
      Vec3 motion;
      label16: {
         motion = entity.getDeltaMovement();
         Vec3 exitPos = destination.exitPosition();
         TELEPORT_COOLDOWNS.put(entity.getUUID(), this.level().getGameTime() + 60L);
         if (entity instanceof ServerPlayer player) {
            Level var7 = destination.level();
            if (var7 instanceof ServerLevel serverLevel) {
               player.teleportTo(serverLevel, exitPos.x, exitPos.y, exitPos.z, player.getYRot(), player.getXRot());
               break label16;
            }
         }

         entity.teleportTo(exitPos.x, exitPos.y, exitPos.z);
      }

      entity.setDeltaMovement(motion);
      entity.hasImpulse = true;
      if (entity instanceof LivingEntity living) {
         int invertedDuration = AntarchySettings.dimensionalTearInvertedDurationTicks();
         living.addEffect(new MobEffectInstance((MobEffect)AntarchyObjects.INVERTED_EFFECT.get(), invertedDuration, 0));
      }

      this.level().playSound((Player)null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.7F, 0.65F + this.random.nextFloat() * 0.2F);
   }

   private static void cleanupTeleportCooldowns(long gameTime) {
      if (gameTime > lastTeleportCooldownCleanupTick && gameTime - lastTeleportCooldownCleanupTick >= 240L) {
         lastTeleportCooldownCleanupTick = gameTime;
         TELEPORT_COOLDOWNS.entrySet().removeIf((entry) -> entry.getValue() <= gameTime);
      }
   }

   private Vec3 exitPosition() {
      Vec3 facing = this.getViewVector(1.0F);
      if (facing.lengthSqr() < 1.0E-4D) {
         facing = new Vec3(0.0D, 0.0D, 1.0D);
      }

      return this.position().add(facing.normalize().scale(2.4D));
   }

   private @Nullable DimensionalTearEntity findLinkedTear() {
      if (this.linkedTear != null && this.linkedTear.isAlive()) {
         return this.linkedTear;
      } else {
         Level entity = this.level();
         if (entity instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)entity;
            if (this.linkedTearId != null) {
               Entity entity = serverLevel.getEntity(this.linkedTearId);
               DimensionalTearEntity var10001;
               if (entity instanceof DimensionalTearEntity) {
                  DimensionalTearEntity tear = (DimensionalTearEntity)entity;
                  var10001 = tear;
               } else {
                  var10001 = null;
               }

               this.linkedTear = var10001;
               return this.linkedTear;
            }
         }

         return null;
      }
   }

   private void removeLinkedPair() {
      DimensionalTearEntity linked = this.findLinkedTear();
      if (linked != null && linked.isAlive()) {
         linked.discard();
      }

      this.discard();
   }

   public void remove(Entity.RemovalReason reason) {
      if (this.queenOwnerId != null) {
         Set<UUID> tearIds = (Set)QUEEN_TEAR_IDS.get(this.queenOwnerId);
         if (tearIds != null) {
            tearIds.remove(this.getUUID());
            if (tearIds.isEmpty()) {
               QUEEN_TEAR_IDS.remove(this.queenOwnerId);
            }
         }
      }

      super.remove(reason);
   }

   private int randomEventDelay() {
      int min = Math.max(20, AntarchySettings.dimensionalTearEmergenceMinIntervalTicks());
      int max = Math.max(min, AntarchySettings.dimensionalTearEmergenceMaxIntervalTicks());
      return min + this.random.nextInt(max - min + 1);
   }

   public DimensionalTearEntity.TearState getTearState() {
      int ordinal = this.entityData.get(STATE);
      DimensionalTearEntity.TearState[] values = DimensionalTearEntity.TearState.values();
      return ordinal >= 0 && ordinal < values.length ? values[ordinal] : DimensionalTearEntity.TearState.NORMAL;
   }

   private void setTearState(DimensionalTearEntity.TearState state) {
      this.entityData.set(STATE, state.ordinal());
   }

   public boolean shouldPlayIdleSound() {
      return this.getTearState() != DimensionalTearEntity.TearState.OPENING;
   }

   private void tickClientParticles() {
      DimensionalTearEntity.TearState state = this.getTearState();
      if (this.random.nextInt(state == DimensionalTearEntity.TearState.NORMAL ? 5 : 2) == 0) {
         double spread = state == DimensionalTearEntity.TearState.NORMAL ? 0.65D : 1.15D;
         this.level().addParticle(GlimmerEchoes.particle(this, state == DimensionalTearEntity.TearState.LUCID ? ParticleTypes.END_ROD : ParticleTypes.PORTAL), this.getX() + (this.random.nextDouble() - 0.5D) * spread, this.getY() + 1.3D + (this.random.nextDouble() - 0.5D) * spread, this.getZ() + (this.random.nextDouble() - 0.5D) * spread, (this.random.nextDouble() - 0.5D) * 0.05D, (this.random.nextDouble() - 0.5D) * 0.05D, (this.random.nextDouble() - 0.5D) * 0.05D);
      }
   }

   public boolean isInvulnerableTo(DamageSource damageSource) {
      return true;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.queenOwnerId != null && source.getDirectEntity() instanceof Projectile && !this.level().isClientSide) {
         this.removeLinkedPair();
         return true;
      } else {
         return false;
      }
   }

   public boolean fireImmune() {
      return true;
   }

   public void lavaHurt() {
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("AgeTicks", this.ageTicks);
      tag.putInt("LifetimeTicks", this.lifetimeTicks);
      tag.putInt("EventTicks", this.eventTicks);
      tag.putInt("NextEventTicks", this.nextEventTicks);
      tag.putInt("PendingEvent", this.pendingEvent.ordinal());
      tag.putBoolean("GauntletVisualOnly", this.gauntletVisualOnly);
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      if (this.linkedTearId != null) {
         tag.putUUID("LinkedTearId", this.linkedTearId);
      }

      tag.putDouble("LinkedX", this.linkedFallbackPos.x);
      tag.putDouble("LinkedY", this.linkedFallbackPos.y);
      tag.putDouble("LinkedZ", this.linkedFallbackPos.z);
      if (this.queenOwnerId != null) {
         tag.putUUID("QueenOwner", this.queenOwnerId);
         tag.putInt("QueenManticoreCount", this.queenManticoreCount);
         tag.putBoolean("QueenManticoreSpawned", this.queenManticoreSpawned);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      this.ageTicks = tag.getInt("AgeTicks");
      this.lifetimeTicks = tag.getInt("LifetimeTicks");
      this.eventTicks = tag.getInt("EventTicks");
      this.nextEventTicks = tag.getInt("NextEventTicks");
      int event = tag.getInt("PendingEvent");
      DimensionalTearEntity.TearState[] states = DimensionalTearEntity.TearState.values();
      this.pendingEvent = event >= 0 && event < states.length ? states[event] : DimensionalTearEntity.TearState.NORMAL;
      this.gauntletVisualOnly = tag.getBoolean("GauntletVisualOnly");
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      if (tag.hasUUID("LinkedTearId")) {
         this.linkedTearId = tag.getUUID("LinkedTearId");
      }

      this.linkedFallbackPos = new Vec3(tag.getDouble("LinkedX"), tag.getDouble("LinkedY"), tag.getDouble("LinkedZ"));
      if (tag.hasUUID("QueenOwner")) {
         this.queenOwnerId = tag.getUUID("QueenOwner");
         this.queenManticoreCount = tag.getInt("QueenManticoreCount");
         this.queenManticoreSpawned = tag.getBoolean("QueenManticoreSpawned");
      }

   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "tear_controller", 0, this::tearController)});
   }

   private PlayState tearController(AnimationState<DimensionalTearEntity> state) {
      DimensionalTearEntity.TearState tearState = this.getTearState();
      double var10000;
      switch (tearState) {
         case UNSTABLE:
            var10000 = 1.8D;
            break;
         case LUCID:
            var10000 = 0.65D;
            break;
         default:
            var10000 = 1.0D;
      }

      double speed = var10000;
      state.getController().setAnimationSpeed(speed);
      PlayState var5;
      switch (tearState) {
         case UNSTABLE:
         case LUCID:
            var5 = state.setAndContinue(ACTIVE_IDLE_ANIM);
            break;
         case OPENING:
            var5 = state.setAndContinue(OPENING_ANIM);
            break;
         case COLLAPSING:
            var5 = state.setAndContinue(CLOSING_ANIM);
            break;
         default:
            var5 = state.setAndContinue(CALM_IDLE_ANIM);
      }

      return var5;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public static enum TearState {
      NORMAL,
      UNSTABLE,
      LUCID,
      COLLAPSING,
      OPENING;
   }
}
