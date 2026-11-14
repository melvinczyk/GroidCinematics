/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.jodah.typetools.TypeResolver
 *  net.jodah.typetools.TypeResolver$Unknown
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.eventbus.api.Event
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.event.IModBusEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.groid.cinematics.added.bestiary.neo;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import com.groid.cinematics.added.bestiary.neo.bus.api.ICancellableEvent;
import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.jodah.typetools.TypeResolver;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Bus
implements IEventBus {
    public static final Bus INSTANCE = new Bus();
    private static final Logger LOG = LoggerFactory.getLogger((String)"bestiary");
    private final Map<Class<?>, List<Listener>> listeners = new HashMap();

    private Bus() {
    }

    @Override
    public <T> void addListener(Consumer<T> listener) {
        this.addListener(EventPriority.NORMAL, listener);
    }

    @Override
    public <T> void addListener(EventPriority priority, Consumer<T> listener) {
        Class type = TypeResolver.resolveRawArgument(Consumer.class, listener.getClass());
        if (type == TypeResolver.Unknown.class) {
            throw new IllegalArgumentException("cannot tell the event type of " + String.valueOf(listener));
        }
        this.add(type, priority, false, listener);
    }

    @Override
    public <T> void addListener(Class<T> type, Consumer<T> listener) {
        this.add(type, EventPriority.NORMAL, false, listener);
    }

    private synchronized void add(Class type, EventPriority priority, boolean receiveCanceled, Consumer listener) {
        if (net.minecraftforge.eventbus.api.Event.class.isAssignableFrom(type)) {
            net.minecraftforge.eventbus.api.IEventBus bus = IModBusEvent.class.isAssignableFrom(type) ? FMLJavaModLoadingContext.get().getModEventBus() : MinecraftForge.EVENT_BUS;
            bus.addListener(priority, receiveCanceled, (Class) type, (Consumer) listener);
            return;
        }
        if (!Event.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("not an event: " + String.valueOf(type));
        }
        List list = this.listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList());
        list.add(new Listener(priority, receiveCanceled, listener));
        list.sort(Comparator.comparing(Listener::priority));
    }

    @Override
    public void register(Object target) {
        Class k;
        Class c = target instanceof Class ? (k = (Class)target) : target.getClass();
        for (Method m : c.getDeclaredMethods()) {
            boolean isStatic;
            SubscribeEvent s = m.getAnnotation(SubscribeEvent.class);
            if (s == null || m.getParameterCount() != 1 || !(isStatic = Modifier.isStatic(m.getModifiers())) && target instanceof Class) continue;
            m.setAccessible(true);
            Object on = isStatic ? null : target;
            this.add(m.getParameterTypes()[0], s.priority(), s.receiveCanceled(), e -> {
                try {
                    m.invoke(on, e);
                }
                catch (InvocationTargetException ex) {
                    Throwable patt4024$temp = ex.getCause();
                    if (patt4024$temp instanceof RuntimeException) {
                        RuntimeException r = (RuntimeException)patt4024$temp;
                        throw r;
                    }
                    Throwable patt4103$temp = ex.getCause();
                    if (patt4103$temp instanceof Error) {
                        Error r = (Error)patt4103$temp;
                        throw r;
                    }
                    throw new RuntimeException(ex.getCause());
                }
                catch (IllegalAccessException ex) {
                    throw new RuntimeException(ex);
                }
            });
        }
    }

    @Override
    public <T extends Event> T post(T event) {
        for (Class<?> c = event.getClass(); c != null && Event.class.isAssignableFrom(c); c = c.getSuperclass()) {
            List<Listener> list = this.listeners.get(c);
            if (list == null) continue;
            for (Listener l : list) {
                ICancellableEvent ce;
                if (!l.receiveCanceled() && event instanceof ICancellableEvent && (ce = (ICancellableEvent)(event)).isCanceled()) continue;
                try {
                    l.call().accept(event);
                }
                catch (RuntimeException ex) {
                    LOG.error("Bestiary: a listener for {} failed", event.getClass().getName(), ex);
                }
            }
        }
        return event;
    }

    private record Listener(EventPriority priority, boolean receiveCanceled, Consumer<Event> call) {
    }
}

