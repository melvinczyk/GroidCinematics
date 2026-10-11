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

    private record Move(BlockPos pos, ItemStack stack) {}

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

    /** Result lines for the player. */
    static List<String> store(ServerLevel level, ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return List.of("Creative has infinite room. I'll sit this one out.");
        List<BlockEntity> chests = WispItems.owned(level, p, RANGE);
        if (chests.isEmpty()) return List.of("I don't see a chest of yours within " + RANGE + " blocks. I only touch ones you placed or opened.");
        chests.sort((a, b) -> Double.compare(a.getBlockPos().distSqr(p.blockPosition()), b.getBlockPos().distSqr(p.blockPosition())));
        Map<BlockEntity, java.util.Set<Item>> holds = new LinkedHashMap<>();
        for (BlockEntity be : chests) {
            IItemHandler h = handler(be);
            if (h == null) continue;
            java.util.Set<Item> set = new java.util.HashSet<>();
            for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) set.add(h.getStackInSlot(i).getItem());
            holds.put(be, set);
        }
        List<Move> moves = new ArrayList<>();
        Map<Item, Integer> total = new LinkedHashMap<>();
        java.util.Set<BlockPos> used = new java.util.LinkedHashSet<>();
        Inventory inv = p.getInventory();
        for (int slot = 9; slot < 36; slot++) {                                // the main pack only: 0-8 is the hotbar
            ItemStack s = inv.items.get(slot);
            if (!movable(s)) continue;
            for (var e : holds.entrySet()) {
                if (!e.getValue().contains(s.getItem())) continue;
                BlockEntity be = e.getKey();
                if (level.getBlockEntity(be.getBlockPos()) != be || !WispOwned.get(level).owns(level, be.getBlockPos(), p.getUUID())) continue;     // changed under us: skip it
                IItemHandler h = handler(be);
                if (h == null) continue;
                ItemStack rest = ItemHandlerHelper.insertItemStacked(h, s.copy(), true);
                int fits = s.getCount() - rest.getCount();
                if (fits <= 0) continue;                                       // this chest is full of it: try the next
                ItemStack part = s.copy();
                part.setCount(fits);
                ItemStack left = ItemHandlerHelper.insertItemStacked(h, part, false);
                int put = fits - left.getCount();
                if (put <= 0) continue;
                s.shrink(put);
                if (s.isEmpty()) inv.items.set(slot, ItemStack.EMPTY);
                ItemStack logged = part.copy();
                logged.setCount(put);
                moves.add(new Move(be.getBlockPos(), logged));
                total.merge(part.getItem(), put, Integer::sum);
                used.add(be.getBlockPos());
                be.setChanged();
                if (s.isEmpty()) break;
            }
        }
        if (moves.isEmpty()) return List.of("Nothing in your pack matches what your chests already hold. (I only add to a chest that has that item, and I leave your hotbar, gear and food alone.)");
        LOGS.put(p.getUUID(), new Log(System.currentTimeMillis(), level.dimension(), moves));
        p.containerMenu.broadcastChanges();
        p.inventoryMenu.broadcastChanges();
        List<String> bits = new ArrayList<>();
        int shown = 0;
        for (var e : total.entrySet()) {
            if (shown++ >= 4) break;
            bits.add(e.getValue() + " " + WispItems.name(e.getKey()));
        }
        return List.of("Put away " + String.join(", ", bits) + (total.size() > 4 ? " and " + (total.size() - 4) + " more kinds" : "") + " in " + used.size() + " chest" + (used.size() == 1 ? "" : "s") + ". Say 'undo' within five minutes to take it back.");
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
