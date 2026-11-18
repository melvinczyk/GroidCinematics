package com.groid.cinematics.added.specialmobs.entity.silverfish;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.DesiccatedSilverfishSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Tuple;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@SpecialMob
public class DesiccatedSilverfishEntity extends _SpecialSilverfishEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<DesiccatedSilverfishEntity> SPECIES;
   private int absorbCount = this.getConfig().DESICCATED.absorbCount.next(this.random);

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(15198183).theme(BestiaryInfo.Theme.DESERT).uniqueTextureBaseOnly().addExperience(1).undead().addToAttribute(Attributes.MAX_HEALTH, 4.0D).addToAttribute(Attributes.ARMOR, 2.0D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new DesiccatedSilverfishSpeciesConfig(manager, species, 0.05D, 64, 64);
   }

   public DesiccatedSilverfishSpeciesConfig getConfig() {
      return (DesiccatedSilverfishSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<DesiccatedSilverfishEntity> getVariantFactory() {
      return DesiccatedSilverfishEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends DesiccatedSilverfishEntity> getSpecies() {
      return SPECIES;
   }

   public DesiccatedSilverfishEntity(EntityType<? extends _SpecialSilverfishEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void aiStep() {
      if (!this.level().isClientSide() && this.absorbCount > 0 && this.spongebob()) {
         this.spawnAnim();
      }

      super.aiStep();
   }

   protected int getVariantSpitColor() {
      return MobEffects.HUNGER.getColor();
   }

   protected void onVariantAttack(LivingEntity target) {
      MobHelper.applyEffect(target, MobEffects.HUNGER);
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   private boolean spongebob() {
      int initialCount = this.absorbCount;
      Queue<Tuple<BlockPos, Integer>> posToCheckAround = new ArrayDeque();
      this.tryAbsorb(posToCheckAround, -1, this.blockPosition());

      while(!posToCheckAround.isEmpty() && this.absorbCount > 0) {
         Tuple<BlockPos, Integer> tuple = (Tuple)posToCheckAround.poll();
         BlockPos rootPos = (BlockPos)tuple.getA();
         int rootDistance = tuple.getB();

         for(Direction direction : Direction.values()) {
            this.tryAbsorb(posToCheckAround, rootDistance, rootPos.relative(direction));
            if (this.absorbCount <= 0) {
               break;
            }
         }
      }

      return initialCount > this.absorbCount;
   }

   private void tryAbsorb(Queue<Tuple<BlockPos, Integer>> posToCheckAround, int rootDistance, BlockPos pos) {
      if (this.level().getFluidState(pos).is(FluidTags.WATER)) {
         BlockState block = this.level().getBlockState(pos);
         if (block.getBlock() instanceof BucketPickup && ((BucketPickup)block.getBlock()).pickupBlock(this.level(), pos, block) != ItemStack.EMPTY) {
            this.onAbsorb(posToCheckAround, rootDistance, pos);
         } else if (block.getBlock() instanceof LiquidBlock) {
            this.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            this.onAbsorb(posToCheckAround, rootDistance, pos);
         } else if (block.is(BlockTags.REPLACEABLE)) {
            BlockEntity blockEntity = block.hasBlockEntity() ? this.level().getExistingBlockEntity(pos) : null;
            Block.dropResources(block, this.level(), pos, blockEntity);
            this.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            this.onAbsorb(posToCheckAround, rootDistance, pos);
         }

      }
   }

   private void onAbsorb(Queue<Tuple<BlockPos, Integer>> posToCheckAround, int rootDistance, BlockPos pos) {
      if (rootDistance < 6) {
         posToCheckAround.add(new Tuple(pos, rootDistance + 1));
      }

      this.heal(1.0F);
      --this.absorbCount;
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("Ammo", (byte)this.absorbCount);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "Ammo")) {
         this.absorbCount = saveTag.getByte("Ammo");
      }

   }
}
