package com.groid.cinematics.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashSet;
import java.util.Set;

/** The world's own record of which Apex bosses (tier 4) anyone has felled: the lock the Mythics wait on ("every Apex has fallen", anyone's kills). */
public final class WorldApex extends SavedData {
    private static final String KEY = "groid_world_apex";
    private final Set<String> felled = new HashSet<>();

    private static WorldApex get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(WorldApex::load, WorldApex::new, KEY);
    }

    private static WorldApex load(CompoundTag tag) {
        WorldApex w = new WorldApex();
        ListTag l = tag.getList("felled", Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) w.felled.add(l.getString(i));
        return w;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (String s : felled) l.add(StringTag.valueOf(s));
        tag.put("felled", l);
        return tag;
    }

    static void record(MinecraftServer server, String id) {
        if (server == null) return;
        WorldApex w = get(server);
        if (w.felled.add(id)) w.setDirty();
    }

    /** Apex bosses nobody on this world has felled yet (online players' own records count too, so progress made before this record existed is not lost). */
    public static int left(MinecraftServer server) {
        WorldApex w = get(server);
        int n = 0;
        for (WispProgress.Entry e : WispProgress.roster().values()) {
            if (e.tier() != 4 || WispProgress.PAIMON_ID.equals(e.id()) || w.felled.contains(e.id())) continue;
            boolean any = false;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) if (WispProgress.beatenBy(p, e.id())) { any = true; break; }
            if (any) { w.felled.add(e.id()); w.setDirty(); } else n++;
        }
        return n;
    }
}
