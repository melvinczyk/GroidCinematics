/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.util.Either
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Holder$Kind
 *  net.minecraft.core.HolderOwner
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.registries;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class DeferredHolder<R, T extends R>
implements Supplier<T> {
    private final ResourceKey<R> key;
    T value;
    private Holder<R> delegate;

    protected DeferredHolder(ResourceKey<R> key) {
        this.key = key;
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
        return new DeferredHolder<R, T>(key);
    }

    @Override
    public T get() {
        if (this.value == null) {
            throw new IllegalStateException("not registered yet: " + String.valueOf(this.key.location()));
        }
        return this.value;
    }

    public T value() {
        return this.get();
    }

    public boolean isBound() {
        return this.value != null;
    }

    public ResourceLocation getId() {
        return this.key.location();
    }

    public ResourceKey<R> getKey() {
        return this.key;
    }

    public Holder<R> getDelegate() {
        if (this.delegate == null) {
            Registry reg = (Registry)BuiltInRegistries.REGISTRY.get(this.key.registry());
            this.delegate = reg.getHolderOrThrow(this.key);
        }
        return this.delegate;
    }

    public boolean is(ResourceLocation id) {
        return this.key.location().equals(id);
    }

    public boolean is(ResourceKey<R> k) {
        return this.key.equals(k);
    }

    public boolean is(Predicate<ResourceKey<R>> p) {
        return p.test(this.key);
    }

    public boolean is(TagKey<R> tag) {
        return this.getDelegate().is(tag);
    }

    public Stream<TagKey<R>> tags() {
        return this.getDelegate().tags();
    }

    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(this.key);
    }

    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(this.key);
    }

    public Holder.Kind kind() {
        return Holder.Kind.REFERENCE;
    }

    public boolean canSerializeIn(HolderOwner<R> owner) {
        return this.getDelegate().canSerializeIn(owner);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Holder)) return false;
        Holder<?> h = (Holder<?>)o;
        if (h.unwrapKey().map(arg_0 -> this.key.equals(arg_0)).orElse(false) == false) return false;
        return true;
    }

    public int hashCode() {
        return this.key.hashCode();
    }
}

