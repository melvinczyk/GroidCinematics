package com.groid.cinematics.board;

import com.groid.cinematics.boss.BossLedger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What the projector's ticker and Records tab show: the newest records, first kills and new champions, newest first. Also each player's
 * records that fell while they were offline, told to them when they next log in ({@link Rivalry#login}).
 */
public final class BoardFeed extends SavedData {
    public static final int RECORD = 0, FIRST = 1, CHAMPION = 2, MAX = 40;

    /** {@code kind}; who did it; the boss (empty for a champion); the new time in ms (-1 none); whom it was taken from and their time; when. */
    public record Event(int kind, String who, UUID id, String boss, long ms, String from, long fromMs, long at) {
        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putInt("kind", kind);
            t.putString("who", who);
            t.putUUID("id", id);
            t.putString("boss", boss);
            t.putLong("ms", ms);
            t.putString("from", from);
            t.putLong("fromMs", fromMs);
            t.putLong("at", at);
            return t;
        }

        static Event load(CompoundTag t) {
            return new Event(t.getInt("kind"), t.getString("who"), t.getUUID("id"), t.getString("boss"), t.getLong("ms"), t.getString("from"), t.getLong("fromMs"), t.getLong("at"));
        }
    }

    private final List<Event> events = new ArrayList<>();
    private final Map<UUID, List<Event>> lost = new HashMap<>();
    private int version;

    public static BoardFeed of(MinecraftServer s) {
        BoardFeed f = s.overworld().getDataStorage().computeIfAbsent(BoardFeed::load, BoardFeed::new, "groidcinematics_board_feed");
        if (f.events.isEmpty()) f.seed();
        return f;
    }

    /** A new world (or one from before the feed): the records and first kills the ledger already knows, oldest first. */
    private void seed() {
        var l = com.groid.cinematics.boss.BossFights.ledger();
        List<Event> out = new ArrayList<>();
        for (BossLedger.BossSum b : l.summary(com.groid.cinematics.boss.BossFights.CATALOGUE).bosses().values()) {
            if (!b.pioneers.isEmpty() && b.pioneerAt > 0) out.add(new Event(FIRST, l.name(b.pioneers.get(0)), b.pioneers.get(0), b.id, -1, "", -1, b.pioneerAt));
            List<UUID> s = b.soloists();
            if (s.isEmpty()) continue;
            BossLedger.Record r = b.players.get(s.get(0));
            if (r.solo != Long.MAX_VALUE && r.soloAt > 0) out.add(new Event(RECORD, l.name(s.get(0)), s.get(0), b.id, r.solo, "", -1, r.soloAt));
        }
        out.sort(java.util.Comparator.comparingLong(Event::at));
        for (Event e : out) add(e);
    }

    public void add(Event e) {
        if (!e.boss().isEmpty() && com.groid.cinematics.boss.BossRoster.tier(e.boss()) < 1) return;   // minibosses are not on the board
        events.add(0, e);
        while (events.size() > MAX) events.remove(events.size() - 1);
        version++;
        setDirty();
    }

    public List<Event> events() {
        return events;
    }

    /** {@code e} took a record from {@code from}, who was offline. */
    public void lostWhileAway(UUID from, Event e) {
        lost.computeIfAbsent(from, k -> new ArrayList<>()).add(e);
        setDirty();
    }

    /** What {@code id} lost while away, cleared. */
    public List<Event> takeLost(UUID id) {
        List<Event> l = lost.remove(id);
        if (l != null) setDirty();
        return l == null ? List.of() : l;
    }

    public int version() {
        return version;
    }

    static BoardFeed load(CompoundTag t) {
        BoardFeed f = new BoardFeed();
        for (Tag x : t.getList("events", Tag.TAG_COMPOUND)) f.events.add(Event.load((CompoundTag) x));
        CompoundTag lost = t.getCompound("lost");
        for (String k : lost.getAllKeys()) {
            List<Event> l = new ArrayList<>();
            for (Tag x : lost.getList(k, Tag.TAG_COMPOUND)) l.add(Event.load((CompoundTag) x));
            f.lost.put(UUID.fromString(k), l);
        }
        return f;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        ListTag ev = new ListTag();
        for (Event e : events) ev.add(e.save());
        t.put("events", ev);
        CompoundTag lt = new CompoundTag();
        lost.forEach((u, l) -> {
            ListTag x = new ListTag();
            for (Event e : l) x.add(e.save());
            lt.put(u.toString(), x);
        });
        t.put("lost", lt);
        return t;
    }
}
