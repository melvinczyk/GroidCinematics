package com.groid.cinematics.added.mebahel.dwarven.block.block.custom;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerSpiderBlockEntity;
import com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import com.groid.cinematics.added.mebahel.dwarven.item.ModItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

public class DwemerSpiderBlock extends DirectionalBlock implements EntityBlock {
   public static final IntegerProperty STATE = IntegerProperty.create("state", 0, 2);
   public static final DirectionProperty FACING = BlockStateProperties.FACING;

   public DwemerSpiderBlock(BlockBehaviour.Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(STATE, 0));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, STATE});
   }

   public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (world.isClientSide) {
         world.playSound(player, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 0.5F, 1.0F);
         return InteractionResult.SUCCESS;
      } else {
         int currentState = state.getValue(STATE);
         RandomSource random = world.getRandom();
         if (currentState == 0 && random.nextInt(3) == 0) {
            world.destroyBlock(pos, false);
            DwemerSpiderEntity spider = (DwemerSpiderEntity)ModEntities.DWARVEN_SPIDER.create(world);
            if (spider != null) {
               Direction facing = (Direction)state.getValue(FACING);
               float var20;
               switch (facing) {
                  case NORTH:
                     var20 = 180.0F;
                     break;
                  case SOUTH:
                     var20 = 0.0F;
                     break;
                  case WEST:
                     var20 = 90.0F;
                     break;
                  case EAST:
                     var20 = -90.0F;
                     break;
                  default:
                     var20 = 0.0F;
               }

               float yaw = var20;
               double x = (double)pos.getX() + 0.5D;
               double y = (double)pos.getY();
               double z = (double)pos.getZ() + 0.5D;
               spider.moveTo(x, y, z, yaw, 0.0F);
               spider.setYRot(yaw);
               spider.setYHeadRot(yaw);
               spider.setYBodyRot(yaw);
               spider.yRotO = yaw;
               spider.yBodyRotO = yaw;
               spider.yHeadRotO = yaw;
               world.addFreshEntity(spider);
            }

            return InteractionResult.CONSUME;
         } else {
            int roll = random.nextInt(9);
            ItemStack var10000;
            switch (roll) {
               case 0:
                  var10000 = new ItemStack(Items.RAW_IRON);
                  break;
               case 1:
                  var10000 = new ItemStack(Items.RAW_GOLD);
                  break;
               case 2:
                  var10000 = new ItemStack(Items.DIAMOND);
                  break;
               case 3:
                  var10000 = new ItemStack(Items.EMERALD);
                  break;
               default:
                  var10000 = new ItemStack(ModItems.DWEMER_METAL_SCRAP);
            }

            ItemStack drop = var10000;
            popResource(world, pos, drop);
            if (currentState < 2) {
               world.setBlock(pos, (BlockState)state.setValue(STATE, currentState + 1), 3);
            } else {
               world.destroyBlock(pos, false);
            }

            return InteractionResult.CONSUME;
         }
      }
   }

   public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DwemerSpiderBlockEntity(pos, state);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction direction = ctx.getHorizontalDirection().getOpposite();
      return (BlockState)this.defaultBlockState().setValue(FACING, direction);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.rotate(state, mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
