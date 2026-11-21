package com.groid.cinematics.added.kotm.grugantuar;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.fx.KotmPropEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Grugantuar (KOTM Grugantuar by Kody P). The original's AI timer, its numbers and its beam are kept; the moves only a rider could start (the three heavy sweeps, the jump, the
 * block) are given to the AI, so no animation is lost. Not ported: taming, riding, the totem, the upgrades (Anglopine skins), the iron and iron block healing.
 *
 * <p>Its fight is docs/beasts/KOTM.md's siege engine: mortar shells that may bury themselves as duds, which its own lasers, smash and Annihilator set
 * off; a piston fist down a lane; guns that make heat, and a vent at full heat in which it is hurt half again; a siege stance at range, plated in front.
 */
public class GrugantuarEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/grugantuar/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x9CFF5A; }

    @Override
    public int vfxTint2() { return 0xFF8A2E; }

    private static final int CYCLE = 519;
    private static final float MAX_HEALTH = 900.0F;

    private int clock;
    private int blockCooldown;
    private int blocking;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> SIEGE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(GrugantuarEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private int heat, venting, siegeFor, siegeRest, firingUntil, siegeHeld;
    private boolean allDuds;
    private final java.util.List<KotmPropEntity> duds = new java.util.ArrayList<>();

    public GrugantuarEntity(EntityType<? extends GrugantuarEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.moveControl = new com.groid.cinematics.added.kotm.SlowRotMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.MAX_HEALTH, MAX_HEALTH).add(Attributes.ARMOR, 12.0D).add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.ATTACK_DAMAGE, 34.0D).add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.ATTACK_KNOCKBACK, 0.5D).add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("jump", this::jump);
        moves.put("block", this::block);
        moves.put("pile_driver", () -> { LivingEntity t = getTarget(); if (t != null) pileDriver(t); });
        moves.put("siege_stride", () -> { LivingEntity t = getTarget(); if (t != null) siegeStride(t); });
        moves.put("slag_sweep", () -> { LivingEntity t = getTarget(); if (t != null) slagSweep(t); });
        moves.put("carpet_bomb", () -> { LivingEntity t = getTarget(); if (t != null) carpetBomb(t); });
        // states that are not the brain's to pick, for /groid kotm move and the autoshot
        moves.put("vent", this::vent);
        moves.put("spotter_flare", () -> { LivingEntity t = getTarget(); if (t != null) spotterFlare(t); });
        moves.put("siege", () -> { entityData.set(SIEGE, true); siegeFor = 0; siegeHeld = 100; });
        moves.put("duds", () -> { LivingEntity t = getTarget(); if (t != null) { allDuds = true; volley(t, 5, 12); after(40, () -> allDuds = false); } });
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the siege engine fights with its weight and its machinery. Up close its fists, each on its
     * pose's own contact frame and chained (the sweep into the launch into the piston fist), a two-fisted smash for whoever is round it or behind it,
     * an uppercut, a shove that throws the quarry across the field; the shoulder charge runs the quarry down. At range its rails fire slugs (modelled
     * darts with a real flight; a slug that passes a dud sets it off) and its mortar lobs shells; enraged, the rail cannon: one great slug down a
     * drawn line that goes through everything in it. The rail lasers and the Annihilator's beam are gone, and its vent no longer scalds with steam.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("hammerfall", "g_hammerfall", 0, 13, 7, 220, new double[] {0.6, 1.1, 1.6, 2.1}, "stamp", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("iron_march", "g_iron_march", 0, 16, 6, 240, new double[] {0.5, 0.95, 1.4, 1.85, 2.3}, "stamp", true, 0.9F, KotmBeast.CROWD));
        a.add(blow("sweep", 6, 16, sweepStrike()).when(this::inFront).then("launch"));
        a.add(blow("launch", 3, 40, launchStrike()).when(this::inFront).then("piston_fist").tag(KotmBeast.ANTI_AIR));
        a.add(blow("smash", 5, 30, smashStrike()).tag(KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(blow("uppercut", 4, 50, uppercutStrike()).when(this::inFront).tag(KotmBeast.PUNISH | KotmBeast.ANTI_AIR));
        a.add(blow("shove", 3, 60, shoveStrike()).when(this::inFront).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("pile_driver", 3, 40, 6, 300, 76, this::pileDriver).tag(KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(Attack.ranged("siege_stride", 4, 40, 6, 320, 64, this::siegeStride).tag(KotmBeast.CROWD | KotmBeast.GAP));
        a.add(Attack.ranged("slag_sweep", 3, 22, 4, 260, 48, this::slagSweep).when(this::inFront).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("carpet_bomb", 10, 60, 5, 420, 90, this::carpetBomb).when(t -> heat < 55));
        a.add(Attack.ranged("piston_fist", 3, 13, 6, 80, 32, this::pistonFist).tag(KotmBeast.PUNISH | KotmBeast.GAP));
        a.add(Attack.ranged("shoulder_charge", 6, 26, 6, 120, 46, this::overrun).when(this::inFront).then("smash").tag(KotmBeast.GAP));
        a.add(Attack.ranged("dud_punt", 6, 40, 7, 60, 31, this::dudPunt).when(t -> nearDud() != null));
        a.add(Attack.ranged("rail_slugs", 12, 60, 5, 200, 60, this::railSlugs).when(t -> heat < 60).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("rail_mortar", 14, 56, 4, 160, 48, t -> { faceNow(t); play("k_mortar", 48); root(48); volley(t, 8, 9); }).when(t -> heat < 75));
        a.add(Attack.ranged("spotter_flare", 16, 64, 3, 360, 40, this::spotterFlare).when(t -> (flare == null || flare.isRemoved()) && heat < 70).tag(KotmBeast.GAP));
        a.add(Attack.ranged("rail_cannon", 8, 60, 6, 500, 122, this::railCannon).rage().when(t -> heat < 45));
    }

    @Override
    protected double engageReach() {
        return 1.6;
    }

    /** attack5: the right fist swung across its front, right to left (contact 7). */
    private KotmStrike sweepStrike() {
        return KotmStrike.of("attack5", 16, 7).band(60, -60, 0, 6.8, -1, 7).live(3, true).damage(34).knock(1.1, 0.3, true).track(14, 0).step(0.3, 2, 4)
                .onContact(b -> sound(GrugantuarReg.SMASH.get(), 1.5F));
    }

    /** attack6: the left fist brought up under the quarry at the end of its wind (contact 27-29): up into the air. */
    private KotmStrike launchStrike() {
        return KotmStrike.of("attack6", 31, 27).band(-35, 35, 0, 6.5, -1, 9).live(3, false).damage(28).knock(0.4, 1.4, false).track(8, 0)
                .onContact(b -> sound(GrugantuarReg.UPPERCUT.get(), 1.5F));
    }

    /** attack2: both fists down into the ground all round its front and flanks (contact 7); any dud within ten goes off. */
    private KotmStrike smashStrike() {
        return KotmStrike.of("attack2", 16, 7).band(-120, 120, 0, 6.8, -1, 6).live(2, false).damage(38).knock(1.8, 0.6, false).track(10, 0).impact("smash", 0.9F)
                .onContact(b -> { sound(SoundEvents.GENERIC_EXPLODE, 1.5F); setOff(position(), 10); KotmFx.crater(server(), ahead(3, 0, 0), 1.8, 6); });
    }

    /** attack3: the uppercut, long in the winding (contact 28): what it meets goes up high. */
    private KotmStrike uppercutStrike() {
        return KotmStrike.of("attack3", 36, 28).band(-30, 30, 0, 6.3, -1, 9).live(2, false).damage(38).knock(0.2, 1.6, false).track(8, 0).step(0.25, 22, 5)
                .onContact(b -> { sound(GrugantuarReg.UPPERCUT.get(), 1.5F); sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.5F); });
    }

    /** attack4: both palms driven into the quarry (contact 22): thrown far. */
    private KotmStrike shoveStrike() {
        return KotmStrike.of("attack4", 31, 22).band(-45, 45, 0, 6.5, -1, 8).live(2, false).damage(18).knock(4.5, 1.0, false).track(10, 0)
                .onContact(b -> { sound(GrugantuarReg.PUSH.get(), 1.5F); sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F); });
    }

    /** Round it or behind it: the two-fisted smash all the way round (it does not turn for it). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("attack2", 16, 7).band(-180, 180, 0, 6.5, -1, 6).live(2, false).damage(38).knock(2.0, 0.7, false).track(0, 0).impact("smash", 1.0F)
                .onContact(b -> { sound(SoundEvents.GENERIC_EXPLODE, 1.5F); setOff(position(), 10); }));
    }

    private boolean inFront(LivingEntity t) {
        return Math.abs(bearing(t)) < 100;
    }

    @Override
    protected boolean brainFree() {
        return venting <= 0 && !sieging();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SIEGE, false);
    }

    public boolean sieging() {
        return entityData.get(SIEGE);
    }

    // ---- the piston fist ---------------------------------------------------------------------------------------------------------------------

    private static final double PISTON_REACH = 12.5;

    /** The right forearm driven out on its rod (k_piston: out at tick 13): a lane warned first, whoever is in it struck and carried to the end of the stroke. */
    private void pistonFist(LivingEntity t) {
        faceNow(t);
        play("k_piston", 32);
        root(32);
        float yaw = getYRot();
        KotmFx.lane(this, position(), yaw, PISTON_REACH + 1, 2.6, 12, palette());
        sound(SoundEvents.PISTON_CONTRACT, 3F, 0.5F);
        after(12, () -> {
            sound(SoundEvents.PISTON_EXTEND, 4F, 0.5F);
            sound(SoundEvents.ANVIL_LAND, 2.5F, 0.6F);
            KotmFx.shake(server(), position(), 26, 0.8F, 8);
            Vec3 dir = Vec3.directionFromRotation(0, yaw);
            for (LivingEntity v : foes(PISTON_REACH + 3)) {
                Vec3 d = v.position().subtract(position());
                double fwd = d.x * dir.x + d.z * dir.z, side = Math.abs(d.x * dir.z - d.z * dir.x);
                if (fwd < 0.5 || fwd > PISTON_REACH + 1 || side > 1.6 + v.getBbWidth() * 0.5 || d.y < -2 || d.y > 9) continue;
                if (!KotmFx.hit(this, v, dmg(34), true)) continue;
                double carry = Mth.clamp((PISTON_REACH + 2 - fwd) * 0.32, 0.8, 3.2);     // to the end of the stroke, wherever it was caught
                fling(v, dir.x * carry, 0.42, dir.z * carry);
            }
            fx("piston", ahead(2, 5, 1.6)).send();         // the stroke's recoil and the pressure wake down the lane
        });
        after(22, () -> sound(SoundEvents.PISTON_CONTRACT, 3F, 0.6F));
    }

    // ---- the overrun ---------------------------------------------------------------------------------------------------------------------------

    private int overrun;
    private Vec3 overrunDir = Vec3.ZERO;

    /** It lowers its shoulders and runs the target down: 36 ticks at a sprint down one line, whoever it meets struck and carried in front of it, soft blocks broken. */
    private void overrun(LivingEntity t) {
        faceNow(t);
        overrunDir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        KotmFx.lane(this, position(), getYRot(), Math.min(30, distanceTo(t) + 10), 4, 8, palette());
        sound(GrugantuarReg.PUSH.get(), 2.0F);
        play("k_shoulder", 46);
        overrunHit.clear();
        after(8, () -> overrun = 36);
    }

    private final java.util.Set<Integer> overrunHit = new java.util.HashSet<>();

    private void tickOverrun() {
        if (overrun <= 0) return;
        overrun--;
        LivingEntity t = getTarget();
        if (t != null) {        // it cannot turn much at a run: a late sidestep clears it
            Vec3 want = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
            overrunDir = overrunDir.add(want.subtract(overrunDir).scale(0.06)).normalize();
        }
        float yaw = (float) (Mth.atan2(overrunDir.z, overrunDir.x) * Mth.RAD_TO_DEG) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        setDeltaMovement(overrunDir.x * 0.82, getDeltaMovement().y, overrunDir.z * 0.82);
        hasImpulse = true;
        if (overrun % 4 == 0) {
            carve(2, 7, 3.0F);
            sound(SoundEvents.IRON_GOLEM_STEP, 4F, 0.5F);
            KotmFx.shake(server(), position(), 20, 0.5F, 5);
            for (LivingEntity v : KotmFx.around(level(), this, ahead(2.0, 2, 0), 3.6)) {
                if (Math.abs(bearing(v)) > 70 || !overrunHit.add(v.getId())) continue;
                if (KotmFx.hit(this, v, dmg(26), true)) fling(v, overrunDir.x * 1.8, 0.45, overrunDir.z * 1.8);
            }
        }
        if (horizontalCollision || (t != null && distanceTo(t) < 4)) overrun = 0;
    }

    // ---- the mortar and its duds -------------------------------------------------------------------------------------------------------------

    /** {@code n} shells from the rails, one every 4 ticks from the tenth, landing within {@code spread} of the target. */
    private void volley(LivingEntity t, int n, double spread) {
        heat += n * 4;
        firingUntil = age() + 12 + n * 4;
        for (int i = 0; i < n; i++) {
            int k = i;
            after(10 + i * 4, () -> { if (t.isAlive()) shell(t, k, spread); });
        }
    }

    /** One shell on a mortar's arc. One in three buries itself and ticks: a dud, set off by the lasers, a smash, the Annihilator, another dud, or 12 seconds. */
    private void shell(LivingEntity t, int k, double spread) {
        double ax = t.getX() + (random.nextDouble() - 0.5) * spread, az = t.getZ() + (random.nextDouble() - 0.5) * spread;
        shellAt(new Vec3(ax, KotmFx.groundY(level(), ax, t.getY(), az), az), k);
    }

    private void shellAt(Vec3 aim, int k) {
        Vec3 from = ahead(-1.5, 9.4, k % 2 == 0 ? 1.4 : -1.4);
        Vec3 d = aim.subtract(from);
        double flight = Mth.clamp(d.horizontalDistance() / 1.0, 18, 46), g = 0.05;
        KotmFx.ring(this, aim, 3.5, (int) flight, palette());
        KotmFx.prop(this, "mortar_shell", from, 2.2F, (int) flight + 320).anim("fly")
                .motion(new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight)).falling(g)
                .hit(1.2, (p, e) -> burst(p))
                .land(p -> {
                    if (duds.size() < 6 && (allDuds || random.nextInt(3) == 0)) {
                        duds.add(p.anim("dud"));
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.5F);
                        fx("hit", p.position().add(0, 0.3, 0)).dir(new Vec3(0, 1, 0)).send();   // a dud slams nose-down: sparks off its casing
                    } else burst(p);
                })
                .tick(p -> {
                    if (!p.landed()) return;
                    if (p.rested() >= 240) burst(p);
                    else if (p.rested() % (p.rested() > 180 ? 5 : 20) == 0)
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_HAT.get(), net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.8F);
                });
        fx("muzzle", from).dir(d).send();
        sound(SoundEvents.FIREWORK_ROCKET_BLAST, 4F, 0.5F);
    }

    private KotmPropEntity flare;

    /**
     * The spotter flare: a canister thrown high off the back that opens a canopy fourteen blocks over the target and drifts down after it for ten
     * seconds, while every second and a half a shell comes down where it hangs, wherever the target runs. An arrow or any shot that passes
     * through it brings it down. It is the one move of the Grugantuar's that does not need it to stand still.
     */
    private void spotterFlare(LivingEntity t) {
        faceNow(t);
        play("k_mortar", 40);
        root(30);
        heat += 12;
        after(14, () -> {
            if (!t.isAlive()) return;
            Vec3 from = ahead(-1.5, 10, 0);
            Vec3 top = t.position().add(0, 14, 0);
            sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.5F);
            int[] shots = {0};
            flare = KotmFx.prop(this, "grug_flare", from, 3.0F, 240).anim("drift").fixedFacing(0, 0);
            fxOn(flare, "flare", 0, -0.6, 0).send();      // its red burn and the sparks it sheds, riding it
            flare.tick(p -> {
                int a = p.tickCount;
                if (a <= 26) {                  // up and over, then the canopy catches
                    double u = a / 26.0;
                    Vec3 at = from.lerp(top, u).add(0, Math.sin(u * Math.PI) * 10, 0);
                    p.setPos(at);
                    if (a == 26) level().playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
                    return;
                }
                LivingEntity tt = getTarget();
                Vec3 at = p.position();
                if (tt != null) {               // drifts after the target, slower than it walks, and sinks
                    Vec3 d = new Vec3(tt.getX() - at.x, 0, tt.getZ() - at.z);
                    if (d.lengthSqr() > 0.01) at = at.add(d.normalize().scale(Math.min(0.11, d.length())));
                }
                double floor = KotmFx.groundY(level(), at.x, at.y, at.z);
                at = new Vec3(at.x, Math.max(floor + 3, at.y - 0.035), at.z);
                p.setPos(at);
                server().sendParticles(ParticleTypes.FLAME, at.x, at.y - 0.4, at.z, 3, 0.1, 0.05, 0.1, 0.02);
                server().sendParticles(ParticleTypes.SMOKE, at.x, at.y - 0.6, at.z, 2, 0.1, 0.1, 0.1, 0.01);
                if (a % 30 == 0 && heat < 96) {   // a shell where it hangs
                    heat += 3;
                    shellAt(new Vec3(at.x + (random.nextDouble() - 0.5) * 3, floor, at.z + (random.nextDouble() - 0.5) * 3), shots[0]++);
                }
                for (net.minecraft.world.entity.Entity e : level().getEntities(p, p.getBoundingBox().inflate(1.6),
                        e -> e instanceof net.minecraft.world.entity.projectile.Projectile pr && !(pr.getOwner() instanceof GrugantuarEntity))) {
                    e.discard();
                    shootDown(p);
                    return;
                }
            }).end(this::shootDown);
        });
    }

    private void shootDown(KotmPropEntity p) {
        if (p.isRemoved()) return;
        server().sendParticles(ParticleTypes.LAVA, p.getX(), p.getY(), p.getZ(), 12, 0.4, 0.4, 0.4, 0.1);
        level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_TWINKLE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
        p.discard();
        if (flare == p) flare = null;
    }

    /** A shell goes off: a live one where it lands, a dud bigger, with a ring, and taking the duds near it with it a moment later. */
    private void burst(KotmPropEntity p) {
        if (p.isRemoved()) return;
        boolean dud = duds.remove(p);
        Vec3 at = p.position();
        p.discard();
        KotmFx.blast(this, at, dud ? 5 : 3.5, dmg(dud ? 30 : 20), false, palette());
        KotmFx.crater(server(), at, dud ? 2.5 : 1.5, dud ? 10 : 5);
        KotmFx.shake(server(), at, 24, dud ? 1.0F : 0.6F, 10);
        if (!dud) return;
        KotmFx.wave(this, at, 9, 0.9, 1.8, 0, palette());      // the shell's shock, shown: the burst is the blow
        for (KotmPropEntity o : new java.util.ArrayList<>(duds)) if (o.position().distanceToSqr(at) < 49) after(5, () -> burst(o));
    }

    private KotmPropEntity nearDud() {
        KotmPropEntity best = null;
        for (KotmPropEntity o : duds) if (!o.isRemoved() && o.landed() && distanceToSqr(o) < 81 && (best == null || distanceToSqr(o) < distanceToSqr(best))) best = o;
        return best;
    }

    /** A dud near its feet is not wasted: it turns on it and drives it at the target with the push (attack4: the blow at 22), live this time. */
    private void dudPunt(LivingEntity t) {
        KotmPropEntity d = nearDud();
        if (d == null) return;
        faceNow(d.getX(), d.getZ());
        play("attack4", 31);
        root(26);
        sound(GrugantuarReg.PUSH.get(), 1.5F);
        after(22, () -> {
            if (d.isRemoved() || !t.isAlive()) return;
            duds.remove(d);
            Vec3 from = d.position().add(0, 1.2, 0), to = t.getBoundingBox().getCenter().subtract(from);
            double flight = Mth.clamp(to.horizontalDistance() / 1.9, 6, 22), g = 0.04;
            d.setPos(from);
            d.anim("fly").falling(g).hit(1.4, (p, e) -> punted(p)).land(this::punted).tick(p -> {})
                    .relaunch(new Vec3(to.x / flight, (to.y + 0.5 * g * flight * flight) / flight, to.z / flight));
            sound(SoundEvents.ANVIL_LAND, 3F, 0.7F);
            sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.5F);
        });
    }

    private void punted(KotmPropEntity p) {
        duds.add(p);        // so it bursts as a dud does: bigger, with its ring
        burst(p);
    }

    /** Sets off every dud within {@code r} of {@code at}, staggered. */
    private void setOff(Vec3 at, double r) {
        int i = 0;
        for (KotmPropEntity o : new java.util.ArrayList<>(duds)) if (o.position().distanceToSqr(at) < r * r) after(2 + 4 * i++, () -> burst(o));
    }

    // ---- the rails -------------------------------------------------------------------------------------------------------------------------------

    /**
     * The rails over its shoulders (k_rails): eight slugs, one every five ticks from the twelfth, the two rails by turns, each aimed at where the
     * quarry will be when it arrives. A slug strikes the first foe it meets, breaks the ground where it lands, and sets off any dud it passes.
     */
    private void railSlugs(LivingEntity t) {
        faceNow(t);
        play("k_rails", 60);
        root(56);
        heat += 40;
        firingUntil = age() + 56;
        for (int side = -1; side <= 1; side += 2) fxOn("rail_charge", 1.7, 5.6, side * 1.3).send();
        for (int i = 0; i < 8; i++) {
            int k = i;
            after(12 + i * 5, () -> {
                LivingEntity tt = getTarget() != null ? getTarget() : t;
                if (!tt.isAlive()) return;
                faceSlow(tt, 8);
                Vec3 from = ahead(1.7, 5.6, k % 2 == 0 ? 1.3 : -1.3);
                double flight = from.distanceTo(tt.position()) / 2.6;
                slug(from, lead(tt, (int) flight).add(0, tt.getBbHeight() * 0.5, 0), 2.6, 1.6F, dmg(22), false);
            });
        }
    }

    /** One slug from {@code from} at {@code at}: a modelled dart flying straight at {@code speed}; {@code pierce}: through everything in its line. */
    private void slug(Vec3 from, Vec3 at, double speed, float scale, float damage, boolean pierce) {
        Vec3 v = at.subtract(from).normalize().scale(speed);
        java.util.Set<Integer> struck = new java.util.HashSet<>();
        fx("muzzle", from).dir(v).send();
        sound(SoundEvents.FIREWORK_ROCKET_BLAST, pierce ? 6F : 3F, pierce ? 0.4F : 1.2F);
        KotmFx.prop(this, "grug_slug", from, scale, 60).anim("fly").motion(v)
                .tick(p -> {
                    for (KotmPropEntity o : new java.util.ArrayList<>(duds)) if (o.distanceToSqr(p) < 2.5 * 2.5) burst(o);
                })
                .hit(pierce ? 1.8 : 0.9, (p, e) -> {
                    if (!struck.add(e.getId())) return;
                    if (KotmFx.hit(this, e, damage, true)) KotmFx.fling(e, p.position().subtract(v), pierce ? 2.4 : 1.0, 0.4);
                    if (!pierce) p.discard();
                })
                .land(p -> {
                    KotmFx.crater(server(), p.position(), pierce ? 3.5 : 1.2, pierce ? 14 : 4);
                    fx(pierce ? "blast" : "hit", p.position()).scale(pierce ? 1.4 : 0.6).send();
                    for (LivingEntity e : KotmFx.around(level(), this, p.position(), pierce ? 4 : 1.5)) if (struck.add(e.getId())) KotmFx.hit(this, e, damage * 0.5F, false);
                    level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, pierce ? 4F : 1.5F, 0.6F);
                    p.discard();
                });
    }

    /**
     * The rail cannon (its own "ability" pose, the rails thrown forward and the punch at 4.4 s): three seconds in it stops turning and its line is drawn
     * on the ground; at 88 ticks one great slug goes down that line, through everything in it, and every dud it has laid goes off. It always ends at
     * full heat.
     */
    private void railCannon(LivingEntity t) {
        faceNow(t);
        play("ability", 122);
        root(122);
        sound(GrugantuarReg.ABILITY.get(), 2.0F);
        firingUntil = age() + 122;
        for (int i = 0; i < 60; i += 2) after(i, () -> { LivingEntity tt = getTarget(); if (tt != null) faceSlow(tt, 4F); });
        after(60, () -> {
            LivingEntity tt = getTarget() != null ? getTarget() : t;
            float yaw = getYRot();
            Vec3 from = ahead(2.2, 6.4, 0), aim = tt.getBoundingBox().getCenter();
            Vec3 flat = Vec3.directionFromRotation(0, yaw);
            double run = Math.max(6, aim.subtract(from).horizontalDistance());
            Vec3 to = from.add(flat.scale(run)).add(0, aim.y - from.y, 0);
            KotmFx.lane(this, position(), yaw, 60, 5, 28, palette());
            fxOn("annihilator_charge", 2.2, 6.4, 0).send();
            sound(SoundEvents.BEACON_POWER_SELECT, 5F, 0.5F);
            after(28, () -> {
                slug(ahead(2.2, 6.4, 0), to, 3.2, 3.4F, dmg(70), true);
                KotmFx.shake(server(), position(), 60, 1.6F, 20);
                setOff(position(), 200);
                heat = 100;
            });
        });
    }

    // ---- signature moves (docs/beasts/KOTM_OVERHAUL.md): clips added in tools/grugantuar_fk.py, effects from the vfx library ------------------------

    /** One blow of the pile driver or a stamp at {@code at}: the ring, the crater, whoever is within {@code r} struck and thrown. */
    private void slam(Vec3 at, double r, float damage, String effect, float scale) {
        fx(effect, at).scale(scale).send();
        KotmFx.crater(server(), at, r * 0.4, (int) (r * 2.5));
        KotmFx.shake(server(), at, 30, 1.2F, 14);
        sound(SoundEvents.GENERIC_EXPLODE, 3.5F, 0.6F);
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) if (KotmFx.hit(this, v, dmg(damage), true)) KotmFx.fling(v, at, 0.9, 0.7);
        setOff(at, r + 3);
    }

    /** Pile Driver: both fists raised and driven down into the ground three times, each blow reaching further, then one great blow to end. */
    private void pileDriver(LivingEntity t) {
        faceNow(t);
        play("g_pile_driver", 76);
        root(74);
        double[] r = {5, 7, 9, 12};
        float[] d = {30, 36, 42, 60};
        int[] at = {18, 30, 42, 58};
        for (int i = 0; i < 4; i++) {
            int k = i;
            after(at[i], () -> slam(ahead(3.5 + k, 0, 0), r[k], d[k], k == 3 ? "blast" : "smash", 0.8F + 0.25F * k));
        }
    }

    /** Siege Stride: three great stamps, right, left, right, each a step further on; every one throws a ring of heat and iron out under the quarry's feet. */
    private void siegeStride(LivingEntity t) {
        faceNow(t);
        play("g_siege_stride", 64);
        root(62);
        int[] at = {14, 28, 42};
        for (int i = 0; i < 3; i++) {
            int k = i;
            after(at[i], () -> {
                if (t.isAlive()) faceSlow(t, 10F);
                Vec3 foot = ahead(2.5 + k * 2.2, 0, k % 2 == 0 ? -2.2 : 2.2);
                slam(foot, 6 + 2 * k, 34 + 6 * k, "stamp", 1.0F + 0.25F * k);
            });
        }
    }

    /** Slag Sweep: the fist swung across its whole front, flinging molten slag that lies burning where it falls. */
    private void slagSweep(LivingEntity t) {
        faceNow(t);
        play("g_slag_sweep", 48);
        root(46);
        after(18, () -> {
            float yaw = getYRot();
            fxOn("slag_arc", 3.5, 6, 0).send();
            sound(SoundEvents.BLAZE_SHOOT, 3F, 0.5F);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 10)) {
                Vec3 off = v.position().subtract(position());
                double ang = Math.abs(Mth.wrapDegrees((float) (Math.toDegrees(Math.atan2(-off.x, off.z)) - yaw)));
                if (ang < 80 && KotmFx.hit(this, v, dmg(40), true)) { KotmFx.fling(v, position(), 1.4, 0.4); v.setSecondsOnFire(6); }
            }
            for (int i = 0; i < 7; i++) {
                double a = Math.toRadians(yaw + (i - 3) * 22), dist = 4.5 + (i % 2) * 3.5;
                Vec3 p = position().add(-Math.sin(a) * dist, 0, Math.cos(a) * dist);
                Vec3 g = new Vec3(p.x, KotmFx.groundY(level(), p.x, p.y + 3, p.z), p.z);
                after(2 + i, () -> {
                    fx("slag_pool", g).send();
                    for (int tick = 0; tick < 80; tick += 10)
                        after(tick, () -> { for (LivingEntity v : KotmFx.around(level(), this, g, 1.9)) if (KotmFx.hit(this, v, dmg(6), false)) v.setSecondsOnFire(3); });
                });
            }
        });
    }

    /** Carpet Bombardment: seven shells from the raised rails walk down a line from its own feet through the quarry and past it. */
    private void carpetBomb(LivingEntity t) {
        faceNow(t);
        play("g_carpet_bomb", 90);
        root(88);
        heat += 28;
        firingUntil = age() + 90;
        Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        double run = Math.max(8, Math.sqrt(distanceToSqr(t)));
        for (int i = 0; i < 7; i++) {
            int k = i;
            after(16 + i * 8, () -> {
                double dist = 5 + (run + 6 - 5) * k / 6.0;
                double x = getX() + dir.x * dist, z = getZ() + dir.z * dist;
                shellAt(new Vec3(x, KotmFx.groundY(level(), x, t.getY(), z), z), k);
            });
        }
    }

    // ---- heat, the vent, the siege -----------------------------------------------------------------------------------------------------------

    private void tickHeat() {
        if (venting > 0) {
            venting--;
            root(2);
            ServerLevel s = server();
            Vec3 back = Vec3.directionFromRotation(0, yBodyRot).scale(-1);
            if (venting > 10 && venting < 72 && venting % 6 == 0) sound(SoundEvents.FIRE_EXTINGUISH, 3F, 0.5F + random.nextFloat() * 0.2F);
            if (venting == 0) {
                heat = 0;
                if (enraged()) {          // it comes up out of the vent driving both fists into the ground all round it
                    LivingEntity t = getTarget();
                    strike(t, KotmStrike.of("k_stomp", 30, 14).band(-180, 180, 0, 9, -1, 6).live(2, false).damage(30).knock(2.0, 0.7, false).track(0, 0)
                            .impact("smash", 1.2F).onContact(b -> setOff(position(), 18)));
                }
            }
            return;
        }
        if (age() > firingUntil && tickCount % 4 == 0 && heat > 0) heat--;
        if (heat > 55 && tickCount % 4 == 0) {
            Vec3 at = ahead(-2.4, 9.5, random.nextBoolean() ? 1.4 : -1.4);
            server().sendParticles(heat > 80 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, at.x, at.y, at.z, 2 + (heat - 55) / 12, 0.3, 0.4, 0.3, 0.02);
        }
        if (heat >= 100 && !isActing()) vent();
    }

    /** Full heat: four seconds on one knee with the rails thrown open (k_vent), steam out of its back, every blow against it half again. */
    private void vent() {
        endSiege();
        venting = 80;
        play("k_vent", 80);
        root(80);
        sound(SoundEvents.LAVA_EXTINGUISH, 5F, 0.5F);
        sound(SoundEvents.IRON_GOLEM_DAMAGE, 4F, 0.5F);
        for (int side = -1; side <= 1; side += 2) fxOn("vent", -2.6, 7.2, side * 1.4).send();   // a sheet of steam out of each open rail
    }

    /**
     * The siege stance: with the target far off, or out of reach, it goes down on a stride (k_siege), stops walking, and shells twice as often until the
     * target comes inside 12 blocks, the heat fills, or 25 seconds pass. Deployed, blows from in front of it are cut to a third.
     */
    private void tickSiege(LivingEntity t) {
        if (siegeRest > 0) siegeRest--;
        if (!sieging()) {
            if (t == null || venting > 0 || isActing() || siegeRest > 0 || heat > 40) return;
            double d = distanceTo(t);
            // GROID 0.206: only when it cannot get at the quarry (up a height, or no way through): a quarry merely far off is walked down
            boolean out = t.getY() - getY() > 6 || (d > 14 && !getSensing().hasLineOfSight(t));
            if (!(out && d > 14)) return;
            entityData.set(SIEGE, true);
            siegeFor = 0;
            sound(SoundEvents.PISTON_EXTEND, 4F, 0.4F);
            sound(SoundEvents.ANVIL_LAND, 3F, 0.4F);
            KotmFx.shake(server(), position(), 20, 0.6F, 8);
            return;
        }
        root(3);
        if (siegeHeld > 0) siegeHeld--;
        if (t == null || !t.isAlive() || (distanceTo(t) < 12 && siegeHeld <= 0) || ++siegeFor > 500) {
            endSiege();
            return;
        }
        faceSlow(t, 2.5F);
        if (siegeFor % 56 == 20 && heat < 96) {
            play("k_siege_fire", 48);
            volley(t, 6, 11);
        }
    }

    private void endSiege() {
        if (!sieging()) return;
        entityData.set(SIEGE, false);
        siegeRest = 300;
    }

    /** What a blow is worth against it now: half again while it vents; a third from the front while it is deployed. */
    private float taken(DamageSource s, float amount) {
        if (venting > 0) return amount * 1.5F;
        if (sieging() && s.getSourcePosition() != null) {
            Vec3 to = s.getSourcePosition().subtract(position());
            float off = Mth.wrapDegrees((float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F - yBodyRot);
            if (Math.abs(off) < 75) {
                if (!level().isClientSide) sound(SoundEvents.ANVIL_PLACE, 1.5F, 1.6F);
                return amount * 0.34F;
            }
        }
        return amount;
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GREEN;
    }

    @Override
    protected String roarAnim() {
        return "g_enrage";
    }

    @Override
    protected String defaultTexture() {
        return "grugantuar";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (sieging()) return "k_siege";
        if (blocking > 0) return moving ? "block_walk" : "block";
        if (moving && isAggressive()) return "run";
        return super.loopAnim(moving);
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
    protected String birthAnim() {
        return "summoned";
    }

    @Override
    protected int birthAnimTicks() {
        return 65;
    }

    @Override
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) sound(GrugantuarReg.ATTACK.get(), 1.5F);
        return hit;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 36.0D;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || s.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud
                || s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.EXPLOSION)
                || s.is(DamageTypes.DRAGON_BREATH) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean guarded = blocking > 0;
        boolean r = super.hurt(s, taken(s, amount));
        if (!r || level().isClientSide) return r;
        // the rider's block, given to the AI: a heavy hit below half health raises the guard; struck hard again while it is up, it answers with the push
        if (amount >= 15.0F && blockCooldown <= 0 && getHealth() < getMaxHealth() / 2) block();
        else if (guarded && amount >= 10.0F && !isActing() && venting <= 0 && s.getEntity() instanceof LivingEntity l && distanceTo(l) < 8) {
            strike(l, shoveStrike());
        }
        return r;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        updateSkin();
        tickGuard();
        tickHeat();
        tickSiege(target);
        tickOverrun();
        duds.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (blockCooldown > 0) blockCooldown--;
        carve();
        if (target == null || !target.isAlive()) {
            clock = Math.max(0, clock - 2);
            return;
        }
        // the original's clock: fast in reach, slowly at a distance; each move fires once on its tick
        double d = distanceTo(target);
        boolean advance = d <= 8.0D || (d <= 16.0D ? random.nextFloat() < 0.25F : random.nextFloat() < 0.05F);
        if (!advance) return;
        clock = clock + 1 >= CYCLE ? 0 : clock + 1;
        if (legacyClock() && clock == 340 && d > 8.0D) jump();
    }

    /** The damage states, on the original's health lines. */
    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 300.0F ? "grugantuar" : hp >= 101.0F ? "grugantuar75" : hp >= 51.0F ? "grugantuar50" : "grugantuar25");
    }

    /** The original's grugair template: every half second it clears 5 wide, soft blocks only here. */
    private void carve() {
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(2, 7, 3.0F);
    }

    private void jump() {
        if (!onGround()) return;
        play("jump", 48);
        setDeltaMovement(getDeltaMovement().add(0.0D, 1.6D, 0.0D));
        hasImpulse = true;
    }

    /** The original's block: armour 50 and toughness 50, resistance, in the block loop; three seconds here (a rider held it). */
    private void block() {
        blocking = 60;
        blockCooldown = 400;
        setGuard(50.0D, 50.0D);
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 5, false, false));
    }

    private void tickGuard() {
        if (blocking > 0 && --blocking == 0) setGuard(12.0D, 0.0D);
    }

    private void setGuard(double armor, double toughness) {
        getAttribute(Attributes.ARMOR).setBaseValue(armor);
        getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(toughness);
    }
}
