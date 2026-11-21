package com.groid.cinematics.compat.travelers;

import com.groid.cinematics.memory.MemoryRealm;
import com.tiviacz.travelersbackpack.capability.CapabilityUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * A worn Traveler's Backpack stays on its wearer when they die in a memory ({@code memory.MemoryRealm}: the death is cancelled, the run lost, the player
 * sent home whole), and only there: anywhere else the mod's own rules hold. The mod's death handler (NORMAL priority) would place the backpack in the memory
 * or drop it, so first, at HIGHEST, the worn stack (its contents ride in the stack) is taken off and kept in the player's persisted data; the mod then sees
 * nothing worn. The cancelled death puts it straight back; a respawn or a login does too, should the player be left without it (a crash in between).
 */
public final class KeepBackpack {
    private static final String KEY = "GroidKeptBackpack";

    private KeepBackpack() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(KeepBackpack.class);
    }

    private static CompoundTag kept(Player p) {
        CompoundTag persisted = p.getPersistentData();
        if (!persisted.contains(Player.PERSISTED_NBT_TAG)) persisted.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return persisted.getCompound(Player.PERSISTED_NBT_TAG);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !MemoryRealm.in(p)) return;
        if (!CapabilityUtils.isWearingBackpack(p)) return;
        ItemStack worn = CapabilityUtils.getWearingBackpack(p).copy();
        kept(p).put(KEY, worn.save(new CompoundTag()));
        CapabilityUtils.getCapability(p).ifPresent(c -> c.removeWearable());
    }

    /** Something cancelled the death after we took the backpack off: put it back. */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void deathCancelled(LivingDeathEvent e) {
        if (e.isCanceled() && e.getEntity() instanceof ServerPlayer p) restore(p);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!e.isEndConquered() && e.getEntity() instanceof ServerPlayer p) restore(p);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.isAlive()) restore(p);
    }

    private static void restore(ServerPlayer p) {
        CompoundTag keep = kept(p);
        if (!keep.contains(KEY)) return;
        ItemStack stack = ItemStack.of(keep.getCompound(KEY));
        keep.remove(KEY);
        if (!stack.isEmpty()) CapabilityUtils.equipBackpack(p, stack);
    }
}
