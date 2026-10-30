package com.groid.cinematics.openhand;

import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/**
 * One of the Open Hand's effects (the cult's telegraphs, its altars), sent to everyone tracking it or near it and drawn by {@code openhand.client.HandVfx} as geometry (never particles). A cast is a shape, two points,
 * a size and a life in ticks; the client animates it from its own clock, so one packet carries a whole effect (no per-tick updates).
 */
public record HandCast(int kind, Vec3 a, Vec3 b, float size, int life, int seed) {
    /** A ground sigil at {@code a} that closes over its life: the warning before a strike lands there (radius {@code size}). */
    public static final int SIGIL = 0;
    /** A warning line on the ground from {@code a} to {@code b}, {@code size} wide. */
    public static final int LINE = 1;
    /** A crimson beam from {@code a} to {@code b} (a rush, a phantom's cut). */
    public static final int BEAM = 2;
    /** A crescent of a cut: centre {@code a}, towards {@code b}, radius {@code size}; seed&1 sweeps it the other way, seed&2 makes it a full turn. */
    public static final int SLASH = 3;
    /** An obsidian blade that falls from {@code a} and stands in the ground at {@code b} ({@code size}: its length). */
    public static final int BLADE = 4;
    /** An impact at {@code a}: a crater ring opening and obsidian shards thrown out (radius {@code size}). */
    public static final int IMPACT = 5;
    /** A black sun at {@code a} with a crimson corona ({@code size}: radius), growing over its life. */
    public static final int SUN = 6;
    /** A column of crimson light standing up out of {@code a} ({@code size}: radius). */
    public static final int PILLAR = 7;
    /** A wide half-circle at the ground, centre {@code a}, towards {@code b} (the Horizon), {@code size}: radius. */
    public static final int HORIZON = 8;
    /** A dome of crimson light ribbed in gold over {@code a} ({@code size}: radius): the cult's veil. Seed 1: a shell round a body (a full sphere). */
    public static final int DOME = 9;

    public void encode(FriendlyByteBuf buf) {
        buf.writeByte(kind);
        buf.writeFloat((float) a.x).writeFloat((float) a.y).writeFloat((float) a.z);
        buf.writeFloat((float) b.x).writeFloat((float) b.y).writeFloat((float) b.z);
        buf.writeFloat(size);
        buf.writeVarInt(life);
        buf.writeVarInt(seed);
    }

    public static HandCast decode(FriendlyByteBuf buf) {
        return new HandCast(buf.readByte(), new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()), new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()),
                buf.readFloat(), buf.readVarInt(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.openhand.client.HandVfx.add(this)));
        ctx.get().setPacketHandled(true);
    }

    /** Sends a cast to everyone tracking {@code from} (and nobody else: no effect is ever sent across the world). */
    public static void send(Entity from, int kind, Vec3 a, Vec3 b, double size, int life) {
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> from),
                new HandCast(kind, a, b, (float) size, life, from.level().random.nextInt(1 << 16)));
    }

    /** To everyone within 128 of {@code a} (for a body that is not yet tracked by anyone, such as one just raised). */
    public static void sendNear(net.minecraft.server.level.ServerLevel level, int kind, Vec3 a, Vec3 b, double size, int life) {
        CineNetwork.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(a.x, a.y, a.z, 128, level.dimension())),
                new HandCast(kind, a, b, (float) size, life, level.random.nextInt(1 << 16)));
    }

    public static void send(Entity from, int kind, Vec3 a, Vec3 b, double size, int life, int seed) {
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> from), new HandCast(kind, a, b, (float) size, life, seed));
    }
}
