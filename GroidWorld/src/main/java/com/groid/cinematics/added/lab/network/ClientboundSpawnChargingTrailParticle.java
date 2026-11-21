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

public class ClientboundSpawnChargingTrailParticle {
    private final float r;
    private final float g;
    private final float b;
    private final int lifetime;
    private final boolean curved;
    private final boolean preservePath;
    private final float thickness;
    private final boolean respectDepth;
    private final double x;
    private final double y;
    private final double z;
    private final double xEnd;
    private final double yEnd;
    private final double zEnd;

    public ClientboundSpawnChargingTrailParticle(float r, float g, float b, int lifetime, boolean curved, boolean preservePath, float thickness, boolean respectDepth, double x, double y, double z, double xEnd, double yEnd, double zEnd) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.lifetime = lifetime;
        this.curved = curved;
        this.preservePath = preservePath;
        this.thickness = thickness;
        this.respectDepth = respectDepth;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xEnd = xEnd;
        this.yEnd = yEnd;
        this.zEnd = zEnd;
    }

    public ClientboundSpawnChargingTrailParticle(FriendlyByteBuf buf) {
        this.r = buf.readFloat();
        this.g = buf.readFloat();
        this.b = buf.readFloat();
        this.lifetime = buf.readInt();
        this.curved = buf.readBoolean();
        this.preservePath = buf.readBoolean();
        this.thickness = buf.readFloat();
        this.respectDepth = buf.readBoolean();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.xEnd = buf.readDouble();
        this.yEnd = buf.readDouble();
        this.zEnd = buf.readDouble();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeFloat(this.r);
        buf.writeFloat(this.g);
        buf.writeFloat(this.b);
        buf.writeInt(this.lifetime);
        buf.writeBoolean(this.curved);
        buf.writeBoolean(this.preservePath);
        buf.writeFloat(this.thickness);
        buf.writeBoolean(this.respectDepth);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeDouble(this.xEnd);
        buf.writeDouble(this.yEnd);
        buf.writeDouble(this.zEnd);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> TravelopticsClientHelper.handleClientboundSpawnChargingTrailParticle(this.r, this.g, this.b, this.lifetime, this.curved, this.preservePath, this.thickness, this.respectDepth, this.x, this.y, this.z, this.xEnd, this.yEnd, this.zEnd));
        return true;
    }
}

