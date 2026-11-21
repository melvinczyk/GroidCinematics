package com.groid.cinematics.added.legend.client;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.boss.NullEntity;
import com.groid.cinematics.added.legend.LbEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.joml.Matrix4f;

@EventBusSubscriber(
   modid = "groidcinematics",
   value = {Dist.CLIENT}
)
public final class NullVoidClient {
   private static final Set<ResourceLocation> ERASED_OVERLAYS = Set.of(VanillaGuiOverlay.HOTBAR.id(), VanillaGuiOverlay.CROSSHAIR.id(), VanillaGuiOverlay.PLAYER_HEALTH.id(), VanillaGuiOverlay.ARMOR_LEVEL.id(), VanillaGuiOverlay.FOOD_LEVEL.id(), VanillaGuiOverlay.AIR_LEVEL.id(), VanillaGuiOverlay.MOUNT_HEALTH.id(), VanillaGuiOverlay.JUMP_BAR.id(), VanillaGuiOverlay.EXPERIENCE_BAR.id(), VanillaGuiOverlay.ITEM_NAME.id(), VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id(), VanillaGuiOverlay.POTION_ICONS.id());
   private static final double SEARCH_RADIUS = 160.0D;
   private static final float FADE_PER_TICK = 0.025F;
   private static final float VOID_FAR_PLANE = 20.0F;
   private static float intensity;
   private static float previousIntensity;

   @SubscribeEvent
   public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.player.hasEffect((MobEffect)LbEffects.ERASED.get()) && ERASED_OVERLAYS.contains(event.getOverlay().id())) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         previousIntensity = intensity;
         if (mc.level != null && mc.player != null) {
            if (!mc.isPaused()) {
               boolean active = false;
               boolean enabled = !LegendRules.SPEC.isLoaded() || LegendRules.NULL_VOID_DARKNESS.get();

               for(Entity entity : mc.level.entitiesForRendering()) {
                  if (enabled && entity instanceof NullEntity) {
                     NullEntity boss = (NullEntity)entity;
                     if (boss.isAlive() && boss.getPhase() == NullEntity.Phase.ABSENT && boss.distanceToSqr(mc.player) < 25600.0D) {
                        active = true;
                        break;
                     }
                  }
               }

               intensity = Mth.clamp(intensity + (active ? 0.025F : -0.025F), 0.0F, 1.0F);
            }
         } else {
            intensity = 0.0F;
         }
      }
   }

   private static float intensity(float partialTick) {
      return Mth.lerp(partialTick, previousIntensity, intensity);
   }

   @SubscribeEvent
   public static void onFogColor(ViewportEvent.ComputeFogColor event) {
      float strength = intensity((float)event.getPartialTick());
      if (!(strength <= 0.001F)) {
         event.setRed(Mth.lerp(strength, event.getRed(), 0.0F));
         event.setGreen(Mth.lerp(strength, event.getGreen(), 0.0F));
         event.setBlue(Mth.lerp(strength, event.getBlue(), 0.0F));
      }
   }

   @SubscribeEvent
   public static void onRenderFog(ViewportEvent.RenderFog event) {
      float strength = intensity((float)event.getPartialTick());
      if (!(strength <= 0.001F)) {
         float far = Mth.lerp(strength, event.getFarPlaneDistance(), Math.min(20.0F, event.getFarPlaneDistance()));
         event.setFarPlaneDistance(far);
         event.setNearPlaneDistance(Mth.lerp(strength, event.getNearPlaneDistance(), far * 0.1F));
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SKY) {
         float strength = intensity(event.getPartialTick());
         if (!(strength <= 0.001F)) {
            int alpha = (int)(255.0F * strength);
            PoseStack poseStack = event.getPoseStack();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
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
               builder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
               builder.vertex(matrix, -100.0F, -100.0F, -100.0F).color(0, 0, 0, alpha).endVertex();
               builder.vertex(matrix, -100.0F, -100.0F, 100.0F).color(0, 0, 0, alpha).endVertex();
               builder.vertex(matrix, 100.0F, -100.0F, 100.0F).color(0, 0, 0, alpha).endVertex();
               builder.vertex(matrix, 100.0F, -100.0F, -100.0F).color(0, 0, 0, alpha).endVertex();
               BufferUploader.drawWithShader(builder.end());
               poseStack.popPose();
            }

            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
         }
      }
   }

   private NullVoidClient() {
   }
}
