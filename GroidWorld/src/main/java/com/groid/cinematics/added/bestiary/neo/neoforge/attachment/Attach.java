/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Dynamic
 *  com.mojang.serialization.DynamicOps
 *  net.minecraft.nbt.NbtOps
 *  net.minecraft.nbt.Tag
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.attachment;

import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.groid.cinematics.added.bestiary.neo.neoforge.attachment.AttachmentType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

public final class Attach {
    static final List<AttachmentType<?>> TYPES = new CopyOnWriteArrayList();
    private static final Map<Entity, Map<AttachmentType<?>, Object>> LIVE = new WeakHashMap();

    private Attach() {
    }

    public static <T> T get(Object holder, Supplier<AttachmentType<T>> type) {
        return Attach.get(holder, type.get());
    }

    public static synchronized <T> T get(Object holder, AttachmentType<T> type) {
        Entity e = (Entity)holder;
        Map m = LIVE.computeIfAbsent(e, k -> new HashMap());
        Object v = m.get(type);
        if (v == null) {
            Tag saved = e.getPersistentData().get(type.key);
            if (saved != null && type.codec != null) {
                v = type.codec.parse(new Dynamic(NbtOps.INSTANCE, saved)).result().orElse(null);
            }
            if (v == null) {
                v = type.initial.get();
            }
            m.put(type, v);
        }
        return (T)v;
    }

    public static <T> T set(Object holder, Supplier<AttachmentType<T>> type, T value) {
        return Attach.set(holder, type.get(), value);
    }

    public static synchronized <T> T set(Object holder, AttachmentType<T> type, T value) {
        Entity e = (Entity)holder;
        T old = (T) LIVE.computeIfAbsent(e, k -> new HashMap()).put(type, value);
        Attach.save(e, type, value);
        return old;
    }

    private static <T> void save(Entity e, AttachmentType<T> type, T value) {
        if (type.codec == null) {
            return;
        }
        type.codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(t -> e.getPersistentData().put(type.key, (net.minecraft.nbt.Tag) t));
    }

    public static synchronized void flush(Entity e) {
        Map<AttachmentType<?>, Object> m = LIVE.get(e);
        if (m != null) {
            m.forEach((t, v) -> Attach.save(e, (AttachmentType) t, v));
        }
    }

    public static synchronized void copy(Entity from, Entity to, boolean died) {
        Attach.flush(from);
        for (AttachmentType<?> t : TYPES) {
            if (died && !t.copyOnDeath) continue;
            Tag saved = from.getPersistentData().get(t.key);
            if (saved != null) {
                to.getPersistentData().put(t.key, saved.copy());
            }
            LIVE.computeIfAbsent(to, k -> new HashMap()).remove(t);
        }
    }
}

