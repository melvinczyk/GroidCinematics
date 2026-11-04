package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.LivingEntity;

/** Auto Leveling, reached by reflection (it is optional): stamps a level on a foe and applies that level's bonuses, the way {@code BossFix} does for bosses. */
final class Levels {
    private static boolean warned;

    private Levels() {}

    static boolean available() {
        try {
            Class.forName("daripher.autoleveling.event.MobsLevelingEvents");
            return true;
        } catch (ClassNotFoundException none) {
            return false;
        }
    }

    /** True when {@code e} now carries {@code level}. */
    static boolean stamp(LivingEntity e, int level) {
        if (level <= 0) return false;
        try {
            Class<?> events = Class.forName("daripher.autoleveling.event.MobsLevelingEvents");
            events.getMethod("setLevel", LivingEntity.class, int.class).invoke(null, e, level);
            events.getMethod("applyAttributeBonuses", LivingEntity.class).invoke(null, e);
            return true;
        } catch (ClassNotFoundException none) {
            return false;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            if (!warned) GroidCinematics.LOG.warn("[delve] could not set an Auto Leveling level ({}); levels left alone", ex.toString());
            warned = true;
            return false;
        }
    }
}
