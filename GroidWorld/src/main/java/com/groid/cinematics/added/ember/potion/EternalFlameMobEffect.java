package com.groid.cinematics.added.ember.potion;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.ember.EiAttributes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "ember_and_icicle",
   bus = Bus.FORGE
)
public class EternalFlameMobEffect extends MobEffect {
   public EternalFlameMobEffect() {
      super(MobEffectCategory.NEUTRAL, -65536);
      this.addAttributeModifier(Attributes.ARMOR, "3b6d142e-8054-347e-b933-e9e9dfe72b6f", -0.1D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, "b7757a26-a837-38b9-a2d8-6d72b8a8f793", -0.2D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier((Attribute)EiAttributes.CCRESISTANCE.get(), "a84b2e10-859b-3a8b-8489-07b77eb1fd6c", -0.1D, Operation.MULTIPLY_TOTAL);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         MobEffectInstance current = entity.getEffect(this);
         if (current != null && current.isVisible()) {
            entity.addEffect(new MobEffectInstance(this, current.getDuration(), current.getAmplifier(), current.isAmbient(), false, current.showIcon()));
         }

         try {
            ResourceKey<DamageType> damageTypeKey = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "ei_eternal_flame_damage"));
            DamageSource source = new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageTypeKey));
            entity.hurt(source, 1.0F);
         } catch (Exception var6) {
            System.out.println("Error aplicando daño: " + var6.getMessage());
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      int j = 40 >> amplifier;
      if (j > 0) {
         return duration % j == 0;
      } else {
         return true;
      }
   }

   @SubscribeEvent
   public static void onEffectAdded(MobEffectEvent.Added event) {
      MobEffectInstance inst = event.getEffectInstance();
      if (inst != null && inst.getEffect() instanceof EternalFlameMobEffect && inst.isVisible()) {
         inst.update(new MobEffectInstance(inst.getEffect(), inst.getDuration(), inst.getAmplifier(), inst.isAmbient(), false, inst.showIcon()));
      }

   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }
}
