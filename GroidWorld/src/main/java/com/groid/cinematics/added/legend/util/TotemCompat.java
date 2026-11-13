package com.groid.cinematics.added.legend.util;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

public final class TotemCompat {
   private static final String AMELET = "amelet";
   private static Method getCuriosInventory;
   private static Method getEquippedCurios;
   private static boolean curiosResolved;

   public static int countTotems(Player player) {
      int count = 0;

      for(IItemHandler handler : totemHolders(player)) {
         for(int i = 0; i < handler.getSlots(); ++i) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
               count += stack.getCount();
            }
         }
      }

      Inventory inventory = player.getInventory();

      for(int i = 0; i < inventory.getContainerSize(); ++i) {
         if (inventory.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
            count += inventory.getItem(i).getCount();
         }
      }

      return count;
   }

   public static ItemStack consumeTotem(Player player) {
      for(InteractionHand hand : InteractionHand.values()) {
         ItemStack stack = player.getItemInHand(hand);
         if (stack.is(Items.TOTEM_OF_UNDYING)) {
            ItemStack spent = stack.copyWithCount(1);
            stack.shrink(1);
            return spent;
         }
      }

      Inventory inventory = player.getInventory();

      for(int i = 0; i < inventory.getContainerSize(); ++i) {
         ItemStack stack = inventory.getItem(i);
         if (stack.is(Items.TOTEM_OF_UNDYING)) {
            ItemStack spent = stack.copyWithCount(1);
            stack.shrink(1);
            return spent;
         }
      }

      for(IItemHandler handler : totemHolders(player)) {
         for(int i = 0; i < handler.getSlots(); ++i) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
               ItemStack spent = stack.copyWithCount(1);
               if (handler instanceof IItemHandlerModifiable) {
                  IItemHandlerModifiable modifiable = (IItemHandlerModifiable)handler;
                  modifiable.setStackInSlot(i, stack.copyWithCount(stack.getCount() - 1));
                  return spent;
               }

               if (!handler.extractItem(i, 1, false).isEmpty()) {
                  return spent;
               }
            }
         }
      }

      return ItemStack.EMPTY;
   }

   private static List<IItemHandler> totemHolders(Player player) {
      List<IItemHandler> holders = new ArrayList();
      IItemHandlerModifiable curios = curios(player);
      if (curios != null) {
         holders.add(curios);
      }

      if (ModList.get().isLoaded("amelet")) {
         Inventory inventory = player.getInventory();

         for(int i = 0; i < inventory.getContainerSize(); ++i) {
            addContainer(inventory.getItem(i), holders);
         }

         if (curios != null) {
            for(int i = 0; i < curios.getSlots(); ++i) {
               addContainer(curios.getStackInSlot(i), holders);
            }
         }
      }

      return holders;
   }

   private static void addContainer(ItemStack stack, List<IItemHandler> holders) {
      if (!stack.isEmpty()) {
         ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
         if (id != null && "amelet".equals(id.getNamespace())) {
            stack.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().ifPresent((handler) -> {
               if (!holders.contains(handler)) {
                  holders.add(handler);
               }

            });
         }
      }
   }

   private static IItemHandlerModifiable curios(LivingEntity entity) {
      if (!curiosResolved) {
         curiosResolved = true;
         if (ModList.get().isLoaded("curios")) {
            try {
               Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
               getCuriosInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
               getEquippedCurios = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("getEquippedCurios");
            } catch (LinkageError | ReflectiveOperationException e5) {
               getCuriosInventory = null;
            }
         }
      }

      if (getCuriosInventory == null) {
         return null;
      } else {
         try {
            Object result = getCuriosInventory.invoke((Object)null, entity);
            if (result instanceof LazyOptional) {
               LazyOptional<?> lazy = (LazyOptional)result;
               result = lazy.resolve().orElse(null);
            } else if (result instanceof Optional) {
               Optional<?> optional = (Optional)result;
               result = optional.orElse(null);
            }

            if (result == null) {
               return null;
            } else {
               Object var8 = getEquippedCurios.invoke(result);
               IItemHandlerModifiable var10000;
               if (var8 instanceof IItemHandlerModifiable) {
                  IItemHandlerModifiable handler = (IItemHandlerModifiable)var8;
                  var10000 = handler;
               } else {
                  var10000 = null;
               }

               return var10000;
            }
         } catch (RuntimeException | ReflectiveOperationException e4) {
            return null;
         }
      }
   }

   private TotemCompat() {
   }
}
