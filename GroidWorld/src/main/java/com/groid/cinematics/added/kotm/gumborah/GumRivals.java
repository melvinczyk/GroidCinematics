package com.groid.cinematics.added.kotm.gumborah;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.registries.ForgeRegistries;

public final class GumRivals {
   public static final float TAKEN = 0.25F;
   public static final float DEALT = 3.0F;

   private GumRivals() {
   }

   static Entity owner(Entity var0) {
      if (var0 instanceof PartEntity var1) {
         if (var1.getParent() != null) {
            return var1.getParent();
         }
      }

      return var0;
   }

   public static boolean rival(Entity var0) {
      var0 = owner(var0);
      if (var0 == null) {
         return false;
      } else {
         ResourceLocation var1 = ForgeRegistries.ENTITY_TYPES.getKey(var0.getType());
         if (var1 == null) {
            return false;
         } else {
            String var2 = var1.getPath();
            return var2.contains("tremorzilla") || var2.contains("dagonzilla");
         }
      }
   }

   static boolean gum(Entity var0) {
      return owner(var0) instanceof KingGumborahEntity;
   }

}
