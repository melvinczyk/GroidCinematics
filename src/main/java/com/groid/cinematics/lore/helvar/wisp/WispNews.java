package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * What two wisps have to say to each other beyond their moods: the news of their players (a boss down, a death, an upgrade, a relic, a place, a find, a record),
 * rumours of a third player that got passed along, the standing between the pair (friends, rivals, mentor and pupil, neighbours, comrades: never anything
 * romantic), a greeting that fits how long since they last met, a callback to what they talked about last time, and a quarrel over whose human holds the better
 * record. Each exchange is a script from {@code wisp_lines_news.txt}: turns split by {@code ||}, the first spoken by the first wisp. {@link WispBanter} plays them.
 */
final class WispNews {
    private WispNews() {}

    /** The scripts to play, and whether the second wisp should speak first. */
    record Out(String[] script, boolean swap) {}

    private static final String NEWS = "GroidWispNews", HEARD = "GroidWispHeard", MET = "GroidWispNewsMet", ME = "@@ME@@", YOU = "@@YOU@@";
    private static final String[] TYPES = {"boss", "death", "upgrade", "relic", "place", "find", "record"};

    /** Something that happened to {@code p}: kept for a while to tell other wisps about. */
    static void add(ServerPlayer p, String type, String fact) {
        if (fact == null || fact.isBlank()) return;
        ListTag l = p.getPersistentData().getList(NEWS, Tag.TAG_COMPOUND);
        for (Tag t : l) if (((CompoundTag) t).getString("T").equals(type) && ((CompoundTag) t).getString("F").equals(fact)) return;
        CompoundTag c = new CompoundTag();
        c.putString("T", type);
        c.putString("F", fact);
        c.putLong("At", p.serverLevel().getGameTime());
        c.put("Told", new ListTag());
        l.add(c);
        while (l.size() > 8) l.remove(0);
        p.getPersistentData().put(NEWS, l);
    }

    private static String[] pick(ServerLevel level, String id, String... vars) {
        String[] v = java.util.Arrays.copyOf(vars, vars.length + 4);
        v[vars.length] = "me";
        v[vars.length + 1] = ME;
        v[vars.length + 2] = "you";
        v[vars.length + 3] = YOU;
        String line = WispLines.pick(id, 0, level.random, v);
        return line == null ? null : line.split(" \\|\\| ");
    }

    static String[] fill(String[] script, String me, String you) {
        String[] out = new String[script.length];
        for (int i = 0; i < script.length; i++) out[i] = script[i].replace(ME, me).replace(YOU, you);
        return out;
    }

    // ---------------------------------------------------------------- who met whom

    private record Met(long last, int count, String topic, String fact) {}

    private static Met met(ServerPlayer p, ServerPlayer other) {
        String s = p.getPersistentData().getCompound(MET).getString(other.getUUID().toString());
        if (s.isEmpty()) return new Met(0, 0, "", "");
        String[] f = s.split("\\|", 4);
        try {
            return new Met(Long.parseLong(f[0]), Integer.parseInt(f[1]), f.length > 2 ? f[2] : "", f.length > 3 ? f[3] : "");
        } catch (NumberFormatException e) {
            return new Met(0, 0, "", "");
        }
    }

    private static void remember(ServerPlayer p, ServerPlayer other, long now, String topic, String fact) {
        CompoundTag c = p.getPersistentData().getCompound(MET);
        Met m = met(p, other);
        c.putString(other.getUUID().toString(), now + "|" + (m.count + 1) + "|" + topic + "|" + fact.replace("|", " "));
        p.getPersistentData().put(MET, c);
    }

    private static void met(ServerPlayer a, ServerPlayer b, long now, String topic, String fact) {
        remember(a, b, now, topic, fact);
        remember(b, a, now, topic, fact);
    }

    // ---------------------------------------------------------------- the exchange

    /** The exchange for this meeting, or null to leave it to the usual banter. */
    static Out script(ServerLevel level, ServerPlayer pa, ServerPlayer pb) {
        if (pa == pb) return null;
        var r = level.random;
        long now = level.getGameTime();
        Met m = met(pa, pb);
        long gap = m.last == 0 ? -1 : now - m.last;
        if (gap > 48000) {
            String[] s = pick(level, "reunion_long", "days", String.valueOf(Math.max(2, gap / 24000)));
            if (s != null) {
                met(pa, pb, now, "", "");
                return new Out(s, false);
            }
        }
        if (gap >= 0 && gap < 24000 && r.nextInt(5) < 2) {
            String[] s = pick(level, "reunion_short");
            if (s != null) {
                met(pa, pb, now, m.topic, m.fact);
                return new Out(s, false);
            }
        }
        if (!m.topic.isEmpty() && r.nextInt(3) == 0) {
            String[] s = pick(level, "callback_" + m.topic, "fact", m.fact);
            if (s != null) {
                met(pa, pb, now, "", "");
                return new Out(s, false);
            }
        }
        if (r.nextInt(5) == 0) {
            Out o = records(level, pa, pb);
            if (o != null) {
                met(pa, pb, now, "record", "");
                return o;
            }
        }
        if (r.nextInt(10) < 6) {
            Out o = news(level, pa, pb, now);
            if (o != null) return o;
        }
        if (r.nextInt(2) == 0) {
            Out o = rumour(level, pa, pb, now);
            if (o != null) return o;
        }
        if (r.nextInt(10) < 6) {
            Out o = bond(level, pa, pb);
            if (o != null) {
                met(pa, pb, now, "", "");
                return o;
            }
        }
        return null;
    }

    /** News of the speaker's own player that the other wisp has not heard (either may be the teller). */
    private static Out news(ServerLevel level, ServerPlayer pa, ServerPlayer pb, long now) {
        CompoundTag mine = untold(pa, pb), theirs = untold(pb, pa);
        boolean swap = mine == null || theirs != null && level.random.nextInt(2) == 0;
        CompoundTag c = swap ? theirs : mine;
        if (c == null) return null;
        ServerPlayer teller = swap ? pb : pa, hearer = swap ? pa : pb;
        String type = c.getString("T"), fact = c.getString("F");
        String[] s = pick(level, "news_" + type, "fact", fact);
        if (s == null) return null;
        ListTag told = c.getList("Told", Tag.TAG_STRING);
        told.add(net.minecraft.nbt.StringTag.valueOf(hearer.getUUID().toString()));
        c.put("Told", told);
        hear(hearer, teller.getGameProfile().getName(), teller.getUUID().toString(), type, fact, 1);
        met(pa, pb, now, type, fact);
        return new Out(s, swap);
    }

    private static CompoundTag untold(ServerPlayer p, ServerPlayer to) {
        List<CompoundTag> fresh = new ArrayList<>();
        for (Tag t : p.getPersistentData().getList(NEWS, Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            boolean told = false;
            for (Tag u : c.getList("Told", Tag.TAG_STRING)) told |= u.getAsString().equals(to.getUUID().toString());
            if (!told) fresh.add(c);
        }
        return fresh.isEmpty() ? null : fresh.get(p.getRandom().nextInt(fresh.size()));
    }

    private static void hear(ServerPlayer p, String subject, String subjectId, String type, String fact, int hops) {
        if (subjectId.equals(p.getUUID().toString())) return;
        ListTag l = p.getPersistentData().getList(HEARD, Tag.TAG_COMPOUND);
        for (Tag t : l) if (((CompoundTag) t).getString("U").equals(subjectId) && ((CompoundTag) t).getString("F").equals(fact)) return;
        CompoundTag c = new CompoundTag();
        c.putString("S", subject);
        c.putString("U", subjectId);
        c.putString("T", type);
        c.putString("F", fact);
        c.putInt("H", hops);
        l.add(c);
        while (l.size() > 6) l.remove(0);
        p.getPersistentData().put(HEARD, l);
    }

    /** Something heard of a third player, passed on (and so a little bigger each time it is told). */
    private static Out rumour(ServerLevel level, ServerPlayer pa, ServerPlayer pb, long now) {
        ListTag l = pa.getPersistentData().getList(HEARD, Tag.TAG_COMPOUND);
        List<CompoundTag> ok = new ArrayList<>();
        for (Tag t : l) {
            CompoundTag c = (CompoundTag) t;
            String u = c.getString("U");
            if (!u.equals(pb.getUUID().toString()) && !u.equals(pa.getUUID().toString()) && c.getInt("H") < 3) ok.add(c);
        }
        if (ok.isEmpty()) return null;
        CompoundTag c = ok.get(level.random.nextInt(ok.size()));
        String[] s = pick(level, "rumour_" + c.getString("T"), "fact", c.getString("F"), "third", c.getString("S"));
        if (s == null) return null;
        hear(pb, c.getString("S"), c.getString("U"), c.getString("T"), c.getString("F"), c.getInt("H") + 1);
        l.remove(c);
        pa.getPersistentData().put(HEARD, l);
        met(pa, pb, now, c.getString("T"), c.getString("F"));
        return new Out(s, false);
    }

    // ---------------------------------------------------------------- the pair

    /** The standing between this pair: the more experienced wisp is the mentor and speaks first. */
    private static Out bond(ServerLevel level, ServerPlayer pa, ServerPlayer pb) {
        long ba = Math.max(0, WispCare.record(pa, "bosses")), bb = Math.max(0, WispCare.record(pb, "bosses"));
        String kind;
        boolean swap = false;
        if (Math.abs(ba - bb) >= 3) {
            kind = "mentor";
            swap = bb > ba;
        } else {
            long ta = WispCare.record(pa, "boss"), tb = WispCare.record(pb, "boss");
            if (ta > 0 && tb > 0 && Math.abs(ta - tb) <= 0.25 * Math.max(ta, tb)) kind = "rivals";
            else kind = new String[]{"friends", "neighbours", "comrades"}[Math.floorMod(pa.getUUID().hashCode() ^ pb.getUUID().hashCode(), 3)];
        }
        String[] s = pick(level, "bond_" + kind);
        return s == null ? null : new Out(s, swap);
    }

    // ---------------------------------------------------------------- records

    private static final String[][] KINDS = {{"boss", "boss_time"}, {"dive", "dive"}, {"life", "life"}, {"streak", "streak"}, {"bosses", "bosses"}};

    private static Out records(ServerLevel level, ServerPlayer pa, ServerPlayer pb) {
        List<String[]> both = new ArrayList<>();
        for (String[] k : KINDS) if (WispCare.has(pa, k[0]) && WispCare.has(pb, k[0]) && WispCare.record(pa, k[0]) != WispCare.record(pb, k[0])) both.add(k);
        if (both.isEmpty()) return null;
        String[] k = both.get(level.random.nextInt(both.size()));
        long a = WispCare.record(pa, k[0]), b = WispCare.record(pb, k[0]);
        boolean ahead = k[0].equals("boss") ? a < b : a > b;
        String[] s = pick(level, "ban_rec_" + k[1] + (ahead ? "_ahead" : "_behind"), "fact", String.valueOf(a), "fact2", String.valueOf(b));
        return s == null ? null : new Out(s, false);
    }

    /** Test aid: the types of news there are. */
    static String[] types() {
        return TYPES;
    }
}
