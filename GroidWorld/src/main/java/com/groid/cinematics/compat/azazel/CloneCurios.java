package com.groid.cinematics.compat.azazel;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A {@link GemCopy} wears what its player wears in their curio slots (relics, rings, charms...), so it has not only their stats but what
 * they do: Curios gives the copy their modifiers itself, and the relics' and other mods' code that looks for a worn curio finds it on the
 * copy. The copy has every curio slot the pack has ({@code data/groidcinematics/curios/entities/gem_copy.json}), grown to as many as
 * its player has. A curio whose code only works on a player and fails on the copy is taken off it ({@link #strip}); its stats stay, as
 * {@link GemCopy#stats} copies the rest.
 */
final class CloneCurios {
    static final boolean ON = ModList.get().isLoaded("curios");
    private static final UUID MORE = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a10");
    private static boolean warned;

    private CloneCurios() {}

    /** {@code p}'s curios put on {@code c}; the ids of the attribute modifiers Curios will give the copy for them (not to be copied twice). */
    static Set<UUID> dress(ServerPlayer p, LivingEntity c) {
        if (!ON) return Set.of();
        try {
            return Impl.dress(p, c);
        } catch (Throwable e) {
            com.groid.cinematics.GroidCinematics.LOG.warn("[azazel] the gem copy could not wear its player's curios: {}", e.toString());
            return Set.of();
        }
    }

    /** {@code c}'s curios taken off after {@code e} in its tick; false if it wore none (then the failure was not theirs). */
    static boolean strip(LivingEntity c, RuntimeException e) {
        if (!ON) return false;
        try {
            if (!Impl.strip(c)) return false;
        } catch (Throwable ignored) {
            return false;
        }
        if (!warned) {
            warned = true;
            com.groid.cinematics.GroidCinematics.LOG.warn("[azazel] a curio failed on a gem copy (it works only on players); the copy's curios are taken off", e);
        }
        return true;
    }

    /** Curios (compile only; loaded only when installed). */
    private static final class Impl {
        static Set<UUID> dress(ServerPlayer p, LivingEntity c) {
            Set<UUID> given = new HashSet<>();
            var from = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).resolve().orElse(null);
            var to = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(c).resolve().orElse(null);
            if (from == null || to == null) return given;
            for (var e : from.getCurios().entrySet()) {
                String id = e.getKey();
                var src = e.getValue();
                var dst = to.getStacksHandler(id).orElse(null);
                if (dst == null) continue;                                  // no such slot on the copy: its stats were copied
                if (dst.getSlots() < src.getSlots()) {
                    dst.addPermanentModifier(new AttributeModifier(MORE, "gem_copy_slots", src.getSlots() - dst.getSlots(), AttributeModifier.Operation.ADDITION));
                    dst.update();
                }
                var stacks = src.getStacks();
                for (int i = 0; i < stacks.getSlots() && i < dst.getSlots(); i++) {
                    ItemStack s = stacks.getStackInSlot(i);
                    if (s.isEmpty()) continue;
                    dst.getStacks().setStackInSlot(i, s.copy());
                    var ctx = new top.theillusivec4.curios.api.SlotContext(id, p, i, false, i < src.getRenders().size() && src.getRenders().get(i));
                    UUID u = top.theillusivec4.curios.api.CuriosApi.getSlotUuid(ctx);
                    for (AttributeModifier m : top.theillusivec4.curios.api.CuriosApi.getAttributeModifiers(ctx, u, s).values()) given.add(m.getId());
                }
            }
            return given;
        }

        static boolean strip(LivingEntity c) {
            var inv = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(c).resolve().orElse(null);
            if (inv == null) return false;
            boolean any = false;
            for (var h : inv.getCurios().values()) {
                var stacks = h.getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    if (stacks.getStackInSlot(i).isEmpty()) continue;
                    stacks.setStackInSlot(i, ItemStack.EMPTY);
                    any = true;
                }
            }
            return any;
        }
    }
}
