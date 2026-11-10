package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.entity.BlockSuction;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationAnchor;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationApi;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationEntityAccess;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationFieldEntity;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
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

public class RoyalBlackHoleEntity extends Entity implements GeoEntity, TimeDilationAnchor, GlimmerEcho {
   private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(RoyalBlackHoleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> COLLAPSING = SynchedEntityData.defineId(RoyalBlackHoleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> VISUAL_GROWTH = SynchedEntityData.defineId(RoyalBlackHoleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> EFFECT_RADIUS = SynchedEntityData.defineId(RoyalBlackHoleEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(RoyalBlackHoleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> INVERTED = SynchedEntityData.defineId(RoyalBlackHoleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final double GLIMMER_COLLAPSE_RADIUS_SCALE = 1.25D;
   private static final String INVERTED_KEY = "GravityInverted";
   public static final int PLAYER_PUSH_INTERVAL_TICKS = 3;
   private static final double PLAYER_PULL_SCALE = 0.95D;
   private static final double PLAYER_AIRBORNE_PULL_SCALE = 0.3D;
   private static final double PLAYER_GROUND_IMPULSE_CAP = 0.175D;
   private static final double PLAYER_AIR_IMPULSE_CAP = 0.042D;
   private static final double GROUND_FRICTION = 0.546D;
   private static final double AIR_FRICTION = 0.91D;
   private static final double VERTICAL_DRAG = 0.98D;
   private static final int ENTITY_IMPULSE_SYNC_INTERVAL_TICKS = 5;
   private static final String COLLAPSING_KEY = "Collapsing";
   private static final String EFFECT_RADIUS_KEY = "EffectRadius";
   private static final Map<ServerPlayer, RoyalBlackHoleEntity.PendingPush> PENDING_PUSHES = new WeakHashMap();
   private static final double PLAYER_MAX_PULL_SPEED = 1.4D;
   private static final double COLUMN_DANGER_RADIUS = 5.0D;
   private static final int COLUMN_DAMAGE_INTERVAL_TICKS = 10;
   private static final double COLUMN_DAMAGE = 16.0D;
   private static final double COLLAPSE_MAX_DAMAGE = 44.0D;
   private static final double COLLAPSE_MIN_FALLOFF = 0.35D;
   private static final double COLLAPSE_BELOW_ANCHOR = 8.0D;
   private static final int RING_INTERVAL_TICKS = 10;
   private static final int RING_SURFACE_SCAN_BLOCKS = 12;
   private static final String OWNER_KEY = "OwnerUuid";
   private static final String AGE_KEY = "Age";
   private static final String ACTIVE_KEY = "ActiveTicks";
   private static final String TRAVEL_TICKS_KEY = "TravelTicks";
   private static final String DESTINATION_X_KEY = "DestinationX";
   private static final String DESTINATION_Y_KEY = "DestinationY";
   private static final String DESTINATION_Z_KEY = "DestinationZ";
   private static final String ANIMATION_AGE_KEY = "AnimationAge";
   private static final String DILATION_FIELD_KEY = "DilationFieldUuid";
   private static final String SUCKED_BLOCKS_KEY = "SuckedBlocks";
   private static final double DEFAULT_RADIUS = 14.0D;
   private static final int QUEEN_ANIMATION_TICKS = 403;
   private static final int QUEEN_COLLAPSE_TICKS = 25;
   private static final int QUEEN_ACTIVE_TICKS = 378;
   private static final int QUEEN_PROJECTILE_TRAVEL_TICKS = 20;
   private static final int BLOCK_SUCTION_INTERVAL = 5;
   private static final int BLOCKS_PER_SUCTION = 3;
   private static final int BLOCK_SUCTION_ATTEMPTS = 36;
   private static final double MODEL_RENDER_SCALE = 1.5D;
   private static final double EFFECT_GROWTH_START = 0.45D;
   private static final double EFFECT_GROWTH_END = 1.6D;
   private static final double EFFECT_GROWTH_FRACTION = 0.6D;
   private static final double QUEEN_EFFECT_GROWTH_START = 0.675D;
   private static final double QUEEN_PULL_RADIUS_SCALE = 2.0D;
   private static final double MODEL_BASELINE_Y = 24.0D;
   private static final double CORE_CUBE_CENTER_Y = 146.0D;
   private static final double CORE_START_OFFSET_Y = -100.0D;
   private static final double CORE_END_OFFSET_Y = 505.0D;
   private static final double CORE_RISE_END_SECONDS = 19.125D;
   private @Nullable UUID ownerId;
   private int age;
   private int activeTicks = 378;
   private int animationAge;
   private int suckedBlocks;
   private int travelTicksRemaining;
   private @Nullable UUID dilationFieldId;
   private @Nullable Vec3 destination;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

   public RoyalBlackHoleEntity(EntityType<? extends RoyalBlackHoleEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public static RoyalBlackHoleEntity create(ServerLevel level, Vec3 center, double radius, int activeTicks, @Nullable UUID ownerId) {
      RoyalBlackHoleEntity hole = new RoyalBlackHoleEntity((EntityType)AntarchyObjects.ROYAL_BLACK_HOLE.get(), level);
      hole.configure(center, radius, activeTicks, ownerId);
      return hole;
   }

   public static RoyalBlackHoleEntity create(ServerLevel level, Vec3 center, @Nullable UUID ownerId) {
      return create(level, center, AntarchySettings.queenBlackHoleRadius(), 378, ownerId);
   }

   public static RoyalBlackHoleEntity createProjectile(ServerLevel level, Vec3 origin, Vec3 destination, @Nullable UUID ownerId) {
      RoyalBlackHoleEntity hole = create(level, origin, ownerId);
      hole.activeTicks = 358;
      hole.destination = destination;
      hole.travelTicksRemaining = 20;
      hole.entityData.set(VISUAL_GROWTH, 0.15F);
      return hole;
   }

   protected final void configure(Vec3 center, double radius, int activeTicks, @Nullable UUID ownerId) {
      this.setPos(center.x, center.y, center.z);
      this.setRadius(radius > 0.0D ? radius : AntarchySettings.queenBlackHoleRadius());
      this.activeTicks = activeTicks > 0 ? Math.max(20, activeTicks) : AntarchySettings.queenBlackHoleActiveTicks();
      this.ownerId = ownerId;
   }

   protected void defineSynchedData() {
      this.entityData.define(RADIUS, 14.0F);
      this.entityData.define(COLLAPSING, false);
      this.entityData.define(VISUAL_GROWTH, 1.0F);
      this.entityData.define(EFFECT_RADIUS, 6.3F);
      this.entityData.define(GLIMMER_ECHO, false);
      this.entityData.define(INVERTED, false);
   }

   public boolean isGravityInverted() {
      return this.entityData.get(INVERTED);
   }

   public void setGravityInverted(boolean inverted) {
      this.entityData.set(INVERTED, inverted);
   }

   private double riseSign() {
      return this.isGravityInverted() ? -1.0D : 1.0D;
   }

   public void dismiss() {
      Level center = this.level();
      if (center instanceof ServerLevel level) {
         Vec3 center = this.effectCenter();
         level.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.REVERSE_PORTAL), center.x, center.y, center.z, 60, 3.0D, 3.0D, 3.0D, 0.3D);
      }

      this.discardAttachedDilationField();
      this.discard();
   }

   public static void discardOwnedBy(ServerLevel level, UUID ownerId, AABB bounds) {
      for(RoyalBlackHoleEntity hole : level.getEntitiesOfClass(RoyalBlackHoleEntity.class, bounds, (holex) -> ownerId.equals(holex.ownerId))) {
         hole.dismiss();
      }

   }

   public static void pushPlayer(ServerPlayer player, Vec3 worldImpulse, double maxSpeed) {
      long gameTime = player.level().getGameTime();
      RoyalBlackHoleEntity.PendingPush pending = (RoyalBlackHoleEntity.PendingPush)PENDING_PUSHES.get(player);
      Vec3 total = pending != null && pending.gameTime() == gameTime ? pending.impulse().add(worldImpulse) : worldImpulse;
      PENDING_PUSHES.put(player, new RoyalBlackHoleEntity.PendingPush(gameTime, total));
      boolean grounded = player.onGround();
      double cap = grounded ? 0.175D : 0.042D;
      double horizontal = Math.sqrt(total.x * total.x + total.z * total.z);
      Vec3 capped = horizontal > cap ? new Vec3(total.x * cap / horizontal, total.y, total.z * cap / horizontal) : total;
      double var10000;
      if (player instanceof TimeDilationEntityAccess access) {
         var10000 = Mth.clamp(access.anthology$getTimeDilationRate(), 0.1D, 1.0D);
      } else {
         var10000 = 1.0D;
      }

      double rate = var10000;
      double friction = grounded ? 0.546D : 0.91D;
      Vec3 observed = (new Vec3(player.getX() - player.xo, player.getY() - player.yo, player.getZ() - player.zo)).scale(1.0D / rate);
      Vec3 velocity = (new Vec3(observed.x * friction, observed.y * 0.98D, observed.z * friction)).add(capped);
      if (velocity.lengthSqr() > maxSpeed * maxSpeed) {
         velocity = velocity.normalize().scale(maxSpeed);
      }

      GravityApi.setWorldVelocity(player, velocity);
      player.hurtMarked = true;
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
   }

   public void setRadius(double radius) {
      this.entityData.set(RADIUS, (float)Math.max(1.0D, radius));
   }

   public double radius() {
      return (double)((Float)this.entityData.get(RADIUS)).floatValue();
   }

   public double effectRadius() {
      return Math.max(1.0D, (double)((Float)this.entityData.get(EFFECT_RADIUS)).floatValue());
   }

   private double computeEffectRadius() {
      double progress = this.activeTicks <= 0 ? 1.0D : Mth.clamp((double)this.age / ((double)this.activeTicks * 0.6D), 0.0D, 1.0D);
      return this.radius() * Mth.lerp(progress, this.effectGrowthStart(), 1.6D);
   }

   protected double effectGrowthStart() {
      return 0.675D;
   }

   public boolean isCollapsing() {
      return this.entityData.get(COLLAPSING);
   }

   public float visualGrowth() {
      return this.entityData.get(VISUAL_GROWTH);
   }

   public void tick() {
      super.tick();
      ++this.animationAge;
      if (this.level().isClientSide) {
         this.spawnClientParticles();
      } else if (this.travelTicksRemaining > 0 && this.destination != null) {
         this.tickProjectileTravel();
      } else {
         ++this.age;
         if (!this.isCollapsing()) {
            if (this.risesWhileActive()) {
               this.setPos(this.getX(), this.getY() + 0.035D, this.getZ());
            }

            this.entityData.set(EFFECT_RADIUS, (float)this.computeEffectRadius());
            this.ensureAttachedDilationField();
            this.applyPull();
            if (this.usesColumnEffects()) {
               Level var5 = this.level();
               if (var5 instanceof ServerLevel) {
                  ServerLevel level = (ServerLevel)var5;
                  this.tickColumnDanger(level);
                  if (this.age % 10 == 0) {
                     this.spawnDangerRings(level);
                  }
               }
            }

            if (this.pullsTerrainBlocks() && !this.isGlimmerEcho() && this.age % 5 == 0) {
               Level var6 = this.level();
               if (var6 instanceof ServerLevel) {
                  ServerLevel level = (ServerLevel)var6;
                  this.pullTerrainBlocks(level);
               }
            }

            if (this.age >= this.activeTicks) {
               this.entityData.set(COLLAPSING, true);
               this.age = 0;
               if (this.usesColumnEffects()) {
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 4.0F, 0.5F);
               }
            }

         } else {
            if (this.usesColumnEffects() && this.age % 3 == 0) {
               Level var2 = this.level();
               if (var2 instanceof ServerLevel) {
                  ServerLevel level = (ServerLevel)var2;
                  this.spawnDangerRings(level);
               }
            }

            if (this.age >= this.collapseDurationTicks()) {
               this.collapse();
               this.discardAttachedDilationField();
               this.discard();
            }

         }
      }
   }

   private void tickProjectileTravel() {
      Vec3 remaining = this.destination.subtract(this.position());
      double distance = remaining.length();
      if (!(distance <= 0.5D) && this.travelTicksRemaining > 1) {
         this.setPos(this.position().add(remaining.scale(1.0D / (double)this.travelTicksRemaining)));
         --this.travelTicksRemaining;
         float progress = 1.0F - (float)this.travelTicksRemaining / 20.0F;
         this.entityData.set(VISUAL_GROWTH, Mth.lerp(progress, 0.15F, 1.0F));
      } else {
         this.setPos(this.destination.x, this.destination.y, this.destination.z);
         this.travelTicksRemaining = 0;
         this.destination = null;
         this.entityData.set(VISUAL_GROWTH, 1.0F);
      }
   }

   protected boolean risesWhileActive() {
      return false;
   }

   protected boolean usesColumnEffects() {
      return true;
   }

   protected double timeDilationRadius() {
      return Math.max(2.0D, this.effectRadius() * 0.55D) * 3.0D;
   }

   protected boolean hasVisibleTimeDilationField() {
      return true;
   }

   protected int collapseDurationTicks() {
      return 25;
   }

   protected boolean pullsTerrainBlocks() {
      return true;
   }

   protected double pullRadius() {
      return this.effectRadius() * 2.0D;
   }

   protected double pullStrength() {
      return AntarchySettings.queenBlackHolePullStrength();
   }

   protected int blockSuctionCap() {
      return AntarchySettings.queenBlackHoleBlockSuctionCap();
   }

   public Vec3 timeDilationCenter() {
      return this.effectCenter();
   }

   public Vec3 effectCenter() {
      double animationSeconds = Math.min(19.125D, (double)this.animationAge / 20.0D);
      double riseProgress = animationSeconds / 19.125D;
      double animatedOffset = Mth.lerp(riseProgress, -100.0D, 505.0D);
      double modelY = 146.0D + animatedOffset;
      double worldOffsetY = (modelY - 24.0D) / 16.0D * 1.5D;
      return this.position().add(0.0D, worldOffsetY * this.riseSign(), 0.0D);
   }

   private Vec3 nearestColumnPoint(Vec3 point) {
      Vec3 anchor = this.position();
      Vec3 core = this.effectCenter();
      double low = Math.min(anchor.y, core.y);
      double high = Math.max(anchor.y, core.y);
      return new Vec3(anchor.x, Mth.clamp(point.y, low, high), anchor.z);
   }

   private double collapseRadius() {
      return this.effectRadius() * (this.isGlimmerEcho() ? 1.25D : 1.0D);
   }

   private boolean withinColumnSpan(LivingEntity living, double margin) {
      double along = (living.getY() + (double)living.getBbHeight() * 0.5D - this.getY()) * this.riseSign();
      double top = (this.effectCenter().y - this.getY()) * this.riseSign();
      return along >= -margin && along <= top + margin;
   }

   private double horizontalDistanceToAnchor(Entity entity) {
      double dx = entity.getX() - this.getX();
      double dz = entity.getZ() - this.getZ();
      return Math.sqrt(dx * dx + dz * dz);
   }

   private DamageSource holeDamageSource() {
      LivingEntity owner = this.ownerEntity();
      if (owner instanceof RoyalBossEntity) {
         return this.damageSources().indirectMagic(this, owner);
      } else {
         return owner != null ? this.damageSources().mobAttack(owner) : this.damageSources().magic();
      }
   }

   private float scaledHoleDamage(double damage) {
      LivingEntity var4 = this.ownerEntity();
      float var10000;
      if (var4 instanceof RoyalBossEntity royalBoss) {
         var10000 = royalBoss.scaleRoyalDamage(damage);
      } else {
         var10000 = (float)damage;
      }

      return var10000;
   }

   private void tickColumnDanger(ServerLevel level) {
      if (this.age % 10 == 0) {
         AABB bounds = (new AABB(this.position(), this.effectCenter())).inflate(5.0D);
         DamageSource source = this.holeDamageSource();

         for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, bounds, LivingEntity::isAlive)) {
            if (!this.isImmune(living) && this.horizontalDistanceToAnchor(living) <= 5.0D && this.withinColumnSpan(living, 5.0D)) {
               living.hurt(source, this.scaledHoleDamage(16.0D));
            }
         }

      }
   }

   private double ringSurfaceY(ServerLevel level) {
      BlockPos.MutableBlockPos pos = this.blockPosition().mutable();
      if (!level.hasChunkAt(pos)) {
         return this.getY();
      } else {
         int step = this.isGravityInverted() ? 1 : -1;

         for(int offset = 0; offset < 12; ++offset) {
            if (!level.getBlockState(pos).isAir()) {
               return (double)pos.getY() + (this.isGravityInverted() ? -0.1D : 1.1D);
            }

            pos.move(0, step, 0);
         }

         return this.getY();
      }
   }

   private void spawnDangerRings(ServerLevel level) {
      double y = this.ringSurfaceY(level);
      this.spawnRing(level, y, this.collapseRadius(), 56, ParticleTypes.REVERSE_PORTAL);
      this.spawnRing(level, y, 5.0D, 20, ParticleTypes.WITCH);
   }

   private void spawnRing(ServerLevel level, double y, double radius, int count, ParticleOptions particle) {
      for(int index = 0; index < count; ++index) {
         double angle = (double)(((float)Math.PI * 2F) * (float)index / (float)count);
         level.sendParticles(GlimmerEchoes.particle(this, particle), this.getX() + Math.cos(angle) * radius, y, this.getZ() + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

   }

   private void ensureAttachedDilationField() {
      Level field = this.level();
      if (field instanceof ServerLevel level) {
         ServerLevel level;
         TimeDilationFieldEntity var10000;
         label25: {
            if (this.dilationFieldId != null) {
               Entity var4 = level.getEntity(this.dilationFieldId);
               if (var4 instanceof TimeDilationFieldEntity) {
                  TimeDilationFieldEntity existing = (TimeDilationFieldEntity)var4;
                  var10000 = existing;
                  break label25;
               }
            }

            var10000 = null;
         }

         TimeDilationFieldEntity field = var10000;
         if (field != null && field.isAlive()) {
            Vec3 center = this.effectCenter();
            field.setPos(center.x, center.y, center.z);
            field.setFieldRadius(this.timeDilationRadius());
         } else {
            int remainingTicks = Math.max(1, this.activeTicks - this.age + this.collapseDurationTicks());
            field = TimeDilationApi.createField(level, this.effectCenter(), this.timeDilationRadius(), 0.18D, remainingTicks, this.ownerId, this.hasVisibleTimeDilationField());
            field.attachTo(this);
            this.dilationFieldId = field.getUUID();
         }

      }
   }

   private void discardAttachedDilationField() {
      if (this.dilationFieldId != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            Entity var4 = level.getEntity(this.dilationFieldId);
            if (var4 instanceof TimeDilationFieldEntity) {
               TimeDilationFieldEntity field = (TimeDilationFieldEntity)var4;
               field.discard();
            }
         }
      }

      this.dilationFieldId = null;
   }

   private void applyPull() {
      Vec3 center = this.effectCenter();
      boolean column = this.usesColumnEffects();
      boolean terrainAllowed = !this.isGlimmerEcho() && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
      boolean pulseTick = this.level().getGameTime() % 3L == 0L;
      boolean syncTick = this.age % 5 == 0;
      double radius = this.pullRadius();
      AABB bounds = column ? (new AABB(this.position(), center)).inflate(radius) : (new AABB(center, center)).inflate(radius);

      for(Entity entity : this.level().getEntitiesOfClass(Entity.class, bounds)) {
         if (entity != this && !(entity instanceof TimeDilationFieldEntity) && !this.isImmune(entity)) {
            boolean falling = entity instanceof FallingBlockEntity;
            if (!falling || terrainAllowed) {
               Vec3 pullPoint = column && !falling ? this.nearestColumnPoint(entity.position()) : center;
               Vec3 toCenter = pullPoint.subtract(entity.position());
               double distance = toCenter.length();
               if (distance < 0.75D) {
                  if (falling) {
                     entity.discard();
                  }
               } else if (!(distance > radius)) {
                  double strength = this.pullStrength() * (1.0D - distance / radius);
                  if (entity instanceof ServerPlayer) {
                     ServerPlayer player = (ServerPlayer)entity;
                     if (pulseTick && !player.isPassenger()) {
                        double scale = 0.95D * (player.onGround() ? 1.0D : 0.3D);
                        pushPlayer(player, toCenter.scale(strength * scale / distance), 1.4D);
                     }
                  } else {
                     Vec3 pull = toCenter.scale(strength / distance);
                     entity.setDeltaMovement(entity.getDeltaMovement().scale(0.86D).add(pull));
                     if (syncTick) {
                        entity.hasImpulse = true;
                     }

                     entity.fallDistance = 0.0F;
                  }
               }
            }
         }
      }

   }

   private void pullTerrainBlocks(ServerLevel level) {
      int cap = this.blockSuctionCap();
      if (cap > 0 && this.suckedBlocks < cap && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         Vec3 center = this.effectCenter();
         Vec3 terrainOrigin = center;
         double radius = this.pullRadius();
         int pulledThisTick = 0;
         int suctionAttempts = 144;

         for(int attempt = 0; attempt < suctionAttempts && pulledThisTick < 3 && this.suckedBlocks < cap; ++attempt) {
            BlockPos pos = BlockPos.containing(terrainOrigin.x + (this.random.nextDouble() * 2.0D - 1.0D) * radius, terrainOrigin.y + (this.random.nextDouble() * 2.0D - 1.0D) * radius, terrainOrigin.z + (this.random.nextDouble() * 2.0D - 1.0D) * radius);
            if (!(pos.distToCenterSqr(terrainOrigin.x, terrainOrigin.y, terrainOrigin.z) > radius * radius) && pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight() && level.getWorldBorder().isWithinBounds(pos) && level.hasChunkAt(pos)) {
               BlockState state = level.getBlockState(pos);
               if (BlockSuction.canLift(level, pos, state) && BlockSuction.lift(level, pos, state, center, 0.28D) != null) {
                  ++pulledThisTick;
                  ++this.suckedBlocks;
               }
            }
         }

      }
   }

   private void collapse() {
      Level center = this.level();
      if (center instanceof ServerLevel level) {
         Vec3 var5 = this.effectCenter();
         double radius = this.collapseRadius();
         if (this.usesColumnEffects()) {
            this.collapseColumn(level, radius);
         } else {
            this.collapseSphere(level, var5, radius);
         }

         if (!this.isGlimmerEcho() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            RoyalBlockDestruction.destroySphere(level, this, var5, radius * 0.4D, 160, 60.0D, 0.1F);
         }

         level.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.EXPLOSION_EMITTER), var5.x, var5.y, var5.z, 8, 3.0D, 3.0D, 3.0D, 0.0D);
         level.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.REVERSE_PORTAL), var5.x, var5.y, var5.z, 120, 4.0D, 4.0D, 4.0D, 0.6D);
         if (this.isGlimmerEcho()) {
            GlimmerEchoes.ring(level, var5, radius, 64);
         }

      }
   }

   private void collapseColumn(ServerLevel level, double radius) {
      double surfaceY = this.ringSurfaceY(level);
      level.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.EXPLOSION_EMITTER), this.getX(), surfaceY, this.getZ(), 6, radius * 0.4D, 0.5D, radius * 0.4D, 0.0D);
      this.spawnRing(level, surfaceY, radius, 72, ParticleTypes.EXPLOSION);
      DamageSource source = this.holeDamageSource();
      AABB bounds = (new AABB(this.position(), this.effectCenter())).inflate(radius, radius + 8.0D, radius);
      double up = this.riseSign();

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, bounds, LivingEntity::isAlive)) {
         if (!this.isImmune(living)) {
            double distance = this.horizontalDistanceToAnchor(living);
            if (!(distance > radius) && this.withinColumnSpan(living, 8.0D)) {
               double falloff = Math.max(0.35D, 1.0D - distance / radius);
               living.hurt(source, this.scaledHoleDamage(44.0D * falloff));
               Vec3 away = new Vec3(living.getX() - this.getX(), 0.0D, living.getZ() - this.getZ());
               Vec3 launch = (away.lengthSqr() > 1.0E-4D ? away.normalize() : Vec3.ZERO).scale(2.2D * falloff).add(0.0D, up * (0.4D + 0.8D * falloff), 0.0D);
               GravityApi.setWorldVelocity(living, launch);
               living.hasImpulse = true;
               living.hurtMarked = true;
            }
         }
      }

   }

   private void collapseSphere(ServerLevel level, Vec3 center, double radius) {
      DamageSource source = this.holeDamageSource();

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, (new AABB(center, center)).inflate(radius))) {
         if (!this.isImmune(living)) {
            double distance = Math.max(1.0D, living.position().distanceTo(center));
            float falloff = (float)Math.max(0.25D, 1.0D - distance / radius);
            living.hurt(source, this.scaledHoleDamage(26.0D * (double)falloff));
            Vec3 launch = living.position().subtract(center).normalize().scale(2.6D * (double)falloff);
            living.setDeltaMovement(launch.x, 1.1D * (double)falloff + 0.4D, launch.z);
            living.hasImpulse = true;
            living.hurtMarked = true;
         }
      }

   }

   private boolean isImmune(Entity entity) {
      if (entity instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return true;
         }
      }

      if (this.ownerId != null && this.ownerId.equals(entity.getUUID())) {
         return true;
      } else {
         LivingEntity owner = this.ownerEntity();
         if (owner instanceof QueenEntity) {
            return entity.getType().is(AntarchyTags.Entities.QUEEN_DOES_NOT_ATTACK);
         } else {
            return entity instanceof RoyalBossEntity ? true : entity.getType().is(AntarchyTags.Entities.TIME_DILATION_IMMUNE);
         }
      }
   }

   private @Nullable LivingEntity ownerEntity() {
      if (this.ownerId != null) {
         Level living = this.level();
         if (living instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)living;
            Entity var3 = level.getEntity(this.ownerId);
            LivingEntity var10000;
            if (var3 instanceof LivingEntity) {
               LivingEntity living = (LivingEntity)var3;
               var10000 = living;
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }

      return null;
   }

   private void spawnClientParticles() {
      Vec3 center = this.effectCenter();

      for(int i = 0; i < 6; ++i) {
         double angle = this.random.nextDouble() * Math.PI * 2.0D;
         double r = this.effectRadius() * (double)this.visualGrowth() * (0.3D + this.random.nextDouble() * 0.7D);
         double px = center.x + Math.cos(angle) * r;
         double pz = center.z + Math.sin(angle) * r;
         double py = center.y + (this.random.nextDouble() - 0.5D) * 3.0D;
         this.level().addParticle(GlimmerEchoes.particle(this, ParticleTypes.PORTAL), px, py, pz, (center.x - px) * 0.18D, (center.y - py) * 0.18D, (center.z - pz) * 0.18D);
      }

   }

   public boolean isPickable() {
      return false;
   }

   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setRadius(tag.getDouble("Radius"));
      this.age = tag.getInt("Age");
      this.activeTicks = tag.contains("ActiveTicks") ? tag.getInt("ActiveTicks") : 378;
      this.animationAge = tag.contains("AnimationAge") ? tag.getInt("AnimationAge") : this.age;
      this.suckedBlocks = tag.getInt("SuckedBlocks");
      this.entityData.set(EFFECT_RADIUS, (float)this.computeEffectRadius());
      this.ownerId = tag.hasUUID("OwnerUuid") ? tag.getUUID("OwnerUuid") : null;
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.setGravityInverted(tag.getBoolean("GravityInverted"));
      this.entityData.set(COLLAPSING, tag.getBoolean("Collapsing"));
      if (tag.contains("EffectRadius") && this.isCollapsing()) {
         this.entityData.set(EFFECT_RADIUS, tag.getFloat("EffectRadius"));
      }

      this.dilationFieldId = tag.hasUUID("DilationFieldUuid") ? tag.getUUID("DilationFieldUuid") : null;
      this.travelTicksRemaining = Math.max(0, tag.getInt("TravelTicks"));
      if (this.travelTicksRemaining > 0 && tag.contains("DestinationX")) {
         this.destination = new Vec3(tag.getDouble("DestinationX"), tag.getDouble("DestinationY"), tag.getDouble("DestinationZ"));
         float progress = 1.0F - (float)this.travelTicksRemaining / 20.0F;
         this.entityData.set(VISUAL_GROWTH, Mth.lerp(progress, 0.15F, 1.0F));
      }

   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putDouble("Radius", this.radius());
      tag.putInt("Age", this.age);
      tag.putInt("ActiveTicks", this.activeTicks);
      tag.putInt("AnimationAge", this.animationAge);
      tag.putInt("SuckedBlocks", this.suckedBlocks);
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      tag.putBoolean("GravityInverted", this.isGravityInverted());
      tag.putBoolean("Collapsing", this.isCollapsing());
      tag.putFloat("EffectRadius", this.entityData.get(EFFECT_RADIUS));
      if (this.ownerId != null) {
         tag.putUUID("OwnerUuid", this.ownerId);
      }

      if (this.dilationFieldId != null) {
         tag.putUUID("DilationFieldUuid", this.dilationFieldId);
      }

      tag.putInt("TravelTicks", this.travelTicksRemaining);
      if (this.destination != null) {
         tag.putDouble("DestinationX", this.destination.x);
         tag.putDouble("DestinationY", this.destination.y);
         tag.putDouble("DestinationZ", this.destination.z);
      }

   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "black_hole_controller", 0, this::blackHoleController)});
   }

   private PlayState blackHoleController(AnimationState<RoyalBlackHoleEntity> state) {
      return state.setAndContinue(RawAnimation.begin().thenPlay("animation"));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   private static record PendingPush(long gameTime, Vec3 impulse) {
   }
}
