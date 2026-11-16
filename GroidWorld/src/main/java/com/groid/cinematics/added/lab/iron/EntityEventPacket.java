package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** GROID: an entity's client event (IClientEventEntity.handleClientEvent), as Iron's packet of the same name. */
public class EntityEventPacket {
    private final int id;
    private final byte event;

    public EntityEventPacket(Entity entity, int event) { this.id = entity.getId(); this.event = (byte) event; }

    public EntityEventPacket(FriendlyByteBuf buf) { this.id = buf.readInt(); this.event = buf.readByte(); }

    public void toBytes(FriendlyByteBuf buf) { buf.writeInt(id); buf.writeByte(event); }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            var level = Minecraft.getInstance().level;
            if (level != null && level.getEntity(id) instanceof IClientEventEntity e) e.handleClientEvent(event);
        }));
        return true;
    }
}
