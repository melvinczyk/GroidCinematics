package com.groid.cinematics.added.soulslike.cinder.script;

import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public abstract class CinderScript {
   public static final int IMPACT_DELAY = 2;
   private final List<Object[]> later = new ArrayList();
   private static final TagKey<Block> VOIDS = TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "cinder/voids"));
   private static final TagKey<Block> VOIDS_EXCEPT_LIGHT = TagKey.create(Registries.BLOCK, new ResourceLocation("groidcinematics", "cinder/voids_except_light"));
   private static int lastRandom = Integer.MIN_VALUE;
   private final Entity owner;
   private final CinderScript.ClipTable table;
   private final Map<String, Integer> clipTime = new HashMap();
   private final Set<String> active = new HashSet();
   private Vec3 ctxPos;
   private float ctxYaw;
   private float ctxPitch;
   private int rngIn;
   private int rngIn1;
   private int rngOut;
   private String frameClip;

   public void later(int ticks, Runnable action) {
      this.later.add(new Object[]{ticks, action});
   }

   private void runLater() {
      if (!this.later.isEmpty()) {
         ArrayList<Runnable> due = new ArrayList();
         Iterator<Object[]> it = this.later.iterator();

         while(it.hasNext()) {
            Object[] e = it.next();
            e[0] = (Integer)e[0] - 1;
            if ((Integer)e[0] <= 0) {
               due.add((Runnable)e[1]);
               it.remove();
            }
         }

         for(Runnable r : due) {
            this.resetContext();
            r.run();
         }

         this.resetContext();
      }
   }

   protected CinderScript(Entity owner, CinderScript.ClipTable table) {
      this.owner = owner;
      this.table = table;
   }

   public Entity owner() {
      return this.owner;
   }

   public abstract void fn(String var1);

   public abstract void cue(String var1);

   public abstract void variant(String var1);

   protected abstract void onClipStarted(String var1);

   public abstract void effectRig(String var1);

   public abstract void effectRigAtTarget(String var1);

   public abstract void effectPlayNearest(String var1, String var2);

   public abstract void removeRig();

   public abstract CinderScript.ScoreView global();

   public CinderScript.ScoreView awGlobal() {
      return (o) -> 0;
   }

   public abstract Entity target();

   public abstract boolean hasTarget();

   public abstract void pickRandomTarget(boolean var1);

   public boolean anyWatcher(double dist, int lo, int hi) {
      return false;
   }

   public abstract void jumpMarker(Vec3 var1);

   public abstract void resetHits(double var1);

   public abstract void tpToRandomFighter();

   public void tickClips() {
      this.resetContext();
      this.runLater();

      for(String clip : this.table.tickOrder()) {
         if (this.active.contains(clip)) {
            int[] info = (int[])this.table.clips().get(clip);
            int t = this.clipTime.getOrDefault(clip, 0) + 1;
            this.clipTime.put(clip, t);
            int[] land = (int[])this.table.landings().get(clip);
            if (land != null && t == land[1]) {
               this.later(2, () -> {
                  if (this.active.contains(clip)) {
                     this.runFrame(clip, t);
                  }

               });
            } else {
               this.runFrame(clip, t);
            }

            if (info != null && t >= info[0] && this.active.contains(clip)) {
               switch (info[1]) {
                  case 0:
                     this.clipTime.put(clip, 0);
                     this.active.remove(clip);
                     break;
                  case 1:
                     this.clipTime.put(clip, 0);
                     this.runFrame(clip, 0);
                     break;
                  default:
                     this.active.remove(clip);
               }
            }
         }
      }

   }

   private void runFrame(String clip, int t) {
      String outer = this.frameClip;
      this.frameClip = clip;
      this.resetContext();

      try {
         this.table.frame(this, clip, t);
      } finally {
         this.frameClip = outer;
      }

      this.resetContext();
   }

   public String frameClip() {
      return this.frameClip;
   }

   public void play(String clip) {
      this.clipTime.put(clip, 0);
      this.active.add(clip);
      this.onClipStarted(clip);
      this.runFrame(clip, 0);
   }

   public void pauseClip(String clip) {
      this.active.remove(clip);
   }

   public void resumeClip(String clip) {
      this.active.add(clip);
   }

   public void stopClip(String clip) {
      this.active.remove(clip);
      this.clipTime.put(clip, 0);
   }

   public void pauseAll() {
      this.active.clear();
   }

   public boolean isPlaying(String clip) {
      return this.active.contains(clip);
   }

   public int clipTime(String clip) {
      return this.clipTime.getOrDefault(clip, 0);
   }

   public Set<String> activeClips() {
      return Collections.unmodifiableSet(this.active);
   }

   public void restore(String clip, int time) {
      this.clipTime.put(clip, time);
      this.active.add(clip);
      this.onClipStarted(clip);
   }

   public void resetContext() {
      this.ctxPos = this.owner.position();
      this.ctxYaw = this.owner.getYRot();
      this.ctxPitch = this.owner.getXRot();
   }

   public Vec3 contextPos() {
      return this.ctxPos == null ? this.owner.position() : this.ctxPos;
   }

   public float contextYaw() {
      return this.ctxYaw;
   }

   public float contextPitch() {
      return this.ctxPitch;
   }

   public void at(double x, double y, double z, Runnable body) {
      Vec3 savedPos = this.ctxPos;
      this.ctxPos = local(this.ctxPos, this.ctxYaw, this.ctxPitch, x, y, z);

      try {
         body.run();
      } finally {
         this.ctxPos = savedPos;
      }

   }

   public void atTarget(double x, double y, double z, Runnable body) {
      Entity t = this.target();
      if (t != null) {
         Vec3 savedPos = this.ctxPos;
         float savedYaw = this.ctxYaw;
         float savedPitch = this.ctxPitch;
         this.ctxPos = local(t.position(), t.getYRot(), t.getXRot(), x, y, z);
         this.ctxYaw = t.getYRot();
         this.ctxPitch = t.getXRot();

         try {
            body.run();
         } finally {
            this.ctxPos = savedPos;
            this.ctxYaw = savedYaw;
            this.ctxPitch = savedPitch;
         }

      }
   }

   public static Vec3 local(Vec3 origin, float yaw, float pitch, double left, double up, double forward) {
      float f = Mth.cos((yaw + 90.0F) * ((float)Math.PI / 180F));
      float g = Mth.sin((yaw + 90.0F) * ((float)Math.PI / 180F));
      float h = Mth.cos(-pitch * ((float)Math.PI / 180F));
      float i = Mth.sin(-pitch * ((float)Math.PI / 180F));
      float j = Mth.cos((-pitch + 90.0F) * ((float)Math.PI / 180F));
      float k = Mth.sin((-pitch + 90.0F) * ((float)Math.PI / 180F));
      Vec3 fwd = new Vec3((double)(f * h), (double)i, (double)(g * h));
      Vec3 upv = new Vec3((double)(f * j), (double)k, (double)(g * j));
      Vec3 leftv = fwd.cross(upv).scale(-1.0D);
      return origin.add(fwd.x * forward + upv.x * up + leftv.x * left, fwd.y * forward + upv.y * up + leftv.y * left, fwd.z * forward + upv.z * up + leftv.z * left);
   }

   public int get(String objective) {
      return FightScores.get(this.owner, objective);
   }

   public boolean in(String objective, int lo, int hi) {
      if (!FightScores.has(this.owner, objective)) {
         return false;
      } else {
         int v = this.get(objective);
         return v >= lo && v <= hi;
      }
   }

   public void set(String objective, int value) {
      FightScores.set(this.owner, objective, value);
   }

   public void add(String objective, int delta) {
      FightScores.add(this.owner, objective, delta);
   }

   public void sub(String objective, int delta) {
      FightScores.add(this.owner, objective, -delta);
   }

   public void op(String a, String op, String b) {
      int x = this.get(a);
      int y = this.get(b);
      switch (op) {
         case "=":
            this.set(a, y);
            break;
         case "+=":
            this.set(a, x + y);
            break;
         case "-=":
            this.set(a, x - y);
            break;
         case "*=":
            this.set(a, x * y);
            break;
         case "/=":
            if (y != 0) {
               this.set(a, Math.floorDiv(x, y));
            }
            break;
         case "%=":
            if (y != 0) {
               this.set(a, Math.floorMod(x, y));
            }
            break;
         case "<":
            this.set(a, Math.min(x, y));
            break;
         case ">":
            this.set(a, Math.max(x, y));
            break;
         case "><":
            this.set(a, y);
            this.set(b, x);
      }

   }

   public boolean hasTag(String tag) {
      return this.owner.getTags().contains(tag);
   }

   public void addTag(String tag) {
      this.owner.addTag(tag);
   }

   public void removeTag(String tag) {
      this.owner.removeTag(tag);
   }

   public boolean any(Sel sel) {
      return !sel.find(this).isEmpty();
   }

   public boolean targetWithin(double lo, double hi, boolean survivalOnly) {
      Entity t = this.target();
      if (t != null && t.isAlive()) {
         double d = t.position().distanceTo(this.contextPos());
         if (!(d < lo) && !(d > hi)) {
            if (survivalOnly && t instanceof Player) {
               Player p = (Player)t;
               if (p.isCreative() || p.isSpectator()) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean chance(double p) {
      return this.owner.level().random.nextDouble() < p;
   }

   public void rngArg(String name, int value) {
      if (name.equals("in1")) {
         this.rngIn1 = value;
      } else {
         this.rngIn = value;
      }

   }

   public void rngRange() {
      int lo = this.rngIn;
      int hi = this.rngIn1;
      int v = lo;

      for(int tries = 0; tries < 32; ++tries) {
         v = lo + this.owner.level().random.nextInt(Math.max(1, hi - lo + 1));
         if (v != lastRandom || hi <= lo) {
            break;
         }
      }

      lastRandom = v;
      this.rngOut = v;
   }

   public int rngOut() {
      return this.rngOut;
   }

   public void rngOutAdd(int delta) {
      this.rngOut += delta;
   }

   public void tpLocal(double x, double y, double z) {
      Vec3 p = local(this.owner.position(), this.owner.getYRot(), this.owner.getXRot(), x, y, z);
      this.moveOwner(p, this.owner.getYRot(), this.owner.getXRot());
   }

   public void tpRel(double x, double y, double z) {
      this.moveOwner(this.owner.position().add(x, y, z), this.owner.getYRot(), this.owner.getXRot());
   }

   public void tpTurn(boolean local, double x, double y, double z, double yaw, double pitch, boolean absolutePitch) {
      Vec3 p = local ? local(this.owner.position(), this.owner.getYRot(), this.owner.getXRot(), x, y, z) : this.owner.position().add(x, y, z);
      float newPitch = absolutePitch ? (float)pitch : this.owner.getXRot() + (float)pitch;
      this.moveOwner(p, this.owner.getYRot() + (float)yaw, newPitch);
   }

   protected void moveOwner(Vec3 pos, float yaw, float pitch) {
      this.owner.moveTo(pos.x, pos.y, pos.z, yaw, pitch);
      this.owner.setYHeadRot(yaw);
   }

   public void face(float yaw, float pitch) {
      this.moveOwner(this.owner.position(), yaw, pitch);
   }

   public boolean isVoid(boolean local, double x, double y, double z, String tag) {
      Vec3 base = this.contextPos();
      Vec3 p = local ? local(base, this.ctxYaw, this.ctxPitch, x, y, z) : base.add(x, y, z);
      BlockState state = this.owner.level().getBlockState(BlockPos.containing(p));
      return state.is(tag.equals("voids_except_light") ? VOIDS_EXCEPT_LIGHT : VOIDS);
   }

   private float yawFromTarget(Entity t) {
      return yawTowards(t.position(), this.owner.position());
   }

   private Entity targetWithin50() {
      Entity t = this.target();
      return t != null && t.isAlive() && t.distanceTo(this.owner) <= 50.0F ? t : null;
   }

   public void targetScoreIfVoid(double x, double y, double z, String tag, String objective, int value) {
      Entity t = this.targetWithin50();
      if (t != null) {
         BlockState state = this.owner.level().getBlockState(BlockPos.containing(local(t.position(), this.yawFromTarget(t), 0.0F, x, y, z)));
         if (state.is(tag.equals("voids_except_light") ? VOIDS_EXCEPT_LIGHT : VOIDS)) {
            FightScores.set(t, objective, value);
         }

      }
   }

   public void tpFromTarget(double x, double y, double z) {
      Entity t = this.targetWithin50();
      if (t != null) {
         this.moveOwner(local(t.position(), this.yawFromTarget(t), 0.0F, x, y, z), this.owner.getYRot(), this.owner.getXRot());
         this.teleported();
      }
   }

   protected void teleported() {
   }

   public void faceTargetYaw() {
      Entity t = this.targetWithin50();
      if (t != null) {
         this.face(yawTowards(this.owner.position(), t.getEyePosition()), 0.0F);
      }

   }

   public void jumpMarkerFromTarget(double pitch, double x, double y, double z) {
      Entity t = this.target();
      if (t != null) {
         float yaw = yawTowards(t.position(), this.owner.getEyePosition());
         this.jumpMarker(local(t.position(), yaw, (float)pitch, x, y, z));
      }
   }

   public void jumpMarkerFacingTarget(double pitch, double x, double y, double z) {
      Entity t = this.target();
      if (t != null) {
         float yaw = yawTowards(this.owner.position(), t.getEyePosition());
         this.jumpMarker(local(this.owner.position(), yaw, (float)pitch, x, y, z));
      }
   }

   public void jumpMarkerLocal(double x, double y, double z) {
      this.jumpMarker(local(this.owner.position(), this.owner.getYRot(), this.owner.getXRot(), x, y, z));
   }

   public static float yawTowards(Vec3 from, Vec3 to) {
      return (float)(Mth.atan2(to.z - from.z, to.x - from.x) * (double)(180F / (float)Math.PI)) - 90.0F;
   }

   public static float pitchTowards(Vec3 from, Vec3 to) {
      double dx = to.x - from.x;
      double dz = to.z - from.z;
      return (float)(-(Mth.atan2(to.y - from.y, Math.sqrt(dx * dx + dz * dz)) * (double)(180F / (float)Math.PI)));
   }

   public Vec3 blendedLook(Vec3 targetPoint, Vec3 eyes, double towardsTarget, double currentLook, boolean withPitch) {
      Vec3 pos = this.owner.position();
      float ty = yawTowards(pos, targetPoint);
      float tp = pitchTowards(pos, targetPoint);
      Vec3 p1 = local(pos, ty, tp, 0.0D, 0.0D, towardsTarget);
      Vec3 p2 = local(p1, this.owner.getYRot(), withPitch ? this.owner.getXRot() : this.owner.getXRot(), 0.0D, 0.0D, currentLook);
      return p2.subtract(eyes);
   }

   public void faceBlended(Vec3 targetPoint, double towardsTarget, double currentLook, boolean withPitch) {
      Vec3 eyes = this.owner.getEyePosition();
      Vec3 dir = this.blendedLook(targetPoint, eyes, towardsTarget, currentLook, withPitch);
      float yaw = yawTowards(Vec3.ZERO, dir);
      float pitch = withPitch ? pitchTowards(Vec3.ZERO, dir) : 0.0F;
      this.face(yaw, pitch);
   }

   public static Holder<SoundEvent> soundHolder(String id) {
      SoundEvent registered = ModSounds.get(id);
      if (registered != null) {
         return Holder.direct(registered);
      } else {
         ResourceLocation rl = id.contains(":") ? new ResourceLocation(id) : new ResourceLocation("groidcinematics", id);
         Optional<Holder.Reference<SoundEvent>> vanilla = BuiltInRegistries.SOUND_EVENT.getHolder(ResourceKey.create(Registries.SOUND_EVENT, rl));
         return vanilla.isPresent() ? (Holder)vanilla.get() : Holder.direct(SoundEvent.createVariableRangeEvent(rl));
      }
   }

   private static SoundSource source(String category) {
      for(SoundSource s : SoundSource.values()) {
         if (s.getName().equals(category)) {
            return s;
         }
      }

      return SoundSource.HOSTILE;
   }

   public void sound(String id, String category, double radius, double dy, float volume, float pitch) {
      if (!category.equals("record")) {
         Level p = this.owner.level();
         if (p instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)p;
            Vec3 var17 = this.contextPos().add(0.0D, dy, 0.0D);
            Holder holder = soundHolder(id);
            SoundSource src = source(category);
            long seed = this.owner.level().random.nextLong();

            for(ServerPlayer player : level.players()) {
               if (!(player.position().distanceTo(this.contextPos()) > radius)) {
                  player.connection.send(new ClientboundSoundPacket(holder, src, var17.x, var17.y, var17.z, volume, pitch, seed));
               }
            }

         }
      }
   }

   public void stopSound(String category, String id) {
      if (!category.equals("record")) {
         Level rl = this.owner.level();
         if (rl instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)rl;
            ResourceLocation rl2 = id.isEmpty() ? null : (id.startsWith("slb.") ? new ResourceLocation("groidcinematics", id) : (id.contains(":") ? new ResourceLocation(id) : new ResourceLocation("minecraft", id)));
            SoundSource src = category.isEmpty() ? null : source(category);
            ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(rl2, src);

            for(ServerPlayer player : level.players()) {
               if (player.position().distanceTo(this.contextPos()) <= 250.0D) {
                  player.connection.send(packet);
               }
            }

         }
      }
   }

   public void particle(String kind, boolean local, double x, double y, double z, double dx, double dy, double dz, double speed, int count) {
      Level base = this.owner.level();
      if (base instanceof ServerLevel level) {
         Vec3 var22 = this.contextPos();
         Vec3 p = local ? local(var22, this.ctxYaw, this.ctxPitch, x, y, z) : var22.add(x, y, z);
         ParticleOptions options = particleOf(kind);
         if (options != null) {
            level.sendParticles(options, p.x, p.y, p.z, count, dx, dy, dz, speed);
         }
      }
   }

   private static ParticleOptions particleOf(String kind) {
      if (kind.startsWith("block:")) {
         Block block = (Block)BuiltInRegistries.BLOCK.get(new ResourceLocation("minecraft", kind.substring(6)));
         return new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
      } else if (kind.startsWith("falling_dust:")) {
         Block block = (Block)BuiltInRegistries.BLOCK.get(new ResourceLocation("minecraft", kind.substring(13)));
         return new BlockParticleOption(ParticleTypes.FALLING_DUST, block.defaultBlockState());
      } else if (!kind.startsWith("dust_color_transition:")) {
         SimpleParticleType var10000;
         switch (kind) {
            case "flame":
               var10000 = ParticleTypes.FLAME;
               break;
            case "electric_spark":
               var10000 = ParticleTypes.ELECTRIC_SPARK;
               break;
            case "campfire_cosy_smoke":
               var10000 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
               break;
            case "smoke":
               var10000 = ParticleTypes.SMOKE;
               break;
            case "soul_fire_flame":
               var10000 = ParticleTypes.SOUL_FIRE_FLAME;
               break;
            case "totem_of_undying":
               var10000 = ParticleTypes.TOTEM_OF_UNDYING;
               break;
            case "end_rod":
               var10000 = ParticleTypes.END_ROD;
               break;
            case "ash":
               var10000 = ParticleTypes.ASH;
               break;
            default:
               var10000 = null;
         }

         return var10000;
      } else {
         String[] c = kind.substring(22).split(",");
         float[] f = new float[7];

         for(int i = 0; i < 7; ++i) {
            f[i] = Float.parseFloat(c[i]);
         }

         return new DustColorTransitionOptions(new Vector3f(f[0], f[1], f[2]), new Vector3f(f[4], f[5], f[6]), f[3]);
      }
   }

   public interface ClipTable {
      Map<String, int[]> clips();

      List<String> tickOrder();

      void frame(CinderScript var1, String var2, int var3);

      default Map<String, int[]> landings() {
         return Map.of();
      }
   }

   public interface ScoreView {
      int get(String var1);

      default boolean in(String objective, int lo, int hi) {
         int v = this.get(objective);
         return v >= lo && v <= hi;
      }
   }
}
