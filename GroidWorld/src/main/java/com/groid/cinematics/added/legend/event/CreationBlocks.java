package com.groid.cinematics.added.legend.event;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class CreationBlocks extends SavedData {
   private static final String NAME = "legendarybosses_creation";
   private static final int FLAGS = 18;
   private static final int MAX_PER_LEVEL = 20000;
   private final Map<BlockPos, CreationBlocks.Entry> entries = new LinkedHashMap();

   public static CreationBlocks get(ServerLevel level) {
      return (CreationBlocks)level.getDataStorage().computeIfAbsent(CreationBlocks::load, CreationBlocks::new, "legendarybosses_creation");
   }

   public static boolean place(ServerLevel level, BlockPos pos, BlockState state, int ticks, UUID owner, boolean replaceSolid, boolean ignoreEntities) {
      CreationBlocks data = get(level);
      if (data.entries.size() < 20000 && level.isLoaded(pos) && !level.isOutsideBuildHeight(pos)) {
         BlockPos key = pos.immutable();
         CreationBlocks.Entry existing = (CreationBlocks.Entry)data.entries.get(key);
         BlockState current = level.getBlockState(pos);
         if (existing != null) {
            level.setBlock(pos, state, 18);
            data.entries.put(key, new CreationBlocks.Entry(existing.original(), state, Math.max(existing.restoreAt(), level.getGameTime() + (long)ticks), existing.owner()));
            data.setDirty();
            return true;
         } else if (!current.hasBlockEntity() && current.getFluidState().isEmpty() && !(current.getDestroySpeed(level, pos) < 0.0F)) {
            if (!replaceSolid && !current.isAir() && !current.canBeReplaced()) {
               return false;
            } else {
               if (replaceSolid && !current.isAir()) {
                  BlockState above = level.getBlockState(pos.above());
                  if (above.getBlock() instanceof FallingBlock || above.hasBlockEntity()) {
                     return false;
                  }
               }

               if (!ignoreEntities && !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), (e) -> !e.isSpectator()).isEmpty()) {
                  return false;
               } else {
                  BlockState original = current.canBeReplaced() && !current.isAir() ? Blocks.AIR.defaultBlockState() : current;
                  level.setBlock(pos, state, 18);
                  data.entries.put(key, new CreationBlocks.Entry(original, state, level.getGameTime() + (long)ticks, owner));
                  data.setDirty();
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static @Nullable UUID owner(ServerLevel level, BlockPos pos) {
      CreationBlocks.Entry entry = (CreationBlocks.Entry)get(level).entries.get(pos);
      return entry == null ? null : entry.owner();
   }

   public static boolean isCreated(ServerLevel level, BlockPos pos) {
      return get(level).entries.containsKey(pos);
   }

   public static void restoreAll(ServerLevel level, UUID owner) {
      CreationBlocks data = get(level);
      Iterator<Map.Entry<BlockPos, CreationBlocks.Entry>> iterator = data.entries.entrySet().iterator();

      while(iterator.hasNext()) {
         Map.Entry<BlockPos, CreationBlocks.Entry> e = (Map.Entry)iterator.next();
         if (((CreationBlocks.Entry)e.getValue()).owner().equals(owner) && level.isLoaded((BlockPos)e.getKey())) {
            restore(level, (BlockPos)e.getKey(), (CreationBlocks.Entry)e.getValue());
            iterator.remove();
            data.setDirty();
         }
      }

   }

   public static void restore(ServerLevel level, Iterable<BlockPos> positions) {
      CreationBlocks data = get(level);

      for(BlockPos pos : positions) {
         CreationBlocks.Entry entry = (CreationBlocks.Entry)data.entries.get(pos);
         if (entry != null && level.isLoaded(pos)) {
            restore(level, pos, entry);
            data.entries.remove(pos);
            data.setDirty();
         }
      }

   }

   public static List<CreationBlocks.Taken> restoreSome(ServerLevel level, UUID owner, int max) {
      CreationBlocks data = get(level);
      List<CreationBlocks.Taken> done = new ArrayList();
      Iterator<Map.Entry<BlockPos, CreationBlocks.Entry>> iterator = data.entries.entrySet().iterator();

      while(iterator.hasNext() && done.size() < max) {
         Map.Entry<BlockPos, CreationBlocks.Entry> e = (Map.Entry)iterator.next();
         if (((CreationBlocks.Entry)e.getValue()).owner().equals(owner) && level.isLoaded((BlockPos)e.getKey())) {
            restore(level, (BlockPos)e.getKey(), (CreationBlocks.Entry)e.getValue());
            done.add(new CreationBlocks.Taken((BlockPos)e.getKey(), ((CreationBlocks.Entry)e.getValue()).placed()));
            iterator.remove();
            data.setDirty();
         }
      }

      return done;
   }

   private static void restore(ServerLevel level, BlockPos pos, CreationBlocks.Entry entry) {
      BlockState current = level.getBlockState(pos);
      if (current.is(entry.placed().getBlock()) || current.isAir()) {
         level.setBlock(pos, entry.original(), 18);
         if (!entry.original().isAir()) {
            for(LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos))) {
               entity.teleportTo(entity.getX(), (double)pos.getY() + 1.0D, entity.getZ());
            }
         }
      }

   }

   private void tick(ServerLevel level) {
      if (!this.entries.isEmpty()) {
         long now = level.getGameTime();
         Iterator<Map.Entry<BlockPos, CreationBlocks.Entry>> iterator = this.entries.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<BlockPos, CreationBlocks.Entry> e = (Map.Entry)iterator.next();
            if (now >= ((CreationBlocks.Entry)e.getValue()).restoreAt() && level.isLoaded((BlockPos)e.getKey())) {
               restore(level, (BlockPos)e.getKey(), (CreationBlocks.Entry)e.getValue());
               iterator.remove();
               this.setDirty();
            }
         }

      }
   }

   @SubscribeEvent
   public static void onLevelTick(TickEvent.LevelTickEvent event) {
      if (event.phase == Phase.END) {
         Level var2 = event.level;
         if (var2 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var2;
            get(level).tick(level);
         }
      }

   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      LevelAccessor _pm1 = event.getLevel();
      if (_pm1 instanceof ServerLevel level) {
         CreationBlocks data = get(level);
         CreationBlocks.Entry entry = (CreationBlocks.Entry)data.entries.remove(event.getPos());
         if (entry != null) {
            data.setDirty();
            event.setCanceled(true);
            level.levelEvent(2001, event.getPos(), Block.getId(event.getState()));
            level.setBlock(event.getPos(), entry.original(), 3);
         }
      }
   }

   @SubscribeEvent
   public static void onExplosion(ExplosionEvent.Detonate event) {
      Level _pm2 = event.getLevel();
      if (_pm2 instanceof ServerLevel level) {
         CreationBlocks data = get(level);
         if (!data.entries.isEmpty()) {
            event.getAffectedBlocks().removeIf(data.entries::containsKey);
         }
      }

   }

   @SubscribeEvent
   public static void onPiston(PistonEvent.Pre event) {
      LevelAccessor _pm3 = event.getLevel();
      if (_pm3 instanceof ServerLevel level) {
         if (event.getStructureHelper() != null) {
            CreationBlocks data = get(level);
            if (data.entries.isEmpty()) {
               return;
            }

            PistonStructureResolver helper = event.getStructureHelper();
            if (helper.resolve()) {
               for(BlockPos pos : helper.getToPush()) {
                  if (data.entries.containsKey(pos)) {
                     event.setCanceled(true);
                     return;
                  }
               }

               for(BlockPos pos : helper.getToDestroy()) {
                  if (data.entries.containsKey(pos)) {
                     event.setCanceled(true);
                     return;
                  }
               }
            }

            return;
         }
      }

   }

   @SubscribeEvent
   public static void onServerStopping(ServerStoppingEvent event) {
      for(ServerLevel level : event.getServer().getAllLevels()) {
         CreationBlocks data = get(level);
         Iterator<Map.Entry<BlockPos, CreationBlocks.Entry>> iterator = data.entries.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<BlockPos, CreationBlocks.Entry> e = (Map.Entry)iterator.next();
            if (level.isLoaded((BlockPos)e.getKey())) {
               restore(level, (BlockPos)e.getKey(), (CreationBlocks.Entry)e.getValue());
               iterator.remove();
               data.setDirty();
            }
         }
      }

   }

   public CompoundTag save(CompoundTag tag) {
      ListTag list = new ListTag();

      for(Map.Entry<BlockPos, CreationBlocks.Entry> e : this.entries.entrySet()) {
         CompoundTag c = new CompoundTag();
         c.put("Pos", NbtUtils.writeBlockPos((BlockPos)e.getKey()));
         c.put("Original", NbtUtils.writeBlockState(((CreationBlocks.Entry)e.getValue()).original()));
         c.put("Placed", NbtUtils.writeBlockState(((CreationBlocks.Entry)e.getValue()).placed()));
         c.putLong("RestoreAt", ((CreationBlocks.Entry)e.getValue()).restoreAt());
         c.putUUID("Owner", ((CreationBlocks.Entry)e.getValue()).owner());
         list.add(c);
      }

      tag.put("Entries", list);
      return tag;
   }

   private static CreationBlocks load(CompoundTag tag) {
      CreationBlocks data = new CreationBlocks();
      HolderLookup.RegistryLookup<Block> blocks = BuiltInRegistries.BLOCK.asLookup();
      ListTag list = tag.getList("Entries", 10);

      for(int i = 0; i < list.size(); ++i) {
         CompoundTag c = list.getCompound(i);
         data.entries.put(NbtUtils.readBlockPos(c.getCompound("Pos")), new CreationBlocks.Entry(NbtUtils.readBlockState(blocks, c.getCompound("Original")), NbtUtils.readBlockState(blocks, c.getCompound("Placed")), Math.min(c.getLong("RestoreAt"), 0L), c.getUUID("Owner")));
      }

      return data;
   }

   private static record Entry(BlockState original, BlockState placed, long restoreAt, UUID owner) {
   }

   public static record Taken(BlockPos pos, BlockState state) {
   }
}
