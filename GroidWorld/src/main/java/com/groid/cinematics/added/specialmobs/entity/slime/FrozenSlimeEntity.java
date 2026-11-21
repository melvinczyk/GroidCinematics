package com.groid.cinematics.added.specialmobs.entity.slime;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.FluidPathNavigator;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;

@SpecialMob
public class FrozenSlimeEntity extends _SpecialSlimeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<FrozenSlimeEntity> SPECIES;
   private byte frostWalking;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(7760828).theme(BestiaryInfo.Theme.ICE).uniqueTextureBaseOnly().addExperience(1).effectImmune(MobEffects.MOVEMENT_SLOWDOWN).addToAttribute(Attributes.ARMOR, 10.0D);
   }




   @SpecialMob.Factory
   public static EntityType.EntityFactory<FrozenSlimeEntity> getVariantFactory() {
      return FrozenSlimeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends FrozenSlimeEntity> getSpecies() {
      return SPECIES;
   }

   public FrozenSlimeEntity(EntityType<? extends _SpecialSlimeEntity> entityType, Level level) {
      super(entityType, level);
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }

   public void setSize(int size, boolean resetHealth) {
      super.setSize(size, resetHealth);

      for(this.frostWalking = -1; size > 0; ++this.frostWalking) {
         size >>= 1;
      }

   }

   protected void registerVariantGoals() {
      AIHelper.removeGoals(this.goalSelector, 1);
   }

   protected PathNavigation createNavigation(Level level) {
      return new FluidPathNavigator(this, level, true, false);
   }

   public boolean canStandOnFluid(FluidState fluid) {
      return fluid.is(FluidTags.WATER);
   }

   public void tick() {
      super.tick();
      MobHelper.floatInFluid(this, 0.06D, (FluidType)ForgeMod.WATER_TYPE.get());
      MobHelper.hopOnFluid(this);
   }

   protected void onChangedBlock(BlockPos pos) {
      super.onChangedBlock(pos);
      MobHelper.updateFrostWalker(this, pos, this.frostWalking);
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 4, 0.5F);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }

   protected ParticleOptions getParticleType() {
      return ParticleTypes.ITEM_SNOWBALL;
   }
}
