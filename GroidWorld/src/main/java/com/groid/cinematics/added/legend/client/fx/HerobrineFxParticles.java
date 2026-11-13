package com.groid.cinematics.added.legend.client.fx;

import com.groid.cinematics.added.legend.particle.HerobrineFxOptions;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class HerobrineFxParticles {
   private static final ResourceLocation SHEET = new ResourceLocation("groidcinematics", "textures/lb/fx/herobrine_fx.png");
   private static final float SHEET_W = 1024.0F;
   private static final float SHEET_H = 640.0F;
   private static final HerobrineFxParticles.Cell[] BLADE = frames(0, 0, 0, 40, 512, 40, 6);
   private static final HerobrineFxParticles.Cell CORE = HerobrineFxParticles.Cell.of(0, 240, 512, 16);
   private static final HerobrineFxParticles.Cell FLOOR = HerobrineFxParticles.Cell.of(0, 256, 512, 48);
   private static final HerobrineFxParticles.Cell WALL = HerobrineFxParticles.Cell.of(0, 304, 512, 48);
   private static final HerobrineFxParticles.Cell[] FISSURE = frames(0, 352, 128, 0, 128, 64, 4);
   private static final HerobrineFxParticles.Cell GLOW = HerobrineFxParticles.Cell.of(512, 0, 128, 128);
   private static final HerobrineFxParticles.Cell STAR = HerobrineFxParticles.Cell.of(640, 0, 128, 128);
   private static final HerobrineFxParticles.Cell FILL = HerobrineFxParticles.Cell.of(768, 0, 64, 64);
   private static final HerobrineFxParticles.Cell FLARE = HerobrineFxParticles.Cell.of(512, 128, 256, 64);
   private static final HerobrineFxParticles.Cell RAY = HerobrineFxParticles.Cell.of(832, 0, 64, 192);
   private static final HerobrineFxParticles.Cell CRACKS = HerobrineFxParticles.Cell.of(512, 192, 256, 256);
   private static final HerobrineFxParticles.Cell[] SMOKE = frames(0, 480, 128, 0, 128, 128, 4);
   private static final float[] WHITE = new float[]{1.0F, 1.0F, 1.0F};
   private static final float[] DUST = new float[]{0.5F, 0.47F, 0.43F};
   private static final float[] SOOT = new float[]{0.13F, 0.11F, 0.12F};
   private static final float[][] DEEP = new float[][]{{0.02F, 0.28F, 0.95F}, {0.3F, 0.05F, 0.95F}, {0.72F, 0.0F, 0.04F}, {0.42F, 0.48F, 0.7F}};
   private static final float[][] RIM = new float[][]{{0.3F, 0.88F, 1.0F}, {0.74F, 0.42F, 1.0F}, {1.0F, 0.26F, 0.12F}, {1.0F, 0.96F, 0.86F}};
   private static final Map<Integer, Integer> GENERATION = new HashMap();
   private static final ParticleRenderType BLEND = new ParticleRenderType() {
      public void begin(BufferBuilder builder, TextureManager textures) {
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
         RenderSystem.setShaderTexture(0, HerobrineFxParticles.SHEET);
         builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      }

      public void end(Tesselator tesselator) {
         tesselator.end();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
      }

      public String toString() {
         return "groidcinematics:lb_herobrine_fx";
      }
   };

   private static HerobrineFxParticles.Cell[] frames(int x, int y, int stepX, int stepY, int w, int h, int count) {
      HerobrineFxParticles.Cell[] cells = new HerobrineFxParticles.Cell[count];

      for(int i = 0; i < count; ++i) {
         cells[i] = HerobrineFxParticles.Cell.of(x + i * stepX, y + i * stepY, w, h);
      }

      return cells;
   }

   private static void vertex(VertexConsumer out, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
      out.vertex((double)x, (double)y, (double)z).uv(u, v).color(Math.min(r, 1.0F), Math.min(g, 1.0F), Math.min(b, 1.0F), Math.min(a, 1.0F)).endVertex();
   }

   private static void billboard(VertexConsumer out, Camera camera, HerobrineFxParticles.Cell cell, double wx, double wy, double wz, float halfW, float halfH, float spin, float[] tint, float light, float block) {
      Vec3 cam = camera.getPosition();
      Quaternionf rotation = camera.rotation();
      Vector3f right = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
      Vector3f up = rotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
      if (spin != 0.0F) {
         float cos = Mth.cos(spin);
         float sin = Mth.sin(spin);
         Vector3f r = (new Vector3f(right)).mul(cos).add((new Vector3f(up)).mul(sin));
         up = (new Vector3f(up)).mul(cos).sub((new Vector3f(right)).mul(sin));
         right = r;
      }

      float x = (float)(wx - cam.x);
      float y = (float)(wy - cam.y);
      float z = (float)(wz - cam.z);
      float r = tint[0] * light;
      float g = tint[1] * light;
      float b = tint[2] * light;
      float rx = right.x * halfW;
      float ry = right.y * halfW;
      float rz = right.z * halfW;
      float ux = up.x * halfH;
      float uy = up.y * halfH;
      float uz = up.z * halfH;
      vertex(out, x - rx + ux, y - ry + uy, z - rz + uz, cell.u0, cell.v0, r, g, b, block);
      vertex(out, x + rx + ux, y + ry + uy, z + rz + uz, cell.u1, cell.v0, r, g, b, block);
      vertex(out, x + rx - ux, y + ry - uy, z + rz - uz, cell.u1, cell.v1, r, g, b, block);
      vertex(out, x - rx - ux, y - ry - uy, z - rz - uz, cell.u0, cell.v1, r, g, b, block);
   }

   private static void flat(VertexConsumer out, Camera camera, HerobrineFxParticles.Cell cell, double wx, double wy, double wz, float radius, float angle, float[] tint, float light, float block) {
      Vec3 cam = camera.getPosition();
      float x = (float)(wx - cam.x);
      float y = (float)(wy - cam.y);
      float z = (float)(wz - cam.z);
      float cos = Mth.cos(angle) * radius;
      float sin = Mth.sin(angle) * radius;
      float r = tint[0] * light;
      float g = tint[1] * light;
      float b = tint[2] * light;
      vertex(out, x - cos - sin, y, z - sin + cos, cell.u0, cell.v0, r, g, b, block);
      vertex(out, x + cos - sin, y, z + sin + cos, cell.u1, cell.v0, r, g, b, block);
      vertex(out, x + cos + sin, y, z + sin - cos, cell.u1, cell.v1, r, g, b, block);
      vertex(out, x - cos + sin, y, z - sin - cos, cell.u0, cell.v1, r, g, b, block);
   }

   private static void beam(VertexConsumer out, Camera camera, HerobrineFxParticles.Cell cell, Vec3 from, Vec3 to, float width0, float width1, float[] tint, float light, float block, float fade0, float fade1) {
      Vec3 cam = camera.getPosition();
      Vec3 side = to.subtract(from).cross(from.add(to).scale(0.5D).subtract(cam));
      if (!(side.lengthSqr() < 1.0E-8D)) {
         side = side.normalize();
         float x0 = (float)(from.x - cam.x);
         float y0 = (float)(from.y - cam.y);
         float z0 = (float)(from.z - cam.z);
         float x1 = (float)(to.x - cam.x);
         float y1 = (float)(to.y - cam.y);
         float z1 = (float)(to.z - cam.z);
         float sx = (float)side.x;
         float sy = (float)side.y;
         float sz = (float)side.z;
         float r0 = tint[0] * light * fade0;
         float g0 = tint[1] * light * fade0;
         float b0 = tint[2] * light * fade0;
         float a0 = block * fade0;
         float r1 = tint[0] * light * fade1;
         float g1 = tint[1] * light * fade1;
         float b1 = tint[2] * light * fade1;
         float a1 = block * fade1;
         vertex(out, x0 - sx * width0, y0 - sy * width0, z0 - sz * width0, cell.u0, cell.v0, r0, g0, b0, a0);
         vertex(out, x0 + sx * width0, y0 + sy * width0, z0 + sz * width0, cell.u0, cell.v1, r0, g0, b0, a0);
         vertex(out, x1 + sx * width1, y1 + sy * width1, z1 + sz * width1, cell.u1, cell.v1, r1, g1, b1, a1);
         vertex(out, x1 - sx * width1, y1 - sy * width1, z1 - sz * width1, cell.u1, cell.v0, r1, g1, b1, a1);
      }
   }

   private static void bar(VertexConsumer out, HerobrineFxParticles.Cell cell, float x0, float y0, float z0, float x1, float y1, float z1, float width, float[] tint, float light, float block) {
      float dx = x1 - x0;
      float dz = z1 - z0;
      float length = Mth.sqrt(dx * dx + dz * dz);
      if (!(length < 0.001F)) {
         float sx = -dz / length * width;
         float sz = dx / length * width;
         float r = tint[0] * light;
         float g = tint[1] * light;
         float b = tint[2] * light;
         vertex(out, x0 - sx, y0, z0 - sz, cell.u0, cell.v0, r, g, b, block);
         vertex(out, x0 + sx, y0, z0 + sz, cell.u0, cell.v1, r, g, b, block);
         vertex(out, x1 + sx, y1, z1 + sz, cell.u1, cell.v1, r, g, b, block);
         vertex(out, x1 - sx, y1, z1 - sz, cell.u1, cell.v0, r, g, b, block);
      }
   }

   private static float clamp01(float t) {
      return t < 0.0F ? 0.0F : Math.min(t, 1.0F);
   }

   private static float smooth(float a, float b, float x) {
      float t = clamp01((x - a) / (b - a));
      return t * t * (3.0F - 2.0F * t);
   }

   private static float easeOut(float t) {
      float inv = 1.0F - clamp01(t);
      return 1.0F - inv * inv * inv;
   }

   private static int decor(int wanted) {
      ParticleStatus status = (ParticleStatus)Minecraft.getInstance().options.particles().get();
      return status == ParticleStatus.MINIMAL ? 0 : (status == ParticleStatus.DECREASED ? wanted / 2 : wanted);
   }

   private static void spawnEmbers(ClientLevel level, double x, double y, double z, int phase, int wanted, float spread, float speed, RandomSource rng) {
      int count = decor(wanted);

      for(int i = 0; i < count; ++i) {
         Vec3 dir = new Vec3(rng.nextGaussian(), rng.nextGaussian() * 0.8D + 0.25D, rng.nextGaussian());
         if (dir.lengthSqr() > 1.0E-4D) {
            dir = dir.normalize();
         }

         double far = (double)spread * rng.nextDouble();
         double s = (double)speed * (0.35D + 0.65D * rng.nextDouble());
         double var10004 = x + dir.x * far;
         double var10005 = y + dir.y * far;
         double var10006 = z + dir.z * far;
         double var10007 = dir.x * s;
         Minecraft.getInstance().particleEngine.add(new HerobrineFxParticles.Ember(level, var10004, var10005, var10006, var10007, dir.y * s, dir.z * s, phase, rng));
      }

   }

   private static void spawnDust(ClientLevel level, double x, double y, double z, int wanted, float spread, float size, float speed, RandomSource rng) {
      int count = decor(wanted);

      for(int i = 0; i < count; ++i) {
         float angle = rng.nextFloat() * ((float)Math.PI * 2F);
         float far = spread * Mth.sqrt(rng.nextFloat());
         float cos = Mth.cos(angle);
         float sin = Mth.sin(angle);
         Minecraft.getInstance().particleEngine.add(new HerobrineFxParticles.Dust(level, x + (double)(cos * far), y + 0.15D + rng.nextDouble() * 0.2D, z + (double)(sin * far), (double)(cos * speed * (0.5F + rng.nextFloat() * 0.5F)), (double)(sin * speed * (0.5F + rng.nextFloat() * 0.5F)), size, rng));
      }

   }

   private static double groundY(ClientLevel level, double x, double z, double refY) {
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      int top = Mth.floor(refY) + 3;
      boolean aboveOpen = true;

      for(int y = top; y >= top - 8; --y) {
         cursor.set(Mth.floor(x), y, Mth.floor(z));
         boolean solid = !level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty();
         if (solid && aboveOpen) {
            return (double)y + 1.0D;
         }

         aboveOpen = !solid;
      }

      return refY;
   }

   private HerobrineFxParticles() {
   }

   private static final class Blink extends HerobrineFxParticles.Fx {
      private final Vec3 from;
      private final Vec3 to;
      private final float[] jitter = new float[6];

      Blink(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), 9);
         this.from = new Vec3(x, y, z);
         this.to = this.from.add((double)o.a(), (double)o.b(), (double)o.c());

         for(int i = 0; i < this.jitter.length; ++i) {
            this.jitter[i] = (this.random.nextFloat() - 0.5F) * 0.5F;
         }

         Vec3 delta = this.to.subtract(this.from);
         double length = delta.length();
         int ghosts = length > 6.0D ? 3 : (length > 2.5D ? 2 : 1);

         for(int i = 0; i < ghosts; ++i) {
            HerobrineGhosts.add(o.entity(), this.from.add(delta.scale((double)i / (double)ghosts)), this.rim, 14 - i * 2, 0.85F - (float)i * 0.17F);
         }

         for(int i = 0; i < 8; ++i) {
            Vec3 p = this.from.add(delta.scale((double)i / 8.0D));
            HerobrineFxParticles.spawnEmbers(level, p.x, p.y + 0.2D + this.random.nextDouble() * 1.6D, p.z, this.phase, 1, 0.2F, 0.12F, this.random);
         }

      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         Vec3 delta = this.to.subtract(this.from);
         float lineFade = 1.0F - HerobrineFxParticles.smooth(0.25F, 1.0F, time / (float)this.lifetime);
         if (!(lineFade <= 0.0F) && !(delta.lengthSqr() < 0.25D)) {
            float tail = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
            Vec3 flatSide = (new Vec3(-delta.z, 0.0D, delta.x)).normalize();

            for(int i = 0; i < 3; ++i) {
               Vec3 offset = (new Vec3(0.0D, 0.35D + (double)i * 0.62D + (double)this.jitter[i], 0.0D)).add(flatSide.scale((double)this.jitter[i + 3]));
               Vec3 a = this.from.add(delta.scale((double)tail)).add(offset);
               Vec3 b = this.to.add(offset);
               float width = i == 1 ? 0.12F : 0.07F;
               HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, a, b, 0.0F, width * 1.8F, this.rim, 0.9F, 0.55F, 0.0F, lineFade);
               HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, a, b, 0.0F, width * 0.55F, HerobrineFxParticles.WHITE, 1.0F, 0.85F, 0.0F, lineFade);
            }

         }
      }
   }

   private static final class Burst extends HerobrineFxParticles.Fx {
      private static final int RAY_LIFE = 11;
      private final float radius;
      private final float angle;
      private final int rays;
      private final float[] rayAngle;
      private final float[] rayHeight;

      Burst(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), 34);
         this.radius = o.a();
         this.angle = this.random.nextFloat() * ((float)Math.PI * 2F);
         this.rays = (int)o.b();
         this.rayAngle = new float[this.rays];
         this.rayHeight = new float[this.rays];

         for(int i = 0; i < this.rays; ++i) {
            this.rayAngle[i] = ((float)i + this.random.nextFloat() * 0.8F) * ((float)Math.PI * 2F) / (float)this.rays;
            this.rayHeight[i] = (1.0F + this.random.nextFloat() * 1.3F) * (0.8F + this.radius * 0.35F);
         }

         HerobrineFxParticles.spawnEmbers(level, x, y + 0.3D, z, this.phase, 26, this.radius * 0.4F, 0.6F, this.random);
         HerobrineFxParticles.spawnDust(level, x, y, z, 14, this.radius * 0.45F, 0.6F + this.radius * 0.12F, 0.2F + this.radius * 0.03F, this.random);
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float grow = HerobrineFxParticles.easeOut(time / 2.0F);
         float cracks = 1.0F - HerobrineFxParticles.smooth(10.0F, (float)this.lifetime, time);
         float crackRadius = (this.radius + 1.6F) * grow;
         HerobrineFxParticles.flat(out, camera, HerobrineFxParticles.CRACKS, this.x, this.y + 0.05D, this.z, crackRadius, this.angle, this.deep, cracks, 0.9F * cracks);
         HerobrineFxParticles.flat(out, camera, HerobrineFxParticles.CRACKS, this.x, this.y + 0.06D, this.z, crackRadius, this.angle, this.rim, 0.9F * cracks * cracks, 0.3F * cracks);
         float flash = 1.0F - HerobrineFxParticles.smooth(0.0F, 7.0F, time);
         if (flash > 0.0F) {
            HerobrineFxParticles.flat(out, camera, HerobrineFxParticles.GLOW, this.x, this.y + 0.07D, this.z, (this.radius + 3.0F) * grow, 0.0F, this.rim, 0.9F * flash, 0.1F * flash);
            float size = (this.radius + 1.0F) * (0.7F + 0.5F * grow);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, this.x, this.y + 0.6D, this.z, size, size, 0.0F, this.rim, 0.85F * flash, 0.1F * flash);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.FLARE, this.x, this.y + 0.5D, this.z, size * 1.7F, size * 0.26F, 0.0F, HerobrineFxParticles.WHITE, flash, 0.6F * flash);
         }

         float rayTime = time / 11.0F;
         if (rayTime < 1.0F) {
            float rayFade = 1.0F - HerobrineFxParticles.smooth(0.25F, 1.0F, rayTime);
            float rise = HerobrineFxParticles.easeOut(rayTime * 2.4F);

            for(int i = 0; i < this.rays; ++i) {
               float cos = Mth.cos(this.rayAngle[i]);
               float sin = Mth.sin(this.rayAngle[i]);
               float base = this.radius * 0.32F;
               float reach = this.rayHeight[i] * rise;
               Vec3 bottom = new Vec3(this.x + (double)(cos * base), this.y + 0.05D, this.z + (double)(sin * base));
               Vec3 top = new Vec3(this.x + (double)(cos * (base + reach * 0.55F)), this.y + 0.05D + (double)reach * 1.5D, this.z + (double)(sin * (base + reach * 0.55F)));
               rayBeam(out, camera, top, bottom, 0.36F, this.deep, rayFade, 0.85F * rayFade);
               rayBeam(out, camera, top, bottom, 0.16F, HerobrineFxParticles.WHITE, 0.95F * rayFade, 0.7F * rayFade);
            }
         }

      }

      private static void rayBeam(VertexConsumer out, Camera camera, Vec3 top, Vec3 bottom, float width, float[] tint, float light, float block) {
         Vec3 cam = camera.getPosition();
         Vec3 side = bottom.subtract(top).cross(top.subtract(cam));
         if (!(side.lengthSqr() < 1.0E-6D)) {
            side = side.normalize().scale((double)width);
            float sx = (float)side.x;
            float sy = (float)side.y;
            float sz = (float)side.z;
            float tx = (float)(top.x - cam.x);
            float ty = (float)(top.y - cam.y);
            float tz = (float)(top.z - cam.z);
            float bx = (float)(bottom.x - cam.x);
            float by = (float)(bottom.y - cam.y);
            float bz = (float)(bottom.z - cam.z);
            float r = tint[0] * light;
            float g = tint[1] * light;
            float b = tint[2] * light;
            HerobrineFxParticles.vertex(out, tx - sx, ty - sy, tz - sz, HerobrineFxParticles.RAY.u0, HerobrineFxParticles.RAY.v0, r, g, b, block);
            HerobrineFxParticles.vertex(out, tx + sx, ty + sy, tz + sz, HerobrineFxParticles.RAY.u1, HerobrineFxParticles.RAY.v0, r, g, b, block);
            HerobrineFxParticles.vertex(out, bx + sx, by + sy, bz + sz, HerobrineFxParticles.RAY.u1, HerobrineFxParticles.RAY.v1, r, g, b, block);
            HerobrineFxParticles.vertex(out, bx - sx, by - sy, bz - sz, HerobrineFxParticles.RAY.u0, HerobrineFxParticles.RAY.v1, r, g, b, block);
         }
      }
   }

   private static record Cell(float u0, float v0, float u1, float v1) {
      static HerobrineFxParticles.Cell of(int x, int y, int w, int h) {
         return new HerobrineFxParticles.Cell(((float)x + 0.5F) / 1024.0F, ((float)y + 0.5F) / 640.0F, ((float)(x + w) - 0.5F) / 1024.0F, ((float)(y + h) - 0.5F) / 640.0F);
      }

      float u(float t) {
         return this.u0 + (this.u1 - this.u0) * t;
      }

      float v(float t) {
         return this.v0 + (this.v1 - this.v0) * t;
      }
   }

   private static final class Comet extends HerobrineFxParticles.Owned {
      private static final float TAIL_TICKS = 6.0F;
      private final double vx;
      private final double vy;
      private final double vz;
      private final float size;

      Comet(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.e(), o.entity());
         this.vx = (double)o.a();
         this.vy = (double)o.b();
         this.vz = (double)o.c();
         this.size = o.d();
      }

      public void tick() {
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         this.x += this.vx;
         this.y += this.vy;
         this.z += this.vz;
         HerobrineFxParticles.spawnEmbers(this.level, this.x, this.y, this.z, this.phase, 2, this.size * 0.5F, 0.1F, this.random);
         if (HerobrineFxParticles.decor(2) > 0) {
            Minecraft.getInstance().particleEngine.add(new HerobrineFxParticles.Dust(this.level, this.x, this.y, this.z, 0.0D, 0.0D, this.size * 0.9F, HerobrineFxParticles.SOOT, this.random));
         }

         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float back = Math.min(time, 6.0F);
         Vec3 head = new Vec3(Mth.lerp((double)partial, this.xo, this.x), Mth.lerp((double)partial, this.yo, this.y), Mth.lerp((double)partial, this.zo, this.z));
         Vec3 tail = head.subtract(this.vx * (double)back, this.vy * (double)back, this.vz * (double)back);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, head, 0.0F, this.size * 1.3F, this.deep, 1.0F, 0.8F, 0.0F, 1.0F);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, head, 0.0F, this.size * 0.8F, this.rim, 1.0F, 0.6F, 0.0F, 1.0F);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, head, 0.0F, this.size * 0.3F, HerobrineFxParticles.WHITE, 1.0F, 0.85F, 0.0F, 1.0F);
         HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, head.x, head.y, head.z, this.size * 1.7F, this.size * 1.7F, 0.0F, this.rim, 0.9F, 0.2F);
         HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, head.x, head.y, head.z, this.size * 0.7F, this.size * 0.7F, 0.0F, HerobrineFxParticles.WHITE, 0.9F, 0.45F);
      }
   }

   private static final class Crack extends HerobrineFxParticles.Fx {
      private final float dx;
      private final float dy;
      private final float dz;
      private final float width;
      private final HerobrineFxParticles.Cell cell;

      Crack(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.e());
         this.dx = o.a();
         this.dy = o.b();
         this.dz = o.c();
         this.width = o.d();
         this.cell = HerobrineFxParticles.FISSURE[this.random.nextInt(HerobrineFxParticles.FISSURE.length)];
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float fade = 1.0F - HerobrineFxParticles.smooth(0.35F, 1.0F, time / (float)this.lifetime);
         if (!(fade <= 0.0F)) {
            Vec3 cam = camera.getPosition();
            float x0 = (float)(this.x - cam.x);
            float y0 = (float)(this.y - cam.y) + 0.07F;
            float z0 = (float)(this.z - cam.z);
            HerobrineFxParticles.bar(out, this.cell, x0, y0, z0, x0 + this.dx, y0 + this.dy, z0 + this.dz, this.width, this.deep, fade, 0.9F * fade);
            HerobrineFxParticles.bar(out, this.cell, x0, y0 + 0.01F, z0, x0 + this.dx, y0 + this.dy + 0.01F, z0 + this.dz, this.width, this.rim, 0.9F * fade * fade, 0.3F * fade);
            float fresh = 1.0F - HerobrineFxParticles.smooth(0.0F, 5.0F, time);
            if (fresh > 0.0F) {
               HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, this.x + (double)this.dx, this.y + (double)this.dy + 0.25D, this.z + (double)this.dz, 0.9F, 0.9F, 0.0F, this.rim, 0.9F * fresh, 0.15F * fresh);
            }

         }
      }
   }

   private static final class Crescent extends HerobrineFxParticles.Fx {
      private static final int SEGMENTS = 28;
      private static final float BULGE = 0.9F;
      private static final float SAG = 0.85F;
      private static final float THICK = 0.8F;
      private final float dx;
      private final float dz;
      private final float speed;
      private final float halfWidth;
      private final float roll;

      Crescent(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.f());
         this.dx = o.a();
         this.dz = o.b();
         this.speed = o.c();
         this.halfWidth = o.d();
         this.roll = (float)Math.toRadians((double)o.e());
      }

      public void tick() {
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         double nx = this.x + (double)(this.dx * this.speed);
         double nz = this.z + (double)(this.dz * this.speed);
         BlockPos at = BlockPos.containing(nx, this.y, nz);
         if (!this.level.getBlockState(at).getCollisionShape(this.level, at).isEmpty()) {
            this.remove();
         } else {
            this.x = nx;
            this.z = nz;
            float px = -this.dz;
            float pz = this.dx;
            float side = (this.random.nextBoolean() ? 1.0F : -1.0F) * this.halfWidth;
            HerobrineFxParticles.spawnEmbers(this.level, this.x + (double)(px * side), this.y + (double)0.3825F, this.z + (double)(pz * side), this.phase, 2, 0.15F, 0.1F, this.random);
            super.tick();
         }
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float fade = HerobrineFxParticles.smooth(0.0F, 1.5F, time) * (1.0F - HerobrineFxParticles.smooth((float)this.lifetime - 4.0F, (float)this.lifetime, time));
         if (!(fade <= 0.0F)) {
            Vec3 cam = camera.getPosition();
            float ox = (float)(Mth.lerp((double)partial, this.xo, this.x) - cam.x);
            float oy = (float)(this.y - cam.y);
            float oz = (float)(Mth.lerp((double)partial, this.zo, this.z) - cam.z);
            float cos = Mth.cos(this.roll);
            float sin = Mth.sin(this.roll);
            float px = -this.dz * cos;
            float py = sin;
            float pz = this.dx * cos;
            float ux = this.dz * sin;
            float uy = cos;
            float uz = -this.dx * sin;
            float tail = Math.min(time * this.speed, 3.4F);
            HerobrineFxParticles.Cell blade = HerobrineFxParticles.BLADE[Mth.clamp((int)(HerobrineFxParticles.smooth((float)this.lifetime - 8.0F, (float)this.lifetime, time) * (float)HerobrineFxParticles.BLADE.length), 0, HerobrineFxParticles.BLADE.length - 1)];
            HerobrineFxParticles.Strip deepBand = new HerobrineFxParticles.Strip(out, blade, this.deep, 1.0F, 0.9F);
            HerobrineFxParticles.Strip rimBand = new HerobrineFxParticles.Strip(out, blade, this.rim, 0.9F, 0.55F);
            HerobrineFxParticles.Strip core = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.CORE, HerobrineFxParticles.WHITE, 1.0F, 0.95F);
            HerobrineFxParticles.Strip wake = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.BLADE[1], this.rim, 0.8F, 0.45F);
            HerobrineFxParticles.Strip wakeDeep = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.BLADE[2], this.deep, 0.8F, 0.4F);

            for(int i = 0; i <= 28; ++i) {
               float t = (float)i / 28.0F;
               float s = t * 2.0F - 1.0F;
               float shape = (float)Math.pow((double)(1.0F - s * s), 0.72D);
               float forward = 0.9F * (1.0F - s * s);
               float lift = 0.85F * (s * s - 0.45F);
               float ex = ox + px * this.halfWidth * s + this.dx * forward + ux * lift;
               float ey = oy + py * this.halfWidth * s + uy * lift;
               float ez = oz + pz * this.halfWidth * s + this.dz * forward + uz * lift;
               float thick = 0.8F * shape;
               deepBand.next(ex + ux * thick * 1.15F, ey + uy * thick * 1.15F, ez + uz * thick * 1.15F, ex - ux * 0.05F, ey - uy * 0.05F, ez - uz * 0.05F, t, fade);
               rimBand.next(ex + ux * thick * 0.72F, ey + uy * thick * 0.72F, ez + uz * thick * 0.72F, ex - ux * 0.05F, ey - uy * 0.05F, ez - uz * 0.05F, t, fade);
               float coreW = 0.13F * shape;
               core.next(ex + ux * coreW, ey + uy * coreW, ez + uz * coreW, ex - ux * coreW, ey - uy * coreW, ez - uz * coreW, t, fade);
               float back = tail * (0.45F + 0.55F * shape);
               wake.next(ex - this.dx * back, ey, ez - this.dz * back, ex, ey, ez, t, fade * shape);
               wakeDeep.next(ex - this.dx * back * 0.7F, ey + uy * thick * 0.5F, ez - this.dz * back * 0.7F, ex, ey + uy * thick * 0.5F, ez, t, fade * shape);
            }

         }
      }
   }

   private static final class Dust extends HerobrineFxParticles.Fx {
      private final float size;
      private final float spin;
      private final float spinSpeed;
      private final HerobrineFxParticles.Cell cell;
      private final float[] tint;

      Dust(ClientLevel level, double x, double y, double z, double vx, double vz, float size, RandomSource rng) {
         this(level, x, y, z, vx, vz, size, HerobrineFxParticles.DUST, rng);
      }

      Dust(ClientLevel level, double x, double y, double z, double vx, double vz, float size, float[] tint, RandomSource rng) {
         super(level, x, y, z, 0, 14 + rng.nextInt(14));
         this.tint = tint;
         this.size = size * (0.7F + rng.nextFloat() * 0.6F);
         this.spin = rng.nextFloat() * ((float)Math.PI * 2F);
         this.spinSpeed = (rng.nextFloat() - 0.5F) * 0.07F;
         this.cell = HerobrineFxParticles.SMOKE[rng.nextInt(HerobrineFxParticles.SMOKE.length)];
         this.xd = vx;
         this.yd = 0.012D + rng.nextDouble() * 0.022D;
         this.zd = vz;
      }

      public void tick() {
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         this.x += this.xd;
         this.y += this.yd;
         this.z += this.zd;
         this.xd *= 0.88D;
         this.yd *= 0.95D;
         this.zd *= 0.88D;
         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float t = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         float fade = HerobrineFxParticles.smooth(0.0F, 0.15F, t) * (1.0F - t) * 0.5F;
         float s = this.size * (0.7F + 0.8F * t);
         HerobrineFxParticles.billboard(out, camera, this.cell, Mth.lerp((double)partial, this.xo, this.x), Mth.lerp((double)partial, this.yo, this.y), Mth.lerp((double)partial, this.zo, this.z), s, s, this.spin + this.spinSpeed * time, this.tint, fade, fade);
      }
   }

   private static final class Ember extends HerobrineFxParticles.Fx {
      private final float size;
      private final float[] tint;

      Ember(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, int phase, RandomSource rng) {
         super(level, x, y, z, phase, 8 + rng.nextInt(13));
         this.xd = vx;
         this.yd = vy;
         this.zd = vz;
         this.size = 0.018F + rng.nextFloat() * 0.02F;
         this.tint = rng.nextInt(4) == 0 ? HerobrineFxParticles.WHITE : this.rim;
      }

      public void tick() {
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         this.x += this.xd;
         this.y += this.yd;
         this.z += this.zd;
         this.xd *= 0.86D;
         this.yd = this.yd * 0.86D + 0.004D;
         this.zd *= 0.86D;
         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float t = HerobrineFxParticles.clamp01(((float)this.age + partial) / (float)this.lifetime);
         float fade = 1.0F - t * t;
         Vec3 head = new Vec3(Mth.lerp((double)partial, this.xo, this.x), Mth.lerp((double)partial, this.yo, this.y), Mth.lerp((double)partial, this.zo, this.z));
         Vec3 motion = (new Vec3(this.xd, this.yd, this.zd)).scale(2.6D);
         Vec3 tail = motion.lengthSqr() < 0.004D ? head.add(0.0D, -0.065D, 0.0D) : head.subtract(motion);
         float s = this.size * (1.0F - 0.4F * t);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, head, s * 0.4F, s * 1.6F, this.tint, 1.0F, 0.8F, 0.0F, fade);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, head, 0.0F, s * 0.6F, HerobrineFxParticles.WHITE, 1.0F, 0.9F, 0.0F, fade);
      }
   }

   private static final class Flare extends HerobrineFxParticles.Fx {
      private final float scale;
      private final int entity;

      Flare(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.b());
         this.scale = o.a();
         this.entity = o.entity();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float t = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         float bright = HerobrineFxParticles.smooth(0.0F, 0.18F, t) * (1.0F - HerobrineFxParticles.smooth(0.45F, 1.0F, t));
         if (!(bright <= 0.0F)) {
            double wx = this.x;
            double wy = this.y;
            double wz = this.z;
            Entity follow = this.entity >= 0 ? this.level.getEntity(this.entity) : null;
            if (follow != null) {
               Vec3 eyes = follow.getEyePosition(partial).add(follow.getViewVector(partial).scale(0.28D));
               wx = eyes.x;
               wy = eyes.y;
               wz = eyes.z;
            }

            float w = this.scale * (1.3F + 0.9F * t);
            float h = this.scale * 0.2F;
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, wx, wy, wz, this.scale * 0.55F, this.scale * 0.55F, 0.0F, this.rim, 0.8F * bright, 0.15F * bright);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.FLARE, wx, wy, wz, w, h, 0.0F, this.deep, bright, 0.5F * bright);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.FLARE, wx, wy, wz, w * 0.7F, h * 0.5F, 0.0F, HerobrineFxParticles.WHITE, bright, 0.8F * bright);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.STAR, wx, wy, wz, this.scale * 0.3F, this.scale * 0.3F, 0.0F, HerobrineFxParticles.WHITE, bright, 0.7F * bright);
         }
      }
   }

   private abstract static class Fx extends Particle {
      final int phase;
      final float[] deep;
      final float[] rim;

      Fx(ClientLevel level, double x, double y, double z, int phase, int life) {
         super(level, x, y, z);
         this.phase = Mth.clamp(phase, 0, 3);
         this.deep = HerobrineFxParticles.DEEP[this.phase];
         this.rim = HerobrineFxParticles.RIM[this.phase];
         this.lifetime = life;
         this.hasPhysics = false;
         this.gravity = 0.0F;
      }

      public ParticleRenderType getRenderType() {
         return HerobrineFxParticles.BLEND;
      }

      public boolean shouldCull() {
         return false;
      }

      public void tick() {
         if (this.age++ >= this.lifetime) {
            this.remove();
         }

      }
   }

   private static final class Inflow extends HerobrineFxParticles.Fx {
      private final double cx;
      private final double cy;
      private final double cz;
      private final float startRadius;
      private final float startAngle;
      private final float startHeight;
      private final float turn;
      private final float size;
      private final float[] tint;

      Inflow(ClientLevel level, double cx, double cy, double cz, float radius, float height, int phase, RandomSource rng) {
         super(level, cx, cy, cz, phase, 14 + rng.nextInt(12));
         this.cx = cx;
         this.cy = cy;
         this.cz = cz;
         this.startRadius = radius * (0.45F + 0.55F * rng.nextFloat());
         this.startAngle = rng.nextFloat() * ((float)Math.PI * 2F);
         this.startHeight = (rng.nextFloat() - 0.6F) * height;
         this.turn = 1.1F + rng.nextFloat() * 1.2F;
         this.size = 0.03F + rng.nextFloat() * 0.035F;
         this.tint = rng.nextInt(4) == 0 ? HerobrineFxParticles.WHITE : this.rim;
      }

      private Vec3 at(float time) {
         float t = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         float in = t * t;
         float angle = this.startAngle + this.turn * in;
         float r = this.startRadius * (1.0F - in);
         return new Vec3(this.cx + (double)(Mth.cos(angle) * r), this.cy + (double)(this.startHeight * (1.0F - in)), this.cz + (double)(Mth.sin(angle) * r));
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         Vec3 head = this.at(time);
         Vec3 middle = this.at(Math.max(0.0F, time - 0.8F));
         Vec3 tail = this.at(Math.max(0.0F, time - 3.0F));
         float fade = HerobrineFxParticles.smooth(0.0F, 0.2F, time / (float)this.lifetime) * HerobrineFxParticles.smooth(2.0F, 6.0F, (float)head.distanceTo(camera.getPosition()));
         if (!(fade <= 0.0F)) {
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, middle, 0.0F, this.size * 1.8F, this.tint, 1.0F, 0.75F, 0.0F, fade);
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, middle, head, this.size * 1.8F, 0.0F, this.tint, 1.0F, 0.75F, fade, fade);
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, tail, middle, 0.0F, this.size * 0.6F, HerobrineFxParticles.WHITE, 1.0F, 0.9F, 0.0F, fade);
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, middle, head, this.size * 0.6F, 0.0F, HerobrineFxParticles.WHITE, 1.0F, 0.9F, fade, fade);
         }
      }
   }

   private abstract static class Owned extends HerobrineFxParticles.Fx {
      private final int owner;
      private final int generation;

      Owned(ClientLevel level, double x, double y, double z, int phase, int life, int owner) {
         super(level, x, y, z, phase, life);
         this.owner = owner;
         this.generation = HerobrineFxParticles.GENERATION.getOrDefault(owner, 0);
      }

      public void tick() {
         if (HerobrineFxParticles.GENERATION.getOrDefault(this.owner, 0) != this.generation) {
            this.remove();
         } else {
            super.tick();
         }
      }
   }

   private static final class Pillar extends HerobrineFxParticles.Fx {
      private final float width;
      private final float height;

      Pillar(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.c());
         this.width = o.a();
         this.height = o.b();
         HerobrineFxParticles.spawnEmbers(level, x, y + 0.6D, z, this.phase, Math.round(this.width * 12.0F), this.width * 0.5F, 0.45F, this.random);
      }

      public void tick() {
         if (this.age < this.lifetime / 2) {
            double up = this.random.nextDouble() * (double)this.height * 0.5D;
            HerobrineFxParticles.spawnEmbers(this.level, this.x, this.y + up, this.z, this.phase, Math.round(this.width * 2.0F), this.width * 0.4F, 0.2F, this.random);
         }

         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float t = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         float thin = 1.0F - HerobrineFxParticles.smooth(0.2F, 1.0F, t);
         if (!(thin <= 0.0F)) {
            Vec3 bottom = new Vec3(this.x, this.y, this.z);
            Vec3 top = bottom.add(0.0D, (double)(this.height * HerobrineFxParticles.easeOut(time / 3.0F)), 0.0D);
            float w = this.width * (0.3F + 0.7F * thin);
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, bottom, top, w * 1.8F, w * 0.9F, this.deep, thin, 0.8F * thin, 1.0F, 0.0F);
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, bottom, top, w, w * 0.6F, this.rim, thin, 0.6F * thin, 1.0F, 0.0F);
            HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, bottom, top, w * 0.42F, w * 0.25F, HerobrineFxParticles.WHITE, thin, 0.85F * thin, 1.0F, 0.0F);
            float flash = 1.0F - HerobrineFxParticles.smooth(0.0F, 0.5F, t);
            float size = this.width * (1.0F + flash * 1.4F);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, this.x, this.y + 0.5D, this.z, size * 1.3F, size * 1.3F, 0.0F, this.rim, 0.9F * thin, 0.15F * thin);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.FLARE, this.x, this.y + 0.5D, this.z, size * 2.4F, size * 0.3F, 0.0F, HerobrineFxParticles.WHITE, flash, 0.6F * flash);
         }
      }
   }

   public static final class Provider implements ParticleProvider<HerobrineFxOptions> {
      public Particle createParticle(HerobrineFxOptions o, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         Object var10000;
         switch (o.kind()) {
            case SLASH:
               var10000 = new HerobrineFxParticles.Slash(level, x, y, z, o);
               break;
            case SHOCK:
               var10000 = new HerobrineFxParticles.Shock(level, x, y, z, o);
               break;
            case CRESCENT:
               var10000 = new HerobrineFxParticles.Crescent(level, x, y, z, o);
               break;
            case BLINK:
               var10000 = new HerobrineFxParticles.Blink(level, x, y, z, o);
               break;
            case BURST:
               var10000 = new HerobrineFxParticles.Burst(level, x, y, z, o);
               break;
            case FLARE:
               var10000 = new HerobrineFxParticles.Flare(level, x, y, z, o);
               break;
            case SPARKS:
               var10000 = new HerobrineFxParticles.Sparks(level, x, y, z, o);
               break;
            case DUST:
               HerobrineFxParticles.spawnDust(level, x, y, z, (int)o.a(), o.b(), o.c(), 0.1F, level.random);
               var10000 = null;
               break;
            case ZONE:
               var10000 = o.d() > 0.0F ? HerobrineFxParticles.Zone.track(level, x, y, z, o) : new HerobrineFxParticles.Zone(level, x, y, z, o);
               break;
            case RECT:
               var10000 = HerobrineFxParticles.Rect.track(level, x, y, z, o);
               break;
            case VORTEX:
               var10000 = new HerobrineFxParticles.Vortex(level, x, y, z, o);
               break;
            case PILLAR:
               var10000 = new HerobrineFxParticles.Pillar(level, x, y, z, o);
               break;
            case STREAK:
               var10000 = new HerobrineFxParticles.Streak(level, x, y, z, o);
               break;
            case CRACK:
               var10000 = new HerobrineFxParticles.Crack(level, x, y, z, o);
               break;
            case COMET:
               var10000 = new HerobrineFxParticles.Comet(level, x, y, z, o);
               break;
            case RAYS:
               var10000 = new HerobrineFxParticles.Rays(level, x, y, z, o);
               break;
            case EMBERS:
               HerobrineFxParticles.spawnEmbers(level, x, y, z, o.phase(), (int)o.a(), o.b(), o.c(), level.random);
               var10000 = null;
               break;
            case CANCEL:
               HerobrineFxParticles.GENERATION.merge(o.entity(), 1, Integer::sum);
               var10000 = null;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return (Particle)var10000;
      }
   }

   private static final class Rays extends HerobrineFxParticles.Owned {
      private static final int COUNT = 28;
      private final int follow;
      private final Vec3[] dirs = new Vec3[28];
      private final float[] start = new float[28];
      private final float[] reach = new float[28];

      Rays(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.a(), o.entity());
         this.follow = o.entity();

         for(int i = 0; i < 28; ++i) {
            Vec3 dir = new Vec3(this.random.nextDouble() - 0.5D, this.random.nextDouble() - 0.3D, this.random.nextDouble() - 0.5D);
            this.dirs[i] = dir.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 1.0D, 0.0D) : dir.normalize();
            this.start[i] = (float)i / 28.0F * 0.9F;
            this.reach[i] = 2.5F + this.random.nextFloat() * 4.5F;
         }

      }

      private Vec3 heart(float partial) {
         Entity entity = this.level.getEntity(this.follow);
         return entity != null ? entity.getPosition(partial).add(0.0D, 1.2D, 0.0D) : new Vec3(this.x, this.y + 1.2D, this.z);
      }

      public void tick() {
         Vec3 at = this.heart(1.0F);
         HerobrineFxParticles.spawnEmbers(this.level, at.x, at.y, at.z, this.phase, 1 + this.age / 25, 0.5F, 0.3F, this.random);
         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float t = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         Vec3 at = this.heart(partial);
         float turn = time * 0.012F;

         for(int i = 0; i < 28; ++i) {
            if (!(t <= this.start[i])) {
               float grow = HerobrineFxParticles.easeOut((t - this.start[i]) * 7.0F);
               float flicker = 0.7F + 0.3F * Mth.sin(time * 0.5F + (float)i * 1.7F);
               Vec3 far = at.add(this.dirs[i].yRot(turn).scale((double)(this.reach[i] * grow * (0.7F + 0.5F * t))));
               HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, at, far, 0.03F, 0.42F * grow, this.deep, flicker, 0.6F, 1.0F, 0.0F);
               HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, at, far, 0.015F, 0.16F * grow, HerobrineFxParticles.WHITE, flicker, 0.85F, 1.0F, 0.0F);
            }
         }

         float size = 0.5F + 1.6F * t;
         HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, at.x, at.y, at.z, size, size, 0.0F, this.rim, 0.8F, 0.15F);
         HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, at.x, at.y, at.z, size * 0.4F, size * 0.4F, 0.0F, HerobrineFxParticles.WHITE, 0.9F, 0.4F);
      }
   }

   private static final class Rect extends HerobrineFxParticles.Owned {
      private static final Map<Integer, HerobrineFxParticles.Rect> TRACKED = new HashMap();
      private float halfX;
      private float halfZ;
      private float[][] ground;

      static HerobrineFxParticles.Rect track(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         HerobrineFxParticles.Rect rect = (HerobrineFxParticles.Rect)TRACKED.get(o.entity());
         if (rect != null && rect.isAlive()) {
            rect.resize(o.a(), o.b());
            rect.lifetime = rect.age + (int)o.c();
            return null;
         } else {
            rect = new HerobrineFxParticles.Rect(level, x, y, z, o);
            TRACKED.put(o.entity(), rect);
            return rect;
         }
      }

      Rect(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.c(), o.entity());
         this.resize(o.a(), o.b());
      }

      private void resize(float halfX, float halfZ) {
         this.halfX = halfX;
         this.halfZ = halfZ;
         int cols = Math.round(halfX * 2.0F);
         int rows = Math.round(halfZ * 2.0F);
         this.ground = new float[cols][rows];

         for(int i = 0; i < cols; ++i) {
            for(int j = 0; j < rows; ++j) {
               this.ground[i][j] = (float)(HerobrineFxParticles.groundY(this.level, this.x - (double)halfX + (double)i + 0.5D, this.z - (double)halfZ + (double)j + 0.5D, this.y) - this.y) + 0.06F;
            }
         }

      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float fade = HerobrineFxParticles.smooth(0.0F, 3.0F, time) * (1.0F - HerobrineFxParticles.smooth((float)this.lifetime - 2.0F, (float)this.lifetime, time));
         if (!(fade <= 0.0F)) {
            float beat = 0.72F + 0.28F * Mth.sin(time * 0.8F);
            Vec3 cam = camera.getPosition();
            float x0 = (float)(this.x - (double)this.halfX - cam.x);
            float z0 = (float)(this.z - (double)this.halfZ - cam.z);
            float oy = (float)(this.y - cam.y);
            float fillLight = 0.2F * beat * fade;
            float fillBlock = 0.1F * fade;
            float glow = beat * fade;
            float glowBlock = 0.6F * fade;
            int cols = this.ground.length;
            int rows = this.ground[0].length;

            for(int i = 0; i < cols; ++i) {
               for(int j = 0; j < rows; ++j) {
                  float px = x0 + (float)i;
                  float pz = z0 + (float)j;
                  float py = oy + this.ground[i][j];
                  HerobrineFxParticles.bar(out, HerobrineFxParticles.FILL, px, py, pz + 0.5F, px + 1.0F, py, pz + 0.5F, 0.5F, this.deep, fillLight, fillBlock);
                  if (i == 0) {
                     this.edgeLine(out, px, py, pz, px, py, pz + 1.0F, glow, glowBlock);
                  }

                  if (i == cols - 1) {
                     this.edgeLine(out, px + 1.0F, py, pz, px + 1.0F, py, pz + 1.0F, glow, glowBlock);
                  }

                  if (j == 0) {
                     this.edgeLine(out, px, py, pz, px + 1.0F, py, pz, glow, glowBlock);
                  }

                  if (j == rows - 1) {
                     this.edgeLine(out, px, py, pz + 1.0F, px + 1.0F, py, pz + 1.0F, glow, glowBlock);
                  }
               }
            }

         }
      }

      private void edgeLine(VertexConsumer out, float x0, float y0, float z0, float x1, float y1, float z1, float light, float block) {
         HerobrineFxParticles.bar(out, HerobrineFxParticles.CORE, x0, y0 + 0.01F, z0, x1, y1 + 0.01F, z1, 0.32F, this.rim, light, block);
         HerobrineFxParticles.bar(out, HerobrineFxParticles.CORE, x0, y0 + 0.02F, z0, x1, y1 + 0.02F, z1, 0.1F, HerobrineFxParticles.WHITE, light, block);
      }
   }

   private static final class Shock extends HerobrineFxParticles.Fx {
      private static final int SEGMENTS = 72;
      private static final int TILE = 24;
      private final float speed;
      private final float maxRadius;
      private final float wallHeight;
      private final float[] ground = new float[73];
      private boolean grounded;

      Shock(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), Mth.ceil((o.b() - 0.5F) / o.a()) + 2);
         this.speed = o.a();
         this.maxRadius = o.b();
         this.wallHeight = o.c();
         this.sampleGround();
      }

      private float radius(float time) {
         return Math.min(0.5F + this.speed * (time + 1.0F), this.maxRadius);
      }

      private void sampleGround() {
         float r = this.radius((float)this.age + 1.0F);

         for(int i = 0; i <= 72; ++i) {
            float angle = (float)i * ((float)Math.PI * 2F) / 72.0F;
            float target = (float)(HerobrineFxParticles.groundY(this.level, this.x + (double)(Mth.cos(angle) * r), this.z + (double)(Mth.sin(angle) * r), this.y + (double)this.ground[i]) - this.y);
            this.ground[i] = this.grounded ? Mth.lerp(0.55F, this.ground[i], target) : target;
         }

         this.ground[72] = this.ground[0];
         this.grounded = true;
      }

      public void tick() {
         this.sampleGround();
         float r = this.radius((float)this.age);

         for(int i = Math.round(r * 0.5F); i > 0; --i) {
            float angle = this.random.nextFloat() * ((float)Math.PI * 2F);
            int seg = Mth.clamp((int)(angle / ((float)Math.PI * 2F) * 72.0F), 0, 72);
            double px = this.x + (double)(Mth.cos(angle) * r);
            double py = this.y + (double)this.ground[seg];
            double pz = this.z + (double)(Mth.sin(angle) * r);
            if (i % 3 == 0) {
               HerobrineFxParticles.spawnEmbers(this.level, px, py + 0.2D, pz, this.phase, 1, 0.1F, 0.2F, this.random);
            } else {
               HerobrineFxParticles.spawnDust(this.level, px, py, pz, 1, 0.1F, 0.42F, 0.05F, this.random);
            }
         }

         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float r = this.radius(time);
         float fade = 1.0F - HerobrineFxParticles.smooth(0.72F, 1.0F, r / this.maxRadius);
         if (!(fade <= 0.0F)) {
            Vec3 cam = camera.getPosition();
            float ox = (float)(this.x - cam.x);
            float oy = (float)(this.y - cam.y);
            float oz = (float)(this.z - cam.z);
            float band = Math.min(r * 0.8F, 1.8F);
            HerobrineFxParticles.Strip floorDeep = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.FLOOR, this.deep, 1.0F, 0.9F);
            HerobrineFxParticles.Strip floorRim = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.FLOOR, this.rim, 0.9F, 0.55F);
            HerobrineFxParticles.Strip wall = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.WALL, this.rim, 1.0F, 0.7F);
            HerobrineFxParticles.Strip wallCore = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.WALL, HerobrineFxParticles.WHITE, 0.7F, 0.45F);
            HerobrineFxParticles.Strip front = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.CORE, HerobrineFxParticles.WHITE, 1.0F, 0.85F);
            HerobrineFxParticles.Strip[] strips = new HerobrineFxParticles.Strip[]{floorDeep, floorRim, wall, wallCore, front};

            for(int i = 0; i <= 72; ++i) {
               float angle = (float)i * ((float)Math.PI * 2F) / 72.0F;
               float cos = Mth.cos(angle);
               float sin = Mth.sin(angle);
               float g = this.ground[i] + 0.06F;
               boolean seam = i > 0 && i % 24 == 0;
               float t = seam ? 1.0F : (float)(i % 24) / 24.0F;
               float rIn = Math.max(0.0F, r - band);
               float rMid = r - band * 0.5F;
               float rOut = r + 0.12F;
               float y0 = oy + g;
               floorDeep.next(ox + cos * rIn, y0, oz + sin * rIn, ox + cos * rOut, y0, oz + sin * rOut, t, fade);
               floorRim.next(ox + cos * rMid, y0, oz + sin * rMid, ox + cos * rOut, y0, oz + sin * rOut, t, fade);
               if (this.wallHeight > 0.0F) {
                  wall.next(ox + cos * r, y0, oz + sin * r, ox + cos * r, y0 + this.wallHeight, oz + sin * r, t, fade);
                  wallCore.next(ox + cos * r, y0, oz + sin * r, ox + cos * r, y0 + this.wallHeight * 0.55F, oz + sin * r, t, fade);
               }

               front.next(ox + cos * (r - 0.1F), y0 + 0.01F, oz + sin * (r - 0.1F), ox + cos * (r + 0.1F), y0 + 0.01F, oz + sin * (r + 0.1F), t, fade);
               if (seam) {
                  for(HerobrineFxParticles.Strip strip : strips) {
                     strip.wrap();
                  }
               }
            }

         }
      }
   }

   private static final class Slash extends HerobrineFxParticles.Fx {
      private final float radius;
      private final float width;
      private final float fromDeg;
      private final float toDeg;
      private final float sweep;
      private final float ax;
      private final float ay;
      private final float az;
      private final float bx;
      private final float by;
      private final float bz;
      private final float nx;
      private final float ny;
      private final float nz;

      Slash(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), 13);
         this.radius = o.d();
         this.width = o.e();
         this.fromDeg = o.f();
         this.toDeg = o.g();
         this.sweep = Math.abs(this.toDeg - this.fromDeg) > 200.0F ? 4.0F : 3.0F;
         float roll = (float)Math.toRadians((double)o.c());
         float fx = o.a();
         float fz = o.b();
         this.ax = fx;
         this.ay = 0.0F;
         this.az = fz;
         float cos = Mth.cos(roll);
         float sin = Mth.sin(roll);
         this.bx = -fz * cos;
         this.by = sin;
         this.bz = fx * cos;
         this.nx = this.ay * this.bz - this.az * this.by;
         this.ny = this.az * this.bx - this.ax * this.bz;
         this.nz = this.ax * this.by - this.ay * this.bx;
      }

      public void tick() {
         float head = HerobrineFxParticles.easeOut(((float)this.age + 1.0F) / this.sweep);
         if ((float)this.age < this.sweep) {
            double angle = Math.toRadians((double)(this.fromDeg + (this.toDeg - this.fromDeg) * head));
            float cos = (float)Math.cos(angle) * this.radius;
            float sin = (float)Math.sin(angle) * this.radius;
            HerobrineFxParticles.spawnEmbers(this.level, this.x + (double)(this.ax * cos) + (double)(this.bx * sin), this.y + (double)(this.ay * cos) + (double)(this.by * sin), this.z + (double)(this.az * cos) + (double)(this.bz * sin), this.phase, 5, 0.2F, 0.26F, this.random);
         }

         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float head = HerobrineFxParticles.easeOut(time / this.sweep);
         float tailTime = HerobrineFxParticles.clamp01((time - this.sweep * 0.6F) / ((float)this.lifetime - this.sweep * 0.6F));
         float tail = tailTime * tailTime;
         if (!(head - tail < 0.01F)) {
            float fade = 1.0F - HerobrineFxParticles.smooth(0.62F, 1.0F, time / (float)this.lifetime);
            HerobrineFxParticles.Cell blade = HerobrineFxParticles.BLADE[Mth.clamp((int)(HerobrineFxParticles.clamp01((time - this.sweep) / ((float)this.lifetime - this.sweep)) * (float)HerobrineFxParticles.BLADE.length), 0, HerobrineFxParticles.BLADE.length - 1)];
            Vec3 cam = camera.getPosition();
            float ox = (float)(this.x - cam.x);
            float oy = (float)(this.y - cam.y);
            float oz = (float)(this.z - cam.z);
            int segments = Mth.clamp((int)(Math.abs(this.toDeg - this.fromDeg) * (head - tail) / 5.0F), 10, 72);
            HerobrineFxParticles.Strip outerGlow = new HerobrineFxParticles.Strip(out, blade, this.deep, 1.0F, 0.9F);
            HerobrineFxParticles.Strip innerGlow = new HerobrineFxParticles.Strip(out, blade, this.rim, 0.9F, 0.55F);
            HerobrineFxParticles.Strip crossUp = new HerobrineFxParticles.Strip(out, blade, this.rim, 0.7F, 0.4F);
            HerobrineFxParticles.Strip crossDown = new HerobrineFxParticles.Strip(out, blade, this.rim, 0.7F, 0.4F);
            HerobrineFxParticles.Strip core = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.CORE, HerobrineFxParticles.WHITE, 1.0F, 0.95F);
            HerobrineFxParticles.Strip coreCross = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.CORE, HerobrineFxParticles.WHITE, 0.9F, 0.8F);

            for(int i = 0; i <= segments; ++i) {
               float s = (float)i / (float)segments;
               float along = tail + (head - tail) * s;
               float shape = (float)(Math.pow((double)s, 0.65D) * Math.pow(1.0D - (double)s, 0.32D)) * 1.72F;
               double angle = Math.toRadians((double)(this.fromDeg + (this.toDeg - this.fromDeg) * along));
               float dirX = this.ax * (float)Math.cos(angle) + this.bx * (float)Math.sin(angle);
               float dirY = this.ay * (float)Math.cos(angle) + this.by * (float)Math.sin(angle);
               float dirZ = this.az * (float)Math.cos(angle) + this.bz * (float)Math.sin(angle);
               float w = this.width * shape;
               float inner = this.radius - w * 0.78F;
               float outer = this.radius + w * 0.22F;
               float mid = this.radius + w * 0.1F;
               float px = ox + dirX * mid;
               float py = oy + dirY * mid;
               float pz = oz + dirZ * mid;
               float h = w * 0.34F;
               outerGlow.next(ox + dirX * inner, oy + dirY * inner, oz + dirZ * inner, ox + dirX * outer, oy + dirY * outer, oz + dirZ * outer, along, fade);
               float innerStart = this.radius - w * 0.4F;
               innerGlow.next(ox + dirX * innerStart, oy + dirY * innerStart, oz + dirZ * innerStart, ox + dirX * outer, oy + dirY * outer, oz + dirZ * outer, along, fade);
               crossUp.next(px + this.nx * h, py + this.ny * h, pz + this.nz * h, px, py, pz, along, fade * 0.8F);
               crossDown.next(px - this.nx * h, py - this.ny * h, pz - this.nz * h, px, py, pz, along, fade * 0.8F);
               float coreW = Math.min(0.13F, w * 0.16F);
               core.next(px - dirX * coreW, py - dirY * coreW, pz - dirZ * coreW, px + dirX * coreW, py + dirY * coreW, pz + dirZ * coreW, along, fade);
               coreCross.next(px - this.nx * coreW, py - this.ny * coreW, pz - this.nz * coreW, px + this.nx * coreW, py + this.ny * coreW, pz + this.nz * coreW, along, fade);
            }

         }
      }
   }

   private static final class Sparks extends HerobrineFxParticles.Fx {
      private final float size;

      Sparks(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), 5);
         this.size = 0.4F + o.b();
         HerobrineFxParticles.spawnEmbers(level, x, y, z, this.phase, (int)o.a(), o.b(), o.c(), this.random);
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float fade = 1.0F - HerobrineFxParticles.clamp01(((float)this.age + partial) / (float)this.lifetime);
         HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, this.x, this.y, this.z, this.size * 1.2F, this.size * 1.2F, 0.0F, this.rim, 0.7F * fade, 0.15F * fade);
         HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.STAR, this.x, this.y, this.z, this.size * 0.6F, this.size * 0.6F, 0.0F, HerobrineFxParticles.WHITE, 0.9F * fade, 0.6F * fade);
      }
   }

   private static final class Streak extends HerobrineFxParticles.Fx {
      private final Vec3 from;
      private final Vec3 to;
      private final float width;

      Streak(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.e());
         this.from = new Vec3(x, y, z);
         this.to = this.from.add((double)o.a(), (double)o.b(), (double)o.c());
         this.width = o.d();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float f0 = 1.0F - HerobrineFxParticles.clamp01((time + 1.0F) / (float)this.lifetime);
         float f1 = 1.0F - HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, this.from, this.to, this.width * 1.7F * f0, this.width * 1.7F * f1, this.deep, 0.9F, 0.6F, f0, f1);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, this.from, this.to, this.width * f0, this.width * f1, this.rim, 0.9F, 0.6F, f0, f1);
         HerobrineFxParticles.beam(out, camera, HerobrineFxParticles.CORE, this.from, this.to, this.width * 0.4F * f0, this.width * 0.4F * f1, HerobrineFxParticles.WHITE, 1.0F, 0.85F, f0, f1);
      }
   }

   private static final class Strip {
      private final VertexConsumer out;
      private final HerobrineFxParticles.Cell cell;
      private final float[] tint;
      private final float light;
      private final float block;
      private boolean started;
      private float ax;
      private float ay;
      private float az;
      private float bx;
      private float by;
      private float bz;
      private float pt;
      private float pf;

      Strip(VertexConsumer out, HerobrineFxParticles.Cell cell, float[] tint, float light, float block) {
         this.out = out;
         this.cell = cell;
         this.tint = tint;
         this.light = light;
         this.block = block;
      }

      void next(float nax, float nay, float naz, float nbx, float nby, float nbz, float t, float fade) {
         if (this.started) {
            float r0 = this.tint[0] * this.light * this.pf;
            float g0 = this.tint[1] * this.light * this.pf;
            float b0 = this.tint[2] * this.light * this.pf;
            float a0 = this.block * this.pf;
            float r1 = this.tint[0] * this.light * fade;
            float g1 = this.tint[1] * this.light * fade;
            float b1 = this.tint[2] * this.light * fade;
            float a1 = this.block * fade;
            HerobrineFxParticles.vertex(this.out, this.ax, this.ay, this.az, this.cell.u(this.pt), this.cell.v0, r0, g0, b0, a0);
            HerobrineFxParticles.vertex(this.out, this.bx, this.by, this.bz, this.cell.u(this.pt), this.cell.v1, r0, g0, b0, a0);
            HerobrineFxParticles.vertex(this.out, nbx, nby, nbz, this.cell.u(t), this.cell.v1, r1, g1, b1, a1);
            HerobrineFxParticles.vertex(this.out, nax, nay, naz, this.cell.u(t), this.cell.v0, r1, g1, b1, a1);
         }

         this.ax = nax;
         this.ay = nay;
         this.az = naz;
         this.bx = nbx;
         this.by = nby;
         this.bz = nbz;
         this.pt = t;
         this.pf = fade;
         this.started = true;
      }

      void wrap() {
         this.pt = 0.0F;
      }
   }

   private static final class Vortex extends HerobrineFxParticles.Owned {
      private final float radius;
      private final float height;

      Vortex(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.c(), o.entity());
         this.radius = o.a();
         this.height = o.b();
      }

      public void tick() {
         float t = (float)this.age / (float)this.lifetime;
         int count = HerobrineFxParticles.decor(Math.round(this.radius * (0.2F + 0.5F * t)));

         for(int i = 0; i < count; ++i) {
            Minecraft.getInstance().particleEngine.add(new HerobrineFxParticles.Inflow(this.level, this.x, this.y, this.z, this.radius, this.height, this.phase, this.random));
         }

         if (this.radius > 10.0F && this.random.nextFloat() < 0.5F && HerobrineFxParticles.decor(2) > 0) {
            float angle = this.random.nextFloat() * ((float)Math.PI * 2F);
            float far = this.radius * (0.4F + this.random.nextFloat() * 0.5F);
            float cos = Mth.cos(angle);
            float sin = Mth.sin(angle);
            double gx = this.x + (double)(cos * far);
            double gz = this.z + (double)(sin * far);
            Minecraft.getInstance().particleEngine.add(new HerobrineFxParticles.Dust(this.level, gx, HerobrineFxParticles.groundY(this.level, gx, gz, this.y) + 0.15D, gz, (double)(-cos) * 0.22D, (double)(-sin) * 0.22D, 0.5F, this.random));
         }

         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float t = HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         float fade = HerobrineFxParticles.smooth(0.0F, 6.0F, time) * (1.0F - HerobrineFxParticles.smooth((float)this.lifetime - 3.0F, (float)this.lifetime, time));
         if (!(fade <= 0.0F)) {
            float flicker = 0.85F + 0.15F * Mth.sin(time * 1.7F);
            float size = (0.5F + this.radius * 0.12F * t) * flicker;
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, this.x, this.y, this.z, size, size, 0.0F, this.rim, 0.85F * fade, 0.15F * fade);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.GLOW, this.x, this.y, this.z, size * 0.45F, size * 0.45F, 0.0F, HerobrineFxParticles.WHITE, 0.9F * fade, 0.4F * fade);
            HerobrineFxParticles.billboard(out, camera, HerobrineFxParticles.FLARE, this.x, this.y, this.z, size * 1.5F, size * 0.2F, 0.0F, HerobrineFxParticles.WHITE, 0.8F * fade, 0.5F * fade);
         }
      }
   }

   private static final class Zone extends HerobrineFxParticles.Owned {
      private static final float LIFT = 0.06F;
      private static final Map<Integer, HerobrineFxParticles.Zone> TRACKED = new HashMap();
      private final float radius;
      private final float wall;
      private final boolean tracked;
      private final int segments;
      private final int rings;
      private final float[][] ground;
      private double toX;
      private double toY;
      private double toZ;

      static HerobrineFxParticles.Zone track(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         HerobrineFxParticles.Zone zone = (HerobrineFxParticles.Zone)TRACKED.get(o.entity());
         if (zone != null && zone.isAlive() && zone.radius == o.a()) {
            zone.toX = x;
            zone.toY = y;
            zone.toZ = z;
            zone.lifetime = zone.age + (int)o.b();
            return null;
         } else {
            zone = new HerobrineFxParticles.Zone(level, x, y, z, o);
            TRACKED.put(o.entity(), zone);
            return zone;
         }
      }

      Zone(ClientLevel level, double x, double y, double z, HerobrineFxOptions o) {
         super(level, x, y, z, o.phase(), (int)o.b(), o.entity());
         this.radius = o.a();
         this.wall = o.c();
         this.tracked = o.d() > 0.0F;
         this.segments = Mth.clamp((int)(this.radius * 12.0F), 24, 96);
         this.rings = Mth.clamp(Mth.ceil(this.radius / 2.0F), 1, 5);
         this.ground = new float[this.rings + 1][this.segments + 1];
         this.toX = x;
         this.toY = y;
         this.toZ = z;
         this.sampleGround();
      }

      private void sampleGround() {
         for(int ring = 0; ring <= this.rings; ++ring) {
            float r = this.radius * (float)ring / (float)this.rings;

            for(int seg = 0; seg <= this.segments; ++seg) {
               float angle = (float)seg * ((float)Math.PI * 2F) / (float)this.segments;
               this.ground[ring][seg] = (float)(HerobrineFxParticles.groundY(this.level, this.x + (double)(Mth.cos(angle) * r), this.z + (double)(Mth.sin(angle) * r), this.y) - this.y);
            }
         }

      }

      public void tick() {
         if (this.toX != this.x || this.toY != this.y || this.toZ != this.z) {
            this.x += (this.toX - this.x) * 0.5D;
            this.y += (this.toY - this.y) * 0.5D;
            this.z += (this.toZ - this.z) * 0.5D;
            if (Math.abs(this.toX - this.x) + Math.abs(this.toY - this.y) + Math.abs(this.toZ - this.z) < 0.05D) {
               this.x = this.toX;
               this.y = this.toY;
               this.z = this.toZ;
            }

            this.sampleGround();
         }

         if (this.random.nextFloat() < 0.25F + this.radius * 0.12F) {
            float angle = this.random.nextFloat() * ((float)Math.PI * 2F);
            int seg = Mth.clamp((int)(angle / ((float)Math.PI * 2F) * (float)this.segments), 0, this.segments);
            HerobrineFxParticles.spawnEmbers(this.level, this.x + (double)(Mth.cos(angle) * this.radius), this.y + (double)this.ground[this.rings][seg] + 0.15D, this.z + (double)(Mth.sin(angle) * this.radius), this.phase, 1, 0.1F, 0.1F, this.random);
         }

         super.tick();
      }

      public void render(VertexConsumer out, Camera camera, float partial) {
         float time = (float)this.age + partial;
         float t = this.tracked ? 0.0F : HerobrineFxParticles.clamp01(time / (float)this.lifetime);
         float fade = HerobrineFxParticles.smooth(0.0F, 3.0F, time) * (1.0F - HerobrineFxParticles.smooth((float)this.lifetime - 3.0F, (float)this.lifetime, time));
         if (!(fade <= 0.0F)) {
            float beat = 0.72F + 0.28F * Mth.sin(time * (0.3F + t * t * 0.9F));
            Vec3 cam = camera.getPosition();
            float ox = (float)(this.x - cam.x);
            float oy = (float)(this.y - cam.y);
            float oz = (float)(this.z - cam.z);

            for(int ring = 0; ring < this.rings; ++ring) {
               float r0 = this.radius * (float)ring / (float)this.rings;
               float r1 = this.radius * (float)(ring + 1) / (float)this.rings;
               HerobrineFxParticles.Strip fill = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.FILL, this.deep, (0.14F + 0.26F * t) * (0.4F + 0.6F * ((float)ring + 1.0F) / (float)this.rings), 0.16F + 0.2F * t);

               for(int seg = 0; seg <= this.segments; ++seg) {
                  float angle = (float)seg * ((float)Math.PI * 2F) / (float)this.segments;
                  float cos = Mth.cos(angle);
                  float sin = Mth.sin(angle);
                  fill.next(ox + cos * r0, oy + this.ground[ring][seg] + 0.06F, oz + sin * r0, ox + cos * r1, oy + this.ground[ring + 1][seg] + 0.06F, oz + sin * r1, 0.5F, fade);
               }
            }

            float band = Math.min(this.radius * 0.5F, 1.4F);
            float sweep = this.radius * (this.tracked ? 1.0F - time * 0.08F % 1.0F : t);
            float where = sweep / this.radius * (float)this.rings;
            int low = Mth.clamp((int)where, 0, this.rings - 1);
            float between = where - (float)low;
            float sweepBand = Math.min(sweep, 1.1F);
            HerobrineFxParticles.Strip bandDeep = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.FLOOR, this.deep, 1.0F, 0.85F);
            HerobrineFxParticles.Strip bandRim = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.FLOOR, this.rim, 0.85F, 0.5F);
            HerobrineFxParticles.Strip edge = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.CORE, HerobrineFxParticles.WHITE, beat, 0.8F);
            HerobrineFxParticles.Strip wallRim = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.WALL, this.rim, beat, 0.65F);
            HerobrineFxParticles.Strip wallCore = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.WALL, HerobrineFxParticles.WHITE, 0.6F * beat, 0.4F);
            HerobrineFxParticles.Strip sweepRim = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.FLOOR, this.rim, 0.9F, 0.55F);
            HerobrineFxParticles.Strip sweepCore = new HerobrineFxParticles.Strip(out, HerobrineFxParticles.CORE, HerobrineFxParticles.WHITE, 0.85F, 0.7F);
            HerobrineFxParticles.Strip[] strips = new HerobrineFxParticles.Strip[]{bandDeep, bandRim, edge, wallRim, wallCore, sweepRim, sweepCore};
            int tile = Math.max(8, this.segments / 3);
            float height = this.wall * (0.6F + 0.4F * t);

            for(int seg = 0; seg <= this.segments; ++seg) {
               float angle = (float)seg * ((float)Math.PI * 2F) / (float)this.segments;
               float cos = Mth.cos(angle);
               float sin = Mth.sin(angle);
               boolean seam = seg > 0 && seg % tile == 0;
               float u = seam ? 1.0F : (float)(seg % tile) / (float)tile;
               float g = oy + this.ground[this.rings][seg] + 0.06F;
               float rIn = this.radius - band;
               float rMid = this.radius - band * 0.5F;
               float rOut = this.radius + 0.1F;
               bandDeep.next(ox + cos * rIn, g, oz + sin * rIn, ox + cos * rOut, g, oz + sin * rOut, u, fade);
               bandRim.next(ox + cos * rMid, g, oz + sin * rMid, ox + cos * rOut, g, oz + sin * rOut, u, fade);
               edge.next(ox + cos * (this.radius - 0.09F), g + 0.01F, oz + sin * (this.radius - 0.09F), ox + cos * (this.radius + 0.09F), g + 0.01F, oz + sin * (this.radius + 0.09F), u, fade);
               if (height > 0.0F) {
                  wallRim.next(ox + cos * this.radius, g, oz + sin * this.radius, ox + cos * this.radius, g + height, oz + sin * this.radius, u, fade);
                  wallCore.next(ox + cos * this.radius, g, oz + sin * this.radius, ox + cos * this.radius, g + height * 0.55F, oz + sin * this.radius, u, fade);
               }

               if (sweep > 0.3F) {
                  float gs = oy + Mth.lerp(between, this.ground[low][seg], this.ground[low + 1][seg]) + 0.06F + 0.02F;
                  float sIn = sweep - sweepBand;
                  sweepRim.next(ox + cos * sIn, gs, oz + sin * sIn, ox + cos * sweep, gs, oz + sin * sweep, u, fade);
                  sweepCore.next(ox + cos * (sweep - 0.07F), gs + 0.01F, oz + sin * (sweep - 0.07F), ox + cos * (sweep + 0.07F), gs + 0.01F, oz + sin * (sweep + 0.07F), u, fade);
               }

               if (seam) {
                  for(HerobrineFxParticles.Strip strip : strips) {
                     strip.wrap();
                  }
               }
            }

         }
      }
   }
}
