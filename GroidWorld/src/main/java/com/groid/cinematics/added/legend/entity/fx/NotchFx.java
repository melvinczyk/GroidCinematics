package com.groid.cinematics.added.legend.entity.fx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NotchFx {
   public static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState();
   public static final BlockState WHITE = Blocks.WHITE_CONCRETE.defaultBlockState();
   public static final BlockState LIGHT = Blocks.SHROOMLIGHT.defaultBlockState();
   public static final BlockState OUTLINE = Blocks.BLACK_CONCRETE.defaultBlockState();
   private final DisplayFx fx;
   private final RandomSource random;
   public static final String[] PICKAXE = new String[]{"...owwDDoo......", "...owwGGDDoo....", "....oodGRGDDo...", "......oodRGDDo..", "........odCCDo..", ".........oEERDo.", "........khHdRDo.", ".......khHkoGRDo", "......khHk.odGDo", ".....khHk...owwo", "....khHk....owwo", "...khHk......oo.", "..khHk..........", ".khHk...........", "khHk............", ".kk............."};
   private static final int GRIP_X = 4;
   private static final int GRIP_Y = 11;

   public NotchFx(DisplayFx fx, RandomSource random) {
      this.fx = fx;
      this.random = random;
   }

   public DisplayFx raw() {
      return this.fx;
   }

   private Quaternionf randomRot() {
      return (new Quaternionf()).rotateXYZ(this.random.nextFloat() * 6.28F, this.random.nextFloat() * 6.28F, this.random.nextFloat() * 6.28F);
   }

   private BlockState sparkBlock() {
      int r = this.random.nextInt(4);
      return r == 0 ? WHITE : (r == 1 ? LIGHT : GOLD);
   }

   public void sparks(Vec3 center, int count, double spread, int life) {
      for(int i = 0; i < count; ++i) {
         float size = 0.1F + this.random.nextFloat() * 0.2F;
         Vector3f dir = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.2F, this.random.nextFloat() - 0.5F)).normalize();
         Vector3f end = (new Vector3f(dir)).mul((float)(spread * (0.5D + this.random.nextDouble() * 0.6D)));
         this.fx.block(this.sparkBlock(), center, DisplayFx.Pose.box(new Vector3f(), this.randomRot(), new Vector3f(size, size, size))).key(1, DisplayFx.Pose.box(end, this.randomRot(), new Vector3f()), life).life(life + 1);
      }

   }

   public void assemble(Vec3 center, int count, double radius, int life) {
      for(int i = 0; i < count; ++i) {
         float size = 0.12F + this.random.nextFloat() * 0.2F;
         Vector3f start = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() - 0.3F, this.random.nextFloat() - 0.5F)).normalize().mul((float)(radius * (0.6D + this.random.nextDouble() * 0.4D)));
         this.fx.block(this.sparkBlock(), center, DisplayFx.Pose.box(start, this.randomRot(), new Vector3f(size, size, size))).key(1, DisplayFx.Pose.box(new Vector3f(), this.randomRot(), new Vector3f(0.03F, 0.03F, 0.03F)), life).life(life + 1);
      }

   }

   public void outline(Vec3 min, Vec3 max, BlockState state, float thickness, int grow, int life) {
      Vec3 c = min.add(max).scale(0.5D);
      float sx = (float)(max.x - min.x);
      float sy = (float)(max.y - min.y);
      float sz = (float)(max.z - min.z);
      float hx = sx / 2.0F;
      float hy = sy / 2.0F;
      float hz = sz / 2.0F;
      Quaternionf none = new Quaternionf();

      for(int a = -1; a <= 1; a += 2) {
         for(int b = -1; b <= 1; b += 2) {
            this.edge(c, new Vector3f(0.0F, (float)a * hy, (float)b * hz), new Vector3f(sx + thickness, thickness, thickness), none, grow, life, 0);
            this.edge(c, new Vector3f((float)a * hx, 0.0F, (float)b * hz), new Vector3f(thickness, sy + thickness, thickness), none, grow, life, 1);
            this.edge(c, new Vector3f((float)a * hx, (float)b * hy, 0.0F), new Vector3f(thickness, thickness, sz + thickness), none, grow, life, 2);
         }
      }

   }

   private void edge(Vec3 anchor, Vector3f center, Vector3f size, Quaternionf rot, int grow, int life, int axis) {
      Vector3f start = new Vector3f(size);
      if (axis == 0) {
         start.x = 0.0F;
      }

      if (axis == 1) {
         start.y = 0.0F;
      }

      if (axis == 2) {
         start.z = 0.0F;
      }

      this.fx.block(OUTLINE, anchor, DisplayFx.Pose.box(center, rot, start)).key(1, DisplayFx.Pose.box(center, rot, size), Math.max(1, grow)).key(Math.max(grow + 2, life - 4), DisplayFx.Pose.box(center, rot, new Vector3f(0.0F, 0.0F, 0.0F)), 4).life(life);
   }

   public void selectBlock(BlockPos pos, int life) {
      Vec3 min = Vec3.atLowerCornerOf(pos).subtract(0.005D, 0.005D, 0.005D);
      this.outline(min, min.add(1.01D, 1.01D, 1.01D), OUTLINE, 0.04F, 1, life);
   }

   public void popBlock(BlockPos pos, BlockState state) {
      Vec3 center = Vec3.atCenterOf(pos);
      Quaternionf none = new Quaternionf();
      this.fx.block(state, center, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(0.0F, 0.0F, 0.0F))).key(1, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(1.12F, 1.12F, 1.12F)), 2).key(3, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(1.003F, 1.003F, 1.003F)), 2).life(6);
   }

   public void cracks(Vec3 ground, int count, double minLength, double maxLength, int life) {
      for(int i = 0; i < count; ++i) {
         double angle = ((double)i + this.random.nextDouble() * 0.6D) * Math.PI * 2.0D / (double)count;
         Vector3f dir = new Vector3f((float)Math.cos(angle), 0.0F, (float)Math.sin(angle));
         Quaternionf rot = DisplayFx.lookAlong(dir);
         float length = (float)(minLength + this.random.nextDouble() * (maxLength - minLength));
         float width = 0.1F + this.random.nextFloat() * 0.12F;
         Vector3f start = (new Vector3f(dir)).mul(0.3F).add(0.0F, 0.02F, 0.0F);
         this.fx.block(this.random.nextInt(3) == 0 ? LIGHT : GOLD, ground, DisplayFx.Pose.bar(start, rot, width, 0.03F, 0.0F)).key(1, DisplayFx.Pose.bar(start, rot, width, 0.03F, length), 3).key(Math.max(5, life - 8), DisplayFx.Pose.bar(start, rot, 0.0F, 0.03F, length), 8).life(life);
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

   public void groundSquare(Vec3 ground, float half, BlockState state, float thickness, int life) {
      Quaternionf none = new Quaternionf();
      float len = half * 2.0F + thickness;

      for(int s = -1; s <= 1; s += 2) {
         for(int axis = 0; axis < 2; ++axis) {
            Vector3f center = axis == 0 ? new Vector3f(0.0F, 0.03F, (float)s * half) : new Vector3f((float)s * half, 0.03F, 0.0F);
            Vector3f size = axis == 0 ? new Vector3f(len, 0.05F, thickness) : new Vector3f(thickness, 0.05F, len);
            Vector3f from = axis == 0 ? new Vector3f(0.0F, 0.05F, thickness) : new Vector3f(thickness, 0.05F, 0.0F);
            this.fx.block(state, ground, DisplayFx.Pose.box(center, none, from)).key(1, DisplayFx.Pose.box(center, none, size), 6).key(Math.max(8, life - 5), DisplayFx.Pose.box(center, none, new Vector3f(0.0F, 0.0F, 0.0F)), 5).life(life);
         }
      }

   }

   public void column(Vec3 ground, float width, float height, BlockState state, int rise, int hold, int sink) {
      Quaternionf none = new Quaternionf();
      this.fx.block(state, ground, DisplayFx.Pose.box(new Vector3f(0.0F, -height / 2.0F, 0.0F), none, new Vector3f(width, height, width))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, height / 2.0F, 0.0F), none, new Vector3f(width, height, width)), rise).key(rise + hold, DisplayFx.Pose.box(new Vector3f(0.0F, -height / 2.0F, 0.0F), none, new Vector3f(width, height, width)), sink).life(rise + hold + sink + 1);
   }

   public void thrownBlock(BlockState state, Vec3 from, Vec3 to, double arc, int flight, float size) {
      Vector3f s = new Vector3f(size, size, size);
      DisplayFx.Handle handle = this.fx.block(state, from, DisplayFx.Pose.box(new Vector3f(), new Quaternionf(), s));
      double top = Math.max(from.y, to.y) + arc;

      for(int t = 2; t <= flight; t += 2) {
         double f = (double)t / (double)flight;
         Vec3 p = parabola(from, to, top, f);
         Quaternionf rot = (new Quaternionf()).rotateXYZ((float)t * 0.35F, (float)t * 0.2F, 0.0F);
         handle.key(t - 1, DisplayFx.Pose.box(DisplayFx.vec(p.subtract(from)), rot, s), 2);
      }

      handle.life(flight + 2);
   }

   public static Vec3 parabola(Vec3 a, Vec3 b, double top, double f) {
      double x = Mth.lerp(f, a.x, b.x);
      double z = Mth.lerp(f, a.z, b.z);
      double y0 = a.y;
      double y2 = b.y;
      double y = y0 * (1.0D - f) * (1.0D - 2.0D * f) + top * 4.0D * f * (1.0D - f) + y2 * f * (2.0D * f - 1.0D);
      return new Vec3(x, y, z);
   }

   private static BlockState voxelBlock(char key) {
      BlockState var10000;
      switch (key) {
         case 'C':
            var10000 = Blocks.MOSS_BLOCK.defaultBlockState();
            break;
         case 'D':
            var10000 = Blocks.DIAMOND_BLOCK.defaultBlockState();
            break;
         case 'E':
            var10000 = Blocks.DIRT.defaultBlockState();
            break;
         case 'G':
            var10000 = GOLD;
            break;
         case 'H':
            var10000 = Blocks.SPRUCE_PLANKS.defaultBlockState();
            break;
         case 'R':
            var10000 = Blocks.REDSTONE_BLOCK.defaultBlockState();
            break;
         case 'd':
            var10000 = Blocks.HONEYCOMB_BLOCK.defaultBlockState();
            break;
         case 'h':
            var10000 = Blocks.OAK_PLANKS.defaultBlockState();
            break;
         case 'o':
            var10000 = Blocks.RAW_GOLD_BLOCK.defaultBlockState();
            break;
         case 'w':
            var10000 = Blocks.QUARTZ_BLOCK.defaultBlockState();
            break;
         default:
            var10000 = Blocks.DARK_OAK_PLANKS.defaultBlockState();
      }

      return var10000;
   }

   public void giantPickaxe(Vec3 pivot, float yawDeg, float voxel, float fromDeg, float toDeg, int build, int swing, int swingTicks, int hold) {
      Vector3f fwd = new Vector3f((float)(-Math.sin(Math.toRadians((double)yawDeg))), 0.0F, (float)Math.cos(Math.toRadians((double)yawDeg)));
      Vector3f side = new Vector3f(-fwd.z, 0.0F, fwd.x);

      for(int py = 0; py < PICKAXE.length; ++py) {
         for(int px = 0; px < PICKAXE[py].length(); ++px) {
            char key = PICKAXE[py].charAt(px);
            if (key != '.') {
               float sx = (float)(px - 4) * voxel;
               float sy = (float)(-(py - 11)) * voxel;
               float along = (sx + sy) * 0.7071F;
               float across = (sx - sy) * 0.7071F;
               BlockState state = voxelBlock(key);
               int arrive = 1 + (int)(Math.max(0.0F, along) / (12.0F * voxel) * (float)build) + this.random.nextInt(4);
               Vector3f scatter = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat(), this.random.nextFloat() - 0.5F)).normalize().mul(10.0F);
               DisplayFx.Pose start = voxelPose(along, across, voxel, fromDeg, fwd, side, 0.0F);
               DisplayFx.Handle h = this.fx.block(state, pivot, DisplayFx.Pose.box((new Vector3f(start.translation())).add(scatter), this.randomRot(), new Vector3f())).key(arrive, voxelPose(along, across, voxel, fromDeg, fwd, side, 1.0F), 6);

               for(int t = 1; t <= swingTicks; ++t) {
                  float f = (float)t / (float)swingTicks;
                  h.key(swing + t - 1, voxelPose(along, across, voxel, Mth.lerp(f * f, fromDeg, toDeg), fwd, side, 1.0F), 1);
               }

               Vector3f rest = voxelPose(along, across, voxel, toDeg, fwd, side, 1.0F).translation();
               h.key(swing + swingTicks + hold, DisplayFx.Pose.box((new Vector3f(rest)).add(0.0F, -0.6F, 0.0F), this.randomRot(), new Vector3f()), 10).life(swing + swingTicks + hold + 11);
            }
         }
      }

   }

   private static DisplayFx.Pose voxelPose(float along, float across, float voxel, float angleDeg, Vector3f fwd, Vector3f side, float scale) {
      double a = Math.toRadians((double)angleDeg);
      Vector3f shaftDir = (new Vector3f(fwd)).mul((float)Math.sin(a)).add(0.0F, (float)Math.cos(a), 0.0F);
      Vector3f acrossDir = (new Vector3f(fwd)).mul((float)Math.cos(a)).add(0.0F, (float)(-Math.sin(a)), 0.0F);
      Vector3f center = (new Vector3f(shaftDir)).mul(along).add((new Vector3f(acrossDir)).mul(across));
      Quaternionf rot = DisplayFx.basis(new Vector3f(side), new Vector3f(acrossDir), new Vector3f(shaftDir)).rotateX((float)Math.toRadians(45.0D));
      float s = voxel * 1.02F * scale;
      return DisplayFx.Pose.box(center, rot, new Vector3f(s * 1.4F, s, s));
   }

   public void tnt(Vec3 at, int fuse) {
      Quaternionf none = new Quaternionf();
      DisplayFx.Handle h = this.fx.block(Blocks.TNT.defaultBlockState(), at, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(0.0F, 0.0F, 0.0F))).key(1, DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(1.0F, 1.0F, 1.0F)), 3);
      BlockState tnt = Blocks.TNT.defaultBlockState();
      int t = 8;

      for(int gap = 10; t < fuse - 1; gap = Math.max(3, gap - 2)) {
         h.block(t, WHITE).block(t + 2, tnt);
         t += gap;
      }

      h.key(Math.max(2, fuse - 3), DisplayFx.Pose.box(new Vector3f(), none, new Vector3f(1.3F, 1.3F, 1.3F)), 3).life(fuse);
   }

   public void crumble(Vec3 center, BlockState[] states, int count, double spread, int life) {
      for(int i = 0; i < count; ++i) {
         float size = 0.25F + this.random.nextFloat() * 0.3F;
         Vector3f out = (new Vector3f(this.random.nextFloat() - 0.5F, this.random.nextFloat() * 0.6F, this.random.nextFloat() - 0.5F)).normalize().mul((float)(spread * (0.4D + this.random.nextDouble() * 0.6D)));
         Vector3f land = new Vector3f(out.x * 1.4F, -1.2F, out.z * 1.4F);
         BlockState state = states[this.random.nextInt(states.length)];
         this.fx.block(state, center, DisplayFx.Pose.box(new Vector3f(), this.randomRot(), new Vector3f(size, size, size))).key(1, DisplayFx.Pose.box(out, this.randomRot(), new Vector3f(size, size, size)), life / 3).key(life / 3 + 1, DisplayFx.Pose.box(land, this.randomRot(), new Vector3f(size * 0.6F, size * 0.6F, size * 0.6F)), life * 2 / 3 - 1).life(life);
      }

   }

   public void slashArc(Vec3 center, float yawDeg, float rollDeg, float radius, float fromDeg, float toDeg, int sweep, int life, float width) {
      Vector3f fwd = new Vector3f((float)(-Math.sin(Math.toRadians((double)yawDeg))), 0.0F, (float)Math.cos(Math.toRadians((double)yawDeg)));
      Vector3f right = new Vector3f(-fwd.z, 0.0F, fwd.x);
      double roll = Math.toRadians((double)rollDeg);
      Vector3f axis = (new Vector3f(right)).mul((float)Math.cos(roll)).add(0.0F, (float)Math.sin(roll), 0.0F);
      Vector3f normal = (new Vector3f(axis)).cross(fwd).normalize();
      int segments = Mth.clamp((int)(Math.abs(toDeg - fromDeg) / 9.0F), 8, 28);

      for(int i = 0; i < segments; ++i) {
         float f = ((float)i + 0.5F) / (float)segments;
         double th = Math.toRadians((double)Mth.lerp(f, fromDeg, toDeg));
         Vector3f radial = (new Vector3f(axis)).mul((float)Math.cos(th)).add((new Vector3f(fwd)).mul((float)Math.sin(th)));
         Vector3f tangent = (new Vector3f(axis)).mul((float)(-Math.sin(th))).add((new Vector3f(fwd)).mul((float)Math.cos(th)));
         if (toDeg < fromDeg) {
            tangent.negate();
         }

         Vector3f x = (new Vector3f(normal)).cross(tangent).normalize();
         Quaternionf rot = DisplayFx.basis(x, new Vector3f(normal), (new Vector3f(tangent)).normalize());
         float taper = (float)Math.sin(Math.PI * Math.pow((double)f, 0.8D));
         float len = (float)(Math.toRadians((double)Math.abs(toDeg - fromDeg)) * (double)radius / (double)segments) * 1.15F;
         int at = 1 + (int)(f * (float)sweep);

         for(int layer = 0; layer < 2; ++layer) {
            float w = width * taper * (layer == 0 ? 1.0F : 0.4F);
            float r = radius - (layer == 0 ? 0.0F : width * 0.15F);
            Vector3f c = (new Vector3f(radial)).mul(r);
            BlockState state = layer == 0 ? GOLD : WHITE;
            this.fx.block(state, center, DisplayFx.Pose.box(c, rot, new Vector3f(0.0F, 0.0F, len))).key(at, DisplayFx.Pose.box(c, rot, new Vector3f(w, 0.06F, len)), 1).key(at + life, DisplayFx.Pose.box((new Vector3f(radial)).mul(r + 0.3F), rot, new Vector3f(0.0F, 0.02F, len)), 4).life(at + life + 5);
         }
      }

   }

   public void gridSigil(Vec3 ground, float half, int life, BlockState state) {
      List<float[]> bars = new ArrayList();

      for(int s = -1; s <= 1; s += 2) {
         bars.add(new float[]{0.0F, (float)s * half, half * 2.0F, 0.0F});
         bars.add(new float[]{(float)s * half, 0.0F, half * 2.0F, 90.0F});
         float d = half * 0.7071F * 0.82F;
         bars.add(new float[]{(float)s * d * 0.7071F, (float)s * d * 0.7071F, half * 1.16F, -45.0F});
         bars.add(new float[]{(float)s * d * 0.7071F, (float)(-s) * d * 0.7071F, half * 1.16F, 45.0F});
         bars.add(new float[]{0.0F, (float)s * half / 3.0F, half * 2.0F, 0.0F});
         bars.add(new float[]{(float)s * half / 3.0F, 0.0F, half * 2.0F, 90.0F});
      }

      int step = 10;
      float spinPerStep = 6.0F;

      for(float[] bar : bars) {
         boolean grid = Math.abs(Math.abs(bar[0]) - half / 3.0F) < 0.01F || Math.abs(Math.abs(bar[1]) - half / 3.0F) < 0.01F;
         float thick = grid ? 0.08F : 0.16F;
         DisplayFx.Handle h = this.fx.block(state, ground, sigilPose(bar, 0.0F, thick, 0.0F));
         h.key(1, sigilPose(bar, 0.0F, thick, 1.0F), 6);

         for(int t = step; t < life - 6; t += step) {
            h.key(t, sigilPose(bar, (float)t / (float)step * spinPerStep, thick, 1.0F), step);
         }

         h.key(life - 6, sigilPose(bar, (float)life / (float)step * spinPerStep, 0.0F, 1.0F), 6).life(life);
      }

      Quaternionf none = new Quaternionf();

      for(int sx = -1; sx <= 1; sx += 2) {
         for(int sz = -1; sz <= 1; sz += 2) {
            Vector3f c = new Vector3f((float)sx * half, 0.2F, (float)sz * half);
            this.fx.block(LIGHT, ground, DisplayFx.Pose.box(c, none, new Vector3f())).key(1, DisplayFx.Pose.box(c, none, new Vector3f(0.4F, 0.4F, 0.4F)), 5).key(life - 5, DisplayFx.Pose.box(c, none, new Vector3f()), 5).life(life);
         }
      }

   }

   private static DisplayFx.Pose sigilPose(float[] bar, float spinDeg, float thick, float grow) {
      double a = Math.toRadians((double)spinDeg);
      float cx = (float)((double)bar[0] * Math.cos(a) - (double)bar[1] * Math.sin(a));
      float cz = (float)((double)bar[0] * Math.sin(a) + (double)bar[1] * Math.cos(a));
      Quaternionf rot = (new Quaternionf()).rotateY((float)Math.toRadians((double)(-(bar[3] + spinDeg))));
      return DisplayFx.Pose.box(new Vector3f(cx, 0.03F, cz), rot, new Vector3f(bar[2] * grow, 0.04F, thick));
   }

   public void travellingWall(Vec3 ground, float from, float to, int ticks, BlockState state, float height, float thickness) {
      int segments = 56;

      for(int i = 0; i < segments; ++i) {
         double a = (double)i * Math.PI * 2.0D / (double)segments;
         Quaternionf rot = (new Quaternionf()).rotateY((float)(-a));
         this.fx.block(state, ground, wallSegment(a, from, segments, rot, 0.0F, thickness)).key(1, wallSegment(a, from, segments, rot, height, thickness), 3).key(4, wallSegment(a, to, segments, rot, height, thickness), Math.max(1, ticks - 4)).key(ticks + 1, wallSegment(a, to, segments, rot, 0.0F, thickness), 4).life(ticks + 6);
      }

   }

   private static DisplayFx.Pose wallSegment(double angle, float radius, int segments, Quaternionf rot, float height, float thickness) {
      float length = (float)((Math.PI * 2D) * (double)radius / (double)segments) * 1.06F;
      Vector3f center = new Vector3f((float)(Math.cos(angle) * (double)radius), height / 2.0F, (float)(Math.sin(angle) * (double)radius));
      return DisplayFx.Pose.box(center, rot, new Vector3f(thickness, Math.max(0.001F, height), Math.max(0.01F, length)));
   }

   public void redstoneLine(Vec3 from, Vec3 to, int lightFrom, int lightTo, int life) {
      Vec3 d = to.subtract(from);
      double len = Math.sqrt(d.x * d.x + d.z * d.z);
      int pieces = Math.max(1, (int)Math.ceil(len));
      Vector3f dir = new Vector3f((float)(d.x / len), 0.0F, (float)(d.z / len));
      Quaternionf rot = DisplayFx.lookAlong(dir);
      BlockState dark = Blocks.RED_TERRACOTTA.defaultBlockState();
      BlockState lit = Blocks.REDSTONE_BLOCK.defaultBlockState();

      for(int i = 0; i < pieces; ++i) {
         float f = (float)i / (float)pieces;
         Vec3 at = from.add(d.scale((double)f));
         Vector3f start = new Vector3f(0.0F, 0.03F, 0.0F);
         float l = (float)(len / (double)pieces) * 1.02F;
         this.fx.block(dark, at, DisplayFx.Pose.bar(start, rot, 0.0F, 0.04F, l)).key(1 + i / 2, DisplayFx.Pose.bar(start, rot, 0.18F, 0.04F, l), 2).block(lightFrom + (int)(f * (float)(lightTo - lightFrom)), lit).key(life - 4, DisplayFx.Pose.bar(start, rot, 0.0F, 0.04F, l), 4).life(life);
      }

   }

   public void piston(Vec3 at, Vector3f facing, float size, int extend, int retract, int life) {
      Quaternionf rot = DisplayFx.lookAlong((new Vector3f(facing)).negate());
      Vector3f s = new Vector3f(size, size, size);
      this.fx.block(Blocks.PISTON.defaultBlockState(), at, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f())).key(1, DisplayFx.Pose.box(new Vector3f(), rot, (new Vector3f(s)).mul(1.1F)), 3).key(4, DisplayFx.Pose.box(new Vector3f(), rot, s), 2).key(life - 4, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f()), 4).life(life);
      BlockState head = Blocks.PISTON_HEAD.defaultBlockState();
      Vector3f in = (new Vector3f(facing)).normalize().mul(size * 0.02F);
      Vector3f out = (new Vector3f(facing)).normalize().mul(size);
      this.fx.block(head, at, DisplayFx.Pose.box(in, rot, new Vector3f())).key(4, DisplayFx.Pose.box(in, rot, (new Vector3f(s)).mul(0.98F)), 2).key(extend, DisplayFx.Pose.box(out, rot, (new Vector3f(s)).mul(0.98F)), 2).key(retract, DisplayFx.Pose.box(in, rot, (new Vector3f(s)).mul(0.98F)), 4).key(life - 4, DisplayFx.Pose.box(in, rot, new Vector3f()), 4).life(life);
   }

   public DisplayFx.Handle facingBlock(BlockState state, Vec3 at, Vector3f facing, float size, int life) {
      Quaternionf rot = DisplayFx.lookAlong((new Vector3f(facing)).negate());
      return this.fx.block(state, at, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f())).key(1, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(size * 1.15F, size * 1.15F, size * 1.15F)), 3).key(4, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f(size, size, size)), 2).key(life - 4, DisplayFx.Pose.box(new Vector3f(), rot, new Vector3f()), 4).life(life);
   }

   public void hingedBar(BlockState state, Vec3 pivot, Vector3f from, Vector3f to, float width, float length, int appear, int swing, int swingTicks, int life) {
      DisplayFx.Handle h = this.fx.block(state, pivot, DisplayFx.Pose.bar(new Vector3f(), DisplayFx.lookAlong(from), width, width, 0.0F)).key(appear, DisplayFx.Pose.bar(new Vector3f(), DisplayFx.lookAlong(from), width, width, length), 6);
      Vector3f a = (new Vector3f(from)).normalize();
      Vector3f b = (new Vector3f(to)).normalize();

      for(int t = 1; t <= swingTicks; ++t) {
         float f = (float)t / (float)swingTicks;
         Vector3f dir = (new Vector3f(a)).lerp(b, f * f).normalize();
         h.key(swing + t - 1, DisplayFx.Pose.bar(new Vector3f(), DisplayFx.lookAlong(dir), width, width, length), 1);
      }

      h.key(life - 6, DisplayFx.Pose.bar(new Vector3f(), DisplayFx.lookAlong(b), 0.0F, 0.0F, length), 6).life(life);
   }

   public void part(BlockState state, Vec3 anchor, Vector3f center, Quaternionf rot, Vector3f size, int appear, int life) {
      this.fx.block(state, anchor, DisplayFx.Pose.box((new Vector3f(center)).add(0.0F, -size.y / 2.0F, 0.0F), rot, new Vector3f(size.x, 0.0F, size.z))).key(appear, DisplayFx.Pose.box(center, rot, size), 5).key(life - 5, DisplayFx.Pose.box(center, rot, new Vector3f()), 5).life(life);
   }

   public void anvil(Vec3 ground, float height, int drop, float size) {
      Quaternionf rot = (new Quaternionf()).rotateY(this.random.nextFloat() * 6.28F);
      Vector3f s = new Vector3f(size, size, size);
      Vector3f top = new Vector3f(0.0F, height, 0.0F);
      Vector3f landed = new Vector3f(0.0F, size / 2.0F, 0.0F);
      this.fx.block(Blocks.ANVIL.defaultBlockState(), ground, DisplayFx.Pose.box(top, rot, new Vector3f())).key(1, DisplayFx.Pose.box(top, rot, s), 4).key(drop, DisplayFx.Pose.box(landed, rot, s), 4).key(drop + 14, DisplayFx.Pose.box(new Vector3f(0.0F, -0.2F, 0.0F), rot, new Vector3f()), 5).life(drop + 20);
   }

   public void tile(Vec3 center, float size, BlockState a, BlockState b, int life) {
      Quaternionf none = new Quaternionf();
      DisplayFx.Handle h = this.fx.block(a, center, DisplayFx.Pose.box(new Vector3f(0.0F, 0.03F, 0.0F), none, new Vector3f(0.0F, 0.04F, 0.0F))).key(1, DisplayFx.Pose.box(new Vector3f(0.0F, 0.03F, 0.0F), none, new Vector3f(size, 0.04F, size)), 3);

      for(int t = 4; t < life - 3; t += 4) {
         h.block(t, t / 4 % 2 == 0 ? a : b);
      }

      h.key(life - 3, DisplayFx.Pose.box(new Vector3f(0.0F, 0.03F, 0.0F), none, new Vector3f(0.0F, 0.04F, 0.0F)), 3).life(life);
   }
}
