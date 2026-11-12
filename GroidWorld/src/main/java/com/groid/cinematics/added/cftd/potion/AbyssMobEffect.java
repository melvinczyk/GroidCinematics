package com.groid.cinematics.added.cftd.potion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import com.groid.cinematics.added.cftd.procedures.AbyssKazhdyiTikVoVriemiaEffiektaProcedure;
import com.groid.cinematics.added.cftd.procedures.AbyssPriNalozhieniiEffiektaProcedure;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

public class AbyssMobEffect extends MobEffect {
   public AbyssMobEffect() {
      super(MobEffectCategory.HARMFUL, -16742039);
   }

   public List getCurativeItems() {
      return new ArrayList();
   }

   public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
      super.addAttributeModifiers(entity, attributeMap, amplifier);
      AbyssPriNalozhieniiEffiektaProcedure.execute(entity);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      AbyssKazhdyiTikVoVriemiaEffiektaProcedure.execute(entity);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public void initializeClient(Consumer consumer) {
      consumer.accept(new IClientMobEffectExtensions() {
         public boolean isVisibleInInventory(MobEffectInstance effect) {
            return false;
         }

         public boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen screen, GuiGraphics guiGraphics, int x, int y, int blitOffset) {
            return false;
         }

         public boolean isVisibleInGui(MobEffectInstance effect) {
            return false;
         }
      });
   }
}
