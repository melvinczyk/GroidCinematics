package com.groid.cinematics.added.archaion.network.s2c;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraft.world.phys.AABB;
import com.groid.cinematics.added.archaion.client.misc.AncientKeepClientData;

/** GROID: Forge SimpleChannel form of the NeoForge payload. */
public record AncientKeepAmbientPacket(AABB box) {
    public void encode(FriendlyByteBuf b) { b.writeDouble(box.minX); b.writeDouble(box.minY); b.writeDouble(box.minZ); b.writeDouble(box.maxX); b.writeDouble(box.maxY); b.writeDouble(box.maxZ); }
    public static AncientKeepAmbientPacket decode(FriendlyByteBuf b) { return new AncientKeepAmbientPacket(new AABB(b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble())); }

    public static void handle(AncientKeepAmbientPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> { AncientKeepClientData.ANCIENT_KEEP_BOX = p.box(); }));
        ctx.get().setPacketHandled(true);
    }
}
