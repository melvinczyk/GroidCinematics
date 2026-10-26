package com.groid.cinematics.compat.eeeab.realm;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * The Realm Warden's fight effects, sent from the server and drawn by {@code client.RealmFxClient} with the mods' own electricity
 * art (EEEAB's guardian laser, surges, volt explosions and rings; Cataclysm's and Legendary Monsters' lightning sprites, when
 * installed). No particles. Nothing here touches EEEAB's classes, so the network registers it without the mod.
 */
public final class RealmFx {
    /** a to b, a crackling bolt that branches. size: thickness. */
    public static final int BOLT = 0;
    /** A beam from a to b, the guardian laser's sheet with lightning wound round it (the Cloud Golem's way). size: width. */
    public static final int BEAM = 1;
    /** A shock ring racing out across the floor from a to radius size. */
    public static final int RING = 2;
    /** A volt explosion at a, size across. */
    public static final int BURST = 3;
    /** A lane on the floor a to b, size wide, pulsing: something will come down it. */
    public static final int LANE = 4;
    /** A disc on the floor at a, radius size, its rim closing in: something will land there. */
    public static final int DISC = 5;
    /** Power gathering at a (or on the entity at a's offset), size across. */
    public static final int CHARGE = 6;
    /** The entity crackling all over with arcs. size: how hard. */
    public static final int ARCS = 7;
    /** A target lock on the entity: brackets closing on them. */
    public static final int LOCK = 8;
    /** The booster on the entity's back firing (its body yaw). size: how hard. */
    public static final int THRUST = 9;
    /** A lightning column coming down at a (the Warden's surge art), size tall. */
    public static final int STRIKE = 10;
    /** A star gathering at a (on the entity at b's offset: forward, up, right), radius size at the end of its life. Overloaded only. */
    public static final int STAR = 11;
    /** The star bursting at a: a flash, a dome, rings racing out to radius size. */
    public static final int SUPERNOVA = 12;
    /** Power out of the floor at a: it cracks red for b.x ticks, then erupts size tall for the rest of its life. */
    public static final int GEYSER = 13;
    /** One of our clips on the entity (size: its id, {@code RealmFight.Clip}; b.x: ticks to skip into it). */
    public static final int ANIM = 14;
    /** Or'd into any kind: drawn in the overload's red, not the waking's blue. */
    public static final int RED = 64;

    private RealmFx() {}

    public record Msg(int kind, int entity, double ax, double ay, double az, double bx, double by, double bz, int life, float size) {
        public static void encode(Msg m, FriendlyByteBuf b) {
            b.writeByte(m.kind);
            b.writeVarInt(m.entity);
            b.writeDouble(m.ax);
            b.writeDouble(m.ay);
            b.writeDouble(m.az);
            b.writeFloat((float) m.bx);
            b.writeFloat((float) m.by);
            b.writeFloat((float) m.bz);
            b.writeVarInt(m.life);
            b.writeFloat(m.size);
        }

        public static Msg decode(FriendlyByteBuf b) {
            return new Msg(b.readByte(), b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readFloat(), b.readFloat(), b.readVarInt(), b.readFloat());
        }

        public static void handle(Msg m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.eeeab.realm.client.RealmFxClient.add(m)));
            ctx.get().setPacketHandled(true);
        }
    }

    public static void send(ServerLevel level, int kind, Entity on, Vec3 a, Vec3 b, int life, float size) {
        Msg m = new Msg(kind, on == null ? -1 : on.getId(), a.x, a.y, a.z, b.x, b.y, b.z, life, size);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(a) < 160 * 160) com.groid.cinematics.core.net.CineNetwork.send(p, m);
    }

    public static void send(ServerLevel level, int kind, Vec3 a, Vec3 b, int life, float size) {
        send(level, kind, null, a, b, life, size);
    }

    public static void on(ServerLevel level, int kind, Entity on, int life, float size) {
        send(level, kind, on, on.position(), on.position(), life, size);
    }
}
