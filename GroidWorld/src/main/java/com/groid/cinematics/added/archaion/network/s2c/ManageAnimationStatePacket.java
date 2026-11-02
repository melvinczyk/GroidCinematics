package com.groid.cinematics.added.archaion.network.s2c;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;

public record ManageAnimationStatePacket(int entityId, int animationId, Action action) {
    public void encode(FriendlyByteBuf b) { b.writeInt(entityId); b.writeInt(animationId); b.writeVarInt(action.ordinal()); }
    public static ManageAnimationStatePacket decode(FriendlyByteBuf b) { return new ManageAnimationStatePacket(b.readInt(), b.readInt(), Action.values()[b.readVarInt()]); }

    public static void handle(ManageAnimationStatePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> { if (Minecraft.getInstance().level == null) return;
            Entity entity = Minecraft.getInstance().level.getEntity(p.entityId());
            if (entity instanceof ACEntity ac && ac.getAnimationManager() != null) {
                ACAnimation animation = ac.getAnimationManager().getAnimation(p.animationId());
                if (animation != null) {
                    switch (p.action()) { case STOP -> animation.stop(); case START -> animation.start(); case FORCE_START -> animation.forceStart(); }
                } else Archaion.LOGGER.debug("Animation index {} is missing.", p.animationId());
            } }));
        ctx.get().setPacketHandled(true);
    }

    public enum Action { START, FORCE_START, STOP }
}
