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
     * GROID: the combat brain's moves (KotmBeast.Attack): its own punch, kicks, flurry and launch; a jet slam, a copper quake of spikes and a dash strike up close; the thruster beam, a rocket leap and a flak barrage at range; below half health, its core overloaded as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("afterburner_charge", 6, 44, 7, 120, 30, t -> { play("k_lunge", 24); lungeAt(t, 8, 3.0, 4.5, 30); for (int i = 0; i < 10; i++) after(8 + i, () -> KotmFx.zone(this, position(), 2.5, 100, 3, dmg(4), palette())); }));
        a.add(Attack.ranged("lightning_rod", 6, 56, 7, 140, 40, t -> lightningRod(t)));
        a.add(Attack.ranged("turbine_vortex", 0, 30, 5, 200, 60, t -> turbineVortex()));
        a.add(Attack.ranged("supersonic", 0, 60, 7, 400, 80, t -> supersonic(t)).rage());
        // third wave: a missile swarm, a drill spin that bores forward, a grab and throw, a sonic boom across the field.
        a.add(Attack.ranged("missile_swarm", 8, 64, 1, 170, 40, t -> { play("battle_cry", 40); for (int i = 0; i < 10; i++) { int k = i; after(6 + i * 3, () -> shoot(t, ahead(-1, 5.5, k % 2 == 0 ? 1.4 : -1.4).add(0, k * 0.2, 0), 0.75F, 0.5F, 12, 2.5F, 0.1)); } }));
        a.add(Attack.ranged("drill_spin", 4, 24, 1, 140, 40, t -> { play("k_spin", 26); faceNow(t); spinFor(30); for (int i = 0; i < 6; i++) after(i * 5, () -> { Vec3 f = ahead(1, 0, 0).subtract(position()).normalize(); LivingEntity tt = getTarget(); if (tt != null) { faceNow(tt); } setDeltaMovement(getLookAngle().multiply(1, 0, 1).normalize().scale(1.4).add(0, 0.05, 0)); slashRing(6, 2, 6, 16); }); }));
        a.add(Attack.melee("grab_throw", 6, 1, 140, 46, t -> { play("k_grab", 44); grab(t, 5, 5, 30, 28); }));
        a.add(Attack.ranged("sonic_boom", 10, 50, 1, 170, 34, t -> { play("k_lunge", 24); after(8, () -> { lungeAt(t, 1, 3.2, 4, 30); KotmFx.lane(this, position(), getYRot(), 30, 4, 10, palette()); }); after(14, () -> KotmFx.wave(this, position(), 16, 1.4, 2.6, dmg(18), palette())); }));
        // signature: the jet mech. Rocket fists flung at the target, an air raid from on high, afterburner dashes that leave burning ground.
        a.add(Attack.ranged("rocket_fists", 6, 50, 1, 120, 30, t -> { faceNow(t); play("k_lunge", 24); after(10, () -> shoot(t, ahead(1, 3.5, 1.4), 1.6F, 0.9F, 24, 3.5F, 0.03)); after(16, () -> shoot(t, ahead(1, 3.5, -1.4), 1.6F, 0.9F, 24, 3.5F, 0.03)); }));
        a.add(Attack.ranged("air_raid", 10, 50, 1, 220, 50, t -> { play("k_leap", 32); after(9, () -> leapAt(t, 18, 6, 34)); for (int i = 0; i < 6; i++) after(16 + i * 3, () -> shoot(t, position().add(0, 2, 0), 1.2F, 0.7F, 14, 3, 0.05)); }));
        a.add(Attack.ranged("afterburner", 4, 30, 1, 130, 46, t -> {
            play("k_lunge", 24);
            for (int i = 0; i < 3; i++) after(i * 14, () -> { LivingEntity tt = getTarget(); if (tt != null) { lungeAt(tt, 4, 2.4, 3, 22); KotmFx.zone(this, position(), 3, 100, 3, 4, palette()); } });
        }));
        a.add(Attack.melee("punch", 6, 1, 30, 20, t -> { faceNow(t); punch(); }));
        a.add(Attack.melee("kick", 6, 1, 50, 22, t -> { faceNow(t); kick(12); }));
        a.add(Attack.melee("flurry", 6, 1, 80, 35, t -> { faceNow(t); flurry(); }));
        a.add(Attack.melee("launch", 7, 1, 100, 30, t -> { faceNow(t); launch(); }));
        a.add(Attack.melee("jet_slam", 10, 1, 70, 36, t -> { faceNow(t); play("k_slam", 36); slamAt(ahead(4, 0, 0), 15, 4.5, 30, 14); }));
        a.add(Attack.melee("copper_quake", 12, 1, 110, 30, t -> move("k_stomp", 30, 14, () -> { KotmFx.wave(this, position(), 16, 1.0, 2.2, dmg(20), palette()); spikeStar(4, 4, 2.4F, 4.5F, 20); })));
        a.add(Attack.ranged("dash_strike", 4, 22, 1, 80, 24, t -> { play("k_lunge", 24); lungeAt(t, 7, 2.1, 3.5, 28); }));
        a.add(Attack.ranged("thruster_beam", 6, 50, 1, 200, 60, t -> { play("k_breath", 60); beamAt(1.6, 4.8, 12, 60, 1.0F, 48, 48, 2.6F); }));
        a.add(Attack.ranged("rocket_leap", 12, 44, 1, 160, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 9, 5.5, 34))));
        a.add(Attack.ranged("flak_barrage", 10, 50, 1, 150, 40, t -> { play("battle_cry", 40); for (int i = 0; i < 4; i++) { int k = i; after(6 + i * 7, () -> shoot(t, ahead(1, 5.5, k % 2 == 0 ? 1.5 : -1.5), 1.1F, 0.7F, 14, 3, 0.04)); } }));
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
        return 1.0D;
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
        boolean inWater = isInWaterOrBubble();
        // the pilot's in water buff
        if (inWater) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 10, 1, false, false));
        boolean run = isAggressive() && target != null && !inWater && !isActing() && distanceTo(target) > SPRINT_FROM;
        if (run) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 1, false, false));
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** Its copper body draws the storm: bolts strike round the target one after another, then one on it, a shockwave where it hits. */
    private void lightningRod(LivingEntity t) {
        play("k_cast", 40);
        sound(SoundEvents.TRIDENT_THUNDER, 5F, 1.2F);
        Vec3 c = t.position();
        for (int i = 0; i < 5; i++) {
            double a2 = 2 * Math.PI * i / 5;
            Vec3 at = onGround(c.add(Math.cos(a2) * 5, 0, Math.sin(a2) * 5));
            after(6 + i * 4, () -> { prop("jet/lightning_strike", at, 2.5F, 0, 20, true); hitAt(at, 2.5, dmg(16), 0.3, 0.8); sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 3F, 1.4F); });
        }
        after(32, () -> { LivingEntity tt = getTarget(); Vec3 at = onGround(tt != null ? tt.position() : c);
            prop("jet/lightning_strike", at, 4F, 0, 20, true); prop("jet/lightning_shockwave", at, 3F, 0, 20, true); hitAt(at, 5, dmg(30), 1.2, 0.8); });
    }

    /** Its turbines spin up: a whirlwind round it drags everyone in, then throws them out. */
    private void turbineVortex() {
        play("k_spin", 60);
        root(60);
        var v = prop("jet/turbine", position(), 4.5F, 0, 60, false);
        if (v != null) v.ride(Vec3.ZERO);
        pullIn(22, 50, dmg(1));
        after(52, () -> hitAt(position(), 9, dmg(28), 2.2, 1.2));
    }

    /** Breaks the sound barrier: five passes straight through the target, a boom of lightning at each. */
    private void supersonic(LivingEntity t) {
        play("battle_cry", 20);
        for (int i = 0; i < 5; i++) after(16 + i * 12, () -> { LivingEntity tt = getTarget(); if (tt == null) return; play("k_lunge", 12); lungeAt(tt, 2, 3.6, 4, 24);
            after(6, () -> { sound(SoundEvents.GENERIC_EXPLODE, 5F, 1.6F); prop("jet/lightning_shockwave", onGround(position()), 3.5F, 0, 20, true); hitAt(position(), 7, dmg(16), 1.2, 0.5); }); });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"rocket_jab", "attack_1", "1.0", "0.5", "bite"},
                {"jet_kick", "attack_2", "1.8", "0.5", "around"},
                {"uppercut", "attack_3", "1.0", "0.5", "slam"},
                {"elbow_sweep", "attack_4", "1.5", "0.5", "swipe"}
        };
    }
}
