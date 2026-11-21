package com.groid.cinematics.compat.cataclysm;

import com.groid.cinematics.boss.BossScale;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Cataclysm's bosses hit with their attack damage (times a config number, plus a share of the victim's health), but what they leave behind
 * (flame strikes, storms, runes, rifts, death lasers, the Leviathan's tongue) hits with a config number. Those follow the boss's attack too; the
 * number is the effect's own {@code getDamage()}, anything over it a share of the victim's health (kept). Projectile-typed ones (laser, sagitta,
 * storm bringer, mob projectiles) already get Auto Leveling's projectile bonus. Ignis's shield bash is a written 4 plus 2% of the victim's health.
 */
final class CataScale {
    private static final String[] BOSSES = {"ancient_remnant", "ender_guardian", "ignis", "maledictus", "netherite_monstrosity", "scylla", "the_harbinger",
            "the_leviathan"};
    private static final BossScale.Moves BASH = BossScale.table(4F, 0.02F);
    private static final Map<Class<?>, Optional<Method>> DAMAGE = new HashMap<>();

    private CataScale() {}

    static void register() {
        for (String b : BOSSES)
            BossScale.register("cataclysm:" + b, 0F, (s, boss, v, r) -> {
                Entity by = s.getDirectEntity();
                if (by != null && by != boss) {
                    float d = damage(by);
                    return Float.isNaN(d) || r <= d ? 0F : r - d;
                }
                return "ignis".equals(b) && s.is(DamageTypes.MOB_ATTACK) ? BASH.share(s, boss, v, r) : Float.NaN;
            });
    }

    /** The effect's own number ({@code getDamage()}), or NaN if it has none. */
    private static float damage(Entity e) {
        Optional<Method> m = DAMAGE.computeIfAbsent(e.getClass(), c -> {
            try {
                Method g = c.getMethod("getDamage");
                Class<?> t = g.getReturnType();
                return t == float.class || t == double.class || t == int.class ? Optional.of(g) : Optional.empty();
            } catch (NoSuchMethodException ex) {
                return Optional.empty();
            }
        });
        if (m.isEmpty()) return Float.NaN;
        try {
            return ((Number) m.get().invoke(e)).floatValue();
        } catch (ReflectiveOperationException ex) {
            return Float.NaN;
        }
    }
}
