package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.LbItems;
import com.groid.cinematics.added.legend.util.CreatorKit;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class NullStash {
   private static final String KEY = "groidcinematics:lb_null_stash";

   public static boolean delete(ServerPlayer player, EquipmentSlot slot, int ticks) {
      if (!player.isCreative() && !player.isSpectator()) {
         ItemStack stack = player.getItemBySlot(slot);
         if (!stack.isEmpty() && true) {
            CompoundTag entry = new CompoundTag();
            entry.putString("Slot", slot.getName());
            entry.put("Item", stack.save(new CompoundTag()));
            entry.putLong("Until", player.level().getGameTime() + (long)ticks);
            ListTag list = player.getPersistentData().getList("groidcinematics:lb_null_stash", 10);
            list.add(entry);
            player.getPersistentData().put("groidcinematics:lb_null_stash", list);
            player.setItemSlot(slot, ItemStack.EMPTY);
            ServerLevel level = player.serverLevel();
            double y = player.getY() + (slot == EquipmentSlot.MAINHAND ? 1.1D : (slot == EquipmentSlot.HEAD ? 1.7D : (slot == EquipmentSlot.FEET ? 0.2D : 1.0D)));
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack), player.getX(), y, player.getZ(), 14, 0.25D, 0.25D, 0.25D, 0.08D);
            level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), y, player.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.02D);
            level.playSound((Player)null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 0.5F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         Player var2 = event.player;
         if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            if (player.getPersistentData().contains("groidcinematics:lb_null_stash") && player.tickCount % 2 == 0) {
               restore(player, false);
               return;
            }
         }
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onDeath(LivingDeathEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof ServerPlayer player) {
         restore(player, true);
      }

   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      Player var2 = event.getEntity();
      if (var2 instanceof ServerPlayer player) {
         restore(player, true);
      }

   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      Player var2 = event.getEntity();
      if (var2 instanceof ServerPlayer player) {
         restore(player, true);
      }

   }

   public static void restore(ServerPlayer player, boolean all) {
      ListTag list = player.getPersistentData().getList("groidcinematics:lb_null_stash", 10);
      long now = player.level().getGameTime();
      ListTag keep = new ListTag();
      boolean any = false;

      for(int i = 0; i < list.size(); ++i) {
         CompoundTag entry = list.getCompound(i);
         if (!all && now < entry.getLong("Until")) {
            keep.add(entry);
         } else {
            ItemStack stack = ItemStack.of(entry.getCompound("Item"));
            EquipmentSlot slot = EquipmentSlot.byName(entry.getString("Slot"));
            if (!stack.isEmpty()) {
               any = true;
               if (player.getItemBySlot(slot).isEmpty()) {
                  player.setItemSlot(slot, stack);
               } else if (!player.getInventory().add(stack)) {
                  player.drop(stack, false);
               }
            }
         }
      }

      if (keep.isEmpty()) {
         player.getPersistentData().remove("groidcinematics:lb_null_stash");
      } else {
         player.getPersistentData().put("groidcinematics:lb_null_stash", keep);
      }

      if (any && player.isAlive()) {
         player.serverLevel().playSound((Player)null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 2.0F);
      }

   }

   private NullStash() {
   }
}
