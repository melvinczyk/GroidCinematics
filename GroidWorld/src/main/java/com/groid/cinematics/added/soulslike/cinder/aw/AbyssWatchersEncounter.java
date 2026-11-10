package com.groid.cinematics.added.soulslike.cinder.aw;

import com.groid.cinematics.added.soulslike.cinder.BossMusic;
import com.groid.cinematics.added.soulslike.cinder.CinderArenas;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.CinderConfig;
import com.groid.cinematics.added.soulslike.cinder.CinderRegistry;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AbyssWatchersEncounter {
   private static final Map<ServerLevel, List<AbyssWatchersEncounter>> BY_LEVEL = new WeakHashMap();
   static final double FIGHT_RADIUS = 150.0D;
   private final ServerLevel level;
   private Vec3 anchor;
   int phase;
   int poolHealth;
   int timer;
   private int musicTimer;
   private int barTimer;
   final boolean[] slotTaken = new boolean[4];
   private final List<Vec3> spawnPoints = new ArrayList();
   private Vec3 phaseTwoPoint;
   private float phaseTwoYaw;
   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Abyss Watchers").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), BossBarColor.RED, BossBarOverlay.PROGRESS);
   private final BossMusic bossMusic = new BossMusic();
   private final Set<AbyssWatcherEntity> live = Collections.newSetFromMap(new WeakHashMap());

   public static AbyssWatchersEncounter near(ServerLevel level, Vec3 pos) {
      AbyssWatchersEncounter found = find(level, pos);
      if (found != null) {
         return found;
      } else {
         AbyssWatchersEncounter created = new AbyssWatchersEncounter(level, pos);
         ((List)BY_LEVEL.computeIfAbsent(level, (l) -> new ArrayList())).add(created);
         return created;
      }
   }

   public static AbyssWatchersEncounter find(ServerLevel level, Vec3 pos) {
      for(AbyssWatchersEncounter e : (List<AbyssWatchersEncounter>)BY_LEVEL.getOrDefault(level, List.of())) {
         if (e.covers(pos)) {
            return e;
         }
      }

      return null;
   }

   public static void tickAll(ServerLevel level) {
      List<AbyssWatchersEncounter> list = (List)BY_LEVEL.get(level);
      if (list != null) {
         for(AbyssWatchersEncounter e : new ArrayList<AbyssWatchersEncounter>(list)) {
            e.tick();
         }

         list.removeIf((ex) -> ex.phase < 1 && ex.live.isEmpty());
      }
   }

   public static void despawnAllIn(ServerLevel level) {
      for(AbyssWatchersEncounter e : new ArrayList<AbyssWatchersEncounter>((Collection<AbyssWatchersEncounter>)BY_LEVEL.getOrDefault(level, List.of()))) {
         e.despawnAll();
      }

      BY_LEVEL.remove(level);
   }

   private AbyssWatchersEncounter(ServerLevel level, Vec3 anchor) {
      this.level = level;
      this.anchor = anchor;
   }

   boolean covers(Vec3 pos) {
      if (this.anchor.distanceTo(pos) <= 150.0D) {
         return true;
      } else {
         for(AbyssWatcherEntity w : this.watchers()) {
            if (w.position().distanceTo(pos) <= 150.0D) {
               return true;
            }
         }

         return false;
      }
   }

   public int phase() {
      return this.phase;
   }

   public int poolHealth() {
      return this.poolHealth;
   }

   public int poolThreshold() {
      return 500000 - CinderConfig.Boss.ABYSS_WATCHERS.health();
   }

   public CinderScript.ScoreView view() {
      return (o) -> {
         int var10000;
         switch (o) {
            case "boss_phase":
               var10000 = this.phase;
               break;
            case "boss_health":
               var10000 = this.poolHealth;
               break;
            case "detection_timer":
               var10000 = this.timer;
               break;
            case "aw_health":
               var10000 = this.poolThreshold();
               break;
            default:
               var10000 = 0;
         }

         return var10000;
      };
   }

   void init(AbyssWatcherEntity first) {
      this.timer = 3400;
      Vec3 behind = CinderScript.local(first.position(), first.getYRot(), first.getXRot(), 0.0D, 0.0D, -1.0D);
      this.phaseTwoPoint = behind;
      this.phaseTwoYaw = CinderScript.yawTowards(behind, first.position());
      this.poolHealth = 500000;
      this.phase = 1;
      this.sound(first.position(), 75.0D, "slb.aw.music.1");
      this.spawnPoints.clear();

      for(Marker m : this.level.getEntitiesOfClass(Marker.class, first.getBoundingBox().inflate(75.0D), (mx) -> mx.getTags().contains("structure"))) {
         this.spawnPoints.add(m.position());
      }

      this.spawnPoints.add(this.phaseTwoPoint);
      this.musicTimer = 6040;
      this.showBar();
   }

   public void reset() {
      this.poolHealth = 0;
      this.phase = 0;

      for(AbyssWatcherEntity w : this.watchers()) {
         w.unlockBattleKind();
      }

      this.spawnPoints.clear();
      this.phaseTwoPoint = null;

      for(ServerPlayer p : this.level.players()) {
         if (this.covers(p.position())) {
            for(int n = 1; n <= 3; ++n) {
               FightScores.set(p, "abyss_watcher_" + n + "_target", 0);
            }

            if (FightScores.get(p, "in_boss_fight") == 6) {
               FightScores.set(p, "in_boss_fight", 0);
            }
         }
      }

      Arrays.fill(this.slotTaken, false);
      this.bar.removeAllPlayers();
      this.bossMusic.clear(this.level);
   }

   public void despawnAll() {
      this.phase = 1;
      this.reset();
      List<ServerPlayer> around = this.level.players().stream().filter((px) -> this.covers(px.position())).toList();

      for(AbyssWatcherEntity w : this.watchers()) {
         w.discardQuietly();
      }

      for(ServerPlayer p : around) {
         p.connection.send(new ClientboundStopSoundPacket(id("slb.aw.music.1"), SoundSource.RECORDS));
         p.connection.send(new ClientboundStopSoundPacket(id("slb.aw.music.2"), SoundSource.RECORDS));
      }

   }

   private void rosterTick() {
      List<AbyssWatcherEntity> ws = this.watchers();
      if (!ws.isEmpty()) {
         for(ServerPlayer p : this.level.players()) {
            if (this.covers(p.position())) {
               boolean in = FightScores.get(p, "in_boss_fight") == 6;
               if (in && !p.isAlive()) {
                  FightScores.set(p, "in_boss_fight", 0);

                  for(int n = 1; n <= 3; ++n) {
                     FightScores.set(p, "abyss_watcher_" + n + "_target", 0);
                  }

                  p.connection.send(new ClientboundStopSoundPacket((ResourceLocation)null, SoundSource.RECORDS));
               } else if (!in && ws.stream().anyMatch(CinderBossEntity::allowsPlayerJoin) && CinderBossEntity.canFight(p) && ws.stream().anyMatch((wx) -> wx.distanceTo(p) <= 40.0F)) {
                  FightScores.set(p, "in_boss_fight", 6);
                  this.sendMusic(p);
               }
            }
         }

         for(AbyssWatcherEntity w : ws) {
            FightScores.act(w, w::replaceUnfitTarget);
         }

         boolean anyone = this.level.players().stream().anyMatch((p) -> CinderBossEntity.canFight(p) && ws.stream().anyMatch((w) -> w.allowsPlayerJoin() && w.distanceTo(p) <= 75.0F)) || ws.stream().anyMatch((wx) -> FightScores.call(wx, () -> wx.anyoneToFight(75.0D)));
         boolean stuck = false;

         for(AbyssWatcherEntity w : ws) {
            stuck |= w.updateRetreat(anyone, "aw/transition_to/to_running");
         }

         if (stuck) {
            CinderArenas.abandonFight((Entity)ws.get(0), "aw");
         }

      }
   }

   public void tick() {
      if (this.phase < 1) {
         this.showBar();
      } else {
         this.showBar();
         if (this.level.getGameTime() % 10L == 0L) {
            this.rosterTick();
         }

         if (this.phase >= 1) {
            if (--this.barTimer < 1) {
               this.updateBar();
            }

            if (this.phase == 1) {
               this.tickPhaseOne();
            } else if (this.phase == 2) {
               this.tickPhaseTwo();
            }

            if (this.musicTimer >= 1) {
               --this.musicTimer;
            }

            if (this.musicTimer == 0) {
               AbyssWatcherEntity any = (AbyssWatcherEntity)this.watchers().stream().findFirst().orElse(null);
               if (any != null) {
                  for(ServerPlayer p : this.level.players()) {
                     if (p.distanceTo(any) <= 100.0F) {
                        p.connection.send(new ClientboundStopSoundPacket((ResourceLocation)null, SoundSource.RECORDS));
                     }
                  }

                  this.sound(any.position(), 100.0D, this.phase == 1 ? "slb.aw.music.1" : "slb.aw.music.2");
               }

               this.musicTimer = 6040;
            }

         }
      }
   }

   private void tickPhaseOne() {
      if (this.timer == 2600) {
         this.spawnAtRandomPoint();
      }

      if (this.timer == 2000) {
         this.spawnAtRandomPoint();
         this.timer = 0;
      }

      if (this.timer >= 301 && this.timer <= 1999) {
         this.timer = 301;
      }

      if (this.timer == 301) {
         this.spawnAtRandomPoint();
      }

      if (this.timer == 1) {
         this.spawnAtRandomPoint();
      }

      if (this.timer >= 1) {
         --this.timer;
      }

   }

   private void tickPhaseTwo() {
      if (this.timer == 460) {
         for(ServerPlayer p : this.fighters()) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 40, 10));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("\ue613").withStyle((s) -> s.withFont(new ResourceLocation("groidcinematics", "cinder/original_bosses")))));
         }

         Vec3 at = this.phaseTwoPoint != null ? this.phaseTwoPoint : (this.spawnPoints.isEmpty() ? null : (Vec3)this.spawnPoints.get(0));
         if (at != null) {
            for(ServerPlayer p : this.level.players()) {
               if (p.position().distanceTo(at) <= 250.0D) {
                  p.connection.send(new ClientboundStopSoundPacket(id("slb.aw.music.1"), SoundSource.RECORDS));
               }
            }
         }
      }

      if (this.timer == 430) {
         this.poolHealth = 500000;
      }

      if (this.timer == 420 && this.phaseTwoPoint != null) {
         Player p = this.level.getNearestPlayer(this.phaseTwoPoint.x, this.phaseTwoPoint.y, this.phaseTwoPoint.z, 200.0D, false);
         float yaw = p == null ? this.phaseTwoYaw : CinderScript.yawTowards(this.phaseTwoPoint, p.getEyePosition());
         this.spawnWatcher(this.phaseTwoPoint, yaw);
      }

      if (this.timer >= 1) {
         --this.timer;
      }

   }

   private void updateBar() {
      int threshold = this.poolThreshold();
      int value = this.poolHealth - threshold;
      this.bar.setProgress(CinderBossEntity.healthProgress(value, 500000 - threshold));
      if (value < 1 && this.phase == 1) {
         this.phaseChange();
      }

      this.barTimer = 10;
      this.showBar();
   }

   private void phaseChange() {
      this.phase = 2;
      this.timer = 500;
      if (this.phaseTwoPoint != null) {
         this.sound(this.phaseTwoPoint, 75.0D, "slb.aw.music.2");
      }

      this.musicTimer = 6040;
   }

   void spawnAtRandomPoint() {
      if (!this.spawnPoints.isEmpty()) {
         Vec3 p = (Vec3)this.spawnPoints.get(this.level.random.nextInt(this.spawnPoints.size()));
         this.spawnWatcher(p, this.level.random.nextFloat() * 360.0F);
      }
   }

   public AbyssWatcherEntity spawnWatcher(Vec3 pos, float yaw) {
      AbyssWatcherEntity w = new AbyssWatcherEntity((EntityType)CinderRegistry.ABYSS_WATCHER.get(), this.level);
      w.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
      w.setYHeadRot(yaw);
      w.joinEncounter(this);
      if (this.live.isEmpty()) {
         this.anchor = pos;
      }

      this.level.addFreshEntity(w);
      CinderArenas.markActive(this.level, pos, "aw");
      return w;
   }

   void watcherRemoved(AbyssWatcherEntity w) {
      if (this.fighters().isEmpty()) {
         this.bar.removeAllPlayers();
      }

      if (this.timer < 2001 && this.phase != 2) {
         this.timer += 300;
      }

      if (this.timer >= 2001) {
         this.spawnAtRandomPoint();
      }

   }

   public void hurtPool(int amount) {
      this.poolHealth -= amount;
   }

   void track(AbyssWatcherEntity w, boolean loaded) {
      if (loaded) {
         this.live.add(w);
      } else {
         this.live.remove(w);
      }

   }

   List<AbyssWatcherEntity> watchers() {
      List<AbyssWatcherEntity> out = new ArrayList();

      for(AbyssWatcherEntity w : this.live) {
         if (w.isAlive() && !w.isRemoved()) {
            out.add(w);
         }
      }

      return out;
   }

   List<ServerPlayer> fighters() {
      return this.level.players().stream().filter((p) -> FightScores.get(p, "in_boss_fight") == 6 && this.covers(p.position())).toList();
   }

   void showBar() {
      List<AbyssWatcherEntity> ws = this.watchers();
      boolean barActive = this.phase >= 1 && !ws.isEmpty();
      CinderBossEntity.syncBar(this.bar, this.level, (p) -> barActive && ws.stream().anyMatch((w) -> w.distanceToSqr(p) <= 4096.0D));
      this.bossMusic.sync(this.level, this.phase >= 1, (p) -> ws.stream().anyMatch((w) -> w.distanceToSqr(p) <= 4096.0D) || this.phase == 2 && this.phaseTwoPoint != null && p.position().distanceToSqr(this.phaseTwoPoint) <= 4096.0D, (p) -> this.phase == 2 ? "slb.aw.music.2" : "slb.aw.music.1");
   }

   private void sound(Vec3 at, double radius, String id) {
   }

   void sendMusic(ServerPlayer p) {
      this.showBar();
   }

   private static ResourceLocation id(String sound) {
      return new ResourceLocation("groidcinematics", sound);
   }

   static AABB around(Vec3 c, double r) {
      return (new AABB(c, c)).inflate(r);
   }

   private static final class CinderBoss {
      static final int POOL = 500000;
   }
}
