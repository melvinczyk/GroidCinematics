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

    /** Slips of the verbs that a fuzzy match misses (a swapped pair, a dropped letter). */
    private static final Set<String> SLIPS = Set.of("gve", "giv", "gie", "giev", "gvie", "gimmie", "sned", "snd", "sedn", "snet", "pas", "psas", "pss", "hnad", "hadn", "delivr", "delver", "diliver", "gft", "gifft", "tkae", "brign", "bing", "thorw", "toos", "tosss", "givv", "givve", "senf", "sen");
    private static final Set<String> LEAD = Set.of("pls", "please", "plz", "can", "could", "would", "will", "yo", "hey", "ok", "okay", "just", "quick", "wisp", "wip", "wsip", "go", "now", "oh", "um", "hi", "and", "then", "also");
    private static final Set<String> STRICT = Set.of("give", "send", "pass", "hand", "gift", "toss", "throw", "deliver", "mail", "lend");

    /** A verb of handing over, a slip of one allowed (a letter off, swapped or dropped; never the first). */
    static boolean verb(String t, boolean fuzzy) {
        if (VERBS.contains(t) || SLIPS.contains(t)) return true;
        if (!fuzzy || t.length() < 4) return false;
        for (String v : VERBS) if (v.length() >= 4 && v.charAt(0) == t.charAt(0) && WispTalk.distance(t, v) <= 1 && !WispTalk.realWords().contains(t)) return true;
        return false;
    }

    private static final Set<String> RELAY = Set.of("tell", "relay", "say", "message", "msg", "notify");
    private static final Set<String> MSG_LEAD = Set.of("that", "to", "i", "said", "say", "says", "saying", "know", "him", "her", "them", "hi to");

    /** The message in "tell Carter I said hi" / "say hi to Carter" / "let Carter know dinner's ready", or null if this is not a relay. */
    static String relayMsg(ServerPlayer p, String text) {
        List<String> toks = WispTalk.tokens(text);
        int i = 0;
        while (i < toks.size() && (LEAD.contains(toks.get(i)) || WispTalk.isName(toks.get(i)))) i++;
        if (i >= toks.size() || i > 3) return null;
        String v = toks.get(i);
        boolean let = v.equals("let");
        if (!RELAY.contains(v) && !let) return null;
        ServerPlayer to = WispPlayers.named(p, toks);
        if (to == null) return null;
        String[] raw = text.trim().split("\\s+");
        int at = -1, pos = 0;
        for (int k = 0; k < raw.length; k++) {
            String c = raw[k].toLowerCase().replaceAll("[^a-z0-9_]", "");
            if (c.equals(v) && pos == 0) pos = k + 1;
            if (k >= pos && pos > 0 && WispPlayers.score(to, c) > 0) { at = k; break; }
        }
        if (at < 0) return null;
        String msg;
        if (!v.equals("tell") && !let && !v.equals("notify") && at >= 2 && raw[at - 1].equalsIgnoreCase("to")) msg = String.join(" ", java.util.Arrays.copyOfRange(raw, pos, at - 1));      // "say hi to Carter"
        else msg = String.join(" ", java.util.Arrays.copyOfRange(raw, at + 1, raw.length));
        msg = msg.replaceFirst("^[,:;\\s]+", "");
        for (boolean again = true; again; ) {                                                  // "that", "I said", "know": the telling, not the message
            again = false;
            String low = msg.toLowerCase();
            for (String l : new String[]{"that ", "i said ", "i say ", "i'm saying ", "to say ", "know ", "i said", "that"}) if (low.startsWith(l) && msg.length() > l.length()) { msg = msg.substring(l.length()).trim(); again = true; break; }
        }
        msg = msg.replaceAll("[\\s]+$", "");
        if (msg.isEmpty()) return null;
        return msg.length() > 200 ? msg.substring(0, 200) : msg;
    }

    /** "Wisp, tell Carter I said hi": it flies over like a delivery with nothing in hand and just says the message. */
    static List<String> relay(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        ServerPlayer to = WispPlayers.named(p, WispTalk.tokens(text));
        String msg = relayMsg(p, text);
        if (to == null || msg == null) return WispMind.L("Tell who what?");
        String name = to.getGameProfile().getName();
        if (to.level() != p.level() || to.distanceTo(p) > 1000) return WispMind.L(WispLines.say(p, "give_far", "to", name));
        if (w.busy()) return WispMind.L("One job at a time. I'm still on the last one.");
        w.relay(to, WispRecall.call(p), msg);
        return WispMind.L("Okay, telling " + name + ": \"" + msg + "\"");
    }

    /** Is this a request to take something to another player (named and online)? */
    static boolean asks(ServerPlayer p, List<String> toks) {
        boolean verb = false;
        for (int i = 0; i < toks.size(); i++) verb |= verb(toks.get(i), i <= 3);
        return verb && WispPlayers.named(p, toks) != null;
    }

    /**
     * An order to hand something over with no "wisp" in it ("give Nate my sword", "pls send steve 5 iron"): it begins with the verb, names someone online and names
     * something this player really carries (or points at what is in hand). Anything less is people talking to each other.
     */
    static boolean plain(ServerPlayer p, String text) {
        List<String> toks = WispTalk.tokens(text);
        int i = 0;
        while (i < toks.size() && LEAD.contains(toks.get(i))) i++;
        if (i >= toks.size() || i > 3) return false;
        String v = toks.get(i);
        if (!STRICT.contains(v) && !SLIPS.contains(v) && !verb(v, true)) return false;
        ServerPlayer to = WispPlayers.named(p, toks);
        if (to == null) return false;
        List<String> q = itemWords(toks, to);
        if (q.isEmpty()) return !p.getMainHandItem().isEmpty() && (toks.contains("this") || toks.contains("it") || toks.contains("these"));
        var match = WispItems.matcher(q);
        var inv = p.getInventory();
        for (int k = 0; k < inv.getContainerSize(); k++) if (match.test(inv.getItem(k))) return true;
        return false;
    }

    /** The words that name the thing to give (what is left once verbs, filler, counts and the recipient's name are taken out). */
    private static List<String> itemWords(List<String> toks, ServerPlayer to) {
        List<String> q = new ArrayList<>();
        for (int i = 0; i < toks.size(); i++) {
            String t = toks.get(i);
            if (t.matches("\\d{1,4}") || WORDS.containsKey(t) || t.equals("all") || t.equals("everything") || t.equals("every") || t.equals("stack")) continue;
            if (!verb(t, i <= 3) && !LEAD.contains(t) && !FILLER.contains(t) && WispPlayers.score(to, t) == 0 && t.length() >= 2) q.add(t);
        }
        return q;
    }

    static List<String> give(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        if (relayMsg(p, text) != null) return relay(level, p, w, text);
        List<String> toks = WispTalk.tokens(text);
        ServerPlayer to = WispPlayers.named(p, toks);
        if (to == null) return WispMind.L(WispLines.say(p, "give_offline", "to", "them"));
        int count = 0;
        boolean all = false;
        for (String t : toks) {
            if (t.matches("\\d{1,4}")) count = Integer.parseInt(t);
            else if (WORDS.containsKey(t)) count = WORDS.get(t);
            else if (t.equals("all") || t.equals("everything") || t.equals("every")) all = true;
            else if (t.equals("stack")) count = 64;
        }
        List<String> q = itemWords(toks, to);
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
        // take it: that many of that item, from wherever they have it (one unless a number, "stack", "these" or "all")
        int have = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) if (ItemStack.isSameItemSameTags(inv.getItem(i), want)) have += inv.getItem(i).getCount();
        boolean plural = toks.contains("these") || toks.contains("those");
        int n = all ? have : count > 0 ? Math.min(count, have) : plural ? Math.min(have, want.getCount()) : Math.min(1, have);      // "give X a diamond": one, not the stack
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
