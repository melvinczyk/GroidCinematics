package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * The Wisp looking after them: it saw how they died and tells them (what killed them, what they dropped and where, how to beat it next time, and a gentler word
 * the more often it happens in a row); it warns before their armour breaks (louder for a rare or mended piece); and it keeps their personal records (fastest boss,
 * deepest dive, longest life, longest kill run, bosses beaten), bragging when one is beaten and teasing when it is close. Lines are in {@code wisp_lines_care.txt}.
 */
public final class WispCare {
    private WispCare() {}

    private static final String PENDING = "GroidWispAutopsy", DEATHS = "GroidWispDeathKinds", TIMES = "GroidWispDeathTimes", REC = "GroidWispRecords", LIFE = "GroidWispLifeStart";
    private static final Map<UUID, Float> HP = new HashMap<>();                        // health before the last hit
    private static final Map<UUID, List<ItemStack>> DROPPED = new HashMap<>();
    private static final Map<Integer, Integer> WARNED = new HashMap<>();                  // per player and slot: the level (25 or 10) already warned about
    private static final Map<UUID, String> HELD_OVER = new HashMap<>();                // a warning that waited for a fight to end

    // ---------------------------------------------------------------- how they died

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) HP.put(p.getUUID(), p.getHealth());
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        List<ItemStack> l = new ArrayList<>();
        for (ItemEntity i : e.getDrops()) l.add(i.getItem().copy());
        DROPPED.put(p.getUUID(), l);
    }

    private static String klass(DamageSource src) {
        var k = src.getEntity();
        if (k instanceof net.minecraft.world.entity.player.Player) return "player";
        if (k instanceof net.minecraft.world.entity.LivingEntity le) return WispBosses.bossLike(le) ? "boss" : "mob";
        return switch (src.type().msgId()) {
            case "fall", "flyIntoWall" -> "fall";
            case "lava" -> "lava";
            case "inFire", "onFire", "hotFloor" -> "fire";
            case "drown" -> "drown";
            case "outOfWorld", "genericKill" -> "void";
            case "explosion", "explosion.player" -> "explosion";
            case "starve" -> "starve";
            case "magic", "indirectMagic", "wither" -> "magic";
            default -> "other";
        };
    }

    /** Which tip fits: the mob's own (creeper, skeleton...) else the kind of death. */
    private static String tipKey(DamageSource src, String klass) {
        var k = src.getEntity();
        if (k != null && !klass.equals("player")) {
            var key = ForgeRegistries.ENTITY_TYPES.getKey(k.getType());
            String path = key == null ? "" : key.getPath();
            if (klass.equals("boss")) return "boss";
            for (String m : new String[]{"creeper", "skeleton", "zombie", "spider", "enderman"}) if (path.contains(m)) return m;
            return "other";
        }
        return klass;
    }

    private static String killerName(DamageSource src, String klass) {
        var k = src.getEntity();
        if (klass.equals("player")) return k.getName().getString();
        if (k != null) return "a " + WispText.mob(WispMind.nameOf(k.getType()));
        return switch (klass) {
            case "fall" -> "a fall";
            case "lava" -> "lava";
            case "fire" -> "fire";
            case "drown" -> "drowning";
            case "void" -> "the void";
            case "explosion" -> "an explosion";
            case "starve" -> "hunger";
            case "magic" -> "magic";
            default -> "something";
        };
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !com.groid.cinematics.CineConfig.WISP.get()) return;
        DamageSource src = e.getSource();
        String klass = klass(src);
        String tip = tipKey(src, klass);
        long now = p.serverLevel().getGameTime();
        CompoundTag d = p.getPersistentData();
        CompoundTag kinds = d.getCompound(DEATHS);
        int times = kinds.getInt(tip) + 1;
        kinds.putInt(tip, times);
        d.put(DEATHS, kinds);
        ListTag t = d.getList(TIMES, Tag.TAG_LONG);
        t.add(LongTag.valueOf(now));
        while (t.size() > 8) t.remove(0);
        d.put(TIMES, t);
        long life = now - d.getLong(LIFE);
        boolean best = life >= 20L * 60 * 20 && life > rec(p).getLong("life");
        if (best) rec(p).putLong("life", life);
        CompoundTag a = new CompoundTag();
        a.putString("K", klass);
        a.putString("Tip", tip);
        var killer = src.getEntity();
        var kid = killer == null ? null : ForgeRegistries.ENTITY_TYPES.getKey(killer.getType());
        a.putString("Mob", kid == null || klass.equals("player") ? "" : kid.toString());
        a.putString("Who", killerName(src, klass));
        a.putInt("N", times);
        a.putString("Hp", String.valueOf(Math.max(1, Math.round(HP.getOrDefault(p.getUUID(), 6F) / 2F))));
        ItemStack held = p.getMainHandItem();
        a.putString("Held", held.isEmpty() ? "" : held.getHoverName().getString());
        a.putBoolean("LowHp", HP.getOrDefault(p.getUUID(), 20F) <= 6F);
        a.putBoolean("BestLife", best);
        a.putLong("LifeMin", life / 1200);
        a.putInt("Streak", recentDeaths(p, now));
        a.putLong("At", Long.MAX_VALUE);
        d.put(PENDING, a);
        WispNews.add(p, "death", klass.equals("mob") || klass.equals("boss") ? plain(a.getString("Who")) : a.getString("Who"));
    }

    private static String plain(String s) {
        return WispText.plain(s);
    }

    /** Deaths in the last twenty minutes (this one included). */
    private static int recentDeaths(ServerPlayer p, long now) {
        int n = 0;
        for (Tag t : p.getPersistentData().getList(TIMES, Tag.TAG_LONG)) if (now - ((LongTag) t).getAsLong() < 20L * 60 * 20) n++;
        return n;
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.isEndConquered()) return;
        CompoundTag d = p.getPersistentData();
        d.putLong(LIFE, p.serverLevel().getGameTime());
        if (d.contains(PENDING)) d.getCompound(PENDING).putLong("At", p.serverLevel().getGameTime() + 100);
    }

    @SubscribeEvent
    public static void joined(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getPersistentData().getLong(LIFE) == 0) p.getPersistentData().putLong(LIFE, p.serverLevel().getGameTime());
    }

    /** What they lost: the best few things, then "and 3 more things". */
    private static String lost(List<ItemStack> items) {
        List<ItemStack> keep = new ArrayList<>();
        for (ItemStack s : items) if (!s.isEmpty() && worth(s) > 0) keep.add(s);
        if (keep.isEmpty()) return null;
        keep.sort((x, y) -> Integer.compare(worth(y), worth(x)));
        StringBuilder b = new StringBuilder();
        int shown = Math.min(3, keep.size());
        for (int i = 0; i < shown; i++) {
            ItemStack s = keep.get(i);
            if (i > 0) b.append(i == shown - 1 && keep.size() == shown ? " and " : ", ");
            String name = s.getHoverName().getString();
            b.append(s.getCount() > 1 ? s.getCount() + " " : "a ").append(isGear(s) ? WispText.equip(name) : WispText.item(name));
        }
        int rest = keep.size() - shown;
        if (rest > 0) b.append(" and ").append(rest).append(rest == 1 ? " more thing" : " more things");
        return b.toString();
    }

    private static boolean isGear(ItemStack s) {
        return s.isDamageableItem() || s.getItem() instanceof ArmorItem || s.isEnchanted();
    }

    private static int worth(ItemStack s) {
        String n = ForgeRegistries.ITEMS.getKey(s.getItem()) == null ? "" : ForgeRegistries.ITEMS.getKey(s.getItem()).getPath();
        int w = 0;
        if (s.getRarity().ordinal() >= Rarity.RARE.ordinal() || epic(s)) w += 100;
        if (s.isEnchanted()) w += 60;
        if (n.contains("netherite") || n.contains("totem") || n.equals("elytra") || n.contains("ancient_debris")) w += 80;
        if (n.contains("diamond") || n.contains("emerald") || n.contains("gold") && !n.contains("golden_apple")) w += 40;
        if (s.isDamageableItem() && w == 0 && !n.contains("wooden") && !n.contains("stone") && !n.contains("leather")) w += 15;
        if (n.contains("iron_ingot") || n.contains("golden_apple") || n.contains("ender_pearl") || n.contains("shulker")) w += 20;
        return w;
    }

    /** Is it a rare or better piece (vanilla rarity, or an Apotheosis affix rarity of epic and up)? */
    static boolean epic(ItemStack s) {
        if (s.getRarity().ordinal() >= Rarity.EPIC.ordinal()) return true;
        CompoundTag t = s.getTag();
        if (t == null || !t.contains("affix_data")) return false;
        String r = t.getCompound("affix_data").getString("rarity").toLowerCase(Locale.ROOT);
        return r.contains("epic") || r.contains("mythic") || r.contains("ancient");
    }

    /** Said a few seconds after they respawn: how it happened, what is lost and where, how to beat it, and a word if it keeps happening. */
    static void autopsy(ServerLevel level, ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(PENDING)) return;
        CompoundTag a = d.getCompound(PENDING);
        long now = level.getGameTime();
        if (now < a.getLong("At")) return;
        d.remove(PENDING);
        String klass = a.getString("K"), who = a.getString("Who");
        var r = level.random;
        Wisps.Grave g = Wisps.grave(p);
        String where = g == null ? "" : orEmpty(Wisps.where(p, g.dim(), g.at()));
        List<String> out = new ArrayList<>();
        String head = WispLines.say(p, "autopsy_" + klass, "killer", who, "hp", a.getString("Hp"), "where", where);
        if (head == null) head = WispLines.say(p, "autopsy_other", "killer", who, "hp", a.getString("Hp"), "where", where);
        if (a.getInt("N") >= 3 && r.nextInt(2) == 0) head = WispLines.say(p, "autopsy_repeat", "killer", plain(who), "count", String.valueOf(a.getInt("N")));
        if (head != null) out.add(head);
        WispWounds.Share share = WispWounds.share(p, now);                             // what share of the killing each thing did
        if (share != null && share.second() != null)
            out.add(WispLines.say(p, "autopsy_share", "top", share.top(), "pct", String.valueOf(share.pct()), "second", share.second(), "spct", String.valueOf(share.secondPct())));
        WispWounds.clear(p);
        String held = a.getString("Held");
        if (a.getBoolean("LowHp") && r.nextInt(3) == 0) out.add(WispLines.say(p, "autopsy_lowhp"));
        else if (held.isEmpty() && r.nextInt(3) == 0) out.add(WispLines.say(p, "autopsy_bare"));
        else if (!held.isEmpty() && r.nextInt(3) == 0) out.add(WispLines.say(p, "autopsy_held", "held", WispText.equip(held)));
        List<ItemStack> dropped = DROPPED.remove(p.getUUID());
        String lost = dropped == null ? null : lost(dropped);
        if (lost != null) out.add(WispLines.say(p, "autopsy_lost", "lost", lost, "where", where.isEmpty() ? "close by" : where));
        else if (dropped != null) out.add(WispLines.say(p, "autopsy_lost_none"));
        String mobTip = a.getString("Mob").isEmpty() ? null : WispKnow.tipFor(a.getString("Mob"), WispLines.temper(p), r);           // what it knows of that very mob, from the pack's own data
        if (r.nextInt(100) < (a.getInt("N") >= 2 ? 90 : 65)) out.add(mobTip != null && r.nextInt(100) < 70 ? mobTip : WispLines.say(p, "counter_" + a.getString("Tip")));
        int streak = a.getInt("Streak");
        if (streak >= 2) out.add(WispLines.say(p, "tilt_" + Math.min(streak, 5), "count", String.valueOf(streak), "killer", plain(who)));
        if (a.getBoolean("BestLife")) out.add(WispLines.say(p, "rec_life", "minutes", String.valueOf(a.getLong("LifeMin"))));
        out.removeIf(s -> s == null || s.isEmpty());
        if (out.isEmpty() || !Wisps.remarkAs(WispBrain.QUIPS, p, 1.0, 5, out.get(0))) return;
        Wisp w = Wisps.existing(level, p);
        if (w != null) for (int i = 1; i < out.size(); i++) w.tell(out.get(i), false);
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    // ---------------------------------------------------------------- armour

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** Every two seconds per player: a worn piece nearly gone. Said afterwards if a fight is on. */
    static void armor(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        boolean fight = WispFights.inFight(p, now);
        String held = HELD_OVER.get(p.getUUID());
        if (held != null && !fight) {
            HELD_OVER.remove(p.getUUID());
            Wisps.remark(p, 0.6, 40, held);
            return;
        }
        for (EquipmentSlot slot : ARMOR) {
            ItemStack s = p.getItemBySlot(slot);
            int key = p.getUUID().hashCode() * 31 + slot.ordinal();
            if (s.isEmpty() || !s.isDamageableItem()) {
                WARNED.remove(key);
                continue;
            }
            int left = Math.round(100F * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage());
            if (left > 40) {
                WARNED.remove(key);
                continue;
            }
            int level2 = left <= 10 ? 10 : left <= 25 ? 25 : 0;
            if (level2 == 0 || WARNED.getOrDefault(key, 100) <= level2) continue;
            boolean good = epic(s) || EnchantmentHelper.getTagEnchantmentLevel(Enchantments.MENDING, s) > 0 || EnchantmentHelper.getTagEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, s) >= 3;
            String name = WispText.equip(s.getHoverName().getString());
            String id = (level2 == 10 ? "armor_crit" : "armor_low") + (good ? "_epic" : "");
            String line = WispLines.say(p, id, "item", name, "pct", String.valueOf(left));
            if (line == null) return;
            ItemStack spare = spareFor(p, slot, s);
            if (spare != null && level.random.nextInt(2) == 0) line += " " + WispLines.say(p, "armor_spare", "item", name, "spare", WispText.equip(spare.getHoverName().getString()));
            else if (level2 == 25 && level.random.nextInt(3) == 0) line += " " + WispLines.say(p, "armor_repair_pack");
            WARNED.put(key, level2);
            if (fight) {
                HELD_OVER.put(p.getUUID(), WispLines.say(p, "armor_after") + " " + line);
                return;
            }
            Wisps.remarkAs(WispBrain.QUIPS, p, 0.8, 30, line);
            return;
        }
    }

    private static ItemStack spareFor(ServerPlayer p, EquipmentSlot slot, ItemStack worn) {
        float wf = (worn.getMaxDamage() - worn.getDamageValue()) / (float) Math.max(1, worn.getMaxDamage());
        for (ItemStack s : p.getInventory().items) {
            if (!(s.getItem() instanceof ArmorItem a) || a.getEquipmentSlot() != slot) continue;
            float f = (s.getMaxDamage() - s.getDamageValue()) / (float) Math.max(1, s.getMaxDamage());
            if (f > wf + 0.3F) return s;
        }
        return null;
    }

    // ---------------------------------------------------------------- relics

    /** A relic from the pack's relic mods that they have not had before: a word, and news for the other wisps. What they already held when it first looked is not announced. */
    static void relics(ServerLevel level, ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        boolean first = !d.contains("GroidWispRelics");
        ListTag seen = d.getList("GroidWispRelics", Tag.TAG_STRING);
        for (ItemStack s : p.getInventory().items) {
            if (s.isEmpty()) continue;
            var key = ForgeRegistries.ITEMS.getKey(s.getItem());
            if (key == null || !(key.getNamespace().equals("relics") || key.getNamespace().equals("marrelics") || key.getNamespace().equals("morerelics"))) continue;
            String id = key.toString();
            boolean known = false;
            for (Tag t : seen) known |= t.getAsString().equals(id);
            if (known) continue;
            seen.add(net.minecraft.nbt.StringTag.valueOf(id));
            d.put("GroidWispRelics", seen);
            if (first) continue;
            String name = s.getHoverName().getString();
            WispNews.add(p, "relic", name);
            Wisps.remark(p, 0.8, 30, WispLines.say(p, "relic_found", "item", WispText.equip(name)));
            return;
        }
        if (first) d.put("GroidWispRelics", seen);
    }

    // ---------------------------------------------------------------- records

    private static CompoundTag rec(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(REC)) d.put(REC, new CompoundTag());
        return d.getCompound(REC);
    }

    /** A record they hold, or -1 (fastest boss in seconds, deepest dive in blocks below sea level, longest life in minutes, best kill run, bosses beaten). */
    static long record(ServerPlayer p, String kind) {
        CompoundTag r = rec(p);
        if (!r.contains(kind)) return -1;
        return kind.equals("life") ? r.getLong(kind) / 1200 : r.getLong(kind);
    }

    /** A boss fell ({@code secs}: how long the fight took, or -1 if not known; {@code flawless}: not a scratch). */
    static void bossKill(ServerPlayer p, String name, long secs, boolean flawless) {
        CompoundTag r = rec(p);
        int n = r.getInt("bosses") + 1;
        r.putInt("bosses", n);
        List<String> say = new ArrayList<>();
        if (secs >= 5) {
            long old = r.contains("boss") ? r.getLong("boss") : -1;
            if (old < 0) {
                r.putLong("boss", secs);
                r.putString("bossName", name);
                say.add(WispLines.say(p, "rec_boss_first", "boss", WispText.mob(name), "secs", String.valueOf(secs)));
            } else if (secs < old) {
                r.putLong("boss", secs);
                r.putString("bossName", name);
                say.add(WispLines.say(p, "rec_boss_time", "boss", WispText.mob(name), "secs", String.valueOf(secs), "old", String.valueOf(old)));
                WispNews.add(p, "record", "a boss kill in " + secs + " seconds");
            } else if (secs <= old + 5) say.add(WispLines.say(p, "rec_near_boss", "boss", WispText.mob(name), "secs", String.valueOf(secs), "best", String.valueOf(old)));
        }
        if (flawless) say.add(WispLines.say(p, "rec_flawless", "boss", WispText.mob(name)));
        if (n % 5 == 0) say.add(WispLines.say(p, "rec_total_bosses", "count", String.valueOf(n)));
        say.removeIf(s -> s == null || s.isEmpty());
        if (!say.isEmpty()) afterwards(p, say.get(p.getRandom().nextInt(say.size())));
    }

    /** Said after whatever it is already saying (it is queued behind it), or, if it is not out, on its own. */
    private static void afterwards(ServerPlayer p, String line) {
        Wisp w = p.level() instanceof ServerLevel l ? Wisps.existing(l, p) : null;
        if (w != null && !w.leaving()) w.tell(line, false);
        else Wisps.remarkAs(WispBrain.QUIPS, p, 1.0, 20, line);
    }

    /** A tip from section {@code id}, said after whatever it is saying now. */
    static void later(ServerPlayer p, String id) {
        String line = WispLines.say(p, id);
        if (line != null) afterwards(p, line);
    }

    /** A run of kills: a new best is worth a word (at eight or more). */
    static void streak(ServerPlayer p, int kills) {
        CompoundTag r = rec(p);
        if (kills < 8 || kills <= r.getInt("streak")) return;
        boolean first = !r.contains("streak");
        r.putInt("streak", kills);
        if (first || kills % 2 == 0) Wisps.remark(p, 0.5, 60, WispLines.say(p, "rec_streak", "count", String.valueOf(kills)));
        if (kills >= 12) WispNews.add(p, "record", "a run of " + kills + " kills");
    }

    /** Deeper than they have ever been (below sea level): once in a while a word. */
    static void dive(ServerLevel level, ServerPlayer p) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        int depth = 63 - p.getBlockY();
        CompoundTag r = rec(p);
        int best = r.getInt("dive");
        if (depth <= best + 8 || depth < 40) return;
        r.putInt("dive", depth);
        if (best >= 40) Wisps.remark(p, 0.3, 120, WispLines.say(p, "rec_dive", "y", String.valueOf(p.getBlockY())));
    }

    /** Records as they would be told to another wisp, by kind: the number each side has, or null. */
    static boolean has(ServerPlayer p, String kind) {
        return record(p, kind) >= 0;
    }
}
