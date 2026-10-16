package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;

/**
 * The world's ledger of what Azazel's fall has changed, saved with the overworld ({@code data/groidcinematics_azazel.dat}).
 * <ul>
 * <li>{@link #CHARIOT_DEAD}: the Divine Chariot has died. His mind broken, what he condensed is loose: this is what Fallen Gems and
 *     Affixes' extra rarities, gems and its endgame craft are gated behind. Datapacks read it as the loot condition
 *     {@code groidcinematics:ledger} / the recipe condition of the same name ({@link AzazelConditions}), commands and functions as
 *     {@code execute if score chariot_dead groid_ledger matches 1}.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class AzazelLedger extends SavedData {
    public static final String CHARIOT_DEAD = "chariot_dead";
    /**
     * Helvar's first Entered has played: for the world he is dead (docs/AGE_OF_THE_OPEN_HAND.md). Written once and never cleared by a re-kill of
     * the arena boss. Everything of his that is a world event reads it (see {@code openhand.OpenHand#helvarGone}).
     */
    public static final String HELVAR_ENTERED = "helvar_entered";
    /** The True Azazel (his body) has died. */
    public static final String TRUE_DEAD = "azazel_dead";
    public static final String OBJECTIVE = "groid_ledger";
    private static final String NAME = "groidcinematics_azazel";

    private final Set<String> flags = new HashSet<>();
    /** The flags as of the last time any server read or wrote them: what data conditions (which have no server to ask) read. */
    private static final Set<String> CACHE = new HashSet<>();

    /** For data conditions, which are checked while data loads: the ledger of the server that is starting or running. */
    public static boolean cached(String flag) {
        return CACHE.contains(flag);
    }

    /** Posted once on the Forge bus the first time the Chariot's death is written into the ledger. */
    public static final class ChariotFallen extends Event {
        public final MinecraftServer server;

        ChariotFallen(MinecraftServer server) {
            this.server = server;
        }
    }

    public static AzazelLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(AzazelLedger::load, AzazelLedger::new, NAME);
    }

    private static AzazelLedger load(CompoundTag tag) {
        AzazelLedger l = new AzazelLedger();
        for (Tag t : tag.getList("flags", Tag.TAG_STRING)) l.flags.add(t.getAsString());
        return l;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String f : flags) list.add(StringTag.valueOf(f));
        tag.put("flags", list);
        return tag;
    }

    public static boolean has(MinecraftServer server, String flag) {
        return get(server).flags.contains(flag);
    }

    /** Writes the flag; true when it was new. */
    public static boolean set(MinecraftServer server, String flag) {
        AzazelLedger l = get(server);
        if (!l.flags.add(flag)) return false;
        l.setDirty();
        mirror(server, flag, 1);
        GroidCinematics.LOG.info("[cine] ledger: {}", flag);
        if (CHARIOT_DEAD.equals(flag)) MinecraftForge.EVENT_BUS.post(new ChariotFallen(server));
        return true;
    }

    public static boolean clear(MinecraftServer server, String flag) {
        AzazelLedger l = get(server);
        if (!l.flags.remove(flag)) return false;
        l.setDirty();
        mirror(server, flag, 0);
        return true;
    }

    /** The flag as a score on a fake player of {@value #OBJECTIVE} (1 set, 0 not), for functions and predicates. */
    private static void mirror(MinecraftServer server, String flag, int value) {
        var board = server.getScoreboard();
        Objective o = board.getObjective(OBJECTIVE);
        if (o == null) o = board.addObjective(OBJECTIVE, ObjectiveCriteria.DUMMY, net.minecraft.network.chat.Component.literal("Groid ledger"),
                ObjectiveCriteria.RenderType.INTEGER);
        board.getOrCreatePlayerScore(flag, o).setScore(value);
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        for (String f : get(event.getServer()).flags) mirror(event.getServer(), f, 1);
    }
}
