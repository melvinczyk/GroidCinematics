package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** "Where is my diamond?" and "what's in this chest?": it looks through the chests the player owns (never anyone else's, never Lootr or dungeon ones), leads them to the right one, and opens it. */
final class WispFind {
    static final int RANGE = 64;
    private static final Set<String> STOP = Set.of("where", "wheres", "is", "are", "my", "the", "did", "i", "put", "leave", "left", "store", "stored", "keep", "kept", "which", "what", "chest", "chests", "barrel", "barrels", "has", "have", "do", "any",
            "a", "an", "find", "locate", "in", "of", "can", "you", "me", "show", "whats", "how", "many", "much", "some", "got", "enough", "point", "to", "all", "stuff", "things", "storage", "container", "cant", "lost", "somewhere", "again", "stash", "stashed", "hide", "hid", "hidden", "at", "us", "our", "get");

    private WispFind() {}

    private static IItemHandler handler(BlockEntity be) {
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
    }

    /** What they asked for, as words an item can be matched with. */
    static List<String> query(List<String> toks) {
        List<String> q = new ArrayList<>();
        for (String t : toks) if (!STOP.contains(t)) q.add(t);
        return q;
    }

    private static String contents(BlockEntity be, int max) {
        IItemHandler h = handler(be);
        if (h == null) return "nothing I can read";
        Map<Item, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (!s.isEmpty()) m.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        if (m.isEmpty()) return "nothing, it's empty";
        List<Map.Entry<Item, Integer>> l = new ArrayList<>(m.entrySet());
        l.sort((a, b) -> b.getValue() - a.getValue());
        List<String> bits = new ArrayList<>();
        for (int i = 0; i < Math.min(max, l.size()); i++) bits.add(l.get(i).getValue() + " " + WispItems.name(l.get(i).getKey()));
        return String.join(", ", bits) + (l.size() > max ? " and " + (l.size() - max) + " other kinds" : "");
    }

    private static int inPack(ServerPlayer p, java.util.function.Predicate<ItemStack> want) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && want.test(s)) n += s.getCount();
        return n;
    }

    /** "Where is my X?": leads them to the nearest chest of theirs holding it. */
    static List<String> where(ServerLevel level, ServerPlayer p, Wisp w, List<String> toks) {
        List<String> q = query(toks);
        if (q.isEmpty()) return List.of("Where is what? Try 'where are my diamonds'.");
        var want = WispItems.matcher(q);
        List<BlockEntity> chests = WispItems.owned(level, p, RANGE);
        Map<Item, List<WispItems.Held>> found = WispItems.scan(chests, p, want);
        if (found.isEmpty()) {
            int pack = inPack(p, want);
            if (pack > 0) return List.of("That's in your pack right now: " + pack + ".");
            return List.of("I can't find any of that in your chests within " + RANGE + " blocks. I only look in ones you placed yourself.");
        }
        BlockPos best = null;
        double bd = 1e18;
        int others = 0;
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        for (var l : found.values())
            for (var h : l)
                if (seen.add(h.pos())) {
                    double d = h.pos().distSqr(p.blockPosition());
                    if (d < bd) {
                        if (best != null) others++;
                        best = h.pos();
                        bd = d;
                    } else others++;
                }
        BlockEntity be = level.getBlockEntity(best);
        String here = be == null ? "it" : contents(be, 3);
        List<String> out = new ArrayList<>();
        double dist = Math.sqrt(bd);
        out.add(dist < 6 ? "It's right here." : "In a chest " + Math.round(dist / 5) * 5 + " blocks " + Wisps.compass(p, best.getX() + 0.5, best.getZ() + 0.5) + ". Follow me.");
        if (others > 0) out.add("There's more in " + others + " other chest" + (others == 1 ? "" : "s") + ".");
        if (w != null) w.guide(Vec3.atCenterOf(best).add(0, 0.9, 0), best, "In here: " + here + ".");
        return out;
    }

    /** "What's in this chest?": the one they look at (if theirs), else their nearest. */
    static List<String> look(ServerLevel level, ServerPlayer p, Wisp w) {
        BlockPos at = null;
        HitResult hit = p.pick(8, 0F, false);
        if (hit instanceof net.minecraft.world.phys.BlockHitResult b) {
            BlockEntity be = level.getBlockEntity(b.getBlockPos());
            if (be != null && WispItems.owned(level, p, 12).contains(be)) at = b.getBlockPos();
        }
        if (at == null) {
            double bd = 1e18;
            for (BlockEntity be : WispItems.owned(level, p, 24)) {
                double d = be.getBlockPos().distSqr(p.blockPosition());
                if (d < bd) {
                    bd = d;
                    at = be.getBlockPos();
                }
            }
        }
        if (at == null) return List.of("I don't see a chest of yours close by. I only look in ones you placed yourself.");
        BlockEntity be = level.getBlockEntity(at);
        String c = be == null ? "nothing" : contents(be, 6);
        if (w != null && at.distSqr(p.blockPosition()) > 4) {
            w.guide(Vec3.atCenterOf(at).add(0, 0.9, 0), at, "In here: " + c + ".");
            return List.of("Let me look. Follow me.");
        }
        return List.of("In there: " + c + ".");
    }
}
