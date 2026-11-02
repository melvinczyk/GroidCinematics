package com.groid.cinematics.added.devourer.network;

import com.groid.cinematics.added.devourer.client.render.DogDeathEffects;
import com.groid.cinematics.added.devourer.client.render.DogIntroEffects;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public final class ClientboundPhase2Packet {
    public static final byte STAGE_VORTEX_OPEN = 0;
    public static final byte STAGE_HEAD_IN = 1;
    public static final byte STAGE_BODY_IN = 2;
    public static final byte STAGE_MUSIC_SWAP = 3;
    public static final byte STAGE_CRACK_1 = 4;
    public static final byte STAGE_CRACK_2 = 5;
    public static final byte STAGE_CRACK_3 = 6;
    public static final byte STAGE_UNLEASH = 7;
    public static final byte STAGE_MAELSTROM_RIFT = 8;
    public static final byte STAGE_MAELSTROM_RIFT_BIG = 9;
    public static final byte STAGE_DEATH_BEGIN = 10;
    public static final byte STAGE_DEATH_SEGMENT_BREAK = 11;
    public static final byte STAGE_DEATH_FLASH = 12;
    public static final byte STAGE_DEATH_FUNERAL = 13;
    public static final byte STAGE_EULOGY_START = 14;
    public static final byte STAGE_RITUAL_VANISH = 15;
    public static final byte STAGE_RITUAL_RIP = 16;
    public static final byte STAGE_INTRO_HOLE = 17;
    public static final byte STAGE_INTRO_END = 18;
    public static final byte STAGE_DEPARTED = 19;
    private final byte stage;
    private final double x;
    private final double y;
    private final double z;

    public ClientboundPhase2Packet(byte stage, double x, double y, double z) {
        this.stage = stage;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static void encode(ClientboundPhase2Packet packet, FriendlyByteBuf buf) {
        buf.writeByte((int)packet.stage);
        buf.writeDouble(packet.x);
        buf.writeDouble(packet.y);
        buf.writeDouble(packet.z);
    }

    public static ClientboundPhase2Packet decode(FriendlyByteBuf buf) {
        return new ClientboundPhase2Packet(buf.readByte(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(ClientboundPhase2Packet packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> {
            if (packet.stage >= 15 && packet.stage <= 18) {
                DogIntroEffects.onStage(packet.stage, packet.x, packet.y, packet.z);
            } else if (packet.stage >= 10 && packet.stage <= 14) {
                DogDeathEffects.onStage(packet.stage, packet.x, packet.y, packet.z);
            } else {
                Phase2TransitionEffects.onStage(packet.stage, packet.x, packet.y, packet.z);
            }
        }));
        ctx.get().setPacketHandled(true);
    }
}

