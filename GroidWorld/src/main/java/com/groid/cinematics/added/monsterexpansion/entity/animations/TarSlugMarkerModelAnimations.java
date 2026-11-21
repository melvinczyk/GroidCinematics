package com.groid.cinematics.added.monsterexpansion.entity.animations;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;

public class TarSlugMarkerModelAnimations {
   public static final AnimationDefinition spawn = Builder.withLength(5.0F).addAnimation("root", new AnimationChannel(Targets.SCALE, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.0D, 1.0D, 0.0D), Interpolations.CATMULLROM), new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.2000000476837158D, 1.0D, 1.2000000476837158D), Interpolations.CATMULLROM), new Keyframe(5.0F, KeyframeAnimations.scaleVec(1.2000000476837158D, 1.0D, 1.2000000476837158D), Interpolations.CATMULLROM)})).build();

   public TarSlugMarkerModelAnimations() {
   }
}
