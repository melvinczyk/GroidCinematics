package com.groid.cinematics.added.specialmobs.entity.projectile;

import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.SpecialMobs;
import com.groid.cinematics.added.specialmobs.core.register.SMEntities;
import com.groid.cinematics.added.specialmobs.entity.ISpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;

public class BugSpitEntity extends Projectile {
   private static final float DRAG_FACTOR = 0.99F;
   private static final float GRAVITY_ACCEL = 0.06F;
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(BugSpitEntity.class, EntityDataSerializers.INT);
   private float damageAmount = 2.0F;
   private int knockback;

   public BugSpitEntity(EntityType<? extends BugSpitEntity> entityType, Level level) {
      super(entityType, level);
   }

   public BugSpitEntity(LivingEntity shooter, LivingEntity target) {
      super((EntityType)SMEntities.BUG_SPIT.get(), shooter.level());
      this.setOwner(shooter);
      Vec3 lookVec = shooter.getViewVector(1.0F).scale((double)shooter.getBbWidth());
      this.setPos(shooter.getX() + lookVec.x, shooter.getEyeY() - 0.1D, shooter.getZ() + lookVec.z);
      float spread = (float)(14 - 4 * this.level().getDifficulty().getId());
      if (shooter instanceof ISpecialMob<?> specialShooter) {
         this.setDamage(specialShooter.getSpecialData().getRangedAttackDamage());
         if (this.getDamage() < 0.0F) {
            SpecialMobs.LOG.warn("Entity is shooting damaging projectile, but has no ranged damage stat! {}", shooter);
            this.setDamage(2.0F);
         }

         if (specialShooter.getSpecialData().getRangedAttackSpread() >= 0.0F) {
            spread *= specialShooter.getSpecialData().getRangedAttackSpread();
         } else {
            SpecialMobs.LOG.warn("Entity is shooting projectile, but has no ranged spread stat! {}", shooter);
         }
      }

      double dX = target.getX() - this.getX();
      double dY = target.getY(0.3333D) - this.getY();
      double dZ = target.getZ() - this.getZ();
      double dH = (double)Mth.sqrt((float)(dX * dX + dZ * dZ));
      this.shoot(dX, dY + dH * 0.2D, dZ, 1.2F, spread);
   }

   protected void defineSynchedData() {
      this.entityData.define(COLOR, 16777215);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public void setColor(int color) {
      this.entityData.set(COLOR, color);
   }

   public int getColor() {
      return this.entityData.get(COLOR);
   }

   public void onAddedToWorld() {
      super.onAddedToWorld();
      if (this.level() != null && this.level().isClientSide()) {
         Vec3 v = this.getDeltaMovement();

         for(int i = 0; i < 7; ++i) {
            double multi = 0.4D + 0.1D * (double)i;
            this.level().addParticle(ParticleTypes.SPIT, this.getX(), this.getY(), this.getZ(), v.x * multi, v.y * multi, v.z * multi);
         }
      }

   }

   public void setDamage(float amount) {
      this.damageAmount = amount;
   }

   public float getDamage() {
      return this.damageAmount;
   }

   public void setKnockback(int amount) {
      this.knockback = amount;
   }

   public int getKnockback() {
      return this.knockback;
   }

   public void tick() {
      super.tick();
      Vec3 v = this.getDeltaMovement();
      HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, (x$0) -> this.canHitEntity(x$0));
      if (hitResult.getType() != Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hitResult)) {
         this.onHit(hitResult);
      }

      double nextX = this.getX() + v.x;
      double nextY = this.getY() + v.y;
      double nextZ = this.getZ() + v.z;
      this.updateRotation();
      if (!this.level().getBlockStates(this.getBoundingBox()).noneMatch(BlockBehaviour.BlockStateBase::isAir) && !this.isInWaterOrBubble()) {
         this.setDeltaMovement(v.scale((double)0.99F));
         if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, (double)-0.06F, 0.0D));
         }

         this.setPos(nextX, nextY, nextZ);
      } else {
         this.discard();
      }

   }

   protected void onHit(HitResult hit) {
      super.onHit(hit);
      if (!this.level().isClientSide()) {
         this.discard();
      }

   }

   protected void onHitEntity(EntityHitResult hit) {
      super.onHitEntity(hit);
      Entity target = hit.getEntity();
      Entity owner = this.getOwner();
      if (owner instanceof LivingEntity && target.hurt(this.damageSources().mobProjectile(this, (LivingEntity)owner), this.getDamage())) {
         if (this.getKnockback() > 0 && target instanceof LivingEntity) {
            MobHelper.knockback(this, (LivingEntity)target, (float)this.getKnockback(), 1.0F);
         }

         owner.doEnchantDamageEffects((LivingEntity)owner, target);
         ((LivingEntity)owner).setLastHurtMob(target);
      }

   }

   public void addAdditionalSaveData(CompoundTag saveTag) {
      super.addAdditionalSaveData(saveTag);
      saveTag.putFloat("RangedDamage", this.getDamage());
      saveTag.putInt("Knockback", this.getKnockback());
   }

   public void readAdditionalSaveData(CompoundTag saveTag) {
      super.readAdditionalSaveData(saveTag);
      if (NBTHelper.containsNumber(saveTag, "RangedDamage")) {
         this.setDamage(saveTag.getFloat("RangedDamage"));
      }

      if (NBTHelper.containsNumber(saveTag, "Knockback")) {
         this.setKnockback(saveTag.getInt("Knockback"));
      }

   }
}
