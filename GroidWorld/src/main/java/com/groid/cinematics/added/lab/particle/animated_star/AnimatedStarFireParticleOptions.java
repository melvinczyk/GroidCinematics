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

public class AnimatedStarFireParticleOptions
implements ParticleOptions {
    private final float size;
    private final int lifetime;
    public static final Codec<AnimatedStarFireParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("size").forGetter(AnimatedStarFireParticleOptions::getSize), Codec.INT.fieldOf("lifetime").forGetter(AnimatedStarFireParticleOptions::getLifetime)).apply(instance, AnimatedStarFireParticleOptions::new));
    public static final ParticleOptions.Deserializer<AnimatedStarFireParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<AnimatedStarFireParticleOptions>(){

        @NotNull
        public AnimatedStarFireParticleOptions fromCommand(@NotNull ParticleType<AnimatedStarFireParticleOptions> type, @NotNull StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            int lifetime = reader.readInt();
            return new AnimatedStarFireParticleOptions(size, lifetime);
        }

        @NotNull
        public AnimatedStarFireParticleOptions fromNetwork(@NotNull ParticleType<AnimatedStarFireParticleOptions> type, @NotNull FriendlyByteBuf buffer) {
            return new AnimatedStarFireParticleOptions(buffer.readFloat(), buffer.readInt());
        }
    };

    public AnimatedStarFireParticleOptions(float size, int lifetime) {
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
    public ParticleType<AnimatedStarFireParticleOptions> getType() {
        return (ParticleType)LabParticles.ANIMATED_STAR_FIRE.get();
    }
}

