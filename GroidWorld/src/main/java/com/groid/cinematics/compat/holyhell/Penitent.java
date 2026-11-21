package com.groid.cinematics.compat.holyhell;

import com.dead_comedian.holyhell.entity.RevenantEntity;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * <b>The Penitent</b> (HolyHell's Revenant, gilded, its cross-blade in hand): the cult's knight. Two callings:
 * <ul>
 * <li><b>Kneeling</b> under a Veilkeeper ({@link #kneel}): HolyHell's own catatonic kneel, and while it kneels nothing touches it. A player within 14 wakes it; it rises
 *     with its blade and fights, and kneels again when no one is near. While it lives its Veilkeeper cannot be hurt.</li>
 * <li><b>Leading a raid</b> ({@link #march}) on a player's base: it walks there with Zealots and Offerings at its back; when it falls the rest sink.</li>
 * </ul>
 * Workings, each shown first: <b>Censure</b> (a gold fan before it, then the cut: thrown back) and <b>the Chain</b> (a gold line to whoever keeps away, then they are
 * hauled in). Every blow and working strikes through armour.
 */
public class Penitent extends RevenantEntity {
    private enum Work { NONE, CENSURE, CHAIN }

    @Nullable private BlockPos objective;
    private boolean kneeler;
    private Work work = Work.NONE;
    private int at, nextWork = 40, swingOff;
    @Nullable private LivingEntity chained;
    private Vec3 facing = Vec3.ZERO;

    public Penitent(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 60;
    }

    public static AttributeSupplier.Builder attributes() {
        return OccultMob.stats(900, 22, 28, 0.3).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 40);
    }

    public void kneel() {
        kneeler = true;
        setArmed(false);
    }

    public void march(BlockPos at) {
        objective = at;
        setArmed(true);
    }

    public boolean leads() {
        return objective != null;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return work == Work.NONE && !isCatatonic() && super.canUse();
            }
        });
        targetSelector.addGoal(1, new HurtByTargetGoal(this, OccultMob.class) {
            @Override
            public boolean canUse() {
                return !isCatatonic() && super.canUse();
            }
        });
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return OccultMob.isHand(other) || super.isAlliedTo(other);
    }

    @Override
    public boolean doHurtTarget(Entity t) {
        boolean hit = t.hurt(Cult.working(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (hit) playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
        swing();
        return hit;
    }

    private void swing() {
        setAttacking(true);
        swingOff = tickCount + 12;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            // HolyHell starts the attack clip only unarmed; armed, ours starts it
            if (isArmed() && isAttacking() && !attackAnimationState.isStarted()) attackAnimationState.start(tickCount);
            if (!isAttacking()) attackAnimationState.stop();
        } else Cult.orphaned(this);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel sl)) return;
        if (isAttacking() && tickCount >= swingOff) setAttacking(false);
        LivingEntity t = getTarget();
        if (t != null && (!Cult.prey(t) || t.distanceToSqr(this) > (kneeler ? 24 * 24 : 40 * 40))) {
            setTarget(null);
            t = null;
        }
        if (t == null && tickCount % 10 == 0) {
            Player p = sl.getNearestPlayer(getX(), getY(), getZ(), kneeler ? 14 : 32, Cult::prey);
            if (p != null && hasLineOfSight(p)) {
                setTarget(p);
                t = p;
                if (kneeler) sl.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.HOSTILE, 2F, 0.5F);
            }
        }
        if (t == null) {
            work = Work.NONE;
            if (kneeler) setArmed(false);                                         // no one near: it kneels again (HolyHell's own catatonic kneel)
            else if (objective != null && tickCount % 40 == 0 && objective.distSqr(blockPosition()) > 25) getNavigation().moveTo(objective.getX() + 0.5, objective.getY(), objective.getZ() + 0.5, 1.0);
            return;
        }
        setArmed(true);
        switch (work) {
            case NONE -> begin(sl, t);
            case CENSURE -> censure(sl);
            case CHAIN -> chain(sl);
        }
    }

    private void begin(ServerLevel sl, LivingEntity t) {
        if (tickCount < nextWork || isCatatonic()) return;
        double d = distanceTo(t);
        at = 0;
        if (d < 5.5) {
            work = Work.CENSURE;
            facing = t.position().subtract(position()).multiply(1, 0, 1).normalize();
            getNavigation().stop();
            HandFx.fan(sl, position(), facing, 5.5, Math.toRadians(70), HandFx.GOLD);
            sl.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN, SoundSource.HOSTILE, 2F, 0.6F);
        } else if (d > 7 && d < 18 && hasLineOfSight(t)) {
            work = Work.CHAIN;
            chained = t;
            getNavigation().stop();
            sl.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2F, 0.5F);
        } else nextWork = tickCount + 20;
    }

    private void censure(ServerLevel sl) {
        getNavigation().stop();
        if (++at == 16) {
            swing();
            HandCast.send(this, HandCast.SLASH, position().add(0, 1.2, 0), position().add(facing).add(0, 1.2, 0), 5.0, 10);
            for (Player p : Cult.players(sl, position(), 5.5, 3)) {
                Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.01 && to.normalize().dot(facing) < Math.cos(Math.toRadians(70))) continue;
                p.hurt(Cult.working(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4));
                p.push(facing.x * 1.4, 0.45, facing.z * 1.4);
                p.hurtMarked = true;
            }
            sl.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2F, 0.5F);
            work = Work.NONE;
            nextWork = tickCount + 70 + random.nextInt(30);
        }
    }

    private void chain(ServerLevel sl) {
        getNavigation().stop();
        LivingEntity c = chained;
        if (c == null || !c.isAlive()) {
            work = Work.NONE;
            return;
        }
        getLookControl().setLookAt(c);
        at++;
        if (at <= 14) {
            if (at % 4 == 1) HandFx.line(sl, position().add(0, 1.4, 0), c.position().add(0, 1, 0), HandFx.GOLD);
            return;
        }
        if (at == 15 && hasLineOfSight(c)) {
            Vec3 in = position().subtract(c.position());
            Vec3 v = in.normalize().scale(Math.min(2.4, in.length() * 0.18)).add(0, 0.5, 0);
            c.setDeltaMovement(v);
            c.hurtMarked = true;
            c.hurt(Cult.working(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6));
            Cult.weigh(c, 40, 2);
            HandCast.send(this, HandCast.BEAM, position().add(0, 1.4, 0), c.position().add(0, 1, 0), 0.4, 10);
            sl.playSound(null, blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.5F);
        }
        if (at >= 15) {
            work = Work.NONE;
            nextWork = tickCount + 90 + random.nextInt(40);
        }
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putBoolean("Kneeler", kneeler);
        if (objective != null) t.put("Objective", NbtUtils.writeBlockPos(objective));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        kneeler = t.getBoolean("Kneeler");
        if (t.contains("Objective")) objective = NbtUtils.readBlockPos(t.getCompound("Objective"));
    }
}
