package com.groid.cinematics.added.unnamed.entity;

import javax.annotation.Nullable;
import com.groid.cinematics.added.unnamed.UmEntities;
import com.groid.cinematics.added.unnamed.procedures.JadeBarrothSnowballHitProcedure;
import com.groid.cinematics.added.unnamed.procedures.JadeBarrothSnowballParticlesProcedure;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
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
public class JadeBarrothSnowballEntity extends AbstractArrow implements ItemSupplier {
   public static final ItemStack PROJECTILE_ITEM = new ItemStack(Items.SNOWBALL);

   public JadeBarrothSnowballEntity(PlayMessages.SpawnEntity packet, Level world) {
      super((EntityType)UmEntities.JADE_BARROTH_SNOWBALL.get(), world);
   }

   public JadeBarrothSnowballEntity(EntityType<? extends JadeBarrothSnowballEntity> type, Level world) {
      super(type, world);
   }

   public JadeBarrothSnowballEntity(EntityType<? extends JadeBarrothSnowballEntity> type, double x, double y, double z, Level world) {
      super(type, x, y, z, world);
   }

   public JadeBarrothSnowballEntity(EntityType<? extends JadeBarrothSnowballEntity> type, LivingEntity entity, Level world) {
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

   @Nullable
   protected EntityHitResult findHitEntity(Vec3 projectilePosition, Vec3 deltaPosition) {
      double d0 = Double.MAX_VALUE;
      Entity entity = null;
      AABB lookupBox = this.getBoundingBox().expandTowards(deltaPosition).inflate(1.0D);

      for(Entity entity1 : this.level().getEntities(this, lookupBox, (x$0) -> this.canHitEntity(x$0))) {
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

   public void playerTouch(Player entity) {
      super.playerTouch(entity);
      JadeBarrothSnowballHitProcedure.execute(entity);
   }

   public void onHitEntity(EntityHitResult entityHitResult) {
      super.onHitEntity(entityHitResult);
      JadeBarrothSnowballHitProcedure.execute(entityHitResult.getEntity());
   }

   public void tick() {
      super.tick();
      JadeBarrothSnowballParticlesProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
      if (this.inGround) {
         this.discard();
      }

   }

   public static JadeBarrothSnowballEntity shoot(Level world, LivingEntity entity, RandomSource source) {
      return shoot(world, entity, source, 0.8F, 7.5D, 1);
   }

   public static JadeBarrothSnowballEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
      return shoot(world, entity, source, pullingPower * 0.8F, 7.5D, 1);
   }

   public static JadeBarrothSnowballEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
      JadeBarrothSnowballEntity entityarrow = new JadeBarrothSnowballEntity((EntityType)UmEntities.JADE_BARROTH_SNOWBALL.get(), entity, world);
      entityarrow.shoot(entity.getViewVector(1.0F).x, entity.getViewVector(1.0F).y, entity.getViewVector(1.0F).z, power * 2.0F, 0.0F);
      entityarrow.setSilent(true);
      entityarrow.setCritArrow(false);
      entityarrow.setBaseDamage(damage);
      entityarrow.setKnockback(knockback);
      world.addFreshEntity(entityarrow);
      return entityarrow;
   }

   public static JadeBarrothSnowballEntity shoot(LivingEntity entity, LivingEntity target) {
      JadeBarrothSnowballEntity entityarrow = new JadeBarrothSnowballEntity((EntityType)UmEntities.JADE_BARROTH_SNOWBALL.get(), entity, entity.level());
      double dx = target.getX() - entity.getX();
      double dy = target.getY() + (double)target.getEyeHeight() - 1.1D;
      double dz = target.getZ() - entity.getZ();
      entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * (double)0.2F, dz, 1.6F, 12.0F);
      entityarrow.setSilent(true);
      entityarrow.setBaseDamage(7.5D);
      entityarrow.setKnockback(1);
      entityarrow.setCritArrow(false);
      entity.level().addFreshEntity(entityarrow);
      return entityarrow;
   }
}
