package com.groid.cinematics.net;

import com.groid.cinematics.GroidCinematics;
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

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Three messages, all server to client. A scene is described once ({@link Start}: what, about whom, where, from when), and
 * the client films it from its own clock; {@link Subject} names the boss once he exists (the Rekindling starts before Ignis
 * does), {@link Stop} ends it early or on time.
 */
public final class CineNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(GroidCinematics.id("main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private CineNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, Start.class, Start::encode, Start::decode, Start::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, Stop.class, (m, b) -> b.writeVarInt(m.id()), b -> new Stop(b.readVarInt()), Stop::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, Subject.class, (m, b) -> {
            b.writeVarInt(m.id());
            b.writeVarInt(m.entity());
        }, b -> new Subject(b.readVarInt(), b.readVarInt()), Subject::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, Bark.class, (m, b) -> {
            b.writeUtf(m.bank());
            b.writeUtf(m.line());
        }, b -> new Bark(b.readUtf(), b.readUtf()), Bark::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, HelvarSpeak.class, (m, b) -> {
            b.writeUtf(m.line());
            b.writeUtf(m.laugh());
            b.writeBoolean(m.face());
        }, b -> new HelvarSpeak(b.readUtf(), b.readUtf(), b.readBoolean()), HelvarSpeak::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6, LedgerWrite.class, (m, b) -> {
            b.writeUtf(m.mob());
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeByte(m.kind());
        }, b -> new LedgerWrite(b.readUtf(), b.readDouble(), b.readDouble(), b.readDouble(), b.readByte()), LedgerWrite::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(7, RogueRise.class, (m, b) -> {
            b.writeDouble(m.x());
            b.writeDouble(m.y());
            b.writeDouble(m.z());
            b.writeFloat(m.scale());
        }, b -> new RogueRise(b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat()), RogueRise::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(8, CampSky.class, (m, b) -> {
            b.writeDouble(m.x());
            b.writeDouble(m.z());
            b.writeFloat(m.r());
        }, b -> new CampSky(b.readDouble(), b.readDouble(), b.readFloat()), CampSky::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(9, EnteredState.class, (m, b) -> b.writeBoolean(m.on()), b -> new EnteredState(b.readBoolean()), EnteredState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(10, Fetching.class, (m, b) -> b.writeBoolean(m.on()), b -> new Fetching(b.readBoolean()), Fetching::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(12, WispClick.class, (m, b) -> b.writeVarInt(m.entity()), b -> new WispClick(b.readVarInt()), WispClick::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(13, WispPhoto.class, (m, b) -> {}, b -> new WispPhoto(), WispPhoto::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(11, PaleOmen.class, (m, b) -> b.writeFloat(m.strength()), b -> new PaleOmen(b.readFloat()), PaleOmen::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(14, RegardState.class, (m, b) -> b.writeBoolean(m.on()), b -> new RegardState(b.readBoolean()), RegardState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(15, EyeState.class, (m, b) -> b.writeVarInt(m.state()), b -> new EyeState(b.readVarInt()), EyeState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(16, DawnLedger.class, (m, b) -> b.writeVarInt(m.kept()), b -> new DawnLedger(b.readVarInt()), DawnLedger::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(17, LedgerDream.class, (m, b) -> b.writeUtf(m.name()), b -> new LedgerDream(b.readUtf()), LedgerDream::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(19, FightMove.class, (m, b) -> {
            b.writeVarInt(m.entity());
            b.writeUtf(m.clip());
            b.writeVarInt(m.ticks());
        }, b -> new FightMove(b.readVarInt(), b.readUtf(), b.readVarInt()), FightMove::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(18, KingStir.class, (m, b) -> b.writeVarInt(m.ticks()), b -> new KingStir(b.readVarInt()), KingStir::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(3, Choose.class, (m, b) -> {
            b.writeVarInt(m.entity());
            b.writeVarInt(m.action());
        }, b -> new Choose(b.readVarInt(), b.readVarInt()), Choose::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void send(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    /**
     * @param subject the boss's entity id, or -1 while there is none yet
     * @param anchor  the fixed point the scene is staged round (the altar, where he fell)
     * @param yaw     the scene's front, degrees: the way the shots are laid out (towards whoever summoned him)
     * @param start   level game time of the scene's tick 0
     */
    public record Start(int id, String key, int subject, Vec3 anchor, float yaw, long start, int duration, long seed) {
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
        }

        static Start decode(FriendlyByteBuf b) {
            return new Start(b.readVarInt(), b.readUtf(), b.readVarInt(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                    b.readFloat(), b.readLong(), b.readVarInt(), b.readLong());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.ClientScenes.start(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record Stop(int id) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.ClientScenes.stop(id)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record Subject(int id, int entity) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.ClientScenes.subject(id, entity)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A boss's line in the fight itself ({@code voice.<bank>.<line>}), heard by those near. */
    public record Bark(String bank, String line) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.CineSound.bark(bank, line)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Helvar speaks outside a fight (the Sanctum candles, a rogue soul): maybe a laugh first, maybe his face for a moment. */
    public record HelvarSpeak(String line, String laugh, boolean face) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.HelvarClient.speak(line, laugh, face)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** One of Helvar's kept falls at (x, y, z): its soul is drawn into his ledger there. {@code mob}: the entity type's description id. */
    /** One of Helvar's fell at (x, y, z): {@code kind} {@link #KEPT} (his host, his camps, raised echoes), {@link #ROGUE}, {@link #BEARER}. */
    public record LedgerWrite(String mob, double x, double y, double z, int kind) {
        public static final int KEPT = 0, ROGUE = 1, BEARER = 2;

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.KeptFx.death(mob, new Vec3(x, y, z), kind)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A rogue soul is rising at (x, y, z): his seal burns into the ground and the earth shakes. */
    public record RogueRise(double x, double y, double z, float scale) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.KeptFx.rise(new Vec3(x, y, z), scale)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The nearest camp of Helvar's is at (x, z) with its ground turned out to {@code r} blocks ({@code r} 0: none near): the sky goes dark blue toward it. */
    public record CampSky(double x, double z, float r) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.CampSky.set(x, z, r)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Whether the local player's name is written in Helvar's ledger (the Soul Clerk's page shows it). */
    public record EnteredState(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.ClerkFx.setEntered(on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Fetching begins or ends in the Overworld: the world darkens (or lifts) and the souls rise. */
    public record Fetching(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.FetchingFx.set(on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Helvar's Regard is on or off (the death and loading quotes change with it). */
    public record RegardState(boolean on) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.LoreQuotes.setRegard(on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Eye over the local player: {@code state} 0 closed (or they are not in the Overworld), 1 open and they are under cover, 2 open and it sees them. */
    public record EyeState(int state) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.EyeFx.set(state)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Ledger at dawn: faint script drifts over the clouds for a minute, with a tally of {@code kept} marks. */
    public record DawnLedger(int kept) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.LedgerDawnFx.start(kept)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A wordless dream on waking: a page of the ledger with {@code name} half written. */
    public record LedgerDream(String name) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.DreamFx.start(name)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The King stirs: the Nether shakes and ash falls for {@code ticks}. */
    /** The Divine Chariot does a move in his fight: the client poses him with our clip {@code clip} over {@code ticks} ticks (AzazelCineModel). */
    public record FightMove(int entity, String clip, int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.azazel.client.FightMoves.start(entity, clip, ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record KingStir(int ticks) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.KingStirFx.start(ticks)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A Pale Rider is sent for the local player, or tolls near them: the ground shakes and the world goes dark with ash and soul-light for a while. {@code strength} 1 is the full omen. */
    public record PaleOmen(float strength) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.PaleOmenFx.start(strength)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** The Wisp counts down and the player's client takes the picture (camera in front, HUD hidden, screenshot, back). */
    public record WispPhoto() {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.WispPhotoFx.start()));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the player clicked a Wisp (found by the client's own ray, since a Wisp is never the crosshair's target). */
    public record WispClick(int entity) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null && sender.level().getEntity(entity) instanceof com.groid.cinematics.lore.helvar.wisp.Wisp w && w.distanceToSqr(sender) < 8 * 8) w.click(sender);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client to server: the answer to the True Azazel's offer ({@code action} 0 bow, 1 refuse). */
    public record Choose(int entity, int action) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var sender = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (sender != null) com.groid.cinematics.azazel.AzazelTrueDirector.choose(sender, entity, action);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
