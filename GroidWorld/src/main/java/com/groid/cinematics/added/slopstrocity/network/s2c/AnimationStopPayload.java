package com.groid.cinematics.added.slopstrocity.network.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** GROID: a Forge message in place of the NeoForge payload; the handler is the original's. */
public record AnimationStopPayload(int ownerEntityId, String animationName) {
    public static void encode(AnimationStopPayload p, FriendlyByteBuf buf) {
        buf.writeInt(p.ownerEntityId);
        buf.writeUtf(p.animationName);
    }

    public static AnimationStopPayload decode(FriendlyByteBuf buf) {
        return new AnimationStopPayload(buf.readInt(), buf.readUtf());
    }

    public static void handle(AnimationStopPayload payload, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SlopClientHandlers.stop(payload)));
        ctx.get().setPacketHandled(true);
    }
}
