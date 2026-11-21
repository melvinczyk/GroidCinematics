package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Delve foes fit the run, not the pack's overworld numbers (docs/delve/FIGHTS.md, the owner's call 2026-11-13). The pack's AttributeSetter numbers and
 * permanent effects are tuned for open-world bosses (a Brainiac 1,395 health, a Kobolediator 886 and 32 damage), and our own variant types got none of them (a
 * Petrified Gladiator 180), so one "miniboss" was five times another.
 * <ul>
 * <li><b>Big fights</b> (a miniboss, guardian or optional boss; {@link #fight}): every modifier on health, damage, armour and toughness comes off, and the base
 * becomes the table's number for its role and depth, times its form, the orb's rating, the Pact and Unquiet. Health is a fight length times the damage a run's
 * player deals at that depth ({@link #dps}). Its permanent buffs (Resistance, Regeneration...) come off.</li>
 * <li><b>Every other foe</b> ({@link #clamp}): its base health and damage are held inside a band set by its family cost, so a boss-grade mob met as an ordinary
 * foe or an elite is not a wall, and a weak one is not paper. The depth ramp, elite multiplier and knacks go on top as before.</li>
 * </ul>
 * A normalized foe is tagged {@link #TAG}: the boss tracker's fix (BossFix) leaves it alone, or the first blow would put the pack's numbers back.
 */
public final class Norm {
    public static final String TAG = "delve_norm";

    /** Seconds a fight should last for a run's player (owner: miniboss 45-75 s). */
    static final double MINIBOSS_SECONDS = 60, GUARDIAN_SECONDS = 75, OPTIONAL_SECONDS = 120, BOSS_SECONDS = 150;
    /** Ordinary foes: base health {@code cost x HP_LOW..HP_HIGH}, base damage {@code cost x DMG_LOW..DMG_HIGH}. */
    static final double HP_LOW = 3, HP_HIGH = 9, DMG_LOW = 0.5, DMG_HIGH = 2;

    private Norm() {}

    /** The damage a second a run's player deals at {@code depth} (0-17): the Kit's iron sword at the start, run gear and boons by the end. A starting point, tune in play. */
    static double dps(int depth) {
        return 10 + 1.8 * depth;
    }

    static double seconds(RoomKind kind) {
        return switch (kind) {
            case GUARDIAN -> GUARDIAN_SECONDS;
            case NEMESIS -> OPTIONAL_SECONDS;
            case BOSS -> BOSS_SECONDS;
            default -> MINIBOSS_SECONDS;
        };
    }

    /** A big fight's numbers before its form, rating, Pact and Unquiet: health, melee damage, armour. */
    record Stats(double health, double damage, double armor) {}

    static Stats table(RoomKind kind, Encounters.Tier tier, int depth) {
        return table(kind, tier, depth, 1);
    }

    /** {@code len}: the fight's length against a plain boss's (a later Descent's final, a headliner, the keeper: Delve.fightLength). */
    static Stats table(RoomKind kind, Encounters.Tier tier, int depth, double len) {
        double dmg = (5 + 0.5 * depth) * (tier == Encounters.Tier.BOSS ? 1.25 : 1);
        return new Stats(seconds(kind) * len * dps(depth), dmg, 4 + 0.25 * depth);
    }

    /** The final numbers: the table times the form, the boost and Unquiet; the variant's own armour and the form's added. */
    static Stats stats(RoomKind kind, Encounters.Variant v, @Nullable Encounters.Form form, int depth, Rating.Boost boost, boolean unquiet) {
        return stats(kind, v.tier(), form, depth, boost, unquiet);
    }

    static Stats stats(RoomKind kind, Encounters.Variant v, @Nullable Encounters.Form form, int depth, Rating.Boost boost, boolean unquiet, double len) {
        return stats(kind, v.tier(), form, depth, boost, unquiet, len);
    }

    static Stats stats(RoomKind kind, Encounters.Tier tier, @Nullable Encounters.Form form, int depth, Rating.Boost boost, boolean unquiet) {
        return stats(kind, tier, form, depth, boost, unquiet, 1);
    }

    static Stats stats(RoomKind kind, Encounters.Tier tier, @Nullable Encounters.Form form, int depth, Rating.Boost boost, boolean unquiet, double len) {
        Stats t = table(kind, tier, depth, len);
        double hp = t.health() * (form == null ? 1 : form.health()) * boost.hp() * (unquiet ? 1.5 : 1);
        double dmg = t.damage() * (form == null ? 1 : form.damage()) * boost.dmg() * (unquiet ? 1.4 : 1);
        double armor = t.armor() + (form == null ? 0 : form.armor());
        return new Stats(Math.round(hp), dmg, armor);
    }

    /** A big fight's foe set to its numbers (after its kit is made: the kit's own health and damage modifiers come off with the rest). */
    static void fight(Mob m, Stats s) {
        m.addTag(TAG);
        m.getPersistentData().remove("LEVEL");
        for (Attribute a : new Attribute[] {Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS}) {
            AttributeInstance in = m.getAttribute(a);
            if (in == null) continue;
            for (AttributeModifier mod : new ArrayList<>(in.getModifiers())) in.removeModifier(mod.getId());
        }
        base(m, Attributes.MAX_HEALTH, s.health());
        base(m, Attributes.ATTACK_DAMAGE, s.damage());
        base(m, Attributes.ARMOR, s.armor());
        base(m, Attributes.ARMOR_TOUGHNESS, 0);
        for (MobEffect fx : buffs()) m.removeEffect(fx);
        m.setAbsorptionAmount(0);
        com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.setHealth(m.getMaxHealth()));
        com.groid.cinematics.GroidCinematics.LOG.info("[delve] {} fits the run: {} health, {} damage, {} armour", m.getType().getDescriptionId(),
                Math.round(m.getMaxHealth()), value(m, Attributes.ATTACK_DAMAGE), value(m, Attributes.ARMOR));
    }

    /** An attribute's value for the log, or "-" for a mob that has none (some bosses have no attack damage: their attacks are their own). */
    private static String value(Mob m, Attribute a) {
        AttributeInstance in = m.getAttribute(a);
        return in == null ? "-" : String.format("%.1f", in.getValue());
    }

    /** The pack's permanent buffs on a boss (permanenteffects.txt): taken off a delve foe. A method, so the tests need no registries. */
    private static MobEffect[] buffs() {
        return new MobEffect[] {MobEffects.DAMAGE_RESISTANCE, MobEffects.REGENERATION, MobEffects.ABSORPTION, MobEffects.HEALTH_BOOST, MobEffects.DAMAGE_BOOST,
                MobEffects.FIRE_RESISTANCE};
    }

    /** An ordinary foe (after it joined: the pack's numbers are on it by then): base health and damage held in its cost's band, its permanent buffs off. */
    static void clamp(Mob m, int cost) {
        m.addTag(TAG);
        clampBase(m, Attributes.MAX_HEALTH, cost * HP_LOW, cost * HP_HIGH);
        clampBase(m, Attributes.ATTACK_DAMAGE, cost * DMG_LOW, cost * DMG_HIGH);
        for (MobEffect fx : buffs()) {
            MobEffectInstance on = m.getEffect(fx);
            if (on != null && on.getDuration() > 20 * 60 * 10) m.removeEffect(fx);                     // a permanent one is the pack's; a knack's or a boon's is short
        }
    }

    /** Base inside [lo, hi]; a mob with no such attribute (or a 0 base: its attacks do not read it) is left alone. */
    static double band(double base, double lo, double hi) {
        return base <= 0 ? base : Math.max(lo, Math.min(hi, base));
    }

    private static void clampBase(Mob m, Attribute a, double lo, double hi) {
        AttributeInstance in = m.getAttribute(a);
        if (in == null) return;
        double was = in.getBaseValue(), now = band(was, lo, hi);
        if (now == was) return;
        in.setBaseValue(now);
        com.groid.cinematics.GroidCinematics.LOG.info("[delve] {} {} held to its band: {} -> {}", m.getType().getDescriptionId(), a.getDescriptionId(), Math.round(was), Math.round(now));
    }

    private static void base(Mob m, Attribute a, double v) {
        AttributeInstance in = m.getAttribute(a);
        if (in != null) in.setBaseValue(v);
    }

    public static boolean normalized(LivingEntity e) {
        return e.getTags().contains(TAG);
    }

    private static Map<ResourceLocation, Integer> costs;

    /** A foe's family cost (the lowest any set gives it), or 5 for one in no family (a kit's adds, an elite of its own). */
    static synchronized int cost(ResourceLocation entity) {
        if (costs == null) {
            costs = new HashMap<>();
            for (Theme t : DelveData.themes()) for (Theme.Family f : t.families()) costs.merge(f.entity(), f.cost(), Math::min);
        }
        return costs.getOrDefault(entity, 5);
    }

}
