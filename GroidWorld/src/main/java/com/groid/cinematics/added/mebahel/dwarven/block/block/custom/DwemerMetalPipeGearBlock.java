package com.groid.cinematics.added.mebahel.dwarven.block.block.custom;

import java.lang.reflect.Method;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerMetalPipeGearBlockEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import com.groid.cinematics.added.mebahel.dwarven.util.ClientSoundBridge;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityTicker;

public class DwemerMetalPipeGearBlock extends DirectionalBlock implements EntityBlock {
   private static boolean started = false;

   public DwemerMetalPipeGearBlock(BlockBehaviour.Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DwemerMetalPipeGearBlockEntity(pos, state);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      Direction facing = (Direction)state.getValue(BlockStateProperties.FACING);
      VoxelShape var10000;
      switch (facing) {
         case NORTH:
         case SOUTH:
            var10000 = Shapes.box(0.125D, 0.125D, 0.0D, 0.875D, 0.875D, 1.0D);
            break;
         case WEST:
         case EAST:
            var10000 = Shapes.box(0.0D, 0.125D, 0.125D, 1.0D, 0.875D, 0.875D);
            break;
         case UP:
         case DOWN:
            var10000 = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 1.0D, 0.875D);
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      return world.isClientSide && type == ModBlockEntities.DWARVEN_METAL_PIPE_GEAR ? (w, pos, st, be) -> {
         if (be instanceof DwemerMetalPipeGearBlockEntity gearBe) {
            DwemerMetalPipeGearBlockEntity.clientTick(w, pos, st, gearBe);
         }

      } : null;
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      if (world.isClientSide && state.getBlock() != newState.getBlock()) {
         ClientSoundBridge.stopLoopingBlockSound(world.dimension(), pos);
      }

      super.onRemove(state, world, pos, newState, moved);
   }

   private static void invokeClientStartSound(BlockPos pos) {
      if (!started) {
         started = true;

         try {
            Class<?> clazz = Class.forName("mebahelcreaturesdwarven.client.sound.DwemerLoopingBlockSounds");
            Method m = clazz.getMethod("start", BlockPos.class, ResourceLocation.class, Float.TYPE, Float.TYPE);
            m.invoke((Object)null, pos, ModSounds.DWARVEN_GEAR_MULTIPLE.getLocation(), 0.3F, 1.15F);
         } catch (Throwable var3) {
         }

      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.rotate(state, mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
