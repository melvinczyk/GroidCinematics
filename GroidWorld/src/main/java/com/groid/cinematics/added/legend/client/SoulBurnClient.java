package com.groid.cinematics.added.legend.client;

import com.groid.cinematics.added.legend.LbEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics",
   value = {Dist.CLIENT}
)
public final class SoulBurnClient {
   private static final ResourceLocation FLAME_LEFT = new ResourceLocation("block/soul_fire_0");
   private static final ResourceLocation FLAME_RIGHT = new ResourceLocation("block/soul_fire_1");

   private SoulBurnClient() {
   }

   @SubscribeEvent
   public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
      if (event.getOverlay().id().equals(VanillaGuiOverlay.VIGNETTE.id())) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.options.getCameraType().isFirstPerson()) {
            MobEffectInstance burning = mc.player.getEffect((MobEffect)LbEffects.SOUL_BURN.get());
            if (burning != null) {
               GuiGraphics graphics = event.getGuiGraphics();
               int width = graphics.guiWidth();
               int height = graphics.guiHeight();
               int size = (int)((float)height * (0.45F + (float)burning.getAmplifier() * 0.12F));
               float alpha = Math.min(1.0F, (float)burning.getDuration() / 20.0F) * (0.55F + (float)burning.getAmplifier() * 0.15F);
               TextureAtlasSprite left = mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(FLAME_LEFT);
               TextureAtlasSprite right = mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(FLAME_RIGHT);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
               graphics.blit(-size / 4, height - size, 0, size, size, left);
               graphics.blit(width - size * 3 / 4, height - size, 0, size, size, right);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
            }
         }
      }
   }
}
