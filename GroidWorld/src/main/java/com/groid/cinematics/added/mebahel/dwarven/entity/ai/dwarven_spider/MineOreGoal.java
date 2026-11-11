package com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider;

import java.util.Arrays;
import java.util.List;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class MineOreGoal extends Goal {
   private final DwemerSpiderEntity spider;
   private BlockPos targetOre = null;
   private int miningTime = 0;
   private boolean miningFished = false;
   private static final int MINING_DURATION = 180;
   private static final int MINING_COOLDOWN = 800;
   private static final List<Block> ORES = Arrays.asList(Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.DEEPSLATE_LAPIS_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.NETHER_GOLD_ORE, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);

   public MineOreGoal(DwemerSpiderEntity spider) {
      this.spider = spider;
   }

   public boolean canUse() {
      if (!this.spider.getEntityData().get(DwemerSpiderEntity.IS_MINING) && this.spider.getEntityData().get(DwemerSpiderEntity.MINING_COOLDOWN) <= 0) {
         if (this.spider.getTarget() != null) {
            return false;
         } else {
            this.targetOre = this.findNearbyOre();
            return this.targetOre != null;
         }
      } else {
         return false;
      }
   }

   public void start() {
      if (this.targetOre != null) {
         BlockPos bestPosition = this.findBestMiningPosition(this.targetOre);
         this.spider.getNavigation().moveTo((double)bestPosition.getX(), (double)bestPosition.getY(), (double)bestPosition.getZ(), 1.0D);
         this.miningTime = 0;
      }

   }

   public boolean canContinueToUse() {
      return this.miningTime <= 180 && this.spider.getTarget() == null && !this.miningFished;
   }

   public void tick() {
      if (this.targetOre != null && this.isStillOre(this.targetOre)) {
         BlockPos bestPosition = this.findBestMiningPosition(this.targetOre);
         double distance = this.spider.position().distanceTo(bestPosition.getCenter());
         if (this.spider.getNavigation().isDone()) {
            if (distance < 1.5D) {
               this.spider.getLookControl().setLookAt((double)this.targetOre.getX() + 0.5D, (double)this.targetOre.getY() + 0.5D, (double)this.targetOre.getZ() + 0.5D);
               if (!this.spider.getEntityData().get(DwemerSpiderEntity.IS_MINING)) {
                  this.spider.getEntityData().set(DwemerSpiderEntity.IS_MINING, true);
                  this.miningTime = 0;
               }

               ++this.miningTime;
               if (this.miningTime % 7 == 0) {
                  this.spawnMiningParticles(this.targetOre);
                  this.spider.level().playSound((Player)null, this.targetOre, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.5F, 1.0F);
               }

               int breakProgress = (int)((float)this.miningTime / 180.0F * 10.0F);
               this.spider.level().destroyBlockProgress(this.spider.getId(), this.targetOre, breakProgress);
               if (this.miningTime >= 180) {
                  this.spider.collectDroppedItems(this.targetOre);
                  this.spider.level().destroyBlock(this.targetOre, false);
                  this.miningFished = true;
               }
            }

         }
      } else {
         this.miningFished = true;
      }
   }

   private boolean isStillOre(BlockPos pos) {
      Level world = this.spider.level();
      Block block = world.getBlockState(pos).getBlock();
      return ORES.contains(block);
   }

   public void stop() {
      this.spider.getEntityData().set(DwemerSpiderEntity.IS_MINING, false);
      this.spider.getEntityData().set(DwemerSpiderEntity.MINING_COOLDOWN, 800);
      this.miningFished = false;
      this.targetOre = null;
      this.miningTime = 0;
   }

   private BlockPos findNearbyOre() {
      BlockPos spiderPos = this.spider.blockPosition();
      Level world = this.spider.level();

      for(BlockPos pos : BlockPos.withinManhattan(spiderPos, 10, 3, 10)) {
         if (this.isOreExposed(world, pos)) {
            return pos;
         }
      }

      return null;
   }

   private boolean isOreExposed(Level world, BlockPos pos) {
      Block block = world.getBlockState(pos).getBlock();
      if (!ORES.contains(block)) {
         return false;
      } else {
         for(BlockPos neighbor : new BlockPos[]{pos.above(), pos.below(), pos.north(), pos.south(), pos.east(), pos.west()}) {
            if (world.getBlockState(neighbor).isAir()) {
               return true;
            }
         }

         return false;
      }
   }

   private void spawnMiningParticles(BlockPos pos) {
      Level world = this.spider.level();
      if (!world.isClientSide) {
         BlockState blockState = world.getBlockState(pos);

         for(int i = 0; i < 5; ++i) {
            double offsetX = (Math.random() - 0.5D) * 0.6D;
            double offsetY = (Math.random() - 0.5D) * 0.6D;
            double offsetZ = (Math.random() - 0.5D) * 0.6D;
            ((ServerLevel)world).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), (double)pos.getX() + 0.5D + offsetX, (double)pos.getY() + 0.5D + offsetY, (double)pos.getZ() + 0.5D + offsetZ, 5, 0.0D, 0.0D, 0.0D, 0.1D);
         }

      }
   }

   private BlockPos findBestMiningPosition(BlockPos orePos) {
      Level world = this.spider.level();
      BlockPos bestPos = null;
      double bestDistance = Double.MAX_VALUE;

      for(BlockPos neighbor : new BlockPos[]{orePos.north(), orePos.south(), orePos.east(), orePos.west(), orePos.north().above(), orePos.south().above(), orePos.east().above(), orePos.west().above(), orePos.north().below(), orePos.south().below(), orePos.east().below(), orePos.west().below()}) {
         if (world.getBlockState(neighbor.below()).isRedstoneConductor(world, neighbor.below()) && world.getBlockState(neighbor).isAir()) {
            double distance = neighbor.distToCenterSqr(this.spider.position());
            if (distance < bestDistance) {
               bestPos = neighbor;
               bestDistance = distance;
            }
         }
      }

      return bestPos != null ? bestPos : orePos.above();
   }
}
