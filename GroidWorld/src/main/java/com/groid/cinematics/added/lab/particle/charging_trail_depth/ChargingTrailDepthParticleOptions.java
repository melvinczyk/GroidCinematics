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
package com.groid.cinematics.added.lab.particle.charging_trail_depth;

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

public class ChargingTrailDepthParticleOptions
implements ParticleOptions {
    private static final float DEFAULT_THICKNESS = 1.0f;
    private final float r;
    private final float g;
    private final float b;
    private final int lifetime;
    private final boolean curved;
    private final boolean preservePath;
    private final float thickness;
    public static final Codec<ChargingTrailDepthParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("r").forGetter(ChargingTrailDepthParticleOptions::getR), Codec.FLOAT.fieldOf("g").forGetter(ChargingTrailDepthParticleOptions::getG), Codec.FLOAT.fieldOf("b").forGetter(ChargingTrailDepthParticleOptions::getB), Codec.INT.fieldOf("lifetime").forGetter(ChargingTrailDepthParticleOptions::getLifetime), Codec.BOOL.fieldOf("curved").forGetter(ChargingTrailDepthParticleOptions::isCurved), Codec.BOOL.fieldOf("preservePath").forGetter(ChargingTrailDepthParticleOptions::isPreservePath), Codec.FLOAT.optionalFieldOf("thickness", Float.valueOf(1.0f)).forGetter(ChargingTrailDepthParticleOptions::getThickness)).apply(instance, ChargingTrailDepthParticleOptions::new));
    public static final ParticleOptions.Deserializer<ChargingTrailDepthParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<ChargingTrailDepthParticleOptions>(){

        @NotNull
        public ChargingTrailDepthParticleOptions fromCommand(@NotNull ParticleType<ChargingTrailDepthParticleOptions> type, @NotNull StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float r = reader.readFloat();
            reader.expect(' ');
            float g = reader.readFloat();
            reader.expect(' ');
            float b = reader.readFloat();
            reader.expect(' ');
            int lifetime = reader.readInt();
            reader.expect(' ');
            boolean curved = reader.readBoolean();
            reader.expect(' ');
            boolean preservePath = reader.readBoolean();
            float thickness = 1.0f;
            if (reader.canRead() && reader.peek() == ' ') {
                reader.skip();
                thickness = reader.readFloat();
            }
            return new ChargingTrailDepthParticleOptions(r, g, b, lifetime, curved, preservePath, thickness);
        }

        @NotNull
        public ChargingTrailDepthParticleOptions fromNetwork(@NotNull ParticleType<ChargingTrailDepthParticleOptions> type, @NotNull FriendlyByteBuf buffer) {
            float r = buffer.readFloat();
            float g = buffer.readFloat();
            float b = buffer.readFloat();
            int lifetime = buffer.readInt();
            boolean curved = buffer.readBoolean();
            boolean preservePath = buffer.readBoolean();
            float thickness = 1.0f;
            if (buffer.isReadable()) {
                thickness = buffer.readFloat();
            }
            return new ChargingTrailDepthParticleOptions(r, g, b, lifetime, curved, preservePath, thickness);
        }
    };

    public ChargingTrailDepthParticleOptions(float r, float g, float b, int lifetime, boolean curved, boolean preservePath) {
        this(r, g, b, lifetime, curved, preservePath, 1.0f);
    }

    public ChargingTrailDepthParticleOptions(float r, float g, float b, int lifetime, boolean curved, boolean preservePath, float thickness) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.lifetime = Math.max(1, lifetime);
        this.curved = curved;
        this.preservePath = preservePath;
        this.thickness = Math.max(0.1f, thickness);
    }

    public float getR() {
        return this.r;
    }

    public float getG() {
        return this.g;
    }

    public float getB() {
        return this.b;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public boolean isCurved() {
        return this.curved;
    }

    public boolean isPreservePath() {
        return this.preservePath;
    }

    public float getThickness() {
        return this.thickness;
    }

    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.r);
        buffer.writeFloat(this.g);
        buffer.writeFloat(this.b);
        buffer.writeInt(this.lifetime);
        buffer.writeBoolean(this.curved);
        buffer.writeBoolean(this.preservePath);
        buffer.writeFloat(this.thickness);
    }

    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %d %b %b %.2f", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), Float.valueOf(this.r), Float.valueOf(this.g), Float.valueOf(this.b), this.lifetime, this.curved, this.preservePath, Float.valueOf(this.thickness));
    }

    @NotNull
    public ParticleType<?> getType() {
        return (ParticleType)LabParticles.CHARGING_TRAIL_DEPTH.get();
    }
}

