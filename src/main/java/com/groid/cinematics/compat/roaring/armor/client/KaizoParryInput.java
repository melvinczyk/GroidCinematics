package com.groid.cinematics.compat.roaring.armor.client;

import com.groid.cinematics.compat.roaring.armor.RoaringArmor;
import com.groid.cinematics.compat.roaring.kaizo.KaizoSync;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Use pressed in the Kaizo Knight's full set asks for a parry. */
public final class KaizoParryInput {
    private static boolean useWasDown;

    private KaizoParryInput() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        boolean down = mc.options.keyUse.isDown();
        boolean pressed = down && !useWasDown;
        useWasDown = down;
        if (!pressed || player == null || mc.screen != null || player.isSpectator() || player.isUsingItem() || !RoaringArmor.hasFullKaizoSet(player)) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!player.getCooldowns().isOnCooldown(chest.getItem())) KaizoSync.CHANNEL.sendToServer(new KaizoSync.ParryRequest());
    }
}
