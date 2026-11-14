package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.ability.Craft;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public class SandMaw extends Monster implements Wounded, BeastPart.Host {
   private static final EntityDataAccessor<net.minecraft.nbt.CompoundTag> WOUNDS = SynchedEntityData.defineId(SandMaw.class, EntityDataSerializers.COMPOUND_TAG);
   public static final String NAME = "sand_maw";
   public static final int BURROW = 0;
   public static final int RISE = 1;
   public static final int UP = 2;
   public static final int STRIKE = 3;
   public static final int VORTEX = 4;
   public static final int DIVE = 5;
   public static final int SPIT = 6;
   public static final int THRASH = 7;
   public static final int STUCK = 8;
   public static final int SWALLOW = 9;
   public static final int SWALLOW_T = 60;
   public static final int STUCK_T = 40;
   public static final int SPIT_OUT = 14;
   public static final int SPIT_HIT = 34;
   public static final int SPIT_T = 42;
   public static final int THRASH_HIT = 16;
   public static final int THRASH_T = 32;
   private final List<Vec3> blasts = new ArrayList<>();
   public static final int RISE_WARN = 30;
   public static final int RISE_T = 44;
   public static final int STRIKE_WIND = 22;
   public static final int STRIKE_HIT = 30;
   public static final int STRIKE_T = 44;
   public static final int VORTEX_T = 80;
   public static final int DIVE_T = 16;
   private static final int SAND = 14725216;
   private static final int BLOW = 16738864;
   private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(SandMaw.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(SandMaw.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> POSE_T = SynchedEntityData.defineId(SandMaw.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> HUNT = SynchedEntityData.defineId(SandMaw.class, EntityDataSerializers.BOOLEAN);
   private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.bestiary.sand_maw"), BossBarColor.YELLOW, BossBarOverlay.NOTCHED_10);
   public int stateStart;
   private int lonely;
   private int blows;
   private int swim;
   private int poiseAt;
   private int poiseCooldown;
   private int party = 1;
   private float poise;
   private boolean missed;
   @Nullable
   private Player swallowed;
   private float gutHurt;
   @Nullable
   private UUID hunter;
   private int pestered;
   private int hunterUntil;
   private final List<Hurled> flying = new ArrayList<>();
   private final List quick = new ArrayList();
   private int quickNext = 200;
   private final Map<UUID, Integer> sinking = new HashMap<>();
   private int collapseNext = 400;
   private int collapseAt = -1;
   private final List<Vec3> falls = new ArrayList<>();
   private final List falling = new ArrayList();
   private final List fallen = new ArrayList();
   private final BossVoice voice = new BossVoice(this, "sand_maw");
   private final Map spared = new HashMap();
   @Nullable
   private Vec3 spot;
   private final Unstuck unstuck = new Unstuck();
   private static final int RINGS = 11;
   private static final float[] RING_PX = new float[]{35.2F, 34.4F, 33.6F, 32.8F, 32.0F, 31.2F, 30.4F, 29.6F, 28.8F, 28.0F, 27.2F};
   private final BeastPart headPart = (new BeastPart(this, 2.0F, 1.8F, 2.0F)).on("head", 0.0F, -12.0F, 0.0F);
   private final BeastPart[] rings = new BeastPart[11];
   private final BeastPart[] parts = new BeastPart[12];
   private static final float[] BEND_REAR = new float[]{-8.0F, -7.0F, -5.0F, -2.0F, 3.0F, 9.0F, 14.0F, 18.0F, 20.0F, 20.0F, 18.0F};
   private static final float[] BEND_BACK = new float[]{-12.0F, -12.0F, -10.0F, -8.0F, -6.0F, -3.0F, 0.0F, 6.0F, 10.0F, 12.0F, 12.0F};
   private static final float[] BEND_DOWN = new float[]{0.0F, 4.0F, 9.0F, 14.0F, 20.0F, 25.0F, 28.0F, 28.0F, 26.0F, 22.0F, 18.0F};
   private final BlockPos[] lastHeave;
   protected boolean ledgered;

   private void quicksand(ServerLevel level, Player target, int ph) {
      if (ph >= 2 && this.tickCount >= this.quickNext) {
         this.quickNext = this.tickCount + (ph >= 3 ? 220 : 320);

         for(int k = 0; k < 1 + ph; ++k) {
            Vec3 c = k == 0 ? target.position() : target.position().add(this.random.nextGaussian() * 6.0D, 0.0D, this.random.nextGaussian() * 6.0D);
            Vec3 at = ground(level, c);
            Area.circle(at, 2.6F).show(level, 40, 14725216);
            this.quick.add(new double[]{at.x, at.y, at.z, (double)(this.tickCount + 40), (double)(this.tickCount + 40 + 140)});
         }
      }

      Iterator it = this.quick.iterator();

      while(it.hasNext()) {
         double[] q = (double[])it.next();
         Vec3 at = new Vec3(q[0], q[1], q[2]);
         if ((double)this.tickCount >= q[4]) {
            it.remove();
         } else if ((double)this.tickCount < q[3]) {
            if (this.tickCount % 3 == 0) {
               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.0F), at.x, at.y + 0.1D, at.z, 4, 1.2D, 0.02D, 1.2D, 0.01D);
            }
         } else {
            if (this.tickCount % 2 == 0) {
               for(int i = 0; i < 3; ++i) {
                  double a = (double)this.tickCount * 0.25D + (double)i * 2.1D;
                  double r = 0.4D + ((double)this.tickCount * 0.05D + (double)i) % 2.2D;
                  BeastFx.one(level, BeastFx.SAND, 13150320, 1.2F, at.add(Math.cos(a) * r, 0.15D, Math.sin(a) * r), new Vec3(-Math.sin(a) * 0.08D - Math.cos(a) * 0.03D, -0.01D, Math.cos(a) * 0.08D - Math.sin(a) * 0.03D));
               }
            }

            for(Player p : level.getEntitiesOfClass(Player.class, (new AABB(at, at)).inflate(2.8D, 2.0D, 2.8D))) {
               if (!p.isCreative() && !p.isSpectator() && Area.circle(at, 2.6F).contains(p)) {
                  p.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 10, 3, true, false));
                  if (p.onGround()) {
                     p.setDeltaMovement(p.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
                  }

                  int in = this.sinking.merge(p.getUUID(), 1, Integer::sum);
                  if (in % 25 == 0) {
                     p.hurt(this.damageSources().inWall(), 2.0F);
                  }

                  if (in > 45 && this.state() == 0) {
                     this.sinking.remove(p.getUUID());
                     this.spot = ground(level, p.position());
                     this.setPos(this.spot);
                     Area.circle(this.spot, 3.2F).show(level, 30, 16738864);
                     this.go(1);
                  }
               }
            }
         }
      }

      if (this.tickCount % 40 == 0) {
         this.sinking.clear();
      }

   }

   private void collapse(ServerLevel level, Player target, int ph) {
      if (this.collapseAt < 0 && ph >= 2 && this.tickCount >= this.collapseNext && this.underground()) {
         this.collapseNext = this.tickCount + (ph >= 3 ? 360 : 520) + this.random.nextInt(120);
         this.collapseAt = this.tickCount;
         this.falls.clear();
         this.falls.add(ground(level, target.position()));

         for(int k = 0; k < 5; ++k) {
            double a = (double)k * Math.PI * 2.0D / 5.0D + this.random.nextDouble();
            double r = 3.0D + this.random.nextDouble() * 4.0D;
            this.falls.add(ground(level, target.position().add(Math.cos(a) * r, 0.0D, Math.sin(a) * r)));
         }

         Area.shake(level, this.position(), 0.9F, 30.0F, 30);
         this.playSound(SoundEvents.GRAVEL_BREAK, 5.0F, 0.4F);
         this.playSound((SoundEvent)BeastSounds.MAW_ROAR.get(), 4.0F, 0.6F);
      }

      if (this.collapseAt >= 0) {
         int t = this.tickCount - this.collapseAt;

         for(Vec3 at : this.falls) {
            int top = roof(level, at);
            if (t < 40) {
               if (t % 3 == 0) {
                  level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), at.x, (double)top - 0.2D, at.z, 3, 0.7D, 0.0D, 0.7D, 0.0D);
                  level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.0F), at.x, at.y + 0.1D, at.z, 2, 0.8D, 0.02D, 0.8D, 0.01D);
               }
            } else if (t < 52 && t % 3 == 0) {
               for(int i = 0; i < 2; ++i) {
                  BlockPos from = BlockPos.containing(at.x + (double)this.random.nextInt(3) - 1.0D, (double)(top - 1), at.z + (double)this.random.nextInt(3) - 1.0D);
                  if (level.getBlockState(from).isAir()) {
                     FallingBlockEntity fb = FallingBlockEntity.fall(level, from, Blocks.SAND.defaultBlockState());
                     fb.setHurtsEntities(2.5F, 30);
                     fb.disableDrop();
                     this.falling.add(fb);
                  }
               }

               if (t == 42) {
                  level.playSound((Player)null, BlockPos.containing(at), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 3.0F, 0.5F);
               }
            }
         }

         if (t >= 52) {
            this.collapseAt = -1;
         }
      }

      Iterator it = this.falling.iterator();

      while(it.hasNext()) {
         FallingBlockEntity fb = (FallingBlockEntity)it.next();
         if (fb.isRemoved()) {
            it.remove();
            BlockPos p = fb.blockPosition();
            if (level.getBlockState(p).is(Blocks.SAND)) {
               this.fallen.add(new long[]{p.asLong(), (long)(this.tickCount + 300 + this.random.nextInt(100))});
            }
         }
      }

      it = this.fallen.iterator();

      while(it.hasNext()) {
         long[] f = (long[])it.next();
         if ((long)this.tickCount >= f[1]) {
            it.remove();
            BlockPos p = BlockPos.of(f[0]);
            if (level.getBlockState(p).is(Blocks.SAND) && level.getBlockState(p.above()).isAir()) {
               level.removeBlock(p, false);
               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.0F), (double)p.getX() + 0.5D, (double)p.getY() + 0.3D, (double)p.getZ() + 0.5D, 6, 0.4D, 0.1D, 0.4D, 0.01D);
            }
         }
      }

   }

   private static int roof(ServerLevel level, Vec3 at) {
      BlockPos.MutableBlockPos p = BlockPos.containing(at).mutable();
      int y0 = p.getY();

      for(int y = y0 + 3; y < y0 + 14; ++y) {
         if (!level.getBlockState(p.setY(y)).isAir()) {
            return y;
         }
      }

      return y0 + 14;
   }

   public void answer(Player p, int choice) {
      this.voice.answer(p, choice);
   }

   public void spare(Player p, int ticks) {
      this.spared.put(p.getUUID(), this.tickCount + ticks);
   }

   private boolean spared(Player p) {
      Integer until = (Integer)this.spared.get(p.getUUID());
      return until != null && until > this.tickCount;
   }

   public float[] portrait() {
      return new float[]{4.5F, this.underground() ? 0.5F : 6.5F};
   }

   public SandMaw(EntityType type, Level level) {
      super(type, level);

      for(int k = 0; k < 11; ++k) {
         this.rings[k] = (new BeastPart(this, RING_PX[k] / 16.0F, 0.9F, 1.0F)).on("seg" + k, 0.0F, -4.3F, 0.0F);
      }

      this.parts[0] = this.headPart;
      System.arraycopy(this.rings, 0, this.parts, 1, 11);
      this.lastHeave = new BlockPos[3];
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPersistenceRequired();
      this.xpReward = 300;
      this.setId(ENTITY_COUNTER.getAndAdd(8) + 1);
   }

   public static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.ARMOR, 4.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.ATTACK_DAMAGE, 12.0D);
   }

   protected void defineSynchedData() {
      SyncBuilder b = new SyncBuilder(this.entityData);
      super.defineSynchedData();
      b.define(STATE, 0);
      b.define(PHASE, 1);
      b.define(POSE_T, -1.0F);
      b.define(HUNT, false);
      b.define(WOUNDS, new CompoundTag());
   }

   public CompoundTag wounds() {
      return (CompoundTag)this.entityData.get(WOUNDS);
   }

   public int woundStyle() {
      return 0;
   }

   public void showcase() {
      this.entityData.set(STATE, 2);
      this.entityData.set(POSE_T, 20.0F);
      this.refreshDimensions();
   }

   public int state() {
      return this.entityData.get(STATE);
   }

   public int phase() {
      return this.entityData.get(PHASE);
   }

   public float time(float pt) {
      float held = this.entityData.get(POSE_T);
      return held >= 0.0F ? held : (float)(this.tickCount - this.stateStart) + pt;
   }

   private void go(int s) {
      if (this.getTags().contains("debug")) {
         Beasts.LOG.info("sand maw: state {} -> {} at {} (phase {}, hp {})", new Object[]{this.state(), s, this.blockPosition(), this.phase(), this.getHealth()});
      }

      this.entityData.set(STATE, s);
      this.stateStart = this.tickCount;
      this.refreshDimensions();
   }

   public void onSyncedDataUpdated(EntityDataAccessor key) {
      super.onSyncedDataUpdated(key);
      if (STATE.equals(key)) {
         this.stateStart = this.tickCount;
         this.refreshDimensions();
      }

   }

   public boolean hunting() {
      return this.entityData.get(HUNT);
   }

   public boolean underground() {
      int s = this.state();
      return s == 0 || s == 1 && this.tickCount - this.stateStart < 30;
   }

   public EntityDimensions getDimensions(Pose pose) {
      return this.underground() ? EntityDimensions.scalable(2.4F, 0.4F) : super.getDimensions(pose);
   }

   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(8.0D, 9.0D, 8.0D);
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return !this.underground();
   }

   protected void doPush(Entity e) {
   }

   public boolean causeFallDamage(float d, float m, DamageSource s) {
      return false;
   }

   public boolean hurt(DamageSource src, float amount) {
      this.voice.struck(src);
      if (this.underground() && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      } else {
         if (this.phase() >= 3) {
            amount *= 1.25F;
         }

         if (this.state() == 8) {
            amount *= 1.5F;
         }

         if (this.state() == 9) {
            this.gutHurt += amount;
         }

         boolean ranged = src.getDirectEntity() instanceof Projectile;
         if (ranged && this.state() != 8 && this.state() != 9) {
            if (this.level() instanceof ServerLevel l) {
               amount *= this.phase() >= 3 ? 0.5F : 0.3F;
               Vec3 at = src.getDirectEntity().position();
               BeastFx.burst(l, BeastFx.SPARK, 16769184, 0.8F, at, 6, 0.2D, 0.15D, 0.1D);
               l.playSound((Player)null, BlockPos.containing(at), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 1.5F);
               Entity var7 = src.getEntity();
               if (var7 instanceof Player) {
                  Player p = (Player)var7;
                  if (p.distanceToSqr(this) > 81.0D && ++this.pestered >= 3) {
                     this.pestered = 0;
                     this.hunter = p.getUUID();
                     this.hunterUntil = this.tickCount + 400;
                     if (this.state() == 2 || this.state() == 6) {
                        this.go(5);
                     }
                  }
               }
            }
         }

         boolean hit = super.hurt(src, amount);
         if (hit) {
            WoundLog.record(this, WOUNDS, src, amount);
         }

         if (hit && !ranged) {
            Level var11 = this.level();
            if (var11 instanceof ServerLevel) {
               ServerLevel l = (ServerLevel)var11;
               if (this.state() == 2 || this.state() == 6 || this.state() == 7) {
                  if (this.tickCount - this.poiseAt > 100) {
                     this.poise = 0.0F;
                     this.poiseAt = this.tickCount;
                  }

                  this.poise += amount;
                  if (this.poise > this.getMaxHealth() * 0.1F && this.tickCount > this.poiseCooldown) {
                     this.poise = 0.0F;
                     this.poiseCooldown = this.tickCount + 500;
                     this.stuck(l);
                  }
               }
            }
         }

         return hit;
      }
   }

   public boolean isMultipartEntity() {
      return true;
   }

   public PartEntity[] getParts() {
      return this.parts;
   }

   public void setId(int id) {
      super.setId(id);

      for(int i = 0; i < this.parts.length; ++i) {
         if (this.parts[i] != null) {
            this.parts[i].setId(id + i + 1);
         }
      }

   }

   public boolean isPickable() {
      return false;
   }

   public boolean partsPickable() {
      return !this.underground();
   }

   public boolean isInvulnerableTo(DamageSource src) {
      return Beast.stuckHurt(src) || super.isInvulnerableTo(src);
   }

   public boolean hurtPart(BeastPart part, DamageSource src, float amount) {
      return this.hurt(src, amount * part.weight);
   }

   private void placeParts() {
      double top = (double)this.getBbHeight();
      float[] bend = new float[11];
      float t = this.time(0.0F);
      if (this.state() == 2) {
         bend = BEND_REAR;
      } else if (this.state() == 3) {
         if (t < 22.0F) {
            lerp(bend, BEND_REAR, BEND_BACK, t / 22.0F);
         } else if (t < 30.0F) {
            float p = (t - 22.0F) / 8.0F;
            lerp(bend, BEND_BACK, BEND_DOWN, p * p * 1.08F);
         } else {
            lerp(bend, BEND_DOWN, BEND_REAR, Math.min(1.0F, (t - 30.0F) / 14.0F));
         }
      }

      Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
      Vec3 base = this.position().add(0.0D, top - 0.6D - 6.6D - 0.33D, 0.0D);
      Vec3 at = base;
      double a = 0.0D;

      for(int k = 0; k < 11; ++k) {
         a += (double)(bend[k] * ((float)Math.PI / 180F));
         Vec3 dir = fwd.scale(Math.sin(a)).add(0.0D, Math.cos(a), 0.0D);
         this.rings[k].centre(at.add(dir.scale(0.27D)));
         at = at.add(dir.scale(0.6D));
      }

      this.headPart.centre(at.add(fwd.scale(Math.sin(a)).add(0.0D, Math.cos(a), 0.0D).scale(0.27D)));
   }

   private void collar(ServerLevel level, int n) {
      for(int i = 0; i < n; ++i) {
         double a = this.random.nextDouble() * Math.PI * 2.0D;
         double r = 1.15D + this.random.nextDouble() * 0.3D;
         level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.1F), this.getX() + Math.cos(a) * r, this.getY() + 0.1D, this.getZ() + Math.sin(a) * r, 1, 0.05D, 0.05D, 0.05D, 0.06D);
      }

   }

   private static void lerp(float[] out, float[] a, float[] b, float t) {
      for(int k = 0; k < out.length; ++k) {
         out[k] = a[k] + (b[k] - a[k]) * t;
      }

   }

   protected void customServerAiStep() {
      ServerLevel level = (ServerLevel)this.level();
      this.placeParts();
      if (!this.underground()) {
         WoundLog.bleed(level, this, this.wounds(), ((Glow.Type)BeastFx.MAGMA.get()).of(8006170, 0.7F));
      }

      Player target = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 56.0D, (p) -> {
         if (p instanceof Player pl) {
            if (!pl.isCreative() && !pl.isSpectator() && pl.isAlive() && !this.spared(pl) && this.inArena(level, pl)) {
               return true;
            }
         }

         return false;
      });
      if (this.hunter != null) {
         Player h = level.getPlayerByUUID(this.hunter);
         if (h != null && this.tickCount <= this.hunterUntil && !h.isCreative() && !h.isSpectator() && h.isAlive() && !(h.distanceToSqr(this) > 3136.0D)) {
            target = h;
         } else {
            this.hunter = null;
         }
      }

      if (!this.flying.isEmpty()) {
         Hurled.tickAll(level, this.flying);
      }

      this.unstuck.tick(level, this, target, false);
      if (this.entityData.get(HUNT) != (target != null)) {
         this.entityData.set(HUNT, target != null);
      }

      int t = this.tickCount - this.stateStart;
      int ph = this.phase();
      if (this.ledgered && this.tickCount % 100 == 0 && !Beasts.Ledger.claim(level, "sand_maw", this.getUUID())) {
         this.discard();
      } else {
         if (target != null && this.tickCount % 100 == 0) {
            this.party(level);
         }

         float frac = this.getHealth() / this.getMaxHealth();
         int want = frac < 0.33333334F ? 3 : (frac < 0.6666667F ? 2 : 1);
         if (want > ph) {
            this.entityData.set(PHASE, want);
            this.playSound((SoundEvent)BeastSounds.MAW_ROAR.get(), 5.0F, 1.0F);
            Area.shake(level, this.position(), 0.8F, 20.0F, 30);
            if (!this.underground()) {
               this.go(5);
            }

         } else {
            this.voice.look(level);
            if (target == null) {
               if (++this.lonely > 2400) {
                  this.lonely = 0;
                  if (Beasts.Ledger.den(level, "sand_maw") == null) {
                     Beasts.Ledger.gone(level, "sand_maw");
                     this.discard();
                     return;
                  }

                  Beasts.homeward(this, level, "sand_maw");
               }

               BlockPos den = Beasts.Ledger.den(level, "sand_maw");
               if (this.state() == 0) {
                  this.swim(level, den != null && this.horizontalDistanceTo(Vec3.atBottomCenterOf(den)) > 8.0D ? Vec3.atBottomCenterOf(den) : null);
               } else if (this.state() == 2) {
                  this.go(5);
               }

               this.stepState(level, (Player)null, t, ph);
            } else if (this.voice.parley > 0) {
               this.voice.waitForAnswer();
               this.setDeltaMovement(Vec3.ZERO);
            } else {
               this.lonely = 0;
               this.quicksand(level, target, ph);
               this.collapse(level, target, ph);
               this.stepState(level, target, t, ph);
            }
         }
      }
   }

   private void stepState(ServerLevel level, @Nullable Player target, int t, int ph) {
      switch (this.state()) {
         case 0:
            if (target == null) {
               return;
            }

            boolean archer = target.getUUID().equals(this.hunter);
            this.swim(level, target.position());
            if (archer) {
               this.swim(level, target.position());
            }

            ++this.swim;
            boolean onRock = target.onGround() && !sandy(level.getBlockState(target.getOnPos()));
            if (onRock && (this.horizontalDistanceTo(target.position()) < 9.0D || this.swim > 80)) {
               Vec3 beside = this.sandNear(level, target.position(), this.position());
               if (beside != null) {
                  this.spot = beside;
                  this.setPos(this.spot);
                  Area.circle(this.spot, 3.2F).show(level, 30, 14725216);
                  this.go(1);
                  this.swim = 0;
                  return;
               }
            }

            if (!onRock && (this.horizontalDistanceTo(target.position()) < 2.5D || this.swim > (archer ? 70 : 140))) {
               if (archer) {
                  this.hunter = null;
               }

               this.spot = ground(level, target.position());
               this.setPos(this.spot);
               Area.circle(this.spot, 3.2F).show(level, 30, 14725216);
               this.go(1);
               this.swim = 0;
            }
            break;
         case 1:
            if (t < 30) {
               if (t % 6 == 0) {
                  Area.shake(level, this.position(), 0.35F, 10.0F, 8);
               }

               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.getX(), this.getY() + 0.2D, this.getZ(), 8, 1.6D, 0.1D, 1.6D, 0.15D);
            } else if (t == 30) {
               this.breach(level, ph);
               if (ph >= 2 && this.swallow(level)) {
                  return;
               }
            } else if (t < 44) {
               this.collar(level, 6);
            } else if (t >= 44) {
               this.blows = 0;
               boolean vortex = target != null && this.random.nextFloat() < (ph >= 2 ? 0.4F : 0.25F);
               this.go(vortex ? 4 : 2);
            }
            break;
         case 2:
            if (target != null) {
               this.face(target.position());
            }

            if (t < (ph >= 3 ? 8 : 16)) {
               return;
            }

            if (target != null && this.blows < 2 + ph / 2 && !(this.horizontalDistanceTo(target.position()) > 16.0D)) {
               if (this.horizontalDistanceTo(target.position()) < 5.0D) {
                  Area.ring(this.position(), 1.5F, 5.5F).show(level, 16, 16738864);
                  this.go(7);
               } else if (this.horizontalDistanceTo(target.position()) > 9.0D && this.random.nextBoolean()) {
                  this.face(target.position());
                  this.blasts.clear();

                  for(int i = 0; i < 2 + ph; ++i) {
                     this.blasts.add(ground(level, i == 0 ? target.position() : target.position().add(this.random.nextGaussian() * 3.0D, 0.0D, this.random.nextGaussian() * 3.0D)));
                  }

                  for(Vec3 b : this.blasts) {
                     Area.circle(b, 2.2F).show(level, 34, 14725216);
                  }

                  this.go(6);
               } else {
                  this.spot = this.strikeSpot(level, target.position());
                  this.face(this.spot);
                  Area.circle(this.spot, 3.0F).show(level, 22, 16738864);
                  this.go(3);
               }
            } else {
               this.go(5);
            }
            break;
         case 3:
            if (this.spot != null) {
               this.face(this.spot);
            }

            if (t == 30 && this.spot != null) {
               this.missed = !this.hit(level, Area.circle(this.spot, 3.0F), (float)(14 + 4 * ph), 0.6D, 1.1D);
               Area.shake(level, this.spot, 0.9F, 14.0F, 14);
               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.spot.x, this.spot.y + 0.3D, this.spot.z, 120, 2.0D, 0.4D, 2.0D, 0.3D);
               level.playSound((Player)null, BlockPos.containing(this.spot), (SoundEvent)BeastSounds.MAW_SLAM.get(), SoundSource.HOSTILE, 3.0F, 1.0F);
               ++this.blows;
            } else if (t >= 44) {
               if (this.missed) {
                  level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.getX(), this.getY() + 1.0D, this.getZ(), 60, 2.5D, 0.8D, 2.5D, 0.25D);
                  this.playSound((SoundEvent)BeastSounds.MAW_THRASH.get(), 3.0F, 0.8F);
               }

               this.go(2);
            }
            break;
         case 4:
            if (t == 0) {
               Area.circle(this.position(), 2.6F).show(level, 20, 16738864);
            }

            for(Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(13.0D, 4.0D, 13.0D))) {
               if (!p.isCreative() && !p.isSpectator()) {
                  Vec3 d = this.position().subtract(p.position()).multiply(1.0D, 0.0D, 1.0D);
                  double len = d.length();
                  if (len > 0.5D) {
                     p.push(d.x / len * 0.075D, 0.0D, d.z / len * 0.075D);
                     p.hurtMarked = true;
                  }

                  if (len < 2.8D && t % 20 == 0 && t > 20) {
                     p.hurt(this.damageSources().mobAttack(this), (float)(2 + ph));
                  }
               }
            }

            double a = (double)t * 0.35D;

            for(int i = 0; i < 6; ++i) {
               double r = 3.0D + ((double)i + (double)t * 0.2D) % 9.0D;
               double b = a + (double)i * 1.05D;
               level.sendParticles(((Glow.Type)BeastFx.DUST.get()).of(14205072, 2.2F), this.getX() + Math.cos(b) * r, this.getY() + 0.3D, this.getZ() + Math.sin(b) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            if (t % 60 == 0) {
               this.playSound((SoundEvent)BeastSounds.MAW_SUCK.get(), 4.0F, 1.0F);
            }

            if (t >= 80) {
               this.go(5);
            }
            break;
         case 5:
            if (t == 0) {
               this.playSound((SoundEvent)BeastSounds.MAW_BURROW.get(), 4.0F, 1.0F);
               Area.shake(level, this.position(), 0.3F, 8.0F, 8);
            }

            this.collar(level, 10);
            if (t >= 16) {
               this.go(0);
            }
            break;
         case 6:
            Vec3 mouth = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(2.0D)).add(0.0D, 6.5D, 0.0D);
            if (t == 14) {
               this.playSound((SoundEvent)BeastSounds.MAW_SPIT.get(), 4.0F, 1.0F);
               BlockState sand = this.sandHere(level);

               for(Vec3 b : this.blasts) {
                  Hurled h = Hurled.toss(level, this, sand, mouth, b, 20, 5.0D, 7.0F + 2.5F * (float)ph, 1.4F, 14725216);
                  if (h != null) {
                     this.flying.add(h);
                  }
               }

               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), mouth.x, mouth.y, mouth.z, 40, 0.6D, 0.6D, 0.6D, 0.2D);
            }

            if (t >= 14 && t < 34 && t % 2 == 0) {
               for(Vec3 b : this.blasts) {
                  double k = (double)(t - 14) / 20.0D;
                  Vec3 p = mouth.lerp(b, k).add(0.0D, Math.sin(k * Math.PI) * 5.0D, 0.0D);
                  level.sendParticles(((Glow.Type)BeastFx.DUST.get()).of(14205072, 1.6F), p.x, p.y, p.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
               }
            }

            if (t == 34) {
               for(Vec3 b : this.blasts) {
                  this.hit(level, Area.circle(b, 2.2F), (float)(3 + ph), 0.1D, 0.3D);

                  for(Player p : level.getEntitiesOfClass(Player.class, (new AABB(b, b)).inflate(2.4D, 2.0D, 2.4D))) {
                     p.addEffect(new MobEffectInstance(V.effect(MobEffects.BLINDNESS), 40));
                  }

                  level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), b.x, b.y + 0.4D, b.z, 60, 1.2D, 0.5D, 1.2D, 0.2D);
                  level.playSound((Player)null, BlockPos.containing(b), (SoundEvent)BeastSounds.MAW_SLAM.get(), SoundSource.HOSTILE, 1.5F, 1.4F);
               }

               ++this.blows;
            }

            if (t >= 42) {
               this.go(2);
            }
            break;
         case 7:
            if (t == 16) {
               this.hit(level, Area.ring(this.position(), 1.5F, 5.5F), (float)(12 + 3 * ph), 0.7D, 1.4D);
               this.playSound((SoundEvent)BeastSounds.MAW_THRASH.get(), 4.0F, 1.0F);
               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.getX(), this.getY() + 0.5D, this.getZ(), 120, 3.5D, 0.4D, 3.5D, 0.3D);
               ++this.blows;
            }

            if (t >= 32) {
               this.go(2);
            }
            break;
         case 8:
            if (t % 8 == 0) {
               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.2F), this.getX(), this.getY() + 0.4D, this.getZ(), 18, 1.6D, 0.3D, 1.6D, 0.12D);
            }

            if (t % 3 == 0) {
               double a3 = (double)this.tickCount * 0.35D;
               double r = 1.4D;
               BeastFx.one(level, BeastFx.SPARK, 16773296, 1.1F, this.position().add(Math.cos(a3) * r, 3.5D, Math.sin(a3) * r), Vec3.ZERO);
            }

            if (t >= 40) {
               this.blows = 99;
               Area.ring(this.position(), 1.5F, 5.5F).show(level, 1, 16738864);
               this.hit(level, Area.ring(this.position(), 1.5F, 5.5F), (float)(10 + 3 * ph), 0.6D, 1.4D);
               this.playSound((SoundEvent)BeastSounds.MAW_THRASH.get(), 4.0F, 0.9F);
               level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.getX(), this.getY() + 0.5D, this.getZ(), 100, 3.5D, 0.4D, 3.5D, 0.3D);
               this.go(2);
            }
            break;
         case 9:
            if (this.swallowed == null || !this.swallowed.isAlive()) {
               this.swallowed = null;
               this.go(2);
               return;
            }

            Vec3 in = this.safe(level, this.swallowed, new Vec3(this.getX(), this.getY() + 4.5D, this.getZ()));
            this.swallowed.teleportTo(in.x, in.y, in.z);
            this.swallowed.setDeltaMovement(Vec3.ZERO);
            this.swallowed.addEffect(new MobEffectInstance(V.effect(MobEffects.DARKNESS), 40, 0, true, false));
            if (t % 15 == 0) {
               this.swallowed.hurt(this.damageSources().mobAttack(this), (float)(3 + ph));
               this.playSound((SoundEvent)BeastSounds.MAW_THRASH.get(), 3.0F, 0.6F);
            }

            if (t >= 60 || this.gutHurt > 14.0F) {
               this.spit(level);
               this.go(this.gutHurt > 14.0F ? 8 : 2);
            }
            break;
         default:
            this.go(0);
      }

   }

   private boolean inArena(ServerLevel level, Player p) {
      BlockPos den = Beasts.Ledger.den(level, "sand_maw");
      if (den != null && this.distanceToSqr(Vec3.atBottomCenterOf(den)) < 2304.0D) {
         double dx = p.getX() - (double)den.getX() - 0.5D;
         double dz = p.getZ() - (double)den.getZ() - 0.5D;
         return dx * dx + dz * dz < 484.0D && p.getY() > (double)(den.getY() - 3) && p.getY() < (double)(den.getY() + 14);
      } else {
         return Math.abs(p.getY() - this.getY()) < 10.0D;
      }
   }

   private void swim(ServerLevel level, @Nullable Vec3 to) {
      Vec3 dir = to == null ? Vec3.directionFromRotation(0.0F, this.getYRot() + 3.0F) : to.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
      if (dir.lengthSqr() > 1.0E-4D) {
         dir = dir.normalize();
         double speed = (to == null ? 0.08D : 0.3D) + 0.06D * (double)this.phase();
         Vec3 next = ground(level, this.position().add(dir.scale(speed)));
         this.setPos(next);
         this.face(next.add(dir));
      }

      if (this.tickCount % 2 == 0) {
         Vec3 f = Vec3.directionFromRotation(0.0F, this.getYRot());
         Vec3 side = new Vec3(-f.z, 0.0D, f.x);

         for(int w = -1; w <= 1; ++w) {
            BlockPos q = Craft.surface(level, this.position().add(side.scale((double)w * 0.9D)).add(0.0D, 0.3D, 0.0D));
            if (q != null && !q.equals(this.lastHeave[w + 1])) {
               this.lastHeave[w + 1] = q;
               BlockState g = level.getBlockState(q);
               Craft.heave(level, q, g, w == 0 ? 0.5D : 0.3D, 8.0F, 2, 2, 5);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, g), (double)q.getX() + 0.5D, (double)q.getY() + 1.05D, (double)q.getZ() + 0.5D, 2, 0.3D, 0.05D, 0.3D, 0.1D);
            }
         }
      }

      if (this.tickCount % 12 == 0) {
         level.playSound((Player)null, this.blockPosition(), (SoundEvent)BeastSounds.MAW_BURROW.get(), SoundSource.HOSTILE, 1.5F, 1.0F);
      }

   }

   private boolean swallow(ServerLevel level) {
      for(Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(2.5D, 3.0D, 2.5D))) {
         if (!p.isCreative() && !p.isSpectator() && p.distanceToSqr(this.getX(), p.getY(), this.getZ()) < 4.840000000000001D) {
            this.swallowed = p;
            this.gutHurt = 0.0F;
            this.playSound((SoundEvent)BeastSounds.MAW_SUCK.get(), 5.0F, 0.8F);
            this.go(9);
            return true;
         }
      }

      return false;
   }

   private void spit(ServerLevel level) {
      if (this.swallowed != null) {
         Vec3 out = Vec3.directionFromRotation(0.0F, this.getYRot());
         Vec3 at = this.safe(level, this.swallowed, new Vec3(this.getX() + out.x * 2.0D, this.getY() + 6.5D, this.getZ() + out.z * 2.0D));
         this.swallowed.teleportTo(at.x, at.y, at.z);
         this.swallowed.setDeltaMovement(out.x * 0.9D, 0.38D, out.z * 0.9D);
         this.swallowed.hurtMarked = true;
         this.swallowed.removeEffect(V.effect(MobEffects.DARKNESS));
         level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.swallowed.getX(), this.swallowed.getY(), this.swallowed.getZ(), 80, 1.0D, 1.0D, 1.0D, 0.3D);
         this.playSound((SoundEvent)BeastSounds.MAW_SPIT.get(), 5.0F, 0.7F);
      }

      this.swallowed = null;
   }

   private Vec3 safe(ServerLevel level, Player p, Vec3 want) {
      for(int ring = 0; ring <= 4; ++ring) {
         for(int k = 0; k < (ring == 0 ? 1 : 8); ++k) {
            double a = (double)k * Math.PI / 4.0D;
            double r = (double)ring * 1.2D;

            for(double dy = 0.0D; dy <= Math.max(0.0D, want.y - this.getY()); dy += 0.5D) {
               Vec3 c = new Vec3(want.x + Math.cos(a) * r, want.y - dy, want.z + Math.sin(a) * r);
               if (level.noCollision(p, p.getDimensions(p.getPose()).makeBoundingBox(c).inflate(0.1D))) {
                  return c;
               }
            }
         }
      }

      return this.position().add(0.0D, 1.0D, 0.0D);
   }

   private void breach(ServerLevel level, int ph) {
      this.hit(level, Area.circle(this.position(), 3.2F), (float)(12 + 4 * ph), 0.9D, 1.2D);
      Area.shake(level, this.position(), 1.0F, 18.0F, 20);

      for(int k = 0; k < 9 + 2 * ph; ++k) {
         double ang = (double)k * Math.PI * 2.0D / (double)(9 + 2 * ph) + this.random.nextDouble() * 0.3D;
         double r = 3.6D + this.random.nextDouble() * 1.2D;
         BlockPos q = BlockPos.containing(ground(level, this.position().add(Math.cos(ang) * r, 0.0D, Math.sin(ang) * r)));
         ColossusIce.stabFor(level, q, 1 + this.random.nextInt(2 + ph / 2), (Block)ColossusIce.SAND_SPIKE.get(), 60 + this.random.nextInt(30));
      }

      BeastFx.burst(level, BeastFx.CHUNK, 3, 1.8F, this.position().add(0.0D, 1.0D, 0.0D), 14, 2.2D, 0.3D, 0.6D);
      this.playSound((SoundEvent)BeastSounds.MAW_ROAR.get(), 5.0F, 1.1F);
      level.playSound((Player)null, this.blockPosition(), (SoundEvent)BeastSounds.MAW_BREACH.get(), SoundSource.HOSTILE, 4.0F, 1.0F);
      level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.getX(), this.getY() + 1.0D, this.getZ(), 200, 2.2D, 1.2D, 2.2D, 0.4D);
      BlockState sand = this.sandHere(level);
      int n = 6 + 2 * ph;

      for(int k = 0; k < n; ++k) {
         double a = (double)k * Math.PI * 2.0D / (double)n + this.random.nextGaussian() * 0.25D;
         double r = 4.5D + this.random.nextDouble() * 4.5D;
         Vec3 to = ground(level, this.position().add(Math.cos(a) * r, 0.0D, Math.sin(a) * r));
         Hurled h = Hurled.toss(level, this, this.random.nextInt(4) == 0 ? Blocks.SANDSTONE.defaultBlockState() : sand, this.position().add(Math.cos(a) * 1.2D, 1.5D, Math.sin(a) * 1.2D), to, 24 + this.random.nextInt(10), 5.0D + this.random.nextDouble() * 3.0D, 5.0F + 1.5F * (float)ph, 1.0F, 14725216);
         if (h != null) {
            this.flying.add(h);
         }
      }

   }

   private BlockState sandHere(ServerLevel level) {
      for(int dy = 0; dy < 4; ++dy) {
         BlockState s = level.getBlockState(this.blockPosition().below(dy));
         if (s.is(Blocks.RED_SAND) || s.is(Blocks.RED_SANDSTONE)) {
            return Blocks.RED_SAND.defaultBlockState();
         }

         if (s.is(BlockTags.SAND)) {
            return s;
         }
      }

      return Blocks.SAND.defaultBlockState();
   }

   public boolean killedEntity(ServerLevel level, LivingEntity e) {
      return super.killedEntity(level, e);
   }

   private static boolean sandy(BlockState s) {
      return s.is(BlockTags.SAND) || s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE) || s.is(Blocks.GRAVEL) || s.is(Blocks.SUSPICIOUS_SAND) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT);
   }

   @Nullable
   private Vec3 sandNear(ServerLevel level, Vec3 at, Vec3 from) {
      Vec3 back = from.subtract(at).multiply(1.0D, 0.0D, 1.0D);
      back = back.lengthSqr() < 0.001D ? new Vec3(1.0D, 0.0D, 0.0D) : back.normalize();

      for(int r = 3; r <= 9; ++r) {
         for(int k = 0; k < 12; ++k) {
            Vec3 q = ground(level, at.add(back.yRot((float)((double)((k % 2 == 0 ? 1 : -1) * (k / 2)) * 0.3D)).scale((double)r)));
            if (sandy(level.getBlockState(BlockPos.containing(q).below()))) {
               return q;
            }
         }
      }

      return null;
   }

   private void stuck(ServerLevel level) {
      this.playSound((SoundEvent)BeastSounds.MAW_ROAR.get(), 4.0F, 1.4F);
      level.sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.3F), this.getX(), this.getY() + 0.5D, this.getZ(), 60, 2.5D, 0.5D, 2.5D, 0.15D);
      this.go(8);
   }

   private boolean hit(ServerLevel level, Area area, float dmg, double up, double out) {
      boolean any = false;

      for(LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, (new AABB(area.at(), area.at())).inflate(5.0D, 4.0D, 5.0D))) {
         if (e != this && area.contains(e)) {
            if (e instanceof Player) {
               Player p = (Player)e;
               if (p.isCreative() || p.isSpectator()) {
                  continue;
               }
            }

            any = true;
            e.hurt(this.damageSources().mobAttack(this), dmg);
            Vec3 d = e.position().subtract(area.at()).multiply(1.0D, 0.0D, 1.0D);
            d = d.lengthSqr() < 0.001D ? new Vec3(1.0D, 0.0D, 0.0D) : d.normalize();
            e.push(d.x * out, e.onGround() ? Math.min(up, 0.38D) : 0.0D, d.z * out);
            e.hurtMarked = true;
         }
      }

      return any;
   }

   private void party(ServerLevel level) {
      int n = level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0D), (p) -> !p.isSpectator() && !p.isCreative()).size();
      if (n > this.party) {
         float frac = this.getHealth() / this.getMaxHealth();
         AttributeInstance attr = this.getAttribute(Attributes.MAX_HEALTH);
         if (attr != null) {
            ResourceLocation id = new ResourceLocation("opus", "party");
            attr.removeModifier(V.uuid(id));
            attr.addPermanentModifier(V.modifier(id, 0.5D * (double)(n - 1), Operation.MULTIPLY_BASE));
            this.setHealth(frac * this.getMaxHealth());
            this.party = n;
         }
      }
   }

   private Vec3 strikeSpot(ServerLevel level, Vec3 at) {
      Vec3 d = at.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
      double len = Mth.clamp(d.length(), 4.0D, 9.0D);
      Vec3 p = d.lengthSqr() < 0.001D ? this.position().add(0.0D, 0.0D, 6.0D) : this.position().add(d.normalize().scale(len));
      return ground(level, p);
   }

   private void face(Vec3 at) {
      float yaw = (float)(Mth.atan2(at.z - this.getZ(), at.x - this.getX()) * (double)(180F / (float)Math.PI)) - 90.0F;
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   private double horizontalDistanceTo(Vec3 p) {
      return Math.sqrt(Mth.square(p.x - this.getX()) + Mth.square(p.z - this.getZ()));
   }

   private static Vec3 ground(ServerLevel level, Vec3 p) {
      BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
      int x = Mth.floor(p.x);
      int z = Mth.floor(p.z);
      int y0 = Mth.floor(p.y);

      for(int y = y0 + 3; y >= y0 - 12; --y) {
         m.set(x, y, z);
         if (level.getBlockState(m).isSolid() && !level.getBlockState(m.move(0, 1, 0)).isSolid() && !level.getBlockState(m.move(0, 1, 0)).isSolid()) {
            return new Vec3(p.x, (double)(y + 1), p.z);
         }
      }

      BlockPos top = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(p));
      return top.getY() <= level.getMinBuildHeight() ? new Vec3(p.x, p.y, p.z) : new Vec3(p.x, (double)top.getY(), p.z);
   }

   public void stopSeenByPlayer(ServerPlayer p) {
      super.stopSeenByPlayer(p);
      this.bar.removePlayer(p);
   }

   public void tick() {
      this.setDeltaMovement(Vec3.ZERO);
      super.tick();
      this.yBodyRot = this.yBodyRotO = this.getYRot();
      this.yHeadRot = this.yHeadRotO = this.getYRot();
      if (!this.level().isClientSide) {
         this.bar.setProgress(this.getHealth() / this.getMaxHealth());
         float f = this.getHealth() / this.getMaxHealth();
         if (!this.underground() && this.isAlive() && f < 0.6666667F && this.tickCount % (f < 0.33333334F ? 4 : 12) == 0) {
            ((ServerLevel)this.level()).sendParticles(((Glow.Type)BeastFx.SAND.get()).of(5910038, 1.0F), this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D, this.getY() + 1.0D + this.random.nextDouble() * 5.0D, this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, 2, 0.1D, 0.1D, 0.1D, 0.0D);
         }

         if (this.tickCount % 10 == 0) {
            for(ServerPlayer p : ((ServerLevel)this.level()).players()) {
               boolean in = this.hunting() && this.isAlive() && !p.isSpectator() && this.inArena((ServerLevel)this.level(), p) && p.distanceToSqr(this) < 3136.0D;
               if (in && !this.bar.getPlayers().contains(p)) {
                  this.bar.addPlayer(p);
               } else if (!in && this.bar.getPlayers().contains(p)) {
                  this.bar.removePlayer(p);
               }
            }
         }

         if (this.hunting() && this.isAlive()) {
            SlowMo.watch(this);
         }

         if (!this.underground() && this.isAlive() && this.tickCount % 3 == 0) {
            double h = 1.0D + this.random.nextDouble() * (double)(this.getBbHeight() - 1.0F);
            ((ServerLevel)this.level()).sendParticles(((Glow.Type)BeastFx.SAND.get()).of(14204036, 1.1F), this.getX() + (this.random.nextDouble() - 0.5D) * 2.2D, this.getY() + h, this.getZ() + (this.random.nextDouble() - 0.5D) * 2.2D, 3, 0.2D, 0.1D, 0.2D, 0.02D);
         }
      }

   }

   protected void dropCustomDeathLoot(DamageSource src, int looting_, boolean byPlayer) {
      ServerLevel level = (ServerLevel)this.level();
      super.dropCustomDeathLoot(src, looting_, byPlayer);
   }

   public void die(DamageSource src) {
      super.die(src);

      for(Hurled h : this.flying) {
         h.drop();
      }

      this.flying.clear();
      Level var5 = this.level();
      if (var5 instanceof ServerLevel s) {
         if (Beasts.Ledger.counts(s, "sand_maw", this.getUUID(), this.ledgered)) {
            Beasts.Ledger.died(s, "sand_maw");
         }
      }

   }

   protected void tickDeath() {
      BeastFx.death(this, this.deathTime + 1, 50, 15782032);
      if (++this.deathTime >= 50 && !this.level().isClientSide && !this.isRemoved()) {
         BeastCorpse.leave(this, "sand_maw", Beasts.withDisc(List.of(new ItemStack((ItemLike)Beasts.SAND_MAW_TOOTH.get())), Beasts.DISC_SAND_MAW, this.random));
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance d, MobSpawnType why, @Nullable SpawnGroupData data, @org.jetbrains.annotations.Nullable CompoundTag tag_) {
      this.ledgered = why == MobSpawnType.STRUCTURE || why == MobSpawnType.EVENT;
      return super.finalizeSpawn(level, d, why, data, tag_);
   }

   public boolean removeWhenFarAway(double d) {
      return false;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Phase", this.phase());
      tag.putBoolean("Ledgered", this.ledgered);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Phase")) {
         this.entityData.set(PHASE, tag.getInt("Phase"));
      }

      this.ledgered = tag.getBoolean("Ledgered");
      if (tag.contains("State")) {
         this.entityData.set(STATE, tag.getInt("State"));
      }

      if (tag.contains("PoseT")) {
         this.entityData.set(POSE_T, tag.getFloat("PoseT"));
      }

      if (this.hasCustomName()) {
         this.bar.setName(this.getDisplayName());
      }

   }

   protected SoundEvent getHurtSound(DamageSource s) {
      return (SoundEvent)BeastSounds.MAW_THRASH.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)BeastSounds.MAW_ROAR.get();
   }

   protected float getSoundVolume() {
      return 3.0F;
   }

   public float getVoicePitch() {
      return 0.5F;
   }
}
