package com.groid.cinematics.dragon;

import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** What the dragon's body is doing, for everyone who sees it. */
public final class DragonNet {
    private DragonNet() {}

    /**
     * {@code clip}: a bbv clip to play from now ("" leaves the one playing); {@code ground}: it stands (its idle and walk) rather than flies;
     * {@code eyes}: awake (the glowing eyes drawn); {@code speed}: the clip's playback speed.
     */
    public record Anim(int entity, String clip, boolean ground, boolean eyes, float speed) {
        public void encode(FriendlyByteBuf b) {
            b.writeVarInt(entity);
            b.writeUtf(clip);
            b.writeBoolean(ground);
            b.writeBoolean(eyes);
            b.writeFloat(speed);
        }

        public static Anim decode(FriendlyByteBuf b) {
            return new Anim(b.readVarInt(), b.readUtf(), b.readBoolean(), b.readBoolean(), b.readFloat());
        }

        public void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.groid.cinematics.dragon.client.DragonAnimState.receive(entity, clip, ground, eyes, speed)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** A beam of void from {@code entity} (the dragon's mouth, or a crystal) to a point, while {@code on}; {@code width} across. */
    public record Beam(int entity, boolean on, double x, double y, double z, float width) {
        public void encode(FriendlyByteBuf b) {
            b.writeVarInt(entity);
            b.writeBoolean(on);
            b.writeDouble(x);
            b.writeDouble(y);
            b.writeDouble(z);
            b.writeFloat(width);
        }

        public static Beam decode(FriendlyByteBuf b) {
            return new Beam(b.readVarInt(), b.readBoolean(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat());
        }

        public void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.groid.cinematics.dragon.client.DragonBeams.receive(entity, on, x, y, z, width)));
            ctx.get().setPacketHandled(true);
        }
    }

    public static void beam(net.minecraft.server.level.ServerLevel level, int entity, boolean on, net.minecraft.world.phys.Vec3 at, float width) {
        Beam m = new Beam(entity, on, at.x, at.y, at.z, width);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(at) < 256 * 256) CineNetwork.send(p, m);
    }

    public static void anim(EnderDragon d, String clip, boolean ground, boolean eyes, float speed) {
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> d), new Anim(d.getId(), clip, ground, eyes, speed));
    }

    public static void anim(ServerPlayer p, EnderDragon d, boolean ground, boolean eyes) {
        CineNetwork.send(p, new Anim(d.getId(), "", ground, eyes, 1));
    }
}
