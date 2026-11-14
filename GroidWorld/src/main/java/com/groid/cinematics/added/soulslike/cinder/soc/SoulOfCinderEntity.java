package com.groid.cinematics.added.soulslike.cinder.soc;

import com.groid.cinematics.added.soulslike.cinder.BossMusic;
import com.groid.cinematics.added.soulslike.cinder.CinderArenas;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.CinderConfig;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.cinder.script.LandingCues;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

public final class SoulOfCinderEntity extends CinderBossEntity {
   public static final int FIGHT_ID = 5;
   private static final CinderScript.ClipTable CLIPS = new CinderScript.ClipTable() {
      public Map<String, int[]> landings() {
         return LandingCues.SOUL_OF_CINDER;
      }

      public Map<String, int[]> clips() {
         return SocClips.CLIPS;
      }

      public List<String> tickOrder() {
         return SocClips.TICK_ORDER;
      }

      public void frame(CinderScript s, String clip, int tick) {
         SocClips.frame(s, clip, tick);
      }
   };
   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Soul of Cinder").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), BossBarColor.RED, BossBarOverlay.PROGRESS);
   private boolean barActive;
   private final BossMusic bossMusic = new BossMusic();
   private int comboBonus;
   private boolean cowGone;
   private boolean fightRunning;
   private Vec3 deathDrop;
   private static final TagKey<Block> VOIDS = TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "cinder/voids"));
   private String musicTrack = "slb.soc.music.1";
   private static final double ABYSS_OPENER_CHANCE = 0.3D;

   public SoulOfCinderEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, CLIPS);
      this.xpReward = 1000;
   }

   protected CinderScript createScript(CinderScript.ClipTable clips) {
      return new SoulOfCinderEntity.Script(this, clips);
   }

   public String sourceBoss() {
      return "soc";
   }

   public int fightId() {
      return 5;
   }

   protected void onFirstTick() {
      this.addTag("soc");
      this.script.play("idle");
      this.script.set("boss_number", 10);
      this.script.set("movement_active", 1);
      this.script.set("boss_phase", 0);
   }

   protected void mainTick() {
      this.retreatWalkOff();
      this.script.fn("soc/main");
      this.settleOnFloor();
      this.rosterTick();
      this.updatePresentation();
   }

   private void rosterTick() {
      if (this.tickCount % 10 == 0 && this.isAlive() && this.fightRunning && this.script.in("boss_phase", 1, 2)) {
         Level t = this.level();
         if (t instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)t;

            for(ServerPlayer p : sl.players()) {
               boolean in = FightScores.get(p, "in_boss_fight") == 5;
               if (in && !p.isAlive()) {
                  leaveFight(p);
               } else if (!in && this.allowsPlayerJoin() && canFight(p) && p.distanceTo(this) <= 27.0F) {
                  this.joinFight(p);
               }
            }

            LivingEntity t2 = this.socTarget();
            if (t2 == null || !canFight(t2) || FightScores.get(t2, "in_boss_fight") != 5) {
               for(LivingEntity p : this.fightersNear(this.position(), 100.0D)) {
                  FightScores.set(p, "boss_target", 0);
               }

               List<Entity> pick = this.fighters(50.0D).sort("random").limit(1).find(this.script);
               if (!pick.isEmpty()) {
                  FightScores.set((Entity)pick.get(0), "boss_target", 5000);
               }
            }

            boolean anyone = this.anyoneToFight(50.0D);
            if (this.updateRetreat(anyone, "soc/transition_to/to_running")) {
               CinderArenas.abandonFight(this, "soc");
            }

            return;
         }
      }

   }

   private void joinFight(ServerPlayer p) {
      FightScores.set(p, "in_boss_fight", 5);
   }

   private static void leaveFight(ServerPlayer p) {
      FightScores.set(p, "in_boss_fight", 0);
      FightScores.set(p, "boss_target", 0);
   }

   private void settleOnFloor() {
      if (!this.script.in("jump_animation", 1, 1) && !this.script.in("jump_to_marker", 1, 1)) {
         int top = (int)Math.round(this.getY());
         if (!(Math.abs(this.getY() - (double)top) > 0.1D) && this.getY() != (double)top) {
            BlockPos pos = BlockPos.containing(this.getX(), (double)top - 0.5D, this.getZ());
            BlockState state = this.level().getBlockState(pos);
            if (!state.is(VOIDS) && state.isCollisionShapeFullBlock(this.level(), pos)) {
               if (this.level().getBlockState(pos.above()).is(VOIDS)) {
                  this.moveTo(this.getX(), (double)top, this.getZ(), this.getYRot(), this.getXRot());
               }
            }
         }
      }
   }

   protected void onRemovedByCommand() {
      this.bossRemove();
   }

   protected boolean killByCommand() {
      if (this.deathDrop == null && !this.script.isPlaying("death")) {
         this.script.fn("soc/boss_death");
      }

      return true;
   }

   public CinderConfig.Boss configBoss() {
      return CinderConfig.Boss.SOUL_OF_CINDER;
   }

   protected int vanillaHealthSpan() {
      return CinderConfig.Boss.SOUL_OF_CINDER.health();
   }

   LivingEntity socTarget() {
      return (LivingEntity)fightersIn(this.level(), this.getBoundingBox().inflate(75.0D), (p) -> p.isAlive() && this.distanceTo(p) <= 75.0F && FightScores.get(p, "boss_target") >= 1).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
   }

   private void retarget(double radius) {
      for(LivingEntity p : this.fightersNear(this.position(), 100.0D)) {
         FightScores.set(p, "boss_target", 0);
      }

      List<Entity> pick = this.fighters(radius).sort("random").limit(1).find(this.script);
      if (!pick.isEmpty()) {
         FightScores.set((Entity)pick.get(0), "boss_target", 5000);
      }

   }

   private void createBar() {
      this.bar.setName(Component.literal("Soul of Cinder").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}));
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
         boolean active2 = this.barActive && this.isAlive() && this.script.in("boss_active", 1, 1);
         syncBar(this.bar, sl, (p) -> active2 && p.distanceToSqr(this) <= 4096.0D);
         if (this.script.in("boss_phase", 1, 1)) {
            this.musicTrack = "slb.soc.music.1";
         } else if (this.script.in("boss_phase", 2, 2)) {
            this.musicTrack = "slb.soc.music.2";
         }

         String track = this.musicTrack;
         this.bossMusic.sync(sl, this.position(), active2, (p) -> track);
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

   private void handFn(String name) {
      switch (name) {
         case "soc/boss_died":
            this.bossDied();
            break;
         case "soc/boss_remove":
            this.bossRemove();
            break;
         case "soc/boss_reset":
            this.bossReset();
            break;
         case "soc/boss_start":
            this.bossStart();
            break;
         case "soc/combo_meter_check":
            this.comboMeterCheck();
            break;
         case "soc/damage/abyss":
            this.damageAbyss();
            break;
         case "soc/damage/gael":
            for(LivingEntity p : this.playersNear(this.position(), 5.0D)) {
               this.hit(p, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}));
            }
            break;
         case "soc/damage/heavy":
            this.damageLine(new double[]{1.0D, 2.0D, 3.0D}, 1.0D, 16.0D, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), () -> this.script.particle("flame", true, 1.0D, 3.0D, 3.0D, 0.5D, 3.0D, 0.5D, 0.75D, 30), false);
            break;
         case "soc/damage/light":
            this.damageLight();
            break;
         case "soc/damage/lightning_jump":
            this.damageLightningJump();
            break;
         case "soc/damage/thrust":
            this.damageLine(new double[]{1.0D, 2.0D, 3.0D, 4.0D}, 1.5D, 8.0D, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}), () -> this.script.particle("flame", true, 0.0D, 0.5D, 4.5D, 1.0D, 1.0D, 1.0D, 0.75D, 30), true);
            break;
         case "soc/facing_target":
            this.turnTowards(this.socTarget(), true);
            break;
         case "soc/jump_to_marker":
            this.jumpToMarker();
            break;
         case "soc/jump_to_marker_end":
            this.jumpToMarkerEnd();
            break;
         case "soc/kamehameha_beam":
            this.kamehamehaBeam();
            break;
         case "soc/lightning_rain":
            this.lightningRain();
            break;
         case "soc/orb/summon":
            this.summonOrbs();
            break;
         case "soc/phase_change":
            this.setHitbox(false);
            this.cowGone = true;
            this.script.set("boss_health", 0);
            this.script.set("combo_meter", 1000000);
            this.script.set("boss_phase_change", 1);
            ++this.comboBonus;
            break;
         case "soc/phase_change_shockwave":
            this.phaseChangeShockwave();
            break;
         case "soc/running_to_target":
            this.turnTowards(this.socTarget(), true);
            if (this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, 0.4875D * CinderConfig.CHASE_SPEED);
            }

            this.rangeDeciders("soc");
            break;
         case "soc/shooting_kamehameha":
            LivingEntity t = this.socTarget();
            if (t != null && this.distanceTo(t) <= 50.0F) {
               this.script.faceBlended(t.getEyePosition(), 5.0D, 45.0D, true);
            }

            if (this.script.in("movement_mode", 6, 6)) {
               this.script.at(0.0D, 0.0D, 4.0D, this::kamehamehaBeam);
               this.script.particle("electric_spark", true, 0.0D, 2.0D, 4.0D, 2.0D, 2.0D, 2.0D, 3.0D, 10);
            }
            break;
         case "soc/summon_delayed_lightning":
            this.summonLightning("delayed_lightning");
            break;
         case "soc/summon_instant_lightning":
            this.summonLightning("instant_lightning");
            break;
         case "soc/summon_small_lightning":
            this.summonLightning("small_lightning");
            break;
         case "soc/transition_to/to_recovery":
            this.toRecovery();
            break;
         case "soc/update_bossbar":
            this.updateBossbar();
            break;
         case "soc/walking_backwards":
            this.turnTowards(this.socTarget(), true);
            if (this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, -0.07D);
            }

            if (this.script.in("movement_active", 0, 0)) {
               this.script.set("recovery_meter", 3);
            }
         case "lothran/epicfight_stamina":
         case "soc/idle":
         case "soc/summon":
            break;
         default:
            CinderBossEntity.LOGGER.warn("Soul of Cinder: no port for function {}", name);
      }

   }

   private void rangeDeciders(String boss) {
      if (this.script.in("range_decider_mode", 1, 1)) {
         this.script.fn(boss + "/mid_range_decider");
      }

      if (this.script.in("range_decider_mode", 1, 1) && this.script.in("range_type", 2, 2)) {
         this.script.fn(boss + "/attack_type_decider");
      }

      if (this.script.in("range_decider_mode", 2, 2)) {
         this.script.fn(boss + "/running_close_range_decider");
      }

      if (this.script.in("range_decider_mode", 2, 2) && this.script.in("range_type", 1, 1)) {
         if (this.script.in("boss_phase", 2, 2) && !this.script.in("previous_attack_animation", 7, 7) && this.script.chance(0.3D)) {
            this.script.set("obstacle_detection", 0);
            this.script.set("range_decider_mode", 0);
            this.script.set("movement_mode", 2);
            this.script.fn(boss + "/transition_to/to_abyss");
         } else {
            this.script.fn(boss + "/close_range_attack_decider");
         }
      }

      if (this.script.in("range_decider_mode", 1, 2) && this.script.in("range_type", 1, 2)) {
         this.script.set("range_decider_mode", 0);
      }

   }

   private void bossStart() {
      this.fightRunning = true;
      this.newHitbox();
      this.cowGone = false;
      this.addTag("cinder");
      CinderArenas.fogWall(this, "soc", true);

      for(Entity p : Sel.players().dist(0.0D, 27.0D).gm("!creative").gm("!spectator").find(this.script)) {
         FightScores.set(p, "in_boss_fight", 5);
      }

      this.lockBattleKind();

      for(LivingEntity p : this.fightersNear(this.position(), 100.0D)) {
         FightScores.set(p, "boss_target", 0);
      }

      this.resetHitFlags(this.position(), 50.0D);
      List<Entity> pick = this.fighters(55.0D).sort("random").limit(1).find(this.script);
      if (!pick.isEmpty()) {
         FightScores.set((Entity)pick.get(0), "boss_target", 5000);
      }

      this.script.play("idle_to_running");
      this.script.pauseClip("idle");
      int cfg = CinderConfig.Boss.SOUL_OF_CINDER.health();
      this.script.set("soc_health", 500000 - cfg);
      this.script.set("final_boss_attack_health", cfg / 4 + (500000 - cfg));
      this.script.set("current_animation", 3);
      this.script.set("previous_attack_animation", 10);
      this.script.set("combo_meter", 0);
      this.script.set("damage_taken", 0);
      this.script.set("range_decider_mode", 0);
      this.script.set("boss_phase", 1);
      this.script.set("movement_mode", 1);
      this.script.set("boss_active", 1);
      this.createBar();
      this.script.sound("slb.soc.music.1", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      this.script.set("music_timer", 6040);
   }

   private void comboMeterCheck() {
      if (this.script.chance(0.25D * CinderConfig.COMBO_CUT)) {
         this.script.set("combo_meter", 7);
      }

      this.script.add("combo_meter", 1);
      this.script.add("kamehameha_meter", 1);
      this.script.add("gigant_lightning_meter", 1);
      int length = CinderConfig.Boss.SOUL_OF_CINDER.combo() + this.comboBonus;
      if (this.script.in("boss_phase", 1, 2)) {
         if (this.script.get("combo_meter") < length) {
            this.script.fn("soc/after_attack_close_range");
         } else {
            this.script.fn("soc/transition_to/to_recovery");
         }
      }

      if (!this.cowGone && !this.hitboxActive() && !this.script.in("boss_phase_change", 1, 2)) {
         this.setHitbox(true);
      }

      this.removeTag("catched_lightning");
      this.removeTag("threw_lightning");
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
      this.script.rngArg("in", -1);
      this.script.rngArg("in1", 1);
      this.script.rngRange();
      this.script.set("recovery_meter", this.script.rngOut() + CinderConfig.RECOVERY_SKIP);
      this.script.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      this.script.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      this.retarget(75.0D);
   }

   private void updateBossbar() {
      if (!this.script.in("boss_phase_change", 1, 1) && this.script.in("boss_active", 1, 1) && this.hitboxActive()) {
         this.script.set("boss_health", this.poolHealth());
      }

      if (this.script.get("boss_health") < this.script.get("boss_previous_health")) {
         this.script.sound("slb.aw.hurt", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      }

      this.script.set("boss_previous_health", this.script.get("boss_health"));
      int threshold = this.script.get("soc_health");
      int value = this.script.get("boss_health") - threshold;
      this.bar.setProgress(healthProgress(value, 500000 - threshold));
      int health = this.script.get("boss_health");
      if (this.script.in("boss_phase", 1, 1) && health >= 1 && health <= this.script.get("soc_health")) {
         this.script.fn("soc/phase_change");
      }

      if (this.script.in("boss_phase", 2, 2) && health >= 1 && health <= this.script.get("soc_health")) {
         this.script.fn("soc/boss_death");
      }

      this.script.set("bossbar_timer", 5);
   }

   private void bossDied() {
      this.fightRunning = false;
      Level fighters = this.level();
      if (fighters instanceof ServerLevel sl) {
         List<Player> fighters2 = this.fighters(75.0D).find(this.script).stream().filter(Player.class::isInstance).map(Player.class::cast).toList();

         for(Player p : fighters2) {
            if (p instanceof ServerPlayer sp) {
               sp.connection.send(new ClientboundSetTitlesAnimationPacket(30, 60, 30));
               if (sp.level().dimension() != com.groid.cinematics.memory.MemoryRealm.DIM)   // GROID: no words on screen in a memory
                  sp.connection.send(new ClientboundSetTitleTextPacket(Component.literal("LORD OF CINDER FALLEN").withStyle(ChatFormatting.GOLD)));
            }
         }

         this.script.sound("slb.boss_slain", "voice", 75.0D, 0.0D, 1.0F, 1.0F);
         sl.setWeatherParameters(6000, 0, false, false);
         this.script.stopSound("record", "");
         this.deathDrop = this.position();

         for(Player p : fighters2) {
            CinderArenas.grant(p, "defeat_soc");
         }

         for(LivingEntity p : this.fightersNear(this.position(), 50.0D)) {
            FightScores.set(p, "in_boss_fight", 0);
         }

         CinderArenas.bossDefeated(this, "soc");
      }
   }

   private void bossRemove() {
      this.fightRunning = false;
      this.removeBar();
      this.setHitbox(false);
      if (this.script.in("boss_phase", 2, 2)) {
         this.comboBonus = Math.max(0, this.comboBonus - 1);
      }

      this.script.set("boss_phase", 1);
   }

   private void bossReset() {
      this.fightRunning = false;
      this.unlockBattleKind();
      this.endRetreat();
      CinderArenas.fogWall(this, "soc", false);
      this.removeBar();
      if (this.script.in("boss_phase", 2, 2)) {
         this.comboBonus = Math.max(0, this.comboBonus - 1);
      }

      this.script.set("obstacle_detection", 0);
      this.script.set("boss_phase", 1);
      this.script.variant("default");
      this.setHitbox(false);
      this.script.stopSound("record", "groidcinematics:slb.soc.music.1");
      this.script.stopSound("record", "groidcinematics:slb.soc.music.2");
      this.script.set("boss_active", 0);
      CinderArenas.bossReset(this, "soc");
   }

   private void damageAbyss() {
      for(LivingEntity p : this.playersNear(this.position(), 3.0D)) {
         if (hitFlag(p) >= 0) {
            this.hit(p, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 25.0F}));
         }

         setHitFlag(p, -1);
      }

      this.script.particle("flame", true, 0.0D, 1.75D, 0.0D, 0.5D, 0.25D, 0.5D, 0.75D, 15);
   }

   private void damageLight() {
      Vec3 behind = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, -2.5D);

      for(LivingEntity p : this.playersNear(behind, 2.5D)) {
         setHitFlag(p, 1);
      }

      for(LivingEntity p : this.playersNear(this.position(), 4.5D)) {
         if (hitFlag(p) != 1) {
            this.hit(p, byDifficulty(new float[]{8.0F, 13.0F, 18.0F, 23.0F, 28.0F}));
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), 16.0D)) {
         setHitFlag(p, 0);
      }

      this.script.particle("flame", true, 0.0D, 2.0D, 3.0D, 3.0D, 0.0D, 1.0D, 0.75D, 30);
   }

   private void damageLine(double[] steps, double radius, double reach, float amount, Runnable particles, boolean once) {
      for(double s : steps) {
         Vec3 c = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, s);

         for(LivingEntity p : this.playersNear(c, radius)) {
            if (!once || hitFlag(p) >= 0) {
               setHitFlag(p, 1);
            }
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), reach)) {
         if (hitFlag(p) == 1) {
            this.hit(p, amount);
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), 16.0D)) {
         if (once) {
            if (hitFlag(p) == 1) {
               setHitFlag(p, -1);
            }
         } else {
            setHitFlag(p, 0);
         }
      }

      particles.run();
   }

   private void damageLightningJump() {
      for(int s = 2; s <= 16; s += 2) {
         Vec3 c = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, (double)s);

         for(LivingEntity p : this.playersNear(c, 5.0D)) {
            setHitFlag(p, 1);
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), 50.0D)) {
         if (hitFlag(p) == 1) {
            this.hit(p, byDifficulty(new float[]{10.0F, 15.0F, 23.0F, 25.0F, 30.0F}));
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), 50.0D)) {
         setHitFlag(p, 0);
      }

   }

   private void kamehamehaBeam() {
      Set<LivingEntity> hitNow = new HashSet();
      Vec3 c = this.script.contextPos();
      float amount = byDifficulty(new float[]{4.0F, 6.0F, 8.0F, 10.0F, 12.0F});

      for(int i = 0; i < 25; ++i) {
         c = CinderScript.local(c, this.getYRot(), this.getXRot(), 0.0D, 0.0D, 2.0D);

         for(LivingEntity p : this.playersNear(c, 2.0D)) {
            if (p instanceof Player pl) {
               if (pl.isCreative() || pl.isSpectator()) {
                  continue;
               }
            }

            if (hitNow.add(p)) {
               this.hit(p, amount);
            }
         }

         Level var9 = this.level();
         if (var9 instanceof ServerLevel sl) {
            Vec3 sp = CinderScript.local(c, this.getYRot(), this.getXRot(), 0.0D, 2.0D, 0.0D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.x, sp.y, sp.z, 5, 1.0D, 1.0D, 1.0D, 3.0D);
         }
      }

   }

   private void jumpToMarker() {
      if (this.jumpMarker != null) {
         Vec3 pos = this.position();
         Vec3 dir = this.jumpMarker.subtract(pos);
         if (dir.length() > 50.0D) {
            this.jumpMarker = null;
         } else {
            Vec3 next = pos.add(dir.normalize().scale(Math.min(2.75D, dir.length())));
            LivingEntity t = this.socTarget();
            float yaw = t == null ? this.getYRot() : CinderScript.yawTowards(next, t.position());
            this.moveTo(next.x, next.y, next.z, yaw, 0.0F);
            this.setYHeadRot(yaw);
            if (this.position().distanceTo(this.jumpMarker) <= 1.4D) {
               this.script.fn("soc/jump_to_marker_end");
            }

         }
      }
   }

   private void jumpToMarkerEnd() {
      this.jumpMarker = null;
      this.script.set("jump_to_marker", 0);
      LivingEntity t = this.socTarget();
      if (t != null) {
         this.script.face(CinderScript.yawTowards(this.position(), t.position()), 0.0F);
      }

      int anim = this.script.get("current_animation");
      this.script.later(2, () -> {
         if (anim == 12) {
            this.damageLightningJump();
         }

         if (anim == 8) {
            this.handFn("soc/damage/gael");
            if (!this.script.in("boss_phase", 2, 2)) {
               this.script.particle("flame", false, 0.0D, 0.0D, 0.0D, 2.0D, 0.0D, 2.0D, 0.75D, 300);
            } else {
               this.summonLightning("small_lightning");
            }
         }

      });
   }

   private void phaseChangeShockwave() {
      LivingEntity t = this.socTarget();
      if (t != null && (double)this.distanceTo(t) >= 0.1D) {
         this.turnTowards(t, true);
      }

      for(Player p : Sel.players().dist(0.0D, 15.0D).gm("!creative").gm("!spectator").find(this.script).stream().filter(Player.class::isInstance).map(Player.class::cast).toList()) {
         float yaw = CinderScript.yawTowards(p.position(), this.position());
         Vec3 check = CinderScript.local(p.position(), yaw, 0.0F, 0.0D, 0.5D, -1.0D);
         if (this.level().getBlockState(BlockPos.containing(check)).is(TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "cinder/voids_except_light")))) {
            Vec3 to = CinderScript.local(p.position(), yaw, 0.0F, 0.0D, 0.0D, -1.0D);
            if (p instanceof ServerPlayer) {
               ServerPlayer sp = (ServerPlayer)p;
               if (!(sp instanceof FakePlayer)) {
                  sp.connection.teleport(to.x, to.y, to.z, sp.getYRot(), sp.getXRot());
                  continue;
               }
            }

            p.setPos(to.x, to.y, to.z);
         }
      }

      this.script.particle("campfire_cosy_smoke", false, 0.0D, 0.1D, 0.0D, 0.0D, 0.0D, 0.0D, 4.0D, 20);
   }

   private void cue(String where) {
      switch (where) {
         case "gigant_lightning_bolt/leaf_43_effects_0":
            this.setHitbox(false);
            break;
         case "gigant_lightning_bolt/leaf_243_effects_0":
            if (!this.cowGone) {
               this.setHitbox(true);
            }
            break;
         case "phase_change/leaf_202_effects_0":
            this.bar.setName(Component.literal("Gwyn, Lord of Cinder").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}));
            break;
         case "phase_change/leaf_284_effects_0":
            this.cowGone = false;
            this.newHitbox();
            break;
         default:
            CinderBossEntity.LOGGER.warn("Soul of Cinder: unhandled cue {}", where);
      }

   }

   private static final class Script extends CinderScript {
      private final SoulOfCinderEntity boss;

      Script(SoulOfCinderEntity boss, CinderScript.ClipTable clips) {
         super(boss, clips);
         this.boss = boss;
      }

      public void fn(String name) {
         if (!this.boss.retreatIntercepts(name, "soc/after_attack_close_range", "soc/transition_to/to_recovery", this.isPlaying("backwards") || this.isPlaying("backwards_to_idle"))) {
            if (!SocFunctions.call(this, name)) {
               this.boss.handFn(name);
            }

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
         Level var3 = this.boss.level();
         if (var3 instanceof ServerLevel sl) {
            if (rig.equals("slb_lightning")) {
               CinderRigEntity.spawn(sl, CinderRigEntity.Rig.LIGHTNING, this.boss, this.contextPos(), 0.0F, 0.0F);
            }

         }
      }

      public void effectRigAtTarget(String rig) {
         Level t = this.boss.level();
         if (t instanceof ServerLevel sl) {
            LivingEntity t2 = this.boss.socTarget();
            if (t2 != null && !(this.boss.distanceTo(t2) > 50.0F)) {
               Vec3 from = this.contextPos();
               CinderRigEntity.spawn(sl, CinderRigEntity.Rig.SPEAR, this.boss, from, yawTowards(from, t2.position()), pitchTowards(from, t2.position()));
            }
         }
      }

      public void effectPlayNearest(String rig, String clip) {
         Vec3 c = this.contextPos();
         this.boss.level().getEntitiesOfClass(CinderRigEntity.class, (new AABB(c, c)).inflate(10.0D), (r) -> !r.hasStarted()).stream().min(Comparator.comparingDouble((r) -> r.distanceToSqr(c))).ifPresent((r) -> r.play(clip));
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
               case "soc_combo_length":
                  var10000 = CinderConfig.Boss.SOUL_OF_CINDER.combo() + this.boss.comboBonus;
                  break;
               case "soc_health":
                  var10000 = CinderConfig.Boss.SOUL_OF_CINDER.health();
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
         return this.boss.socTarget();
      }

      public boolean hasTarget() {
         return this.targetWithin(0.0D, 50.0D, false);
      }

      public void pickRandomTarget(boolean excludeTeam) {
         List<Entity> pick = this.boss.fighters(50.0D).sort("random").limit(1).find(this);
         if (!pick.isEmpty()) {
            FightScores.set((Entity)pick.get(0), "boss_target", 5000);
         }

      }

      public void jumpMarker(Vec3 pos) {
         this.boss.jumpTo(pos);
      }

      public void resetHits(double radius) {
         this.boss.resetHitFlags(this.boss.position(), radius);
      }

      public void tpToRandomFighter() {
         List<Entity> pick = Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 1, Integer.MAX_VALUE).sort("random").limit(1).find(this);
         if (!pick.isEmpty()) {
            Entity p = (Entity)pick.get(0);
            this.moveOwner(p.position(), this.boss.getYRot(), 0.0F);
         }

      }
   }
}
