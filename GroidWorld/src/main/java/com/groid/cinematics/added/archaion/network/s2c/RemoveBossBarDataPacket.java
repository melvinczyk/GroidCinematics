package com.groid.cinematics.added.archaion.network.s2c;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import com.groid.cinematics.added.archaion.client.misc.ClientBossBarData;

public record RemoveBossBarDataPacket(UUID bossBarId) {
    public void encode(FriendlyByteBuf b) { b.writeUUID(bossBarId); }
    public static RemoveBossBarDataPacket decode(FriendlyByteBuf b) { return new RemoveBossBarDataPacket(b.readUUID()); }

    public static void handle(RemoveBossBarDataPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> { ClientBossBarData.removeBossBar(p.bossBarId()); }));
        ctx.get().setPacketHandled(true);
    }
}
