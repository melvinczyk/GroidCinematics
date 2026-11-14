/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  net.minecraft.resources.ResourceLocation
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.attachment;

import com.mojang.serialization.Codec;
import com.groid.cinematics.added.bestiary.neo.neoforge.attachment.Attach;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

public final class AttachmentType<T> {
    final Supplier<T> initial;
    final Codec<T> codec;
    final boolean copyOnDeath;
    String key;

    private AttachmentType(Supplier<T> initial, Codec<T> codec, boolean copyOnDeath) {
        this.initial = initial;
        this.codec = codec;
        this.copyOnDeath = copyOnDeath;
    }

    public static <T> Builder<T> builder(Supplier<T> initial) {
        return new Builder<T>(initial);
    }

    public void bind(ResourceLocation id) {
        this.key = id.toString();
        Attach.TYPES.add(this);
    }

    public static final class Builder<T> {
        private final Supplier<T> initial;
        private Codec<T> codec;
        private boolean copyOnDeath;

        private Builder(Supplier<T> initial) {
            this.initial = initial;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> copyOnDeath() {
            this.copyOnDeath = true;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<T>(this.initial, this.codec, this.copyOnDeath);
        }
    }
}

