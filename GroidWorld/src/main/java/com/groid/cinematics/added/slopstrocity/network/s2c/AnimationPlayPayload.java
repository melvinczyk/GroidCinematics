package com.groid.cinematics.added.slopstrocity.network.s2c;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedAnimatable;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** GROID: a Forge message in place of the NeoForge payload; the handler is the original's. */
public record AnimationPlayPayload(int ownerEntityId, String animationName, boolean forcePose) {
    public static void encode(AnimationPlayPayload p, FriendlyByteBuf buf) {
        buf.writeInt(p.ownerEntityId);
        buf.writeUtf(p.animationName);
        buf.writeBoolean(p.forcePose);
    }

    public static AnimationPlayPayload decode(FriendlyByteBuf buf) {
        return new AnimationPlayPayload(buf.readInt(), buf.readUtf(), buf.readBoolean());
    }

    public static void handle(AnimationPlayPayload payload, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> run(payload)));
        ctx.get().setPacketHandled(true);
    }

    private static void run(AnimationPlayPayload payload) {
        Level curLevel = Minecraft.getInstance().level;
        if (curLevel == null) return;
        Entity potentialOwner = curLevel.getEntity(payload.ownerEntityId);
        if (potentialOwner instanceof WrappedAnimatable wrappedAnimatable) {
            IntObjectImmutablePair<AnimationState> targetAnim = wrappedAnimatable.getCachedAnimationStates().get(payload.animationName);
            if (targetAnim != null && targetAnim.right() != null) {
                wrappedAnimatable.playAnimation(payload.animationName, payload.forcePose);
            } else {
                SlopstrocityMod.LOGGER.warn("Attempted to play unknown animation: {}", payload.animationName);
            }
        } else {
            SlopstrocityMod.LOGGER.warn("Attempted to play animation for unknown entity: {}", payload.ownerEntityId);
        }
    }
}
