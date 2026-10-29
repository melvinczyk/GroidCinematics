// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.entity;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.CombatMath;
import com.groid.cinematics.openhand.paimon.wop.combat.EncounterState;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonArenaController;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonBlockBreaking;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonCombatDirector;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonEffects;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHazards;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMobility;
import com.groid.cinematics.openhand.paimon.wop.compat.AzazelCompat;
import com.groid.cinematics.openhand.paimon.wop.frienddialogue.PaimonFriendDialogueServer;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonDialogueS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonNetwork;
import com.groid.cinematics.openhand.paimon.wop.realm.FallenRealm;
import com.groid.cinematics.openhand.paimon.wop.realm.RealmController;
import com.groid.cinematics.openhand.paimon.wop.spy.SpyQuest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PaimonEntity extends PathfinderMob implements GeoEntity {
   public static final int IDLE = 0;
   public static final int SWIPE = 1;
   public static final int LUNGE = 2;
   public static final int FALL = 3;
   public static final int RISE = 4;
   public static final int CAST = 5;
   public static final int GUARD = 6;
   public static final int STAGGER = 7;
   public static final int FALLEN = 8;
   public static final int ROYAL_SLASH_A = 9;
   public static final int ROYAL_SLASH_B = 10;
   public static final int ROYAL_FINISHER = 11;
   public static final int RUSH_CHARGE = 12;
   public static final int RUSH = 13;
   public static final int FLIGHT_TAKEOFF = 14;
   public static final int AERIAL_CHARGE = 15;
   public static final int DIVE = 16;
   public static final int CAST_LIGHT = 17;
   public static final int CAST_HEAVY = 18;
   public static final int HORIZON_SLASH = 19;
   public static final int HALO_CAST = 20;
   public static final int SPEAR_CAST = 21;
   public static final int SLAM = 22;
   public static final int PHANTOM_CAST = 23;
   public static final int ULTIMATE_CAST = 24;
   public static final int RECOVERY = 25;
   public static final int PHASE2_AWAKEN = 26;
   public static final int FALLEN_SNAP = 27;
   private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ANIMATION = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ANIMATION_SERIAL = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> FIREBALL = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PHASED = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.BOOLEAN);
   /** GROID: the True Paimon (the Mansion's, three times an Echo's life, falls and rises again into his second phase); otherwise an Echo raised by a Calling (one phase). */
   private static final EntityDataAccessor<Boolean> TRUE_PAIMON = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.BOOLEAN);
   /** GROID: life per tier (each phase), before the encounter's scaling for extra players. */
   public static final double TRUE_HEALTH = 1500.0D, ECHO_HEALTH = 700.0D;
   private static final EntityDataAccessor<Boolean> DEATH_CUTSCENE = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation[] ANIMATIONS = new RawAnimation[]{RawAnimation.begin().thenLoop("idle"), RawAnimation.begin().thenPlay("throwflame"), RawAnimation.begin().thenPlay("lunge"), RawAnimation.begin().thenPlayAndHold("fakedeath"), RawAnimation.begin().thenPlay("rise"), RawAnimation.begin().thenPlayAndHold("cast"), RawAnimation.begin().thenLoop("guard"), RawAnimation.begin().thenPlay("stagger"), RawAnimation.begin().thenLoop("fallen"), RawAnimation.begin().thenPlay("royal_slash_a"), RawAnimation.begin().thenPlay("royal_slash_b"), RawAnimation.begin().thenPlay("royal_finisher"), RawAnimation.begin().thenPlayAndHold("rush_charge"), RawAnimation.begin().thenLoop("rush"), RawAnimation.begin().thenPlay("flight_takeoff"), RawAnimation.begin().thenPlayAndHold("aerial_charge"), RawAnimation.begin().thenLoop("dive"), RawAnimation.begin().thenPlay("cast_light"), RawAnimation.begin().thenPlayAndHold("cast_heavy"), RawAnimation.begin().thenPlay("horizon_slash"), RawAnimation.begin().thenPlayAndHold("halo_cast"), RawAnimation.begin().thenPlayAndHold("spear_cast"), RawAnimation.begin().thenPlay("slam"), RawAnimation.begin().thenPlayAndHold("phantom_cast"), RawAnimation.begin().thenPlayAndHold("ultimate_cast"), RawAnimation.begin().thenPlay("recovery"), RawAnimation.begin().thenPlayAndHold("phase2_awaken"), RawAnimation.begin().thenPlay("fallen_snap"), RawAnimation.begin().thenPlayAndHold("ash_form"), RawAnimation.begin().thenLoop("hover"),
         RawAnimation.begin().thenLoop("kneel_broken"), RawAnimation.begin().thenLoop("dust_rise"), RawAnimation.begin().thenLoop("apo_reveal")};   // GROID: ours (tools/gen_paimon_assets.py, checked in Blockbench)
   /** GROID: the slots of our clips in {@link #animate}: formed out of ash in the air (the Summoning), hovering on his wings; his Apotheosis's: broken on his knees, rising into the dust, his second shape revealed. */
   public static final int ANIM_ASH_FORM = 28, ANIM_HOVER = 29, ANIM_KNEEL_BROKEN = 30, ANIM_DUST_RISE = 31, ANIM_APO_REVEAL = 32;
   /** GROID: his second shape at rest and on the move in the fight: never still. */
   private static final RawAnimation GEM_IDLE_ANIM = RawAnimation.begin().thenLoop("gem_idle"), GEM_FLY_ANIM = RawAnimation.begin().thenLoop("gem_fly");
   private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
   private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.groidcinematics.paimon"), BossBarColor.RED, BossBarOverlay.PROGRESS);
   private final PaimonEffects effects = new PaimonEffects(this);
   private final PaimonHazards hazards = new PaimonHazards(this);
   private final PaimonCombatDirector director = new PaimonCombatDirector(this);
   private final PaimonMobility mobility = new PaimonMobility(this);
   private final PaimonArenaController arena = new PaimonArenaController(this);
   private final Set<UUID> participants = new HashSet();
   private final ArrayDeque<Vec3> footprints = new ArrayDeque();
   private UUID footprintTarget;
   private UUID decisionOwner;
   private Vec3 home;
   private Vec3 decisionStart;
   private Vec3 lastLungeFrom;
   private Vec3 lastLungeTo;
   private int stateTicks;
   private int emptyTicks;
   private int dialogueElapsed;
   private int dialogueDuration;
   private int animationSeen = -1;
   private int targetHoldTicks;
   private static final EntityDataAccessor<Integer> VISUAL_SCENE_TICKS = SynchedEntityData.defineId(PaimonEntity.class, EntityDataSerializers.INT);
   private int deathCutsceneTicks;
   private DamageSource pendingDeathSource;
   private String dialogueKey = "";
   private float poise;
   private double encounterScale = 1.0D;
   private UUID sparOpponent;
   private boolean sparring;
   private boolean sparHard;
   private boolean sparFinishPending;
   private boolean sparFinishPlayerWon;
   private boolean friendlyForcedLanding;

   public PaimonEntity(EntityType<? extends PathfinderMob> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 70;
      this.bossBar.setVisible(false);
      this.bossBar.setDarkenScreen(true);
      this.bossBar.setCreateWorldFog(true);
      this.bossBar.setPlayBossMusic(false);                       // GROID: no music
   }

   /** GROID: how much faster than his own mod he fights (his combat clock, effects and attack clips all run at this rate). */
   public static final float TRUE_TEMPO = 1.6F, ECHO_TEMPO = 1.35F;
   private double tempoCarry;

   /** GROID: his second shape's tempo (the True Paimon, gem dust incarnate; at most 2, two combat steps a tick). */
   public static final float GEM_TEMPO = 1.8F;

   public float tempo() {
      return this.gemForm() ? GEM_TEMPO : this.isTruePaimon() ? TRUE_TEMPO : ECHO_TEMPO;
   }

   /** GROID: the True Paimon's second shape (the gem dust incarnate, after his Apotheosis): drawn in it, and faster, with more workings. */
   public boolean gemForm() {
      return this.isTruePaimon() && this.secondPhase();
   }

   /** GROID: how many combat steps this tick takes (1 or 2), so the clock averages {@link #tempo()}. */
   private int steps() {
      this.tempoCarry += this.tempo() - 1.0D;
      if (this.tempoCarry >= 1.0D) {
         this.tempoCarry -= 1.0D;
         return 2;
      }
      return 1;
   }

   /** GROID: held by a scene of ours (PaimonScenes): ticks left, and where. Nothing of his fight runs while held. */
   public int held;
   public net.minecraft.world.phys.Vec3 heldAt;
   /** GROID: his last death is our Ash scene (PaimonScenes.ash), not his own cutscene: his body is kept until it ends, then he is ash and the Chariot comes. */
   private boolean groidAsh;

   public boolean isTruePaimon() {
      return this.entityData.get(TRUE_PAIMON);
   }

   /** GROID: makes this the True Paimon; call before it is added to the world. */
   public void makeTrue() {
      this.entityData.set(TRUE_PAIMON, true);
      this.bossBar.setName(Component.translatable("entity.groidcinematics.paimon.true"));
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(TRUE_HEALTH);
      this.setHealth(this.getMaxHealth());
   }

   private double tierHealth() {
      return this.isTruePaimon() ? TRUE_HEALTH : ECHO_HEALTH;
   }

   public static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 400.0D).add(Attributes.MOVEMENT_SPEED, 0.33D).add(Attributes.ATTACK_DAMAGE, 9.0D).add(Attributes.FOLLOW_RANGE, 170.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.ARMOR, 6.0D);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(STATE, 0);
      this.entityData.define(ANIMATION, 0);
      this.entityData.define(ANIMATION_SERIAL, 0);
      this.entityData.define(MOVE, -1);
      this.entityData.define(FIREBALL, false);
      this.entityData.define(PHASED, false);
      this.entityData.define(TRUE_PAIMON, false);
      this.entityData.define(DEATH_CUTSCENE, false);
      this.entityData.define(VISUAL_SCENE_TICKS, 0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
   }

   public EncounterState state() {
      return EncounterState.decode(this.entityData.get(STATE));
   }

   public boolean secondPhase() {
      return this.state() == EncounterState.PHASE_TWO;
   }

   public boolean friendly() {
      return this.state() == EncounterState.FRIENDLY || this.state() == EncounterState.SPARING;
   }

   public boolean fireball() {
      return this.entityData.get(FIREBALL);
   }

   public boolean phased() {
      return this.entityData.get(PHASED);
   }

   public boolean deathCutscene() {
      return this.entityData.get(DEATH_CUTSCENE);
   }

   public int moveId() {
      return this.entityData.get(MOVE);
   }

   public ServerLevel server() {
      return (ServerLevel)this.level();
   }

   public PaimonEffects effects() {
      return this.effects;
   }

   public PaimonHazards hazards() {
      return this.hazards;
   }

   public PaimonMobility mobility() {
      return this.mobility;
   }

   public PaimonArenaController arena() {
      return this.arena;
   }

   public int stateTicks() {
      return this.stateTicks;
   }

   public void setMove(int id) {
      this.entityData.set(MOVE, id);
   }

   public void animate(int animation) {
      if (animation != 1 && animation != 9 && animation != 10 && animation != 19) {
         if (animation != 13 && animation != 16) {
            if (animation == 26) {
               WopAudio.play(this, "storm", 1.0F, 0.65F, 20);
            } else if (animation == 3 || animation == 8) {
               WopAudio.play(this, "mob_death", 0.7F, 0.7F, 20);
            }
         } else {
            WopAudio.play(this, "rush", 0.58F, 0.8F, 8);
         }
      } else {
         WopAudio.play(this, "slash", 0.58F, 0.9F, 3);
      }

      this.entityData.set(ANIMATION, animation);
      this.entityData.set(ANIMATION_SERIAL, this.entityData.get(ANIMATION_SERIAL) + 1);
   }

   public void setFireball(boolean value) {
      this.entityData.set(FIREBALL, value);
   }

   public void setPhased(boolean value) {
      this.entityData.set(PHASED, value);
   }

   public Vec3 arenaCenter() {
      return FallenRealm.contains(this.level()) ? FallenRealm.center(this.position()) : (this.home == null ? this.position() : this.home);
   }

   public boolean isParticipant(UUID uuid) {
      return this.participants.contains(uuid);
   }

   public void face(Vec3 direction) {
      float yaw = (float)Math.toDegrees(Math.atan2(-direction.x, direction.z));
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeLeashed(Player player) {
      return false;
   }

   public boolean canChangeDimensions() {
      return false;
   }

   public boolean canAttack(LivingEntity entity) {
      return this.state().fighting() && PaimonHitboxes.enemy(entity);
   }

   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   public EntityDimensions getDimensions(Pose pose) {
      return this.fireball() ? EntityDimensions.scalable(2.12F, 2.12F) : super.getDimensions(pose);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (FIREBALL.equals(key)) {
         this.refreshDimensions();
      }

   }

   public void travel(Vec3 input) {
      if (!this.state().fallen() && this.state() != EncounterState.REVIVING && !this.friendly() && !this.director.busy()) {
         super.travel(input);
      } else if (this.isNoGravity()) {
         this.setDeltaMovement(Vec3.ZERO);
      } else {
         super.travel(Vec3.ZERO);
      }
   }

   public void tick() {
      if (!this.level().isClientSide && this.state() == EncounterState.FRIENDLY) {
         this.setNoGravity(false);
      }

      super.tick();
      if (this.level().isClientSide && this.gemForm() && !this.deathCutscene() && !this.isInvisible()) this.shedGemDust();   // GROID
      if (!this.level().isClientSide && !this.isRemoved() && !this.dead) {   // GROID: dead, his fight stops (it gave him health back after his Ash, and he stood again)
         if (RealmController.tick(this)) {
            this.bossBar.setVisible(this.state().fighting());
            this.bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
         } else {
            this.entityData.set(VISUAL_SCENE_TICKS, this.deathCutsceneTicks > 0 ? this.deathCutsceneTicks : (this.state() == EncounterState.REVIVING ? this.stateTicks : 0));
            if (this.deathCutsceneTicks > 0) {
               this.deathCutsceneTick();
               if (this.deathCutsceneTicks > 0) {
                  this.arena.tick();
               net.minecraft.world.phys.Vec3 altar = com.groid.cinematics.openhand.calling.Calling.centre(this);   // GROID: an Echo is held to its altar
               if (altar != null && this.tickCount % 20 == 0 && this.position().subtract(altar).horizontalDistance() > com.groid.cinematics.openhand.calling.Calling.radius(this) + 4)
                  this.teleportTo(altar.x, altar.y + 1, altar.z);
               }

            } else if (!this.isDeadOrDying()) {
               ++this.stateTicks;
               if (this.home == null) {
                  this.home = this.position();
               }

               this.effects.tick();
               if (this.dialogueElapsed < this.dialogueDuration) {
                  ++this.dialogueElapsed;
                  if (!this.dialogueKey.equals("wait") && this.dialogueElapsed % 8 == 0 && this.dialogueElapsed < Math.min(90, this.dialogueDuration)) {
                  }
               }

               switch (this.state()) {
                  case WAITING:
                     if (this.stateTicks > 30 && this.tickCount % 10 == 0) {
                        Player player = this.nearest(52.0D);
                        if (player != null && this.hasLineOfSight(player)) {
                           this.engage(player);
                        }
                     }
                     break;
                  case PHASE_ONE:
                  case PHASE_TWO:
                     if (this.sparring) {
                        this.sparTick();
                     } else {
                        this.combatTick();
                     }
                     break;
                  case FALLING:
                     if (this.stateTicks >= 54) {                         // GROID: no mercy, no choice: the ending is refused and he stands again
                        this.assignDecisionOwner();
                        this.changeState(EncounterState.REVIVING);
                        if (this.isTruePaimon() && this.level() instanceof net.minecraft.server.level.ServerLevel sl) {   // GROID: his Apotheosis (our scene) in place of his own revival
                           com.groid.cinematics.openhand.paimon.PaimonScenes.apotheosis(sl, this);
                        }
                     }
                     break;
                  case MERCY:
                     this.mercyTick();
                     break;
                  case ABANDONED:
                     this.abandonmentTick();
                     break;
                  case REVIVING:
                     this.revivalTick();
                     break;
                  case SPARING:
                     if (this.stateTicks >= 28) {
                        this.changeState(EncounterState.FRIENDLY);
                        this.setHealth(this.getMaxHealth());
                        this.animate(0);
                        this.setNoAi(true);
                        this.say("spared", 90);
                     }
                     break;
                  case FRIENDLY:
                     this.setNoGravity(false);
                     this.noPhysics = false;
                     if (!this.friendlyForcedLanding && this.onGround()) {
                        this.friendlyForcedLanding = false;
                        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
                        this.setNoAi(true);
                     } else {
                        this.friendlyForcedLanding = true;
                        this.setNoAi(false);
                        this.getNavigation().stop();
                        this.setTarget((LivingEntity)null);
                        double vy = this.getDeltaMovement().y;
                        if (vy > -0.35D) {
                           vy = -0.35D;
                        }

                        this.setDeltaMovement(this.getDeltaMovement().x * 0.35D, vy, this.getDeltaMovement().z * 0.35D);
                     }
               }

               this.arena.tick();
               net.minecraft.world.phys.Vec3 altar = com.groid.cinematics.openhand.calling.Calling.centre(this);   // GROID: an Echo is held to its altar
               if (altar != null && this.tickCount % 20 == 0 && this.position().subtract(altar).horizontalDistance() > com.groid.cinematics.openhand.calling.Calling.radius(this) + 4)
                  this.teleportTo(altar.x, altar.y + 1, altar.z);
               this.bossBar.setVisible(this.state().fighting());
               this.bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
            }
         }
      }
   }

   private void engage(Player player) {
      this.setNoAi(false);
      this.director.reset();
      this.participants.clear();

      for(Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(30.0D), PaimonHitboxes::enemy)) {
         this.participants.add(p.getUUID());
      }

      this.participants.add(player.getUUID());
      this.home = this.position();
      this.encounterScale = 1.0D + 0.35D * (double)Math.max(0, Math.min(4, this.participants.size()) - 1);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * this.encounterScale);
      this.setHealth(this.getMaxHealth());
      this.changeState(EncounterState.PHASE_ONE);
      this.bossBar.setColor(BossBarColor.YELLOW);
      this.setTarget(player);
      this.director.grace(24);
      this.updateBossViewers();
   }

   private void combatTick() {
      Player nearest = (Player)(FallenRealm.contains(this.level()) ? RealmController.combatTarget(this) : this.nearest(156.0D));
      if (nearest != null && !(nearest.position().distanceToSqr(this.arenaCenter()) > 32400.0D)) {
         if (this.emptyTicks > 0) {
            this.director.grace(35);
         }

         label73: {
            this.emptyTicks = 0;
            LivingEntity target = this.getTarget();
            if (target instanceof Player) {
               Player p = (Player)target;
               if (PaimonHitboxes.enemy(p) && !(this.distanceToSqr(target) > 22500.0D)) {
                  ++this.targetHoldTicks;
                  break label73;
               }
            }

            this.setTarget(nearest);
            this.targetHoldTicks = 0;
         }

         this.participants.add(nearest.getUUID());
         if (this.tickCount % 80 == 0 && this.participants.size() > 1) {
            this.retargetCoop();
         }

         if (this.tickCount % 20 == 0) {
            this.updateBossViewers();
         }

         if (this.tickCount % 12 == 0 && this.getTarget() != null) {
            UUID uuid = this.getTarget().getUUID();
            if (!uuid.equals(this.footprintTarget)) {
               this.footprints.clear();
               this.footprintTarget = uuid;
            }

            Vec3 point = this.getTarget().position();
            if (this.footprints.isEmpty() || ((Vec3)this.footprints.peekLast()).distanceToSqr(point) > 0.6D) {
               this.footprints.addLast(point);
            }

            while(this.footprints.size() > 3) {
               this.footprints.removeFirst();
            }
         }

         if (this.tickCount % 20 == 0) {
            this.poise = Math.max(0.0F, this.poise - 3.0F);
         }

         for (int step = this.steps(); step > 0; --step) {          // GROID: the tempo
            this.director.tick();
            if (this.state().fighting()) {
               this.hazards.tick();
               if (step > 1) this.effects.tick();
            }
         }

      } else {
         if (this.emptyTicks++ == 0) {
            this.clearCombat();
         }

         if (this.emptyTicks >= 400) {
            this.resetEncounter();
         }

      }
   }

   private void retargetCoop() {
      LivingEntity current = this.getTarget();
      List<Player> options = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(158.0D), (player) -> PaimonHitboxes.enemy(player) && this.participants.contains(player.getUUID()) && this.hasLineOfSight(player));
      if (!options.isEmpty()) {
         options.sort(Comparator.comparingDouble(this::distanceToSqr));
         Player best = (Player)options.get(0);
         if (current == null || this.distanceTo(current) > 14.0F || this.targetHoldTicks > 160) {
            if (this.targetHoldTicks > 160) {
               best = (Player)options.stream().filter((player) -> player != current).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(best);
            }

            this.setTarget(best);
            this.targetHoldTicks = 0;
         }

      }
   }

   private void updateBossViewers() {
      for(ServerPlayer player : this.server().players()) {
         if (PaimonHitboxes.enemy(player) && player.distanceToSqr(this) < 28900.0D) {
            this.bossBar.addPlayer(player);
            this.participants.add(player.getUUID());
         } else {
            this.bossBar.removePlayer(player);
         }
      }

   }

   @Nullable
   private Player nearest(double radius) {
      return (Player)this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(radius), PaimonHitboxes::enemy).stream().filter((p) -> this.distanceToSqr(p) <= radius * radius).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
   }

   private void changeState(EncounterState state) {
      this.entityData.set(STATE, state.ordinal());
      this.stateTicks = 0;
      if (!this.level().isClientSide) {
         this.arena.sync();
      }

   }

   private void clearCombat() {
      this.director.cancel();
      this.hazards.clear();
      this.effects.clear();
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.setFireball(false);
      this.setPhased(false);
      this.setNoGravity(false);
      this.setTarget((LivingEntity)null);
      this.poise = 0.0F;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide) amount *= com.groid.cinematics.openhand.calling.Calling.wardFactor(this);   // GROID: an Echo is warded by its altar's seals
      if (!this.level().isClientSide && RealmController.locked(this)) {
         return false;
      } else if (this.level().isClientSide) {
         return false;
      } else if (this.sparring && amount >= Math.max(0.0F, this.getHealth() - 1.0F)) {
         this.setHealth(1.0F);
         this.finishFriendlySpar(true);
         return false;
      } else if (this.deathCutscene()) {
         return false;
      } else if (source.is(DamageTypes.GENERIC_KILL)) {
         return super.hurt(source, amount);
      } else if (!this.friendly() && !this.state().fallen() && this.state() != EncounterState.REVIVING && !source.is(DamageTypeTags.IS_FIRE)) {
         if (this.state() == EncounterState.WAITING) {
            Entity damaged = source.getEntity();
            if (damaged instanceof Player) {
               Player player = (Player)damaged;
               if (PaimonHitboxes.enemy(player)) {
                  this.engage(player);
               }
            }
         }

         if (source.getDirectEntity() == source.getEntity()) {
            Entity var9 = source.getEntity();
            if (var9 instanceof LivingEntity) {
               LivingEntity attacker = (LivingEntity)var9;
               if (this.director.intercept(attacker, amount)) {
                  return false;
               }
            }
         }

         float before = this.getHealth();
         boolean damaged = super.hurt(source, amount);
         if (damaged && this.state().fighting()) {
            Entity var6 = source.getEntity();
            if (var6 instanceof Player) {
               Player player = (Player)var6;
               this.participants.add(player.getUUID());
               if (this.director.recovering() && source.getDirectEntity() == player) {
                  this.poise += Math.max(0.0F, before - this.getHealth());
                  if (this.poise >= 38.0F) {
                     this.stagger(28);
                  }
               }
            }
         }

         return damaged;
      } else {
         return false;
      }
   }

   public void die(DamageSource source) {
      if (this.level().isClientSide || !RealmController.preventPrematureDeath(this, source)) {
         if (!this.level().isClientSide && this.sparring) {
            this.finishFriendlySpar(true);
         } else if (!this.level().isClientSide && this.state() == EncounterState.PHASE_ONE && this.isTruePaimon() && !source.is(DamageTypes.GENERIC_KILL) && !source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            this.clearCombat();
            this.setHealth(1.0F);
            this.changeState(EncounterState.FALLING);
            this.animate(3);
            this.bossBar.removeAllPlayers();
            Entity var3 = source.getEntity();
            if (var3 instanceof Player) {
               Player player = (Player)var3;
               this.decisionOwner = player.getUUID();
            }

            AzazelCompat.play(this.server(), this.position(), "azazel_damage1", SoundEvents.WITHER_HURT, 0.9F, 0.65F);
         } else if (!this.level().isClientSide && this.state() == EncounterState.PHASE_TWO && !this.deathCutscene() && !source.is(DamageTypes.GENERIC_KILL) && !source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            this.clearCombat();
            this.setHealth(1.0F);
            this.pendingDeathSource = source;
            this.deathCutsceneTicks = 1;
            this.entityData.set(DEATH_CUTSCENE, true);
            this.setNoAi(true);
            this.setInvisible(false);
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.bossBar.removeAllPlayers();
            this.animate(7);
            AzazelCompat.play(this.server(), this.position(), "azazel_damage1", SoundEvents.WITHER_HURT, 0.92F, 0.56F);
            if (this.isTruePaimon() && this.level() instanceof net.minecraft.server.level.ServerLevel sl) {   // GROID: our Ash scene in place of his own
               this.groidAsh = true;
               com.groid.cinematics.openhand.paimon.PaimonScenes.ash(sl, this);
            }
         } else {
            if (!this.level().isClientSide) {
               this.clearCombat();
               this.arena.end();
               this.bossBar.removeAllPlayers();
               this.animate(3);
            }

            super.die(source);
            if (this.dead && this.isTruePaimon() && !source.is(DamageTypes.GENERIC_KILL) && !source.is(DamageTypes.FELL_OUT_OF_WORLD)   // GROID: /kill or the void does not break him
                  && this.level() instanceof net.minecraft.server.level.ServerLevel sl) {
               com.groid.cinematics.openhand.paimon.PaimonGate.ashed(sl.getServer(), this);   // GROID: the door opens
               com.groid.cinematics.openhand.paimon.PaimonScenes.ash(sl, this);
            }

         }
      }
   }

   public void stagger(int ticks) {
      if (this.level().isClientSide || !RealmController.locked(this)) {
         if (this.state().fighting()) {
            this.hazards.clear();
            this.effects.clear();
            this.director.stagger(ticks);
            this.poise = 0.0F;
            AzazelCompat.play(this.server(), this.position(), "defence", SoundEvents.SHIELD_BREAK, 0.8F, 1.2F);
         }
      }
   }

   public void noticeHealing(Player player) {
      if (this.state().fighting() && this.distanceToSqr(player) < 324.0D && this.hasLineOfSight(player)) {
         this.director.noticedHealing();
      }

   }

   private void assignDecisionOwner() {
      Player existing = this.decisionOwner == null ? null : this.level().getPlayerByUUID(this.decisionOwner);
      if (existing == null || !PaimonHitboxes.enemy(existing) || !(this.distanceToSqr(existing) < 144.0D)) {
         Player closest = (Player)this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(12.0D), (p) -> PaimonHitboxes.enemy(p) && this.participants.contains(p.getUUID())).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
         this.decisionOwner = closest == null ? null : closest.getUUID();
      }
   }

   private void offerDecision() {
      if (this.decisionOwner != null) {
         Player var2 = this.level().getPlayerByUUID(this.decisionOwner);
         if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            PaimonNetwork.send(player, this.dialoguePacket("mercy", 240, 0, true));
         }
      }

   }

   private void mercyTick() {
      if (this.stateTicks % 20 == 0) {
         UUID old = this.decisionOwner;
         this.assignDecisionOwner();
         if (this.decisionOwner != null && !this.decisionOwner.equals(old)) {
            this.offerDecision();
         }

         if (this.decisionOwner == null) {
            Player witness = (Player)this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0D), (p) -> PaimonHitboxes.enemy(p) && this.participants.contains(p.getUUID())).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (witness != null && this.distanceToSqr(witness) >= 900.0D) {
               this.decisionOwner = witness.getUUID();
               this.decisionStart = this.position();
               this.changeState(EncounterState.ABANDONED);
               if (witness instanceof ServerPlayer) {
                  ServerPlayer spyWitness = (ServerPlayer)witness;
                  SpyQuest.onMercyChosen(this, spyWitness, false);
               }
            }
         }

      }
   }

   public boolean chooseMercy(ServerPlayer player, boolean spare) {
      if (!CombatMath.mayChoose(this.state(), this.participants.contains(player.getUUID()), player.getUUID().equals(this.decisionOwner), player.isAlive(), !player.isCreative() && !player.isSpectator(), this.distanceToSqr(player), this.hasLineOfSight(player))) {
         return false;
      } else {
         this.clearCombat();
         this.bossBar.removeAllPlayers();
         if (spare) {
            this.home = this.position();
            this.changeState(EncounterState.SPARING);
            this.animate(4);
            this.say("helped", 65);
         } else {
            this.decisionStart = player.position();
            this.changeState(EncounterState.ABANDONED);
            this.animate(8);
            this.say("abandoned", 65);
         }

         PaimonNetwork.send(player, this.dialoguePacket(spare ? "helped" : "abandoned", 65, 0, false));
         SpyQuest.onMercyChosen(this, player, spare);
         return true;
      }
   }

   private void abandonmentTick() {
      if (this.stateTicks >= 30 && this.stateTicks % 5 == 0) {
         Player witness = this.decisionOwner == null ? null : this.level().getPlayerByUUID(this.decisionOwner);
         if (witness != null && PaimonHitboxes.enemy(witness)) {
            if (this.decisionStart == null) {
               this.decisionStart = this.position();
            }

            if (CombatMath.leftCorpse(this.distanceToSqr(witness), witness.position().distanceToSqr(this.decisionStart))) {
               this.changeState(EncounterState.REVIVING);
            }

         } else {
            Player replacement = (Player)this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0D), (p) -> PaimonHitboxes.enemy(p) && this.participants.contains(p.getUUID())).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (replacement != null) {
               this.decisionOwner = replacement.getUUID();
               this.decisionStart = replacement.position();
            }

         }
      }
   }

   /** GROID: the colours of gem dust (Apotheosis's: indigo, periwinkle, blush), as {@code PaimonScripts.DUST}. */
   private static final org.joml.Vector3f[] GEM_DUST = {new org.joml.Vector3f(0.14F, 0.16F, 0.64F), new org.joml.Vector3f(0.54F, 0.51F, 0.76F), new org.joml.Vector3f(0.83F, 0.65F, 0.64F), new org.joml.Vector3f(1.0F, 0.89F, 0.93F)};

   /** GROID: his second shape sheds gem dust as he moves: motes off his body and wings, drifting up, and a spark now and then. */
   private void shedGemDust() {
      var r = this.getRandom();
      double h = 3.45D * 1.14D;
      for (int i = 0; i < 3; ++i) {
         double x = this.getX() + (r.nextDouble() - 0.5D) * 2.4D, y = this.getY() + 0.4D + r.nextDouble() * h, z = this.getZ() + (r.nextDouble() - 0.5D) * 2.4D;
         this.level().addParticle(new net.minecraft.core.particles.DustParticleOptions(GEM_DUST[r.nextInt(GEM_DUST.length)], 0.9F + r.nextFloat() * 0.7F), x, y, z, 0.0D, 0.02D, 0.0D);
      }
      if (r.nextInt(3) == 0) {
         this.level().addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, this.getX() + (r.nextDouble() - 0.5D) * 1.6D, this.getY() + 1.0D + r.nextDouble() * h * 0.8D, this.getZ() + (r.nextDouble() - 0.5D) * 1.6D, 0.0D, 0.03D, 0.0D);
      }
   }

   /** GROID: our Apotheosis scene has ended (or could not play): he stands in his second shape. */
   public void apotheosisDone() {
      if (this.state() == EncounterState.REVIVING) this.stateTicks = 600;
      this.revivalTick();
   }

   private void revivalTick() {
      if (this.isTruePaimon() && this.stateTicks < 600) this.stateTicks = 600;   // GROID: the True Paimon's rise is our scene (PaimonScenes.apotheosis), not his ceremony
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.setNoAi(true);
      if (this.stateTicks == 14) {
         this.say("wait", 58);
      }

      if (this.stateTicks == 24) {
         AzazelCompat.play(this.server(), this.position(), "azazel_pray", SoundEvents.BEACON_AMBIENT, 0.74F, 0.34F);
      }

      if (this.stateTicks == 96) {
         this.say("awakening_one", 72);
      }

      if (this.stateTicks == 118) {
         AzazelCompat.play(this.server(), this.position(), "fireball", SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.78F, 0.48F);
      }

      if (this.stateTicks == 170) {
         this.animate(4);
      }

      if (this.stateTicks == 218) {
         this.animate(26);
      }

      if (this.stateTicks == 230) {
         this.say("awakening_two", 74);
      }

      if (this.stateTicks == 252) {
         AzazelCompat.play(this.server(), this.position(), "azazel_phase", SoundEvents.END_PORTAL_SPAWN, 0.74F, 0.6F);
      }

      if (this.stateTicks == 366) {
         AzazelCompat.play(this.server(), this.position(), "azazel_phase", SoundEvents.WITHER_SPAWN, 0.76F, 0.68F);
      }

      if (this.stateTicks == 420) {
         this.say("awakening_three", 72);
      }

      if (this.stateTicks == 445) {
         AzazelCompat.play(this.server(), this.position(), "fireball", SoundEvents.LIGHTNING_BOLT_THUNDER, 0.72F, 0.54F);
      }

      if (this.stateTicks == 510) {
         this.say("awakening_four", 76);
      }

      if (this.stateTicks == 548) {
         AzazelCompat.play(this.server(), this.position(), "azazel_phase", SoundEvents.WITHER_SPAWN, 0.88F, 0.82F);
      }

      if (this.stateTicks == 580) {
         AzazelCompat.play(this.server(), this.position(), "fireball", SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F, 0.48F);
      }

      if (this.stateTicks >= 600) {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * 1.25D * this.encounterScale);
         this.setHealth(this.getMaxHealth());
         this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.isTruePaimon() ? 0.46D : 0.38D);   // GROID: his second shape is faster
         this.setNoAi(false);
         this.setInvisible(false);
         this.changeState(EncounterState.PHASE_TWO);
         this.animate(0);
         this.bossBar.setName(Component.translatable("entity.groidcinematics.paimon.phase_two"));
         this.bossBar.setColor(BossBarColor.PURPLE);
         Player player = this.nearest(40.0D);
         this.setTarget(player);
         this.director.phaseTwoOpener();
         if (this.isTruePaimon()) this.director.hold(Math.round(60 * GEM_TEMPO));   // GROID: three seconds out of his Apotheosis before he comes
         this.updateBossViewers();
      }

   }

   private void deathCutsceneTick() {
      ++this.deathCutsceneTicks;
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.setTarget((LivingEntity)null);
      this.bossBar.removeAllPlayers();
      if (this.groidAsh) {   // GROID: our Ash scene plays it (PaimonScenes.ash); at its end he dies, straight to the finish below
         if (this.deathCutsceneTicks < com.groid.cinematics.openhand.paimon.PaimonScenes.ashLength()) return;
         this.deathCutsceneTicks = 258;
      }

      if (this.deathCutsceneTicks == 2) {
         this.say("death_one", 70);
      }

      if (this.deathCutsceneTicks == 42) {
         this.animate(7);
      }

      if (this.deathCutsceneTicks == 70) {
         this.say("death_two", 70);
      }

      if (this.deathCutsceneTicks == 82) {
         AzazelCompat.play(this.server(), this.position(), "azazel_pray", SoundEvents.BEACON_DEACTIVATE, 0.82F, 0.46F);
      }

      if (this.deathCutsceneTicks == 112) {
         this.animate(7);
      }

      if (this.deathCutsceneTicks == 134) {
         this.say("death_three", 72);
      }

      if (this.deathCutsceneTicks == 154) {
         AzazelCompat.play(this.server(), this.position(), "azazel_phase", SoundEvents.END_PORTAL_SPAWN, 0.82F, 0.54F);
      }

      if (this.deathCutsceneTicks >= 82 && this.deathCutsceneTicks < 174) {
         this.setInvisible((this.deathCutsceneTicks / 5 & 1) == 0);
      } else if (this.deathCutsceneTicks >= 174 && this.deathCutsceneTicks < 230) {
         this.setInvisible((this.deathCutsceneTicks / 2 & 1) == 0);
      } else if (this.deathCutsceneTicks < 230) {
         this.setInvisible(false);
      }

      if (this.deathCutsceneTicks == 174) {
         this.animate(3);
      }

      if (this.deathCutsceneTicks == 192) {
         AzazelCompat.play(this.server(), this.position(), "azazel_phase", SoundEvents.WITHER_SPAWN, 0.92F, 0.4F);
      }

      if (this.deathCutsceneTicks == 230) {
         this.setInvisible(true);
         AzazelCompat.play(this.server(), this.position(), "fireball", SoundEvents.GENERIC_EXPLODE, 1.0F, 0.4F);
         AzazelCompat.play(this.server(), this.position(), "azazel_phase", SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F, 0.52F);
      }

      if (this.deathCutsceneTicks >= 258) {
         if (RealmController.completeDeath(this, this.pendingDeathSource)) {
            return;
         }

         DamageSource finalSource = this.pendingDeathSource != null ? this.pendingDeathSource : this.level().damageSources().generic();
         this.pendingDeathSource = null;
         this.deathCutsceneTicks = 0;
         this.entityData.set(DEATH_CUTSCENE, false);
         this.setInvisible(this.groidAsh);   // GROID: our Ash scene has already taken his body
         this.setNoAi(false);
         this.setNoGravity(false);
         this.arena.end();
         com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> this.setHealth(0.0F));   // GROID: his death, not a blow: the damage caps must not hold it
         super.die(finalSource);
         if (this.dead) {
            SpyQuest.onFinalDeath(this, finalSource);
            if (this.groidAsh && this.level() instanceof net.minecraft.server.level.ServerLevel sl)
               com.groid.cinematics.openhand.paimon.PaimonGate.ashed(sl.getServer(), this);   // GROID: the door opens, and the Chariot comes
         }
      }

   }

   private void resetEncounter() {
      this.getPersistentData().remove("WopFallenSnapUsed");
      this.getPersistentData().remove("WopFallenVictor");
      this.deathCutsceneTicks = 0;
      this.pendingDeathSource = null;
      this.entityData.set(DEATH_CUTSCENE, false);
      this.setInvisible(false);
      this.clearCombat();
      this.director.reset();
      this.changeState(EncounterState.WAITING);
      this.animate(0);
      this.participants.clear();
      this.decisionOwner = null;
      this.decisionStart = null;
      this.footprints.clear();
      this.encounterScale = 1.0D;
      this.emptyTicks = 0;
      this.bossBar.removeAllPlayers();
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0D);
      this.setHealth(this.getMaxHealth());
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
      this.bossBar.setName(Component.translatable(this.isTruePaimon() ? "entity.groidcinematics.paimon.true" : "entity.groidcinematics.paimon"));
      this.bossBar.setColor(BossBarColor.YELLOW);
      this.arena.debug(-1);
      if (this.home != null && this.level().hasChunkAt(BlockPos.containing(this.home)) && this.level().noCollision(this, this.getBoundingBox().move(this.home.subtract(this.position())))) {
         this.setPos(this.home);
      }

   }

   public void say(String key, int ticks) {
      this.dialogueKey = key;
      this.dialogueDuration = ticks;
      this.dialogueElapsed = 0;
      PaimonNetwork.tracking(this, this.dialoguePacket(key, ticks, 0, false));
   }

   private PaimonDialogueS2C dialoguePacket(String key, int ticks, int elapsed, boolean choice) {
      return new PaimonDialogueS2C(this.level().dimension().location(), this.getId(), this.getUUID(), key, ticks, elapsed, choice);
   }

   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.state() == EncounterState.FRIENDLY && !this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
         PaimonFriendDialogueServer.open(this, serverPlayer);
         return InteractionResult.CONSUME;
      } else if (this.state() == EncounterState.MERCY && !this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
         this.assignDecisionOwner();
         if (player.getUUID().equals(this.decisionOwner)) {
            this.offerDecision();
         } else {
            serverPlayer.displayClientMessage(Component.translatable("dialogue.groidcinematics.paimon.other_decider"), true);
         }

         return InteractionResult.CONSUME;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.effects.sync(player);
      this.arena.sync(player);
      if (this.state().fighting() && PaimonHitboxes.enemy(player)) {
         this.bossBar.addPlayer(player);
      }

      if (this.dialogueElapsed < this.dialogueDuration) {
         PaimonNetwork.send(player, this.dialoguePacket(this.dialogueKey, this.dialogueDuration, this.dialogueElapsed, false));
      }

   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossBar.removePlayer(player);
   }

   public void remove(Entity.RemovalReason reason) {
      if (!this.level().isClientSide) {
         this.hazards.clear();
         this.effects.clear();
         this.arena.end();
         this.bossBar.removeAllPlayers();
      }

      super.remove(reason);
   }

   public List<Vec3> targetFootprints() {
      return (List<Vec3>)(this.footprints.isEmpty() ? List.of(this.getTarget() == null ? this.position().add(this.getLookAngle().scale(5.0D)) : this.getTarget().position()) : new ArrayList(this.footprints));
   }

   public void rememberLunge(Vec3 from, Vec3 to) {
      this.lastLungeFrom = from;
      this.lastLungeTo = to;
   }

   public boolean startFriendlySpar(ServerPlayer player, boolean hard) {
      if (!this.level().isClientSide && this.state() == EncounterState.FRIENDLY && !this.sparring && player != null && player.isAlive()) {
         if (this.distanceToSqr(player) > 256.0D) {
            return false;
         } else {
            this.clearCombat();
            this.director.reset();
            this.participants.clear();
            this.participants.add(player.getUUID());
            this.sparOpponent = player.getUUID();
            this.sparring = true;
            this.sparHard = hard;
            this.sparFinishPending = false;
            this.sparFinishPlayerWon = false;
            this.setNoAi(false);
            this.bossBar.setVisible(true);
            this.bossBar.setName(Component.literal(hard ? "Paimon - Hard Spar" : "Paimon - Spar"));
            this.bossBar.setColor(hard ? BossBarColor.PURPLE : BossBarColor.YELLOW);
            if (hard) {
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * 1.25D * this.encounterScale);
               this.setHealth(this.getMaxHealth());
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.38D);
               this.changeState(EncounterState.PHASE_TWO);
               this.animate(0);
               this.setTarget(player);
               this.director.phaseTwoOpener();
            } else {
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * this.encounterScale);
               this.setHealth(this.getMaxHealth());
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
               this.changeState(EncounterState.PHASE_ONE);
               this.animate(0);
               this.setTarget(player);
               this.director.grace(20);
            }

            this.bossBar.addPlayer(player);
            return true;
         }
      } else {
         return false;
      }
   }

   private void sparTick() {
      Player player = this.sparOpponent == null ? null : this.server().getPlayerByUUID(this.sparOpponent);
      if (player != null && player.isAlive() && !player.isSpectator() && !(this.distanceToSqr(player) > 6400.0D)) {
         if (this.getTarget() != player) {
            this.setTarget(player);
         }

         this.participants.clear();
         this.participants.add(player.getUUID());
         if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            this.bossBar.addPlayer(serverPlayer);
         }

         this.bossBar.setVisible(true);
         this.bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
         if (this.tickCount % 20 == 0) {
            this.poise = Math.max(0.0F, this.poise - 3.0F);
         }

         this.director.tick();
         if (this.sparFinishPending) {
            boolean playerWon = this.sparFinishPlayerWon;
            this.sparFinishPending = false;
            this.sparFinishPlayerWon = false;
            this.finishFriendlySpar(playerWon);
         } else {
            if (this.sparring) {
               this.hazards.tick();
            }

         }
      } else {
         this.finishFriendlySpar(false);
      }
   }

   public boolean isSparringWith(Player player) {
      return this.sparring && player != null && this.sparOpponent != null && this.sparOpponent.equals(player.getUUID());
   }

   public void requestFriendlySparFinish(boolean playerWon) {
      if (this.sparring) {
         this.sparFinishPending = true;
         this.sparFinishPlayerWon = playerWon;
      }
   }

   public void finishFriendlySpar(boolean playerWon) {
      if (this.sparring) {
         Player player = this.sparOpponent == null ? null : this.server().getPlayerByUUID(this.sparOpponent);
         this.sparring = false;
         this.sparHard = false;
         this.sparOpponent = null;
         this.sparFinishPending = false;
         this.sparFinishPlayerWon = false;
         this.sparFinishPending = false;
         this.sparFinishPlayerWon = false;
         this.sparFinishPending = false;
         this.sparFinishPlayerWon = false;
         this.clearCombat();
         this.director.reset();
         this.bossBar.removeAllPlayers();
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * this.encounterScale);
         this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
         this.setHealth(this.getMaxHealth());
         this.changeState(EncounterState.FRIENDLY);
         this.animate(0);
         this.setNoGravity(false);
         this.noPhysics = false;
         this.getNavigation().stop();
         this.setTarget((LivingEntity)null);
         this.friendlyForcedLanding = !this.onGround();
         if (this.friendlyForcedLanding) {
            this.setNoAi(false);
            this.setDeltaMovement(0.0D, Math.min(this.getDeltaMovement().y, -0.22D), 0.0D);
         } else {
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            this.setNoAi(true);
         }

         this.fallDistance = 0.0F;
         if (player != null) {
            player.displayClientMessage(Component.translatable(playerWon ? "dialogue.groidcinematics.friend.spar.player_win" : "dialogue.groidcinematics.friend.spar.paimon_win"), false);
         }

      }
   }

   public void debugAttack(MoveId id) {
      Player player = this.nearest(30.0D);
      if (player != null) {
         if (!this.state().fighting()) {
            this.engage(player);
         }

         if (id.phase > 0 && !this.secondPhase()) {
            this.changeState(EncounterState.PHASE_TWO);
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * 1.25D * this.encounterScale);
            this.setHealth(this.getMaxHealth());
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.38D);
            this.bossBar.setColor(BossBarColor.PURPLE);
            this.bossBar.setName(Component.translatable("entity.groidcinematics.paimon.phase_two"));
         }

         this.clearCombat();
         this.setTarget(player);
         this.director.start(id);
      }
   }

   public void debugPhase(int phase) {
      Player player = this.nearest(40.0D);
      if (player != null) {
         if (!this.state().fighting()) {
            this.engage(player);
         }

         this.clearCombat();
         this.setTarget(player);
         if (phase == 2) {
            this.changeState(EncounterState.PHASE_TWO);
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * 1.25D * this.encounterScale);
            this.setHealth(this.getMaxHealth());
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.38D);
            this.bossBar.setColor(BossBarColor.PURPLE);
            this.bossBar.setName(Component.translatable("entity.groidcinematics.paimon.phase_two"));
            this.director.phaseTwoOpener();
         } else {
            this.changeState(EncounterState.PHASE_ONE);
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.tierHealth() * this.encounterScale);
            this.setHealth(this.getMaxHealth());
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
            this.bossBar.setColor(BossBarColor.YELLOW);
            this.bossBar.setName(Component.translatable(this.isTruePaimon() ? "entity.groidcinematics.paimon.true" : "entity.groidcinematics.paimon"));
            this.director.grace(10);
         }

         this.updateBossViewers();
      }
   }

   public void debugMercy() {
      Player player = this.nearest(30.0D);
      if (player != null) {
         if (!this.state().fighting()) {
            this.engage(player);
         }

         this.participants.add(player.getUUID());
         this.decisionOwner = player.getUUID();
         this.clearCombat();
         this.setHealth(1.0F);
         this.changeState(EncounterState.MERCY);
         this.animate(8);
         this.offerDecision();
      }
   }

   public void debugReset() {
      this.resetEncounter();
      this.arena.debug(-1);
   }

   public void debugArena(int stage) {
      this.arena.debug(stage);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "body", 3, (event) -> {
         int serial = this.entityData.get(ANIMATION_SERIAL);
         if (this.animationSeen != serial) {
            this.animationSeen = serial;
            event.getController().forceAnimationReset();
         }

         int animation = this.entityData.get(ANIMATION);
         event.getController().setAnimationSpeed(animation != 0 && this.state().fighting() ? this.tempo() : 1.0D);   // GROID: his clips keep pace with the tempo
         if (animation == 0 && this.gemForm() && !this.deathCutscene()) return event.setAndContinue(event.isMoving() ? GEM_FLY_ANIM : GEM_IDLE_ANIM);   // GROID
         return animation == 0 && event.isMoving() && !this.state().fallen() && !this.friendly() ? event.setAndContinue(WALK_ANIM) : event.setAndContinue(ANIMATIONS[Math.max(0, Math.min(ANIMATIONS.length - 1, animation))]);
      })});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.animationCache;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("TruePaimon", this.isTruePaimon());
      tag.putInt("PaimonState", this.sparring ? EncounterState.FRIENDLY.ordinal() : this.state().ordinal());
      tag.putInt("PaimonStateTicks", this.stateTicks);
      tag.putDouble("PaimonCoopScale", this.encounterScale);
      tag.putString("PaimonDialogue", this.dialogueKey);
      tag.putInt("PaimonDialogueAge", this.dialogueElapsed);
      tag.putInt("PaimonDialogueDuration", this.dialogueDuration);
      if (this.decisionOwner != null) {
         tag.putUUID("PaimonDecisionOwner", this.decisionOwner);
      }

      saveVector(tag, "PaimonHome", this.home);
      saveVector(tag, "PaimonDecisionStart", this.decisionStart);
      ListTag members = new ListTag();

      for(UUID uuid : this.participants) {
         members.add(NbtUtils.createUUID(uuid));
      }

      tag.put("PaimonParticipants", members);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(TRUE_PAIMON, tag.getBoolean("TruePaimon"));
      if (this.isTruePaimon()) this.bossBar.setName(Component.translatable("entity.groidcinematics.paimon.true"));
      this.entityData.set(STATE, EncounterState.decode(tag.getInt("PaimonState")).ordinal());
      this.stateTicks = Math.max(0, tag.getInt("PaimonStateTicks"));
      this.encounterScale = Math.max(1.0D, Math.min(2.05D, tag.getDouble("PaimonCoopScale")));
      this.decisionOwner = tag.hasUUID("PaimonDecisionOwner") ? tag.getUUID("PaimonDecisionOwner") : null;
      this.home = loadVector(tag, "PaimonHome");
      this.decisionStart = loadVector(tag, "PaimonDecisionStart");
      this.dialogueKey = tag.getString("PaimonDialogue");
      this.dialogueElapsed = tag.getInt("PaimonDialogueAge");
      this.dialogueDuration = tag.getInt("PaimonDialogueDuration");
      this.participants.clear();

      for(Tag value : tag.getList("PaimonParticipants", 11)) {
         this.participants.add(NbtUtils.loadUUID(value));
      }

      this.entityData.set(DEATH_CUTSCENE, false);
      this.deathCutsceneTicks = 0;
      this.pendingDeathSource = null;
      this.setInvisible(false);
      this.setFireball(false);
      this.setPhased(false);
      this.setNoGravity(false);
      this.setDeltaMovement(Vec3.ZERO);
      this.director.grace(24);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.secondPhase() ? 0.38D : 0.33D);
      if (!this.state().fallen() && (this.state() != EncounterState.REVIVING || this.stateTicks >= 76)) {
         if (this.state() != EncounterState.SPARING && this.state() != EncounterState.REVIVING) {
            this.animate(0);
         } else {
            this.animate(4);
         }
      } else {
         this.animate(8);
      }

      this.setNoAi(this.state() == EncounterState.FRIENDLY);
      if (this.secondPhase()) {
         this.bossBar.setName(Component.translatable("entity.groidcinematics.paimon.phase_two"));
      }

   }

   private static void saveVector(CompoundTag tag, String key, @Nullable Vec3 value) {
      if (value != null) {
         CompoundTag p = new CompoundTag();
         p.putDouble("x", value.x);
         p.putDouble("y", value.y);
         p.putDouble("z", value.z);
         tag.put(key, p);
      }
   }

   @Nullable
   private static Vec3 loadVector(CompoundTag tag, String key) {
      if (!tag.contains(key, 10)) {
         return null;
      } else {
         CompoundTag p = tag.getCompound(key);
         return new Vec3(p.getDouble("x"), p.getDouble("y"), p.getDouble("z"));
      }
   }

   public void move(MoverType type, Vec3 movement) {
      PaimonBlockBreaking.sweep(this, movement);
      super.move(type, movement);
   }

   public boolean realmSparring() {
      return this.sparring;
   }

   public void realmPause() {
      this.clearCombat();
   }

   public void realmResume() {
      this.director.grace(40);
      this.setNoGravity(false);
   }

   public int visualSceneTicks() {
      return this.entityData.get(VISUAL_SCENE_TICKS);
   }

   public void realmCompleteDeath(DamageSource source) {
      if (!this.dead) {
         this.pendingDeathSource = null;
         this.deathCutsceneTicks = 0;
         this.entityData.set(DEATH_CUTSCENE, false);
         this.setInvisible(false);
         this.setNoAi(false);
         this.setNoGravity(false);
         this.arena.end();
         com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> this.setHealth(0.0F));   // GROID: his death, not a blow
         super.die(source);
         if (this.dead) {
            SpyQuest.onFinalDeath(this, source);
         }

      }
   }
}
