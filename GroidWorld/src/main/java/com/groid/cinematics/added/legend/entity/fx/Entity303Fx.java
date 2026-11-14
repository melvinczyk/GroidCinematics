package com.groid.cinematics.added.legend.entity.fx;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Entity303Fx {
   private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);
   private static final Vector3f ZERO_SIZE = new Vector3f(0.0F, 0.0F, 0.0F);
   private static final BlockState BLACK = Blocks.BLACK_CONCRETE.defaultBlockState();
   private static final BlockState MAGENTA = Blocks.MAGENTA_CONCRETE.defaultBlockState();
   private final DisplayFx fx;
   private final RandomSource random;

   public Entity303Fx(DisplayFx fx, RandomSource random) {
      this.fx = fx;
      this.random = random;
   }

   public void slash(Entity303Fx.Palette pal, Vec3 center, Vec3 forward, double radius, double fromDeg, double toDeg, double rollDeg, float width, int sweepTicks) {
      Vector3f f = DisplayFx.vec((new Vec3(forward.x, 0.0D, forward.z)).normalize());
      Vector3f r = new Vector3f(-f.z, 0.0F, f.x);
      double roll = Math.toRadians(rollDeg);
      Vector3f b = (new Vector3f(r)).mul((float)Math.cos(roll)).add((new Vector3f(UP)).mul((float)Math.sin(roll)));
      Vector3f n = (new Vector3f(f)).cross(b).normalize();
      int segments = 12;

      for(int i = 0; i < segments; ++i) {
         double t0 = Math.toRadians(fromDeg + (toDeg - fromDeg) * (double)i / (double)segments);
         double t1 = Math.toRadians(fromDeg + (toDeg - fromDeg) * (double)(i + 1) / (double)segments);
         double tm = (t0 + t1) * 0.5D;
         Vector3f radial = (new Vector3f(f)).mul((float)Math.cos(tm)).add((new Vector3f(b)).mul((float)Math.sin(tm)));
         Vector3f tangent = (new Vector3f(f)).mul((float)(-Math.sin(tm))).add((new Vector3f(b)).mul((float)Math.cos(tm)));
         Vector3f mid = (new Vector3f(radial)).mul((float)radius);
         float chord = (float)(2.0D * radius * Math.sin(Math.abs(t1 - t0) * 0.5D)) * 1.2F;
         float profile = (float)Math.sin(Math.PI * ((double)i + 0.5D) / (double)segments);
         float w = width * (0.25F + 0.75F * profile);
         Quaternionf rot = DisplayFx.basis(n, radial, tangent);
         int appear = 1 + i * sweepTicks / segments;
         Vector3f flare = (new Vector3f(radial)).mul((float)radius + 0.45F);
         this.layer(pal.halo(), center, rot, mid, flare, new Vector3f(0.05F, w * 1.7F, chord), appear, 12);
         this.layer(pal.band(), center, rot, mid, flare, new Vector3f(0.07F, w, chord), appear, 11);
         if (profile > 0.35F) {
            this.layer(pal.core(), center, rot, mid, flare, new Vector3f(0.09F, w * 0.3F, chord * 0.9F), appear, 9);
         }
      }

   }

   private void layer(BlockState state, Vec3 anchor, Quaternionf rot, Vector3f mid, Vector3f flare, Vector3f size, int appear, int life) {
      this.fx.block(state, anchor, DisplayFx.Pose.box(mid, rot, ZERO_SIZE)).key(appear, DisplayFx.Pose.box(mid, rot, size), 2).key(appear + 3, DisplayFx.Pose.box(flare, rot, new Vector3f(size.x, 0.0F, size.z * 1.1F)), 5).life(appear + life);
   }

   public void crack(Entity303Fx.Palette pal, List<Vec3> path, int stepTicks, int holdTicks) {
      if (path.size() >= 2) {
         Vec3 anchor = (Vec3)path.get(0);
         int finish = (path.size() - 1) * stepTicks;
         int close = finish + holdTicks;

         for(int i = 0; i + 1 < path.size(); ++i) {
            Vec3 a = (Vec3)path.get(i);
            Vec3 b = (Vec3)path.get(i + 1);
            int open = 1 + i * stepTicks;
            this.crackSegment(pal, anchor, a, b, open, close, 1.0F);
            if (i > 0 && this.random.nextFloat() < 0.6F) {
               Vec3 dir = b.subtract(a);
               double side = this.random.nextBoolean() ? 1.0D : -1.0D;
               double angle = Math.toRadians(35.0D + this.random.nextDouble() * 35.0D) * side;
               Vec3 flat = (new Vec3(dir.x, 0.0D, dir.z)).normalize();
               Vec3 branchDir = new Vec3(flat.x * Math.cos(angle) - flat.z * Math.sin(angle), 0.0D, flat.x * Math.sin(angle) + flat.z * Math.cos(angle));
               Vec3 end = a.add(branchDir.scale(0.6D + this.random.nextDouble() * 0.9D));
               this.crackSegment(pal, anchor, a, new Vec3(end.x, a.y, end.z), open + 1, close - 2, 0.6F);
            }

            if (i % 2 == 0) {
               this.glyph(a.add(0.0D, 0.2D, 0.0D), this.random.nextBoolean() ? "1" : "0", pal.rgb(), 1.6D, open, 16);
            }
         }

      }
   }

   private void crackSegment(Entity303Fx.Palette pal, Vec3 anchor, Vec3 a, Vec3 b, int open, int close, float widthScale) {
      Vector3f start = DisplayFx.vec(a.subtract(anchor)).add(0.0F, 0.015F, 0.0F);
      Vector3f dir = DisplayFx.vec(b.subtract(a));
      float length = dir.length() + 0.12F;
      Quaternionf rot = DisplayFx.lookAlong(dir);
      this.crackLayer(BLACK, anchor, start, rot, 0.62F * widthScale, 0.03F, length, open, close);
      this.crackLayer(pal.halo(), anchor, (new Vector3f(start)).add(0.0F, 0.01F, 0.0F), rot, 0.34F * widthScale, 0.04F, length, open, close);
      this.crackLayer(pal.band(), anchor, (new Vector3f(start)).add(0.0F, 0.02F, 0.0F), rot, 0.16F * widthScale, 0.05F, length, open, close);
      this.crackLayer(pal.core(), anchor, (new Vector3f(start)).add(0.0F, 0.03F, 0.0F), rot, 0.05F * widthScale, 0.06F, length, open, close);
   }

   private void crackLayer(BlockState state, Vec3 anchor, Vector3f start, Quaternionf rot, float width, float height, float length, int open, int close) {
      this.fx.block(state, anchor, DisplayFx.Pose.bar(start, rot, width * 0.3F, height, 0.0F)).key(open, DisplayFx.Pose.bar(start, rot, width, height, length), 3).key(close, DisplayFx.Pose.bar(start, rot, 0.0F, height, length), 8).life(close + 9);
   }

   public void dataStream(Entity303Fx.Palette pal, Vec3 from, Vec3 to) {
      Vec3 delta = to.subtract(from);
      double length = delta.length();
      Vec3 dir = delta.normalize();
      Quaternionf along = DisplayFx.lookAlong(DisplayFx.vec(dir));
      this.fx.block(pal.core(), from, DisplayFx.Pose.bar(new Vector3f(), along, 0.02F, 0.02F, (float)length)).key(1, DisplayFx.Pose.bar(new Vector3f(), along, 0.07F, 0.07F, (float)length), 1).key(5, DisplayFx.Pose.bar(new Vector3f(), along, 0.0F, 0.0F, (float)length), 4).life(10);
      int packets = (int)Math.min(26.0D, length / 1.1D);

      for(int i = 0; i < packets; ++i) {
         double d = ((double)i + 0.5D) * length / (double)packets;
         Vector3f at = DisplayFx.vec(dir.scale(d));
         int delay = 1 + i / 3;
         Quaternionf spinA = (new Quaternionf(along)).rotateZ((float)Math.toRadians(45.0D)).rotateX((float)Math.toRadians(35.0D));
         Quaternionf spinB = (new Quaternionf(along)).rotateZ((float)Math.toRadians(225.0D)).rotateX((float)Math.toRadians(-35.0D));
         float size = 0.32F + (i % 3 == 0 ? 0.14F : 0.0F);
         BlockState look = i % 2 == 0 ? pal.band() : pal.core();
         this.fx.block(look, from, DisplayFx.Pose.box(at, spinA, cube(0.0F))).key(delay, DisplayFx.Pose.box(at, spinA, cube(size)), 1).key(delay + 1, DisplayFx.Pose.box(at, spinB, cube(size * 0.8F)), 3).key(delay + 4, DisplayFx.Pose.box((new Vector3f(at)).add(DisplayFx.vec(dir.scale(0.8D))), spinA, cube(0.0F)), 4).life(delay + 9);
         this.fx.block(pal.halo(), from, DisplayFx.Pose.box(at, spinB, cube(0.0F))).key(delay, DisplayFx.Pose.box(at, spinB, cube(size * 1.8F)), 1).key(delay + 2, DisplayFx.Pose.box(at, spinA, cube(0.0F)), 5).life(delay + 8);
         if (i % 4 == 1) {
            this.glyph(from.add(dir.scale(d)), this.random.nextBoolean() ? "10" : "01", pal.rgb(), 0.8D, delay, 8);
         }
      }

   }

   public void dataPulse(Entity303Fx.Palette pal, Vec3 from, Vec3 to) {
      Vec3 delta = to.subtract(from);
      double length = delta.length();
      if (!(length < 1.0D)) {
         Vec3 dir = delta.normalize();
         Quaternionf along = DisplayFx.lookAlong(DisplayFx.vec(dir));
         int packets = (int)Math.min(12.0D, length / 2.5D);
         double offset = this.random.nextDouble() * 1.5D;

         for(int i = 0; i < packets; ++i) {
            double d = Math.min(length, offset + (double)i * length / (double)Math.max(1, packets));
            Vector3f at = DisplayFx.vec(dir.scale(d));
            Vector3f ahead = DisplayFx.vec(dir.scale(Math.min(length, d + 2.0D)));
            Quaternionf a = (new Quaternionf(along)).rotateZ(0.8F).rotateX(0.6F);
            Quaternionf b = (new Quaternionf(along)).rotateZ(2.4F).rotateX(-0.6F);
            float size = 0.28F + this.random.nextFloat() * 0.12F;
            this.fx.block(i % 2 == 0 ? pal.band() : pal.core(), from, DisplayFx.Pose.box(at, a, cube(size))).key(1, DisplayFx.Pose.box(ahead, b, cube(0.0F)), 5).life(7);
         }

      }
   }

   public Entity303Fx.Laser laser(BlockState look, Vec3 from, Vec3 to) {
      Vector3f dir = DisplayFx.vec(to.subtract(from));
      DisplayFx.Handle handle = this.fx.block(look, from, DisplayFx.Pose.bar(new Vector3f(), DisplayFx.lookAlong(dir), 0.05F, 0.05F, dir.length())).forever();
      return new Entity303Fx.Laser(handle, from);
   }

   public void sigil(Entity303Fx.Palette pal, Vec3 center, Vec3 normal, float radius, int life) {
      Vector3f nz = DisplayFx.vec(normal).normalize();
      Vector3f ax = Math.abs(nz.y) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
      Vector3f u = (new Vector3f(ax)).cross(nz).normalize();
      Vector3f v = (new Vector3f(nz)).cross(u).normalize();
      this.ring(pal.band(), center, u, v, nz, radius, 0.14F, 20, life, 18.0F);
      this.ring(pal.halo(), center, u, v, nz, radius * 1.08F, 0.28F, 20, life, 18.0F);
      this.ring(pal.core(), center, u, v, nz, radius * 0.62F, 0.08F, 14, life, -26.0F);
      String[] runes = new String[]{"3", "0", "3", "◆", "3", "0", "3", "◆"};

      for(int i = 0; i < runes.length; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)runes.length;
         Vector3f pos = (new Vector3f(u)).mul((float)(Math.cos(a) * (double)radius * (double)0.8F)).add((new Vector3f(v)).mul((float)(Math.sin(a) * (double)radius * (double)0.8F)));
         Quaternionf facing = DisplayFx.basis((new Vector3f(u)).mul(-1.0F).rotateAxis((float)a, nz.x, nz.y, nz.z), (new Vector3f(v)).mul(-1.0F).rotateAxis((float)a, nz.x, nz.y, nz.z), nz);
         Vector3f lifted = (new Vector3f(pos)).add((new Vector3f(nz)).mul(0.03F));
         this.fx.text(colored(runes[i], pal.rgb()), center, DisplayFx.Pose.at(new Vector3f(), facing, 0.0F), false, 0).key(1, DisplayFx.Pose.at(lifted, facing, radius * 1.4F), 5).key(life, DisplayFx.Pose.at(new Vector3f(), facing, 0.0F), 5).life(life + 6);
      }

   }

   private void ring(BlockState state, Vec3 center, Vector3f u, Vector3f v, Vector3f n, float radius, float band, int count, int life, float degPerStep) {
      float chord = (float)(2.0D * (double)radius * Math.sin(Math.PI / (double)count)) * 1.15F;
      int step = 4;

      for(int i = 0; i < count; ++i) {
         double base = (double)i * Math.PI * 2.0D / (double)count;
         DisplayFx.Handle handle = this.fx.block(state, center, ringPose(u, v, n, base, 0.0F, band, chord * 0.2F));
         handle.key(1, ringPose(u, v, n, base, radius, band, chord), 5);

         for(int t = 6; t < life; t += step) {
            double a = base + Math.toRadians((double)(degPerStep * (float)(t - 5) / (float)step));
            handle.key(t, ringPose(u, v, n, a, radius, band, chord), step);
         }

         double end = base + Math.toRadians((double)(degPerStep * (float)(life - 5)) / (double)step);
         handle.key(life, ringPose(u, v, n, end, 0.0F, band, 0.0F), 5).life(life + 6);
      }

   }

   private static DisplayFx.Pose ringPose(Vector3f u, Vector3f v, Vector3f n, double angle, float radius, float band, float chord) {
      Vector3f radial = (new Vector3f(u)).mul((float)Math.cos(angle)).add((new Vector3f(v)).mul((float)Math.sin(angle)));
      Vector3f tangent = (new Vector3f(radial)).cross(n).normalize();
      Quaternionf rot = DisplayFx.basis(radial, n, tangent);
      return DisplayFx.Pose.box((new Vector3f(radial)).mul(radius), rot, new Vector3f(band, 0.03F, chord));
   }

   public void orb(Entity303Fx.Palette pal, Vec3 at, float size, int growTicks, int life) {
      Vector3f zero = new Vector3f();
      DisplayFx.Handle core = this.fx.block(pal.core(), at, DisplayFx.Pose.box(zero, new Quaternionf(), ZERO_SIZE));
      DisplayFx.Handle band = this.fx.block(pal.band(), at, DisplayFx.Pose.box(zero, new Quaternionf(), ZERO_SIZE));
      DisplayFx.Handle halo = this.fx.block(pal.halo(), at, DisplayFx.Pose.box(zero, new Quaternionf(), ZERO_SIZE));

      for(int t = 1; t < life; t += 4) {
         float grow = Math.min(1.0F, (float)t / (float)Math.max(1, growTicks));
         Quaternionf spin = (new Quaternionf()).rotateXYZ((float)t * 0.35F, (float)t * 0.5F, (float)t * 0.2F);
         Quaternionf spin2 = (new Quaternionf()).rotateXYZ((float)(-t) * 0.3F, (float)t * 0.4F, (float)(-t) * 0.25F);
         core.key(t, DisplayFx.Pose.box(zero, spin, cube(size * 0.45F * grow)), 4);
         band.key(t, DisplayFx.Pose.box(zero, spin2, cube(size * 0.7F * grow)), 4);
         halo.key(t, DisplayFx.Pose.box(zero, spin, cube(size * grow)), 4);
      }

      for(DisplayFx.Handle h : new DisplayFx.Handle[]{core, band, halo}) {
         h.key(life, DisplayFx.Pose.box(zero, new Quaternionf(), ZERO_SIZE), 3).life(life + 4);
      }

   }

   public void shockRing(Entity303Fx.Palette pal, Vec3 center, float fromRadius, float toRadius, int ticks) {
      Vector3f u = new Vector3f(1.0F, 0.0F, 0.0F);
      Vector3f v = new Vector3f(0.0F, 0.0F, 1.0F);
      int count = 28;

      for(int i = 0; i < count; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)count;
         float chordFrom = (float)(2.0D * (double)fromRadius * Math.sin(Math.PI / (double)count)) * 1.2F;
         float chordTo = (float)(2.0D * (double)toRadius * Math.sin(Math.PI / (double)count)) * 1.2F;
         DisplayFx.Pose start = wallPose(u, v, a, fromRadius, 0.9F, chordFrom);
         this.fx.block(pal.halo(), center, start).key(1, wallPose(u, v, a, toRadius, 0.0F, chordTo), ticks).life(ticks + 2);
         this.fx.block(pal.band(), center, wallPose(u, v, a, fromRadius, 0.35F, chordFrom)).key(1, wallPose(u, v, a, toRadius, 0.0F, chordTo), ticks).life(ticks + 2);
      }

   }

   private static DisplayFx.Pose wallPose(Vector3f u, Vector3f v, double angle, float radius, float height, float chord) {
      Vector3f radial = (new Vector3f(u)).mul((float)Math.cos(angle)).add((new Vector3f(v)).mul((float)Math.sin(angle)));
      Vector3f tangent = (new Vector3f(u)).mul((float)(-Math.sin(angle))).add((new Vector3f(v)).mul((float)Math.cos(angle)));
      Quaternionf rot = DisplayFx.basis(radial, UP, tangent);
      return DisplayFx.Pose.box((new Vector3f(radial)).mul(radius).add(0.0F, height * 0.5F, 0.0F), rot, new Vector3f(0.08F, height, chord));
   }

   public void pixels(Vec3 at, int count, float spread, Entity303Fx.Palette accent) {
      for(int i = 0; i < count; ++i) {
         BlockState var10000;
         switch (this.random.nextInt(3)) {
            case 0:
               var10000 = BLACK;
               break;
            case 1:
               var10000 = MAGENTA;
               break;
            default:
               var10000 = accent.band();
         }

         BlockState state = var10000;
         float size = 0.1F + this.random.nextFloat() * 0.22F;
         Vector3f from = new Vector3f((this.random.nextFloat() - 0.5F) * 0.6F, this.random.nextFloat() * 1.8F, (this.random.nextFloat() - 0.5F) * 0.6F);
         Vector3f to = (new Vector3f(from)).add((this.random.nextFloat() - 0.5F) * spread, (this.random.nextFloat() - 0.3F) * spread, (this.random.nextFloat() - 0.5F) * spread);
         Quaternionf rot = (new Quaternionf()).rotateXYZ(this.random.nextFloat() * 6.0F, this.random.nextFloat() * 6.0F, this.random.nextFloat() * 6.0F);
         int life = 6 + this.random.nextInt(8);
         this.fx.block(state, at, DisplayFx.Pose.box(from, new Quaternionf(), cube(size))).key(1, DisplayFx.Pose.box(to, rot, cube(0.0F)), life).life(life + 1);
      }

   }

   public void glyph(Vec3 at, String text, int rgb, double rise, int delay, int life) {
      Quaternionf none = new Quaternionf();
      this.fx.text(colored(text, rgb), at, DisplayFx.Pose.at(new Vector3f(), none, 0.0F), true, 0).key(delay, DisplayFx.Pose.at(new Vector3f(), none, 1.6F), 2).key(delay + 2, DisplayFx.Pose.at(new Vector3f(0.0F, (float)rise, 0.0F), none, 0.0F), life).life(delay + life + 3);
   }

   public DisplayFx.Handle hologram(Vec3 at, Component text, float scale, int background, int life) {
      Quaternionf none = new Quaternionf();
      return this.fx.text(text, at, DisplayFx.Pose.at(new Vector3f(), none, 0.0F), true, background).key(1, DisplayFx.Pose.at(new Vector3f(), none, scale * 1.15F), 2).key(3, DisplayFx.Pose.at(new Vector3f(), none, scale), 2).key(Math.max(4, life - 3), DisplayFx.Pose.at(new Vector3f(0.0F, 0.3F, 0.0F), none, 0.0F), 3).life(life);
   }

   public void errorStorm(Vec3 at, int count, double radius, Entity303Fx.Palette pal) {
      String[] words = new String[]{"ERROR", "NULL", "0x303", "FATAL", "404", "SEGFAULT", "NaN", "303"};

      for(int i = 0; i < count; ++i) {
         Vec3 p = at.add((this.random.nextDouble() - 0.5D) * radius * 2.0D, 0.5D + this.random.nextDouble() * 2.5D, (this.random.nextDouble() - 0.5D) * radius * 2.0D);
         int delay = 1 + this.random.nextInt(10);
         DisplayFx.Handle h = this.fx.text(colored(words[this.random.nextInt(words.length)], this.random.nextBoolean() ? pal.rgb() : 16777215), p, DisplayFx.Pose.at(new Vector3f(), new Quaternionf(), 0.0F), true, -1442840576);
         h.key(delay, DisplayFx.Pose.at(new Vector3f(), new Quaternionf(), 1.4F + this.random.nextFloat()), 1).key(delay + 6 + this.random.nextInt(6), DisplayFx.Pose.at(new Vector3f(), new Quaternionf(), 0.0F), 2).life(delay + 20);
      }

   }

   public void scanline(Entity303Fx.Palette pal, Vec3 feet, float width, float height) {
      Quaternionf none = new Quaternionf();
      this.fx.block(pal.halo(), feet, DisplayFx.Pose.box(new Vector3f(0.0F, height, 0.0F), none, new Vector3f(width, 0.04F, width))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), none, new Vector3f(width, 0.04F, width)), 8).key(9, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), none, ZERO_SIZE), 2).life(12);
      this.fx.block(pal.core(), feet, DisplayFx.Pose.box(new Vector3f(0.0F, height, 0.0F), none, new Vector3f(width * 0.8F, 0.02F, width * 0.8F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), none, new Vector3f(width * 0.8F, 0.02F, width * 0.8F)), 8).key(9, DisplayFx.Pose.box(new Vector3f(0.0F, 0.0F, 0.0F), none, ZERO_SIZE), 2).life(12);
   }

   public void corruptTile(Vec3 blockTopCorner, int warn, int life, boolean magentaFirst) {
      BlockState first = magentaFirst ? MAGENTA : BLACK;
      BlockState second = magentaFirst ? BLACK : MAGENTA;
      Quaternionf none = new Quaternionf();
      Vector3f center = new Vector3f(0.5F, 0.02F, 0.5F);
      DisplayFx.Handle h = this.fx.block(first, blockTopCorner, DisplayFx.Pose.box(center, none, new Vector3f(0.0F, 0.04F, 0.0F))).key(warn, DisplayFx.Pose.box(center, none, new Vector3f(1.01F, 0.04F, 1.01F)), 3);

      for(int t = warn + 8; t < warn + life; t += 8 + this.random.nextInt(10)) {
         h.block(t, second).block(t + 2, first);
      }

      h.key(warn + life, DisplayFx.Pose.box(center, none, new Vector3f(0.0F, 0.04F, 0.0F)), 4).life(warn + life + 5);
      this.fx.block(Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(), blockTopCorner, DisplayFx.Pose.box(center, none, new Vector3f(0.2F, 0.02F, 0.2F))).key(1, DisplayFx.Pose.box(center, none, new Vector3f(1.0F, 0.02F, 1.0F)), warn).life(warn + 1);
   }

   public void magmaEruption(Vec3 base, BiFunction<Double, Double, Double> groundAt) {
      BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
      this.spike(Entity303Fx.Palette.ORANGE, base, 1, 3.0F, magma, 16);

      for(int i = 0; i < 3; ++i) {
         double a = this.random.nextDouble() * Math.PI * 2.0D;
         Vec3 p = base.add(Math.cos(a) * 0.7D, 0.0D, Math.sin(a) * 0.7D);
         this.spike(Entity303Fx.Palette.ORANGE, p, 2 + i, 1.4F + this.random.nextFloat() * 0.8F, magma, 14);
      }

      this.starburst(Entity303Fx.Palette.ORANGE, base, 6, 1.6D, 3.0D, 14, groundAt);

      for(int i = 0; i < 7; ++i) {
         double a = this.random.nextDouble() * Math.PI * 2.0D;
         double out = 1.0D + this.random.nextDouble() * 2.2D;
         float peak = 2.5F + this.random.nextFloat() * 2.5F;
         Vector3f top = new Vector3f((float)(Math.cos(a) * out * 0.5D), peak, (float)(Math.sin(a) * out * 0.5D));
         Vector3f land = new Vector3f((float)(Math.cos(a) * out), 0.1F, (float)(Math.sin(a) * out));
         float size = 0.25F + this.random.nextFloat() * 0.3F;
         Quaternionf r1 = (new Quaternionf()).rotateXYZ(this.random.nextFloat() * 3.0F, this.random.nextFloat() * 3.0F, 0.0F);
         Quaternionf r2 = (new Quaternionf()).rotateXYZ(this.random.nextFloat() * 6.0F, this.random.nextFloat() * 6.0F, this.random.nextFloat() * 6.0F);
         BlockState chunk = i % 3 == 0 ? Blocks.SHROOMLIGHT.defaultBlockState() : magma;
         this.fx.block(chunk, base, DisplayFx.Pose.box(new Vector3f(0.0F, 0.2F, 0.0F), r1, cube(size))).key(1, DisplayFx.Pose.box(top, r2, cube(size)), 6).key(7, DisplayFx.Pose.box(land, r1, cube(size * 0.8F)), 7).key(15, DisplayFx.Pose.box(land, r2, cube(0.0F)), 4).life(20);
      }

   }

   public void spike(Entity303Fx.Palette pal, Vec3 base, int delay, float height, BlockState body, int hold) {
      double yaw = this.random.nextDouble() * Math.PI * 2.0D;
      double tilt = Math.toRadians(this.random.nextDouble() * 22.0D);
      Vector3f dir = new Vector3f((float)(Math.sin(tilt) * Math.cos(yaw)), (float)Math.cos(tilt), (float)(Math.sin(tilt) * Math.sin(yaw)));
      Quaternionf rot = DisplayFx.lookAlong(dir).rotateZ(this.random.nextFloat() * 6.0F);
      this.spikeLayer(body, base, dir, rot, 0.55F, height * 0.45F, delay, hold);
      this.spikeLayer(body, base, dir, rot, 0.3F, height, delay, hold);
      this.spikeLayer(pal.halo(), base, dir, rot, 0.38F, height * 0.85F, delay, hold);
      this.spikeLayer(pal.band(), base, dir, rot, 0.14F, height * 1.08F, delay, hold);
      this.spikeLayer(pal.core(), base, dir, rot, 0.06F, height * 1.15F, delay, hold);
   }

   private void spikeLayer(BlockState state, Vec3 anchor, Vector3f dir, Quaternionf rot, float width, float length, int delay, int hold) {
      Vector3f buried = (new Vector3f(dir)).mul(-length - 0.2F);
      Vector3f raised = (new Vector3f(dir)).mul(-0.25F);
      this.fx.block(state, anchor, DisplayFx.Pose.bar(buried, rot, width, width, length)).key(delay, DisplayFx.Pose.bar(raised, rot, width, width, length), 2).key(delay + 2 + hold, DisplayFx.Pose.bar(buried, rot, width * 0.6F, width * 0.6F, length), 6).life(delay + hold + 9);
   }

   public void starburst(Entity303Fx.Palette pal, Vec3 center, int count, double minLength, double maxLength, int hold, BiFunction<Double, Double, Double> groundAt) {
      double offset = this.random.nextDouble() * Math.PI * 2.0D;

      for(int i = 0; i < count; ++i) {
         double a = offset + (double)i * Math.PI * 2.0D / (double)count + (this.random.nextDouble() - 0.5D) * 0.5D;
         Vec3 dir = new Vec3(Math.cos(a), 0.0D, Math.sin(a));
         double length = minLength + this.random.nextDouble() * (maxLength - minLength);
         int steps = Math.max(2, (int)Math.round(length / 0.7D));
         this.crack(pal, this.jaggedPath(center, dir, steps, length / (double)steps, 0.22D, groundAt), 1, hold);
      }

   }

   private static Vector3f cube(float size) {
      return new Vector3f(size, size, size);
   }

   public static Component colored(String text, int rgb) {
      return Component.literal(text).withStyle((style) -> style.withColor(TextColor.fromRgb(rgb)).withBold(true));
   }

   public List<Vec3> jaggedPath(Vec3 start, Vec3 dir, int steps, double stepLength, double jitter, BiFunction<Double, Double, Double> groundAt) {
      List<Vec3> path = new ArrayList();
      Vec3 flat = (new Vec3(dir.x, 0.0D, dir.z)).normalize();
      Vec3 side = new Vec3(-flat.z, 0.0D, flat.x);

      for(int i = 0; i <= steps; ++i) {
         double offset = i == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 2.0D * jitter;
         Vec3 p = start.add(flat.scale((double)i * stepLength)).add(side.scale(offset));
         path.add(new Vec3(p.x, groundAt.apply(p.x, p.z), p.z));
      }

      return path;
   }

   public static final class Laser {
      private final DisplayFx.Handle handle;
      private final Vec3 anchor;

      Laser(DisplayFx.Handle handle, Vec3 anchor) {
         this.handle = handle;
         this.anchor = anchor;
      }

      public void aim(Vec3 from, Vec3 to, float thickness, int ticks) {
         Vector3f start = DisplayFx.vec(from.subtract(this.anchor));
         Vector3f dir = DisplayFx.vec(to.subtract(from));
         this.handle.moveNow(DisplayFx.Pose.bar(start, DisplayFx.lookAlong(dir), thickness, thickness, dir.length()), ticks);
      }

      public void remove() {
         this.handle.kill();
      }
   }

   public static record Palette(BlockState band, BlockState halo, BlockState core, int rgb) {
      public static final Entity303Fx.Palette RED = new Entity303Fx.Palette(Blocks.RED_CONCRETE.defaultBlockState(), Blocks.RED_STAINED_GLASS.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), 16719904);
      public static final Entity303Fx.Palette MAGENTA = new Entity303Fx.Palette(Blocks.MAGENTA_CONCRETE.defaultBlockState(), Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), 16724974);
      public static final Entity303Fx.Palette ORANGE = new Entity303Fx.Palette(Blocks.ORANGE_CONCRETE.defaultBlockState(), Blocks.ORANGE_STAINED_GLASS.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), 16747034);
      public static final Entity303Fx.Palette LIME = new Entity303Fx.Palette(Blocks.LIME_CONCRETE.defaultBlockState(), Blocks.LIME_STAINED_GLASS.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), 5635925);
   }
}
