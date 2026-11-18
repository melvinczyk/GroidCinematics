package com.groid.cinematics.added.specialmobs.entity.blaze;

import com.groid.cinematics.added.specialmobs.core.register.SMTags;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

@SpecialMob
public class ConflagrationBlazeEntity extends _SpecialBlazeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<ConflagrationBlazeEntity> SPECIES;
   private static final AttributeModifier DAMAGE_BOOST = new AttributeModifier(UUID.fromString("70457CAB-AA09-4E1C-B44B-99DD4A2A836D"), "Feeding damage boost", 1.0D, Operation.ADDITION);
   private int growthLevel;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(16775294).weight(BestiaryInfo.DefaultWeight.LOW).uniqueTextureBaseOnly().size(1.5F, 0.9F, 2.7F).addExperience(4).regen(20);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<ConflagrationBlazeEntity> getVariantFactory() {
      return ConflagrationBlazeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends ConflagrationBlazeEntity> getSpecies() {
      return SPECIES;
   }

   public ConflagrationBlazeEntity(EntityType<? extends _SpecialBlazeEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.stealLife(this, target, 2.0F);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.isInvulnerableTo(source) && (!this.fireImmune() || !source.is(DamageTypeTags.IS_FIRE))) {
         if (!source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(SMTags.DamageTypes.IS_MAGIC) && !source.is(DamageTypeTags.IS_DROWNING) && !(source.getDirectEntity() instanceof Snowball)) {
            if (!this.level().isClientSide() && this.growthLevel < 7) {
               ++this.growthLevel;
               this.updateFeedingLevels();
            }

            amount /= 2.0F;
         }

         return super.hurt(source, amount);
      } else {
         return false;
      }
   }

   private void updateFeedingLevels() {
      if (this.level() != null && !this.level().isClientSide) {
         int cooldownReduction = Mth.floor((double)(this.getConfig().GENERAL.rangedAttackCooldown.get() * this.growthLevel) * 0.1D);
         this.getSpecialData().setRangedAttackCooldown(this.getConfig().GENERAL.rangedAttackCooldown.get() - cooldownReduction);
         this.getSpecialData().setRangedAttackMaxCooldown(this.getConfig().GENERAL.rangedAttackMaxCooldown.get() - cooldownReduction);
         this.fireballBurstCount = this.getConfig().BLAZES.fireballBurstCount.get();
         if (this.growthLevel >= 3) {
            ++this.fireballBurstCount;
         }

         if (this.growthLevel >= 7) {
            ++this.fireballBurstCount;
         }

         AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
         damage.removeModifier(DAMAGE_BOOST.getId());
         if (this.growthLevel > 0) {
            damage.addPermanentModifier(new AttributeModifier(DAMAGE_BOOST.getId(), DAMAGE_BOOST.getName(), DAMAGE_BOOST.getAmount() * (double)this.growthLevel, DAMAGE_BOOST.getOperation()));
         }
      }

   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("GrowthLevel", (byte)this.growthLevel);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "GrowthLevel")) {
         this.growthLevel = saveTag.getByte("GrowthLevel");
      }

      this.updateFeedingLevels();
   }
}
