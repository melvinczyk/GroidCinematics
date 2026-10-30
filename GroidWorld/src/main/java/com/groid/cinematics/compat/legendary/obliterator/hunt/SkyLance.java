package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The <b>Sky Lance</b>: a pylon the Hunt raises 30 to 44 blocks from a player marked 3 or more. It never moves. Once its quarry is in sight within
 * {@link #RANGE} it <b>charges</b> (1.8 s: the prongs open, the rings spin up), follows them with its aim for the first 1.2 s, then <b>freezes the aim</b>
 * and shows the line it will fire along for the last 0.6 s, and fires. Step off the line and it misses. Then it cools down and does it again.
 * It stands only while its quarry is marked 3 or more and near; otherwise it sinks away.
 */
public class SkyLance extends HuntMob {
    public static final double RANGE = 46;
    private static final int CHARGE = 36, LOCK = 24, COOL = 80, FLASH = 10;

    private int phase;                       // 0 waiting, 1 charging, 2 cooling
    private int phaseTick;
    private Vec3 aim = Vec3.ZERO;
    private int absent;

    public SkyLance(EntityType<? extends Monster> type, Level level) {
        super(type, level, "sky_lance");
        xpReward = 20;
    }

    public static AttributeSupplier.Builder attributes() {
        return base(48, 0);
    }

    @Override
    protected String[] moves() {
        return new String[]{"charge", "fire", "spawn"};
    }

    @Override
    protected int deathTicks() {
        return 34;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isDeadOrDying() || !(level() instanceof ServerLevel level)) return;
        if (tickCount == 1) {
            act("spawn");
            sound(SoundEvents.BEACON_ACTIVATE, 0.8F, 1.3F);
        }
        ServerPlayer p = owner();
        if (tickCount % 20 == 0) {
            if (p == null || !Mark.hunted(p) || !HuntState.on(level.getServer()) || distanceTo(p) > RANGE + 40) {
                if (++absent >= 15) {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 2, getZ(), 40, 0.4, 1.4, 0.4, 0.1);
                    discard();
                    return;
                }
            } else absent = 0;
        }
        if (p == null) {
            beam(Vec3.ZERO, Vec3.ZERO, 0F);
            return;
        }
        Vec3 head = position().add(0, 3.0, 0);
        Vec3 eye = p.getEyePosition().subtract(0, 0.4, 0);
        face(p);
        phaseTick++;
        switch (phase) {
            case 0 -> {
                lay(head, 0F);
                if (phaseTick > 20 && distanceTo(p) <= RANGE && hasLineOfSight(p)) {
                    phase = 1;
                    phaseTick = 0;
                    act("charge");
                    sound(SoundEvents.BEACON_POWER_SELECT, 1.2F, 0.7F);
                    aim = eye;
                }
            }
            case 1 -> {
                if (phaseTick < LOCK && hasLineOfSight(p)) aim = eye;              // it follows what it sees, never through a wall
                // the beam finds them, then holds still on the line it will fire along
                lay(head, phaseTick < LOCK ? 0.2F + 0.35F * phaseTick / LOCK : 0.75F);
                if (phaseTick >= CHARGE) {
                    fire(level, head);
                    phase = 2;
                    phaseTick = 0;
                }
            }
            default -> {
                lay(head, 1F - phaseTick / (float) FLASH);                      // the shot, going out
                if (phaseTick >= COOL) {
                    phase = 0;
                    phaseTick = 0;
                }
            }
        }
    }

    private void face(LivingEntity t) {
        Vec3 d = t.position().subtract(position());
        float yaw = (float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90);
        setYRot(yaw);
        yRotO = yaw;
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    /** The beam from the lance's head along the aim, as far as the shot reaches; at 0 or less it is out. */
    private void lay(Vec3 head, float strength) {
        Vec3 dir = aim.subtract(head);
        if (strength <= 0F || dir.lengthSqr() < 1e-4) {
            beam(head, head, 0F);
            return;
        }
        beam(head, reach(head, dir), strength);
    }

    /** Where the beam along {@code dir} from {@code head} ends: at its full reach, or at the first block in the way. */
    private Vec3 reach(Vec3 head, Vec3 dir) {
        Vec3 far = head.add(dir.normalize().scale(RANGE + 10));
        return level().clip(new net.minecraft.world.level.ClipContext(head, far, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getLocation();
    }

    private void fire(ServerLevel level, Vec3 head) {
        act("fire");
        sound(SoundEvents.GUARDIAN_ATTACK, 1.6F, 0.6F);
        sound(SoundEvents.BEACON_DEACTIVATE, 1.2F, 1.8F);
        Vec3 dir = aim.subtract(head).normalize();
        Vec3 end = reach(head, dir);                                         // cover stops it
        AABB box = new AABB(head, end).inflate(1.2);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, v -> v != this && !(v instanceof HuntMob) && v.isAlive())) {
            if (distToSegment(e.getBoundingBox().getCenter(), head, end) <= 0.9 + e.getBbWidth() * 0.5) {
                e.hurt(damageSources().indirectMagic(this, this), 7.0F);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                level.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1, e.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
            }
        }
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Math.max(0, Math.min(1, p.subtract(a).dot(ab) / ab.lengthSqr()));
        return p.distanceTo(a.add(ab.scale(t)));
    }
}
