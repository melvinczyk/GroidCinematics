/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.eventbus.api.EventPriority
 */
package com.groid.cinematics.added.bestiary.neo.bus.api;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import java.util.function.Consumer;
import net.minecraftforge.eventbus.api.EventPriority;

public interface IEventBus {
    public <T> void addListener(Consumer<T> var1);

    public <T> void addListener(EventPriority var1, Consumer<T> var2);

    public <T> void addListener(Class<T> var1, Consumer<T> var2);

    public void register(Object var1);

    public <T extends Event> T post(T var1);
}

