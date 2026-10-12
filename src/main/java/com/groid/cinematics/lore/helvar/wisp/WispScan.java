package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * What is around, asked for ({@link WispScanAsk} reads the question): one kind of mob ("any mutant skeletons?", "is the Wither around", "how many
 * zombies"), a class of them (bosses, minibosses, monsters, animals, players), or a threat report. It counts, says how far and which way, and lights up
 * the nearest few ordinary mobs; bosses and minibosses are never lit up (see {@link WispBosses#allowed}), only named, from further off.
 */
final class WispScan {
    private WispScan() {}

    /** How far it feels for ordinary mobs, and for bosses (which matter from further off). */
    static final double RANGE = 48, BOSS_RANGE = 128;

    /** What a named thing resolves to: a test for the mobs it means, a name to say it with, and whether it is bosses. */
    record Target(Predicate<LivingEntity> test, String name, boolean bosses, ServerPlayer player) {}

    /** The thing named, if it is surely a mob, a kind of mob or a player; null otherwise (then the question is not about the surroundings). */
    static Target target(ServerPlayer p, String what) {
        String w = WispKnowledge.words(what);
        switch (w) {
            case "boss", "big boss", "big bad", "bosses" -> {
                return new Target(e -> WispBosses.bossType(e.getType()) && !WispBosses.minibossType(e.getType()), "bosses", true, null);
            }
            case "miniboss", "mini boss", "mini-boss", "elite", "minibosses", "mini bosses", "mini-bosses", "elites" -> {
                return new Target(e -> WispBosses.minibossType(e.getType()), "minibosses", true, null);
            }
            case "monster", "mob", "hostile", "hostile mob", "enemy", "enemie", "bad guy", "anything", "something", "anything dangerou", "anything hostile", "baddie", "danger" -> {
                return new Target(e -> e.getType().getCategory() == MobCategory.MONSTER || e instanceof net.minecraft.world.entity.monster.Enemy, "hostile mobs", false, null);
            }
            case "animal", "creature", "critter", "passive mob" -> {
                return new Target(e -> e instanceof net.minecraft.world.entity.animal.Animal, "animals", false, null);
            }
            case "player", "people", "anyone", "anybody", "someone", "somebody", "person", "friend" -> {
                return new Target(e -> e instanceof ServerPlayer o && o != p && !o.isSpectator(), "players", false, null);
            }
            default -> {
            }
        }
        ServerPlayer named = WispPlayers.named(p, WispTalk.tokens(what));
        if (named != null) return new Target(e -> e == named, named.getGameProfile().getName(), false, named);
        EntityType<?> type = WispOpinion.names().get(w);
        if (type == null) return null;
        boolean boss = WispBosses.bossType(type);
        return new Target(e -> e.getType() == type, WispMind.nameOf(type), boss, null);
    }

    /** "Where is the army": his hosts on the march (nearest first, with how far and which way, and what they are after) and his camps in this world. */
    static List<String> army(ServerLevel level, ServerPlayer p) {
        List<String> out = new ArrayList<>();
        var hosts = new ArrayList<>(com.groid.cinematics.lore.helvar.army.HostDirector.data(level.getServer()).hosts);
        hosts.removeIf(h -> h.broken);
        if (level.dimension() == net.minecraft.world.level.Level.OVERWORLD && !hosts.isEmpty()) {
            hosts.sort((a, b) -> Double.compare(Math.hypot(a.x - p.getX(), a.z - p.getZ()), Math.hypot(b.x - p.getX(), b.z - p.getZ())));
            var h = hosts.get(0);
            int d = (int) Math.round(Math.hypot(h.x - p.getX(), h.z - p.getZ()));
            String after = p.getUUID().equals(h.player) ? "It's coming for you." : h.objective != null ? "It's marching on " + (h.objectiveName.isBlank() ? "a village" : h.objectiveName) + "." : "";
            out.add((d < 48 ? "Right here! " : "") + "His army is " + d + " blocks " + Wisps.compass(p, h.x, h.z) + "." + (after.isEmpty() ? "" : " " + after)
                    + (h.materialized ? " Go for the banner." : " Still a column on the road."));
            if (hosts.size() > 1) out.add("And " + (hosts.size() - 1) + " more host" + (hosts.size() == 2 ? "" : "s") + " out there.");
        }
        var camps = new ArrayList<com.groid.cinematics.lore.helvar.army.Camps.Camp>();
        for (var c : com.groid.cinematics.lore.helvar.army.Camps.data(level).camps) if (c.dim == level.dimension()) camps.add(c);
        if (!camps.isEmpty()) {
            camps.sort((a, b) -> Double.compare(a.pos.distSqr(p.blockPosition()), b.pos.distSqr(p.blockPosition())));
            var c = camps.get(0);
            out.add("Nearest war camp: " + (int) Math.round(Math.sqrt(c.pos.distSqr(p.blockPosition()))) + " blocks " + Wisps.compass(p, c.pos.getX(), c.pos.getZ()) + (camps.size() > 1 ? ", one of " + camps.size() + "." : "."));
        }
        if (out.isEmpty()) out.add(pick(level.random, "No army on the march. No camps either. Enjoy it.", "Nothing of his marching that I can feel. Quiet. For now.", "No host out. You'd hear the horn first, and so would I."));
        return out;
    }

    /** The answer, or null if this is not a surroundings question it can place. */
    static List<String> answer(ServerLevel level, ServerPlayer p, String text) {
        WispScanAsk.Q q = WispScanAsk.read(text);
        String where = q == null ? WispScanAsk.where(text) : null;
        if (q == null && where != null) q = new WispScanAsk.Q(WispScanAsk.Kind.ONE, where, false);
        if (q == null || q.kind() != WispScanAsk.Kind.ONE) return null;
        Target t = target(p, q.what());
        return t == null ? null : find(level, p, t, q.count());
    }

    /** Would {@link #answer} take this? (For the parser: a surroundings question outbids weaker readings, "is the wither around" is not a gift.) */
    static boolean asks(ServerPlayer p, String text) {
        WispScanAsk.Q q = WispScanAsk.read(text);
        if (q != null && q.kind() != WispScanAsk.Kind.ONE) return true;
        String where = q == null ? WispScanAsk.where(text) : null;
        String what = q != null ? q.what() : where;
        return what != null && target(p, what) != null;
    }

    private static List<String> find(ServerLevel level, ServerPlayer p, Target t, boolean count) {
        double range = t.bosses ? BOSS_RANGE : t.player != null ? 512 : RANGE;
        List<LivingEntity> found = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), e -> e != p && e.isAlive() && !(e instanceof Wisp) && t.test.test(e)));
        found.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        String name = t.name;
        var r = p.getRandom();
        if (found.isEmpty()) {
            if (t.player != null) return WispMind.L(name + " isn't anywhere near. " + (t.player.level() != level ? "Not even in this dimension." : "Over " + Math.round(t.player.distanceTo(p) / 10) * 10 + " blocks off."));
            if (t.name.equals("minibosses")) {
                return WispMind.L(pick(r,
                        "I checked the pack's miniboss list—none within " + (int) range + " blocks.",
                        "Ran through the miniboss list: nothing in range. Coast is clear.",
                        "No modded minibosses within " + (int) range + " blocks.",
                        "None of the pack's minibosses are within " + (int) range + " blocks."));
            }
            if (t.name.equals("bosses")) {
                return WispMind.L(pick(r,
                        "No bosses within " + (int) range + " blocks. Whatever's out there, it isn't here yet.",
                        "Nothing on the boss list that close. You're clear for " + (int) range + " blocks.",
                        "No full bosses in range—only minibosses or smaller."));
            }
            String none = name.toLowerCase(Locale.ROOT);
            return WispMind.L(pick(r, "No " + none + " within " + (int) range + " blocks.", "None. No " + none + " that I can feel.", "Not a single one. No " + none + " near you."));
        }
        LivingEntity first = found.get(0);
        String way = Math.round(first.distanceTo(p)) + " blocks " + Wisps.compass(p, first.getX(), first.getZ()) + updown(p, first);
        String one = first.getName().getString();
        List<String> out = new ArrayList<>();
        if (t.player != null) {
            out.add(name + " is " + way + ".");
            return out;
        }
        int n = found.size();
        boolean bossy = t.bosses || WispBosses.bossLike(first);
        if (t.name.equals("minibosses")) {
            out.add(nearestList("miniboss", "minibosses", found, p));
            out.add(tip(p, first, "scan_miniboss", one));                                     // what the pack recorded of it, else a written line
        } else if (bossy) {
            out.add(nearestList("boss", "bosses", found, p));
            out.add(tip(p, first, "scan_boss", one));                                         // it will not light one up: they can see a boss for themselves
        } else {
            if (count) out.add(n + " " + plural(name, n) + " within " + (int) range + " blocks. The nearest is " + way + ".");
            else out.add(n == 1 ? pick(r, "Yes. One, " + way + ".", "Just the one: " + way + ".") : n <= 4 ? "Yes, " + n + ". The nearest is " + way + "." : "Yes, lots: " + n + ". The nearest is " + way + ".");
            int lit = 0;
            for (LivingEntity e : found) if (lit < 3 && WispBosses.highlight(p, e, 200)) lit++;
            if (lit > 0 && r.nextInt(3) == 0) out.add(pick(r, "I've lit them up for you.", "They're glowing now. You're welcome."));
        }
        out.removeIf(java.util.Objects::isNull);
        return out;
    }

    /** The nearest few of a boss class, named with how far and which way: one line, up to three of them, then a count of the rest. */
    private static String nearestList(String one, String many, List<LivingEntity> found, ServerPlayer p) {
        LivingEntity f = found.get(0);
        String way = Math.round(f.distanceTo(p)) + " blocks " + Wisps.compass(p, f.getX(), f.getZ()) + updown(p, f);
        if (found.size() == 1) return "Nearest " + one + ": " + f.getName().getString() + ", " + way + ".";
        StringBuilder b = new StringBuilder(found.size() + " " + many + " in range. Closest: " + f.getName().getString() + ", " + way + ".");
        int shown = 0;
        for (int i = 1; i < found.size() && shown < 2; i++, shown++) {
            LivingEntity e = found.get(i);
            b.append(shown == 0 ? " Also " : " and ").append(e.getName().getString()).append(", ")
                    .append(Math.round(e.distanceTo(p))).append(" blocks ")
                    .append(Wisps.compass(p, e.getX(), e.getZ())).append(updown(p, e)).append('.');
        }
        if (found.size() > 3) b.append(" And ").append(found.size() - 3).append(" more.");
        return b.toString();
    }

    /** What the pack itself recorded of this mob ({@link WispKnow#tipFor}), or the Wisp's written line for the section if it has none. */
    private static String tip(ServerPlayer p, LivingEntity e, String section, String name) {
        var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        String line = id == null ? null : WispKnow.tipFor(id.toString(), WispLines.temper(p), p.getRandom());
        return line != null ? line.replace("{me}", WispRecall.call(p)) : WispLines.say(p, section, "name", name);
    }

    /** The bosses and minibosses within {@link #BOSS_RANGE}, for a threat report (named, never lit up). */
    static List<String> bosses(ServerLevel level, ServerPlayer p) {
        List<LivingEntity> found = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(BOSS_RANGE), e -> e.isAlive() && WispBosses.bossLike(e)));
        found.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        List<String> out = new ArrayList<>();
        for (LivingEntity e : found.subList(0, Math.min(2, found.size())))
            out.add((WispBosses.minibossType(e.getType()) ? "Miniboss: " : "Boss: ") + e.getName().getString() + ", " + Math.round(e.distanceTo(p)) + " blocks " + Wisps.compass(p, e.getX(), e.getZ()) + updown(p, e) + ".");
        return out;
    }

    /** The hostile mobs within 32 blocks by kind, most numerous first: "4 zombies, 2 skeletons, a creeper". */
    static String hostiles(ServerLevel level, ServerPlayer p) {
        java.util.Map<EntityType<?>, Integer> by = new java.util.LinkedHashMap<>();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(32), e -> e.isAlive() && !WispBosses.bossLike(e) && !(e instanceof Wisp)
                && (e.getType().getCategory() == MobCategory.MONSTER || e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == p)))
            by.merge(e.getType(), 1, Integer::sum);
        if (by.isEmpty()) return null;
        List<java.util.Map.Entry<EntityType<?>, Integer>> l = new ArrayList<>(by.entrySet());
        l.sort((a, b) -> b.getValue() - a.getValue());
        List<String> bits = new ArrayList<>();
        int rest = 0;
        for (int i = 0; i < l.size(); i++) {
            if (i >= 3) {
                rest += l.get(i).getValue();
                continue;
            }
            int c = l.get(i).getValue();
            bits.add((c == 1 ? "a " : c + " ") + plural(WispMind.nameOf(l.get(i).getKey()).toLowerCase(Locale.ROOT), c));
        }
        return "Within 32 blocks: " + String.join(", ", bits) + (rest > 0 ? ", and " + rest + " more" : "") + ".";
    }

    private static String updown(ServerPlayer p, LivingEntity e) {
        double dy = e.getY() - p.getY();
        return dy > 8 ? ", above you" : dy < -8 ? ", below you" : "";
    }

    private static String plural(String n, int c) {
        return c == 1 || n.endsWith("s") ? n : n.endsWith("y") && !n.endsWith("ey") ? n.substring(0, n.length() - 1) + "ies" : n + "s";
    }

    private static String pick(net.minecraft.util.RandomSource r, String... s) {
        return s[r.nextInt(s.length)];
    }
}
