package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Places a player has asked the Wisp to remember ("wisp, remember this spot as camp"): up to {@link #MAX} of them, kept on the player, each a name, a
 * dimension and a block. It gives direction and distance back ("where is camp"), never a map.
 */
final class WispSpots {
    static final int MAX = 3;
    private static final String KEY = "GroidWispSpots", COOL = "GroidWispSpotCool";

    record Spot(String name, ResourceKey<Level> dim, BlockPos at) {}

    private static final java.util.Set<String> NAME_STOP = new java.util.HashSet<>(java.util.Arrays.asList("remember", "this", "that", "spot", "place", "location", "here", "save", "mark", "bookmark", "waypoint", "set", "new", "add", "a", "an", "as", "the", "my", "our",
            "note", "pin", "keep", "log", "drop", "where", "we", "are", "i", "am", "of", "take", "make", "to", "for", "is", "it", "in", "at", "can", "you", "could", "would", "just", "now", "also", "name", "called", "named", "wanna", "want",
            "need", "please", "wisp", "down", "up", "put"));

    private WispSpots() {}

    static List<Spot> all(ServerPlayer p) {
        List<Spot> out = new ArrayList<>();
        ListTag l = p.getPersistentData().getList(KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++) {
            CompoundTag t = l.getCompound(i);
            out.add(new Spot(t.getString("Name"), ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("Dim"))), new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z"))));
        }
        return out;
    }

    private static void write(ServerPlayer p, List<Spot> spots) {
        ListTag l = new ListTag();
        for (Spot s : spots) {
            CompoundTag t = new CompoundTag();
            t.putString("Name", s.name());
            t.putString("Dim", s.dim().location().toString());
            t.putInt("X", s.at().getX());
            t.putInt("Y", s.at().getY());
            t.putInt("Z", s.at().getZ());
            l.add(t);
        }
        p.getPersistentData().put(KEY, l);
    }

    /** Seconds before it will remember another place (it is not a notebook), 0 if it may now. */
    static long wait(ServerPlayer p, long now) {
        return Math.max(0, (p.getPersistentData().getLong(COOL) - now + 19) / 20);
    }

    /** Remembers {@code name} (a new one, or this one moved). False if it already holds {@link #MAX} others. */
    static boolean save(ServerPlayer p, String name, long now) {
        List<Spot> spots = all(p);
        spots.removeIf(s -> s.name().equals(name));
        if (spots.size() >= MAX) return false;
        spots.add(new Spot(name, p.level().dimension(), p.blockPosition()));
        write(p, spots);
        p.getPersistentData().putLong(COOL, now + 20 * 30);
        return true;
    }

    static boolean forget(ServerPlayer p, String name) {
        List<Spot> spots = all(p);
        boolean any = spots.removeIf(s -> s.name().equals(name));
        if (any) write(p, spots);
        return any;
    }

    /** A name they gave, tidied: lower-case words, at most 20 characters. */
    static String tidy(String raw) {
        String s = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        for (String w : new String[]{"the ", "my ", "our ", "a ", "an "}) if (s.startsWith(w)) s = s.substring(w.length());
        return s.length() > 20 ? s.substring(0, 20).trim() : s;
    }

    /** The spot whose name is said in {@code tokens} (the longest one that is wholly there), or null. */
    static Spot named(ServerPlayer p, List<String> tokens) {
        Spot best = null;
        int longest = 0;
        for (Spot s : all(p)) {
            List<String> w = WispTalk.tokens(s.name());
            if (w.isEmpty() || w.size() <= longest) continue;
            boolean all = true;
            for (String x : w) {
                boolean hit = false;
                for (String t : tokens) hit |= WispTalk.same(t, x);
                all &= hit;
            }
            if (all) {
                best = s;
                longest = w.size();
            }
        }
        return best;
    }

    /** The name to give the place from what was said: "... as camp", "... called the mine", "this is my base"; else the next free "spot N". */
    static String nameFrom(ServerPlayer p, String text) {
        String t = " " + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9' ]", " ").replaceAll("\\s+", " ").trim() + " ";
        for (String cue : new String[]{" as ", " called ", " named ", " is my ", " is our ", " is the ", " for my ", " for the ", " for our "}) {
            int i = t.lastIndexOf(cue);
            if (i >= 0) {
                String n = tidy(t.substring(i + cue.length()));
                if (!n.isEmpty()) return n;
            }
        }
        StringBuilder rest = new StringBuilder();
        for (String w : WispTalk.tokens(text)) if (!NAME_STOP.contains(w)) rest.append(rest.length() > 0 ? " " : "").append(w);
        String guess = tidy(rest.toString());
        if (!guess.isEmpty()) return guess;
        for (int i = 1; i <= 9; i++) {
            String n = "spot " + i;
            boolean used = false;
            for (Spot s : all(p)) used |= s.name().equals(n);
            if (!used) return n;
        }
        return "spot";
    }
}
