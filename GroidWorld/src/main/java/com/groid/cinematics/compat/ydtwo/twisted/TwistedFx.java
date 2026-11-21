package com.groid.cinematics.compat.ydtwo.twisted;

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
 * The Twisted Warden's fight effects, sent from the server and drawn by {@code client.TwistedFxClient} with the mods' own soul and
 * shockwave art (Block Factory's soul sprites and shockwaves, Legendary Monsters' ground souls, EEEAB's soul fire strips, Hadean
 * Breathe's cracks, the game's own sonic boom). No particles. Nothing here touches Yazz's Dungeons' classes, so the network registers
 * it without the mod.
 */
public final class TwistedFx {
    /** A shock ring racing out across the floor from a to radius size. */
    public static final int RING = 0;
    /** A soul burst at a, size across. */
    public static final int BURST = 1;
    /** A sonic beam from a to b, size wide. */
    public static final int BEAM = 5;
    /** A column of souls erupting out of the floor at a, size tall. b.x: ticks of warning (a crack in the floor) before it. */
    public static final int SPIKE = 6;
    /** Cracks across the floor at a, radius size. */
    public static final int CRACK = 7;
    /** Souls spiralling in to a, from radius size: a pull. */
    public static final int PULL = 8;
    /** One of our clips on the entity (size: its id, {@code TwistedFight.Clip}; b.x: ticks to skip into it). */
    public static final int ANIM = 9;
    /** Power gathering at a (on the entity at b's offset: forward, up, right), size across. */
    public static final int CHARGE = 10;
    /** A target lock on the entity: a ring turning under them, brackets closing. */
    public static final int LOCK = 11;

    /** Its own sonic boom drawn this many times bigger (see {@code mixin.TwistedBoomMixin}), flanked by two more this many degrees either side. */
    public static final float BOOM_SCALE = 2F, FLANK_DEGREES = 24F;

    private TwistedFx() {}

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
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.ydtwo.twisted.client.TwistedFxClient.add(m)));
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
