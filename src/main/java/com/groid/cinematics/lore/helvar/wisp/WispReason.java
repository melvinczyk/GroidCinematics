package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.List;

/** Answers to what {@link WispCalc} reads: sums, stacks, storage blocks, Nether/Overworld coordinates and the way to a place. All arithmetic: no lookups, no waiting. */
final class WispReason {
    private WispReason() {}

    static List<String> answer(ServerLevel level, ServerPlayer p, String text) {
        WispCalc.Q q = WispCalc.read(text);
        if (q == null) return null;
        double[] n = q.nums();
        return switch (q.kind()) {
            case MATH -> WispMind.L(pick(p, "That's " + WispCalc.say(n[0]) + ".", WispCalc.say(n[0]) + ". I counted on my... I don't have fingers. Trust me.", "Easy. " + WispCalc.say(n[0]) + "."));
            case STACKS -> stacks(p, (long) n[0], q.what());
            case ITEMS -> {
                int size = size(q.what());
                yield WispMind.L(WispCalc.say(n[0]) + (n[0] == 1 ? " stack" : " stacks") + " of " + size + " is " + WispCalc.say(n[0] * size) + " items.");
            }
            case BLOCKS -> {
                long k = (long) n[0];
                yield WispMind.L(k / 9 + (k / 9 == 1 ? " block" : " blocks") + (k % 9 > 0 ? ", with " + k % 9 + " left over" : "") + ". Nine to a block.");
            }
            case INGOTS -> WispMind.L(WispCalc.say(n[0] * 9) + " " + (q.what().isEmpty() ? "items" : q.what()) + ". Nine in every block.");
            case NETHER, OVERWORLD -> coords(level, p, q.kind() == WispCalc.Kind.NETHER, n);
            case DISTANCE -> distance(p, n);
        };
    }

    private static String pick(ServerPlayer p, String... s) {
        return s[p.getRandom().nextInt(s.length)];
    }

    /** How many of a thing fit in a stack: the item named, if there is one ("ender pearls": 16), else 64. */
    private static int size(String what) {
        if (what == null || what.isBlank()) return 64;
        Item it = WispKnowledge.item(what);
        return it == null ? 64 : Math.max(1, new net.minecraft.world.item.ItemStack(it).getMaxStackSize());
    }

    private static List<String> stacks(ServerPlayer p, long count, String what) {
        int size = size(what);
        long full = count / size, rest = count % size;
        String line = count + (what.isBlank() ? "" : " " + what) + " is " + (full == 0 ? "" : full + (full == 1 ? " stack" : " stacks")) + (full > 0 && rest > 0 ? " and " : "") + (rest > 0 || full == 0 ? rest + " more" : "")
                + (size != 64 ? " (" + size + " to a stack)" : "") + ".";
        double boxes = Math.ceil((double) count / (size * 27L));
        return WispMind.L(line, count > (long) size * 27 ? "That's " + WispCalc.say(boxes) + (boxes == 1 ? " chest or shulker box" : " chests or shulker boxes") + " full." : null);
    }

    /** {@code toNether}: Overworld to Nether (divide by 8), else the other way. No numbers: where they stand. */
    private static List<String> coords(ServerLevel level, ServerPlayer p, boolean toNether, double[] n) {
        double x, z;
        Double y = null;
        boolean mine = n.length < 2;
        if (mine) {
            boolean inNether = level.dimension() == Level.NETHER, inOver = level.dimension() == Level.OVERWORLD;
            if (toNether && inNether || !toNether && inOver) return WispMind.L("You're already in the " + (inNether ? "Nether" : "Overworld") + ": " + (int) Math.floor(p.getX()) + ", " + (int) Math.floor(p.getY()) + ", " + (int) Math.floor(p.getZ()) + ".");
            if (!inNether && !inOver) return WispMind.L("Only the Overworld and the Nether line up. Not here.");
            x = p.getX();
            z = p.getZ();
        } else {
            x = n[0];
            if (n.length == 3) {
                y = n[1];
                z = n[2];
            } else z = n[1];
        }
        double f = toNether ? 1 / 8.0 : 8;
        long tx = Math.round(Math.floor(x) * f), tz = Math.round(Math.floor(z) * f);
        String where = toNether ? "the Nether" : "the Overworld";
        String line = (mine ? "Here is " : "That's ") + tx + (y != null ? ", " + (long) (double) y : "") + ", " + tz + " in " + where + ".";
        return WispMind.L(line, toNether ? "Build the portal there and they'll link. Mostly. Portals have opinions." : "Eight blocks there for every one in the Nether.");
    }

    private static List<String> distance(ServerPlayer p, double[] n) {
        double x = n[0], z = n.length == 3 ? n[2] : n[1];
        double d = Math.hypot(x - p.getX(), z - p.getZ());
        if (d < 8) return WispMind.L("You're standing on it. More or less.");
        String dir = Wisps.compass(p, x, z);
        String line = Math.round(d) + " blocks " + dir + ".";
        if (n.length == 3) {
            long dy = Math.round(n[1] - p.getY());
            if (Math.abs(dy) > 6) line = Math.round(d) + " blocks " + dir + ", and " + Math.abs(dy) + (dy > 0 ? " up." : " down.");
        }
        double secs = d / 5.6;                                                              // sprinting
        return WispMind.L(line, secs > 90 ? "About " + Math.round(secs / 60) + " minutes sprinting." : secs > 15 ? "About " + Math.round(secs) + " seconds sprinting." : null);
    }
}
