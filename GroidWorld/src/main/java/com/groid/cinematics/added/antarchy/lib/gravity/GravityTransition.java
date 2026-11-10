package com.groid.cinematics.added.antarchy.lib.gravity;

public record GravityTransition(int durationTicks) {
   public static final GravityTransition INSTANT = new GravityTransition(0);

   public GravityTransition {
      durationTicks = Math.max(0, durationTicks);
   }
}
