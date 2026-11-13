package com.groid.cinematics.added.legend.entity.fx;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class FxCleanup {
   public static final String TAG = "legendarybosses.fx";

   public static ListTag tagList() {
      ListTag tags = new ListTag();
      tags.add(StringTag.valueOf("legendarybosses.fx"));
      return tags;
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && event.getEntity().getTags().contains("legendarybosses.fx")) {
         event.setCanceled(true);
      }

   }

   private FxCleanup() {
   }
}
