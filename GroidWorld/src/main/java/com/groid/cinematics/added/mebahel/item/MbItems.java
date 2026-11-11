package com.groid.cinematics.added.mebahel.item;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import net.minecraft.world.item.Item;

/** GROID: the arrows the Mebahel archers loose (what a picked-up arrow gives). The mods' other items are not ported. */
public final class MbItems {
   public static Item DWARVEN_ARROW;
   public static Item EBONY_ARROW;

   private MbItems() {
   }

   public static void register(MebahelBoot.Reg<Item> r) {
      DWARVEN_ARROW = r.add("dwarven_arrow", new Item(new Item.Properties()));
      EBONY_ARROW = r.add("ebony_arrow", new Item(new Item.Properties()));
   }
}
