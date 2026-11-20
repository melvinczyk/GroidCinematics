package com.groid.cinematics.added.soulslike.cinder;

import com.groid.cinematics.added.soulslike.cinder.aw.AbyssWatcherEntity;
import com.groid.cinematics.added.soulslike.cinder.aw.AbyssWatchersEncounter;
import com.groid.cinematics.added.soulslike.cinder.lo.LothricEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.cinder.soc.SoulOfCinderEntity;
import com.groid.cinematics.added.soulslike.cinder.te.TimeEraserEntity;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public final class CinderArenas {
   private static final String ACTIVE = "slb_boss_active";
   private static final Set<Marker> CENTERS = Collections.newSetFromMap(new WeakHashMap());
   private static final String[][] LO_GUARDS = new String[][]{{"lothran_deserter", "stone_sword"}, {"lothran_deserter_2", "stone_axe"}, {"lothran_deserter_3", "stone_hoe"}, {"lothran_knight", "iron_sword"}, {"lothran_archer", "bow"}, {"lothran_black_knight", "netherite_sword"}};

   private CinderArenas() {
   }

   static Set<Marker> centers() {
      return CENTERS;
   }

   @SubscribeEvent
   public static void join(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         Entity sl = event.getEntity();
         if (sl instanceof Marker) {
            Marker m = (Marker)sl;
            if (m.getTags().contains("soc_arena_center") || m.getTags().contains("aw_arena_center") || m.getTags().contains("lothric_castle")) {
               CENTERS.add(m);
               if (!m.getPersistentData().contains("slb_boss_active")) {
                  m.getPersistentData().putInt("slb_boss_active", 0);
                  if (m.getTags().contains("soc_arena_center")) {
                     initSoc(m);
                  }
               }

            }
         }
      }

   }

   @SubscribeEvent
   public static void leave(EntityLeaveLevelEvent event) {
      Entity var2 = event.getEntity();
      if (var2 instanceof Marker m) {
         CENTERS.remove(m);
      }

   }

   @SubscribeEvent
   public static void tick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.END) {
         for(ServerLevel level : event.getServer().getAllLevels()) {
            AbyssWatchersEncounter.tickAll(level);
            if (level.getGameTime() % 20L == 0L) {
               melkorResummon(level);
            }
         }

         for(Marker m : (Marker[])CENTERS.toArray((x$0) -> new Marker[x$0])) {
            if (m.isAlive() && m.level() instanceof ServerLevel) {
               if (m.getTags().contains("soc_arena_center")) {
                  socMain(m);
               } else if (m.getTags().contains("lothric_castle")) {
                  loMain(m);
               } else {
                  aw(m);
               }
            }
         }

         for(ServerLevel level : event.getServer().getAllLevels()) {
            for(ServerPlayer p : level.players()) {
               int timer = FightScores.get(p, "near_structure_detection_timer");
               if (timer == 1) {
                  nearStructureDetection(p);
               }

               if (timer >= 1) {
                  FightScores.set(p, "near_structure_detection_timer", timer - 1);
               }

               if (FightScores.get(p, "near_structure_detection_number") >= 1 && FightScores.get(p, "near_structure_detection_timer") < 1) {
                  FightScores.set(p, "near_structure_detection_timer", 100);
               }

               FirstFlame.tick(p);
            }
         }

      }
   }

   private static int active(Marker m) {
      return m.getPersistentData().getInt("slb_boss_active");
   }

   private static void setActive(Marker m, int v) {
      m.getPersistentData().putInt("slb_boss_active", v);
   }

   private static void initSoc(Marker center) {
      Marker wall = nearestMarker(center, "soc_fog_wall", 50.0D);
      if (wall != null) {
         center.setYRot(CinderScript.yawTowards(center.position(), wall.position()));
      }

   }

   private static void socMain(Marker m) {
      ServerLevel level = (ServerLevel)m.level();
      int active = active(m);
      if ((active == 2 || active == 3) && offering(m, Items.BONE, 4) != null && offering(m, Items.SKELETON_SKULL, 1) != null && nearestMarker(m, "soc_fog_wall", 50.0D) != null) {
         offering(m, Items.BONE, 4).discard();
         offering(m, Items.SKELETON_SKULL, 1).discard();
         spawnSoc(m);
      } else {
         if (active == 2 && !m.getTags().contains("fire_linked")) {
            for(ServerPlayer p : level.players()) {
               if (p.distanceTo(m) <= 10.0F) {
                  FirstFlame.offer(p);
               }
            }
         }

         for(ServerPlayer p : level.players()) {
            if (p.distanceTo(m) <= 50.0F && FightScores.get(p, "near_structure_detection_number") < 1) {
               playerNear(p, 5, "Kiln of the First Flame");
            }
         }

         if (active == 0 && level.getNearestPlayer(m, 75.0D) != null) {
            spawnSoc(m);
         }

      }
   }

   private static void spawnSoc(Marker m) {
      ServerLevel level = (ServerLevel)m.level();
      Marker wall = nearestMarker(m, "soc_fog_wall", 50.0D);
      if (wall != null) {
         float yaw = CinderScript.yawTowards(m.position(), wall.position());
         Vec3 pos = CinderScript.local(m.position(), yaw, 0.0F, 0.0D, 0.0D, -3.0D);
         SoulOfCinderEntity boss = new SoulOfCinderEntity((EntityType)CinderRegistry.SOUL_OF_CINDER.get(), level);
         boss.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
         boss.setYHeadRot(yaw);
         level.addFreshEntity(boss);
         sound(level, m.position(), 50.0D, "slb.soc.fire", 3.0F, 0.75F);
         level.sendParticles(ParticleTypes.FLAME, m.getX(), m.getY(), m.getZ(), 300, 0.0D, 0.0D, 0.0D, 0.75D);
         level.setBlockAndUpdate(m.blockPosition().below(), Blocks.FIRE.defaultBlockState());
         setActive(m, 1);
         m.removeTag("fire_linked");
      }
   }

   private static void aw(Marker m) {
      ServerLevel level = (ServerLevel)m.level();
      int active = active(m);
      if (active == 2 && offering(m, Items.SCULK, 64) != null) {
         offering(m, Items.SCULK, 64).discard();
         spawnAw(m);
      } else {
         for(ServerPlayer p : level.players()) {
            if (p.distanceTo(m) <= 50.0F && FightScores.get(p, "near_structure_detection_number") < 1) {
               playerNear(p, 6, "Catacombs of Carthus");
            }
         }

         if (active == 0 && level.getNearestPlayer(m, 50.0D) != null) {
            spawnAw(m);
         }

         if (active == 0 && level.getGameTime() % 20L == 0L) {
            for(ServerPlayer p : level.players()) {
               double d = (double)p.distanceTo(m);
               if (d >= 50.0D && d <= 150.0D) {
                  p.connection.send(new ClientboundSoundPacket(CinderScript.soundHolder("slb.aw.fighting"), SoundSource.MASTER, m.getX(), m.getY(), m.getZ(), 10.0F, 0.5F, level.random.nextLong()));
               }
            }
         }

      }
   }

   private static void spawnAw(Marker m) {
      ServerLevel level = (ServerLevel)m.level();
      Player p = level.getNearestPlayer(m, 50.0D);
      Vec3 from = p == null ? m.position() : p.position();
      Marker spawn = (Marker)level.getEntitiesOfClass(Marker.class, m.getBoundingBox().inflate(100.0D), (e) -> e.getTags().contains("aw_boss_spawn")).stream().max(Comparator.comparingDouble((e) -> e.distanceToSqr(from))).orElse(null);
      Vec3 at = spawn == null ? m.position() : spawn.position();
      float yaw = 0.0F;
      if (spawn != null) {
         Marker other = (Marker)level.getEntitiesOfClass(Marker.class, spawn.getBoundingBox().inflate(75.0D), (e) -> e != spawn && e.getTags().contains("aw_boss_spawn")).stream().findFirst().orElse(null);
         if (other != null) {
            yaw = CinderScript.yawTowards(spawn.position(), other.getEyePosition());
         }
      }

      AbyssWatchersEncounter.near(level, m.position()).spawnWatcher(at, yaw);
      setActive(m, 1);
   }

   public static void markActive(ServerLevel level, Vec3 pos, String kind) {
      String tag = kind.equals("aw") ? "aw_arena_center" : "soc_arena_center";

      for(Marker m : CENTERS) {
         if (m.level() == level && m.getTags().contains(tag) && m.position().distanceTo(pos) <= 100.0D) {
            setActive(m, 1);
         }
      }

   }

   private static ItemEntity groundStack(ServerLevel level, Vec3 at, Item item, int count, double radius) {
      return (ItemEntity)level.getEntitiesOfClass(ItemEntity.class, (new AABB(at, at)).inflate(radius), (e) -> e.isAlive() && e.onGround() && e.getItem().is(item) && e.getItem().getCount() == count && e.position().distanceTo(at) <= radius).stream().findFirst().orElse(null);
   }

   public static void melkorDefeated(CinderBossEntity boss, Vec3 throne, float yaw) {
      if (throne != null) {
         Level var4 = boss.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)var4;
            if (CinderKeep.arenaCenter(sl, BlockPos.containing(throne)) == null) {
               return;
            }

            BossArenaState.get(sl).add("melkor", throne, yaw);
            return;
         }
      }

   }

   static void melkorResummon(ServerLevel level) {
      BossArenaState state = BossArenaState.get(level);

      for(BossArenaState.Spot s : state.all("melkor")) {
         if (level.isLoaded(BlockPos.containing(s.pos()))) {
            ItemEntity rite = groundStack(level, s.pos(), Items.MAGMA_BLOCK, 64, 6.0D);
            if (rite != null) {
               boolean present = !level.getEntitiesOfClass(TimeEraserEntity.class, (new AABB(s.pos(), s.pos())).inflate(64.0D), (e) -> e.isAlive()).isEmpty();
               state.remove(s);
               if (!present) {
                  rite.discard();
                  TimeEraserEntity boss = new TimeEraserEntity((EntityType)CinderRegistry.MELKOR.get(), level);
                  boss.moveTo(s.pos().x, s.pos().y, s.pos().z, s.yaw(), 0.0F);
                  boss.setYHeadRot(s.yaw());
                  boss.setYBodyRot(s.yaw());
                  level.addFreshEntity(boss);
                  level.sendParticles(ParticleTypes.FLAME, s.pos().x, s.pos().y + 1.0D, s.pos().z, 200, 0.5D, 1.0D, 0.5D, 0.2D);
                  level.sendParticles(ParticleTypes.LAVA, s.pos().x, s.pos().y + 1.0D, s.pos().z, 40, 0.5D, 0.5D, 0.5D, 0.0D);
               }
            }
         }
      }

   }

   private static void loMain(Marker m) {
      ServerLevel level = (ServerLevel)m.level();
      int active = active(m);

      for(ServerPlayer p : level.players()) {
         if (!(p.distanceTo(m) > 75.0F) && !p.isSpectator() && !p.isCreative()) {
            if (FightScores.get(p, "near_structure_detection_number") < 1) {
               playerNear(p, 8, "Lothric Castle");
            }

            if (FightScores.get(p, "triggered_enemy_spawn") != 1) {
               FightScores.set(p, "triggered_enemy_spawn", 1);
               loGuards(m);
            }
         }
      }

      if (active == 0) {
         Marker door = nearestMarker(m, "lothran_door", 200.0D);
         if (door != null && level.players().stream().anyMatch((p) -> !p.isSpectator() && p.distanceTo(door) <= 10.0F)) {
            loDoor(door, true);
            spawnLothric(m);
         }
      }

      if (active == 2 && level.getGameTime() % 20L == 0L) {
         Marker cut = nearestMarker(m, "lothran_cutscene", 250.0D);
         ItemEntity glow = (ItemEntity)level.getEntitiesOfClass(ItemEntity.class, m.getBoundingBox().inflate(250.0D), (e) -> e.onGround() && e.getItem().is(Items.GLOWSTONE) && e.getItem().getCount() == 64 && (cut != null && e.distanceTo(cut) <= 10.0F || e.distanceTo(m) <= 5.0F)).stream().findFirst().orElse(null);
         if (glow != null) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, glow.getX(), glow.getY(), glow.getZ(), 25, 0.0D, 0.0D, 0.0D, 0.5D);
            glow.discard();
            spawnLothric(m);
         }
      }

   }

   /** GROID (memory): wakes Lothric from the castle marker nearest {@code near} without the door trigger (the castle's door piece is not ported). */
   public static boolean summonLothric(ServerLevel level, BlockPos near) {
      Marker m = level.getEntitiesOfClass(Marker.class, new AABB(near).inflate(250.0D), (e) -> e.getTags().contains("lothric_castle")).stream().min(Comparator.comparingDouble((e) -> e.distanceToSqr(near.getX(), near.getY(), near.getZ()))).orElse(null);
      if (m == null) {
         return false;
      }
      spawnLothric(m);
      return true;
   }

   private static void spawnLothric(Marker m) {
      ServerLevel level = (ServerLevel)m.level();
      Marker spawn = nearestMarker(m, "lothran_spawn", 250.0D);
      if (spawn != null) {
         Vec3 c = spawn.position();
         Function<String, List<Vec3>> all = (tag) -> level.getEntitiesOfClass(Marker.class, spawn.getBoundingBox().inflate(150.0D), (e) -> e.getTags().contains(tag)).stream().map(Entity::position).toList();
         Marker cut = nearestMarker(spawn, "lothran_cutscene", 150.0D);
         LothricEntity boss = new LothricEntity((EntityType)CinderRegistry.LOTHRIC.get(), level);
         boss.moveTo(c.x, c.y, c.z, spawn.getYRot(), 0.0F);
         boss.setYHeadRot(spawn.getYRot());
         Marker door = nearestMarker(spawn, "lothran_door", 150.0D);
         boss.setArena((List)all.apply("lothran_detect"), cut == null ? null : cut.position(), (List)all.apply("g_o_t"), door == null ? null : door.position());
         level.addFreshEntity(boss);
         setActive(m, 1);
      }
   }

   private static void loGuards(Marker m) {
      ServerLevel level = (ServerLevel)m.level();

      for(String[] g : LO_GUARDS) {
         for(Marker at : level.getEntitiesOfClass(Marker.class, m.getBoundingBox().inflate(150.0D), (e) -> e.getTags().contains(g[0]))) {
            if (level.getEntitiesOfClass(Skeleton.class, at.getBoundingBox().inflate(5.0D)).isEmpty()) {
               Skeleton s = (Skeleton)EntityType.SKELETON.create(level);
               if (s != null) {
                  s.moveTo(at.getX(), at.getY(), at.getZ(), at.getYRot(), 0.0F);
                  Item item = (Item)BuiltInRegistries.ITEM.get(new ResourceLocation("minecraft", g[1]));
                  s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
                  if (!g[1].equals("bow")) {
                     s.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                  }

                  if (g[0].endsWith("knight") || g[1].equals("bow")) {
                     s.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
                     s.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
                     s.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
                  }

                  for(EquipmentSlot slot : EquipmentSlot.values()) {
                     s.setDropChance(slot, 0.005F);
                  }

                  s.setPersistenceRequired();
                  level.addFreshEntity(s);
               }
            }
         }
      }

   }

   private static void loDoor(Marker door, boolean open) {
      Marker facing = nearestMarker(door, "lothran_door_facing", 75.0D);
      float yaw = facing == null ? door.getYRot() : CinderScript.yawTowards(door.position(), facing.position());
      BlockState iron = Blocks.IRON_BLOCK.defaultBlockState();
      BlockState air = Blocks.AIR.defaultBlockState();

      for(int y = 0; y <= 4; ++y) {
         for(int x = -1; x <= 1; ++x) {
            loSet(door, yaw, (double)x, (double)y, 1.0D, open ? air : iron);
         }

         for(int z = 2; z <= 3; ++z) {
            loSet(door, yaw, -2.0D, (double)y, (double)z, open ? iron : air);
            loSet(door, yaw, 2.0D, (double)y, (double)z, open ? iron : air);
         }
      }

      if (open) {
         sound((ServerLevel)door.level(), door.position(), 50.0D, "slb.rubeus.open_door", 1.0F, 1.0F);
      }

   }

   private static void loSet(Entity at, float yaw, double x, double y, double z, BlockState state) {
      at.level().setBlockAndUpdate(BlockPos.containing(CinderScript.local(at.position(), yaw, 0.0F, x, y, z)), state);
   }

   public static void lothricFogWall(Entity boss, boolean closed) {
      Marker wall = nearestMarker(boss, "lothran_fog_wall", 150.0D);
      if (wall != null) {
         Marker facing = nearestMarker(wall, "lothran_fog_wall_facing", 50.0D);
         float yaw = facing == null ? wall.getYRot() : CinderScript.yawTowards(wall.position(), facing.getEyePosition());
         BlockState state = closed ? ((Block)CinderRegistry.FOG_WALL.get()).defaultBlockState() : Blocks.AIR.defaultBlockState();

         for(int x = -2; x <= 2; ++x) {
            for(int y = 0; y <= (Math.abs(x) <= 1 ? 10 : 9); ++y) {
               BlockPos pos = BlockPos.containing(CinderScript.local(wall.position(), yaw, 0.0F, (double)x, (double)y, 1.0D));
               BlockState current = wall.level().getBlockState(pos);
               if (closed) {
                  if (!current.canBeReplaced() && !current.is(Blocks.LIGHT)) {
                     continue;
                  }
               } else if (!isFogWall(current)) {
                  continue;
               }

               wall.level().setBlockAndUpdate(pos, state);
            }
         }

      }
   }

   public static void lothricDefeated(Entity boss) {
      CENTERS.stream().filter((m) -> m.level() == boss.level() && m.getTags().contains("lothric_castle") && m.distanceTo(boss) <= 250.0F).min(Comparator.comparingDouble((m) -> m.distanceToSqr(boss))).ifPresent((m) -> setActive(m, 2));
      lothricFogWall(boss, false);
   }

   private static void playerNear(ServerPlayer p, int id, String title) {
      FightScores.set(p, "near_structure_detection_number", id);
      FightScores.set(p, "near_structure_detection_timer", 100);
      if (id == 5 && p.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) {
         p.setGameMode(GameType.ADVENTURE);
      }

      if (p.level().dimension() == com.groid.cinematics.memory.MemoryRealm.DIM) return;      // GROID: no place names on screen in a memory (the owner: no text)
      p.connection.send(new ClientboundSetTitlesAnimationPacket(30, id == 5 ? 80 : 60, 30));
      p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title).withStyle(ChatFormatting.WHITE)));
      p.connection.send(new ClientboundSetSubtitleTextPacket(Component.empty()));
   }

   private static void nearStructureDetection(ServerPlayer p) {
      int id = FightScores.get(p, "near_structure_detection_number");
      if (id == 8) {
         if (CENTERS.stream().noneMatch((m) -> m.level() == p.level() && m.getTags().contains("lothric_castle") && m.distanceTo(p) <= 75.0F)) {
            FightScores.set(p, "near_structure_detection_number", 0);
            FightScores.set(p, "triggered_enemy_spawn", 0);
            if (FightScores.get(p, "in_boss_fight") == 1) {
               FightScores.set(p, "in_boss_fight", 0);
            }
         }

      } else if (id == 5 || id == 6) {
         String tag = id == 5 ? "soc_arena_center" : "aw_arena_center";
         boolean near = CENTERS.stream().anyMatch((m) -> m.level() == p.level() && m.getTags().contains(tag) && m.distanceTo(p) <= 50.0F);
         if (!near) {
            FightScores.set(p, "near_structure_detection_number", 0);
            FightScores.set(p, "in_boss_fight", 0);
            ServerLevel level = p.serverLevel();
            if (id == 5) {
               if (p.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
                  p.setGameMode(GameType.SURVIVAL);
               }

               boolean stillFighting = level.players().stream().anyMatch((o) -> o.distanceTo(p) <= 250.0F && FightScores.get(o, "in_boss_fight") == 5);
               if (!stillFighting) {
                  CENTERS.stream().filter((m) -> m.level() == level && m.getTags().contains(tag) && m.distanceTo(p) <= 250.0F && (active(m) == 0 || active(m) == 1)).min(Comparator.comparingDouble((m) -> m.distanceToSqr(p))).ifPresent(CinderArenas::resetSoc);
               }
            } else {
               boolean stillFighting = level.players().stream().anyMatch((o) -> o.distanceTo(p) <= 250.0F && FightScores.get(o, "in_boss_fight") == 6);
               if (!stillFighting) {
                  AbyssWatchersEncounter enc = AbyssWatchersEncounter.find(level, p.position());
                  if (enc != null) {
                     enc.despawnAll();
                  }

                  CENTERS.stream().filter((m) -> m.level() == level && m.getTags().contains(tag) && active(m) == 1).min(Comparator.comparingDouble((m) -> m.distanceToSqr(p))).ifPresent((m) -> setActive(m, 0));
               }
            }

         }
      }
   }

   private static void resetSoc(Marker m) {
      ServerLevel level = (ServerLevel)m.level();

      for(SoulOfCinderEntity boss : level.getEntitiesOfClass(SoulOfCinderEntity.class, m.getBoundingBox().inflate(50.0D))) {
         boss.script().fn("soc/boss_reset");
         boss.discard();
      }

      setActive(m, 0);
      Marker wall = nearestMarker(m, "soc_fog_wall", 75.0D);
      if (wall != null) {
         fill(wall, false);
      }

   }

   public static void fogWall(Entity near, String kind, boolean closed) {
      Marker wall = nearestMarker(near, "soc_fog_wall", 50.0D);
      if (wall != null) {
         fill(wall, closed);
      }

   }

   private static void fill(Marker wall, boolean closed) {
      Marker center = nearestMarker(wall, "soc_arena_center", 50.0D);
      if (center == null) {
         center = nearestMarker(wall, "aw_arena_center", 50.0D);
      }

      float yaw = center == null ? wall.getYRot() : CinderScript.yawTowards(wall.position(), center.getEyePosition());
      BlockState state = closed ? ((Block)CinderRegistry.FOG_WALL.get()).defaultBlockState() : Blocks.AIR.defaultBlockState();

      for(int x = -3; x <= 4; ++x) {
         for(int y = 0; y <= 8; ++y) {
            BlockPos pos = BlockPos.containing(CinderScript.local(wall.position(), yaw, 0.0F, (double)x, (double)y, 0.0D));
            BlockState current = wall.level().getBlockState(pos);
            if (closed || isFogWall(current)) {
               wall.level().setBlockAndUpdate(pos, state);
            }
         }
      }

   }

   public static void melkorFogWall(Entity boss, Vec3 throne, boolean closed) {
      Marker wall = (Marker)boss.level().getEntitiesOfClass(Marker.class, boss.getBoundingBox().inflate(50.0D), (m) -> m.getTags().contains("te_fog_wall") && m.distanceTo(boss) <= 50.0F).stream().min(Comparator.comparingDouble((m) -> m.distanceToSqr(boss))).orElse(null);
      if (wall != null) {
         float yaw = CinderScript.yawTowards(wall.position(), throne == null ? boss.getEyePosition() : throne.add(0.0D, 1.6D, 0.0D));
         BlockState state = closed ? ((Block)CinderRegistry.FOG_WALL.get()).defaultBlockState() : Blocks.AIR.defaultBlockState();

         for(int x = -2; x <= 2; ++x) {
            for(int y = 0; y <= 6; ++y) {
               BlockPos pos = BlockPos.containing(CinderScript.local(wall.position(), yaw, 0.0F, (double)x, (double)y, 0.0D));
               if (closed || isFogWall(wall.level().getBlockState(pos))) {
                  wall.level().setBlockAndUpdate(pos, state);
               }
            }
         }

      }
   }

   private static boolean isFogWall(BlockState state) {
      return state.is((Block)CinderRegistry.FOG_WALL.get()) || state.is(Blocks.STRUCTURE_BLOCK);
   }

   public static void bossDefeated(CinderBossEntity boss, String kind) {
      String tag = kind.equals("aw") ? "aw_arena_center" : "soc_arena_center";
      Marker center = null;

      if (center == null) {
         center = (Marker)CENTERS.stream().filter((m) -> m.level() == boss.level() && m.getTags().contains(tag) && m.distanceTo(boss) <= 75.0F).min(Comparator.comparingDouble((m) -> m.distanceToSqr(boss))).orElse(null);
      }

      if (center != null) {
         if (kind.equals("soc")) {
            boss.level().setBlockAndUpdate(center.blockPosition().below(), Blocks.FIRE.defaultBlockState());
         }

         setActive(center, 2);
      }

      fogWall(boss, kind, false);
   }

   public static void bossReset(CinderBossEntity boss, String kind) {
   }

   public static void abandonFight(Entity boss, String kind) {
      ServerLevel level = (ServerLevel)boss.level();
      String tag = kind.equals("aw") ? "aw_arena_center" : "soc_arena_center";
      Marker center = (Marker)CENTERS.stream().filter((m) -> m.level() == level && m.getTags().contains(tag) && active(m) == 1 && m.distanceTo(boss) <= 100.0F).min(Comparator.comparingDouble((m) -> m.distanceToSqr(boss))).orElse(null);
      Vec3 at = boss.position();
      float yaw = boss.getYRot();
      if (kind.equals("te")) {
         if (boss instanceof CinderBossEntity) {
            CinderBossEntity te = (CinderBossEntity)boss;
            te.script().fn("te/boss_reset");
         }

      } else {
         if (kind.equals("soc")) {
            if (center != null) {
               resetSoc(center);
            } else if (boss instanceof SoulOfCinderEntity) {
               SoulOfCinderEntity soc = (SoulOfCinderEntity)boss;
               soc.script().fn("soc/boss_reset");
               soc.discard();
               SoulOfCinderEntity fresh = new SoulOfCinderEntity((EntityType)CinderRegistry.SOUL_OF_CINDER.get(), level);
               fresh.moveTo(at.x, at.y, at.z, yaw, 0.0F);
               fresh.setYHeadRot(yaw);
               level.addFreshEntity(fresh);
            }
         } else {
            AbyssWatchersEncounter var10000;
            if (boss instanceof AbyssWatcherEntity) {
               AbyssWatcherEntity w = (AbyssWatcherEntity)boss;
               var10000 = w.encounter();
            } else {
               var10000 = AbyssWatchersEncounter.near(level, at);
            }

            AbyssWatchersEncounter enc = var10000;
            enc.despawnAll();
            if (center != null) {
               setActive(center, 0);
            } else {
               enc.spawnWatcher(at, yaw);
            }
         }

      }
   }

   public static void dropExperience(CinderBossEntity boss, int orbs, int value) {
      Level i = boss.level();
      if (i instanceof ServerLevel level) {
         for(int var9 = 0; var9 < orbs; ++var9) {
            double dx = (double)(level.random.nextInt(5) - 2);
            double dz = (double)(level.random.nextInt(5) - 2);
            level.addFreshEntity(new ExperienceOrb(level, boss.getX() + dx, boss.getY(), boss.getZ() + dz, value));
         }

      }
   }

   public static void grant(Entity e, String advancement) {
      if (e instanceof Player p) {
         grant(p, advancement);
      }

   }

   public static void grant(Player player, String advancement) {
      if (player instanceof ServerPlayer sp) {
         Advancement holder = sp.server.getAdvancements().getAdvancement(new ResourceLocation("groidcinematics", "cinder/" + advancement));
         if (holder != null) {
            AdvancementProgress progress = sp.getAdvancements().getOrStartProgress(holder);

            for(String criterion : progress.getRemainingCriteria()) {
               sp.getAdvancements().award(holder, criterion);
            }

         }
      }
   }

   static Marker kilnNear(Player p, double radius) {
      return (Marker)CENTERS.stream().filter((m) -> m.level() == p.level() && m.getTags().contains("soc_arena_center") && (active(m) == 2 || active(m) == 3) && (double)m.distanceTo(p) <= radius).min(Comparator.comparingDouble((m) -> m.distanceToSqr(p))).orElse(null);
   }

   static void markKiln(Marker m, int state) {
      setActive(m, state);
   }

   private static Marker nearestMarker(Entity from, String tag, double radius) {
      return (Marker)from.level().getEntitiesOfClass(Marker.class, from.getBoundingBox().inflate(radius), (m) -> m != from && m.getTags().contains(tag) && (double)m.distanceTo(from) <= radius).stream().min(Comparator.comparingDouble((m) -> m.distanceToSqr(from))).orElse(null);
   }

   private static ItemEntity offering(Marker m, Item item, int count) {
      return (ItemEntity)m.level().getEntitiesOfClass(ItemEntity.class, m.getBoundingBox().inflate(10.0D), (e) -> e.onGround() && e.getItem().is(item) && e.getItem().getCount() == count && e.distanceTo(m) <= 10.0F).stream().findFirst().orElse(null);
   }

   private static void sound(ServerLevel level, Vec3 at, double radius, String id, float volume, float pitch) {
      Holder<SoundEvent> holder = CinderScript.soundHolder(id);

      for(ServerPlayer p : level.players()) {
         if (p.position().distanceTo(at) <= radius) {
            p.connection.send(new ClientboundSoundPacket(holder, SoundSource.HOSTILE, at.x, at.y, at.z, volume, pitch, level.random.nextLong()));
         }
      }

   }
}
