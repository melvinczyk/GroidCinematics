package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** GROID: an attack animation to play on the client (IAnimatedAttacker.playAnimation), as Iron's packet of the same name. */
public class SyncAnimationPacket {
    private final String animationId;
    private final int id;

    public SyncAnimationPacket(String animationId, Entity entity) { this.animationId = animationId; this.id = entity.getId(); }

    public SyncAnimationPacket(FriendlyByteBuf buf) { this.animationId = buf.readUtf(); this.id = buf.readInt(); }

    public void toBytes(FriendlyByteBuf buf) { buf.writeUtf(animationId); buf.writeInt(id); }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            var level = Minecraft.getInstance().level;
            if (level != null && level.getEntity(id) instanceof IAnimatedAttacker a) a.playAnimation(animationId);
        }));
        return true;
    }
}
