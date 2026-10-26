package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Whether the Hunt is on in this world. The Dragon was the Obliterator's jailer: the first time one dies the gate has no keeper, the Obliterator is free,
 * and from then on its Watchers are everywhere and its hounds cross every world for the marked. It goes on until the Obliterator itself is killed, and
 * then never again. Kept on the Overworld's data; a world that killed its Dragon before this was built is open from its End's own record.
 */
public final class HuntState extends SavedData {
    private static final String NAME = "groidcinematics_hunt";
    private boolean gate, over;

    private static HuntState load(CompoundTag tag) {
        HuntState s = new HuntState();
        s.gate = tag.getBoolean("gate");
        s.over = tag.getBoolean("over");
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("gate", gate);
        tag.putBoolean("over", over);
        return tag;
    }

    private static HuntState of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(HuntState::load, HuntState::new, NAME);
    }

    /** The Hunt is running: the gate is open and the Obliterator lives. */
    public static boolean on(MinecraftServer server) {
        if (server == null) return false;
        HuntState s = of(server);
        if (s.over) return false;
        if (!s.gate) {
            ServerLevel end = server.getLevel(Level.END);
            if (end != null && end.getDragonFight() != null && end.getDragonFight().hasPreviouslyKilledDragon()) open(server);
        }
        return s.gate;
    }

    /** A Dragon has died: the gate has no keeper. */
    public static void open(MinecraftServer server) {
        HuntState s = of(server);
        if (s.gate) return;
        s.gate = true;
        s.setDirty();
    }

    /** The Obliterator is dead: the Hunt ends for every player, for good. */
    public static void end(MinecraftServer server) {
        HuntState s = of(server);
        if (s.over) return;
        s.over = true;
        s.setDirty();
    }

    public static boolean over(MinecraftServer server) {
        return server != null && of(server).over;
    }

    /** Dev: open the gate again (and undo the end), or shut it. */
    public static void set(MinecraftServer server, boolean open) {
        HuntState s = of(server);
        s.gate = open;
        s.over = false;
        s.setDirty();
    }
}
