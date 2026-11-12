package com.groid.cinematics.added.beast.fx;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: one of the {@link Cfx} effects: its colour (0xRRGGBB, the sprite is white), its size in blocks, and its roll in degrees (a cut's angle). */
public final class CfxOptions implements ParticleOptions {
    private final ParticleType<CfxOptions> type;
    final int rgb;
    final float size, roll;

    public CfxOptions(ParticleType<CfxOptions> type, int rgb, float size, float roll) {
        this.type = type;
        this.rgb = rgb;
        this.size = size;
        this.roll = roll;
    }

    static Codec<CfxOptions> codec(ParticleType<CfxOptions> type) {
        return RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("rgb").forGetter(o -> o.rgb),
                Codec.FLOAT.fieldOf("size").forGetter(o -> o.size),
                Codec.FLOAT.fieldOf("roll").forGetter(o -> o.roll)).apply(i, (c, s, r) -> new CfxOptions(type, c, s, r)));
    }

    @SuppressWarnings("deprecation")
    static final ParticleOptions.Deserializer<CfxOptions> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public CfxOptions fromCommand(ParticleType<CfxOptions> type, StringReader r) throws CommandSyntaxException {
            r.expect(' ');
            int rgb = r.readInt();
            r.expect(' ');
            float size = r.readFloat();
            r.expect(' ');
            float roll = r.readFloat();
            return new CfxOptions(type, rgb, size, roll);
        }

        @Override
        public CfxOptions fromNetwork(ParticleType<CfxOptions> type, FriendlyByteBuf b) {
            return new CfxOptions(type, b.readInt(), b.readFloat(), b.readFloat());
        }
    };

    @Override
    public ParticleType<?> getType() {
        return this.type;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf b) {
        b.writeInt(this.rgb);
        b.writeFloat(this.size);
        b.writeFloat(this.roll);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %d %.2f %.1f", ForgeRegistries.PARTICLE_TYPES.getKey(this.type), this.rgb, this.size, this.roll);
    }
}
