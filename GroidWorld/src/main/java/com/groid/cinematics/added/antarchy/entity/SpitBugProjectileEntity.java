package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.effect.GoopedEffectHooks;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class SpitBugProjectileEntity extends ThrowableItemProjectile {
   private static final EntityDataAccessor<Boolean> LINGERING = SynchedEntityData.defineId(SpitBugProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int MAX_FLIGHT_TICKS = 100;
   private static final int LINGER_DURATION_TICKS = 300;
   public static final float DEFAULT_DIRECT_HIT_DAMAGE = 8.0F;
   private static final float LINGER_RADIUS = 1.65F;
   private boolean lingering;
   private int lingeringTicks;
   private float directHitDamage = 8.0F;

   public SpitBugProjectileEntity(EntityType<? extends SpitBugProjectileEntity> entityType, Level level) {
      super(entityType, level);
   }

   public SpitBugProjectileEntity(EntityType<? extends SpitBugProjectileEntity> entityType, LivingEntity owner, Level level) {
      super(entityType, owner, level);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(LINGERING, false);
   }

   protected Item getDefaultItem() {
      return Items.SLIME_BALL;
   }

   protected float getGravity() {
      return 0.03F;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isAttackable() {
      return false;
   }

   public void setDirectHitDamage(float directHitDamage) {
      this.directHitDamage = directHitDamage;
   }

   private boolean isOwnersMinion(Entity entity) {
      Entity owner = this.getOwner();
      if (owner != null && entity instanceof ScorpionEntity scorpion) {
         if (scorpion.isSummonedFor(owner.getUUID())) {
            return true;
         }
      }

      return false;
   }

   protected boolean canHitEntity(Entity target) {
      return !this.isOwnersMinion(target) && super.canHitEntity(target);
   }

   public boolean isLingering() {
      return this.entityData.get(LINGERING);
   }

   public float getRenderScale(float partialTick) {
      if (!this.isLingering()) {
         return 0.65F;
      } else {
         float progress = Math.min(1.0F, ((float)this.lingeringTicks + partialTick) / 8.0F);
         return 0.6F + progress * 0.5F;
      }
   }

   public void tick() {
      if (this.isLingering()) {
         this.tickLingering();
      } else {
         super.tick();
         if (this.tickCount > 100) {
            this.discard();
         } else {
            if (this.level().isClientSide) {
               this.level().addParticle(ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }

         }
      }
   }

   private void tickLingering() {
      ++this.lingeringTicks;
      this.setDeltaMovement(Vec3.ZERO);
      if (this.level().isClientSide) {
         double radius = 0.4D + this.random.nextDouble() * 0.45D;
         this.level().addParticle(ParticleTypes.ITEM_SLIME, this.getX() + (this.random.nextDouble() - 0.5D) * radius, this.getY() + 0.04D, this.getZ() + (this.random.nextDouble() - 0.5D) * radius, 0.0D, 0.0D, 0.0D);
      } else {
         if (this.lingeringTicks % 4 == 0) {
            this.applyLingeringSpit();
         }

         if (this.lingeringTicks >= 300) {
            this.discard();
         }

      }
   }

   private void applyLingeringSpit() {
      for(LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)1.65F, 0.6D, (double)1.65F), (entity) -> entity.isAlive() && entity != this.getOwner() && !this.isOwnersMinion(entity))) {
         applyGooped(target, 30);
         target.makeStuckInBlock(Blocks.HONEY_BLOCK.defaultBlockState(), new Vec3(0.2D, 0.0D, 0.2D));
      }

      Level var4 = this.level();
      if (var4 instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY() + 0.05D, this.getZ(), 3, 0.45D, 0.02D, 0.45D, 0.0D);
      }

   }

   protected void onHitEntity(EntityHitResult result) {
      if (!this.level().isClientSide) {
         Entity owner = result.getEntity();
         if (owner instanceof LivingEntity) {
            LivingEntity livingTarget;
            label18: {
               livingTarget = (LivingEntity)owner;
               owner = this.getOwner();
               if (owner instanceof SpitBugEntity) {
                  Level var6 = this.level();
                  if (var6 instanceof ServerLevel) {
                     ServerLevel serverLevel = (ServerLevel)var6;
                     livingTarget.hurt(AntarchyDamageSources.spitBugDisrespect(serverLevel, this, owner), this.directHitDamage);
                     break label18;
                  }
               }

               if (owner instanceof LivingEntity) {
                  LivingEntity livingOwner = (LivingEntity)owner;
                  livingTarget.hurt(this.damageSources().mobProjectile(this, livingOwner), this.directHitDamage);
               } else {
                  livingTarget.hurt(this.damageSources().magic(), this.directHitDamage);
               }
            }

            applyGooped(livingTarget, 160);
            livingTarget.makeStuckInBlock(Blocks.HONEY_BLOCK.defaultBlockState(), new Vec3(0.25D, 0.0D, 0.25D));
         }
      }

      this.beginLingering(result.getLocation());
   }

   protected void onHitBlock(BlockHitResult result) {
      this.beginLingering(result.getLocation());
   }

   private void beginLingering(Vec3 location) {
      if (!this.isLingering()) {
         this.lingering = true;
         this.entityData.set(LINGERING, true);
         this.lingeringTicks = 0;
         this.noPhysics = true;
         this.setPos(location.x, location.y + 0.05D, location.z);
         this.setDeltaMovement(Vec3.ZERO);
      }
   }

   private static void applyGooped(LivingEntity target, int durationTicks) {
      Holder<MobEffect> gooped = GoopedEffectHooks.holder();
      if (gooped != null) {
         target.addEffect(new MobEffectInstance((MobEffect)gooped.value(), durationTicks, 0, false, true, true));
      }

   }
}
