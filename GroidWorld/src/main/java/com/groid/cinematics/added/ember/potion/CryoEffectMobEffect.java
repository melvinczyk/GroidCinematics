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
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "ember_and_icicle",
   bus = Bus.FORGE
)
public class CryoEffectMobEffect extends MobEffect {
   public CryoEffectMobEffect() {
      super(MobEffectCategory.NEUTRAL, -3342337);
      this.addAttributeModifier((Attribute)EiAttributes.CCRESISTANCE.get(), "fc4e5b69-e462-39d8-b14c-0605fb3effec", -0.1D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier(Attributes.FLYING_SPEED, "55629f0c-7c57-3c0d-9e71-27f4703ece1e", -0.15D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, "f5438b48-eb0c-3dc1-881a-81bf45e9edbb", -0.15D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "039f7c7f-9d62-3603-8ae5-4e11ea1b0a5a", -0.2D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier(Attributes.ARMOR, "dc446845-136b-3868-88f5-a472009b9fc2", -0.02D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier((Attribute)ForgeMod.SWIM_SPEED.get(), "f6676439-0f8c-3e7b-a9bb-0e77ecf92a23", -0.15D, Operation.MULTIPLY_TOTAL);
      this.addAttributeModifier((Attribute)ForgeMod.ENTITY_GRAVITY.get(), "2f0fb8c7-b219-38e8-af98-93036921d2d2", -0.05D, Operation.MULTIPLY_TOTAL);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         MobEffectInstance current = entity.getEffect(this);
         if (current != null && current.isVisible()) {
            entity.addEffect(new MobEffectInstance(this, current.getDuration(), current.getAmplifier(), current.isAmbient(), false, current.showIcon()));
         }

         try {
            ResourceKey<DamageType> damageTypeKey = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "ei_cryo_damage"));
            DamageSource source = new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(damageTypeKey));
            entity.hurt(source, 1.0F);
         } catch (Exception var6) {
            System.out.println("Error aplicando daño cryo: " + var6.getMessage());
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
      if (inst != null && inst.getEffect() instanceof CryoEffectMobEffect && inst.isVisible()) {
         inst.update(new MobEffectInstance(inst.getEffect(), inst.getDuration(), inst.getAmplifier(), inst.isAmbient(), false, inst.showIcon()));
      }

   }

   public List<ItemStack> getCurativeItems() {
      ArrayList<ItemStack> cures = new ArrayList();
      cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
      return cures;
   }
}
