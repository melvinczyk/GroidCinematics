package com.groid.cinematics.compat.roaring.kaizo.client;

import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import com.groid.cinematics.compat.roaring.kaizo.KaizoSfx;
import com.groid.cinematics.compat.roaring.kaizo.KaizoSync;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.Comparator;

/**
 * The client's side of the Knight's second phase: what the server says of each Knight ({@link KaizoSync}), the Rapid Cut's doubled
 * look, the music, and the screen effect of the Ultra Penumbra's last blow.
 */
public final class KaizoClient {
   private static final Int2ObjectOpenHashMap<View> VIEWS = new Int2ObjectOpenHashMap<>();
   private static int novaTicks = -1;
   private static boolean novaCapturePending;
   private static TextureTarget novaCapture;
   private static KaizoMusic music;

   private KaizoClient() {
   }

   /** One Knight, as the server last described it, and the client-side clock of its Rapid Cut. */
   public static final class View {
      public KaizoSync.State state;
      private boolean rapidActive;
      private int rapidTicks, rapidMerge;

      public boolean phaseTwo() {
         return state != null && state.phaseTwo();
      }

      public boolean transforming() {
         return state != null && state.transforming();
      }

      public boolean parrying() {
         return state != null && state.parrying();
      }

      public boolean aggroed() {
         return state != null && state.aggroed();
      }

      /** 0 to 1 through the change. */
      public float transformProgress() {
         return state == null ? 0.0F : Mth.clamp((float) state.transformTick() / (float) KaizoPhase.TRANSFORM_TICKS, 0.0F, 1.0F);
      }

      /** The Rapid Cut's two doubles, and the Knight itself, are drawn from the first tick of the attack until a moment after its last. */
      public boolean rapidVisualActive() {
         return rapidActive;
      }

      public float rapidSeparation(float partialTick) {
         if (!rapidActive) {
            return 0.0F;
         }
         float split = Mth.clamp(((float) rapidTicks + partialTick) / 8.0F, 0.0F, 1.0F);
         if (rapidMerge <= 0) {
            return split;
         }
         float merge = 1.0F - Mth.clamp(((float) rapidMerge + partialTick) / 10.0F, 0.0F, 1.0F);
         return Math.min(split, merge);
      }

      public float rapidAnimationTime(float partialTick) {
         return Math.max(0.0F, (float) rapidTicks + partialTick);
      }

      private void tick() {
         boolean synced = state != null && state.attack() == KaizoPhase.ATTACK_RAPID_CUT;
         if (synced) {
            if (!rapidActive) {
               rapidActive = true;
               rapidTicks = 0;
            }
            rapidTicks++;
            rapidMerge = 0;
         } else if (rapidActive) {
            if (rapidTicks < 180) {
               rapidTicks++;
            } else if (++rapidMerge >= 10) {
               rapidActive = false;
               rapidTicks = 0;
               rapidMerge = 0;
            }
         }
      }
   }

   public static void accept(KaizoSync.State s) {
      VIEWS.computeIfAbsent(s.entity(), id -> new View()).state = s;
   }

   /** The Knight's view, or null while it is in its first phase (or nothing has been said of it). */
   public static View view(Entity e) {
      return e == null ? null : VIEWS.get(e.getId());
   }

   public static boolean isPhaseTwo(Entity e) {
      View v = view(e);
      return v != null && v.phaseTwo();
   }

   public static boolean phaseTwoByUuid(java.util.UUID id) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return false;
      }
      for (Entity e : mc.level.entitiesForRendering()) {
         if (e.getUUID().equals(id)) {
            return isPhaseTwo(e);
         }
      }
      return false;
   }

   public static void visual(int id) {
      if (id == KaizoSync.VISUAL_NOVA) {
         novaTicks = 0;
         novaCapturePending = true;
      }
   }

   @SubscribeEvent
   public static void leave(EntityLeaveLevelEvent event) {
      if (event.getLevel().isClientSide()) {
         VIEWS.remove(event.getEntity().getId());
      }
   }

   @SubscribeEvent
   public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
      VIEWS.clear();
      novaTicks = -1;
      stopMusic();
   }

   @SubscribeEvent
   public static void tick(TickEvent.ClientTickEvent event) {
      if (event.phase != TickEvent.Phase.END) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         for (Entity e : mc.level.entitiesForRendering()) {
            View v = VIEWS.get(e.getId());
            if (v == null) {
               continue;
            }
            v.tick();
            if (v.rapidActive && e instanceof RoaringKnightEntity k) {
               // the Rapid Cut's pose holds while its doubles are on the screen
               k.animationprocedure = "animation.roaring_knight.ultra_slash_prepare";
            }
         }
      }
      if (novaTicks >= 0) {
         ++novaTicks;
         playNovaSound(novaTicks);
         if (novaTicks > 88) {
            novaTicks = -1;
         }
      }
      updateMusic();
   }

   private static void updateMusic() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null) {
         stopMusic();
         return;
      }
      RoaringKnightEntity nearest = minecraft.level.getEntitiesOfClass(RoaringKnightEntity.class, minecraft.player.getBoundingBox().inflate(192.0D),
              boss -> !boss.isRemoved() && boss.isAlive() && playsMusic(boss)).stream().min(Comparator.comparingDouble(minecraft.player::distanceToSqr)).orElse(null);
      if (nearest == null) {
         stopMusic();
      } else if (music == null || music.boss != nearest || !minecraft.getSoundManager().isActive(music)) {
         stopMusic();
         music = new KaizoMusic(nearest);
         minecraft.getSoundManager().play(music);
      }
   }

   private static boolean playsMusic(RoaringKnightEntity boss) {
      View v = VIEWS.get(boss.getId());
      return v != null && v.phaseTwo() && v.aggroed() && !boss.getEntityData().get(RoaringKnightEntity.RK_DYING);
   }

   private static void stopMusic() {
      if (music != null) {
         music.stopNow();
      }
      music = null;
   }

   @SubscribeEvent
   public static void render(RenderGuiOverlayEvent.Post event) {
      if (event.getOverlay() == VanillaGuiOverlay.PLAYER_LIST.type() && novaTicks >= 0) {
         Minecraft minecraft = Minecraft.getInstance();
         GuiGraphics gui = event.getGuiGraphics();
         int width = minecraft.getWindow().getGuiScaledWidth();
         int height = minecraft.getWindow().getGuiScaledHeight();
         if (novaCapturePending) {
            captureCurrentFrame(minecraft);
         }
         renderNova(gui, width, height, novaTicks);
      }
   }

   private static void playNovaSound(int tick) {
      if (tick < 1 || tick > 35 || tick != 1 && tick % 2 != 0) {
         if (tick == 36) {
            playUi(KaizoSfx.NOVA_HIT, 0.78F, 1.0F);
         } else if (tick == 40) {
            playUi(KaizoSfx.NOVA_HIT, 0.52F, 1.15F);
         }
      } else {
         float pitch = 0.82F + pseudo(tick * 47) * 0.48F;
         playUi(KaizoSfx.NOVA_SWING, pitch, 0.42F);
      }

   }


   private static void playUi(SoundEvent sound, float pitch, float volume) {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
   }


   private static void captureCurrentFrame(Minecraft minecraft) {
      RenderTarget source = minecraft.getMainRenderTarget();
      int captureWidth = Math.max(1, source.width / 2);
      int captureHeight = Math.max(1, source.height / 2);
      if (novaCapture == null || novaCapture.width != captureWidth || novaCapture.height != captureHeight) {
         if (novaCapture != null) {
            novaCapture.destroyBuffers();
         }

         novaCapture = new TextureTarget(captureWidth, captureHeight, false, Minecraft.ON_OSX);
         novaCapture.setFilterMode(9729);
      }

      int previousRead = GL11.glGetInteger(36010);
      int previousDraw = GL11.glGetInteger(36006);
      GL30.glBindFramebuffer(36008, source.frameBufferId);
      GL30.glBindFramebuffer(36009, novaCapture.frameBufferId);
      GL30.glBlitFramebuffer(0, 0, source.width, source.height, 0, 0, captureWidth, captureHeight, 16384, 9729);
      GL30.glBindFramebuffer(36008, previousRead);
      GL30.glBindFramebuffer(36009, previousDraw);
      novaCapturePending = false;
   }


   private static void renderNova(GuiGraphics gui, int width, int height, int tick) {
      if (tick < 40) {
         renderCutBatch(gui, width, height, tick);
      } else if (novaCapture != null) {
         renderFallingGlass(gui, width, height, tick - 40);
      }

   }

   private static void renderCutBatch(GuiGraphics gui, int width, int height, int tick) {
      int visibleCuts = Math.min(35, tick);
      if (visibleCuts > 0) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(GameRenderer::getPositionColorShader);
         Matrix4f matrix = gui.pose().last().pose();
         BufferBuilder builder = Tesselator.getInstance().getBuilder();
         builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

         for(int i = 0; i < visibleCuts; ++i) {
            float angle = -78.0F + pseudo(i * 31 + 7) * 156.0F;
            float y = (pseudo(i * 73 + 13) - 0.5F) * (float)height * 0.92F;
            float length = (float)width * (0.82F + pseudo(i * 17 + 3) * 0.6F);
            float thickness = i == visibleCuts - 1 ? 4.0F : 2.0F;
            addRotatedQuad(builder, matrix, (float)width * 0.5F, (float)height * 0.5F + y, length, thickness + 4.0F, angle, 2112657, 210, 400.0F);
            addRotatedQuad(builder, matrix, (float)width * 0.5F, (float)height * 0.5F + y, length, thickness, angle, 0, 235, 401.0F);
         }

         if (tick >= 36) {
            int alpha = Math.min(255, 130 + (tick - 36) * 18);
            addRotatedQuad(builder, matrix, (float)width * 0.5F, (float)height * 0.5F, (float)width * 1.65F, 13.0F, -13.0F, 2112657, alpha, 402.0F);
            addRotatedQuad(builder, matrix, (float)width * 0.5F, (float)height * 0.5F, (float)width * 1.65F, 9.0F, -13.0F, 0, alpha, 403.0F);
         }

         BufferUploader.drawWithShader(builder.end());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   private static void addRotatedQuad(BufferBuilder builder, Matrix4f matrix, float centerX, float centerY, float width, float height, float angleDegrees, int rgb, int alpha, float z) {
      float radians = angleDegrees * ((float)Math.PI / 180F);
      float cos = Mth.cos(radians);
      float sin = Mth.sin(radians);
      float halfW = width * 0.5F;
      float halfH = height * 0.5F;
      addColorVertex(builder, matrix, centerX, centerY, -halfW, -halfH, cos, sin, z, rgb, alpha);
      addColorVertex(builder, matrix, centerX, centerY, -halfW, halfH, cos, sin, z, rgb, alpha);
      addColorVertex(builder, matrix, centerX, centerY, halfW, halfH, cos, sin, z, rgb, alpha);
      addColorVertex(builder, matrix, centerX, centerY, halfW, -halfH, cos, sin, z, rgb, alpha);
   }

   private static void addColorVertex(BufferBuilder builder, Matrix4f matrix, float centerX, float centerY, float localX, float localY, float cos, float sin, float z, int rgb, int alpha) {
      float x = centerX + localX * cos - localY * sin;
      float y = centerY + localX * sin + localY * cos;
      builder.vertex(matrix, x, y, z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).endVertex();
   }

   private static void renderFallingGlass(GuiGraphics gui, int width, int height, int tick) {
      int columns = 7;
      int rows = 5;
      float cellW = (float)width / (float)columns + 1.0F;
      float cellH = (float)height / (float)rows + 1.0F;
      int alpha = Math.max(0, Math.min(220, 220 - tick * 3));
      if (alpha > 0) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
         RenderSystem.setShaderTexture(0, novaCapture.getColorTextureId());
         Matrix4f matrix = gui.pose().last().pose();
         BufferBuilder textured = Tesselator.getInstance().getBuilder();
         textured.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

         for(int row = 0; row < rows; ++row) {
            for(int column = 0; column < columns; ++column) {
               int index = row * columns + column;
               float local = Math.max(0.0F, (float)tick - (float)index * 0.42F);
               float fall = local * local * (0.21F + pseudo(index * 19) * 0.11F);
               float x = (float)column * cellW + (pseudo(index * 43) - 0.5F) * local * 3.2F;
               float y = (float)row * cellH + fall;
               float angle = (pseudo(index * 61) - 0.5F) * local * 3.6F;
               float u0 = (float)column / (float)columns;
               float u1 = ((float)column + 1.0F) / (float)columns;
               float vTop = 1.0F - (float)row / (float)rows;
               float vBottom = 1.0F - ((float)row + 1.0F) / (float)rows;
               addTexturedShard(textured, matrix, x + cellW * 0.5F, y + cellH * 0.5F, cellW, cellH, angle, u0, vTop, u1, vBottom, alpha);
            }
         }

         BufferUploader.drawWithShader(textured.end());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   private static void addTexturedShard(BufferBuilder builder, Matrix4f matrix, float centerX, float centerY, float width, float height, float angleDegrees, float u0, float vTop, float u1, float vBottom, int alpha) {
      float radians = angleDegrees * ((float)Math.PI / 180F);
      float cos = Mth.cos(radians);
      float sin = Mth.sin(radians);
      float halfW = width * 0.5F;
      float halfH = height * 0.5F;
      addTextureVertex(builder, matrix, centerX, centerY, -halfW, -halfH, cos, sin, u0, vTop, alpha);
      addTextureVertex(builder, matrix, centerX, centerY, -halfW, halfH, cos, sin, u0, vBottom, alpha);
      addTextureVertex(builder, matrix, centerX, centerY, halfW, halfH, cos, sin, u1, vBottom, alpha);
      addTextureVertex(builder, matrix, centerX, centerY, halfW, -halfH, cos, sin, u1, vTop, alpha);
   }

   private static void addTextureVertex(BufferBuilder builder, Matrix4f matrix, float centerX, float centerY, float localX, float localY, float cos, float sin, float u, float v, int alpha) {
      float x = centerX + localX * cos - localY * sin;
      float y = centerY + localX * sin + localY * cos;
      builder.vertex(matrix, x, y, 410.0F).uv(u, v).color(255, 255, 255, alpha).endVertex();
   }

   private static float pseudo(int seed) {
      int value = seed * 1103515245 + 12345;
      return (float)(value >>> 8 & '\uffff') / 65535.0F;
   }


   private static final class KaizoMusic extends AbstractTickableSoundInstance {
      private final RoaringKnightEntity boss;

      private KaizoMusic(RoaringKnightEntity boss) {
         super(KaizoSfx.MUSIC_PHASE_TWO, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
         this.boss = boss;
         this.looping = true;
         this.delay = 0;
         this.volume = 1.0F;
         this.pitch = 1.0F;
         this.relative = true;
         this.x = this.y = this.z = 0.0D;
      }

      void stopNow() {
         this.stop();
      }

      @Override
      public void tick() {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player == null || !playsMusic(boss) || boss.isRemoved() || minecraft.player.distanceToSqr(boss) > 36864.0D) {
            this.stop();
         }
      }
   }
}
