package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** The host's drums: the recorded war drums (sounds/host/*.ogg). Sent by value, so nothing needs registering. */
public final class HostSfx {
    public static final SoundEvent DRUMS = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.drums"));
    public static final SoundEvent WARHORN = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.warhorn"));
    public static final SoundEvent BOOM = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.boom"));

    /** The nightmare's voices and the Cavalier's (a recording of real neighs, dropped and torn: tools/make_rider_sfx.py). */
    public static final SoundEvent RIDER_NEIGH = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.rider.neigh")),
            RIDER_HURT = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.rider.hurt")),
            RIDER_ROAR = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.rider.roar")),
            RIDER_CHARGE = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.rider.charge")),
            RIDER_DEATH = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.rider.death")),
            CAV_NEIGH = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.cav.neigh")),
            CAV_HURT = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.cav.hurt")),
            CAV_DEATH = SoundEvent.createVariableRangeEvent(GroidCinematics.id("host.cav.death"));

    private HostSfx() {}

    /** One great beat at {@code at}, heard from afar. */
    public static void boom(ServerLevel level, Vec3 at, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, BOOM, SoundSource.HOSTILE, volume, pitch);
    }

    /** The war horn: sounded at {@code (hx, hz)}, heard by everyone within {@code range}, from the direction it came (far ones from 60 blocks off). */
    public static void horn(ServerLevel level, double hx, double hz, double range) {
        for (ServerPlayer o : level.players()) {
            double dist = Math.hypot(o.getX() - hx, o.getZ() - hz);
            if (dist > range) continue;
            Vec3 dir = dist < 1 ? Vec3.ZERO : new Vec3(hx - o.getX(), 0, hz - o.getZ()).normalize().scale(Math.min(dist, 60));
            o.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(Holder.direct(WARHORN), SoundSource.HOSTILE,
                    o.getX() + dir.x, o.getY(), o.getZ() + dir.z, 10F, 1F, level.random.nextLong()));
        }
    }

    /** The march, heard from where the host is (a fixed distance in its direction, so far drums still carry). */
    public static void drumsFrom(ServerLevel level, ServerPlayer to, double hx, double hz, float volume) {
        Vec3 dir = new Vec3(hx - to.getX(), 0, hz - to.getZ());
        if (dir.lengthSqr() < 1) dir = new Vec3(1, 0, 0);
        dir = dir.normalize().scale(Math.min(64, Math.hypot(hx - to.getX(), hz - to.getZ())));
        to.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(Holder.direct(DRUMS), SoundSource.HOSTILE,
                to.getX() + dir.x, to.getY(), to.getZ() + dir.z, volume, 1F, level.random.nextLong()));
    }
}
