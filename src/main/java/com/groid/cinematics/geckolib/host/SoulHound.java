package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.Hounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

/**
 * The Soul Hound: a skeleton of a great hound under a rag of mane, soul-fire in its sockets, loosed by Helvar's riders to run a player down, and
 * by the Fetching (a night of hounds) in their dozens. Quick, brittle and relentless:
 * <ul>
 * <li><b>The run</b>: it closes at a gallop and never loses its prey (it is told whom to hunt, or the nearest player: {@link Hounds#FOR}).</li>
 * <li><b>The pounce</b> (3.5 to 9 blocks, a clear line): it coils, the jaw opens, and it leaps the gap; if it lands on you it bites at once.
 * Move aside while it is in the air.</li>
 * <li><b>The bite</b>: a cold bite that slows. Kill it before it has you pinned: it dies in a rush of souls.</li>
 * </ul>
 * Not one of the host (no ledger line, no heat, no tithe: {@link HostEntities.Ephemeral}).
 */
public class SoulHound extends KeptMob implements HostEntities.Ephemeral {
    public static final int BITE_WIND = 6, POUNCE_WIND = 8;
    private int biteAt = -1, pounceAt = -1, nextBite, nextPounce = 30, nextHowl = 200;
    private Vec3 pounceDir = Vec3.ZERO;
    private boolean airborne;
    /** Blocks per second it is actually covering (both sides): the gait is played at this pace so its feet do not skate. */
    private double pace;
    private boolean galloping;
    private static final double TROT_PACE = 4.2, GALLOP_PACE = 13.5;

    public SoulHound(EntityType<? extends Monster> type, Level level) {
        super(type, level, "soul_hound");
        xpReward = 4;
        setMaxUpStep(1.1F);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 2).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.37).add(Attributes.FOLLOW_RANGE, 96).add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack", "pounce", "howl"};
    }

    @Override
    protected boolean running() {
        return galloping;
    }

    @Override
    protected double moveAnimSpeed() {
        return Math.min(2.2, Math.max(0.5, pace / (galloping ? GALLOP_PACE : TROT_PACE)));
    }

    @Override
    protected int deathTicks() {
        return 18;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Hunt());
        targetSelector.addGoal(1, new HurtByTargetGoal(this, KeptMob.class, SoulHound.class));
    }

    // ------------------------------------------------------------------ the hunt

    @Override
    public void tick() {
        super.tick();
        pace += (Math.hypot(getX() - xo, getZ() - zo) * 20 - pace) * 0.3;
        if (galloping ? pace < 7 : pace > 9) galloping = !galloping;
        if (level().isClientSide() || isDeadOrDying() || !(level() instanceof ServerLevel l)) return;
        long now = l.getGameTime();
        var tag = getPersistentData();
        if (tag.contains(Hounds.UNTIL) && now >= tag.getLong(Hounds.UNTIL)) {                // a scent-hound's time is up
            l.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 24, 0.5, 0.6, 0.5, 0.06);
            discard();
            return;
        }
        if (tickCount % 10 == 0) {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || (t instanceof Player p && (p.isSpectator() || p.isCreative()))) setTarget(prey(l));
        }
        if (nextHowl < tickCount && !busy() && getTarget() != null && distanceTo(getTarget()) > 24 && random.nextInt(40) == 0) {
            nextHowl = tickCount + 20 * 25;
            play("howl", 40);
            sound(SoundEvents.WOLF_GROWL, 2.2F, 0.35F);
            sound(SoundEvents.SOUL_ESCAPE, 1.4F, 0.6F);
        }
    }

    /** Whom it hunts: the one it was sent for, else the nearest player within its scent. */
    private LivingEntity prey(ServerLevel l) {
        String id = getPersistentData().getString(Hounds.FOR);
        if (!id.isEmpty()) {
            try {
                Player p = l.getPlayerByUUID(UUID.fromString(id));
                if (p != null && p.isAlive() && !p.isSpectator() && !p.isCreative()) return p;
            } catch (IllegalArgumentException ignored) {
            }
        }
        Player near = l.getNearestPlayer(this, 96);
        return near != null && !near.isSpectator() && !near.isCreative() ? near : null;
    }

    private final class Hunt extends Goal {
        Hunt() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive() && !isRising();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void stop() {
            biteAt = pounceAt = -1;
            airborne = false;
            getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            int now = tickCount;
            double d = distanceTo(t);
            getLookControl().setLookAt(t, 40F, 40F);
            if (pounceAt >= 0) {                                                                // coiled
                getNavigation().stop();
                lookAtYaw(t);
                if (now >= pounceAt) leap(t);
                return;
            }
            if (airborne) {                                                                     // in the air: on you, or down
                if (distanceTo(t) < 2.2 || (onGround() && now > nextPounce - 40)) {
                    airborne = false;
                    if (distanceTo(t) < 2.6) bite(t, 1.5F);
                }
                return;
            }
            if (biteAt >= 0) {
                getNavigation().stop();
                if (now >= biteAt) {
                    biteAt = -1;
                    if (distanceTo(t) < 3.0) bite(t, 1F);
                }
                return;
            }
            if (d < 2.3 && now >= nextBite) {
                biteAt = now + BITE_WIND;
                nextBite = now + 20;
                play("attack", 14);
                return;
            }
            if (d > 3.5 && d < 9 && onGround() && now >= nextPounce && hasLineOfSight(t) && random.nextInt(3) == 0) {
                pounceAt = now + POUNCE_WIND;
                nextPounce = now + 60 + random.nextInt(40);
                play("pounce", 30);
                sound(SoundEvents.WOLF_GROWL, 1.6F, 0.4F);
                return;
            }
            if (now % 4 == 0 && d > 1.6) getNavigation().moveTo(t, 1.3);
        }

        private void lookAtYaw(LivingEntity t) {
            double dx = t.getX() - getX(), dz = t.getZ() - getZ();
            float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90);
            setYRot(yaw);
            yBodyRot = yaw;
            yHeadRot = yaw;
        }
    }

    private void leap(LivingEntity t) {
        pounceAt = -1;
        Vec3 to = t.position().subtract(position()).multiply(1, 0, 1);
        pounceDir = to.lengthSqr() < 1.0E-4 ? Vec3.ZERO : to.normalize();
        double speed = Math.min(1.15, 0.45 + Math.sqrt(to.lengthSqr()) * 0.1);
        setDeltaMovement(pounceDir.x * speed, 0.46, pounceDir.z * speed);
        hasImpulse = true;
        airborne = true;
        sound(SoundEvents.WOLF_GROWL, 1.8F, 0.55F);
    }

    private void bite(LivingEntity t, float mult) {
        if (!(level() instanceof ServerLevel l)) return;
        float dmg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * mult;
        if (t.hurt(damageSources().mobAttack(this), dmg)) {
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
            l.sendParticles(ParticleTypes.SOUL, t.getX(), t.getY() + 1, t.getZ(), 6, 0.3, 0.4, 0.3, 0.04);
            sound(SoundEvents.SKELETON_HURT, 1.1F, 0.5F);
        }
    }

    // ------------------------------------------------------------------ what it is

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level() instanceof ServerLevel l)
            l.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 30, 0.5, 0.6, 0.5, 0.1);
    }

    @Override
    protected void dropAllDeathLoot(DamageSource src) {}

    @Override
    protected void clientFx() {
        if (isDeadOrDying()) return;
        if (random.nextInt(6) == 0) level().addParticle(ParticleTypes.SOUL, getRandomX(0.6), getY() + getBbHeight() * (0.3 + random.nextDouble() * 0.7), getRandomZ(0.6), 0, 0.04, 0);
        if (random.nextInt(4) == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.4), getY() + getBbHeight() * 0.9, getRandomZ(0.4), 0, 0.02, 0);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.SKELETON_STEP, 0.6F, 0.7F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.45F + random.nextFloat() * 0.1F;
    }
}
