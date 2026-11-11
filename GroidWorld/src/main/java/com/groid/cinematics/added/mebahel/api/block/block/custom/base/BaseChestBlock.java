package com.groid.cinematics.added.mebahel.api.block.block.custom.base;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import com.groid.cinematics.added.mebahel.api.block.entity.base.BaseChestBlockEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import org.jetbrains.annotations.Nullable;

public class BaseChestBlock extends ChestBlock {
   private final Supplier<BlockEntityType<? extends BaseChestBlockEntity>> beType;
   private final BiFunction<BlockPos, BlockState, ? extends BaseChestBlockEntity> factory;

   public BaseChestBlock(BlockBehaviour.Properties settings, Supplier<BlockEntityType<? extends BaseChestBlockEntity>> beType, BiFunction<BlockPos, BlockState, ? extends BaseChestBlockEntity> factory) {
      super(settings, () -> (BlockEntityType)beType.get());
      this.beType = beType;
      this.factory = factory;
   }

   protected boolean isMultiplayerEnabled() {
      return true;
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction direction = ctx.getHorizontalDirection().getOpposite();
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, direction)).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
   }

   public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return (BlockEntity)this.factory.apply(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      if (type != this.beType.get()) {
         return null;
      } else {
         return world.isClientSide ? (w, p, s, be) -> ((BaseChestBlockEntity)be).clientTick() : (w, p, s, be) -> ((BaseChestBlockEntity)be).serverTick();
      }
   }

   public @Nullable MenuProvider getMenuProvider(BlockState state, Level world, BlockPos pos) {
      return null;
   }

   public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (world.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         BlockEntity be = world.getBlockEntity(pos);
         if (be instanceof BaseChestBlockEntity) {
            BaseChestBlockEntity chestEntity = (BaseChestBlockEntity)be;
            if (!this.isMultiplayerEnabled()) {
               try {
                  chestEntity.unpackLootTable(player);
                  chestEntity.setChanged();
               } catch (Throwable var10) {
                  System.err.println("[ChestLoot] checkLootInteraction failed at " + String.valueOf(pos) + " : " + String.valueOf(var10));
                  var10.printStackTrace();
               }
            } else {
               chestEntity.handlePlayerLoot(player);
            }

            player.openMenu(chestEntity);
            player.awardStat(this.getOpenChestStat());
            PiglinAi.angerNearbyPiglins(player, true);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.FAIL;
         }
      }
   }

   public void playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
      BlockEntity be = world.getBlockEntity(pos);
      if (be instanceof BaseChestBlockEntity chestEntity) {
         NonNullList itemsToDrop = NonNullList.withSize(chestEntity.getContainerSize(), ItemStack.EMPTY);

         try {
            if (!this.isMultiplayerEnabled()) {
               itemsToDrop = chestEntity.getInternalInventory();
            } else if (chestEntity.isSharedChest()) {
               itemsToDrop = chestEntity.getInternalInventory();
            } else if (player != null && chestEntity.personalLoots.containsKey(player.getUUID())) {
               itemsToDrop = (NonNullList)chestEntity.personalLoots.get(player.getUUID());
            } else if (!chestEntity.personalLoots.isEmpty()) {
               List<NonNullList<ItemStack>> allLoots = new ArrayList(chestEntity.personalLoots.values());
               itemsToDrop = (NonNullList)allLoots.get(world.random.nextInt(allLoots.size()));
            } else if (chestEntity.hasLootTable() && player != null) {
               chestEntity.handlePlayerLoot(player);
               NonNullList<ItemStack> pLoot = (NonNullList)chestEntity.personalLoots.get(player.getUUID());
               itemsToDrop = pLoot != null ? pLoot : chestEntity.getInternalInventory();
            } else {
               itemsToDrop = chestEntity.getInternalInventory();
            }
         } catch (Exception var10) {
            System.err.println("[LootChest] Error choosing drop inventory: " + var10.getMessage());
            var10.printStackTrace();
            itemsToDrop = NonNullList.withSize(chestEntity.getContainerSize(), ItemStack.EMPTY);
         }

         if (itemsToDrop != null) {
            for(ItemStack stack : itemsToDrop) {
               if (!stack.isEmpty()) {
                  popResource(world, pos, stack);
               }
            }
         }

         super.playerWillDestroy(world, pos, state, player);
      } else {
         super.playerWillDestroy(world, pos, state, player);
      }
   }
}
