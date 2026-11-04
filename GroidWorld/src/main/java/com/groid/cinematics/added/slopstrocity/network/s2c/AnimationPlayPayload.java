package com.groid.cinematics.added.slopstrocity.network.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** GROID: a Forge message in place of the NeoForge payload; the handler is the original's. */
public record AnimationPlayPayload(int ownerEntityId, String animationName, boolean forcePose) {
    public static void encode(AnimationPlayPayload p, FriendlyByteBuf buf) {
        buf.writeInt(p.ownerEntityId);
        buf.writeUtf(p.animationName);
        buf.writeBoolean(p.forcePose);
    }

    public static AnimationPlayPayload decode(FriendlyByteBuf buf) {
        return new AnimationPlayPayload(buf.readInt(), buf.readUtf(), buf.readBoolean());
    }

    public static void handle(AnimationPlayPayload payload, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SlopClientHandlers.play(payload)));
        ctx.get().setPacketHandled(true);
    }
}
