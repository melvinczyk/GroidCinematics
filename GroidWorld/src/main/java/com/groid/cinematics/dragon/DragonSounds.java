package com.groid.cinematics.dragon;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;

/** Keeps the game's dragon from growling on its own timer (its sounds are ours now). */
public final class DragonSounds {
    private static Field growl;

    private DragonSounds() {}

    public static void holdGrowl(EnderDragon d) {
        try {
            if (growl == null) growl = ObfuscationReflectionHelper.findField(EnderDragon.class, "f_31075_");
            growl.setInt(d, 200);
        } catch (Throwable ignored) {
        }
    }
}
