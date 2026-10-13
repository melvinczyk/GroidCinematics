package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.lore.helvar.wisp.WispMemory.Fact;
import com.groid.cinematics.lore.helvar.wisp.WispMemory.Kind;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What the Wisp remembers of its player, kept on them ({@code GroidWispMem}): what they told it (their name, favourites, likes, pets, goals; see
 * {@link WispMemory}) and what happened between them ({@code EVENT}s: "said they love me", "killed a villager", "beat Ignis"). It is said back when asked ("what's
 * my name", "what do you know about me", "do you remember my dog"), brought up now and then ({@link #callback}), and gossiped about with other wisps
 * ({@link #shareable}). "Forget what I told you" forgets it.
 */
public final class WispRecall {
    private WispRecall() {}

    private static final String KEY = "GroidWispMem", SEEN = "GroidWispSeen", CALLBACK = "GroidWispMemSaid";
    private static final int MAX_EACH = 6, MAX_EVENTS = 24;

    /** One remembered thing. {@code kind}: a {@link Kind} name, or "EVENT". {@code at}: real time (ms), so "a while ago" means what it says. */
    public record Note(String kind, String key, String value, long at) {}

    static List<Note> notes(ServerPlayer p) {
        List<Note> out = new ArrayList<>();
        for (Tag t : p.getPersistentData().getList(KEY, Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            out.add(new Note(c.getString("K"), c.getString("Key"), c.getString("V"), c.getLong("T")));
        }
        return out;
    }

    private static void save(ServerPlayer p, List<Note> notes) {
        ListTag l = new ListTag();
        for (Note n : notes) {
            CompoundTag c = new CompoundTag();
            c.putString("K", n.kind);
            c.putString("Key", n.key);
            c.putString("V", n.value);
            c.putLong("T", n.at);
            l.add(c);
        }
        p.getPersistentData().put(KEY, l);
    }

    private static String cap(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** The name they told it, or null. */
    static String told(ServerPlayer p) {
        for (Note n : notes(p)) if (n.kind.equals("NAME")) return n.value;
        String kept = WispNames.of(p);                                          // not on the player (their data was lost or reset): the world still has it
        if (kept != null) {
            List<Note> notes = notes(p);
            notes.add(new Note("NAME", "", kept, System.currentTimeMillis()));
            save(p, notes);
        }
        return kept;
    }

    /** At login: the name on the player and the one in the world agree. A name only on the player (from before the world kept them) is kept in the world; one only in the world is put back. */
    static void syncName(ServerPlayer p) {
        String on = null;
        for (Note n : notes(p)) if (n.kind.equals("NAME")) on = n.value;
        if (on != null) WispNames.set(p, on);
        else told(p);
    }

    /** Admin: set the name it knows them by (their real name), so it can be used to point at them. */
    public static void setName(ServerPlayer p, String name) {
        learn(p, List.of(new Fact(Kind.NAME, "", name.toLowerCase(Locale.ROOT))));
    }

    /** What it calls them: the name they told it, else their profile name. */
    public static String call(ServerPlayer p) {
        String told = told(p);
        return told != null ? cap(told) : p.getGameProfile().getName();
    }

    /** Keeps what they told it, and says something about it. */
    static String learn(ServerPlayer p, List<Fact> facts) {
        List<Note> notes = notes(p);
        String line = null;
        long now = System.currentTimeMillis();
        for (Fact f : facts) {
            String value = WispMemory.you(f.value()), key = f.key();
            String said;
            if (f.kind() == Kind.NAME) {
                String old = null;
                for (Note n : notes) if (n.kind.equals("NAME")) old = n.value;
                notes.removeIf(n -> n.kind.equals("NAME"));
                notes.add(new Note("NAME", "", f.value(), now));
                WispNames.set(p, f.value());
                said = old == null ? WispLines.say(p, "tell_name", "value", cap(f.value())) : old.equals(f.value()) ? WispLines.say(p, "tell_name_same", "value", cap(f.value()))
                        : WispLines.say(p, "tell_name_change", "value", cap(f.value()), "old", cap(old));
            } else {
                String k = f.kind().name();
                notes.removeIf(n -> n.kind.equals(k) && (f.kind() == Kind.FAV || f.kind() == Kind.PET ? n.key.equals(key) : n.value.equals(value)));
                if (f.kind() == Kind.LIKE) notes.removeIf(n -> n.kind.equals("HATE") && n.value.equals(value));       // changed their mind
                if (f.kind() == Kind.HATE) notes.removeIf(n -> n.kind.equals("LIKE") && n.value.equals(value));
                notes.add(new Note(k, key, value, now));
                List<Note> same = new ArrayList<>();
                for (Note n : notes) if (n.kind.equals(k)) same.add(n);
                while (same.size() > MAX_EACH) notes.remove(same.remove(0));
                said = WispLines.say(p, "tell_" + k.toLowerCase(Locale.ROOT), "value", value, "key", key);
            }
            if (line == null) line = said;
        }
        save(p, notes);
        return line;
    }

    /** Something that happened between them (key: what kind, value: a phrase to say it with), kept for later. */
    static void event(ServerPlayer p, String key, String value) {
        List<Note> notes = notes(p);
        notes.add(new Note("EVENT", key, value, System.currentTimeMillis()));
        List<Note> ev = new ArrayList<>();
        for (Note n : notes) if (n.kind.equals("EVENT")) ev.add(n);
        while (ev.size() > MAX_EVENTS) notes.remove(ev.remove(0));
        save(p, notes);
    }

    static int count(ServerPlayer p, String eventKey) {
        int c = 0;
        for (Note n : notes(p)) if (n.kind.equals("EVENT") && n.key.equals(eventKey)) c++;
        return c;
    }

    private static String ago(long at) {
        long h = (System.currentTimeMillis() - at) / 3_600_000L;
        return h < 1 ? "just now" : h < 24 ? h + (h == 1 ? " hour ago" : " hours ago") : h / 24 + (h / 24 == 1 ? " day ago" : " days ago");
    }

    private static String phrase(Note n) {
        return switch (n.kind) {
            case "NAME" -> "your name is " + cap(n.value);
            case "FAV" -> "your favourite " + n.key + " is " + n.value;
            case "LIKE" -> "you like " + n.value;
            case "HATE" -> "you can't stand " + n.value;
            case "PET" -> "you have a " + n.key + " called " + cap(n.value);
            case "AM" -> "you're a " + n.value;
            case "GOAL" -> "you want to " + n.value;
            default -> n.value;
        };
    }

    private static final java.util.Set<String> ASK_NAME = java.util.Set.of("whats my name", "what is my name", "do you know my name", "do you remember my name", "who am i", "say my name", "what do you call me", "remember my name");

    private static final String[] RECAP_ASKS = {"about us", "between us", "our friendship", "our history", "our story", "how do you feel about us", "what do you think of us",
            "tell me about us", "how long have we", "do you remember us", "what are we"};

    /** "What's my name", "what's my favourite food", "do you remember my dog", "what do you know about me", "what do you remember about us". */
    static List<String> recall(ServerPlayer p, String text) {
        String t = WispMemory.plain(text);
        for (String a : RECAP_ASKS) if (t.contains(a)) return relationship(p);
        List<Note> notes = notes(p);
        List<Note> told = new ArrayList<>();
        for (Note n : notes) if (!n.kind.equals("EVENT")) told.add(n);
        for (String a : ASK_NAME) if (t.contains(a)) {
            for (Note n : told) if (n.kind.equals("NAME")) return WispMind.L(WispLines.say(p, "recall_name", "value", cap(n.value)));
            return WispMind.L(WispLines.say(p, "recall_name", "value", p.getGameProfile().getName()), "Or tell me what you'd like me to call you: 'call me ...'.");
        }
        java.util.regex.Matcher fav = java.util.regex.Pattern.compile("(?:favou?rite|fav|fave) ([a-z]+(?: [a-z]+)?)").matcher(t);
        if (fav.find()) {
            String key = fav.group(1).replaceAll(" (?:is|again)$", "");
            for (Note n : told) if (n.kind.equals("FAV") && (n.key.equals(key) || key.startsWith(n.key))) return WispMind.L(cap(phrase(n)) + ". You told me " + ago(n.at) + ".");
            return WispMind.L(WispLines.say(p, "recall_unknown"));
        }
        // "do you remember my dog / that I like castles": anything told that shares a word with what they asked about
        List<String> words = new ArrayList<>();
        for (String w : t.split(" ")) if (w.length() >= 3 && !java.util.Set.of("you", "remember", "what", "know", "about", "that", "did", "tell", "told", "the", "and", "have", "anything", "everything", "recall").contains(w)) words.add(w);
        if (!words.isEmpty() && !t.contains("about me") && !t.contains("know me")) {
            for (Note n : notes) for (String w : words) if ((n.key + " " + n.value).contains(w)) return WispMind.L("I remember. " + cap(n.kind.equals("EVENT") ? n.value : phrase(n)) + ".");
            if (t.contains("remember")) return WispMind.L(WispLines.say(p, "recall_unknown"));
        }
        if (told.isEmpty()) return WispMind.L(WispLines.say(p, "recall_none"));
        List<String> out = new ArrayList<>();
        out.add(WispLines.say(p, "recall_intro"));
        Collections_shuffle(told, p.getRandom());
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < Math.min(4, told.size()); i++) b.append(i == 0 ? "" : i == Math.min(4, told.size()) - 1 ? ", and " : ", ").append(phrase(told.get(i)));
        out.add(cap(b.toString()) + ".");
        return out;
    }

    /** "What do you remember about us": how it feels about them, one thing they did together, one thing they told it. */
    static List<String> relationship(ServerPlayer p) {
        long now = p.serverLevel().getGameTime();
        List<Note> events = new ArrayList<>(), told = new ArrayList<>();
        for (Note n : notes(p)) {
            if (n.kind.equals("EVENT")) events.add(n);
            else if (!n.kind.equals("NAME")) told.add(n);
        }
        List<String> out = new ArrayList<>();
        out.add(WispFeelings.feeling(WispFeelings.tier(p, now)));
        if (!events.isEmpty()) out.add(WispLines.say(p, "recap_event", "value", events.get(p.getRandom().nextInt(events.size())).value));
        if (!told.isEmpty()) out.add(WispLines.say(p, "recap_told", "value", phrase(told.get(p.getRandom().nextInt(told.size())))));
        if (out.size() == 1) out.add(WispLines.say(p, "recap_short"));
        return WispMind.L(out.toArray(new String[0]));
    }

    private static <T> void Collections_shuffle(List<T> l, RandomSource r) {
        for (int i = l.size() - 1; i > 0; i--) java.util.Collections.swap(l, i, r.nextInt(i + 1));
    }

    /** "Forget what I told you" (everything they told it), "forget my name", "forget my favourite food". What happened between them it keeps. */
    static List<String> forget(ServerPlayer p, String text) {
        String t = WispMemory.plain(text);
        List<Note> notes = notes(p);
        if (t.contains("name")) {
            notes.removeIf(n -> n.kind.equals("NAME"));
            WispNames.set(p, null);
        }
        else if (t.contains("favourite") || t.contains("favorite") || t.contains("fav")) notes.removeIf(n -> n.kind.equals("FAV"));
        else if (t.contains("pet") || t.contains("dog") || t.contains("cat")) notes.removeIf(n -> n.kind.equals("PET"));
        else {
            notes.removeIf(n -> !n.kind.equals("EVENT"));
            WispNames.set(p, null);
        }
        save(p, notes);
        return WispMind.L(WispLines.say(p, "recall_forget"));
    }

    /** Now and then, something they told it, brought up (at most once an hour of real time); null if nothing to say. */
    static String callback(ServerPlayer p) {
        long now = System.currentTimeMillis();
        if (now - p.getPersistentData().getLong(CALLBACK) < 3_600_000L) return null;
        List<Note> told = new ArrayList<>();
        for (Note n : notes(p)) if (!n.kind.equals("EVENT") && !n.kind.equals("NAME") && now - n.at > 600_000L) told.add(n);       // not what they said ten minutes ago
        if (told.isEmpty()) return null;
        Note n = told.get(p.getRandom().nextInt(told.size()));
        String line = WispLines.say(p, "mem_" + n.kind.toLowerCase(Locale.ROOT), "value", n.kind.equals("PET") ? cap(n.value) : n.value, "key", n.key);
        if (line != null) p.getPersistentData().putLong(CALLBACK, now);
        return line;
    }

    /** Something about its player a wisp may tell another wisp, as a banter section ({@code ban_like}, ...) and the phrase for {@code {fact}}; null if nothing. */
    record Share(String section, String fact, String key) {}

    static Share shareable(ServerPlayer p, RandomSource r) {
        List<Share> out = new ArrayList<>();
        for (Note n : notes(p)) {
            switch (n.kind) {
                case "LIKE" -> out.add(new Share("ban_like", n.value.replace("your ", "their "), n.value));
                case "FAV" -> out.add(new Share("ban_like", n.value, n.value));
                case "HATE" -> out.add(new Share("ban_hate", n.value.replace("your ", "their "), n.value));
                case "PET" -> out.add(new Share("ban_pet", "a " + n.key + " named " + cap(n.value), n.key));
                case "GOAL" -> out.add(new Share("ban_goal", n.value.replace("your ", "their "), n.value));
                case "NAME" -> out.add(new Share("ban_name", cap(n.value), n.value));
                case "EVENT" -> {
                    if (n.key.equals("love")) out.add(new Share("ban_love", "", ""));
                    else if (n.key.startsWith("off_")) out.add(new Share("ban_offence", n.value, n.key));
                    else if (n.key.equals("boss")) out.add(new Share("ban_boss", n.value, n.value));
                }
                default -> {
                }
            }
        }
        return out.isEmpty() ? null : out.get(r.nextInt(out.size()));
    }

    /** What they both like, if anything (for {@code ban_both_like}). */
    static String common(ServerPlayer a, ServerPlayer b) {
        for (Note x : notes(a)) if (x.kind.equals("LIKE") || x.kind.equals("FAV")) for (Note y : notes(b)) if ((y.kind.equals("LIKE") || y.kind.equals("FAV")) && y.value.equals(x.value)) return x.value;
        return null;
    }

    /** When they were last here (real time, ms), kept on logout; 0 if never. */
    static long lastSeen(ServerPlayer p) {
        return p.getPersistentData().getLong(SEEN);
    }

    static void seen(ServerPlayer p) {
        p.getPersistentData().putLong(SEEN, System.currentTimeMillis());
    }

    /** A welcome back after a while away ({@code back_hours}, {@code back_days}, {@code back_long}), or null for a short break. */
    static String welcome(ServerPlayer p, long away) {
        long h = away / 3_600_000L;
        if (h < 4) return null;
        if (h < 48) return WispLines.say(p, "back_hours");
        if (h < 24 * 14) return WispLines.say(p, "back_days", "days", String.valueOf(h / 24));
        return WispLines.say(p, "back_long");
    }
}
