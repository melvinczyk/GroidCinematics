package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.UUID;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

@SpecialMob
public class FrozenZombieEntity extends _SpecialZombieEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<FrozenZombieEntity> SPECIES;
   private static final AttributeModifier BURNING_SPEED_BOOST = new AttributeModifier(UUID.fromString("B4704571-9566-4402-BC1F-2EE2A276D836"), "AHHHHHHHHHHHHHHH", 0.75D, Operation.MULTIPLY_BASE);
   private boolean wasBurning;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14543594).theme(BestiaryInfo.Theme.ICE).uniqueTextureBaseOnly().addExperience(1).addToAttribute(Attributes.ARMOR, 10.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 0.8D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<FrozenZombieEntity> getVariantFactory() {
      return FrozenZombieEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends FrozenZombieEntity> getSpecies() {
      return SPECIES;
   }

   public FrozenZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void registerVariantGoals() {
      AIHelper.removeGoals(this.goalSelector, WaterAvoidingRandomStrollGoal.class);
      AIHelper.removeGoals(this.goalSelector, LookAtPlayerGoal.class);
      AIHelper.removeGoals(this.goalSelector, RandomLookAroundGoal.class);
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 2);
   }

   protected AbstractArrow getVariantArrow(AbstractArrow arrow, ItemStack arrowItem, float damageMulti) {
      return MobHelper.tipArrow(arrow, MobEffects.MOVEMENT_SLOWDOWN);
   }


   public void aiStep() {
      if (!this.level().isClientSide() && this.wasBurning != this.getRemainingFireTicks() > 0) {
         this.wasBurning = !this.wasBurning;
         AttributeInstance attributeInstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
         attributeInstance.removeModifier(BURNING_SPEED_BOOST);
         if (this.wasBurning) {
            attributeInstance.addTransientModifier(BURNING_SPEED_BOOST);
         }
      }

      super.aiStep();
   }
}
