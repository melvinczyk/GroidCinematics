package com.groid.cinematics.added.legend.client.fx;

import com.groid.cinematics.added.legend.particle.NaeusFxOptions;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NaeusFxParticles {
   private static final float PIXEL = 0.125F;
   private static final float CRACK_STEP = 0.1875F;
   private static final int[][] RAMPS = new int[][]{{16777215, 15779071, 12479743, 9057768, 5905328, 3412090}, {15269887, 9238015, 3131112, 1345712, 742773}, {4857734, 2756437, 1509172, 721690}, {14208944, 11576968, 8287582, 5195833}, {16774336, 16765024, 16748576, 14699024, 10101256, 4853766}, {16756800, 14703120, 9054728, 3806216}, {6971998, 4867138, 3025450, 1710104}, {10132122, 6974058, 4539717, 2236962}};
   private static final int FIRST_LAVA_RAMP = 4;
   private static final int COLUMN_RISE = 3;
   private static final int COLUMN_FALL = 6;
   private static final int AGE_STEP = 3;
   private static final int RING_FADE = 6;
   private static final float OVERLAP = 1.2F;
   private static final double CLEAR_VIEW = 1.5D;
   private static final int[] BAYER = new int[]{0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
   private static final Map<Integer, Integer> GENERATION = new HashMap();
   private static final ParticleRenderType FLAT = new ParticleRenderType() {
      public void begin(BufferBuilder builder, TextureManager textures) {
         RenderSystem.depthMask(true);
         RenderSystem.disableCull();
         RenderSystem.disableBlend();
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      }

      public void end(Tesselator tesselator) {
         tesselator.end();
         RenderSystem.enableCull();
      }

      public String toString() {
         return "groidcinematics:lb_naeus_fx";
      }
   };

   private static void vertex(VertexConsumer out, float x, float y, float z, int rgb) {
      out.vertex((double)x, (double)y, (double)z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255).endVertex();
   }

   private static void square(VertexConsumer out, Vec3 cam, Vector3f right, Vector3f up, double wx, double wy, double wz, float s, int rgb) {
      float half = s * 0.5F;
      float x = (float)(wx - cam.x) + half;
      float y = (float)(wy - cam.y) + half;
      float z = (float)(wz - cam.z) + half;
      float size = half * 1.2F;
      float rx = right.x * size;
      float ry = right.y * size;
      float rz = right.z * size;
      float ux = up.x * size;
      float uy = up.y * size;
      float uz = up.z * size;
      vertex(out, x - rx + ux, y - ry + uy, z - rz + uz, rgb);
      vertex(out, x + rx + ux, y + ry + uy, z + rz + uz, rgb);
      vertex(out, x + rx - ux, y + ry - uy, z + rz - uz, rgb);
      vertex(out, x - rx - ux, y - ry - uy, z - rz - uz, rgb);
   }

   private static void flat(VertexConsumer out, Vec3 cam, double wx, double wy, double wz, float s, int rgb) {
      float x0 = (float)(wx - cam.x);
      float y = (float)(wy - cam.y);
      float z0 = (float)(wz - cam.z);
      vertex(out, x0, y, z0, rgb);
      vertex(out, x0 + s, y, z0, rgb);
      vertex(out, x0 + s, y, z0 + s, rgb);
      vertex(out, x0, y, z0 + s, rgb);
   }

   private static float dither(int x, int y, int z) {
      return (float)BAYER[(x + z & 3) * 4 + (y - z & 3)] / 16.0F;
   }

   private static float noise(int a, int b, int seed) {
      int h = a * 73856093 ^ b * 19349663 ^ seed * 83492791;
      h ^= h >>> 13;
      h *= 1274126177;
      return (float)(h >>> 8 & 1023) / 1024.0F;
   }

   private static Particle arc(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
      double yaw = Math.toRadians((double)o.a());
      double roll = Math.toRadians((double)o.b());
      float radius = o.c();
      float from = o.d();
      float to = o.e();
      float width = o.h();
      int sweep = (int)o.f();
      int life = (int)o.g();
      double fx = -Math.sin(yaw);
      double fz = Math.cos(yaw);
      double ax = -fz * Math.cos(roll);
      double ay = Math.sin(roll);
      double az = fx * Math.cos(roll);
      int[] ramp = RAMPS[Mth.clamp(o.ramp(), 0, RAMPS.length - 1)];
      NaeusFxParticles.Raster raster = new NaeusFxParticles.Raster(0.125F, x, y, z);
      float spanRad = (float)Math.toRadians((double)Math.abs(to - from));
      int steps = Math.max(8, (int)(spanRad * radius / 0.0625F));

      for(int i = 0; i < steps; ++i) {
         float f = ((float)i + 0.5F) / (float)steps;
         double th = Math.toRadians((double)Mth.lerp(f, from, to));
         double rx = ax * Math.cos(th) + fx * Math.sin(th);
         double ry = ay * Math.cos(th);
         double rz = az * Math.cos(th) + fz * Math.sin(th);
         float w = width * (float)Math.sin(Math.PI * Math.pow((double)f, 0.8D));
         int across = (int)(w / 0.0625F);
         int at = 1 + (int)(f * (float)sweep);

         for(int j = 0; j <= across; ++j) {
            float d = across == 0 ? 0.3F : (float)j / (float)across;
            float r = radius + w * 0.5F - d * w;
            int step = d < 0.08F ? 0 : (d < 0.22F ? 1 : (d < 0.62F ? 2 : (d < 0.88F ? 3 : 4)));
            raster.put(x + rx * (double)r, y + ry * (double)r, z + rz * (double)r, ramp, step, at, at + life, 5);
         }
      }

      return new NaeusFxParticles.Cells(level, x, y, z, o, raster, false, 3);
   }

   private static void bar(NaeusFxParticles.Raster raster, double x, double y, double z, Vec3 dir, float length, float width, boolean taperStart, int[] ramp, int growTicks, int goneFrom, int goneRun, int fade) {
      Vec3 u = Math.abs(dir.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : dir.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
      Vec3 v = dir.cross(u).normalize();
      int steps = Math.max(2, (int)(length / 0.0625F));

      for(int i = 0; i <= steps; ++i) {
         float t = (float)i / (float)steps;
         float taper = Math.min(1.0F, (1.0F - t) * 4.0F);
         if (taperStart) {
            taper = Math.min(taper, t * 4.0F);
         }

         float half = width * 0.5F * taper;
         int across = (int)(half / 0.0625F);
         int at = 1 + (int)(t * (float)growTicks);
         int gone = goneFrom + (int)(t * (float)goneRun);
         double px = x + dir.x * (double)length * (double)t;
         double py = y + dir.y * (double)length * (double)t;
         double pz = z + dir.z * (double)length * (double)t;

         for(int a = -across; a <= across; ++a) {
            for(int b = -across; b <= across; ++b) {
               float d = across == 0 ? 0.5F : Mth.sqrt((float)(a * a + b * b)) / (float)across;
               if (!(d > 1.05F)) {
                  double oa = (double)((float)a * 0.125F * 0.5F);
                  double ob = (double)((float)b * 0.125F * 0.5F);
                  int step = d < 0.3F ? 0 : (d < 0.65F ? 2 : 3);
                  raster.put(px + u.x * oa + v.x * ob, py + u.y * oa + v.y * ob, pz + u.z * oa + v.z * ob, ramp, step, at, gone, fade);
               }
            }
         }
      }

   }

   private static Particle lance(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
      Vec3 dir = new Vec3((double)o.a(), (double)o.b(), (double)o.c());
      NaeusFxParticles.Raster raster = new NaeusFxParticles.Raster(0.125F, x, y, z);
      bar(raster, x, y, z, dir, o.d(), 0.34F, false, RAMPS[Mth.clamp(o.ramp(), 0, RAMPS.length - 1)], 2, 3 + (int)o.e(), 5, 2);
      return new NaeusFxParticles.Cells(level, x, y, z, o, raster, false, 3);
   }

   private static Particle cut(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
      Vec3 delta = new Vec3((double)o.a(), (double)o.b(), (double)o.c());
      float length = (float)delta.length();
      if (length < 0.01F) {
         return null;
      } else {
         NaeusFxParticles.Raster raster = new NaeusFxParticles.Raster(0.125F, x, y, z);
         bar(raster, x, y, z, delta.normalize(), length, o.d(), true, RAMPS[Mth.clamp(o.ramp(), 0, RAMPS.length - 1)], 0, 1 + (int)o.e(), 0, 5);
         return new NaeusFxParticles.Cells(level, x, y, z, o, raster, false, 3);
      }
   }

   private static Particle cracks(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
      int count = (int)o.a();
      int life = (int)o.d();
      float min = o.b();
      float max = o.c();
      NaeusFxParticles.Raster raster = new NaeusFxParticles.Raster(0.125F, x, y, z);

      for(int i = 0; i < count; ++i) {
         double angle = ((double)i + level.random.nextDouble() * 0.6D) * Math.PI * 2.0D / (double)count;
         float length = min + level.random.nextFloat() * (max - min);
         int[] ramp = o.ramp() >= 4 ? RAMPS[o.ramp()] : RAMPS[level.random.nextInt(3) == 0 ? 1 : 0];
         walk(raster, level, x + Math.cos(angle) * 0.3D, z + Math.sin(angle) * 0.3D, y, angle, length, ramp, life, true);
      }

      return new NaeusFxParticles.Cells(level, x, y, z, o, raster, true, 0);
   }

   private static Particle column(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
      float height = o.a();
      float width = o.b();
      int life = (int)o.c();
      int[] ramp = RAMPS[Mth.clamp(o.ramp(), 0, RAMPS.length - 1)];
      int seed = level.random.nextInt();
      NaeusFxParticles.Raster raster = new NaeusFxParticles.Raster(0.125F, x, y, z);
      int layers = Math.max(2, (int)(height / 0.125F));

      for(int i = 0; i < layers; ++i) {
         float t = (float)i / (float)layers;
         float r = width * 0.5F * (t < 0.75F ? 1.0F : 1.0F - (t - 0.75F) * 3.0F);
         int around = Math.max(6, (int)(((float)Math.PI * 2F) * r / 0.1125F));
         int at = 1 + (int)(t * 3.0F);
         int gone = at + life + (int)((1.0F - t) * 6.0F);

         for(int c = 0; c < around; ++c) {
            float a = ((float)Math.PI * 2F) * (float)c / (float)around;
            float rr = r * (0.85F + noise(i / 4, c, seed) * 0.3F);
            float n = noise(i / 2, c / 2, seed + 1);
            int step = n < 0.04F ? 0 : (n < 0.18F ? 1 : (n < 0.6F ? 2 : (n < 0.9F ? 3 : 4)));
            raster.put(x + (double)(Mth.cos(a) * rr), y + (double)((float)i * 0.125F), z + (double)(Mth.sin(a) * rr), ramp, step, at, gone, 4);
         }
      }

      return new NaeusFxParticles.Cells(level, x, y, z, o, raster, false, 0);
   }

   private static Particle fissure(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
      float length = o.c();
      int delay = (int)o.d();
      int grow = (int)o.e();
      int life = (int)o.f();
      double straight = Math.atan2((double)o.b(), (double)o.a());
      int[] ramp = RAMPS[Mth.clamp(o.ramp(), 0, RAMPS.length - 1)];
      NaeusFxParticles.Raster raster = new NaeusFxParticles.Raster(0.125F, x, y, z);
      int steps = Math.max(2, (int)(length / 0.1875F));
      double px = x;
      double pz = z;
      double heading = straight;

      for(int s = 0; s < steps; ++s) {
         float t = (float)s / (float)steps;
         int at = 1 + delay + (int)(t * (float)grow);
         int gone = delay + life;
         double dx = Math.cos(heading);
         double dz = Math.sin(heading);

         for(float along = 0.0F; along < 0.1875F; along += 0.0625F) {
            double qx = px + dx * (double)along;
            double qz = pz + dz * (double)along;
            raster.put(qx, y, qz, ramp, 1, at, gone, 8);
            raster.put(qx - dz * 0.125D, y, qz + dx * 0.125D, ramp, 3, at, gone, 8);
            raster.put(qx + dz * 0.125D, y, qz - dx * 0.125D, ramp, 4, at, gone, 8);
         }

         if (s % 11 == 7) {
            walk(raster, level, px, pz, y, straight + (level.random.nextBoolean() ? 0.8D : -0.8D), 0.8F + level.random.nextFloat(), ramp, life, false);
         }

         px += dx * 0.1875D;
         pz += dz * 0.1875D;
         heading = straight + (heading - straight) * 0.7D + (double)((level.random.nextFloat() - 0.5F) * 0.8F);
      }

      return new NaeusFxParticles.Cells(level, x, y, z, o, raster, true, 0);
   }

   private static void walk(NaeusFxParticles.Raster raster, ClientLevel level, double x, double z, double y, double heading, float length, int[] ramp, int life, boolean branch) {
      int steps = Math.max(2, (int)(length / 0.1875F));
      int fork = branch ? steps / 3 + level.random.nextInt(Math.max(1, steps / 3)) : -1;
      int gone = Math.max(5, life - 8);

      for(int s = 0; s < steps; ++s) {
         float t = (float)s / (float)steps;
         int step = t < 0.12F ? 1 : (t < 0.6F ? 2 : 3);
         int at = 1 + (int)(t * 3.0F);
         double dx = Math.cos(heading);
         double dz = Math.sin(heading);

         for(float along = 0.0F; along < 0.1875F; along += 0.0625F) {
            double px = x + dx * (double)along;
            double pz = z + dz * (double)along;
            raster.put(px, y, pz, ramp, step, at, gone, 8);
            if (t < 0.5F) {
               raster.put(px - dz * 0.125D, y, pz + dx * 0.125D, ramp, step + 1, at, gone, 8);
            }
         }

         if (s == fork) {
            walk(raster, level, x, z, y, heading + (level.random.nextBoolean() ? 0.9D : -0.9D), length * 0.35F, ramp, life, false);
         }

         heading += (double)((level.random.nextFloat() - 0.5F) * 0.9F);
         x += dx * 0.1875D;
         z += dz * 0.1875D;
      }

   }

   private NaeusFxParticles() {
   }

   private static final class Cells extends NaeusFxParticles.Fx {
      private final NaeusFxParticles.Pixel[] pixels;
      private final float size;
      private final boolean ground;
      private final int ageStep;

      Cells(ClientLevel level, double x, double y, double z, NaeusFxOptions o, NaeusFxParticles.Raster raster, boolean ground, int ageStep) {
         super(level, x, y, z, o, 0);
         this.pixels = (NaeusFxParticles.Pixel[])raster.pixels.values().toArray(new NaeusFxParticles.Pixel[0]);
         this.size = raster.size;
         this.ground = ground;
         this.ageStep = ageStep;

         for(NaeusFxParticles.Pixel pixel : this.pixels) {
            this.lifetime = Math.max(this.lifetime, pixel.gone);
         }

      }

      public void render(VertexConsumer out, Camera camera, float partialTicks) {
         Vec3 cam = camera.getPosition();
         Quaternionf rotation = camera.rotation();
         Vector3f right = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
         Vector3f up = rotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));

         for(NaeusFxParticles.Pixel p : this.pixels) {
            if (this.age >= p.at && this.age < p.gone) {
               int step = this.ageStep > 0 ? p.step + (this.age - p.at) / this.ageStep : p.step;
               int rgb = p.ramp[Math.min(step, p.ramp.length - 1)];
               if (this.ground) {
                  NaeusFxParticles.flat(out, cam, (double)((float)p.x * this.size), this.y + 0.03D, (double)((float)p.z * this.size), this.size, rgb);
               } else if (cam.distanceToSqr((double)((float)p.x * this.size), (double)((float)p.y * this.size), (double)((float)p.z * this.size)) > 2.25D) {
                  NaeusFxParticles.square(out, cam, right, up, (double)((float)p.x * this.size), (double)((float)p.y * this.size), (double)((float)p.z * this.size), this.size, rgb);
               }
            }
         }

      }
   }

   private abstract static class Fx extends Particle {
      final int[] ramp;
      final int owner;
      final int generation;

      Fx(ClientLevel level, double x, double y, double z, NaeusFxOptions o, int life) {
         super(level, x, y, z);
         this.ramp = NaeusFxParticles.RAMPS[Mth.clamp(o.ramp(), 0, NaeusFxParticles.RAMPS.length - 1)];
         this.owner = o.owner();
         this.generation = NaeusFxParticles.GENERATION.getOrDefault(this.owner, 0);
         this.lifetime = life;
         this.hasPhysics = false;
         this.gravity = 0.0F;
      }

      int color(int step) {
         return this.ramp[Math.min(step, this.ramp.length - 1)];
      }

      public ParticleRenderType getRenderType() {
         return NaeusFxParticles.FLAT;
      }

      public boolean shouldCull() {
         return false;
      }

      public void tick() {
         if (this.age++ >= this.lifetime || NaeusFxParticles.GENERATION.getOrDefault(this.owner, 0) != this.generation) {
            this.remove();
         }

      }
   }

   private static final class Hand extends NaeusFxParticles.Fx {
      private static final float[] FINGER_LENGTH = new float[]{0.85F, 1.05F, 1.0F, 0.8F};
      private static final float[] BONE_LENGTH = new float[]{4.2F, 3.2F, 2.6F};
      private static final float SPACING = 2.6F;
      private static final float PALM = 6.0F;
      private static final float WIDTH = 1.5F;
      private static final float WRIST_LOW = -1.5F;
      private static final float WRIST_HIGH = 0.12F;
      private static final int[] BONES = new int[]{14342867, 12763834, 10526872};
      private static final int[] JOINTS = new int[]{9737356, 8421496, 7237222};
      private static final int[] CLAWS = new int[]{4860550, 4071540, 3151964};
      private static final int[] TIPS = new int[]{11563263, 10114544, 9061856};
      private static final Vector3f SUN = (new Vector3f(-0.35F, 0.8F, 0.48F)).normalize();
      private static final float NEAR_HAND = 1.25F;
      private final int delay;
      private final int stay;
      private final int seed;
      private final float yaw;
      private final float size;
      private final float flip;
      private final float leanX;
      private final float leanZ;
      private final Vector3f corner = new Vector3f();
      private final Vector3f du = new Vector3f();
      private final Vector3f dv = new Vector3f();
      private final Vector3f normal = new Vector3f();
      private final Vector3f center = new Vector3f();
      private VertexConsumer out;
      private float lightLevel;
      private int part;

      Hand(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
         super(level, x, y, z, o, (int)o.a() + (int)o.b());
         this.delay = (int)o.a();
         this.stay = (int)o.b();
         this.seed = this.random.nextInt();
         this.yaw = (float)Math.toRadians((double)(o.c() + (this.random.nextFloat() - 0.5F) * 50.0F));
         this.size = 0.8F + this.random.nextFloat() * 0.2F;
         this.flip = this.random.nextBoolean() ? 1.0F : -1.0F;
         this.leanX = (this.random.nextFloat() * 18.0F + 2.0F) * ((float)Math.PI / 180F);
         this.leanZ = (this.random.nextFloat() - 0.5F) * 24.0F * ((float)Math.PI / 180F);
      }

      public void tick() {
         super.tick();
         if (this.age == this.delay + 1) {
            BlockState under = this.level.getBlockState(BlockPos.containing(this.x, this.y - 0.5D, this.z));

            for(int i = 0; i < 14 && !under.isAir(); ++i) {
               this.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, under), this.x + (this.random.nextDouble() - 0.5D) * 0.7D, this.y + 0.1D, this.z + (this.random.nextDouble() - 0.5D) * 0.7D, (this.random.nextDouble() - 0.5D) * 0.3D, 0.1D + this.random.nextDouble() * 0.3D, (this.random.nextDouble() - 0.5D) * 0.3D);
            }
         }

      }

      public void render(VertexConsumer out, Camera camera, float partialTicks) {
         int lit = this.age - this.delay;
         if (lit >= 0) {
            float t = (float)lit + partialTicks;
            Vec3 cam = camera.getPosition();
            this.hole(out, cam, Math.min(1.0F, Math.min(t / 3.0F, ((float)this.stay - t) / 4.0F)));
            if (!(cam.distanceToSqr(this.x, cam.y, this.z) < 1.5625D)) {
               this.out = out;
               this.lightLevel = this.brightness(partialTicks);
               this.part = 0;
               float riseTime = Math.max(2.0F, Math.min(6.0F, (float)this.stay * 0.25F));
               float sinkTime = Math.min(8.0F, (float)this.stay * 0.3F);
               float sinkAt = (float)this.stay - sinkTime;
               float height = easeOutBack(Math.min(1.0F, t / riseTime));
               if (t > sinkAt) {
                  float s = (t - sinkAt) / sinkTime;
                  height *= 1.0F - s * s;
               }

               float tremble = Mth.sin(t * 0.9F + (float)this.seed) * 0.05F;
               float unit = this.size / 16.0F;
               Matrix4f root = (new Matrix4f()).translate((float)(this.x - cam.x), (float)(this.y - cam.y) + Mth.lerp(height, -1.5F, 0.12F), (float)(this.z - cam.z)).rotateY(-this.yaw + tremble).rotateX(this.leanX + tremble * 0.6F).rotateZ(this.leanZ).scale(this.flip * unit, unit, unit);
               this.box(root, -2.6F, -8.0F, -0.9F, -0.9F, 0.0F, 0.9F, BONES, false);
               this.box(root, 0.9F, -8.0F, -0.9F, 2.6F, 0.0F, 0.9F, BONES, false);
               float half = 4.6499996F;
               this.box(root, -half + 0.4F, 0.0F, -1.1F, half - 0.4F, 2.0F, 1.1F, JOINTS, false);
               float clenchAt = riseTime + (sinkAt - riseTime) * 0.45F;

               for(int i = 0; i < 4; ++i) {
                  float tipX = ((float)i - 1.5F) * 2.6F;
                  float baseX = tipX * 0.6F;
                  float dx = tipX - baseX;
                  Matrix4f palm = (new Matrix4f(root)).translate(baseX, 2.0F, 0.0F).rotateZ((float)(-Math.atan2((double)dx, 6.0D)));
                  this.box(palm, -0.67499995F, 0.0F, -0.6F, 0.67499995F, Mth.sqrt(dx * dx + 36.0F), 0.6F, BONES, false);
                  float close = Mth.clamp((t - clenchAt - (float)i * 2.0F) / 3.0F, 0.0F, 1.0F);
                  float curl = Mth.lerp(close, 0.12F, 0.52F) + Mth.sin(t * 0.7F + (float)i * 2.0F + (float)this.seed) * 0.05F;
                  float spread = ((float)i - 1.5F) * -0.16F * (1.0F - close * 0.4F);
                  Matrix4f joint = (new Matrix4f(root)).translate(tipX, 8.0F, 0.0F).rotateZ(spread);
                  this.finger(joint, curl, Mth.lerp(close, 0.35F, 0.85F), FINGER_LENGTH[i], 3);
               }

               float thumbClose = Mth.clamp((t - clenchAt - 8.0F) / 3.0F, 0.0F, 1.0F);
               Matrix4f thumb = (new Matrix4f(root)).translate(-half - 0.3F, 2.4F, 0.4F).rotateZ(Mth.lerp(thumbClose, 0.85F, 0.45F));
               this.finger(thumb, Mth.lerp(thumbClose, 0.15F, 0.6F), 0.5F, 0.85F, 2);
            }
         }
      }

      private void finger(Matrix4f joint, float curl, float clawBend, float scale, int bones) {
         float w = 1.5F;

         for(int b = 0; b < bones; ++b) {
            float length = BONE_LENGTH[b + BONE_LENGTH.length - bones] * scale;
            joint.rotateX(curl * (1.0F + (float)b * 0.15F));
            this.box(joint, -w * 0.5F, 0.0F, -w * 0.5F, w * 0.5F, length, w * 0.5F, BONES, false);
            this.box(joint, -w * 0.62F, -0.35F, -w * 0.62F, w * 0.62F, 0.35F, w * 0.62F, JOINTS, false);
            joint.translate(0.0F, length, 0.0F);
            w *= 0.9F;
         }

         joint.rotateX(clawBend * 0.6F);
         float claw = 2.4F * scale;
         this.box(joint, -w * 0.42F, 0.0F, -w * 0.42F, w * 0.42F, claw, w * 0.42F, CLAWS, false);
         joint.translate(0.0F, claw, 0.0F).rotateX(clawBend * 0.5F);
         this.box(joint, -w * 0.25F, 0.0F, -w * 0.25F, w * 0.25F, claw * 0.85F, w * 0.25F, TIPS, true);
      }

      private void box(Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, int[] tones, boolean glow) {
         float w = x1 - x0;
         float h = y1 - y0;
         float d = z1 - z0;
         ++this.part;
         this.face(m, x0, y0, z1, w, 0.0F, 0.0F, 0.0F, h, 0.0F, 0.0F, 0.0F, 1.0F, tones, glow, 0);
         this.face(m, x1, y0, z0, -w, 0.0F, 0.0F, 0.0F, h, 0.0F, 0.0F, 0.0F, -1.0F, tones, glow, 1);
         this.face(m, x1, y0, z1, 0.0F, 0.0F, -d, 0.0F, h, 0.0F, 1.0F, 0.0F, 0.0F, tones, glow, 2);
         this.face(m, x0, y0, z0, 0.0F, 0.0F, d, 0.0F, h, 0.0F, -1.0F, 0.0F, 0.0F, tones, glow, 3);
         this.face(m, x0, y1, z1, w, 0.0F, 0.0F, 0.0F, 0.0F, -d, 0.0F, 1.0F, 0.0F, tones, glow, 4);
         this.face(m, x0, y0, z0, w, 0.0F, 0.0F, 0.0F, 0.0F, d, 0.0F, -1.0F, 0.0F, tones, glow, 5);
      }

      private void face(Matrix4f m, float ox, float oy, float oz, float ux, float uy, float uz, float vx, float vy, float vz, float nx, float ny, float nz, int[] tones, boolean glow, int side) {
         m.transformDirection(nx, ny, nz, this.normal).normalize();
         m.transformPosition(ox + (ux + vx) * 0.5F, oy + (uy + vy) * 0.5F, oz + (uz + vz) * 0.5F, this.center);
         if (!(this.normal.dot(this.center) >= 0.0F)) {
            float shade = glow ? 1.0F : (0.62F + 0.38F * Math.max(0.0F, this.normal.dot(SUN))) * this.lightLevel;
            int cu = Math.max(1, Math.round(Mth.sqrt(ux * ux + uy * uy + uz * uz)));
            int cv = Math.max(1, Math.round(Mth.sqrt(vx * vx + vy * vy + vz * vz)));
            m.transformPosition(ox, oy, oz, this.corner);
            m.transformDirection(ux, uy, uz, this.du).div((float)cu);
            m.transformDirection(vx, vy, vz, this.dv).div((float)cv);

            for(int j = 0; j < cv; ++j) {
               for(int i = 0; i < cu; ++i) {
                  float n = NaeusFxParticles.noise(i + this.part * 37, j + side * 53, this.seed);
                  int rgb = dim(tones[n < 0.6F ? 0 : (n < 0.88F ? 1 : 2)], shade);
                  float ax = this.corner.x + this.du.x * (float)i + this.dv.x * (float)j;
                  float ay = this.corner.y + this.du.y * (float)i + this.dv.y * (float)j;
                  float az = this.corner.z + this.du.z * (float)i + this.dv.z * (float)j;
                  NaeusFxParticles.vertex(this.out, ax, ay, az, rgb);
                  NaeusFxParticles.vertex(this.out, ax + this.du.x, ay + this.du.y, az + this.du.z, rgb);
                  NaeusFxParticles.vertex(this.out, ax + this.du.x + this.dv.x, ay + this.du.y + this.dv.y, az + this.du.z + this.dv.z, rgb);
                  NaeusFxParticles.vertex(this.out, ax + this.dv.x, ay + this.dv.y, az + this.dv.z, rgb);
               }
            }

         }
      }

      private float brightness(float partialTicks) {
         int packed = LevelRenderer.getLightColor(this.level, BlockPos.containing(this.x, this.y + 0.5D, this.z));
         float light = Math.max((float)LightTexture.block(packed), (float)LightTexture.sky(packed) * this.level.getSkyDarken(partialTicks)) / 15.0F;
         return 0.5F + 0.5F * light;
      }

      private static int dim(int rgb, float f) {
         return (int)((float)(rgb >> 16 & 255) * f) << 16 | (int)((float)(rgb >> 8 & 255) * f) << 8 | (int)((float)(rgb & 255) * f);
      }

      private void hole(VertexConsumer out, Vec3 cam, float open) {
         int cx = Mth.floor(this.x / 0.125D);
         int cz = Mth.floor(this.z / 0.125D);
         int[] dark = NaeusFxParticles.RAMPS[2];

         for(int ix = -7; ix <= 7; ++ix) {
            for(int iz = -7; iz <= 7; ++iz) {
               float d = Mth.sqrt((float)(ix * ix + iz * iz));
               float edge = 3.8F + NaeusFxParticles.noise(cx + ix, cz + iz, this.seed) * 2.6F;
               if (!(d > edge) && !(NaeusFxParticles.dither(cx + ix, 0, cz + iz) >= open)) {
                  int rgb = d > edge - 1.0F ? dark[0] : (d > edge - 2.0F ? dark[1] : dark[3]);
                  NaeusFxParticles.flat(out, cam, (double)((float)(cx + ix) * 0.125F), this.y + 0.04D, (double)((float)(cz + iz) * 0.125F), 0.125F, rgb);
               }
            }
         }

      }

      private static float easeOutBack(float p) {
         float q = p - 1.0F;
         return 1.0F + 2.4F * q * q * q + 1.4F * q * q;
      }
   }

   private static record Pixel(int x, int y, int z, int[] ramp, int step, int at, int gone) {
   }

   public static final class Provider implements ParticleProvider<NaeusFxOptions> {
      public Particle createParticle(NaeusFxOptions o, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         Object var10000;
         switch (o.kind()) {
            case ARC:
               var10000 = NaeusFxParticles.arc(level, x, y, z, o);
               break;
            case LANCE:
               var10000 = NaeusFxParticles.lance(level, x, y, z, o);
               break;
            case CUT:
               var10000 = NaeusFxParticles.cut(level, x, y, z, o);
               break;
            case RING:
               var10000 = new NaeusFxParticles.Ring(level, x, y, z, o);
               break;
            case CRACKS:
               var10000 = NaeusFxParticles.cracks(level, x, y, z, o);
               break;
            case SPARKS:
               var10000 = new NaeusFxParticles.Sparks(level, x, y, z, o);
               break;
            case FISSURE:
               var10000 = NaeusFxParticles.fissure(level, x, y, z, o);
               break;
            case COLUMN:
               var10000 = NaeusFxParticles.column(level, x, y, z, o);
               break;
            case HAND:
               var10000 = new NaeusFxParticles.Hand(level, x, y, z, o);
               break;
            case CANCEL:
               NaeusFxParticles.GENERATION.merge(o.owner(), 1, Integer::sum);
               var10000 = null;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return (Particle)var10000;
      }
   }

   private static final class Raster {
      final float size;
      private final int ox;
      private final int oy;
      private final int oz;
      final Map<Long, NaeusFxParticles.Pixel> pixels = new HashMap();

      Raster(float size, double x, double y, double z) {
         this.size = size;
         this.ox = Mth.floor(x / (double)size);
         this.oy = Mth.floor(y / (double)size);
         this.oz = Mth.floor(z / (double)size);
      }

      void put(double wx, double wy, double wz, int[] ramp, int step, int at, int gone, int fade) {
         int x = Mth.floor(wx / (double)this.size);
         int y = Mth.floor(wy / (double)this.size);
         int z = Mth.floor(wz / (double)this.size);
         int until = gone + (int)(NaeusFxParticles.dither(x, y, z) * (float)fade);
         long key = (long)(x - this.ox & 1048575) << 40 | (long)(y - this.oy & 1048575) << 20 | (long)(z - this.oz & 1048575);
         this.pixels.merge(key, new NaeusFxParticles.Pixel(x, y, z, ramp, step, at, until), (p, q) -> new NaeusFxParticles.Pixel(x, y, z, p.step <= q.step ? p.ramp : q.ramp, Math.min(p.step, q.step), Math.min(p.at, q.at), Math.max(p.gone, q.gone)));
      }
   }

   private static final class Ring extends NaeusFxParticles.Fx {
      private final float from;
      private final float to;
      private final float thickness;
      private final int grow;
      private final int hold;

      Ring(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
         super(level, x, y, z, o, (int)o.c() + (int)o.d() + 6);
         this.from = o.a();
         this.to = o.b();
         this.grow = (int)o.c();
         this.hold = (int)o.d();
         this.thickness = o.e();
      }

      public void render(VertexConsumer out, Camera camera, float partialTicks) {
         Vec3 cam = camera.getPosition();
         float outer = this.grow <= 0 ? this.to : Mth.lerp(Math.min(1.0F, (float)this.age / (float)this.grow), this.from, this.to);
         int layers = Math.max(1, Math.round(this.thickness / 0.125F));
         float inner = outer - (float)layers * 0.125F;
         float left = 1.0F - (float)Math.max(0, this.age - this.grow - this.hold) / 6.0F;
         int cx = Mth.floor(this.x / 0.125D);
         int cz = Mth.floor(this.z / 0.125D);
         int reach = Mth.ceil(outer / 0.125F);
         float outerCells = outer / 0.125F;
         float innerCells = inner / 0.125F;

         for(int ix = -reach; ix <= reach; ++ix) {
            float far = outerCells * outerCells - (float)(ix * ix);
            if (!(far < 0.0F)) {
               float near = innerCells * innerCells - (float)(ix * ix);
               int low = inner > 0.0F && near >= 0.0F ? Mth.floor(Mth.sqrt(near)) + 1 : 0;
               int high = Mth.floor(Mth.sqrt(far));

               for(int iz = low; iz <= high; ++iz) {
                  this.pixel(out, cam, cx, cz, ix, iz, outer, layers, left);
                  if (iz != 0) {
                     this.pixel(out, cam, cx, cz, ix, -iz, outer, layers, left);
                  }
               }
            }
         }

      }

      private void pixel(VertexConsumer out, Vec3 cam, int cx, int cz, int ix, int iz, float outer, int layers, float left) {
         if (NaeusFxParticles.dither(cx + ix, 0, cz + iz) < left) {
            float d = Mth.sqrt((float)(ix * ix + iz * iz)) * 0.125F;
            int step = layers == 1 ? 2 : 1 + (int)((outer - d) / 0.125F);
            NaeusFxParticles.flat(out, cam, (double)((float)(cx + ix) * 0.125F), this.y + 0.05D, (double)((float)(cz + iz) * 0.125F), 0.125F, this.color(step));
         }

      }
   }

   private static final class Sparks extends NaeusFxParticles.Fx {
      private final float[][] chips;
      private final float drop;

      Sparks(ClientLevel level, double x, double y, double z, NaeusFxOptions o) {
         super(level, x, y, z, o, (int)o.c());
         int count = (int)o.a();
         float spread = o.b();
         this.drop = o.d();
         this.chips = new float[count][];

         for(int i = 0; i < count; ++i) {
            Vec3 dir = (new Vec3((double)(this.random.nextFloat() - 0.5F), (double)(this.random.nextFloat() - 0.3F), (double)(this.random.nextFloat() - 0.5F))).normalize();
            float far = spread * (0.5F + this.random.nextFloat() * 0.6F);
            this.chips[i] = new float[]{(float)dir.x * far, (float)dir.y * far, (float)dir.z * far, (float)this.random.nextInt(3), (float)this.lifetime * (0.6F + this.random.nextFloat() * 0.4F), this.random.nextFloat() < 0.25F ? 2.0F : 1.0F};
         }

      }

      public void render(VertexConsumer out, Camera camera, float partialTicks) {
         Vec3 cam = camera.getPosition();
         Quaternionf rotation = camera.rotation();
         Vector3f right = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
         Vector3f up = rotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));

         for(float[] chip : this.chips) {
            if (!((float)this.age >= chip[4])) {
               float t = (float)this.age / chip[4];
               float move = 1.0F - (1.0F - t) * (1.0F - t);
               float s = 0.125F * chip[5];
               double wx = this.x + (double)(chip[0] * move);
               double wy = this.y + (double)(chip[1] * move) - (double)(this.drop * t * t);
               double wz = this.z + (double)(chip[2] * move);
               NaeusFxParticles.square(out, cam, right, up, (double)((float)Mth.floor(wx / 0.125D) * 0.125F), (double)((float)Mth.floor(wy / 0.125D) * 0.125F), (double)((float)Mth.floor(wz / 0.125D) * 0.125F), s, this.color((int)chip[3] + this.age / 3));
            }
         }

      }
   }
}
