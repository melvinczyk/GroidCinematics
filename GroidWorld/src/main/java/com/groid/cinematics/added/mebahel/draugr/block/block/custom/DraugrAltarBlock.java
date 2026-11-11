package com.groid.cinematics.added.mebahel.draugr.block.block.custom;

import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrAltarBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.item.ModItems;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

public class DraugrAltarBlock extends HorizontalDirectionalBlock implements EntityBlock {
   private static final VoxelShape NORMAL_SHAPE = Shapes.or(Block.box(0.0D, 0.0D, 0.0D, 16.0D, 5.0D, 16.0D), new VoxelShape[]{Block.box(2.0D, 0.0D, 2.0D, 14.0D, 8.1D, 14.0D), Block.box(0.0D, 7.75D, 0.0D, 16.0D, 12.75D, 16.0D)});
   private static final VoxelShape UNLOCKED_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 9.75D, 16.0D);

   public DraugrAltarBlock(BlockBehaviour.Properties settings) {
      super(settings.noOcclusion());
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DraugrAltarBlockEntity(pos, state);
   }

   public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (world.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockEntity blockEntity = world.getBlockEntity(pos);
         if (blockEntity instanceof DraugrAltarBlockEntity) {
            DraugrAltarBlockEntity altarBlockEntity = (DraugrAltarBlockEntity)blockEntity;
            if (altarBlockEntity.isUnlocked()) {
               player.displayClientMessage(Component.translatable("block.mebahelcreaturesdraugr.draugr_altar_unlocked"), true);
               return InteractionResult.SUCCESS;
            } else if (altarBlockEntity.isUnlocking()) {
               player.displayClientMessage(Component.translatable("block.mebahelcreaturesdraugr.draugr_altar_unlocking"), true);
               return InteractionResult.SUCCESS;
            } else {
               ItemStack heldItem = player.getItemInHand(hand);
               if (heldItem.is(ModItems.GOLDEN_CLAW)) {
                  if (!player.isCreative()) {
                     heldItem.shrink(1);
                  }

                  altarBlockEntity.startUnlock(player);
                  world.playSound((Player)null, pos, ModSounds.RUIN_PUZZLE_CLAW, SoundSource.BLOCKS, 0.5F, 1.0F);
                  return InteractionResult.CONSUME;
               } else {
                  player.displayClientMessage(Component.translatable("block.mebahelcreaturesdraugr.draugr_altar.requires_golden_claw"), true);
                  return InteractionResult.PASS;
               }
            }
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.useUnlockedShape(world, pos) ? UNLOCKED_SHAPE : NORMAL_SHAPE;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.useUnlockedShape(world, pos) ? UNLOCKED_SHAPE : NORMAL_SHAPE;
   }

   private boolean useUnlockedShape(BlockGetter world, BlockPos pos) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity instanceof DraugrAltarBlockEntity altarBlockEntity) {
         if (altarBlockEntity.isUnlocking() || altarBlockEntity.isUnlocked()) {
            return true;
         }
      }

      return false;
   }
}
