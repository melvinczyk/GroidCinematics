package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * "Wisp, give Nate my diamond sword", "send 5 iron to Steve", "take this to Sam": the Wisp takes it out of its player's inventory, flies it over and says
 * "Nick is giving you a Diamond Sword!" to the one it is for ({@link Wisp#deliver}). Same dimension only; what it cannot hand over comes back.
 */
final class WispGive {
    private WispGive() {}

    private static final Set<String> VERBS = Set.of("give", "send", "pass", "hand", "deliver", "bring", "take", "toss", "throw", "gift", "lend", "mail", "post", "carry", "fly");
    private static final Set<String> FILLER = Set.of("to", "my", "this", "that", "the", "a", "an", "some", "of", "for", "over", "please", "can", "could", "you", "would", "will", "go", "and", "it", "them", "me",
            "these", "those", "all", "every", "everything", "piece", "pieces", "one", "item", "items", "stuff", "thing", "things", "wisp", "him", "her", "up", "here", "there", "now", "quick", "real", "i", "want", "need",
            "stack", "stacks", "x", "few", "couple", "bit", "at", "with", "from", "on", "in");
    private static final java.util.Map<String, Integer> WORDS = java.util.Map.of("one", 1, "two", 2, "three", 3, "four", 4, "five", 5, "six", 6, "seven", 7, "eight", 8, "nine", 9, "ten", 10);

    /** Is this a request to take something to another player (named and online)? */
    static boolean asks(ServerPlayer p, List<String> toks) {
        boolean verb = false;
        for (String t : toks) verb |= VERBS.contains(t);
        return verb && WispPlayers.named(p, toks) != null;
    }

    static List<String> give(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        List<String> toks = WispTalk.tokens(text);
        ServerPlayer to = WispPlayers.named(p, toks);
        if (to == null) return WispMind.L(WispLines.say(p, "give_offline", "to", "them"));
        String toName = to.getGameProfile().getName().toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
        int count = 0;
        boolean all = false;
        List<String> q = new ArrayList<>();
        for (String t : toks) {
            if (t.matches("\\d{1,4}")) count = Integer.parseInt(t);
            else if (WORDS.containsKey(t)) count = WORDS.get(t);
            else if (t.equals("all") || t.equals("everything") || t.equals("every")) all = true;
            else if (t.equals("stack")) count = 64;
            else if (!VERBS.contains(t) && !FILLER.contains(t) && !(toName.startsWith(t) && t.length() >= 3) && !WispTalk.same(t, toName) && t.length() >= 2) q.add(t);
        }
        // what to give: what they named, out of their inventory; nothing named ("give this to Nate"): what they hold
        ItemStack want = ItemStack.EMPTY;
        var inv = p.getInventory();
        if (q.isEmpty()) want = p.getMainHandItem();
        else {
            var match = WispItems.matcher(q);
            if (match.test(p.getMainHandItem())) want = p.getMainHandItem();
            else for (int i = 0; i < inv.getContainerSize() && want.isEmpty(); i++) if (match.test(inv.getItem(i))) want = inv.getItem(i);
        }
        if (want.isEmpty()) return WispMind.L(WispLines.say(p, "give_noitem", "item", q.isEmpty() ? "anything in your hand" : String.join(" ", q)));
        if (to.level() != p.level() || to.distanceTo(p) > 1000) return WispMind.L(WispLines.say(p, "give_far", "to", to.getGameProfile().getName()));
        if (w.busy()) return WispMind.L("One job at a time. I'm still on the last one.");
        // take it: that many of that item, from wherever they have it (one stack at most, unless "all")
        int have = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) if (ItemStack.isSameItemSameTags(inv.getItem(i), want)) have += inv.getItem(i).getCount();
        int n = all ? have : count > 0 ? Math.min(count, have) : Math.min(have, want.getCount());
        ItemStack proto = want.copy();
        List<ItemStack> taken = new ArrayList<>();
        int left = n;
        for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (!ItemStack.isSameItemSameTags(s, proto)) continue;
            taken.add(s.split(Math.min(left, s.getCount())));
            left -= taken.get(taken.size() - 1).getCount();
        }
        int got = n - left;
        String what = (got > 1 ? got + "x " : "a ") + proto.getHoverName().getString();
        w.deliver(to, taken, WispRecall.call(p), what);
        WispFeelings.kindness(p, 1, level.getGameTime());                 // generosity: it likes that
        return WispMind.L(WispLines.say(p, "give_start", "to", to.getGameProfile().getName(), "item", what));
    }
}
