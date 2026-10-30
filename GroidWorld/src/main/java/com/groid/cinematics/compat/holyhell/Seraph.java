package com.groid.cinematics.compat.holyhell;

import com.dead_comedian.holyhell.entity.AngelEntity;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Seraph</b> (HolyHell's Angel, crimson and gold, twice its size): the cult's eye over the land. It hangs over a village near an altar, or over the altar
 * itself, and turns on any player who comes near.
 * <ul>
 * <li><b>The Gaze.</b> A thread of gold finds you (a breath and a half), then the beam opens and follows you, slower than you can run but not by much. Anything in
 *     its path burns, through armour. Stone stops it: break its line of sight.</li>
 * <li><b>Judgement.</b> Sigils close where you are going; columns of light stand up out of them.</li>
 * <li><b>Feathers.</b> Blades fall in a ring about you and one in the middle; each marks the ground first.</li>
 * <li><b>Its eye is shut</b> except while it gazes (and a moment after): shut, it takes a fifth of every blow, and it is capped like the Apex bosses. The way to kill it is
 *     to stand in front of the beam it is aiming at you.</li>
 * <li>At half its life it <b>tears open</b>: four Offerings come out of it, the beam quickens, Judgement brings five columns.</li>
 * </ul>
 */
public class Seraph extends AngelEntity implements com.groid.cinematics.core.caps.DamageCaps.Scaled {
    private static final int GAZE_WIND = 30, GAZE = 50, OPEN_AFTER = 30;
    private enum Work { NONE, GAZE_WIND, GAZE, JUDGE, FEATHERS }

    private Work work = Work.NONE;
    private int at, nextWork = 60, openUntil, deflectSound;
    private Vec3 aim = Vec3.ZERO, home;
    private final List<Vec3> marks = new ArrayList<>();
    private boolean torn;

    public Seraph(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 120;
    }

    public static AttributeSupplier.Builder attributes() {
        return OccultMob.stats(1400, 20, 34, 0.3).add(Attributes.FLYING_SPEED, 0.6).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 40);
    }

    /** Where it keeps watch (a village's middle, the altar). */
    public void post(Vec3 at) {
        home = at;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, OccultMob.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, Cult::prey));
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return OccultMob.isHand(other) || super.isAlliedTo(other);
    }

    // ------------------------------------------------------------------ its eye

    private boolean open() {
        return work == Work.GAZE || tickCount < openUntil;
    }

    /** Shut, its eye takes a fifth of what it would (the caps shrink as the blow does). */
    @Override
    public float capScale() {
        return open() ? 1F : 0.2F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && !open()) {
            amount *= 0.2F;
            if (level() instanceof ServerLevel sl && tickCount >= deflectSound) {
                deflectSound = tickCount + 8;
                sl.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 1.7F);
                HandCast.sendNear(sl, HandCast.IMPACT, position().add(0, getBbHeight() * 0.5, 0), position(), 1.0, 8);
            }
        }
        return super.hurt(source, amount);
    }

    // ------------------------------------------------------------------ flight and workings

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
        LivingEntity t = getTarget();
        if (t != null && (!t.isAlive() || !Cult.prey(t) || t.distanceToSqr(this) > 48 * 48)) {
            setTarget(null);
            t = null;
        }
        if (!torn && getHealth() < getMaxHealth() * 0.5F) tear(sl);
        hover(sl, t);
        if (t == null) {
            work = Work.NONE;
            return;
        }
        getLookControl().setLookAt(t, 30F, 30F);
        face(t.getEyePosition());
        switch (work) {
            case NONE -> {
                if (tickCount >= nextWork) begin(sl, t);
            }
            case GAZE_WIND -> gazeWind(sl, t);
            case GAZE -> gaze(sl, t);
            case JUDGE -> judge(sl);
            case FEATHERS -> feathers(sl);
        }
    }

    private void face(Vec3 p) {
        Vec3 d = p.subtract(eye());
        float yaw = (float) (Mth.atan2(d.z, d.x) * (180F / Math.PI)) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Hangs 7 above its quarry and circles it 11 off (still while it gazes); with none, bobs over its post. */
    private void hover(ServerLevel sl, LivingEntity t) {
        Vec3 want;
        if (t == null) {
            double gy = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(home)).getY();
            want = new Vec3(home.x + Math.cos(tickCount * 0.01) * 4, Math.max(home.y, gy) + 9 + Math.sin(tickCount * 0.05), home.z + Math.sin(tickCount * 0.01) * 4);
        } else if (work == Work.GAZE || work == Work.GAZE_WIND) {
            want = position();
        } else {
            double a = tickCount * 0.025 + getId();
            want = t.position().add(Math.cos(a) * 11, 7, Math.sin(a) * 11);
        }
        Vec3 d = want.subtract(position());
        double speed = torn ? 0.55 : 0.42;
        Vec3 v = d.length() > speed ? d.normalize().scale(speed) : d;
        setDeltaMovement(getDeltaMovement().scale(0.6).add(v.scale(0.4)));
    }

    private Vec3 eye() {
        return position().add(0, getBbHeight() * 0.55, 0);
    }

    private void begin(ServerLevel sl, LivingEntity t) {
        double d = distanceTo(t);
        int roll = random.nextInt(10);
        at = 0;
        if (d < 30 && (roll < 5 || !Cult.clear(sl, eye(), t.getEyePosition(), this) && roll < 3)) {
            work = Work.GAZE_WIND;
            aim = t.getEyePosition();
            sl.playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5F, 0.5F);
        } else if (roll < 8) {
            work = Work.JUDGE;
            marks.clear();
            Vec3 lead = t.position().add(t.getDeltaMovement().multiply(14, 0, 14));
            int n = torn ? 5 : 3;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n + random.nextDouble();
                Vec3 m = i == 0 ? lead : lead.add(Math.cos(a) * 4.5, 0, Math.sin(a) * 4.5);
                marks.add(ground(sl, m));
            }
            for (Vec3 m : marks) HandCast.sendNear(sl, HandCast.SIGIL, m, m, 2.4, 26);
            sl.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2F, 1.4F);
        } else {
            work = Work.FEATHERS;
            marks.clear();
            Vec3 c = ground(sl, t.position());
            marks.add(c);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6;
                marks.add(ground(sl, c.add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5)));
            }
            for (Vec3 m : marks) HandCast.sendNear(sl, HandCast.SIGIL, m, m, 1.6, 24);
            sl.playSound(null, blockPosition(), SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 1.5F, 1.6F);
        }
    }

    private static Vec3 ground(ServerLevel sl, Vec3 p) {
        return new Vec3(p.x, sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(p)).getY(), p.z);
    }

    private void rest(int ticks) {
        work = Work.NONE;
        nextWork = tickCount + ticks;
    }

    /** The thread of gold finds its quarry before the beam opens. */
    private void gazeWind(ServerLevel sl, LivingEntity t) {
        aim = aim.lerp(t.getEyePosition(), 0.25);
        if (at % 4 == 0) HandCast.sendNear(sl, HandCast.LINE, eye(), aim, 0.25, 8);
        if (++at >= GAZE_WIND) {
            work = Work.GAZE;
            at = 0;
            sl.playSound(null, blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3F, 0.5F);
        }
    }

    /** The beam: follows its quarry at a pace, burns through armour what is in its path, and stops at stone. */
    private void gaze(ServerLevel sl, LivingEntity t) {
        Vec3 want = t.getEyePosition().subtract(0, 0.4, 0);
        Vec3 step = want.subtract(aim);
        double pace = torn ? 0.42 : 0.32;
        aim = step.length() > pace ? aim.add(step.normalize().scale(pace)) : want;
        Vec3 from = eye(), dir = aim.subtract(from).normalize();
        Vec3 far = from.add(dir.scale(Math.max(6, from.distanceTo(aim) + 5)));
        var hit = sl.clip(new net.minecraft.world.level.ClipContext(from, far, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        Vec3 end = hit.getLocation();
        if (at % 2 == 0) HandCast.sendNear(sl, HandCast.BEAM, from, end, 0.55, 8);
        if (at % 5 == 0) {
            for (Player p : Cult.players(sl, from.lerp(end, 0.5), from.distanceTo(end) / 2 + 2, 30)) {
                if (distToSegment(p.getBoundingBox().getCenter(), from, end) > 1.3) continue;
                p.hurt(Cult.working(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8));
                p.setSecondsOnFire(3);
                Cult.weigh(p, 30, 1);
            }
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) HandCast.sendNear(sl, HandCast.IMPACT, end, end, 0.8, 8);
        }
        if (at % 10 == 0) sl.playSound(null, BlockPos.containing(end), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.2F, 0.6F);
        if (++at >= GAZE) {
            openUntil = tickCount + OPEN_AFTER;
            rest(torn ? 20 : 34);
        }
    }

    private void judge(ServerLevel sl) {
        if (++at == 26) {
            for (Vec3 m : marks) {
                HandFx.column(sl, m, 2.0, 12);
                Cult.strike(this, m, 2.4, (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.6), 0.4, 0.9);
            }
            sl.playSound(null, BlockPos.containing(marks.get(0)), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2F, 0.6F);
            rest(torn ? 22 : 36);
        }
    }

    private void feathers(ServerLevel sl) {
        ++at;
        if (at == 12) for (Vec3 m : marks) HandCast.sendNear(sl, HandCast.BLADE, m.add(0, 16, 0), m, 2.2, 30);
        if (at == 23) {
            for (Vec3 m : marks) Cult.strike(this, m, 1.7, (float) getAttributeValue(Attributes.ATTACK_DAMAGE), 0.3, 0.3);
            sl.playSound(null, BlockPos.containing(marks.get(0)), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 2F, 0.6F);
            rest(torn ? 22 : 34);
        }
    }

    /** At half its life it tears open: four Offerings come out of it. */
    private void tear(ServerLevel sl) {
        torn = true;
        sl.playSound(null, blockPosition(), SoundEvents.WITHER_HURT, SoundSource.HOSTILE, 2.5F, 0.5F);
        HandCast.sendNear(sl, HandCast.SUN, eye(), eye(), 2.2, 30);
        if (HolyHellCompat.OFFERING == null) return;
        for (int i = 0; i < 4; i++) {
            Offering o = HolyHellCompat.OFFERING.get().create(sl);
            if (o == null) continue;
            double a = Math.PI / 2 * i;
            o.moveTo(getX() + Math.cos(a) * 2, getY() + 1, getZ() + Math.sin(a) * 2, random.nextFloat() * 360F, 0);
            Cult.enlist(o, Cult.site(this));
            o.setTarget(getTarget());
            sl.addFreshEntity(o);
        }
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    // ------------------------------------------------------------------ what it is

    @Override
    public void performRangedAttack(LivingEntity target, float pull) {}                 // HolyHell's fireballs are not the Seraph's

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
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
    public float getVoicePitch() {
        return 0.55F + random.nextFloat() * 0.1F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (home != null) {
            t.putDouble("PostX", home.x);
            t.putDouble("PostY", home.y);
            t.putDouble("PostZ", home.z);
        }
        t.putBoolean("Torn", torn);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("PostX")) home = new Vec3(t.getDouble("PostX"), t.getDouble("PostY"), t.getDouble("PostZ"));
        torn = t.getBoolean("Torn");
    }
}
