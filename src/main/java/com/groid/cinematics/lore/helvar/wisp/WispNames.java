package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The names the Wisp knows players by ("call me Nick", {@code /groidlore wispname <player> <name>}), kept in the world's own saved data and not only on the player. A name
 * kept on the player alone is lost whenever the player's data is (a reset, a copied or replaced world, a player file that did not come back), and it was; this file sits
 * with the world and is put back onto the player when they log in. Players are told apart by UUID.
 */
final class WispNames extends SavedData {
    private static final String ID = "groidcinematics_wisp_names";
    private final Map<UUID, String> names = new HashMap<>();

    static WispNames get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(WispNames::load, WispNames::new, ID);
    }

    private static WispNames load(CompoundTag tag) {
        WispNames n = new WispNames();
        for (Tag t : tag.getList("Names", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (c.hasUUID("Id") && !c.getString("Name").isEmpty()) n.names.put(c.getUUID("Id"), c.getString("Name"));
        }
        return n;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (var e : names.entrySet()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", e.getKey());
            c.putString("Name", e.getValue());
            l.add(c);
        }
        tag.put("Names", l);
        return tag;
    }

    /** The name kept for this player, or null. */
    static String of(ServerPlayer p) {
        return p.getServer() == null ? null : get(p.getServer()).names.get(p.getUUID());
    }

    /** Keeps (or, with null, forgets) the name for this player, and writes it to disk soon. */
    static void set(ServerPlayer p, String name) {
        if (p.getServer() == null) return;
        WispNames n = get(p.getServer());
        if (name == null ? n.names.remove(p.getUUID()) != null : !name.equals(n.names.put(p.getUUID(), name))) n.setDirty();
    }
}
