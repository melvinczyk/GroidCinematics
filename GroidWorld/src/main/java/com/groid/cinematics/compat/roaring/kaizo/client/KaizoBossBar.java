package com.groid.cinematics.compat.roaring.kaizo.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class KaizoBossBar {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/gui/kaizo_knight_bossbar.png");
   private static final ResourceLocation ROARING_KNIGHT_ID = new ResourceLocation("roaring", "roaring_knight");
   private static final LinkedHashMap<UUID, KaizoBossBar.BarInfo> ACTIVE = new LinkedHashMap();
   private static Field bossEventsField;

   private KaizoBossBar() {
   }

   public static void update(UUID id, String name, float progress) {
      KaizoBossBar.BarInfo previous = (KaizoBossBar.BarInfo)ACTIVE.get(id);
      ACTIVE.put(id, new KaizoBossBar.BarInfo(name, Mth.clamp(progress, 0.0F, 1.0F), 60, previous != null && previous.transforming(), previous == null ? 0.0F : previous.transformProgress(), previous != null && previous.phaseTwo()));
      trim();
   }

   private static void update(UUID id, String name, float progress, boolean transforming, float transformProgress, boolean phaseTwo) {
      ACTIVE.put(id, new KaizoBossBar.BarInfo(name, Mth.clamp(progress, 0.0F, 1.0F), 60, transforming, Mth.clamp(transformProgress, 0.0F, 1.0F), phaseTwo));
      trim();
   }

   private static void trim() {
      while(ACTIVE.size() > 4) {
         ACTIVE.remove(ACTIVE.keySet().iterator().next());
      }

   }

   public static void remove(UUID id) {
      ACTIVE.remove(id);
   }

   @SubscribeEvent
   public static void render(RenderGuiOverlayEvent.Post event) {
      {
         if (event.getOverlay() != null && event.getOverlay().id() != null && !ACTIVE.isEmpty()) {
            String overlayId = event.getOverlay().id().toString();
            if ("minecraft:boss_event_progress".equals(overlayId) || "minecraft:boss_overlay".equals(overlayId)) {
               Minecraft minecraft = Minecraft.getInstance();
               if (minecraft.player != null) {
                  GuiGraphics gui = event.getGuiGraphics();
                  int screenWidth = minecraft.getWindow().getGuiScaledWidth();
                  int vanillaCount = vanillaBossBarCount(minecraft);
                  int roaringCount = normalRoaringBossCount(minecraft);
                  int reserved = vanillaCount + roaringCount;
                  int availableSlots = Math.max(0, 4 - reserved);
                  if (availableSlots != 0) {
                     int width = 182;
                     int height = 20;
                     int textureHeight = 40;
                     int baseY = 12 + reserved * 24;
                     int index = 0;
                     double animationTime = (double)System.nanoTime() * 1.0E-9D;
                     RenderSystem.enableBlend();
                     RenderSystem.defaultBlendFunc();

                     for(KaizoBossBar.BarInfo data : (new LinkedHashMap<>(ACTIVE)).values()) {
                        if (index >= availableSlots) {
                           break;
                        }

                        float transformationEnding = data.transforming() ? Mth.clamp((data.transformProgress() - 0.68F) / 0.32F, 0.0F, 1.0F) : 0.0F;
                        float phaseEffect = data.transforming() ? transformationEnding : (data.phaseTwo() ? 1.0F : 0.0F);
                        float shakeScale = data.transforming() ? transformationEnding : phaseEffect;
                        double phase = (double)index * 1.71D;
                        float shakeX = (float)((Math.sin(animationTime * 18.0D + phase) * 0.55D + Math.sin(animationTime * 29.0D + phase * 1.37D) * 0.3D + Math.sin(animationTime * 7.0D + phase * 0.63D) * 0.15D) * 6.0D * (double)shakeScale);
                        float shakeY = (float)((Math.sin(animationTime * 14.0D + phase + 1.2D) * 0.52D + Math.sin(animationTime * 25.0D + phase * 0.81D) * 0.31D + Math.sin(animationTime * 9.0D + phase * 1.19D) * 0.17D) * 3.5D * (double)shakeScale);
                        int x = screenWidth / 2 - 91;
                        int y = baseY + index * 24;
                        int filled = Mth.floor(182.0F * data.progress());
                        gui.pose().pushPose();
                        gui.pose().translate(shakeX, shakeY, 0.0F);
                        if (phaseEffect > 0.0F) {
                           int chromaticOffset = data.transforming() ? Math.max(1, Mth.ceil(transformationEnding * 3.0F)) : 3;
                           float ghostAlpha = 0.18F + phaseEffect * 0.3F;
                           RenderSystem.setShaderColor(1.0F, 0.12F, 0.18F, ghostAlpha);
                           gui.blit(TEXTURE, x - chromaticOffset, y, 0.0F, 0.0F, 182, 20, 182, 40);
                           RenderSystem.setShaderColor(0.12F, 0.9F, 1.0F, ghostAlpha);
                           gui.blit(TEXTURE, x + chromaticOffset, y, 0.0F, 0.0F, 182, 20, 182, 40);
                           RenderSystem.setShaderColor(0.75F, 0.18F, 1.0F, ghostAlpha * 0.8F);
                           gui.blit(TEXTURE, x, y + (data.phaseTwo() ? 2 : 1), 0.0F, 0.0F, 182, 20, 182, 40);
                        }

                        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                        gui.blit(TEXTURE, x, y, 0.0F, 0.0F, 182, 20, 182, 40);
                        drawRainbowFill(gui, x, y, filled, 182, 20, 40);
                        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                        gui.drawCenteredString(minecraft.font, data.name(), x + 91, y - 10, 16777215);
                        gui.pose().popPose();
                        ++index;
                     }

                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                     RenderSystem.disableBlend();
                  }
               }
            }
         }
      }
   }

   private static void drawRainbowFill(GuiGraphics gui, int x, int y, int filled, int width, int height, int textureHeight) {
      float animation = (float)(System.currentTimeMillis() % 6000L) / 6000.0F;

      for(int column = 0; column < filled; ++column) {
         float hue = Mth.frac(animation + (float)column / (float)width);
         float[] rgb = hsv(hue, 0.86F, 1.0F);
         RenderSystem.setShaderColor(rgb[0], rgb[1], rgb[2], 1.0F);
         gui.blit(TEXTURE, x + column, y, (float)column, (float)height, 1, height, width, textureHeight);
      }

   }

   @SubscribeEvent
   public static void tick(TickEvent.ClientTickEvent event) {
      {
         if (event.phase == Phase.END) {
            Minecraft minecraft = Minecraft.getInstance();
            Set<UUID> visibleKaizo = new HashSet();
            if (minecraft.level != null && minecraft.player != null) {
               for(Entity entity : com.groid.cinematics.core.client.ClientEntities.of(RoaringKnightEntity.class)) {
                  KaizoClient.View view = KaizoClient.view(entity);
                  if (entity instanceof RoaringKnightEntity kaizo && view != null && view.phaseTwo() && kaizo.isAlive() && !kaizo.isRemoved() && view.aggroed()) {
                     UUID id = kaizo.getUUID();
                     visibleKaizo.add(id);
                     update(id, Component.translatable("entity.groidcinematics.kaizo_knight").getString(), kaizo.getHealth() / Math.max(1.0F, kaizo.getMaxHealth()), view.transforming(), view.transformProgress(), true);
                  }
               }
            }

            Iterator<Map.Entry<UUID, KaizoBossBar.BarInfo>> iterator = ACTIVE.entrySet().iterator();

            while(iterator.hasNext()) {
               Map.Entry<UUID, KaizoBossBar.BarInfo> entry = (Map.Entry)iterator.next();
               KaizoBossBar.BarInfo data = (KaizoBossBar.BarInfo)entry.getValue();
               if (!visibleKaizo.contains(entry.getKey()) && data.lifetime() <= 1) {
                  iterator.remove();
               } else if (!visibleKaizo.contains(entry.getKey())) {
                  entry.setValue(new KaizoBossBar.BarInfo(data.name(), data.progress(), data.lifetime() - 1, data.transforming(), data.transformProgress(), data.phaseTwo()));
               }
            }

         }
      }
   }

   @SubscribeEvent
   public static void entityLeft(EntityLeaveLevelEvent event) {
      {
         if (event.getLevel().isClientSide() && event.getEntity() != null) {
            ACTIVE.remove(event.getEntity().getUUID());
         }

      }
   }

   @SubscribeEvent
   public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
      {
         ACTIVE.clear();
      }
   }

   private static int vanillaBossBarCount(Minecraft minecraft) {
      try {
         BossHealthOverlay overlay = minecraft.gui.getBossOverlay();
         if (bossEventsField == null) {
            for(Field field : BossHealthOverlay.class.getDeclaredFields()) {
               field.setAccessible(true);
               Object value = field.get(overlay);
               if (value instanceof Map) {
                  Map<?, ?> map = (Map)value;
                  if ((map.isEmpty() || map.keySet().iterator().next() instanceof UUID) && (map.isEmpty() || map.values().iterator().next() instanceof LerpingBossEvent)) {
                     bossEventsField = field;
                     break;
                  }
               }
            }
         }

         if (bossEventsField != null) {
            Object var10 = bossEventsField.get(overlay);
            if (var10 instanceof Map) {
               Map<?, ?> bars = (Map)var10;
               return bars.size();
            }
         }
      } catch (ReflectiveOperationException var8) {
      }

      return 0;
   }

   private static int normalRoaringBossCount(Minecraft minecraft) {
      if (minecraft.level != null && minecraft.player != null) {
         int count = 0;

         for(Entity entity : com.groid.cinematics.core.client.ClientEntities.of(RoaringKnightEntity.class)) {
            ResourceLocation entityId = entity.getType().builtInRegistryHolder().key().location();
            if (ROARING_KNIGHT_ID.equals(entityId) && entity.isAlive() && !entity.isRemoved() && !KaizoClient.isPhaseTwo(entity) && minecraft.player.distanceToSqr(entity) <= 36864.0D) {
               ++count;
            }
         }

         return Math.min(4, count);
      } else {
         return 0;
      }
   }

   private static float[] hsv(float hue, float saturation, float value) {
      float h = hue * 6.0F;
      int sector = (int)Math.floor((double)h);
      float f = h - (float)sector;
      float p = value * (1.0F - saturation);
      float q = value * (1.0F - saturation * f);
      float tt = value * (1.0F - saturation * (1.0F - f));
      return switch (Math.floorMod(sector, 6)) {
         case 0 -> new float[]{value, tt, p};
         case 1 -> new float[]{q, value, p};
         case 2 -> new float[]{p, value, tt};
         case 3 -> new float[]{p, q, value};
         case 4 -> new float[]{tt, p, value};
         default -> new float[]{value, p, q};
      };
   }

   private static record BarInfo(String name, float progress, int lifetime, boolean transforming, float transformProgress, boolean phaseTwo) {
   }
}
