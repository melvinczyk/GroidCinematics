package com.groid.cinematics.added.legend.client;

import com.groid.cinematics.added.legend.entity.boss.HerobrineEntity;
import com.groid.cinematics.added.legend.event.EqualityHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics",
   value = {Dist.CLIENT}
)
public final class EqualityClient {
   private static final List<Vec3> ACTIVE = new ArrayList();
   private static final Map<Player, EqualityClient.Swap> SWAPPED = new IdentityHashMap();

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      restoreAll();
      if (event.phase == Phase.END) {
         ACTIVE.clear();
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            for(Entity entity : mc.level.entitiesForRendering()) {
               if (entity instanceof HerobrineEntity) {
                  HerobrineEntity herobrine = (HerobrineEntity)entity;
                  if (herobrine.isAlive() && herobrine.isEqualityActive()) {
                     ACTIVE.add(herobrine.position());
                  }
               }
            }

         }
      }
   }

   @SubscribeEvent
   public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
      restoreAll();
      ACTIVE.clear();
   }

   private static boolean isEqualized(Player player) {
      if (!ACTIVE.isEmpty() && !player.isCreative() && !player.isSpectator()) {
         double range = 64.0D;

         for(Vec3 center : ACTIVE) {
            double dx = player.getX() - center.x;
            double dz = player.getZ() - center.z;
            if (dx * dx + dz * dz <= range * range) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
      Player player = event.getEntity();
      if (!event.isCanceled() && !SWAPPED.containsKey(player) && isEqualized(player)) {
         Inventory inventory = player.getInventory();
         ItemStack[] armor = new ItemStack[inventory.armor.size()];

         for(int i = 0; i < armor.length; ++i) {
            armor[i] = (ItemStack)inventory.armor.get(i);
            inventory.armor.set(i, i < EqualityHandler.KIT_ARMOR.length ? new ItemStack(EqualityHandler.KIT_ARMOR[i]) : ItemStack.EMPTY);
         }

         int selected = inventory.selected;
         ItemStack held = null;
         if (showsSword(player)) {
            held = (ItemStack)inventory.items.get(selected);
            inventory.items.set(selected, new ItemStack(EqualityHandler.KIT_SWORD));
         }

         SWAPPED.put(player, new EqualityClient.Swap(armor, selected, held));
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
      restore(event.getEntity());
   }

   private static void restore(Player player) {
      EqualityClient.Swap swap = (EqualityClient.Swap)SWAPPED.remove(player);
      if (swap != null) {
         Inventory inventory = player.getInventory();

         for(int i = 0; i < swap.armor.length && i < inventory.armor.size(); ++i) {
            inventory.armor.set(i, swap.armor[i]);
         }

         if (swap.held != null) {
            inventory.items.set(swap.selected, swap.held);
         }

      }
   }

   private static boolean showsSword(Player player) {
      if (player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
         return false;
      } else {
         ItemStack held = player.getMainHandItem();
         return held.isEmpty() || isWeapon(held);
      }
   }

   private static boolean isWeapon(ItemStack stack) {
      return stack.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE);
   }

   private static void restoreAll() {
      for(Player player : new ArrayList<Player>(SWAPPED.keySet())) {
         restore(player);
      }

   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onRenderHand(RenderHandEvent event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (!event.isCanceled() && event.getHand() == InteractionHand.MAIN_HAND && player != null && !player.isScoping() && isEqualized(player) && showsSword(player)) {
         event.setCanceled(true);
         boolean right = player.getMainArm() == HumanoidArm.RIGHT;
         int side = right ? 1 : -1;
         float swing = event.getSwingProgress();
         float swingRoot = Mth.sqrt(swing);
         PoseStack pose = event.getPoseStack();
         pose.pushPose();
         pose.translate((float)side * -0.4F * Mth.sin(swingRoot * (float)Math.PI), 0.2F * Mth.sin(swingRoot * (float)Math.PI * 2.0F), -0.2F * Mth.sin(swing * (float)Math.PI));
         pose.translate((float)side * 0.56F, -0.52F + event.getEquipProgress() * -0.6F, -0.72F);
         pose.mulPose(Axis.YP.rotationDegrees((float)side * (45.0F + Mth.sin(swing * swing * (float)Math.PI) * -20.0F)));
         float lift = Mth.sin(swingRoot * (float)Math.PI);
         pose.mulPose(Axis.ZP.rotationDegrees((float)side * lift * -20.0F));
         pose.mulPose(Axis.XP.rotationDegrees(lift * -80.0F));
         pose.mulPose(Axis.YP.rotationDegrees((float)side * -45.0F));
         mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(player, new ItemStack(EqualityHandler.KIT_SWORD), right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !right, pose, event.getMultiBufferSource(), event.getPackedLight());
         pose.popPose();
      }
   }

   private EqualityClient() {
   }

   private static record Swap(ItemStack[] armor, int selected, ItemStack held) {
   }
}
