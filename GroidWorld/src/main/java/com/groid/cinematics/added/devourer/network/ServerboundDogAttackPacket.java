package com.groid.cinematics.added.devourer.network;

import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

public final class ServerboundDogAttackPacket {
    private static final double MAX_RANGE = 24.0;
    private final int targetId;

    public ServerboundDogAttackPacket(int targetId) {
        this.targetId = targetId;
    }

    public static void encode(ServerboundDogAttackPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.targetId);
    }

    public static ServerboundDogAttackPacket decode(FriendlyByteBuf buf) {
        return new ServerboundDogAttackPacket(buf.readVarInt());
    }

    public static void handle(ServerboundDogAttackPacket packet, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isSpectator() || !player.isAlive()) {
                return;
            }
            Entity target = player.serverLevel().getEntity(packet.targetId);
            if (!(target instanceof DevourerHeadEntity) && !(target instanceof DevourerSegmentEntity)) {
                return;
            }
            if (target.isRemoved() || player.distanceToSqr(target) > 576.0) {
                return;
            }
            player.attack(target);
        });
        context.setPacketHandled(true);
    }
}

