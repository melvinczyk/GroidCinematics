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
package com.groid.cinematics.added.lab.particle.jump_indicator;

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

public class JumpIndicatorPurpleParticleOptions
implements ParticleOptions {
    private final float size;
    private final int lifetime;
    private final int holdTicks;
    private final float spread;
    public static final Codec<JumpIndicatorPurpleParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("size").forGetter(JumpIndicatorPurpleParticleOptions::getSize), Codec.INT.fieldOf("lifetime").forGetter(JumpIndicatorPurpleParticleOptions::getLifetime), Codec.INT.fieldOf("hold_ticks").forGetter(JumpIndicatorPurpleParticleOptions::getHoldTicks), Codec.FLOAT.fieldOf("spread").forGetter(JumpIndicatorPurpleParticleOptions::getSpread)).apply(instance, JumpIndicatorPurpleParticleOptions::new));
    public static final ParticleOptions.Deserializer<JumpIndicatorPurpleParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<JumpIndicatorPurpleParticleOptions>(){

        @NotNull
        public JumpIndicatorPurpleParticleOptions fromCommand(@NotNull ParticleType<JumpIndicatorPurpleParticleOptions> type, @NotNull StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            int lifetime = reader.readInt();
            reader.expect(' ');
            int holdTicks = reader.readInt();
            reader.expect(' ');
            float spread = reader.readFloat();
            return new JumpIndicatorPurpleParticleOptions(size, lifetime, holdTicks, spread);
        }

        @NotNull
        public JumpIndicatorPurpleParticleOptions fromNetwork(@NotNull ParticleType<JumpIndicatorPurpleParticleOptions> type, @NotNull FriendlyByteBuf buffer) {
            return new JumpIndicatorPurpleParticleOptions(buffer.readFloat(), buffer.readInt(), buffer.readInt(), buffer.readFloat());
        }
    };

    public JumpIndicatorPurpleParticleOptions(float size, int lifetime, int holdTicks, float spread) {
        this.size = Math.max(0.1f, size);
        this.lifetime = Math.max(1, lifetime);
        this.holdTicks = Math.max(1, holdTicks);
        this.spread = Math.max(0.1f, spread);
    }

    public float getSize() {
        return this.size;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public int getHoldTicks() {
        return this.holdTicks;
    }

    public float getSpread() {
        return this.spread;
    }

    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.size);
        buffer.writeInt(this.lifetime);
        buffer.writeInt(this.holdTicks);
        buffer.writeFloat(this.spread);
    }

    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %d %d %.2f", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), Float.valueOf(this.size), this.lifetime, this.holdTicks, Float.valueOf(this.spread));
    }

    @NotNull
    public ParticleType<JumpIndicatorPurpleParticleOptions> getType() {
        return (ParticleType)LabParticles.JUMP_INDICATOR_PURPLE.get();
    }
}

