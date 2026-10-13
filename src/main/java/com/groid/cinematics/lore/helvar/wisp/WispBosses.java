package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.Tags;

/**
 * What the Wisp may light up. It is small: it marks ordinary mobs near its player, never a boss or miniboss as the pack lists them (the groid:bosses and groid:minibosses entity tags), only within {@link #RANGE} blocks of them,
 * and not at all if they told it to stop highlighting.
 */
final class WispBosses {
    /** How far from the player a mob can be and still be highlighted. */
    static final double RANGE = 32;

    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> ALL = tag("all_bosses"), BOSSES = tag("bosses"), MINIBOSSES = tag("minibosses");

    private static net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> tag(String name) {
        return net.minecraft.tags.TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("groid", name));
    }

    private WispBosses() {}

    /** One of the pack's bosses or minibosses: the lists the pack keeps as the entity tags groid:bosses (tiers 1-5), groid:minibosses and groid:all_bosses (and forge:bosses besides), or the roster. */
    static boolean bossLike(LivingEntity e) {
        return bossType(e.getType());
    }

    /** The same, for a kind of mob rather than one standing there. */
    static boolean bossType(net.minecraft.world.entity.EntityType<?> t) {
        var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(t);
        if (key != null && (WispProgress.isRosterBoss(key) || WispProgress.isRosterMiniboss(key))) return true;
        return t.is(ALL) || t.is(BOSSES) || t.is(MINIBOSSES) || t.is(Tags.EntityTypes.BOSSES);
    }

    /** A miniboss, by the pack's roster or entity tags (not a full boss). Excludes vanilla. */
    static boolean minibossType(net.minecraft.world.entity.EntityType<?> t) {
        var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(t);
        if (key != null) {
            if ("minecraft".equals(key.getNamespace())) return false;
            if (WispProgress.isRosterMiniboss(key)) return true;
        }
        return t.is(MINIBOSSES) && !t.is(BOSSES);
    }

    /** May the Wisp highlight this for this player? */
    static boolean allowed(ServerPlayer p, LivingEntity e) {
        return !WispBrain.paused(p, WispBrain.HIGHLIGHT, p.serverLevel().getGameTime()) && e.isAlive() && !bossLike(e) && e.distanceTo(p) <= RANGE;
    }

    /** In battle mode a boss is marked too: it is the thing they most need to see. Still never past the range, never for a player who turned highlighting off. */
    static boolean markInBattle(ServerPlayer p, LivingEntity e, int ticks) {
        if (WispBrain.paused(p, WispBrain.HIGHLIGHT, p.serverLevel().getGameTime()) || !e.isAlive() || e.distanceTo(p) > RANGE) return false;
        e.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
        return true;
    }

    /** Lights {@code e} up for {@code ticks} if it may; true if it did. */
    static boolean highlight(ServerPlayer p, LivingEntity e, int ticks) {
        if (!allowed(p, e)) return false;
        e.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
        return true;
    }
}
