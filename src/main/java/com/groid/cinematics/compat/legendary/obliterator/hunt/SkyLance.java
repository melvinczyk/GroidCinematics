package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The <b>Sky Lance</b>: a pylon the Hunt raises 30 to 44 blocks from a player marked 3 or more. It never moves. Once its quarry is in sight within
 * {@link #RANGE} it <b>charges</b> (1.8 s: the prongs open, the rings spin up), follows them with its aim for the first 1.2 s, then <b>freezes the aim</b>
 * and shows the line it will fire along for the last 0.6 s, and fires. Step off the line and it misses. Then it cools down and does it again.
 * It stands only while its quarry is marked 3 or more and near; otherwise it sinks away.
 */
public class SkyLance extends HuntMob {
    public static final double RANGE = 46;
    private static final int CHARGE = 36, LOCK = 24, COOL = 80;
    private static final DustParticleOptions LINE = new DustParticleOptions(new Vector3f(0.71F, 0.89F, 0.35F), 1.0F);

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
            if (p == null || Mark.get(p) < 3 || distanceTo(p) > RANGE + 40) {
                if (++absent >= 15) {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 2, getZ(), 40, 0.4, 1.4, 0.4, 0.1);
                    discard();
                    return;
                }
            } else absent = 0;
        }
        if (p == null) return;
        Vec3 head = position().add(0, 3.0, 0);
        Vec3 eye = p.getEyePosition().subtract(0, 0.4, 0);
        face(p);
        phaseTick++;
        switch (phase) {
            case 0 -> {
                if (phaseTick > 20 && distanceTo(p) <= RANGE && hasLineOfSight(p)) {
                    phase = 1;
                    phaseTick = 0;
                    act("charge");
                    sound(SoundEvents.BEACON_POWER_SELECT, 1.2F, 0.7F);
                    aim = eye;
                }
            }
            case 1 -> {
                if (phaseTick < LOCK) aim = eye;
                if (phaseTick % 4 == 0) level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 3.2, getZ(), 2, 0.2, 0.2, 0.2, 0.02);
                if (phaseTick >= LOCK && phaseTick % 2 == 0) line(level, head, aim, 0.8);
                if (phaseTick >= CHARGE) {
                    fire(level, head);
                    phase = 2;
                    phaseTick = 0;
                }
            }
            default -> {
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

    private void line(ServerLevel level, Vec3 from, Vec3 to, double step) {
        Vec3 dir = to.subtract(from);
        double len = Math.min(dir.length(), RANGE + 10);
        dir = dir.normalize();
        for (double d = 2; d < len; d += step * 2) {
            Vec3 at = from.add(dir.scale(d));
            level.sendParticles(LINE, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    private void fire(ServerLevel level, Vec3 head) {
        act("fire");
        sound(SoundEvents.GUARDIAN_ATTACK, 1.6F, 0.6F);
        sound(SoundEvents.BEACON_DEACTIVATE, 1.2F, 1.8F);
        Vec3 dir = aim.subtract(head).normalize();
        Vec3 end = head.add(dir.scale(RANGE + 10));
        for (double d = 1; d < RANGE + 10; d += 0.7) {
            Vec3 at = head.add(dir.scale(d));
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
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

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recent) {
        super.dropCustomDeathLoot(source, looting, recent);
        if (random.nextFloat() < 0.2F + 0.1F * looting) spawnAtLocation(new ItemStack(NullEye.ITEM.get()));
    }
}
