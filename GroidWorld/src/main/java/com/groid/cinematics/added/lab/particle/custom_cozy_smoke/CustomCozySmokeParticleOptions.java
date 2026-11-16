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
package com.groid.cinematics.added.lab.particle.custom_cozy_smoke;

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

public class CustomCozySmokeParticleOptions
implements ParticleOptions {
    private final float size;
    private final float gravity;
    private final int age;
    public static final Codec<CustomCozySmokeParticleOptions> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("size").forGetter(CustomCozySmokeParticleOptions::getSize), Codec.FLOAT.fieldOf("gravity").forGetter(CustomCozySmokeParticleOptions::getGravity), Codec.INT.fieldOf("age").forGetter(CustomCozySmokeParticleOptions::getAge)).apply(instance, CustomCozySmokeParticleOptions::new));
    public static final ParticleOptions.Deserializer<CustomCozySmokeParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<CustomCozySmokeParticleOptions>(){

        @NotNull
        public CustomCozySmokeParticleOptions fromCommand(@NotNull ParticleType<CustomCozySmokeParticleOptions> type, @NotNull StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            float gravity = reader.readFloat();
            reader.expect(' ');
            int age = reader.readInt();
            return new CustomCozySmokeParticleOptions(size, gravity, age);
        }

        @NotNull
        public CustomCozySmokeParticleOptions fromNetwork(@NotNull ParticleType<CustomCozySmokeParticleOptions> type, @NotNull FriendlyByteBuf buffer) {
            return new CustomCozySmokeParticleOptions(buffer.readFloat(), buffer.readFloat(), buffer.readInt());
        }
    };

    public CustomCozySmokeParticleOptions(float size, float gravity, int age) {
        this.size = Math.max(0.1f, size);
        this.gravity = gravity;
        this.age = Math.max(1, age);
    }

    public float getSize() {
        return this.size;
    }

    public float getGravity() {
        return this.gravity;
    }

    public int getAge() {
        return this.age;
    }

    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.size);
        buffer.writeFloat(this.gravity);
        buffer.writeInt(this.age);
    }

    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %d", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), Float.valueOf(this.size), Float.valueOf(this.gravity), this.age);
    }

    @NotNull
    public ParticleType<?> getType() {
        return (ParticleType)LabParticles.CUSTOM_COZY_SMOKE.get();
    }
}

