package com.groid.cinematics.compat.holyhell;

import com.dead_comedian.holyhell.entity.KamikazeEntity;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * <b>The Offering</b> (HolyHell's Kamikaze, gilded): the swarm that circles over an altar's land. It singles out whoever is in the air first (wings, a leap, a flight
 * of any kind), then anyone else within 28: a gold line runs from it to them, and it dives along it and bursts. Killed, it still bursts where it is: strike it from
 * range, or be ready for the blast. Its burst strikes through armour and breaks no blocks.
 */
public class Offering extends KamikazeEntity {
    private Vec3 home;
    private int dive = -1, nextDive;
    private Vec3 diveTo = Vec3.ZERO;

    public Offering(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return OccultMob.stats(60, 4, 22, 0.5).add(Attributes.FLYING_SPEED, 0.9).add(Attributes.FOLLOW_RANGE, 40);
    }

    public void post(Vec3 at) {
        home = at;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return OccultMob.isHand(other) || super.isAlliedTo(other);
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        if (!level().isClientSide()) Cult.orphaned(this);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel sl)) return;
        if (home == null) home = position();
        if (tickCount % 20 == 0) pick(sl);
        LivingEntity t = getTarget();
        if (t != null && (!Cult.prey(t) || t.distanceToSqr(this) > 40 * 40)) {
            setTarget(null);
            t = null;
        }
        if (dive >= 0) {
            diving(sl, t);
            return;
        }
        if (t != null && tickCount >= nextDive && distanceTo(t) < 28) {
            dive = 0;
            diveTo = t.getBoundingBox().getCenter();
            sl.playSound(null, blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.6F, 1.4F);
            return;
        }
        // circling: over its post, or over its quarry, 12 up
        Vec3 c = t != null ? t.position() : home;
        double gy = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(c)).getY();
        double a = tickCount * 0.04 + getId() * 1.7;
        Vec3 want = new Vec3(c.x + Math.cos(a) * 10, Math.max(c.y, gy) + 12 + Math.sin(tickCount * 0.1 + getId()) * 1.5, c.z + Math.sin(a) * 10);
        steer(want, 0.45);
    }

    /** Whoever is in the air first, then the nearest. */
    private void pick(ServerLevel sl) {
        Player best = null;
        double score = Double.MAX_VALUE;
        for (Player p : Cult.players(sl, position(), 40, 40)) {
            boolean air = p.isFallFlying() || p.getAbilities().flying || !p.onGround() && !p.isInWater() && !p.onClimbable();
            double s = p.distanceTo(this) - (air ? 60 : 0);
            if (s < score) {
                score = s;
                best = p;
            }
        }
        if (best != null) setTarget(best);
    }

    private void steer(Vec3 want, double speed) {
        Vec3 d = want.subtract(position());
        Vec3 v = d.length() > speed ? d.normalize().scale(speed) : d;
        setDeltaMovement(getDeltaMovement().scale(0.7).add(v.scale(0.3)));
        if (d.horizontalDistanceSqr() > 0.01) setYRot((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90F);
        yBodyRot = getYRot();
    }

    /** The line runs to its quarry for 12 ticks, then it dives along it (re-aimed a little) and bursts on whatever it reaches. */
    private void diving(ServerLevel sl, LivingEntity t) {
        dive++;
        if (t != null) diveTo = diveTo.lerp(t.getBoundingBox().getCenter(), dive <= 12 ? 0.3 : 0.06);
        if (dive <= 12) {
            setDeltaMovement(getDeltaMovement().scale(0.5));
            if (dive % 4 == 1) HandFx.line(sl, position(), diveTo, HandFx.GOLD);
            return;
        }
        Vec3 d = diveTo.subtract(position());
        setDeltaMovement(d.normalize().scale(1.15));
        if (!Cult.players(sl, position(), 1.8, 1.8).isEmpty() || horizontalCollision || verticalCollision || d.length() < 1.0 || dive > 60) burst();
    }

    /** HolyHell's own blast is ours: through armour, no blocks broken, thrown out. */
    @Override
    protected void explode(double power) {
        burst();
    }

    private void burst() {
        if (!(level() instanceof ServerLevel sl) || isRemoved()) return;
        HandCast.sendNear(sl, HandCast.IMPACT, position(), position(), 3.2, 14);
        HandCast.sendNear(sl, HandCast.SUN, position(), position(), 0.9, 8);
        sl.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6F, 1.3F);
        Cult.strike(this, position(), 3.5, (float) getAttributeValue(Attributes.ATTACK_DAMAGE), 1.0, 0.5);
        discard();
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
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (home != null) {
            t.putDouble("PostX", home.x);
            t.putDouble("PostY", home.y);
            t.putDouble("PostZ", home.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("PostX")) home = new Vec3(t.getDouble("PostX"), t.getDouble("PostY"), t.getDouble("PostZ"));
    }
}
