package com.groid.cinematics.added.archaion.network.s2c;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import com.groid.cinematics.added.archaion.client.misc.LODSoundInstance;
import com.groid.cinematics.added.archaion.misc.LODTheme;

public record BossMusicPacket(LODTheme theme) {
    public void encode(FriendlyByteBuf b) { b.writeVarInt(theme.ordinal()); }
    public static BossMusicPacket decode(FriendlyByteBuf b) { return new BossMusicPacket(LODTheme.values()[b.readVarInt()]); }

    public static void handle(BossMusicPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> { if (p.theme() == LODTheme.STOP) LODSoundInstance.fadeOut(); /* GROID: the boss themes are not shipped (music removed from the ports) */ }));
        ctx.get().setPacketHandled(true);
    }
}
