package com.groid.cinematics.trophy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Right-click the air holding a boss trophy to wear it: it goes into Cosmetic Armor Reworked's head slot, so the real helmet stays on, and
 * whatever was there is handed back. Without that mod it goes on the head only when no helmet is worn. How big it is and where it sits is each
 * trophy item model's {@code display.head}. Ported from the pack's trophy_heads.js.
 */
public final class TrophyHeads {
    /** Cosmetic Armor mirrors the armor list: feet, legs, chest, head. */
    private static final int HEAD = 3;
    private static Method stacks;
    private static boolean looked;

    private TrophyHeads() {}

    @SubscribeEvent
    public static void use(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || Trophies.ofItem(e.getItemStack().getItem()) == null) return;
        ItemStack held = e.getItemStack(), worn = held.copyWithCount(1);
        Object cos = cosmetic(p.getUUID());
        try {
            if (cos != null) {
                Method get = cos.getClass().getMethod("getStackInSlot", int.class), set = cos.getClass().getMethod("setStackInSlot", int.class, ItemStack.class);
                ItemStack old = ((ItemStack) get.invoke(cos, HEAD)).copy();
                set.invoke(cos, HEAD, worn);
                if (!old.isEmpty() && !p.getInventory().add(old)) p.drop(old, false);
            } else {
                if (!p.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) return;
                p.setItemSlot(EquipmentSlot.HEAD, worn);
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return;
        }
        held.shrink(1);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_GENERIC, SoundSource.PLAYERS, 1F, 1F);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static Object cosmetic(UUID id) {
        if (!looked) {
            looked = true;
            try {
                stacks = Class.forName("lain.mods.cos.api.CosArmorAPI").getMethod("getCAStacks", UUID.class);
            } catch (ReflectiveOperationException none) {
                stacks = null;
            }
        }
        try {
            return stacks == null ? null : stacks.invoke(null, id);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }
}
