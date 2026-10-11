package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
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

    /** May this stack leave the pack by itself? */
    static boolean movable(ItemStack s) {
        if (s.isEmpty() || s.isDamageableItem() || s.isEdible() || s.hasCustomHoverName() || s.isEnchanted() || EnchantmentHelper.getEnchantments(s).size() > 0) return false;
        Item i = s.getItem();
        if (i instanceof ElytraItem || i == Items.TOTEM_OF_UNDYING || i == Items.ENDER_PEARL || i == Items.ENDER_EYE || i == Items.FIREWORK_ROCKET || i == Items.ENDER_CHEST || i == Items.COMPASS || i == Items.RECOVERY_COMPASS
                || i == Items.CLOCK || i == Items.SHIELD || i == Items.WATER_BUCKET || i == Items.LAVA_BUCKET || i == Items.BUCKET) return false;
        if (s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof net.minecraft.world.level.block.ShulkerBoxBlock) return false;
        return s.getTag() == null || s.getTag().isEmpty();                    // anything carrying data (a bundle, a map, a potion's brew, a book's text) is left to them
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

    static final String NOTHING = "Nothing in your pack matches what your chests already hold. (I only add to a chest that has that item, and I leave your hotbar, gear and food alone.)";

    /** The kinds of item it would put away, in pack order, one entry per kind: so it can take them one kind at a time. */
    static List<Item> types(ServerLevel level, ServerPlayer p) {
        java.util.Set<Item> held = new java.util.HashSet<>();
        for (BlockEntity be : chests(level, p)) {
            IItemHandler h = handler(be);
            if (h == null) continue;
            for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) held.add(h.getStackInSlot(i).getItem());
        }
        List<Item> out = new ArrayList<>();
        Inventory inv = p.getInventory();
        for (int slot = 9; slot < 36; slot++) {
            ItemStack s = inv.items.get(slot);
            if (movable(s) && held.contains(s.getItem()) && !out.contains(s.getItem())) out.add(s.getItem());
        }
        return out;
    }

    /** As {@link #plan(ServerLevel, ServerPlayer)}, but only for {@code only} (null: everything). */
    static Plan plan(ServerLevel level, ServerPlayer p, Item only) {
        List<BlockEntity> chests = chests(level, p);
        Map<BlockEntity, java.util.Set<Item>> holds = new LinkedHashMap<>();
        for (BlockEntity be : chests) {
            IItemHandler h = handler(be);
            if (h == null) continue;
            java.util.Set<Item> set = new java.util.HashSet<>();
            for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) set.add(h.getStackInSlot(i).getItem());
            holds.put(be, set);
        }
        Map<BlockPos, List<ItemStack>> by = new LinkedHashMap<>();
        Inventory inv = p.getInventory();
        for (int slot = 9; slot < 36; slot++) {                                // the main pack only: 0-8 is the hotbar
            ItemStack s = inv.items.get(slot);
            if (!movable(s) || only != null && s.getItem() != only) continue;
            for (var e : holds.entrySet()) {
                if (!e.getValue().contains(s.getItem())) continue;
                IItemHandler h = handler(e.getKey());
                if (h == null) continue;
                ItemStack rest = ItemHandlerHelper.insertItemStacked(h, s.copy(), true);
                int fits = s.getCount() - rest.getCount();
                if (fits <= 0) continue;                                       // this chest is full of it: try the next
                ItemStack part = s.copy();
                part.setCount(fits);
                s.shrink(fits);
                if (s.isEmpty()) inv.items.set(slot, ItemStack.EMPTY);
                by.computeIfAbsent(e.getKey().getBlockPos(), k -> new ArrayList<>()).add(part);
                if (s.isEmpty()) break;
            }
        }
        if (by.isEmpty()) return new Plan(List.of(), NOTHING);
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
