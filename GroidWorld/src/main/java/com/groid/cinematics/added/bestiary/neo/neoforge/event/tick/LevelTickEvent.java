/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.Level
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.event.tick;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import net.minecraft.world.level.Level;

public abstract class LevelTickEvent
extends Event {
    private final Level level;

    protected LevelTickEvent(Level level) {
        this.level = level;
    }

    public Level getLevel() {
        return this.level;
    }

    public boolean hasTime() {
        return true;
    }

    public static class Post
    extends LevelTickEvent {
        public Post(Level level) {
            super(level);
        }
    }

    public static class Pre
    extends LevelTickEvent {
        public Pre(Level level) {
            super(level);
        }
    }
}

