package com.groid.cinematics.added.warden.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public final class AbyssalBossBar {
   private static final String KEY = "entity.groidcinematics.wr_abyssal_warden";
   private static final ResourceLocation TEX = new ResourceLocation("groidcinematics", "textures/gui/wr/abyssal_bossbar.png");
   private static final int W = 364;
   private static final int H = 24;
   private static final int TX = 12;
   private static final int TY = 7;
   private static final int TW = 340;
   private static final int TH = 10;
   private static final int GEM = 18;
   private static final int ATLAS_W = 512;
   private static final int ATLAS_H = 128;
   private static final Map<UUID, float[]> TRAIL = new HashMap();
   private static final Map<UUID, BossEvent.BossBarColor> LAST_COLOR = new HashMap();
   private static final Map<UUID, Long> FLASH_UNTIL = new HashMap();

   @SubscribeEvent
   public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
      LerpingBossEvent bar = event.getBossEvent();
      ComponentContents contents = bar.getName().getContents();
      if (contents instanceof TranslatableContents tc) {
         if ("entity.groidcinematics.wr_abyssal_warden".equals(tc.getKey())) {
            event.setCanceled(true);
            Minecraft mc = Minecraft.getInstance();
            GuiGraphics g = event.getGuiGraphics();
            int screenW = mc.getWindow().getGuiScaledWidth();
            int y = event.getY();
            long now = mc.level != null ? mc.level.getGameTime() : 0L;
            float progress = Mth.clamp(bar.getProgress(), 0.0F, 1.0F);
            byte var10000;
            switch (bar.getColor()) {
               case GREEN:
                  var10000 = 2;
                  break;
               case WHITE:
                  var10000 = 3;
                  break;
               default:
                  var10000 = 1;
            }

            int phase = var10000;
            BossEvent.BossBarColor last = (BossEvent.BossBarColor)LAST_COLOR.put(bar.getId(), bar.getColor());
            if (last != null && last != bar.getColor()) {
               FLASH_UNTIL.put(bar.getId(), now + 16L);
            }

            long flashUntil = FLASH_UNTIL.getOrDefault(bar.getId(), 0L);
            Component name = bar.getName();
            g.drawString(mc.font, name, screenW / 2 - mc.font.width(name) / 2, y - 9, 9891046, true);
            float[] trail = (float[])TRAIL.computeIfAbsent(bar.getId(), (k) -> new float[]{progress});
            trail[0] = trail[0] < progress ? progress : Math.max(progress, trail[0] - 0.003F);
            g.pose().pushPose();
            g.pose().translate((float)screenW / 2.0F - 91.0F, (float)y - 1.5F, 0.0F);
            g.pose().scale(0.5F, 0.5F, 1.0F);
            g.blit(TEX, 0, 0, 0.0F, 0.0F, 364, 24, 512, 128);
            int trailW = Math.round(340.0F * trail[0]);
            if (trailW > 0) {
               g.blit(TEX, 12, 7, 0.0F, 54.0F, trailW, 10, 512, 128);
            }

            int hw = Math.round(340.0F * progress);
            if (hw > 0) {
               int v = phase == 1 ? 24 : (phase == 2 ? 34 : 44);
               int u = (int)(now / 2L % 160L);
               g.blit(TEX, 12, 7, (float)u, (float)v, hw, 10, 512, 128);
               g.fill(12 + hw - 1, 7, 12 + hw, 17, -1712783364);
            }

            if (flashUntil > now) {
               int alpha = (int)(Mth.clamp((float)(flashUntil - now) / 16.0F, 0.0F, 1.0F) * 150.0F);
               g.fill(12, 7, 352, 17, alpha << 24 | 16777215);
            }

            g.blit(TEX, 173, 3, (float)((phase - 1) * 18), 64.0F, 18, 18, 512, 128);
            g.pose().popPose();
            event.setIncrement(22);
            return;
         }
      }

   }

   private AbyssalBossBar() {
   }
}
