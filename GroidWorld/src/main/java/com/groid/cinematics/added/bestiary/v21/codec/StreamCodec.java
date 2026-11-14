/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.v21.codec;

import com.groid.cinematics.added.bestiary.v21.codec.StreamDecoder;
import com.groid.cinematics.added.bestiary.v21.codec.StreamEncoder;
import com.groid.cinematics.added.bestiary.v21.codec.StreamMemberEncoder;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface StreamCodec<B, V>
extends StreamDecoder<B, V>,
StreamEncoder<B, V> {
    public static <B, V> StreamCodec<B, V> of(final StreamEncoder<B, V> enc, final StreamDecoder<B, V> dec) {
        return new StreamCodec<B, V>(){

            @Override
            public V decode(B buf) {
                return dec.decode(buf);
            }

            @Override
            public void encode(B buf, V v) {
                enc.encode(buf, v);
            }
        };
    }

    public static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> enc, StreamDecoder<B, V> dec) {
        return StreamCodec.of((buf, v) -> enc.encode(v, buf), dec);
    }

    public static <B, V> StreamCodec<B, V> unit(V value) {
        return StreamCodec.of((buf, v) -> {}, buf -> value);
    }

    default public <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        StreamCodec<B, V> self = this;
        return StreamCodec.of((buf, o) -> self.encode(buf, from.apply(o)), buf -> to.apply(self.decode(buf)));
    }

    default public <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> op) {
        return op.apply(this);
    }

    default public <O extends B> StreamCodec<O, V> cast() {
        return (StreamCodec<O, V>) (StreamCodec) this;
    }

    public static <B, C, T1> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, Function<T1, C> make) {
        return StreamCodec.of((buf, v) -> StreamCodec.enc(c1, buf, g1.apply(v)), buf -> make.apply(StreamCodec.dec(c1, buf)));
    }

    public static <B, C, T1, T2> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, BiFunction<T1, T2, C> make) {
        return StreamCodec.of((buf, v) -> {
            StreamCodec.enc(c1, buf, g1.apply(v));
            StreamCodec.enc(c2, buf, g2.apply(v));
        }, buf -> make.apply(StreamCodec.dec(c1, buf), StreamCodec.dec(c2, buf)));
    }

    public static <B, C, T1, T2, T3> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, F3<T1, T2, T3, C> make) {
        return StreamCodec.of((buf, v) -> {
            StreamCodec.enc(c1, buf, g1.apply(v));
            StreamCodec.enc(c2, buf, g2.apply(v));
            StreamCodec.enc(c3, buf, g3.apply(v));
        }, buf -> {
            T1 a = StreamCodec.dec(c1, buf);
            T2 b = StreamCodec.dec(c2, buf);
            return make.apply(a, b, StreamCodec.dec(c3, buf));
        });
    }

    public static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, F4<T1, T2, T3, T4, C> make) {
        return StreamCodec.of((buf, v) -> {
            StreamCodec.enc(c1, buf, g1.apply(v));
            StreamCodec.enc(c2, buf, g2.apply(v));
            StreamCodec.enc(c3, buf, g3.apply(v));
            StreamCodec.enc(c4, buf, g4.apply(v));
        }, buf -> {
            T1 a = StreamCodec.dec(c1, buf);
            T2 b = StreamCodec.dec(c2, buf);
            T3 c = StreamCodec.dec(c3, buf);
            return make.apply(a, b, c, StreamCodec.dec(c4, buf));
        });
    }

    public static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, F5<T1, T2, T3, T4, T5, C> make) {
        return StreamCodec.of((buf, v) -> {
            StreamCodec.enc(c1, buf, g1.apply(v));
            StreamCodec.enc(c2, buf, g2.apply(v));
            StreamCodec.enc(c3, buf, g3.apply(v));
            StreamCodec.enc(c4, buf, g4.apply(v));
            StreamCodec.enc(c5, buf, g5.apply(v));
        }, buf -> {
            T1 a = StreamCodec.dec(c1, buf);
            T2 b = StreamCodec.dec(c2, buf);
            T3 c = StreamCodec.dec(c3, buf);
            T4 d = StreamCodec.dec(c4, buf);
            return make.apply(a, b, c, d, StreamCodec.dec(c5, buf));
        });
    }

    public static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, F6<T1, T2, T3, T4, T5, T6, C> make) {
        return StreamCodec.of((buf, v) -> {
            StreamCodec.enc(c1, buf, g1.apply(v));
            StreamCodec.enc(c2, buf, g2.apply(v));
            StreamCodec.enc(c3, buf, g3.apply(v));
            StreamCodec.enc(c4, buf, g4.apply(v));
            StreamCodec.enc(c5, buf, g5.apply(v));
            StreamCodec.enc(c6, buf, g6.apply(v));
        }, buf -> {
            T1 a = StreamCodec.dec(c1, buf);
            T2 b = StreamCodec.dec(c2, buf);
            T3 c = StreamCodec.dec(c3, buf);
            T4 d = StreamCodec.dec(c4, buf);
            T5 e = StreamCodec.dec(c5, buf);
            return make.apply(a, b, c, d, e, StreamCodec.dec(c6, buf));
        });
    }

    private static <B, T> void enc(StreamCodec<? super B, T> c, B buf, T v) {
        c.encode(buf, v);
    }

    private static <B, T> T dec(StreamCodec<? super B, T> c, B buf) {
        return c.decode(buf);
    }

    @FunctionalInterface
    public static interface CodecOperation<B, S, T> {
        public StreamCodec<B, T> apply(StreamCodec<B, S> var1);
    }

    public static interface F3<A, B, C, R> {
        public R apply(A var1, B var2, C var3);
    }

    public static interface F4<A, B, C, D, R> {
        public R apply(A var1, B var2, C var3, D var4);
    }

    public static interface F5<A, B, C, D, E, R> {
        public R apply(A var1, B var2, C var3, D var4, E var5);
    }

    public static interface F6<A, B, C, D, E, F, R> {
        public R apply(A var1, B var2, C var3, D var4, E var5, F var6);
    }
}

