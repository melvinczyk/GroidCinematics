package com.groid.cinematics.added.specialmobs.entity.enderman;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.RunicEndermanBeamAttackGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

@SpecialMob
public class RunicEndermanEntity extends _SpecialEndermanEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<RunicEndermanEntity> SPECIES;
   public static final double BEAM_MAX_RANGE = 32.0D;
   private static final EntityDataAccessor<Byte> BEAM_STATE = SynchedEntityData.defineId(RunicEndermanEntity.class, EntityDataSerializers.BYTE);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14951041).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.MOUNTAIN).uniqueTextureWithEyes().addExperience(2).fallImmune().burnImmune().convertRangedAttackToBeam(2.0D, 1.0D, 60, 100, 16.0D).addToAttribute(Attributes.ARMOR, 10.0D).addToAttribute(Attributes.ATTACK_DAMAGE, 1.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 0.8D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<RunicEndermanEntity> getVariantFactory() {
      return RunicEndermanEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends RunicEndermanEntity> getSpecies() {
      return SPECIES;
   }

   public RunicEndermanEntity(EntityType<? extends _SpecialEndermanEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(BEAM_STATE, RunicEndermanEntity.BeamState.OFF.id());
   }

   protected void registerVariantGoals() {
      AIHelper.insertGoal(this.goalSelector, 2, new RunicEndermanBeamAttackGoal(this));
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.LEVITATION);
      MobHelper.knockback(this, target, 2.0F, 0.0F);
   }

   public RunicEndermanEntity.BeamState getBeamState() {
      return RunicEndermanEntity.BeamState.of(this.entityData.get(BEAM_STATE));
   }

   public void setBeamState(RunicEndermanEntity.BeamState value) {
      this.entityData.set(BEAM_STATE, value.id());
   }

   public AABB getBoundingBoxForCulling() {
      return this.getBeamState() == RunicEndermanEntity.BeamState.OFF ? super.getBoundingBoxForCulling() : super.getBoundingBoxForCulling().expandTowards(this.getViewVector(1.0F).scale(32.0D));
   }

   public static enum BeamState {
      OFF,
      CHARGING,
      DAMAGING;

      public byte id() {
         return (byte)this.ordinal();
      }

      public static RunicEndermanEntity.BeamState of(byte id) {
         return values()[id];
      }
   }
}
