package com.groid.cinematics.core.command;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Method;
import java.util.List;

/**
 * The pack's own stat layers, run again on a boss that has been reset, the way kubejs/server_scripts/fix_boss_stats.js does for a boss
 * that is already spawned: AttributeSetter's base values for it (its own API, setter by setter) and Auto Leveling's bonus for the level it
 * already has. Both mods are optional and reached by reflection; absent, or changed in a way that breaks this, it does nothing and says so once.
 */
public final class BossStats {
    private static boolean warned;

    private BossStats() {}

    public static void reapply(LivingEntity e) {
        try {
            Class<?> api = Class.forName("com.httpedro.attributesetter.AttributeSetterAPI");
            Method entries = api.getMethod("getEntriesFor", LivingEntity.class);
            for (Object setter : (List<?>) entries.invoke(null, e)) {
                Method should = null, apply = null;
                for (Method m : setter.getClass().getMethods()) {
                    if (m.getParameterCount() != 1) continue;
                    if (m.getName().equals("shouldApply")) should = m;
                    else if (m.getName().equals("apply")) apply = m;
                }
                if (apply != null && (should == null || Boolean.TRUE.equals(should.invoke(setter, e)))) apply.invoke(setter, e);
            }
        } catch (ClassNotFoundException none) {
            // AttributeSetter is not installed: nothing to re-apply
        } catch (ReflectiveOperationException | RuntimeException ex) {
            warn("AttributeSetter", ex);
        }
        try {
            Class.forName("daripher.autoleveling.event.MobsLevelingEvents").getMethod("applyAttributeBonuses", LivingEntity.class).invoke(null, e);
        } catch (ClassNotFoundException none) {
            // Auto Leveling is not installed
        } catch (ReflectiveOperationException | RuntimeException ex) {
            warn("Auto Leveling", ex);
        }
    }

    private static void warn(String what, Exception ex) {
        if (warned) return;
        warned = true;
        GroidCinematics.LOG.warn("[cine] boss reset: could not re-apply {} stats ({}); the boss keeps the stats it has", what, ex.toString());
    }
}
