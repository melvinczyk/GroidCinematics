// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.GeneratedMesh;
import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.GlState;
import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.RenderTarget;
import com.groid.cinematics.openhand.paimon.wop.ce.client.gpu.ShaderProgram;
import com.groid.cinematics.openhand.paimon.wop.client.PaimonClientEvents;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonVfxClient;
import com.groid.cinematics.openhand.paimon.wop.realm.FallenRealm;
import com.groid.cinematics.openhand.paimon.wop.realm.client.RealmClient;
import com.groid.cinematics.openhand.paimon.wop.realm.client.VeilPainter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33C;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonEntropyDriver {
   private static final String ASSET = "groidcinematics:shaders/entropy/";
   private static final GlState STATE = new GlState();
   private static ShaderProgram surface;
   private static ShaderProgram down;
   private static ShaderProgram composite;
   private static ShaderProgram environment;
   private static ShaderProgram lighting;
   private static ShaderProgram passage;
   private static PaimonWorldMeshes meshes;
   private static PaimonMaterials materials;
   private static GeneratedMesh quad;
   private static RenderTarget scene;
   private static RenderTarget fx;
   private static RenderTarget base;
   private static RenderTarget half;
   private static RenderTarget quarter;
   private static RenderTarget output;
   private static RenderTarget illumination;
   private static EntropyFrame captured;
   private static Matrix4f worldView;
   private static int depthReadFramebuffer;
   private static boolean dirty = true;
   private static boolean failed;
   private static int depthFormat;
   private static int width;
   private static int height;
   private static long frames;
   private static int lastSurfaces;
   private static String error = "";
   public static ShaderProgram.Resources testResources;

   private PaimonEntropyDriver() {
   }

   public static void wake() {
   }

   public static void reload() {
      dirty = true;
      failed = false;
      error = "";
      VeilPainter.reload();
   }

   public static void beforeWorld(PoseStack pose) {
      PaimonClientEvents.ensureWorld();
      RealmClient.prepareFrame();
      captureWorldView(pose.last().pose());
   }

   public static void captureWorldView(Matrix4f view) {
      worldView = new Matrix4f(view);
      captured = null;
   }

   public static EntropyFrame captureFrame(RenderLevelStageEvent event, long tick, int w, int h) {
      if (worldView == null) {
         throw new IllegalStateException("World camera hook did not run");
      } else {
         Vec3 p = event.getCamera().getPosition();
         return new EntropyFrame(worldView, event.getProjectionMatrix(), p.x, p.y, p.z, tick, event.getPartialTick(), w, h, ++frames);
      }
   }

   /** GROID: his mod captured the world camera with a mixin on GameRenderer#renderLevel; the same pose is Forge's at AFTER_SKY, so it is taken there. */
   @SubscribeEvent
   public static void captureCamera(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SKY) beforeWorld(event.getPoseStack());
   }

   public static void render(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_LEVEL) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            com.mojang.blaze3d.pipeline.RenderTarget target = mc.getMainRenderTarget();

            try {
               if (!failed) {
                  captured = captureFrame(event, mc.level.getGameTime(), target.width, target.height);
                  submit();
                  return;
               }
            } catch (Exception var7) {
               pause(var7);
               return;
            } finally {
               captured = null;
               worldView = null;
            }

         }
      }
   }

   private static void submit() {
      if (captured != null && !failed && (PaimonVfxClient.hasCasts() || PaimonCeremonyClient.active() || RealmClient.active())) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            int target = GL33C.glGetInteger(36006);
            int depth = mc.getMainRenderTarget().getDepthTextureId();
            if (target != mc.getMainRenderTarget().frameBufferId && target != 0) {
               int type = GL33C.glGetFramebufferAttachmentParameteri(36009, 36096, 36048);
               if (type == 5890) {
                  depth = GL33C.glGetFramebufferAttachmentParameteri(36009, 36096, 36049);
               } else if (type == 36161) {
                  depth = -1;
               }
            }

            int sourceDepth = depth;

            try {
               draw(captured, target, sourceDepth, FallenRealm.contains(mc.level), RealmClient.centerX(), RealmClient.centerZ(), RealmClient.age(), RealmClient.veil());
               RealmClient.realmFramePresented();
            } catch (Exception var5) {
               pause(var5);
            }

         }
      }
   }

   private static void pause(Exception ex) {
      failed = true;
      error = ex.toString();
      LogUtils.getLogger().error("Paimon Entropy rendering failed. /paimonvfx reload retries; /paimonvfx status shows details.", ex);
   }

   public static void draw(EntropyFrame frame, int framebuffer, int sourceDepth, boolean realm, double centerX, double centerZ, float age, float veil) throws Exception {
      int[] extensionSamplers = null;
      if (!GL.getCapabilities().OpenGL33 && GL.getCapabilities().GL_ARB_sampler_objects) {
         int previousActive = GL33C.glGetInteger(34016);
         extensionSamplers = new int[8];

         for(int i = 0; i < 8; ++i) {
            GL33C.glActiveTexture('蓀' + i);
            extensionSamplers[i] = GL33C.glGetInteger(35097);
         }

         GL33C.glActiveTexture(previousActive);
      }

      STATE.capture();
      boolean var20 = false;

      try {
         var20 = true;
         STATE.prepare();
         GL33C.glBindFramebuffer(36009, framebuffer);
         int var22 = GL33C.glGetInteger(34853);
         int var24 = 33190;
         int depthWidth = frame.width();
         int depthHeight = frame.height();
         if (sourceDepth > 0) {
            GL33C.glActiveTexture(33984);
            GL33C.glBindTexture(3553, sourceDepth);
            var24 = GL33C.glGetTexLevelParameteri(3553, 0, 4099);
            depthWidth = GL33C.glGetTexLevelParameteri(3553, 0, 4096);
            depthHeight = GL33C.glGetTexLevelParameteri(3553, 0, 4097);
         } else if (sourceDepth < 0) {
            int rb = GL33C.glGetFramebufferAttachmentParameteri(36009, 36096, 36049);
            int previous = GL33C.glGetInteger(36007);
            GL33C.glBindRenderbuffer(36161, rb);
            var24 = GL33C.glGetRenderbufferParameteri(36161, 36164);
            depthWidth = GL33C.glGetRenderbufferParameteri(36161, 36162);
            depthHeight = GL33C.glGetRenderbufferParameteri(36161, 36163);
            GL33C.glBindRenderbuffer(36161, previous);
         }

         init(frame.width(), frame.height(), var24);
         GL33C.glDisable(3089);
         GL33C.glColorMask(true, true, true, true);
         GL33C.glDepthMask(true);
         GL33C.glBindFramebuffer(36008, framebuffer);
         GL33C.glReadBuffer(var22);
         GL33C.glBindFramebuffer(36009, scene.framebuffer);
         GL33C.glDrawBuffer(36064);
         GL33C.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, 16384, 9728);
         if (sourceDepth > 0) {
            if (depthReadFramebuffer == 0) {
               depthReadFramebuffer = GL33C.glGenFramebuffers();
            }

            GL33C.glBindFramebuffer(36160, depthReadFramebuffer);
            GL33C.glDrawBuffer(0);
            GL33C.glFramebufferTexture2D(36008, 36096, 3553, 0, 0);
            GL33C.glFramebufferTexture2D(36008, 33306, 3553, 0, 0);
            int attachment = var24 != 35056 && var24 != 36013 ? '贀' : '舚';
            GL33C.glFramebufferTexture2D(36008, attachment, 3553, sourceDepth, 0);
            GL33C.glReadBuffer(0);
            if (GL33C.glCheckFramebufferStatus(36008) != 36053) {
               throw new IllegalStateException("World depth framebuffer is incomplete");
            }

            GL33C.glBindFramebuffer(36009, scene.framebuffer);
            GL33C.glBlitFramebuffer(0, 0, depthWidth, depthHeight, 0, 0, width, height, 256, 9728);
         } else if (sourceDepth < 0) {
            GL33C.glBindFramebuffer(36008, framebuffer);
            GL33C.glBlitFramebuffer(0, 0, depthWidth, depthHeight, 0, 0, width, height, 256, 9728);
         } else {
            GL33C.glClearBufferfv(6145, 0, new float[]{1.0F});
         }

         fullscreen(base);
         GL33C.glEnable(2929);
         GL33C.glDepthFunc(519);
         GL33C.glDepthMask(true);
         environment.use();
         texture(environment, "uScene", 0, scene.color[0]);
         texture(environment, "uDepth", 1, scene.depth);
         texture(environment, "uFlow", 2, materials.texture());
         texture(environment, "uBasalt", 3, materials.basalt());
         environment.matrix("uInvVP", new Matrix4f(frame.inverseViewProjection()));
         environment.matrix("uVP", new Matrix4f(frame.viewProjection()));
         environment.v3("uCamera", (float)(frame.cameraX() - centerX), (float)(frame.cameraY() - 64.0D), (float)(frame.cameraZ() - centerZ));
         environment.f("uTime", age / 20.0F);
         environment.i("uRealm", realm ? 1 : 0);
         quad.draw(1);
         GL33C.glBindFramebuffer(36008, base.framebuffer);
         GL33C.glBindFramebuffer(36009, fx.framebuffer);
         GL33C.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, 256, 9728);
         fullscreen(fx);
         GL33C.glClearBufferfv(6144, 0, new float[]{0.0F, 0.0F, 0.0F, 0.0F});
         GL33C.glEnable(3042);
         GL33C.glBlendEquationSeparate(32774, 32774);
         GL33C.glBlendFuncSeparate(1, 771, 1, 771);
         lastSurfaces = PaimonEntropyRenderer.drawDirect(frame, surface, meshes, base.depth, materials.texture(), realm, (float)(64.0D - frame.cameraY()), centerX, centerZ, age, veil);
         fullscreen(illumination);
         GL33C.glClearBufferfv(6144, 0, new float[]{0.0F, 0.0F, 0.0F, 0.0F});
         GL33C.glEnable(3042);
         GL33C.glBlendFuncSeparate(1, 1, 1, 1);
         PaimonEntropyRenderer.drawLighting(frame, lighting, quad, base.depth);
         blur(fx, half, 1, realm);
         blur(half, quarter, 0, false);
         fullscreen(output);
         float crossingClock = RealmClient.passageClock();
         if (veil >= 0.9999F) {
            passage.use();
            passage.f("uTime", crossingClock);
            passage.v2("uResolution", (float)width, (float)height);
            quad.draw(1);
         } else {
            composite.use();
            texture(composite, "uScene", 0, base.color[0]);
            texture(composite, "uEffects", 1, fx.color[0]);
            texture(composite, "uNearBloom", 2, half.color[0]);
            texture(composite, "uFarBloom", 3, quarter.color[0]);
            texture(composite, "uLighting", 4, illumination.color[0]);
            composite.f("uVeil", veil);
            composite.f("uClock", crossingClock);
            composite.v2("uResolution", (float)width, (float)height);
            composite.v2("uInvResolution", 1.0F / (float)width, 1.0F / (float)height);
            quad.draw(1);
         }

         GL33C.glBindFramebuffer(36008, output.framebuffer);
         GL33C.glReadBuffer(36064);
         GL33C.glBindFramebuffer(36009, framebuffer);
         GL33C.glDrawBuffer(var22);
         GL33C.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, 16384, 9728);
         error = "";
         var20 = false;
      } finally {
         if (var20) {
            STATE.restore();
            if (extensionSamplers != null) {
               for(int i = 0; i < 8; ++i) {
                  GL33C.glBindSampler(i, extensionSamplers[i]);
               }
            }

         }
      }

      STATE.restore();
      if (extensionSamplers != null) {
         for(int i = 0; i < 8; ++i) {
            GL33C.glBindSampler(i, extensionSamplers[i]);
         }
      }

   }

   private static void init(int w, int h, int depth) throws Exception {
      if (dirty) {
         release();
         dirty = false;
         ShaderProgram.Resources resources = (path) -> {
            InputStream in = Minecraft.getInstance().getResourceManager().open(new ResourceLocation("groidcinematics:shaders/entropy/" + path));

            String var2;
            try {
               var2 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (Throwable var5) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (in != null) {
               in.close();
            }

            return var2;
         };
         if (testResources != null) {
            resources = testResources;
         }

         surface = new ShaderProgram(resources, "attack.vert", "attack.frag", false);
         meshes = new PaimonWorldMeshes(surface);
         materials = new PaimonMaterials();
         lighting = new ShaderProgram(resources, "fullscreen.vert", "lighting.frag", false);
         down = new ShaderProgram(resources, "fullscreen.vert", "bloom.frag", false);
         passage = new ShaderProgram(resources, "fullscreen.vert", "veil.frag", false);
         composite = new ShaderProgram(resources, "fullscreen.vert", "composite.frag", false);
         environment = new ShaderProgram(resources, "fullscreen.vert", "caldera.frag", false);
         quad = GeneratedMesh.quad();
      }

      if (scene != null && (w != width || h != height || depth != depthFormat)) {
         closeTargets();
      }

      if (scene == null) {
         width = w;
         height = h;
         depthFormat = depth;
         scene = new RenderTarget(w, h, 1, depth);
         base = new RenderTarget(w, h, 1, depth);
         fx = new RenderTarget(w, h, 1, depth);
         illumination = new RenderTarget(w, h, 1, 0);
         half = new RenderTarget(Math.max(1, w / 2), Math.max(1, h / 2), 1, 0);
         quarter = new RenderTarget(Math.max(1, w / 4), Math.max(1, h / 4), 1, 0);
         output = new RenderTarget(w, h, 1, 0);
      }

   }

   private static void fullscreen(RenderTarget t) {
      GL33C.glBindFramebuffer(36160, t.framebuffer);
      GL33C.glDrawBuffer(36064);
      GL33C.glViewport(0, 0, t.width, t.height);
      GL33C.glDisable(2929);
      GL33C.glDepthMask(false);
      GL33C.glDisable(3042);
      GL33C.glDisable(2884);
      GL33C.glDisable(3089);
      GL33C.glColorMask(true, true, true, true);
      GL33C.glDisable(36281);
   }

   private static void texture(ShaderProgram p, String name, int unit, int texture) {
      GL33C.glActiveTexture('蓀' + unit);
      GL33C.glBindTexture(3553, texture);
      if (GL.getCapabilities().OpenGL33 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL33C.glBindSampler(unit, 0);
      }

      p.i(name, unit);
   }

   private static void blur(RenderTarget from, RenderTarget to, int prefilter, boolean realm) {
      fullscreen(to);
      down.use();
      texture(down, "uInput", 0, from.color[0]);
      down.i("uPrefilter", prefilter);
      down.i("uRealmGlow", realm ? 1 : 0);
      texture(down, "uRealmColor", 1, base.color[0]);
      down.v2("uStep", 1.0F / (float)to.width, 1.0F / (float)to.height);
      quad.draw(1);
   }

   private static void closeTargets() {
      for(RenderTarget t : new RenderTarget[]{scene, base, fx, half, quarter, output, illumination}) {
         if (t != null) {
            t.close();
         }
      }

      illumination = null;
      output = null;
      quarter = null;
      half = null;
      fx = null;
      base = null;
      scene = null;
   }

   public static void release() {
      captured = null;
      worldView = null;
      failed = false;
      if (depthReadFramebuffer != 0) {
         GL33C.glDeleteFramebuffers(depthReadFramebuffer);
         depthReadFramebuffer = 0;
      }

      closeTargets();
      if (meshes != null) {
         meshes.close();
      }

      if (materials != null) {
         materials.close();
      }

      if (lighting != null) {
         lighting.close();
      }

      meshes = null;
      materials = null;
      lighting = null;
      if (surface != null) {
         surface.close();
      }

      if (down != null) {
         down.close();
      }

      if (passage != null) {
         passage.close();
      }

      if (composite != null) {
         composite.close();
      }

      if (environment != null) {
         environment.close();
      }

      if (quad != null) {
         quad.close();
      }

      passage = null;
      environment = null;
      composite = null;
      down = null;
      surface = null;
      quad = null;
      dirty = true;
   }

   public static String status() {
      return "Paimon Entropy: casts=" + PaimonVfxClient.snapshot().size() + ", surfaces=" + lastSurfaces + ", worldFrames=" + frames + ", realm=" + RealmClient.active() + ", error=" + (error.isBlank() ? "none" : error);
   }

   @SubscribeEvent
   public static void commands(RegisterClientCommandsEvent event) {
      event.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("paimonvfx").then(Commands.literal("status").executes((c) -> {
         ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal(status()), false);
         return 1;
      }))).then(Commands.literal("reload").executes((c) -> {
         reload();
         ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal("Paimon shaders will reload on the next world frame."), false);
         return 1;
      })));
   }

   // GROID: registered by WopBoot (only with GeckoLib), not by this annotation
   public static final class Resources {
      @SubscribeEvent
      public static void reloadListener(RegisterClientReloadListenersEvent event) {
         event.registerReloadListener((ResourceManagerReloadListener)(manager) -> PaimonEntropyDriver.reload());
      }
   }
}
