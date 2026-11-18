package com.groid.cinematics.added.specialmobs.event;

import java.util.HashMap;
import java.util.UUID;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.server.ServerLifecycleHooks;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public class PlayerVelocityWatcher {
   private static final HashMap<UUID, PlayerVelocityWatcher.Entry> TRACKER = new HashMap();
   private static int cleanupCounter;

   public static PlayerVelocityWatcher.Entry get(Player player) {
      PlayerVelocityWatcher.Entry trackerEntry = (PlayerVelocityWatcher.Entry)TRACKER.get(player.getUUID());
      if (trackerEntry == null) {
         trackerEntry = new PlayerVelocityWatcher.Entry(player.position());
         TRACKER.put(player.getUUID(), trackerEntry);
      }

      return trackerEntry;
   }

   public static Vec3 getVelocity(Entity entity) {
      Vec3 var10000;
      if (entity instanceof Player player) {
         var10000 = get(player).velocity();
      } else {
         var10000 = entity.getDeltaMovement();
      }

      return var10000;
   }

   @SubscribeEvent
   protected static void onPlayerTick(TickEvent.PlayerTickEvent event) {
      if (event.side.isServer() && event.phase == Phase.END) {
         PlayerVelocityWatcher.Entry trackerEntry = get(event.player);
         trackerEntry.update(event.player.position());
      }

   }

   @SubscribeEvent
   protected static void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.END && ++cleanupCounter >= 69420) {
         cleanupCounter = 0;
         PlayerList onlinePlayers = ServerLifecycleHooks.getCurrentServer().getPlayerList();
         TRACKER.keySet().removeIf((uuid) -> onlinePlayers.getPlayer(uuid) == null);
      }

   }

   @SubscribeEvent
   protected static void onServerStopping(ServerStoppingEvent event) {
      cleanupCounter = 0;
      TRACKER.clear();
   }

   public static class Entry {
      public double xPrev;
      public double yPrev;
      public double zPrev;
      public double x;
      public double y;
      public double z;

      private Entry(Vec3 pos) {
         this.reset(pos);
      }

      public double dX() {
         return this.x - this.xPrev;
      }

      public double dY() {
         return this.y - this.yPrev;
      }

      public double dZ() {
         return this.z - this.zPrev;
      }

      public Vec3 velocity() {
         return new Vec3(this.dX(), this.dY(), this.dZ());
      }

      public boolean isMoving() {
         return Math.abs(this.dX()) > 1.0E-4D || Math.abs(this.dZ()) > 1.0E-4D || Math.abs(this.dY()) > 1.0E-4D;
      }

      public void reset(Vec3 pos) {
         this.xPrev = this.x = pos.x;
         this.yPrev = this.y = pos.y;
         this.zPrev = this.z = pos.z;
      }

      private void update(Vec3 pos) {
         this.xPrev = this.x;
         this.yPrev = this.y;
         this.zPrev = this.z;
         this.x = pos.x;
         this.y = pos.y;
         this.z = pos.z;
      }
   }
}
