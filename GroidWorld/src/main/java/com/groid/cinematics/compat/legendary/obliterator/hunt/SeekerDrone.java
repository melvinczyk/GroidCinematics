package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The <b>Seeker Drone</b>: a Wandering Eye's small tag that drifts after a marked player, circling 8 to 11 blocks off, a little above them. It flies and
 * never attacks, but every 20 seconds it runs a scan, its beam laid on them for three seconds: <b>held to the end</b> (a clear line all the way), it puts
 * one more {@link Mark} on them, as a Watcher's does. While it lives the hound sent for them comes sooner and rift-steps sooner ({@link Pursuers#hasten}).
 * <b>Killing it takes one Mark off.</b> It goes when its quarry is unmarked or far.
 */
public class SeekerDrone extends HuntMob {
    private static final int SCAN = 60;
    /** The beam ends this far above its quarry's feet, where the rings are drawn. */
    public static final double RING_DROP = 1.0;
    private int absent;
    private int scan;
    /** The scan has kept its line so far. */
    private boolean held;

    @Override
    public boolean beamRings() {
        return true;
    }

    public SeekerDrone(EntityType<? extends Monster> type, Level level) {
        super(type, level, "seeker_drone");
        setNoGravity(true);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return base(12, 0.3);
    }

    @Override
    protected String moveName() {
        return "move";
    }

    @Override
    protected String[] moves() {
        return new String[]{"scan"};
    }

    @Override
    protected int deathTicks() {
        return 22;
    }

    @Override
    public boolean isNoGravity() {
        return !isDeadOrDying() && super.isNoGravity();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isDeadOrDying() || !(level() instanceof ServerLevel level)) return;
        ServerPlayer p = owner();
        if (tickCount % 20 == 0) {
            if (p == null || Mark.get(p) < 1 || distanceTo(p) > 120 || !HuntState.on(level.getServer())) {
                if (++absent >= 10) {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.1);
                    discard();
                    return;
                }
            } else {
                absent = 0;
                Pursuers.hasten(p, 20);
                if (tickCount % 400 == 200 && Mark.get(p) < Mark.MAX && hasLineOfSight(p) && !p.isInvisible()) {
                    act("scan");
                    scan = SCAN;
                    held = true;
                    sound(SoundEvents.NOTE_BLOCK_CHIME.get(), 0.5F, 0.6F);
                }
            }
        }
        if (p == null) {
            scan = 0;
            beam(Vec3.ZERO, Vec3.ZERO, 0F);
            return;
        }
        // the scan: the cutscene's beam, laid from its lantern on them for the length of the animation, rings spreading from their feet
        if (scan > 0) {
            scan--;
            if (!hasLineOfSight(p) || p.isInvisible()) {                      // lost behind a wall: the scan is broken off, the beam out
                scan = 0;
                held = false;
                beam(Vec3.ZERO, Vec3.ZERO, 0F);
            } else {
                if (scan == 0 && held) {
                    Watchers.scanned(level, p, this);                       // it has its answer: it leaves them
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.1);
                    beam(Vec3.ZERO, Vec3.ZERO, 0F);
                    discard();
                    return;
                }
                float k = Math.min(Math.min(SCAN - scan, scan) / 12F, 1F);
                beam(position().add(0, 0.2, 0), p.position().add(0, RING_DROP, 0), k);
            }
        } else beam(Vec3.ZERO, Vec3.ZERO, 0F);
        double a = tickCount * 0.03 + (getId() % 7);
        double r = 9.5;
        Vec3 want = p.position().add(Math.cos(a) * r, 4.2 + Math.sin(tickCount * 0.05) * 0.6, Math.sin(a) * r);
        Vec3 d = want.subtract(position());
        double sp = Math.min(0.28, d.length() * 0.08);
        Vec3 v = d.lengthSqr() < 1e-4 ? Vec3.ZERO : d.normalize().scale(sp);
        setDeltaMovement(getDeltaMovement().scale(0.6).add(v.scale(0.4)));
        Vec3 look = p.getEyePosition().subtract(getEyePosition());
        float yaw = (float) (Math.toDegrees(Math.atan2(look.z, look.x)) - 90);
        setYRot(yaw);
        yRotO = yaw;
        setYBodyRot(yaw);
        setYHeadRot(yaw);
        setXRot((float) -Math.toDegrees(Math.atan2(look.y, Math.hypot(look.x, look.z))));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide() && source.getEntity() instanceof ServerPlayer p) Watchers.eased(p);
    }
}
