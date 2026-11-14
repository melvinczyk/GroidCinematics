package com.groid.cinematics.added.soulslike.cinder.lo;

import com.groid.cinematics.added.soulslike.cinder.BossMusic;
import com.groid.cinematics.added.soulslike.cinder.CinderArenas;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.CinderConfig;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class LothricEntity extends CinderBossEntity {
   public static final int FIGHT_ID = 1;
   public static final String RIG = "lothran_boss_test_1";
   private static final CinderScript.ClipTable CLIPS = new CinderScript.ClipTable() {
      public Map<String, int[]> clips() {
         return LoClips.CLIPS;
      }

      public List<String> tickOrder() {
         return LoClips.TICK_ORDER;
      }

      public void frame(CinderScript s, String clip, int tick) {
         LoClips.frame(s, clip, tick);
      }
   };
   private static final EntityDataAccessor<Integer> CLIP_START = SynchedEntityData.defineId(LothricEntity.class, EntityDataSerializers.INT);
   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Lothric, Lord of Light").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), BossBarColor.RED, BossBarOverlay.PROGRESS);
   private boolean barActive;
   private final BossMusic bossMusic = new BossMusic();
   private boolean fightRunning;
   private Vec3 deathDrop;
   private Vec3 home;
   private float homeYaw;
   private final List<Vec3> detectMarkers = new ArrayList();
   private Vec3 cutsceneMarker;
   private Vec3 doorMarker;
   private final List<Vec3> arenaPoints = new ArrayList();
   private Vec3 jumpMk;
   private Vec3 jump2Mk;
   private Vec3 facingMk;
   private LivingEntity jumpTarget;
   private final Set<String> cuedThisTick = new HashSet();
   private int cueTick = -1;
   private static final int SPIN_TURN_TIMEOUT = 100;
   private int spinTicksSinceTurn;
   static final double DETECT_RADIUS_CASTLE = 10.0D;
   static final double DETECT_RADIUS_STANDALONE = 15.0D;

   public LothricEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, CLIPS);
      this.xpReward = 700;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CLIP_START, 0);
   }

   protected CinderScript createScript(CinderScript.ClipTable clips) {
      return new LothricEntity.Script(this, clips);
   }

   public String sourceBoss() {
      return "lo";
   }

   public String assetName() {
      return "lothric";
   }

   public int fightId() {
      return 1;
   }

   public CinderConfig.Boss configBoss() {
      return CinderConfig.Boss.LOTHRIC;
   }

   protected int vanillaHealthSpan() {
      return CinderConfig.Boss.LOTHRIC.health();
   }

   protected void showClip(String clip) {
      super.showClip(clip);
      this.entityData.set(CLIP_START, (int)this.level().getGameTime());
   }

   public int clipStart() {
      return this.entityData.get(CLIP_START);
   }

   public void setArena(List<Vec3> detect, Vec3 cutscene, List<Vec3> points, Vec3 door) {
      this.detectMarkers.clear();
      this.detectMarkers.addAll(detect);
      this.cutsceneMarker = cutscene;
      this.doorMarker = door;
      this.arenaPoints.clear();
      this.arenaPoints.addAll(points);
   }

   protected void onFirstTick() {
      if (this.home == null) {
         this.home = this.position();
         this.homeYaw = this.getYRot();
      }

      int cfg = CinderConfig.Boss.LOTHRIC.health();
      this.script.set("lothran_health", 500000 - cfg);
      this.script.set("phase_3_health", 500000 - cfg + cfg / 3);
      this.script.set("phase_2_health", 500000 - cfg + 2 * (cfg / 3));
      this.script.set("boss_number", 1);
      this.script.set("boss_phase", 1);
      this.script.set("boss_health", 500000);
      this.script.set("boss_previous_health", 500000);
      this.script.set("boss_start_initialized", 0);
      this.script.set("boss_difficulty", 2);

      for(String s : new String[]{"combo_meter", "rng_number", "range_type", "facing_target", "spinning_meter", "spinning_active", "light_wave_meter", "light_slam_meter", "teleport_boolean", "jump_to_marker", "cutscene_timer"}) {
         this.script.set(s, 0);
      }

      this.script.set("lothran_weapon_element", 1);
      this.script.play("idle_loop");
   }

   protected void mainTick() {
      this.main();
      this.rosterTick();
      this.updatePresentation();
   }

   protected void onRemovedByCommand() {
      this.bossRemove();
   }

   protected boolean killByCommand() {
      if (this.deathDrop == null && !this.script.isPlaying("death")) {
         this.script.pauseAll();
         this.script.play("death");
      }

      return true;
   }

   private void main() {
      if (this.script.in("facing_target", 1, 1)) {
         this.turnTowards(this.nearest(0.1D, 75.0D), true);
      }

      if (this.script.in("spinning_active", 1, 1) && !this.script.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         this.spinning();
      } else if (!this.script.in("spinning_active", 1, 1)) {
         this.spinTicksSinceTurn = 0;
      }

      if (this.script.in("light_slam_meter", 100, 110)) {
         this.lightSlam();
      }

      if (this.hitboxActive()) {
         this.script.set("boss_health", this.poolHealth());
      }

      if (this.script.in("cutscene_timer", 1, 500)) {
         this.secondPhaseCutscene();
      }

      if (this.script.in("cutscene_timer", 501, 1000)) {
         this.thirdPhaseCutscene();
      }

      if (this.script.in("jump_to_marker", 1, 4)) {
         this.jumpToMarker();
      }

      this.followFloor();
      if (this.script.get("boss_health") < this.script.get("boss_previous_health")) {
         this.script.sound("slb.aw.hurt", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      }

      this.script.set("boss_previous_health", this.script.get("boss_health"));
      int threshold = this.script.get("lothran_health");
      this.bar.setProgress(healthProgress(this.script.get("boss_health") - threshold, 500000 - threshold));
      int health = this.script.get("boss_health");
      if (health >= 1 && health <= threshold && !this.script.isPlaying("death")) {
         this.script.pauseAll();
         this.script.play("death");
      }

   }

   private void spinning() {
      this.script.set("facing_target", 0);
      double ahead = this.script.in("spinning_meter", Integer.MIN_VALUE, 1) ? 1.0D : 6.0D;
      if (!this.free(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.5D, ahead)) || ++this.spinTicksSinceTurn >= 100) {
         this.spinningChangeDirection();
      }

      double step = (this.script.in("boss_phase", 3, 3) ? 1.1D : 0.9D) * CinderConfig.CHASE_SPEED;
      this.script.tpLocal(0.0D, 0.0D, step);
   }

   private void spinningChangeDirection() {
      this.spinTicksSinceTurn = 0;
      this.script.add("spinning_meter", 1);
      if (this.script.in("spinning_meter", 3, Integer.MAX_VALUE)) {
         this.script.play(this.script.in("boss_phase", 3, 3) ? "fast_end_heavy_swing" : "end_heavy_swing");
      }

      if (this.script.in("spinning_meter", 1, Integer.MAX_VALUE)) {
         if (!this.inFight(3.0D, 50.0D).isEmpty()) {
            LivingEntity t = this.nearest(0.0D, 75.0D);
            if (t != null) {
               this.face(t.position());
            }
         } else {
            Vec3 far = this.furthestPoint(this.position(), 50.0D);
            if (far != null) {
               this.face(far);
            }
         }
      }

   }

   private void jumpToMarker() {
      int mode = this.script.get("jump_to_marker");
      if (mode <= 2) {
         for(int i = 0; i < 2 && this.script.in("jump_to_marker", 1, 2); ++i) {
            if (this.jumpMk == null) {
               this.script.set("jump_to_marker", 0);
               return;
            }

            Vec3 next = toward(this.position(), this.jumpMk, 2.5D);
            float yaw = this.jumpTarget != null && this.jumpTarget.isAlive() ? CinderScript.yawTowards(next, this.jumpTarget.position()) : this.getYRot();
            this.glide(next, yaw);
            if (this.position().distanceTo(this.jumpMk) <= 1.25D) {
               this.jumpToMarkerEnd();
            }
         }
      } else {
         if (this.jump2Mk == null) {
            this.script.set("jump_to_marker", 0);
            return;
         }

         Vec3 next = toward(this.position(), this.jump2Mk, 1.0D);
         this.glide(next, this.facingMk != null ? CinderScript.yawTowards(next, this.facingMk) : this.getYRot());
         if (this.position().distanceTo(this.jump2Mk) <= 0.5D) {
            this.jumpToMarkerEnd();
         }
      }

   }

   private void jumpToMarkerEnd() {
      int mode = this.script.get("jump_to_marker");
      if (mode >= 3 && this.jump2Mk != null) {
         this.glide(this.jump2Mk, this.facingMk != null ? CinderScript.yawTowards(this.jump2Mk, this.facingMk) : this.getYRot());
      }

      if (mode == 1 && this.jumpMk != null) {
         this.jump2Mk = this.jumpMk.add(0.0D, -3.0D, 0.0D);
      }

      if (mode == 2 && this.jumpMk != null) {
         this.jump2Mk = this.jumpMk.add(0.0D, -1.0D, 0.0D);
      }

      if (mode >= 3) {
         this.jumpTarget = null;
      }

      if (mode <= 2) {
         this.jumpMk = null;
      }

      if (mode >= 3) {
         this.jump2Mk = null;
         this.facingMk = null;
      }

      if (mode == 3) {
         this.script.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      this.script.set("jump_to_marker", 0);
   }

   private void lightSlam() {
      int m = this.script.get("light_slam_meter");
      double[][] var10000;
      switch (m) {
         case 108:
            var10000 = new double[][]{{3.0D, 2.0D}, {0.0D, 2.0D}, {-3.0D, 2.0D}, {6.0D, 5.0D}, {6.0D, 8.0D}, {6.0D, 11.0D}, {-6.0D, 5.0D}, {-6.0D, 8.0D}, {-6.0D, 11.0D}, {3.0D, 14.0D}, {0.0D, 14.0D}, {-3.0D, 14.0D}};
            break;
         case 109:
            var10000 = new double[][]{{0.0D, 11.0D}, {0.0D, 5.0D}, {3.0D, 8.0D}, {-3.0D, 8.0D}, {3.0D, 11.0D}, {-3.0D, 11.0D}, {3.0D, 5.0D}, {-3.0D, 5.0D}};
            break;
         case 110:
            var10000 = new double[][]{{0.0D, 8.0D}};
            break;
         default:
            var10000 = new double[0][];
      }

      double[][] grid = var10000;

      for(double[] g : grid) {
         this.wave(CinderScript.local(this.position(), this.getYRot(), 0.0F, g[0], 0.5D, g[1]), 0, true);
      }

      if (m == 108) {
         this.script.set("light_slam_meter", 1);
      }

      this.script.sub("light_slam_meter", 1);
   }

   private void secondPhaseCutscene() {
      int t = this.script.get("cutscene_timer");
      if (t == 450) {
         this.place(this.cutsceneStand(), this.getYRot());
      }

      if (t == 450) {
         this.script.set("boss_phase", 2);
         this.script.set("combo_meter", 0);
      }

      if (t == 449) {
         this.script.play("tp_in_direct_attack");
         this.script.set("cutscene_timer", 0);
      }

      this.script.sub("cutscene_timer", 1);
   }

   private void thirdPhaseCutscene() {
      int t = this.script.get("cutscene_timer");
      if (t == 999) {
         this.place(this.cutsceneStand(), this.cutsceneYaw(this.cutsceneStand()));
      }

      if (t == 900) {
         this.script.play("cutscene_part1");
      }

      if (t >= 600 && t <= 890) {
         this.script.particle("end_rod", false, 0.0D, 1.0D, 0.0D, 0.2D, 0.5D, 0.2D, 2.0D, 10);

         for(LivingEntity e : this.inFight(0.0D, 10.0D)) {
            float yaw = CinderScript.yawTowards(e.position(), this.position());
            Vec3 behind = CinderScript.local(e.position(), yaw, 0.0F, 0.0D, 0.5D, -0.4D);
            if (this.free(behind)) {
               e.teleportTo(behind.x, e.getY(), behind.z);
            }
         }
      }

      this.script.sub("cutscene_timer", 1);
   }

   private void cue(String where) {
      if (this.cueTick != this.tickCount) {
         this.cuedThisTick.clear();
         this.cueTick = this.tickCount;
      }

      if (this.cuedThisTick.add(where)) {
         if (where.equals("hitbox/mount")) {
            this.cuedThisTick.remove(where);
            if (this.fightRunning && !this.script.isPlaying("death")) {
               this.setHitbox(true);
            }

         } else {
            switch (where) {
               case "idle_loop/leaf_90_effects_0":
                  this.detect();
                  break;
               case "idle_end_tp_away/leaf_32_effects_0":
                  this.newHitbox();
                  break;
               case "idle_end_tp_away/leaf_37_effects_0":
                  this.createBar();
                  this.setHitbox(true);
                  break;
               case "idle_tp_in/leaf_0_effects_0":
               case "death/leaf_0_effects_0":
                  this.setHitbox(false);
               case "death/leaf_62_effects_0":
                  break;
               case "cutscene_part1/leaf_0_effects_0":
                  this.place(this.cutsceneHover(), this.cutsceneYaw(this.cutsceneHover()));
                  this.setHitbox(false);
                  break;
               case "cutscene_part2/leaf_192_effects_0":
               case "alternate_cutscene_part2/leaf_192_effects_0":
                  Level var15 = this.level();
                  if (var15 instanceof ServerLevel) {
                     ServerLevel sl = (ServerLevel)var15;
                     sl.setWeatherParameters(0, 6000, true, true);
                  }

                  this.bar.setName(Component.literal("Lothric, Lord of Cinder").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}));
                  break;
               case "cutscene_part3/leaf_33_effects_0":
                  this.setHitbox(true);
                  break;
               case "end_heavy_swing/leaf_20_effects_0":
               case "slam_down/leaf_13_effects_0":
               case "light_slam_down/leaf_13_effects_0":
               case "fast_end_heavy_swing/leaf_13_effects_0":
               case "fast_slam_down/leaf_15_effects_0":
               case "fast_light_slam_down/leaf_15_effects_0":
               case "fast_tp_in_slam_down/leaf_29_effects_0":
                  if (this.script.in("combo_meter", Integer.MIN_VALUE, 2)) {
                     this.script.fn("lothran/swing_attack_decider");
                  }
                  break;
               case "end_swing_attack/leaf_12_effects_0":
                  if (this.script.in("boss_phase", 2, 3) && this.script.in("combo_meter", Integer.MIN_VALUE, 2)) {
                     this.script.fn("lothran/slam_attack_decider");
                  }
                  break;
               case "fast_end_swing_attack/leaf_8_effects_0":
                  if (this.script.in("combo_meter", Integer.MIN_VALUE, 2)) {
                     this.script.fn("lothran/slam_attack_decider");
                  }
                  break;
               case "above_attack/leaf_0_effects_0":
               case "fast_above_attack/leaf_0_effects_0":
                  this.leapFrom(3.0D, 5.0D, false);
                  break;
               case "alternate_above_attack/leaf_0_effects_0":
                  this.leapFrom(3.0D, 5.0D, false);
                  this.faceNearest();
                  break;
               case "direct_attack/leaf_0_effects_0":
               case "fast_direct_attack/leaf_0_effects_0":
               case "alternate_direct_attack/leaf_0_effects_0":
                  this.leapFrom(1.0D, 5.0D, true);
                  break;
               case "fast_light_above_attack/leaf_0_effects_0":
                  this.leapFrom(3.0D, 8.0D, true);
                  break;
               case "above_attack/leaf_15_effects_0":
               case "alternate_above_attack/leaf_20_effects_0":
               case "fast_above_attack/leaf_15_effects_0":
               case "fast_light_above_attack/leaf_16_effects_0":
                  this.facingMk = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, -3.0D, 6.0D);
                  break;
               case "direct_attack/leaf_10_effects_0":
               case "fast_direct_attack/leaf_10_effects_0":
               case "alternate_direct_attack/leaf_15_effects_0":
                  this.facingMk = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, -1.0D, 6.0D);
                  break;
               case "tp_in_heavy_swing/leaf_0_effects_0":
               case "tp_in_over_head/leaf_0_effects_0":
               case "tp_in_swing_attack/leaf_0_effects_0":
               case "fast_tp_in_heavy_swing/leaf_0_effects_0":
               case "fast_tp_in_over_head/leaf_0_effects_0":
               case "fast_tp_in_swing_attack/leaf_0_effects_0":
                  this.tpBesideFighter();
                  break;
               case "tp_in_slam_down/leaf_0_effects_0":
               case "fast_tp_in_slam_down/leaf_0_effects_0":
                  LivingEntity p = this.random(0.0D, 75.0D);
                  if (p != null) {
                     this.place(p.position(), this.getYRot());
                  }

                  this.faceNearest();
                  break;
               case "tp_in_above_attack/leaf_0_effects_0":
               case "tp_in_direct_attack/leaf_0_effects_0":
               case "fast_tp_in_above_attack/leaf_0_effects_0":
               case "fast_tp_in_direct_attack/leaf_0_effects_0":
                  this.tpToFarPoint(75.0D, 100.0D, true);
                  break;
               case "light_wave/leaf_0_effects_0":
               case "fast_light_wave/leaf_0_effects_0":
                  this.tpToFarPoint(50.0D, 50.0D, false);
                  break;
               case "light_slam_down/leaf_0_effects_0":
                  this.faceNearest();
                  this.wave(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, 8.0D), 1, false);
                  break;
               case "fast_light_slam_down/leaf_2_effects_0":
               case "followup_fast_light_slam_down/leaf_0_effects_0":
                  if (where.startsWith("followup") || this.script.in("light_slam_meter", 0, Integer.MAX_VALUE)) {
                     this.faceNearest();
                  }

                  if (this.script.in("light_slam_meter", 0, Integer.MAX_VALUE)) {
                     this.wave(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.1D, 8.0D), 22, true);
                  }
                  break;
               case "followup_fast_light_slam_down/leaf_15_effects_0":
                  if (!this.inFight(9.1D, 75.0D).isEmpty() && this.script.chance(0.5D)) {
                     this.script.set("rng_number", 1);
                  }
                  break;
               case "fast_light_slam_down/leaf_1_effects_0":
                  for(double z : new double[]{2.0D, 5.0D, 8.0D}) {
                     for(LivingEntity e : this.fightersNear(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, z), 1.5D)) {
                        this.hit(e, 7.0F);
                     }
                  }
                  break;
               case "spinning/leaf_5_effects_0":
                  this.spinHit(6.0F);
                  break;
               case "fast_spinning/leaf_0_effects_0":
               case "fast_spinning/leaf_4_effects_0":
                  this.spinHit(5.0F);
                  break;
               case "tp_in_slam_down/leaf_36_effects_0":
               case "fast_tp_in_slam_down/leaf_22_effects_0":
                  for(LivingEntity e : this.playersNear(this.position(), 3.0D)) {
                     if (!(e instanceof CinderBossEntity)) {
                        this.hit(e, 10.0F);
                     }
                  }
                  break;
               default:
                  LOGGER.debug("Lothric: unported cue {}", where);
            }

         }
      }
   }

   private void detect() {
      List<Vec3> points = this.detectMarkers.isEmpty() ? List.of(this.home != null ? this.home : this.position()) : this.detectMarkers;
      double r = this.detectMarkers.isEmpty() ? 15.0D : 10.0D;
      boolean any = false;

      for(Vec3 d : points) {
         for(LivingEntity e : fightersIn(this.level(), (new AABB(d, d)).inflate(r), (ex) -> ex.position().distanceTo(d) <= r && canFight(ex))) {
            if (!(e instanceof Player) || this.allowsPlayerJoin()) {
               FightScores.set(e, "in_boss_fight", 1);
               any = true;
            }
         }
      }

      if (any) {
         this.rangeDecider(true);
      }

   }

   private void leapFrom(double up, double ahead, boolean faceClose) {
      LivingEntity p = this.furthest(0.0D, 50.0D);
      if (p != null) {
         float yaw = CinderScript.yawTowards(p.position(), this.getEyePosition());
         this.jumpMk = CinderScript.local(p.position(), yaw, 0.0F, 0.0D, up, ahead);
         this.jumpTarget = p;
         if (faceClose) {
            LivingEntity close = (LivingEntity)this.inFight(4.9D, 5.3D).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (close != null) {
               this.face(close.position());
            }
         }

      }
   }

   private void tpBesideFighter() {
      LivingEntity p = this.random(0.0D, 75.0D);
      if (p != null) {
         float yaw = CinderScript.yawTowards(p.position(), this.getEyePosition());
         if (this.script.chance(0.5D) && this.free(CinderScript.local(p.position(), yaw, 0.0F, 0.0D, 0.5D, -5.0D))) {
            Vec3 at = CinderScript.local(p.position(), yaw, 0.0F, 0.0D, 0.0D, -5.0D);
            LivingEntity look = this.nearestTo(at, 75.0D);
            this.place(at, look != null ? CinderScript.yawTowards(at, look.position()) : yaw);
            this.script.set("teleport_boolean", 1);
         }

         if (this.script.in("teleport_boolean", 0, 0)) {
            Vec3 at = CinderScript.local(p.position(), yaw, 0.0F, 0.0D, 0.0D, 5.0D);
            LivingEntity look = this.nearestTo(at, 75.0D);
            this.place(at, look != null ? CinderScript.yawTowards(at, look.position()) : yaw + 180.0F);
         }

      }
   }

   private void tpToFarPoint(double fighterRange, double pointRange, boolean faceFurthest) {
      LivingEntity p = this.random(0.0D, fighterRange);
      if (p != null) {
         Vec3 point = this.furthestPoint(p.position(), pointRange);
         if (point != null) {
            List<LivingEntity> all = this.inFight(0.0D, 100.0D);
            LivingEntity look = (LivingEntity)all.stream().max(Comparator.comparingDouble((e) -> faceFurthest ? e.position().distanceToSqr(point) : -e.position().distanceToSqr(point))).orElse(null);
            this.place(point, look != null ? CinderScript.yawTowards(point, look.position()) : this.getYRot());
         }
      }
   }

   private void spinHit(float amount) {
      for(LivingEntity e : this.inFightAround(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, 1.0D), 4.5D)) {
         this.hit(e, amount);
      }

   }

   private void wave(Vec3 at, int meter, boolean ice) {
      Level var5 = this.level();
      if (var5 instanceof ServerLevel sl) {
         CinderRigEntity.spawnLothricWave(sl, this, at, this.getYRot(), meter, this.script.get("lothran_weapon_element"), ice);
      }

   }

   private void handFn(String name) {
      switch (name) {
         case "lothran/main":
            this.main();
            break;
         case "lothran/init":
            this.onFirstTick();
            break;
         case "lothran/boss_start":
            this.bossStart();
            break;
         case "lothran/boss_bar":
            this.createBar();
            break;
         case "lothran/boss_reset":
            this.bossReset();
            break;
         case "lothran/boss_died":
            this.bossDied();
            break;
         case "lothran/range_decider":
            this.rangeDecider(false);
            break;
         case "lothran/start_range_decider":
            this.rangeDecider(true);
         case "lothran/player_start":
         case "lothran/player_entering_fight":
         case "lothran/player_advancement":
         case "lothran/epicfight_stamina":
         case "lothran/obtain_random_incantation":
         case "lothran/light_wave":
            break;
         case "lothran/spinning":
            this.spinning();
            break;
         case "lothran/spinning_change_direction":
            this.spinningChangeDirection();
            break;
         case "lothran/jump_to_marker":
            this.jumpToMarker();
            break;
         case "lothran/jump_to_marker_end":
            this.jumpToMarkerEnd();
            break;
         case "lothran/light_slam":
            this.lightSlam();
            break;
         case "lothran/second_phase_cutscene":
            this.secondPhaseCutscene();
            break;
         case "lothran/third_phase_cutscene":
         case "lothran/third_phase_cutscene/main":
            this.thirdPhaseCutscene();
            break;
         default:
            if (name.startsWith("lothran/swing_attack_dmg/")) {
               this.swingDamage();
            } else if (name.startsWith("lothran/slam_down_dmg/")) {
               this.slamDamage();
            } else {
               LOGGER.debug("Lothric: unported function {}", name);
            }
      }

   }

   private void rangeDecider(boolean start) {
      this.script.set("range_type", 0);
      if (start) {
         this.script.set("boss_start_initialized", 1);
      }

      boolean far = !this.inFight(7.1D, 250.0D).isEmpty();
      boolean near = !this.inFight(0.0D, 7.1D).isEmpty();
      if (this.script.in("boss_phase", 1, 1)) {
         if (far) {
            this.script.set("range_type", 3);
         }

         if (near) {
            this.script.set("range_type", 1);
         }
      } else {
         if (far) {
            this.script.set("range_type", 3);
         }

         if (near) {
            this.script.sub("range_type", 1);
         }

         if (this.script.in("range_type", Integer.MIN_VALUE, -1)) {
            this.script.set("range_type", 1);
         }
      }

   }

   private void bossStart() {
      this.fightRunning = true;
      this.lockBattleKind();
      this.script.pauseClip("idle_loop");
      this.script.fn("lothran/idle_end_decider");
      CinderArenas.lothricFogWall(this, true);
      this.script.set("boss_difficulty", 2);
      this.script.set("music_timer", 6040);
   }

   private void swingDamage() {
      Vec3 spared = CinderScript.local(this.position(), this.getYRot(), 0.0F, -4.0D, 0.0D, -16.0D);

      for(LivingEntity e : this.fightersNear(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, 1.0D), 6.5D)) {
         if (e.position().distanceTo(spared) > 16.0D) {
            this.hit(e, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}));
         }
      }

   }

   private void slamDamage() {
      for(double z : new double[]{2.0D, 5.0D, 8.0D}) {
         for(LivingEntity e : this.fightersNear(CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, z), 1.5D)) {
            this.hit(e, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}));
         }
      }

   }

   private void bossReset() {
      this.fightRunning = false;
      this.endRetreat();
      this.unlockBattleKind();
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         sl.setWeatherParameters(6000, 0, false, false);
      }

      this.removeBar();
      this.leaveAll();
      CinderArenas.lothricFogWall(this, false);
      this.jumpMk = this.jump2Mk = this.facingMk = null;
      this.jumpTarget = null;
      this.script.pauseAll();
      this.setHitbox(false);
      if (this.home != null) {
         this.place(this.home, this.homeYaw);
      }

      this.originalVariant("default");
      this.bar.setName(Component.literal("Lothric, Lord of Light").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}));
      super.setHealth(this.getMaxHealth());
      this.onFirstTick();
   }

   private void bossDied() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         sl.setWeatherParameters(6000, 0, false, false);

         for(ServerPlayer p : sl.players()) {
            if (!(p.distanceTo(this) > 75.0F) && FightScores.get(p, "in_boss_fight") == 1) {
               p.connection.send(new ClientboundSetTitlesAnimationPacket(30, 60, 30));
               if (p.level().dimension() != com.groid.cinematics.memory.MemoryRealm.DIM)   // GROID: no words on screen in a memory
                  p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("LORD OF CINDER FALLEN").withStyle(ChatFormatting.GOLD)));
               CinderArenas.grant(p, "defeat_lothric");
            }
         }
      }

      this.script.sound("slb.boss_slain", "voice", 75.0D, 0.0D, 1.0F, 1.0F);
      this.removeBar();
      this.leaveAll();
      this.fightRunning = false;
      this.deathDrop = this.position();
      CinderArenas.lothricDefeated(this);
   }

   private void leaveAll() {
      for(LivingEntity e : this.fightersNear(this.position(), 75.0D)) {
         if (FightScores.get(e, "in_boss_fight") == 1) {
            FightScores.set(e, "in_boss_fight", 0);
         }
      }

   }

   private void bossRemove() {
      this.removeBar();
      this.fightRunning = false;
   }

   private void rosterTick() {
      if (this.tickCount % 10 == 0 && this.isAlive() && this.fightRunning) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)var2;

            for(ServerPlayer p : sl.players()) {
               boolean in = FightScores.get(p, "in_boss_fight") == 1;
               if (in && !p.isAlive()) {
                  FightScores.set(p, "in_boss_fight", 0);
               } else if (!in && this.allowsPlayerJoin() && canFight(p) && p.distanceTo(this) <= 75.0F) {
                  FightScores.set(p, "in_boss_fight", 1);
               }
            }

            if (this.updateRetreat(this.anyoneToFight(75.0D), (String)null)) {
               this.bossReset();
            }

            return;
         }
      }

   }

   private void createBar() {
      this.bar.setProgress(1.0F);
      this.barActive = true;
      this.updatePresentation();
   }

   private void removeBar() {
      this.bar.removeAllPlayers();
      this.barActive = false;
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         this.bossMusic.clear(sl);
      }

   }

   private void updatePresentation() {
      Level active = this.level();
      if (active instanceof ServerLevel sl) {
         boolean active2 = this.barActive && this.isAlive() && this.fightRunning;
         double r = 64.0D;
         syncBar(this.bar, sl, (p) -> active2 && p.distanceToSqr(this) <= r * r);
         boolean third = this.script.in("boss_phase", 3, 3);
         this.bossMusic.sync(sl, this.position(), active2, (p) -> third ? "slb.lothran.music.3" : "slb.lothran.music.1");
      }
   }

   public void onRemovedFromWorld() {
      this.bar.removeAllPlayers();
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         this.bossMusic.clear(sl);
      }

      super.onRemovedFromWorld();
   }

   private List<LivingEntity> inFight(double lo, double hi) {
      return this.inFightWithin(this.position(), lo, hi);
   }

   private List<LivingEntity> inFightAround(Vec3 c, double r) {
      return this.inFightWithin(c, 0.0D, r);
   }

   private List<LivingEntity> inFightWithin(Vec3 c, double lo, double hi) {
      return fightersIn(this.level(), (new AABB(c, c)).inflate(hi), (e) -> e != this && canFight(e) && FightScores.get(e, "in_boss_fight") == 1 && e.position().distanceTo(c) >= lo && e.position().distanceTo(c) <= hi);
   }

   private LivingEntity nearest(double lo, double hi) {
      return (LivingEntity)this.inFight(lo, hi).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
   }

   private LivingEntity nearestTo(Vec3 c, double r) {
      return (LivingEntity)this.inFightWithin(c, 0.0D, r).stream().min(Comparator.comparingDouble((e) -> e.position().distanceToSqr(c))).orElse(null);
   }

   private LivingEntity furthest(double lo, double hi) {
      return (LivingEntity)this.inFight(lo, hi).stream().max(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
   }

   private LivingEntity random(double lo, double hi) {
      List<LivingEntity> all = this.inFight(lo, hi);
      return all.isEmpty() ? null : (LivingEntity)all.get(this.getRandom().nextInt(all.size()));
   }

   private void faceNearest() {
      LivingEntity t = this.nearest(0.0D, 75.0D);
      if (t != null) {
         this.face(t.position());
      }

   }

   private void face(Vec3 at) {
      this.script.face(CinderScript.yawTowards(this.position(), at), 0.0F);
   }

   private List<Vec3> points(Vec3 c) {
      if (!this.arenaPoints.isEmpty()) {
         return this.arenaPoints;
      } else {
         List<Vec3> out = new ArrayList();

         for(int i = 0; i < 24 && out.size() < 8; ++i) {
            double a = this.getRandom().nextDouble() * Math.PI * 2.0D;
            double r = 20.0D + this.getRandom().nextDouble() * 5.0D;
            Vec3 p = this.ground(c.add(Math.cos(a) * r, 0.0D, Math.sin(a) * r));
            if (Math.abs(p.y - c.y) <= 12.0D && this.roomFor(p)) {
               out.add(p);
            }
         }

         if (out.isEmpty()) {
            out.add(c);
         }

         return out;
      }
   }

   private boolean roomFor(Vec3 p) {
      AABB box = this.getType().getDimensions().makeBoundingBox(p);
      return this.level().noCollision(this, box) && !this.level().containsAnyLiquid(box);
   }

   private void followFloor() {
      if (this.script.get("jump_to_marker") == 0 && this.script.get("cutscene_timer") <= 0) {
         for(String c : this.script.activeClips()) {
            if (c.contains("cutscene") || c.equals("death") || c.contains("above_attack") || c.contains("direct_attack")) {
               return;
            }
         }

         Vec3 p = this.position();
         if (!this.free(p.add(0.0D, 0.05D, 0.0D))) {
            if (this.free(p.add(0.0D, 1.05D, 0.0D))) {
               this.moveTo(p.x, Math.min(Math.floor(p.y) + 1.0D, p.y + 0.25D), p.z, this.getYRot(), this.getXRot());
            }

         } else {
            for(int i = 0; i < 2 && this.free(this.position().add(0.0D, -0.05D, 0.0D)); ++i) {
               Vec3 q = this.position();
               this.moveTo(q.x, q.y - 0.25D, q.z, this.getYRot(), this.getXRot());
               if (!this.free(this.position().add(0.0D, -0.01D, 0.0D))) {
                  this.moveTo(q.x, Math.floor(q.y), q.z, this.getYRot(), this.getXRot());
                  break;
               }
            }

         }
      }
   }

   private Vec3 furthestPoint(Vec3 from, double range) {
      return (Vec3)this.points(from).stream().filter((p) -> p.distanceTo(from) <= range).max(Comparator.comparingDouble((p) -> p.distanceToSqr(from))).orElse(null);
   }

   private Vec3 cutsceneStand() {
      return this.cutsceneMarker != null ? this.cutsceneMarker.add(0.0D, -10.0D, 0.0D) : (this.home != null ? this.home : this.position());
   }

   private float cutsceneYaw(Vec3 at) {
      return this.doorMarker != null ? CinderScript.yawTowards(at, this.doorMarker) : this.homeYaw;
   }

   private Vec3 cutsceneHover() {
      return this.cutsceneMarker != null ? this.cutsceneMarker : (this.home != null ? this.home : this.position());
   }

   private boolean free(Vec3 p) {
      BlockPos pos = BlockPos.containing(p);
      BlockState s = this.level().getBlockState(pos);
      return s.isAir() || s.is(Blocks.LIGHT) || s.getCollisionShape(this.level(), pos).isEmpty();
   }

   private Vec3 ground(Vec3 p) {
      for(int i = 0; i < 16 && this.free(p.add(0.0D, -0.5D, 0.0D)); ++i) {
         p = p.add(0.0D, -1.0D, 0.0D);
      }

      for(int i = 0; i < 16 && !this.free(p); ++i) {
         p = p.add(0.0D, 1.0D, 0.0D);
      }

      return new Vec3(p.x, Math.floor(p.y), p.z);
   }

   private static Vec3 toward(Vec3 from, Vec3 to, double step) {
      Vec3 d = to.subtract(from);
      double len = d.length();
      return len <= step ? to : from.add(d.scale(step / len));
   }

   private void place(Vec3 p, float yaw) {
      this.glide(p, yaw);
      this.markTeleport();
   }

   private void glide(Vec3 p, float yaw) {
      this.moveTo(p.x, p.y, p.z, yaw, 0.0F);
      this.setYHeadRot(yaw);
      this.setYBodyRot(yaw);
   }

   protected int glideSteps(int steps) {
      return Math.min(steps, 2);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.home != null) {
         tag.putDouble("LothricHomeX", this.home.x);
         tag.putDouble("LothricHomeY", this.home.y);
         tag.putDouble("LothricHomeZ", this.home.z);
         tag.putFloat("LothricHomeYaw", this.homeYaw);
      }

      ListTag det = new ListTag();

      for(Vec3 p : this.detectMarkers) {
         CompoundTag t = new CompoundTag();
         putVec(t, "P", p);
         det.add(t);
      }

      tag.put("LothricDetect", det);
      putVec(tag, "LothricCutscene", this.cutsceneMarker);
      putVec(tag, "LothricDoor", this.doorMarker);
      ListTag pts = new ListTag();

      for(Vec3 p : this.arenaPoints) {
         CompoundTag t = new CompoundTag();
         putVec(t, "P", p);
         pts.add(t);
      }

      tag.put("LothricPoints", pts);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("LothricHomeX")) {
         this.home = new Vec3(tag.getDouble("LothricHomeX"), tag.getDouble("LothricHomeY"), tag.getDouble("LothricHomeZ"));
         this.homeYaw = tag.getFloat("LothricHomeYaw");
      }

      this.detectMarkers.clear();

      for(Tag t : tag.getList("LothricDetect", 10)) {
         Vec3 p = getVec((CompoundTag)t, "P");
         if (p != null) {
            this.detectMarkers.add(p);
         }
      }

      this.cutsceneMarker = getVec(tag, "LothricCutscene");
      this.doorMarker = getVec(tag, "LothricDoor");
      this.arenaPoints.clear();

      for(Tag t : tag.getList("LothricPoints", 10)) {
         Vec3 p = getVec((CompoundTag)t, "P");
         if (p != null) {
            this.arenaPoints.add(p);
         }
      }

   }

   private static void putVec(CompoundTag tag, String key, Vec3 v) {
      if (v != null) {
         ListTag l = new ListTag();
         l.add(DoubleTag.valueOf(v.x));
         l.add(DoubleTag.valueOf(v.y));
         l.add(DoubleTag.valueOf(v.z));
         tag.put(key, l);
      }
   }

   private static Vec3 getVec(CompoundTag tag, String key) {
      if (!tag.contains(key)) {
         return null;
      } else {
         ListTag l = tag.getList(key, 6);
         return l.size() == 3 ? new Vec3(l.getDouble(0), l.getDouble(1), l.getDouble(2)) : null;
      }
   }

   private static final class Script extends CinderScript {
      private final LothricEntity boss;

      Script(LothricEntity boss, CinderScript.ClipTable clips) {
         super(boss, clips);
         this.boss = boss;
      }

      public void fn(String name) {
         if (!LoFunctions.call(this, name)) {
            this.boss.handFn(name);
         }

      }

      public void cue(String where) {
         this.boss.cue(where);
      }

      public void variant(String name) {
         this.boss.originalVariant(name);
      }

      protected void onClipStarted(String clip) {
         this.boss.showClip(clip);
      }

      public void effectRig(String rig) {
      }

      public void effectRigAtTarget(String rig) {
      }

      public void effectPlayNearest(String rig, String clip) {
      }

      public void removeRig() {
         this.boss.bossRemove();
         if (this.boss.deathDrop != null) {
            this.boss.scriptedDeath(this.boss.deathDrop);
         } else {
            this.boss.discard();
         }

      }

      public CinderScript.ScoreView global() {
         return (o) -> {
            int var10000;
            switch (o) {
               case "boss_difficulty":
                  var10000 = 2;
                  break;
               case "lothran_health":
                  var10000 = CinderConfig.Boss.LOTHRIC.health();
                  break;
               case "bossbars_enabled":
                  var10000 = 1;
                  break;
               default:
                  var10000 = 0;
            }

            return var10000;
         };
      }

      public Entity target() {
         return this.boss.nearest(0.0D, 75.0D);
      }

      public boolean hasTarget() {
         return this.boss.nearest(0.0D, 50.0D) != null;
      }

      public void pickRandomTarget(boolean excludeTeam) {
      }

      public void jumpMarker(Vec3 pos) {
         this.boss.jumpMk = pos;
      }

      protected void teleported() {
         this.boss.markTeleport();
      }

      public void resetHits(double radius) {
         this.boss.resetHitFlags(this.boss.position(), radius);
      }

      public void tpToRandomFighter() {
         LivingEntity p = this.boss.random(0.0D, 75.0D);
         if (p != null) {
            this.moveOwner(p.position(), this.boss.getYRot(), 0.0F);
         }

      }
   }
}
