package com.groid.cinematics.compat.roaring.kaizo;

import com.groid.cinematics.GroidCinematics;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * What the clients need of the Knight's second phase (its skin and animations are the Roaring mod's own and already synced; this is what
 * they are not): which phase, the change under way, a parry, which attack and how far into it. Sent when it changes. A second message
 * carries the one-off screen effects.
 */
public final class KaizoSync {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(GroidCinematics.id("kaizo"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static final int PHASE_TWO = 1, TRANSFORMING = 2, PARRYING = 4, AGGROED = 8;
    /** The Ultra Penumbra's last blow: the screen is cut and falls apart. */
    public static final int VISUAL_NOVA = 2;

    private static final Map<Entity, State> SENT = new WeakHashMap<>();

    private KaizoSync() {}

    public static void register() {
        CHANNEL.registerMessage(0, State.class, State::encode, State::decode, State::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, ParryRequest.class, (m, b) -> {}, b -> new ParryRequest(), ParryRequest::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Visual.class, (m, b) -> b.writeByte(m.id()), b -> new Visual(b.readByte()), Visual::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** Called every tick for a Knight the second phase is minding: sends what changed. */
    static void update(RoaringKnightEntity k) {
        CompoundTag s = KaizoPhase.state(k);
        int flags = (s.getInt(KaizoPhase.PHASE) >= 2 ? PHASE_TWO : 0) | (s.getBoolean(KaizoPhase.TRANSFORMING) ? TRANSFORMING : 0)
                | (s.getInt(KaizoPhase.PARRY_TICKS) > 0 ? PARRYING : 0) | (k.getTarget() != null && k.getTarget().isAlive() ? AGGROED : 0);
        State now = new State(k.getId(), flags, s.getInt(KaizoPhase.ATTACK), s.getInt(KaizoPhase.ATTACK_TICK), s.getInt(KaizoPhase.T_TICKS));
        State was = SENT.get(k);
        if (was != null && was.equals(now)) return;
        SENT.put(k, now);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> k), now);
    }

    /** A player coming into range of the Knight is told where it stands. */
    public static void startTracking(RoaringKnightEntity k, ServerPlayer to) {
        if (!KaizoPhase.has(k)) return;
        State was = SENT.get(k);
        if (was != null) CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), was);
    }

    static void novaFinish(RoaringKnightEntity k) {
        if (!(k.level() instanceof ServerLevel level)) return;
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, k.getBoundingBox().inflate(96.0D))) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Visual(VISUAL_NOVA));
        }
    }

    /** One Knight's state, as the clients hold it. */
    public record State(int entity, int flags, int attack, int attackTick, int transformTick) {
        void encode(FriendlyByteBuf b) {
            b.writeVarInt(entity);
            b.writeByte(flags);
            b.writeByte(attack);
            b.writeVarInt(attackTick);
            b.writeVarInt(transformTick);
        }

        static State decode(FriendlyByteBuf b) {
            return new State(b.readVarInt(), b.readByte(), b.readByte(), b.readVarInt(), b.readVarInt());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.roaring.kaizo.client.KaizoClient.accept(this)));
            c.setPacketHandled(true);
        }

        public boolean phaseTwo() {
            return (flags & PHASE_TWO) != 0;
        }

        public boolean transforming() {
            return (flags & TRANSFORMING) != 0;
        }

        public boolean parrying() {
            return (flags & PARRYING) != 0;
        }

        public boolean aggroed() {
            return (flags & AGGROED) != 0;
        }
    }

    public record Visual(int id) {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.roaring.kaizo.client.KaizoClient.visual(id)));
            c.setPacketHandled(true);
        }
    }

    /** The Kaizo set's wearer pressed use: a parry (the server decides whether they may). */
    public record ParryRequest() {
        void handle(Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> {
                if (c.getSender() != null) com.groid.cinematics.compat.roaring.armor.RoaringArmorEvents.tryActivateKaizoParry(c.getSender());
            });
            c.setPacketHandled(true);
        }
    }
}
