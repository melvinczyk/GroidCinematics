package com.groid.cinematics.added.legend.client;

import com.groid.cinematics.added.legend.entity.boss.Entity303Entity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(
   modid = "groidcinematics",
   value = {Dist.CLIENT}
)
public final class CorruptedSkyRenderer {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/lb/environment/corrupted_sky.png");
   private static final double SEARCH_RADIUS = 256.0D;
   private static final float FADE_PER_TICK = 0.02F;
   private static final float FOG_R = 0.22F;
   private static final float FOG_G = 0.02F;
   private static final float FOG_B = 0.05F;
   private static final RandomSource RANDOM = RandomSource.create();
   private static float intensity;
   private static float previousIntensity;
   private static float flicker = 1.0F;
   private static float tearOffset;

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         previousIntensity = intensity;
         boolean active = false;
         if (mc.level != null && mc.player != null && !mc.isPaused()) {
            for(Entity entity : mc.level.entitiesForRendering()) {
               if (entity instanceof Entity303Entity) {
                  Entity303Entity boss = (Entity303Entity)entity;
                  if (boss.isAlive() && boss.getPhase() == Entity303Entity.Phase.INFERNO && boss.distanceToSqr(mc.player) < 65536.0D) {
                     active = true;
                     break;
                  }
               }
            }
         }

         if (mc.level == null) {
            intensity = 0.0F;
         } else if (!mc.isPaused()) {
            intensity = Mth.clamp(intensity + (active ? 0.02F : -0.02F), 0.0F, 1.0F);
         }

         flicker = RANDOM.nextFloat() < 0.06F ? 0.45F + RANDOM.nextFloat() * 0.3F : 1.0F;
         if (RANDOM.nextFloat() < 0.08F) {
            tearOffset = RANDOM.nextFloat();
         }

      }
   }

   private static float intensity(float partialTick) {
      return Mth.lerp(partialTick, previousIntensity, intensity);
   }

   @SubscribeEvent
   public static void onRenderStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SKY) {
         float strength = intensity(event.getPartialTick());
         if (!(strength <= 0.001F)) {
            float time = ((float)event.getRenderTick() + event.getPartialTick()) / 20.0F;
            PoseStack poseStack = event.getPoseStack();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, TEXTURE);
            drawBox(poseStack, 4.0F, time * 0.02F, tearOffset * 0.1F, (int)(235.0F * strength * flicker), 255, 255, 255);
            drawBox(poseStack, 9.0F, -time * 0.11F + tearOffset, time * 0.05F, (int)(110.0F * strength * flicker), 255, 120, 160);
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
         }
      }
   }

   private static void drawBox(PoseStack poseStack, float tiles, float scrollU, float scrollV, int alpha, int r, int g, int b) {
      if (alpha > 0) {
         BufferBuilder builder = Tesselator.getInstance().getBuilder();

         for(int face = 0; face < 6; ++face) {
            poseStack.pushPose();
            switch (face) {
               case 1:
                  poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                  break;
               case 2:
                  poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                  break;
               case 3:
                  poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
                  break;
               case 4:
                  poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
                  break;
               case 5:
                  poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            }

            Matrix4f matrix = poseStack.last().pose();
            float u0 = scrollU + (float)face * 0.37F;
            float v0 = scrollV + (float)face * 0.61F;
            builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            builder.vertex(matrix, -100.0F, -100.0F, -100.0F).uv(u0, v0).color(r, g, b, alpha).endVertex();
            builder.vertex(matrix, -100.0F, -100.0F, 100.0F).uv(u0, v0 + tiles).color(r, g, b, alpha).endVertex();
            builder.vertex(matrix, 100.0F, -100.0F, 100.0F).uv(u0 + tiles, v0 + tiles).color(r, g, b, alpha).endVertex();
            builder.vertex(matrix, 100.0F, -100.0F, -100.0F).uv(u0 + tiles, v0).color(r, g, b, alpha).endVertex();
            BufferUploader.drawWithShader(builder.end());
            poseStack.popPose();
         }

      }
   }

   @SubscribeEvent
   public static void onFogColor(ViewportEvent.ComputeFogColor event) {
      float strength = intensity((float)event.getPartialTick());
      if (!(strength <= 0.001F)) {
         event.setRed(Mth.lerp(strength, event.getRed(), 0.22F));
         event.setGreen(Mth.lerp(strength, event.getGreen(), 0.02F));
         event.setBlue(Mth.lerp(strength, event.getBlue(), 0.05F));
      }
   }

   private CorruptedSkyRenderer() {
   }
}
