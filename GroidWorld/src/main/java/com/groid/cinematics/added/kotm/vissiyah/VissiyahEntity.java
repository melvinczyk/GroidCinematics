package com.groid.cinematics.added.kotm.vissiyah;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Vissiyah, from Kaiju Calamity's boss form by kodyd: the end of the chain {@link VissiyahPhase} hatches. The tamed form's beam and the rider's sky blasts are gone (0.206: they
 * were particles that harmed); she fights with claws, wings, tail and her own weight. Not ported: taming, riding, the red fog, the drops, the theme.
 */
public class VissiyahEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/vissiyah/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF4A1C; }

    @Override
    public int vfxTint2() { return 0xFFC24A; }

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> CARRYING = net.minecraft.network.syncher.SynchedEntityData.defineId(VissiyahEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> STRAFING = net.minecraft.network.syncher.SynchedEntityData.defineId(VissiyahEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STRAFING, false);
        entityData.define(CARRYING, false);
    }


    public VissiyahEntity(EntityType<? extends VissiyahEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1995;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.32D).add(Attributes.MAX_HEALTH, 1750.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 36.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("firestorm", () -> { LivingEntity t = getTarget(); if (t != null) firestorm(t); });
        moves.put("wingstorm", () -> { LivingEntity t = getTarget(); if (t != null) wingstorm(t); });
        moves.put("pyre_snatch", () -> { LivingEntity t = getTarget(); if (t != null) pyreSnatch(t); });
        moves.put("nova_beam", () -> { LivingEntity t = getTarget(); if (t != null) novaBeam(t); });
        moves.put("titan_stomp", () -> { LivingEntity t = getTarget(); if (t != null) titanStomp(t); });
        moves.put("ember_rain", () -> { LivingEntity t = getTarget(); if (t != null) emberRain(t); });
        moves.put("lava_beam", () -> { LivingEntity t = getTarget(); if (t != null) lavaBeam(t); });
        moves.put("roar", this::roar);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the last of her line, on the ground and from the air, with her body. A pounce that lands claws
     * first into a right-left rake; her wings brought down on what is before her; her tail cocked over her back and driven through the quarry, which
     * she holds pinned on it; her tail swept round for whoever is behind; and from the air, a climb, a glide over the quarry and a drop onto it that
     * crushes all under her and comes up raking. Her spines, the pyre snatch, her young and her mending are kept. Her breath and the strafing beam are
     * gone (they were particles that harmed).
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // CALAMITY_REDO.md: she is artillery, not a brawler: lava beams, walking fire bursts, the cyclone and the air, with her body only as an answer to a hugger
        a.add(Attack.ranged("lava_beam", 12, 70, 6, 150, 84, this::lavaBeam));
        a.add(Attack.ranged("firestorm", 6, 50, 6, 200, 50, this::firestorm).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("nova_beam", 0, 34, 5, 520, 112, this::novaBeam).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(Attack.ranged("titan_stomp", 0, 15, 7, 150, 56, this::titanStomp).tag(KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(Attack.ranged("ember_rain", 8, 55, 6, 300, 78, this::emberRain).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("wingstorm", 0, 40, 4, 320, 50, this::wingstorm).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(blow("wing_slam", 4, 80, wingSlam()).when(t -> Math.abs(bearing(t)) < 80).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(blow("tail_right", 5, 40, tailSweep(1)).when(t -> bearing(t) > 70).tag(KotmBeast.CROWD));
        a.add(blow("tail_left", 5, 40, tailSweep(-1)).when(t -> bearing(t) < -70).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("sky_crush", 20, 60, 4, 260, 40, t -> skyCrush(t, 1)).tag(KotmBeast.ANTI_AIR | KotmBeast.GAP));
        a.add(Attack.ranged("tail_spines", 10, 45, 4, 200, 30, this::tailSpines).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("spine_recall", 0, 64, 9, 60, 24, t -> spineRecall()).when(t -> standing() >= 2));
        a.add(Attack.ranged("pyre_snatch", 6, 50, 4, 420, 40, this::pyreSnatch).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("brood", 0, 50, 2, 600, 40, t -> brood(t)).when(t -> young.size() < 3));
        a.add(Attack.ranged("mending", 0, 70, 6, 600, 104, t -> mending()).when(t -> getHealth() < getMaxHealth() * 0.75F).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("twin_crush", 0, 70, 8, 360, 40, t -> skyCrush(t, 2)).rage());
    }

    @Override
    protected double engageReach() {
        return 7.0;
    }

    @Override
    protected boolean artillery() {
        return false;
    }

    private float base() {
        return baseDamage();
    }

    /** k_pounce: she crouches (0-0.4 s), springs forward seven blocks low over the ground, and lands claws first at 0.8 (tick 16). */
    private KotmStrike pounce() {
        return KotmStrike.of("k_pounce", 32, 16).band(-40, 40, 0, 9, -1, 12).live(3, false).damage(32).knock(1.2, 0.5, false).track(14, 0)
                .step(0.85, 8, 8).impact("blast", 1.0F)
                .onContact(b -> { sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 2.5F, 0.6F); KotmFx.crater(server(), ahead(5, 0, 0), 2.2, 8); });
    }

    /** k_claws, the right: raised (0-0.3 s), raked down and across her front at 0.45 (tick 9). */
    private KotmStrike clawRight() {
        return KotmStrike.of("k_claws", 26, 9).band(50, -25, 0, 9.5, -1, 12).live(3, true).damage(26).knock(0.9, 0.3, true).track(12, 4).step(0.3, 5, 4)
                .onContact(b -> sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.6F));
    }

    /** The left, at 0.75 (tick 15), left to right. */
    private KotmStrike clawLeft() {
        return KotmStrike.of(null, 26, 15).band(-50, 25, 0, 9.5, -1, 12).live(3, true).damage(26).knock(1.3, 0.45, true).track(10, 4)
                .onContact(b -> sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.8F));
    }

    private void claws(LivingEntity t) {
        strike(t, clawRight());
        strike(t, clawLeft());
    }

    /** k_wingslam: both wings hauled high (0-0.6 s) and brought down before her at 0.75 (tick 15): a third of a circle, out to fourteen. */
    private KotmStrike wingSlam() {
        return KotmStrike.of("k_wingslam", 32, 15).band(-75, 75, 2, 14, -1, 9).live(2, false).damage(30).knock(1.6, 0.25, false).track(8, 0).impact("buffet", 1.0F)
                .onContact(b -> {
                    sound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, 6F, 0.5F);
                    for (int i = -1; i <= 1; i += 2) KotmFx.crater(server(), ahead(9, 0, i * 7), 1.8, 6);
                })
                .onHit((b, v) -> {                     // swatted toward the nearest pyre of hers, if one burns
                    Vec3 to = lanes.stream().filter(l -> l.distanceToSqr(v.position()) < 30 * 30).min(java.util.Comparator.comparingDouble(l -> l.distanceToSqr(v.position()))).orElse(null);
                    if (to == null || to.distanceToSqr(v.position()) < 4) return;
                    Vec3 d = to.subtract(v.position()).multiply(1, 0, 1).normalize();
                    fling(v, d.x * 2.2, 0.6, d.z * 2.2);
                });
    }

    /**
     * k_impale: her tail cocked up over her back (0-0.7 s) and driven over her head into the ground before her at 0.85 (tick 17). What it goes
     * through is pinned on it for a second and a half (35 harm to her frees it), then thrown off as the tail is wrenched back out.
     */
    private KotmStrike impale() {
        return KotmStrike.of("k_impale", 36, 17).band(-18, 18, 5, 15, -1, 7).live(2, false).damage(36).pierce().knock(0, 0, false).track(9, 0)
                .impact("blast", 0.9F)
                .onContact(b -> { sound(net.minecraft.sounds.SoundEvents.TRIDENT_HIT_GROUND, 6F, 0.4F); KotmFx.crater(server(), ahead(11, 0, 0), 1.6, 6); })
                .onHit((b, v) -> {
                    if (holdingAny()) return;
                    Vec3 pin = v.position();
                    sound(net.minecraft.sounds.SoundEvents.TRIDENT_HIT, 5F, 0.5F);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
                    grip(v, 16, i -> pin, 35, held -> {
                        if (!v.isAlive()) return;
                        if (held) KotmFx.hit(this, v, dmg(14), true);
                        KotmFx.fling(v, position(), 1.0, 1.0);
                    });
                });
    }

    /** vis_tail: the tail wound the other way (0-0.4 s), then whipped round one flank to behind, live from tick 10 to 14. */
    private KotmStrike tailSweep(int side) {
        return KotmStrike.of(side > 0 ? "k_vtail_r" : "k_vtail_l", 28, 10).band(side * 60F, side * 180F, 3, 20, -1, 6).live(5, true).damage(32).pierce()
                .knock(2.2, 0.8, true).track(0, 0).onContact(b -> { sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F); KotmFx.shake(server(), position(), 30, 0.9F, 10); });
    }

    /** In under her: a stamp (k_stomp lands at 14) and her weight. Behind her: the tail on that side. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        if (behind) {
            strike(t, tailSweep(bearing(t) > 0 ? 1 : -1));
            return;
        }
        strike(t, KotmStrike.of("k_stomp", 26, 14).band(-180, 180, 0, 7, -1, 11).track(0, 0).damage(Math.max(30, base())).knock(1.9, 0.7, false)
                .impact("blast", 1.2F).onContact(b -> sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 3F, 0.6F)));
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> spines = new java.util.ArrayList<>();
    private final List<LivingEntity> young = new java.util.ArrayList<>();
    private final List<Vec3> lanes = new java.util.ArrayList<>();
    private int run, runTicks, passes, mend, reeling;
    private float mendHarm;
    private Vec3 runFrom = Vec3.ZERO, runTo = Vec3.ZERO;

    @Override
    protected boolean brainFree() {
        return run == 0 && mend <= 0 && reeling <= 0;
    }

    @Override
    protected boolean ownMovement() {
        return run != 0;
    }

    private int standing() {
        spines.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        return (int) spines.stream().filter(com.groid.cinematics.added.kotm.fx.KotmPropEntity::landed).count();
    }

    /**
     * The tail spines (k_spines: they leave the tail at 14): five in a fan, lobbed over her head. Each strikes what it meets on the way and stands
     * in the ground where it lands for fifteen seconds, humming, until {@link #spineRecall}.
     */
    private void tailSpines(LivingEntity t) {
        faceNow(t);
        play("k_spines", 30);
        root(26);
        after(14, () -> {
            sound(net.minecraft.sounds.SoundEvents.TRIDENT_THROW, 5F, 0.4F);
            Vec3 from = ahead(2, 15, 0);
            double dist = Math.max(10, distanceTo(t));
            for (int i = -2; i <= 2; i++) {
                Vec3 f = Vec3.directionFromRotation(0, getYRot() + i * 13);
                Vec3 aim = position().add(f.scale(dist + (i % 2 == 0 ? 0 : 4)));
                Vec3 d = new Vec3(aim.x, KotmFx.groundY(level(), aim.x, t.getY(), aim.z), aim.z).subtract(from);
                double flight = Mth.clamp(d.horizontalDistance() / 1.5, 12, 34), g = 0.06;
                KotmFx.ring(this, from.add(d), 2, (int) flight, palette());
                spines.add(KotmFx.prop(this, "vissiyah_spine", from, 2.6F, (int) flight + 300).anim("fly").falling(g)
                        .motion(new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight))
                        .hit(1.6, (p, v) -> { if (KotmFx.hit(this, v, dmg(20), false)) KotmFx.fling(v, p.position(), 0.6, 0.3); })
                        .land(p -> {
                            p.anim("hum");
                            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.4)) KotmFx.hit(this, v, dmg(18), false);
                            KotmFx.shake(server(), p.position(), 14, 0.5F, 6);
                            level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.TRIDENT_HIT_GROUND, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
                        }));
            }
        });
    }

    /** Calls the standing spines home (k_recall: they tear free at 10): each flies straight to her, through walls, through whoever stands between. */
    private void spineRecall() {
        play("k_recall", 24);
        root(20);
        after(10, () -> {
            sound(net.minecraft.sounds.SoundEvents.TRIDENT_RETURN, 5F, 0.5F);
            for (var p : new java.util.ArrayList<>(spines)) {
                if (p.isRemoved() || !p.landed()) continue;
                spines.remove(p);
                Vec3 start = p.position();
                int[] t0 = {p.tickCount};
                java.util.Set<Integer> struck = new java.util.HashSet<>();
                p.anim("fly").tick(q -> {
                    Vec3 home = position().add(0, 9, 0), d = home.subtract(q.position());
                    if (d.lengthSqr() < 20 || q.tickCount - t0[0] > 60) { q.discard(); return; }
                    Vec3 v = d.normalize().scale(1.8);
                    q.setPos(q.position().add(v));
                    q.setYRot((float) (Mth.atan2(-v.x, -v.z) * Mth.RAD_TO_DEG));      // it comes back butt first, as it stood
                    q.setXRot((float) (Mth.atan2(-v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG));
                    for (LivingEntity e : KotmFx.around(level(), this, q.position(), 2.2)) {
                        if (!struck.add(e.getId()) || !KotmFx.hit(this, e, dmg(24), true)) continue;
                        fling(e, v.x * 0.9, 0.4, v.z * 0.9);
                    }
                });
                KotmFx.debris(server(), start, KotmFx.ground(level(), start), new Vec3(0, 0.4, 0));
            }
        });
    }

    /**
     * The sky crush: she climbs on her wings (a second), glides over to above where the quarry is going (its ring warns where she will come down),
     * folds and drops onto it feet first: everything in under her is crushed (nine blocks round, the ground broken), and she comes up out of the
     * crater raking. {@code n} drops in a row enraged.
     */
    private void skyCrush(LivingEntity t, int n) {
        passes = n;
        run = 1;
        runTicks = 0;
        runTo = lead(t, 30);
        setNoGravity(true);
        play("roar", 20);
        sound(VissiyahReg.ROAR.get(), 4F, 1.1F);
    }

    private void runTick(LivingEntity t) {
        runTicks++;
        fallDistance = 0;
        double ground = KotmFx.groundY(level(), getX(), getY(), getZ());
        if (run == 1) {                                   // climb
            setDeltaMovement(0, 0.8, 0);
            if (runTicks >= 18) {
                run = 2;
                runTicks = 0;
                if (t != null) runTo = lead(t, 24);
                KotmFx.ring(this, runTo, 9, 34, palette());
            }
        } else if (run == 2) {                            // glide to over it
            if (t != null && runTicks % 6 == 0) runTo = runTo.lerp(lead(t, 12), 0.35);
            Vec3 d = new Vec3(runTo.x - getX(), 0, runTo.z - getZ());
            double len = d.length();
            Vec3 v = len > 1e-3 ? d.scale(Math.min(1.3, len) / len) : Vec3.ZERO;
            setDeltaMovement(v.x, Mth.clamp((ground + 16 - getY()) * 0.15, -0.4, 0.4), v.z);
            if (len > 1) faceNow(runTo.x, runTo.z);
            if (len < 1.5 || runTicks > 34) { run = 3; runTicks = 0; play("k_slam", 36); }
        } else if (runTicks <= 8) {                       // she folds her wings over it (k_slam's wind-up: the moment to get out from under)
            setDeltaMovement(0, 0.05, 0);
        } else {                                          // the drop: about eight ticks, so k_slam strikes (16 in) as she lands
            setDeltaMovement(getDeltaMovement().x * 0.5, -2.0, getDeltaMovement().z * 0.5);
            if (onGround() || getY() - ground < 0.6 || runTicks > 40) {
                setNoGravity(false);
                setDeltaMovement(Vec3.ZERO);
                landCrush(t);
                if (--passes > 0 && t != null && t.isAlive()) {
                    run = 1;
                    runTicks = -14;                       // a moment on the ground before she goes up again
                    setNoGravity(true);
                    return;
                }
                run = 0;
            }
        }
        hasImpulse = true;
    }

    /** Her landing: all in under her and round her crushed (k_slam lands as she does), and a rake as she comes up out of it. */
    private void landCrush(LivingEntity t) {
        KotmStrike crush = KotmStrike.of(null, 1, 0).band(-180, 180, 0, 9, -2, 12).live(2, false).damage(44).pierce().knock(1.8, 0.9, false).track(0, 0).impact("blast", 1.8F);
        strike(t, crush);
        root(16);
        KotmFx.crater(server(), position(), 4, 18);
        KotmFx.wave(this, position(), 14, 1.0, 1.4, 0, palette());      // its shock, shown: her weight is the blow
        sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
        if (t != null && t.isAlive() && passes <= 1) after(14, () -> { if (run == 0 && t.isAlive()) claws(t); });
    }

    // ---- the pyre snatch ----------------------------------------------------------------------------------------------------------------------

    private LivingEntity carried;
    private Vec3 pyreAt = Vec3.ZERO;
    private float carryHarm;

    /**
     * The pyre snatch: she spits a molten core well past the target, where it lands and drives up a ring of obsidian stakes over a burning crust
     * (the pyre stands fifteen seconds). Then she takes off, comes in low, takes the target in her feet, climbs and carries it out over the pyre and
     * lets go. Forty harm while she carries makes her drop it where she is; getting out from under her as she comes in is the other way out.
     */
    private void pyreSnatch(LivingEntity t) {
        faceNow(t);
        play("k_breath", 24);
        root(20);
        Vec3 away = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        double px = t.getX() + away.x * 14, pz = t.getZ() + away.z * 14;
        pyreAt = new Vec3(px, KotmFx.groundY(level(), px, t.getY() + 4, pz), pz);
        KotmFx.ring(this, pyreAt, 5, 30, palette());
        after(10, () -> {
            Vec3 mouth = ahead(5, 9, 0), d = pyreAt.subtract(mouth);
            double flight = 24, g = 0.06;
            sound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 5F, 0.4F);
            KotmFx.prop(this, "vissiyah_pyre", mouth, 0.6F, 30).falling(g).fixedFacing(0, 0)
                    .motion(new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight))
                    .tick(p -> server().sendParticles(ParticleTypes.LAVA, p.getX(), p.getY(), p.getZ(), 1, 0.2, 0.2, 0.2, 0))
                    .land(p -> { p.discard(); pyre(); });
            after(16, () -> {
                run = 10;
                runTicks = 0;
                carryHarm = 0;
                setNoGravity(true);
                sound(VissiyahReg.ROAR.get(), 4F, 1.2F);
            });
        });
    }

    private void pyre() {
        KotmFx.blast(this, pyreAt, 3, dmg(12), false, palette());
        KotmFx.shake(server(), pyreAt, 30, 0.8F, 10);
        level().playSound(null, pyreAt.x, pyreAt.y, pyreAt.z, net.minecraft.sounds.SoundEvents.BASALT_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
        Vec3 at = pyreAt;
        lanes.add(at);
        KotmFx.prop(this, "vissiyah_pyre", at, 3.2F, 300).anim("rise").fixedFacing(random.nextFloat() * 360, 0).tick(p -> {
            if (p.tickCount == 16) p.anim("burn");
            if (p.tickCount % 80 == 1) fx("burn", at).send();
            if (p.tickCount % 10 != 0) return;
            for (LivingEntity v : KotmFx.around(level(), this, at, 4.2)) {
                if (v.getY() > at.y + 4) continue;
                boolean fell = v.fallDistance > 4 || v.getDeltaMovement().y < -0.8;
                if (KotmFx.hit(this, v, dmg(fell ? 34 : 6), fell)) {
                    v.setSecondsOnFire(fell ? 10 : 4);
                    if (fell) { v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 3)); KotmFx.shake(server(), at, 20, 0.8F, 8); }
                }
            }
        }).end(p -> { lanes.remove(at); p.discard(); });
    }

    private void snatchTick(LivingEntity t) {
        runTicks++;
        fallDistance = 0;
        double ground = KotmFx.groundY(level(), getX(), getY(), getZ());
        if (run == 10) {                                   // up
            setDeltaMovement(0, 0.8, 0);
            if (runTicks >= 14) { run = 11; runTicks = 0; }
        } else if (run == 11) {                            // in low at the target
            if (t == null || runTicks > 70) { run = 3; runTicks = 0; return; }
            Vec3 d = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ());
            Vec3 v = d.lengthSqr() > 1e-4 ? d.normalize().scale(1.1) : Vec3.ZERO;
            setDeltaMovement(v.x, Mth.clamp((t.getY() + 1.5 - getY()) * 0.25, -0.9, 0.6), v.z);
            faceNow(t.getX(), t.getZ());
            if (d.lengthSqr() < 6.5 && Math.abs(t.getY() - getY()) < 4) {
                carried = t;
                run = 12;
                runTicks = 0;
                KotmFx.hit(this, t, dmg(10), false);
                sound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, 6F, 0.6F);
            }
        } else if (run == 12) {                            // carry it out over the pyre and climb
            if (carried == null || !carried.isAlive() || runTicks > 120) { drop(false); return; }
            Vec3 d = new Vec3(pyreAt.x - getX(), 0, pyreAt.z - getZ());
            Vec3 v = d.lengthSqr() > 1e-4 ? d.normalize().scale(Math.min(0.9, d.length() * 0.2 + 0.2)) : Vec3.ZERO;
            setDeltaMovement(v.x, Mth.clamp((pyreAt.y + 16 - getY()) * 0.12, -0.4, 0.6), v.z);
            if (d.lengthSqr() > 1) faceNow(pyreAt.x, pyreAt.z);
            if (carried instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(getX(), getY() - 2.2, getZ(), sp.getYRot(), sp.getXRot());
            else carried.setPos(getX(), getY() - 2.2, getZ());
            carried.setDeltaMovement(Vec3.ZERO);
            carried.fallDistance = 0;
            carried.hurtMarked = true;
            if (runTicks % 8 == 0) server().sendParticles(ParticleTypes.FLAME, getX(), getY() - 1, getZ(), 6, 0.5, 0.5, 0.5, 0.02);
            if (d.lengthSqr() < 2.5 && getY() > pyreAt.y + 12) drop(true);
        }
        hasImpulse = true;
    }

    /** Lets go of what she carries: over the pyre it is thrown straight down into it; otherwise it simply falls. Then she comes down. */
    private void drop(boolean onPyre) {
        LivingEntity v = carried;
        carried = null;
        run = 3;
        runTicks = 0;
        if (v == null) return;
        v.setDeltaMovement(0, onPyre ? -1.6 : 0, 0);
        v.hurtMarked = true;
        sound(VissiyahReg.ROAR.get(), 5F, onPyre ? 0.9F : 1.4F);
    }

    /** Two of her young hatch beside her. */
    private void brood(LivingEntity t) {
        play("roar", 40);
        for (int i = 0; i < 2; i++) after(10 + i * 5, () -> {
            var h = VissiyahReg.ONE.get().create(level());
            if (h == null) return;
            h.moveTo(ahead(3, 0, (random.nextDouble() - 0.5) * 8));
            h.setTarget(t);
            level().addFreshEntity(h);
            young.add(h);
            fx("blast", h.position()).scale(0.5).send();
        });
    }

    /** One of her young killed before her: she turns on the killer and is on them in a rush that ends in the slam. */
    private void broodGuard() {
        for (var it = young.iterator(); it.hasNext(); ) {
            LivingEntity y = it.next();
            if (y.isAlive()) continue;
            it.remove();
            if (y.isRemoved() && y.getRemovalReason() != net.minecraft.world.entity.Entity.RemovalReason.KILLED) continue;     // it grew into its next form
            LivingEntity killer = y.getKillCredit();
            if (killer == null || !killer.isAlive() || run != 0 || mend > 0 || reeling > 0) continue;
            setTarget(killer);
            faceNow(killer);
            sound(VissiyahReg.ROAR.get(), 6F, 1.3F);
            Vec3 d = new Vec3(killer.getX() - getX(), 0, killer.getZ() - getZ());
            double len = Math.max(0, d.length() - 6);
            KotmFx.lane(this, position(), getYRot(), len + 8, 7, 8, palette());
            root(8);
            after(8, () -> { setDeltaMovement(d.normalize().scale(Math.min(3.2, len / 6)).add(0, 0.3, 0)); hasImpulse = true; });
            after(8, () -> { LivingEntity k = getTarget(); if (k != null) strike(k, pounce()); });
        }
    }

    /**
     * Mending (k_mend): five seconds behind her folded wings, a hundredth of her health back every half second. Sixty harm done to her in that
     * time breaks it: nothing more is healed and she reels for three seconds, every blow counting half again.
     */
    private void mending() {
        mend = 100;
        mendHarm = 0;
        play("k_mend", 104);
        root(100);
        sound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE, 4F, 0.5F);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, reeling > 0 ? amount * 1.5F : amount);
        if (r && carried != null && !level().isClientSide && (carryHarm += amount) >= 40) drop(false);
        if (r && mend > 0 && !level().isClientSide) {
            mendHarm += amount;
            if (mendHarm >= 60) {
                mend = 0;
                reeling = 60;
                play("k_broken", 60);
                root(60);
                sound(VissiyahReg.HURT.get(), 5F, 0.6F);
                KotmFx.shake(server(), position(), 30, 1.0F, 10);
            }
        }
        return r;
    }

    @Override
    public FxPalette palette() {
        return FxPalette.RED;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "des_four";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(STRAFING)) return "k_strafe";
        if (entityData.get(CARRYING)) return "k_snatch";
        if (!onGround()) return "fly";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String deathAnim() {
        return "hurt";
    }

    @Override
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.EXPLOSION) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(4, 11, 3.0F);
        if (run >= 10) snatchTick(target != null && target.isAlive() ? target : null);
        else if (run != 0) runTick(target != null && target.isAlive() ? target : null);
        if (entityData.get(CARRYING) != (carried != null)) entityData.set(CARRYING, carried != null);
        if (entityData.get(STRAFING) != (run == 1 || run == 2)) entityData.set(STRAFING, run == 1 || run == 2);
        if (reeling > 0) reeling--;
        if (mend > 0) {
            mend--;
            if (mend % 10 == 0) {
                heal(getMaxHealth() * 0.01F);
                if (mend % 100 == 0) fxOn("mend", 0, 0, 0).send();
            }
        }
        broodGuard();
    }

    /** Roars: wither on the target, regeneration and strength to itself. */
    private void roar() {
        play("roar", 160);
        LivingEntity t = getTarget();
        if (t != null) t.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0));
        after(30, () -> sound(VissiyahReg.ROAR.get(), 1.0F));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return VissiyahReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return VissiyahReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return VissiyahReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(VissiyahReg.WALK.get(), 0.15F, 1.0F);
    }

    /** Lava Beam: she rears, her throat glows, and a beam of concentrated lava sweeps after the target for four seconds (it turns slowly: strafe it). */
    private void lavaBeam(LivingEntity t) {
        faceNow(t);
        play("g_lava_beam", 94);
        root(92);
        after(6, () -> KotmFx.beam(this, getBbWidth() * 0.5 + 2, getBbHeight() * 0.62, 26, 70, 1.8F, 80F, base() * 2.2F, 2.2F, FxPalette.ORANGE));
    }

    /** Firestorm: three lanes of pyre bursts run out from it (ahead, then both sides), and a last great pillar of fire where it lands. (clip g_firestorm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void firestorm(LivingEntity t) {
        faceNow(t);
        play("g_firestorm", 50);
        root(48);
        after(10, () -> { KotmSig.lane(this, 0, 36, 4, 2, 0, "pyre_burst", 1.0F, 2.6, 26); });
        after(26, () -> { KotmSig.lane(this, 0.5, 32, 4, 2, 0, "pyre_burst", 1.0F, 2.6, 26);KotmSig.lane(this, -0.5, 32, 4, 2, 0, "pyre_burst", 1.0F, 2.6, 26); });
        after(41, () -> { KotmSig.slam(this, ahead(6, 0, 0), 7, 44, "pyre_burst", 1.8F, 1.4, 0.9); });
    }

    /**
     * Wing Cyclone (CALAMITY_REDO.md): she beats her wings and a fire tornado, 9 blocks across at its rim and 14 high, stands up beside her and drifts at
     * her quarry for seven seconds, drawing in and lifting what it catches and burning it as it spins. It is a swarm of flame sprites (KSwarm), not a shell.
     */
    private void wingstorm(LivingEntity t) {
        faceNow(t);
        play("g_wingstorm", 50);
        root(48);
        after(14, () -> {
            Vec3 at = ahead(5, 0, 0);
            KotmFx.vortex(this, at, 6F, 14F, 0.16F, 140, base() * 0.8F, FxPalette.ORANGE);
            KotmFx.shake((ServerLevel) level(), at, 24, 0.5F, 18);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 4F, 0.5F);
        });
    }

    /** Nova Beam (g_nova_beam): wings spread, the light builds for 1.4 s, then the beam swings a full circle round her in 3.9 s (she turns with it). */
    private void novaBeam(LivingEntity t) {
        faceNow(t);
        play("g_nova_beam", 110);
        root(108);
        KotmFx.shake(server(), position(), 50, 0.6F, 28);
        after(6, () -> KotmFx.beam(this, getBbWidth() * 0.5 + 2, getBbHeight() * 0.62, 28, 106, 1.7F, 46F, base() * 1.5F, 2.2F, FxPalette.ORANGE).spinning(4.6F));
    }

    /** Titan Stomp (g_titan_stomp): right foot then left driven down at 14 and 30 ticks, each loosing a ring of pyre bursts and a crushing blow under her. */
    private void titanStomp(LivingEntity t) {
        faceNow(t);
        play("g_titan_stomp", 54);
        root(52);
        after(14, () -> { KotmSig.slam(this, position(), 7, 30, "blast", 1.3F, 1.8, 0.9); KotmSig.ring(this, 8, 7, 0, 1, "pyre_burst", 0.9F, 2.6, 24); });
        after(30, () -> { KotmSig.slam(this, position(), 9, 34, "blast", 1.6F, 2.0, 1.0); KotmSig.ring(this, 12, 10, 0, 1, "pyre_burst", 1.1F, 3.0, 28); });
    }

    /** Ember Rain (g_ember_rain): she beats her wings and fire falls on her quarry, each burst marked then landing where it stands NOW (sixteen, one every three ticks). */
    private void emberRain(LivingEntity t) {
        faceNow(t);
        play("g_ember_rain", 76);
        root(74);
        for (int i = 0; i < 16; i++) {
            int mark = 18 + i * 3;
            after(mark, () -> {
                if (!t.isAlive()) return;
                double a = random.nextDouble() * Math.PI * 2, d = random.nextDouble() * 7;
                Vec3 p = lead(t, 16).add(Math.cos(a) * d, 0, Math.sin(a) * d);
                Vec3 g = new Vec3(p.x, KotmFx.groundY(level(), p.x, p.y + 3, p.z), p.z);
                KotmFx.ring(this, g, 2.6, 14, palette());
                after(14, () -> KotmSig.slam(this, g, 2.8, 22, "pyre_burst", 1.0F, 0.6, 0.9));
            });
        }
    }
}
