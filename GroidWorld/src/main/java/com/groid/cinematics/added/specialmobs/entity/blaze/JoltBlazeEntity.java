package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;

@SpecialMob
public class JoltBlazeEntity extends _SpecialBlazeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<JoltBlazeEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(4824238).uniqueTextureBaseOnly().addExperience(2).disableRangedAttack().addToAttribute(Attributes.MAX_HEALTH, 10.0D).addToAttribute(Attributes.ARMOR, 10.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.3D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<JoltBlazeEntity> getVariantFactory() {
      return JoltBlazeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends JoltBlazeEntity> getSpecies() {
      return SPECIES;
   }

   public JoltBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void aiStep() {
      if (!this.level().isClientSide() && this.isAlive() && this.getTarget() != null && this.random.nextInt(20) == 0 && this.distanceToSqr(this.getTarget()) > 256.0D) {
         for(int i = 0; i < 16 && !this.teleportTowards(this.getTarget()); ++i) {
         }
      }

      super.aiStep();
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.isInvulnerableTo(source) && (!this.fireImmune() || !source.is(DamageTypeTags.IS_FIRE))) {
         if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            for(int i = 0; i < 64; ++i) {
               if (this.teleport()) {
                  return true;
               }
            }

            return false;
         } else {
            boolean success = super.hurt(source, amount);
            if (!this.level().isClientSide() && this.getHealth() > 0.0F) {
               if (source.getEntity() instanceof LivingEntity) {
                  for(int i = 0; i < 16 && !this.teleport(); ++i) {
                  }
               } else if (this.random.nextInt(10) != 0) {
                  this.teleport();
               }
            }

            return success;
         }
      } else {
         return false;
      }
   }

   public void thunderHit(ServerLevel level, LightningBolt lightningBolt) {
   }

   protected boolean teleport() {
      if (!this.level().isClientSide() && this.isAlive()) {
         double x = this.getX() + (this.random.nextDouble() - 0.5D) * 32.0D;
         double y = this.getY() + (double)(this.random.nextInt(16) - 8);
         double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 32.0D;
         return this.teleport(x, y, z);
      } else {
         return false;
      }
   }

   protected boolean teleportTowards(Entity target) {
      Vec3 directionFromTarget = (new Vec3(this.getX() - target.getX(), this.getY(0.5D) - target.getEyeY(), this.getZ() - target.getZ())).normalize();
      double x = this.getX() + (this.random.nextDouble() - 0.5D) * 8.0D - directionFromTarget.x * 16.0D;
      double y = this.getY() + (double)(this.random.nextInt(8) - 2) - directionFromTarget.y * 16.0D;
      double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 8.0D - directionFromTarget.z * 16.0D;
      return this.teleport(x, y, z);
   }

   protected boolean teleport(double x, double y, double z) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);

      // GROID FIX: searched down to y 0 only, so below it (the Delve's deep floors) every hop failed; down to the world's floor
      while(pos.getY() > this.level().getMinBuildHeight() && !this.level().getBlockState(pos).blocksMotion()) {
         pos.move(Direction.DOWN);
      }

      BlockState block = this.level().getBlockState(pos);
      if (block.blocksMotion() && !block.getFluidState().is(FluidTags.WATER)) {
         EntityTeleportEvent.EnderEntity event = ForgeEventFactory.onEnderTeleport(this, x, y, z);
         if (event.isCanceled()) {
            return false;
         } else {
            boolean success = this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false);
            if (success) {
               ExplosionHelper.spawnLightning(this.level(), this.xo, this.yo, this.zo);
               ExplosionHelper.spawnLightning(this.level(), this.getX(), this.getY(), this.getZ());
            }

            return success;
         }
      } else {
         return false;
      }
   }
}
