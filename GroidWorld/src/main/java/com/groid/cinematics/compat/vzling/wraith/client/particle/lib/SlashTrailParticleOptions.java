package com.groid.cinematics.compat.vzling.wraith.client.particle.lib;

import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.init.ModParticle;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SlashTrailParticleOptions implements ParticleOptions {
    public static final Codec<SlashTrailParticleOptions> CODEC = RecordCodecBuilder.create((instance) -> instance.group(Codec.INT.fieldOf("r").forGetter(SlashTrailParticleOptions::getR), Codec.INT.fieldOf("g").forGetter(SlashTrailParticleOptions::getG), Codec.INT.fieldOf("b").forGetter(SlashTrailParticleOptions::getB), Codec.INT.fieldOf("lifetime").forGetter(SlashTrailParticleOptions::getLifetime), Codec.INT.fieldOf("entityId").forGetter(SlashTrailParticleOptions::getEntityId), Codec.FLOAT.fieldOf("width").forGetter(SlashTrailParticleOptions::getWidth), Codec.STRING.fieldOf("group_a").forGetter(SlashTrailParticleOptions::getGroupA), Codec.STRING.fieldOf("group_b").forGetter(SlashTrailParticleOptions::getGroupB)).apply(instance, SlashTrailParticleOptions::new));
    public static final ParticleOptions.Deserializer<SlashTrailParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<SlashTrailParticleOptions>() {
        public @NotNull SlashTrailParticleOptions fromCommand(@NotNull ParticleType<SlashTrailParticleOptions> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            int r = reader.readInt();
            reader.expect(' ');
            int g = reader.readInt();
            reader.expect(' ');
            int b = reader.readInt();
            reader.expect(' ');
            int lifetime = reader.readInt();
            reader.expect(' ');
            int entityId = reader.readInt();
            reader.expect(' ');
            float width = reader.readFloat();
            reader.expect(' ');
            String groupA = reader.readString();
            reader.expect(' ');
            String groupB = reader.readString();
            return new SlashTrailParticleOptions(r, g, b, lifetime, entityId, width, groupA, groupB);
        }

        public @NotNull SlashTrailParticleOptions fromNetwork(@NotNull ParticleType<SlashTrailParticleOptions> type, FriendlyByteBuf buffer) {
            return new SlashTrailParticleOptions(buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readFloat(), buffer.readUtf(), buffer.readUtf());
        }
    };
    private final int r;
    private final int g;
    private final int b;
    private final int lifetime;
    private final int entityId;
    private final float width;
    private final String groupA;
    private final String groupB;

    public SlashTrailParticleOptions(int r, int g, int b, int lifetime, int entityId, float width, String groupA, String groupB) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.lifetime = lifetime;
        this.entityId = entityId;
        this.width = width;
        this.groupA = groupA;
        this.groupB = groupB;
    }

    public static void spawn(LivingEntity owner, int r, int g, int b, int lifetime, float width, String groupA, String groupB) {
        if (AnkaMobsConfig.SLASH_TRAIL.get()) {
            if (owner.level() instanceof ServerLevel level) {
                level.sendParticles(new SlashTrailParticleOptions(r, g, b, lifetime, owner.getId(), width, groupA, groupB), owner.getX(), owner.getY(), owner.getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }

        }
    }

    public void writeToNetwork(@NotNull FriendlyByteBuf buffer) {
        buffer.writeInt(this.r);
        buffer.writeInt(this.g);
        buffer.writeInt(this.b);
        buffer.writeInt(this.lifetime);
        buffer.writeInt(this.entityId);
        buffer.writeFloat(this.width);
        buffer.writeUtf(this.groupA);
        buffer.writeUtf(this.groupB);
    }

    public @NotNull String writeToString() {
        return String.format(Locale.ROOT, "%s %d %d %d %d %d %.2f %s %s", BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.r, this.g, this.b, this.lifetime, this.entityId, this.width, this.groupA, this.groupB);
    }

    public @NotNull ParticleType<SlashTrailParticleOptions> getType() {
        return (ParticleType)ModParticle.SLASH_TRAIL.get();
    }

    public int getR() {
        return this.r;
    }

    public int getG() {
        return this.g;
    }

    public int getB() {
        return this.b;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public float getWidth() {
        return this.width;
    }

    public String getGroupA() {
        return this.groupA;
    }

    public String getGroupB() {
        return this.groupB;
    }
}
