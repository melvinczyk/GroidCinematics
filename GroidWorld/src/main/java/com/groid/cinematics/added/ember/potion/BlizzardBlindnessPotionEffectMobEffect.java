package com.groid.cinematics.added.ember.potion;

import com.mojang.blaze3d.shaders.FogShape;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "ember_and_icicle",
   bus = Bus.FORGE
)
public class BlizzardBlindnessPotionEffectMobEffect extends MobEffect {
   public static BlizzardBlindnessPotionEffectMobEffect INSTANCE;

   public BlizzardBlindnessPotionEffectMobEffect() {
      super(MobEffectCategory.NEUTRAL, 0);
      INSTANCE = this;
   }

   public List<ItemStack> getCurativeItems() {
      return new ArrayList();
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         MobEffectInstance current = entity.getEffect(this);
         if (current != null && current.isVisible()) {
            entity.addEffect(new MobEffectInstance(this, current.getDuration(), current.getAmplifier(), current.isAmbient(), false, current.showIcon()));
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   @SubscribeEvent
   public static void onEffectAdded(MobEffectEvent.Added event) {
      MobEffectInstance inst = event.getEffectInstance();
      if (inst != null && inst.getEffect() instanceof BlizzardBlindnessPotionEffectMobEffect && inst.isVisible()) {
         inst.update(new MobEffectInstance(inst.getEffect(), inst.getDuration(), inst.getAmplifier(), inst.isAmbient(), false, inst.showIcon()));
      }

   }

   public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
      MinecraftForge.EVENT_BUS.register(new Object() {
         private float currentAlpha = 0.0F;

         @SubscribeEvent
         public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == Phase.END) {
               Minecraft mc = Minecraft.getInstance();
               if (mc.player != null) {
                  MobEffectInstance effect = mc.player.getEffect(BlizzardBlindnessPotionEffectMobEffect.INSTANCE);
                  float targetAlpha = 0.0F;
                  if (effect != null) {
                     targetAlpha = Math.min(0.85F, 0.4F + (float)effect.getAmplifier() * 0.1F);
                  }

                  float fadeSpeed = 0.02F;
                  if (this.currentAlpha < targetAlpha) {
                     this.currentAlpha = Math.min(targetAlpha, this.currentAlpha + fadeSpeed);
                  } else if (this.currentAlpha > targetAlpha) {
                     this.currentAlpha = Math.max(0.0F, this.currentAlpha - fadeSpeed);
                  }
               } else {
                  this.currentAlpha = 0.0F;
               }
            }

         }

         @SubscribeEvent
         public void onRenderGui(RenderGuiEvent.Post event) {
            if (this.currentAlpha > 0.01F) {
               int alphaInt = (int)(this.currentAlpha * 255.0F);
               int color = alphaInt << 24 | 15135487;
               int width = event.getWindow().getGuiScaledWidth();
               int height = event.getWindow().getGuiScaledHeight();
               event.getGuiGraphics().fill(0, 0, width, height, color);
            }

         }

         @SubscribeEvent
         public void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
            if (this.currentAlpha > 0.01F) {
               event.setRed(event.getRed() + (0.9F - event.getRed()) * this.currentAlpha);
               event.setGreen(event.getGreen() + (0.95F - event.getGreen()) * this.currentAlpha);
               event.setBlue(event.getBlue() + (1.0F - event.getBlue()) * this.currentAlpha);
            }

         }

         @SubscribeEvent
         public void onRenderFog(ViewportEvent.RenderFog event) {
            if (this.currentAlpha > 0.01F) {
               event.setFogShape(FogShape.SPHERE);
               event.setNearPlaneDistance(0.0F);
               float normalFar = event.getFarPlaneDistance();
               float targetFar = 6.0F;
               Minecraft mc = Minecraft.getInstance();
               if (mc.player != null && mc.player.hasEffect(BlizzardBlindnessPotionEffectMobEffect.INSTANCE)) {
                  targetFar = Math.max(1.5F, 6.0F - (float)mc.player.getEffect(BlizzardBlindnessPotionEffectMobEffect.INSTANCE).getAmplifier() * 1.5F);
               }

               float adjustedAlpha = Math.min(1.0F, this.currentAlpha * 2.5F);
               float blendedFar = normalFar + (targetFar - normalFar) * adjustedAlpha;
               event.setFarPlaneDistance(blendedFar);
               event.setCanceled(true);
            }

         }
      });
      consumer.accept(new IClientMobEffectExtensions() {
         public boolean isVisibleInInventory(MobEffectInstance effect) {
            return false;
         }

         public boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics guiGraphics, int x, int y, int blitOffset) {
            return false;
         }

         public boolean isVisibleInGui(MobEffectInstance effect) {
            return false;
         }
      });
   }
}
