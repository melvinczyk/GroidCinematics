// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import com.groid.cinematics.openhand.paimon.wop.ce.api.render.RenderContext;
import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.GeneratedMesh;
import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.ShaderProgram;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonFxCast;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonVfxClient;
import com.groid.cinematics.openhand.paimon.wop.realm.client.RealmClient;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33C;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonEntropyRenderer {
   private static final int BATCH = 32;
   private static final ArrayList<PaimonEntropyRenderer.WorldObject> objects = new ArrayList();
   private static final float[][] uniforms = new float[6][128];
   private static ClientLevel world;
   private static int idle;
   private static RenderContext.Frame frame;
   private static Vec3 camera;
   private static final ArrayList<PaimonEntropyRenderer.Light> lights = new ArrayList();
   private static final Vec3 Y = new Vec3(0.0D, 1.0D, 0.0D);

   private PaimonEntropyRenderer() {
   }

   public static void ensureRegistered() {
      idle = 0;
      PaimonEntropyDriver.wake();
   }

   public static void prepareWorld(ClientLevel next) {
      if (next != world) {
         world = next;
         PaimonVfxClient.clear();
         release();
      }

   }

   @SubscribeEvent
   public static void tick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         ClientLevel next = Minecraft.getInstance().level;
         prepareWorld(next);
         if (next != null) {
            PaimonCeremonyClient.tick();
            PaimonVfxClient.prune();
            if (!PaimonVfxClient.hasCasts() && !PaimonCeremonyClient.active()) {
               if (++idle > 200 && !RealmClient.active()) {
                  release();
               }
            } else {
               idle = 0;
            }

         }
      }
   }

   public static void release() {
      objects.clear();
      lights.clear();
      frame = null;
      PaimonEntropyDriver.release();
   }

   static int drawDirect(RenderContext.Frame f, ShaderProgram program, PaimonWorldMeshes meshes, int depth, int flow, boolean realm, float floor, double centerX, double centerZ, float age, float veil) {
      gather(f);
      if (realm) {
         scenery(centerX, centerZ, age);
      }

      traversal(realm, centerX, centerZ, age, veil);
      ceremonies();
      objects.sort(Comparator.comparingDouble((PaimonEntropyRenderer.WorldObject s) -> s.center.distanceToSqr(camera)).reversed());
      program.use();
      program.matrix("uVP", new Matrix4f(f.viewProjection()));
      program.matrix("uInvVP", new Matrix4f(f.inverseViewProjection()));
      program.v2("uResolution", (float)f.width(), (float)f.height());
      program.i("uDepth", 0);
      program.i("uFlow", 1);
      bindTexture(0, depth);
      bindTexture(1, flow);
      GL33C.glEnable(2929);
      GL33C.glDepthFunc(515);
      GL33C.glDisable(2884);

      for(int pass = 1; pass >= 0; --pass) {
         program.i("uSolidPass", pass);
         GL33C.glDepthMask(pass == 1);
         ArrayList<PaimonEntropyRenderer.WorldObject> batch = new ArrayList(32);
         PaimonWorldMeshes.Shape current = null;

         for(PaimonEntropyRenderer.WorldObject object : objects) {
            if ((solid(object.kind) && object.alpha >= 0.995F) == (pass == 1)) {
               PaimonWorldMeshes.Shape shape = shape(object.kind);
               if (!batch.isEmpty() && (current != shape || batch.size() == 32)) {
                  drawBatch(program, meshes, current, batch);
                  batch.clear();
               }

               current = shape;
               batch.add(object);
            }
         }

         if (!batch.isEmpty()) {
            drawBatch(program, meshes, current, batch);
         }
      }

      GL33C.glDepthMask(false);
      return objects.size();
   }

   private static boolean solid(int kind) {
      return kind == 3 || kind == 4 || kind == 10 || kind == 15 || kind == 16 || kind == 17 || kind == 19 || kind == 20 || kind == 23 || kind == 27 || kind == 28 || kind == 29;
   }

   private static PaimonWorldMeshes.Shape shape(int kind) {
      PaimonWorldMeshes.Shape var10000;
      switch (kind) {
         case 0:
            var10000 = PaimonWorldMeshes.Shape.CRESCENT;
            break;
         case 1:
         case 7:
            var10000 = PaimonWorldMeshes.Shape.SEAL;
            break;
         case 2:
         case 5:
         case 8:
         case 9:
         case 17:
         case 18:
         case 20:
         case 21:
         case 22:
            var10000 = PaimonWorldMeshes.Shape.TUBE;
            break;
         case 3:
            var10000 = PaimonWorldMeshes.Shape.BLADE;
            break;
         case 4:
         case 11:
         case 16:
         case 19:
         case 23:
         case 24:
         case 25:
         case 26:
            var10000 = PaimonWorldMeshes.Shape.SPHERE;
            break;
         case 6:
         case 13:
         case 27:
         case 29:
            var10000 = PaimonWorldMeshes.Shape.RING;
            break;
         case 10:
         case 15:
            var10000 = PaimonWorldMeshes.Shape.SHARD;
            break;
         case 12:
         case 14:
            var10000 = PaimonWorldMeshes.Shape.LANE;
            break;
         case 28:
            var10000 = PaimonWorldMeshes.Shape.BASALT;
            break;
         default:
            throw new IllegalArgumentException("Unknown world material " + kind);
      }

      return var10000;
   }

   private static void bindTexture(int unit, int texture) {
      GL33C.glActiveTexture('蓀' + unit);
      GL33C.glBindTexture(3553, texture);
      if (GL.getCapabilities().OpenGL33 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL33C.glBindSampler(unit, 0);
      }

   }

   private static void drawBatch(ShaderProgram p, PaimonWorldMeshes meshes, PaimonWorldMeshes.Shape shape, List<PaimonEntropyRenderer.WorldObject> batch) {
      for(int j = 0; j < batch.size(); ++j) {
         pack((PaimonEntropyRenderer.WorldObject)batch.get(j), j);
      }

      String[] names = new String[]{"uOrigin", "uU", "uV", "uW", "uParams", "uExtra"};

      for(int j = 0; j < 6; ++j) {
         GL33C.glUniform4fv(p.location(names[j]), uniforms[j]);
      }

      meshes.draw(shape, batch.size());
   }

   private static void pack(PaimonEntropyRenderer.WorldObject s, int j) {
      int k = j * 4;
      Vec3 p = s.center.subtract(camera);
      put(0, k, (float)p.x, (float)p.y, (float)p.z, (float)s.kind);
      put(1, k, (float)s.u.x, (float)s.u.y, (float)s.u.z, s.seed);
      put(2, k, (float)s.v.x, (float)s.v.y, (float)s.v.z, (float)s.move);
      put(3, k, (float)s.w.x, (float)s.w.y, (float)s.w.z, 0.0F);
      put(4, k, s.age, s.progress, s.alpha, (float)s.cue);
      put(5, k, (float)s.u.length(), (float)s.v.length(), s.detail, solid(s.kind) && s.alpha >= 0.995F ? 1.0F : 0.0F);
   }

   static void drawLighting(RenderContext.Frame f, ShaderProgram p, GeneratedMesh quad, int depth) {
      p.use();
      p.matrix("uInvVP", new Matrix4f(f.inverseViewProjection()));
      p.i("uDepth", 0);
      bindTexture(0, depth);

      for(int start = 0; start < lights.size(); start += 32) {
         int count = Math.min(32, lights.size() - start);
         p.i("uCount", count);

         for(int j = 0; j < count; ++j) {
            PaimonEntropyRenderer.Light l = (PaimonEntropyRenderer.Light)lights.get(start + j);
            Vec3 point = l.center.subtract(camera);
            put(0, j * 4, (float)point.x, (float)point.y, (float)point.z, l.radius);
            put(1, j * 4, (float)l.color.x, (float)l.color.y, (float)l.color.z, 0.0F);
         }

         GL33C.glUniform4fv(p.location("uLights"), uniforms[0]);
         GL33C.glUniform4fv(p.location("uColors"), uniforms[1]);
         quad.draw(1);
      }

   }

   private static void put(int array, int k, float a, float b, float c, float d) {
      float[] v = uniforms[array];
      v[k] = a;
      v[k + 1] = b;
      v[k + 2] = c;
      v[k + 3] = d;
   }

   private static void gather(RenderContext.Frame f) {
      objects.clear();
      lights.clear();
      frame = f;
      camera = new Vec3(f.cameraX(), f.cameraY(), f.cameraZ());
      List<PaimonFxCast> casts = new ArrayList(PaimonVfxClient.snapshot());
      casts.sort(Comparator.comparingInt(PaimonEntropyRenderer::priority));

      for(PaimonFxCast cast : casts) {
         if (!(cast.alpha() < 0.002F) && !(cast.age() >= (double)cast.packet().duration())) {
            Vec3 a = cast.from();
            Vec3 b = cast.to();
            Vec3 ab = b.subtract(a);
            double t = ab.lengthSqr() < 1.0E-8D ? 0.0D : Mth.clamp(camera.subtract(a).dot(ab) / ab.lengthSqr(), 0.0D, 1.0D);
            if (!(camera.distanceToSqr(a.add(ab.scale(t))) > 102400.0D)) {
               compose(cast);
               if (cast.cue() == 2 || cast.cue() == 3 || cast.cue() == 4) {
                  Vec3 point = cast.cue() == 3 ? cast.from().add(cast.to()).scale(0.5D) : cast.from();
                  float power = cast.alpha() * (cast.cue() == 2 ? 1.0F - smooth(cast.progress()) : 0.45F);
                  Vec3 color = gold(cast) ? GOLD_LIGHT : gem(cast) ? GEM_LIGHT : new Vec3(1.0D, 0.025D, 0.035D);   // GROID
                  lights.add(new PaimonEntropyRenderer.Light(point.add(0.0D, 0.4D, 0.0D), (float)Math.max(4.0D, Math.min(35.0D, (double)cast.radius() * 3.2D)), color.scale((double)power)));
               }
            }
         }
      }

      objects.sort(Comparator.comparingDouble((PaimonEntropyRenderer.WorldObject s) -> s.center.distanceToSqr(camera)).reversed());
   }

   private static int priority(PaimonFxCast c) {
      return c.cue() == 4 ? 0 : (c.cue() == 3 ? 1 : (c.cue() == 0 ? 2 : (c.cue() == 2 ? 3 : 4)));
   }

   private static Vec3 unit(Vec3 v, Vec3 fallback) {
      return v.lengthSqr() < 1.0E-8D ? fallback : v.normalize();
   }

   private static Vec3 flat(Vec3 v) {
      return unit(new Vec3(v.x, 0.0D, v.z), new Vec3(0.0D, 0.0D, 1.0D));
   }

   /** GROID: added to an effect's move when it is his second shape's: attack.frag draws it in the colours of gem dust (the owner, 2026-10-25). */
   private static final int GEM_FLAG = 64;
   /** GROID: gem dust's light, for his second shape's lights (its periwinkle; red for the rest). */
   private static final Vec3 GEM_LIGHT = new Vec3(0.42D, 0.40D, 1.0D);

   /** GROID: added to an effect's move when another boss casts it on his meshes (the Divine Chariot, AzazelPaimonFx): attack.frag draws it in Azazel's gold. */
   private static final int GOLD_FLAG = 128;
   /** GROID: Azazel's gold, for the lights of his workings. */
   private static final Vec3 GOLD_LIGHT = new Vec3(1.0D, 0.6D, 0.12D);

   /** GROID: whether this effect is cast by the Divine Chariot (Cult of Azazel's, or one of his mirrors) borrowing his workings' shapes; never Paimon's armour on a player. */
   private static boolean gold(PaimonFxCast c) {
      net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
      net.minecraft.world.entity.Entity e = level == null ? null : level.getEntity(c.packet().bossId());
      if (e == null || !e.getUUID().equals(c.packet().bossUuid())) return false;
      net.minecraft.resources.ResourceLocation type = net.minecraft.world.entity.EntityType.getKey(e.getType());
      return type.getNamespace().equals("netherman") || type.getPath().equals("mirror_chariot");
   }

   /** GROID: whether this effect is cast by Paimon in his second shape (or a scene showing him take it). */
   private static boolean gem(PaimonFxCast c) {
      net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
      net.minecraft.world.entity.Entity e = level == null ? null : level.getEntity(c.packet().bossId());
      return e instanceof com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity p && com.groid.cinematics.openhand.paimon.client.PaimonLook.gem(p, 0F);
   }

   private static float smooth(double p) {
      float t = (float)Mth.clamp(p, 0.0D, 1.0D);
      return t * t * (3.0F - 2.0F * t);
   }

   private static void add(PaimonFxCast c, int kind, Vec3 p, Vec3 u, Vec3 v, float alpha, int salt) {
      if (!(alpha <= 0.001F) && !(u.lengthSqr() < 1.0E-8D) && !(v.lengthSqr() < 1.0E-8D)) {
         float bound = (float)(u.length() + v.length());
         if (frame.visible(p.x, p.y, p.z, bound, 350.0D)) {
            float detail = camera.distanceToSqr(p) < 14400.0D ? 1.0F : 0.5F;
            raw(kind, p, u, v, c.packet().move() + (gold(c) ? GOLD_FLAG : gem(c) ? GEM_FLAG : 0), c.cue(), (float)c.age(), (float)c.progress(), c.alpha() * alpha, (float)((c.seed() & '\uffff') + salt), detail);   // GROID: his second shape's, in gem dust
         }
      }
   }

   private static void object(PaimonFxCast c, int kind, Vec3 p, double w, double h, float alpha, int salt) {
      Vec3 d = flat(c.to().subtract(c.from()));
      Vec3 side = new Vec3(d.z, 0.0D, -d.x);
      add(c, kind, p, side.scale(w), Y.scale(h), alpha, salt);
   }

   private static void raw(int kind, Vec3 p, Vec3 u, Vec3 v, int move, int cue, float age, float progress, float alpha, float seed, float detail) {
      if (!(alpha < 0.001F) && !(u.lengthSqr() < 1.0E-8D) && !(v.lengthSqr() < 1.0E-8D)) {
         double depth = kind != 12 && kind != 14 ? (kind == 3 ? Math.max(0.45D, u.length() * 1.5D) : (kind != 6 && kind != 13 ? Math.max(0.04D, u.length()) : Math.min(16.0D, Math.max(0.4D, u.length())))) : 1.0D;
         Vec3 w = unit(u.cross(v), new Vec3(0.0D, 0.0D, 1.0D)).scale(depth);
         objects.add(new PaimonEntropyRenderer.WorldObject(p, u, v, w, kind, move, cue, age, progress, alpha, seed, detail));
      }
   }

   private static void ground(PaimonFxCast c, int kind, Vec3 p, Vec3 forward, double w, double h, float alpha, int salt) {
      Vec3 d = flat(forward);
      add(c, kind, p, (new Vec3(d.z, 0.0D, -d.x)).scale(w), d.scale(h), alpha, salt);
   }

   private static void segment(PaimonFxCast c, int kind, Vec3 a, Vec3 b, double width, float alpha, int salt) {
      Vec3 d = b.subtract(a);
      if (!(d.lengthSqr() < 1.0E-6D)) {
         Vec3 side = unit(d.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
         Vec3 center = a.add(b).scale(0.5D);
         add(c, kind, center, side.scale(width), d.scale(0.5D), alpha, salt);
         if (kind == 2) {
            add(c, 17, center, side.scale(width * 0.16D), d.scale(0.5D), alpha, salt + 141);
            add(c, 18, center, side.scale(width), d.scale(0.5D), alpha * 0.72F, salt + 173);
            Vec3 axis = d.normalize();
            Vec3 back = unit(axis.cross(side), Y);

            for(int i = 0; i < 6; ++i) {
               double t = (c.age() * 0.065D + (double)i / 6.0D + (double)(c.seed() & 31) * 0.013D) % 1.0D;
               double angle = t * Math.PI * 5.0D + c.age() * 0.08D;
               Vec3 point = a.lerp(b, t).add(side.scale(Math.cos(angle) * width * 0.43D)).add(back.scale(Math.sin(angle) * width * 0.43D));
               double size = Math.max(0.025D, width * 0.035D);
               add(c, 10, point, side.scale(size), axis.scale(size * 2.3D), alpha * 0.7F, salt + 190 + i);
            }
         }

      }
   }

   private static void impact(PaimonFxCast c, Vec3 center, double radius, int salt) {
      double p = c.progress();
      double r = radius * (0.25D + 0.85D * (double)smooth(p));
      ground(c, 6, center.add(0.0D, 0.1D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D), r, r, 0.9F, salt);
      object(c, 9, center.add(0.0D, r * 0.42D, 0.0D), r * 0.62D, r * 0.72D, 0.8F, salt + 5);
      float snap = 1.0F - smooth(c.age() / 4.0D);
      if ((double)snap > 0.001D) {
         object(c, 10, center.add(0.0D, 0.7D, 0.0D), radius * 0.72D, radius * 0.72D, snap, salt + 6);
      }

      if (c.age() < 5.0D) {
         object(c, 16, center.add(0.0D, 0.7D, 0.0D), radius * (0.08D + c.age() * 0.045D), radius * (0.08D + c.age() * 0.045D), 1.0F - smooth(c.age() / 5.0D), salt + 9);
      }

      int fragments = radius >= 7.0D ? 18 : 9;

      for(int i = 0; i < fragments; ++i) {
         double angle = (double)i * 2.3999632D + (double)salt * 0.17D;
         double speed = radius * (0.3D + (double)(i * 13 % 7) * 0.07D);
         double flight = c.age() / 20.0D;
         Vec3 axis = (new Vec3(Math.cos(angle), 0.55D + (double)(i % 4) * 0.15D, Math.sin(angle))).normalize();
         Vec3 q = center.add(axis.scale(speed * flight)).add(0.0D, 0.5D - flight * flight * 4.5D, 0.0D);
         double size = Math.max(0.07D, radius * 0.025D) * (1.0D - p * 0.7D);
         add(c, 10, q, (new Vec3(Math.cos(angle), 0.0D, -Math.sin(angle))).scale(size), axis.scale(size * (2.8D + (double)(i % 3))), (float)(1.0D - p) * 0.9F, salt + 30 + i);
      }

      if (radius >= 7.0D) {
         if (c.age() < 10.0D) {
            for(int i = 0; i < 2; ++i) {
               double angle = (double)salt * 0.11D + (double)i * Math.PI * 0.7D;
               Vec3 side = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
               add(c, 0, center.add(0.0D, r * 0.42D, 0.0D), side.scale(r * 0.62D), Y.scale(r * 0.72D), (1.0F - smooth(c.age() / 10.0D)) * 0.7F, salt + 70 + i);
            }
         }

         for(int i = 0; i < 3; ++i) {
            double angle = (double)i * Math.PI * 2.0D / 3.0D + (double)salt * 0.11D;
            Vec3 axis = unit(new Vec3(Math.cos(angle), 1.4D, Math.sin(angle)), Y);
            Vec3 q = center.add(axis.scale(radius * (0.12D + p * 0.8D)));
            segment(c, 3, q.subtract(axis.scale(radius * 0.15D * (1.0D - p))), q.add(axis.scale(radius * 0.25D * (1.0D - p))), radius * 0.1D, (float)(1.0D - p) * 0.8F, salt + i);
         }
      }

   }

   private static void blade(PaimonFxCast c, Vec3 a, Vec3 b, double width, int salt) {
      segment(c, 3, a, b, width, 1.0F, salt);
   }

   private static void scenery(double cx, double cz, float age) {
      double floor = 64.0D;

      for(int i = 0; i < 7; ++i) {
         double angle = (double)i * Math.PI * 2.0D / 7.0D + 0.88D;
         double rad = (double)(192 + i % 3 * 35);
         Vec3 radial = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
         Vec3 side = new Vec3(-Math.sin(angle), 0.0D, Math.cos(angle));
         double height = (double)(35 + i * 31 % 39);
         double width = 19.0D + (double)(i % 3) * 5.7D;
         Vec3 root = new Vec3(cx + radial.x * rad, floor + height - 9.0D, cz + radial.z * rad);
         raw(28, root, side.scale(width), Y.add(radial.scale(-0.1D)).normalize().scale(height), 4, 4, age, 0.0F, 1.0F, (float)(i * 193), 1.0F);

         for(int k = 0; k < 2; ++k) {
            Vec3 at = root.add(side.scale((double)(k == 0 ? -1 : 1) * (width + 7.0D))).add(radial.scale((double)(7 + k * 4))).add(0.0D, -height * 0.4D, 0.0D);
            raw(28, at, side.scale(width * 0.45D), Y.add(side.scale((double)(k == 0 ? -1 : 1) * 0.19D)).normalize().scale(height * 0.65D), 4, 4, age, 0.0F, 1.0F, (float)(i * 193 + k + 10), 1.0F);
         }

         if (i % 2 == 0) {
            raw(28, root.add(0.0D, height + 18.0D + Math.sin((double)age * 0.006D + (double)i) * 1.2D, 0.0D), side.scale(width * 0.42D), Y.add(radial.scale(0.3D)).normalize().scale(height * 0.16D), 4, 4, age, 0.0F, 1.0F, (float)(i * 193 + 31), 1.0F);
         }
      }

      Vec3 crown = new Vec3(cx - 210.0D, floor + 143.0D, cz - 355.0D);
      raw(29, crown, new Vec3(105.0D, 5.0D, 0.0D), new Vec3(0.0D, 29.0D, 95.0D), 4, 4, age, 0.0F, 1.0F, 771.0F, 1.0F);

      for(int i = 0; i < 7; ++i) {
         double angle = (double)i * Math.PI * 2.0D / 7.0D + 0.3D;
         Vec3 at = crown.add(Math.cos(angle) * 94.0D, Math.sin(angle) * 26.0D, Math.sin(angle) * 85.0D);
         raw(28, at, new Vec3(3.4D, 0.0D, 0.0D), (new Vec3(Math.cos(angle) * 0.15D, 1.0D, Math.sin(angle) * 0.1D)).normalize().scale((double)(10 + i % 3 * 4)), 4, 4, age, 0.0F, 1.0F, (float)(i * 103 + 4), 1.0F);
      }

      for(int i = 0; i < 12; ++i) {
         double angle = (double)i * 2.3999632D;
         double r = (double)(14 + i * 19 % 72);
         double y = (double)(3 + i * 7 % 17) - (double)age * 0.015D % 3.0D;
         Vec3 p = new Vec3(cx + Math.cos(angle) * r, floor + y, cz + Math.sin(angle) * r);
         raw(10, p, new Vec3(0.035D, 0.0D, 0.0D), new Vec3(0.025D, 0.13D, 0.018D), 0, 3, age, 0.0F, 0.55F, (float)(i * 61), 1.0F);
      }

      for(int i = 0; i < 6; ++i) {
         double angle = (double)i * 2.3999632D + 0.5D;
         double r = (double)(222 + i % 3 * 43);
         double peak = (double)(99 + i % 3 * 28);
         Vec3 vent = new Vec3(cx + Math.cos(angle) * r, floor + peak * 0.85D - 38.0D, cz + Math.sin(angle) * r);
         double pulse = Math.pow(Math.max(0.0D, Math.sin((double)(age + (float)(i * 31)) * 0.025D)), 8.0D);
         int group = (i + (int)(age / 180.0F)) % 3;
         float exchange = smooth((double)((age % 180.0F - 148.0F) / 32.0F));
         float activity = group == 0 ? 1.0F - exchange : (group == 2 ? exchange : 0.0F);
         raw(9, vent.add(0.0D, 14.0D + pulse * 5.0D, 0.0D), new Vec3(5.0D + pulse * 4.0D, 0.0D, 0.0D), Y.scale(16.0D + pulse * 14.0D), 0, 3, age, 0.0F, 0.18F + activity * 0.4F, (float)(i * 73), 1.0F);
         if (activity > 0.001F) {
            for(int j = 0; j < 2; ++j) {
               double flight = (double)((age + (float)(j * 23) + (float)(i * 13)) % 120.0F) / 20.0D;
               double bearing = (double)j * 2.3999632D + (double)i * 0.8D;
               Vec3 position = vent.add(Math.cos(bearing) * flight * 6.0D, flight * 25.0D - flight * flight * 4.9D, Math.sin(bearing) * flight * 6.0D);
               double size = 0.7D + (double)j * 0.19D;
               raw(19, position, new Vec3(size, 0.0D, 0.0D), Y.scale(size * 0.9D), 0, 3, age, 0.0F, activity, (float)(i * 31 + j), 1.0F);
            }
         }

         double strike = (double)((age + (float)(i * 17)) % 180.0F);
         if (activity > 0.7F && strike < 2.0D) {
            Vec3 high = vent.add(18.0D, 85.0D, 9.0D);
            Vec3 low = vent.add(-12.0D, 12.0D, -7.0D);
            Vec3 direction = low.subtract(high);
            Vec3 side = unit(direction.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
            raw(5, high.add(low).scale(0.5D), side.scale(1.4D), direction.scale(0.5D), 0, 3, age, 0.0F, 0.8F, (float)(i * 449), 1.0F);
         }

         for(int j = 0; j < 3; ++j) {
            double rise = (double)(j * 11) + Math.sin((double)age * 0.008D + (double)j + (double)i) * 1.2D;
            Vec3 p = vent.add(Math.sin((double)i + (double)j * 0.7D) * (double)j * 1.7D, 20.0D + rise, Math.cos((double)i * 1.7D + (double)j) * (double)j);
            double size = 7.0D + (double)j * 2.6D;
            raw(11, p, new Vec3(size, 0.0D, 0.0D), Y.scale(size * 0.65D), 0, 3, age + (float)(j * 19), 0.0F, 0.35F, (float)(i * 51 + j), 1.0F);
         }
      }

   }

   private static void traversal(boolean realm, double cx, double cz, float age, float veil) {
      float ritual = Math.max(veil, RealmClient.ritualStrength());
      if (!(ritual < 0.002F)) {
         Vec3 anchor = RealmClient.transitionAnchor();
         Vec3 axis = RealmClient.transitionAxis();
         if (anchor == null) {
            if (!realm) {
               return;
            }

            anchor = new Vec3(cx, 68.0D, cz);
            axis = new Vec3(0.0D, 0.0D, 1.0D);
         }

         Vec3 side = unit(axis.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
         Vec3 up = unit(side.cross(axis), Y);
         double r = (double)(3.0F + ritual * 9.0F);
         raw(7, anchor, side.scale(r), up.scale(r), 4, 4, age, ritual, 0.9F * ritual, 771.0F, 1.0F);

         for(int wing = -1; wing <= 1; wing += 2) {
            for(int i = 0; i < 12; ++i) {
               double t = (double)i / 11.0D;
               double spread = (double)ritual * (3.0D + t * 11.0D);
               double lift = 1.2D + Math.sin(t * Math.PI) * 4.8D - t * 2.0D;
               Vec3 root = anchor.add(side.scale((double)wing * spread)).add(up.scale(lift)).add(axis.scale(-1.5D - t * 2.0D));
               Vec3 direction = unit(side.scale((double)wing * (0.22D + t * 0.55D)).add(up.scale(-1.3D - t * 0.5D)).add(axis.scale(0.15D)), up);
               Vec3 transverse = unit(direction.cross(axis), side);
               raw(3, root, transverse.scale(0.28D + (1.0D - t) * 0.27D), direction.scale(1.6D + (1.0D - t) * 1.6D), 4, 4, age, ritual, ritual * 0.72F, (float)(810 + i + wing * 17), 1.0F);
            }
         }

         for(int i = 0; i < 20; ++i) {
            double angle = (double)i * Math.PI / 10.0D + (double)age * 0.006D;
            Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 at = anchor.add(radial.scale(r * (0.8D + 0.5D * (double)(1.0F - ritual)))).add(axis.scale(Math.sin(angle * 3.0D + (double)age * 0.05D) * 2.0D));
            raw(15, at, unit(axis.cross(radial), up).scale(0.18D + (double)ritual * 0.2D), radial.scale(0.7D + (double)ritual * 1.2D), 4, 4, age, ritual, ritual, (float)(i * 71), 1.0F);
         }

      }
   }

   private static void compose(PaimonFxCast c) {
      int move = c.packet().move();
      int cue = c.cue();
      Vec3 a = c.from();
      Vec3 b = c.to();
      Vec3 dir = unit(b.subtract(a), new Vec3(0.0D, 0.0D, 1.0D));
      double age = c.age();
      double p = c.progress();
      double r = Math.max(0.5D, (double)c.radius());
      switch (move) {
         case 0:
            double rr0 = Math.max(2.0D, r);
            ground(c, 0, a.add(0.0D, cue == 2 ? 0.16D : 1.13D, 0.0D), dir, rr0 * 1.32D, rr0 * 1.32D, 1.0F, 0);
            if (cue == 2) {
               object(c, 10, a.add(flat(dir).scale(rr0 * 0.65D)).add(0.0D, 1.1D, 0.0D), rr0 * 0.5D, rr0 * 0.5D, 0.7F, 7);
            }
            break;
         case 1:
            if (cue == 2) {
               impact(c, a, Math.max(4.0D, r), 17);
            } else {
               double fall = Mth.clamp(age / (double)Math.max(1, c.packet().duration() - 4), 0.0D, 1.0D);
               Vec3 head = cue == 3 ? a.lerp(b, fall * fall * (0.45D + 0.55D * fall)) : a;
               double len = Math.min(16.0D, Math.max(6.0D, r * 3.0D));
               blade(c, head.add(0.0D, len * 0.45D, 0.0D), head.add(0.0D, -len * 0.55D, 0.0D), len * 0.17D, 11);
               ground(c, 1, b.add(0.0D, 0.08D, 0.0D), dir, Math.max(2.0D, r), Math.max(2.0D, r), 0.7F, 12);
               if (cue == 3) {
                  segment(c, 2, head.add(0.0D, len * 1.1D, 0.0D), head, len * 0.14D, 0.6F, 13);
               }
            }
            break;
         case 2:
            if (cue != 2 && (cue != 4 || c.seed() < 9000)) {
               if (cue == 1) {
                  float fall = smooth((age - 11.0D) / 19.0D);
                  double q = Mth.clamp((double)(fall * fall) * (2.0D - (double)fall * 0.72D), 0.0D, 1.0D);
                  Vec3 head = a.lerp(b, q);
                  float fade = 1.0F - smooth((age - 30.0D) / 4.0D);
                  object(c, 4, head, 0.95D, 0.95D, fade, 20);
                  if ((double)fall > 0.01D) {
                     segment(c, 2, head.subtract(dir.scale(4.0D)), head, 0.5D, fade * 0.8F, 21);
                  }

                  if (age < 11.0D) {
                     object(c, 1, a, 1.55D, 1.55D, (1.0F - fall) * 0.8F, 22);
                  }
               } else {
                  object(c, 4, a.add(0.0D, 1.0D, 0.0D), 2.4D, 2.4D, 0.7F, 23);
               }
            } else {
               impact(c, a, Math.max(3.0D, r), 24);
            }
            break;
         case 3:
            if (cue == 2) {
               impact(c, a, Math.max(2.0D, r), 33);
            } else if (cue == 3) {
               double size = Math.max(0.35D, r * 0.52D);
               sun(c, a, size, 31);
               segment(c, 5, a.subtract(dir.scale(3.3D)), a, size * 0.38D, 0.7F, 32);

               for(int i = 0; i < 3; ++i) {
                  double angle = age * 0.045D + (double)i * Math.PI * 2.0D / 3.0D;
                  Vec3 axis = unit(dir.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
                  Vec3 cross = unit(dir.cross(axis), Y);
                  Vec3 tooth = axis.scale(Math.cos(angle)).add(cross.scale(Math.sin(angle)));
                  add(c, 15, a.add(tooth.scale(size * 0.88D)), tooth.scale(size * 0.18D), dir.scale(size * 0.48D), 0.9F, 36 + i);
               }
            } else {
               double rr1 = Math.max(4.0D, r);
               ground(c, 7, b.add(0.0D, 0.14D, 0.0D), dir, rr1, rr1, 0.4F, 30);

               for(int i = 0; i < 3; ++i) {
                  double angle = (double)i * 2.094D + age * 0.008D;
                  Vec3 q = a.add(Math.cos(angle) * rr1 * 0.5D, 1.0D, Math.sin(angle) * rr1 * 0.5D);
                  object(c, 11, q, rr1 * 0.56D, rr1 * 0.24D, 0.5F, i);
               }
            }
            break;
         case 4:
            if (cue == 2) {
               if (c.seed() == 9300) {
                  detonation(c, a, Math.max(10.0D, r), false);
               } else {
                  impact(c, a, Math.max(3.0D, r), 404);
               }
            } else if (cue == 4 && c.seed() == 9100) {
               double size = r * (0.18D + 0.82D * (double)smooth(age / 60.0D));
               sun(c, a, size, 400);

               for(int i = 0; i < 3; ++i) {
                  Vec3 u = (new Vec3(Math.cos((double)i * 2.094D), 0.3D, Math.sin((double)i * 2.094D))).normalize();
                  add(c, 7, a, u.scale(size * 1.55D), u.cross(Y).scale(size * 1.55D), 0.8F, i);
               }

               ground(c, 1, b.add(0.0D, 0.12D, 0.0D), dir, 10.5D, 10.5D, 0.8F, 401);
            } else if (cue == 3 && c.seed() == 9200) {
               Vec3 head = a.lerp(b, (double)smooth(age / 54.0D));
               sun(c, head, r, 402);
               segment(c, 5, a, head, r * 0.45D, 0.85F, 403);
               ground(c, 1, b, dir, 10.5D, 10.5D, 0.9F, 406);
            } else {
               Vec3 head = cue == 3 ? a.lerp(b, (double)smooth(age / (double)Math.max(1, c.packet().duration() - 4))) : a;
               sun(c, head, Math.max(0.55D, r * 0.72D), 407);
               ground(c, 1, b.add(0.0D, 0.1D, 0.0D), dir, 1.85D, 1.85D, 0.85F, 408);
            }
            break;
         case 5:
            if (cue == 3) {
               segment(c, 2, a, b, Math.max(0.45D, r * 1.6D), 1.0F, 50);
            } else if (cue == 4) {
               object(c, 1, a, Math.max(1.5D, r), Math.max(1.5D, r), 0.9F, 51);
            } else if (cue == 2) {
               impact(c, a, Math.max(2.5D, r), 52);
            } else if (cue == 1) {
               Vec3 along = b.subtract(a);
               Vec3 side = unit(along.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
               if (along.lengthSqr() > 1.0E-6D) {
                  add(c, 12, a.add(b).scale(0.5D).add(0.0D, 0.08D, 0.0D), side.scale(r), along.scale(0.5D), 0.8F, 53);
               }

               object(c, 9, a.add(b).scale(0.5D).add(0.0D, r * 0.35D, 0.0D), Math.max(0.8D, r * 0.5D), Math.max(1.0D, r), 0.45F, 54);
            }
            break;
         case 6:
            if (cue == 4) {
               object(c, 1, a, Math.max(2.0D, r), Math.max(2.0D, r), 1.0F, 60);
            } else if (cue == 3) {
               Vec3 center = a.add(b).scale(0.5D);
               Vec3 axis = unit(b.subtract(a), new Vec3(0.0D, -1.0D, 0.0D));
               double scale = 0.12D + 0.88D * (double)smooth((age - 2.0D - (double)Math.max(0, c.seed() - 900) * 1.8D) / 12.0D);
               blade(c, center.subtract(axis.scale(a.distanceTo(b) * 0.5D * scale)), center.add(axis.scale(a.distanceTo(b) * 0.5D * scale)), 0.85D, 61);
               if (age > 36.0D) {
                  segment(c, 2, a.subtract(axis.scale(2.0D)), a, 0.3D, 0.4F, 62);
               }
            } else if (cue == 2) {
               impact(c, a, Math.max(2.0D, r), 63);
            } else {
               object(c, 10, a, 1.6D, 1.6D, 0.65F, 64);
            }
            break;
         case 7:
            if (cue == 2) {
               impact(c, a, Math.max(5.0D, r), 73);
            } else if (cue == 3) {
               Vec3 middle = a.add(b).scale(0.5D);
               add(c, 8, middle.add(0.0D, r * 0.5D, 0.0D), b.subtract(a).scale(0.5D), Y.scale(r * 0.5D), 1.0F, 71);
            } else {
               double slam = (double)smooth((age - 21.5D) / 22.0D);
               double form = (double)smooth(age / 18.0D);
               Vec3 d = unit(Y.lerp(dir, slam), dir);
               Vec3 root = a.subtract(d.scale(r * 0.08D));
               double length = Mth.lerp(slam, r * 1.42D, Math.max(r * 1.42D * 0.86D, a.distanceTo(b))) * form;
               Vec3 tip = root.add(d.scale(length));
               if (slam > 0.91D) {
                  tip = tip.lerp(b, (double)smooth((slam - 0.91D) / 0.09D));
               }

               blade(c, root, tip, r * 0.18D, 70);
               object(c, 1, root, r * 0.3D, r * 0.3D, 0.65F, 72);
            }
            break;
         case 8:
            if (cue != 3 && cue != 1) {
               if (cue == 4) {
                  object(c, 4, a, Math.max(2.0D, r * 0.75D), Math.max(2.0D, r * 0.75D), 0.95F, 81);
                  object(c, 1, a, Math.max(3.0D, r * 1.3D), Math.max(3.0D, r * 1.3D), 0.8F, 82);
               } else if (cue == 2) {
                  if (c.seed() == 7200) {
                     pillar(c, a, Math.max(12.0D, r));
                  } else {
                     impact(c, a, Math.max(7.0D, r), 83);
                  }
               }
            } else {
               segment(c, 2, a, b, Math.max(1.2D, r * 1.7D), 1.0F, 80);
            }
            break;
         case 9:
            if (cue == 5) {
               double size = (age < 24.0D ? r : Math.max(0.3D, (age - 24.0D) * 1.45D)) / 0.9D;
               ground(c, 13, a.add(0.0D, 0.2D, 0.0D), dir, size, size, 1.0F, 0);
            } else if (c.seed() != 9800 && c.seed() != 9801) {
               if (cue == 0) {
                  Vec3 along = b.subtract(a);
                  Vec3 side = unit(along.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
                  add(c, 14, a.add(b).scale(0.5D).add(0.0D, -0.85D, 0.0D), side.scale(r), along.scale(0.5D), 1.0F, 0);
                  segment(c, 3, a.add(0.0D, 4.0D, 0.0D), b.add(0.0D, 4.0D, 0.0D), 0.22D, 0.4F, 1);
               } else if (cue == 2) {
                  impact(c, a, r, 0);
               } else {
                  segment(c, 2, a, b, r * 3.4D, 1.0F, 0);
                  segment(c, 3, a, b, r * 0.7D, 0.85F, 1);
               }
            } else {
               ground(c, 1, a.add(0.0D, 0.12D, 0.0D), dir, r, r, 1.0F, 0);
               if (age >= 28.0D || cue == 2) {
                  segment(c, 8, a, b, r, 1.0F, 1);
                  object(c, 9, a.add(0.0D, 3.0D, 0.0D), r, r * 2.0D, 0.9F, 2);
               }
            }
            break;
         case 10:
            if (cue == 3) {
               Vec3 head = a.lerp(b, (double)smooth(p));
               blade(c, head.add(0.0D, 4.0D, 0.0D), head.add(0.0D, -4.0D, 0.0D), Math.max(0.6D, r * 0.38D), 102);
               segment(c, 5, a, head, 0.5D, 0.65F, 103);
            } else if (cue == 2) {
               impact(c, a, Math.max(8.0D, r), 105);
            } else {
               double rr2 = Math.max(9.0D, r);
               Vec3 center = a.add(0.0D, 15.0D, 0.0D);
               ground(c, 7, a.add(0.0D, 0.1D, 0.0D), dir, rr2, rr2, 0.6F, 100);
               ground(c, 1, center, dir, rr2 * 0.7D, rr2 * 0.7D, 0.9F, 101);

               for(int i = 0; i < 7; ++i) {
                  double angle = (double)i * Math.PI * 2.0D / 7.0D + 0.12D;
                  Vec3 q = center.add(Math.cos(angle) * rr2 * 0.63D, Math.sin(age * 0.025D + (double)i) * 0.35D, Math.sin(angle) * rr2 * 0.63D);
                  blade(c, q.add(0.0D, 3.8D, 0.0D), q.add(0.0D, -3.8D, 0.0D), 0.65D, i);
               }
            }
            break;
         case 11:
            if (cue == 3) {
               double flight = c.seed() >= 2100 && c.seed() <= 2111 ? 7.0D : (c.seed() >= 2400 && c.seed() <= 2405 ? 12.0D : (double)c.packet().duration());
               Vec3 head = a.lerp(b, Mth.clamp(age / Math.max(1.0D, flight), 0.0D, 1.0D));
               blade(c, head.subtract(dir.scale(2.4D)), head.add(dir.scale(1.3D)), 0.6D, 110);
               segment(c, 5, a, head, 0.7D, 0.7F, 111);
            } else if (cue == 2) {
               impact(c, a, Math.max(6.0D, r), 115);
            } else {
               double rr3 = Math.max(12.0D, r);

               for(int i = 0; i < 3; ++i) {
                  Vec3 center = a.add(0.0D, (double)(24 + i * 5), 0.0D);
                  Vec3 normal = unit(new Vec3(i == 0 ? 0.2D : (i == 1 ? -0.42D : 0.58D), 0.9D, i == 1 ? 0.34D : -0.2D), Y);
                  Vec3 axis = unit(normal.cross(new Vec3(1.0D, 0.0D, 0.0D)), new Vec3(0.0D, 0.0D, 1.0D));
                  add(c, 7, center, axis.scale(rr3 * (0.6D - (double)i * 0.12D)), normal.cross(axis).scale(rr3 * (0.6D - (double)i * 0.12D)), 1.0F, i);
               }

               for(int i = 0; i < 6; ++i) {
                  double angle = (double)i * Math.PI / 3.0D + age * 0.003D;
                  Vec3 q = a.add(Math.cos(angle) * rr3 * 0.4D, 20.0D - (double)i * 0.5D, Math.sin(angle) * rr3 * 0.4D);
                  blade(c, q.add(0.0D, 2.8D, 0.0D), q.add(0.0D, -2.8D, 0.0D), 0.48D, i + 8);
               }
            }
      }

   }

   private static void sun(PaimonFxCast c, Vec3 at, double r, int salt) {
      object(c, 23, at, r * 0.4D, r * 0.4D, 1.0F, salt);
      object(c, 24, at, r, r, 1.0F, salt + 1);
      object(c, 25, at, r * 1.025D, r * 1.025D, 0.75F, salt + 2);
   }

   private static void pillar(PaimonFxCast c, Vec3 at, double radius) {
      pillar(c, at, radius, 1.0F);
   }

   private static void pillar(PaimonFxCast c, Vec3 at, double radius, float envelope) {
      double age = c.age();
      double rise = 1.0D - Math.pow(1.0D - Mth.clamp(age / 4.0D, 0.0D, 1.0D), 3.0D);
      double fade = (double)((1.0F - smooth((age - 72.0D) / 38.0D)) * envelope);
      double h = 48.0D + 290.0D * rise;
      double w = radius * (0.8D + 0.65D * (double)smooth(age / 18.0D));
      object(c, 20, at.add(0.0D, h * 0.54D, 0.0D), w * 0.27D, h * 0.54D, (float)fade, 800);
      object(c, 21, at.add(0.0D, h * 0.5D, 0.0D), w, h * 0.5D, (float)fade, 801);

      for(int i = 0; i < 7; ++i) {
         object(c, 22, at.add(0.0D, h * 0.5D, 0.0D), w * (1.6D + (double)i * 0.14D), h * 0.5D, (float)fade * 0.78F, 810 + i * 13);
      }

      for(int i = 0; i < 3; ++i) {
         double q = Mth.clamp((age - (double)(i * 2)) / 30.0D, 0.0D, 1.0D);
         double rr = radius * (0.4D + 4.2D * (1.0D - Math.pow(1.0D - q, 3.0D)));
         ground(c, 6, at.add(0.0D, 0.18D + (double)i * 1.7D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D), rr, rr, (float)(fade * (1.0D - q)) * 0.9F, 830 + i);
         ground(c, 6, at.add(0.0D, (double)(20 + i * 70) * rise, 0.0D), new Vec3(0.0D, 0.0D, 1.0D), w * (2.0D + (double)i * 0.65D), w * (2.0D + (double)i * 0.65D), (float)fade * 0.52F, 840 + i);
      }

      blastFragments(c, at, radius, 36, 850);
      if (age < 22.0D) {
         double q = 1.0D - Math.pow(1.0D - Mth.clamp(age / 20.0D, 0.0D, 1.0D), 3.0D);
         object(c, 25, at.add(0.0D, 2.0D, 0.0D), radius * (0.5D + 4.0D * q), radius * (0.1D + 0.65D * q), (1.0F - smooth(age / 22.0D)) * 0.7F, 880);
      }

   }

   private static void detonation(PaimonFxCast c, Vec3 at, double radius, boolean death) {
      double age = c.age();
      double q = 1.0D - Math.pow(1.0D - Mth.clamp(age / 16.0D, 0.0D, 1.0D), 3.0D);
      double fade = (double)(1.0F - smooth((age - 34.0D) / (double)(death ? 56 : 50)));
      double r = radius * (0.12D + 1.75D * q);
      object(c, 23, at.add(0.0D, r * 0.48D, 0.0D), r * 0.37D, r * 0.37D, 1.0F - smooth((age - 8.0D) / 16.0D), 900);
      object(c, 26, at.add(0.0D, r * 0.43D, 0.0D), r, r * 0.72D, (float)fade * 0.92F, 901);
      object(c, 25, at.add(0.0D, r * 0.43D, 0.0D), r * 1.08D, r * 0.77D, (float)fade * 0.74F, 902);

      for(int i = 0; i < 4; ++i) {
         double t = Mth.clamp((age - (double)i * 2.5D) / 42.0D, 0.0D, 1.0D);
         double rr = radius * (0.12D + (death ? 5.4D : 3.6D) * (1.0D - Math.pow(1.0D - t, 3.0D)));
         ground(c, 6, at.add(0.0D, 0.18D + (double)i * 1.5D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D), rr, rr, (float)(fade * (1.0D - t)) * 0.9F, 910 + i);
      }

      for(int i = 0; i < 9; ++i) {
         double angle = (double)i * 2.3999632D;
         Vec3 axis = unit(new Vec3(Math.cos(angle), 0.25D + (double)(i % 3) * 0.38D, Math.sin(angle)), Y);
         Vec3 side = unit(axis.cross(Y), new Vec3(1.0D, 0.0D, 0.0D));
         add(c, 22, at.add(axis.scale(radius * q * 0.9D)).add(0.0D, 2.0D, 0.0D), side.scale(radius * 0.2D), axis.scale(radius * (0.5D + q * 1.2D)), (float)fade * 0.7F, 930 + i);
      }

      for(int i = 0; i < (death ? 9 : 6); ++i) {
         double angle = (double)i * 2.3999632D;
         double radial = r * (0.38D + (double)(i % 3) * 0.09D);
         double rise = r * (0.35D + (double)(i % 4) * 0.12D);
         Vec3 lobe = at.add(Math.cos(angle) * radial, rise, Math.sin(angle) * radial);
         double size = r * (0.31D + (double)(i % 3) * 0.045D);
         object(c, 26, lobe, size, size * (0.85D + (double)(i % 2) * 0.18D), (float)fade * 0.56F, 970 + i * 19);
         if (age > 12.0D) {
            object(c, 11, lobe.add(0.0D, r * 0.12D, 0.0D), size * 1.12D, size * 1.08D, (float)fade * 0.36F, 1090 + i);
         }
      }

      blastFragments(c, at, radius, death ? 64 : 40, 950);
   }

   private static void blastFragments(PaimonFxCast c, Vec3 at, double radius, int count, int salt) {
      double time = c.age() / 20.0D;
      float fade = 1.0F - smooth((c.age() - 30.0D) / 60.0D);

      for(int i = 0; i < count; ++i) {
         double angle = (double)i * 2.3999632D;
         double speed = radius * (0.5D + (double)(i % 7) * 0.11D);
         Vec3 dir = (new Vec3(Math.cos(angle), 0.3D + (double)(i % 6) * 0.15D, Math.sin(angle))).normalize();
         Vec3 p = at.add(dir.scale(speed * time)).add(0.0D, 1.0D - time * time * 4.9D, 0.0D);
         double size = 0.09D + radius * 0.012D;
         add(c, i % 4 == 0 ? 19 : 10, p, (new Vec3(Math.cos(angle), 0.0D, -Math.sin(angle))).scale(size), dir.scale(size * (double)(2 + i % 3)), fade * 0.8F, salt + i);
      }

   }

   private static void ceremonies() {
      for(PaimonCeremonyClient.Scene scene : PaimonCeremonyClient.scenes()) {
         Vec3 at = scene.center();
         double age = scene.age();
         if (!(camera.distanceToSqr(at) > 360000.0D)) {
            if (scene.mode() == 2) {
               float flash = age < 230.0D ? smooth((age - 130.0D) / 100.0D) : 1.0F - smooth((age - 244.0D) / 80.0D);
               lights.add(new PaimonEntropyRenderer.Light(at.add(0.0D, 3.0D, 0.0D), 75.0F, (new Vec3(1.8D, 0.025D, 0.055D)).scale((double)flash)));
               if (age < 230.0D) {
                  float gather = smooth((age - 70.0D) / 150.0D);
                  double r = (double)(1.0F + gather * 4.0F);
                  raw(24, at.add(0.0D, 2.0D, 0.0D), new Vec3(r, 0.0D, 0.0D), Y.scale(r), 4, 4, (float)age, gather, 0.82F, 400.0F, 1.0F);
                  raw(23, at.add(0.0D, 2.0D, 0.0D), new Vec3(0.25D + (double)gather * 0.7D, 0.0D, 0.0D), Y.scale(0.25D + (double)gather * 0.7D), 4, 4, (float)age, gather, 1.0F, 401.0F, 1.0F);

                  for(int i = 0; i < 12; ++i) {
                     double angle = (double)i * 2.3999632D + age * 0.02D;
                     double rr = (double)(18.0F * (1.0F - gather) + 2.0F);
                     Vec3 d = new Vec3(Math.cos(angle), 0.3D + (double)(i % 4) * 0.2D, Math.sin(angle));
                     raw(22, at.add(d.scale(rr)), new Vec3(0.32D, 0.0D, 0.0D), Y.scale((double)(2.0F + gather * 6.0F)), 4, 4, (float)age, gather, 0.55F, (float)(i * 21), 1.0F);
                  }
               } else {
                  detonation(scene.cast(230, 110, 24.0F), at, 26.0D, true);
               }
            } else if (scene.mode() == 1) {
               float lightFade = 1.0F - smooth((age - 610.0D) / 90.0D);
               double compression = Math.sin(Math.PI * (double)smooth((age - 555.0D) / 25.0D));
               double bloom = age >= 580.0D ? (double)(1.0F - smooth((age - 580.0D) / 14.0D)) : 0.0D;
               lights.add(new PaimonEntropyRenderer.Light(at.add(0.0D, 2.0D, 0.0D), 62.0F, (new Vec3(1.1D + bloom * 1.7D, 0.025D + bloom * 0.08D, 0.045D + bloom * 0.04D)).scale((double)(smooth(age / 260.0D) * lightFade))));
               float gather = smooth((age - 32.0D) / 160.0D);
               float crown = smooth((age - 200.0D) / 120.0D);
               float release = smooth((age - 540.0D) / 40.0D);
               float fade = 1.0F - smooth((age - 600.0D) / 68.0D);
               double height = (double)(3.0F + gather * 18.0F + release * 60.0F);
               double width = 1.0D + (double)gather * 2.8D + (double)(release * 8.0F);
               raw(21, at.add(0.0D, height * 0.5D, 0.0D), new Vec3(width, 0.0D, 0.0D), Y.scale(height * 0.5D), 4, 4, (float)age, crown, fade * (float)(0.7D - compression * 0.5D), 120.0F, 1.0F);

               for(int i = 0; i < 3; ++i) {
                  double r = (double)(5 + i * 5) * (1.0D + 0.18D * Math.sin(age * 0.013D + (double)i));
                  Vec3 axis = new Vec3(Math.cos((double)i * 2.094D), 0.15D, Math.sin((double)i * 2.094D));
                  raw(7, at.add(0.0D, 2.0D + (double)i * 3.5D, 0.0D), axis.scale(r), unit(Y.cross(axis), new Vec3(0.0D, 0.0D, 1.0D)).scale(r), 4, 4, (float)age, crown, fade * gather * 0.7F, (float)(i * 31), 1.0F);
               }

               for(int wing = -1; wing <= 1; wing += 2) {
                  for(int i = 0; i < 10; ++i) {
                     double t = (double)i / 9.0D;
                     double fold = (double)smooth((age - 604.0D) / 56.0D);
                     double angle = (double)scene.yaw() * Math.PI / 180.0D;
                     Vec3 side = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
                     Vec3 pos = at.add(side.scale((double)wing * (1.0D + (double)crown * (2.0D + t * 13.0D)) * (1.0D - fold * 0.65D))).add(0.0D, 3.0D + Math.sin(t * Math.PI) * 5.0D + fold * (3.0D + t * 8.0D), 0.0D);
                     raw(3, pos, side.scale(0.34D), Y.scale(1.5D + t * 1.6D), 4, 4, (float)age, crown, fade * crown * 0.8F, (float)(170 + i + wing * 20), 1.0F);
                  }
               }

               double[] beats = new double[]{52.0D, 142.0D, 252.0D, 366.0D, 468.0D, 548.0D, 580.0D};

               for(int i = 0; i < beats.length; ++i) {
                  double delta = age - beats[i];
                  if (delta >= 0.0D && delta < 22.0D) {
                     double q = delta / 22.0D;
                     double r = 4.0D + (double)((i + 1) * 4) * q;
                     raw(6, at.add(0.0D, 0.1D + (double)i * 0.025D, 0.0D), new Vec3(r, 0.0D, 0.0D), new Vec3(0.0D, 0.0D, r), 4, 2, (float)delta, (float)q, (float)(1.0D - q) * 0.8F, (float)(i * 43), 1.0F);
                  }
               }

               if (age >= 555.0D && age < 580.0D) {
                  double q = (double)smooth((age - 555.0D) / 25.0D);
                  double r = 16.0D * (1.0D - q) + 0.6D;
                  raw(6, at.add(0.0D, 0.18D, 0.0D), new Vec3(r, 0.0D, 0.0D), new Vec3(0.0D, 0.0D, r), 4, 4, (float)age, (float)q, (float)(0.75D * Math.sin(q * Math.PI)), 1570.0F, 1.0F);
                  raw(23, at.add(0.0D, 2.2D, 0.0D), new Vec3(0.28D + q * 0.48D, 0.0D, 0.0D), Y.scale(0.28D + q * 0.48D), 4, 4, (float)age, (float)q, (float)(q * 0.9D), 1571.0F, 1.0F);
               }

               if (age >= 580.0D) {
                  double recession = (double)smooth((age - 604.0D) / 70.0D);
                  double lift = Math.max(0.0D, age - 622.0D) * 0.45D;
                  float releaseEnvelope = (float)Math.exp(-Math.max(0.0D, age - 604.0D) * 0.055D);
                  pillar(scene.cast(580, 110, 12.0F), at.add(0.0D, lift, 0.0D), 12.0D * (1.0D - recession * 0.65D), releaseEnvelope);
                  double delta = age - 580.0D;
                  if (delta < 14.0D) {
                     double q = 1.0D - Math.pow(1.0D - delta / 14.0D, 3.0D);
                     double r = 2.0D + 34.0D * q;
                     raw(25, at.add(0.0D, 1.4D, 0.0D), new Vec3(r, 0.0D, 0.0D), Y.scale(1.4D + q * 3.0D), 4, 2, (float)delta, (float)q, (1.0F - smooth(delta / 14.0D)) * 0.85F, 1580.0F, 1.0F);
                  }

                  float embers = 1.0F - smooth((age - 642.0D) / 62.0D);

                  for(int i = 0; i < 22; ++i) {
                     double angle = (double)i * 2.3999632D + delta * 0.006D;
                     double r = 3.0D + (double)(i % 7) * 1.8D + delta * 0.035D;
                     Vec3 point = at.add(Math.cos(angle) * r, 1.0D + (double)(i % 6) * 1.3D + delta * 0.1D, Math.sin(angle) * r);
                     double size = 0.035D + (double)(i % 4) * 0.015D;
                     raw(10, point, new Vec3(size, 0.0D, 0.0D), Y.scale(size * 2.4D), 4, 3, (float)age, 0.0F, embers * 0.65F, (float)(i * 131), 1.0F);
                  }
               }
            }

            if (scene.fighting() && camera.distanceToSqr(scene.arena()) < 52900.0D) {
               double now = scene.clock();
               double radius = scene.phaseTwo() ? 78.0D : 70.0D;

               for(int i = 0; i < 84; ++i) {
                  double angle = (double)i * 2.3999632D + now * 0.003D;
                  double rr = Math.sqrt((double)i * 0.61803398875D % 1.0D) * radius;
                  double cycle = ((double)i * 0.371D + now * (0.0025D + (double)(i % 7) * 3.0E-4D)) % 1.0D;
                  Vec3 pos = scene.arena().add(Math.cos(angle) * rr, 0.2D + cycle * (double)(scene.phaseTwo() ? 32 : 24), Math.sin(angle) * rr);
                  float alpha = (float)Math.sin(cycle * Math.PI) * 0.72F;
                  double size = 0.055D + (double)(i % 11) * 0.009D;
                  raw(10, pos, new Vec3(size, 0.0D, 0.0D), Y.scale(size * 1.5D), 0, 3, (float)now, 0.0F, alpha, (float)(i * 51), 1.0F);

                  for(int k = 1; k <= 3; ++k) {
                     raw(10, pos.add(0.0D, (double)(-k) * 0.32D, 0.0D), new Vec3(size * (1.0D - (double)k * 0.18D), 0.0D, 0.0D), Y.scale(size * 0.65D), 0, 3, (float)now, 0.0F, alpha * (0.38F - (float)k * 0.07F), (float)(i * 51 + k), 1.0F);
                  }
               }
            }
         }
      }

   }

   private static record Light(Vec3 center, float radius, Vec3 color) {
   }

   private static record WorldObject(Vec3 center, Vec3 u, Vec3 v, Vec3 w, int kind, int move, int cue, float age, float progress, float alpha, float seed, float detail) {
   }
}
