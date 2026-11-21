package com.groid.cinematics.added.kotm.skewdan;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Skewdan (King Of The Mobsters, Caligan Beta Update, by kodyd), the hostile "Skewdan Enemy" of the original: a winged, fire-breathing beast. In the original it answered the blows it took with
 * one of its claws (attack3, 15 at 25), the rend (attack4, 15 at 47 and 53), the area swipe (attack2, 10 at 30) or its roar; the mounted form fired fireballs two by two (the original's player
 * key, here its own fire breath). The brain picks them now, each on its animation's own tick. Not ported: taming, sitting and sleeping, the chef, the staff, the saddle.
 * <p>
 * GROID 2026-11-11, its flying form (the original's mounted flight, here its own): every 15-22 s of a fight, or when its quarry is out of reach on foot,
 * it beats its wings (a gust that throws back whoever is close) and climbs. In the air it circles its quarry 12 out and 8 up on its hover ("flying") and
 * cruise ("flying2") loops, and its brain picks only its air moves: the sky breath ("flying3": fire poured down through its breath bone) and the dive rake
 * ("flying_attack": it drops on its quarry, claws out, and climbs again). After 10-14 s, or a heavy blow, it lands. On the ground it uses only its ground
 * moves. Its walk is played at its body's speed and it turns, steps and looks round on its generated clips (BeastGait).
 */
public class SkewdanEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/skewdan/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF9A2E; }

    @Override
    public int vfxTint2() { return 0xFFD08A; }

    public SkewdanEntity(EntityType<? extends SkewdanEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(7.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 900.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 4.0D).add(Attributes.ATTACK_KNOCKBACK, 5.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("tailstorm", () -> { LivingEntity t = getTarget(); if (t != null) tailstorm(t); });
        moves.put("wingdrop", () -> { LivingEntity t = getTarget(); if (t != null) wingdrop(t); });
        moves.put("roar", this::roar);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the wyvern, with claws, wings and tail. On the ground: the claw, the swipe, the rend (its
     * pose's two strokes), the wing sweep all round, the tail whip for whoever is at its flank or behind. In the air it no longer hangs back: it
     * holds a short circle and drops on its quarry, a dive that rakes as it arrives, or a swoop that takes the quarry in its feet and wing-hands,
     * climbs with it and throws it down. The fireballs, the sky breath, the fire nova and the roar's shockwave are gone.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("rend_combo", "g_rend", 0, 12, 6, 200, new double[] {0.5, 1.23, 1.96}, "tail_burst", false, 1.0F, KotmBeast.PUNISH));
        a.add(combo("cyclone", "g_cyclone", 0, 12, 6, 200, new double[] {0.45, 1.18, 1.91, 2.34}, null, false, 0.9F, KotmBeast.CROWD));
        a.add(breath("gale_beam", 14, 70, 7, 240, 28, 50, 1.4F, 2.0F, 3.0F));
        a.add(Attack.ranged("tailstorm", 3, 14, 4, 300, 54, this::tailstorm).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("wingdrop", 4, 16, 3, 340, 38, this::wingdrop).tag(KotmBeast.CROWD));
        java.util.function.Predicate<LivingEntity> ground = t -> !flying(), air = t -> flying();
        a.add(blow("claw", 6, 20, clawStrike()).then("swipe").when(ground.and(t -> Math.abs(bearing(t)) < 70)));
        a.add(blow("swipe", 5, 30, swipeStrike()).when(ground.and(t -> Math.abs(bearing(t)) < 70)));
        a.add(Attack.melee("rend", 6.5, 4, 80, 56, this::rend).when(ground.and(t -> Math.abs(bearing(t)) < 50)).tag(KotmBeast.PUNISH));
        a.add(blow("wing_sweep", 3, 100, wingSweep()).when(ground).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(blow("tail_right", 5, 40, tailWhip(1)).when(ground.and(t -> bearing(t) > 60)).tag(KotmBeast.CROWD));
        a.add(blow("tail_left", 5, 40, tailWhip(-1)).when(ground.and(t -> bearing(t) < -60)).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("dive_rake", 0, 40, 6, 50, 24, this::diveRake).when(air).tag(KotmBeast.GAP));
        a.add(Attack.ranged("wing_grab", 0, 30, 4, 140, 30, this::wingGrab).when(air).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("pounce_takeoff", 8, 30, 3, 300, 10, t -> takeoff()).when(ground.and(t -> airClock < 150)).tag(KotmBeast.GAP));
    }

    @Override
    protected double engageReach() {
        return 1.5;
    }

    /** attack: the right claw (its quick stroke: live 4 to 7). */
    private KotmStrike clawStrike() {
        return KotmStrike.of("attack", 22, 4).band(40, -30, 0, 6.2, -1, 6).live(4, true).damage(20).knock(0.7, 0.3, true).track(18, 4)
                .onContact(b -> sound(SkewdanReg.ATTACK.get(), 1.5F));
    }

    /** attack3: the swipe across (its stroke ends at 29). */
    private KotmStrike swipeStrike() {
        return KotmStrike.of("attack3", 30, 26).band(-45, 45, 0, 6.6, -1, 6).live(4, true).damage(26).knock(1.1, 0.35, true).track(10, 0)
                .onContact(b -> sound(SkewdanReg.ATTACK.get(), 1.5F));
    }

    /** attack4: two strokes at its pose's contact (40 and 46), the second heavier: the quarry caught between them. */
    private void rend(LivingEntity t) {
        strike(t, KotmStrike.of("attack4", 60, 40).band(-30, 40, 0, 6.5, -1, 6).live(2, false).damage(20).knock(0.2, 0.1, false).track(10, 0));
        strike(t, KotmStrike.of(null, 60, 46).band(-40, 30, 0, 6.5, -1, 6).live(2, false).damage(30).pierce().knock(1.6, 0.4, false).track(6, 0)
                .onContact(b -> sound(SkewdanReg.ATTACK.get(), 2F)));
    }

    /** attack2: both wings swept out round it (its stroke, 26 to 29): everything round it is struck and thrown off. */
    private KotmStrike wingSweep() {
        return KotmStrike.of("attack2", 34, 26).band(-180, 180, 0, 8.5, -1, 6).live(4, false).damage(24).knock(1.6, 0.45, true).track(0, 0)
                .onContact(b -> { fx("gust", position()).send(); sound(SoundEvents.PHANTOM_FLAP, 4F, 0.5F); });
    }

    /** k_stail_r / k_stail_l: the tail cracked round one flank to behind (live 9 to 13). */
    private KotmStrike tailWhip(int side) {
        return KotmStrike.of(side > 0 ? "k_stail_r" : "k_stail_l", 24, 9).band(side * 55F, side * 180F, 2, 11, -1, 4).live(5, true).damage(26).pierce()
                .knock(1.9, 0.5, true).track(0, 0).onContact(b -> sound(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.6F));
    }

    /** At its legs or behind it: the tail cracked round the side it is on, low and all the way round. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        int side = bearing(t) >= 0 ? 1 : -1;
        strike(t, KotmStrike.of(side > 0 ? "k_stail_r" : "k_stail_l", 24, 8).band(-180, 180, 0, 9, -1, 4).live(4, false).damage(26).pierce()
                .knock(1.9, 0.5, true).track(0, 0).onContact(b -> sound(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.6F)));
    }

    // ---- flight ---------------------------------------------------------------------------------------------------------------------

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> FLYING =
            net.minecraft.network.syncher.SynchedEntityData.defineId(SkewdanEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private int airClock = 300, flightTicks, flightLength;
    private double orbit, groundY;
    private float hurtInFlight;
    private int diving;
    private Vec3 diveTo = Vec3.ZERO;

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FLYING, false);
    }

    public boolean flying() {
        return this.entityData.get(FLYING);
    }

    @Override
    public String ownLoop() {
        if (!flying()) return null;
        Vec3 v = getDeltaMovement();
        return v.x * v.x + v.z * v.z > 0.09 ? "flying2" : "flying";
    }

    @Override
    protected boolean ownMovement() {
        return flying();
    }

    @Override
    protected boolean brainFree() {
        return diving <= 0 && carrying == null;
    }

    private static void devLog(String s) {
        if (System.getProperty("groidcine.autoshot") != null) com.mojang.logging.LogUtils.getLogger().info("[kotm] skewdan " + s);
    }

    private void takeoff() {
        devLog("takes off");
        groundY = getY();
        hurtInFlight = 0;
        flightTicks = 0;
        flightLength = 200 + random.nextInt(80);
        setNoGravity(true);
        this.entityData.set(FLYING, true);
        getNavigation().stop();
        sound(SoundEvents.PHANTOM_FLAP, 5F, 0.4F);
        sound(SkewdanReg.ROAR.get(), 4F, 1.1F);
        KotmFx.ring(this, position(), 8, 12, FxPalette.ORANGE);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 9)) KotmFx.fling(v, position(), 1.4, 0.5);
        fx("gust", position()).send();
    }

    private void land() {
        devLog("lands after " + flightTicks + " ticks");
        setNoGravity(false);
        this.entityData.set(FLYING, false);
        airClock = 300 + random.nextInt(140);
        diving = 0;
        if (carrying != null) { releaseAll(); carrying = null; }
    }

    /** Each server tick in the air: circles 12 out and 8 up, faces its quarry, holds still while a move plays; the dive drives itself. */
    private void fly(LivingEntity t) {
        flightTicks++;
        if (diving > 0) {
            diving--;
            if (diving > 8) {
                if (t != null && diving % 3 == 0) diveTo = diveTo.lerp(lead(t, diving - 8).add(0, 1.2, 0), 0.4);
                Vec3 to = diveTo.subtract(position());
                setDeltaMovement(to.scale(1.0 / Math.max(1, diving - 8)));
                if (t != null) faceNow(diveTo.x, diveTo.z);
            }
            if (diving == 8) {                                                    // the rake, at the bottom of the dive
                setDeltaMovement(Vec3.ZERO);
                strike(t, KotmStrike.of(null, 1, 0).band(-70, 70, 0, 6.5, -4, 4).live(3, true).damage(28).pierce().knock(1.4, 0.5, true).track(0, 0)
                        .onContact(b -> sound(SkewdanReg.ATTACK.get(), 3F, 0.8F)));
            }
            if (diving < 8) setDeltaMovement(getDeltaMovement().scale(0.5).add(0, 0.35, 0));   // and up again
            return;
        }
        if (carrying != null) {
            carryTick();
            return;
        }
        if (t == null || flightTicks > flightLength) {
            land();
            return;
        }
        orbit += 2.2;
        double a = Math.toRadians(orbit);
        Vec3 want = new Vec3(t.getX() + Math.cos(a) * 8, t.getY() + 6, t.getZ() + Math.sin(a) * 8);     // GROID 0.206: a short, low circle (it was 12 out, 8 up)
        Vec3 to = want.subtract(position());
        double max = isActing() ? 0.04 : 0.42;
        Vec3 v = to.length() > max ? to.normalize().scale(max) : to;
        setDeltaMovement(getDeltaMovement().scale(0.6).add(v.scale(0.4)));
        faceNow(t);
        if (flightTicks % 16 == 0) sound(SoundEvents.PHANTOM_FLAP, 3F, 0.5F);
    }

    /** flying_attack: it folds its wings and drops on its quarry, rakes, and climbs again. */
    private void diveRake(LivingEntity t) {
        faceNow(t);
        play("flying_attack", 22);
        diveTo = lead(t, 14).add(0, 1.2, 0);
        KotmFx.ring(this, diveTo, 4, 14, FxPalette.ORANGE);
        diving = 22;
        sound(SkewdanReg.ATTACK.get(), 4F, 0.8F);
    }

    private LivingEntity carrying;
    private int carryTicks;

    /**
     * The wing grab (k_wgrab: its feet and wing-hands shut at 12): it swoops low over the quarry; caught, it is carried up eleven blocks in a second
     * and a half and thrown down. Thirty harm done to it while it carries makes it drop the quarry where it is.
     */
    private void wingGrab(LivingEntity t) {
        faceNow(t);
        play("k_wgrab", 32);
        Vec3 over = lead(t, 12).add(0, 2.2, 0);
        KotmFx.ring(this, over.add(0, -2.2, 0), 3, 12, FxPalette.ORANGE);
        for (int i = 1; i <= 12; i++) {
            int k = i;
            after(i, () -> { setDeltaMovement(over.subtract(position()).scale(1.0 / Math.max(1, 13 - k))); hasImpulse = true; });
        }
        after(12, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(getX(), t.getY(), getZ()) > 4.5 * 4.5 || Math.abs(t.getY() - (getY() - 2)) > 4) return;
            KotmFx.hit(this, t, dmg(14), true);
            sound(SoundEvents.PHANTOM_BITE, 4F, 0.5F);
            carrying = t;
            carryTicks = 0;
            grip(t, 30, k -> position().add(0, -2.4, 0), 30, held -> {
                carrying = null;
                if (!t.isAlive()) return;
                if (held) {
                    fling(t, getLookAngle().x * 0.6, -1.6, getLookAngle().z * 0.6);       // thrown down from on high
                    KotmFx.hit(this, t, dmg(12), true);
                    sound(SkewdanReg.ROAR.get(), 4F, 1.2F);
                }
            });
        });
    }

    private void carryTick() {
        carryTicks++;
        fallDistance = 0;
        setDeltaMovement(getDeltaMovement().scale(0.5).add(0, carryTicks < 26 ? 0.42 : 0, 0));
        if (carryTicks % 6 == 0) sound(SoundEvents.PHANTOM_FLAP, 4F, 0.5F);
        if (!holding(carrying)) carrying = null;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AirClock", airClock);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        airClock = tag.contains("AirClock") ? tag.getInt("AirClock") : 300;
        setNoGravity(false);   // it never loads mid-flight
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hit = super.hurt(source, amount);
        if (hit && flying() && !level().isClientSide) {
            hurtInFlight += amount;
            if (hurtInFlight > getMaxHealth() * 0.1F) {   // struck out of the sky: it drops and is stunned a moment
                land();
                root(40);
                sound(SkewdanReg.HURT.get(), 4F, 0.7F);
            }
        }
        return hit;
    }

    /** The roar (4 seconds): the ground shakes and those near are slowed (a roar is not a blow: no harm in it). */
    private void roar() {
        play("roar", 80);
        root(70);
        sound(SkewdanReg.ROAR.get(), 5F);
        KotmFx.shake(server(), position(), 36, 1.0F, 40);
        after(24, () -> { for (LivingEntity v : KotmFx.around(level(), this, position(), 14)) v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, false)); });
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (flying()) {
            fly(target);
            return;
        }
        if (target != null && tickCount % 8 == 0 && !isActing()) carve(3, 7, 2.5F);
        if (target == null) return;
        airClock -= enraged() ? 2 : 1;
        boolean out = distanceTo(target) > 24 || target.getY() - getY() > 5;   // out of its reach on foot: it takes to the air
        if ((airClock <= 0 || out && airClock < 200) && onGround() && !isActing() && !isRooted()) takeoff();
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN);
    }

    @Override
    protected String defaultTexture() {
        return "skew";
    }

    @Override
    protected String walkAnim() {
        return "walking";
    }

    @Override
    protected String deathAnim() {
        return "dead";
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    public FxPalette palette() {
        return FxPalette.ORANGE;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 30.0D + target.getBbWidth();
    }

    @Override
    public SoundEvent getAmbientSound() {
        return SkewdanReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return SkewdanReg.HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return SkewdanReg.DEAD.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(SoundEvents.HOGLIN_STEP, 0.5F, 0.6F);
    }

    /** Tailstorm: two sweeps of the tail and a great slam. (clip g_tailstorm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void tailstorm(LivingEntity t) {
        faceNow(t);
        play("g_tailstorm", 54);
        root(52);
        after(9, () -> { KotmSig.cone(this, 12, 100, 30, 1.8, 0.5, 0, "tail_burst", 4, 1); });
        after(24, () -> { KotmSig.cone(this, 12, 100, 34, 1.8, 0.5, 0, "tail_burst", 4, 1); });
        after(47, () -> { KotmSig.slam(this, ahead(5, 0, 0), 9, 48, "tail_burst", 1.6F, 1.6, 1.0); });
    }

    /** Wingdrop: the wings draw everything in, then close like a hammer. (clip g_wingdrop, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void wingdrop(LivingEntity t) {
        faceNow(t);
        play("g_wingdrop", 38);
        root(36);
        after(10, () -> { KotmSig.pull(this, 14, 0.45); });
        after(32, () -> { KotmSig.slam(this, position(), 8, 52, "wing_burst", 1.7F, 1.6, 1.0); });
    }
}
