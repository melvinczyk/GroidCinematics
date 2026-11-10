package com.groid.cinematics.added.antarchy.glimmerecho;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** GROID: the original's glimmer-variant interface; nothing is a glimmer echo here (GlimmerEchoes). */
public interface GlimmerEcho {
   boolean isGlimmerEcho();

   void setGlimmerEcho(boolean var1);

   default float glimmerEchoDamageMultiplier() {
      return 1.0F;
   }

   default void setGlimmerEchoOwner(@Nullable UUID owner) {
   }

   default void onGlimmerSummoned(ServerLevel level, GlimmerSite.Match site, ServerPlayer summoner) {
   }
}
