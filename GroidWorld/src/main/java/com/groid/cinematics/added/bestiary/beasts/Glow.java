/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleOptions$Deserializer
 *  net.minecraft.core.particles.ParticleType
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;

public record Glow(ParticleType<Glow> type, int colour, float size, float a, float b) implements ParticleOptions
{
    private static final ParticleOptions.Deserializer<Glow> READ = new ParticleOptions.Deserializer<Glow>(){

        public Glow fromCommand(ParticleType<Glow> type, StringReader r) throws CommandSyntaxException {
            r.expect(' ');
            int c = r.readInt();
            r.expect(' ');
            float s = r.readFloat();
            return new Glow(type, c, s, 0.0f, 0.0f);
        }

        public Glow fromNetwork(ParticleType<Glow> type, FriendlyByteBuf buf) {
            return new Glow(type, buf.readInt(), buf.readFloat(), buf.readFloat(), buf.readFloat());
        }
    };

    public ParticleType<Glow> getType() {
        return this.type;
    }

    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeInt(this.colour);
        buf.writeFloat(this.size);
        buf.writeFloat(this.a);
        buf.writeFloat(this.b);
    }

    public String writeToString() {
        return String.valueOf(ForgeRegistries.PARTICLE_TYPES.getKey(this.type)) + " " + this.colour + " " + this.size + " " + this.a + " " + this.b;
    }

    public static final class Type
    extends ParticleType<Glow> {
        private final Codec<Glow> codec = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("colour").forGetter(Glow::colour), Codec.FLOAT.fieldOf("size").forGetter(Glow::size), Codec.FLOAT.optionalFieldOf("a", 0.0f).forGetter(Glow::a), Codec.FLOAT.optionalFieldOf("b", 0.0f).forGetter(Glow::b)).apply(i, (c, sz, a, b) -> new Glow(this, c, sz, a, b)));

        public Type() {
            super(true, READ);
        }

        public Codec<Glow> codec() {
            return this.codec;
        }

        public Glow of(int colour, float size) {
            return new Glow(this, colour, size, 0.0f, 0.0f);
        }

        public Glow of(int colour, float size, float a, float b) {
            return new Glow(this, colour, size, a, b);
        }
    }
}

