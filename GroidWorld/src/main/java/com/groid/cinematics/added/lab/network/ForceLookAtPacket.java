/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package com.groid.cinematics.added.lab.network;

import com.groid.cinematics.added.lab.util.TravelopticsClientHelper;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class ForceLookAtPacket {
    private final int entityId;
    private final boolean lookAtEyeHeight;
    private final double yOffset;

    public ForceLookAtPacket(int entityId, boolean lookAtEyeHeight, double yOffset) {
        this.entityId = entityId;
        this.lookAtEyeHeight = lookAtEyeHeight;
        this.yOffset = yOffset;
    }

    public ForceLookAtPacket(int entityId, boolean lookAtEyeHeight) {
        this(entityId, lookAtEyeHeight, 0.0);
    }

    public ForceLookAtPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.lookAtEyeHeight = buf.readBoolean();
        this.yOffset = buf.readDouble();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeBoolean(this.lookAtEyeHeight);
        buf.writeDouble(this.yOffset);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> TravelopticsClientHelper.forceLookAtEntity(this.entityId, this.lookAtEyeHeight, this.yOffset));
        context.get().setPacketHandled(true);
    }
}

