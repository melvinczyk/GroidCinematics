package com.groid.cinematics.added.specialmobs.entity.witch;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.UndeadWitchSpeciesConfig;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

@SpecialMob
public class UndeadWitchEntity extends _SpecialWitchEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<UndeadWitchEntity> SPECIES;
   private int summons = this.getConfig().UNDEAD.summons.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(7969893).uniqueTextureBaseOnly().addExperience(2).undead();
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new UndeadWitchSpeciesConfig(manager, species, 3, 6);
   }

   public UndeadWitchSpeciesConfig getConfig() {
      return (UndeadWitchSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<UndeadWitchEntity> getVariantFactory() {
      return UndeadWitchEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends UndeadWitchEntity> getSpecies() {
      return SPECIES;
   }

   public UndeadWitchEntity(EntityType<? extends _SpecialWitchEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected ItemStack pickVariantThrownPotion(ItemStack originalPotion, LivingEntity target, float damageMulti, float distance) {
      if (this.summons > 0 && this.random.nextFloat() < (this.isNearSkeletons() ? 0.25F : 0.75F)) {
         --this.summons;
         // GROID: the skeleton family's vanilla replacement is not registered (nothing replaces vanilla mobs here): she raises a vanilla skeleton
         net.minecraft.world.entity.monster.Skeleton skeleton = EntityType.SKELETON.create(this.level());
         if (skeleton != null) {
            skeleton.copyPosition(this);
            skeleton.yHeadRot = this.getYRot();
            skeleton.yBodyRot = this.getYRot();
            ForgeEventFactory.onFinalizeSpawn(skeleton, (ServerLevelAccessor)this.level(), this.level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
            skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            skeleton.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
            skeleton.setTarget(this.getTarget());
            double vX = target.getX() - this.getX();
            double vZ = target.getZ() - this.getZ();
            double vH = Math.sqrt(vX * vX + vZ * vZ);
            skeleton.setDeltaMovement(vX / vH * 0.7D + this.getDeltaMovement().x * 0.2D, 0.4D, vZ / vH * 0.7D + this.getDeltaMovement().z * 0.2D);
            skeleton.setOnGround(false);
            this.level().addFreshEntity(skeleton);
            this.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 2.0F / (this.random.nextFloat() * 0.4F + 0.8F));
            skeleton.spawnAnim();
            return ItemStack.EMPTY;
         }
      }

      return this.random.nextFloat() < 0.2F ? this.makeLingeringPotion(Potions.HARMING) : this.makeSplashPotion(Potions.HARMING);
   }

   private boolean isNearSkeletons() {
      return this.level().getEntitiesOfClass(AbstractSkeleton.class, this.getBoundingBox().inflate(11.0D)).size() > 0;
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("Summons", (byte)this.summons);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsString(saveTag, "Summons")) {
         this.summons = saveTag.getByte("Summons");
      }

   }
}
