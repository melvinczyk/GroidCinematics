package com.groid.cinematics.added.slopstrocity.network;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationPlayPayload;
import com.groid.cinematics.added.slopstrocity.network.s2c.AnimationStopPayload;
import com.groid.cinematics.added.slopstrocity.network.s2c.ScreenShakePayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/**
 * GROID: the standalone mod's three NeoForge payloads (play animation, stop animation, screen shake) as Forge {@link SimpleChannel} messages. Registered from
 * {@code SlopstrocityBoot} at common setup.
 */
public final class SlopNet {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(SlopstrocityMod.MOD_ID, "slopstrocity"), () -> VERSION, VERSION::equals, VERSION::equals);

    private SlopNet() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, AnimationPlayPayload.class, AnimationPlayPayload::encode, AnimationPlayPayload::decode, AnimationPlayPayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, AnimationStopPayload.class, AnimationStopPayload::encode, AnimationStopPayload::decode, AnimationStopPayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ScreenShakePayload.class, ScreenShakePayload::encode, ScreenShakePayload::decode, ScreenShakePayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** Players tracking the entity, and the entity itself if it is a player. */
    public static void tracking(Entity entity, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), message);
    }

    public static void all(Object message) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }
}
