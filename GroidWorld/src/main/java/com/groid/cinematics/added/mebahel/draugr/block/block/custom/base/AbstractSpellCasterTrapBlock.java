package com.groid.cinematics.added.mebahel.draugr.block.block.custom.base;

import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractSpellCasterTrapBlock extends HorizontalDirectionalBlock implements EntityBlock {
   public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
   public static final BooleanProperty PLAYER_OWNED = BooleanProperty.create("player_owned");
   public static final IntegerProperty GEM_TYPE = IntegerProperty.create("gem_type", 0, 4);
   public static final BooleanProperty GEM_DEPLETED = BooleanProperty.create("gem_depleted");
   protected static final VoxelShape PEDESTAL_SHAPE = Shapes.or(Block.box(4.0D, 0.0D, 4.0D, 12.0D, 4.0D, 12.0D), new VoxelShape[]{Block.box(5.575D, 3.0D, 5.575D, 10.425D, 11.0D, 10.425D), Block.box(4.0D, 10.75D, 4.0D, 12.0D, 14.75D, 12.0D), Block.box(4.75D, 14.75D, 4.75D, 11.25D, 15.75D, 11.25D)});
   protected static final double CRYSTAL_MIN_X = 7.1D;
   protected static final double CRYSTAL_MIN_Y = 16.4D;
   protected static final double CRYSTAL_MIN_Z = 7.1D;
   protected static final double CRYSTAL_MAX_X = 8.9D;
   protected static final double CRYSTAL_MAX_Y = 22.0D;
   protected static final double CRYSTAL_MAX_Z = 8.9D;
   protected static final VoxelShape CRYSTAL_SHAPE = Block.box(7.1D, 16.4D, 7.1D, 8.9D, 22.0D, 8.9D);
   protected static final VoxelShape ACTIVE_SHAPE = Shapes.or(PEDESTAL_SHAPE, CRYSTAL_SHAPE);
   private final boolean defaultPlayerOwned;

   protected AbstractSpellCasterTrapBlock(BlockBehaviour.Properties settings, boolean defaultPlayerOwned) {
      super(settings.noOcclusion());
      this.defaultPlayerOwned = defaultPlayerOwned;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(ACTIVE, true)).setValue(PLAYER_OWNED, defaultPlayerOwned)).setValue(GEM_TYPE, 0)).setValue(GEM_DEPLETED, false));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, ACTIVE, PLAYER_OWNED, GEM_TYPE, GEM_DEPLETED});
   }

   public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())).setValue(ACTIVE, true)).setValue(PLAYER_OWNED, this.defaultPlayerOwned)).setValue(GEM_TYPE, 0)).setValue(GEM_DEPLETED, false);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   private boolean shouldShowCrystal(BlockState state) {
      if (!state.getValue(ACTIVE)) {
         return false;
      } else if (!state.getValue(PLAYER_OWNED)) {
         return true;
      } else {
         return state.getValue(GEM_TYPE) != 0 && !state.getValue(GEM_DEPLETED);
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.shouldShowCrystal(state) ? ACTIVE_SHAPE : PEDESTAL_SHAPE;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.shouldShowCrystal(state) ? ACTIVE_SHAPE : PEDESTAL_SHAPE;
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter world, BlockPos pos) {
      return this.shouldShowCrystal(state) ? ACTIVE_SHAPE : PEDESTAL_SHAPE;
   }

   public void onProjectileHit(Level world, BlockState state, BlockHitResult hit, Projectile projectile) {
      super.onProjectileHit(world, state, hit, projectile);
      if (!world.isClientSide && state.getValue(ACTIVE)) {
         BlockEntity blockEntity = world.getBlockEntity(hit.getBlockPos());
         if (blockEntity instanceof AbstractSpellCasterTrapBlockEntity) {
            AbstractSpellCasterTrapBlockEntity trap = (AbstractSpellCasterTrapBlockEntity)blockEntity;
            if (!trap.isBroken() && trap.canCrystalBeBrokenByProjectile() && this.isCrystalHit(hit)) {
               trap.breakCrystal();
               if (world instanceof ServerLevel) {
                  projectile.discard();
               }

            }
         }
      }
   }

   protected boolean isCrystalHit(BlockHitResult hit) {
      BlockPos pos = hit.getBlockPos();
      double localX = (hit.getLocation().x - (double)pos.getX()) * 16.0D;
      double localY = (hit.getLocation().y - (double)pos.getY()) * 16.0D;
      double localZ = (hit.getLocation().z - (double)pos.getZ()) * 16.0D;
      return localX >= 7.1D && localX <= 8.9D && localY >= 16.4D && localY <= 22.0D && localZ >= 7.1D && localZ <= 8.9D;
   }

   public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (world.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockEntity blockEntity = world.getBlockEntity(pos);
         if (blockEntity instanceof AbstractSpellCasterTrapBlockEntity) {
            AbstractSpellCasterTrapBlockEntity trap = (AbstractSpellCasterTrapBlockEntity)blockEntity;
            if (trap.hasTrapInventory()) {
               player.openMenu(trap);
               return InteractionResult.CONSUME;
            } else {
               trap.onUseServer(player);
               return InteractionResult.CONSUME;
            }
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      if (state.is(newState.getBlock())) {
         super.onRemove(state, world, pos, newState, moved);
      } else {
         BlockEntity blockEntity = world.getBlockEntity(pos);
         if (blockEntity instanceof AbstractSpellCasterTrapBlockEntity) {
            AbstractSpellCasterTrapBlockEntity trap = (AbstractSpellCasterTrapBlockEntity)blockEntity;
            if (!world.isClientSide && trap.hasTrapInventory()) {
               ItemStack gem = trap.getItem(0);
               if (!gem.isEmpty()) {
                  Containers.dropItemStack(world, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), gem.copy());
                  trap.setItem(0, ItemStack.EMPTY);
               }
            }

            world.updateNeighbourForOutputSignal(pos, this);
         }

         super.onRemove(state, world, pos, newState, moved);
      }
   }

   public void spawnAfterBreak(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean dropExperience) {
      super.spawnAfterBreak(state, world, pos, tool, dropExperience);
      if (dropExperience && !state.getValue(PLAYER_OWNED)) {
         this.popExperience(world, pos, world.random.nextIntBetweenInclusive(7, 14));
      }
   }

   protected abstract BlockEntityType<? extends AbstractSpellCasterTrapBlockEntity> getTrapBlockEntityType();
}
