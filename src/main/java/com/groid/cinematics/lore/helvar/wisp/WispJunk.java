package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Junk: things a player has told it they do not want ("stop collecting rotten flesh", "seeds are junk", "remove the dirt from my inventory").
 * <ul>
 * <li>What they carry of it now, it takes out of their inventory and drops at their feet (once, when told). Nothing else in their inventory is ever touched.</li>
 * <li>From then on they do not pick it up off the ground by walking over it. Crouching over it picks it up after all: junk is never out of reach.</li>
 * <li>It only ever stops pickups from the ground. Taking it out of a chest, crafting it, being handed it by the Wisp (a fetch) or by a command all work as
 * always. The Wisp's own sweeping-up after a kill leaves junk where it lies.</li>
 * <li>The list is kept on the player. Now and then, at a quiet moment, it checks one entry ("Still want me to keep rotten flesh away from you?"): first
 * those they keep crouching to pick up anyway, then those it has not had to stop in a long while. A no takes it off the list.</li>
 * <li>"What's on my junk list", "bones aren't junk anymore", "clear my junk list".</li>
 * </ul>
 */
public final class WispJunk {
    private WispJunk() {}

    private static final String KEY = "GroidWispJunk", PEND = "GroidWispJunkPend", PEND_AT = "GroidWispJunkPendAt", ASKED_AT = "GroidWispJunkAskedAt", HINTED = "GroidWispJunkHinted";
    /** Between checks of the list (game ticks of play), how long a check waits for an answer, and how long an entry goes unchecked. */
    private static final long ASK_GAP = 20L * 60 * 30, ANSWER = 20L * 60, CHECK_AFTER = 20L * 60 * 60 * 3;
    private static final int MAX = 64;

    /** One kind of junk: since when, when last confirmed, how often a pickup of it was stopped, how often they crouched to take it anyway. */
    private record Entry(String id, long confirmed, long lastBlocked, int blocked, int overrides) {
        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("Id", id);
            t.putLong("Ok", confirmed);
            t.putLong("Last", lastBlocked);
            t.putInt("N", blocked);
            t.putInt("Over", overrides);
            return t;
        }
    }

    /** Per online player, the item ids on their list, so a pickup (every tick they stand on an item) costs a set lookup. */
    private static final Map<UUID, Set<Item>> CACHE = new HashMap<>();

    private static List<Entry> load(ServerPlayer p) {
        List<Entry> out = new ArrayList<>();
        boolean dirty = false;
        for (Tag t : p.getPersistentData().getList(KEY, Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            String id = c.getString("Id");
            Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
            if (it == null || it == net.minecraft.world.item.Items.AIR) {
                dirty = true;
                continue; // prune invalid entries
            }
            out.add(new Entry(id, c.getLong("Ok"), c.getLong("Last"), c.getInt("N"), c.getInt("Over")));
        }
        if (dirty) {
            save(p, out);
        }
        return out;
    }

    private static void save(ServerPlayer p, List<Entry> l) {
        ListTag t = new ListTag();
        for (Entry e : l) t.add(e.save());
        p.getPersistentData().put(KEY, t);
        CACHE.remove(p.getUUID());
    }

    private static Set<Item> set(ServerPlayer p) {
        return CACHE.computeIfAbsent(p.getUUID(), k -> {
            Set<Item> s = new HashSet<>();
            for (Entry e : load(p)) {
                Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(e.id));
                if (it != null && it != net.minecraft.world.item.Items.AIR) s.add(it);
            }
            return s;
        });
    }

    /** Is this junk to them? */
    static boolean is(ServerPlayer p, ItemStack s) {
        return !s.isEmpty() && set(p).contains(s.getItem());
    }

    private static String id(Item it) {
        return String.valueOf(ForgeRegistries.ITEMS.getKey(it));
    }

    /** The item a phrase names: exact names first ("rotten flesh"), then the closest by words ("seeds" is wheat seeds). */
    static Item item(String phrase) {
        Item it = WispKnowledge.item(phrase);
        return it != null ? it : WispHelp.itemIn(phrase);
    }

    // ---------------------------------------------------------------- talk

    /** Would {@link #answer} take this? (A pause of picking up in general, "stop collecting", is not junk: there has to be a thing named that is an item.) */
    static boolean asks(String text) {
        WispJunkAsk.Q q = WispJunkAsk.read(text);
        if (q == null) return false;
        if (q.act() == WispJunkAsk.Act.LIST || q.act() == WispJunkAsk.Act.CLEAR || q.act() == WispJunkAsk.Act.MENU || q.act() == WispJunkAsk.Act.PURGE) return true;
        for (String t : q.things()) if (item(t) != null) return true;
        return false;
    }

    static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        WispJunkAsk.Q q = WispJunkAsk.read(text);
        if (q == null) return null;
        List<Entry> l = load(p);
        switch (q.act()) {
            case LIST -> {
                if (l.isEmpty()) return WispMind.L(WispLines.say(p, "junk_list_empty"));
                List<String> names = new ArrayList<>();
                for (Entry e : l) {
                    Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(e.id));
                    if (it != null) names.add(WispItems.name(it).toLowerCase(java.util.Locale.ROOT));
                }
                show(p);
                return WispMind.L("Your junk list is in chat. Click one to take it off, or say 'junk menu' to pick more.");
            }
            case MENU -> {
                WispJunkMenu.open(p);
                return WispMind.L("Here. Click an item to declare it junk, click it again to keep it.");
            }
            case PURGE -> {                                                              // "clear my junk": throw out what they carry that is on the list; the list stays
                if (l.isEmpty()) return WispMind.L(WispLines.say(p, "junk_purge_empty"));
                List<String> gone = new ArrayList<>();
                int dropped = 0;
                for (Entry e : l) {
                    Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(e.id));
                    if (it == null) continue;
                    int n = dropOut(level, p, w, it);
                    if (n > 0) {
                        gone.add(WispItems.name(it).toLowerCase(java.util.Locale.ROOT));
                        dropped += n;
                    }
                }
                if (gone.isEmpty()) return WispMind.L(WispLines.say(p, "junk_purge_none"));
                String names = gone.size() > 3 ? gone.get(0) + ", " + gone.get(1) + " and " + (gone.size() - 2) + " more" : String.join(gone.size() == 2 ? " and " : ", ", gone);
                return WispMind.L(WispLines.say(p, "junk_purged", "item", names, "count", String.valueOf(dropped)));
            }
            case CLEAR -> {
                save(p, new ArrayList<>());
                return WispMind.L(WispLines.say(p, "junk_cleared"));
            }
            case REMOVE -> {
                List<String> gone = new ArrayList<>(), unknown = new ArrayList<>();
                for (String t : q.things()) {
                    Item it = item(t);
                    if (it == null || !l.removeIf(e -> e.id.equals(id(it)))) unknown.add(t);
                    else gone.add(WispItems.name(it).toLowerCase(java.util.Locale.ROOT));
                }
                save(p, l);
                if (gone.isEmpty()) return WispMind.L("That wasn't on your junk list. " + (l.isEmpty() ? "Nothing is." : "Ask me what is."));
                return WispMind.L(WispLines.say(p, "junk_removed", "item", String.join(" and ", gone)));
            }
            case DISCARD -> {
                List<String> gone = new ArrayList<>();
                int dropped = 0;
                for (String t : q.things()) {
                    Item it = item(t);
                    if (it == null) continue;
                    int n = dropOut(level, p, w, it);
                    if (n > 0) {
                        gone.add(WispItems.name(it).toLowerCase(java.util.Locale.ROOT));
                        dropped += n;
                    }
                }
                if (gone.isEmpty()) return WispMind.L("You aren't carrying any of that.");
                return WispMind.L(WispLines.say(p, "junk_discarded", "item", String.join(" and ", gone), "count", String.valueOf(dropped)));
            }
            default -> {
                long now = level.getGameTime();
                List<String> added = new ArrayList<>();
                int dropped = 0;
                for (String t : q.things()) {
                    Item it = item(t);
                    if (it == null) continue;
                    String id = id(it);
                    if (l.stream().noneMatch(e -> e.id.equals(id))) {
                        if (l.size() >= MAX) l.remove(0);
                        l.add(new Entry(id, now, now, 0, 0));
                    }
                    added.add(WispItems.name(it).toLowerCase(java.util.Locale.ROOT));
                    dropped += dropOut(level, p, w, it);
                }
                save(p, l);
                if (added.isEmpty()) return WispMind.L("I don't know what that is, so I can't keep it away from you.");
                String names = String.join(" and ", added);
                List<String> out = new ArrayList<>();
                out.add(dropped > 0 ? WispLines.say(p, "junk_added_dropped", "item", names, "count", String.valueOf(dropped)) : WispLines.say(p, "junk_added", "item", names));
                if (!p.getPersistentData().getBoolean(HINTED)) {                              // once: how to get it anyway
                    p.getPersistentData().putBoolean(HINTED, true);
                    out.add("If you ever want some, crouch over it. Chests work as always.");
                }
                return out;
            }
        }
    }

    private static String when(long ticks, long now) {
        long mins = Math.max(0, (now - ticks) / (20L * 60));
        return mins < 60 ? mins + " min ago" : mins < 60 * 48 ? mins / 60 + " h ago" : mins / (60 * 24) + " days ago";
    }

    /**
     * The junk list as a panel in their chat: every entry on its own line, most-stopped first, with what it has done on hover (how often a pickup was stopped, how often they took it
     * anyway, when it last mattered) and a click to take it off. Clearing the lot only fills in the command, so a stray click never wipes it.
     */
    public static void show(ServerPlayer p) {
        List<Entry> l = new ArrayList<>(load(p));
        if (l.isEmpty()) {
            p.displayClientMessage(Component.literal("Your junk list is empty.").withStyle(ChatFormatting.GRAY), false);
            return;
        }
        l.sort((a, b) -> b.blocked != a.blocked ? b.blocked - a.blocked : a.id.compareTo(b.id));
        long now = p.serverLevel().getGameTime();
        p.displayClientMessage(Component.literal("\u2500\u2500 Junk the Wisp keeps from you (" + l.size() + ") \u2500\u2500").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        for (Entry e : l) {
            Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(e.id));
            if (it == null) continue;
            String name = WispItems.name(it);
            String tip = e.blocked + " pickup" + (e.blocked == 1 ? "" : "s") + " stopped" + (e.overrides > 0 ? ", " + e.overrides + " taken anyway" : "") + (e.blocked > 0 ? ", last " + when(e.lastBlocked, now) : "") + "\nClick to take it off the list";
            MutableComponent line = Component.literal(" \u2022 ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal(name).withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(e.blocked > 0 ? "  \u00d7" + e.blocked : "").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("  [remove]").withStyle(s -> s.withColor(ChatFormatting.RED)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/wisp junk remove " + e.id))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(tip)))));
            p.displayClientMessage(line, false);
        }
        p.displayClientMessage(Component.literal(" [open menu]").withStyle(s -> s.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/wisp junk menu"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Pick items to declare junk from a menu")))), false);
        p.displayClientMessage(Component.literal(" [clear all]").withStyle(s -> s.withColor(ChatFormatting.DARK_RED)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/wisp junk clear"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Fills in the command; press enter to clear the whole list")))), false);
    }

    public static void openMenu(ServerPlayer p) {
        WispJunkMenu.open(p);
    }

    /** Is this item on their list? */
    static boolean listed(ServerPlayer p, Item it) {
        return set(p).contains(it);
    }

    /** The menu's click: on the list it comes off, off the list it goes on (what they carry already is left alone). True if it is junk now. */
    static boolean toggle(ServerPlayer p, Item it, long now) {
        List<Entry> l = load(p);
        String id = id(it);
        if (l.removeIf(e -> e.id.equals(id))) {
            save(p, l);
            return false;
        }
        if (l.size() >= MAX) l.remove(0);
        l.add(new Entry(id, now, now, 0, 0));
        save(p, l);
        return true;
    }

    static List<Item> items(ServerPlayer p) {
        List<Item> out = new ArrayList<>();
        for (Entry e : load(p)) {
            Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(e.id));
            if (it != null && it != net.minecraft.world.item.Items.AIR) out.add(it);
        }
        return out;
    }

    /** Takes one entry off (by item id) from the panel's click; true if it was there. */
    public static boolean remove(ServerPlayer p, String id) {
        List<Entry> l = load(p);
        boolean had = l.removeIf(e -> e.id.equals(id));
        if (had) save(p, l);
        return had;
    }

    public static void clear(ServerPlayer p) {
        save(p, new ArrayList<>());
    }

    /** Takes every stack of {@code it} out of their inventory (never their armour or off hand) and drops it at their feet, flung a little away. */
    private static int dropOut(ServerLevel level, ServerPlayer p, Wisp w, Item it) {
        var inv = p.getInventory();
        int n = 0;
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack s = inv.items.get(i);
            if (s.isEmpty() || s.getItem() != it) continue;
            if (n == 0 && w != null) w.show(s, 20 * 4);                                    // held up first, so they see what is going
            n += s.getCount();
            ItemEntity e = new ItemEntity(level, p.getX(), p.getY() + 0.3, p.getZ(), s.copy());
            var look = p.getLookAngle();
            e.setDeltaMovement(-look.x * 0.25 + (level.random.nextDouble() - 0.5) * 0.1, 0.2, -look.z * 0.25 + (level.random.nextDouble() - 0.5) * 0.1);
            e.setPickUpDelay(20);
            level.addFreshEntity(e);
            inv.items.set(i, ItemStack.EMPTY);
        }
        if (n > 0) {
            inv.setChanged();
            level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.BUNDLE_DROP_CONTENTS, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.1F);
            if (w != null) level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, p.getX(), p.getY() + 0.3, p.getZ(), 6, 0.3, 0.1, 0.3, 0.01);
        }
        return n;
    }

    // ---------------------------------------------------------------- pickups

    /** Marks what the Wisp hands over itself (a fetch), which is never stopped: they asked for it. */
    static void handed(ItemEntity e) {
        e.getPersistentData().putBoolean("GroidWispHanded", true);
    }

    @SubscribeEvent
    public static void pickup(EntityItemPickupEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isCreative()) return;
        ItemEntity it = e.getItem();
        ItemStack s = it.getItem();
        if (!is(p, s) || it.getPersistentData().getBoolean("GroidWispHanded")) return;
        String id = id(s.getItem());
        long now = p.level().getGameTime();
        if (p.isShiftKeyDown()) {                                                           // crouching: they want it after all
            bump(p, id, now, false);
            return;
        }
        e.setCanceled(true);
        if (it.getPersistentData().getLong("GroidJunkSeen") == 0) {                         // counted once per item lying there, not every tick they stand on it
            it.getPersistentData().putLong("GroidJunkSeen", now);
            bump(p, id, now, true);
        }
    }

    private static void bump(ServerPlayer p, String id, long now, boolean blocked) {
        List<Entry> l = load(p);
        for (int i = 0; i < l.size(); i++) {
            Entry e = l.get(i);
            if (!e.id.equals(id)) continue;
            l.set(i, blocked ? new Entry(e.id, e.confirmed, now, e.blocked + 1, e.overrides) : new Entry(e.id, e.confirmed, e.lastBlocked, e.blocked, e.overrides + 1));
            save(p, l);
            return;
        }
    }

    @SubscribeEvent
    public static void left(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        CACHE.remove(e.getEntity().getUUID());
    }

    // ---------------------------------------------------------------- keeping the list honest

    /** Every couple of seconds per player: now and then, check one entry of the list with them. */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        if (now - d.getLong(ASKED_AT) < ASK_GAP || WispFights.inFight(p, now) || p.getHealth() < p.getMaxHealth() * 0.5F) return;
        if (!d.getString(PEND).isEmpty() && now - d.getLong(PEND_AT) < ANSWER) return;
        List<Entry> l = load(p);
        Entry ask = null;
        for (Entry e : l) if (e.overrides >= 3 && (ask == null || e.overrides > ask.overrides)) ask = e;         // they keep taking it anyway
        if (ask == null) for (Entry e : l) if (now - e.confirmed > CHECK_AFTER && now - e.lastBlocked > CHECK_AFTER && (ask == null || e.confirmed < ask.confirmed)) ask = e;   // long unneeded
        if (ask == null) return;
        Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(ask.id));
        if (it == null) return;
        String name = WispItems.name(it).toLowerCase(java.util.Locale.ROOT);
        String line = WispLines.say(p, ask.overrides >= 3 ? "junk_ask_override" : "junk_ask_stale", "item", name);
        if (line == null || !Wisps.remarkAs("offer", p, 0.0, 30, line)) return;
        d.putLong(ASKED_AT, now);
        d.putString(PEND, (ask.overrides >= 3 ? "!" : "") + ask.id);                     // "!": asked whether to take it off, so a yes means off
        d.putLong(PEND_AT, now);
    }

    static boolean pending(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        return !d.getString(PEND).isEmpty() && now - d.getLong(PEND_AT) <= ANSWER;
    }

    /** "Still want me to keep X away?": yes keeps it (and resets its counts), no takes it off. Null if nothing was asked. */
    static List<String> reply(ServerLevel level, ServerPlayer p, boolean yes) {
        long now = level.getGameTime();
        if (!pending(p, now)) return null;
        CompoundTag d = p.getPersistentData();
        String id = d.getString(PEND);
        d.remove(PEND);
        if (id.startsWith("!")) {
            id = id.substring(1);
            yes = !yes;
        }
        final String fid = id;
        List<Entry> l = load(p);
        Item it = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
        String name = it == null ? "that" : WispItems.name(it).toLowerCase(java.util.Locale.ROOT);
        if (yes) {
            l.replaceAll(e -> e.id.equals(fid) ? new Entry(e.id, now, now, 0, 0) : e);
            save(p, l);
            return WispMind.L(WispLines.say(p, "junk_keep", "item", name));
        }
        l.removeIf(e -> e.id.equals(fid));
        save(p, l);
        return WispMind.L(WispLines.say(p, "junk_removed", "item", name));
    }
}
