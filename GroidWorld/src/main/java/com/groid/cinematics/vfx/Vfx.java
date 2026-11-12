package com.groid.cinematics.vfx;

import com.groid.cinematics.core.net.CineNetwork;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * GROID: plays an effect file ({@code assets/groidcinematics/vfx/<id>.json}, docs/VFX.md) on every client near, from the server. One small message
 * per effect: the client simulates and draws it ({@code vfx.client.VfxClient}); nothing per particle crosses the network and nothing is an entity.
 *
 * <pre>
 * int h = Vfx.at(level, "kotm/grug/vent_steam", pos).dir(look).scale(2).tint(0xFF9A3C).on(beast, 1.5, 4, 0).send();
 * ...
 * Vfx.stop(level, h, pos);   // a charge broken: its emitters stop, what is alive fades out
 * </pre>
 *
 * An effect {@link Play#on attached} to an entity follows it (its offset turns with the body); {@link Play#to} gives a beam or a path its far end.
 */
public final class Vfx {
    private static final AtomicInteger HANDLES = new AtomicInteger(1);
    /** How far a client may be from an effect and still be sent it. */
    public static final double RANGE = 128;

    /** The direction turns with the attached entity's body (its yaw); otherwise it is fixed as sent. */
    public static final int FOLLOW_YAW = 1;
    /** The direction is the attached entity's look (yaw and pitch). */
    public static final int FOLLOW_LOOK = 2;
    /** The target follows the given entity (beams onto a moving victim). */
    public static final int TARGET_ENTITY = 4;

    private Vfx() {}

    public static Play at(ServerLevel level, String id, Vec3 pos) {
        return new Play(level, id, pos);
    }

    /** An effect on {@code e} (its feet), its direction the way the body faces, attached. */
    public static Play on(Entity e, String id, double fwd, double up, double right) {
        float yaw = (e instanceof net.minecraft.world.entity.LivingEntity l ? l.yBodyRot : e.getYRot()) * Mth.DEG_TO_RAD;
        return new Play((ServerLevel) e.level(), id, e.position()).dir(new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw))).on(e, fwd, up, right);
    }

    public static void stop(ServerLevel level, int handle, Vec3 near) {
        if (handle <= 0) return;
        Stop m = new Stop(handle);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(near) < (RANGE + 32) * (RANGE + 32)) CineNetwork.send(p, m);
    }

    public static final class Play {
        private final ServerLevel level;
        private final Msg m = new Msg();

        private Play(ServerLevel level, String id, Vec3 pos) {
            this.level = level;
            m.id = id;
            m.x = pos.x;
            m.y = pos.y;
            m.z = pos.z;
        }

        /** Its direction (forward for cones, lanes, beams and arcs); normalised here. Default: north. */
        public Play dir(Vec3 d) {
            if (d.lengthSqr() > 1e-6) {
                d = d.normalize();
                m.dx = (float) d.x;
                m.dy = (float) d.y;
                m.dz = (float) d.z;
            }
            return this;
        }

        /** Its direction as a yaw in degrees (Minecraft's: 0 south), level. */
        public Play yaw(float deg) {
            float r = deg * Mth.DEG_TO_RAD;
            return dir(new Vec3(-Mth.sin(r), 0, Mth.cos(r)));
        }

        public Play scale(double s) {
            m.scale = (float) s;
            return this;
        }

        public Play tint(int rgb) {
            m.tint = rgb & 0xFFFFFF;
            return this;
        }

        public Play tint(int rgb, int rgb2) {
            m.tint = rgb & 0xFFFFFF;
            m.tint2 = rgb2 & 0xFFFFFF;
            return this;
        }

        /** Attached: the origin is {@code e}'s feet plus {@code fwd}, {@code up}, {@code right} turned with its body, every frame. */
        public Play on(Entity e, double fwd, double up, double right) {
            m.entity = e.getId();
            m.ofwd = (float) fwd;
            m.oup = (float) up;
            m.oright = (float) right;
            m.flags |= FOLLOW_YAW;
            return this;
        }

        /** Attached, but its direction is fixed as given (a beam locked on the line it chose). */
        public Play fixedDir() {
            m.flags &= ~(FOLLOW_YAW | FOLLOW_LOOK);
            return this;
        }

        public Play look() {
            m.flags = (m.flags & ~FOLLOW_YAW) | FOLLOW_LOOK;
            return this;
        }

        /** The far end (a beam's, a path's). */
        public Play to(Vec3 t) {
            m.hasTarget = true;
            m.tx = t.x;
            m.ty = t.y;
            m.tz = t.z;
            return this;
        }

        /** The far end on an entity (its middle), followed. */
        public Play to(Entity t) {
            to(t.position().add(0, t.getBbHeight() * 0.5, 0));
            m.target = t.getId();
            m.flags |= TARGET_ENTITY;
            return this;
        }

        /** Sends it; the handle stops it early ({@link #stop}). */
        public int send() {
            m.handle = HANDLES.getAndIncrement();
            for (ServerPlayer p : level.players())
                if (p.distanceToSqr(m.x, m.y, m.z) < RANGE * RANGE) CineNetwork.send(p, m);
            return m.handle;
        }
    }

    /** One effect to play. */
    public static final class Msg {
        public String id;
        public double x, y, z, tx, ty, tz;
        public float dx = 0, dy = 0, dz = 1, scale = 1, ofwd, oup, oright;
        public int tint = 0xFFFFFF, tint2 = 0xFFFFFF, entity = -1, target = -1, handle, flags;
        public boolean hasTarget;

        public static void encode(Msg m, FriendlyByteBuf b) {
            b.writeUtf(m.id, 96);
            b.writeDouble(m.x);
            b.writeDouble(m.y);
            b.writeDouble(m.z);
            b.writeFloat(m.dx);
            b.writeFloat(m.dy);
            b.writeFloat(m.dz);
            b.writeFloat(m.scale);
            b.writeInt(m.tint);
            b.writeInt(m.tint2);
            b.writeVarInt(m.entity + 1);
            b.writeFloat(m.ofwd);
            b.writeFloat(m.oup);
            b.writeFloat(m.oright);
            b.writeVarInt(m.handle);
            b.writeByte(m.flags);
            b.writeBoolean(m.hasTarget);
            if (m.hasTarget) {
                b.writeDouble(m.tx);
                b.writeDouble(m.ty);
                b.writeDouble(m.tz);
                b.writeVarInt(m.target + 1);
            }
        }

        public static Msg decode(FriendlyByteBuf b) {
            Msg m = new Msg();
            m.id = b.readUtf(96);
            m.x = b.readDouble();
            m.y = b.readDouble();
            m.z = b.readDouble();
            m.dx = b.readFloat();
            m.dy = b.readFloat();
            m.dz = b.readFloat();
            m.scale = b.readFloat();
            m.tint = b.readInt();
            m.tint2 = b.readInt();
            m.entity = b.readVarInt() - 1;
            m.ofwd = b.readFloat();
            m.oup = b.readFloat();
            m.oright = b.readFloat();
            m.handle = b.readVarInt();
            m.flags = b.readByte();
            m.hasTarget = b.readBoolean();
            if (m.hasTarget) {
                m.tx = b.readDouble();
                m.ty = b.readDouble();
                m.tz = b.readDouble();
                m.target = b.readVarInt() - 1;
            }
            return m;
        }

        public static void handle(Msg m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.vfx.client.VfxClient.play(m)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record Stop(int handle) {
        public static void encode(Stop m, FriendlyByteBuf b) {
            b.writeVarInt(m.handle);
        }

        public static Stop decode(FriendlyByteBuf b) {
            return new Stop(b.readVarInt());
        }

        public static void handle(Stop m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.vfx.client.VfxClient.stop(m.handle)));
            ctx.get().setPacketHandled(true);
        }
    }
}
