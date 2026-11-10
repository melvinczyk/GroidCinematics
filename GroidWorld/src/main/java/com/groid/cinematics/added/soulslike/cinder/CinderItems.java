package com.groid.cinematics.added.soulslike.cinder;

import com.mojang.serialization.Dynamic;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class CinderItems {
   private CinderItems() {
   }

   public static ItemStack original(HolderLookup.Provider lookup, String name) {
      try {
         InputStream input = CinderItems.class.getResourceAsStream("/assets/groidcinematics/cinder/item_templates/" + name + ".snbt");

         ItemStack var5;
         try {
            if (input == null) {
               throw new IllegalStateException("Missing original item: " + name);
            }

            CompoundTag old = TagParser.parseTag(new String(input.readAllBytes(), StandardCharsets.UTF_8));
            CompoundTag fixed = (CompoundTag)DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic(NbtOps.INSTANCE, old), 3465, SharedConstants.getCurrentVersion().getDataVersion().getVersion()).getValue();
            var5 = configured(name, ItemStack.of(fixed));
         } catch (Throwable var7) {
            if (input != null) {
               try {
                  input.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (input != null) {
            input.close();
         }

         return var5;
      } catch (Exception var8) {
         throw new IllegalStateException("Cannot load original reward: " + name, var8);
      }
   }

   private static ItemStack configured(String name, ItemStack stack) {
      boolean firelink = name.equals("firelink_greatsword");
      boolean farron = name.equals("farron_greatsword");
      if ((firelink || farron) && CinderConfig.loaded()) {
         stack.getOrCreateTag().remove("AttributeModifiers");
         stack.getOrCreateTag().remove("Unbreakable");
         return stack;
      } else {
         return stack;
      }
   }

   public static void display(HolderLookup.Provider lookup, CreativeModeTab.Output output) {
      output.accept(original(lookup, "sunlight_spear_miracle"));
      output.accept(original(lookup, "spinning_strike_miracle"));
      output.accept(original(lookup, "light_wave_miracle"));
      output.accept(original(lookup, "teleport_miracle"));
   }
}
