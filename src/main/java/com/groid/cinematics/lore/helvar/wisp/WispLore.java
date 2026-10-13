package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Lore the Wisp lets slip at milestones: the first time a player brings down one of the pack's bosses, first sets foot in a dimension, or first walks into a place with a
 * story. Each is a hint, once per player, from {@link WispQA}'s lore pools (so it is only what the lore bible says, in its own voice), held until the Wisp can say it
 * safely (it is out, nothing is hunting the player, they are not hurt). Seen and waiting milestones are kept on the player, so a restart loses nothing.
 */
final class WispLore {
    private static final String SEEN = "GroidWispLoreSeen", WAIT = "GroidWispLoreWait", HOOKED = "GroidWispLoreHooked";

    /** What a kill's registry name contains -> the lore pool for it. First match wins, so the specific go before the general. */
    private static final Map<String, String> KILLS = new LinkedHashMap<>();
    /** Structures (by name) -> pool. */
    private static final Map<String, String> PLACES = new LinkedHashMap<>();

    static {
        String[][] k = {{"helvar", "who_is_helvar"}, {"ignis", "who_is_ignis"}, {"ashlord", "ashlord"}, {"hadean", "hadean_enforcer"}, {"azazel", "who_is_azazel"}, {"netherman", "who_is_azazel"},
                {"obliterator", "the_obliterator"}, {"pursuer", "annihilation_pursuer"}, {"ender_guardian", "ender_guardian"}, {"enderguardian", "ender_guardian"}, {"ender_dragon", "ender_dragon"},
                {"immortal", "the_immortal"}, {"monstrosity", "netherite_monstrosity"}, {"roaring", "roaring_knight"}, {"harbinger", "the_harbinger"}, {"grave_construct", "grave_construct"},
                {"maledictus", "maledictus"}, {"paladin", "possessed_paladin"}, {"warlock", "corpse_warlock"}, {"chaos_spawner", "chaos_spawner"}, {"leviathan", "the_leviathan"}, {"scylla", "scylla"},
                {"cornelia", "captain_cornelia"}, {"remnant", "the_ancient_remnant"}, {"luxtructosaurus", "luxtructosaurus"}, {"tremorzilla", "tremorzilla"}, {"void_worm", "void_worm"},
                {"sandworm", "sirok_sandworm"}, {"ur_ghast", "ur_ghast"}, {"urghast", "ur_ghast"}, {"warden", "ancient_cities_warden"}, {"wither", "the_wither_origin"}, {"lich", "lich_trespasser"}};
        for (String[] e : k) KILLS.put(e[0], e[1]);
        String[][] s = {{"sanctum", "what_are_sanctums"}, {"ancient_city", "ancient_cities_warden"}, {"catacomb", "builder_catacombs"}, {"builder", "builder_ruins"}, {"temple_of_duality", "temple_duality"}};
        for (String[] e : s) PLACES.put(e[0], e[1]);
    }

    private WispLore() {}

    private static ListTag list(ServerPlayer p, String key) {
        return p.getPersistentData().getList(key, Tag.TAG_STRING);
    }

    private static boolean has(ListTag l, String v) {
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(v)) return true;
        return false;
    }

    /** A milestone reached: {@code key} identifies it (once per player), {@code pool} is what to say, {@code lead} how it is introduced (or ""). */
    static void reached(ServerPlayer p, String key, String pool, String lead) {
        if (WispQA.line(pool, 0) == null) return;
        ListTag seen = list(p, SEEN), wait = list(p, WAIT);
        if (has(seen, key) || has(wait, key + "|" + pool + "|" + lead)) return;
        wait.add(StringTag.valueOf(key + "|" + pool + "|" + lead));
        p.getPersistentData().put(WAIT, wait);
    }

    /** They brought something down. */
    static void killed(ServerPlayer p, LivingEntity dead) {
        WispProgress.felled(p, dead);
        var key = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType());
        if (key == null) return;
        String path = key.getPath().toLowerCase(Locale.ROOT);
        for (var e : KILLS.entrySet())
            if (path.contains(e.getKey())) {
                reached(p, "kill:" + e.getValue(), e.getValue(), WispMind.nameOf(dead.getType()) + ". ");
                return;
            }
    }

    /** First time in a dimension. */
    static void dimension(ServerPlayer p, ResourceKey<Level> to) {
        String path = to.location().getPath();
        if (to == Level.NETHER) reached(p, "dim:nether", "what_are_sanctums", "The Nether. ");
        else if (to == Level.END) reached(p, "dim:end", "ender_dragon", "The End. ");
        else if (path.contains("twilight")) reached(p, "dim:twilight", "the_twilight", "");
        else if (path.contains("aether")) reached(p, "dim:aether", "the_aether", "");
    }

    /** Walking into a place with a story. Every few seconds, per player. */
    static void places(ServerLevel level, ServerPlayer p) {
        if (level.getGameTime() % 100 != 0) return;
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Structure s : level.structureManager().getAllStructuresAt(p.blockPosition()).keySet()) {
            var key = reg.getKey(s);
            if (key == null) continue;
            String path = key.getPath();
            for (var e : PLACES.entrySet())
                if (path.contains(e.getKey())) {
                    reached(p, "place:" + e.getValue(), e.getValue(), "");
                    return;
                }
        }
    }

    /** Every two seconds per player: say the next waiting one if it is a good moment. */
    static void tick(ServerLevel level, ServerPlayer p) {
        places(level, p);
        WispLoreGate.noteDeep(p);
        WispOffers.tick(level, p);
        WispRoutine.tick(level, p);
        WispPlaces.tick(level, p);
        WispDeeds.tick(level, p);
        WispJunk.tick(level, p);
        ListTag wait = list(p, WAIT);
        if (WispBrain.paused(p, WispBrain.LORE, level.getGameTime())) return;
        if (wait.isEmpty() || p.getHealth() < p.getMaxHealth() * 0.5F || WispFights.inFight(p, level.getGameTime())) return;
        if (!level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), m -> m.isAlive() && m.getTarget() == p).isEmpty()) return;
        String[] f = wait.getString(0).split("\\|", 3);
        int temper = switch (WispFeelings.tier(p, level.getGameTime())) {
            case ADORES, FRIENDLY -> 1;
            case COOL, HURT, FED_UP -> -1;
            default -> 0;
        };
        String line = WispQA.line(f[1], temper);
        if (line == null) {
            drop(p, wait);
            return;
        }
        boolean hooked = p.getPersistentData().getBoolean(HOOKED);
        String out = (f.length > 2 ? f[2] : "") + line + (hooked ? "" : " (Ask me about it any time.)");
        if (!Wisps.remarkAs(WispBrain.LORE, p, 1.0, 40, out)) return;                          // not now: it stays waiting
        p.getPersistentData().putBoolean(HOOKED, true);
        ListTag seen = list(p, SEEN);
        seen.add(StringTag.valueOf(f[0]));
        p.getPersistentData().put(SEEN, seen);
        drop(p, wait);
    }

    private static void drop(ServerPlayer p, ListTag wait) {
        wait.remove(0);
        p.getPersistentData().put(WAIT, wait);
    }
}
