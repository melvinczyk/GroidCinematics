package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;

/** What a player wears in Curios slots. Kept apart so nothing loads it unless Curios is installed ({@link WispKnow} checks). */
final class WispCurios {
    private WispCurios() {}

    static List<ItemStack> worn(Player p) {
        List<ItemStack> out = new ArrayList<>();
        CuriosApi.getCuriosInventory(p).ifPresent(h -> {
            var inv = h.getEquippedCurios();
            for (int i = 0; i < inv.getSlots(); i++) if (!inv.getStackInSlot(i).isEmpty()) out.add(inv.getStackInSlot(i));
        });
        return out;
    }
}
