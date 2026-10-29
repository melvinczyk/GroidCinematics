package com.groid.cinematics.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * One boss fight: from the first blow a player lands to the boss's death, or to its abandonment. Every player who took health off it is in
 * {@link #hits}, however little (the rules in {@link BossRules} decide who it counts for); health lost to anything no player owns is {@link #env}.
 * Times are the wall clock, so a fight left to heal, or a boss left standing while its chunk is unloaded, keeps burning time.
 */
public final class Fight {
    /** One player's part: health taken off the boss, blows landed, and how often they died while it went on. */
    public static final class Hit {
        public final UUID id;
        public String name;
        public double damage;
        public int blows, deaths;
        /** Live only: the game tick of their last blow, so a blow that takes health off in two steps counts once. */
        transient long lastTick = -1;
        /** Live only: when they last died (ms, 0: not lately), so a fighter on the way back keeps the fight. */
        transient long diedAt;

        public Hit(UUID id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** The boss's registry id (a fight carried into a boss's next form takes the new form's). */
    public String boss;
    public final long start;
    /** When it ended (ms); 0 while it is going on. */
    public long end;
    public boolean killed;
    public float maxHealth;
    /** Whoever landed the killing blow (null: nobody, or it was abandoned), and what they held. */
    @Nullable public String finisher, weapon;
    public double env, healed;
    /** Read from the old KubeJS log, whose clock and damage counts are not to be trusted the way this mod's are. */
    public boolean legacy;
    public final List<Hit> hits = new ArrayList<>();
    /** Live only: the last time a player fought it, and since when everyone has been away (0: someone is here). */
    public long lastHit, goneSince;
    /** Where the fight started (null: not known yet): a player there is still in it, wherever the boss has flown or teleported. */
    @Nullable public net.minecraft.world.phys.Vec3 anchor;
    /** Live only: changed since it was last written onto the boss. */
    transient boolean dirty;

    public Fight(String boss, long start) {
        this.boss = boss;
        this.start = start;
        this.lastHit = start;
    }

    public long ms() {
        return Math.max(0, (end > 0 ? end : System.currentTimeMillis()) - start);
    }

    public Hit hit(UUID id, String name) {
        for (Hit h : hits) if (h.id.equals(id)) {
            h.name = name;
            return h;
        }
        Hit h = new Hit(id, name);
        hits.add(h);
        return h;
    }

    @Nullable
    public Hit of(UUID id) {
        for (Hit h : hits) if (h.id.equals(id)) return h;
        return null;
    }

    public double playerDamage() {
        double t = 0;
        for (Hit h : hits) t += h.damage;
        return t;
    }

    /** Most damage first; a tie goes by name, the way the website has always settled one (plain codepoint order). */
    public List<Hit> ranked() {
        List<Hit> out = new ArrayList<>(hits);
        out.sort(Comparator.comparingDouble((Hit h) -> -h.damage).thenComparing(h -> h.name));
        return out;
    }

    // ------------------------------------------------------------------ kept on the boss while it is fought (saved and loaded with it)

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("boss", boss);
        t.putLong("start", start);
        t.putLong("last", lastHit);
        t.putFloat("max", maxHealth);
        t.putDouble("env", env);
        t.putDouble("healed", healed);
        if (anchor != null) {
            t.putDouble("ax", anchor.x);
            t.putDouble("ay", anchor.y);
            t.putDouble("az", anchor.z);
        }
        ListTag l = new ListTag();
        for (Hit h : hits) {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", h.id);
            c.putString("name", h.name);
            c.putDouble("dmg", h.damage);
            c.putInt("blows", h.blows);
            c.putInt("deaths", h.deaths);
            l.add(c);
        }
        t.put("hits", l);
        return t;
    }

    public static Fight load(CompoundTag t) {
        Fight f = new Fight(t.getString("boss"), t.getLong("start"));
        f.lastHit = t.getLong("last");
        f.maxHealth = t.getFloat("max");
        f.env = t.getDouble("env");
        f.healed = t.getDouble("healed");
        if (t.contains("ax")) f.anchor = new net.minecraft.world.phys.Vec3(t.getDouble("ax"), t.getDouble("ay"), t.getDouble("az"));
        for (Tag x : t.getList("hits", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Hit h = new Hit(c.getUUID("id"), c.getString("name"));
            h.damage = c.getDouble("dmg");
            h.blows = c.getInt("blows");
            h.deaths = c.getInt("deaths");
            f.hits.add(h);
        }
        return f;
    }
}
