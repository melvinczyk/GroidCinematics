package com.groid.cinematics.added.slopstrocity.events.common;

import com.groid.cinematics.added.slopstrocity.content.entity.misc.SlopstrocityGoop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public class SlopstrocityCommonMiscEvents {
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity targetLivingEntity;
        Level curLevel;
        Entity targetEntity = event.getEntity();
        if (targetEntity instanceof LivingEntity && !(curLevel = (targetLivingEntity = (LivingEntity)targetEntity).level()).isClientSide() && targetLivingEntity.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED)) {
                        AttributeInstance movementSpeedAttrInst;
            if (curLevel.getEntities((Entity)targetLivingEntity, targetLivingEntity.getBoundingBox()).stream().noneMatch(e -> e instanceof SlopstrocityGoop) && (movementSpeedAttrInst = targetLivingEntity.getAttributes().getInstance(Attributes.MOVEMENT_SPEED)).hasModifier(SlopstrocityGoop.GOOP_MOVEMENT_SLOWDOWN)) {
                movementSpeedAttrInst.removeModifier(SlopstrocityGoop.GOOP_MOVEMENT_SLOWDOWN);
            }
        }
    }
}

