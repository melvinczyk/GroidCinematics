package com.groid.cinematics.added.lab;

import com.groid.cinematics.added.lab.iron.EntityEventPacket;
import com.groid.cinematics.added.lab.iron.FieryExplosionParticlesPacket;
import com.groid.cinematics.added.lab.iron.SyncAnimationPacket;
import com.groid.cinematics.added.lab.network.AcidicExplosionParticlesPacket;
import com.groid.cinematics.added.lab.network.AquaExplosionParticlesPacket;
import com.groid.cinematics.added.lab.network.ClientboundSpawnChargingTrailParticle;
import com.groid.cinematics.added.lab.network.ForceLookAtPacket;
import com.groid.cinematics.added.lab.network.ImpactFramePacket;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * GROID: the lab's own channel (groidcinematics:lab), in place of Travel Optics' messages. Kept: its particle bursts, charging trails, the
 * forced look, the impact frames, Iron's entity events and attack animations. Cut (no text on screen, no screen shaders of its own): boss
 * messages, letterbox titles, "challenge complete", the boss-break flash, radial blur, chromatic aberration, heat haze, water distortion and
 * the gradient cinematic. Explosion and implosion bursts become particle bursts.
 */
public final class LabMessages {
    private static final String V = "1";
    public static final SimpleChannel NET = NetworkRegistry.newSimpleChannel(new ResourceLocation("groidcinematics", "lab"), () -> V, V::equals, V::equals);
    private static int id;

    private LabMessages() {}

    static void register() {
        NET.messageBuilder(EntityEventPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(EntityEventPacket::new).encoder(EntityEventPacket::toBytes).consumerMainThread(EntityEventPacket::handle).add();
        NET.messageBuilder(SyncAnimationPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(SyncAnimationPacket::new).encoder(SyncAnimationPacket::toBytes).consumerMainThread(SyncAnimationPacket::handle).add();
        NET.messageBuilder(FieryExplosionParticlesPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(FieryExplosionParticlesPacket::new).encoder(FieryExplosionParticlesPacket::toBytes).consumerMainThread(FieryExplosionParticlesPacket::handle).add();
        NET.messageBuilder(AcidicExplosionParticlesPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(AcidicExplosionParticlesPacket::new).encoder(AcidicExplosionParticlesPacket::toBytes).consumerMainThread(AcidicExplosionParticlesPacket::handle).add();
        NET.messageBuilder(AquaExplosionParticlesPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(AquaExplosionParticlesPacket::new).encoder(AquaExplosionParticlesPacket::toBytes).consumerMainThread(AquaExplosionParticlesPacket::handle).add();
        NET.messageBuilder(ClientboundSpawnChargingTrailParticle.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(ClientboundSpawnChargingTrailParticle::new).encoder(ClientboundSpawnChargingTrailParticle::toBytes).consumerMainThread(ClientboundSpawnChargingTrailParticle::handle).add();
        NET.messageBuilder(ForceLookAtPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(ForceLookAtPacket::new).encoder(ForceLookAtPacket::toBytes).consumerMainThread(ForceLookAtPacket::handle).add();
        NET.messageBuilder(com.groid.cinematics.added.lab.network.MessageUpdateBossBar.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(com.groid.cinematics.added.lab.network.MessageUpdateBossBar::read).encoder(com.groid.cinematics.added.lab.network.MessageUpdateBossBar::write).consumerNetworkThread(com.groid.cinematics.added.lab.network.MessageUpdateBossBar::handle).add();
        NET.messageBuilder(ImpactFramePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT).decoder(ImpactFramePacket::new).encoder(ImpactFramePacket::toBytes).consumerMainThread(ImpactFramePacket::handle).add();
    }

    public static <M> void sendToPlayer(M msg, ServerPlayer p) { NET.send(PacketDistributor.PLAYER.with(() -> p), msg); }

    public static <M> void sendMSGToAll(M msg) { NET.send(PacketDistributor.ALL.noArg(), msg); }

    public static <M> void sendNonLocal(M msg, ServerPlayer p) { sendToPlayer(msg, p); }

    public static <M> void sendToPlayersTrackingEntity(Entity e, M msg) { NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> e), msg); }

    public static <M> void sendToPlayersTrackingEntity(M msg, Entity e) { sendToPlayersTrackingEntity(e, msg); }

    private static void inRange(Level level, Vec3 at, double r, java.util.function.Consumer<ServerPlayer> f) {
        if (level instanceof ServerLevel sl) for (ServerPlayer p : sl.players()) if (p.position().distanceToSqr(at) <= r * r) f.accept(p);
    }

    public static void sendImpactFrame(ServerPlayer p, List<ImpactFramePacket.Frame> frames) { sendToPlayer(new ImpactFramePacket(frames), p); }

    public static void sendImpactFrameToRange(Entity src, float r, List<ImpactFramePacket.Frame> frames) { inRange(src.level(), src.position(), r, p -> sendImpactFrame(p, frames)); }

    public static void sendExplosionBurstToRange(Level level, Vec3 at, double range, float radius, int dur, int color) { burst(level, at, range, radius); }

    public static void sendExplosionBurstToRange(Level level, Vec3 at, double range, float radius, int dur, int color, boolean flash, float fr, int fc) { burst(level, at, range, radius); }

    public static void sendImplosionBurstToRange(Level level, Vec3 at, double range, float radius, int dur, int color) { burst(level, at, range, radius * 0.5f); }

    public static void sendImplosionBurstToRange(Level level, Vec3 at, double range, float radius, int dur, int color, boolean flash, float fr, int fc) { burst(level, at, range, radius * 0.5f); }

    private static void burst(Level level, Vec3 at, double range, float radius) { inRange(level, at, range, p -> sendToPlayer(new FieryExplosionParticlesPacket(at, radius), p)); }

    // cut: text and screen shaders (kept as calls so the copied code is unchanged)
    public static void sendBossMessageToRange(Entity s, Component m, int bg, int d, double r, boolean refresh, boolean intro) {}
    public static void sendBossMessageToRange(Entity s, Component m, int bg, int d, double r, boolean refresh) {}
    public static void sendLetterboxToRange(Entity s, int in, int hold, int out, float fill, double r) {}
    public static void sendBossBreakToRange(Entity s, float i, double r) {}
    public static void sendChallengeCompleteToRange(Entity s, Component l, Component rw, int t, int c, int d, double r) {}
    public static void sendChromaticAberrationToRange(Entity s, Vec3 p, float r, float i, int a, int b, int c, boolean f) {}
    public static void sendGradientCinematicToRange(Entity s, Vec3 p, float r, float i, int a, int b, int c) {}
    public static void sendHeatHazeToRange(Entity s, Vec3 p, float r, float i, int a, int b, int c, boolean f) {}
    public static void sendRadialBlurToRange(Entity s, Vec3 p, float r, float i, int a, int b, int c, boolean f, float ws, float wc) {}
    public static void sendRadialBlurToRange(Entity s, Vec3 p, float r, float i, int a, int b, int c, boolean f) {}
    public static void sendWaterDistortionToRange(Entity s, Vec3 p, float r, float i, int a, int b, int c, boolean f) {}
}
