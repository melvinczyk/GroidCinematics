package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.LevelEventHelper;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.BlazeSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class HellfireBlazeEntity extends _SpecialBlazeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<HellfireBlazeEntity> SPECIES;
   private int explosionPower = 2;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14540253).uniqueTextureBaseOnly().size(1.1F, 0.7F, 1.99F).addExperience(2).fireballAttack(0.05D, 60, 100, 40.0D).addToAttribute(Attributes.MAX_HEALTH, 10.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new BlazeSpeciesConfig(manager, species, 1, 0);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<HellfireBlazeEntity> getVariantFactory() {
      return HellfireBlazeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends HellfireBlazeEntity> getSpecies() {
      return SPECIES;
   }

   public HellfireBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void performRangedAttack(LivingEntity target, float damageMulti) {
      LevelEventHelper.BLAZE_SHOOT.play(this);
      float accelVariance = Mth.sqrt(this.distanceTo(target)) * 0.5F * this.getSpecialData().getRangedAttackSpread();
      double dX = target.getX() - this.getX() + this.getRandom().nextGaussian() * (double)accelVariance;
      double dY = target.getY(0.5D) - this.getY(0.5D);
      double dZ = target.getZ() - this.getZ() + this.getRandom().nextGaussian() * (double)accelVariance;
      Fireball fireball = new LargeFireball(this.level(), this, dX, dY, dZ, this.explosionPower);
      fireball.setPos(fireball.getX(), this.getY(0.5D) + 0.5D, fireball.getZ());
      this.level().addFreshEntity(fireball);
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("ExplosionPower", (byte)this.explosionPower);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "ExplosionPower")) {
         this.explosionPower = saveTag.getByte("ExplosionPower");
      }

   }
}
