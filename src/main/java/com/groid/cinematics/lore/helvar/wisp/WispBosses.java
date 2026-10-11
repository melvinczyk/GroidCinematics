package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/**
 * What the Wisp may light up. It is small: it marks ordinary mobs near its player, never a boss or miniboss (too strong for it), only within {@link #RANGE} blocks of them,
 * and not at all if they told it to stop highlighting.
 */
final class WispBosses {
    /** How far from the player a mob can be and still be highlighted. */
    static final double RANGE = 32;

    private static final String[] NAMES = {"helvar", "ignis", "ashlord", "hadean", "azazel", "netherman", "obliterator", "pursuer", "guardian", "immortal", "monstrosity", "roaring", "harbinger", "grave_construct",
            "maledictus", "paladin", "warlock", "chaos_spawner", "leviathan", "scylla", "cornelia", "remnant", "luxtructosaurus", "tremorzilla", "void_worm", "sandworm", "ur_ghast", "urghast", "warden", "wither",
            "ender_dragon", "lich", "titan", "boss", "champion", "king", "queen", "overlord", "colossus", "golem_boss", "pharaoh", "deep", "kraken", "ancient"};

    private WispBosses() {}

    /** A boss or miniboss: tagged one, anything with a lot of health, or anything with a boss's name. */
    static boolean bossLike(LivingEntity e) {
        if (e.getType().is(Tags.EntityTypes.BOSSES) || e.getMaxHealth() >= 80) return true;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        if (key == null) return false;
        String path = key.getPath().toLowerCase(Locale.ROOT);
        for (String n : NAMES) if (path.contains(n)) return true;
        return false;
    }

    /** May the Wisp highlight this for this player? */
    static boolean allowed(ServerPlayer p, LivingEntity e) {
        return !WispBrain.paused(p, WispBrain.HIGHLIGHT, p.serverLevel().getGameTime()) && e.isAlive() && !bossLike(e) && e.distanceTo(p) <= RANGE;
    }

    /** Lights {@code e} up for {@code ticks} if it may; true if it did. */
    static boolean highlight(ServerPlayer p, LivingEntity e, int ticks) {
        if (!allowed(p, e)) return false;
        e.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
        return true;
    }
}
