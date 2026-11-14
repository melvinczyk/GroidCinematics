package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.LegendRules;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class DreadDisarm {
   public static final int RETURN_TICKS = 120;
   private static final List<DreadDisarm.Pending> PENDING = new ArrayList();

   public static boolean canDisarm(ServerPlayer player) {
      ItemStack held = player.getMainHandItem();
      return LegendRules.NAEUS_DISARMS.get() && !held.isEmpty() && held.getMaxStackSize() == 1 && player.isAlive() && !player.isCreative() && !player.isSpectator();
   }

   public static boolean disarm(ServerPlayer player, LivingEntity by) {
      if (!canDisarm(player)) {
         return false;
      } else {
         ServerLevel level = player.serverLevel();
         ItemStack stack = player.getMainHandItem();
         int slot = player.getInventory().selected;
         player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         Vec3 away = player.position().subtract(by.position());
         away = new Vec3(away.x, 0.0D, away.z);
         away = away.lengthSqr() < 1.0E-4D ? player.getLookAngle().scale(-1.0D) : away.normalize();
         Vec3 side = (new Vec3(-away.z, 0.0D, away.x)).scale((level.random.nextDouble() - 0.5D) * 0.6D);
         ItemEntity item = new ItemEntity(level, player.getX(), player.getEyeY() - 0.3D, player.getZ(), stack.copy());
         item.setDeltaMovement(away.x * 0.35D + side.x, 0.5D, away.z * 0.35D + side.z);
         item.setPickUpDelay(15);
         item.setTarget(player.getUUID());
         item.setInvulnerable(true);
         item.setGlowingTag(true);
         item.setUnlimitedLifetime();
         level.addFreshEntity(item);
         PENDING.add(new DreadDisarm.Pending(item, player.getUUID(), slot, stack.copy(), level.getGameTime() + 120L));
         level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getEyeY() - 0.3D, player.getZ(), 12, 0.2D, 0.2D, 0.2D, 0.3D);
         level.playSound((Player)null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.6F, 1.6F);
         level.playSound((Player)null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5F, 2.0F);
         player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.disarmed", new Object[]{6}).withStyle(ChatFormatting.LIGHT_PURPLE), true);
         return true;
      }
   }

   @SubscribeEvent
   public static void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.END && !PENDING.isEmpty()) {
         MinecraftServer server = event.getServer();
         Iterator<DreadDisarm.Pending> iterator = PENDING.iterator();

         while(iterator.hasNext()) {
            DreadDisarm.Pending pending = (DreadDisarm.Pending)iterator.next();
            ItemEntity item = pending.item();
            if (item.isRemoved()) {
               Entity.RemovalReason reason = item.getRemovalReason();
               if (reason == RemovalReason.KILLED || item.getY() < (double)item.level().getMinBuildHeight()) {
                  ServerPlayer owner = server.getPlayerList().getPlayer(pending.owner());
                  if (owner == null) {
                     continue;
                  }

                  giveBack(owner, pending.copy(), pending.slot());
               }

               iterator.remove();
            } else if (item.level().getGameTime() >= pending.returnAt()) {
               ServerPlayer owner = server.getPlayerList().getPlayer(pending.owner());
               if (owner == null) {
                  iterator.remove();
               } else if (owner.isAlive()) {
                  ItemStack stack = item.getItem().copy();
                  item.discard();
                  giveBack(owner, stack, pending.slot());
                  iterator.remove();
               }
            }
         }

      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      Player var2 = event.getEntity();
      if (var2 instanceof ServerPlayer player) {
         returnAllOf(player);
      }

   }

   @SubscribeEvent
   public static void onServerStopping(ServerStoppingEvent event) {
      for(ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
         returnAllOf(player);
      }

      PENDING.clear();
   }

   private static void returnAllOf(ServerPlayer player) {
      Iterator<DreadDisarm.Pending> iterator = PENDING.iterator();

      while(iterator.hasNext()) {
         DreadDisarm.Pending pending = (DreadDisarm.Pending)iterator.next();
         if (pending.owner().equals(player.getUUID())) {
            if (!pending.item().isRemoved()) {
               ItemStack stack = pending.item().getItem().copy();
               pending.item().discard();
               giveBack(player, stack, pending.slot());
            }

            iterator.remove();
         }
      }

   }

   private static void giveBack(ServerPlayer player, ItemStack stack, int slot) {
      if (!stack.isEmpty()) {
         if (player.getInventory().getItem(slot).isEmpty()) {
            player.getInventory().setItem(slot, stack);
         } else if (!player.getInventory().add(stack)) {
            ItemEntity item = player.drop(stack, false);
            if (item != null) {
               item.setTarget(player.getUUID());
               item.setNoPickUpDelay();
            }
         }

         ServerLevel level = player.serverLevel();
         level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D, player.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.02D);
         level.playSound((Player)null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 0.8F);
         player.displayClientMessage(Component.translatable("message.legendarybosses.naeus.rearmed").withStyle(ChatFormatting.GRAY), true);
      }
   }

   private DreadDisarm() {
   }

   private static record Pending(ItemEntity item, UUID owner, int slot, ItemStack copy, long returnAt) {
   }
}
