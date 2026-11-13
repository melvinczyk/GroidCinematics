package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.network.FlightLockPacket;
import com.groid.cinematics.added.legend.LbNet;
import com.groid.cinematics.added.legend.LbEffects;
import com.groid.cinematics.added.legend.util.AvaritiaCompat;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class FlightLockHandler {
   private static final int LOCK_LINGER_TICKS = 100;
   private static final int CLIENT_LOCK_TICKS = 40;
   private static final int RESYNC_INTERVAL = 10;
   private static final int DISPLACED_GRACE_TICKS = 20;
   private static final double PULL_PER_TICK = 0.6D;
   private static final double TERMINAL_PULL = -2.0D;
   private static final Map<ServerPlayer, FlightLockHandler.ServerLock> SERVER_LOCKS = new WeakHashMap();
   private static final Map<LivingEntity, FlightLockHandler.Hover> SERVER_HOVER = new WeakHashMap();
   private static final Map<LivingEntity, FlightLockHandler.Hover> CLIENT_HOVER = new WeakHashMap();
   private static final Map<LivingEntity, Vec3> SERVER_BEFORE_BOOST = new WeakHashMap();
   private static final Map<LivingEntity, Vec3> CLIENT_BEFORE_BOOST = new WeakHashMap();
   private static final Map<ServerPlayer, FlightLockHandler.AfterTick> AFTER_TICK = new WeakHashMap();
   private static int clientLockTicks;
   private static boolean clientDisplaced;

   public static void lockFlight(ServerPlayer player, boolean displaced) {
      int now = player.server.getTickCount();
      FlightLockHandler.ServerLock lock = (FlightLockHandler.ServerLock)SERVER_LOCKS.computeIfAbsent(player, (p) -> new FlightLockHandler.ServerLock());
      lock.lockedUntil = now + 100;
      if (displaced) {
         lock.displacedUntil = now + 20;
      }

   }

   public static void release(ServerPlayer player) {
      FlightLockHandler.ServerLock lock = (FlightLockHandler.ServerLock)SERVER_LOCKS.get(player);
      if (lock != null) {
         lock.lockedUntil = -1;
      }

   }

   public static void applyClientLock(int ticks, boolean displaced) {
      clientLockTicks = ticks;
      clientDisplaced = displaced;
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void beforeSpeedBoosts(LivingEvent.LivingTickEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof Player player) {
         if (isLocked(player) && AvaritiaCompat.isWearingInfinityBoots(player)) {
            (player.level().isClientSide ? CLIENT_BEFORE_BOOST : SERVER_BEFORE_BOOST).put(player, player.getDeltaMovement());
         }
      }

   }

   @SubscribeEvent
   public static void afterPlayerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         Player var2 = event.player;
         if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            notePlayerMotion(player);
         }
      }

   }

   @SubscribeEvent
   public static void beforeServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.START) {
         undoElytraBoosts();
      }

   }

   private static void notePlayerMotion(ServerPlayer player) {
      if (isLocked(player) && AvaritiaCompat.isWearingInfinityElytra(player)) {
         AFTER_TICK.put(player, new FlightLockHandler.AfterTick(player.getDeltaMovement(), player.hurtMarked));
      } else {
         AFTER_TICK.remove(player);
      }

   }

   private static void undoElytraBoosts() {
      AFTER_TICK.forEach((player, after) -> {
         if (player.isFallFlying() || !player.getDeltaMovement().equals(after.motion)) {
            player.setDeltaMovement(after.motion);
            player.hurtMarked = after.marked;
            if (player.isFallFlying()) {
               player.stopFallFlying();
            }
         }

      });
   }

   private static boolean isLocked(Player player) {
      if (!player.isCreative() && !player.isSpectator()) {
         if (player.hasEffect((MobEffect)LbEffects.GROUNDED.get())) {
            return true;
         } else if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            FlightLockHandler.ServerLock lock = (FlightLockHandler.ServerLock)SERVER_LOCKS.get(serverPlayer);
            return lock != null && serverPlayer.server.getTickCount() <= lock.lockedUntil;
         } else {
            return player.level().isClientSide && player.isLocalPlayer() && clientLockTicks > 0;
         }
      } else {
         return false;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onLivingTick(LivingEvent.LivingTickEvent event) {
      LivingEntity entity = event.getEntity();
      boolean clientSide = entity.level().isClientSide;
      Vec3 beforeBoost = (Vec3)(clientSide ? CLIENT_BEFORE_BOOST : SERVER_BEFORE_BOOST).remove(entity);
      boolean locked;
      boolean displaced;
      if (entity instanceof ServerPlayer serverPlayer) {
         FlightLockHandler.ServerLock lock = syncServerLock(serverPlayer);
         locked = lock != null;
         displaced = locked && serverPlayer.server.getTickCount() <= lock.displacedUntil;
      } else if (clientSide) {
         if (!(entity instanceof Player)) {
            return;
         }

         Player localPlayer = (Player)entity;
         if (!localPlayer.isLocalPlayer()) {
            return;
         }

         if (clientLockTicks > 0) {
            --clientLockTicks;
         }

         locked = clientLockTicks > 0;
         displaced = clientDisplaced;
      } else {
         locked = false;
         displaced = false;
      }

      Map<LivingEntity, FlightLockHandler.Hover> hovers = clientSide ? CLIENT_HOVER : SERVER_HOVER;
      if (locked || entity.hasEffect((MobEffect)LbEffects.GROUNDED.get())) {
         label133: {
            if (entity instanceof Player) {
               Player p = (Player)entity;
               if (p.isCreative() || p.isSpectator()) {
                  break label133;
               }
            }

            if (entity instanceof Player) {
               Player player = (Player)entity;
               Abilities abilities = player.getAbilities();
               if (abilities.flying || abilities.mayfly) {
                  abilities.flying = false;
                  abilities.mayfly = false;
                  if (!clientSide) {
                     player.onUpdateAbilities();
                  }
               }

               if (player.isFallFlying()) {
                  player.stopFallFlying();
               }

               if (beforeBoost != null) {
                  player.setDeltaMovement(beforeBoost.x, player.getDeltaMovement().y, beforeBoost.z);
               }

               Vec3 bootsPush = AvaritiaCompat.avaritiaNeoBootsPush(player);
               if (bootsPush != null) {
                  player.setDeltaMovement(player.getDeltaMovement().subtract(bootsPush));
               }
            }

            if (!((FlightLockHandler.Hover)hovers.computeIfAbsent(entity, (e) -> new FlightLockHandler.Hover())).update(entity, displaced)) {
               return;
            }

            if (clientSide || !(entity instanceof Player)) {
               Vec3 motion = entity.getDeltaMovement();
               entity.setDeltaMovement(motion.x, Math.max(motion.y - 0.6D, -2.0D), motion.z);
               entity.hurtMarked = !clientSide;
            }

            entity.fallDistance = 0.0F;
            return;
         }
      }

      hovers.remove(entity);
   }

   private static FlightLockHandler.ServerLock syncServerLock(ServerPlayer player) {
      FlightLockHandler.ServerLock lock = (FlightLockHandler.ServerLock)SERVER_LOCKS.get(player);
      if (lock == null) {
         return null;
      } else {
         int now = player.server.getTickCount();
         if (now <= lock.lockedUntil && !player.isCreative() && !player.isSpectator()) {
            boolean displaced = now <= lock.displacedUntil;
            if (!lock.synced || displaced != lock.syncedDisplaced || now - lock.syncedAt >= 10) {
               LbNet.sendTo(player, new FlightLockPacket(40, displaced));
               lock.synced = true;
               lock.syncedDisplaced = displaced;
               lock.syncedAt = now;
            }

            return lock;
         } else {
            SERVER_LOCKS.remove(player);
            if (lock.synced) {
               LbNet.sendTo(player, new FlightLockPacket(0, false));
            }

            player.removeEffect((MobEffect)LbEffects.GROUNDED.get());
            return null;
         }
      }
   }

   private FlightLockHandler() {
   }

   private static record AfterTick(Vec3 motion, boolean marked) {
   }

   private static final class Hover {
      private static final double DRAG = 0.98D;
      private static final double LIFT_CAP_PER_TICK = 0.1D;
      private static final double LIFT_DECAY_PER_TICK = 0.01D;
      private static final double LIFT_LIMIT = 1.0D;
      private double lastY = Double.NaN;
      private double lastDy;
      private int airTicks;
      private double lift;
      private boolean caught;

      boolean update(LivingEntity entity, boolean displaced) {
         double y = entity.getY();
         double dy = Double.isNaN(this.lastY) ? 0.0D : y - this.lastY;
         double previousDy = this.lastDy;
         this.lastY = y;
         this.lastDy = dy;
         if (displaced) {
            this.airTicks = 0;
            this.lift = 0.0D;
            this.caught = false;
            return false;
         } else if (isSupported(entity)) {
            this.airTicks = 0;
            this.caught = false;
            this.lift = Math.max(0.0D, Math.min(this.lift, 0.5D) - 0.01D);
            return false;
         } else if (this.caught) {
            return true;
         } else if (++this.airTicks < 2) {
            return false;
         } else {
            double gravity = entity.getAttributeValue((Attribute)ForgeMod.ENTITY_GRAVITY.get());
            double unexplained = dy - (previousDy - gravity) * 0.98D;
            this.lift = Math.max(0.0D, this.lift - 0.01D);
            if (unexplained > 0.0D && !inSlowingBlock(entity)) {
               this.lift += Math.min(unexplained, 0.1D);
            }

            this.caught = this.lift >= 1.0D;
            return this.caught;
         }
      }

      private static boolean isSupported(LivingEntity entity) {
         return entity.onGround() || entity.isInWater() || entity.isInLava() || entity.onClimbable() || entity.isPassenger() || entity.isInPowderSnow || entity.hasEffect(MobEffects.LEVITATION);
      }

      private static boolean inSlowingBlock(LivingEntity entity) {
         return entity.level().getBlockStatesIfLoaded(entity.getBoundingBox().inflate(0.1D)).anyMatch((state) -> state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.HONEY_BLOCK));
      }
   }

   private static final class ServerLock {
      private int lockedUntil;
      private int displacedUntil = -1;
      private boolean synced;
      private boolean syncedDisplaced;
      private int syncedAt;
   }
}
