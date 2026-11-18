package com.groid.cinematics.added.specialmobs.entity.enderman;

import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

@SpecialMob
public class MirageEndermanEntity extends _SpecialEndermanEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<MirageEndermanEntity> SPECIES;
   public boolean isFake = false;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(12762244).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.DESERT).uniqueTextureWithEyes().addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 20.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<MirageEndermanEntity> getVariantFactory() {
      return MirageEndermanEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends MirageEndermanEntity> getSpecies() {
      return SPECIES;
   }

   public MirageEndermanEntity(EntityType<? extends _SpecialEndermanEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void setFake() {
      this.isFake = true;
      this.setExperience(0);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.0D);
   }

   protected void onVariantAttack(LivingEntity target) {
      for(int i = 0; i < 64 && !this.teleport(); ++i) {
      }

   }

   public void tick() {
      if (this.isFake && this.tickCount >= 200) {
         this.spawnAnim();
         this.discard();
      }

      super.tick();
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isFake) {
         this.setHealth(0.0F);
         return true;
      } else {
         return super.hurt(source, amount);
      }
   }

   protected boolean teleport(double x, double y, double z) {
      if (this.isFake) {
         return false;
      } else if (super.teleport(x, y, z)) {
         this.mirage();
         return true;
      } else {
         return false;
      }
   }

   private void mirage() {
      if (!this.isFake && this.getTarget() != null) {
         MirageEndermanEntity mirage = (MirageEndermanEntity)((EntityType)SPECIES.entityType.get()).create(this.level());
         if (mirage == null) {
            return;
         }

         mirage.setFake();
         mirage.copyPosition(this);
         mirage.setTarget(this.getTarget());
         if (this.random.nextInt(4) == 0) {
            this.moveTo(this.xo, this.yo, this.zo);
         } else {
            mirage.moveTo(this.xo, this.yo, this.zo);
         }

         mirage.setHealth(this.getHealth());
         this.level().addFreshEntity(mirage);
      }

   }

   protected void dropFromLootTable(DamageSource source, boolean killedByPlayer) {
      if (!this.isFake) {
         super.dropFromLootTable(source, killedByPlayer);
      }

   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putBoolean("IsFake", this.isFake);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "IsFake")) {
         this.isFake = saveTag.getBoolean("IsFake");
      }

   }
}
