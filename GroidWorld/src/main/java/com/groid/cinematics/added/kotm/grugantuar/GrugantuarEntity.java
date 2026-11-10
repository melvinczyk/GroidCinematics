package com.groid.cinematics.added.kotm.grugantuar;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmBeamEntity;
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
 * <p>Its fight is docs/KOTM_OVERHAUL.md's siege engine: mortar shells that may bury themselves as duds, which its own lasers, smash and Annihilator set
 * off; a piston fist down a lane; guns that make heat, and a vent at full heat in which it is hurt half again; a siege stance at range, plated in front.
 */
public class GrugantuarEntity extends KotmBeast {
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
    private final java.util.List<KotmBeamEntity> railBeams = new java.util.ArrayList<>();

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
        moves.put("smash", this::smash);
        moves.put("uppercut", this::uppercut);
        moves.put("push", this::push);
        moves.put("sweep", () -> sweep(40, false, false, false, "attack5"));
        moves.put("launch", () -> sweep(30, true, false, false, "attack6"));
        moves.put("drive", () -> sweep(45, false, true, false, "attack7"));
        moves.put("shove", () -> sweep(25, false, false, true, "attack7"));
        moves.put("jump", this::jump);
        moves.put("block", this::block);
        // states that are not the brain's to pick, for /groid kotm move and the autoshot
        moves.put("vent", this::vent);
        moves.put("spotter_flare", () -> { LivingEntity t = getTarget(); if (t != null) spotterFlare(t); });
        moves.put("siege", () -> { entityData.set(SIEGE, true); siegeFor = 0; siegeHeld = 100; });
        moves.put("duds", () -> { LivingEntity t = getTarget(); if (t != null) { allDuds = true; volley(t, 5, 12); after(40, () -> allDuds = false); } });
    }

    /**
     * GROID: the siege engine's moves (docs/KOTM_OVERHAUL.md). Up close its own blows, chained (sweep, launch, and the piston fist into whoever it launched);
     * a smash without turning for whoever gets behind it; at range the piston fist, the rail lasers and the mortar while its heat allows; enraged, the Annihilator.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("sweep", 7, 4, 50, 16, t -> { faceNow(t); sweep(40, false, false, false, "attack5"); }).when(this::inFront).then("launch"));
        a.add(Attack.melee("launch", 8, 2, 90, 30, t -> { faceNow(t); sweep(30, true, false, false, "attack6"); }).when(this::inFront).then("piston_fist"));
        a.add(Attack.melee("smash", 7, 4, 60, 16, t -> { faceNow(t); smash(); }).when(this::inFront));
        a.add(Attack.melee("rear_smash", 8, 14, 50, 16, t -> smash()).when(t -> !inFront(t)));     // it turns slowly: getting behind it is answered, not followed
        a.add(Attack.melee("uppercut", 7, 3, 70, 36, t -> { faceNow(t); uppercut(); }).when(this::inFront));
        a.add(Attack.melee("push", 7, 2, 70, 31, t -> { faceNow(t); push(); }).when(this::inFront));
        a.add(Attack.ranged("piston_fist", 4, 12, 6, 90, 32, this::pistonFist));
        a.add(Attack.ranged("overrun", 7, 26, 6, 130, 46, this::overrun).when(this::inFront).then("smash"));
        a.add(Attack.ranged("dud_punt", 6, 40, 9, 60, 31, this::dudPunt).when(t -> nearDud() != null));
        a.add(Attack.ranged("rail_lasers", 9, 60, 6, 220, 80, this::railLasers).when(t -> heat < 60));
        a.add(Attack.ranged("rail_mortar", 12, 56, 6, 140, 48, t -> { faceNow(t); play("k_mortar", 48); root(48); volley(t, 8, 9); }).when(t -> heat < 75));
        a.add(Attack.ranged("spotter_flare", 14, 64, 5, 360, 40, this::spotterFlare).when(t -> (flare == null || flare.isRemoved()) && heat < 70));
        a.add(Attack.ranged("annihilator", 8, 60, 7, 500, 122, this::annihilator).rage().when(t -> heat < 45));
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
                server().sendParticles(ParticleTypes.CRIT, v.getX(), v.getY() + 1, v.getZ(), 20, 0.4, 0.5, 0.4, 0.3);
            }
            Vec3 fist = ahead(PISTON_REACH, 5, 1.6);
            server().sendParticles(ParticleTypes.EXPLOSION, fist.x, fist.y, fist.z, 3, 0.6, 0.6, 0.6, 0);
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
        after(8, () -> overrun = 36);
    }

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
            for (LivingEntity v : KotmFx.around(level(), this, ahead(2.5, 2, 0), 3.2)) {
                if (KotmFx.hit(this, v, dmg(18), true)) fling(v, overrunDir.x * 1.5, 0.35, overrunDir.z * 1.5);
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
                        server().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, KotmFx.ground(level(), p.position())), p.getX(), p.getY() + 0.3, p.getZ(), 30, 0.6, 0.3, 0.6, 0.1);
                    } else burst(p);
                })
                .tick(p -> {
                    if (!p.landed()) return;
                    if (p.rested() >= 240) burst(p);
                    else if (p.rested() % (p.rested() > 180 ? 5 : 20) == 0)
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_HAT.get(), net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.8F);
                });
        server().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, from.x, from.y + 1, from.z, 6, 0.3, 0.3, 0.3, 0.02);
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
            flare.tick(p -> {
                int a = p.tickCount;
                if (a <= 26) {                  // up and over, then the canopy catches
                    double u = a / 26.0;
                    Vec3 at = from.lerp(top, u).add(0, Math.sin(u * Math.PI) * 10, 0);
                    p.setPos(at);
                    server().sendParticles(ParticleTypes.FLAME, at.x, at.y - 0.6, at.z, 2, 0.05, 0.05, 0.05, 0.01);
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
        KotmFx.wave(this, at, 9, 0.9, 1.8, dmg(12), palette());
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

    /** The two rails over its shoulders (k_rails), twin beams it traverses after the target: any dud a beam crosses goes off. */
    private void railLasers(LivingEntity t) {
        faceNow(t);
        play("k_rails", 80);
        root(80);
        heat += 45;
        firingUntil = age() + 80;
        after(12, () -> {
            railBeams.clear();
            railBeams.add(KotmFx.beam(this, 1.7, 5.6, 6, 66, 0.9F, 60, dmg(45), 1.8F, palette()).side(1.3));
            railBeams.add(KotmFx.beam(this, 1.7, 5.6, 6, 66, 0.9F, 60, dmg(45), 1.8F, palette()).side(-1.3));
        });
        for (int i = 12; i < 78; i += 2) after(i, () -> { LivingEntity tt = getTarget(); if (tt != null) faceSlow(tt, 2.2F); });
    }

    private void beamsOverDuds() {
        railBeams.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (duds.isEmpty()) return;
        for (KotmBeamEntity b : railBeams) {
            if (!b.burning()) continue;
            Vec3 from = b.position(), dir = b.dir();
            for (KotmPropEntity o : new java.util.ArrayList<>(duds)) {
                Vec3 d = o.position().subtract(from);
                double along = d.dot(dir);
                if (along > 0 && along < b.length() + 1 && d.subtract(dir.scale(along)).lengthSqr() < 2.2 * 2.2) burst(o);
            }
        }
    }

    /**
     * The Annihilator (its own "ability" pose, the rails thrown forward and the punch at 4.4 s): three seconds in it stops turning and its line is drawn on
     * the ground; at 88 ticks one great beam down that line for a second and a half, and every dud it has laid goes off. It always ends at full heat.
     */
    private void annihilator(LivingEntity t) {
        faceNow(t);
        play("ability", 122);
        root(122);
        sound(GrugantuarReg.ABILITY.get(), 2.0F);
        firingUntil = age() + 122;
        for (int i = 0; i < 60; i += 2) after(i, () -> { LivingEntity tt = getTarget(); if (tt != null) faceSlow(tt, 4F); });
        after(60, () -> {
            LivingEntity tt = getTarget() != null ? getTarget() : t;
            float yaw = getYRot();
            Vec3 from = ahead(2.2, 6.4, 0), to = tt.getBoundingBox().getCenter().subtract(from);
            float pitch = (float) -(Mth.atan2(to.y, Math.max(6, to.horizontalDistance())) * Mth.RAD_TO_DEG);
            KotmFx.lane(this, position(), yaw, 60, 5, 28, palette());
            sound(SoundEvents.BEACON_POWER_SELECT, 5F, 0.5F);
            after(28, () -> {
                KotmFx.beam(this, 2.2, 6.4, 0, 30, 2.6F, 64, dmg(90), 0, palette()).fixed(ahead(2.2, 6.4, 0), yaw, pitch);
                sound(SoundEvents.WARDEN_SONIC_BOOM, 6F, 0.6F);
                KotmFx.shake(server(), position(), 60, 1.6F, 30);
                setOff(position(), 200);
                heat = 100;
            });
        });
    }

    // ---- heat, the vent, the siege -----------------------------------------------------------------------------------------------------------

    private void tickHeat() {
        if (venting > 0) {
            venting--;
            root(2);
            ServerLevel s = server();
            Vec3 back = Vec3.directionFromRotation(0, yBodyRot).scale(-1);
            if (venting > 10 && venting < 72) {
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 at = ahead(-2.6, 7.2, side * 1.4), right = new Vec3(-back.z, 0, back.x).scale(-side);
                    for (int i = 0; i < 3; i++)     // a jet straight back out of each open rail, and one up and outward that can be seen from in front
                        s.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, back.x + random.nextGaussian() * 0.15, 0.25 + random.nextDouble() * 0.3, back.z + random.nextGaussian() * 0.15, 0.7);
                    for (int i = 0; i < 3; i++)
                        s.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 1.5, at.z, 0, right.x * 0.7 + random.nextGaussian() * 0.12, 0.9 + random.nextDouble() * 0.4, right.z * 0.7 + random.nextGaussian() * 0.12, 0.6);
                    s.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.x, at.y + 1, at.z, 0, right.x * 0.2, 0.6, right.z * 0.2, 0.3);
                }
                if (venting % 6 == 0) sound(SoundEvents.FIRE_EXTINGUISH, 3F, 0.5F + random.nextFloat() * 0.2F);
                if (venting % 10 == 0)
                    for (LivingEntity v : KotmFx.around(level(), this, ahead(-5, 3, 0), 4.5)) {     // the steam scalds whoever stands in it behind
                        KotmFx.hit(this, v, dmg(8), true);
                        v.setSecondsOnFire(3);
                    }
            }
            if (venting == 0) {
                heat = 0;
                if (enraged()) {
                    KotmFx.wave(this, position(), 18, 1.0, 2.4, dmg(24), palette());
                    KotmFx.shake(server(), position(), 30, 1.0F, 12);
                    setOff(position(), 18);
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
            boolean out = t.getY() - getY() > 6 || (getNavigation().isDone() && d > 14);
            if (d < 30 && !(out && d > 14)) return;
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
        return "summoned";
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
            faceNow(l);
            push();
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
        beamsOverDuds();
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
        if (legacyClock()) switch (clock) {
            case 84, 393 -> smash();
            case 120, 471 -> uppercut();
            case 144, 435 -> push();
            case 40, 300 -> sweepRoll();
            case 340 -> { if (d > 8.0D) jump(); }
            default -> {}
        }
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

    private void smash() {
        play("attack2", 15);
        sound(GrugantuarReg.SMASH.get(), 1.0F);
        after(11, () -> {
            double x = getX(), y = getY(), z = getZ();
            sound(SoundEvents.GENERIC_EXPLODE, 1.5F);
            setOff(position(), 10);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.EXPLOSION, x, y + 0.1D, z, 80, 2.5D, 0.2D, 2.5D, 0.05D);
            s.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), x, y + 0.1D, z, 120, 3.0D, 0.4D, 3.0D, 0.15D);
            for (int i = 0; i < 40; i++) {
                double a = Math.toRadians(i * 9);
                s.sendParticles(ParticleTypes.CLOUD, x + Math.cos(a) * 6.0D, y + 0.1D, z + Math.sin(a) * 6.0D, 2, 0.1D, 0.05D, 0.1D, 0.01D);
            }
            for (LivingEntity t : foes(6.0D)) {
                t.hurt(hit(), 40.0F);
                double dx = t.getX() - x, dz = t.getZ() - z, dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 0.0D) fling(t, dx / dist * 1.8D, 0.6D, dz / dist * 1.8D);
                s.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
            }
        });
    }

    private void uppercut() {
        play("attack3", 36);
        root(30);
        sound(GrugantuarReg.UPPERCUT.get(), 1.5F);
        after(30, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            double dx = getX() - t.getX(), dz = getZ() - t.getZ();
            if (Math.sqrt(dx * dx + dz * dz) > 6.0D) return;   // the original's 4, from its centre: too short for a body this wide
            sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.5F);
            sound(SoundEvents.GENERIC_EXPLODE, 0.7F);
            t.hurt(hit(), 40.0F);
            fling(t, t.getDeltaMovement().x, 1.15D, t.getDeltaMovement().z);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 35, 0.6D, 0.8D, 0.6D, 0.2D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, t.getX(), t.getY() + 1.0D, t.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.15D);
        });
    }

    private void push() {
        play("attack4", 31);
        sound(GrugantuarReg.PUSH.get(), 1.5F);
        after(22, () -> {
            LivingEntity t = getTarget();
            if (t == null || distanceTo(t) > 6.0D) return;
            sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F);
            sound(SoundEvents.GENERIC_EXPLODE, 0.7F);
            t.hurt(hit(), 15.0F);
            double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 0.0D) fling(t, dx / dist * 6.3D, 1.3D, dz / dist * 6.3D);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.CLOUD, t.getX(), t.getY() + 1.0D, t.getZ(), 40, 0.8D, 0.6D, 0.8D, 0.2D);
            s.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.15D);
        });
    }

    /** The rider's left-click sweeps: picked with its odds. */
    private void sweepRoll() {
        double r = random.nextDouble() * 100.0D;
        if (r < 55.0D) sweep(40, false, false, false, "attack5");
        else if (r < 70.0D) sweep(30, true, false, false, "attack6");
        else if (r < 85.0D) sweep(45, false, true, false, "attack7");
        else sweep(25, false, false, true, "attack7");
    }

    private void sweep(int damage, boolean knockup, boolean drive, boolean shove, String anim) {
        play(anim, anim.equals("attack5") ? 15 : 31);
        sound(anim.equals("attack5") ? GrugantuarReg.SMASH.get() : anim.equals("attack6") ? GrugantuarReg.UPPERCUT.get() : GrugantuarReg.PUSH.get(), 1.5F);
        after(10, () -> {
            for (LivingEntity t : foes(5.0D)) {
                if (t.isBlocking()) continue;
                t.hurt(hit(), damage);
                server().sendParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getY(), t.getZ(), 5, 1.0D, 1.0D, 1.0D, 0.6D);
                Vec3 look = getLookAngle();
                if (knockup) fling(t, 0.0D, 0.8D, 0.0D);
                if (drive) fling(t, look.x * 2.0D, look.y * 2.0D + 0.3D, look.z * 2.0D);
                if (shove) fling(t, look.x * 4.0D, look.y * 4.0D, look.z * 4.0D);
            }
        });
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
