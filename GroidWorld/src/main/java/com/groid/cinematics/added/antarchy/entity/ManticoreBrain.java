package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Manticore's mind (docs/ANTARCHY_OVERHAUL.md). Moves: its bite and sting (its own), Quill volley (the scorpion tail whips over its head
 * twice and throws a fan of five spines each time, at where the target is going; they stick in what they hit) and Pounce (a wing-beat leap onto
 * the target that bears it down). Close it bites and stings; at range it throws; a target that keeps away gets the pounce.
 */
final class ManticoreBrain {
    static final int NONE = 0, VOLLEY = 1, POUNCE = 2;

    private final ManticoreEntity m;
    final TargetRead read;
    final Mind mind;
    private @Nullable String forced;
    private int move = NONE, ticks;
    private boolean landed;

    private static final class Quill {
        final AntarchyProp prop;
        Vec3 pos;
        final Vec3 vel;
        int life = 0;
        boolean stuck;

        Quill(AntarchyProp prop, Vec3 pos, Vec3 vel) {
            this.prop = prop;
            this.pos = pos;
            this.vel = vel;
        }
    }

    private final List<Quill> quills = new ArrayList<>();

    ManticoreBrain(ManticoreEntity manticore) {
        this.m = manticore;
        this.read = new TargetRead(manticore);
        this.mind = new Mind(manticore.getRandom(), 1.2);
        mind.runs(2, 4);
        mind.add("bite", r -> m.brainCanBite(r.target()) ? 4 : 0, r -> m.brainBite(r.target())).cooldown(14);
        mind.add("sting", r -> m.brainCanSting(r.target()) ? 3 + (r.shielding() ? 3 : 0) : 0, r -> m.brainSting(r.target())).cooldown(40);
        mind.add("quill_volley", r -> r.target() != null && r.distance() >= 5 && r.distance() <= 20 && m.hasLineOfSight(r.target())
                ? 2 + (r.ranged() ? 3 : 0) + (r.aloft() ? 3 : 0) + (r.covered() ? 0 : 1) : 0, r -> startVolley()).cooldown(110);
        mind.add("pounce", r -> r.target() != null && m.onGround() && r.distance() >= 4 && r.distance() <= 11 && !r.aloft() && m.hasLineOfSight(r.target())
                ? 3 + (r.fleeing() ? 3 : 0) : 0, r -> startPounce(r.target())).cooldown(90).then("bite", 0.6);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (m.level() instanceof ServerLevel level) tickQuills(level);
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
            case VOLLEY -> tickVolley(level, t);
            case POUNCE -> tickPounce(level, t);
            default -> cancel();
        }
    }

    void cancel() {
        move = NONE;
        ticks = 0;
    }

    // ---- Quill volley

    private void startVolley() {
        move = VOLLEY;
        ticks = 0;
        m.brainClip("volley");
    }

    private void tickVolley(ServerLevel level, @Nullable LivingEntity t) {
        m.getNavigation().stop();
        if (t != null) m.getLookControl().setLookAt(t, 30, 30);
        if ((ticks == 7 || ticks == 16) && t != null) {
            Vec3 tail = m.position().add(0, m.getBbHeight() + 0.6, 0);
            Vec3 aim = read.aim(tail, 10, 1.2).add(0, t.getBbHeight() * 0.5, 0);
            Vec3 dir = aim.subtract(tail).normalize();
            for (int i = -2; i <= 2; i++) {
                Vec3 d = dir.yRot((float) Math.toRadians(i * 9)).add(0, 0.04 * Math.abs(i), 0).normalize().scale(1.3);
                float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
                float pitch = (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
                AntarchyProp p = AntarchyProp.spawn(level, "manticore_quill", tail, yaw, pitch, 1.0F, 160, m).fade(20);
                quills.add(new Quill(p, tail, d));
            }
            level.playSound(null, tail.x, tail.y, tail.z, SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.2F, 0.6F);
        }
        if (ticks >= 22) {
            cancel();
            mind.recover(6);
        }
    }

    private void tickQuills(ServerLevel level) {
        quills.removeIf(q -> {
            if (q.prop.isRemoved()) return true;
            if (q.stuck) return false;
            if (++q.life > 40) {
                q.prop.discard();
                return true;
            }
            Vec3 next = q.pos.add(q.vel.add(0, -0.02 * q.life, 0));
            BlockHitResult hit = level.clip(new ClipContext(q.pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, q.prop));
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(q.pos, next).inflate(0.4), m::brainFoe)) {
                if (v.getBoundingBox().inflate(0.3).clip(q.pos, next).isPresent()) {
                    v.hurt(m.brainDamage(), m.brainAttackDamage() * 0.35F);
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
                    level.sendParticles(ParticleTypes.CRIT, v.getX(), v.getY(0.6), v.getZ(), 4, 0.2, 0.2, 0.2, 0.1);
                    q.prop.discard();
                    return true;
                }
            }
            if (hit.getType() == HitResult.Type.BLOCK) {
                // stuck where it hit, shivering
                q.pos = hit.getLocation().subtract(q.vel.normalize().scale(0.3));
                q.prop.setPos(q.pos.x, q.pos.y, q.pos.z);
                q.prop.play("wobble").life(q.prop.tickCount + 100);
                q.stuck = true;
                level.playSound(null, q.pos.x, q.pos.y, q.pos.z, SoundEvents.ARROW_HIT, SoundSource.HOSTILE, 0.6F, 1.2F);
                return false;
            }
            q.pos = next;
            q.prop.setPos(next.x, next.y, next.z);
            return false;
        });
    }

    // ---- Pounce

    private void startPounce(@Nullable LivingEntity t) {
        if (t == null) return;
        move = POUNCE;
        ticks = 0;
        landed = false;
        read.tell(m.position());
        m.brainClip("pounce");
    }

    private void tickPounce(ServerLevel level, @Nullable LivingEntity t) {
        if (ticks < 7) {
            m.getNavigation().stop();
            if (t != null) m.getLookControl().setLookAt(t, 30, 30);
            return;
        }
        if (ticks == 7 && t != null) {
            Vec3 aim = read.aim(m.position(), 8, 1.0);
            Vec3 d = aim.subtract(m.position());
            double h = d.horizontalDistance();
            m.setDeltaMovement(d.x / h * Math.min(1.4, h * 0.14), 0.55, d.z / h * Math.min(1.4, h * 0.14));
            m.hasImpulse = true;
            level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 0.8F, 1.4F);
        }
        if (!landed && t != null && ticks > 8 && m.getBoundingBox().inflate(0.6).intersects(t.getBoundingBox())) {
            landed = true;
            read.resolve();
            if (t.hurt(m.brainDamage(), m.brainAttackDamage() * 1.1F)) {
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
                Vec3 push = t.position().subtract(m.position()).multiply(1, 0, 1).normalize().scale(0.5);
                t.setDeltaMovement(push.x, -0.2, push.z);
                t.hurtMarked = true;
            }
        }
        if (ticks > 10 && m.onGround() || ticks > 30) {
            if (!landed) read.resolve();
            cancel();
            mind.recover(landed ? 6 : 16);
        }
    }
}
