package com.groid.cinematics.core.caps;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Caps how much health a capped boss can lose, at the one place every loss passes through: {@code LivingEntity.setHealth}
 * (see {@code mixin.LivingEntityCapMixin}). Capping there, after armor, Resistance and protection, means the number in the settings is what the boss
 * really loses; and it holds for every boss mod, including those that skip Forge's damage events (Sandworm, Luxtructosaurus, Tremorzilla, Void Worm,
 * Boros took 8,000 to 12,000 from one swing with the event-based caps loaded). Nothing is cached: the numbers are read from {@link CineConfig} on each hit,
 * so a change in {@code /groid config} holds from the next blow.
 */
public final class DamageCaps {
    private static final Map<ResourceLocation, CapBosses.Boss> BY_ID = new HashMap<>();
    private static final Set<ResourceLocation> REPORTED = new HashSet<>();

    static {
        for (CapBosses.Boss b : CapBosses.ALL) BY_ID.put(new ResourceLocation(b.id()), b);
    }

    private DamageCaps() {}

    /** What {@code boss} may lose from this drop, or {@code asked} unchanged if it is not capped / caps are off / the config is not loaded yet. */
    public static float limit(LivingEntity boss, float asked, DamageCapMath.Window window) {
        CapBosses.Boss b = BY_ID.get(ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()));
        if (b == null) return asked;
        double hit, perSecond;
        try {
            if (!CineConfig.CAPS_ENABLED.get()) return asked;
            hit = CineConfig.CAP_HIT.get(b.key()).get();
            perSecond = CineConfig.CAP_PER_SECOND.get(b.key()).get();
        } catch (IllegalStateException notLoaded) {
            return asked;
        }
        float health = boss.getHealth();
        float result = DamageCapMath.apply(health, asked, hit, perSecond, window, boss.level().getGameTime());
        if (result > asked && REPORTED.add(ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()))) {
            GroidCinematics.LOG.info("[caps] {}: a blow of {} was held to {} (first time this session; limits {} per hit, {} per second)",
                    b.label(), Math.round(health - asked), Math.round(health - result), Math.round(hit), Math.round(perSecond));
        }
        return result;
    }

    /** Only the boss entity types, for the mixin's cheap early exit. */
    public static boolean isCapped(EntityType<?> type) {
        return BY_ID.containsKey(ForgeRegistries.ENTITY_TYPES.getKey(type));
    }
}
