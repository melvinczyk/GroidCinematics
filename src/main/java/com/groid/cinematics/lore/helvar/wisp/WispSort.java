package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * "Sort my inventory", "organise this chest": like things together, partial stacks merged, in a sensible order (tools and weapons, armour, food, blocks,
 * the rest, each by name). The inventory is its player's backpack (the hotbar, armour and off hand are left as they are); a chest is the one they look at, or
 * the nearest of theirs, never anyone else's or a loot chest.
 */
final class WispSort {
    private WispSort() {}

    private static final Comparator<ItemStack> ORDER = Comparator.<ItemStack>comparingInt(WispSort::rank)
            .thenComparing(s -> String.valueOf(ForgeRegistries.ITEMS.getKey(s.getItem())))
            .thenComparing(s -> s.getHoverName().getString())
            .thenComparing(ItemStack::getCount, Comparator.reverseOrder());

    private static int rank(ItemStack s) {
        if (s.getItem() instanceof TieredItem || s.isDamageableItem() && !(s.getItem() instanceof ArmorItem)) return 0;
        if (s.getItem() instanceof ArmorItem) return 1;
        if (s.isEdible()) return 2;
        if (s.getItem() instanceof BlockItem) return 3;
        return 4;
    }

    /** The stacks merged (same item and data together, up to a full stack) and put in order. */
    static List<ItemStack> tidy(List<ItemStack> in) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : in) {
            if (s.isEmpty()) continue;
            ItemStack left = s.copy();
            for (ItemStack o : out) {
                if (left.isEmpty()) break;
                if (ItemStack.isSameItemSameTags(o, left) && o.getCount() < o.getMaxStackSize()) {
                    int move = Math.min(left.getCount(), o.getMaxStackSize() - o.getCount());
                    o.grow(move);
                    left.shrink(move);
                }
            }
            if (!left.isEmpty()) out.add(left);
        }
        out.sort(ORDER);
        return out;
    }

    /** How many slots now hold something different from before. */
    private static int changed(List<ItemStack> before, List<ItemStack> after, int slots) {
        int n = 0;
        for (int i = 0; i < slots; i++) {
            ItemStack a = i < before.size() ? before.get(i) : ItemStack.EMPTY, b = i < after.size() ? after.get(i) : ItemStack.EMPTY;
            if (!ItemStack.matches(a, b)) n++;
        }
        return n;
    }

    static List<String> inventory(ServerLevel level, ServerPlayer p, Wisp w) {
        var inv = p.getInventory();
        List<ItemStack> before = new ArrayList<>();
        for (int i = 9; i < 36; i++) before.add(inv.getItem(i));
        List<ItemStack> after = tidy(before);
        int n = changed(before, after, 27);
        if (n == 0) return WispMind.L(WispLines.say(p, "sort_inv_nothing"));
        for (int i = 0; i < 27; i++) inv.setItem(9 + i, i < after.size() ? after.get(i) : ItemStack.EMPTY);
        inv.setChanged();
        level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 14, 0.4, 0.5, 0.4, 0.02);
        level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.BUNDLE_INSERT, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.2F);
        WispRoutine.done(p, WispRoutine.Chore.SORT_INV, p.blockPosition());                    // it learns where they like their things sorted
        return WispMind.L(WispLines.say(p, "sort_inv_done", "count", String.valueOf(n)));
    }

    /** The storage of theirs they look at (8 blocks), else the nearest of theirs within 12. */
    static BlockEntity target(ServerLevel level, ServerPlayer p) {
        HitResult hit = p.pick(8, 0, false);
        if (hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK) {
            BlockEntity be = level.getBlockEntity(b.getBlockPos());
            if (be != null && WispItems.storage(be) && WispOwned.get(level).owns(level, be.getBlockPos(), p.getUUID()) && !WispItems.off_limits(level, be)) return be;
        }
        BlockEntity best = null;
        double near = 12 * 12;
        for (BlockEntity be : WispItems.owned(level, p, 12)) {
            double d = be.getBlockPos().distToCenterSqr(p.position());
            if (d < near) {
                near = d;
                best = be;
            }
        }
        return best;
    }

    /** Lids it opened, to shut again in a moment. */
    private static final List<Object[]> OPEN = new ArrayList<>();

    static List<String> chest(ServerLevel level, ServerPlayer p, Wisp w) {
        BlockEntity be = target(level, p);
        IItemHandler h = be == null ? null : WispItems.handler(be);
        if (h == null) return WispMind.L(WispLines.say(p, "sort_chest_none"));
        List<ItemStack> before = new ArrayList<>();
        for (int i = 0; i < h.getSlots(); i++) before.add(h.getStackInSlot(i).copy());
        List<ItemStack> after = tidy(before);
        int n = changed(before, after, h.getSlots());
        if (n == 0) return WispMind.L(WispLines.say(p, "sort_inv_nothing"));
        if (h instanceof IItemHandlerModifiable mod) for (int i = 0; i < h.getSlots(); i++) mod.setStackInSlot(i, i < after.size() ? after.get(i) : ItemStack.EMPTY);
        else {                                                                           // a handler it can only take from and put into: out with all of it, back in order
            List<ItemStack> out = new ArrayList<>();
            for (int i = 0; i < h.getSlots(); i++) out.add(h.extractItem(i, 64, false));
            for (ItemStack s : tidy(out)) {
                ItemStack left = s;
                for (int i = 0; i < h.getSlots() && !left.isEmpty(); i++) left = h.insertItem(i, left, false);
                if (!left.isEmpty()) p.getInventory().placeItemBackInInventory(left);       // never lost
            }
        }
        be.setChanged();
        BlockPos at = be.getBlockPos();
        WispStash.lid(level, at, true);
        OPEN.add(new Object[]{level, at, level.getGameTime() + 30});
        level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.02);
        WispRoutine.done(p, WispRoutine.Chore.SORT_CHEST, at);
        return WispMind.L(WispLines.say(p, "sort_chest_done", "count", String.valueOf(n)));
    }

    /** Shuts lids whose time has come (from {@link Wisps#tick}). */
    static void tick(ServerLevel level) {
        OPEN.removeIf(o -> {
            if (o[0] != level || level.getGameTime() < (Long) o[2]) return false;
            WispStash.lid(level, (BlockPos) o[1], false);
            return true;
        });
    }
}
