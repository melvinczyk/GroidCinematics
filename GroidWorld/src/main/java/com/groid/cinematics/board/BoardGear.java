package com.groid.cinematics.board;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What each player last wore and held (the four armor slots, main hand, off hand), so the champion's statue and the player card show their
 * real gear while they are offline. Taken every few seconds from everyone online and again as they log out.
 */
public final class BoardGear extends SavedData {
    /** The order gear is kept and sent in. */
    public static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    private final Map<UUID, List<ItemStack>> gear = new HashMap<>();
    /** Bumped on every change, so the board knows to resend. */
    private int version;

    public static BoardGear of(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(BoardGear::load, BoardGear::new, "groidcinematics_board_gear");
    }

    /** Takes {@code p}'s gear; true when it changed. */
    public boolean take(ServerPlayer p) {
        List<ItemStack> now = new ArrayList<>(SLOTS.length);
        for (EquipmentSlot s : SLOTS) now.add(p.getItemBySlot(s).copy());
        List<ItemStack> was = gear.get(p.getUUID());
        if (was != null && same(was, now)) return false;
        gear.put(p.getUUID(), now);
        version++;
        setDirty();
        return true;
    }

    public List<ItemStack> get(UUID id) {
        return gear.getOrDefault(id, List.of());
    }

    /** {@code id}'s gear; for someone never seen since the board began, read once from their saved player file. */
    public List<ItemStack> get(MinecraftServer s, UUID id) {
        if (!gear.containsKey(id) && TRIED.add(id)) fromDisk(s, id);
        return get(id);
    }

    private static final java.util.Set<UUID> TRIED = new java.util.HashSet<>();

    private void fromDisk(MinecraftServer s, UUID id) {
        java.io.File f = s.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).resolve(id + ".dat").toFile();
        if (!f.isFile()) return;
        try {
            CompoundTag t = net.minecraft.nbt.NbtIo.readCompressed(f);
            int held = t.getInt("SelectedItemSlot");
            ItemStack[] by = new ItemStack[SLOTS.length];
            java.util.Arrays.fill(by, ItemStack.EMPTY);
            for (Tag x : t.getList("Inventory", Tag.TAG_COMPOUND)) {
                CompoundTag it = (CompoundTag) x;
                int slot = it.getByte("Slot") & 255;
                int i = slot == 103 ? 0 : slot == 102 ? 1 : slot == 101 ? 2 : slot == 100 ? 3 : slot == held ? 4 : slot == 150 ? 5 : -1;
                if (i >= 0) by[i] = ItemStack.of(it);
            }
            gear.put(id, new ArrayList<>(List.of(by)));
            version++;
            setDirty();
        } catch (Exception ex) {
            com.groid.cinematics.GroidCinematics.LOG.warn("[projector] could not read {}'s gear from {}", id, f, ex);
        }
    }

    public int version() {
        return version;
    }

    private static boolean same(List<ItemStack> a, List<ItemStack> b) {
        for (int i = 0; i < a.size(); i++) if (!ItemStack.matches(a.get(i), b.get(i))) return false;
        return true;
    }

    static BoardGear load(CompoundTag t) {
        BoardGear g = new BoardGear();
        for (String k : t.getAllKeys()) {
            List<ItemStack> l = new ArrayList<>(SLOTS.length);
            for (Tag x : t.getList(k, Tag.TAG_COMPOUND)) l.add(ItemStack.of((CompoundTag) x));
            if (l.size() == SLOTS.length) g.gear.put(UUID.fromString(k), l);
        }
        return g;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        gear.forEach((u, l) -> {
            ListTag lt = new ListTag();
            for (ItemStack s : l) lt.add(s.save(new CompoundTag()));
            t.put(u.toString(), lt);
        });
        return t;
    }
}
