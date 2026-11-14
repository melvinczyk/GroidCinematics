/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.Hits;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ChargeAttack
extends SkarrnAttack {
    private static final double TOP_SPEED = 0.75;
    private static final float STEER = 1.2f;
    private Stage stage;
    private int age;
    private float yaw;
    private double speed;
    private double travelled;
    private double runLength;
    private int sinceHit = -1;
    private final Set<Integer> hit = new HashSet<Integer>();

    public ChargeAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "charge";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist > 7.0 && dist < 28.0 && this.mob.onGround() && this.mob.hasLineOfSight((Entity)target);
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return dist > 12.0 ? 3.0f : 1.0f;
    }

    @Override
    public void start(LivingEntity target) {
        this.stage = Stage.WINDUP;
        this.age = 0;
        this.hit.clear();
        this.sinceHit = -1;
        this.yaw = this.mob.getYRot();
        this.mob.startAction(SkarrnAction.CHARGE_WINDUP, 0);
        this.mob.playSound(SkarrnSounds.GROAN.get(), 2.5f, 0.9f);
    }

    @Override
    public boolean tick(LivingEntity target) {
        ++this.age;
        switch (this.stage) {
            case WINDUP: {
                if (this.age < 28) {
                    this.yaw = Mth.approachDegrees((float)this.yaw, (float)this.yawTo(target.position()), (float)5.0f);
                    this.face(this.yaw);
                }
                this.mob.getLookControl().setLookAt((Entity)target, 10.0f, 30.0f);
                if (this.mob.action() == SkarrnAction.CHARGE_WINDUP) break;
                Vec3 aim = target.position().add(target.getDeltaMovement().multiply(6.0, 0.0, 6.0));
                float want = this.yawTo(aim);
                this.yaw = Mth.approachDegrees((float)this.yaw, (float)want, (float)12.0f);
                this.runLength = Mth.clamp((double)(Math.sqrt(this.mob.distanceToSqr(aim)) + 7.0), (double)14.0, (double)32.0);
                this.travelled = 0.0;
                this.speed = 0.2;
                this.stage = Stage.RUN;
                this.age = 0;
                this.mob.setGait(2);
                this.mob.startAction(SkarrnAction.CHARGE, 200);
                break;
            }
            case RUN: {
                this.speed = Math.min(0.75, this.speed + 0.07);
                Vec3 dir = ChargeAttack.dir(this.yaw);
                Vec3 to = target.position().subtract(this.mob.position());
                if (this.sinceHit < 0 && to.horizontalDistance() > 3.0 && to.normalize().dot(dir) > 0.5) {
                    this.yaw = Mth.approachDegrees((float)this.yaw, (float)this.yawTo(target.position()), (float)1.2f);
                }
                dir = ChargeAttack.dir(this.yaw);
                this.face(this.yaw);
                this.mob.setDeltaMovement(dir.x * this.speed, this.mob.getDeltaMovement().y, dir.z * this.speed);
                this.travelled += this.speed;
                this.hitAhead(dir);
                if (this.sinceHit >= 0) {
                    ++this.sinceHit;
                }
                if (this.mob.horizontalCollision && this.speed > 0.35 && this.age > 3 && this.mob.blockedHard(dir)) {
                    this.stun(dir);
                    break;
                }
                if (!(this.travelled > this.runLength) && this.sinceHit <= 6 && this.age <= 90) break;
                this.stage = Stage.STOP;
                this.mob.startAction(SkarrnAction.CHARGE_STOP, 0);
                break;
            }
            case STOP: {
                this.speed *= 0.8;
                Vec3 dir = ChargeAttack.dir(this.yaw);
                this.mob.setDeltaMovement(dir.x * this.speed, this.mob.getDeltaMovement().y, dir.z * this.speed);
                if (this.speed > 0.15) {
                    this.hitAhead(dir);
                }
                if (this.mob.action() == SkarrnAction.CHARGE_STOP) break;
                return this.finish(90);
            }
            case STUN: {
                this.mob.setDeltaMovement(0.0, this.mob.getDeltaMovement().y, 0.0);
                if (this.mob.action() == SkarrnAction.STAGGER) break;
                return this.finish(160);
            }
        }
        return true;
    }

    private boolean finish(int cooldown) {
        this.mob.setGait(0);
        this.setCooldown(cooldown + this.mob.getRandom().nextInt(60));
        return false;
    }

    @Override
    public void abort() {
        this.mob.setGait(0);
        if (this.mob.action().combat()) {
            this.mob.startAction(SkarrnAction.NONE, 0);
        }
        this.setCooldown(60);
    }

    private void hitAhead(Vec3 dir) {
        Vec3 c = this.mob.position().add(dir.scale(2.4)).add(0.0, 1.4, 0.0);
        AABB box = new AABB(c, c).inflate(1.6, 1.4, 1.6);
        for (LivingEntity e2 : this.mob.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this.mob && e.isAlive())) {
            if (!this.hit.add(e2.getId())) continue;
            float dmg = 14.5f * (float)Math.min(1.0, this.speed / 0.75 + 0.3);
            Hits.apply(e2, this.mob.damageSources().mobAttack((LivingEntity)this.mob), dmg, dir.scale(1.6), 0.55, true);
            if (this.sinceHit < 0) {
                this.sinceHit = 0;
            }
            this.mob.level().playSound(null, e2.getX(), e2.getY(), e2.getZ(), SkarrnSounds.STOMP.get(), SoundSource.HOSTILE, 2.0f, 1.1f);
        }
    }

    private void stun(Vec3 dir) {
        this.stage = Stage.STUN;
        this.mob.setGait(0);
        this.mob.setDeltaMovement(-dir.x * 0.25, 0.1, -dir.z * 0.25);
        this.mob.startAction(SkarrnAction.STAGGER, 0);
        Level level = this.mob.level();
        if (level instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            Vec3 at = this.mob.position().add(dir.scale(2.3)).add(0.0, 1.6, 0.0);
            BlockState block = this.mob.level().getBlockState(BlockPos.containing((Position)at));
            if (block.isAir()) {
                block = this.mob.level().getBlockState(BlockPos.containing((Position)at).below());
            }
            if (!block.isAir()) {
                sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, block), at.x, at.y, at.z, 60, 0.6, 0.8, 0.6, 0.3);
            }
            SkarrnFx.flash(sl, at, 2.0f, sl.random);
            this.mob.level().playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.6f, 0.6f);
            this.mob.level().playSound(null, at.x, at.y, at.z, SkarrnSounds.CRACKLE.get(), SoundSource.HOSTILE, 2.0f, 0.8f);
        }
    }

    private void face(float y) {
        this.mob.getNavigation().stop();
        this.mob.setYRot(y);
        this.mob.yBodyRot = y;
    }

    private static Vec3 dir(float yaw) {
        float r = yaw * ((float)Math.PI / 180);
        return new Vec3((double)(-Mth.sin((float)r)), 0.0, (double)Mth.cos((float)r));
    }

    private static enum Stage {
        WINDUP,
        RUN,
        STOP,
        STUN;

    }
}

