package com.groid.cinematics.added.ember.entity;

import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import com.groid.cinematics.added.ember.EiParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AFGmeteorEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(AFGmeteorEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(AFGmeteorEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> SCREEN_SHAKE = SynchedEntityData.defineId(AFGmeteorEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   private int lifeSpan = 0;
   private boolean isExploded = false;
   private int puddleTimer = 0;
   private double expX = 0.0D;
   private double expY = 0.0D;
   private double expZ = 0.0D;

   public AFGmeteorEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.AF_GMETEOR.get(), world);
   }

   public AFGmeteorEntity(EntityType<AFGmeteorEntity> type, Level world) {
      super(type, world);
      this.setNoAi(true);
   }

   private void playModSound(String soundName, float volume, float pitch) {
      SoundEvent sound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_" + soundName));
      if (sound != null) {
         Level var6 = this.level();
         if (var6 instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)var6;
            sLevel.playSound((Player)null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
         }
      }

   }

   private boolean hasEternalFlameTarget(LivingEntity e) {
      return e.hasEffect((MobEffect)EiMobEffects.ETERNAL_FLAME.get()) || e.getPersistentData().getInt("EternalFlameTagDuration") > 0;
   }

   private void applyEternalFlameEffect(LivingEntity target, int duration, int amplifier) {
      boolean isApplied = target.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.ETERNAL_FLAME.get(), duration, amplifier, false, true));
      if (!isApplied || !target.hasEffect((MobEffect)EiMobEffects.ETERNAL_FLAME.get())) {
         target.getPersistentData().putInt("EternalFlameTagDuration", duration);
         target.getPersistentData().putInt("EternalFlameTagAmplifier", amplifier);
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "fgameteortexture");
      this.entityData.define(SCREEN_SHAKE, 0);
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean doHurtTarget(Entity entityIn) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
   }

   private boolean isValidTarget(Entity e) {
      return e instanceof LivingEntity && !(e instanceof FireGargoyleEntity) && !(e instanceof FireTornadoFGAEntity) && !(e instanceof AFGmeteorEntity) && !(e instanceof AncientFlameCircleEntity) && !(e instanceof MagmaGargoyleBallEntity);
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         if (this.isExploded) {
            int currentShake = this.entityData.get(SCREEN_SHAKE);
            if (currentShake > 0) {
               this.entityData.set(SCREEN_SHAKE, currentShake - 1);
            }

            if (this.puddleTimer > 0) {
               --this.puddleTimer;
               Level var29 = this.level();
               if (var29 instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)var29;
                  double puddleX = this.expX;
                  double puddleY = this.expY;
                  double puddleZ = this.expZ;

                  for(int i = 0; i < 5; ++i) {
                     double theta = Math.random() * 2.0D * Math.PI;
                     double r = Math.sqrt(Math.random()) * 3.0D;
                     double px = puddleX + r * Math.cos(theta);
                     double pz = puddleZ + r * Math.sin(theta);
                     BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos(px, puddleY + 3.0D, pz);
                     boolean foundGround = false;
                     double surfaceY = puddleY;

                     for(int dy = 0; dy < 6; ++dy) {
                        BlockState state = sLevel.getBlockState(testPos);
                        if (!state.getCollisionShape(sLevel, testPos).isEmpty()) {
                           foundGround = true;
                           double blockHeight = state.getCollisionShape(sLevel, testPos).max(Axis.Y);
                           surfaceY = (double)testPos.getY() + blockHeight + 0.25D;
                           break;
                        }

                        testPos.move(Direction.DOWN);
                     }

                     if (foundGround) {
                        try {
                           sLevel.sendParticles((SimpleParticleType)EiParticles.EMBERPARTICLE.get(), px, surfaceY, pz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                           if (Math.random() < 0.25D) {
                              sLevel.sendParticles((SimpleParticleType)EiParticles.ANCIENT_FLAME_PARTICLESP.get(), px, surfaceY, pz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                           }
                        } catch (Exception var26) {
                           sLevel.sendParticles(ParticleTypes.FLAME, px, surfaceY, pz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                        }

                        if (Math.random() < 0.3D) {
                           sLevel.sendParticles(ParticleTypes.LAVA, px, surfaceY, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                        }
                     }
                  }

                  if (this.tickCount % 10 == 0) {
                     AABB puddleBox = new AABB(puddleX - 3.0D, puddleY - 1.0D, puddleZ - 3.0D, puddleX + 3.0D, puddleY + 2.0D, puddleZ + 3.0D);

                     for(LivingEntity e : sLevel.getEntitiesOfClass(LivingEntity.class, puddleBox, this::isValidTarget)) {
                        if (e.distanceToSqr(puddleX, e.getY(), puddleZ) <= 9.0D) {
                           e.hurt(this.damageSources().inFire(), 5.0F);
                           e.setSecondsOnFire(5);
                           this.applyEternalFlameEffect(e, 60, 1);
                        }
                     }
                  }
               }
            }

            if (currentShake <= 0 && this.puddleTimer <= 0) {
               this.discard();
            }

            return;
         }

         ++this.lifeSpan;
         if (this.lifeSpan % 20 == 1) {
            this.playModSound("fgmeteorflying", 0.2F, 1.0F);
         }

         if (this.lifeSpan > 140) {
            this.discard();
            return;
         }

         Vec3 startPos = this.position();
         Vec3 endPos = startPos.add(0.0D, -1.5D, 0.0D);
         HitResult hitResult = this.level().clip(new ClipContext(startPos, endPos, Block.COLLIDER, Fluid.NONE, this));
         boolean hitBlock = hitResult.getType() == Type.BLOCK;
         if (hitBlock) {
            this.setPos(hitResult.getLocation());
         } else {
            this.setDeltaMovement(0.0D, -1.5D, 0.0D);
            this.setPos(endPos.x, endPos.y, endPos.z);
         }

         Level _pm1 = this.level();
         if (_pm1 instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)_pm1;
            double x = this.getX();
            double y = this.getY() + (double)this.getBbHeight() / 2.0D;
            double z = this.getZ();
            sLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 5, 0.4D, 0.4D, 0.4D, 0.05D);
            sLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 3, 0.6D, 0.6D, 0.6D, 0.01D);
            if (Math.random() < 0.6D) {
               sLevel.sendParticles(ParticleTypes.LAVA, x, y, z, 2, 0.5D, 0.5D, 0.5D, 0.0D);
            }
         }

         boolean hasHitEntity = false;
         AABB hitbox = this.getBoundingBox().expandTowards(0.0D, -1.5D, 0.0D).inflate(0.5D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, hitbox, this::isValidTarget)) {
            e.hurt(this.damageSources().mobAttack(this), 30.0F);
            this.applyEternalFlameEffect(e, 120, 0);
            hasHitEntity = true;
         }

         if (hitBlock || hasHitEntity) {
            this.explodeAndDiscard();
         }
      }

   }

   private void explodeAndDiscard() {
      this.expX = this.getX();
      this.expY = this.getY();
      this.expZ = this.getZ();
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sLevel) {
         sLevel.sendParticles((SimpleParticleType)EiParticles.EXPLOSIONDIFERENTPARTICLE.get(), this.expX, this.expY, this.expZ, 5, 1.0D, 1.0D, 1.0D, 0.0D);
         sLevel.sendParticles(ParticleTypes.LAVA, this.expX, this.expY, this.expZ, 30, 1.5D, 1.5D, 1.5D, 0.2D);
         this.playModSound("fgmeteorexplom", 0.8F, 1.0F);
      }

      this.isExploded = true;
      this.setInvisible(true);
      this.setDeltaMovement(0.0D, 0.0D, 0.0D);
      this.setPos(this.expX, this.expY - 3.0D, this.expZ);
      this.puddleTimer = 100;
      if (!this.level().isClientSide()) {
         this.entityData.set(SCREEN_SHAKE, 20);
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return this.isExploded ? PlayState.STOP : event.setAndContinue(RawAnimation.begin().thenLoop("normals"));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public static void init() {
   }
}
