package com.groid.cinematics.added.morebosses.procedures;

import javax.annotation.Nullable;
import com.groid.cinematics.added.morebosses.entity.CopperMonstrosityEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber
public class MonstruosidadeQuebraBlocosProcedure {
   @SubscribeEvent
   public static void onEntityTick(LivingEvent.LivingTickEvent event) {
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      execute((Event)null, world, x, y, z, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity instanceof CopperMonstrosityEntity) {
            int horizontalRadiusSquare = 4;
            int verticalRadiusSquare = 4;
            int yIterationsSquare = verticalRadiusSquare;

            for(int i = -verticalRadiusSquare; i <= yIterationsSquare; ++i) {
               for(int xi = -horizontalRadiusSquare; xi <= horizontalRadiusSquare; ++xi) {
                  for(int zi = -horizontalRadiusSquare; zi <= horizontalRadiusSquare; ++zi) {
                     if (!(world.getBlockState(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi)).getBlock() instanceof LiquidBlock) && world.getBlockState(BlockPos.containing(x + (double)xi, y + 5.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 5.0D, z + (double)zi)) < 22.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 5.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 5.0D, z + (double)zi)) > 0.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 4.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 4.0D, z + (double)zi)) < 22.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 4.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 4.0D, z + (double)zi)) > 0.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 3.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 3.0D, z + (double)zi)) < 22.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 3.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 3.0D, z + (double)zi)) > 0.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 2.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 2.0D, z + (double)zi)) < 22.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 2.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 2.0D, z + (double)zi)) > 0.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 1.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 1.0D, z + (double)zi)) < 22.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y + 1.0D, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y + 1.0D, z + (double)zi)) > 0.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y, z + (double)zi)) < 22.0F && world.getBlockState(BlockPos.containing(x + (double)xi, y, z + (double)zi)).getDestroySpeed(world, BlockPos.containing(x + (double)xi, y, z + (double)zi)) > 0.0F) {
                        BlockPos _pos = BlockPos.containing(x + (double)xi, y + 2.0D, z + (double)zi);
                        Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), (BlockEntity)null);
                        world.destroyBlock(_pos, false);
                        _pos = BlockPos.containing(x + (double)xi, y + 3.0D, z + (double)zi);
                        Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), (BlockEntity)null);
                        world.destroyBlock(_pos, false);
                        _pos = BlockPos.containing(x + (double)xi, y + 1.0D, z + (double)zi);
                        Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), (BlockEntity)null);
                        world.destroyBlock(_pos, false);
                        _pos = BlockPos.containing(x + (double)xi, y + 4.0D, z + (double)zi);
                        Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), (BlockEntity)null);
                        world.destroyBlock(_pos, false);
                        _pos = BlockPos.containing(x + (double)xi, y + 5.0D, z + (double)zi);
                        Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), (BlockEntity)null);
                        world.destroyBlock(_pos, false);
                        _pos = BlockPos.containing(x + (double)xi, y, z + (double)zi);
                        Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), (BlockEntity)null);
                        world.destroyBlock(_pos, false);
                     }
                  }
               }
            }
         }

      }
   }
}
