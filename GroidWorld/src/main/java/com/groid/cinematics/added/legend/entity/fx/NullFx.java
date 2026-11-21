package com.groid.cinematics.added.legend.entity.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NullFx {
   public static final BlockState BLACK = Blocks.BLACK_CONCRETE.defaultBlockState();
   public static final BlockState WHITE = Blocks.WHITE_CONCRETE.defaultBlockState();
   public static final BlockState GHOST = Blocks.WHITE_STAINED_GLASS.defaultBlockState();
   private final DisplayFx fx;
   private final RandomSource random;

   public NullFx(DisplayFx fx, RandomSource random) {
      this.fx = fx;
      this.random = random;
   }

   public DisplayFx raw() {
      return this.fx;
   }

   private static Quaternionf randomRot(RandomSource random) {
      return (new Quaternionf()).rotateXYZ(random.nextFloat() * 6.28F, random.nextFloat() * 6.28F, random.nextFloat() * 6.28F);
   }

   public void pixels(Vec3 center, int count, double spread, int life) {
      for(int i = 0; i < count; ++i) {
         float size = 0.1F + this.random.nextFloat() * 0.22F;
         Vector3f dir = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.3F, this.random.nextFloat() - 0.5F)).normalize();
         Vector3f end = (new Vector3f(dir)).mul((float)(spread * (0.5D + this.random.nextDouble() * 0.6D)));
         Quaternionf rot = randomRot(this.random);
         this.fx.block(this.random.nextInt(3) == 0 ? WHITE : BLACK, center, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(size, size, size))).key(1, DisplayFx.Pose.box(end, randomRot(this.random), new Vector3f(0.0F, 0.0F, 0.0F)), life).life(life + 1);
      }

   }

   public void implodePixels(Vec3 center, int count, double radius, int life) {
      for(int i = 0; i < count; ++i) {
         float size = 0.12F + this.random.nextFloat() * 0.2F;
         Vector3f start = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.3F, this.random.nextFloat() - 0.5F)).normalize().mul((float)(radius * (0.6D + this.random.nextDouble() * 0.4D)));
         this.fx.block(this.random.nextInt(3) == 0 ? WHITE : BLACK, center, DisplayFx.Pose.box(start, randomRot(this.random), new Vector3f(size, size, size))).key(1, DisplayFx.Pose.box(new Vector3f(), randomRot(this.random), new Vector3f(0.02F, 0.02F, 0.02F)), life).life(life + 1);
      }

   }

   public void cracks(Vec3 ground, int count, double minLength, double maxLength, int life) {
      for(int i = 0; i < count; ++i) {
         double angle = ((double)i + this.random.nextDouble() * 0.6D) * Math.PI * 2.0D / (double)count;
         Vector3f dir = new Vector3f((float)Math.cos(angle), 0.0F, (float)Math.sin(angle));
         Quaternionf rot = DisplayFx.lookAlong(dir);
         float length = (float)(minLength + this.random.nextDouble() * (maxLength - minLength));
         float width = 0.1F + this.random.nextFloat() * 0.1F;
         Vector3f start = (new Vector3f(dir)).mul(0.3F).add(0.0F, 0.02F, 0.0F);
         this.fx.block(BLACK, ground, DisplayFx.Pose.bar(start, rot, width, 0.03F, 0.0F)).key(1, DisplayFx.Pose.bar(start, rot, width, 0.03F, length), 3).key(Math.max(5, life - 8), DisplayFx.Pose.bar(start, rot, 0.0F, 0.03F, length), 8).life(life);
      }

   }

   public void ring(Vec3 ground, float from, float to, int ticks, BlockState state, float thickness) {
      int segments = Mth.clamp((int)(Math.max(from, to) * 4.0F), 12, 64);

      for(int i = 0; i < segments; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)segments;
         Quaternionf rot = (new Quaternionf()).rotateY((float)(-a));
         this.fx.block(state, ground, ringSegment(a, from, segments, rot, thickness)).key(1, ringSegment(a, to, segments, rot, thickness), ticks).key(ticks + 1, ringSegment(a, to, segments, rot, 0.0F), 6).life(ticks + 8);
      }

   }

   public void staticRing(Vec3 ground, float radius, int life, BlockState state, float thickness) {
      int segments = Mth.clamp((int)(radius * 4.0F), 12, 64);

      for(int i = 0; i < segments; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)segments;
         Quaternionf rot = (new Quaternionf()).rotateY((float)(-a));
         this.fx.block(state, ground, ringSegment(a, radius * 0.2F, segments, rot, thickness)).key(1, ringSegment(a, radius, segments, rot, thickness), 6).key(Math.max(8, life - 6), ringSegment(a, radius, segments, rot, 0.0F), 6).life(life);
      }

   }

   private static DisplayFx.Pose ringSegment(double angle, float radius, int segments, Quaternionf rot, float thickness) {
      float length = (float)((Math.PI * 2D) * (double)radius / (double)segments) * 1.08F;
      Vector3f center = new Vector3f((float)(Math.cos(angle) * (double)radius), 0.04F, (float)(Math.sin(angle) * (double)radius));
      return DisplayFx.Pose.box(center, rot, new Vector3f(thickness, 0.04F, Math.max(0.01F, length)));
   }

   public void deletionTile(Vec3 center, float half, int warn) {
      Quaternionf rot = new Quaternionf();
      Vector3f c = new Vector3f(0.0F, 0.03F, 0.0F);
      float size = half * 2.0F * 0.92F;
      this.fx.block(BLACK, center, DisplayFx.Pose.box(c, rot, new Vector3f(0.05F, 0.02F, 0.05F))).key(1, DisplayFx.Pose.box(c, rot, new Vector3f(size, 0.02F, size)), Math.max(1, warn - 3)).block(warn, WHITE).key(warn, DisplayFx.Pose.box(new Vector3f(0.0F, 0.05F, 0.0F), rot, new Vector3f(size * 1.04F, 0.06F, size * 1.04F)), 1).key(warn + 2, DisplayFx.Pose.box(c, rot, new Vector3f(0.0F, 0.02F, 0.0F)), 5).life(warn + 8);
   }

   public void deleteBlock(BlockPos pos, BlockState original) {
      Vec3 center = Vec3.atCenterOf(pos);
      this.fx.block(original, center, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f(1.002F, 1.002F, 1.002F))).block(2, BLACK).key(3, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f(0.0F, 0.0F, 0.0F)), 5).life(9);
   }

   public void restoreFlash(BlockPos pos) {
      Vec3 center = Vec3.atCenterOf(pos);
      this.fx.block(WHITE, center, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f(1.04F, 1.04F, 1.04F))).key(2, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), new Vector3f(0.0F, 1.04F, 0.0F)), 4).life(7);
   }

   public void fallingCube(Vec3 ground, float size, float height, int delay, int fall) {
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 1.57F);
      Vector3f top = new Vector3f(0.0F, height + size * 0.5F, 0.0F);
      Vector3f landed = new Vector3f(0.0F, size * 0.5F, 0.0F);
      this.fx.block(BLACK, ground, DisplayFx.Pose.box(top, rot, new Vector3f(0.05F, 0.05F, 0.05F))).key(1, DisplayFx.Pose.box(top, rot, new Vector3f(size, size, size)), 6).key(Math.max(7, delay), DisplayFx.Pose.box(landed, rot, new Vector3f(size, size, size)), fall).key(Math.max(7, delay) + fall + 6, DisplayFx.Pose.box(new Vector3f(0.0F, -size * 0.5F, 0.0F), rot, new Vector3f(size, size * 0.2F, size)), 10).life(Math.max(7, delay) + fall + 16);
   }

   public void afterimage(Vec3 feet, float yawDeg) {
      Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-yawDeg)));
      Vector3f center = new Vector3f(0.0F, 0.97F, 0.0F);
      this.fx.block(BLACK, feet, DisplayFx.Pose.box(center, rot, new Vector3f(0.62F, 1.94F, 0.32F))).key(2, DisplayFx.Pose.box(center, rot, new Vector3f(0.04F, 2.4F, 0.04F)), 5).key(8, DisplayFx.Pose.box(center, rot, new Vector3f(0.0F, 2.6F, 0.0F)), 4).life(13);
   }

   public DisplayFx.Handle ghost(Vec3 feet, int life) {
      return this.fx.block(GHOST, feet, DisplayFx.Pose.box(new Vector3f(0.0F, 0.95F, 0.0F), new Quaternionf(), new Vector3f(0.05F, 1.9F, 0.05F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, 0.95F, 0.0F), new Quaternionf(), new Vector3f(0.7F, 1.9F, 0.7F)), 5).life(life);
   }

   private static Vector3f ringPoint(Vector3f side, double angle, float radius) {
      return (new Vector3f(side)).mul((float)Math.cos(angle) * radius).add(0.0F, (float)Math.sin(angle) * radius, 0.0F);
   }

   private static Vector3f ringTangent(Vector3f side, double angle) {
      return (new Vector3f(side)).mul((float)(-Math.sin(angle))).add(0.0F, (float)Math.cos(angle), 0.0F).normalize();
   }

   public static Vector3f sideAxis(float yawDeg) {
      double yaw = Math.toRadians((double)yawDeg);
      return new Vector3f((float)(-Math.cos(yaw)), 0.0F, (float)(-Math.sin(yaw)));
   }

   public void haloShatter(Vec3 center, float yawDeg, float radius, int pieces, double spread, int life) {
      Vector3f side = sideAxis(yawDeg);

      for(int i = 0; i < pieces; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)pieces;
         Vector3f at = ringPoint(side, a, radius);
         Quaternionf rot = DisplayFx.lookAlong(ringTangent(side, a));
         Vector3f out = (new Vector3f(at)).normalize().mul((float)(spread * (0.7D + this.random.nextDouble() * 0.6D))).add(at).add(0.0F, (float)(this.random.nextDouble() - 0.3D), 0.0F);
         boolean white = i % 3 != 2;
         this.fx.block(white ? WHITE : BLACK, center, DisplayFx.Pose.box(at, rot, new Vector3f(0.11F, 0.11F, radius * 0.42F))).key(1, DisplayFx.Pose.box(out, randomRot(this.random), new Vector3f(0.0F, 0.0F, 0.0F)), life).life(life + 1);
      }

   }

   public void haloForm(Vec3 center, float yawDeg, float radius, int pieces, double spread, int life) {
      Vector3f side = sideAxis(yawDeg);

      for(int i = 0; i < pieces; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)pieces;
         Vector3f at = ringPoint(side, a, radius);
         Quaternionf rot = DisplayFx.lookAlong(ringTangent(side, a));
         Vector3f from = (new Vector3f(at)).normalize().mul((float)(spread * (0.7D + this.random.nextDouble() * 0.6D))).add(at).add(0.0F, (float)(this.random.nextDouble() * 2.0D - 1.0D), 0.0F);
         Vector3f size = new Vector3f(0.1F, 0.1F, radius * 0.42F);
         this.fx.block(i % 3 == 2 ? BLACK : WHITE, center, DisplayFx.Pose.box(from, randomRot(this.random), new Vector3f(0.02F, 0.02F, 0.02F))).key(1, DisplayFx.Pose.box(at, rot, size), life).key(life + 2, DisplayFx.Pose.box(at, rot, new Vector3f(0.0F, 0.0F, size.z)), 2).life(life + 5);
      }

   }

   public void doorway(Vec3 feet, float yawDeg, float height, float width, int openAt, int closeAt) {
      Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-yawDeg)));
      int life = closeAt + 14;
      Vector3f mid = new Vector3f(0.0F, height * 0.5F, 0.0F);
      this.fx.block(WHITE, feet, DisplayFx.Pose.box(new Vector3f(0.0F, 0.02F, 0.0F), rot, new Vector3f(0.07F, 0.0F, 0.07F))).key(1, DisplayFx.Pose.box(mid, rot, new Vector3f(0.07F, height, 0.07F)), 12).key(openAt, DisplayFx.Pose.box(mid, rot, new Vector3f(0.0F, height, 0.07F)), 4).key(closeAt + 6, DisplayFx.Pose.box(mid, rot, new Vector3f(0.07F, height, 0.07F)), 1).key(closeAt + 8, DisplayFx.Pose.box(mid, rot, new Vector3f(0.0F, height * 1.3F, 0.0F)), 5).life(life);
      this.fx.block(BLACK, feet, DisplayFx.Pose.box(mid, rot, new Vector3f(0.0F, height, 0.05F))).key(openAt, DisplayFx.Pose.box(mid, rot, new Vector3f(width, height, 0.05F)), 8).key(closeAt, DisplayFx.Pose.box(mid, rot, new Vector3f(0.0F, height, 0.05F)), 6).life(life);

      for(int s = -1; s <= 1; s += 2) {
         Vector3f closed = new Vector3f(0.0F, height * 0.5F, 0.0F);
         Vector3f open = (new Vector3f((float)s * width * 0.5F, 0.0F, 0.0F)).rotate(rot).add(closed);
         this.fx.block(WHITE, feet, DisplayFx.Pose.box(closed, rot, new Vector3f(0.0F, height, 0.08F))).key(openAt, DisplayFx.Pose.box(open, rot, new Vector3f(0.12F, height + 0.12F, 0.08F)), 8).key(closeAt, DisplayFx.Pose.box(closed, rot, new Vector3f(0.12F, height, 0.08F)), 6).key(closeAt + 6, DisplayFx.Pose.box(closed, rot, new Vector3f(0.0F, height, 0.0F)), 1).life(life);
         Vector3f edge = new Vector3f(0.0F, s > 0 ? height : 0.0F, 0.0F);
         this.fx.block(WHITE, feet, DisplayFx.Pose.box(edge, rot, new Vector3f(0.0F, 0.12F, 0.08F))).key(openAt, DisplayFx.Pose.box(edge, rot, new Vector3f(width + 0.12F, 0.12F, 0.08F)), 8).key(closeAt, DisplayFx.Pose.box(edge, rot, new Vector3f(0.0F, 0.12F, 0.08F)), 6).life(closeAt + 7);
      }

   }

   public void slit(Vec3 feet, float height, int life) {
      Vector3f mid = new Vector3f(0.0F, height * 0.5F, 0.0F);
      this.fx.block(WHITE, feet, DisplayFx.Pose.box(mid, new Quaternionf(), new Vector3f(0.05F, 0.0F, 0.05F))).key(1, DisplayFx.Pose.box(mid, new Quaternionf(), new Vector3f(0.09F, height, 0.09F)), 2).key(4, DisplayFx.Pose.box(mid, new Quaternionf(), new Vector3f(0.0F, height * 1.4F, 0.0F)), life - 4).life(life);
   }

   public void streak(Vec3 from, Vec3 to, int life) {
      Vector3f dir = DisplayFx.vec(to.subtract(from));
      float length = dir.length();
      if (!(length < 0.5F)) {
         Quaternionf rot = DisplayFx.lookAlong(dir);
         this.fx.block(WHITE, from, DisplayFx.Pose.bar(new Vector3f(), rot, 0.32F, 0.32F, length)).key(1, DisplayFx.Pose.bar(new Vector3f(), rot, 0.0F, 0.0F, length), life).life(life + 1);
         this.fx.block(BLACK, from, DisplayFx.Pose.bar(new Vector3f(), rot, 0.14F, 0.14F, length)).key(2, DisplayFx.Pose.bar(new Vector3f(), rot, 0.0F, 0.0F, length), life - 1).life(life + 1);
      }
   }

   public void beam(Vec3 from, Vec3 to, int tell) {
      Vector3f dir = DisplayFx.vec(to.subtract(from));
      float length = dir.length();
      Quaternionf rot = DisplayFx.lookAlong(dir);
      this.fx.block(WHITE, from, DisplayFx.Pose.bar(new Vector3f(), rot, 0.04F, 0.04F, 0.0F)).key(1, DisplayFx.Pose.bar(new Vector3f(), rot, 0.04F, 0.04F, length), 5).life(tell + 1);
      this.fx.block(WHITE, from, DisplayFx.Pose.bar(new Vector3f(), rot, 0.0F, 0.0F, length)).key(tell, DisplayFx.Pose.bar(new Vector3f(), rot, 0.55F, 0.55F, length), 1).block(tell + 3, BLACK).key(tell + 3, DisplayFx.Pose.bar(new Vector3f(), rot, 0.0F, 0.0F, length), 6).life(tell + 10);
   }

   public void glyph(Vec3 ground, float radius, float yawDeg, int life) {
      this.staticRing(ground, radius, life, WHITE, 0.45F);
      this.staticRing(ground, radius * 0.86F, life, BLACK, 0.25F);
      Vector3f dir = new Vector3f(sideAxis(yawDeg + 40.0F));
      Quaternionf rot = DisplayFx.lookAlong(dir);
      Vector3f start = (new Vector3f(dir)).mul(-radius * 1.3F).add(0.0F, 0.05F, 0.0F);
      this.fx.block(WHITE, ground, DisplayFx.Pose.bar(start, rot, 0.5F, 0.05F, 0.0F)).key(4, DisplayFx.Pose.bar(start, rot, 0.5F, 0.05F, radius * 2.6F), 6).key(Math.max(12, life - 6), DisplayFx.Pose.bar(start, rot, 0.0F, 0.05F, radius * 2.6F), 6).life(life);
   }

   public void monolith(Vec3 ground, float width, float height, int rise, int hold, int sink) {
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 1.57F);
      this.fx.block(BLACK, ground, DisplayFx.Pose.box(new Vector3f(0.0F, -height * 0.5F, 0.0F), rot, new Vector3f(width, height, width))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, height * 0.5F, 0.0F), rot, new Vector3f(width, height, width)), rise).key(rise + hold, DisplayFx.Pose.box(new Vector3f(0.0F, -height * 0.5F, 0.0F), rot, new Vector3f(width, height, width)), sink).life(rise + hold + sink + 1);
   }

   public void shockPanel(Vec3 at, Vec3 forward, float size, int life) {
      Vector3f dir = DisplayFx.vec(forward).normalize();
      Quaternionf rot = DisplayFx.lookAlong(dir);
      Vector3f far = (new Vector3f(dir)).mul(size * 0.9F);
      this.fx.block(WHITE, at, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(0.3F, 0.3F, 0.06F))).key(1, DisplayFx.Pose.box(far, rot, new Vector3f(size, size, 0.06F)), 3).key(4, DisplayFx.Pose.box((new Vector3f(far)).mul(1.4F), rot, new Vector3f(size * 1.3F, size * 1.3F, 0.0F)), life - 4).life(life);
      this.fx.block(BLACK, at, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(0.2F, 0.2F, 0.08F))).key(1, DisplayFx.Pose.box((new Vector3f(far)).mul(0.6F), rot, new Vector3f(size * 0.6F, size * 0.6F, 0.08F)), 3).key(4, DisplayFx.Pose.box(far, rot, new Vector3f(0.0F, 0.0F, 0.0F)), life - 4).life(life);
   }

   public void pastedBlock(BlockPos from, BlockState state, float lift, int rise, int hang, int fall) {
      Vec3 center = Vec3.atCenterOf(from);
      Quaternionf rot = new Quaternionf();
      Vector3f size = new Vector3f(1.0F, 1.0F, 1.0F);
      Vector3f up = new Vector3f(0.0F, lift, 0.0F);
      Vector3f down = new Vector3f(0.0F, 1.0F, 0.0F);
      this.fx.block(state, center, DisplayFx.Pose.box(new Vector3f(0.0F, 0.5F, 0.0F), rot, new Vector3f(0.9F, 0.0F, 0.9F))).key(1, DisplayFx.Pose.box(up, rot, size), rise).key(rise + hang, DisplayFx.Pose.box(down, rot, size), fall).key(rise + hang + fall + 2, DisplayFx.Pose.box(down, rot, new Vector3f(1.0F, 0.0F, 1.0F)), 6).life(rise + hang + fall + 10);
   }
}
