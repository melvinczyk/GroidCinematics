package com.groid.cinematics.added.monsterexpansion.effect;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.StunFlagPacket;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;

public class StunnedEffect extends MobEffect {
   private static final String SPEED_MODIFIER_UUID = "7107DE5E-7CE8-4030-940E-514C1F160890";

   public StunnedEffect(MobEffectCategory category, int color) {
      super(category, color);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -1.0D, Operation.MULTIPLY_TOTAL);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide()) {
         if (entity.isUsingItem()) {
            entity.stopUsingItem();
         }

         entity.setSprinting(false);
         boolean hasSpawnedParticles = entity.getPersistentData().getBoolean("StunParticlesActive");
         MobEffectInstance instance = entity.getEffect((MobEffect)ModEffects.STUNNED.get());
         int duration = instance != null ? instance.getDuration() : 0;
         if (!hasSpawnedParticles && duration > 0) {
            this.spawnDizzyParticles(entity, duration);
            ModNetwork.sendToClientsTracking(new StunFlagPacket(entity.getId(), true), entity);
            if (entity instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)entity;
               ModNetwork.sendToPlayer(new StunFlagPacket(entity.getId(), true), player);
            }

            entity.getPersistentData().putBoolean("StunParticlesActive", true);
         }

         if (duration <= 1) {
            entity.getPersistentData().putBoolean("StunParticlesActive", false);
         }
      }

   }

   private void spawnDizzyParticles(LivingEntity entity, int duration) {
      for(int i = 0; i < 3; ++i) {
         double angleOffset = (double)i * 2.0943951023931953D;
         Vec3 encodedData = new Vec3((double)entity.getId(), angleOffset, (double)duration);
         GenericParticlePacket packet = new GenericParticlePacket((ParticleOptions)ModParticles.STUN_STAR.get(), entity.position(), encodedData, false);
         ModNetwork.sendToClientsTracking(packet, entity);
         if (entity instanceof ServerPlayer player) {
            ModNetwork.sendToPlayer(packet, player);
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
