package com.groid.cinematics.added.devourer.network;

import java.util.Collections;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;

/** GROID: there is no server-to-client config sync in the port; every read answers from the local config. */
public final class SyncedCommonConfig {
    private static volatile Map<String, Object> values = Collections.emptyMap();

    private SyncedCommonConfig() {
    }

    public static void accept(Map<String, Object> synced) {
        values = synced;
    }

    public static void clear() {
        values = Collections.emptyMap();
    }

    public static boolean isActive() {
        return !values.isEmpty();
    }

    public static boolean getBoolean(ForgeConfigSpec.BooleanValue local) {
        boolean bl;
        Object v = values.get(String.join((CharSequence)".", local.getPath()));
        if (v instanceof Boolean) {
            Boolean b = (Boolean)v;
            bl = b;
        } else {
            bl = (Boolean)local.get();
        }
        return bl;
    }

    public static Object serverValue(ForgeConfigSpec.ConfigValue<?> local) {
        return values.get(String.join((CharSequence)".", local.getPath()));
    }

    public static Object serverValue(String path) {
        return values.get(path);
    }
}

