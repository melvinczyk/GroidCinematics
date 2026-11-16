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
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.network.FriendlyByteBuf
 *  org.jetbrains.annotations.NotNull
 */
package com.groid.cinematics.added.lab.particle.animated_star;

import com.groid.cinematics.added.lab.LabParticles;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

public class AnimatedStarNatureParticleOptions
implements ParticleOptions {
    private final float size;
    private final int lifetime;
    public static final Codec<AnimatedStarNatureParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("size").forGetter(AnimatedStarNatureParticleOptions::getSize), Codec.INT.fieldOf("lifetime").forGetter(AnimatedStarNatureParticleOptions::getLifetime)).apply(instance, AnimatedStarNatureParticleOptions::new));
    public static final ParticleOptions.Deserializer<AnimatedStarNatureParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<AnimatedStarNatureParticleOptions>(){

        @NotNull
        public AnimatedStarNatureParticleOptions fromCommand(@NotNull ParticleType<AnimatedStarNatureParticleOptions> type, @NotNull StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            int lifetime = reader.readInt();
            return new AnimatedStarNatureParticleOptions(size, lifetime);
        }

        @NotNull
        public AnimatedStarNatureParticleOptions fromNetwork(@NotNull ParticleType<AnimatedStarNatureParticleOptions> type, @NotNull FriendlyByteBuf buffer) {
            return new AnimatedStarNatureParticleOptions(buffer.readFloat(), buffer.readInt());
        }
    };

    public AnimatedStarNatureParticleOptions(float size, int lifetime) {
        this.size = Math.max(0.1f, size);
        this.lifetime = Math.max(1, lifetime);
    }

    public float getSize() {
        return this.size;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.size);
        buffer.writeInt(this.lifetime);
    }

    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %d", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), Float.valueOf(this.size), this.lifetime);
    }

    @NotNull
    public ParticleType<AnimatedStarNatureParticleOptions> getType() {
        return (ParticleType)LabParticles.ANIMATED_STAR_NATURE.get();
    }
}

