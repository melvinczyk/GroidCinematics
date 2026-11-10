package com.groid.cinematics.added.soulslike.cinder.effect;

import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.CinderConfig;
import com.groid.cinematics.added.soulslike.cinder.CinderRegistry;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.FightScores;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CinderRigEntity extends Entity {
   private static final EntityDataAccessor<Integer> RIG = SynchedEntityData.defineId(CinderRigEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<String> CLIP = SynchedEntityData.defineId(CinderRigEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> CLIP_START = SynchedEntityData.defineId(CinderRigEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<String> VARIANT = SynchedEntityData.defineId(CinderRigEntity.class, EntityDataSerializers.STRING);
   private UUID ownerId;
   private CinderBossEntity owner;
   private UUID casterId;
   private String clip = "";
   private int clipTick = -1;
   private int lifeMeter;
   private int orbNumber;
   private int orbMode = 1;
   private int detection;
   private boolean struck;
   private boolean mirrored;
   private int lerpSteps;
   private double lerpX;
   private double lerpY;
   private double lerpZ;
   private float lerpYRot;
   private float lerpXRot;
   public static final double BEAM_DROP = 1.0D;
   private int lightWaveMeter;
   private int element;
   private static final String[] ELEMENT_VARIANTS = new String[]{null, "holy", "fire", "poison", "slowness", "weakness"};
   private static final String[] LO_ELEMENT_VARIANTS = new String[]{"default", "default", "ice", "flame", "witherflame", "default"};
   private int fireWaveMeter;
   private float casterDamage;
   private static final Set<Integer> BIG_BURNS = ticks(33, 35, 36, 38, 40, 42, 43, 45, 47, 49, 50, 52, 54, 55, 57, 58, 60, 62, 64, 65, 67, 69, 71, 72, 74, 76, 77, 79, 80, 82, 84, 86, 87, 89, 91, 93, 94, 96, 98, 99, 101, 102, 104, 106, 108, 109, 111, 113, 115, 116, 118, 120, 121, 123, 124, 126, 128, 130, 131, 133, 135, 137, 138, 140, 142, 143, 145, 146, 148, 150, 152, 153, 155, 157, 159, 160, 162, 164, 165, 167, 168, 170, 172);
   private static final Set<Integer> DEATH_BURNS = ticks(33, 35, 36, 38, 40, 42, 43, 45, 47, 49, 50, 52, 54, 55, 57, 58, 60, 62, 64, 65, 67, 69, 71, 72, 74, 76, 77, 79, 80, 82, 85, 87);
   private boolean burstShown;
   private static final int[][] WAVE_POINTS = new int[][]{new int[0], new int[0], {2}, {2}, {4, 6, 8}, {4, 6, 8}, {7, 9}, {7, 9}, {7, 9, 11, 13, 15}, {7, 9, 11, 13, 15}, {8, 10, 12, 14, 16}, {8, 10, 12, 14, 16}, {12}, {12}};
   private static final Map<Integer, String> CLOCK_APPEARING = Map.of(0, "invisible", 5, "default", 29, "fade_1", 45, "fade_2", 53, "fade_3", 61, "fade_4", 325, "default");
   private static final int INCANTATION_SPIN_END = 152;

   public CinderRigEntity(EntityType<? extends CinderRigEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
   }

   public static CinderRigEntity spawnForPlayer(ServerLevel level, CinderRigEntity.Rig rig, Player caster, Vec3 pos, float yaw, float pitch) {
      CinderRigEntity e = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), level);
      e.entityData.set(RIG, rig.ordinal());
      e.casterId = caster.getUUID();
      e.moveTo(pos.x, pos.y, pos.z, yaw, pitch);
      e.onSummon();
      level.addFreshEntity(e);
      return e;
   }

   private Player caster() {
      return this.casterId == null ? null : this.level().getPlayerByUUID(this.casterId);
   }

   public static CinderRigEntity spawn(ServerLevel level, CinderRigEntity.Rig rig, CinderBossEntity owner, Vec3 pos, float yaw, float pitch) {
      CinderRigEntity e = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), level);
      e.entityData.set(RIG, rig.ordinal());
      e.owner = owner;
      e.ownerId = owner == null ? null : owner.getUUID();
      e.moveTo(pos.x, pos.y, pos.z, yaw, pitch);
      e.onSummon();
      level.addFreshEntity(e);
      return e;
   }

   protected void defineSynchedData() {
      this.entityData.define(RIG, 0);
      this.entityData.define(CLIP, "");
      this.entityData.define(CLIP_START, 0);
      this.entityData.define(VARIANT, "");
   }

   public CinderRigEntity.Rig rig() {
      return CinderRigEntity.Rig.values()[this.entityData.get(RIG)];
   }

   public String visualClip() {
      return (String)this.entityData.get(CLIP);
   }

   public int visualClipStart() {
      return this.entityData.get(CLIP_START);
   }

   public String visualVariant() {
      return (String)this.entityData.get(VARIANT);
   }

   public String ajRig() {
      String var10000;
      switch (this.rig()) {
         case LIGHTNING:
            var10000 = "slb_lightning";
            break;
         case ORB:
            var10000 = "slb_soc_orb";
            break;
         case SPEAR:
            var10000 = "soc_lightning_spear";
            break;
         case FIRE:
            var10000 = "slb_aw_fire_effect";
            break;
         case BEAM:
            var10000 = "slb_soc_kamehameha";
            break;
         case NL_LIGHTNING:
            var10000 = "slb_nl_lightning";
            break;
         case NL_ORB:
            var10000 = "slb_nl_orb";
            break;
         case NL_SPEAR:
            var10000 = "slb_nl_lightning_spear";
            break;
         case NL_FIRE:
            var10000 = "slb_nl_fire_effect";
            break;
         case LIGHT_WAVE:
            var10000 = "nl_light_wave";
            break;
         case TE_FIRE_BURST:
            var10000 = "slb_te_fire_burst";
            break;
         case TE_FIRE_WAVE:
            var10000 = "slb_te_fire_wave";
            break;
         case CLOCK:
            var10000 = "clock";
            break;
         case LO_LIGHT_WAVE:
            var10000 = "light_wave";
            break;
         case LO_INCANTATION:
            var10000 = "lothran_incantations";
            break;
         case LO_TELEPORT:
            var10000 = "lothran_player_tp";
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   public boolean hasStarted() {
      return !this.clip.isEmpty();
   }

   public boolean struck() {
      return this.struck;
   }

   public void setMirrored(boolean mirrored) {
      this.mirrored = mirrored;
   }

   private void onSummon() {
      switch (this.rig()) {
         case LIGHTNING:
         case NL_LIGHTNING:
            this.lifeMeter = 200;
            break;
         case ORB:
         case NL_ORB:
            this.orbNumber = 0;
            this.orbMode = 1;
            this.play("summon");
            break;
         case SPEAR:
         case NL_SPEAR:
            this.play("loop");
            break;
         case FIRE:
         case NL_FIRE:
            this.lifeMeter = 23;
            break;
         case BEAM:
            this.play("kamehameha");
         case LIGHT_WAVE:
         case LO_LIGHT_WAVE:
         default:
            break;
         case TE_FIRE_BURST:
            this.lifeMeter = 300;
            break;
         case TE_FIRE_WAVE:
            this.lifeMeter = 300;
            this.play("animation");
            break;
         case CLOCK:
            this.entityData.set(VARIANT, "invisible");
            this.play("clock_appearing_slower");
            break;
         case LO_INCANTATION:
            this.entityData.set(VARIANT, "inc_all_invisible");
            break;
         case LO_TELEPORT:
            this.entityData.set(VARIANT, "all_invisible");
      }

   }

   public void setOrbNumber(int n) {
      this.orbNumber = n;
   }

   private CinderBossEntity owner() {
      if (this.owner == null && this.ownerId != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)var3;
            Entity var4 = sl.getEntity(this.ownerId);
            if (var4 instanceof CinderBossEntity) {
               CinderBossEntity b = (CinderBossEntity)var4;
               this.owner = b;
            }
         }
      }

      return this.owner;
   }

   public void play(String name) {
      this.clip = name;
      this.clipTick = 0;
      this.entityData.set(CLIP, name);
      this.entityData.set(CLIP_START, (int)this.level().getGameTime());
      this.runFrame();
   }

   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
      this.lerpX = x;
      this.lerpY = y;
      this.lerpZ = z;
      this.lerpYRot = yRot;
      this.lerpXRot = xRot;
      this.lerpSteps = this.rig() != CinderRigEntity.Rig.CLOCK && this.rig() != CinderRigEntity.Rig.LO_INCANTATION && this.rig() != CinderRigEntity.Rig.LO_TELEPORT ? steps : 1;
   }

   public double lerpTargetX() {
      return this.lerpSteps > 0 ? this.lerpX : this.getX();
   }

   public double lerpTargetY() {
      return this.lerpSteps > 0 ? this.lerpY : this.getY();
   }

   public double lerpTargetZ() {
      return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
   }

   public float lerpTargetXRot() {
      return this.lerpSteps > 0 ? this.lerpXRot : this.getXRot();
   }

   public float lerpTargetYRot() {
      return this.lerpSteps > 0 ? this.lerpYRot : this.getYRot();
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (this.lerpSteps > 0) {
            double f = 1.0D / (double)this.lerpSteps;
            this.setPos(this.getX() + (this.lerpX - this.getX()) * f, this.getY() + (this.lerpY - this.getY()) * f, this.getZ() + (this.lerpZ - this.getZ()) * f);
            this.setYRot(Mth.rotLerp((float)f, this.getYRot(), this.lerpYRot));
            this.setXRot((float)((double)this.getXRot() + (double)(this.lerpXRot - this.getXRot()) * f));
            --this.lerpSteps;
         }

         int t = (int)(this.level().getGameTime() - (long)this.visualClipStart());
         if (this.rig() == CinderRigEntity.Rig.TE_FIRE_BURST) {
            this.pillarParticles(t);
         }

         if (this.rig() == CinderRigEntity.Rig.TE_FIRE_WAVE) {
            this.waveParticles(t);
         }

      } else {
         if (this.clipTick >= 0) {
            ++this.clipTick;
            this.runFrame();
         }

         if (!this.isRemoved()) {
            switch (this.rig()) {
               case LIGHTNING:
               case FIRE:
               case NL_LIGHTNING:
               case NL_FIRE:
               case TE_FIRE_BURST:
               case TE_FIRE_WAVE:
                  if (--this.lifeMeter == 1) {
                     this.discard();
                  }
                  break;
               case ORB:
               case NL_ORB:
                  this.orbMain();
                  break;
               case SPEAR:
               case NL_SPEAR:
                  this.spearFlight();
                  break;
               case BEAM:
                  this.beamMain();
               case LIGHT_WAVE:
               case LO_LIGHT_WAVE:
               default:
                  break;
               case CLOCK:
                  this.clockMain();
                  break;
               case LO_INCANTATION:
                  this.incantationMain();
                  break;
               case LO_TELEPORT:
                  this.teleportMain();
            }

         }
      }
   }

   private void runFrame() {
      int t = this.clipTick;
      switch (this.rig()) {
         case LIGHTNING:
         case NL_LIGHTNING:
            this.lightningFrame(t);
            break;
         case ORB:
         case NL_ORB:
            this.orbFrame(t);
         case SPEAR:
         case NL_SPEAR:
         default:
            break;
         case FIRE:
         case NL_FIRE:
            this.fireFrame(t);
            break;
         case BEAM:
            if (t == 0) {
               this.sound("slb.soc.kamehameha.1", 50.0D, 3.0F);
            }

            if (t == 41) {
               this.sound("slb.soc.kamehameha.2", 50.0D, 3.0F);
            }

            if (t == 43) {
               this.detection = 1;
            }

            if (t >= 101) {
               this.discard();
            }
            break;
         case LIGHT_WAVE:
            this.lightWaveFrame(t);
            break;
         case TE_FIRE_BURST:
            this.fireBurstFrame(t);
            break;
         case TE_FIRE_WAVE:
            this.fireWaveFrame(t);
            break;
         case CLOCK:
            this.clockFrame(t);
            break;
         case LO_LIGHT_WAVE:
            this.loLightWaveFrame(t);
            break;
         case LO_INCANTATION:
            this.incantationFrame(t);
            break;
         case LO_TELEPORT:
            if (this.clip.equals("tp_out")) {
               if (t == 0) {
                  this.sound("slb.lothran.teleport.in", 50.0D, 3.0F, 0.75F);
               }

               if (t == 4) {
                  this.sound("slb.lothran.teleport.out", 50.0D, 3.0F);
                  this.entityData.set(VARIANT, "player_invisible");
               }

               if (t == 8) {
                  this.entityData.set(VARIANT, "");
               }

               if (t == 36) {
                  this.entityData.set(VARIANT, "all_invisible");
               }
            } else {
               if (t == 1) {
                  this.sound("slb.lothran.teleport.in", 50.0D, 3.0F);
               }

               if (t >= 36) {
                  this.discard();
               }
            }
      }

   }

   private void lightningFrame(int t) {
      switch (this.clip) {
         case "delayed_lightning":
            if (t == 1) {
               this.struck = true;
            }

            if (t == 18) {
               this.sound("slb.soc.lightning_strike", 200.0D, 3.0F);
            }

            if (t == 20) {
               this.lightningDamage(7.0D, CinderBossEntity.byDifficulty(5.0F, 8.0F, 10.0F, 15.0F, 23.0F));
            }

            if (t >= 31) {
               this.discard();
            }
            break;
         case "instant_lightning":
            if (t == 0) {
               this.sound("slb.soc.lightning_strike", 200.0D, 3.0F);
            }

            if (t == 2) {
               this.struck = true;
               this.lightningDamage(7.0D, CinderBossEntity.byDifficulty(5.0F, 8.0F, 10.0F, 15.0F, 23.0F));
               this.spellDamage();
            }

            if (t >= 14) {
               this.discard();
            }
            break;
         case "small_lightning":
            if (t == 0) {
               this.sound("slb.soc.lightning_strike", 200.0D, 3.0F);
            }

            if (t == 1) {
               this.lightningDamage(7.0D, CinderBossEntity.byDifficulty(5.0F, 8.0F, 10.0F, 15.0F, 23.0F));
            }

            if (t >= 10) {
               this.discard();
            }
            break;
         case "gigant_lightning":
            if (t == 0) {
               this.lightningDamage(30.0D, CinderBossEntity.byDifficulty(5.0F, 8.0F, 10.0F, 15.0F, 23.0F));
            }

            if (t >= 10) {
               this.discard();
            }
      }

   }

   private void lightningDamage(double radius, float amount) {
      Vec3 c = this.position();
      CinderBossEntity boss = this.owner();
      if (boss != null) {
         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(radius), (ex) -> ex.isAlive() && ex.position().distanceTo(c) <= radius && !ex.getTags().contains("cinder"))) {
            if (e != boss) {
               e.hurt(boss != null ? this.damageSources().mobAttack(boss) : this.damageSources().lightningBolt(), amount);
            }
         }

      }
   }

   private void spellDamage() {
      Vec3 c = this.position();
      Player caster = this.level().getNearestPlayer(c.x, c.y, c.z, 100.0D, (p) -> p.getTags().contains("lightning_spear"));
      if (caster != null) {
         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(7.0D), (ex) -> ex.isAlive() && ex != caster && ex.position().distanceTo(c) <= 7.0D && !ex.getTags().contains("soc"))) {
            e.hurt(this.damageSources().playerAttack(caster), ((Double)CinderConfig.SUNLIGHT_SPEAR_DAMAGE.get()).floatValue());
         }

      }
   }

   public void dropToSurface() {
      BlockPos top = this.level().getHeightmapPos(Types.MOTION_BLOCKING, BlockPos.containing(this.getX(), this.getY(), this.getZ()));
      this.moveTo(this.getX(), (double)top.getY(), this.getZ(), this.getYRot(), this.getXRot());
   }

   private void orbFrame(int t) {
      switch (this.clip) {
         case "summon":
            if (t == 12) {
               this.play(this.orbNumber <= 7 ? "loop" : "loop2");
            }
            break;
         case "loop":
            if (t >= 40) {
               if (this.random.nextDouble() < 0.33D) {
                  this.startTargeting();
               }

               this.play("loop");
            }
            break;
         case "loop2":
            if (t >= 40) {
               if (this.random.nextDouble() < 0.33D) {
                  this.startTargetingMob();
               }

               this.play("loop2");
            }
      }

   }

   public void startTargeting() {
      this.orbMode = 2;
      Player p = this.level().getNearestPlayer(this, 100.0D);
      if (p != null && !p.isCreative() && !p.isSpectator()) {
         this.faceExactly(p.position());
      }

      this.sparks(100);
      this.sound("slb.soc.orb.2", 50.0D, 3.0F, 0.75F);
   }

   private void startTargetingMob() {
      this.orbMode = 2;
      LivingEntity mob = this.nearestMob(75.0D);
      if (mob != null) {
         this.faceExactly(mob.position());
      }

      this.sparks(100);
      this.sound("slb.soc.orb.2", 50.0D, 3.0F, 0.75F);
   }

   private LivingEntity nearestMob(double radius) {
      return (LivingEntity)this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius), (e) -> e.isAlive() && !(e instanceof Player) && (double)e.distanceTo(this) <= radius).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
   }

   private void casterOrbMain() {
      Player caster = this.caster();
      if (this.orbMode == 1) {
         if (caster != null && !(caster.distanceTo(this) > 10.0F)) {
            double[] o;
            if (this.rig() == CinderRigEntity.Rig.NL_ORB) {
               double[][] arc = new double[][]{{-2.5D, 2.0D}, {-2.16D, 3.25D}, {-1.25D, 4.16D}, {0.0D, 4.5D}, {1.25D, 4.16D}, {2.16D, 3.25D}, {2.5D, 2.0D}};
               o = arc[Math.max(8, Math.min(14, this.orbNumber)) - 8];
            } else {
               double[][] arc = new double[][]{{-1.4D, 2.0D}, {-0.85D, 2.7D}, {0.0D, 3.0D}, {0.85D, 2.7D}, {1.4D, 2.0D}};
               o = arc[Math.max(8, Math.min(12, this.orbNumber)) - 8];
            }

            Vec3 p = CinderScript.local(caster.position(), caster.getYRot(), caster.getXRot(), o[0], o[1], 0.0D);
            this.moveTo(p.x, p.y, p.z, this.getYRot(), this.getXRot());
         } else {
            if (caster == null) {
               this.discard();
            }

         }
      } else {
         LivingEntity mob = this.nearestMob(75.0D);
         if (mob != null) {
            this.blendToward(mob.position(), 5.0D, 30.0D);
         }

         Vec3 next = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, 0.75D);
         this.moveTo(next.x, next.y, next.z, this.getYRot(), this.getXRot());
         if (this.nearestMob(1.0D) != null) {
            this.detection = -1;
         }

         if (!this.isVoid(this.position().add(0.0D, -0.1D, 0.0D))) {
            this.detection = -2;
         }

         if (this.detection == -1 || this.detection == -2) {
            for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0D), (ex) -> ex.isAlive() && !(ex instanceof Player) && ex.distanceTo(this) <= 2.0F)) {
               e.hurt(caster != null ? this.damageSources().indirectMagic(this, caster) : this.damageSources().magic(), this.rig() == CinderRigEntity.Rig.NL_ORB ? 7.0F : ((Double)CinderConfig.FIRELINK_ORB_DAMAGE.get()).floatValue());
            }
         }

         if (this.detection != -1 && this.detection != -2 && this.detection < (this.rig() == CinderRigEntity.Rig.NL_ORB ? 75 : 50)) {
            ++this.detection;
         } else {
            this.sparks(100);
            this.sound("slb.soc.orb.2", 50.0D, 3.0F, 0.75F);
            this.discard();
         }
      }
   }

   private void beamMain() {
      Player caster = this.caster();
      if (caster == null) {
         this.discard();
      } else {
         this.moveTo(caster.getX(), caster.getY(), caster.getZ(), caster.getYRot(), caster.getXRot());
         if (this.detection == 1) {
            Set<LivingEntity> hitNow = new HashSet();
            Vec3 c = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, -1.0D, 4.0D);

            for(int i = 0; i < 25; ++i) {
               c = CinderScript.local(c, this.getYRot(), this.getXRot(), 0.0D, 0.0D, 2.0D);

               final Vec3 cc = c;
               for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(cc, cc)).inflate(3.0D), (e2) -> e2.isAlive() && e2 != caster && e2.position().distanceTo(cc) <= 3.0D)) {
                  if (hitNow.add(e)) {
                     e.hurt(this.damageSources().indirectMagic(this, caster), ((Double)CinderConfig.FIRELINK_BEAM_DAMAGE.get()).floatValue());
                  }
               }

               Level var9 = this.level();
               if (var9 instanceof ServerLevel) {
                  ServerLevel sl = (ServerLevel)var9;
                  Vec3 sp = CinderScript.local(c, this.getYRot(), this.getXRot(), 0.0D, 2.0D, 0.0D);
                  sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.x, sp.y, sp.z, 5, 1.0D, 1.0D, 1.0D, 3.0D);
               }
            }

         }
      }
   }

   private void orbMain() {
      if (this.casterId != null) {
         this.casterOrbMain();
      } else {
         CinderBossEntity boss = this.owner();
         if (this.orbMode == 1) {
            if (boss == null) {
               this.discard();
            } else if (this.orbNumber >= 1) {
               double lift = this.rig() == CinderRigEntity.Rig.NL_ORB ? 1.0D : 0.0D;
               double[][] arc = new double[][]{{-2.5D, 3.0D + lift}, {-2.16D, 4.25D + lift}, {-1.25D, 5.16D + lift}, {0.0D, 5.5D + lift}, {1.25D, 5.16D + lift}, {2.16D, 4.25D + lift}, {2.5D, 3.0D + lift}};
               double[] o = arc[Math.max(1, Math.min(7, this.orbNumber)) - 1];
               Vec3 p = CinderScript.local(boss.position(), boss.getYRot(), boss.getXRot(), o[0], o[1], 0.0D);
               this.moveTo(p.x, p.y, p.z, this.getYRot(), this.getXRot());
            }
         } else {
            Entity target = boss == null ? null : boss.script().target();
            if (target != null) {
               this.blendToward(target.position(), 5.0D, 30.0D);
            }

            Vec3 next = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, 0.75D);
            this.moveTo(next.x, next.y, next.z, this.getYRot(), this.getXRot());
            if (this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 1.0D, false) != null) {
               this.detection = -1;
            }

            if (!this.isVoid(this.position().add(0.0D, -0.1D, 0.0D))) {
               this.detection = -2;
            }

            if (this.detection != -1 && this.detection != -2) {
               if (this.detection >= (this.rig() == CinderRigEntity.Rig.NL_ORB ? 75 : 50)) {
                  this.sparks(100);
                  this.sound("slb.soc.orb.2", 50.0D, 3.0F, 0.75F);
                  this.discard();
               } else {
                  ++this.detection;
               }
            } else {
               for(LivingEntity p : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0D), (px) -> px != boss && CinderBossEntity.isVictim(px) && px.distanceTo(this) <= 2.0F)) {
                  p.hurt(boss != null ? this.damageSources().mobAttack(boss) : this.damageSources().magic(), 6.0F);
               }

               this.sparks(100);
               this.sound("slb.soc.orb.2", 50.0D, 3.0F, 0.75F);
               this.discard();
            }
         }
      }
   }

   public static CinderRigEntity spawnLightWave(ServerLevel level, CinderBossEntity owner, Vec3 pos, float yaw, int meter, int element) {
      return spawnLightWave(level, owner, (Player)null, pos, yaw, meter, element);
   }

   public static CinderRigEntity spawnLightWaveForPlayer(ServerLevel level, Player caster, Vec3 pos, float yaw, int meter, int element) {
      return spawnLightWave(level, (CinderBossEntity)null, caster, pos, yaw, meter, element);
   }

   private static CinderRigEntity spawnLightWave(ServerLevel level, CinderBossEntity owner, Player caster, Vec3 pos, float yaw, int meter, int element) {
      CinderRigEntity e = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), level);
      e.entityData.set(RIG, CinderRigEntity.Rig.LIGHT_WAVE.ordinal());
      e.owner = owner;
      e.ownerId = owner == null ? null : owner.getUUID();
      e.casterId = caster == null ? null : caster.getUUID();
      e.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
      e.lightWaveMeter = meter;
      e.element = element;
      level.addFreshEntity(e);
      e.play("light_wave");
      return e;
   }

   private void lightWaveFrame(int t) {
      if (t % 3 == 1 && t >= 4 || t == 0) {
         this.lightWaveHit();
      }

      if (t == 1) {
         this.lightWaveLook();
      }

      if (t == (this.lightWaveMeter % 4 == 0 ? 4 : 3) && this.lightWaveMeter >= 1 && this.lightWaveMeter <= 20) {
         this.nextLightWave();
      }

      if (t >= 27) {
         this.discard();
      }

   }

   private void lightWaveHit() {
      if (this.lightWaveMeter >= 1) {
         CinderBossEntity boss = this.owner();
         Player caster = this.caster();
         DamageSource hit = boss != null ? this.damageSources().mobAttack(boss) : (caster != null ? this.damageSources().playerAttack(caster) : null);
         Vec3 c = this.position();

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(2.0D), (ex) -> {
            if (ex.isAlive() && ex.position().distanceTo(c) <= 2.0D) {
               if (boss != null) {
                  if (ex != boss) {
                     return true;
                  }
               } else if (!(ex instanceof CinderBossEntity)) {
                  return true;
               }
            }

            return false;
         })) {
            switch (this.element) {
               case 1:
                  if (hit != null) {
                     e.hurt(hit, boss == null ? ((Double)NightLordConfig.SWORD_WAVE_DAMAGE.get()).floatValue() : 16.0F);
                  }
                  break;
               case 2:
                  if (hit != null) {
                     e.hurt(this.damageSources().onFire(), 8.0F);
                  }
                  break;
               case 3:
                  e.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 2));
                  break;
               case 4:
                  e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
                  break;
               case 5:
                  e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 2));
            }
         }

      }
   }

   private void nextLightWave() {
      Level p = this.level();
      if (p instanceof ServerLevel sl) {
         Vec3 var5 = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, 3.0D);
         boolean solid = !this.isVoid(var5);

         for(int i = 0; i < 64; ++i) {
            if (!solid && !this.isVoid(var5)) {
               var5 = var5.add(0.0D, 0.5D, 0.0D);
               break;
            }

            if (solid && this.isVoid(var5)) {
               break;
            }

            var5 = var5.add(0.0D, solid ? 0.5D : -0.5D, 0.0D);
            if (i == 63) {
               return;
            }
         }

         spawnLightWave(sl, this.owner(), this.caster(), var5, this.getYRot(), this.lightWaveMeter + 1, this.element);
      }
   }

   public static CinderRigEntity spawnLothricWave(ServerLevel level, CinderBossEntity owner, Vec3 pos, float yaw, int meter, int element, boolean ice) {
      return spawnLothricWave(level, owner, (Player)null, pos, yaw, meter, element, ice);
   }

   public static CinderRigEntity spawnLothricWaveForPlayer(ServerLevel level, Player caster, Vec3 pos, float yaw) {
      return spawnLothricWave(level, (CinderBossEntity)null, caster, pos, yaw, 1, 1, false);
   }

   private static CinderRigEntity spawnLothricWave(ServerLevel level, CinderBossEntity owner, Player caster, Vec3 pos, float yaw, int meter, int element, boolean ice) {
      CinderRigEntity e = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), level);
      e.entityData.set(RIG, CinderRigEntity.Rig.LO_LIGHT_WAVE.ordinal());
      e.owner = owner;
      e.ownerId = owner == null ? null : owner.getUUID();
      e.casterId = caster == null ? null : caster.getUUID();
      e.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
      e.lightWaveMeter = meter;
      e.element = element;
      e.entityData.set(VARIANT, ice ? "ice" : LO_ELEMENT_VARIANTS[Math.max(0, Math.min(5, element))]);
      level.addFreshEntity(e);
      e.play("light_wave");
      return e;
   }

   private void loLightWaveFrame(int t) {
      if (t == 0 || t >= 4 && t % 3 == 1) {
         this.loLightWaveHit();
      }

      if (t == 1) {
         this.loLightWaveLook();
         if (this.lightWaveMeter >= 1 && this.lightWaveMeter <= 20 || this.lightWaveMeter >= 22 && this.lightWaveMeter <= 40) {
            this.nextLothricWave();
         }
      }

      if (t >= 27) {
         this.discard();
      }

   }

   private void loLightWaveHit() {
      CinderBossEntity boss = this.owner();
      Player caster = this.caster();
      if (boss != null || caster != null) {
         DamageSource source = boss != null ? this.damageSources().mobAttack(boss) : this.damageSources().playerAttack(caster);
         double r = this.lightWaveMeter >= 1 ? 2.0D : 1.5D;
         Vec3 c = this.position();

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(r), (ex) -> ex.isAlive() && ex.position().distanceTo(c) <= r && ex != caster && (boss == null || !(ex instanceof CinderBossEntity)))) {
            e.hurt(source, CinderBossEntity.byDifficulty(8.0F));
         }

      }
   }

   private void loLightWaveLook() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sl) {
         if (this.element < 2 && this.lightWaveMeter < 22) {
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY(), this.getZ(), 50, 0.0D, 0.0D, 0.0D, 2.0D);
         } else {
            sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 50, 0.5D, 0.0D, 0.5D, 1.0D);
         }

         if (this.element == 4) {
            sl.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY(), this.getZ(), 100, 0.0D, 0.0D, 0.0D, 0.5D);
         }

      }
   }

   private void nextLothricWave() {
      Level p = this.level();
      if (p instanceof ServerLevel sl) {
         Vec3 var5 = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, 3.0D);
         boolean solid = !this.isVoid(var5);

         for(int i = 0; i < 64; ++i) {
            if (!solid && !this.isVoid(var5)) {
               var5 = var5.add(0.0D, 0.5D, 0.0D);
               break;
            }

            if (solid && this.isVoid(var5)) {
               break;
            }

            var5 = var5.add(0.0D, solid ? 0.5D : -0.5D, 0.0D);
            if (i == 63) {
               return;
            }
         }

         spawnLothricWave(sl, this.owner(), this.caster(), var5, this.getYRot(), this.lightWaveMeter + 1, this.element, this.lightWaveMeter >= 22);
      }
   }

   private void lightWaveLook() {
      if (this.element >= 1 && this.element <= 5) {
         this.entityData.set(VARIANT, ELEMENT_VARIANTS[this.element]);
      }

      Level color = this.level();
      if (color instanceof ServerLevel sl) {
         if (this.element == 1) {
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY(), this.getZ(), 150, 0.0D, 0.0D, 0.0D, 1.0D);
         }

         if (this.element == 2) {
            sl.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 150, 0.5D, 0.0D, 0.5D, 1.0D);
         }

         int var10000;
         switch (this.element) {
            case 3:
               var10000 = 65280;
               break;
            case 4:
               var10000 = 5926017;
               break;
            case 5:
               var10000 = 8026746;
               break;
            default:
               var10000 = -1;
         }

         int color2 = var10000;
         if (color2 != -1) {
            AreaEffectCloud cloud = new AreaEffectCloud(sl, this.getX(), this.getY(), this.getZ());
            cloud.setDuration(25);
            cloud.setRadius(2.0F);
            cloud.setFixedColor(color2);
            sl.addFreshEntity(cloud);
         }

      }
   }

   private void spearFlight() {
      boolean nl = this.rig() == CinderRigEntity.Rig.NL_SPEAR;
      Vec3 next = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, nl ? 5.0D : 4.0D);
      this.moveTo(next.x, next.y, next.z, this.getYRot(), this.getXRot());
      Vec3 c = this.position();
      CinderBossEntity boss = this.owner();
      Player caster = this.caster();
      List<LivingEntity> hit = this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(1.5D), (e) -> e.isAlive() && e != boss && e != caster && e.position().distanceTo(c) <= 1.5D && (!nl || CinderBossEntity.isVictim(e)));
      if (!hit.isEmpty()) {
         this.detection = -1;
      }

      if (!this.isVoid(c)) {
         this.detection = -2;
      }

      if (this.detection != -1 && this.detection != -2) {
         if (this.detection >= 25) {
            this.discard();
         } else {
            ++this.detection;
         }
      } else {
         Level bolt = this.level();
         if (bolt instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)bolt;
            CinderRigEntity bolt2 = spawn(sl, nl ? CinderRigEntity.Rig.NL_LIGHTNING : CinderRigEntity.Rig.LIGHTNING, boss, c, 0.0F, 0.0F);
            bolt2.dropToSurface();
            bolt2.play("instant_lightning");
         }

         this.discard();
      }
   }

   public static CinderRigEntity spawnFirePillar(ServerLevel level, CinderBossEntity owner, Vec3 at, String clip) {
      Vec3 floor = pillarFloor(level, at);
      if (floor == null) {
         return null;
      } else {
         CinderRigEntity e = spawn(level, CinderRigEntity.Rig.TE_FIRE_BURST, owner, floor, 0.0F, 0.0F);
         e.play(clip);
         return e;
      }
   }

   public static void spawnFirePillarForPlayer(ServerLevel level, Player caster, Vec3 at, float damage) {
      Vec3 floor = pillarFloor(level, at);
      if (floor != null) {
         CinderRigEntity e = spawnForPlayer(level, CinderRigEntity.Rig.TE_FIRE_BURST, caster, floor, 0.0F, 0.0F);
         e.casterDamage = damage;
         e.lifeMeter = 300;
         e.play("big");
      }
   }

   private static Vec3 pillarFloor(ServerLevel level, Vec3 at) {
      CinderRigEntity probe = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), level);
      boolean startVoid = probe.isVoid(at);
      Vec3 p = at;

      for(int i = 0; i < 400; ++i) {
         boolean v = probe.isVoid(p);
         if (startVoid && !v) {
            return p.add(0.0D, 0.25D, 0.0D);
         }

         if (!startVoid && v) {
            return p;
         }

         p = p.add(0.0D, startVoid ? -0.25D : 0.25D, 0.0D);
      }

      return null;
   }

   private static Set<Integer> ticks(int... t) {
      Set<Integer> s = new HashSet();

      for(int i : t) {
         s.add(i);
      }

      return s;
   }

   private void fireBurstFrame(int t) {
      short var10000;
      switch (this.clip) {
         case "big":
            var10000 = 194;
            break;
         case "small":
            var10000 = 179;
            break;
         case "death":
            var10000 = 109;
            break;
         default:
            var10000 = 300;
      }

      int end = var10000;
      if (t >= end) {
         this.discard();
      } else {
         if (t == 0) {
            this.sound("slb.te.fire_cracks", 50.0D, this.clip.equals("small") ? 3.0F : 5.0F, 0.9F);
         }

         switch (this.clip) {
            case "big":
            case "death":
               if (t == 31) {
                  this.sound("slb.te.big_fire_burst", 50.0D, 5.0F, 0.9F);
               }

               if (t == 32) {
                  this.burstHit(2.0D, 8.0F, 8.0F);
                  this.sound("slb.te.fire_pillar", 50.0D, 3.0F, this.clip.equals("death") ? 1.2F : 1.1F);
               }

               if ((this.clip.equals("big") ? BIG_BURNS : DEATH_BURNS).contains(t)) {
                  this.burstHit(5.0D, 8.0F, 50.0F);
               }
               break;
            case "small":
               if (t == 17) {
                  this.sound("slb.te.small_fire_burst", 50.0D, 3.0F, 0.9F);
               }

               if (t == 18) {
                  this.burstHit(2.0D, 8.0F, 8.0F);
                  this.sound("slb.te.fire_pillar", 50.0D, 3.0F, 1.1F);
               }
         }

      }
   }

   private void burstHit(double radius, float toPlayers, float toMobs) {
      Player caster = this.caster();
      Vec3 c = this.position();

      for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(radius), (ex) -> {
         if (ex.isAlive() && ex.position().distanceTo(c) <= radius && ex != caster) {
            if (this.casterId != null) {
               if (!(ex instanceof CinderBossEntity)) {
                  return true;
               }
            } else if (ex != this.owner()) {
               return true;
            }
         }

         return false;
      })) {
         if (this.casterId != null) {
            if (caster != null) {
               e.hurt(this.damageSources().playerAttack(caster), this.casterDamage);
            }
         } else {
            e.hurt(this.owner() != null ? this.damageSources().mobAttack(this.owner()) : this.damageSources().generic(), e instanceof Player ? toPlayers : toMobs);
         }
      }

   }

   public static CinderRigEntity spawnFireWave(ServerLevel level, CinderBossEntity owner, Vec3 pos, float yaw) {
      return spawn(level, CinderRigEntity.Rig.TE_FIRE_WAVE, owner, pos, yaw, 0.0F);
   }

   public static void spawnFireWaveForPlayer(ServerLevel level, Player caster, Vec3 pos, float yaw, float damage) {
      CinderRigEntity e = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), level);
      e.entityData.set(RIG, CinderRigEntity.Rig.TE_FIRE_WAVE.ordinal());
      e.casterId = caster.getUUID();
      e.casterDamage = damage;
      e.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
      e.onSummon();
      level.addFreshEntity(e);
   }

   private void fireWaveFrame(int t) {
      switch (t) {
         case 2:
            this.waveHit(2.0D);
            this.sound("slb.te.small_fire_burst", 50.0D, 2.0F, 0.9F);
         case 3:
         case 5:
         case 7:
         case 9:
         case 11:
         default:
            break;
         case 4:
            this.waveHit(4.0D);
            this.waveHit(6.0D);
            this.waveHit(8.0D);
            break;
         case 6:
            this.waveHit(7.0D);
            this.waveHit(9.0D);
            break;
         case 8:
            for(int d = 7; d <= 15; d += 2) {
               this.waveHit((double)d);
            }

            ++this.fireWaveMeter;
            if (this.fireWaveMeter <= 4) {
               Level next = this.level();
               if (next instanceof ServerLevel) {
                  ServerLevel sl = (ServerLevel)next;
                  Vec3 next2 = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, 12.0D);
                  CinderRigEntity e = new CinderRigEntity((EntityType)CinderRegistry.RIG.get(), sl);
                  e.entityData.set(RIG, CinderRigEntity.Rig.TE_FIRE_WAVE.ordinal());
                  e.owner = this.owner;
                  e.ownerId = this.ownerId;
                  e.casterId = this.casterId;
                  e.casterDamage = this.casterDamage;
                  e.fireWaveMeter = this.fireWaveMeter;
                  e.moveTo(next2.x, next2.y, next2.z, this.getYRot(), this.getXRot());
                  e.onSummon();
                  sl.addFreshEntity(e);
               }
            }
            break;
         case 10:
            for(int d = 8; d <= 16; d += 2) {
               this.waveHit((double)d);
            }
            break;
         case 12:
            this.waveHit(12.0D);
      }

   }

   private void waveHit(double forward) {
      CinderBossEntity boss = this.owner();
      Player caster = this.caster();
      Vec3 c = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, forward);

      for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(c, c)).inflate(1.5D), (ex) -> {
         if (ex.isAlive() && ex.position().distanceTo(c) <= 1.5D && ex != caster) {
            if (this.casterId != null) {
               if (!(ex instanceof CinderBossEntity)) {
                  return true;
               }
            } else if (ex != boss) {
               return true;
            }
         }

         return false;
      })) {
         if (this.casterId != null) {
            if (caster != null) {
               e.hurt(this.damageSources().playerAttack(caster), this.casterDamage);
            }
         } else {
            e.hurt(boss != null ? this.damageSources().mobAttack(boss) : this.damageSources().generic(), 8.0F);
         }
      }

   }

   private void pillarParticles(int t) {
      boolean small = this.visualClip().equals("small");
      int burst = small ? 17 : 31;
      short var10000;
      switch (this.visualClip()) {
         case "big":
            var10000 = 172;
            break;
         case "death":
            var10000 = 87;
            break;
         default:
            var10000 = 155;
      }

      int end = var10000;
      if (t >= burst && t <= end) {
         double scale = small ? 1.0D : 3.0D;
         double radius = 1.3D * scale;
         RandomSource r = this.random;
         if (!this.burstShown) {
            this.burstShown = true;
            double lift = small ? 0.45D : 1.1D;

            for(int i = 0; i < (small ? 40 : 240); ++i) {
               double ox = (r.nextDouble() * 2.0D - 1.0D) * radius;
               double oz = (r.nextDouble() * 2.0D - 1.0D) * radius;
               this.level().addParticle(ParticleTypes.FLAME, this.getX() + ox, this.getY() + 0.2D, this.getZ() + oz, ox * 0.05D, lift * (0.5D + r.nextDouble()), oz * 0.05D);
            }

            for(int i = 0; i < (small ? 8 : 40); ++i) {
               this.level().addParticle(ParticleTypes.LAVA, this.getX() + (r.nextDouble() * 2.0D - 1.0D) * radius * 0.5D, this.getY() + 0.3D, this.getZ() + (r.nextDouble() * 2.0D - 1.0D) * radius * 0.5D, 0.0D, 0.0D, 0.0D);
            }

            for(int i = 0; i < (small ? 6 : 36); ++i) {
               this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX() + (r.nextDouble() * 2.0D - 1.0D) * radius, this.getY() + 0.5D, this.getZ() + (r.nextDouble() * 2.0D - 1.0D) * radius, 0.0D, 0.15D * scale, 0.0D);
            }

         } else {
            for(int i = 0; i < (small ? 1 : 7); ++i) {
               this.level().addParticle(ParticleTypes.FLAME, this.getX() + (r.nextDouble() * 2.0D - 1.0D) * radius, this.getY() + 0.1D, this.getZ() + (r.nextDouble() * 2.0D - 1.0D) * radius, 0.0D, (0.06D + r.nextDouble() * 0.12D) * scale, 0.0D);
            }

            if (r.nextInt(small ? 12 : 2) == 0) {
               this.level().addParticle(ParticleTypes.LAVA, this.getX() + (r.nextDouble() * 2.0D - 1.0D) * radius * 0.5D, this.getY() + 0.2D, this.getZ() + (r.nextDouble() * 2.0D - 1.0D) * radius * 0.5D, 0.0D, 0.0D, 0.0D);
            }

         }
      }
   }

   private void waveParticles(int t) {
      if (t >= 2 && t < WAVE_POINTS.length) {
         Vec3 dir = CinderScript.local(Vec3.ZERO, this.getYRot(), 0.0F, 0.0D, 0.0D, 1.0D);
         Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);

         for(int d : WAVE_POINTS[t]) {
            Vec3 at = this.position().add(dir.scale((double)d));

            for(int i = 0; i < 2; ++i) {
               double across = (this.random.nextDouble() * 2.0D - 1.0D) * 1.5D;
               this.level().addParticle(ParticleTypes.FLAME, at.x + side.x * across, at.y + 0.1D, at.z + side.z * across, 0.0D, 0.04D + this.random.nextDouble() * 0.08D, 0.0D);
            }
         }

      }
   }

   public static void spawnIncantation(ServerLevel level, Player caster, String clip) {
      CinderRigEntity e = spawnForPlayer(level, CinderRigEntity.Rig.LO_INCANTATION, caster, caster.position(), caster.getYRot(), 0.0F);
      e.play(clip);
   }

   private void incantationFrame(int t) {
      switch (this.clip) {
         case "incantation_heavy_swing":
            if (t == 0) {
               this.sound("slb.lothran.teleport.in", 50.0D, 3.0F, 0.75F);
            }

            if (t == 2) {
               this.entityData.set(VARIANT, "inc_glowing");
            }

            if (t == 6) {
               this.entityData.set(VARIANT, "");
            }

            if (t == 42) {
               this.entityData.set(VARIANT, "spinning");
               this.play("incantation_spinning");
            }
            break;
         case "incantation_spinning":
            if (t < 5) {
               return;
            }

            Player caster = this.caster();
            if (caster != null) {
               for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0D), (ex) -> ex != caster && ex.isAlive() && ex.distanceTo(this) <= 6.0F && !(ex instanceof ArmorStand))) {
                  e.hurt(this.damageSources().playerAttack(caster), 6.0F);
               }
            }

            this.sound("slb.lothran.swing", 50.0D, 3.0F, 0.75F);
            if (this.tickCount >= 152) {
               this.entityData.set(VARIANT, "");
               this.play("incantation_end_heavy_swing");
            } else {
               this.play("incantation_spinning");
            }
            break;
         case "incantation_end_heavy_swing":
            if (t == 12) {
               this.sound("slb.lothran.teleport.out", 50.0D, 1.0F);
            }

            if (t >= 52) {
               this.discard();
            }
            break;
         case "incantation_light_wave":
            if (t == 3) {
               this.entityData.set(VARIANT, "inc_glowing");
            }

            if (t == 7) {
               this.entityData.set(VARIANT, "");
            }

            if (t == 3) {
               this.sound("slb.lothran.player_light_wave", 50.0D, 3.0F, 0.75F);
               this.sound("slb.lothran.teleport.in", 50.0D, 3.0F, 0.75F);
            }

            if (t == 59) {
               this.play("incantation_light_slam_down");
            }
            break;
         case "incantation_light_slam_down":
            if (t == 1) {
               this.lightSlam();
            }

            if (t == 14) {
               this.sound("slb.lothran.teleport.out", 50.0D, 3.0F, 0.75F);
            }

            if (t >= 44) {
               this.discard();
            }
      }

   }

   private void lightSlam() {
      Vec3 far = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, 8.0D);
      this.sound("slb.lothran.heavy_slam", 50.0D, 3.0F, 0.75F);
      Player caster = this.caster();
      if (caster != null) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)var4;

            for(int d : new int[]{2, 5, 8}) {
               Vec3 at = CinderScript.local(this.position(), this.getYRot(), 0.0F, 0.0D, 0.0D, (double)d);

               for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(at, at)).inflate(1.5D), (ex) -> ex != caster && ex.isAlive() && ex.position().distanceTo(at) <= 1.5D)) {
                  e.hurt(this.damageSources().playerAttack(caster), 10.0F);
               }
            }

            spawnLothricWaveForPlayer(sl, caster, far, this.getYRot());
            return;
         }
      }

   }

   private void incantationMain() {
      Player caster = this.caster();
      if (caster != null && caster.isAlive()) {
         if (!this.clip.equals("incantation_light_slam_down") && (!this.clip.equals("incantation_light_wave") || this.tickCount <= 58)) {
            this.moveTo(caster.getX(), caster.getY(), caster.getZ(), caster.getYRot(), 0.0F);
         }
      } else {
         this.discard();
      }
   }

   public static void spawnTeleport(ServerLevel level, Player caster) {
      CinderRigEntity e = spawnForPlayer(level, CinderRigEntity.Rig.LO_TELEPORT, caster, caster.position().add(0.0D, 3.0D, 0.0D), caster.getYRot(), 0.0F);
      e.play("tp_out");
   }

   private void teleportMain() {
      Player caster = this.caster();
      if (caster != null && caster.isAlive() && caster.level() == this.level()) {
         int age = this.tickCount;
         if (age == 29) {
            caster.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 250, false, false));
         }

         if (age == 44) {
            Level ahead = this.level();
            if (ahead instanceof ServerLevel) {
               ServerLevel sl = (ServerLevel)ahead;
               Vec3 ahead2 = CinderScript.local(caster.position(), caster.getYRot(), 0.0F, 0.0D, 0.0D, 50.0D);
               int x = Mth.floor(ahead2.x);
               int z = Mth.floor(ahead2.z);
               sl.getChunk(x >> 4, z >> 4);
               int y = sl.getHeight(Types.WORLD_SURFACE, x, z);
               caster.teleportTo((double)x + 0.5D, (double)y, (double)z + 0.5D);
               caster.resetFallDistance();
            }
         }

         if (age == 49) {
            this.entityData.set(VARIANT, "");
            this.play("tp_in");
         }

         if (age == 55) {
            caster.removeEffect(MobEffects.INVISIBILITY);
         }

         this.moveTo(caster.getX(), caster.getY() + 3.0D, caster.getZ(), caster.getYRot(), 0.0F);
      } else {
         this.discard();
      }
   }

   private void clockFrame(int t) {
      if (this.clip.equals("clock_appearing_slower")) {
         String v = (String)CLOCK_APPEARING.get(t);
         if (v != null) {
            this.entityData.set(VARIANT, v);
         }

         if (t == 325) {
            this.play("clock_spinning_loop_slower2");
         }
      } else if (t >= 320) {
         this.play("clock_spinning_loop_slower2");
      }

   }

   public void clockVariant(String name) {
      this.entityData.set(VARIANT, name);
   }

   private void clockMain() {
      CinderBossEntity boss = this.owner();
      if (boss != null && boss.isAlive() && !boss.isRemoved()) {
         int mode = FightScores.get(boss, "clock_mode");
         float turn = 0.0F;
         double up;
         double forward;
         switch (mode) {
            case 1:
               up = 3.1D;
               forward = -2.296875D;
               break;
            case 2:
            default:
               return;
            case 3:
               up = 2.1D;
               forward = -2.296875D;
               break;
            case 4:
               up = 3.1D;
               forward = 2.296875D;
               turn = 180.0F;
         }

         Vec3 p = CinderScript.local(boss.position(), boss.getYRot(), boss.getXRot(), 0.0D, up, forward);
         this.moveTo(p.x, p.y, p.z, boss.getYRot() + turn, 0.0F);
      } else {
         CinderBossEntity.LOGGER.debug("[melkor clock] discarded: boss {}", boss == null ? "unknown" : (boss.isRemoved() ? "removed" : "dead"));
         this.discard();
      }
   }

   public boolean ownedBy(CinderBossEntity boss) {
      return boss.getUUID().equals(this.ownerId);
   }

   private void fireFrame(int t) {
      if (t == 0 && !this.clip.equals("fire_slash") && !this.clip.equals("fire_slash_mirrored")) {
         this.sound("slb.soc.fire", 50.0D, 3.0F);
      }

      switch (this.clip) {
         case "fire_sweep":
            if (t == 3) {
               this.flames(0.0D, 1.0D, 4.5D, 0.0D, 1.0D, 3.0D, 0.75D, 30);
            }
            break;
         case "fire_sword":
         case "fire_sword_mirrored":
            if (t == 5) {
               this.flames(0.0D, 1.25D, 5.0D, 4.0D, 0.0D, 1.5D, 0.5D, 50);
            }
            break;
         case "fire_strike":
            if (t == 7) {
               Vec3 back = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, -2.0D);
               Vec3 front = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), 0.0D, 0.0D, 2.0D);
               CinderBossEntity boss = this.owner();

               for(LivingEntity p : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(15.0D), (px) -> px != boss && CinderBossEntity.isVictim(px))) {
                  if (p.position().distanceTo(back) <= 4.0D || p.position().distanceTo(front) <= 4.0D) {
                     p.hurt(this.damageSources().onFire(), this.rig() == CinderRigEntity.Rig.NL_FIRE ? 3.0F : 4.0F);
                  }
               }

               Level var10 = this.level();
               if (var10 instanceof ServerLevel) {
                  ServerLevel sl = (ServerLevel)var10;
                  sl.sendParticles(this.flame(), this.getX(), this.getY(), this.getZ(), 50, 3.0D, 0.0D, 5.0D, 0.5D);
               }
            }
      }

      if (t >= 21) {
         this.discard();
      }

   }

   private void flames(double x, double y, double z, double dx, double dy, double dz, double speed, int count) {
      Level p = this.level();
      if (p instanceof ServerLevel sl) {
         Vec3 var18 = CinderScript.local(this.position(), this.getYRot(), this.getXRot(), x, y, z);
         sl.sendParticles(this.flame(), var18.x, var18.y, var18.z, count, dx, dy, dz, speed);
      }
   }

   private SimpleParticleType flame() {
      return this.rig() == CinderRigEntity.Rig.NL_FIRE ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
   }

   private void sparks(int count) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel sl) {
         sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), count, 0.0D, 0.0D, 0.0D, 0.5D);
      }

   }

   private void sound(String id, double radius, float volume) {
      this.sound(id, radius, volume, 1.0F);
   }

   private void sound(String id, double radius, float volume, float pitch) {
      Level holder = this.level();
      if (holder instanceof ServerLevel sl) {
         Holder var10 = CinderScript.soundHolder(id);

         for(ServerPlayer p : sl.players()) {
            if ((double)p.distanceTo(this) <= radius) {
               p.connection.send(new ClientboundSoundPacket(var10, SoundSource.HOSTILE, this.getX(), this.getY(), this.getZ(), volume, pitch, this.random.nextLong()));
            }
         }

      }
   }

   private boolean isVoid(Vec3 p) {
      return this.level().getBlockState(BlockPos.containing(p)).is(TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "cinder/voids")));
   }

   private void faceExactly(Vec3 point) {
      this.setYRot(CinderScript.yawTowards(this.position(), point));
      this.setXRot(CinderScript.pitchTowards(this.position(), point));
   }

   private void blendToward(Vec3 point, double a, double b) {
      Vec3 p1 = CinderScript.local(this.position(), CinderScript.yawTowards(this.position(), point), CinderScript.pitchTowards(this.position(), point), 0.0D, 0.0D, a);
      Vec3 p2 = CinderScript.local(p1, this.getYRot(), this.getXRot(), 0.0D, 0.0D, b);
      Vec3 dir = p2.subtract(this.getEyePosition());
      this.setYRot(CinderScript.yawTowards(Vec3.ZERO, dir));
      this.setXRot(CinderScript.pitchTowards(Vec3.ZERO, dir));
   }

   public boolean isPickable() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isNoGravity() {
      return true;
   }

   public boolean shouldBeSaved() {
      return false;
   }

   public boolean shouldRenderAtSqrDistance(double d) {
      return d < 16384.0D;
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
   }

   public static enum Rig {
      LIGHTNING,
      ORB,
      SPEAR,
      FIRE,
      BEAM,
      NL_LIGHTNING,
      NL_ORB,
      NL_SPEAR,
      NL_FIRE,
      LIGHT_WAVE,
      TE_FIRE_BURST,
      TE_FIRE_WAVE,
      CLOCK,
      LO_LIGHT_WAVE,
      LO_INCANTATION,
      LO_TELEPORT;

      public boolean lightning() {
         return this == LIGHTNING || this == NL_LIGHTNING;
      }

      public boolean orb() {
         return this == ORB || this == NL_ORB;
      }

      // $FF: synthetic method
      private static CinderRigEntity.Rig[] $values() {
         return new CinderRigEntity.Rig[]{LIGHTNING, ORB, SPEAR, FIRE, BEAM, NL_LIGHTNING, NL_ORB, NL_SPEAR, NL_FIRE, LIGHT_WAVE, TE_FIRE_BURST, TE_FIRE_WAVE, CLOCK, LO_LIGHT_WAVE, LO_INCANTATION, LO_TELEPORT};
      }
   }
}
