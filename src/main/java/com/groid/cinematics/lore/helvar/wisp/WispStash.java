package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * "Put my stuff away": moves what is in the player's pack into their own chests that already hold the same thing (a quick-stack), and takes it back on "undo".
 * Written to be hard to get wrong, because it moves real items:
 * <ul>
 * <li>Only the main pack (never the hotbar, armour, offhand), and never tools, weapons, armour, food, enchanted or named things, totems, elytra, ender pearls and eyes, rockets, buckets, or shulker boxes.</li>
 * <li>Only into storage the player owns ({@link WispItems#owned}), within {@link #RANGE} blocks, that already contains that item type.</li>
 * <li>Each stack is simulated first and only what the chest accepts leaves the pack; the leftover stays where it was. Nothing is ever dropped, destroyed or duplicated.</li>
 * <li>Every move is logged for {@link #UNDO_MS}; undo takes back only what is still in that chest and puts the rest of the pack's share back where there is room, never onto the ground.</li>
 * </ul>
 */
final class WispStash {
    static final int RANGE = 24;
    private static final long UNDO_MS = 5 * 60 * 1000;

    record Move(BlockPos pos, ItemStack stack) {}

    private record Log(long at, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, List<Move> moves) {}

    private static final Map<UUID, Log> LOGS = new HashMap<>();

    private WispStash() {}

    /** May this stack leave the pack by itself, to any chest it suits? */
    static boolean movable(ItemStack s) {
        if (!storable(s) || s.isEnchanted() || EnchantmentHelper.getEnchantments(s).size() > 0) return false;
        return s.getTag() == null || s.getTag().isEmpty();                    // anything carrying data (a bundle, a map, a potion's brew, a book's text) only goes where its kind already is
    }

    /**
     * May this stack go into a chest that already holds the very same item? Wider than {@link #movable}: enchanted books, Apotheosis gems, potions and the like carry data,
     * but a chest kept for them is plainly where they go. Never gear, food, named things, shulker boxes or the things kept to hand.
     */
    static boolean storable(ItemStack s) {
        if (s.isEmpty() || s.isDamageableItem() || s.isEdible() || s.hasCustomHoverName()) return false;
        Item i = s.getItem();
        if (i instanceof ElytraItem || i == Items.TOTEM_OF_UNDYING || i == Items.ENDER_PEARL || i == Items.ENDER_EYE || i == Items.FIREWORK_ROCKET || i == Items.ENDER_CHEST || i == Items.COMPASS || i == Items.RECOVERY_COMPASS
                || i == Items.CLOCK || i == Items.SHIELD || i == Items.WATER_BUCKET || i == Items.LAVA_BUCKET || i == Items.BUCKET) return false;
        return !(s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof net.minecraft.world.level.block.ShulkerBoxBlock);
    }

    // ---------------------------------------------------------------- where a thing belongs

    /** What a chest holds: the kinds in it, how many of its stacks carry each (narrow) tag or come from each mod, and how many stacks there are. */
    record Profile(BlockEntity be, java.util.Set<Item> items, Map<TagKey<Item>, Integer> tags, Map<String, Integer> mods, int stacks) {}

    /** A tag with more members than this says little ("all items a mod adds to a creative tab"): it is not a theme. */
    private static final int BROAD_TAG = 300;
    private static final Map<TagKey<Item>, Boolean> NARROW = new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean narrow(TagKey<Item> t) {
        return NARROW.computeIfAbsent(t, k -> BuiltInRegistries.ITEM.getTag(k).map(h -> h.size() > 1 && h.size() <= BROAD_TAG).orElse(false));
    }

    static Profile profile(BlockEntity be) {
        IItemHandler h = handler(be);
        java.util.Set<Item> items = new java.util.HashSet<>();
        Map<TagKey<Item>, Integer> tags = new HashMap<>();
        Map<String, Integer> mods = new HashMap<>();
        int stacks = 0;
        if (h != null) for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (s.isEmpty()) continue;
            stacks++;
            items.add(s.getItem());
            s.getTags().forEach(t -> {
                if (narrow(t)) tags.merge(t, 1, Integer::sum);
            });
            mods.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace(), 1, Integer::sum);
        }
        return new Profile(be, items, tags, mods, stacks);
    }

    /** Their chests near them, profiled, nearest first. */
    static List<Profile> profiles(ServerLevel level, ServerPlayer p) {
        List<Profile> out = new ArrayList<>();
        for (BlockEntity be : chests(level, p)) if (handler(be) != null) out.add(profile(be));
        return out;
    }

    /**
     * How well a chest suits this stack: 2 if it already holds that item; else, for a plain stack, the largest share of the chest's stacks that share a narrow tag with it
     * (logs with logs, ores with ores, ingots with ingots) or come from the same mod (not vanilla: Apotheosis with Apotheosis), if at least half; else 0. A chest with fewer
     * than 3 stacks has no theme yet.
     */
    static double fit(Profile c, ItemStack s) {
        if (c.items.contains(s.getItem())) return storable(s) ? 2 : 0;
        if (!movable(s) || c.stacks < 3) return 0;
        double best = 0;
        for (var it = s.getTags().iterator(); it.hasNext(); ) {
            TagKey<Item> t = it.next();
            if (narrow(t)) best = Math.max(best, c.tags.getOrDefault(t, 0) / (double) c.stacks);
        }
        String mod = BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace();
        if (!mod.equals("minecraft")) best = Math.max(best, c.mods.getOrDefault(mod, 0) / (double) c.stacks);
        return best >= 0.5 ? best : 0;
    }

    /** The chests this stack would go to, best first (the same item before a theme, then nearer before farther). */
    static List<Profile> targets(List<Profile> all, ItemStack s) {
        List<Profile> out = new ArrayList<>();
        for (Profile c : all) if (fit(c, s) > 0) out.add(c);
        out.sort((a, b) -> Double.compare(fit(b, s), fit(a, s)));                // stable: equal fits stay nearest first
        return out;
    }

    private static IItemHandler handler(BlockEntity be) {
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
    }

    /** One chest and what is to go into it (the same stack objects the Wisp carries, so what does not fit is still in its hands). */
    record Deposit(BlockPos pos, List<ItemStack> stacks) {}

    /** What the Wisp is to take: the deposits, or why there are none. The stacks are already out of the pack, in the Wisp's hands. */
    record Plan(List<Deposit> deposits, String why) {}

    /** The chests it may use for this player: theirs, near them, not Lootr, not a dungeon's. Nearest first. */
    static List<BlockEntity> chests(ServerLevel level, ServerPlayer p) {
        List<BlockEntity> chests = WispItems.owned(level, p, RANGE);
        chests.sort((a, b) -> Double.compare(a.getBlockPos().distSqr(p.blockPosition()), b.getBlockPos().distSqr(p.blockPosition())));
        return chests;
    }

    /** Can it be done at all? Null if so, else what to tell them. */
    static String check(ServerLevel level, ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return "Creative has infinite room. I'll sit this one out.";
        if (chests(level, p).isEmpty()) return "I don't see a chest of yours within " + RANGE + " blocks. I only use ones you placed yourself.";
        return null;
    }

    /**
     * Decides what goes where and takes it from the pack: each movable stack in the main pack goes to the nearest of their chests that already holds that item and has room
     * for some of it. What is taken is in the returned deposits; nothing has been put into a chest yet.
     */
    static Plan plan(ServerLevel level, ServerPlayer p) {
        return plan(level, p, null);
    }

    static final String NOTHING = "Nothing in your pack has a place in your chests: none of them holds that thing or its kind. (I leave your hotbar, gear and food alone.)";

    /** The kinds of item it would put away, in pack order, one entry per kind: so it can take them one kind at a time. */
    static List<Item> types(ServerLevel level, ServerPlayer p) {
        List<Profile> all = profiles(level, p);
        List<Item> out = new ArrayList<>();
        Inventory inv = p.getInventory();
        for (int slot = 9; slot < 36; slot++) {
            ItemStack s = inv.items.get(slot);
            if (!s.isEmpty() && !out.contains(s.getItem()) && !targets(all, s).isEmpty()) out.add(s.getItem());
        }
        return out;
    }

    /** As {@link #plan(ServerLevel, ServerPlayer)}, but only for {@code only} (null: everything). */
    static Plan plan(ServerLevel level, ServerPlayer p, Item only) {
        List<Profile> all = profiles(level, p);
        Map<BlockPos, List<ItemStack>> by = new LinkedHashMap<>();
        Inventory inv = p.getInventory();
        for (int slot = 9; slot < 36; slot++) {                                // the main pack only: 0-8 is the hotbar
            ItemStack s = inv.items.get(slot);
            if (s.isEmpty() || only != null && s.getItem() != only) continue;
            for (Profile c : targets(all, s)) {
                if (!offer(c.be(), s, by)) continue;
                if (s.isEmpty()) {
                    inv.items.set(slot, ItemStack.EMPTY);
                    break;
                }
            }
        }
        if (by.isEmpty()) return new Plan(List.of(), NOTHING);
        p.containerMenu.broadcastChanges();
        p.inventoryMenu.broadcastChanges();
        List<Deposit> out = new ArrayList<>();
        by.forEach((pos, l) -> out.add(new Deposit(pos, l)));
        return new Plan(out, null);
    }

    /** Takes from {@code s} what this chest would accept (simulated), into {@code by}. False if it takes none. */
    private static boolean offer(BlockEntity be, ItemStack s, Map<BlockPos, List<ItemStack>> by) {
        IItemHandler h = handler(be);
        if (h == null) return false;
        ItemStack rest = ItemHandlerHelper.insertItemStacked(h, s.copy(), true);
        int fits = s.getCount() - rest.getCount();
        if (fits <= 0) return false;                                           // this chest is full: try the next
        ItemStack part = s.copy();
        part.setCount(fits);
        s.shrink(fits);
        by.computeIfAbsent(be.getBlockPos(), k -> new ArrayList<>()).add(part);
        return true;
    }

    // ---------------------------------------------------------------- putting back what it fetched

    private static final long FETCH_MS = 15 * 60 * 1000;
    private static final Map<UUID, Log> FETCHED = new HashMap<>();

    /** A new fetch was asked for: what it brings from now on is what "put it back" returns. */
    static void startFetch(ServerPlayer p) {
        FETCHED.remove(p.getUUID());
    }

    /** It took these out of the chest at {@code pos} for them. */
    static void fetched(ServerPlayer p, ServerLevel level, BlockPos pos, List<ItemStack> got) {
        Log log = FETCHED.get(p.getUUID());
        if (log == null || log.dim != level.dimension() || System.currentTimeMillis() - log.at > FETCH_MS) log = new Log(System.currentTimeMillis(), level.dimension(), new ArrayList<>());
        for (ItemStack g : got) log.moves.add(new Move(pos, g.copy()));
        FETCHED.put(p.getUUID(), log);
    }

    /** Did it fetch anything for them lately (and so has something to put back)? */
    static boolean hasFetched(ServerPlayer p) {
        Log log = FETCHED.get(p.getUUID());
        return log != null && !log.moves.isEmpty() && System.currentTimeMillis() - log.at <= FETCH_MS;
    }

    /**
     * "Put it back" / "put my gem dust back": what it fetched lately (or only the things matching {@code want}) goes back to the chest it came from; what matches {@code want}
     * and was not fetched goes where it belongs ({@link #targets}), else to the nearest of their chests with room. Taken from the whole pack, hotbar too: they named it.
     * Like {@link #plan}, the stacks are already out of the pack when this returns.
     */
    static Plan putBack(ServerLevel level, ServerPlayer p, java.util.function.Predicate<ItemStack> want) {
        List<Profile> all = profiles(level, p);
        if (all.isEmpty()) return new Plan(List.of(), "I don't see a chest of yours within " + RANGE + " blocks.");
        Map<BlockPos, List<ItemStack>> by = new LinkedHashMap<>();
        Inventory inv = p.getInventory();
        Log log = FETCHED.get(p.getUUID());
        if (log != null && (log.dim != level.dimension() || System.currentTimeMillis() - log.at > FETCH_MS)) log = null;
        if (log != null) {
            List<Move> keep = new ArrayList<>();
            for (Move m : log.moves) {
                int need = m.stack.getCount();
                BlockEntity be = level.getBlockEntity(m.pos);
                if ((want == null || want.test(m.stack)) && be != null && WispOwned.get(level).owns(level, m.pos, p.getUUID()) && handler(be) != null)
                    for (int slot = 0; slot < 36 && need > 0; slot++) {
                        int at = slot < 27 ? slot + 9 : slot - 27;                     // the pack before the hotbar
                        ItemStack s = inv.items.get(at);
                        if (!ItemStack.isSameItemSameTags(s, m.stack)) continue;
                        int portion = Math.min(need, s.getCount());
                        ItemStack part = s.copy();
                        part.setCount(portion);
                        offer(be, part, by);
                        int moved = portion - part.getCount();
                        s.shrink(moved);
                        if (s.isEmpty()) inv.items.set(at, ItemStack.EMPTY);
                        need -= moved;
                        if (moved < portion) break;                                   // that chest is full
                    }
                if (need > 0) keep.add(new Move(m.pos, copyN(m.stack, need)));
            }
            if (keep.isEmpty()) FETCHED.remove(p.getUUID());
            else FETCHED.put(p.getUUID(), new Log(log.at, log.dim, keep));
        }
        if (want != null) {                                                    // named, and more of it than it fetched (or none fetched): where it belongs
            for (int slot = 0; slot < 36; slot++) {
                int at = slot < 27 ? slot + 9 : slot - 27;
                ItemStack s = inv.items.get(at);
                if (s.isEmpty() || !want.test(s) || !storable(s)) continue;
                List<Profile> to = new ArrayList<>(targets(all, s));
                for (Profile c : all) if (!to.contains(c)) to.add(c);           // nowhere it fits a theme: the nearest with room
                for (Profile c : to) if (offer(c.be(), s, by) && s.isEmpty()) break;
                if (s.isEmpty()) inv.items.set(at, ItemStack.EMPTY);
            }
        }
        if (by.isEmpty()) return new Plan(List.of(), want == null ? "I haven't fetched you anything lately. Name it: 'put my iron away'." : "You're not carrying any of that, or your chests are full.");
        p.containerMenu.broadcastChanges();
        p.inventoryMenu.broadcastChanges();
        List<Deposit> out = new ArrayList<>();
        by.forEach((pos, l) -> out.add(new Deposit(pos, l)));
        return new Plan(out, null);
    }

    /** Puts a deposit into its chest (checked again: it may have changed). What does not fit stays in the stacks (their count is reduced); what went in is added to {@code moves}. */
    static void deposit(ServerLevel level, ServerPlayer p, Deposit d, List<Move> moves) {
        BlockEntity be = level.getBlockEntity(d.pos);
        IItemHandler h = be == null ? null : handler(be);
        if (h == null || !WispOwned.get(level).owns(level, d.pos, p.getUUID()) || WispItems.off_limits(level, be)) return;
        for (ItemStack st : d.stacks) {
            if (st.isEmpty()) continue;
            ItemStack rem = ItemHandlerHelper.insertItemStacked(h, st.copy(), false);
            int in = st.getCount() - rem.getCount();
            if (in <= 0) continue;
            ItemStack logged = st.copy();
            logged.setCount(in);
            moves.add(new Move(d.pos, logged));
            st.setCount(rem.getCount());
        }
        be.setChanged();
    }

    /** Lid up or down for a chest, a barrel, or anything with an "open" state (Metal Barrels and the like), with its sound. Harmless where there is nothing to open. */
    static void lid(ServerLevel level, BlockPos pos, boolean open) {
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock) {
            level.blockEvent(pos, state.getBlock(), 1, open ? 1 : 0);
            level.playSound(null, pos, open ? net.minecraft.sounds.SoundEvents.CHEST_OPEN : net.minecraft.sounds.SoundEvents.CHEST_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.1F);
            return;
        }
        for (var prop : state.getProperties())
            if (prop instanceof net.minecraft.world.level.block.state.properties.BooleanProperty b && b.getName().equals("open")) {
                level.setBlock(pos, state.setValue(b, open), 3);
                level.playSound(null, pos, open ? net.minecraft.sounds.SoundEvents.BARREL_OPEN : net.minecraft.sounds.SoundEvents.BARREL_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.1F);
                return;
            }
    }

    /** Saves what was moved so "undo" can take it back. */
    static void remember(ServerPlayer p, ServerLevel level, List<Move> moves) {
        if (!moves.isEmpty()) LOGS.put(p.getUUID(), new Log(System.currentTimeMillis(), level.dimension(), new ArrayList<>(moves)));
    }

    /** "12 cobblestone, 3 iron ingot in 2 chests". */
    static String summary(List<Move> moves) {
        Map<Item, Integer> total = new LinkedHashMap<>();
        java.util.Set<BlockPos> used = new java.util.LinkedHashSet<>();
        for (Move m : moves) {
            total.merge(m.stack.getItem(), m.stack.getCount(), Integer::sum);
            used.add(m.pos);
        }
        List<String> bits = new ArrayList<>();
        int shown = 0;
        for (var e : total.entrySet()) {
            if (shown++ >= 4) break;
            bits.add(e.getValue() + " " + WispItems.name(e.getKey()));
        }
        return String.join(", ", bits) + (total.size() > 4 ? " and " + (total.size() - 4) + " more kinds" : "") + " in " + used.size() + " chest" + (used.size() == 1 ? "" : "s");
    }

    /** Takes back the last stash, as far as it can. */
    static List<String> undo(ServerLevel level, ServerPlayer p) {
        Log log = LOGS.get(p.getUUID());
        if (log == null || System.currentTimeMillis() - log.at > UNDO_MS) {
            LOGS.remove(p.getUUID());
            return List.of("Nothing to undo. I haven't put anything away lately.");
        }
        if (log.dim != level.dimension()) return List.of("You've changed dimension since. Go back to those chests and ask again.");
        int back = 0, stuck = 0;
        List<Move> remaining = new ArrayList<>();
        for (Move m : log.moves) {
            BlockEntity be = level.getBlockEntity(m.pos);
            IItemHandler h = be == null ? null : handler(be);
            if (h == null || !WispOwned.get(level).owns(level, m.pos, p.getUUID())) continue;
            int need = m.stack.getCount();
            for (int i = 0; i < h.getSlots() && need > 0; i++) {
                ItemStack in = h.getStackInSlot(i);
                if (!ItemStack.isSameItemSameTags(in, m.stack)) continue;
                ItemStack out = h.extractItem(i, Math.min(need, in.getCount()), true);        // what can come out
                if (out.isEmpty()) continue;
                ItemStack check = out.copy();
                if (!canHold(p, check)) {
                    stuck += out.getCount();
                    continue;                                                  // no room in the pack: it stays in the chest, never on the floor
                }
                ItemStack got = h.extractItem(i, out.getCount(), false);
                if (!p.getInventory().add(got)) {                              // checked above, but if it still fails, put it back
                    ItemHandlerHelper.insertItemStacked(h, got, false);
                    stuck += got.getCount();
                    continue;
                }
                need -= got.getCount();
                back += got.getCount();
                be.setChanged();
            }
            if (need > 0 && stuck > 0) remaining.add(new Move(m.pos, copyN(m.stack, need)));
        }
        if (remaining.isEmpty()) LOGS.remove(p.getUUID());
        else LOGS.put(p.getUUID(), new Log(log.at, log.dim, remaining));
        p.containerMenu.broadcastChanges();
        p.inventoryMenu.broadcastChanges();
        if (back == 0) return List.of(stuck > 0 ? "Your pack is full: I can't give it back without dropping it. Make room and say 'undo' again." : "It's no longer in those chests: someone moved it. Nothing to take back.");
        return List.of("Took " + back + " item" + (back == 1 ? "" : "s") + " back out of the chests." + (stuck > 0 ? " The rest wouldn't fit: make room and say 'undo' again." : ""));
    }

    private static ItemStack copyN(ItemStack s, int n) {
        ItemStack c = s.copy();
        c.setCount(n);
        return c;
    }

    private static boolean canHold(ServerPlayer p, ItemStack s) {
        int room = 0;
        for (ItemStack in : p.getInventory().items) {
            if (in.isEmpty()) room += s.getMaxStackSize();
            else if (ItemStack.isSameItemSameTags(in, s)) room += in.getMaxStackSize() - in.getCount();
            if (room >= s.getCount()) return true;
        }
        return false;
    }

    static void forget(UUID id) {
        LOGS.remove(id);
        FETCHED.remove(id);
    }

    /** The nearest owned chest to them within range, in blocks, or -1 (for the "nearly full" nudge). */
    static int nearestChest(ServerLevel level, ServerPlayer p) {
        double best = -1;
        for (BlockEntity be : WispItems.owned(level, p, RANGE)) {
            double d = Math.sqrt(be.getBlockPos().distSqr(p.blockPosition()));
            if (best < 0 || d < best) best = d;
        }
        return best < 0 ? -1 : (int) Math.round(best);
    }
}
