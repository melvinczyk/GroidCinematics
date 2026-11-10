package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

public class RoyalBoltEntity extends AbstractHurtingProjectile implements GlimmerEcho {
   private static final DustParticleOptions KING_GOLD_TRAIL = new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.12F), 1.35F);
   private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(RoyalBoltEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(RoyalBoltEntity.class, EntityDataSerializers.BOOLEAN);

   public RoyalBoltEntity(EntityType<? extends RoyalBoltEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ELEMENT, RoyalBeamElement.GENERIC.ordinal());
      this.entityData.define(GLIMMER_ECHO, false);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
   }

   public void setElement(RoyalBeamElement element) {
      this.entityData.set(ELEMENT, element.ordinal());
   }

   public RoyalBeamElement getElement() {
      RoyalBeamElement[] values = RoyalBeamElement.values();
      return values[Math.floorMod(this.entityData.get(ELEMENT), values.length)];
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Element", this.entityData.get(ELEMENT));
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Element")) {
         this.entityData.set(ELEMENT, tag.getInt("Element"));
      }

      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
   }

   protected double getDefaultGravity() {
      return 0.02D;
   }

   protected float getInertia() {
      return 0.97F;
   }

   protected boolean shouldBurn() {
      return false;
   }

   protected ParticleOptions getTrailParticle() {
      if (this.isGlimmerEcho()) {
         return GlimmerEchoes.dust();
      } else {
         Object var10000;
         switch (this.getElement()) {
            case FIRE:
               var10000 = ParticleTypes.FLAME;
               break;
            case LIGHTNING:
               var10000 = ParticleTypes.ELECTRIC_SPARK;
               break;
            case ICE:
               var10000 = ParticleTypes.SNOWFLAKE;
               break;
            case KING_GOLD:
               var10000 = KING_GOLD_TRAIL;
               break;
            default:
               var10000 = ParticleTypes.WITCH;
         }

         return (ParticleOptions)var10000;
      }
   }

   protected boolean canHitEntity(Entity target) {
      Entity var3 = this.getOwner();
      if (var3 instanceof RoyalMountEntity mount) {
         if (mount.isFriendlyTo(target)) {
            return false;
         }
      }

      return super.canHitEntity(target);
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (!this.level().isClientSide) {
         Entity target = result.getEntity();
         Entity owner = this.getOwner();
         if (target != owner && (owner == null || target != owner.getVehicle())) {
            if (owner instanceof RoyalMountEntity) {
               RoyalMountEntity royal = (RoyalMountEntity)owner;
               if (target instanceof RoyalMountEntity) {
                  RoyalMountEntity other = (RoyalMountEntity)target;
                  if (royal.isTame() && other.isTame()) {
                     return;
                  }
               }
            }

            if (owner instanceof RoyalMountEntity) {
               RoyalMountEntity mount = (RoyalMountEntity)owner;
               if (mount.isFriendlyTo(target)) {
                  return;
               }
            }

            float damage = (float)AntarchySettings.royalBoltDamage();
            if (owner instanceof RoyalMountEntity) {
               RoyalMountEntity mount = (RoyalMountEntity)owner;
               damage *= mount.projectileDamageMultiplier();
            }

            damage *= GlimmerEchoes.damageMultiplier(owner);
            DamageSources var10001 = this.damageSources();
            LivingEntity var10003;
            if (owner instanceof LivingEntity) {
               LivingEntity le = (LivingEntity)owner;
               var10003 = le;
            } else {
               var10003 = null;
            }

            target.hurt(var10001.mobProjectile(this, var10003), damage);
            if (target instanceof LivingEntity) {
               LivingEntity living = (LivingEntity)target;
               living.knockback(0.35D, this.getX() - target.getX(), this.getZ() - target.getZ());
               switch (this.getElement()) {
                  case FIRE:
                     living.setRemainingFireTicks(Math.max(living.getRemainingFireTicks(), 80));
                     break;
                  case LIGHTNING:
                     Level bolt = this.level();
                     if (bolt instanceof ServerLevel) {
                        ServerLevel glimmerLevel = (ServerLevel)bolt;
                        if (this.isGlimmerEcho()) {
                           RoyalBossEntity.sendGlimmerLightning(glimmerLevel, target.getX(), target.getY(), target.getZ());
                           break;
                        }
                     }

                     bolt = this.level();
                     if (bolt instanceof ServerLevel) {
                        ServerLevel serverLevel = (ServerLevel)bolt;
                        LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(serverLevel);
                        if (bolt != null) {
                           bolt.moveTo(target.getX(), target.getY(), target.getZ());
                           bolt.setVisualOnly(true);
                           if (owner instanceof ServerPlayer) {
                              ServerPlayer serverPlayer = (ServerPlayer)owner;
                              bolt.setCause(serverPlayer);
                           }

                           serverLevel.addFreshEntity(bolt);
                        }
                     }
                     break;
                  case ICE:
                     living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                     living.setTicksFrozen(Math.min(living.getTicksRequiredToFreeze() + 40, living.getTicksFrozen() + 140));
                  case KING_GOLD:
                  default:
                     break;
                  case GENERIC:
                     if (owner instanceof PrincessEntity) {
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), owner);
                     }
               }
            }

         }
      }
   }

   protected void onHit(HitResult result) {
      super.onHit(result);
      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)3);
         this.discard();
      }

   }

   public boolean isPickable() {
      return false;
   }
}
