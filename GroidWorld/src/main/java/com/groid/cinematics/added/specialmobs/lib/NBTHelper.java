package com.groid.cinematics.added.specialmobs.lib;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** GROID: the few of Crust's NBTHelper methods Special Mobs uses (Crust is not a dependency). */
public final class NBTHelper {
   private NBTHelper() {}

   public static boolean containsCompound(CompoundTag tag, String name) {
      return tag.contains(name, Tag.TAG_COMPOUND);
   }

   public static boolean containsString(CompoundTag tag, String name) {
      return tag.contains(name, Tag.TAG_STRING);
   }

   public static boolean containsNumber(CompoundTag tag, String name) {
      return tag.contains(name, Tag.TAG_ANY_NUMERIC);
   }

   public static boolean containsList(CompoundTag tag, String name) {
      return tag.contains(name, Tag.TAG_LIST);
   }

   public static CompoundTag getOrCreateCompound(CompoundTag tag, String name) {
      if (!containsCompound(tag, name)) tag.put(name, new CompoundTag());
      return tag.getCompound(name);
   }

   public static List<String> getStringList(CompoundTag tag, String name) {
      List<String> out = new ArrayList<>();
      if (tag.get(name) instanceof ListTag list && list.getElementType() == Tag.TAG_STRING) {
         for (Tag entry : list) out.add(entry.getAsString());
      }
      return out;
   }
}
