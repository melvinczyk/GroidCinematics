package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Occultore: a soldier of Gehinnom, the cult's own hell. A fast brawler that never lets a runner go: every blow sets its mark alight (red fire), and every
 * few seconds it <b>blinks</b> to the far side of its quarry (a crimson smoke stands where it will land for half a second first).
 */
public final class Occultore extends OccultMob {
    private static final int BLINK_EVERY = 150;
    private int nextBlink = 80;
    private Vec3 blinkTo;
    private int blinkAt;

    public Occultore(EntityType<? extends Monster> type, Level level) {
        super(type, level, "occultore", "spawn", 30, "death", 40);
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(115, 14, 17, 0.34);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, false));
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack"};
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            act("attack");
            if (target instanceof LivingEntity v) v.setSecondsOnFire(4);
        }
        return hit;
    }

    @Override
    protected void work(ServerLevel level, LivingEntity t) {
        if (blinkTo != null) {                                              // landing: the smoke has stood a moment
            level.sendParticles(HandFx.DEEP, blinkTo.x, blinkTo.y + 1, blinkTo.z, 6, 0.4, 0.8, 0.4, 0.01);
            if (tickCount >= blinkAt) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 14, 0.3, 0.8, 0.3, 0.02);
                teleportTo(blinkTo.x, blinkTo.y, blinkTo.z);
                level.sendParticles(HandFx.CRIMSON, getX(), getY() + 1, getZ(), 24, 0.4, 0.9, 0.4, 0.05);
                sound(SoundEvents.ENDERMAN_TELEPORT, 0.9F, 0.55F);
                blinkTo = null;
                nextBlink = tickCount + BLINK_EVERY + random.nextInt(60);
            }
            return;
        }
        double d = distanceTo(t);
        if (tickCount >= nextBlink && d > 6 && d < 30) {
            Vec3 back = t.getLookAngle().multiply(1, 0, 1).normalize().scale(-2.4);
            Vec3 to = t.position().add(back);
            if (level.noCollision(this, getBoundingBox().move(to.subtract(position())))) {
                blinkTo = to;
                blinkAt = tickCount + 10;
                sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.0F, 0.6F);
            } else nextBlink = tickCount + 40;
        }
    }
}
