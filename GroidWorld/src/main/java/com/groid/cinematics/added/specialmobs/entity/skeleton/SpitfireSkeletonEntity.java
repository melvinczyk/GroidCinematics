package com.groid.cinematics.added.specialmobs.entity.skeleton;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SkeletonSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class SpitfireSkeletonEntity extends _SpecialSkeletonEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<SpitfireSkeletonEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14424576).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.FIRE).uniqueTextureWithEyes().size(1.5F, 0.9F, 2.99F).addExperience(2).fireImmune().waterSensitive().rangedDamage(0.0D).addToAttribute(Attributes.MAX_HEALTH, 20.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 2.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SkeletonSpeciesConfig(manager, species, 1.0D, 0.05D);
   }




   @SpecialMob.Factory
   public static EntityType.EntityFactory<SpitfireSkeletonEntity> getVariantFactory() {
      return SpitfireSkeletonEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends SpitfireSkeletonEntity> getSpecies() {
      return SPECIES;
   }

   public SpitfireSkeletonEntity(EntityType<? extends _SpecialSkeletonEntity> entityType, Level level) {
      super(entityType, level);
      this.setMaxUpStep(1.0F);
   }

   protected void onVariantAttack(LivingEntity target) {
      target.setSecondsOnFire(10);
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      LevelEventHelper.BLAZE_SHOOT.play(this);
      float accelVariance = Mth.sqrt(this.distanceTo(target)) * 0.5F * this.getSpecialData().getRangedAttackSpread();

      for(int i = 0; i < 3; ++i) {
         double dX = target.getX() - this.getX() + this.getRandom().nextGaussian() * (double)accelVariance;
         double dY = target.getEyeY() - this.getEyeY();
         double dZ = target.getZ() - this.getZ() + this.getRandom().nextGaussian() * (double)accelVariance;
         SmallFireball fireball = new SmallFireball(this.level(), this, dX, dY, dZ);
         fireball.setPos(fireball.getX(), this.getEyeY() - 0.1D, fireball.getZ());
         this.level().addFreshEntity(fireball);
      }

   }

   public void setBaby(boolean value) {
   }

   public boolean isBaby() {
      return false;
   }
}
