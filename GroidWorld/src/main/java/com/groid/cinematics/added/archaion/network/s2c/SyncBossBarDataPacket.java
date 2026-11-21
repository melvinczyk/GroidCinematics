package com.groid.cinematics.added.archaion.network.s2c;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.groid.cinematics.added.archaion.client.misc.ClientBossBarData;

public record SyncBossBarDataPacket(UUID bossBarId, int bossIdx, Map<String, Integer> values) {
    public void encode(FriendlyByteBuf b) { b.writeUUID(bossBarId); b.writeInt(bossIdx); b.writeMap(values, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeInt); }
    public static SyncBossBarDataPacket decode(FriendlyByteBuf b) { return new SyncBossBarDataPacket(b.readUUID(), b.readInt(), b.readMap(HashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readInt)); }

    public static void handle(SyncBossBarDataPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> { ClientBossBarData.setBossData(p.bossBarId(), p.bossIdx(), p.values()); }));
        ctx.get().setPacketHandled(true);
    }
}
