package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Occultore: a soldier of Gehinnom, the cult's own hell, wearing the Gehinnom Guard's gilded disc behind its head. A fast brawler that never lets a runner go:
 * every blow sets its mark alight (red fire); every few seconds it <b>blinks</b> to the far side of its quarry (a crimson smoke stands where it will land for half a
 * second first); and at middle distance it <b>lunges</b>: a gold line is drawn on the ground from it through its quarry, it holds, and then it runs the line, striking
 * whoever still stands on it. Step off the line.
 */
public class Occultore extends OccultMob {
    private static final int BLINK_EVERY = 150, LUNGE_EVERY = 110, LUNGE_WARN = 14;
    private int nextBlink = 80, nextLunge = 60;
    private Vec3 blinkTo;
    private int blinkAt;
    private Vec3 lungeFrom, lungeTo;
    private int lungeAt;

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
        if (lungeTo != null) {
            lunge(level);
            return;
        }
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
        if (tickCount >= nextLunge && d > 4 && d < 11 && getSensing().hasLineOfSight(t)) {
            Vec3 dir = t.position().subtract(position()).multiply(1, 0, 1).normalize();
            lungeFrom = position();
            lungeTo = position().add(dir.scale(d + 2.5));                   // through where it stands, and a little beyond
            lungeAt = tickCount + LUNGE_WARN;
            busyUntil = lungeAt + 6;
            getNavigation().stop();
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.1F, 0.75F);
            return;
        }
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

    /** The lunge: the line is shown while it holds, then it runs it in one bound and strikes whoever is still on it. */
    private void lunge(ServerLevel level) {
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
        if (tickCount < lungeAt) {
            HandFx.line(level, lungeFrom.add(0, 0.15, 0), lungeTo.add(0, 0.15, 0), HandFx.GOLD);
            lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.FEET, lungeTo);
            return;
        }
        Vec3 to = lungeTo;
        lungeTo = null;
        nextLunge = tickCount + LUNGE_EVERY + random.nextInt(40);
        act("attack");
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
        HandFx.line(level, lungeFrom.add(0, 1, 0), to.add(0, 1, 0), HandFx.CRIMSON);
        for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(lungeFrom, to).inflate(1.2, 2, 1.2),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && onLine(p.position(), lungeFrom, to, 1.1))) {
            p.hurt(damageSources().mobAttack(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2));
            p.setSecondsOnFire(4);
        }
        Vec3 land = to;
        if (!level.noCollision(this, getBoundingBox().move(land.subtract(position())))) land = lungeFrom.add(to.subtract(lungeFrom).scale(0.5));
        teleportTo(land.x, getY(), land.z);
        level.sendParticles(HandFx.CRIMSON, getX(), getY() + 1, getZ(), 18, 0.4, 0.8, 0.4, 0.04);
    }

    /** Is {@code p} within {@code width} of the ground line from {@code a} to {@code b}? */
    static boolean onLine(Vec3 p, Vec3 a, Vec3 b, double width) {
        Vec3 ab = b.subtract(a).multiply(1, 0, 1), ap = p.subtract(a).multiply(1, 0, 1);
        double len = ab.lengthSqr();
        double k = len < 1e-6 ? 0 : Math.max(0, Math.min(1, ap.dot(ab) / len));
        return ap.subtract(ab.scale(k)).length() <= width;
    }
}
