package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * The Obliterator's Mark on a player, 0 to {@link #MAX}, like Helvar's heat: a Watcher's or a Seeker Drone's finished scan puts one more on; killing a
 * Wandering Eye or a Seeker Drone takes one off. At {@link #HUNTED} a Pursuer is sent; at {@link #MAX} it is the Hunt Alpha. It never fades with time.
 * Kept in the player's persisted data, so it survives death. It is wiped to 0 when the hound dies, or when the hound kills them.
 */
public final class Mark {
    public static final int MAX = 5, HUNTED = 3;
    private static final String KEY = "GroidHuntMark", VEIL = "GroidHuntVeil";

    private Mark() {}

    private static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static int get(Player p) {
        return data(p).getInt(KEY);
    }

    public static void set(Player p, int level) {
        int before = get(p), now = Math.max(0, Math.min(MAX, level));
        data(p).putInt(KEY, now);
        if (now != before && p instanceof ServerPlayer sp) show(sp, now);
    }

    /** Raises (or, negative, lowers) the Mark; returns the new level. */
    public static int add(Player p, int by) {
        set(p, get(p) + by);
        return get(p);
    }

    /** True if a Pursuer is due at this Mark. */
    public static boolean hunted(Player p) {
        return get(p) >= HUNTED;
    }

    /** The Mark on the action bar: an eye for each, the rest dark; bright once it is enough to send a hound. */
    public static void show(ServerPlayer p, int mark) {
        MutableComponent bar = Component.literal("THE MARK  ").withStyle(ChatFormatting.DARK_GREEN);
        for (int i = 0; i < MAX; i++) {
            ChatFormatting c = i >= mark ? ChatFormatting.DARK_GRAY : mark >= HUNTED ? ChatFormatting.GREEN : ChatFormatting.DARK_GREEN;
            bar.append(Component.literal(i < mark ? "◉ " : "○ ").withStyle(c));
        }
        p.displayClientMessage(bar, true);
    }

    /** The Wisp's veil lasts until this game time. */
    public static boolean veiled(Player p, long now) {
        return data(p).getLong(VEIL) > now;
    }

    public static void veil(Player p, long until) {
        data(p).putLong(VEIL, until);
    }
}
