package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The Seeping: ink-born, the cult's archer. It keeps its distance and spits ink at where its quarry will be: a dark ring closes on the spot for a second
 * ({@link #SPIT_WARN} ticks) and then bursts. Anyone still in it is struck, blinded and slowed. A runner is hit by the second spit, not the first. Every third spit is a
 * <b>volley</b>: three rings laid in a line toward its quarry that burst one after another, so stepping back is no answer, only stepping aside. Caught close, it
 * <b>sinks</b> into its own ink and rises again some way off (the ink pools where it will come up first).
 */
public final class Seeping extends OccultMob {
    private static final int SPIT_EVERY = 64, SPIT_WARN = 22, VOLLEY_GAP = 8, SINK_EVERY = 200, SINK_TICKS = 24;
    private static final double SPIT_RADIUS = 2.4;
    private final List<Vec3> spits = new ArrayList<>();
    private final List<Integer> lands = new ArrayList<>();
    private int spat, nextSink = 60, sinkAt;
    private Vec3 sinkTo;

    public Seeping(EntityType<? extends Monster> type, Level level) {
        super(type, level, "seeping", "emerge", 12, "death", 14);
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(95, 6, 14, 0.30);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new HoldRangeGoal(this, 9, 18, 1.0));
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack"};
    }

    @Override
    protected void work(ServerLevel level, LivingEntity t) {
        if (sinkTo != null) {
            sink(level);
            return;
        }
        if (!spits.isEmpty()) {
            for (int i = spits.size() - 1; i >= 0; i--) {
                Vec3 at = spits.get(i);
                HandFx.ring(level, at, SPIT_RADIUS, 26, HandFx.DEEP);
                HandFx.fill(level, at, SPIT_RADIUS, 6, HandFx.CRIMSON);
                if (tickCount < lands.get(i)) continue;
                burst(level, at);
                spits.remove(i);
                lands.remove(i);
            }
            if (spits.isEmpty()) busyUntil = tickCount + SPIT_EVERY;
            return;
        }
        if (tickCount >= nextSink && distanceTo(t) < 5) {
            Vec3 away = position().subtract(t.position()).multiply(1, 0, 1).normalize();
            double a = Math.atan2(away.z, away.x) + (random.nextDouble() - 0.5) * 1.6, r = 10 + random.nextDouble() * 4;
            BlockPos g = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(getX() + Math.cos(a) * r, getY(), getZ() + Math.sin(a) * r));
            if (Math.abs(g.getY() - getY()) < 5) {
                sinkTo = Vec3.atBottomCenterOf(g);
                sinkAt = tickCount + SINK_TICKS;
                getNavigation().stop();
                sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.4F, 0.5F);
                return;
            }
            nextSink = tickCount + 40;
        }
        if (distanceTo(t) < 26 && getSensing().hasLineOfSight(t)) {
            Vec3 lead = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(10));          // where it is going, not where it is
            if (++spat % 3 == 0) {                                          // the volley: three in a line toward the quarry, one after another
                Vec3 dir = lead.subtract(position()).multiply(1, 0, 1).normalize();
                for (int k = 0; k < 3; k++) {
                    Vec3 at = lead.subtract(dir.scale(SPIT_RADIUS * 1.6 * (1 - k)));
                    spits.add(new Vec3(at.x, t.getY(), at.z));
                    lands.add(tickCount + SPIT_WARN + k * VOLLEY_GAP);
                }
                play("attack", SPIT_WARN + 2 * VOLLEY_GAP);
            } else {
                spits.add(new Vec3(lead.x, t.getY(), lead.z));
                lands.add(tickCount + SPIT_WARN);
                play("attack", SPIT_WARN);
            }
            sound(SoundEvents.SQUID_SQUIRT, 1.2F, 0.6F);
        }
    }

    private void burst(ServerLevel level, Vec3 at) {
        HandFx.column(level, at, SPIT_RADIUS * 0.7, 2.5);
        level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.6, at.z, 40, SPIT_RADIUS * 0.5, 0.6, SPIT_RADIUS * 0.5, 0.05);
        sound(SoundEvents.SLIME_SQUISH, 1.3F, 0.5F);
        for (Player p : playersNear(at, SPIT_RADIUS)) {
            p.hurt(damageSources().mobAttack(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4));
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 1));
        }
    }

    /** Sinking: down into ink where it stands (the pool where it will rise shows the while), then up out of the pool. */
    private void sink(ServerLevel level) {
        getNavigation().stop();
        level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.3, getZ(), 6, 0.5, 0.2, 0.5, 0.02);
        HandFx.ring(level, sinkTo.add(0, 0.1, 0), 1.2, 14, HandFx.DEEP);
        level.sendParticles(ParticleTypes.SQUID_INK, sinkTo.x, sinkTo.y + 0.2, sinkTo.z, 4, 0.5, 0.1, 0.5, 0.01);
        if (tickCount < sinkAt) return;
        teleportTo(sinkTo.x, sinkTo.y, sinkTo.z);
        sinkTo = null;
        nextSink = tickCount + SINK_EVERY;
        beginRise();
        sound(SoundEvents.HONEY_BLOCK_BREAK, 1.4F, 0.5F);
    }
}
