package com.groid.cinematics.geckolib.host;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Kept Archer: pale, hooded, a greatbow of bone strung with cold light. It keeps its distance (10 to 20 blocks, backing off if
 * you close) and looses soul-arrows that wither. Its real weapon is the <b>volley</b>: on the Drummer's call (or every so often on
 * its own) every archer of the host aims at the sky together, the ground under you is marked with soul fire, and a breath later the
 * arrows come down there ({@link Telegraphs#volley}). Read the ground and move.
 */
public class KeptArcher extends KeptMob {
    public static final int LOOSE_AT = 22, VOLLEY_AT = 30;
    private int looseAt = -1, volleyAt = -1, nextShot, nextVolley;

    public KeptArcher(EntityType<? extends Monster> type, Level level) {
        super(type, level, "kept_archer");
        nextVolley = 200 + random.nextInt(200);
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(40, 4, 6, 0.27);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Shoot());
    }

    @Override
    protected String[] moves() {
        return new String[]{"draw", "volley"};
    }

    /** Called by a Drummer's call: all of them at once. */
    public void volleyNow() {
        if (getTarget() == null || busy() || isRising()) return;
        volleyAt = tickCount + VOLLEY_AT;
        nextVolley = tickCount + 260 + random.nextInt(120);
        play("volley", 44);
        sound(SoundEvents.CROSSBOW_LOADING_MIDDLE, 1F, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        LivingEntity t = getTarget();
        if (looseAt >= 0 && tickCount >= looseAt) {
            looseAt = -1;
            if (t != null && t.isAlive()) shoot(t);
        }
        if (volleyAt >= 0 && tickCount >= volleyAt) {
            volleyAt = -1;
            if (t != null && t.isAlive()) {
                Telegraphs.volley(server(), this, t, 2, 8);
                for (int i = 0; i < 12; i++)                // the volley goes up: a streak of cold light into the sky
                    server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getEyeY() + i * 1.2, getZ(), 2, 0.15, 0.3, 0.15, 0.01);
                sound(SoundEvents.ARROW_SHOOT, 1.4F, 0.5F);
            }
        }
    }

    private void shoot(LivingEntity t) {
        Arrow a = new Arrow(level(), this);
        double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dy = t.getY(0.35) - a.getY();
        a.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.18, dz, 2.0F, 4 - level().getDifficulty().getId());
        a.setBaseDamage(4.5);
        a.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
        a.pickup = AbstractArrow.Pickup.DISALLOWED;
        a.getPersistentData().putBoolean("GroidKeptArrow", true);
        level().addFreshEntity(a);
        sound(SoundEvents.SKELETON_SHOOT, 1.1F, 0.6F);
        server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getEyeY(), getZ(), 3, 0.1, 0.1, 0.1, 0.02);
    }

    private final class Shoot extends Goal {
        private int repath;

        Shoot() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            if (busy()) {
                getNavigation().stop();
                yBodyRot = yHeadRot;
                return;
            }
            double d = distanceTo(t);
            boolean sees = hasLineOfSight(t);
            if (--repath <= 0) {
                repath = 12;
                if (d < 9) {
                    Vec3 away = DefaultRandomPos.getPosAway(KeptArcher.this, 10, 4, t.position());
                    if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.2);
                } else if (d > 20 || !sees) getNavigation().moveTo(t, 1.0);
                else getNavigation().stop();
            }
            if (tickCount >= nextVolley && d < 30) {
                volleyNow();
                return;
            }
            if (sees && d < 26 && tickCount >= nextShot) {
                looseAt = tickCount + LOOSE_AT;
                nextShot = tickCount + 44 + random.nextInt(20);
                play("draw", 30);
            }
        }
    }
}
