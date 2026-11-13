package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.memory.MemoryRealm;
import com.groid.cinematics.memory.OrbTier;
import com.groid.cinematics.memory.delve.SkillHold;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dev test (-Pautoshot=delveskills, Passive Skill Tree in libs/): the delve's skill hold (docs/delve/SKILL_HOLD.md). Learns real skills, enters a delve (the
 * tree must be held: no skills, no points, every attribute at its unskilled value), leaves by abandoning, by logging out and by dying,
 * and each time checks the skills, the points and every attribute are back exactly. Logged as {@code [memory-test] PASS|FAIL ...}.
 */
final class SkillHoldShots {
    private static Map<String, Double> bare, skilled;
    private static List<String> learned;
    private static int points;

    private SkillHoldShots() {}

    static void plan() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            MemoryShots.check("Passive Skill Tree is loaded", net.minecraftforge.fml.ModList.get().isLoaded("skilltree"));
            p.getServer().execute(() -> {
                try {
                    bare = attrs(p);
                    learn(p, 6);
                    skilled = attrs(p);
                    learned = ids(p);
                    points = points(p);
                    MemoryShots.check("learned " + learned.size() + " skills (" + learned + "), " + points + " points left; " + diff(bare, skilled) + " attributes changed",
                            learned.size() >= 3 && !diff(bare, skilled).equals("0"));
                } catch (ReflectiveOperationException e) {
                    MemoryShots.check("could not learn skills: " + e, false);
                }
            });
            return true;
        });
        AutoShot.wait(20);
        for (String exit : List.of("leave", "death", "logout", "crash")) {
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
                return true;
            });
            AutoShot.wait(140);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    try {
                        MemoryShots.check(exit + ": in a delve", MemoryRealm.delve(p) != null && p.level().dimension() == MemoryRealm.DIM);
                        MemoryShots.check(exit + ": the tree is held", SkillHold.held(p));
                        MemoryShots.check(exit + ": no skills learned while held (" + ids(p).size() + ")", ids(p).isEmpty());
                        MemoryShots.check(exit + ": no points while held (" + points(p) + ")", points(p) == 0);
                        if (exit.equals("leave")) {                                                             // Auto Leveling is barred from the realm (docs/delve/RATING.md)
                            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());
                            z.moveTo(p.getX(), p.getY(), p.getZ());
                            p.serverLevel().addFreshEntity(z);
                            boolean bonus = false;
                            for (Attribute a : ForgeRegistries.ATTRIBUTES)
                                if (z.getAttributes().hasAttribute(a) && z.getAttribute(a).getModifier(java.util.UUID.fromString("6a102cb4-d735-4cb7-8ab2-3d383219a44e")) != null) bonus = true;
                            MemoryShots.check("a zombie in the realm has no Auto Leveling level (" + z.getPersistentData().get("LEVEL") + ") and no bonus", !z.getPersistentData().contains("LEVEL") && !bonus);
                            z.discard();
                        }
                        List<String> left = treeModifiers(p);
                        MemoryShots.check(exit + ": no tree modifier left on the player (" + left + ")", left.isEmpty());
                        switch (exit) {                                                                         // only the hooks give the tree back: nothing here calls SkillHold
                            case "leave" -> MemoryRealm.leave(p);
                            case "death" -> {
                                p.kill();                                                                       // a second wind may catch the first
                                if (MemoryRealm.delve(p) != null) p.kill();
                            }
                            case "logout" -> {
                                MemoryRealm.loggedOut(p);
                                MemoryRealm.loggedIn(p);
                            }
                            default -> {                                                                        // a crash: the run forgotten, the player still in the realm
                                MemoryRealm.devCrash(p);
                                MemoryRealm.loggedIn(p);
                            }
                        }
                    } catch (ReflectiveOperationException e) {
                        MemoryShots.check(exit + ": " + e, false);
                    }
                });
                return true;
            });
            AutoShot.wait(80);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    try {
                        MemoryShots.check(exit + ": out of the realm", p.level().dimension() != MemoryRealm.DIM && MemoryRealm.delve(p) == null);
                        MemoryShots.check(exit + ": the hold is gone", !SkillHold.held(p));
                        MemoryShots.check(exit + ": the same skills are back (" + ids(p) + ")", ids(p).equals(learned));
                        MemoryShots.check(exit + ": the same points (" + points(p) + " of " + points + ")", points(p) == points);
                        Map<String, Double> now = attrs(p);
                        MemoryShots.check(exit + ": every attribute is back exactly (" + diffNames(skilled, now) + " differ)", diff(skilled, now).equals("0"));
                    } catch (ReflectiveOperationException e) {
                        MemoryShots.check(exit + ": " + e, false);
                    }
                });
                return true;
            });
            AutoShot.wait(20);
        }
        AutoShot.step((mc, p) -> {
            com.groid.cinematics.GroidCinematics.LOG.info("[memory-test] skill hold test done");
            return true;
        });
    }

    // ---- Passive Skill Tree by reflection, as SkillHold does ----

    private static Object skills(Player p) throws ReflectiveOperationException {
        return Class.forName("daripher.skilltree.capability.skill.PlayerSkillsProvider").getMethod("get", Player.class).invoke(null, p);
    }

    @SuppressWarnings("unchecked")
    private static List<String> ids(Player p) throws ReflectiveOperationException {
        Object s = skills(p);
        List<String> out = new ArrayList<>();
        for (Object k : (List<Object>) s.getClass().getMethod("getPlayerSkills").invoke(s)) out.add(k.getClass().getMethod("getId").invoke(k).toString());
        java.util.Collections.sort(out);
        return out;
    }

    private static int points(Player p) throws ReflectiveOperationException {
        Object s = skills(p);
        return (int) s.getClass().getMethod("getSkillPoints").invoke(s);
    }

    /** {@code n} skills that change an attribute (never a Curios slot), learned the way the tree's own screen does, with points to spare. */
    @SuppressWarnings("unchecked")
    private static void learn(ServerPlayer p, int n) throws ReflectiveOperationException {
        Object s = skills(p);
        s.getClass().getMethod("grantSkillPoints", int.class).invoke(s, n + 2);
        Map<?, ?> all = (Map<?, ?>) Class.forName("daripher.skilltree.data.reloader.SkillsReloader").getMethod("getSkills").invoke(null);
        int got = 0;
        for (Object skill : all.values()) {
            if (got >= n) break;
            boolean attr = false;
            for (Object b : (List<Object>) skill.getClass().getMethod("getBonuses").invoke(skill)) {
                String c = b.getClass().getName();
                if (c.endsWith(".AttributeBonus")) {
                    Object a = b.getClass().getMethod("getAttribute").invoke(b);
                    attr |= a != null && !a.getClass().getName().endsWith("SlotAttribute");
                }
            }
            if (!attr) continue;
            if ((boolean) s.getClass().getMethod("learnSkill", skill.getClass()).invoke(s, skill)) {
                skill.getClass().getMethod("learn", ServerPlayer.class, boolean.class).invoke(skill, p, true);
                got++;
            }
        }
    }

    /** The learned skills' attribute modifiers (attribute and id) still on {@code p}. */
    @SuppressWarnings("unchecked")
    private static List<String> treeModifiers(ServerPlayer p) throws ReflectiveOperationException {
        List<String> out = new ArrayList<>();
        for (String id : learned) {
            Object skill = Class.forName("daripher.skilltree.data.reloader.SkillsReloader").getMethod("getSkillById", net.minecraft.resources.ResourceLocation.class)
                    .invoke(null, new net.minecraft.resources.ResourceLocation(id));
            for (Object b : (List<Object>) skill.getClass().getMethod("getBonuses").invoke(skill)) {
                if (!b.getClass().getName().endsWith(".AttributeBonus")) continue;
                Attribute a = (Attribute) b.getClass().getMethod("getAttribute").invoke(b);
                var m = (net.minecraft.world.entity.ai.attributes.AttributeModifier) b.getClass().getMethod("getModifier").invoke(b);
                var in = a == null ? null : p.getAttribute(a);
                if (in != null && in.getModifier(m.getId()) != null) out.add(ForgeRegistries.ATTRIBUTES.getKey(a) + " " + m.getId());
            }
        }
        return out;
    }

    private static Map<String, Double> attrs(Player p) {
        Map<String, Double> out = new TreeMap<>();
        for (Attribute a : ForgeRegistries.ATTRIBUTES)
            if (p.getAttributes().hasAttribute(a)) out.put(String.valueOf(ForgeRegistries.ATTRIBUTES.getKey(a)), p.getAttributeValue(a));
        return out;
    }

    private static String diff(Map<String, Double> a, Map<String, Double> b) {
        return String.valueOf(diffList(a, b).size());
    }

    private static String diffNames(Map<String, Double> a, Map<String, Double> b) {
        List<String> d = diffList(a, b);
        return d.isEmpty() ? "none" : d.toString();
    }

    private static List<String> diffList(Map<String, Double> a, Map<String, Double> b) {
        List<String> out = new ArrayList<>();
        for (var e : a.entrySet()) {
            Double o = b.get(e.getKey());
            if (o == null || Math.abs(o - e.getValue()) > 1e-6) out.add(e.getKey() + " " + e.getValue() + "->" + o);
        }
        return out;
    }
}
