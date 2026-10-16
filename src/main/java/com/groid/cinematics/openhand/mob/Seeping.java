package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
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
import net.minecraft.world.phys.Vec3;

/**
 * The Seeping: ink-born, the cult's archer. It keeps its distance and spits ink at where its quarry will be: a dark ring closes on the spot for a second
 * ({@link #SPIT_WARN} ticks) and then bursts. Anyone still in it is struck, blinded and slowed. A runner is hit by the second spit, not the first.
 */
public final class Seeping extends OccultMob {
    private static final int SPIT_EVERY = 64, SPIT_WARN = 22;
    private static final double SPIT_RADIUS = 2.4;
    private Vec3 spitAt;
    private int spitLands;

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
        if (spitAt != null) {
            HandFx.ring(level, spitAt, SPIT_RADIUS, 26, HandFx.DEEP);
            HandFx.fill(level, spitAt, SPIT_RADIUS, 6, HandFx.CRIMSON);
            if (tickCount >= spitLands) {
                HandFx.column(level, spitAt, SPIT_RADIUS * 0.7, 2.5);
                level.sendParticles(ParticleTypes.SQUID_INK, spitAt.x, spitAt.y + 0.6, spitAt.z, 40, SPIT_RADIUS * 0.5, 0.6, SPIT_RADIUS * 0.5, 0.05);
                sound(SoundEvents.SLIME_SQUISH, 1.3F, 0.5F);
                for (Player p : playersNear(spitAt, SPIT_RADIUS)) {
                    p.hurt(damageSources().mobAttack(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4));
                    p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 1));
                }
                spitAt = null;
                busyUntil = tickCount + SPIT_EVERY;
            }
            return;
        }
        if (distanceTo(t) < 26 && getSensing().hasLineOfSight(t)) {
            Vec3 lead = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(10));          // where it is going, not where it is
            spitAt = new Vec3(lead.x, t.getY(), lead.z);
            spitLands = tickCount + SPIT_WARN;
            play("attack", SPIT_WARN);
            sound(SoundEvents.SQUID_SQUIRT, 1.2F, 0.6F);
        }
    }
}
