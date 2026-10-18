package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Its feet. Alex's Caves' walk swings the legs by distance walked ({@link #GAIT} radians a block, the legs in opposite
 * phase), and a foot comes down at each extreme of that swing. The boss is drawn {@link TremorBoss#scale()} times larger
 * with the cycle stretched by the same factor (see the renderer), so the same count, in the same units, says when a foot
 * lands: it is crushed what is under it then, and nothing is hurt by a foot in the air.
 */
final class TremorStep {
    /** The legs' walk speed in the model, radians per unit of walk. */
    private static final float GAIT = 0.6F;
    private static final Map<TremorzillaEntity, Integer> LAST = new WeakHashMap<>();

    private TremorStep() {}

    static void tick(ServerLevel level, TremorzillaEntity m, boolean ultra) {
        float k = TremorBoss.scale();
        // the same walk distance the client draws from, stretched like the model
        float phase = m.walkAnimation.position() / k * GAIT;
        int step = Mth.floor(phase / Mth.PI);
        Integer last = LAST.put(m, step);
        if (last == null || last == step || m.walkAnimation.speed() < 0.35F || m.isTremorzillaSwimming() || !m.onGround() && !m.isInWaterOrBubble()) return;
        // even steps the one foot, odd the other
        boolean left = (step & 1) == 0;
        var leg = left ? m.legSolver.backLeft : m.legSolver.backRight;
        float yaw = m.yBodyRot * Mth.DEG_TO_RAD;
        double f = leg.forward * k * m.getScale(), side = leg.side * k * m.getScale();
        Vec3 foot = m.position().add(-Mth.sin(yaw) * f + Mth.cos(yaw) * side, 0, Mth.cos(yaw) * f + Mth.sin(yaw) * side);
        double radius = 0.55 * k;
        com.groid.cinematics.GroidCinematics.LOG.debug("[tremor-step] t={} {} foot at {} {} body {} {} yaw={} legside={} fwd={}", System.currentTimeMillis(), left ? "left" : "right", Mth.floor(foot.x), Mth.floor(foot.z), Mth.floor(m.getX()), Mth.floor(m.getZ()), m.yBodyRot, leg.side, leg.forward);
        float dmg = ultra ? 60F : 45F;
        level.playSound(null, foot.x, foot.y, foot.z, TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 4F, 0.8F + level.random.nextFloat() * 0.2F);
        level.sendParticles(ParticleTypes.POOF, foot.x, foot.y + 0.3, foot.z, 10, radius * 0.5, 0.1, radius * 0.5, 0.05);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(foot, foot).inflate(radius, 4, radius),
                e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
            double dx = e.getX() - foot.x, dz = e.getZ() - foot.z;
            if (dx * dx + dz * dz > radius * radius || Math.abs(e.getY() - foot.y) > 3.5) continue;
            e.hurt(m.damageSources().mobAttack(m), dmg);
            e.setDeltaMovement(e.getDeltaMovement().multiply(1, 0, 1).add(0, -0.4, 0));
            e.hurtMarked = true;
        }
    }
}
