/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.ExplosionDamageCalculator
 *  net.minecraftforge.event.level.ExplosionEvent$Detonate
 */
package com.groid.cinematics.added.bestiary.v21;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraftforge.event.level.ExplosionEvent;

public final class Blasts {
    private static final ThreadLocal<Predicate<Entity>> NEXT = new ThreadLocal();

    private Blasts() {
    }

    public static ExplosionDamageCalculator sparing(Predicate<Entity> hurt) {
        NEXT.set(hurt);
        return new ExplosionDamageCalculator();
    }

    public static void filter(List<Entity> entities) {
        Predicate<Entity> hurt = NEXT.get();
        if (hurt == null) {
            return;
        }
        NEXT.remove();
        entities.removeIf(x -> !hurt.test((Entity)x));
    }

    public static void detonate(ExplosionEvent.Detonate e) {
        Predicate<Entity> hurt = NEXT.get();
        if (hurt == null) {
            return;
        }
        NEXT.remove();
        e.getAffectedEntities().removeIf(x -> !hurt.test((Entity)x));
    }
}

