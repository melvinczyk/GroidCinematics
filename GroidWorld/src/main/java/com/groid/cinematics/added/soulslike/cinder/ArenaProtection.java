package com.groid.cinematics.added.soulslike.cinder;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public final class ArenaProtection {
   private static final int RADIUS = 40;
   private static final int BELOW = 3;
   private static final int ABOVE = 30;
   private static final int MAX_BLOCKS = 400000;
   private static final int RETRY_TICKS = 200;
   private static final Map<Marker, ArenaProtection.Interior> INTERIORS = new WeakHashMap();

   private ArenaProtection() {
   }

   private static boolean tree(Marker center) {
      return center.getTags().contains("nightlord_spawn");
   }

   private static BlockPos origin(Marker center) {
      return tree(center) ? center.blockPosition().below(20) : center.blockPosition();
   }

   private static int radius(Marker center) {
      return tree(center) ? 55 : 40;
   }

   private static ResourceKey<Structure> structure(Marker center) {
      String name = tree(center) ? "tree_of_light" : (center.getTags().contains("soc_arena_center") ? "kiln_of_the_first_flame" : "catacombs_of_carthus");
      return ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("groidcinematics", "cinder/" + name));
   }

   private static ArenaProtection.Interior interior(Marker center) {
      ArenaProtection.Interior known = (ArenaProtection.Interior)INTERIORS.get(center);
      long now = center.level().getGameTime();
      if (known == null || !known.complete() && now - known.computedAt() >= 200L) {
         ArenaProtection.Interior fresh = fill((ServerLevel)center.level(), center);
         INTERIORS.put(center, fresh);
         return fresh;
      } else {
         return known;
      }
   }

   private static ArenaProtection.Interior fill(ServerLevel level, Marker center) {
      long now = level.getGameTime();
      Structure structure = (Structure)level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(structure(center));
      BlockPos origin = origin(center);
      int radius = radius(center);
      StructureStart start = structure == null ? null : level.structureManager().getStructureAt(origin, structure);
      if (start != null && start.isValid()) {
         List<BoundingBox> pieces = start.getPieces().stream().map(StructurePiece::getBoundingBox).toList();
         LongOpenHashSet space = new LongOpenHashSet();
         ArrayDeque<BlockPos> queue = new ArrayDeque();

         for(int up = 0; up <= 2; ++up) {
            BlockPos p = origin.above(up);
            if (passable(level, p)) {
               space.add(p.asLong());
               queue.add(p);
               break;
            }
         }

         boolean complete = true;

         while(!queue.isEmpty()) {
            BlockPos pos = (BlockPos)queue.poll();

            for(Direction d : Direction.values()) {
               BlockPos n = pos.relative(d);
               if (!space.contains(n.asLong())) {
                  int dx = n.getX() - origin.getX();
                  int dz = n.getZ() - origin.getZ();
                  int dy = n.getY() - origin.getY();
                  if (dy >= -3 && dy <= 30 && dx * dx + dz * dz <= radius * radius && !pieces.stream().noneMatch((b) -> b.isInside(n))) {
                     if (!level.isLoaded(n)) {
                        complete = false;
                     } else if (passable(level, n)) {
                        space.add(n.asLong());
                        if (space.size() >= 400000) {
                           return new ArenaProtection.Interior(space, false, now);
                        }

                        queue.add(n);
                     }
                  }
               }
            }
         }

         return new ArenaProtection.Interior(space, complete, now);
      } else {
         return new ArenaProtection.Interior(new LongOpenHashSet(), false, now);
      }
   }

   private static boolean passable(ServerLevel level, BlockPos pos) {
      return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
   }

   private static boolean inside(ServerLevel level, BlockPos pos) {
      for(Marker center : CinderArenas.centers()) {
         if (center.level() == level && !(origin(center).distSqr(pos) > (double)(radius(center) + 30) * (double)(radius(center) + 30)) && interior(center).space().contains(pos.asLong())) {
            return true;
         }
      }

      return false;
   }

   private static boolean insideOrWall(ServerLevel level, BlockPos pos) {
      if (inside(level, pos)) {
         return true;
      } else {
         for(Direction d : Direction.values()) {
            if (inside(level, pos.relative(d))) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean exempt(Player player) {
      return player.isCreative() || player.isSpectator();
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      Entity level = event.getEntity();
      if (level instanceof Player player) {
         if (!exempt(player)) {
            LevelAccessor var3 = event.getLevel();
            if (var3 instanceof ServerLevel) {
               ServerLevel level2 = (ServerLevel)var3;
               if (inside(level2, event.getPos())) {
                  event.setCanceled(true);
               }
            }

            return;
         }
      }

   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      Player player = event.getPlayer();
      if (player != null && !exempt(player) && !(event.getState().getBlock() instanceof BaseFireBlock)) {
         LevelAccessor var3 = event.getLevel();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            if (inside(level, event.getPos()) || insideOrWall(level, event.getPos()) && inside(level, player.blockPosition())) {
               event.setCanceled(true);
            }

         }
      }
   }

   @SubscribeEvent
   public static void onBucket(PlayerInteractEvent.RightClickItem event) {
      if (bucketBlocked(event.getEntity(), event.getItemStack())) {
         event.setCancellationResult(InteractionResult.FAIL);
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onBucketBlock(PlayerInteractEvent.RightClickBlock event) {
      if (bucketBlocked(event.getEntity(), event.getItemStack())) {
         event.setCancellationResult(InteractionResult.FAIL);
         event.setCanceled(true);
      }

   }

   private static boolean bucketBlocked(Player player, ItemStack stack) {
      if (!exempt(player) && stack.getItem() instanceof BucketItem) {
         Level var3 = player.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            if (inside(level, player.blockPosition())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static record Interior(LongOpenHashSet space, boolean complete, long computedAt) {
   }
}
