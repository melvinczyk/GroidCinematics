package com.groid.cinematics.added.ember.entity;

import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

@OnlyIn(
   value = Dist.CLIENT,
   _interface = ItemSupplier.class
)
public class ISIceSpikeEntity extends AbstractArrow implements ItemSupplier {
   public static final ItemStack PROJECTILE_ITEM = new ItemStack(Blocks.ICE);
   private int groundTicks = 0;

   public ISIceSpikeEntity(PlayMessages.SpawnEntity packet, Level world) {
      super((EntityType)EiEntities.IS_ICE_SPIKE.get(), world);
   }

   public ISIceSpikeEntity(EntityType<? extends ISIceSpikeEntity> type, Level world) {
      super(type, world);
   }

   public ISIceSpikeEntity(EntityType<? extends ISIceSpikeEntity> type, double x, double y, double z, Level world) {
      super(type, x, y, z, world);
   }

   public ISIceSpikeEntity(EntityType<? extends ISIceSpikeEntity> type, LivingEntity entity, Level world) {
      super(type, entity, world);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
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

   protected boolean canHitEntity(Entity p_36743_) {
      return !(p_36743_ instanceof ISIceSpikeEntity) && !(p_36743_ instanceof ISMissileProjectileEntity) && !(p_36743_ instanceof IceSentinelEntity) ? super.canHitEntity(p_36743_) : false;
   }

   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (!this.level().isClientSide()) {
         Entity var3 = result.getEntity();
         if (var3 instanceof LivingEntity) {
            LivingEntity livingHit = (LivingEntity)var3;
            livingHit.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.CRYO_EFFECT.get(), 100, 1));
         }
      }

   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         if (this.inGround) {
            ++this.groundTicks;
            Level var2 = this.level();
            if (var2 instanceof ServerLevel) {
               ServerLevel sLevel = (ServerLevel)var2;
               sLevel.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 2, 1.5D, 0.5D, 1.5D, 0.01D);
            }

            if (this.groundTicks % 10 == 0) {
               AABB aoeBox = this.getBoundingBox().inflate(3.0D);

               for(LivingEntity livingInArea : this.level().getEntitiesOfClass(LivingEntity.class, aoeBox)) {
                  if (livingInArea != this.getOwner() && !(livingInArea instanceof ISMissileProjectileEntity) && !(livingInArea instanceof IceSentinelEntity)) {
                     livingInArea.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.CRYO_EFFECT.get(), 100, 0));
                  }
               }
            }

            if (this.groundTicks >= 80) {
               Object _pm1 = this.level();
               if (_pm1 instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)var2;
                  sLevel.sendParticles(ParticleTypes.ITEM_SNOWBALL, this.getX(), this.getY(), this.getZ(), 10, 0.2D, 0.2D, 0.2D, 0.05D);
               }

               this.discard();
            }
         } else {
            Level var9 = this.level();
            if (var9 instanceof ServerLevel) {
               ServerLevel sLevel = (ServerLevel)var9;
               sLevel.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 1, 0.1D, 0.1D, 0.1D, 0.0D);
            }
         }
      }

   }

   public static ISIceSpikeEntity shoot(Level world, LivingEntity entity, RandomSource source) {
      return shoot(world, entity, source, 2.0F, 15.0D, 1);
   }

   public static ISIceSpikeEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
      return shoot(world, entity, source, pullingPower * 2.0F, 15.0D, 1);
   }

   public static ISIceSpikeEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
      ISIceSpikeEntity entityarrow = new ISIceSpikeEntity((EntityType)EiEntities.IS_ICE_SPIKE.get(), entity, world);
      entityarrow.shoot(entity.getViewVector(1.0F).x, entity.getViewVector(1.0F).y, entity.getViewVector(1.0F).z, power * 2.0F, 0.0F);
      entityarrow.setSilent(true);
      entityarrow.setCritArrow(false);
      entityarrow.setBaseDamage(damage);
      entityarrow.setKnockback(knockback);
      world.addFreshEntity(entityarrow);
      return entityarrow;
   }

   public static ISIceSpikeEntity shoot(LivingEntity entity, LivingEntity target) {
      ISIceSpikeEntity entityarrow = new ISIceSpikeEntity((EntityType)EiEntities.IS_ICE_SPIKE.get(), entity, entity.level());
      double dx = target.getX() - entity.getX();
      double dy = target.getY() + (double)target.getEyeHeight() - 1.1D;
      double dz = target.getZ() - entity.getZ();
      entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * (double)0.2F, dz, 4.0F, 12.0F);
      entityarrow.setSilent(true);
      entityarrow.setBaseDamage(25.0D);
      entityarrow.setKnockback(1);
      entityarrow.setCritArrow(false);
      entity.level().addFreshEntity(entityarrow);
      return entityarrow;
   }
}
