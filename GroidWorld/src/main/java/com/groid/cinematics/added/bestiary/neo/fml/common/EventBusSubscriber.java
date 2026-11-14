/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.api.distmarker.Dist
 */
package com.groid.cinematics.added.bestiary.neo.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.minecraftforge.api.distmarker.Dist;

@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.TYPE})
public @interface EventBusSubscriber {
    public String modid() default "";

    public Dist[] value() default {Dist.CLIENT, Dist.DEDICATED_SERVER};

    public Bus bus() default Bus.GAME;

    public static enum Bus {
        GAME,
        MOD;

    }
}

