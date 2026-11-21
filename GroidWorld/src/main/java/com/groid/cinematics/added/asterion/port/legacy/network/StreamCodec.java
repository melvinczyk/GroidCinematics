package com.groid.cinematics.added.asterion.port.legacy.network;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface StreamCodec<B, V> {
    public V decode(B var1);

    public void encode(B var1, V var2);

    public static <B, V> StreamCodec<B, V> of(final BiConsumer<B, V> write, final Function<B, V> read) {
        return new StreamCodec<B, V>(){

            @Override
            public V decode(B b) {
                return read.apply(b);
            }

            @Override
            public void encode(B b, V v) {
                write.accept(b, v);
            }
        };
    }

    public static <B, V> StreamCodec<B, V> unit(V value) {
        return StreamCodec.of((b, v) -> {
            if (!value.equals(v)) {
                throw new IllegalArgumentException("Unexpected stateless payload");
            }
        }, b -> value);
    }

    public static <B, A, V> StreamCodec<B, V> composite(StreamCodec<? super B, A> a, Function<V, A> get, Function<A, V> make) {
        return StreamCodec.of((b, v) -> a.encode(b, get.apply(v)), b -> make.apply(a.decode(b)));
    }

    public static <B, A, C, V> StreamCodec<B, V> composite(StreamCodec<? super B, A> a, Function<V, A> ga, StreamCodec<? super B, C> c, Function<V, C> gc, BiFunction<A, C, V> make) {
        return StreamCodec.of((b, v) -> {
            a.encode(b, ga.apply(v));
            c.encode(b, gc.apply(v));
        }, b -> make.apply(a.decode(b), c.decode(b)));
    }

    default public <R> StreamCodec<B, R> map(Function<V, R> read, Function<R, V> write) {
        return StreamCodec.of((b, v) -> this.encode(b, write.apply(v)), b -> read.apply(this.decode(b)));
    }

    public static <B, A, C, D, E, V> StreamCodec<B, V> composite(StreamCodec<? super B, A> a, Function<V, A> ga, StreamCodec<? super B, C> c, Function<V, C> gc, StreamCodec<? super B, D> d, Function<V, D> gd, StreamCodec<? super B, E> e, Function<V, E> ge, Make4<A, C, D, E, V> make) {
        return StreamCodec.of((b, v) -> {
            a.encode(b, ga.apply(v));
            c.encode(b, gc.apply(v));
            d.encode(b, gd.apply(v));
            e.encode(b, ge.apply(v));
        }, b -> make.apply(a.decode(b), c.decode(b), d.decode(b), e.decode(b)));
    }

    public static interface Make4<A, C, D, E, V> {
        public V apply(A var1, C var2, D var3, E var4);
    }
}

