package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.ai.INinja;
import java.util.ArrayList;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;

public class NinjaGoal<T extends Mob & INinja> extends Goal {
   private final T ninja;

   public NinjaGoal(T entity) {
      this.ninja = entity;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
   }

   public boolean canUse() {
      if (this.ninja.getHiddenDragon() != null && this.ninja.getHiddenDragon().getRenderShape() != RenderShape.INVISIBLE) {
         for(Player player : new ArrayList<Player>(this.ninja.level().players())) {
            float dX = (float)(this.ninja.getX() - player.getX());
            float dZ = (float)(this.ninja.getZ() - player.getZ());
            float angleFromPlayer = (float)Math.atan2((double)dX, (double)(-dZ)) * 180.0F / (float)Math.PI;
            if (Math.abs(angleFromPlayer - Mth.wrapDegrees(player.yHeadRot)) > 90.0F) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void start() {
      this.ninja.getNavigation().stop();
      this.ninja.clearFire();
      this.ninja.moveTo(Math.floor(this.ninja.getX()) + 0.5D, Math.floor(this.ninja.getY()), Math.floor(this.ninja.getZ()) + 0.5D);
      this.ninja.setDeltaMovement(0.0D, 0.0D, 0.0D);
      this.ninja.setCrouchingTiger(true);
   }

   public boolean canContinueToUse() {
      return this.canUse();
   }

   public boolean isInterruptable() {
      return false;
   }

   public void stop() {
      this.ninja.setCrouchingTiger(false);
   }

   public static <T extends Mob & INinja> BlockState pickDisguise(T entity) {
      RandomSource random = entity.getRandom();
      switch (random.nextInt(200)) {
         case 0:
            return Blocks.TNT.defaultBlockState();
         case 1:
            return Blocks.OAK_LOG.defaultBlockState();
         case 2:
            return Blocks.SPONGE.defaultBlockState();
         case 3:
            return Blocks.DEAD_BUSH.defaultBlockState();
         case 4:
            return Blocks.OAK_LEAVES.defaultBlockState();
         case 5:
            return randomRotation(Blocks.BEE_NEST.defaultBlockState(), random);
         case 6:
            return Blocks.CAKE.defaultBlockState();
         case 7:
            return Blocks.CRAFTING_TABLE.defaultBlockState();
         case 8:
            return randomRotation(Blocks.FURNACE.defaultBlockState(), random);
         case 9:
            return randomRotation(Blocks.ANVIL.defaultBlockState(), random);
         case 10:
            return Blocks.BREWING_STAND.defaultBlockState();
         case 11:
            return randomRotation((BlockState)Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR), random);
         case 12:
            return randomPottedFlower(random);
         case 13:
            return (BlockState)Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3);
         case 14:
            return Blocks.BONE_BLOCK.defaultBlockState();
         case 15:
            return Blocks.BOOKSHELF.defaultBlockState();
         case 16:
            return Blocks.DETECTOR_RAIL.defaultBlockState();
         default:
            BlockPos posUnderFeet = entity.blockPosition().below();
            BlockState blockUnderFeet = entity.level().getBlockState(posUnderFeet);
            if (!blockUnderFeet.isAir()) {
               if (!blockUnderFeet.is(Blocks.STONE) && !blockUnderFeet.is(Blocks.STONE_BRICKS)) {
                  if (blockUnderFeet.is(Blocks.DEEPSLATE)) {
                     switch (random.nextInt(30)) {
                        case 0:
                           return Blocks.BROWN_MUSHROOM.defaultBlockState();
                        case 1:
                           return Blocks.RED_MUSHROOM.defaultBlockState();
                        case 2:
                           return Blocks.TUFF.defaultBlockState();
                        case 3:
                           return Blocks.GRAVEL.defaultBlockState();
                        case 4:
                           return Blocks.DEEPSLATE_COAL_ORE.defaultBlockState();
                        case 5:
                           return Blocks.DEEPSLATE_IRON_ORE.defaultBlockState();
                        case 6:
                           return Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState();
                        case 7:
                           return Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState();
                        case 8:
                           return Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState();
                        case 9:
                           return Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState();
                        case 10:
                           return Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState();
                        case 11:
                           return Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState();
                        case 12:
                           return Blocks.DEEPSLATE.defaultBlockState();
                        case 13:
                           return Blocks.DEEPSLATE_BRICK_SLAB.defaultBlockState();
                        case 14:
                           return Blocks.SCULK.defaultBlockState();
                        case 15:
                           return Blocks.SCULK_CATALYST.defaultBlockState();
                     }
                  } else if (!blockUnderFeet.is(Blocks.GRASS) && !blockUnderFeet.is(Blocks.DIRT) && !blockUnderFeet.is(Blocks.PODZOL)) {
                     if (!blockUnderFeet.is(Blocks.SAND) && !blockUnderFeet.is(Blocks.RED_SAND) && !blockUnderFeet.is(Blocks.SANDSTONE) && !blockUnderFeet.is(Blocks.RED_SANDSTONE)) {
                        if (!blockUnderFeet.is(Blocks.NETHERRACK) && !blockUnderFeet.is(Blocks.NETHER_BRICKS) && !blockUnderFeet.is(Blocks.SOUL_SAND) && !blockUnderFeet.is(Blocks.SOUL_SOIL) && !blockUnderFeet.is(Blocks.CRIMSON_NYLIUM) && !blockUnderFeet.is(Blocks.WARPED_NYLIUM)) {
                           if (blockUnderFeet.is(Blocks.END_STONE) || blockUnderFeet.is(Blocks.END_STONE_BRICKS) || blockUnderFeet.is(Blocks.PURPUR_BLOCK)) {
                              switch (random.nextInt(10)) {
                                 case 0:
                                    return Blocks.CHORUS_PLANT.defaultBlockState();
                                 case 1:
                                    return Blocks.PURPUR_PILLAR.defaultBlockState();
                                 case 2:
                                    return randomPottedEndThing(random);
                              }
                           }
                        } else {
                           switch (random.nextInt(25)) {
                              case 0:
                                 return blockUnderFeet;
                              case 1:
                                 return Blocks.GRAVEL.defaultBlockState();
                              case 2:
                                 return Blocks.NETHER_QUARTZ_ORE.defaultBlockState();
                              case 3:
                                 return Blocks.NETHER_GOLD_ORE.defaultBlockState();
                              case 4:
                                 return Blocks.ANCIENT_DEBRIS.defaultBlockState();
                              case 5:
                                 return Blocks.BROWN_MUSHROOM.defaultBlockState();
                              case 6:
                                 return Blocks.RED_MUSHROOM.defaultBlockState();
                              case 7:
                                 return Blocks.CRIMSON_STEM.defaultBlockState();
                              case 8:
                                 return Blocks.WARPED_STEM.defaultBlockState();
                              case 9:
                                 return Blocks.CRIMSON_ROOTS.defaultBlockState();
                              case 10:
                                 return Blocks.WARPED_ROOTS.defaultBlockState();
                              case 11:
                                 return Blocks.CRIMSON_FUNGUS.defaultBlockState();
                              case 12:
                                 return Blocks.WARPED_FUNGUS.defaultBlockState();
                              case 13:
                                 return randomPottedNetherThing(random);
                           }
                        }
                     } else {
                        switch (random.nextInt(5)) {
                           case 0:
                              return Blocks.CACTUS.defaultBlockState();
                           case 1:
                              return Blocks.DEAD_BUSH.defaultBlockState();
                           case 2:
                              return randomPottedDesertPlant(random);
                        }
                     }
                  } else {
                     switch (random.nextInt(20)) {
                        case 0:
                           return blockUnderFeet;
                        case 1:
                           return Blocks.OAK_LOG.defaultBlockState();
                        case 2:
                           return Blocks.OAK_LEAVES.defaultBlockState();
                        case 3:
                           return Blocks.PUMPKIN.defaultBlockState();
                        case 4:
                           return Blocks.MELON.defaultBlockState();
                        case 5:
                           return Blocks.TALL_GRASS.defaultBlockState();
                        case 6:
                           return Blocks.FERN.defaultBlockState();
                        case 7:
                           return randomRotation(Blocks.BEE_NEST.defaultBlockState(), random);
                        case 8:
                           return randomFlower(random);
                        case 9:
                           return randomPottedFlower(random);
                        case 10:
                           return randomPottedPlant(random);
                     }
                  }
               } else {
                  switch (random.nextInt(30)) {
                     case 0:
                        return Blocks.BROWN_MUSHROOM.defaultBlockState();
                     case 1:
                        return Blocks.RED_MUSHROOM.defaultBlockState();
                     case 2:
                        return Blocks.CLAY.defaultBlockState();
                     case 3:
                        return Blocks.GRAVEL.defaultBlockState();
                     case 4:
                        return Blocks.COAL_ORE.defaultBlockState();
                     case 5:
                        return Blocks.IRON_ORE.defaultBlockState();
                     case 6:
                        return Blocks.LAPIS_ORE.defaultBlockState();
                     case 7:
                        return Blocks.GOLD_ORE.defaultBlockState();
                     case 8:
                        return Blocks.REDSTONE_ORE.defaultBlockState();
                     case 9:
                        return Blocks.DIAMOND_ORE.defaultBlockState();
                     case 10:
                        return Blocks.EMERALD_ORE.defaultBlockState();
                     case 11:
                        return Blocks.COPPER_ORE.defaultBlockState();
                     case 12:
                        return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                  }
               }
            }

            BlockPos.MutableBlockPos randPos = new BlockPos.MutableBlockPos();

            for(int i = 0; i < 16; ++i) {
               randPos.set(posUnderFeet.getX() + random.nextInt(17) - 8, posUnderFeet.getY() + random.nextInt(5) - 2, posUnderFeet.getZ() + random.nextInt(17) - 8);
               BlockState randBlock = entity.level().getBlockState(randPos);
               if (randBlock.getRenderShape() == RenderShape.MODEL) {
                  return randBlock;
               }
            }

            return Blocks.OAK_LOG.defaultBlockState();
      }
   }

   private static BlockState randomRotation(BlockState block, RandomSource random) {
      return (BlockState)block.setValue(BlockStateProperties.HORIZONTAL_FACING, Plane.HORIZONTAL.getRandomDirection(random));
   }

   private static BlockState randomFlower(RandomSource random) {
      return ((Block)ForgeRegistries.BLOCKS.tags().getTag(BlockTags.SMALL_FLOWERS).getRandomElement(random).orElse(Blocks.POPPY)).defaultBlockState();
   }

   private static BlockState randomPottedFlower(RandomSource random) {
      BlockState var10000;
      switch (random.nextInt(12)) {
         case 0:
            var10000 = Blocks.POTTED_DANDELION.defaultBlockState();
            break;
         case 1:
            var10000 = Blocks.POTTED_POPPY.defaultBlockState();
            break;
         case 2:
            var10000 = Blocks.POTTED_BLUE_ORCHID.defaultBlockState();
            break;
         case 3:
            var10000 = Blocks.POTTED_ALLIUM.defaultBlockState();
            break;
         case 4:
            var10000 = Blocks.POTTED_AZURE_BLUET.defaultBlockState();
            break;
         case 5:
            var10000 = Blocks.POTTED_RED_TULIP.defaultBlockState();
            break;
         case 6:
            var10000 = Blocks.POTTED_ORANGE_TULIP.defaultBlockState();
            break;
         case 7:
            var10000 = Blocks.POTTED_WHITE_TULIP.defaultBlockState();
            break;
         case 8:
            var10000 = Blocks.POTTED_PINK_TULIP.defaultBlockState();
            break;
         case 9:
            var10000 = Blocks.POTTED_OXEYE_DAISY.defaultBlockState();
            break;
         case 10:
            var10000 = Blocks.POTTED_CORNFLOWER.defaultBlockState();
            break;
         default:
            var10000 = Blocks.POTTED_LILY_OF_THE_VALLEY.defaultBlockState();
      }

      return var10000;
   }

   private static BlockState randomPottedPlant(RandomSource random) {
      BlockState var10000;
      switch (random.nextInt(8)) {
         case 0:
            var10000 = Blocks.POTTED_OAK_SAPLING.defaultBlockState();
            break;
         case 1:
            var10000 = Blocks.POTTED_SPRUCE_SAPLING.defaultBlockState();
            break;
         case 2:
            var10000 = Blocks.POTTED_BIRCH_SAPLING.defaultBlockState();
            break;
         case 3:
            var10000 = Blocks.POTTED_JUNGLE_SAPLING.defaultBlockState();
            break;
         case 4:
            var10000 = Blocks.POTTED_ACACIA_SAPLING.defaultBlockState();
            break;
         case 5:
            var10000 = Blocks.POTTED_DARK_OAK_SAPLING.defaultBlockState();
            break;
         case 6:
            var10000 = Blocks.POTTED_FERN.defaultBlockState();
            break;
         default:
            var10000 = Blocks.POTTED_BAMBOO.defaultBlockState();
      }

      return var10000;
   }

   private static BlockState randomPottedDesertPlant(RandomSource random) {
      BlockState var10000;
      switch (random.nextInt(2)) {
         case 0:
            var10000 = Blocks.POTTED_DEAD_BUSH.defaultBlockState();
            break;
         default:
            var10000 = Blocks.POTTED_CACTUS.defaultBlockState();
      }

      return var10000;
   }

   private static BlockState randomPottedNetherThing(RandomSource random) {
      BlockState var10000;
      switch (random.nextInt(7)) {
         case 0:
            var10000 = Blocks.POTTED_WITHER_ROSE.defaultBlockState();
            break;
         case 1:
            var10000 = Blocks.POTTED_RED_MUSHROOM.defaultBlockState();
            break;
         case 2:
            var10000 = Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState();
            break;
         case 3:
            var10000 = Blocks.POTTED_CRIMSON_FUNGUS.defaultBlockState();
            break;
         case 4:
            var10000 = Blocks.POTTED_WARPED_FUNGUS.defaultBlockState();
            break;
         case 5:
            var10000 = Blocks.POTTED_CRIMSON_ROOTS.defaultBlockState();
            break;
         default:
            var10000 = Blocks.POTTED_WARPED_ROOTS.defaultBlockState();
      }

      return var10000;
   }

   private static BlockState randomPottedEndThing(RandomSource random) {
      BlockState var10000;
      switch (random.nextInt(5)) {
         case 0:
            var10000 = Blocks.POTTED_WITHER_ROSE.defaultBlockState();
            break;
         case 1:
            var10000 = Blocks.POTTED_ALLIUM.defaultBlockState();
            break;
         case 2:
            var10000 = Blocks.POTTED_AZURE_BLUET.defaultBlockState();
            break;
         case 3:
            var10000 = Blocks.POTTED_OXEYE_DAISY.defaultBlockState();
            break;
         default:
            var10000 = Blocks.POTTED_LILY_OF_THE_VALLEY.defaultBlockState();
      }

      return var10000;
   }
}
