package com.groid.cinematics.added.kotm.jetoxuwar;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Jet Oxuwar (Kaiju Calamity). The mech's attack cycle and its numbers are kept. What a pilot did is given to the AI: the sprint, the punch, the swim, breaking through blocks. The
 * original stood frozen until piloted (slowness 21 whenever empty), which a hostile cannot do, so it walks. Not ported: taming and riding, the copper repairs (items only), the pilot's
 * buffs, the copper golem build, the copper drops, the Mutated Oxygen throw (a player's item, never the mob's), the captain's voice.
 */
public class JetOxuwarEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(JetOxuwarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int CYCLE = 328;
    private static final double SPRINT_FROM = 16.0D;

    private int clock;

    public JetOxuwarEntity(EntityType<? extends JetOxuwarEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1973;
        this.moveControl = new SlowRotMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 650.0D).add(Attributes.ARMOR, 5.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.ATTACK_KNOCKBACK, 2.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("kick", () -> kick(12));
        moves.put("kick_late", () -> kick(15));
        moves.put("flurry", this::flurry);
        moves.put("launch", this::launch);
        moves.put("punch", this::punch);
        moves.put("battle_cry", () -> play("battle_cry", 40));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(RUNNING, false);
    }

    /**
     * GROID: the pilot (docs/KOTM_OVERHAUL.md). Hit and run: its own punch, kick and flurry chained; a fist that leaves the wrist on its rocket and comes
     * back (no punches while it is away, and it is open); afterburner dashes that leave the ground burning; a gun run circling overhead; a sentry stance,
     * plated in front, tracking fast; a lightning bolt called onto its copper, which it then sheds on all near it.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("punch", 7, 6, 30, 16, t -> { faceNow(t); punch(); }).when(t -> !fistOut).then("kick"));
        a.add(Attack.melee("kick", 7, 3, 50, 24, t -> { faceNow(t); kick(12); }).then("flurry"));
        a.add(Attack.melee("flurry", 7, 3, 80, 36, t -> { faceNow(t); flurry(); }).when(t -> !fistOut));
        a.add(Attack.melee("launch", 7, 2, 90, 30, t -> { faceNow(t); launch(); }));
        a.add(Attack.ranged("rocket_fist", 6, 44, 7, 100, 24, this::rocketFist).when(t -> !fistOut));
        a.add(Attack.ranged("afterburner", 5, 40, 6, 130, 50, this::afterburner));
        a.add(Attack.ranged("gun_run", 8, 50, 5, 220, 84, t -> { gunRun = 80; orbit = Math.atan2(getZ() - t.getZ(), getX() - t.getX()); sound(net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.5F); }));
        a.add(Attack.ranged("sentry", 14, 60, 4, 260, 110, t -> { sentry = 100; play("k_brace", 64); after(50, () -> { if (sentry > 0) play("k_brace", 64); }); sound(net.minecraft.sounds.SoundEvents.PISTON_EXTEND, 4F, 0.5F); }));
        a.add(Attack.ranged("lightning_rod", 0, 30, 3, 300, 30, t -> lightningRod()).when(t -> charged <= 0));
    }

    private boolean fistOut;
    private int gunRun, sentry, charged;
    private double orbit;

    @Override
    protected boolean brainFree() {
        return gunRun <= 0 && sentry <= 0;
    }

    private void rocketFist(LivingEntity t) {
        faceNow(t);
        play("k_lunge", 24);
        after(8, () -> {
            fistOut = true;
            expose(50);
            Vec3 from = ahead(2.5, 4, 1.8);
            boomerang("oxuwar_fist", from, t.getBoundingBox().getCenter().subtract(from), 1.5, 22, 2.6F, 30, false, () -> { fistOut = false; sound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 2F, 1.4F); });
            sound(net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.7F);
        });
    }

    /** Three dashes on its jets, each down a warned lane, each leaving the ground it crossed burning. */
    private void afterburner(LivingEntity t) {
        for (int i = 0; i < 3; i++)
            after(i * 16, () -> {
                LivingEntity tt = getTarget();
                if (tt == null) return;
                faceNow(tt);
                play("k_lunge", 16);
                Vec3 dir = new Vec3(tt.getX() - getX(), 0, tt.getZ() - getZ()).normalize();
                KotmFx.lane(this, position(), getYRot(), 14, 3.5, 5, palette());
                sound(net.minecraft.sounds.SoundEvents.FIRECHARGE_USE, 5F, 0.5F);
                for (int k = 0; k < 7; k++) {
                    int n = k;
                    after(5 + k, () -> {
                        setDeltaMovement(dir.x * 1.9, 0.05, dir.z * 1.9);
                        hasImpulse = true;
                        strike(ahead(1.5, 2, 0), 3.2, 20, 1.2, 0.4);
                        if (n % 2 == 0) KotmFx.zone(this, position(), 2.6, 100, 3, 6, palette());
                    });
                }
            });
    }

    private void bolt(LivingEntity t) {
        Vec3 from = ahead(2, 4, random.nextBoolean() ? 1.6 : -1.6), d = t.getBoundingBox().getCenter().subtract(from);
        KotmFx.prop(this, "copper_bolt", from, 1.6F, 40).motion(d.normalize().scale(1.8))
                .hit(0.9, (p, e) -> { KotmFx.hit(this, e, dmg(9), true); p.discard(); })
                .land(p -> { server().sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA, p.getX(), p.getY(), p.getZ(), 3, 0.1, 0.1, 0.1, 0); p.discard(); });
        sound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 2F, 1.6F);
    }

    /** Copper draws the bolt: it calls one onto itself and for ten seconds sheds it in arcs on all within nine blocks, every second and a quarter. */
    private void lightningRod() {
        play("battle_cry", 30);
        root(20);
        var l = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level());
        if (l != null) { l.moveTo(position()); l.setVisualOnly(true); level().addFreshEntity(l); }
        charged = 200;
    }

    private void overhaulTick(LivingEntity t) {
        if (charged > 0 && --charged % 25 == 0) teslaBurst(ahead(0, 4, 0), isInWaterOrBubble() ? 16 : 9, 14);
        boolean alive = t != null && t.isAlive();
        if (gunRun > 0) {           // off the ground on its jets, once round the target at height, firing down its line
            gunRun = alive ? gunRun - 1 : 0;
            setNoGravity(gunRun > 0);
            if (!alive) return;
            orbit += 0.085;
            Vec3 want = new Vec3(t.getX() + Math.cos(orbit) * 13, t.getY() + 9, t.getZ() + Math.sin(orbit) * 13).subtract(position());
            double sp = Math.min(1.4, want.length() * 0.35);
            setDeltaMovement(want.normalize().scale(sp));
            hasImpulse = true;
            faceNow(t);
            fallDistance = 0;
            if (gunRun % 4 == 0) bolt(t);
            if (gunRun % 3 == 0) server().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, getX(), getY(), getZ(), 6, 0.6, 0.1, 0.6, 0.05);
        }
        if (sentry > 0) {           // planted: a turret that tracks fast; only its back takes full harm (hurt)
            sentry = alive ? sentry - 1 : 0;
            root(2);
            if (!alive) return;
            faceSlow(t, 8F);
            if (sentry % 5 == 0 && sentry < 90) bolt(t);
            if (distanceTo(t) < 6) sentry = 0;
        }
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource s, float amount) {
        if (sentry > 0 && s.getSourcePosition() != null) {
            Vec3 to = s.getSourcePosition().subtract(position());
            float off = net.minecraft.util.Mth.wrapDegrees((float) (Math.atan2(to.z, to.x) * 180 / Math.PI) - 90F - yBodyRot);
            if (Math.abs(off) < 80) amount *= 0.3F;
        }
        return super.hurt(s, amount);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.ORANGE;
    }

    @Override
    protected String roarAnim() {
        return "battle_cry";
    }

    @Override
    protected String defaultTexture() {
        return "jet_jag";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble() && !onGround()) return "swimming";
        if (entityData.get(RUNNING)) return "run";
        return super.loopAnim(moving);
    }

    /** No code of the original plays this: it stands for the "Oxuwar. Online." moment it had when a pilot took it. */
    @Override
    protected String birthAnim() {
        return "battle_cry";
    }

    @Override
    protected int birthAnimTicks() {
        return 40;
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected double meleeSpeed() {
        return 1.4D;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return getBbWidth() * getBbWidth() + target.getBbWidth();
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.LIGHTNING_BOLT);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(JetOxuwarReg.WALKING.get(), 0.15F, 1.0F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        boolean inWater = isInWaterOrBubble();
        // the pilot's in water buff
        if (inWater) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 10, 1, false, false));
        boolean run = isAggressive() && target != null && !inWater && !isActing() && distanceTo(target) > SPRINT_FROM;
        if (run) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 6, false, false));
        // a flag, not setSprinting: that adds 30% on top of the pilot's numbers
        entityData.set(RUNNING, run);
        if (!isAggressive()) return;
        // the pilot's oxuwar_air template (6 wide, 10 tall), through the chassis
        if (!inWater && tickCount % 10 == 0) carve(3, 10, 3.0F);
        // the original's clock: it holds while it is not fighting
        clock++;
        if (legacyClock()) switch (clock) {
            case 45, 233 -> punch();
            case 97 -> kick(12);
            case 188 -> flurry();
            case 279 -> kick(15);
            case CYCLE -> {
                launch();
                clock = 0;
            }
            default -> {}
        }
    }

    /** Slowness 7 stops it dead for the length of the swing, as the original's did. */
    private void plant(int ticks) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false));
    }

    private boolean inReach(LivingEntity t) {
        return t != null && t.isAlive() && distanceTo(t) <= 6.0D;
    }

    /** attack_3: 15 and a throw. The hit comes first here: a mob's hit halves the speed its target already has. */
    private void kick(int delay) {
        play("attack_3", 20);
        plant(24);
        after(delay, () -> {
            LivingEntity t = getTarget();
            if (!inReach(t)) return;
            level().playSound(null, t.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 0.6F);
            t.hurt(hit(), 15.0F);
            Vec3 d = t.position().subtract(position()).normalize();
            fling(t, d.x * 4.0D, d.y * 4.0D + 0.5D, d.z * 4.0D);
        });
    }

    /** attack_2: 2 a tick for 18 ticks, shields stop it. Invulnerability frames let only some through, as in the original. */
    private void flurry() {
        play("attack_2", 35);
        plant(42);
        sound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F);
        for (int i = 0; i < 18; i++) {
            after(12 + i, () -> {
                LivingEntity t = getTarget();
                if (inReach(t) && !t.isBlocking()) t.hurt(hit(), 2.0F);
            });
        }
    }

    /** attack_4: 24 and up into the air. */
    private void launch() {
        play("attack_4", 30);
        plant(48);
        after(20, () -> {
            LivingEntity t = getTarget();
            if (!inReach(t)) return;
            sound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F);
            t.hurt(hit(), 24.0F);
            Vec3 d = new Vec3(t.getX() - getX(), 1.5D, t.getZ() - getZ()).normalize().scale(1.2D);
            fling(t, d.x, d.y + 1.5D, d.z);
        });
    }

    /** The pilot's left click (KcMountPunch), given to the AI: 8 to everything within 10 of the body, on the swing. */
    private void punch() {
        play("attack_1", 20);
        AABB box = getBoundingBox().inflate(10.0D);
        for (LivingEntity t : foes(getX(), getY() + 3.0D, getZ(), 13.0D)) {
            if (box.intersects(t.getBoundingBox())) t.hurt(hit(), 8.0F);
        }
    }
}
