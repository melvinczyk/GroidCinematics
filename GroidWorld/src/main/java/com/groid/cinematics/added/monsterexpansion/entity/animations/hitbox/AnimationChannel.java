package com.groid.cinematics.added.monsterexpansion.entity.animations.hitbox;

public record AnimationChannel(AnimationChannel.Targets target, Keyframe... keyframes) {
   public static enum Interpolations {
      LINEAR,
      CATMULLROM;

      private Interpolations() {
      }
   }

   public static enum Targets {
      POSITION,
      ROTATION,
      SCALE;

      private Targets() {
      }
   }
}
