package com.groid.cinematics.added.specialmobs.entity.enderman;

import com.groid.cinematics.added.specialmobs.lib.EntityEventHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.AIHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.FluidPathNavigator;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.FrostWalkerEnchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;

@SpecialMob
public class IcyEndermanEntity extends _SpecialEndermanEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<IcyEndermanEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(14543594).theme(BestiaryInfo.Theme.ICE).uniqueTextureWithEyes().addExperience(1).effectImmune(MobEffects.MOVEMENT_SLOWDOWN);
   }




   @SpecialMob.Factory
   public static EntityType.EntityFactory<IcyEndermanEntity> getVariantFactory() {
      return IcyEndermanEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends IcyEndermanEntity> getSpecies() {
      return SPECIES;
   }

   public IcyEndermanEntity(EntityType<? extends _SpecialEndermanEntity> entityType, Level level) {
      super(entityType, level);
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 5, 0.5F);
      MobHelper.applyEffect(target, MobEffects.DIG_SLOWDOWN, 3);
   }

   protected void registerVariantGoals() {
      AIHelper.replaceWaterAvoidingRandomWalking(this, 1.0D);
   }

   protected PathNavigation createNavigation(Level level) {
      return new FluidPathNavigator(this, level, true, false);
   }

   public boolean canStandOnFluid(FluidState fluid) {
      return fluid.is(FluidTags.WATER);
   }

   protected void onChangedBlock(BlockPos pos) {
      super.onChangedBlock(pos);
      this.updateFrostWalker(pos);
   }

   protected boolean teleport(double x, double y, double z) {
      // GROID FIX: searched down to y 0 only, so below it (the Delve's deep floors) every hop failed; down to the world's floor
      for(BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z); pos.getY() > this.level().getMinBuildHeight(); --y) {
         BlockState block = this.level().getBlockState(pos);
         if (block.blocksMotion() || block.getFluidState().is(FluidTags.WATER)) {
            EntityTeleportEvent.EnderEntity event = ForgeEventFactory.onEnderTeleport(this, x, y + 1.0D, z);
            if (event.isCanceled()) {
               return false;
            } else {
               boolean success = this.uncheckedTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true);
               if (success) {
                  this.updateFrostWalker(pos.immutable().above());
                  if (!this.isSilent()) {
                     this.level().playSound((Player)null, this.xo, this.yo, this.zo, SoundEvents.ENDERMAN_TELEPORT, this.getSoundSource(), 1.0F, 1.0F);
                     this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
                  }
               }

               return success;
            }
         }

         pos.move(Direction.DOWN);
      }

      return false;
   }

   private boolean uncheckedTeleport(double x, double y, double z, boolean spawnParticles) {
      if (this.isPassenger()) {
         return false;
      } else {
         double xI = this.getX();
         double yI = this.getY();
         double zI = this.getZ();
         if (this.level().hasChunkAt(BlockPos.containing(x, y, z))) {
            this.teleportTo(x, y, z);
            if (this.level().noCollision(this) && !this.level().containsAnyLiquid(this.getBoundingBox())) {
               if (spawnParticles) {
                  EntityEventHelper.TELEPORT_TRAIL_PARTICLES.broadcast(this);
               }

               this.getNavigation().stop();
               return true;
            }
         }

         this.teleportTo(xI, yI, zI);
         return false;
      }
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      this.setPathfindingMalus(BlockPathTypes.WATER, BlockPathTypes.WALKABLE.getMalus());
   }

   private void updateFrostWalker(BlockPos pos) {
      boolean actualOnGround = this.onGround();
      this.setOnGround(true);
      FrostWalkerEnchantment.onEntityMoved(this, this.level(), pos, 1);
      this.setOnGround(actualOnGround);
   }
}
