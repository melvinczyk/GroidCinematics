package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Whose storage is whose, as far as the Wisp is concerned: a chest, barrel or crate belongs to the player who placed it, or failing that the first player
 * to open it (so one they have looted). The Wisp only ever reaches into storage that belongs to the player who asked.
 */
final class WispOwned extends SavedData {
    static final String NAME = "groid_wisp_owned";
    private final Map<String, UUID> owners = new HashMap<>();
    private final java.util.Set<String> placed = new java.util.HashSet<>();                // storage a player put down themselves (not merely opened)

    static WispOwned get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(WispOwned::load, WispOwned::new, NAME);
    }

    private static String key(ServerLevel level, BlockPos pos) {
        return level.dimension().location() + "|" + pos.asLong();
    }

    /** Claims it for {@code who} unless somebody already has. */
    void claim(ServerLevel level, BlockPos pos, UUID who) {
        if (owners.putIfAbsent(key(level, pos), who) == null) setDirty();
    }

    /** {@code who} has just placed this: it is theirs, whatever stood here before. */
    void claimPlaced(ServerLevel level, BlockPos pos, UUID who) {
        String k = key(level, pos);
        owners.put(k, who);
        placed.add(k);
        setDirty();
    }

    /** Was it put down by its owner (as opposed to being something they found and opened, like a dungeon chest)? */
    boolean wasPlaced(ServerLevel level, BlockPos pos) {
        return placed.contains(key(level, pos));
    }

    /** Where players have put storage down in this dimension (opened-only storage does not count). */
    java.util.List<BlockPos> placedIn(ServerLevel level) {
        String prefix = level.dimension().location() + "|";
        java.util.List<BlockPos> out = new java.util.ArrayList<>();
        for (String k : placed) if (k.startsWith(prefix)) out.add(BlockPos.of(Long.parseLong(k.substring(prefix.length()))));
        return out;
    }

    UUID owner(ServerLevel level, BlockPos pos) {
        return owners.get(key(level, pos));
    }

    boolean owns(ServerLevel level, BlockPos pos, UUID who) {
        return who.equals(owners.get(key(level, pos)));
    }

    void release(ServerLevel level, BlockPos pos) {
        placed.remove(key(level, pos));
        if (owners.remove(key(level, pos)) != null) setDirty();
    }

    static WispOwned load(CompoundTag t) {
        WispOwned o = new WispOwned();
        for (Tag e : t.getList("owned", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) e;
            try {
                o.owners.put(c.getString("k"), UUID.fromString(c.getString("o")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (net.minecraft.nbt.Tag e : t.getList("placed", Tag.TAG_STRING)) o.placed.add(e.getAsString());
        return o;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        ListTag l = new ListTag();
        owners.forEach((k, v) -> {
            CompoundTag c = new CompoundTag();
            c.putString("k", k);
            c.putString("o", v.toString());
            l.add(c);
        });
        t.put("owned", l);
        ListTag pl = new ListTag();
        for (String k : placed) pl.add(net.minecraft.nbt.StringTag.valueOf(k));
        t.put("placed", pl);
        return t;
    }
}
