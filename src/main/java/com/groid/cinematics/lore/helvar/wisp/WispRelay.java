package com.groid.cinematics.lore.helvar.wisp;

import java.util.Set;

/** Reads a request to carry words to another player ("tell Carter I said hi"): no game classes here, so it can be tested on its own. */
final class WispRelay {
    private WispRelay() {}

    private static final Set<String> RELAY = Set.of("tell", "relay", "say", "message", "msg", "notify", "inform", "warn", "remind", "text", "dm", "ping", "shout", "yell", "whisper", "announce");
    private static final Set<String> CARRY = Set.of("send", "give", "pass", "drop", "leave", "shoot", "fire", "write", "deliver", "bring", "take", "carry");
    private static final Set<String> RELAY_LEAD = Set.of("you", "go", "gonna", "can", "could", "would", "will", "please", "pls", "plz", "just", "quickly", "quick", "and", "then", "now", "also", "wisp", "hey", "yo", "ok", "okay", "i", "want", "need", "to", "id", "like", "wanna");
    private static final Set<String> NOTE = Set.of("message", "msg", "note", "text", "word", "letter", "dm", "greeting", "hello", "news");
    private static final String[] MSG_LEAD = {"that ", "i said ", "i say ", "i'm saying ", "im saying ", "to say ", "saying ", "says ", "it says ", "know ", "to know ", "to ", "this: ", "this ", "the following "};

    /**
     * The message in a request to carry words to someone: "tell Carter I said hi", "say hi to Carter", "let Carter know dinner's ready", "send Carter a message saying hi", "go tell Carter hi for me".
     * {@code isTarget} says whether a word names the one it is for. Null if this is not one.
     */
    static String extract(String text, java.util.function.Predicate<String> isTarget) {
        String[] raw = text.trim().split("\\s+");
        String[] clean = new String[raw.length];
        for (int k = 0; k < raw.length; k++) clean[k] = raw[k].toLowerCase().replaceAll("[^a-z0-9_]", "");
        int v = -1;
        for (int k = 0; k < raw.length && k < 8; k++) {                                         // the verb, past a few words of lead ("wisp can you go tell ...")
            if (clean[k].isEmpty() || WispTalk.isName(clean[k]) || RELAY_LEAD.contains(clean[k])) continue;
            v = k;
            break;
        }
        if (v < 0) return null;
        String verb = clean[v];
        boolean let = verb.equals("let"), carry = CARRY.contains(verb);
        if (!RELAY.contains(verb) && !let && !carry) return null;
        int at = -1;
        for (int k = v + 1; k < raw.length; k++) if (isTarget.test(clean[k])) { at = k; break; }
        if (at < 0) return null;
        int noteAt = -1;
        for (int k = v + 1; k < raw.length; k++) if (NOTE.contains(clean[k])) { noteAt = k; break; }
        if (carry && noteAt < 0) return null;                                                // "give Nate my sword" is an item, not a message
        String msg;
        if (carry) {                                                                       // "send Carter a message saying hi" / "pass a message to Carter: hi"
            int from = Math.max(at, noteAt) + 1;
            msg = String.join(" ", java.util.Arrays.copyOfRange(raw, from, raw.length));
            if (msg.toLowerCase().startsWith("to ") && from > 0) msg = msg.substring(3);
        } else if (!verb.equals("tell") && !let && at >= v + 3 && clean[at - 1].equals("to")) msg = String.join(" ", java.util.Arrays.copyOfRange(raw, v + 1, at - 1));      // "say hi to Carter"
        else if (at == v + 1 || at == v + 2 && (clean[v + 1].equals("to") || clean[v + 1].equals("at") || clean[v + 1].equals("about"))) msg = String.join(" ", java.util.Arrays.copyOfRange(raw, at + 1, raw.length));
        else if (verb.equals("tell") || let || RELAY.contains(verb)) msg = String.join(" ", java.util.Arrays.copyOfRange(raw, at + 1, raw.length));
        else return null;
        msg = msg.replaceFirst("^[,:;\\s]+", "");
        for (boolean again = true; again; ) {                                                  // "that", "I said", "know": the telling, not the message
            again = false;
            String low = msg.toLowerCase();
            for (String l : MSG_LEAD) if (low.startsWith(l) && msg.length() > l.length()) { msg = msg.substring(l.length()).trim(); again = true; break; }
        }
        msg = msg.replaceAll("(?i)[,\\s]+(for me|pls|please|plz|thanks|thx|ty)[.!?\\s]*$", "").replaceAll("^\"|\"$", "").replaceAll("\\s+$", "");
        if (msg.isEmpty()) return null;
        return msg.length() > 200 ? msg.substring(0, 200) : msg;
    }
}
