package com.groid.cinematics.core.caps;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Caps how much health a capped boss can lose, at the one place every loss passes through: {@code LivingEntity.setHealth}
 * (see {@code mixin.LivingEntityCapMixin}). Capping there, after armor, Resistance and protection, means the number in the settings is what the boss
 * really loses; and it holds for every boss mod, including those that skip Forge's damage events (Sandworm, Luxtructosaurus, Tremorzilla, Void Worm,
 * Boros took 8,000 to 12,000 from one swing with the event-based caps loaded). Which bosses and what numbers is {@link CapRules} (a file and the settings
 * screen); nothing is cached beyond that, so a change holds from the next blow.
 */
public final class DamageCaps {
    private static final Set<ResourceLocation> REPORTED = new HashSet<>();
    /** When the caps last held a capped boss's drop to 0 (game time). */
    private static final Map<LivingEntity, Long> HELD = new WeakHashMap<>();
    /** While a boss's own script sets its health ({@link #uncapped}). */
    private static boolean scripted;

    private DamageCaps() {}

    /**
     * A boss's own scripted health, not a blow: never capped (Paimon's death at the end of his Ash scene: held to 475 by the caps, he was marked
     * dead but kept his health, and his body stood in the hall for good).
     */
    public static void uncapped(Runnable set) {
        boolean was = scripted;
        scripted = true;
        try {
            set.run();
        } finally {
            scripted = was;
        }
    }

    public static boolean scripted() {
        return scripted;
    }

    /**
     * The caps held a drop to 0 on this boss this tick or the one before. A blow held that way is no death and fires none; so a death event on a
     * boss still above 0 health just after is its mod's own scripted death ({@code setHealth(0)} then {@code die}), which must not be held: marked
     * dead but standing, it plays its death scene and is never gone (Paimon's, before {@link #uncapped}).
     */
    public static boolean heldDeath(LivingEntity boss) {
        Long at = HELD.get(boss);
        return at != null && boss.level().getGameTime() - at <= 1;
    }

    /** What {@code boss} may lose from this drop, or {@code asked} unchanged if it is not capped / caps are off / the config is not loaded yet. */
    public static float limit(LivingEntity boss, float asked, DamageCapMath.Window window) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(boss.getType());
        CapRules.Rule r = CapRules.rule(key);
        if (r == null || !r.enabled()) return asked;
        try {
            if (!CineConfig.CAPS_ENABLED.get()) return asked;
        } catch (IllegalStateException notLoaded) {
            return asked;
        }
        float health = boss.getHealth();
        float result = DamageCapMath.apply(health, asked, r.maxPerHit(), r.maxPerWindow(), r.window() ? r.windowTicks() : 0, window, boss.level().getGameTime());
        if (asked <= 0 && result > 0) HELD.put(boss, boss.level().getGameTime());
        if (result > asked && REPORTED.add(key)) {
            GroidCinematics.LOG.info("[caps] {}: a blow of {} was held to {} (first time this session; limits {} per hit, {} per {} ticks)",
                    r.name(), Math.round(health - asked), Math.round(health - result), Math.round(r.maxPerHit()), Math.round(r.maxPerWindow()), r.windowTicks());
        }
        return result;
    }

    /** Only the capped entity types, for the mixin's cheap early exit. */
    public static boolean isCapped(EntityType<?> type) {
        return CapRules.has(ForgeRegistries.ENTITY_TYPES.getKey(type));
    }
}
