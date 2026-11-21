package com.groid.cinematics.added.slopstrocity.util;

import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * GROID: the vanilla members his NeoForge build opened with an access transformer (META-INF/accesstransformer.cfg), reached by reflection under their SRG names
 * instead: Groid World has no access transformer, and these names hold in the dev run and in the built jar alike.
 */
public final class Access {
    private Access() {}

    public static final Field FALLING_BLOCK_STATE = field(net.minecraft.world.entity.item.FallingBlockEntity.class, "f_31946_");          // blockState
    public static final Field FALLING_CANCEL_DROP = field(net.minecraft.world.entity.item.FallingBlockEntity.class, "f_31947_");          // cancelDrop

    private static Field field(Class<?> c, String srg) {
        return ObfuscationReflectionHelper.findField(c, srg);
    }

    public static Object get(Field f, Object on) {
        try {
            return f.get(on);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void set(Field f, Object on, Object value) {
        try {
            f.set(on, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Object call(Method m, Object on, Object... args) {
        try {
            return m.invoke(on, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
