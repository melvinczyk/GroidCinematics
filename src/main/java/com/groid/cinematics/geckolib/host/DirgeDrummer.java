package com.groid.cinematics.geckolib.host;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.EnumSet;

/**
 * The Dirge Drummer: "the drums will be beaten at dusk and the column will walk until it finds a village" (Helvar's Edict on the Undead
 * Army). A knight of his castle grown huge, a war-drum of stretched hide on his belly. You hear the host before you see it: he drums as
 * it marches. In a fight his drum is its heartbeat:
 * <ul>
 * <li>every {@link #BEAT_EVERY} ticks a great <b>beat</b>: every one of the kept within {@link #REACH} quickens and strikes harder for a
 * while; you, if you stand at his drum, are thrown back;</li>
 * <li>now and then the <b>war-beat</b>: faster and faster for six seconds, the host frenzied, and at its end every archer looses its
 * volley at once;</li>
 * <li>kill him and <b>the drums stop</b>: the host falters (slowed and weakened) for fifteen seconds.</li>
 * </ul>
 */
public class DirgeDrummer extends KeptMob {
    public static final int BEAT_AT = 10, BEAT_EVERY = 70, WAR_LENGTH = 120, REACH = 26, SLAM_AT = 12;
    private static final EntityDataAccessor<Boolean> WAR = SynchedEntityData.defineId(DirgeDrummer.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation WAR_LOOP = loop("dirge_drummer", "warbeat");
    private int beatAt = -1, slamAt = -1, nextBeat = 60, nextWar = 400, warUntil;

    public DirgeDrummer(EntityType<? extends Monster> type, Level level) {
        super(type, level, "dirge_drummer");
        xpReward = 60;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(200, 14, 12, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_KNOCKBACK, 2.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(WAR, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Drum());
    }

    @Override
    protected String[] moves() {
        return new String[]{"beat", "attack"};
    }

    @Nullable
    @Override
    protected RawAnimation holdLoop() {
        return entityData.get(WAR) ? WAR_LOOP : null;
    }

    private java.util.List<Mob> host() {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(REACH, 6, REACH), m -> m != this && m.isAlive() && isAlliedTo(m));
    }

    private void pulse(int amp, int ticks, float volume) {
        for (Mob m : host()) {
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, amp, true, false));
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks, amp, true, false));
        }
        level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.get(), SoundSource.HOSTILE, volume, 0.5F);
        level().playSound(null, blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, volume * 0.8F, 0.6F);
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * 2.5, getY() + 0.2, getZ() + Math.sin(a) * 2.5, 1, Math.cos(a) * 0.3, 0, Math.sin(a) * 0.3, 0.2);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        // it drums as it marches: you hear the host coming
        if (getTarget() == null && walkAnimation.isMoving() && tickCount % 10 == 0)
            level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.get(), SoundSource.HOSTILE, 4F, tickCount % 20 == 0 ? 0.5F : 0.6F);
        if (beatAt >= 0 && tickCount >= beatAt) {
            beatAt = -1;
            pulse(0, 90, 6F);
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.5, 2, 4.5), v -> !isAlliedTo(v) && v != this)) {
                Vec3 away = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                v.push(away.x * 1.1, 0.3, away.z * 1.1);
                v.hurtMarked = true;
            }
        }
        if (entityData.get(WAR)) {
            if (tickCount % 10 == 0) pulse(1, 30, 5F);
            if (tickCount >= warUntil) {
                entityData.set(WAR, false);
                for (KeptArcher a : level().getEntitiesOfClass(KeptArcher.class, getBoundingBox().inflate(40, 8, 40))) a.volleyNow();
                level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.get(), SoundSource.HOSTILE, 8F, 0.4F);
            }
        }
        if (slamAt >= 0 && tickCount >= slamAt) {
            slamAt = -1;
            for (LivingEntity v : inArc(3.4, 60, yBodyRot)) {
                doHurtTarget(v);
                v.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
            }
            level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.get(), SoundSource.HOSTILE, 4F, 0.4F);
        }
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level().isClientSide()) return;
        for (Mob m : host()) {                     // the drums stop: the host falters
            m.removeEffect(MobEffects.MOVEMENT_SPEED);
            m.removeEffect(MobEffects.DAMAGE_BOOST);
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 0));
            m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 0));
        }
        for (ServerPlayer p : server().players())
            if (p.distanceToSqr(this) < 64 * 64)
                p.displayClientMessage(Component.literal("The drums stop. The host falters.").withStyle(net.minecraft.ChatFormatting.DARK_AQUA, net.minecraft.ChatFormatting.ITALIC), true);
    }

    private final class Drum extends Goal {
        Drum() {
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
            if (busy() || entityData.get(WAR)) {
                getNavigation().stop();
                return;
            }
            double d = distanceTo(t);
            if (d < 3.2 && hasLineOfSight(t)) {
                slamAt = tickCount + SLAM_AT;
                yBodyRot = yHeadRot;
                play("attack", 26);
                return;
            }
            if (tickCount >= nextWar) {
                nextWar = tickCount + 520 + random.nextInt(200);
                warUntil = tickCount + WAR_LENGTH;
                entityData.set(WAR, true);
                return;
            }
            if (tickCount >= nextBeat) {
                nextBeat = tickCount + BEAT_EVERY;
                beatAt = tickCount + BEAT_AT;
                play("beat", 20);
                return;
            }
            // it keeps behind the line: close enough to be heard, never at the front
            if (tickCount % 12 == 0) {
                if (d > 14) getNavigation().moveTo(t, 0.9);
                else if (d < 7) {
                    var away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(DirgeDrummer.this, 8, 3, t.position());
                    if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.0);
                } else getNavigation().stop();
            }
        }
    }
}
