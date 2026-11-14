package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.block.MoltenFloorBlock;
import com.groid.cinematics.added.legend.LbBlocks;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class BlackBoneCrater extends SavedData {
   public static final int FLOOR_RADIUS = 48;
   private static final int RIM_RADIUS = 80;
   private static final int CREST_RADIUS = 72;
   private static final int CREST_HEIGHT = 22;
   private static final int CLEAR_HEIGHT = 30;
   private static final int FILL_DEPTH = 16;
   private static final int SETTLE_RADIUS = 12;
   private static final int SETTLE_SPAN = 8;
   private static final double RINGS_PER_TICK = 1.5D;
   private static final long BUDGET_NANOS = 12000000L;
   private static final int RETRY_TICKS = 100;
   private static final int LIFT_INTERVAL = 4;
   private static final int SEAMS = 44;
   private static final int SPIRES = 16;
   private static final int FIRE_CHANCE = 160;
   private static final int RIDGE_GRACE = 30;
   private static final int RIDGE_PULSE = 20;
   private static final int RIDGE_TICKS = 40;
   private static final int RIDGE_LEVEL = 4;
   private static final String NAME = "legendarybosses_blackbone_crater";
   private static final int FLAGS = 18;
   private static final Block[] GROUND = new Block[]{Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE, Blocks.BASALT, Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE};
   private static final int[][] COLUMNS = columns();
   private final Map<UUID, BlackBoneCrater.Site> sites = new LinkedHashMap();

   private static int[][] columns() {
      List<int[]> out = new ArrayList();

      for(int dx = -80; dx <= 80; ++dx) {
         for(int dz = -80; dz <= 80; ++dz) {
            if (dx * dx + dz * dz <= 6400) {
               out.add(new int[]{dx, dz});
            }
         }
      }

      out.sort(Comparator.comparingInt((c) -> c[0] * c[0] + c[1] * c[1]));
      return (int[][])out.toArray(new int[0][]);
   }

   public static BlackBoneCrater get(ServerLevel level) {
      return (BlackBoneCrater)level.getDataStorage().computeIfAbsent(BlackBoneCrater::load, BlackBoneCrater::new, "legendarybosses_blackbone_crater");
   }

   public static boolean raise(ServerLevel level, UUID owner, BlockPos floor) {
      BlackBoneCrater data = get(level);
      BlockPos settled = settle(level, floor);
      if (settled.getY() > level.getMinBuildHeight() + 1 && !level.isOutsideBuildHeight(settled)) {
         double near = 28224.0D;
         data.sites.values().removeIf((sitex) -> sitex.stage == BlackBoneCrater.Stage.FALLING && sitex.center.distSqr(settled) < near && sitex.finish(level));

         for(BlackBoneCrater.Site site : data.sites.values()) {
            if (site.center.distSqr(settled) < near) {
               return false;
            }
         }

         BlackBoneCrater.Site site = new BlackBoneCrater.Site(owner, settled.immutable(), level.getGameTime());
         data.sites.put(owner, site);
         site.rise(level, 5.0D);
         data.setDirty();
         return true;
      } else {
         return false;
      }
   }

   private static BlockPos settle(ServerLevel level, BlockPos settled) {
      IntArrayList heights = new IntArrayList();
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

      for(int ring = 0; ring <= 12; ring += 3) {
         int points = ring == 0 ? 1 : ring * 2;

         for(int i = 0; i < points; ++i) {
            double a = (Math.PI * 2D) * (double)i / (double)points;
            int x = settled.getX() + Mth.floor(Math.cos(a) * (double)ring + 0.5D);
            int z = settled.getZ() + Mth.floor(Math.sin(a) * (double)ring + 0.5D);
            if (level.hasChunkAt(cursor.set(x, settled.getY(), z))) {
               boolean open = false;

               for(int y = settled.getY() + 8; y >= settled.getY() - 8 && y > level.getMinBuildHeight(); --y) {
                  boolean solid = !level.getBlockState(cursor.set(x, y, z)).getCollisionShape(level, cursor).isEmpty();
                  if (solid && open) {
                     heights.add(y);
                     break;
                  }

                  open = !solid;
               }
            }
         }
      }

      if (heights.size() < 4) {
         return settled;
      } else {
         int[] sorted = heights.toIntArray();
         Arrays.sort(sorted);
         return new BlockPos(settled.getX(), sorted[sorted.length / 2], settled.getZ());
      }
   }

   public static void fall(ServerLevel level, UUID owner) {
      BlackBoneCrater data = get(level);
      BlackBoneCrater.Site site = (BlackBoneCrater.Site)data.sites.get(owner);
      if (site != null && site.stage != BlackBoneCrater.Stage.FALLING) {
         site.startFalling();
         data.setDirty();
      }

   }

   public static boolean exists(ServerLevel level, UUID owner) {
      return get(level).sites.containsKey(owner);
   }

   public static @Nullable Vec3 center(ServerLevel level, UUID owner) {
      BlackBoneCrater.Site site = (BlackBoneCrater.Site)get(level).sites.get(owner);
      return site != null && site.stage != BlackBoneCrater.Stage.FALLING ? new Vec3((double)site.center.getX() + 0.5D, (double)site.center.getY() + 1.0D, (double)site.center.getZ() + 0.5D) : null;
   }

   public static @Nullable Vec3 arenaAround(ServerLevel level, Vec3 pos) {
      double reach = 84.0D;

      for(BlackBoneCrater.Site site : get(level).sites.values()) {
         if (site.stage != BlackBoneCrater.Stage.FALLING) {
            double dx = pos.x - ((double)site.center.getX() + 0.5D);
            double dz = pos.z - ((double)site.center.getZ() + 0.5D);
            double dy = pos.y - ((double)site.center.getY() + 1.0D);
            if (dx * dx + dz * dz <= reach * reach && dy >= -24.0D && dy <= 42.0D) {
               return new Vec3((double)site.center.getX() + 0.5D, (double)site.center.getY() + 1.0D, (double)site.center.getZ() + 0.5D);
            }
         }
      }

      return null;
   }

   private void tick(ServerLevel level) {
      if (!this.sites.isEmpty()) {
         List<UUID> finished = null;

         for(BlackBoneCrater.Site site : this.sites.values()) {
            switch (site.stage) {
               case RISING:
                  site.rise(level, 1.5D);
                  this.setDirty();
                  break;
               case FALLING:
                  if (site.fall(level, false)) {
                     if (finished == null) {
                        finished = new ArrayList();
                     }

                     finished.add(site.owner);
                  }

                  this.setDirty();
                  break;
               default:
                  site.guardRidge(level);
            }

            if (site.stage != BlackBoneCrater.Stage.STANDING && level.getGameTime() % 4L == 0L) {
               site.lift(level);
            }
         }

         if (finished != null) {
            finished.forEach(this.sites::remove);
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
   public static void onServerStopping(ServerStoppingEvent event) {
      for(ServerLevel level : event.getServer().getAllLevels()) {
         BlackBoneCrater data = get(level);
         data.sites.values().removeIf((site) -> {
            if (site.stage != BlackBoneCrater.Stage.FALLING) {
               site.startFalling();
            }

            return site.fall(level, true);
         });
         data.setDirty();
      }

   }

   public CompoundTag save(CompoundTag tag) {
      ListTag list = new ListTag();

      for(BlackBoneCrater.Site site : this.sites.values()) {
         list.add(site.save());
      }

      tag.put("Sites", list);
      return tag;
   }

   private static BlackBoneCrater load(CompoundTag tag) {
      BlackBoneCrater data = new BlackBoneCrater();
      HolderLookup.RegistryLookup<Block> blocks = BuiltInRegistries.BLOCK.asLookup();
      ListTag list = tag.getList("Sites", 10);

      for(int i = 0; i < list.size(); ++i) {
         CompoundTag c = list.getCompound(i);
         BlackBoneCrater.Site site = new BlackBoneCrater.Site(c.getUUID("Owner"), BlockPos.of(c.getLong("Center")), c.getLong("Seed"));
         ListTag states = c.getList("Palette", 10);

         for(int s = 0; s < states.size(); ++s) {
            site.palette.add(NbtUtils.readBlockState(blocks, states.getCompound(s)));
         }

         site.changedAt.addElements(0, c.getLongArray("At"));
         site.changedFrom.addElements(0, c.getIntArray("From"));
         site.startFalling();
         data.sites.put(site.owner, site);
      }

      return data;
   }

   private static final class Site {
      final UUID owner;
      final BlockPos center;
      final long seed;
      BlackBoneCrater.Stage stage = BlackBoneCrater.Stage.RISING;
      int cursor;
      double reach;
      int waitTicks;
      final LongArrayList changedAt = new LongArrayList();
      final IntArrayList changedFrom = new IntArrayList();
      final List<BlockState> palette = new ArrayList();
      final Map<BlockState, Integer> paletteIndex = new HashMap();
      final Set<UUID> inside = new HashSet();
      final Map<UUID, Integer> onRidge = new HashMap();
      LongOpenHashSet seams;
      Map<Long, Integer> spires;

      Site(UUID owner, BlockPos center, long seed) {
         this.owner = owner;
         this.center = center;
         this.seed = seed;
      }

      void startFalling() {
         this.stage = BlackBoneCrater.Stage.FALLING;
         this.cursor = this.changedAt.size() - 1;
         this.seams = null;
         this.spires = null;
      }

      void guardRidge(ServerLevel level) {
         double cx = (double)this.center.getX() + 0.5D;
         double cz = (double)this.center.getZ() + 0.5D;
         double floorY = (double)this.center.getY() + 1.0D;

         for(ServerPlayer player : level.players()) {
            UUID id = player.getUUID();
            double dx = player.getX() - cx;
            double dz = player.getZ() - cz;
            double dy = player.getY() - floorY;
            double r2 = dx * dx + dz * dz;
            if (r2 > 6400.0D) {
               this.inside.remove(id);
               this.onRidge.remove(id);
            } else if (player.isAlive() && !player.isCreative() && !player.isSpectator() && !(dy < -4.0D) && !(dy > 32.0D)) {
               if (r2 < 2304.0D) {
                  this.inside.add(id);
                  this.onRidge.remove(id);
               } else if (!(r2 < 2401.0D) && this.inside.contains(id)) {
                  int t = this.onRidge.merge(id, 1, Integer::sum);
                  if (t < 30) {
                     if (t % 8 == 1) {
                        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 0.1D, player.getZ(), 6, 0.4D, 0.05D, 0.4D, 0.02D);
                        level.playSound((Player)null, player.blockPosition(), SoundEvents.LAVA_POP, SoundSource.HOSTILE, 0.9F, 0.8F);
                     }
                  } else if ((t - 30) % 20 == 0) {
                     level.sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 0.1D, player.getZ(), 10, 0.4D, 0.05D, 0.4D, 0.0D);
                     level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.1D, player.getZ(), 14, 0.35D, 0.1D, 0.35D, 0.08D);
                     level.playSound((Player)null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.0F, 0.7F);
                     Scorch.blaze(player, 4, 40);
                  }
               } else {
                  this.onRidge.remove(id);
               }
            } else {
               this.onRidge.remove(id);
            }
         }

      }

      private static long key(int dx, int dz) {
         return (long)dx << 32 | (long)dz & 4294967295L;
      }

      private void plan() {
         this.seams = new LongOpenHashSet();
         this.spires = new HashMap();
         Random rnd = new Random(this.seed);

         for(int w = 0; w < 44; ++w) {
            int x = rnd.nextInt(96) - 48;
            int z = rnd.nextInt(96) - 48;
            int dirx = rnd.nextBoolean() ? 1 : -1;
            int length = 9 + rnd.nextInt(14);

            for(int i = 0; i < length; ++i) {
               if (x * x + z * z > 36) {
                  this.seams.add(key(x, z));
               }

               x += rnd.nextInt(3) == 0 ? 0 : dirx;
               z += rnd.nextInt(3) - 1;
            }
         }

         for(int s = 0; s < 16; ++s) {
            double a = rnd.nextDouble() * Math.PI * 2.0D;
            double r = 14.0D + rnd.nextDouble() * 28.0D;
            int x = (int)(Math.cos(a) * r);
            int z = (int)(Math.sin(a) * r);
            int height = 5 + rnd.nextInt(6);
            this.spires.put(key(x, z), height);

            for(int[] c : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               if (rnd.nextInt(4) > 0) {
                  this.spires.put(key(x + c[0], z + c[1]), height / 3);
               }
            }
         }

      }

      private int top(int dx, int dz) {
         double r = Math.sqrt((double)(dx * dx + dz * dz));
         if (r < 48.0D) {
            return 0;
         } else {
            double a = Math.atan2((double)dz, (double)dx);
            double west = Mth.clamp(Math.abs(Mth.wrapDegrees(Math.toDegrees(a) - 180.0D)) / 70.0D, 0.25D, 1.0D);
            double rising = (r - 48.0D) / 24.0D;
            double falling = (80.0D - r) / 8.0D;
            double shape = Math.min(rising, falling);
            double h = shape * 22.0D + (3.0D * Math.sin(3.0D * a + (double)this.seed) + 2.0D * Math.sin(7.0D * a + (double)this.seed * 3.0D) + 1.5D * Math.sin(17.0D * a) + this.noise(dx, dz) * 1.4D) * Math.min(1.0D, shape * 3.0D);
            return Mth.clamp((int)(h * west), 0, 26);
         }
      }

      private double noise(int dx, int dz) {
         long h = (long)dx * 3129871L ^ (long)dz * 116129781L ^ this.seed;
         h = h * h * 42317861L + h * 11L;
         return (double)(h >> 16 & 255L) / 255.0D;
      }

      private BlockState ground(int dx, int y, int dz) {
         long h = (long)dx * 734287L ^ (long)y * 912271L ^ (long)dz * 438289L ^ this.seed;
         h = h * h * 42317861L + h * 11L;
         return BlackBoneCrater.GROUND[(int)((h >>> 16) % (long)BlackBoneCrater.GROUND.length)].defaultBlockState();
      }

      private void set(ServerLevel level, BlockPos pos, BlockState state) {
         if (!level.isOutsideBuildHeight(pos)) {
            BlockState current = level.getBlockState(pos);
            if (current != state && !current.hasBlockEntity() && !(current.getDestroySpeed(level, pos) < 0.0F) && !CreationBlocks.isCreated(level, pos)) {
               this.remember(pos, current);
               level.setBlock(pos, state, 18);
            }
         }
      }

      private void remember(BlockPos pos, BlockState state) {
         Integer index = (Integer)this.paletteIndex.get(state);
         if (index == null) {
            index = this.palette.size();
            this.palette.add(state);
            this.paletteIndex.put(state, index);
         }

         this.changedAt.add(pos.asLong());
         this.changedFrom.add(index);
      }

      private void column(ServerLevel level, int dx, int dz) {
         int x = this.center.getX() + dx;
         int z = this.center.getZ() + dz;
         if (level.hasChunkAt(new BlockPos(x, this.center.getY(), z))) {
            int y0 = this.center.getY();
            int top = this.top(dx, dz);
            int surface = level.getHeight(Types.WORLD_SURFACE, x, z);
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            BlockState air = Blocks.AIR.defaultBlockState();
            boolean floor = dx * dx + dz * dz < 2304;
            Integer spire = floor ? (Integer)this.spires.get(key(dx, dz)) : null;
            int standing = spire != null ? spire : 0;
            boolean fire = floor && standing == 0 && this.noise(dx * 7 + 3, dz * 7 - 5) * 160.0D < 1.0D && dx * dx + dz * dz > 64;

            for(int y = Math.min(y0 + 30, Math.max(surface, y0 + top + standing)); y > y0 + top + standing; --y) {
               this.set(level, pos.set(x, y, z), fire && y == y0 + 1 ? Blocks.FIRE.defaultBlockState() : air);
            }

            for(int s = standing; s > 0; --s) {
               this.set(level, pos.set(x, y0 + top + s, z), this.ground(dx, s, dz));
            }

            BlockState skin;
            if (floor && this.seams.contains(key(dx, dz))) {
               skin = this.noise(dx, dz) < 0.3D ? Blocks.MAGMA_BLOCK.defaultBlockState() : (BlockState)((Block)LbBlocks.MOLTEN_FLOOR.get()).defaultBlockState().setValue(MoltenFloorBlock.COOLED, true);
            } else if (fire) {
               skin = Blocks.NETHERRACK.defaultBlockState();
            } else if (!floor && this.noise(dx * 3 + 1, dz * 3 + 1) < 0.08D) {
               skin = Blocks.MAGMA_BLOCK.defaultBlockState();
            } else {
               skin = this.ground(dx, 0, dz);
            }

            this.set(level, pos.set(x, y0 + top, z), skin);
            int low = top;

            for(int[] c : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               low = Math.min(low, this.top(dx + c[0], dz + c[1]));
            }

            int bottom = y0 + Math.min(low - 1, top - 1);

            int y;
            for(y = y0 + top - 1; y >= bottom; --y) {
               this.set(level, pos.set(x, y, z), Blocks.BLACKSTONE.defaultBlockState());
            }

            if (top <= 2) {
               for(int d = 0; d < 16 && y > level.getMinBuildHeight(); --y) {
                  BlockState under = level.getBlockState(pos.set(x, y, z));
                  if (!under.isAir() && under.getFluidState().isEmpty() && !under.canBeReplaced()) {
                     break;
                  }

                  this.set(level, pos, Blocks.BLACKSTONE.defaultBlockState());
                  ++d;
               }
            }

            if (level.getBlockState(pos.set(x, y, z)).is(Blocks.GRASS_BLOCK)) {
               this.remember(pos, Blocks.GRASS_BLOCK.defaultBlockState());
            }

         }
      }

      void rise(ServerLevel level, double rings) {
         if (this.seams == null) {
            this.plan();
         }

         this.reach += rings;
         long stop = System.nanoTime() + 12000000L;
         double reached = this.reach * this.reach;

         for(int done = 0; this.cursor < BlackBoneCrater.COLUMNS.length; ++done) {
            int[] c = BlackBoneCrater.COLUMNS[this.cursor];
            if ((double)(c[0] * c[0] + c[1] * c[1]) > reached || (done & 15) == 0 && System.nanoTime() > stop) {
               if (!((double)(c[0] * c[0] + c[1] * c[1]) > reached)) {
                  this.reach -= rings;
               }
               break;
            }

            this.column(level, c[0], c[1]);
            if (done % 40 == 0) {
               this.burst(level, c[0], c[1]);
            }

            ++this.cursor;
         }

         if (this.cursor >= BlackBoneCrater.COLUMNS.length) {
            this.stage = BlackBoneCrater.Stage.STANDING;
            this.seams = null;
            this.spires = null;
         }

      }

      private void burst(ServerLevel level, int dx, int dz) {
         double x = (double)(this.center.getX() + dx) + 0.5D;
         double y = (double)(this.center.getY() + this.top(dx, dz)) + 1.0D;
         double z = (double)(this.center.getZ() + dz) + 0.5D;
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), x, y, z, 6, 0.6D, 0.3D, 0.6D, 0.15D);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 2, 0.6D, 0.4D, 0.6D, 0.02D);
         if (level.random.nextInt(4) == 0) {
            level.playSound((Player)null, x, y, z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         }

      }

      boolean finish(ServerLevel level) {
         if (this.stage != BlackBoneCrater.Stage.FALLING) {
            return false;
         } else {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            LongOpenHashSet chunks = new LongOpenHashSet();

            for(int i = 0; i < this.changedAt.size(); ++i) {
               pos.set(this.changedAt.getLong(i));
               if (!level.isOutsideBuildHeight(pos) && chunks.add(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4))) {
                  level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
               }
            }

            this.waitTicks = 0;
            return this.fall(level, true);
         }
      }

      boolean fall(ServerLevel level, boolean noLimit) {
         if (this.waitTicks > 0 && !noLimit) {
            --this.waitTicks;
            return false;
         } else {
            long stop = System.nanoTime() + 12000000L;
            LongArrayList waitingAt = null;
            IntArrayList waitingFrom = null;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            int done = 0;

            while(this.cursor >= 0) {
               if (!noLimit && (done++ & 63) == 0 && System.nanoTime() > stop) {
                  return false;
               }

               pos.set(this.changedAt.getLong(this.cursor));
               if (level.isOutsideBuildHeight(pos)) {
                  --this.cursor;
               } else {
                  if (level.isLoaded(pos)) {
                     BlockState original = (BlockState)this.palette.get(this.changedFrom.getInt(this.cursor));
                     BlockState current = level.getBlockState(pos);
                     if (current != original && !current.hasBlockEntity()) {
                        level.setBlock(pos, original, 18);
                     }
                  } else {
                     if (waitingAt == null) {
                        waitingAt = new LongArrayList();
                        waitingFrom = new IntArrayList();
                     }

                     waitingAt.add(pos.asLong());
                     waitingFrom.add(this.changedFrom.getInt(this.cursor));
                  }

                  --this.cursor;
               }
            }

            if (waitingAt == null) {
               return true;
            } else {
               this.changedAt.clear();
               this.changedFrom.clear();

               for(int i = waitingAt.size() - 1; i >= 0; --i) {
                  this.changedAt.add(waitingAt.getLong(i));
                  this.changedFrom.add(waitingFrom.getInt(i));
               }

               this.cursor = this.changedAt.size() - 1;
               this.waitTicks = 100;
               return false;
            }
         }
      }

      void lift(ServerLevel level) {
         AABB box = (new AABB(this.center)).inflate(82.0D, 38.0D, 82.0D);

         for(LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, (e) -> !e.isSpectator() && e.isInWall())) {
            BlockPos.MutableBlockPos pos = entity.blockPosition().mutable();

            for(int i = 0; i < 38; ++i) {
               pos.move(0, 1, 0);
               if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
                  entity.teleportTo(entity.getX(), (double)pos.getY(), entity.getZ());
                  break;
               }
            }
         }

      }

      CompoundTag save() {
         CompoundTag tag = new CompoundTag();
         tag.putUUID("Owner", this.owner);
         tag.putLong("Center", this.center.asLong());
         tag.putLong("Seed", this.seed);
         ListTag states = new ListTag();

         for(BlockState state : this.palette) {
            states.add(NbtUtils.writeBlockState(state));
         }

         tag.put("Palette", states);
         tag.putLongArray("At", this.changedAt.toLongArray());
         tag.putIntArray("From", this.changedFrom.toIntArray());
         return tag;
      }
   }

   private static enum Stage {
      RISING,
      STANDING,
      FALLING;

      // $FF: synthetic method
      private static BlackBoneCrater.Stage[] $values() {
         return new BlackBoneCrater.Stage[]{RISING, STANDING, FALLING};
      }
   }
}
