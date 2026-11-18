package com.groid.cinematics.added.specialmobs;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * GROID: what the ported code kept of Special Mobs' mod class: the asset namespace (textures, model layers and sound files stay under
 * assets/specialmobs/), the log, and id helpers. Registry ids are ours: {@link #id} (groidcinematics:sm_&lt;name&gt;).
 */
public final class SpecialMobs {
   public static final String MOD_ID = "specialmobs";
   public static final Logger LOG = LogManager.getLogger("groidcinematics/specialmobs");

   private SpecialMobs() {}

   /** An asset location in the original namespace (specialmobs:textures/...). */
   public static ResourceLocation rl(String path) {
      return new ResourceLocation(MOD_ID, path);
   }

   /** A registry id of ours: groidcinematics:sm_&lt;name&gt;. */
   public static ResourceLocation id(String name) {
      return new ResourceLocation("groidcinematics", "sm_" + name);
   }

   public static String toString(@Nullable ResourceLocation res) {
      return res == null ? "null" : res.toString();
   }
}
