package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Finding an item by what the player calls it, in a modpack with thousands of them, and taking it out of storage that is theirs. A name is a set of words
 * ("gem dust", "sword", "cabbage"); an item matches if every word is one of the words of its registry name or its display name (a slip of a letter is
 * forgiven, a longer word may stand for a prefix), and the fewer other words it has, the better the match ("cabbage" is the Cabbage before it is Cabbage Seeds).
 */
final class WispItems {
    private static final Map<Item, Set<String>> WORDS = new HashMap<>();
    private static final String[] STORAGE_WORDS = {"chest", "barrel", "crate", "box", "drawer", "storage", "cabinet", "bin", "locker", "sack", "trunk"};

    private WispItems() {}

    /** The words an item answers to. */
    static Set<String> words(Item item) {
        return WORDS.computeIfAbsent(item, i -> {
            Set<String> w = new HashSet<>();
            var key = ForgeRegistries.ITEMS.getKey(i);
            if (key != null) for (String x : key.getPath().split("[_/]")) add(w, x);
            for (String x : i.getDescription().getString().toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) add(w, x);
            return w;
        });
    }

    private static void add(Set<String> w, String x) {
        if (x.isEmpty() || x.startsWith("item") || x.equals("block")) return;
        if (x.length() > 3 && x.endsWith("s") && !x.endsWith("ss") && !x.endsWith("us") && !x.endsWith("is")) x = x.substring(0, x.length() - 1);
        w.add(x);
    }

    /** Does the item answer to every word asked for? */
    static boolean matches(Item item, List<String> query) {
        Set<String> w = words(item);
        for (String t : query) {
            boolean hit = false;
            for (String x : w) {
                if (x.equals(t) || WispTalk.same(t, x) || (t.length() >= 4 && x.startsWith(t))) {
                    hit = true;
                    break;
                }
            }
            if (!hit) return false;
        }
        return true;
    }

    static Predicate<ItemStack> matcher(List<String> query) {
        return s -> !s.isEmpty() && matches(s.getItem(), query);
    }

    /** Lower is a closer match: how many words the item has beyond the ones asked for. */
    static int extra(Item item, List<String> query) {
        return words(item).size() - query.size();
    }

    static String name(Item item) {
        return new ItemStack(item).getHoverName().getString();
    }

    // ---------------------------------------------------------------- storage

    /** Is this block a place things are kept (a chest, barrel, shulker box, or a modded one by its name)? */
    static boolean storage(BlockState s) {
        if (s.getBlock() instanceof ChestBlock || s.getBlock() instanceof BarrelBlock || s.getBlock() instanceof ShulkerBoxBlock) return true;
        var key = ForgeRegistries.BLOCKS.getKey(s.getBlock());
        if (key == null || !s.hasBlockEntity()) return false;
        for (String w : STORAGE_WORDS) if (key.getPath().contains(w)) return true;
        return false;
    }

    static boolean storage(BlockEntity be) {
        if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity) return true;
        return be != null && storage(be.getBlockState()) && handler(be) != null;
    }

    private static IItemHandler handler(BlockEntity be) {
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
    }

    /**
     * Storage the Wisp must never use, to put into or take from: anything from Lootr (its loot is per player and not ours to move), anything still holding a loot table, and
     * anything inside a generated structure (a dungeon, a mineshaft, a bastion) unless the player put it down there themselves.
     */
    static boolean off_limits(ServerLevel level, BlockEntity be) {
        var key = ForgeRegistries.BLOCKS.getKey(be.getBlockState().getBlock());
        if (key != null && (key.getNamespace().equals("lootr") || key.getNamespace().contains("lootr") || key.getPath().contains("lootr"))) return true;
        var tag = be.saveWithoutMetadata();
        if (tag.contains("LootTable") || tag.contains("LootTableSeed") || tag.contains("LootrInfo") || tag.getAllKeys().stream().anyMatch(k -> k.toLowerCase(Locale.ROOT).contains("lootr"))) return true;
        BlockPos at = be.getBlockPos();
        return !WispOwned.get(level).wasPlaced(level, at) && level.structureManager().hasAnyStructureAt(at);
    }

    /** Storage the player owns, that has been opened (its loot, if it had any, is theirs), is not locked, and is within {@code r} blocks of them. */
    static List<BlockEntity> owned(ServerLevel level, ServerPlayer p, int r) {
        List<BlockEntity> out = new ArrayList<>();
        WispOwned owned = WispOwned.get(level);
        int cx0 = (p.getBlockX() - r) >> 4, cx1 = (p.getBlockX() + r) >> 4, cz0 = (p.getBlockZ() - r) >> 4, cz1 = (p.getBlockZ() + r) >> 4;
        for (int cx = cx0; cx <= cx1; cx++)
            for (int cz = cz0; cz <= cz1; cz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                for (BlockEntity be : ch.getBlockEntities().values()) {
                    BlockPos at = be.getBlockPos();
                    if (at.distSqr(p.blockPosition()) > (double) r * r || !storage(be) || !owned.owns(level, at, p.getUUID())) continue;
                    if (be instanceof BaseContainerBlockEntity b && !b.canOpen(p)) continue;
                    if (off_limits(level, be)) continue;                                        // Lootr, an unlooted loot chest, a dungeon's: not theirs to touch
                    out.add(be);
                }
            }
        return out;
    }

    /** How much of an item one storage block holds. */
    record Held(BlockPos pos, int count) {}

    /** What storage in {@code owned} holds that matches: item -> where it is and how much, nearest first. */
    static Map<Item, List<Held>> scan(List<BlockEntity> owned, ServerPlayer p, Predicate<ItemStack> want) {
        Map<Item, List<Held>> found = new HashMap<>();
        for (BlockEntity be : owned) {
            IItemHandler h = handler(be);
            if (h == null) continue;
            Map<Item, Integer> here = new HashMap<>();
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                if (!s.isEmpty() && want.test(s)) here.merge(s.getItem(), s.getCount(), Integer::sum);
            }
            for (var e : here.entrySet()) found.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).add(new Held(be.getBlockPos(), e.getValue()));
        }
        for (List<Held> l : found.values()) l.sort((a, b) -> Double.compare(a.pos().distSqr(p.blockPosition()), b.pos().distSqr(p.blockPosition())));
        return found;
    }

    /** Takes up to {@code max} of what matches out of the storage at {@code pos} (it is checked again: it may have changed), in stacks. */
    static List<ItemStack> take(ServerLevel level, BlockPos pos, ServerPlayer p, Predicate<ItemStack> want, int max) {
        List<ItemStack> out = new ArrayList<>();
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !storage(be) || !WispOwned.get(level).owns(level, pos, p.getUUID()) || off_limits(level, be)) return out;
        IItemHandler h = handler(be);
        if (h == null) return out;
        int left = max;
        for (int i = 0; i < h.getSlots() && left > 0; i++) {
            ItemStack s = h.getStackInSlot(i);
            if (s.isEmpty() || !want.test(s)) continue;
            ItemStack got = h.extractItem(i, Math.min(left, s.getCount()), false);
            if (!got.isEmpty()) {
                out.add(got);
                left -= got.getCount();
            }
        }
        if (!out.isEmpty()) be.setChanged();
        return out;
    }
}
