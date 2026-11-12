package com.groid.cinematics.added.morebosses.entity;

import javax.annotation.Nullable;
import com.groid.cinematics.added.morebosses.MbEntities;
import com.groid.cinematics.added.morebosses.procedures.CabutoProcedure;
import com.groid.cinematics.added.morebosses.procedures.CargaDeVentoProcedure;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

@OnlyIn(
   value = Dist.CLIENT,
   _interface = ItemSupplier.class
)
public class WindBurstEntity extends AbstractArrow implements ItemSupplier {
   public static final ItemStack PROJECTILE_ITEM = new ItemStack(Blocks.STRUCTURE_BLOCK);

   public WindBurstEntity(PlayMessages.SpawnEntity packet, Level world) {
      super((EntityType)MbEntities.WIND_BURST.get(), world);
   }

   public WindBurstEntity(EntityType type, Level world) {
      super(type, world);
   }

   public WindBurstEntity(EntityType type, double x, double y, double z, Level world) {
      super(type, x, y, z, world);
   }

   public WindBurstEntity(EntityType type, LivingEntity entity, Level world) {
      super(type, entity, world);
   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   @OnlyIn(Dist.CLIENT)
   public ItemStack getItem() {
      return PROJECTILE_ITEM;
   }

   protected ItemStack getPickupItem() {
      return PROJECTILE_ITEM;
   }

   protected void doPostHurtEffects(LivingEntity entity) {
      super.doPostHurtEffects(entity);
      entity.setArrowCount(entity.getArrowCount() - 1);
   }

   public boolean hurt(DamageSource source, float amount) {
      return !source.is(DamageTypes.EXPLOSION) && !source.is(DamageTypes.PLAYER_EXPLOSION) && !source.is(DamageTypes.FIREBALL) && !source.is(DamageTypes.UNATTRIBUTED_FIREBALL) ? super.hurt(source, amount) : false;
   }

   @Nullable
   protected EntityHitResult findHitEntity(Vec3 projectilePosition, Vec3 deltaPosition) {
      double d0 = Double.MAX_VALUE;
      Entity entity = null;
      AABB lookupBox = this.getBoundingBox().expandTowards(deltaPosition).inflate(1.0D);

      for(Entity entity1 : this.level().getEntities(this, lookupBox, this::canHitEntity)) {
         if (entity1 != this.getOwner()) {
            AABB aabb = entity1.getBoundingBox();
            if (aabb.intersects(lookupBox)) {
               double d1 = projectilePosition.distanceToSqr(projectilePosition);
               if (d1 < d0) {
                  entity = entity1;
                  d0 = d1;
               }
            }
         }
      }

      return entity == null ? null : new EntityHitResult(entity);
   }

   protected boolean canHitEntity(Entity target) {
      if (target instanceof WindBurstEntity) {
         return false;
      } else if (target == this.getOwner()) {
         return false;
      } else {
         return target instanceof CopperMonstrosityEntity ? false : super.canHitEntity(target);
      }
   }

   public void onHitEntity(EntityHitResult entityHitResult) {
      super.onHitEntity(entityHitResult);
      CabutoProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), entityHitResult.getEntity());
   }

   public void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      CargaDeVentoProcedure.execute(this.level(), (double)blockHitResult.getBlockPos().getX(), (double)blockHitResult.getBlockPos().getY(), (double)blockHitResult.getBlockPos().getZ());
   }

   public void tick() {
      super.tick();
      if (this.inGround) {
         this.discard();
      }

   }

   public static WindBurstEntity shoot(Level world, LivingEntity entity, RandomSource source) {
      return shoot(world, entity, source, 1.0F, 10.0D, 0);
   }

   public static WindBurstEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
      return shoot(world, entity, source, pullingPower * 1.0F, 10.0D, 0);
   }

   public static WindBurstEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
      WindBurstEntity entityarrow = new WindBurstEntity((EntityType)MbEntities.WIND_BURST.get(), entity, world);
      entityarrow.shoot(entity.getViewVector(1.0F).x, entity.getViewVector(1.0F).y, entity.getViewVector(1.0F).z, power * 2.0F, 0.0F);
      entityarrow.setSilent(true);
      entityarrow.setCritArrow(true);
      entityarrow.setBaseDamage(damage);
      entityarrow.setKnockback(knockback);
      world.addFreshEntity(entityarrow);
      return entityarrow;
   }

   public static WindBurstEntity shoot(LivingEntity entity, LivingEntity target) {
      WindBurstEntity entityarrow = new WindBurstEntity((EntityType)MbEntities.WIND_BURST.get(), entity, entity.level());
      double dx = target.getX() - entity.getX();
      double dy = target.getY() + (double)target.getEyeHeight() - 1.1D;
      double dz = target.getZ() - entity.getZ();
      entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * (double)0.2F, dz, 2.0F, 12.0F);
      entityarrow.setSilent(true);
      entityarrow.setBaseDamage(10.0D);
      entityarrow.setKnockback(0);
      entityarrow.setCritArrow(true);
      entity.level().addFreshEntity(entityarrow);
      return entityarrow;
   }
}
