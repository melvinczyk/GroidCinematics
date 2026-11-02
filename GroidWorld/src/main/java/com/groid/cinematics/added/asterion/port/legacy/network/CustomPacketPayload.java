package com.groid.cinematics.added.asterion.port.legacy.network;

import java.util.function.BiConsumer;
import java.util.function.Function;
import com.groid.cinematics.added.asterion.port.legacy.network.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public interface CustomPacketPayload {
    public Type<? extends CustomPacketPayload> type();

    public static <B, V> StreamCodec<B, V> codec(BiConsumer<V, B> write, Function<B, V> read) {
        return StreamCodec.of((b, v) -> write.accept(v, b), read);
    }

    public record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}

