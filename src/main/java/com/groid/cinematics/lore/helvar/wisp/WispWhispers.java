package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Small pieces of what the Wisp knows, let slip where they belong ({@code wisp_whispers.txt}: {@code id|trigger|gate|title}; the words are {@code frag_<id>} in
 * {@code wisp_lines_whisper.txt}). Three kinds: a <b>place</b> (the first time they walk into it), an <b>echo</b> (near a boss's lair, a little further each visit: the
 * lines are tiers) and a <b>night</b> one (after dark, one a night). Each is held back until its gate is open (a boss they have beaten, the Nether or the End
 * visited) so nothing is told before they have earned it. What it has said is kept as a journal they can ask for ("what have you told me").
 */
final class WispWhispers {
    private WispWhispers() {}

    private record Def(String id, String kind, String key, List<String> gates, String title) {}

    private static final List<Def> DEFS = new ArrayList<>();
    private static final String HEARD = "GroidWispFrag", ECHO = "GroidWispEcho", NIGHT = "GroidWispFragNight";
    private static final Map<String, Long> COOL = new HashMap<>();

    static {
        try (InputStream in = WispWhispers.class.getResourceAsStream("/assets/groidcinematics/wisp_whispers.txt")) {
            if (in != null)
                for (String raw : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                    String l = raw.strip();
                    if (l.isEmpty() || l.startsWith("#")) continue;
                    String[] f = l.split("\\|", 4);
                    if (f.length < 4) continue;
                    String t = f[1].trim();
                    String kind = t.equals("night") ? "night" : t.startsWith("place:") ? "place" : t.startsWith("echo:") ? "echo" : null;
                    if (kind == null) continue;
                    List<String> gates = new ArrayList<>();
                    for (String g : f[2].trim().split(",")) if (!g.isBlank() && !g.trim().equals("-")) gates.add(g.trim());
                    DEFS.add(new Def(f[0].trim(), kind, t.contains(":") ? t.substring(t.indexOf(':') + 1).trim() : "", gates, f[3].trim()));
                }
        } catch (java.io.IOException ignored) {
        }
    }

    private static boolean open(ServerPlayer p, Def d) {
        for (String g : d.gates) {
            if (g.startsWith("boss:") ? !WispProgress.felled(p, g.substring(5)) : g.equals("nether") ? !WispLoreGate.been(p, "nether") : g.equals("end") && !WispLoreGate.been(p, "end")) return false;
        }
        return true;
    }

    private static boolean heard(ServerPlayer p, String id) {
        for (Tag t : p.getPersistentData().getList(HEARD, Tag.TAG_STRING)) if (t.getAsString().equals(id)) return true;
        return false;
    }

    private static void mark(ServerPlayer p, String id) {
        ListTag l = p.getPersistentData().getList(HEARD, Tag.TAG_STRING);
        l.add(StringTag.valueOf(id));
        p.getPersistentData().put(HEARD, l);
    }

    /** Not a moment to speak: hurt, in a fight, or something hunting them. */
    private static boolean unsafe(ServerLevel level, ServerPlayer p) {
        return p.getHealth() < p.getMaxHealth() * 0.5F || WispFights.inFight(p, level.getGameTime())
                || !level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), m -> m.isAlive() && m.getTarget() == p).isEmpty();
    }

    private static boolean say(ServerPlayer p, String line) {
        return line != null && Wisps.remarkAs(WispBrain.LORE, p, 1.0, 40, line);
    }

    /** Every two seconds per player. */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        if (DEFS.isEmpty() || WispBrain.paused(p, WispBrain.LORE, now) || unsafe(level, p)) return;
        if (now % 100 < 40) place(level, p);
        else if (now % 80 < 40) echo(level, p, now);
        else night(level, p, now);
    }

    private static String article(String s) {
        return (("aeiou".indexOf(s.charAt(0)) >= 0) ? "an " : "a ") + s;
    }

    private static void place(ServerLevel level, ServerPlayer p) {
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Structure s : level.structureManager().getAllStructuresAt(p.blockPosition()).keySet()) {
            var key = reg.getKey(s);
            if (key == null) continue;
            String path = key.getPath();
            for (Def d : DEFS) {
                if (!d.kind.equals("place") || !path.contains(d.key) || heard(p, d.id)) continue;
                if (!open(p, d)) continue;
                if (say(p, WispLines.say(p, "frag_" + d.id))) {
                    mark(p, d.id);
                    WispNews.add(p, "place", article(d.key.replace('_', ' ')));
                }
                return;
            }
        }
    }

    private static void echo(ServerLevel level, ServerPlayer p, long now) {
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(40), e -> e.isAlive() && !(e instanceof net.minecraft.world.entity.player.Player) && WispBosses.bossLike(e));
        if (near.isEmpty()) return;
        CompoundTag counts = p.getPersistentData().getCompound(ECHO);
        for (LivingEntity e : near) {
            var key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
            if (key == null) continue;
            String path = key.getPath().toLowerCase(Locale.ROOT);
            for (Def d : DEFS) {
                if (!d.kind.equals("echo") || !path.contains(d.key) || !open(p, d)) continue;
                String ck = p.getUUID() + d.id;
                if (now < COOL.getOrDefault(ck, 0L)) continue;
                int tier = counts.getInt(d.id);
                String line = WispLines.pickTier("frag_" + d.id, tier);
                if (line == null) continue;                                                           // all its tiers said
                if (!say(p, line.replace("{me}", WispRecall.call(p)))) return;
                COOL.put(ck, now + 20L * 60 * 6);
                counts.putInt(d.id, tier + 1);
                p.getPersistentData().put(ECHO, counts);
                if (tier == 0) mark(p, d.id);
                return;
            }
        }
    }

    private static void night(ServerLevel level, ServerPlayer p, long now) {
        if (level.dimension() != Level.OVERWORLD) return;
        long t = level.getDayTime();
        if (t % 24000 < 13500 || t % 24000 > 22500 || !level.canSeeSky(p.blockPosition())) return;
        long day = t / 24000;
        CompoundTag d = p.getPersistentData();
        if (d.contains(NIGHT) && d.getLong(NIGHT) == day) return;
        List<Def> ok = new ArrayList<>();
        for (Def x : DEFS) if (x.kind.equals("night") && !heard(p, x.id) && open(p, x)) ok.add(x);
        if (ok.isEmpty()) return;
        Def pick = ok.get(level.random.nextInt(ok.size()));
        if (level.random.nextInt(4) != 0) return;                                                     // not every night, not at the same moment
        if (say(p, WispLines.say(p, "frag_" + pick.id))) {
            d.putLong(NIGHT, day);
            mark(p, pick.id);
        }
    }

    // ---------------------------------------------------------------- the journal

    static boolean asksJournal(String text) {
        String t = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z ]", " ").replaceAll("\\s+", " ").trim();
        return t.contains("journal") || t.matches(".*\\bwhat (have|has) you (told|whispered|taught|said)\\b.*") || t.matches(".*\\bwhat did you (tell|whisper|teach) me\\b.*") || t.contains("lore so far") || t.contains("what have i learned") || t.contains("things you told me");
    }

    /** The titles of what it has told them, and how much it still has to say (not what). */
    static String journal(ServerPlayer p) {
        List<String> got = new ArrayList<>();
        int waiting = 0;
        for (Def d : DEFS) {
            if (heard(p, d.id)) got.add(d.title);
            else if (!open(p, d)) waiting++;
        }
        if (got.isEmpty()) {
            String line = WispLines.say(p, "journal_none");
            return line != null ? line : "Nothing yet. I only say what the place makes me remember, and we haven't been anywhere that did.";
        }
        String more = waiting > 0 ? " There are " + (waiting == 1 ? "a thing" : "things") + " I can't say yet. Not until you've seen more." : "";
        return "I've told you about: " + String.join(", ", got) + "." + more;
    }
}
