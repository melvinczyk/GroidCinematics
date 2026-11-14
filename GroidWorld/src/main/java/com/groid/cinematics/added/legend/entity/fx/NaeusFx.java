package com.groid.cinematics.added.legend.entity.fx;

import com.groid.cinematics.added.legend.particle.NaeusFxOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NaeusFx {
   public static final int VIOLET = 0;
   public static final int SOUL = 1;
   public static final int DARK = 2;
   public static final int BONE = 3;
   private static final BlockState RUNE = Blocks.PURPLE_CONCRETE.defaultBlockState();
   private static final BlockState SOUL_FIRE = Blocks.SOUL_FIRE.defaultBlockState();
   private static final BlockState SOUL_CORE = Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
   private static final double RANGE = 96.0D;
   private final DisplayFx fx;
   private final RandomSource random;
   private final int owner;

   public NaeusFx(DisplayFx fx, RandomSource random) {
      this(fx, random, -1);
   }

   public NaeusFx(DisplayFx fx, RandomSource random, int owner) {
      this.fx = fx;
      this.random = random;
      this.owner = owner;
   }

   public DisplayFx raw() {
      return this.fx;
   }

   private void send(Vec3 at, NaeusFxOptions.Kind kind, int ramp, float a, float b, float c, float d, float e, float f, float g, float h) {
      NaeusFxOptions options = new NaeusFxOptions(kind, ramp, this.owner, a, b, c, d, e, f, g, h);
      ServerLevel level = this.fx.level();

      for(ServerPlayer player : level.players()) {
         if (player.distanceToSqr(at) < 9216.0D) {
            level.sendParticles(player, options, true, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   public void cancel(Vec3 at) {
      this.send(at, NaeusFxOptions.Kind.CANCEL, 0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void slashArc(Vec3 center, float yawDeg, float rollDeg, float radius, float fromDeg, float toDeg, int sweep, int life, float width) {
      this.send(center, NaeusFxOptions.Kind.ARC, 0, yawDeg, rollDeg, radius, fromDeg, toDeg, (float)sweep, (float)life, width);
   }

   public void lance(Vec3 from, Vec3 dir, float length, int life) {
      Vec3 d = dir.normalize();
      this.send(from, NaeusFxOptions.Kind.LANCE, 0, (float)d.x, (float)d.y, (float)d.z, length, (float)life, 0.0F, 0.0F, 0.0F);
   }

   public void ring(Vec3 ground, float from, float to, int ticks, int ramp, float thickness) {
      this.send(ground, NaeusFxOptions.Kind.RING, ramp, from, to, (float)ticks, 0.0F, thickness, 0.0F, 0.0F, 0.0F);
   }

   public void staticRing(Vec3 ground, float radius, int life, int ramp, float thickness) {
      this.send(ground, NaeusFxOptions.Kind.RING, ramp, radius * 0.2F, radius, 6.0F, (float)Math.max(1, life - 12), thickness, 0.0F, 0.0F, 0.0F);
   }

   public void cracks(Vec3 ground, int count, double minLength, double maxLength, int life) {
      this.send(ground, NaeusFxOptions.Kind.CRACKS, 0, (float)count, (float)minLength, (float)maxLength, (float)life, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void soulFlame(Vec3 at, float size, int delay, int life) {
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 6.28F);
      this.fx.block(SOUL_FIRE, at, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), rot, new Vector3f(size, 0.0F, size))).key(delay + 1, DisplayFx.Pose.box(new Vector3f(0.0F, size * 0.8F, 0.0F), rot, new Vector3f(size, size * 1.6F, size)), 4).key(delay + life, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), rot, new Vector3f(size * 0.6F, 0.0F, size * 0.6F)), 6).life(delay + life + 7);
   }

   public void soulFlames(Vec3 ground, int count, double radius, int life) {
      for(int i = 0; i < count; ++i) {
         double angle = this.random.nextDouble() * Math.PI * 2.0D;
         double dist = Math.sqrt(this.random.nextDouble()) * radius;
         this.soulFlame(ground.add(Math.cos(angle) * dist, 0.0D, Math.sin(angle) * dist), 0.6F + this.random.nextFloat() * 0.5F, this.random.nextInt(6), life);
      }

   }

   public void soulFireRing(Vec3 ground, float radius, int life) {
      int count = Mth.clamp((int)((double)radius * Math.PI * 2.0D / 0.9D), 12, 72);

      for(int i = 0; i < count; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)count;
         Vec3 at = ground.add(Math.cos(a) * (double)radius, 0.0D, Math.sin(a) * (double)radius);
         Quaternionf rot = (new Quaternionf()).rotateY((float)(-a));
         float h = 1.6F + this.random.nextFloat() * 0.6F;
         this.fx.block(SOUL_FIRE, at, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(1.0F, 0.0F, 1.0F))).key(1 + i % 6, DisplayFx.Pose.box(new Vector3f(0.0F, h / 2.0F, 0.0F), rot, new Vector3f(1.0F, h, 1.0F)), 6).key(Math.max(10, life - 8), DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(0.8F, 0.0F, 0.8F)), 8).life(life);
      }

   }

   public void boneHand(Vec3 ground, float yawDeg, int delay, int life) {
      this.send(ground, NaeusFxOptions.Kind.HAND, 3, (float)delay, (float)life, yawDeg, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void boneBurst(Vec3 center, int count, double spread, int life) {
      this.send(center, NaeusFxOptions.Kind.SPARKS, 3, (float)count, (float)spread, (float)life, 0.4F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void sparks(Vec3 at, int count, double spread, int life) {
      this.send(at, NaeusFxOptions.Kind.SPARKS, 0, (float)count, (float)spread, (float)life, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void cut(Vec3 a, Vec3 b, float width, int life) {
      Vec3 d = b.subtract(a);
      this.send(a, NaeusFxOptions.Kind.CUT, 0, (float)d.x, (float)d.y, (float)d.z, width, (float)life, 0.0F, 0.0F, 0.0F);
   }

   public void tombstone(Vec3 ground, float yawDeg, int delay, int life) {
      Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-yawDeg))).rotateZ((float)Math.toRadians((double)(this.random.nextInt(11) - 5)));
      Vector3f size = new Vector3f(0.85F, 1.25F, 0.28F);
      BlockState stone = Blocks.DEEPSLATE_TILES.defaultBlockState();
      this.fx.block(stone, ground, DisplayFx.Pose.box(new Vector3f(0.0F, -0.7F, 0.0F), rot, size)).key(delay + 1, DisplayFx.Pose.box(new Vector3f(0.0F, 0.55F, 0.0F), rot, size), 6).key(delay + life - 8, DisplayFx.Pose.box(new Vector3f(0.0F, -0.7F, 0.0F), rot, size), 8).life(delay + life + 1);
      Vector3f face = (new Vector3f(0.0F, 0.0F, -0.15F)).rotate(rot);
      this.fx.block(RUNE, ground, DisplayFx.Pose.box((new Vector3f(face)).add(0.0F, -0.6F, 0.0F), rot, new Vector3f(0.12F, 0.5F, 0.02F))).key(delay + 1, DisplayFx.Pose.box((new Vector3f(face)).add(0.0F, 0.65F, 0.0F), rot, new Vector3f(0.12F, 0.5F, 0.02F)), 6).key(delay + life - 8, DisplayFx.Pose.box((new Vector3f(face)).add(0.0F, -0.6F, 0.0F), rot, new Vector3f(0.12F, 0.5F, 0.02F)), 8).life(delay + life + 1);
   }

   public void geyser(Vec3 ground, float height, int life) {
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 6.28F);
      this.fx.block(SOUL_FIRE, ground, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(1.4F, 0.0F, 1.4F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, height / 2.0F, 0.0F), rot, new Vector3f(1.4F, height, 1.4F)), 3).key(3 + life, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(0.8F, 0.0F, 0.8F)), 6).life(life + 10);
      this.fx.block(SOUL_CORE, ground, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(0.35F, 0.0F, 0.35F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, height * 0.6F, 0.0F), rot, new Vector3f(0.35F, height * 1.2F, 0.35F)), 2).key(2 + life / 2, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(0.0F, 0.0F, 0.0F)), 5).life(life + 8);
      this.ring(ground, 0.3F, 2.2F, 6, 0, 0.2F);
   }

   public NaeusFx.GiantBlade giantBlade(ItemStack sword, Vec3 anchor, float yawDeg, Vec3 offset, float scale, int grow, int life) {
      return new NaeusFx.GiantBlade(sword, anchor, yawDeg, offset, scale, grow, life);
   }

   public NaeusFx.GiantBlade plantedSword(ItemStack sword, Vec3 ground, float yawDeg, int drop, int life) {
      float scale = 2.6F;
      return this.giantBlade(sword, ground, yawDeg, new Vec3(0.0D, 3.0D, 0.0D), scale, 1, life).then(2, new Vec3(0.0D, -0.4D, 0.0D), scale, drop).then(life - 10, new Vec3(0.0D, -0.4D, 0.0D), 0.0F, 10);
   }

   public final class GiantBlade {
      private static final float TIP = 0.6F;
      private final DisplayFx.Handle handle;
      private final float yawDeg;

      private GiantBlade(ItemStack sword, Vec3 anchor, float yawDeg, Vec3 offset, float scale, int grow, int life) {
         this.yawDeg = yawDeg;
         this.handle = NaeusFx.this.fx.item(sword, anchor, this.pose(offset, 0.0F), "none").key(1, this.pose(offset, scale), grow).life(life);
      }

      private DisplayFx.Pose pose(Vec3 offset, float scale) {
         Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-this.yawDeg))).rotateZ((float)Math.toRadians(135.0D));
         return DisplayFx.Pose.at(DisplayFx.vec(offset).add(0.0F, scale * 0.6F, 0.0F), rot, scale);
      }

      public void place(Vec3 offset, float scale, int duration) {
         this.handle.moveNow(this.pose(offset, scale), duration);
      }

      public NaeusFx.GiantBlade then(int at, Vec3 offset, float scale, int duration) {
         this.handle.key(at, this.pose(offset, scale), duration);
         return this;
      }

      public void kill() {
         this.handle.kill();
      }
   }
}
