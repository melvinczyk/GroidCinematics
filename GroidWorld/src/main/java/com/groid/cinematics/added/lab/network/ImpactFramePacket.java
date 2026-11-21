/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.groid.cinematics.added.lab.network;

import com.groid.cinematics.added.lab.shaders.ImpactFrameHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class ImpactFramePacket {
    private final List<Frame> frames;

    public ImpactFramePacket(List<Frame> frames) {
        this.frames = frames;
    }

    public ImpactFramePacket(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        this.frames = new ArrayList<Frame>(count);
        for (int i = 0; i < count; ++i) {
            this.frames.add(new Frame(buf));
        }
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(this.frames.size());
        for (Frame frame : this.frames) {
            frame.write(buf);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> ImpactFrameHandler.trigger(this.frames));
        context.setPacketHandled(true);
        return true;
    }

    public static class Frame {
        private final int highlight;
        private final int shadow;
        private float threshold = 0.5f;
        private float softness = 0.05f;
        private float colorBleed = 0.0f;
        private float aberration = 0.0f;
        private float streak = 0.0f;
        private float effectMix = 1.0f;

        private Frame(int highlight, int shadow) {
            this.highlight = highlight;
            this.shadow = shadow;
        }

        Frame(FriendlyByteBuf buf) {
            this.highlight = buf.readInt();
            this.shadow = buf.readInt();
            this.threshold = buf.readFloat();
            this.softness = buf.readFloat();
            this.colorBleed = buf.readFloat();
            this.aberration = buf.readFloat();
            this.streak = buf.readFloat();
            this.effectMix = buf.readFloat();
        }

        public static Frame of(int highlight, int shadow) {
            return new Frame(highlight, shadow);
        }

        void write(FriendlyByteBuf buf) {
            buf.writeInt(this.highlight);
            buf.writeInt(this.shadow);
            buf.writeFloat(this.threshold);
            buf.writeFloat(this.softness);
            buf.writeFloat(this.colorBleed);
            buf.writeFloat(this.aberration);
            buf.writeFloat(this.streak);
            buf.writeFloat(this.effectMix);
        }

        public Frame threshold(float threshold) {
            this.threshold = threshold;
            return this;
        }

        public Frame softness(float softness) {
            this.softness = softness;
            return this;
        }

        public Frame colorBleed(float colorBleed) {
            this.colorBleed = colorBleed;
            return this;
        }

        public Frame aberration(float aberration) {
            this.aberration = aberration;
            return this;
        }

        public Frame streak(float streak) {
            this.streak = streak;
            return this;
        }

        public Frame effectMix(float effectMix) {
            this.effectMix = effectMix;
            return this;
        }

        public int highlight() {
            return this.highlight;
        }

        public int shadow() {
            return this.shadow;
        }

        public float threshold() {
            return this.threshold;
        }

        public float softness() {
            return this.softness;
        }

        public float colorBleed() {
            return this.colorBleed;
        }

        public float aberration() {
            return this.aberration;
        }

        public float streak() {
            return this.streak;
        }

        public float effectMix() {
            return this.effectMix;
        }
    }
}

