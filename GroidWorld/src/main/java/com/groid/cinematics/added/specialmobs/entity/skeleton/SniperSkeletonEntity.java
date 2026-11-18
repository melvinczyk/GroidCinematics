package com.groid.cinematics.added.specialmobs.entity.skeleton;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SkeletonSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.event.PlayerVelocityWatcher;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class SniperSkeletonEntity extends _SpecialSkeletonEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<SniperSkeletonEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(4744992).uniqueTextureWithOverlay().addExperience(1).multiplyRangedSpread(0.05D).multiplyRangedWalkSpeed(0.3D).multiplyRangedCooldown(1.5F).rangedMaxRange(25.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 2.0D).addToRangedDamage(4.0D).addToAttribute(Attributes.FOLLOW_RANGE, 16.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SkeletonSpeciesConfig(manager, species, 1.0D, 0.05D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<SniperSkeletonEntity> getVariantFactory() {
      return SniperSkeletonEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends SniperSkeletonEntity> getSpecies() {
      return SPECIES;
   }

   public SniperSkeletonEntity(EntityType<? extends _SpecialSkeletonEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      double g = 0.05D;
      float v = 1.6F;
      double dist = (double)this.distanceTo(target);
      double arcFactor = dist * 0.012D;
      float ticksToTarget = (float)(dist / (double)1.6F * (1.0D + arcFactor * arcFactor * arcFactor));
      Vec3 targetV = PlayerVelocityWatcher.getVelocity(target);
      double dX = target.getX() + targetV.x * (double)ticksToTarget - this.getX();
      double dY = target.getY(0.5D) - this.getEyeY() + 0.1D;
      double dZ = target.getZ() + targetV.z * (double)ticksToTarget - this.getZ();
      double dH = (double)Mth.sqrt((float)(dX * dX + dZ * dZ));
      double radical = (double)6.5536003F - 0.05D * (0.05D * dH * dH + 2.0D * dY * (double)1.6F * (double)1.6F);
      if (radical < 0.0D) {
         super.performRangedAttack(target, damageMulti);
      } else {
         double angle = Math.atan(((double)2.5600002F - Math.sqrt(radical)) / (0.05D * dH));
         double vY = Math.sin(angle);
         double vH = Math.cos(angle);
         ItemStack arrowItem = this.getProjectile(this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, (item) -> item instanceof BowItem)));
         AbstractArrow arrow = this.getArrow(arrowItem, damageMulti);
         if (this.getMainHandItem().getItem() instanceof BowItem) {
            arrow = ((BowItem)this.getMainHandItem().getItem()).customArrow(arrow);
         }

         arrow.shoot(dX / dH * vH, vY, dZ / dH * vH, 1.6F, this.getSpecialData().getRangedAttackSpread() * (float)(14 - 4 * this.level().getDifficulty().getId()));
         this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(arrow);
      }
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      arrow.setKnockback(arrow.getKnockback() + 2);
      return arrow;
   }
}
