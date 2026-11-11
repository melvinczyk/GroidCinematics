package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Springbug's mind (docs/ANTARCHY_OVERHAUL.md: a leaping ambusher). Its swing, pounce and ceiling drop stay its own; the brain adds
 * Ricochet (two hops off to either side of the target, never the same line twice, and the pounce from the third: you cannot read where it comes
 * from), Stomp (close in, the front legs rear and come down: the ground shakes them off their feet) and Haul (from the ceiling it reaches down,
 * takes the target up against its body and lets it fall; hit it hard and it lets go early).
 */
final class SpringbugBrain {
    static final int NONE = 0, RICOCHET = 1, STOMP = 2, HAUL = 3;

    private final SpringbugEntity b;
    final TargetRead read;
    final Mind mind;
    private @Nullable String forced;
    private int move = NONE, ticks, hops, heldId = -1;
    private float heldHurt;
    private int side = 1;

    SpringbugBrain(SpringbugEntity bug) {
        this.b = bug;
        this.read = new TargetRead(bug);
        this.mind = new Mind(bug.getRandom(), 1.3);
        mind.runs(2, 3);
        mind.add("ricochet", r -> b.brainOnGround() && r.target() != null && r.distance() >= 5 && r.distance() <= 14 && b.hasLineOfSight(r.target())
                ? 3 + (r.habit() != TargetRead.Dodge.STILL ? 3 : 0) + (r.ranged() ? 2 : 0) : 0, r -> startRicochet()).cooldown(140);
        mind.add("stomp", r -> b.brainOnGround() && r.target() != null && r.edge() <= 3.5 && !r.aloft() ? 3 + (r.shielding() ? 3 : 0) : 0, r -> startStomp())
                .cooldown(70);
        mind.add("haul", r -> canHaul(r) ? 6 : 0, r -> startHaul(r.target())).cooldown(240);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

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
        if (!mind.names().contains(name) || b.getTarget() == null) return false;
        cancel();
        forced = name;
        return act(b.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (move == HAUL && heldId >= 0 && (heldHurt += dealt) >= b.getMaxHealth() * 0.08F) {
            b.brainDropFromCeiling();
            cancel();
            mind.recover(30);
        }
    }

    void tickMove(@Nullable LivingEntity t) {
        if (!(b.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case RICOCHET -> tickRicochet(level, t);
            case STOMP -> tickStomp(level, t);
            case HAUL -> tickHaul(level, t);
            default -> cancel();
        }
    }

    void cancel() {
        move = NONE;
        ticks = 0;
        heldId = -1;
    }

    // ---- Ricochet

    private void startRicochet() {
        move = RICOCHET;
        ticks = 0;
        hops = 0;
        side = b.getRandom().nextBoolean() ? 1 : -1;
        read.tell(b.position());
    }

    private void tickRicochet(ServerLevel level, @Nullable LivingEntity t) {
        if (t == null || !t.isAlive()) {
            cancel();
            return;
        }
        boolean ready = hops == 0 ? ticks >= 2 : (b.onGround() && ticks >= 6) || ticks >= 18;
        if (!ready) return;
        if (hops >= 2) {
            read.resolve();
            cancel();
            b.brainPounce(t);              // the third: at it
            return;
        }
        // a hop off to one side of the target, then the other: never the same line
        Vec3 to = t.position().subtract(b.position()).multiply(1, 0, 1);
        double d = to.length();
        Vec3 f = d > 1e-3 ? to.scale(1 / d) : new Vec3(0, 0, 1);
        Vec3 r = new Vec3(-f.z, 0, f.x).scale(side);
        Vec3 land = b.position().add(f.scale(Math.min(d * 0.45, 5))).add(r.scale(4.5));
        Vec3 jump = land.subtract(b.position()).multiply(0.16, 0, 0.16).add(0, 0.62, 0);
        b.setDeltaMovement(jump);
        b.hasImpulse = true;
        b.brainHopAnim();
        BlockState under = level.getBlockState(b.blockPosition().below());
        if (!under.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), b.getX(), b.getY(), b.getZ(), 8, 0.6, 0.1, 0.6, 0.1);
        side = -side;
        hops++;
        ticks = 0;
    }

    // ---- Stomp

    private void startStomp() {
        move = STOMP;
        ticks = 0;
        b.brainClip("stomp");
    }

    private void tickStomp(ServerLevel level, @Nullable LivingEntity t) {
        b.getNavigation().stop();
        if (ticks == 8) {
            Vec3 at = b.position().add(Vec3.directionFromRotation(0, b.getYRot()).scale(1.5));
            BlockState under = level.getBlockState(BlockPos.containing(at).below());
            if (!under.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), at.x, at.y + 0.1, at.z, 40, 2.0, 0.1, 2.0, 0.15);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 1.8F, 0.6F);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(3.5, 1, 3.5), b::brainFoe)) {
                if (!v.onGround()) continue;               // jump it
                if (v.hurt(b.brainDamage(), b.brainAttackDamage() * 0.8F)) {
                    v.setDeltaMovement(v.getDeltaMovement().add(0, 0.55, 0));
                    v.hurtMarked = true;
                }
            }
        }
        if (ticks >= 18) {
            cancel();
            mind.recover(8);
        }
    }

    // ---- Haul

    private boolean canHaul(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || !b.brainClinging()) return false;
        double below = b.getY() - t.getY();
        return below > 1.5 && below <= 9 && b.position().subtract(t.position()).horizontalDistance() <= 3.0 && !t.isPassenger();
    }

    private void startHaul(@Nullable LivingEntity t) {
        if (t == null) return;
        move = HAUL;
        ticks = 0;
        heldId = -1;
        heldHurt = 0;
        b.brainClip("haul");
    }

    private void tickHaul(ServerLevel level, @Nullable LivingEntity t) {
        if (ticks == 6 && t != null && b.position().subtract(t.position()).horizontalDistance() <= 3.0) {
            heldId = t.getId();
            level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.6F, 0.5F);
        }
        if (heldId >= 0 && level.getEntity(heldId) instanceof LivingEntity v && v.isAlive()) {
            Vec3 under = b.position().subtract(0, v.getBbHeight() + 0.3, 0);
            v.setDeltaMovement(under.subtract(v.position()).scale(0.3));
            v.hurtMarked = true;
            if (ticks == 30) v.hurt(b.brainDamage(), b.brainAttackDamage() * 0.5F);
            if (ticks >= 40) {
                // it lets go
                v.setDeltaMovement(0, -0.3, 0);
                v.hurtMarked = true;
                heldId = -1;
            }
        } else if (ticks == 7) {
            cancel();                       // nothing below: it stays hidden
            return;
        }
        if (ticks >= 44) {
            cancel();
            mind.recover(20);
        }
    }
}
