package com.groid.cinematics.added.soulslike.cinder.aw;

import com.groid.cinematics.added.soulslike.cinder.CinderArenas;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.CinderConfig;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.cinder.script.LandingCues;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

public final class AbyssWatcherEntity extends CinderBossEntity {
   public static final int FIGHT_ID = 6;
   public static final double SCALE = 1.25D;
   private static final CinderScript.ClipTable CLIPS = new CinderScript.ClipTable() {
      public Map<String, int[]> landings() {
         return LandingCues.ABYSS_WATCHERS;
      }

      public Map<String, int[]> clips() {
         return AwClips.CLIPS;
      }

      public List<String> tickOrder() {
         return AwClips.TICK_ORDER;
      }

      public void frame(CinderScript s, String clip, int tick) {
         AwClips.frame(s, clip, tick);
      }
   };
   private boolean quietRemoval;
   private Vec3 deathDrop;
   private boolean commandKill;
   private AbyssWatchersEncounter encounter;

   public AbyssWatcherEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, CLIPS);
      this.xpReward = 500;
   }

   public CinderConfig.Boss configBoss() {
      return CinderConfig.Boss.ABYSS_WATCHERS;
   }

   public float visualScale() {
      return 1.25F;
   }

   protected int vanillaHealthSpan() {
      int cfg = CinderConfig.Boss.ABYSS_WATCHERS.health();
      AbyssWatchersEncounter enc = this.encounter();
      return enc != null && enc.phase() == 2 ? cfg : Math.max(1, cfg / 2);
   }

   protected CinderScript createScript(CinderScript.ClipTable clips) {
      return new AbyssWatcherEntity.Script(this, clips);
   }

   public String sourceBoss() {
      return "aw";
   }

   public boolean isWatcher() {
      return true;
   }

   public int fightId() {
      return 6;
   }

   public int number() {
      return this.script.get("abyss_watcher_number");
   }

   private String targetKey() {
      return targetKey(this.number());
   }

   protected String targetObjective() {
      return this.targetKey();
   }

   private static String targetKey(int n) {
      return "abyss_watcher_" + n + "_target";
   }

   public AbyssWatchersEncounter encounter() {
      if (this.encounter == null) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)var2;
            this.encounter = AbyssWatchersEncounter.near(sl, this.position());
         }
      }

      return this.encounter;
   }

   void joinEncounter(AbyssWatchersEncounter e) {
      this.encounter = e;
   }

   public void onAddedToWorld() {
      super.onAddedToWorld();
      if (this.encounter() != null) {
         this.encounter().track(this, true);
      }

   }

   public void onRemovedFromWorld() {
      if (this.encounter() != null) {
         this.encounter().track(this, false);
      }

      super.onRemovedFromWorld();
   }

   protected void onFirstTick() {
      AbyssWatchersEncounter enc = this.encounter();
      int phase = enc == null ? 0 : enc.phase();
      if (phase == 1) {
         this.script.play("spawning");
      }

      if (phase < 1) {
         this.script.play("idle");
      }

      if (phase == 2) {
         this.script.play("spawning2");
      }

      if (enc != null) {
         for(int n = 1; n <= 3 && this.number() < 1; ++n) {
            if (!enc.slotTaken[n]) {
               this.script.set("abyss_watcher_number", n);
               enc.slotTaken[n] = true;
            }
         }
      }

      if (this.number() < 1) {
         this.script.rngArg("in", 1);
         this.script.rngArg("in1", 3);
         this.script.rngRange();
         this.script.set("abyss_watcher_number", this.script.rngOut());
      }

      this.script.rngRange();
      this.script.set("boss_number", 11);
      this.script.set("movement_active", 1);
      if (this.number() <= 2) {
         this.addTag("abyss_team");
      }

      if (this.number() == 3) {
         this.prioritizeFellowWatcher();
      }

      if (this.number() == 3 && this.watchersNear(3.0D, (w) -> w.number() >= 1 && w.number() <= 2).isEmpty()) {
         this.setGlowingTag(true);
         Level board = this.level();
         if (board instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)board;
            ServerScoreboard board2 = sl.getScoreboard();
            PlayerTeam team = board2.getPlayerTeam("olaf");
            if (team == null) {
               team = board2.addPlayerTeam("olaf");
               team.setColor(ChatFormatting.DARK_RED);
            }

            board2.addPlayerToTeam(this.getScoreboardName(), team);
         }
      }

   }

   protected void mainTick() {
      this.retreatWalkOff();
      this.obstacleDetection();
      switch (this.script.get("movement_mode")) {
         case 1:
            this.turnTowards(this.script.target(), true);
            if (this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, 0.28125D * CinderConfig.CHASE_SPEED);
            }

            this.rangeDeciders();
            break;
         case 2:
            this.turnTowards(this.script.target(), true);
            break;
         case 3:
            this.turnTowards(this.script.target(), true);
            if (this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, -0.0525D);
            }

            if (this.script.in("movement_active", 0, 0)) {
               this.script.set("recovery_meter", 3);
            }
      }

      if (this.script.in("damage_mode", 1, 1)) {
         this.damageAbyss();
      }

      if (this.script.in("damage_mode", 2, 2)) {
         this.damageThrust();
      }

      if (!this.script.in("jump_animation", 1, 1)) {
         this.gravitySnap();
      }

      if (this.script.in("jump_to_marker", 1, 1)) {
         this.jumpToMarker();
      }

      this.script.sub("bossbar_timer", 1);
      if (this.script.get("bossbar_timer") < 1 && this.script.in("boss_phase", 1, 2) && this.number() >= 1) {
         this.bossHealth();
      }

      int health = this.script.get("boss_health");
      if (this.number() >= 1 && health >= 1 && health <= this.script.get("aw_health")) {
         this.handFn("aw/boss_death");
      }

      AbyssWatchersEncounter enc = this.encounter();
      if (enc != null && enc.phase() >= 1 && this.number() != 0 && enc.poolHealth() <= enc.poolThreshold()) {
         this.handFn("aw/boss_death");
      }

      if (this.script.get("aggro_meter") >= 1) {
         this.script.sub("aggro_meter", 1);
      }

   }

   private void obstacleDetection() {
      int mode = this.script.get("obstacle_detection");
      if (mode >= 1 && mode <= 5) {
         String tag = mode <= 3 ? "voids_except_light" : "voids";
         double[][] var10000;
         switch (mode) {
            case 1:
            case 4:
               var10000 = new double[][]{{0.0D, 2.5D}, {0.0D, 1.0D}};
               break;
            case 2:
            case 5:
               var10000 = new double[][]{{0.0D, -2.5D}, {0.0D, -1.0D}};
               break;
            case 3:
            default:
               var10000 = new double[][]{{-2.5D, 0.0D}, {-1.0D, 0.0D}};
         }

         double[][] probes = var10000;

         for(double[] p : probes) {
            boolean sideways = mode == 3;
            if (!this.script.isVoid(true, sideways ? p[0] : 0.0D, 3.0D, sideways ? 0.0D : p[1], tag)) {
               this.script.set("movement_active", 0);
            }
         }

      }
   }

   private void gravitySnap() {
      if (this.script.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         this.script.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!this.script.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         this.script.tpRel(0.0D, 0.1D, 0.0D);
      }

      for(int i = 0; i < 2; ++i) {
         if (this.script.isVoid(false, 0.0D, -0.25D, 0.0D, "voids")) {
            this.script.tpRel(0.0D, -0.25D, 0.0D);
         }

         if (!this.script.isVoid(false, 0.0D, 0.25D, 0.0D, "voids")) {
            this.script.tpRel(0.0D, 0.25D, 0.0D);
         }
      }

   }

   private void rangeDeciders() {
      if (this.script.in("range_decider_mode", 1, 1)) {
         this.script.fn("aw/mid_range_decider");
      }

      if (this.script.in("range_decider_mode", 1, 1) && this.script.in("range_type", 2, 2)) {
         this.script.fn("aw/attack_type_decider");
      }

      if (this.script.in("range_decider_mode", 2, 2)) {
         this.script.fn("aw/running_close_range_decider");
      }

      if (this.script.in("range_decider_mode", 2, 2) && this.script.in("range_type", 1, 1)) {
         this.script.fn("aw/close_range_attack_decider");
      }

      if (this.script.in("range_decider_mode", 1, 2) && this.script.in("range_type", 1, 2)) {
         this.script.set("range_decider_mode", 0);
      }

   }

   private void jumpToMarker() {
      if (this.jumpMarker != null) {
         Vec3 dir = this.jumpMarker.subtract(this.position());
         if (dir.length() > 50.0D) {
            this.jumpMarker = null;
         } else {
            Vec3 next = this.position().add(dir.normalize().scale(Math.min(1.125D, dir.length())));
            int anim = this.script.get("current_animation");
            float yaw;
            if (anim != 8 && anim != 12) {
               Entity t = this.script.target();
               yaw = t == null ? this.getYRot() : CinderScript.yawTowards(next, t.getEyePosition());
            } else {
               yaw = CinderScript.yawTowards(this.position(), this.jumpMarker);
            }

            this.moveTo(next.x, next.y, next.z, yaw, 0.0F);
            this.setYHeadRot(yaw);
            if (this.position().distanceTo(this.jumpMarker) <= 0.675D) {
               this.jumpMarker = null;
               this.script.set("jump_to_marker", 0);
               if (anim == 12) {
                  this.script.later(2, this::damageLightningJump);
               }

               if (anim == 8) {
                  this.script.later(2, this::damageGael);
               }
            }

         }
      }
   }

   private void bossHealth() {
      this.script.set("boss_health", this.poolHealth());
      int delta = this.script.get("boss_previous_health") - this.script.get("boss_health");
      if (!this.script.in("boss_phase", 2, 2)) {
         if (delta >= 31) {
            delta = 30;
         }

         if (delta >= 15 && !this.level().getEntitiesOfClass(Warden.class, this.getBoundingBox().inflate(3.5D), (w) -> (double)w.distanceTo(this) <= 3.5D).isEmpty()) {
            delta = 2;
         }
      }

      if (delta >= 1) {
         AbyssWatchersEncounter enc = this.encounter();
         if (enc != null) {
            enc.hurtPool(delta);
         }

         this.script.sound("slb.aw.hurt", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      }

      this.script.set("boss_previous_health", this.script.get("boss_health"));
      this.script.set("bossbar_timer", 5);
   }

   private void handFn(String name) {
      switch (name) {
         case "aw/boss_death":
            this.bossDeath();
            break;
         case "aw/boss_died":
            this.bossDied();
            break;
         case "aw/boss_reset":
            this.endRetreat();
            AbyssWatchersEncounter enc = this.encounter();
            if (enc == null) {
               return;
            }

            Vec3 at = this.position();
            float yaw = this.getYRot();
            enc.despawnAll();
            enc.spawnWatcher(at, yaw);
            break;
         case "aw/boss_start":
            this.bossStart();
            break;
         case "aw/combo_meter_check":
            this.comboMeterCheck();
            break;
         case "aw/damage/abyss":
            this.damageAbyss();
            break;
         case "aw/damage/gael":
            this.damageGael();
            break;
         case "aw/damage/heavy":
            this.damageHeavy();
            break;
         case "aw/damage/light":
            this.damageLight();
            break;
         case "aw/damage/lightning_jump":
            this.damageLightningJump();
            break;
         case "aw/damage/thrust":
            this.damageThrust();
            break;
         case "aw/facing_target":
            this.turnTowards(this.script.target(), true);
            break;
         case "aw/summon_delayed_lightning":
            this.summonLightning("delayed_lightning");
            break;
         case "aw/summon_instant_lightning":
            this.summonLightning("instant_lightning");
            break;
         case "aw/summon_small_lightning":
            this.summonLightning("small_lightning");
            break;
         case "aw/transition_to/to_recovery":
            this.toRecovery();
         case "aw/orb/summon":
         case "aw/lightning_rain_start":
         case "aw/lightning_rain":
         case "lothran/epicfight_stamina":
         case "aw/idle":
            break;
         default:
            CinderBossEntity.LOGGER.warn("Abyss Watcher: no port for function {}", name);
      }

   }

   private void bossStart() {
      AbyssWatchersEncounter enc = this.encounter();

      for(Entity p : Sel.players().dist(0.0D, 60.0D).gm("!creative").gm("!spectator").find(this.script)) {
         FightScores.set(p, "in_boss_fight", 6);
      }

      this.script.set("in_boss_fight", 6);
      this.lockBattleKind();
      boolean prioritizedFellow = this.number() == 3 && this.prioritizeFellowWatcher();
      if (!prioritizedFellow && !this.script.targetWithin(0.1D, 50.0D, false)) {
         Sel pool = Sel.awTargets().dist(0.2D, 50.0D).sort("random").limit(1).score("in_boss_fight", 6, 6);
         if (this.number() <= 2) {
            pool = pool.tag("!abyss_team");
         }

         List<Entity> pick = pool.find(this.script);
         if (!pick.isEmpty()) {
            FightScores.set((Entity)pick.get(0), this.targetKey(), 50000);
         }
      }

      if (!this.level().getEntitiesOfClass(Warden.class, this.getBoundingBox().inflate(16.0D), (w) -> w.distanceTo(this) <= 16.0F).isEmpty()) {
         this.targetWarden();
      }

      this.newHitbox();
      CinderArenas.fogWall(this, "aw", true);
      int cfg = CinderConfig.Boss.ABYSS_WATCHERS.health();
      this.script.set("previous_attack_animation", 10);
      this.script.set("combo_meter", 0);
      this.script.set("damage_taken", 0);
      this.script.set("range_decider_mode", 0);
      this.script.set("aggro_meter", 0);
      this.script.set("movement_mode", 1);
      this.script.set("boss_phase", 1);
      this.script.set("boss_health", 500000);
      this.script.set("boss_previous_health", 500000);
      if (enc != null && enc.phase() < 1) {
         enc.init(this);
      }

      this.script.set("boss_phase", enc == null ? 1 : enc.phase());
      this.script.set("current_animation", 2);
      int own = -cfg;
      if (this.script.in("boss_phase", 1, 1)) {
         own /= 2;
      }

      this.script.set("aw_health", own + 500000);
      this.script.play("idle_to_running");
      this.script.pauseClip("idle");
      if (enc != null) {
         enc.showBar();
      }

   }

   private void comboMeterCheck() {
      if (this.script.in("boss_phase", 1, 1) && this.script.chance(0.33D * CinderConfig.COMBO_CUT)) {
         this.script.set("combo_meter", 7);
      }

      if (this.script.in("boss_phase", 2, 2) && this.script.chance(0.33D * CinderConfig.COMBO_CUT)) {
         this.script.set("combo_meter", 9);
      }

      this.script.add("combo_meter", 1);
      this.script.add("kamehameha_meter", 1);
      if (this.number() != 0 && !this.hitboxActive()) {
         this.setHitbox(true);
      }

      if (this.script.in("boss_phase", 1, 2)) {
         if (this.script.get("combo_meter") < CinderConfig.Boss.ABYSS_WATCHERS.combo()) {
            this.script.fn("aw/after_attack_close_range");
         } else {
            this.script.fn("aw/transition_to/to_recovery");
         }
      }

      if (!this.level().getEntitiesOfClass(Warden.class, this.getBoundingBox().inflate(16.0D), (w) -> w.distanceTo(this) <= 16.0F).isEmpty()) {
         this.targetWarden();
      }

   }

   private void toRecovery() {
      String[] recovery = new String[]{null, null, "backwards_to_idle", null, null, "light_recovery", "heavy_recovery", "abyss_recovery", "gael_recovery", "nameless_recovery", "nameless_recovery", "kamehameha_recovery", "lightning_jump_recovery", "lightning_smash_recovery"};
      int cur = this.script.get("current_animation");
      if (cur >= 0 && cur < recovery.length && recovery[cur] != null) {
         this.script.play(recovery[cur]);
      }

      if (cur == 2) {
         this.script.pauseClip("backwards");
      }

      if (cur == 3) {
         this.script.pauseClip("running");
      }

      this.script.set("recovery_health", this.script.get("boss_health"));
      this.script.set("current_animation", 2);
      this.script.set("movement_mode", 0);
      this.script.set("movement_active", 1);
      this.script.set("combo_meter", 0);
      this.script.set("damage_taken", 0);
      boolean phaseOne = this.script.in("boss_phase", 1, 1);
      this.script.rngArg("in", phaseOne ? -2 : -1);
      this.script.rngArg("in1", phaseOne ? 0 : 1);
      this.script.rngRange();
      this.script.set("recovery_meter", this.script.rngOut() + CinderConfig.RECOVERY_SKIP);
      this.script.sound("slb.aw.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      this.script.sound("slb.aw.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      boolean fightsWatcher = !this.watchersNear(50.0D, (w) -> FightScores.get(w, this.targetKey()) >= 1 && FightScores.get(w, "in_boss_fight") == 6 && (double)w.distanceTo(this) >= 0.1D).isEmpty();
      if (fightsWatcher || this.number() != 3 || !this.prioritizeFellowWatcher()) {
         if (!fightsWatcher) {
            for(LivingEntity p : this.fightersNear(this.position(), 100.0D)) {
               FightScores.set(p, this.targetKey(), 0);
            }

            List<Entity> pick = Sel.players().dist(0.0D, 50.0D).score("in_boss_fight", 6, 6).sort("random").limit(1).find(this.script);
            if (!pick.isEmpty()) {
               FightScores.set((Entity)pick.get(0), this.targetKey(), 50000);
            }
         }

      }
   }

   private void bossDeath() {
      this.script.pauseAll();
      this.script.play("death");
      AbyssWatchersEncounter enc = this.encounter();
      if (enc != null && this.number() >= 1 && this.number() <= 3) {
         enc.slotTaken[this.number()] = false;
      }

      this.script.set("abyss_watcher_number", 0);
      this.script.set("movement_mode", 0);
      this.setHitbox(false);
   }

   private void bossRemove() {
      AbyssWatchersEncounter enc = this.encounter();
      if (enc != null && !this.quietRemoval) {
         this.setHitbox(false);
         enc.watcherRemoved(this);
         if (this.script.in("boss_phase", 2, 2) && enc.phase() == 2) {
            this.bossDied();
         }

      }
   }

   void discardQuietly() {
      this.quietRemoval = true;
      this.discard();
   }

   protected void onRemovedByCommand() {
      this.bossRemove();
   }

   protected boolean killByCommand() {
      if (this.deathDrop == null && !this.script.isPlaying("death")) {
         this.commandKill = true;
         this.bossDeath();
      }

      return true;
   }

   private void bossDied() {
      Level fighters = this.level();
      if (fighters instanceof ServerLevel sl) {
         List<Entity> fighters2 = Sel.players().dist(0.0D, 75.0D).score("in_boss_fight", 6, 6).find(this.script);

         for(Entity e : fighters2) {
            if (e instanceof ServerPlayer sp) {
               sp.connection.send(new ClientboundSetTitlesAnimationPacket(30, 60, 30));
               if (sp.level().dimension() != com.groid.cinematics.memory.MemoryRealm.DIM)   // GROID: no words on screen in a memory
                  sp.connection.send(new ClientboundSetTitleTextPacket(Component.literal("LORD OF CINDER FALLEN").withStyle(ChatFormatting.GOLD)));
            }
         }

         this.script.sound("slb.boss_slain", "voice", 75.0D, 0.0D, 1.0F, 1.0F);
         sl.setWeatherParameters(6000, 0, false, false);
         this.script.stopSound("record", "");
         this.deathDrop = this.position();

         for(Entity e : fighters2) {
            if (e instanceof Player p) {
               CinderArenas.grant(p, "defeat_aw");
               p.addTag("defeated_abyss_watchers");
            }
         }

         for(Entity e : Sel.awTargets().dist(0.0D, 50.0D).find(this.script)) {
            FightScores.set(e, "in_boss_fight", 0);
         }

         CinderArenas.bossDefeated(this, "aw");
         if (this.script.in("boss_phase", 2, 2)) {
            AbyssWatchersEncounter enc = this.encounter();
            if (enc != null) {
               enc.reset();
            }
         }

      }
   }

   private List<AbyssWatcherEntity> watchersNear(double radius, Predicate<AbyssWatcherEntity> filter) {
      return this.level().getEntitiesOfClass(AbyssWatcherEntity.class, this.getBoundingBox().inflate(radius), (w) -> w != this && w.isAlive() && (double)w.distanceTo(this) <= radius && filter.test(w));
   }

   private List<LivingEntity> spawnTargets(Vec3 c, double r) {
      return this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(r), (e) -> e != this && isVictim(e) && e.position().distanceTo(c) <= r);
   }

   private void markLine(double[] steps, double radius, boolean onlyUnhit) {
      for(double s : steps) {
         Vec3 c = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, s);

         for(LivingEntity e : this.spawnTargets(c, radius)) {
            if (!onlyUnhit || hitFlag(e) >= 0) {
               setHitFlag(e, 1);
            }
         }
      }

   }

   private void strike(double reach, Predicate<Entity> eligible, float amount, boolean aggroNeedsCalm) {
      for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach), (e) -> isVictim(e) && !(e instanceof AbyssWatcherEntity) && (double)e.distanceTo(this) <= reach && eligible.test(e))) {
         this.hit(e, amount);
      }

      for(AbyssWatcherEntity w : this.watchersNear(reach, (wx) -> wx.hitboxActive() && (double)wx.distanceTo(this) >= 0.3D && eligible.test(wx))) {
         this.dealtToWatcher(w);
      }

      for(AbyssWatcherEntity w : this.watchersNear(reach, (wx) -> (double)wx.distanceTo(this) >= 0.1D && eligible.test(wx) && (!aggroNeedsCalm || wx.script.get("aggro_meter") == 0))) {
         boolean opposed = this.number() <= 2 && w.number() == 3 || this.number() == 3 && w.number() >= 1 && w.number() <= 2;
         if (opposed) {
            w.aggroOn(this);
         }
      }

   }

   private void dealtToWatcher(AbyssWatcherEntity w) {
      DamageSource src = new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK));
      w.hurt(src, 15.0F);
      w.script.sub("boss_previous_health", 13);
   }

   void aggroOn(AbyssWatcherEntity attacker) {
      String key = this.targetKey();

      for(Entity e : Sel.awTargets().dist(0.0D, 50.0D).find(this.script)) {
         FightScores.set(e, key, 0);
      }

      FightScores.set(attacker, key, 50000);
   }

   private void damageLight() {
      Vec3 behind = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, -1.875D);

      for(LivingEntity e : this.spawnTargets(behind, 1.875D)) {
         setHitFlag(e, 1);
      }

      this.strike(4.5D, (ex) -> hitFlag(ex) != 1, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), false);

      for(LivingEntity e : this.spawnTargets(this.position(), 16.0D)) {
         setHitFlag(e, 0);
      }

   }

   private void damageHeavy() {
      this.markLine(new double[]{0.75D, 1.5D, 2.25D}, 0.75D, false);
      this.strike(16.0D, (ex) -> hitFlag(ex) == 1, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), true);

      for(LivingEntity e : this.spawnTargets(this.position(), 16.0D)) {
         setHitFlag(e, 0);
      }

   }

   private void damageLightningJump() {
      this.markLine(new double[]{0.75D, 1.5D, 2.25D, 3.0D}, 1.125D, true);
      this.strike(50.0D, (ex) -> hitFlag(ex) == 1, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), true);

      for(LivingEntity e : this.spawnTargets(this.position(), 50.0D)) {
         setHitFlag(e, 0);
      }

      this.script.particle("block:deepslate_bricks", true, 0.0D, 0.0D, 3.0D, 1.5D, 0.0D, 1.5D, 3.0D, 100);
      this.script.particle("campfire_cosy_smoke", true, 0.0D, 1.0D, 3.0D, 0.5D, 0.0D, 0.5D, 0.1D, 20);
      this.script.particle("smoke", true, 0.0D, 0.0D, 3.0D, 0.5D, 0.0D, 0.5D, 0.25D, 40);
   }

   private void damageThrust() {
      this.markLine(new double[]{0.75D, 1.5D, 2.25D, 3.0D}, 1.125D, true);
      this.strike(8.0D, (ex) -> hitFlag(ex) == 1, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), true);

      for(LivingEntity e : this.spawnTargets(this.position(), 16.0D)) {
         if (hitFlag(e) == 1) {
            setHitFlag(e, -1);
         }
      }

      if (this.script.in("boss_phase", 2, 2)) {
         this.script.particle("flame", true, 0.0D, 0.5D, 4.5D, 1.0D, 1.0D, 1.0D, 0.75D, 30);
      }

      this.script.particle("campfire_cosy_smoke", true, 0.0D, 0.25D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 5);
   }

   private void damageGael() {
      this.strike(3.75D, (e) -> true, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), true);
      this.script.particle("block:deepslate_bricks", true, -0.5D, 0.0D, 0.5D, 0.5D, 0.0D, 0.5D, 3.0D, 100);
      this.script.particle("campfire_cosy_smoke", true, -0.5D, 1.0D, 0.5D, 0.5D, 0.0D, 0.5D, 0.1D, 10);
      this.script.particle("smoke", true, -0.5D, 0.0D, 0.5D, 0.5D, 0.0D, 0.5D, 0.25D, 25);
   }

   private void damageAbyss() {
      this.strike(2.25D, (ex) -> hitFlag(ex) >= 0, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), true);

      for(Entity e : Sel.awTargets().dist(0.0D, 2.25D).find(this.script)) {
         setHitFlag(e, -1);
      }

      if (this.script.in("boss_phase", 2, 2)) {
         this.script.particle("flame", true, 0.0D, 1.75D, 0.0D, 0.5D, 0.25D, 0.5D, 0.75D, 15);
      }

      this.script.particle("campfire_cosy_smoke", true, 0.0D, 0.25D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 5);
   }

   protected void onHitboxDamaged(DamageSource source) {
      Entity nearest = source.getEntity();
      if (nearest instanceof Player player) {
         AbyssWatcherEntity nearest2 = (AbyssWatcherEntity)this.level().getEntitiesOfClass(AbyssWatcherEntity.class, player.getBoundingBox().inflate(50.0D), (w) -> w.isAlive() && w.distanceTo(player) <= 50.0F && FightScores.get(w, "in_boss_fight") == 6).stream().min(Comparator.comparingDouble((w) -> w.distanceToSqr(player))).orElse(null);
         if (nearest2 != null && nearest2.script.get("aggro_meter") < 1) {
            nearest2.playerAggro();
         }

         if (FightScores.get(player, "in_boss_fight") < 1 && player instanceof ServerPlayer sp) {
            this.playerEnteringFight(sp);
         }

      }
   }

   private void playerAggro() {
      String key = this.targetKey();

      for(LivingEntity e : this.spawnTargets(this.position(), 50.0D)) {
         FightScores.set(e, key, 0);
      }

      List<Entity> pick = Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator").sort("random").limit(1).find(this.script);
      if (!pick.isEmpty()) {
         FightScores.set((Entity)pick.get(0), key, 50000);
      }

      this.script.add("aggro_meter", 100);
   }

   void replaceUnfitTarget() {
      if (this.number() >= 1) {
         String key = this.targetKey();

         for(Player p : this.level().players()) {
            if (!canFight(p) && FightScores.get(p, key) >= 1) {
               FightScores.set(p, key, 0);
            }
         }

         if (this.watcherTarget() == null) {
            if (this.number() != 3 || !this.prioritizeFellowWatcher()) {
               List<Entity> pick = Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 6, 6).sort("random").limit(1).find(this.script);
               if (!pick.isEmpty()) {
                  FightScores.set((Entity)pick.get(0), key, 50000);
               }

            }
         }
      }
   }

   private void playerEnteringFight(ServerPlayer p) {
      if (this.allowsPlayerJoin()) {
         AbyssWatchersEncounter enc = this.encounter();
         if (enc != null) {
            enc.sendMusic(p);
            enc.showBar();
            FightScores.set(p, "in_boss_fight", 6);
         }
      }
   }

   private void targetWarden() {
      String key = this.targetKey();

      for(Entity e : Sel.awTargets().dist(0.0D, 75.0D).find(this.script)) {
         FightScores.set(e, key, 0);
      }

      this.level().getEntitiesOfClass(Warden.class, this.getBoundingBox().inflate(16.0D), (w) -> w.distanceTo(this) <= 16.0F).stream().min(Comparator.comparingDouble(this::distanceToSqr)).ifPresent((w) -> {
         FightScores.set(w, key, 50000);
         FightScores.set(w, "in_boss_fight", 6);
      });
   }

   private void cue(String where) {
      CinderBossEntity.LOGGER.debug("Abyss Watcher: cue {}", where);
   }

   Entity watcherTarget() {
      if (this.number() < 1) {
         return null;
      } else {
         String key = this.targetKey();
         return (Entity)this.level().getEntities((Entity)null, this.getBoundingBox().inflate(75.0D), (e) -> {
            if (e.isAlive() && e != this && e.distanceTo(this) <= 75.0F && FightScores.get(e, key) >= 1) {
               if (e instanceof Player || e instanceof Warden) {
                  return true;
               }

               if (e instanceof AbyssWatcherEntity) {
                  AbyssWatcherEntity w = (AbyssWatcherEntity)e;
                  if (w.hitboxActive()) {
                     return true;
                  }
               } else if (isMobFighter(e)) {
                  return true;
               }
            }

            return false;
         }).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
      }
   }

   private boolean prioritizeFellowWatcher() {
      if (this.number() != 3) {
         return false;
      } else {
         AbyssWatchersEncounter own = this.encounter();
         List<AbyssWatcherEntity> candidates = this.watchersNear(50.0D, (w) -> w.encounter() == own && w.number() >= 1 && w.number() <= 2);
         if (candidates.isEmpty()) {
            return false;
         } else {
            String key = this.targetKey();

            for(Entity e : this.level().getEntities((Entity)null, this.getBoundingBox().inflate(75.0D), (ex) -> ex != this && FightScores.get(ex, key) >= 1)) {
               FightScores.set(e, key, 0);
            }

            FightScores.set((Entity)candidates.get(this.random.nextInt(candidates.size())), key, 50000);
            return true;
         }
      }
   }

   private static final class Script extends CinderScript {
      private final AbyssWatcherEntity w;

      Script(AbyssWatcherEntity w, CinderScript.ClipTable clips) {
         super(w, clips);
         this.w = w;
      }

      public void fn(String name) {
         if (!this.w.retreatIntercepts(name, "aw/after_attack_close_range", "aw/transition_to/to_recovery", this.isPlaying("backwards") || this.isPlaying("backwards_to_idle"))) {
            if (!AwFunctions.call(this, name)) {
               this.w.handFn(name);
            }

         }
      }

      public void cue(String where) {
         this.w.cue(where);
      }

      public void variant(String name) {
         this.w.originalVariant(name);
      }

      protected void onClipStarted(String clip) {
         this.w.showClip(clip);
      }

      public void effectRig(String rig) {
         Level type = this.w.level();
         if (type instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)type;
            CinderRigEntity.Rig var10000;
            switch (rig) {
               case "slb_aw_fire_effect":
                  var10000 = CinderRigEntity.Rig.FIRE;
                  break;
               case "slb_lightning":
                  var10000 = CinderRigEntity.Rig.LIGHTNING;
                  break;
               default:
                  var10000 = null;
            }

            CinderRigEntity.Rig type2 = var10000;
            if (type2 != null) {
               CinderRigEntity.spawn(sl, type2, this.w, this.contextPos(), this.contextYaw(), 0.0F);
            }

         }
      }

      public void effectRigAtTarget(String rig) {
         Level t = this.w.level();
         if (t instanceof ServerLevel sl) {
            Entity t2 = this.w.watcherTarget();
            if (t2 != null) {
               Vec3 from = this.contextPos();
               CinderRigEntity.spawn(sl, CinderRigEntity.Rig.SPEAR, this.w, from, yawTowards(from, t2.position()), pitchTowards(from, t2.position()));
            }
         }
      }

      public void effectPlayNearest(String rig, String clip) {
         Vec3 c = this.contextPos();
         this.w.level().getEntitiesOfClass(CinderRigEntity.class, (new AABB(c, c)).inflate(10.0D), (r) -> !r.hasStarted()).stream().min(Comparator.comparingDouble((r) -> r.distanceToSqr(c))).ifPresent((r) -> r.play(clip));
      }

      public void removeRig() {
         this.w.bossRemove();
         AbyssWatchersEncounter enc = this.w.encounter();
         if (this.w.deathDrop == null && this.w.commandKill && (enc == null || enc.phase() != 1)) {
            this.w.bossDied();
         }

         if (this.w.deathDrop != null) {
            this.w.scriptedDeath(this.w.deathDrop);
         } else {
            this.w.discard();
         }

      }

      public CinderScript.ScoreView global() {
         return (o) -> {
            int var10000;
            switch (o) {
               case "boss_difficulty":
                  var10000 = 2;
                  break;
               case "aw_combo_length":
                  var10000 = CinderConfig.Boss.ABYSS_WATCHERS.combo();
                  break;
               case "aw_health":
                  var10000 = CinderConfig.Boss.ABYSS_WATCHERS.health();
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

      public CinderScript.ScoreView awGlobal() {
         AbyssWatchersEncounter enc = this.w.encounter();
         return enc == null ? (o) -> 0 : enc.view();
      }

      public Entity target() {
         return this.w.watcherTarget();
      }

      public boolean hasTarget() {
         return this.targetWithin(0.1D, 50.0D, false);
      }

      public void pickRandomTarget(boolean excludeTeam) {
         if (excludeTeam || this.w.number() != 3 || !this.w.prioritizeFellowWatcher()) {
            Sel pool = Sel.awTargets().dist(0.2D, 50.0D).sort("random").limit(1).score("in_boss_fight", 6, 6);
            if (excludeTeam) {
               pool = pool.tag("!abyss_team");
            }

            List<Entity> pick = pool.find(this);
            if (!pick.isEmpty()) {
               FightScores.set((Entity)pick.get(0), this.w.targetKey(), 50000);
            }

         }
      }

      public boolean anyWatcher(double dist, int lo, int hi) {
         return !this.w.watchersNear(dist, (o) -> o.number() >= lo && o.number() <= hi).isEmpty();
      }

      public void jumpMarker(Vec3 pos) {
         this.w.jumpTo(pos);
      }

      public void resetHits(double radius) {
         for(LivingEntity e : this.w.spawnTargets(this.w.position(), radius)) {
            CinderBossEntity.setHitFlag(e, 0);
         }

      }

      public void tpToRandomFighter() {
      }
   }
}
