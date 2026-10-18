package com.groid.cinematics.compat.roaring.armor.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.groid.cinematics.compat.roaring.armor.RoaringArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RoaringArmorHud {
   public static final ResourceLocation BAR_TEXTURE = new ResourceLocation("groidcinematics", "textures/gui/roaring_knight_bar.png");
   public static final ResourceLocation KAIZO_BAR_TEXTURE = new ResourceLocation("groidcinematics", "textures/gui/kaizo_knight_bar.png");
   private static final int TEXTURE_WIDTH = 241;
   private static final int TEXTURE_HEIGHT = 115;
   private static final int BAR_WIDTH = 134;
   private static final int BAR_HEIGHT = 21;
   private static final int FRAME_U = 53;
   private static final int FRAME_V = 24;
   private static final int FILL_U = 53;
   private static final int FILL_V = 55;
   private static final int Y_OFFSET_FROM_BOTTOM = 90;

   @SubscribeEvent
   public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && !player.isSpectator() && RoaringArmor.hasFullSet(player)) {
         ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
         if (RoaringArmor.isRoaringArmor(chest)) {
            boolean kaizo = RoaringArmor.isKaizoArmor(chest);
            float progress;
            if (kaizo) {
               progress = RoaringArmor.parryProgress(player, event.getPartialTick());
            } else {
               int charge = RoaringArmor.guardCharge(chest);
               progress = Math.min(1.0F, (float)charge / 600.0F);
            }

            ResourceLocation texture = kaizo ? KAIZO_BAR_TEXTURE : BAR_TEXTURE;
            renderBar(event.getGuiGraphics(), mc, texture, progress);
         }
      }
   }

   private static void renderBar(GuiGraphics gui, Minecraft mc, ResourceLocation texture, float progress) {
      int width = mc.getWindow().getGuiScaledWidth();
      int height = mc.getWindow().getGuiScaledHeight();
      int x = (width - 134) / 2;
      int y = height - 90;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderTexture(0, texture);
      gui.blit(texture, x, y, 53.0F, 24.0F, 134, 21, 241, 115);
      int fillWidth = (int)(134.0F * progress);
      if (fillWidth > 0) {
         gui.blit(texture, x, y, 53.0F, 55.0F, fillWidth, 21, 241, 115);
      }

      RenderSystem.disableBlend();
   }
}
