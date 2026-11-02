package com.groid.cinematics.added.asterion.port.legacy;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class BlockCodecs {
    public static <T> MapCodec<T> simple(Function<BlockBehaviour.Properties, T> factory) {
        return MapCodec.unit(() -> factory.apply(BlockBehaviour.Properties.of()));
    }
}

