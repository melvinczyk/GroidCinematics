package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Mantis's mind (docs/ANTARCHY_OVERHAUL.md: a stalker). While its target watches it, it holds still; when the target looks away it
 * darts in. Moves: the strike (its own), Feint (half a strike: a dodge made for it is the wrong one, and the real strike follows), Catch (the
 * raptorial arms shoot out at full stretch, snap shut on the target and haul it in, into a strike) and the Display (it rears and flares an orchid of
 * eyespotted petals at whoever is looking at it: they are dazed, then struck). Temperament: patient, then very fast.
 */
final class MantisBrain {
    static final int NONE = 0, FEINT = 1, CATCH = 2, DISPLAY = 3;

    private final MantisEntity m;
    final TargetRead read;
    final Mind mind;
    private @Nullable String forced;
    private int move = NONE, ticks, heldId = -1;
    private float aimYaw = Float.NaN;
    private @Nullable AntarchyProp bloom;

    MantisBrain(MantisEntity mantis) {
        this.m = mantis;
        this.read = new TargetRead(mantis);
        this.mind = new Mind(mantis.getRandom(), 1.0);
        mind.runs(2, 3);
        mind.add("strike", r -> m.brainCanStrike(r.target()) ? 4 + (r.lookingAway() ? 3 : 0) : 0, r -> m.brainStrike(r.target())).cooldown(10);
        mind.add("feint", r -> r.target() != null && r.distance() <= 4.5 && m.hasLineOfSight(r.target()) ? 2 + (r.habit() != TargetRead.Dodge.STILL ? 4 : 0)
                + (r.shielding() ? 3 : 0) : 0, r -> startFeint()).cooldown(90).then("strike", 1.0);
        mind.add("catch", r -> canCatch(r) ? 2 + (r.fleeing() ? 3 : 0) + (r.ranged() ? 2 : 0) : 0, r -> startCatch(r.target())).cooldown(170).then("strike", 1.0);
        mind.add("display", r -> r.target() != null && r.distance() <= 8 && !r.lookingAway() && m.hasLineOfSight(r.target()) ? 2 + (r.shielding() ? 3 : 0) : 0,
                r -> startDisplay(r.target())).cooldown(320).then("strike", 1.0);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    /** Stalking: hold still while watched, dart in while not. Null when it should just close in. */
    @Nullable
    Boolean watched() {
        LivingEntity t = read.target();
        if (t == null || read.distance() < 4.5) return null;
        return !read.lookingAway();
    }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
    }

    boolean act(@Nullable LivingEntity target) {
        if (target == null || busy()) return false;
        String f = forced;
        forced = null;
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || m.getTarget() == null) return false;
        cancel();
        forced = name;
        return act(m.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
    }

    void tickMove(@Nullable LivingEntity t) {
        if (!(m.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case FEINT -> tickFeint(t);
            case CATCH -> tickCatch(level, t);
            case DISPLAY -> tickDisplay(level, t);
            default -> cancel();
        }
    }

    void cancel() {
        if (bloom != null && !bloom.isRemoved()) bloom.play("fold").life(bloom.tickCount + 8);
        bloom = null;
        move = NONE;
        ticks = 0;
        heldId = -1;
        aimYaw = Float.NaN;
    }

    // ---- Feint

    private void startFeint() {
        move = FEINT;
        ticks = 0;
        read.tell(m.position());
        m.brainClip("feint");
        m.playSound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.4F);
    }

    private void tickFeint(@Nullable LivingEntity t) {
        m.brainStop();
        if (t != null) m.brainFace(t.position(), 20);
        if (ticks >= 9) {
            read.resolve();
            cancel();                  // the strike is queued (then)
        }
    }

    // ---- Catch

    private boolean canCatch(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && r.distance() >= 3.5 && r.distance() <= 8.5 && !r.aloft() && m.hasLineOfSight(t) && !t.isPassenger() && t.getBbWidth() < 1.5;
    }

    private void startCatch(@Nullable LivingEntity t) {
        if (t == null) return;
        move = CATCH;
        ticks = 0;
        heldId = -1;
        Vec3 aim = read.aim(m.position(), 4, 1.0).subtract(m.position());
        aimYaw = (float) (Mth.atan2(aim.z, aim.x) * Mth.RAD_TO_DEG) - 90F;
        read.tell(m.position());
        m.brainClip("catch");
    }

    private void tickCatch(ServerLevel level, @Nullable LivingEntity t) {
        m.brainStop();
        if (ticks <= 3 && !Float.isNaN(aimYaw)) m.brainYaw(Mth.approachDegrees(m.getYRot(), aimYaw, 30));
        if (heldId < 0 && ticks >= 4 && ticks <= 7 && t != null) {
            // the claws' reach: a line out in front, 8 blocks, a block and a quarter wide
            Vec3 f = Vec3.directionFromRotation(0, m.getYRot());
            Vec3 to = t.position().subtract(m.position());
            double along = to.x * f.x + to.z * f.z, across = Math.abs(to.x * f.z - to.z * f.x);
            if (along > 0 && along <= 8.5 && across <= 1.25 + t.getBbWidth() / 2 && Math.abs(to.y) < 2.5) {
                heldId = t.getId();
                read.resolve();
                t.hurt(m.brainDamage(), m.brainAttackDamage() * 0.3F);
                level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.HOSTILE, 1.4F, 0.6F);
            } else if (ticks == 7) {
                read.resolve();
                cancel();
                mind.recover(16);
                return;
            }
        }
        if (heldId >= 0 && level.getEntity(heldId) instanceof LivingEntity v && ticks <= 15) {
            Vec3 in = m.position().add(Vec3.directionFromRotation(0, m.getYRot()).scale(1.6)).subtract(v.position());
            v.setDeltaMovement(in.scale(0.35).add(0, 0.05, 0));
            v.hurtMarked = true;
        }
        if (ticks >= 16) cancel();
    }

    // ---- Display

    private void startDisplay(@Nullable LivingEntity t) {
        if (t == null || !(m.level() instanceof ServerLevel level)) return;
        move = DISPLAY;
        ticks = 0;
        m.brainClip("display");
        Vec3 to = t.position().subtract(m.position());
        float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        bloom = AntarchyProp.spawn(level, "mantis_bloom", m.position(), yaw, 0, 1.25F, 40, m).play("open").fade(8);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.ALLAY_HURT, SoundSource.HOSTILE, 1.4F, 0.4F);
    }

    private void tickDisplay(ServerLevel level, @Nullable LivingEntity t) {
        m.brainStop();
        if (t != null) m.brainFace(t.position(), 20);
        if (bloom != null && !bloom.isRemoved()) bloom.setPos(m.getX(), m.getY(), m.getZ());
        if (ticks == 9 && t != null && !read.lookingAway() && t.distanceTo(m) <= 9) {
            // it caught their eye
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 50, 0));
            level.sendParticles(ParticleTypes.FLASH, t.getX(), t.getEyeY(), t.getZ(), 1, 0, 0, 0, 0);
        }
        if (ticks >= 24) cancel();
    }
}
