package com.groid.cine.net;

import com.groid.cine.CinematicEngine;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The engine's messages. A scene is described once ({@link Start}: what, about whom, where, from when), and the client films it from its own
 * clock; {@link Subject} names the boss once he exists, {@link Stop} ends it early or on time, {@link Clock} moves or holds its clock (an
 * operator pausing, stepping or seeking it). {@link SkipHold} and {@link SkipVotes} are the hold-to-skip vote; {@link Debug} turns an
 * operator's scene overlay on or off.
 */
public final class CineNet {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(CinematicEngine.id("main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private CineNet() {}

    public static void register() {
        CHANNEL.registerMessage(0, Start.class, Start::encode, Start::decode, Start::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, Stop.class, (m, b) -> b.writeVarInt(m.id()), b -> new Stop(b.readVarInt()), Stop::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, Subject.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeVarInt(m.entity());
        }, b -> new Subject(b.readVarInt(), b.readVarInt()), Subject::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, SkipHold.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeBoolean(m.on());
        }, b -> new SkipHold(b.readVarInt(), b.readBoolean()), SkipHold::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(4, SkipVotes.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeVarInt(m.total());
            b.writeVarInt(m.voters().size());
            for (UUID u : m.voters()) b.writeUUID(u);
        }, b -> {
            int id = b.readVarInt(), total = b.readVarInt(), n = b.readVarInt();
            List<UUID> v = new ArrayList<>();
            for (int i = 0; i < n; i++) v.add(b.readUUID());
            return new SkipVotes(id, v, total);
        }, SkipVotes::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, Clock.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeVarInt(m.tick());
            b.writeBoolean(m.paused());
            b.writeBoolean(m.sync());
        }, b -> new Clock(b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean()), Clock::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6, Debug.class, (m, b) -> b.writeVarInt(m.mode()), b -> new Debug(b.readVarInt()), Debug::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void send(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    /**
     * @param subject the boss's entity id, or -1 while there is none yet
     * @param anchor  the fixed point the scene is staged round (the altar, where he fell)
     * @param yaw     the scene's front, degrees: the way the shots are laid out (towards whoever summoned him)
     * @param start   level game time of the scene's tick 0
     * @param elapsed the scene's tick on the server as this is sent: where a viewer's clock starts (a client's own level time is not to be
     *                trusted for it: just after a change of dimension it is minutes out, and the scene was over before it began)
     * @param paused  the scene's clock is held (an operator paused it)
     */
    public record Start(int id, String key, int subject, Vec3 anchor, float yaw, long start, int duration, long seed, int elapsed, boolean paused) {
        void encode(FriendlyByteBuf b) {
            b.writeVarInt(id);
            b.writeUtf(key);
            b.writeVarInt(subject);
            b.writeDouble(anchor.x);
            b.writeDouble(anchor.y);
            b.writeDouble(anchor.z);
            b.writeFloat(yaw);
            b.writeLong(start);
            b.writeVarInt(duration);
            b.writeLong(seed);
            b.writeVarInt(Math.max(0, elapsed));
            b.writeBoolean(paused);
        }

        static Start decode(FriendlyByteBuf b) {
            return new Start(b.readVarInt(), b.readUtf(), b.readVarInt(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                    b.readFloat(), b.readLong(), b.readVarInt(), b.readLong(), b.readVarInt(), b.readBoolean());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.ClientScenes.start(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record Stop(int id) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.ClientScenes.stop(id)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the skip key is held (the ring is full) or let go. */
    public record SkipHold(int id, boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null) com.groid.cine.scene.SceneManager.vote(sender, id, on);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server to viewers: who of them has voted to skip (ring full). */
    public record SkipVotes(int id, List<UUID> voters, int total) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.SceneSkip.votes(id, voters, total)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record Subject(int id, int entity) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.ClientScenes.subject(id, entity)));
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * The scene's clock is now {@code tick}, held there while {@code paused} (an operator's pause, step or seek); or, with {@code sync}, the
     * server's tick sent every second so a client that ran ahead of a lagging server slows down to it.
     */
    public record Clock(int id, int tick, boolean paused, boolean sync) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.ClientScenes.clock(id, tick, paused, sync)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The scene overlay for this operator: 0 off, 1 the overlay, 2 the overlay and the director's view (the camera drawn, not looked through). */
    public record Debug(int mode) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cine.client.CineDebug.set(mode)));
            ctx.get().setPacketHandled(true);
        }
    }
}
