package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.world.entity.ExperienceOrb;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class KingGumborahEntity extends Monster {
   public static final int[] ROAR_BITES = new int[]{30, 62};
   public static final String[] ACT_ANIM = GumToss.acts(new String[]{null, "alpha_roar", "attack 1", "attack 2", "attack 3", "ability_1", "ability_2", "ability_3", "ability_4", "ascend", "land", "dance", "roar_beam_sides", "roar_beam_mid", "roar_bite_l", "roar_bite_r", "roar_bite_m", "kick", "laugh_roar"});
   private LivingEntity laughFocus;
   private int lastHurtTick = -1000;
   private int restTicks;
   public static final int KICK_HIT = 13;
   public static final int BEAM_START = 16;
   public static final int BEAM_END = 50;
   public static final int DEATH_TICKS = 80;
   public static final float[][] MOUTH_LOCAL = new float[][]{{-35.0F, 255.0F, -64.0F}, {35.0F, 255.0F, -64.0F}, {0.0F, 271.0F, -64.0F}};
   public static final String[] HEAD_BONES = new String[]{"left_head", "right_head", "head"};
   private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ACTION_SERIAL = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLYING = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> BEAM_TARGET = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SITTING = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AURA = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   /** GROID: 1 while its beams are gum (pink, sticking, leaving pools), drawn so by its renderer. */
   private static final EntityDataAccessor<Integer> GUM = SynchedEntityData.defineId(KingGumborahEntity.class, EntityDataSerializers.INT);
   private int gumBeamReady, gumBombReady, gumRainReady, stormReady, gumWallReady;
   /** GROID: when each of 1.5.48's grabs is next allowed (eagle drop, toss, crush). */
   private int eagleReady = 200, tossReady = 120, crushReady = 160;

   /** GROID: its storm: lightning from the sky onto and round the target, each bolt leaping on to the next foe (the KOTM kit's arcs, its own colours). */
   private void lightningStorm(LivingEntity t) {
      this.startAction(1);
      this.vanilla("entity.lightning_bolt.thunder", 6.0F, 0.7F);
      float dmg = (float) this.getAttributeValue(attr("generic.attack_damage")) * 0.8F;
      for (int i = 0; i < 9; i++) {
         int k = i;
         this.at(12 + i * 5, () -> {
            if (!t.isAlive()) return;
            Vec3 at = k == 0 ? t.position() : t.position().add((this.random.nextDouble() - 0.5D) * 16.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 16.0D);
            double gy = com.groid.cinematics.added.kotm.fx.KotmFx.groundY(this.level(), at.x, at.y, at.z);
            com.groid.cinematics.added.kotm.fx.FxPalette p = k % 3 == 0 ? com.groid.cinematics.added.kotm.fx.FxPalette.BLUE : (k % 3 == 1 ? com.groid.cinematics.added.kotm.fx.FxPalette.RED : com.groid.cinematics.added.kotm.fx.FxPalette.VIOLET);
            com.groid.cinematics.added.kotm.fx.KotmFx.arc(this, new Vec3(at.x, gy + 30.0D, at.z), new Vec3(at.x, gy + 0.5D, at.z), dmg, 2, p, null);
            com.groid.cinematics.added.kotm.fx.KotmFx.blast(this, new Vec3(at.x, gy, at.z), 3.0D, dmg * 0.4F, false, p);
         });
      }
   }

   /** GROID: a wall of gum: pools spring up in a ring round the target and then in its middle, a trap it has to fight its way out of. */
   private void gumWall(LivingEntity t) {
      this.startAction(1);
      Vec3 c = t.position();
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2.0D * i / 8.0D;
         int k = i;
         this.at(10 + k * 2, () -> com.groid.cinematics.added.kotm.fx.KotmFx.zone(this, c.add(Math.cos(a) * 6.0D, 0.0D, Math.sin(a) * 6.0D), 3.2D, 200, 0, 5.0F, com.groid.cinematics.added.kotm.fx.FxPalette.PINK));
      }
      this.at(30, () -> this.gumBomb(1, t, 0.0F));
   }
   private static final Map<String, BakedModel.Anim> MASKED = new HashMap();
   private int actionStart;
   private int seenSerial = -1;
   public float walkWeight;
   public float walkWeightO;
   public float sitWeight;
   public float sitWeightO;
   boolean awake;
   private boolean hadTarget;
   private LivingEntity lastTarget;
   private LivingEntity roarFocus;
   private int fleeStart = -1;
   private int fleeCooldownUntil;
   private LivingEntity fleeFrom;
   private Vec3 fleeFromPos;
   private int escapeStart = -1;
   private int escapeCooldownUntil;
   int knockout;
   private int boundHeads;
   private boolean koFalling;
   private boolean guardLethal;
   public static final float SCALE = 1.2F;
   public static final double SIZE = 1.6D;
   private int gcdUntil;
   int speedLockUntil;
   private final int[] cooldownUntil = new int[18];
   final List<int[]> scheduledTicks = new ArrayList();
   final List<Runnable> scheduledJobs = new ArrayList();
   private ServerBossEvent bossBar;
   private float energy = 100.0F;
   int flightUntil;
   boolean landing;
   private float orbitAngle;
   private int idleTicks;
   boolean deepSleep;
   private boolean sleepAfterLanding;
   private int nextFlightAt = 600;
   private Matrix4f[] poseCache;
   private int poseCacheTick = Integer.MIN_VALUE;
   private static final Set<String> REPORTED = Collections.synchronizedSet(new HashSet());
   public static final int ROAR_TICKS = 122;

   public KingGumborahEntity(EntityType<? extends Monster> var1, Level var2) {
      super(var1, var2);
      this.xpReward = 0;
      this.setMaxUpStep(2.4F);
      this.orbitAngle = this.random.nextFloat() * 6.28F;
      if (!var2.isClientSide) {
         this.bossBar = new ServerBossEvent(Component.translatable("entity.king_gumborah.king_gumborah"), BossBarColor.PURPLE, BossBarOverlay.NOTCHED_10);
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(attr("generic.max_health"), 1400.0D).add(attr("generic.attack_damage"), 28.0D).add(attr("generic.armor"), 12.0D).add(attr("generic.knockback_resistance"), 1.0D).add(attr("generic.follow_range"), 112.0D).add(attr("generic.movement_speed"), 0.32D);
   }

   static Attribute attr(String var0) {
      return (Attribute)ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("minecraft", var0));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ACTION, 0);
      this.entityData.define(ACTION_SERIAL, 0);
      this.entityData.define(FLYING, 0);
      this.entityData.define(BEAM_TARGET, -1);
      this.entityData.define(SITTING, 0);
      this.entityData.define(AURA, 0);
      this.entityData.define(GUM, 0);
   }

   /** GROID: whether its beams are gum now. */
   public boolean gum() {
      return this.entityData.get(GUM) == 1;
   }

   /** GROID: a gum bomb from one head's mouth, lobbed onto the target: it goes off pink and leaves a pool that sticks (KotmZoneEntity kind 0). */
   private void gumBomb(int head, LivingEntity t, float spread) {
      if (t == null || !t.isAlive()) return;
      Vec3 from = this.mouthWorld(this.serverPose(), head);
      Vec3 aim = t.position().add((this.random.nextDouble() - 0.5D) * spread, 0.0D, (this.random.nextDouble() - 0.5D) * spread);
      Vec3 d = aim.subtract(from);
      double flight = Mth.clamp(d.horizontalDistance() / 1.0D, 16.0D, 40.0D), g = 0.05D;
      Vec3 v = new Vec3(d.x / flight, (d.y + 0.5D * g * flight * flight) / flight, d.z / flight);
      float dmg = (float) this.getAttributeValue(attr("generic.attack_damage")) * 0.9F;
      com.groid.cinematics.added.kotm.fx.KotmFx.orb(this, from, v, 1.5F, dmg, 4.5F, com.groid.cinematics.added.kotm.fx.FxPalette.PINK).falling(g).pool(0);
      this.vanilla("entity.slime.squish", 4.0F, 0.5F);
   }

   /**
    * GROID: the gum moves, tried before its own: gum beams (its three-headed beam, but gum), gum bombs from each mouth, and gum rained down while it
    * flies. Returns true when one began.
    */
   /**
    * GROID: 1.5.48's grabs, which it only does at a tamer's word there (GumCommands): here it picks them itself, each on its own clock. The eagle drop
    * (swoops on the target from up to 48 blocks, climbs, lets go), the crush (leaps onto it from up to 40) and the toss (all three heads grab it and
    * fling it, within 20). It fights from 20-35 blocks with its beams, so the toss comes when you close in. Returns true when one began.
    */
   private boolean tryGrab(LivingEntity t, double dist) {
      if (this.isFlying() || t.isPassenger() || !t.onGround()) return false;
      if (dist < 48.0D && this.tickCount >= this.eagleReady && this.random.nextFloat() < 0.2F) {
         boolean ok = GumKick.dispatch(this, null, "eagledrop") == null;
         this.eagleReady = this.tickCount + (ok ? 600 + this.random.nextInt(300) : 60);   // refused (its own busy rules): soon again
         if (ok) return true;
      }
      if (dist < 20.0D && this.inFront(t, 60.0F) && this.tickCount >= this.tossReady && this.random.nextFloat() < 0.25F) {
         boolean ok = GumKick.dispatch(this, null, "toss") == null;
         this.tossReady = this.tickCount + (ok ? 400 + this.random.nextInt(200) : 60);
         if (ok) return true;
      }
      if (dist < 40.0D && this.tickCount >= this.crushReady && this.random.nextFloat() < 0.2F) {
         boolean ok = GumKick.dispatch(this, null, "crush") == null;
         this.crushReady = this.tickCount + (ok ? 500 + this.random.nextInt(250) : 60);
         if (ok) return true;
      }
      return false;
   }

   private boolean tryGum(LivingEntity t, double dist, boolean sees) {
      if (this.isFlying()) {
         if (this.tickCount >= this.gumRainReady && dist < 30.0D && this.random.nextFloat() < 0.04F) {
            this.gumRainReady = this.tickCount + 240;
            for (int i = 0; i < 9; i++) {
               int h = i % 3;
               this.at(4 + i * 5, () -> this.gumBomb(h, t, 10.0F));
            }
            return true;
         }
         return false;
      }
      if (dist < 48.0D && this.tickCount >= this.stormReady && this.ready(1) && this.random.nextFloat() < 0.12F) {
         this.stormReady = this.tickCount + 300;
         this.lightningStorm(t);
         this.cast(1, 120, 60);
         return true;
      }
      if (dist < 36.0D && this.tickCount >= this.gumWallReady && this.ready(1) && this.random.nextFloat() < 0.1F) {
         this.gumWallReady = this.tickCount + 360;
         this.gumWall(t);
         this.cast(1, 120, 40);
         return true;
      }
      if (sees && dist > 8.0D && dist < 44.0D && this.tickCount >= this.gumBeamReady && this.ready(8) && this.random.nextFloat() < 0.25F) {
         if (!this.beam(8, t)) return false;
         this.gumBeamReady = this.tickCount + 420;
         this.entityData.set(GUM, 1);
         return true;
      }
      if (dist > 6.0D && dist < 40.0D && this.tickCount >= this.gumBombReady && this.ready(1) && this.random.nextFloat() < 0.2F) {
         this.gumBombReady = this.tickCount + 260;
         this.startAction(1);
         this.vanilla("entity.ravager.roar", 6.0F, 0.6F);
         for (int i = 0; i < 6; i++) {
            int h = i % 3;
            this.at(14 + i * 6, () -> this.gumBomb(h, t, 7.0F));
         }
         this.cast(1, 200, 60);
         return true;
      }
      return false;
   }

   public int action() {
      return this.entityData.get(ACTION);
   }

   public boolean isFlying() {
      return this.entityData.get(FLYING) != 0;
   }

   void setFlying(boolean var1) {
      this.entityData.set(FLYING, var1 ? 1 : 0);
      this.setNoGravity(var1);
   }

   public boolean isSitting() {
      return this.entityData.get(SITTING) != 0;
   }

   public int auraMode() {
      return this.entityData.get(AURA);
   }

   public Entity beamTarget() {
      int var1 = this.entityData.get(BEAM_TARGET);
      return var1 < 0 ? null : this.level().getEntity(var1);
   }

   private void checkSerial() {
      int var1 = this.entityData.get(ACTION_SERIAL);
      if (var1 != this.seenSerial) {
         this.seenSerial = var1;
         this.actionStart = this.tickCount;
      }

   }

   public float actionTime(float var1) {
      this.checkSerial();
      return (float)(this.tickCount - this.actionStart) + var1;
   }

   void startAction(int var1) {
      this.entityData.set(ACTION, var1);
      this.entityData.set(ACTION_SERIAL, this.entityData.get(ACTION_SERIAL) + 1);
      this.checkSerial();
      if (var1 != 0) {
         this.entityData.set(SITTING, 0);
         this.idleTicks = 0;
      }

   }

   public static BakedModel model() {
      return BakedModel.get("king_gumborah");
   }

   public BakedModel.Anim actionAnim(BakedModel var1) {
      int var2 = this.action();
      if (var2 > 0 && var2 < ACT_ANIM.length) {
         BakedModel.Anim var3 = var1.anim(ACT_ANIM[var2]);
         return var3 != null && !(this.actionTime(0.0F) > (float)var3.ticks) ? var3 : null;
      } else {
         return null;
      }
   }

   public static BakedModel.Anim masked(BakedModel var0, BakedModel.Anim var1) {
      synchronized(MASKED) {
         BakedModel.Anim var3 = (BakedModel.Anim)MASKED.get(var1.name);
         if (var3 == null) {
            var3 = new BakedModel.Anim();
            var3.name = var1.name + "#heads";
            var3.ticks = var1.ticks;
            var3.loop = var1.loop;
            var3.override = var1.override;
            var3.rot = new float[var0.bones.length][];
            var3.pos = new float[var0.bones.length][];
            var3.scale = new float[var0.bones.length][];

            for(int var4 = 0; var4 < var0.bones.length; ++var4) {
               String var5 = var0.bones[var4].name;
               if (var5.contains("neck") || var5.contains("head") || var5.contains("jaw") || var5.contains("mouth")) {
                  var3.rot[var4] = var1.rot[var4];
                  var3.pos[var4] = var1.pos[var4];
                  var3.scale[var4] = var1.scale[var4];
               }
            }

            MASKED.put(var1.name, var3);
         }

         return var3;
      }
   }

   private boolean headOnlyWhileFlying(int var1) {
      return var1 != 9 && var1 != 10 && var1 != 11;
   }

   public BakedModel.Layer[] layers(BakedModel var1, float var2, float var3, float var4) {
      float var5 = (float)this.tickCount + var2;
      ArrayList var6 = new ArrayList();
      int var7 = this.action();
      BakedModel.Anim var8 = this.actionAnim(var1);
      boolean var9 = this.isFlying() && var7 != 9 && var7 != 10;
      if (this.isDeadOrDying()) {
         BakedModel.Anim var15 = var1.anim("dead");
         BakedModel.Anim var18 = var1.anim("idle");
         var6.add(new BakedModel.Layer(var18, BakedModel.animTime(var18, var5), 1.0F, false));
         if (var15 != null) {
            var6.add(new BakedModel.Layer(var15, Math.min((float)this.deathTime + var2, (float)var15.ticks), 1.0F, false));
         }

         return EagleDrop.layers((BakedModel.Layer[])var6.toArray(new BakedModel.Layer[0]), this, var1, var2);
      } else {
         if (var9) {
            BakedModel.Anim var10 = var1.anim("fly");
            var6.add(new BakedModel.Layer(var10, BakedModel.animTime(var10, var5), 1.0F, false));
         } else {
            BakedModel.Anim var13 = var1.anim("idle");
            BakedModel.Anim var11 = var1.anim("walk");
            var6.add(new BakedModel.Layer(var13, BakedModel.animTime(var13, var5), 1.0F, false));
            if (var3 > 0.001F) {
               var6.add(new BakedModel.Layer(var11, BakedModel.animTime(var11, var5), var3, false));
            }

            if (var4 > 0.001F) {
               BakedModel.Anim var12 = var1.anim("sit");
               if (var12 != null) {
                  var6.add(new BakedModel.Layer(var12, 0.0F, var4, false));
               }
            }
         }

         if (var8 != null) {
            float var14 = this.actionTime(var2);
            float var16 = Math.min(1.0F, var14 / 4.0F) * Math.min(1.0F, ((float)var8.ticks - var14) / 6.0F);
            if (var7 == 9 || var7 == 10) {
               var16 = Math.min(1.0F, ((float)var8.ticks - var14) / 4.0F + (var7 == 9 ? 0.0F : 1.0F));
               var16 = Math.min(var16, Math.min(1.0F, var14 / 3.0F + (var7 == 10 ? 1.0F : 0.0F)));
            }

            BakedModel.Anim var19 = var9 && this.headOnlyWhileFlying(var7) ? masked(var1, var8) : var8;
            var6.add(new BakedModel.Layer(var19, Math.max(0.0F, var14), Mth.clamp(var16, 0.0F, 1.0F), false));
         }

         return EagleDrop.layers((BakedModel.Layer[])var6.toArray(new BakedModel.Layer[0]), this, var1, var2);
      }
   }

   public boolean modelLocked() {
      int var1 = this.action();
      BakedModel.Anim var2 = this.actionAnim(model());
      return var1 != 0 && var2 != null && var1 != 11;
   }

   public Vec3 modelToWorld(Vector3f var1, float var2) {
      Vector3f var3 = (new Vector3f(var1)).mul(0.075F);
      (new Quaternionf()).rotationY((float)Math.toRadians((double)(180.0F - var2))).transform(var3);
      return new Vec3(this.getX() + (double)var3.x, this.getY() + (double)var3.y, this.getZ() + (double)var3.z);
   }

   public Matrix4f[] serverPose() {
      if (this.poseCacheTick != this.tickCount || this.poseCache == null) {
         BakedModel var1 = model();
         this.poseCache = var1.pose(this.layers(var1, 0.0F, 0.0F, 0.0F), (float[])null, this.poseCache);
         this.poseCacheTick = this.tickCount;
      }

      return this.poseCache;
   }

   public Vec3 mouthWorld(Matrix4f[] var1, int var2) {
      BakedModel var3 = model();
      int var4 = var3.bone(HEAD_BONES[var2]);
      if (var4 < 0) {
         return this.position().add(0.0D, 15.0D, 0.0D);
      } else {
         float[] var5 = MOUTH_LOCAL[var2];
         return this.modelToWorld(var1[var4].transformPosition(new Vector3f(var5[0], var5[1], var5[2])), this.getYRot());
      }
   }

   Vec3 boneWorld(Matrix4f[] var1, String var2) {
      BakedModel var3 = model();
      int var4 = var3.bone(var2);
      return var4 < 0 ? this.position() : this.modelToWorld(var3.pivotOf(var1, var4), this.getYRot());
   }

   public Vec3 chestWorld() {
      return this.position().add(0.0D, 7.0D, 0.0D);
   }

   public static int beamColor(int var0) {
      return var0;
   }

   public int[] beamHeads() {
      switch (this.action()) {
         case 5:
            return new int[]{0};
         case 6:
            return new int[]{1};
         case 7:
            return new int[]{2};
         case 8:
            return new int[]{0, 1, 2};
         case 9:
         case 10:
         case 11:
         default:
            return new int[0];
         case 12:
            return new int[]{0, 1};
         case 13:
            return new int[]{2};
      }
   }

   public float beamStrength(float var1) {
      if (this.beamHeads().length != 0 && !this.isDeadOrDying()) {
         float var2 = this.actionTime(var1) - (float)this.beamOffset();
         int var3 = this.action() != 7 && this.action() != 13 ? 50 : 44;
         return !(var2 < 14.0F) && !(var2 > (float)var3 + 3.0F) ? Math.min(1.0F, (var2 - 16.0F + 2.0F) / 3.0F) * Math.min(1.0F, ((float)var3 + 3.0F - var2) / 3.0F) : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public int beamOffset() {
      int var1 = this.action();
      return var1 != 12 && var1 != 13 ? 0 : 24;
   }

   private void roarStart(int var1) {
      this.cast(1, 900, 126);
      this.cooldownUntil[var1 >= 14 ? 13 : 12] = this.tickCount + (var1 >= 14 ? 500 : 700);
      this.speedLockUntil = this.tickCount + 122;
      LivingEntity var2 = this.getTarget();
      if (var2 == null || !var2.isAlive()) {
         var2 = this.getLastHurtByMob();
      }

      this.roarFocus = var2 != null && var2.isAlive() && !untouchable(var2) ? var2 : null;
      this.startAction(var1);
      this.at(18, () -> {
         SoundEvent roarSound = (SoundEvent)GumborahReg.ALPHA_ROAR.get();
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), roarSound, SoundSource.HOSTILE, 12.0F, 1.0F);
      });
      this.at(32, () -> this.rallyAllies(false));
      this.at(83, () -> this.rallyAllies(true));
   }

   public boolean roarBeam(boolean var1, LivingEntity var2) {
      if (!this.busy() && !this.isFlying()) {
         float var3 = var1 ? 70.0F : 60.0F;
         this.energy = Math.max(0.0F, this.energy - var3);
         int var4 = var1 ? 12 : 13;
         this.entityData.set(BEAM_TARGET, var2 != null && var2.isAlive() ? var2.getId() : -1);
         this.roarStart(var4);
         byte var5 = 24;
         this.at(var5 + 4, () -> {
         });
         this.at(var5 + 10, () -> {
         });
         this.at(var5 + 14, () -> GumBeamSound.fire(this, "beam_fire", 8.0F));

         for(int var6 = var5 + 22; var6 < var5 + 50; var6 += 8) {
            this.at(var6, () -> {
            });
         }

         this.at(var5 + (var1 ? 50 : 44), () -> this.entityData.set(BEAM_TARGET, -1));
         return true;
      } else {
         return false;
      }
   }

   public boolean roarBite(int var1) {
      if (!this.busy() && !this.isFlying()) {
         this.roarStart(14 + var1);
         int var2 = var1 == 1 ? 7 : 8;

         for(int var6 : ROAR_BITES) {
            this.at(var6 + 2, () -> this.play("bite_windup", 4.0F));
            this.at(var6 + var2, () -> this.biteHit(var1));
         }

         return true;
      } else {
         return false;
      }
   }

   private void biteHit(int var1) {
      Matrix4f[] pose = this.serverPose();
      Vec3 mouth = this.mouthWorld(pose, var1);
      this.play("bite", 4.0F);
      float var4 = (float)this.getAttributeValue(attr("generic.attack_damage"));

      for(Object var6 : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(mouth, mouth)).inflate(6.0D))) {
         if (var6 != this && ((LivingEntity)var6).isAlive() && !untouchable((Entity)var6) && !(var6 instanceof KingGumborahEntity) && ((LivingEntity)var6).position().add(0.0D, (double)((LivingEntity)var6).getBbHeight() * 0.5D, 0.0D).distanceTo(mouth) <= 6.0D + (double)((LivingEntity)var6).getBbWidth() * 0.5D) {
            ((LivingEntity)var6).invulnerableTime = 0;
            if (((LivingEntity)var6).hurt(this.damageSources().mobAttack(this), var4)) {
               Vec3 var7 = ((LivingEntity)var6).position().subtract(this.position());
               var7 = new Vec3(var7.x, 0.0D, var7.z);
               if (var7.horizontalDistance() > 1.0E-4D) {
                  var7 = var7.normalize().scale(1.4D);
                  ((LivingEntity)var6).setDeltaMovement(((LivingEntity)var6).getDeltaMovement().add(var7.x, 0.45D, var7.z));
                  ((LivingEntity)var6).hurtMarked = true;
               }
            }
         }
      }

   }

   protected void registerGoals() {
      this.targetSelector.addGoal(0, new HurtByTargetGoal(this) {
         public boolean canUse() {
            return !KingGumborahEntity.this.deepSleep && !KingGumborahEntity.this.fleeing() && super.canUse();
         }
      });
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, false) {
         public boolean canUse() {
            return KingGumborahEntity.this.awake && !KingGumborahEntity.this.deepSleep && !KingGumborahEntity.this.fleeing() && super.canUse();
         }
      });
      this.goalSelector.addGoal(1, new KingGumborahEntity.ChaseGoal());
      this.goalSelector.addGoal(6, new GumWanderGoal(this));
   }

   static void reportOnce(String var0, Throwable var1) {
      if (REPORTED.add(var0 + ":" + String.valueOf(var1))) {
         System.err.println("[King Gumborah] " + var0 + " tick error (the game keeps running): " + String.valueOf(var1));
         var1.printStackTrace();
      }

   }

   public boolean displayFireAnimation() {
      return false;
   }

   public boolean removeWhenFarAway(double var1) {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance var1) {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public void tick() {
      if (this.isOnFire()) {
         this.clearFire();
      }

      this.checkSerial();
      super.tick();
      GumToss.tick(this);
      if (this.level().isClientSide) {
         try {
            this.clientTick();
         } catch (RuntimeException | LinkageError var3) {
            reportOnce("client", var3);
         }
      } else {
         try {
            this.serverTick();
         } catch (RuntimeException | LinkageError var2) {
            reportOnce("server", var2);
         }
      }

   }

   private void clientTick() {
      this.walkWeightO = this.walkWeight;
      this.sitWeightO = this.sitWeight;
      double var1 = this.getX() - this.xo;
      double var3 = this.getZ() - this.zo;
      float var5 = !this.isFlying() && var1 * var1 + var3 * var3 > 6.0E-4D ? 1.0F : 0.0F;
      this.walkWeight += (var5 - this.walkWeight) * 0.2F;
      float var6 = this.isSitting() && !this.isFlying() ? 1.0F : 0.0F;
      this.sitWeight += (var6 - this.sitWeight) * 0.06F;
      if (!this.isDeadOrDying()) {
         Level var7 = this.level();
         float var8 = this.beamStrength(0.0F);
         if (var8 > 0.2F && (this.tickCount & 1) == 0) {
            Matrix4f[] var9 = this.serverPose();

            for(int var13 : this.beamHeads()) {
               Vec3 var14 = this.mouthWorld(var9, var13);
               Vec3 var15 = this.beamEnd(var14, var13);
               SimpleParticleType var16 = GumborahReg.lightning(beamColor(var13));

               for(int var17 = 0; var17 < 2; ++var17) {
                  double var18 = this.random.nextDouble();
                  Vec3 var20 = var14.add(var15.subtract(var14).scale(var18));
                  var7.addParticle(var16, false, var20.x + (this.random.nextDouble() - 0.5D), var20.y + (this.random.nextDouble() - 0.5D), var20.z + (this.random.nextDouble() - 0.5D), 0.0D, 0.0D, 0.0D);
               }

               var7.addParticle(var16, false, var15.x + (this.random.nextDouble() - 0.5D) * 2.0D, var15.y + this.random.nextDouble() * 2.0D, var15.z + (this.random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.05D, 0.0D);
            }
         }

         int var21 = this.auraMode();
         if (var21 != 0 && this.tickCount % 4 == 0) {
            Matrix4f[] var22 = this.serverPose();
            Vec3 var23 = this.boneWorld(var22, "magnetic_ring2");
            var7.addParticle(GumborahReg.lightning(var21 == 1 ? 0 : 1), false, var23.x + (this.random.nextDouble() - 0.5D) * 3.0D, var23.y + (this.random.nextDouble() - 0.5D) * 3.0D, var23.z + (this.random.nextDouble() - 0.5D) * 3.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   public Vec3 beamEnd(Vec3 var1, int var2) {
      Entity var3 = this.beamTarget();
      if (var3 != null && var3.isAlive()) {
         return var3.position().add(0.0D, (double)var3.getBbHeight() * 0.5D, 0.0D);
      } else {
         double var4 = Math.toRadians((double)this.getYRot());
         return var1.add((new Vec3(-Math.sin(var4), -0.35D, Math.cos(var4))).normalize().scale(48.0D));
      }
   }

   // GROID calamity redo: mass. A footfall every stride walked on the ground (as KotmBeast.footfall): shake scaled to its size, dirt and dust under the foot, a heavy thud, anyone under the foot struck once.
   private double strideAcc;
   private int footSide = 1;
   private net.minecraft.world.phys.Vec3 stepWas;
   private final java.util.Map<Integer, Integer> stompedAt = new java.util.HashMap<>();

   private void footfall() {
      net.minecraft.world.phys.Vec3 p = this.position();
      net.minecraft.world.phys.Vec3 was = this.stepWas;
      this.stepWas = p;
      if (was == null || !this.onGround() || this.isFlying() || !this.isAlive() || !(this.level() instanceof ServerLevel s)) return;
      double d = Math.sqrt((p.x - was.x) * (p.x - was.x) + (p.z - was.z) * (p.z - was.z));
      if (d > 3 || d < 0.03) return;
      this.strideAcc += d;
      double w = this.getBbWidth();
      if (this.strideAcc < Mth.clamp(w * 0.9, 2.5, 7.0)) return;
      this.strideAcc = 0;
      this.footSide = -this.footSide;
      float yaw = this.getYRot() * Mth.DEG_TO_RAD;
      net.minecraft.world.phys.Vec3 fwd = new net.minecraft.world.phys.Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
      net.minecraft.world.phys.Vec3 foot = p.add(fwd.scale(w * 0.3)).add(new net.minecraft.world.phys.Vec3(-fwd.z, 0, fwd.x).scale(this.footSide * w * 0.22));
      com.groid.cinematics.added.kotm.fx.KotmFx.shake(s, foot, 14 + (float) w * 3F, (float) Mth.clamp(0.12 + w * 0.045, 0.2, 0.75), 6);
      var block = com.groid.cinematics.added.kotm.fx.KotmFx.ground(this.level(), foot);
      s.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, block), foot.x, foot.y + 0.15, foot.z, 10 + (int) (w * 3), w * 0.28, 0.08, w * 0.28, 0.12);
      s.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, foot.x, foot.y + 0.2, foot.z, 4 + (int) w, w * 0.3, 0.05, w * 0.3, 0.04);
      float pitch = Mth.clamp(0.75F - (float) w * 0.05F + this.random.nextFloat() * 0.1F, 0.35F, 0.8F);
      this.level().playSound(null, foot.x, foot.y, foot.z, SoundEvents.WARDEN_STEP, SoundSource.HOSTILE, 2.5F, pitch);
      this.level().playSound(null, foot.x, foot.y, foot.z, SoundEvents.IRON_GOLEM_STEP, SoundSource.HOSTILE, 2F, pitch * 0.7F);
      for (LivingEntity v : s.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(foot, foot).inflate(1.5 + w * 0.2), e -> e != this && e.isAlive() && !untouchable(e))) {
         if (Math.abs(v.getY() - foot.y) < 2.2 && this.tickCount - this.stompedAt.getOrDefault(v.getId(), -999) > 80) {
            this.stompedAt.put(v.getId(), this.tickCount);
            v.hurt(this.damageSources().mobAttack(this), 10.0F);
            net.minecraft.world.phys.Vec3 o = v.position().subtract(foot).multiply(1, 0, 1).normalize();
            v.setDeltaMovement(o.x * 0.9, 0.5, o.z * 0.9);
            v.hurtMarked = true;
         }
      }
   }

   private void serverTick() {
      this.footfall();
      EagleDrop.tick(this);
      ServerLevel var1 = (ServerLevel)this.level();

      for(int var2 = 0; var2 < this.scheduledTicks.size(); ++var2) {
         if (((int[])this.scheduledTicks.get(var2))[0] <= this.tickCount) {
            Runnable var3 = (Runnable)this.scheduledJobs.get(var2);
            this.scheduledTicks.remove(var2);
            this.scheduledJobs.remove(var2);
            --var2;
            if (this.isAlive()) {
               var3.run();
            }
         }
      }

      this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
      boolean var7 = false;
      this.bossBar.setVisible(!var7);
      if (!this.isDeadOrDying()) {
         this.energy = Math.min(100.0F, this.energy + 0.45F);
         if (this.tickCount % 20 == 0 && !this.awake && var1.getNearestPlayer(this, 40.0D) != null) {
            this.awake = true;
         }

         this.fleeTick();
         if (var7) {
            this.awake = true;
         }

         LivingEntity var8 = this.getTarget();
         boolean var4 = var8 != null && var8.isAlive();
         if (!var4 && this.lastTarget != null && !this.lastTarget.isAlive() && this.lastTarget instanceof Player && !this.isFlying() && this.action() == 0 && this.ready(11)) {
            this.cast(11, 1200, 150);
            this.startAction(11);
            this.play("victory", 6.0F);
            this.at(40, () -> this.play("celebrate", 6.0F));
            this.at(90, () -> this.play("celebrate", 6.0F));
         }

         this.lastTarget = var4 ? var8 : (this.lastTarget != null && this.lastTarget.isAlive() ? null : this.lastTarget);
         if (var4 && !this.hadTarget) {
            this.alphaRoar();
         }

         this.hadTarget = var4;
         if (!var4 && !this.isFlying() && this.action() == 0) {
            if (++this.idleTicks > (var7 ? 600 : 2400) && !this.isSitting() && !this.isVehicle() && !var7) {
               this.entityData.set(SITTING, 1);
               this.restTicks = 0;
               this.getNavigation().stop();
            }

            if (!var7 && this.isSitting() && !this.deepSleep && this.knockout <= 0 && ++this.restTicks > 1800 + this.random.nextInt(400)) {
               this.entityData.set(SITTING, 0);
               this.idleTicks = -this.random.nextInt(600);
               this.restTicks = 0;
            }
         } else if (!this.deepSleep) {
            this.idleTicks = 0;
            if (this.isSitting()) {
               this.entityData.set(SITTING, 0);
            }
         }

         if (this.isSitting()) {
            if (this.tickCount % 70 == 0) {
               this.play("snore", 3.0F);
            }

            if (this.tickCount % 30 == 0) {
               ParticleOptions var5 = particle("cloud");
               if (var5 != null) {
                  Vec3 var6 = this.mouthWorld(this.serverPose(), 2);
                  var1.sendParticles(var5, var6.x, var6.y + 0.3D, var6.z, 2, 0.2D, 0.1D, 0.2D, 0.01D);
               }
            }
         }

         if ((this.tickCount & 1) == 0 && !this.deepSleep) {
            this.magneticAura(var1);
         }

         {
            this.faceTarget(var8, var4);
            if (this.escapeStart >= 0 && this.isFlying()) {
               this.escapeFlight(var1);
            } else {
               this.flightTick(var1, var8, var4);
            }
         }

         this.beamTick(var1);
         if (this.tickCount < this.speedLockUntil || this.isSitting()) {
            this.getNavigation().stop();
         }

         if (var4 && !this.deepSleep && this.tickCount % 10 == 0) {
            this.trySkills(var8);
         }
      }

   }

   boolean canWander() {
      LivingEntity var1 = this.getTarget();
      return !this.level().isClientSide && (var1 == null || !var1.isAlive()) && !this.deepSleep && !this.isSitting() && this.knockout <= 0 && !this.fleeing() && !this.isFlying() && !this.landing && this.action() == 0 && !this.isVehicle() && this.tickCount >= this.speedLockUntil;
   }

   public boolean fleeing() {
      return this.fleeStart >= 0 || this.escapeStart >= 0 || this.knockout > 0;
   }

   public boolean isKnockedOut() {
      return this.knockout > 0;
   }

   public int boundHeads() {
      return this.boundHeads;
   }

   public boolean escaping() {
      return this.escapeStart >= 0;
   }

   private void escapeTick() {
      if (this.knockout > 0) {
         this.knockoutTick();
      } else if (this.escapeStart < 0) {
         if (this.getHealth() <= this.getMaxHealth() * 0.2F && this.tickCount >= this.escapeCooldownUntil && !this.isPassenger()) {
            this.startEscape();
         }

      } else {
         int var1 = this.tickCount - this.escapeStart;
         LivingEntity var2 = this.getLastHurtByMob();
         if (var2 != null && var2.isAlive() && var2 != this) {
            this.fleeFrom = var2;
         }

         if (this.fleeFrom != null && this.fleeFrom.isAlive() && this.fleeFrom.level() == this.level()) {
            this.fleeFromPos = this.fleeFrom.position();
         }

         if (this.getTarget() != null) {
            this.setTarget((LivingEntity)null);
         }

         this.idleTicks = 0;
         if (!this.isFlying() && this.action() != 9 && !GumFlee.clearForTakeoff(this)) {
            this.takeOff();
         }

         if (var1 > 700) {
            this.escapeStart = -1;
            this.escapeCooldownUntil = this.tickCount + 1200;
            this.fleeFrom = null;
            this.fleeFromPos = null;
            if (this.isFlying()) {
               this.landing = true;
            }
         }

      }
   }

   private void startEscape() {
      LivingEntity var1 = this.getTarget();
      if (var1 == null || !var1.isAlive()) {
         var1 = this.getLastHurtByMob();
      }

      this.fleeFrom = var1 != null && var1.isAlive() && var1 != this ? var1 : null;
      this.fleeFromPos = this.fleeFrom != null ? this.fleeFrom.position() : null;
      this.escapeStart = this.tickCount;
      this.setTarget((LivingEntity)null);
      this.sleepAfterLanding = false;
      if (this.deepSleep || this.isSitting()) {
         this.deepSleep = false;
         this.entityData.set(SITTING, 0);
      }

      this.awake = true;
      this.landing = false;
      this.play("hurt", 8.0F);
      this.tell(48.0D, GumFlee.message(this, "King Gumborah is badly hurt and tries to flee into the dark - bring him down!"));
   }

   private void escapeFlight(ServerLevel var1) {
      this.setNoGravity(true);
      if (this.landing) {
         this.flightTick(var1, (LivingEntity)null, false);
      } else {
         double var2 = 0.0D;
         double var4 = 0.0D;
         if (this.fleeFromPos != null) {
            var2 = this.getX() - this.fleeFromPos.x;
            var4 = this.getZ() - this.fleeFromPos.z;
         }

         double var6 = Math.sqrt(var2 * var2 + var4 * var4);
         if (var6 < 0.001D) {
            double var8 = Math.toRadians((double)this.getYRot());
            var2 = -Math.sin(var8);
            var4 = Math.cos(var8);
            var6 = 1.0D;
         }

         var2 /= var6;
         var4 /= var6;
         int var19 = 0;

         for(BlockPos var9 = this.blockPosition(); var19 < 48 && var9.getY() > var1.getMinBuildHeight() && var1.getBlockState(var9.below()).isAir(); ++var19) {
            var9 = var9.below();
         }

         double var10 = var19 < 22 ? 0.15D : (var19 > 34 ? -0.06D : 0.0D);
         Vec3 var12 = this.getDeltaMovement();
         double var13 = 0.75D;
         this.setDeltaMovement(new Vec3(var12.x * 0.6D + var2 * var13 * 0.4D, var12.y * 0.6D + var10 * 0.4D, var12.z * 0.6D + var4 * var13 * 0.4D));
         float var15 = (float)(Mth.atan2(var4, var2) * (180D / Math.PI)) - 90.0F;
         float var16 = this.getYRot();
         this.setYaw(var16 + Mth.clamp(Mth.wrapDegrees(var15 - var16), -4.0F, 4.0F));
         if (this.tickCount % 16 == 0) {
            this.play("wing_flap", 6.0F);
         }

         if (this.tickCount % 5 == 0) {
            var1.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 4.0D, this.getZ(), 3, 1.5D, 2.0D, 1.5D, 0.01D);
         }

      }
   }

   private void knockOut() {
      this.escapeStart = -1;
      this.fleeStart = -1;
      this.fleeFrom = null;
      this.fleeFromPos = null;
      this.knockout = 2400;
      this.boundHeads = 0;
      this.koFalling = !this.onGround();
      this.scheduledTicks.clear();
      this.scheduledJobs.clear();
      this.startAction(0);
      this.entityData.set(BEAM_TARGET, -1);
      this.setFlying(false);
      this.landing = false;
      this.energy = 0.0F;
      this.setTarget((LivingEntity)null);
      this.getNavigation().stop();
      this.deepSleep = true;
      this.entityData.set(SITTING, 1);
      this.idleTicks = 601;
      this.play("hurt", 10.0F);
      this.play("fall_asleep", 6.0F);
      this.tell(64.0D, "King Gumborah crashes down, unconscious! Bind all three heads with Totems of Control before he wakes.");
   }

   private void knockoutTick() {
      --this.knockout;
      this.setTarget((LivingEntity)null);
      this.getNavigation().stop();
      this.deepSleep = true;
      if (!this.isSitting()) {
         this.entityData.set(SITTING, 1);
      }

      if (this.isFlying()) {
         this.setFlying(false);
      }

      ServerLevel var1 = (ServerLevel)this.level();
      if (this.koFalling && this.onGround()) {
         this.koFalling = false;
         this.play("death_thud", 8.0F);
         this.dustRing(8.0D, 1.4D);
      }

      if (this.tickCount % 10 == 0) {
         Matrix4f[] var2 = this.serverPose();

         for(int var3 = 0; var3 < 3; ++var3) {
            Vec3 var4 = this.mouthWorld(var2, var3);
            if ((this.boundHeads & 1 << var3) != 0) {
               var1.sendParticles(GumborahReg.lightning(var3), var4.x, var4.y + 0.6D, var4.z, 3, 0.4D, 0.4D, 0.4D, 0.0D);
            } else {
               var1.sendParticles(GumborahReg.STUN, var4.x, var4.y + 1.2D, var4.z, 2, 0.4D, 0.2D, 0.4D, 0.0D);
            }
         }
      }

      if (this.knockout == 600) {
         this.tell(48.0D, "King Gumborah stirs...");
      }

      if (this.knockout <= 0) {
         this.endKnockout(false);
      }

   }

   private void endKnockout(boolean var1) {
      int var2 = Integer.bitCount(this.boundHeads);

      this.boundHeads = 0;
      this.knockout = 0;
      this.koFalling = false;
      this.escapeCooldownUntil = this.tickCount + 1200;
      this.wakeUp();
      if (var1) {
         this.setHealth(Math.max(this.getHealth(), this.getMaxHealth() * 0.5F));
      }

   }

   public boolean bindHead(int var1) {
      if (this.knockout > 0 && var1 >= 0 && var1 < 3 && (this.boundHeads & 1 << var1) == 0) {
         this.boundHeads |= 1 << var1;
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel var2 = (ServerLevel)var3;
            Vec3 var4 = this.mouthWorld(this.serverPose(), var1);
            var2.sendParticles(GumborahReg.lightning(var1), var4.x, var4.y, var4.z, 40, 0.8D, 0.8D, 0.8D, 0.0D);
            var2.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, var4.x, var4.y, var4.z, 30, 0.6D, 0.6D, 0.6D, 0.3D);
            var2.playSound((Player)null, var4.x, var4.y, var4.z, SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.0F, 0.6F + 0.2F * (float)Integer.bitCount(this.boundHeads));
         }

         if (this.knockout < 400) {
            this.knockout = 400;
         }

         return true;
      } else {
         return false;
      }
   }

   public void finishBinding() {
      this.endKnockout(true);
   }

   private void tell(double var1, String var3) {
      Level var5 = this.level();
      if (var5 instanceof ServerLevel var4) {
         Iterator var7 = var4.players().iterator();

         while(var7.hasNext()) {
            ServerPlayer var6 = (ServerPlayer)var7.next();
            if (var6.distanceToSqr(this) < var1 * var1) {
               var6.displayClientMessage(Component.literal(var3), true);
            }
         }
      }

   }

   private boolean protectsFrom(DamageSource var1) {
      return false;
   }

   public void setHealth(float var1) {
      if (this.guardLethal && var1 < 1.0F) {
         var1 = 1.0F;
      }

      super.setHealth(var1);
   }

   private void fleeTick() {
      if (!GumFlee.groundFlee(this)) {
         this.escapeTick();
      } else {
         float var1 = this.getMaxHealth();
         if (!(var1 <= 0.0F)) {
            if (!this.fleeing()) {
               if (this.getHealth() <= var1 * 0.1F && this.tickCount >= this.fleeCooldownUntil && !GumRivals.rival(this.getTarget()) && !GumRivals.rival(this.getLastHurtByMob())) {
                  this.startFlee();
               }
            } else {
               LivingEntity var2 = this.getLastHurtByMob();
               if (var2 != null && var2.isAlive() && var2 != this) {
                  this.fleeFrom = var2;
               }

               if (this.fleeFrom != null && this.fleeFrom.isAlive() && this.fleeFrom.level() == this.level()) {
                  this.fleeFromPos = this.fleeFrom.position();
               }

               int var3 = this.tickCount - this.fleeStart;
               boolean var4 = this.fleeFromPos == null || this.distanceToSqr(this.fleeFromPos) > 4096.0D;
               if (var3 >= 0 && var3 < 1200 && (var3 < 300 || !var4)) {
                  if (this.getTarget() != null) {
                     this.setTarget((LivingEntity)null);
                  }

                  this.idleTicks = 0;
                  if (this.isFlying()) {
                     this.landing = true;
                  } else if (!this.isSitting() && this.tickCount >= this.speedLockUntil && !this.modelLocked()) {
                     double var5 = 0.0D;
                     double var7 = 0.0D;
                     if (this.fleeFromPos != null) {
                        var5 = this.getX() - this.fleeFromPos.x;
                        var7 = this.getZ() - this.fleeFromPos.z;
                     }

                     double var9 = Math.sqrt(var5 * var5 + var7 * var7);
                     if (var9 < 0.001D) {
                        double var11 = Math.toRadians((double)this.getYRot());
                        var5 = Math.sin(var11);
                        var7 = -Math.cos(var11);
                        var9 = 1.0D;
                     }

                     double var15 = this.getX() + var5 / var9 * 28.0D;
                     double var13 = this.getZ() + var7 / var9 * 28.0D;
                     this.getNavigation().stop();
                     this.moveControl.setWantedPosition(var15, this.getY(), var13, 1.4D);
                  }
               } else {
                  this.stopFlee();
               }
            }
         }

      }
   }

   private void startFlee() {
      LivingEntity var1 = this.getTarget();
      if (var1 == null || !var1.isAlive()) {
         var1 = this.getLastHurtByMob();
      }

      this.fleeFrom = var1 != null && var1.isAlive() && var1 != this ? var1 : null;
      this.fleeFromPos = this.fleeFrom != null ? this.fleeFrom.position() : null;
      this.fleeStart = this.tickCount;
      this.setTarget((LivingEntity)null);
      this.sleepAfterLanding = false;
      if (this.deepSleep || this.isSitting()) {
         this.deepSleep = false;
         this.entityData.set(SITTING, 0);
      }

      this.awake = true;
      this.play("hurt", 6.0F);
   }

   private void stopFlee() {
      this.fleeStart = -1;
      this.fleeCooldownUntil = this.tickCount + 1200;
      this.fleeFrom = null;
      this.fleeFromPos = null;
      this.getNavigation().stop();
   }

   private void faceTarget(LivingEntity var1, boolean var2) {
      if (this.action() == 18) {
         LivingEntity var9 = this.laughFocus != null && this.laughFocus.isAlive() && !untouchable(this.laughFocus) ? this.laughFocus : (var2 ? var1 : null);
         if (var9 != null && this.actionTime(0.0F) >= 70.0F) {
            float var11 = (float)(Mth.atan2(var9.getZ() - this.getZ(), var9.getX() - this.getX()) * (180D / Math.PI)) - 90.0F;
            float var13 = this.getYRot();
            this.setYaw(var13 + Mth.clamp(Mth.wrapDegrees(var11 - var13), -6.0F, 6.0F));
         }

      } else {
         if (this.action() != 1 && (this.action() < 14 || this.action() > 16)) {
            this.roarFocus = null;
            if (var2) {
               int var8 = this.action();
               float var10;
               if (this.beamHeads().length > 0 && this.actionAnim(model()) != null) {
                  var10 = 1.5F;
               } else if (this.modelLocked()) {
                  var10 = 0.0F;
               } else {
                  var10 = this.isFlying() ? 5.0F : 4.0F;
               }

               if (!(var10 <= 0.0F) && var8 != 11) {
                  float var12 = (float)(Mth.atan2(var1.getZ() - this.getZ(), var1.getX() - this.getX()) * (180D / Math.PI)) - 90.0F;
                  float var6 = this.getYRot();
                  float var7 = Mth.wrapDegrees(var12 - var6);
                  this.setYaw(var6 + Mth.clamp(var7, -var10, var10));
               }
            }
         } else {
            LivingEntity var3 = this.roarFocus;
            if (var3 == null || !var3.isAlive() || untouchable(var3)) {
               var3 = var2 ? var1 : null;
               this.roarFocus = var3;
            }

            if (var3 != null) {
               float var4 = (float)(Mth.atan2(var3.getZ() - this.getZ(), var3.getX() - this.getX()) * (180D / Math.PI)) - 90.0F;
               float var5 = this.getYRot();
               this.setYaw(var5 + Mth.clamp(Mth.wrapDegrees(var4 - var5), -6.0F, 6.0F));
            }
         }

      }
   }

   void setYaw(float var1) {
      this.setYRot(var1);
      this.yBodyRot = var1;
      this.yHeadRot = var1;
   }

   private void at(int var1, Runnable var2) {
      this.scheduledTicks.add(new int[]{this.tickCount + var1});
      this.scheduledJobs.add(var2);
   }

   private boolean offGcd() {
      return this.tickCount >= this.gcdUntil;
   }

   private boolean ready(int var1) {
      return this.tickCount >= this.cooldownUntil[var1];
   }

   private void cast(int var1, int var2, int var3) {
      this.cooldownUntil[var1] = this.tickCount + var2;
      this.gcdUntil = this.tickCount + var3;
   }

   private boolean busy() {
      return this.modelLocked() || this.landing;
   }

   private void trySkills(LivingEntity var1) {
      if (!EagleDrop.busy(this)) {
         if (!this.busy() && this.offGcd() && this.tryGum(var1, Math.sqrt(this.horizDistSqr(var1)), this.hasLineOfSight(var1))) return;
         if (!this.busy() && this.offGcd() && this.tryGrab(var1, Math.sqrt(this.horizDistSqr(var1)))) return;
         if (!this.busy() && this.offGcd()) {
            double var2 = Math.sqrt(this.horizDistSqr(var1));
            double var4 = var1.getY() - this.getY();
            boolean var6 = this.hasLineOfSight(var1);
            boolean var7 = this.getHealth() < this.getMaxHealth() * 0.5F;
            if (!this.isFlying()) {
               if (this.ready(9) && (var2 > 50.0D || var4 > 14.4D || this.tickCount >= this.nextFlightAt)) {
                  this.takeOff();
                  return;
               }

               if (this.ready(1) && this.random.nextFloat() < 0.08F) {
                  this.alphaRoar();
                  return;
               }

               if (var2 > 6.4D && var2 < 17.6D && this.inFront(var1, 40.0F) && this.ready(14) && this.random.nextFloat() < 0.22F) {
                  this.kick(var1);
                  return;
               }

               if (var2 < 15.6D && this.inFront(var1, 70.0F)) {
                  int var8 = this.pickHead(var1);
                  int var9 = 2 + var8;
                  if (this.ready(13) && this.ready(1) && this.random.nextFloat() < 0.3F) {
                     this.roarBite(var8);
                     return;
                  }

                  if (this.ready(var9)) {
                     this.bite(var8);
                     return;
                  }
               }
            }

            if (var6 && var2 > 6.0D && var2 < 48.0D) {
               if (var7 && this.ready(8) && this.energy >= 90.0F) {
                  this.beam(8, var1);
                  return;
               }

               if (this.ready(12) && this.ready(1) && this.energy >= 70.0F && this.random.nextFloat() < 0.35F) {
                  this.roarBeam(this.random.nextFloat() < 0.5F, var1);
                  return;
               }

               int[] var14 = this.random.nextFloat() < 0.5F ? new int[]{5, 6, 7} : new int[]{6, 7, 5};

               for(int var12 : var14) {
                  float var13 = var12 == 7 ? 60.0F : 35.0F;
                  if (this.ready(var12) && this.energy >= var13 && this.random.nextFloat() < 0.45F) {
                     this.beam(var12, var1);
                     return;
                  }
               }
            }
         }

      }
   }

   private double horizDistSqr(Entity var1) {
      return EdgeDist.horizSqr(this, var1);
   }

   private boolean inFront(Entity var1, float var2) {
      float var3 = (float)(Mth.atan2(var1.getZ() - this.getZ(), var1.getX() - this.getX()) * (180D / Math.PI)) - 90.0F;
      return Math.abs(Mth.wrapDegrees(var3 - this.getYRot())) < var2;
   }

   private int pickHead(Entity var1) {
      double var2 = Math.toRadians((double)this.getYRot());
      double var4 = Math.cos(var2);
      double var6 = Math.sin(var2);
      double var8 = (var1.getX() - this.getX()) * var4 + (var1.getZ() - this.getZ()) * var6;
      if (var8 > 2.5D) {
         return 0;
      } else {
         return var8 < -2.5D ? 1 : 2;
      }
   }

   public boolean alphaRoar() {
      if (GumRoar.defend(this)) {
         return true;
      } else if (!this.busy() && (!this.isFlying() || this.action() == 0)) {
         this.cast(1, 900, 126);
         this.speedLockUntil = this.tickCount + 122;
         LivingEntity var1 = this.getTarget();
         if (var1 == null || !var1.isAlive()) {
            var1 = this.getLastHurtByMob();
         }

         this.roarFocus = var1 != null && var1.isAlive() && !untouchable(var1) ? var1 : null;
         this.startAction(1);
         this.at(18, () -> {
            SoundEvent roarSound = (SoundEvent)GumborahReg.ALPHA_ROAR.get();
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), roarSound, SoundSource.HOSTILE, 12.0F, 1.0F);
         });
         this.at(32, () -> this.rallyAllies(false));
         this.at(83, () -> this.rallyAllies(true));
         return true;
      } else {
         return false;
      }
   }

   private void rallyAllies(boolean var1) {
      ServerLevel var2 = (ServerLevel)this.level();
      LivingEntity var3 = this.getTarget();
      MobEffect var4 = effect("strength");
      MobEffect var5 = effect("speed");
      MobEffect var6 = effect("glowing");
      MobEffect var7 = effect("slowness");
      Vec3 var8 = this.chestWorld();

      for(Object var10 : var2.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(48.0D))) {
         if (var10 != this && ((LivingEntity)var10).isAlive() && !untouchable((Entity)var10) && !(var10 instanceof KingGumborahEntity)) {
            if (var10 instanceof Monster) {
               Monster var11 = (Monster)var10;
               if (!var1) {
                  if (var3 != null && var3.isAlive() && var3 != var11) {
                     var11.setTarget(var3);
                  }

                  if (var4 != null) {
                     var11.addEffect(new MobEffectInstance(var4, 900, 1, false, true));
                  }

                  if (var5 != null) {
                     var11.addEffect(new MobEffectInstance(var5, 900, 0, false, true));
                  }

                  if (var6 != null) {
                     var11.addEffect(new MobEffectInstance(var6, 160, 0, false, false));
                  }

                  var2.sendParticles(GumborahReg.PURPLE_LIGHTNING, var11.getX(), var11.getY() + (double)var11.getBbHeight() + 0.4D, var11.getZ(), 6, 0.3D, 0.2D, 0.3D, 0.0D);
                  continue;
               }
            }

            if (var1 && var10 instanceof Player) {
               Player var15 = (Player)var10;
               if (!var15.isCreative() && !var15.isSpectator() && ((LivingEntity)var10).distanceToSqr(var8) < 576.0D) {
                  if (var7 != null) {
                     var15.addEffect(new MobEffectInstance(var7, 70, 2, false, true));
                  }

                  Vec3 var12 = var15.position().subtract(var8);
                  var12 = new Vec3(var12.x, 0.0D, var12.z);
                  if (var12.horizontalDistance() > 1.0E-4D) {
                     var12 = var12.normalize().scale(1.1D);
                     var15.setDeltaMovement(var15.getDeltaMovement().add(var12.x, 0.35D, var12.z));
                     var15.hurtMarked = true;
                  }

                  var2.sendParticles(GumborahReg.STUN, var15.getX(), var15.getY() + (double)var15.getBbHeight() + 0.3D, var15.getZ(), 5, 0.25D, 0.05D, 0.25D, 0.0D);
               }
            }
         }
      }

      ParticleOptions var13 = particle("cloud");
      if (var13 != null && var1) {
         for(int var14 = 0; var14 < 40; ++var14) {
            double var16 = (double)var14 / 40.0D * Math.PI * 2.0D;
            var2.sendParticles(var13, this.getX() + Math.cos(var16) * 4.0D, this.getY() + 0.3D, this.getZ() + Math.sin(var16) * 4.0D, 0, Math.cos(var16) * 1.4D, 0.02D, Math.sin(var16) * 1.4D, 1.0D);
         }
      }

   }

   public boolean kick(LivingEntity var1) {
      if (!this.busy() && !this.isFlying()) {
         this.cast(14, 240, 34);
         this.speedLockUntil = this.tickCount + 30;
         this.getNavigation().stop();
         if (var1 != null && var1 != this && var1.isAlive()) {
            this.setYaw((float)(Mth.atan2(var1.getZ() - this.getZ(), var1.getX() - this.getX()) * (180D / Math.PI)) - 90.0F);
         }

         this.startAction(17);
         this.at(3, () -> this.play("kick_roar", 6.0F));
         this.at(6, () -> {
            this.play("wing_flap", 8.0F);
            this.dustRing(5.0D, 1.2D);
         });
         this.at(8, () -> this.lunge(0.55D));
         this.at(10, () -> this.lunge(0.45D));
         this.at(12, () -> this.lunge(0.25D));
         this.laughFocus = var1;
         this.at(13, this::kickHit);
         this.at(31, () -> GumKick.afterKick(this, this.lastHurtTick, this.laughFocus));
         this.at(22, () -> {
            this.play("land", 8.0F);
            this.dustRing(7.0D, 1.6D);
            Level var2 = this.level();
            if (var2 instanceof ServerLevel sl) {
               this.landingShock(sl);
            }

         });
         return true;
      } else {
         return false;
      }
   }

   public boolean laughRoar(LivingEntity var1) {
      if (!this.busy() && !this.isFlying()) {
         this.laughFocus = var1 != null && var1 != this && var1.isAlive() ? var1 : this.getTarget();
         this.speedLockUntil = this.tickCount + 192;
         this.getNavigation().stop();
         this.startAction(18);
         this.play("laugh_roar", 8.0F);
         this.at(93, () -> {
            if (this.action() == 18) {
               this.dustRing(6.0D, 1.0D);
               this.play("wing_flap", 6.0F);
            }

         });
         return true;
      } else {
         return false;
      }
   }

   private void cancelLaughRoar() {
      this.startAction(0);
      this.speedLockUntil = this.tickCount;
      Level var2 = this.level();
      if (var2 instanceof ServerLevel var1) {
         try {
            ClientboundStopSoundPacket var6 = new ClientboundStopSoundPacket(new ResourceLocation("groidcinematics", "kotm_gum_laugh_roar"), SoundSource.HOSTILE);
            Iterator var3 = var1.players().iterator();

            while(var3.hasNext()) {
               ServerPlayer var4 = (ServerPlayer)var3.next();
               if (var4.distanceToSqr(this) < 16384.0) {
                  var4.connection.send(var6);
               }
            }
         } catch (Throwable var5) {
         }
      }

   }

   private void lunge(double var1) {
      double var3 = Math.toRadians((double)this.getYRot());
      Vec3 var5 = this.getDeltaMovement();
      this.setDeltaMovement(new Vec3(-Math.sin(var3) * var1, var5.y, Math.cos(var3) * var1));
   }

   private void kickHit() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel var1) {
         double var13 = Math.toRadians((double)this.getYRot());
         double var4 = -Math.sin(var13);
         double var6 = Math.cos(var13);
         Vec3 var8 = this.position().add(var4 * 8.0D, 7.2D, var6 * 8.0D);
         float var9 = (float)this.getAttributeValue(attr("generic.attack_damage")) * 1.6F;
         boolean var10 = false;

         for(Object var12 : var1.getEntitiesOfClass(LivingEntity.class, (new AABB(var8, var8)).inflate(7.2D, 8.0D, 7.2D))) {
            if (var12 != this && ((LivingEntity)var12).isAlive() && !untouchable((Entity)var12) && !(var12 instanceof KingGumborahEntity) && !false && ((LivingEntity)var12).hurt(this.damageSources().mobAttack(this), var9)) {
               if (!var10 || var12 == this.getTarget()) {
                  this.laughFocus = (LivingEntity)var12;
               }

               var10 = true;
               ((LivingEntity)var12).setDeltaMovement(((LivingEntity)var12).getDeltaMovement().add(var4 * 2.6D, 0.75D, var6 * 2.6D));
               ((LivingEntity)var12).hurtMarked = true;
            }
         }

         var1.sendParticles(GumborahReg.lightning(2), var8.x, var8.y, var8.z, 25, 1.5D, 1.5D, 1.5D, 0.0D);
         // GROID: the kick's force runs on as a crescent and a ring on the ground
         com.groid.cinematics.added.kotm.fx.KotmFx.slash(this, this.position().add(var4 * 6.0D, 4.0D, var6 * 6.0D), this.getYRot(), 16F, 10F, 1.5F, 40F, var9 * 0.6F, com.groid.cinematics.added.kotm.fx.FxPalette.VIOLET);
         com.groid.cinematics.added.kotm.fx.KotmFx.wave(this, this.position().add(var4 * 8.0D, 0, var6 * 8.0D), 16, 1.0, 2.4, var9 * 0.4F, com.groid.cinematics.added.kotm.fx.FxPalette.VIOLET);
         var1.sendParticles(ParticleTypes.SOUL, var8.x, var8.y, var8.z, 30, 1.2D, 1.2D, 1.2D, 0.15D);
         this.vanilla(var10 ? "entity.generic.explode" : "entity.player.attack.sweep", var10 ? 3.0F : 4.0F, var10 ? 1.3F : 0.6F);
         if (var10) {
            this.vanilla("entity.player.attack.knockback", 5.0F, 0.5F);
         }
      }

   }

   public boolean bite(int var1) {
      if (!this.busy() && !this.isFlying()) {
         int var2 = 2 + var1;
         this.cast(2 + var1, 50, 24);
         this.speedLockUntil = this.tickCount + 18;
         this.startAction(var2);
         int var3 = var1 == 1 ? 7 : 8;
         this.at(2, () -> this.play("bite_windup", 4.0F));
         this.at(var3, () -> {
            Matrix4f[] pose = this.serverPose();
            Vec3 mouth = this.mouthWorld(pose, var1);
            this.play("bite", 4.0F);
            float var4 = (float)this.getAttributeValue(attr("generic.attack_damage"));

            for(Object var6 : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(mouth, mouth)).inflate(6.0D))) {
               if (var6 != this && ((LivingEntity)var6).isAlive() && !untouchable((Entity)var6) && !(var6 instanceof KingGumborahEntity) && ((LivingEntity)var6).position().add(0.0D, (double)((LivingEntity)var6).getBbHeight() * 0.5D, 0.0D).distanceTo(mouth) <= 6.0D + (double)((LivingEntity)var6).getBbWidth() * 0.5D && ((LivingEntity)var6).hurt(this.damageSources().mobAttack(this), var4)) {
                  Vec3 var7 = ((LivingEntity)var6).position().subtract(this.position());
                  var7 = new Vec3(var7.x, 0.0D, var7.z);
                  if (var7.horizontalDistance() > 1.0E-4D) {
                     var7 = var7.normalize().scale(1.4D);
                     ((LivingEntity)var6).setDeltaMovement(((LivingEntity)var6).getDeltaMovement().add(var7.x, 0.45D, var7.z));
                     ((LivingEntity)var6).hurtMarked = true;
                  }
               }
            }

         });
         return true;
      } else {
         return false;
      }
   }

   public boolean beam(int var1, LivingEntity var2) {
      if (this.busy()) {
         return false;
      } else {
         float var3 = var1 == 8 ? 90.0F : (var1 == 7 ? 60.0F : 35.0F);
         this.energy = Math.max(0.0F, this.energy - var3);
         this.cast(var1, var1 == 8 ? 700 : 260, 70);
         this.speedLockUntil = this.tickCount + 60;
         this.entityData.set(BEAM_TARGET, var2 != null && var2.isAlive() ? var2.getId() : -1);
         this.startAction(var1);
         this.at(4, () -> {
         });
         this.at(10, () -> {
         });
         this.at(14, () -> GumBeamSound.fire(this, "beam_fire", 8.0F));

         for(byte var4 = 22; var4 < 50; var4 = (byte)(var4 + 8)) {
            this.at(var4, () -> {
            });
         }

         this.at(50, () -> this.entityData.set(BEAM_TARGET, -1));
         return true;
      }
   }

   private void beamTick(ServerLevel var1) {
      int[] var2 = this.beamHeads();
      if (var2.length == 0 && this.gum()) this.entityData.set(GUM, 0);
      if (var2.length != 0 && this.actionAnim(model()) != null) {
         int var3 = (int)this.actionTime(0.0F) - this.beamOffset();
         int var4 = this.action();
         var4 = var4 == 12 ? 8 : (var4 == 13 ? 7 : var4);
         int var5 = var4 == 7 ? 44 : 50;
         if (var3 >= 16 && var3 <= var5) {
            LivingEntity var6;
            label102: {
               Entity var8 = this.beamTarget();
               if (var8 instanceof LivingEntity) {
                  LivingEntity var7 = (LivingEntity)var8;
                  if (var7.isAlive()) {
                     var6 = var7;
                     break label102;
                  }
               }

               var6 = null;
            }

            Matrix4f[] var32 = this.serverPose();
            boolean var9 = var4 == 5 || var4 == 7 || var4 == 8;
            boolean var10 = var4 == 6 || var4 == 7 || var4 == 8;

            for(int var14 : var2) {
               Vec3 var15 = this.mouthWorld(var32, var14);
               Vec3 var16 = this.beamEnd(var15, var14);
               // GROID: where a head's beam strikes the ground, the KOTM kit's blast and the ground blown out (added/kotm/fx)
               if (this.gum() && var3 % 10 == 0) com.groid.cinematics.added.kotm.fx.KotmFx.zone(this, var16, 4.0D, 160, 0, 6.0F, com.groid.cinematics.added.kotm.fx.FxPalette.PINK);
               if (var3 % 8 == 0 && !var1.getBlockState(net.minecraft.core.BlockPos.containing(var16.subtract(var16.subtract(var15).normalize().scale(0.6)))).isAir()) {
                  com.groid.cinematics.added.kotm.fx.KotmFx.blast(this, var16, 3.5, 12F, false, com.groid.cinematics.added.kotm.fx.FxPalette.BLUE);
                  com.groid.cinematics.added.kotm.fx.KotmFx.crater(var1, var16, 2.2, 4);
               }
               if (var10 && var3 % 4 == 0) {
                  float var17 = var4 == 6 ? 10.0F : (var4 == 8 ? 6.0F : 7.0F);     // GROID: up from 6/3/4 (Cataclysm-boss tier)
                  AABB var18 = (new AABB(var15, var16)).inflate(2.4D);
                  Vec3 var19 = var16.subtract(var15);
                  double var20 = Math.max(0.001D, var19.length());
                  Vec3 var22 = var19.scale(1.0D / var20);

                  for(Object var24 : var1.getEntitiesOfClass(LivingEntity.class, var18)) {
                     if (var24 != this && ((LivingEntity)var24).isAlive() && !untouchable((Entity)var24) && !(var24 instanceof KingGumborahEntity)) {
                        Vec3 var25 = ((LivingEntity)var24).position().add(0.0D, (double)((LivingEntity)var24).getBbHeight() * 0.5D, 0.0D);
                        double var26 = var25.subtract(var15).dot(var22);
                        if (!(var26 < -1.0D) && !(var26 > var20 + 1.5D)) {
                           Vec3 var28 = var15.add(var22.scale(Math.max(0.0D, Math.min(var20, var26))));
                           double var29 = 1.2000000000000002D + (double)((LivingEntity)var24).getBbWidth() * 0.5D;
                           if (var28.distanceToSqr(var25) <= var29 * var29) {
                              ((LivingEntity)var24).invulnerableTime = 0;
                              ((LivingEntity)var24).hurt(this.damageSources().mobAttack(this), var17);
                              if (this.gum()) {      // GROID: gum sticks
                                 ((LivingEntity)var24).addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 50, 4, false, false));
                                 ((LivingEntity)var24).addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.JUMP, 50, 128, false, false));
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (var9 && var6 != null) {
               this.holdAndThrow(var1, var32, var2[0], var6, var3, var5);
            }
         }
      }

   }

   private void holdAndThrow(ServerLevel var1, Matrix4f[] var2, int var3, LivingEntity var4, int var5, int var6) {
      if (var4 instanceof Player var7) {
         if (var7.isCreative() || var7.isSpectator()) {
            return;
         }
      }

      Vec3 var8 = this.mouthWorld(var2, var3);
      int var9 = Math.min(46, var6 - 2);
      if (var5 < var9) {
         Vec3 var10 = var4.position();
         Vec3 var11 = var10.subtract(var8);
         double var12 = var11.length();
         var11 = var12 < 0.001D ? new Vec3(0.0D, 0.0D, 1.0D) : var11.scale(1.0D / var12);
         double var14 = Mth.clamp(var12, 7.0D, 12.0D);
         Vec3 var16 = var8.add(var11.scale(var14));
         int var17 = var1.getHeight(Types.MOTION_BLOCKING, Mth.floor(var16.x), Mth.floor(var16.z));
         double var18 = (double)var17 + 5.0D;
         if (var16.y < var18) {
            var16 = new Vec3(var16.x, var18, var16.z);
         }

         if (var5 > 20) {
            double var20 = (double)(var5 - 16) * 0.35D;
            var16 = var16.add(Math.sin(var20) * 1.5D, Math.sin(var20 * 1.7D) * 0.8D, Math.cos(var20) * 1.5D);
         }

         Vec3 var28 = var16.subtract(var10).scale(0.22D);
         if (var28.length() > 1.3D) {
            var28 = var28.normalize().scale(1.3D);
         }

         var4.setDeltaMovement(var28);
         var4.hurtMarked = true;
         var4.fallDistance = 0.0F;
         if (var5 % 6 == 0) {
            var1.sendParticles(GumborahReg.BLUE_LIGHTNING, var4.getX(), var4.getY() + (double)var4.getBbHeight() * 0.5D, var4.getZ(), 3, 0.4D, 0.5D, 0.4D, 0.0D);
         }
      } else if (var5 == var9) {
         double var22 = Math.toRadians((double)this.getYRot() + (this.random.nextFloat() < 0.5F ? 90.0D : -90.0D));
         Vec3 var24 = new Vec3(-Math.sin(var22), 0.0D, Math.cos(var22));
         Vec3 var13 = var4.position().subtract(this.position());
         var13 = new Vec3(var13.x, 0.0D, var13.z);
         var13 = var13.horizontalDistance() < 1.0E-4D ? var24 : var13.normalize();
         Vec3 var27 = var24.scale(1.6D).add(var13.scale(1.2D)).add(0.0D, 1.05D, 0.0D);
         var4.setDeltaMovement(var27);
         var4.hurtMarked = true;
         var4.hurt(this.damageSources().mobAttack(this), 6.0F);
         this.play("beam_throw", 5.0F);
      }

   }

   public boolean takeOff() {
      if (!this.isFlying() && !this.busy()) {
         this.cast(9, 900, 64);
         this.speedLockUntil = this.tickCount + 60;
         this.startAction(9);
         this.at(18, () -> {
            this.play("wing_flap", 10.0F);
            this.dustRing(6.0D, 1.6D);
         });
         this.at(30, () -> this.play("wing_flap", 10.0F));
         this.at(42, () -> this.play("wing_flap", 10.0F));
         this.at(24, () -> this.setFlying(true));
         this.flightUntil = this.tickCount + 60 + 360 + this.random.nextInt(240);
         this.landing = false;
         return true;
      } else {
         return false;
      }
   }

   public boolean land() {
      if (this.isFlying() && !this.landing) {
         this.landing = true;
         return true;
      } else {
         return false;
      }
   }

   private void flightTick(ServerLevel var1, LivingEntity var2, boolean var3) {
      if (!EagleDrop.flight(this)) {
         int var4 = this.action();
         if (var4 == 9 && this.actionAnim(model()) != null) {
            float var14 = this.actionTime(0.0F);
            if (var14 >= 22.0F) {
               Vec3 var15 = this.getDeltaMovement();
               this.setDeltaMovement(new Vec3(var15.x * 0.8D, 0.42D, var15.z * 0.8D));
            }
         } else if (!this.isFlying()) {
            this.setNoGravity(false);
         } else {
            this.setNoGravity(true);
            if (this.tickCount % 20 == 0 && this.random.nextFloat() < 0.6F) {
               this.play("wing_flap", 6.0F);
            }

            if (!this.landing && (this.tickCount >= this.flightUntil || !var3 && this.tickCount % 20 == 0 && this.random.nextFloat() < 0.2F)) {
               this.landing = true;
            }

            int var5 = var1.getHeight(Types.MOTION_BLOCKING, Mth.floor(this.getX()), Mth.floor(this.getZ()));
            Vec3 var6 = this.getDeltaMovement();
            if (this.landing) {
               if (!(this.getY() - (double)var5 < 1.5D) && !this.onGround()) {
                  if (!this.modelLocked()) {
                     this.setDeltaMovement(new Vec3(var6.x * 0.85D, Math.max(-0.5D, var6.y - 0.04D), var6.z * 0.85D));
                  } else {
                     this.setDeltaMovement(new Vec3(var6.x * 0.8D, var6.y * 0.8D, var6.z * 0.8D));
                  }
               } else {
                  this.setFlying(false);
                  this.landing = false;
                  this.nextFlightAt = this.tickCount + 900 + this.random.nextInt(900);
                  this.speedLockUntil = this.tickCount + 30;
                  this.startAction(10);
                  if (this.sleepAfterLanding) {
                     this.sleepAfterLanding = false;
                     this.at(32, this::goToSleep);
                  }

                  this.play("land", 10.0F);
                  this.dustRing(7.0D, 1.8D);
                  this.landingShock(var1);
               }
            } else {
               Vec3 var7;
               if (var3) {
                  this.orbitAngle += 0.012F;
                  double var8 = 35.0D;
                  double var10 = Math.max(var2.getY() + 21.0D, (double)var5 + 14.0D);
                  var7 = new Vec3(var2.getX() + Math.cos((double)this.orbitAngle) * var8, var10, var2.getZ() + Math.sin((double)this.orbitAngle) * var8);
               } else {
                  var7 = new Vec3(this.getX(), (double)var5 + 19.0D, this.getZ());
               }

               Vec3 var16 = var7.subtract(this.position());
               double var9 = var16.length();
               double var11 = this.modelLocked() ? 0.12D : Math.min(0.75D, 0.15D + var9 * 0.04D);
               Vec3 var13 = var9 < 0.001D ? Vec3.ZERO : var16.scale(var11 / var9);
               var13 = var13.add(0.0D, Math.sin((double)this.tickCount * 0.21D) * 0.05D, 0.0D);
               this.setDeltaMovement(var6.add(var13.subtract(var6).scale(0.12D)));
            }
         }

      }
   }

   private void landingShock(ServerLevel var1) {
      // GROID: the landing sends a KOTM shockwave out over the ground and blows a bowl under it
      com.groid.cinematics.added.kotm.fx.KotmFx.wave(this, this.position(), 28, 1.1, 3.2, 22F, com.groid.cinematics.added.kotm.fx.FxPalette.BLUE);
      com.groid.cinematics.added.kotm.fx.KotmFx.crater(var1, this.position(), 4.5, 16);
      com.groid.cinematics.added.kotm.fx.KotmFx.shake(var1, this.position(), 60, 1.8F, 24);
      for(Object var3 : var1.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14.4D))) {
         if (var3 != this && ((LivingEntity)var3).isAlive() && !untouchable((Entity)var3) && !(var3 instanceof KingGumborahEntity) && ((LivingEntity)var3).onGround()) {
            Vec3 var4 = ((LivingEntity)var3).position().subtract(this.position());
            var4 = new Vec3(var4.x, 0.0D, var4.z);
            if (var4.horizontalDistance() > 1.0E-4D) {
               var4 = var4.normalize().scale(1.0D);
            }

            ((LivingEntity)var3).hurt(this.damageSources().mobAttack(this), 8.0F);
            ((LivingEntity)var3).setDeltaMovement(((LivingEntity)var3).getDeltaMovement().add(var4.x, 0.6D, var4.z));
            ((LivingEntity)var3).hurtMarked = true;
         }
      }

   }

   private void dustRing(double var1, double var3) {
      var1 *= 1.6D;
      var3 *= 1.25D;
      ServerLevel var5 = (ServerLevel)this.level();
      ParticleOptions var6 = particle("cloud");
      ParticleOptions var7 = particle("large_smoke");

      for(int var8 = 0; var8 < 48; ++var8) {
         double var9 = (double)var8 / 48.0D * Math.PI * 2.0D;
         if (var6 != null) {
            var5.sendParticles(var6, this.getX() + Math.cos(var9) * var1, this.getY() + 0.2D, this.getZ() + Math.sin(var9) * var1, 0, Math.cos(var9) * var3, 0.05D, Math.sin(var9) * var3, 1.0D);
         }

         if (var7 != null && var8 % 3 == 0) {
            var5.sendParticles(var7, this.getX() + Math.cos(var9) * var1, this.getY() + 0.4D, this.getZ() + Math.sin(var9) * var1, 0, Math.cos(var9) * var3 * 0.5D, 0.08D, Math.sin(var9) * var3 * 0.5D, 1.0D);
         }
      }

   }

   private static int metalPieces(LivingEntity var0) {
      int var1 = 0;

      for(Object var5 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack var6 = var0.getItemBySlot((EquipmentSlot)var5);
         if (var6 != null && !var6.isEmpty()) {
            ResourceLocation var7 = ForgeRegistries.ITEMS.getKey(var6.getItem());
            if (var7 != null) {
               String var8 = var7.getPath();
               if (var8.startsWith("iron_") || var8.startsWith("netherite_") || var8.contains("_iron_") || var8.contains("netherite")) {
                  ++var1;
               }
            }
         }
      }

      return var1;
   }

   private void magneticAura(ServerLevel var1) {
      boolean var2 = this.getHealth() < this.getMaxHealth() * 0.2F;
      int var3 = 0;
      Vec3 var4 = this.chestWorld();

      for(Object var6 : var1.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(32.0D))) {
         if (var6 != this && ((LivingEntity)var6).isAlive() && !untouchable((Entity)var6) && !(var6 instanceof KingGumborahEntity)) {
            if (var6 instanceof Player) {
               Player var7 = (Player)var6;
               if (var7.isCreative() || var7.isSpectator()) {
                  continue;
               }
            }

            int var17 = metalPieces((LivingEntity)var6);
            if (var17 != 0) {
               Vec3 var8 = var4.subtract(((LivingEntity)var6).position().add(0.0D, (double)((LivingEntity)var6).getBbHeight() * 0.5D, 0.0D));
               double var9 = var8.length();
               if (!(var9 > 32.0D) && !(var9 < 0.001D)) {
                  var3 = var2 ? 2 : 1;
                  if (var2 || !(var9 < 6.0D)) {
                     double var11 = 1.0D - var9 / 32.0D;
                     double var13 = 2.0D * (var2 ? 0.05D : 0.022D) * (double)var17 * (0.35D + 0.65D * var11);
                     Vec3 var15 = var8.scale(1.0D / var9);
                     if (var2) {
                        var15 = var15.scale(-1.0D);
                     }

                     Vec3 var16 = ((LivingEntity)var6).getDeltaMovement().add(var15.scale(var13));
                     if (var16.length() > 1.6D) {
                        var16 = var16.normalize().scale(1.6D);
                     }

                     ((LivingEntity)var6).setDeltaMovement(var16);
                     if (var6 instanceof ServerPlayer) {
                        ((LivingEntity)var6).hurtMarked = true;
                     }

                     if (this.tickCount % 16 == 0) {
                        var1.sendParticles(var2 ? GumborahReg.RED_LIGHTNING : GumborahReg.BLUE_LIGHTNING, ((LivingEntity)var6).getX(), ((LivingEntity)var6).getY() + (double)((LivingEntity)var6).getBbHeight() * 0.6D, ((LivingEntity)var6).getZ(), 2, 0.3D, 0.4D, 0.3D, 0.0D);
                     }
                  }
               }
            }
         }
      }

      if (this.auraMode() != var3) {
         this.entityData.set(AURA, var3);
      }

   }

   public String command(String var1, LivingEntity var2) {
      if (GumKick.special(var1)) {
         return GumKick.dispatch(this, var2, var1);
      } else if (!this.isAlive()) {
         return "is dead";
      } else {
         LivingEntity var3 = this.getTarget() != null && this.getTarget().isAlive() && !untouchable(this.getTarget()) ? this.getTarget() : (untouchable(var2) ? null : var2);
         this.awake = true;
         if (var1.equals("lightning_storm") && var3 != null) {
            this.lightningStorm(var3);
            return null;
         }
         if (var1.startsWith("gum_") && var3 != null) {      // GROID: force a gum move (/groid kotm move gum_beams|gum_bombs|gum_rain)
            this.gumBeamReady = this.gumBombReady = this.gumRainReady = 0;
            this.gcdUntil = this.tickCount;
            if (var1.equals("gum_beams")) {
               if (this.isFlying()) return "is flying (land it first)";
               this.scheduledTicks.clear();
               this.scheduledJobs.clear();
               this.startAction(0);
               if (!this.beam(8, var3)) return "can't fire right now";
               this.entityData.set(GUM, 1);
               return null;
            }
            if (var1.equals("gum_bombs")) {
               this.startAction(1);
               for (int i = 0; i < 6; i++) {
                  int h = i % 3;
                  LivingEntity tt = var3;
                  this.at(14 + i * 6, () -> this.gumBomb(h, tt, 7.0F));
               }
               return null;
            }
            if (var1.equals("gum_rain")) {
               for (int i = 0; i < 9; i++) {
                  int h = i % 3;
                  LivingEntity tt = var3;
                  this.at(4 + i * 5, () -> this.gumBomb(h, tt, 10.0F));
               }
               return null;
            }
            if (var1.equals("gum_wall")) {
               this.gumWall(var3);
               return null;
            }
            return "has no move " + var1;
         }
         if (var1.equals("stop")) {
            this.scheduledTicks.clear();
            this.scheduledJobs.clear();
            this.startAction(0);
            this.entityData.set(BEAM_TARGET, -1);
            this.speedLockUntil = this.tickCount;
            this.gcdUntil = this.tickCount;
            return null;
         } else if (var1.equals("land")) {
            return this.land() ? null : "isn't flying";
         } else if (var1.equals("sleep")) {
            if (this.deepSleep) {
               return "is already asleep";
            } else {
               this.scheduledTicks.clear();
               this.scheduledJobs.clear();
               this.entityData.set(BEAM_TARGET, -1);
               this.setTarget((LivingEntity)null);
               if (this.isFlying()) {
                  this.sleepAfterLanding = true;
                  this.land();
                  return null;
               } else {
                  this.goToSleep();
                  return null;
               }
            }
         } else if (var1.equals("knockout")) {
            this.knockOut();
            return null;
         } else if (var1.equals("wake") && this.knockout > 0) {
            this.endKnockout(false);
            return null;
         } else if (var1.equals("wake")) {
            if (!this.deepSleep && !this.isSitting()) {
               return "is already awake";
            } else {
               this.wakeUp();
               return null;
            }
         } else if (var1.equals("sit")) {
            if (this.isFlying()) {
               return "can't sit while flying";
            } else {
               this.entityData.set(SITTING, this.isSitting() ? 0 : 1);
               this.idleTicks = 601;
               return null;
            }
         } else if (this.busy()) {
            return "is in the middle of another move";
         } else {
            switch (var1) {
               case "roar":
                  return this.alphaRoar() ? null : "can't roar right now";
               case "roar_beam":
                  this.energy = 100.0F;
                  return this.roarBeam(this.random.nextFloat() < 0.5F, var3) ? null : "can't roar right now";
               case "roar_beam_sides":
                  this.energy = 100.0F;
                  return this.roarBeam(true, var3) ? null : "can't roar right now";
               case "roar_beam_middle":
                  this.energy = 100.0F;
                  return this.roarBeam(false, var3) ? null : "can't roar right now";
               case "roar_bite":
                  return this.roarBite(var3 != null ? this.pickHead(var3) : 2) ? null : "can't roar right now";
               case "roar_bite_left":
                  return this.roarBite(0) ? null : "can't roar right now";
               case "roar_bite_right":
                  return this.roarBite(1) ? null : "can't roar right now";
               case "roar_bite_middle":
                  return this.roarBite(2) ? null : "can't roar right now";
               case "laugh_roar":
               case "laughroar":
                  return this.laughRoar(var3) ? null : "can't roar right now";
               case "kick":
                  return this.kick(var3) ? null : "can't kick right now";
               case "bite":
                  return this.bite(var3 != null ? this.pickHead(var3) : 2) ? null : "can't bite right now";
               case "bite_left":
                  return this.bite(0) ? null : "can't bite right now";
               case "bite_right":
                  return this.bite(1) ? null : "can't bite right now";
               case "bite_middle":
                  return this.bite(2) ? null : "can't bite right now";
               case "beam_left":
               case "blue":
                  this.energy = 100.0F;
                  return this.beam(5, var3) ? null : "can't fire right now";
               case "beam_right":
               case "red":
                  this.energy = 100.0F;
                  return this.beam(6, var3) ? null : "can't fire right now";
               case "beam_middle":
               case "purple":
                  this.energy = 100.0F;
                  return this.beam(7, var3) ? null : "can't fire right now";
               case "beam_all":
               case "triple":
                  this.energy = 100.0F;
                  return this.beam(8, var3) ? null : "can't fire right now";
               case "fly":
                  return this.takeOff() ? null : "is already flying";
               case "dance":
                  if (this.isFlying()) {
                     return "can't dance in the air";
                  }

                  this.startAction(11);
                  this.speedLockUntil = this.tickCount + 150;
                  return null;
               default:
                  return "doesn't know that move";
            }
         }
      }
   }

   // GROID: boxes for its heads, wings, tail and legs, so a part can break and drop (GumZones); its own box stays hittable
   private final GumZones groid$zones = new GumZones(this);
   { this.groid$zones.claimIds(); }

   public com.groid.cinematics.added.beast.MultipartWounds groid$wounds() {
      return this.groid$zones.wounds();
   }

   public boolean isMultipartEntity() {
      return this.groid$zones != null;
   }

   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      return this.groid$zones == null ? null : this.groid$zones.parts();
   }

   public void setId(int id) {
      super.setId(id);
      if (this.groid$zones != null) this.groid$zones.setIds(id);
   }

   public void baseTick() {
      super.baseTick();
      this.groid$zones.place();
      if (!this.level().isClientSide) this.groid$zones.wounds().tick();
   }

   public boolean hurt(DamageSource var1, float var2) {
      String var3 = var1.getMsgId();
      if (!"inWall".equals(var3) && !"cramming".equals(var3) && !"fall".equals(var3) && !"drown".equals(var3)) {
         boolean var4 = this.protectsFrom(var1);
         this.guardLethal = var4;

         boolean var5;
         try {
            var5 = super.hurt(var1, var2);
         } finally {
            this.guardLethal = false;
         }

         if (var5 && !this.level().isClientSide) {
            this.lastHurtTick = this.tickCount;
            if (this.action() == 18) {
               this.cancelLaughRoar();
            }
         }

         if (var5 && !this.level().isClientSide && this.knockout > 0) {
            return true;
         } else if (var5 && !this.level().isClientSide && this.escapeStart >= 0 && GumFlee.knocksOut(this, var1) && this.tickCount - this.escapeStart >= 30) {
            this.knockOut();
            return true;
         } else {
            if (var5 && !this.level().isClientSide) {
               this.awake = true;
               this.bossBar.setOverlay(BossBarOverlay.PROGRESS);
               Entity var6 = var1.getEntity();
               if (var6 instanceof LivingEntity) {
                  LivingEntity var7 = (LivingEntity)var6;
                  if (var6 != this && !(var6 instanceof KingGumborahEntity)) {
                     label183: {
                        if (var7 instanceof Player) {
                           Player var8 = (Player)var7;
                           if (var8.isCreative() || var8.isSpectator()) {
                              break label183;
                           }
                        }

                        if (this.getTarget() == null || !this.getTarget().isAlive()) {
                           this.setTarget(var7);
                        }
                     }
                  }
               }

               if (this.isSitting() || this.deepSleep) {
                  this.wakeUp();
               }
            }

            return var5;
         }
      } else {
         return false;
      }
   }

   private void goToSleep() {
      this.startAction(0);
      this.speedLockUntil = this.tickCount;
      this.getNavigation().stop();
      this.deepSleep = true;
      this.entityData.set(SITTING, 1);
      this.idleTicks = 601;
      this.play("fall_asleep", 4.0F);
   }

   private void wakeUp() {
      boolean var1 = this.deepSleep || this.isSitting();
      this.deepSleep = false;
      this.sleepAfterLanding = false;
      this.idleTicks = 0;
      this.entityData.set(SITTING, 0);
      if (var1) {
         this.play("wake_up", 6.0F);
      }

   }

   public boolean causeFallDamage(float var1, float var2, DamageSource var3) {
      return false;
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (!this.level().isClientSide) {
         int var1 = this.deathTime;
         if (var1 == 1) {
            this.scheduledTicks.clear();
            this.scheduledJobs.clear();
            this.entityData.set(BEAM_TARGET, -1);
            this.setFlying(false);
            this.play("death", 10.0F);
         }

         if (var1 == 10) {
            this.play("death_thud", 6.0F);
            this.dustRing(8.0, 1.2);
         }

         ServerLevel var2 = (ServerLevel)this.level();
         if (var1 > 10 && var1 % 3 == 0) {
            var2.sendParticles(GumborahReg.lightning(this.random.nextInt(3)), this.getX() + (this.random.nextDouble() - 0.5) * 10.0, this.getY() + this.random.nextDouble() * 6.0, this.getZ() + (this.random.nextDouble() - 0.5) * 10.0, 3, 1.0, 1.0, 1.0, 0.0);
         }

         if (var1 >= 80) {
            this.play("death_burst", 8.0F);
            ParticleOptions var3 = particle("explosion");
            if (var3 != null) {
               var2.sendParticles(var3, this.getX(), this.getY() + 3.0, this.getZ(), 12, 4.0, 3.0, 4.0, 0.0);
            }

            for(int var12 = 0; var12 < 12; ++var12) {
               var2.addFreshEntity(new ExperienceOrb(var2, this.getX() + (this.random.nextDouble() - 0.5) * 4.0, this.getY() + 1.0, this.getZ() + (this.random.nextDouble() - 0.5) * 4.0, 50));
            }

            this.remove(RemovalReason.KILLED);
         }
      }

   }

   static MobEffect effect(String var0) {
      return (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", var0));
   }

   public static boolean untouchable(Entity var0) {
      if (var0 instanceof Player var1) {
         if (var1.isCreative() || var1.isSpectator()) {
            return true;
         }
      }

      return false;
   }

   static ParticleOptions particle(String var0) {
      Object var2 = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft", var0));
      ParticleOptions var10000;
      if (var2 instanceof ParticleOptions var1) {
         var10000 = var1;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public boolean roaring() {
      return this.action() == 1 && this.actionAnim(model()) != null;
   }

   void play(String var1, float var2) {
      if (!this.roaring()) {
         SoundEvent var3 = GumborahReg.sound(var1);
         if (var3 != null) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), var3, SoundSource.HOSTILE, var2, 1.0F);
         }
      }

   }

   private void vanilla(String var1, float var2, float var3) {
      SoundEvent var4 = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft", var1));
      if (var4 != null) {
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), var4, SoundSource.HOSTILE, var2, var3);
      }

   }

   private static SoundEvent sound(String var0) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft", var0));
   }

   protected SoundEvent getAmbientSound() {
      return !this.isSitting() && !this.roaring() ? GumborahReg.sound("ambient") : null;
   }

   protected SoundEvent getHurtSound(DamageSource var1) {
      return this.roaring() ? null : GumborahReg.sound("hurt");
   }

   protected SoundEvent getDeathSound() {
      return null;
   }

   protected float getSoundVolume() {
      return 6.0F;
   }

   public void startSeenByPlayer(ServerPlayer var1) {
      super.startSeenByPlayer(var1);
      this.bossBar.addPlayer(var1);
   }

   public void stopSeenByPlayer(ServerPlayer var1) {
      super.stopSeenByPlayer(var1);
      this.bossBar.removePlayer(var1);
   }

   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(42.0D, 16.0D, 42.0D);
   }

   public void addAdditionalSaveData(CompoundTag var1) {
      super.addAdditionalSaveData(var1);
      var1.putBoolean("Awake", this.awake);
      var1.putBoolean("Flying", this.isFlying());
      var1.putBoolean("Asleep", this.deepSleep);
      var1.putInt("Knockout", this.knockout);
      var1.putInt("BoundHeads", this.boundHeads);
   }

   public void readAdditionalSaveData(CompoundTag var1) {
      super.readAdditionalSaveData(var1);
      this.awake = var1.getBoolean("Awake");
      if (var1.getBoolean("Asleep")) {
         this.deepSleep = true;
         this.entityData.set(SITTING, 1);
         this.idleTicks = 601;
      }

      this.knockout = var1.getInt("Knockout");
      this.boundHeads = var1.getInt("BoundHeads");
      if (this.knockout > 0) {
         this.deepSleep = true;
         this.entityData.set(SITTING, 1);
         this.idleTicks = 601;
      }

      if (var1.getBoolean("Flying")) {
         this.setFlying(true);
         this.landing = true;
      }

   }

   protected boolean canAddPassenger(Entity var1) {
      return false;   // GROID: never ridden
   }

   /** GROID: nobody steers it (vanilla lets a Mob passenger steer: a mob in Eagle Drop's grip would have). */
   public LivingEntity getControllingPassenger() {
      return null;
   }

   /** GROID: its only passenger is Eagle Drop's victim, held in its grip. */
   protected void positionRider(Entity var1, Entity.MoveFunction var2) {
      if (!EagleDrop.position(this, var1, var2)) {
         super.positionRider(var1, var2);
      }
   }

   public Vec3 getDismountLocationForPassenger(LivingEntity var1) {
      Vec3 var10000 = EagleDrop.dismount(this, var1);
      return var10000 != null ? var10000 : super.getDismountLocationForPassenger(var1);
   }

   public boolean shouldRiderSit() {
      return EagleFace.riderSits(this);
   }

   private final class ChaseGoal extends Goal {
      ChaseGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         LivingEntity var1 = KingGumborahEntity.this.getTarget();
         return KingGumborahEntity.this.awake && var1 != null && var1.isAlive() && !KingGumborahEntity.this.isFlying() && !KingGumborahEntity.this.isSitting() && KingGumborahEntity.this.tickCount >= KingGumborahEntity.this.speedLockUntil;
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public boolean isInterruptable() {
         return true;
      }

      public void tick() {
         LivingEntity var1 = KingGumborahEntity.this.getTarget();
         if (var1 != null && Math.sqrt(KingGumborahEntity.this.horizDistSqr(var1)) > 10.8D) {
            KingGumborahEntity.this.getMoveControl().setWantedPosition(var1.getX(), var1.getY(), var1.getZ(), 1.0D);
         } else {
            KingGumborahEntity.this.getNavigation().stop();
         }

      }

      public void stop() {
         KingGumborahEntity.this.getNavigation().stop();
      }
   }

   private final class WanderGoal extends Goal {
      private double tx;
      private double tz;
      private int timeout;
      private int stuckTicks;
      private double lastX;
      private double lastZ;

      WanderGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         KingGumborahEntity var1 = KingGumborahEntity.this;
         if (var1.canWander() && var1.getRandom().nextInt(120) == 0) {
            double var2 = var1.getRandom().nextDouble() * Math.PI * 2.0D;
            double var4 = 8.0D + var1.getRandom().nextDouble() * 12.0D;
            this.tx = var1.getX() + Math.cos(var2) * var4;
            this.tz = var1.getZ() + Math.sin(var2) * var4;
            this.timeout = 240;
            this.stuckTicks = 0;
            this.lastX = var1.getX();
            this.lastZ = var1.getZ();
            return true;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         KingGumborahEntity var1 = KingGumborahEntity.this;
         double var2 = var1.getX() - this.tx;
         double var4 = var1.getZ() - this.tz;
         return var1.canWander() && this.timeout > 0 && this.stuckTicks < 40 && var2 * var2 + var4 * var4 > 6.25D;
      }

      public void tick() {
         KingGumborahEntity var1 = KingGumborahEntity.this;
         --this.timeout;
         double var2 = var1.getX() - this.lastX;
         double var4 = var1.getZ() - this.lastZ;
         this.stuckTicks = var2 * var2 + var4 * var4 < 1.0E-4D ? this.stuckTicks + 1 : 0;
         this.lastX = var1.getX();
         this.lastZ = var1.getZ();
         var1.getMoveControl().setWantedPosition(this.tx, var1.getY(), this.tz, 0.6D);
      }
   }
}
