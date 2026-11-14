/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.animal.Animal
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.event.ForgeEventFactory
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

public final class EventHooks {
    private EventHooks() {
    }

    public static boolean canEntityGrief(Level level, Entity entity) {
        return ForgeEventFactory.getMobGriefingEvent((Level)level, (Entity)entity);
    }

    public static boolean onAnimalTame(Animal animal, Player tamer) {
        return ForgeEventFactory.onAnimalTame((Animal)animal, (Player)tamer);
    }
}

