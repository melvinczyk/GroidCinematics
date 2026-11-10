package com.groid.cinematics.added.soulslike.cinder;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.common.ForgeSpawnEggItem;

public class FacingSpawnEggItem extends ForgeSpawnEggItem {
   public FacingSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor) {
      super(type, backgroundColor, highlightColor, new Item.Properties());
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      if (!(level instanceof ServerLevel serverLevel)) {
         return InteractionResult.SUCCESS;
      } else {
         ItemStack stack = context.getItemInHand();
         BlockPos clicked = context.getClickedPos();
         Direction direction = context.getClickedFace();
         BlockState state = level.getBlockState(clicked);
         BlockEntity spawned = level.getBlockEntity(clicked);
         if (spawned instanceof SpawnerBlockEntity spawner) {
            spawner.getSpawner().setEntityId(this.getType(stack.getTag()), level, level.getRandom(), clicked);
            level.sendBlockUpdated(clicked, state, state, 3);
            level.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, clicked);
            stack.shrink(1);
            return InteractionResult.CONSUME;
         } else {
            BlockPos spawnAt = state.getCollisionShape(level, clicked).isEmpty() ? clicked : clicked.relative(direction);
            Entity spawned2 = this.getType(stack.getTag()).spawn(serverLevel, stack, context.getPlayer(), spawnAt, MobSpawnType.SPAWN_EGG, true, !Objects.equals(clicked, spawnAt) && direction == Direction.UP);
            if (spawned2 != null) {
               facePlayerHorizontally(spawned2, context.getPlayer());
               stack.shrink(1);
               level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, clicked);
            }

            return InteractionResult.CONSUME;
         }
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      BlockHitResult hit = getPlayerPOVHitResult(level, player, Fluid.SOURCE_ONLY);
      if (hit.getType() != Type.BLOCK) {
         return InteractionResultHolder.pass(stack);
      } else if (level instanceof ServerLevel) {
         ServerLevel serverLevel = (ServerLevel)level;
         BlockPos pos = hit.getBlockPos();
         if (!(level.getBlockState(pos).getBlock() instanceof LiquidBlock)) {
            return InteractionResultHolder.pass(stack);
         } else if (level.mayInteract(player, pos) && player.mayUseItemAt(pos, hit.getDirection(), stack)) {
            Entity spawned = this.getType(stack.getTag()).spawn(serverLevel, stack, player, pos, MobSpawnType.SPAWN_EGG, false, false);
            if (spawned == null) {
               return InteractionResultHolder.pass(stack);
            } else {
               facePlayerHorizontally(spawned, player);
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               player.awardStat(Stats.ITEM_USED.get(this));
               level.gameEvent(player, GameEvent.ENTITY_PLACE, spawned.position());
               return InteractionResultHolder.consume(stack);
            }
         } else {
            return InteractionResultHolder.fail(stack);
         }
      } else {
         return InteractionResultHolder.success(stack);
      }
   }

   public static void facePlayerHorizontally(Entity entity, Player player) {
      if (player != null) {
         double dx = player.getX() - entity.getX();
         double dz = player.getZ() - entity.getZ();
         if (!(dx * dx + dz * dz < 1.0E-8D)) {
            float yaw = (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
            entity.setYRot(yaw);
            entity.setXRot(0.0F);
            if (entity instanceof Mob) {
               Mob mob = (Mob)entity;
               mob.setYHeadRot(yaw);
               mob.setYBodyRot(yaw);
            }

            entity.setOldPosAndRot();
         }
      }
   }
}
