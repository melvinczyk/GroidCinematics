package com.groid.cinematics.added.soulslike.cinder.te;

import com.groid.cinematics.added.soulslike.cinder.BossMusic;
import com.groid.cinematics.added.soulslike.cinder.CinderArenas;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.CinderConfig;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.cinder.script.LandingCues;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import com.groid.cinematics.added.soulslike.cinder.CinderKeep;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TimeEraserEntity extends CinderBossEntity {
   public static final int FIGHT_ID = 13;
   private static final CinderScript.ClipTable CLIPS = new CinderScript.ClipTable() {
      public Map<String, int[]> landings() {
         return LandingCues.TIME_ERASER;
      }

      public Map<String, int[]> clips() {
         return TeClips.CLIPS;
      }

      public List<String> tickOrder() {
         return TeClips.TICK_ORDER;
      }

      public void frame(CinderScript s, String clip, int tick) {
         TeClips.frame(s, clip, tick);
      }
   };
   private static final ResourceLocation OVERLAY_FONT = new ResourceLocation("groidcinematics", "cinder/original_bosses");
   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Melkor, Eraser of Time").withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.BOLD}), BossBarColor.RED, BossBarOverlay.PROGRESS);
   private boolean barActive;
   private final BossMusic bossMusic = new BossMusic();
   private boolean cowGone = true;
   private boolean fightRunning;
   private Vec3 deathDrop;
   private Vec3 throne;
   private float throneYaw;
   private CinderRigEntity clock;
   private boolean clockSummoned;
   private final Set<String> cuedThisTick = new HashSet();
   private int cueTick = -1;
   private boolean deathMusicStarted;
   private static final String[] RECOVERY = new String[]{null, null, "backwards_to_idle", null, null, "light_recovery", "heavy_recovery", "abyss_recovery", "gael_recovery", "nameless_recovery", "nameless_recovery", "kamehameha_recovery", "lightning_jump_recovery", "lightning_smash_recovery"};
   private static final String[] RECOVERY_WALKING = new String[]{null, null, null, null, null, "light_recovery_to_walking", "heavy_recovery_to_walking", "abyss_recovery_to_walking", "gael_recovery_to_walking", "nameless_recovery_to_walking", "nameless_recovery_to_walking", "kamehameha_recovery_to_walking", "lightning_jump_recovery_to_walking", "lightning_smash_recovery_to_walking"};
   private static final double LEASH_KEEP = 31.0D;
   private static final double LEASH_OPEN = 40.0D;
   private Vec3 leashCenter;
   private double leashRadius;
   private int invisibleTicks;

   public TimeEraserEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level, CLIPS);
      this.xpReward = 4200;
   }

   protected CinderScript createScript(CinderScript.ClipTable clips) {
      return new TimeEraserEntity.Script(this, clips);
   }

   public String sourceBoss() {
      return "te";
   }

   public String assetName() {
      return "melkor";
   }

   public int fightId() {
      return 13;
   }

   protected void onFirstTick() {
      this.script.play("idle");
      this.script.set("boss_number", 13);
      this.script.set("boss_mode", 1);
      this.script.set("clock_mode", 1);
      this.script.set("boss_phase", 0);
      this.script.set("jump_animation", 0);
      this.addTag("fire_wave");
      if (this.throne == null) {
         this.throne = this.position();
         this.throneYaw = this.getYRot();
      }

   }

   protected void mainTick() {
      this.retreatWalkOff();
      this.landingBursts();
      this.main();
      this.watchInvisible();
      this.rosterTick();
      this.keepClock();
      this.updatePresentation();
   }

   protected void onRemovedByCommand() {
      this.bossRemove();
   }

   protected boolean killByCommand() {
      if (this.deathDrop == null && !this.script.isPlaying("aw_death")) {
         this.script.fn("te/boss_death");
      }

      return true;
   }

   private void main() {
      this.obstacleDetection();
      int mode = this.script.get("movement_mode");
      switch (mode) {
         case -1:
            this.script.fn("te/soc/idle");
         case 0:
         default:
            break;
         case 1:
            this.script.fn("te/soc/running_to_target");
            break;
         case 2:
            this.script.fn("te/soc/facing_target");
            break;
         case 3:
            this.script.fn("te/soc/walking_backwards");
            break;
         case 4:
            this.script.fn("te/soc/phase_change_shockwave");
            break;
         case 5:
         case 6:
            this.script.fn("te/soc/shooting_kamehameha");
            break;
         case 7:
            this.script.fn("te/soc/rolling_to_target");
            break;
         case 8:
            this.script.fn("te/soc/running_sideways");
            break;
         case 9:
            this.script.fn("te/soc/spinning");
            break;
         case 10:
            this.script.fn("te/soc/intro_cutscene");
            break;
         case 11:
            this.script.fn("te/soc/facing_target_backwards");
            break;
         case 12:
            this.script.fn("te/soc/spinning_wheel");
            this.script.tpTurn(false, 0.0D, 0.0D, 0.0D, -2.0D, 0.0D, false);
      }

      this.leash();
      int damage = this.script.get("damage_mode");
      if (damage == 1) {
         this.script.fn("te/soc/damage/abyss");
      }

      if (damage == 2) {
         this.script.fn("te/soc/damage/thrust");
      }

      if (damage == 3) {
         this.script.fn("te/soc/damage/spinning");
      }

      if (!this.script.in("jump_animation", 1, Integer.MAX_VALUE)) {
         this.gravitySnap();
      }

      if (this.script.in("jump_to_marker", 1, 1)) {
         this.script.fn("te/soc/jump_to_marker");
      }

      this.script.sub("bossbar_timer", 1);
      if (!this.script.in("bossbar_timer", 1, Integer.MAX_VALUE)) {
         this.updateBossbar();
      }

      if (this.script.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         this.script.fn("te/soc/lightning_rain");
      }

      if (this.script.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         this.script.sub("cutscene_timer", 1);
      }

      if (this.script.in("cutscene_timer", 40, 40)) {
         this.script.set("cutscene_timer", -1);
      }

      if (this.script.in("music_timer", 2, Integer.MAX_VALUE)) {
         this.script.sub("music_timer", 1);
      }

      if (this.script.in("music_timer", 1, 1)) {
         this.script.stopSound("record", "");
         boolean two = this.getTags().contains("boss_phase_2");
         this.script.sound(two ? "slb.te.music.3" : "slb.te.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
         this.script.set("music_timer", two ? 3160 : 4600);
      }

      if (this.script.in("timeskip_timer", 2, Integer.MAX_VALUE)) {
         this.script.sub("timeskip_timer", 1);
      }

      if (this.script.in("timeskip_timer", 1, 1)) {
         this.script.fn("te/timeskip");
      }

   }

   private void obstacleDetection() {
      int mode = this.script.get("obstacle_detection");
      if (mode >= 1 && mode <= 5) {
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
            if (!this.script.isVoid(true, sideways ? p[0] : 0.0D, 3.0D, sideways ? 0.0D : p[1], "voids_except_light")) {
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

   private void updateBossbar() {
      if (!this.script.in("boss_phase_change", 1, 1) && this.script.in("boss_active", 1, 1)) {
         this.script.set("boss_health", this.cowGone ? 0 : this.poolHealth());
      }

      if (this.script.get("boss_health") < this.script.get("boss_previous_health")) {
         if (this.script.get("timeskip_timer") <= 380) {
            this.script.sound("slb.aw.hurt", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
         }

         if (this.getTags().contains("aura")) {
            this.script.fn("te/timeskip");
         }
      }

      this.script.set("boss_previous_health", this.script.get("boss_health"));
      int threshold = this.script.get("te_health");
      int value = this.script.get("boss_health") - threshold;
      this.bar.setProgress(healthProgress(value, 500000 - threshold));
      int health = this.script.get("boss_health");
      if (this.script.in("boss_phase", 2, 2) && health >= 1 && health <= this.script.get("final_boss_attack_health") && !this.getTags().contains("boss_phase_2")) {
         this.script.fn("te/phase_change");
      }

      if (this.script.in("boss_phase", 2, 2) && health >= 1 && health <= this.script.get("te_health")) {
         this.script.fn("te/boss_death");
      }

      this.script.set("bossbar_timer", 5);
   }

   private void rosterTick() {
      if (this.tickCount % 10 == 0 && this.isAlive() && this.fightRunning) {
         Level t = this.level();
         if (t instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)t;

            for(ServerPlayer p : sl.players()) {
               boolean in = FightScores.get(p, "in_boss_fight") == 13;
               if (in && !p.isAlive()) {
                  leaveFight(p);
               } else if (!in && this.allowsPlayerJoin() && canFight(p) && p.distanceTo(this) <= 50.0F) {
                  this.joinFight(p);
               }
            }

            LivingEntity t2 = this.teTarget();
            if (t2 == null || !canFight(t2) || FightScores.get(t2, "in_boss_fight") != 13) {
               this.retarget(50.0D);
            }

            boolean anyone = this.anyoneToFight(50.0D);
            if (this.updateRetreat(anyone, (String)null)) {
               CinderArenas.abandonFight(this, "te");
            }

            return;
         }
      }

   }

   private void joinFight(ServerPlayer p) {
      FightScores.set(p, "in_boss_fight", 13);
   }

   private static void leaveFight(ServerPlayer p) {
      FightScores.set(p, "in_boss_fight", 0);
      FightScores.set(p, "boss_target", 0);
   }

   LivingEntity teTarget() {
      return (LivingEntity)fightersIn(this.level(), this.getBoundingBox().inflate(100.0D), (p) -> p.isAlive() && this.distanceTo(p) <= 100.0F && FightScores.get(p, "boss_target") >= 1).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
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
         if (this.script.isPlaying("aw_death")) {
            if (!this.deathMusicStarted) {
               this.deathMusicStarted = true;
               this.bossMusic.sync(sl, this.position(), true, (p) -> "slb.te.music.4");
               this.bossMusic.release();
            }

         } else {
            this.bossMusic.sync(sl, this.position(), active2, (p) -> this.script.in("phase_two_music", 1, 1) ? "slb.te.music.3" : (this.script.isPlaying("intro_cutscene") ? "slb.te.music.1" : "slb.te.music.2"));
         }
      }
   }

   public void onRemovedFromWorld() {
      this.bar.removeAllPlayers();
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         this.bossMusic.clear(sl);
      }

      this.clock = null;
      this.clockSummoned = false;
      super.onRemovedFromWorld();
   }

   public CinderConfig.Boss configBoss() {
      return CinderConfig.Boss.MELKOR;
   }

   protected int vanillaHealthSpan() {
      return CinderConfig.Boss.MELKOR.health();
   }

   private void handFn(String name) {
      switch (name) {
         case "te/boss_died":
            this.bossDied();
            break;
         case "te/boss_init":
            this.onFirstTick();
            break;
         case "te/boss_remove":
            this.bossRemove();
            break;
         case "te/boss_reset":
            this.bossReset();
            break;
         case "te/boss_start":
            this.bossStart();
            break;
         case "te/main":
            this.main();
            break;
         case "te/update_bossbar":
            this.updateBossbar();
            break;
         case "te/timeskip":
            this.timeskip();
            break;
         case "te/recursive_timeskip":
            this.recursiveTimeskip();
            break;
         case "te/summon_big_fire_pillar":
            this.firePillar(this.script.contextPos(), "big");
            break;
         case "te/summon_small_fire_pillar":
            this.firePillar(this.script.contextPos(), "small");
            break;
         case "te/summon_death_fire_pillar":
            this.firePillar(this.script.contextPos(), "death");
            break;
         case "te/ignis":
            this.addTag("ignis");
            break;
         case "te/soc/combo_meter_check":
            this.comboMeterCheck();
            break;
         case "te/soc/damage/abyss":
            this.damageAbyss();
            break;
         case "te/soc/damage/gael":
            for(LivingEntity p : this.playersNear(this.position(), 5.0D)) {
               this.hit(p, byDifficulty(new float[]{8.0F, 12.0F, 16.0F, 20.0F, 24.0F}));
            }
            break;
         case "te/soc/damage/light":
            this.damageLight();
            break;
         case "te/soc/damage/heavy":
            this.damageLine(new double[]{1.0D, 2.0D, 3.0D}, 1.0D, 16.0D, false);
            break;
         case "te/soc/damage/lightning_jump":
            this.damageLightningJump();
            break;
         case "te/soc/damage/thrust":
            this.damageLine(new double[]{1.0D, 2.0D, 3.0D, 4.0D}, 1.5D, 8.0D, true);
            break;
         case "te/soc/damage/spinning":
            for(LivingEntity p : this.playersNear(this.position(), 2.0D)) {
               this.hit(p, byDifficulty(new float[]{8.0F, 12.0F, 16.0F, 20.0F, 24.0F}));
            }

            if (!this.playersNear(this.position(), 3.0D).isEmpty()) {
               this.script.set("spinning_meter", 5);
            }
            break;
         case "te/soc/facing_target":
            this.turnTowards(this.teTarget(), true);
            break;
         case "te/soc/facing_target_backwards":
            this.faceAway();
            break;
         case "te/soc/intro_cutscene":
            LivingEntity t = this.teTarget();
            if (t != null) {
               this.turnTowards(t, true);
               this.script.tpLocal(0.0D, 0.0D, 0.13D);
            }
            break;
         case "te/soc/jump_to_marker":
            this.jumpToMarker();
            break;
         case "te/soc/jump_to_marker_end":
            this.jumpToMarkerEnd();
            break;
         case "te/soc/rolling_to_target":
            this.turnTowards(this.teTarget(), true);
            this.script.tpLocal(0.0D, 0.0D, 0.8D);
            break;
         case "te/soc/running_sideways":
            this.runningSideways();
            break;
         case "te/soc/running_to_target":
            this.turnTowards(this.teTarget(), true);
            if (this.script.in("boss_phase", 2, 2) && this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, 0.651D * CinderConfig.CHASE_SPEED);
            }

            if (this.script.in("boss_phase", 1, 1) && this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, 0.15D * CinderConfig.CHASE_SPEED);
            }
            break;
         case "te/soc/spinning_wheel":
            this.spinningWheel();
            break;
         case "te/soc/summon_delayed_lightning":
            this.summonLightning("delayed_lightning");
            break;
         case "te/soc/summon_instant_lightning":
            this.summonLightning("instant_lightning");
            break;
         case "te/soc/transition_to/to_recovery":
            this.toRecovery();
            break;
         case "te/soc/walking_backwards":
            this.turnTowards(this.teTarget(), true);
            if (this.script.in("movement_active", 1, 1)) {
               this.script.tpLocal(0.0D, 0.0D, -0.13D);
            }

            if (this.script.in("movement_active", 0, 0)) {
               this.script.set("recovery_meter", 3);
            }
         case "te/soc/kamehameha_beam":
         case "te/soc/shooting_kamehameha":
         case "te/soc/lightning_rain":
         case "te/soc/phase_change_shockwave":
         case "lothran/epicfight_stamina":
         case "lothran/epicfight_staminaexecute":
         case "mob_battle/set_bossbar_max":
         case "adjust_config/set_boss_damage_hardcore":
            break;
         case "spawn/te/fog_wall_start":
            CinderArenas.melkorFogWall(this, this.throne, true);
            break;
         case "spawn/te/fog_wall_end":
            CinderArenas.melkorFogWall(this, this.throne, false);
            break;
         default:
            CinderBossEntity.LOGGER.warn("Melkor: no port for function {}", name);
      }

   }

   private void bossStart() {
      this.fightRunning = true;
      this.endRetreat();
      this.newHitbox();
      this.cowGone = false;
      CinderArenas.melkorFogWall(this, this.throne, true);
      boolean patches = this.playersNear(this.position(), 50.0D).stream().anyMatch((p) -> {
         if (p instanceof Player pl) {
            if (pl.getGameProfile().getName().equals("Patches")) {
               return true;
            }
         }

         return false;
      });
      if (patches) {
         this.addTag("ignis");
         this.addTag("mob_battle");
      }

      for(Entity p : Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator").find(this.script)) {
         FightScores.set(p, "in_boss_fight", 13);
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

      this.script.play("intro_cutscene");
      this.script.pauseClip("idle");
      int cfg = CinderConfig.Boss.MELKOR.health();
      this.script.set("te_health", 500000 - cfg);
      this.script.set("final_boss_attack_health", cfg / 2 + (500000 - cfg));
      this.script.set("current_animation", 3);
      this.script.set("previous_attack_animation", 10);
      this.script.set("combo_meter", 0);
      this.script.set("damage_taken", 0);
      this.script.set("range_decider_mode", 0);
      this.script.set("boss_phase", 2);
      this.script.set("abyss_watcher_number", 1);
      this.script.set("boss_mode", 1);
      this.script.set("boss_active", 1);
      this.script.set("phase_two_music", 0);
      this.script.set("jump_animation", 0);
      this.script.set("teleport_timer", 150);
      this.script.set("timeskip_timer", 460);
      this.script.set("recovery_health", this.poolHealth());
      this.createBar();
      this.script.sound("slb.te.music.1", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      this.script.set("music_timer", 4600);
      this.throne = this.position();
      this.throneYaw = this.getYRot();
   }

   private void comboMeterCheck() {
      if (this.script.chance(0.33D * CinderConfig.COMBO_CUT)) {
         this.script.set("combo_meter", 5);
      }

      this.script.add("combo_meter", 1);
      int length = CinderConfig.Boss.MELKOR.combo() + (this.getTags().contains("mob_battle") ? 5 : 0);
      boolean regular = !this.script.in("cutscene_timer", -1, -1) && this.script.in("boss_phase", 1, 2);
      if (regular) {
         this.script.fn(this.script.get("combo_meter") < length ? "te/soc/after_attack_close_range" : "te/soc/transition_to/to_recovery");
      }

      if (this.script.in("cutscene_timer", -1, -1)) {
         this.script.fn("te/soc/transition_to/to_special_attack");
      }

      if (!this.cowGone && !this.hitboxActive()) {
         this.setHitbox(true);
      }

      this.removeTag("catched_lightning");
      this.removeTag("threw_lightning");
   }

   private void toRecovery() {
      int cur = this.script.get("current_animation");
      String[] table = this.script.in("boss_phase", 2, 2) ? RECOVERY : (this.script.in("boss_phase", 1, 1) ? RECOVERY_WALKING : null);
      if (table != null && cur >= 0 && cur < table.length && table[cur] != null) {
         this.script.play(table[cur]);
      }

      for(String walk : new String[]{"backwards", "running", "walking", "aw_backwards", "aw_running", "aw_walking"}) {
         this.script.pauseClip(walk);
      }

      this.script.set("recovery_health", this.script.get("boss_health"));
      if (this.script.in("boss_phase", 2, 2)) {
         this.script.set("current_animation", 2);
      }

      if (this.script.in("boss_phase", 1, 1)) {
         this.script.set("current_animation", 3);
      }

      this.script.set("movement_mode", 0);
      this.script.set("movement_active", 1);
      this.script.set("combo_meter", 0);
      this.script.set("damage_taken", 0);
      this.script.rngArg("in", -1);
      this.script.rngArg("in1", 1);
      this.script.rngRange();
      this.script.set("recovery_meter", this.script.rngOut() + CinderConfig.RECOVERY_SKIP);
      this.script.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      this.script.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.75F);
      this.retarget(75.0D);
   }

   private void timeskip() {
      this.script.pauseAll();
      this.script.variant("invisible");
      this.clockVariant("invisible");
      LivingEntity t = this.teTarget();
      boolean far = t != null && this.distanceTo(t) >= 5.0F && this.distanceTo(t) <= 50.0F;
      this.script.rngArg("in", 1);
      this.script.rngArg("in1", far ? 5 : 2);
      this.script.rngRange();
      int pick = this.script.rngOut();
      this.script.set("movement_mode", 0);
      if (this.getTags().contains("aura")) {
         pick = 4;
         this.script.stopSound("record", "");
         this.script.sound("slb.te.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      }

      this.script.set("jump_animation", 0);
      switch (pick) {
         case 1:
            this.script.play("timeskip_gael");
            break;
         case 2:
            this.script.play("timeskip_heavy");
            break;
         case 3:
            this.script.play("timeskip_light");
            break;
         case 4:
         case 5:
            this.script.play("timeskip_jump");
      }

      this.script.add("combo_meter", 1);
      this.script.set("clock_mode", 1);
      this.script.rngArg("in", 300);
      this.script.rngArg("in1", 400);
      this.script.rngRange();
      this.script.set("timeskip_timer", this.script.rngOut());
      this.removeTag("aura");
      this.jumpMarker = null;
   }

   private void recursiveTimeskip() {
      Vec3 p = this.position();

      for(int i = 0; i < 10; ++i) {
         if (!this.level().getBlockState(BlockPos.containing(p.add(0.0D, 3.0D, 0.0D))).is(TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "cinder/voids_except_light")))) {
            return;
         }

         if (i < 9) {
            p = CinderScript.local(p, this.getYRot(), 0.0F, 0.5D, 0.0D, 0.2D);
         }
      }

      LivingEntity t = this.teTarget();
      float yaw = t == null ? this.getYRot() : CinderScript.yawTowards(p, t.getEyePosition());
      float pitch = t == null ? 0.0F : CinderScript.pitchTowards(p.add(0.0D, (double)this.getEyeHeight(), 0.0D), t.getEyePosition());
      this.moveTo(p.x, p.y, p.z, yaw, pitch);
      this.setYHeadRot(yaw);
      this.markTeleport();
   }

   private void bossDied() {
      this.fightRunning = false;
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         for(LivingEntity p : this.playersNear(this.position(), 75.0D)) {
            if (FightScores.get(p, "in_boss_fight") == 13 && p instanceof ServerPlayer sp) {
               sp.connection.send(new ClientboundSetTitlesAnimationPacket(30, 60, 30));
               if (sp.level().dimension() != com.groid.cinematics.memory.MemoryRealm.DIM)   // GROID: no words on screen in a memory
                  sp.connection.send(new ClientboundSetTitleTextPacket(Component.literal("LORD OF TIME FALLEN").withStyle(ChatFormatting.GOLD)));
            }
         }

         this.script.sound("slb.boss_slain", "master", 75.0D, 0.0D, 0.25F, 0.5F);
         this.script.stopSound("hostile", "");
         this.deathDrop = this.position().add(0.0D, 1.0D, 0.0D);

         for(LivingEntity p : this.playersNear(this.position(), 75.0D)) {
            if (FightScores.get(p, "in_boss_fight") == 13) {
               CinderArenas.grant(p, "defeat_melkor");
            }
         }

         for(LivingEntity p : this.fightersNear(this.position(), 100.0D)) {
            FightScores.set(p, "in_boss_fight", 0);
         }

         CinderArenas.melkorFogWall(this, this.throne, false);
         CinderArenas.melkorDefeated(this, this.throne, this.throneYaw);
      }
   }

   private void bossRemove() {
      this.fightRunning = false;
      this.removeBar();
      this.setHitbox(false);
      this.cowGone = true;
      this.removeClock();
      this.removeTag("mob_battle");
      this.removeTag("ignis");
   }

   private void bossReset() {
      this.fightRunning = false;
      this.unlockBattleKind();
      this.endRetreat();
      this.removeBar();
      this.removeClock();
      this.script.set("obstacle_detection", 0);
      this.script.set("cutscene_timer", 0);
      this.script.set("timeskip_timer", 0);
      this.script.set("timeskip_meter", 0);
      this.script.set("music_timer", 0);
      this.script.set("boss_mode", 1);
      this.script.set("jump_animation", 0);
      this.script.set("boss_active", 0);
      this.script.set("boss_phase", 0);
      this.script.set("phase_two_music", 0);
      this.script.set("damage_mode", 0);
      this.script.variant("invisible");
      this.script.pauseAll();
      this.script.play("reset_to_idle");
      this.script.set("movement_mode", 0);
      this.setHitbox(false);
      this.cowGone = true;

      for(int i = 1; i <= 4; ++i) {
         this.script.stopSound("record", "groidcinematics:slb.te.music." + i);
      }

      CinderArenas.melkorFogWall(this, this.throne, false);

      for(String tag : new String[]{"boss_phase_2", "aura", "mob_battle", "ignis", "used_fire_cracks"}) {
         this.removeTag(tag);
      }

   }

   private void damageAbyss() {
      for(LivingEntity p : this.playersNear(this.position(), 5.0D)) {
         if (hitFlag(p) >= 0) {
            this.hit(p, byDifficulty(new float[]{8.0F, 12.0F, 16.0F, 20.0F, 24.0F}));
         }

         setHitFlag(p, -1);
      }

   }

   private void damageLine(double[] steps, double radius, double reach, boolean once) {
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
            this.hit(p, byDifficulty(new float[]{8.0F, 12.0F, 16.0F, 20.0F, 24.0F}));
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

   }

   private void damageLight() {
      Vec3 behind = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, -2.5D);

      for(LivingEntity p : this.playersNear(behind, 2.5D)) {
         setHitFlag(p, 1);
      }

      for(LivingEntity p : this.playersNear(this.position(), 4.5D)) {
         if (hitFlag(p) != 1) {
            this.hit(p, byDifficulty(new float[]{8.0F, 12.0F, 16.0F, 20.0F, 24.0F}));
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), 16.0D)) {
         setHitFlag(p, 0);
      }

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
            this.hit(p, byDifficulty(new float[]{10.0F, 15.0F, 20.0F, 25.0F, 30.0F}));
         }
      }

      for(LivingEntity p : this.playersNear(this.position(), 50.0D)) {
         setHitFlag(p, 0);
      }

   }

   private void backTowardTarget(double look) {
      LivingEntity t = this.teTarget();
      if (t != null && !(this.distanceTo(t) > 75.0F)) {
         this.script.faceBlended(t.getEyePosition(), -5.0D, look, false);
      }
   }

   private void faceAway() {
      this.backTowardTarget(5.0D);
   }

   private void runningSideways() {
      this.turnTowards(this.teTarget(), true);
      if (this.script.isVoid(true, 2.5D, 3.0D, 0.0D, "voids_except_light") && this.script.isVoid(true, 1.0D, 3.0D, 0.0D, "voids_except_light")) {
         this.script.tpLocal(0.7D, 0.0D, 0.0D);
      }

      if (!this.script.isVoid(true, 3.5D, 3.0D, 0.0D, "voids_except_light") && !this.script.isVoid(true, 2.0D, 3.0D, 0.0D, "voids_except_light")) {
         this.script.tpLocal(0.0D, 0.0D, 0.5D);
      }

      this.script.set("timeskip_timer", 200);
   }

   private void spinningWheel() {
      if (!this.script.in("spinning_meter", 1, Integer.MAX_VALUE)) {
         this.backTowardTarget(15.0D);
      }

      this.script.set("movement_active", 1);
      this.script.set("timeskip_timer", 200);
      if (!this.script.isVoid(true, 0.0D, 3.0D, -2.5D, "voids_except_light")) {
         this.script.set("movement_active", 0);
      }

      if (!this.script.isVoid(true, 0.0D, 3.0D, -1.0D, "voids_except_light")) {
         this.script.set("movement_active", 0);
      }

      if (this.script.in("spinning_meter", 1, Integer.MAX_VALUE)) {
         this.script.sub("spinning_meter", 1);
      }

      if (this.script.in("spinning_meter", 1, 1)) {
         this.script.set("movement_mode", 12);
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
            LivingEntity t = this.teTarget();
            float yaw = t == null ? this.getYRot() : CinderScript.yawTowards(next, t.position());
            this.moveTo(next.x, next.y, next.z, yaw, 0.0F);
            this.setYHeadRot(yaw);
            if (this.position().distanceTo(this.jumpMarker) <= 1.4D) {
               this.script.fn("te/soc/jump_to_marker_end");
            }

         }
      }
   }

   private void jumpToMarkerEnd() {
      this.jumpMarker = null;
      this.script.set("jump_to_marker", 0);
      LivingEntity t = this.teTarget();
      if (t != null) {
         this.script.face(CinderScript.yawTowards(this.position(), t.position()), 0.0F);
      }

      int anim = this.script.get("current_animation");
      boolean gael = this.script.isPlaying("gael");
      this.script.later(2, () -> {
         if (anim == 12) {
            this.damageLightningJump();
         }

         if (anim == 8) {
            this.handFn("te/soc/damage/gael");
            this.landingBurst(gael ? 6.0D : 0.0D);
         }

         if (anim == 12) {
            this.firePillar(CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, 6.0D), "small");
         }

      });
   }

   private void skipTo(double up, double forward) {
      LivingEntity t = (LivingEntity)fightersIn(this.level(), this.getBoundingBox().inflate(100.0D), (p) -> p.isAlive() && this.distanceTo(p) <= 100.0F && FightScores.get(p, "boss_target") >= 1 && FightScores.get(p, "in_boss_fight") == 13).stream().findFirst().orElse(null);
      LOGGER.debug("[melkor timeskip] {} from {} to {}", new Object[]{this.script.activeClips(), this.position(), t == null ? "no target" : t.position()});
      if (t != null) {
         float yaw = CinderScript.yawTowards(t.position(), this.getEyePosition());
         Vec3 to = CinderScript.local(t.position(), yaw, 0.0F, 0.0D, up, forward);
         this.moveTo(to.x, to.y, to.z, CinderScript.yawTowards(to, t.getEyePosition()), CinderScript.pitchTowards(to.add(0.0D, (double)this.getEyeHeight(), 0.0D), t.getEyePosition()));
         this.setYHeadRot(this.getYRot());
         this.markTeleport();
      }
   }

   private void leash() {
      if (this.script.in("movement_active", 1, 1) && this.throne != null) {
         Level obstacle = this.level();
         if (obstacle instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)obstacle;
            int var10 = this.script.get("obstacle_detection");
            double step = !this.script.in("movement_mode", 12, 12) && var10 != 2 && var10 != 5 ? (var10 != 1 && var10 != 4 ? 0.0D : 2.5D) : -2.5D;
            if (step == 0.0D) {
               return;
            }

            if (this.leashCenter == null) {
               BlockPos keep = CinderKeep.arenaCenter(sl, BlockPos.containing(this.throne));
               this.leashCenter = keep != null ? Vec3.atBottomCenterOf(keep) : this.throne;
               this.leashRadius = keep != null ? 31.0D : 40.0D;
            }

            Vec3 next = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, step);
            double now = this.position().subtract(this.leashCenter).horizontalDistance();
            double then = next.subtract(this.leashCenter).horizontalDistance();
            if (then > this.leashRadius && then > now) {
               this.script.set("movement_active", 0);
            }

            return;
         }
      }

   }

   private void watchInvisible() {
      if (!this.originalVariant().equals("invisible")) {
         this.invisibleTicks = 0;
      } else if (++this.invisibleTicks >= 100) {
         LOGGER.warn("[melkor] invisible for 100 ticks at {}, clips {}: shown again", this.position(), this.script.activeClips());
         this.invisibleTicks = 0;
         this.script.variant("default");
         this.clockVariant("default");
      }
   }

   private void backToThrone() {
      if (this.throne != null) {
         this.moveTo(this.throne.x, this.throne.y, this.throne.z, this.throneYaw, 0.0F);
         this.setYHeadRot(this.throneYaw);
         this.setYBodyRot(this.throneYaw);
         this.markTeleport();
      }
   }

   private void landingBurst(double forward) {
      Level c = this.level();
      if (c instanceof ServerLevel sl) {
         Vec3 var10 = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, forward);
         BlockState ground = sl.getBlockState(BlockPos.containing(var10).below());
         double y = var10.y + 0.1D;
         double r = 4.0D;
         if (!ground.isAir()) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), var10.x, y, var10.z, 120, r * 0.5D, 0.2D, r * 0.5D, 0.35D);
         }

         sl.sendParticles(ParticleTypes.FLAME, var10.x, y, var10.z, 40, r * 0.4D, 0.1D, r * 0.4D, 0.08D);
         sl.sendParticles(ParticleTypes.CLOUD, var10.x, y, var10.z, 30, r * 0.35D, 0.05D, r * 0.35D, 0.12D);
      }
   }

   private void landingBursts() {
      if (this.script.isPlaying("malkor_light_combo_part2") && this.script.clipTime("malkor_light_combo_part2") == 23) {
         this.script.later(2, () -> this.landingBurst(6.0D));
      }

      if (this.script.isPlaying("timeskip_gael") && this.script.clipTime("timeskip_gael") == 31) {
         this.script.later(2, () -> this.landingBurst(0.0D));
      }

   }

   private void firePillar(Vec3 at, String clip) {
      if (this.getTags().contains("boss_phase_2")) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)var4;
            CinderRigEntity.spawnFirePillar(sl, this, at, clip);
            return;
         }
      }

   }

   private void firePillarAtTarget(double radius, String clip) {
      LivingEntity t = this.teTarget();
      if (t != null && (double)this.distanceTo(t) <= radius) {
         this.firePillar(t.position(), clip);
      }

   }

   private void fireWave() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         CinderRigEntity.spawnFireWave(sl, this, CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, 4.0D), this.getYRot());
      }
   }

   private void summonClock(boolean appearing) {
      Level at = this.level();
      if (at instanceof ServerLevel sl) {
         this.removeClock();
         Vec3 var4 = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 3.1D, -2.296875D);
         this.clock = CinderRigEntity.spawn(sl, CinderRigEntity.Rig.CLOCK, this, var4, this.getYRot(), 0.0F);
         if (!appearing) {
            this.clock.play("clock_spinning_loop_slower2");
            this.clock.clockVariant(this.originalVariant().equals("invisible") ? "invisible" : "default");
         }

         this.clockSummoned = true;
      }
   }

   private void keepClock() {
      if (this.clockSummoned && this.fightRunning && (this.clock == null || this.clock.isRemoved())) {
         CinderBossEntity.LOGGER.debug("[melkor clock] gone ({}), summoned again", this.clock == null ? "none" : this.clock.getRemovalReason());
         this.summonClock(false);
      }

      if (!this.clockSummoned && this.fightRunning && this.isAlive() && !this.script.isPlaying("intro_cutscene") && this.script.activeClips().stream().noneMatch((c) -> c.contains("death"))) {
         CinderBossEntity.LOGGER.debug("[melkor clock] missing in the fight, summoned");
         this.summonClock(false);
      }

   }

   private void removeClock() {
      if (this.clock != null && !this.clock.isRemoved()) {
         CinderBossEntity.LOGGER.debug("[melkor clock] removed with the fight, clips {}", this.script.activeClips());
      }

      if (this.clock != null) {
         this.clock.discard();
      }

      this.clock = null;
      this.clockSummoned = false;
   }

   private void clockVariant(String name) {
      if (this.clock != null && !this.clock.isRemoved()) {
         this.clock.clockVariant(name);
      }

      CinderBossEntity.LOGGER.debug("[melkor clock] {} at {} (clock {})", new Object[]{name, this.script.activeClips(), this.clock == null ? "none" : (this.clock.isRemoved() ? "removed" : "present")});
   }

   private void soundAtEachPlayer(String id, SoundSource category, double radius) {
      Level holder = this.level();
      if (holder instanceof ServerLevel sl) {
         Holder var9 = CinderScript.soundHolder(id);

         for(ServerPlayer p : sl.players()) {
            if ((double)p.distanceTo(this) <= radius) {
               p.connection.send(new ClientboundSoundPacket(var9, category, p.getX(), p.getY(), p.getZ(), 5.0F, 1.0F, this.getRandom().nextLong()));
            }
         }

      }
   }

   private void overlay(double radius, String glyph, boolean times) {
      Level var6 = this.level();
      if (var6 instanceof ServerLevel sl) {
         for(ServerPlayer p : sl.players()) {
            if (!((double)p.distanceTo(this) > radius)) {
               if (times) {
                  p.connection.send(new ClientboundSetTitlesAnimationPacket(1, 0, 1));
               }

               if (glyph != null) {
                  p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(glyph).withStyle((s) -> s.withFont(OVERLAY_FONT))));
               }
            }
         }

      }
   }

   private void cue(String where) {
      if (this.tickCount != this.cueTick) {
         this.cueTick = this.tickCount;
         this.cuedThisTick.clear();
      }

      if (this.cuedThisTick.add(where)) {
         switch (where) {
            case "timeskip_gael/leaf_0_effects_0":
            case "timeskip_heavy/leaf_0_effects_0":
            case "timeskip_light/leaf_0_effects_0":
            case "timeskip_jump/leaf_0_effects_0":
            case "reset_to_idle/leaf_0_effects_0":
            case "gigant_lightning_bolt/leaf_81_effects_0":
               this.soundAtEachPlayer("slb.te.skip", SoundSource.HOSTILE, 100.0D);
               this.clockVariant("invisible");
               break;
            case "timeskip_jump3/leaf_0_effects_0":
            case "timeskip_jump/leaf_18_effects_0":
            case "timeskip_jump3/leaf_16_effects_0":
            case "aw_death@110":
            case "jump_back_to_running_sideways_part1@29":
            case "malkor_running_sideways_part2@23":
               this.clockVariant("invisible");
               break;
            case "timeskip_jump/leaf_60_effects_0":
            case "timeskip_jump/leaf_61_effects_0":
            case "timeskip_jump3/leaf_129_effects_0":
            case "malkor_running_sideways_part2@4":
               this.clockVariant("default");
               break;
            case "timeskip_gael/leaf_1_effects_0":
               this.skipTo(3.0D, 5.0D);
               this.overlay(100.0D, "\ue611", true);
               break;
            case "timeskip_heavy/leaf_1_effects_0":
            case "timeskip_light/leaf_1_effects_0":
               this.skipTo(0.0D, -4.0D);
               this.overlay(100.0D, "\ue611", true);
               break;
            case "timeskip_jump/leaf_3_effects_0":
            case "timeskip_jump3/leaf_1_effects_0":
               this.skipTo(1.0D, 5.0D);
               this.overlay(100.0D, "\ue611", true);
               break;
            case "timeskip_gael/leaf_3_effects_0":
            case "timeskip_heavy/leaf_3_effects_0":
            case "timeskip_light/leaf_3_effects_0":
            case "timeskip_jump/leaf_5_effects_0":
            case "timeskip_jump3/leaf_3_effects_0":
               this.overlay(100.0D, "\ue612", false);
               this.clockVariant("default");
               break;
            case "gigant_lightning_bolt/leaf_82_effects_0":
               this.overlay(100.0D, "\ue611", true);
               break;
            case "gigant_lightning_bolt/leaf_84_effects_0":
            case "reset_to_idle/leaf_3_effects_0":
               this.overlay(100.0D, "\ue612", false);
               break;
            case "reset_to_idle/leaf_1_effects_0":
               this.backToThrone();
               this.overlay(100.0D, "\ue611", true);
               break;
            case "malkor_running_sideways_part2/leaf_0_effects_0":
               this.soundAtEachPlayer("slb.te.skip", SoundSource.VOICE, 50.0D);
               break;
            case "malkor_running_sideways_part2/leaf_1_effects_0":
               this.overlay(50.0D, "\ue611", true);
               break;
            case "malkor_running_sideways_part2/leaf_3_effects_0":
               this.overlay(50.0D, "\ue612", false);
               break;
            case "intro_cutscene/leaf_40_effects_0":
               this.summonClock(true);
               break;
            case "timeskip_gael@37":
            case "malkor_jump_attack_2@30":
               this.firePillarAtTarget(16.0D, "small");
               break;
            case "timeskip_jump@72":
            case "timeskip_jump3@142":
               this.firePillarAtTarget(50.0D, "big");
               break;
            case "aw_death/leaf_76_effects_0":
               this.firePillar(this.position(), "death");
               break;
            case "backwards_to_malkor_fire_cracks/leaf_13_effects_0":
            case "backwards_to_malkor_fire_cracks/leaf_33_effects_0":
            case "jump_back_to_malkor_fire_cracks_combo/leaf_14_effects_0":
            case "jump_back_to_malkor_fire_cracks_combo/leaf_34_effects_0":
               this.fireWave();
               break;
            case "backwards/leaf_35_effects_0":
               if (!this.getTags().contains("used_fire_cracks") && this.getTags().contains("boss_phase_2") && this.script.in("boss_phase", 2, 2) && !this.fighters(50.0D).find(this.script).stream().filter((p) -> p.distanceTo(this) >= 10.0F).toList().isEmpty() && this.script.chance(0.5D)) {
                  this.script.set("detection_number", 1);
               }
         }

      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("TeCowGone", this.cowGone);
      tag.putBoolean("TeFightRunning", this.fightRunning);
      tag.putBoolean("TeClock", this.clockSummoned);
      if (this.throne != null) {
         tag.putDouble("TeThroneX", this.throne.x);
         tag.putDouble("TeThroneY", this.throne.y);
         tag.putDouble("TeThroneZ", this.throne.z);
         tag.putFloat("TeThroneYaw", this.throneYaw);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("TeCowGone")) {
         this.cowGone = tag.getBoolean("TeCowGone");
      }

      this.fightRunning = tag.getBoolean("TeFightRunning");
      this.clockSummoned = tag.getBoolean("TeClock");
      if (tag.contains("TeThroneX")) {
         this.throne = new Vec3(tag.getDouble("TeThroneX"), tag.getDouble("TeThroneY"), tag.getDouble("TeThroneZ"));
         this.throneYaw = tag.getFloat("TeThroneYaw");
      }

   }

   private static final class Script extends CinderScript {
      private final TimeEraserEntity boss;

      Script(TimeEraserEntity boss, CinderScript.ClipTable clips) {
         super(boss, clips);
         this.boss = boss;
      }

      public void fn(String name) {
         if (this.boss.retreating() && name.equals("te/timeskip")) {
            if (!this.boss.originalVariant().equals("invisible")) {
               return;
            }

            name = "te/boss_reset";
         }

         boolean walkingOff = this.isPlaying("backwards") || this.isPlaying("running") || this.isPlaying("backwards_to_idle");
         if (!this.boss.retreatIntercepts(name, "te/soc/after_attack_close_range", "te/soc/transition_to/to_recovery", walkingOff)) {
            if (!TeFunctions.call(this, name)) {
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
      }

      public void effectRigAtTarget(String rig) {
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
               case "te_combo_length":
                  var10000 = CinderConfig.Boss.MELKOR.combo() + (this.boss.getTags().contains("mob_battle") ? 5 : 0);
                  break;
               case "te_health":
                  var10000 = CinderConfig.Boss.MELKOR.health();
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
         return this.boss.teTarget();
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

      protected void teleported() {
         this.boss.markTeleport();
      }

      public void resetHits(double radius) {
         this.boss.resetHitFlags(this.boss.position(), radius);
      }

      public void tpToRandomFighter() {
         List<Entity> pick = Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 1, Integer.MAX_VALUE).sort("random").limit(1).find(this);
         if (!pick.isEmpty()) {
            this.moveOwner(((Entity)pick.get(0)).position(), this.boss.getYRot(), 0.0F);
         }

      }
   }
}
