package com.groid.cinematics.added.kotm.vissiyah;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
 * GROID: Vissiyah, from Kaiju Calamity's boss form by kodyd: a 500 tick clock while it hunts, regeneration every 12 seconds, the end of the chain {@link VissiyahPhase} hatches. The tamed form's
 * beam and the rider's sky blasts go to the AI. The beam stops at its first solid block (the original set off a power 12 blast on all of its 90 steps each tick, too slow to keep), and aims at the
 * target (it had a rider's look). Not ported: taming, riding, flight (only a rider flew it), the red fog (it read a flag no client ever had), the camera shake, the drops, the theme.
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

    private int beam;

    public VissiyahEntity(EntityType<? extends VissiyahEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1995;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1750.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 36.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("sweep", this::sweep);
        moves.put("pyre_snatch", () -> { LivingEntity t = getTarget(); if (t != null) pyreSnatch(t); });
        moves.put("roar", this::roar);
        moves.put("skyblasts", this::skyBlasts);
        moves.put("slam", this::slam);
        moves.put("beam", this::startBeam);
        moves.put("quake", this::quake);
    }

    /**
     * GROID: the last of her line (docs/KOTM_OVERHAUL.md): a fight on the ground and in the air by turns, and a mother. The strafing run: she takes
     * off, crosses the field over the target breathing straight down, banks, crosses it again and lands hard, and the lanes she burned stay. Her tail
     * spines are loosed in a fan, stand where they land, and are called back through whatever is between. Her wing buffet throws everything toward the
     * nearest burning ground. Her young fight beside her, and whoever kills one has her at once. She mends herself behind her wings: break it (60 harm)
     * and she reels: the opening. Enraged, scorched earth: three passes.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("sweep", 10, 4, 60, 40, t -> { faceNow(t); sweep(); }));
        a.add(Attack.melee("slam", 10, 3, 80, 26, t -> { faceNow(t); slam(); }));
        a.add(Attack.melee("quake", 14, 2, 140, 40, t -> quake()).tag(KotmBeast.CROWD));
        a.add(Attack.melee("wing_buffet", 16, 4, 130, 30, t -> { faceNow(t); wingBuffet(); }).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("tail_spines", 8, 60, 6, 140, 30, this::tailSpines).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("spine_recall", 0, 64, 9, 60, 24, t -> spineRecall()).when(t -> standing() >= 2));
        a.add(Attack.ranged("strafing_run", 6, 70, 6, 260, 40, t -> strafingRun(t, 2)).tag(KotmBeast.ANTI_AIR|KotmBeast.GAP));
        a.add(Attack.ranged("atomic_breath", 10, 64, 4, 240, 92, t -> { play("k_breath", 92); fxOn("breath_charge", 3.6, 9.4, 0).send(); beamAt(3.6, 9.4, 18, 92, 2.0F, 72, 80, 1.3F); sound(VissiyahReg.ROAR.get(), 5F, 0.8F); }).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("pyre_snatch", 6, 50, 5, 420, 40, this::pyreSnatch).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("brood", 0, 50, 3, 500, 40, t -> brood(t)).when(t -> young.size() < 3));
        a.add(Attack.ranged("mending", 0, 70, 8, 600, 104, t -> mending()).when(t -> getHealth() < getMaxHealth() * 0.75F).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("scorched_earth", 0, 70, 8, 420, 40, t -> strafingRun(t, 3)).rage());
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
     * The strafing run: she climbs, flies a line through where the target stood breathing straight down (the ground under her burns and stays
     * burning), banks beyond it, and comes back across; after the last pass she drops where she is and lands hard.
     */
    private void strafingRun(LivingEntity t, int n) {
        passes = n;
        run = 1;
        runTicks = 0;
        Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        runFrom = position();
        runTo = t.position().add(dir.scale(24));
        setNoGravity(true);
        play("roar", 20);
        sound(VissiyahReg.ROAR.get(), 4F, 1.1F);
    }

    private void runTick(LivingEntity t) {
        runTicks++;
        fallDistance = 0;
        double ground = KotmFx.groundY(level(), getX(), getY(), getZ());
        if (run == 1) {                                   // climb
            setDeltaMovement(0, 0.75, 0);
            if (runTicks >= 20) { run = 2; runTicks = 0; }
        } else if (run == 2) {                            // a pass
            Vec3 d = new Vec3(runTo.x - getX(), 0, runTo.z - getZ());
            Vec3 v = d.normalize().scale(1.15);
            setDeltaMovement(v.x, Mth.clamp((ground + 15 - getY()) * 0.2, -0.5, 0.5), v.z);
            faceNow(runTo.x, runTo.z);
            Vec3 mouth = ahead(6, 6, 0);
            double gy = KotmFx.groundY(level(), mouth.x, mouth.y - 8, mouth.z);
            Vec3 burn = new Vec3(mouth.x, gy, mouth.z);
            if (runTicks % 3 == 0) KotmFx.beam(this, 0, 0, 0, 9, 1.8F, (float) Math.max(4, mouth.y - gy), 0, 0, palette()).fixed(mouth, getYRot(), 90);
            if (runTicks % 6 == 0) fx("burn", burn).send();     // a burning lane where the breath came down
            for (LivingEntity e : KotmFx.around(level(), this, burn, 3.4)) if (KotmFx.hit(this, e, dmg(8), true)) e.setSecondsOnFire(5);
            if (runTicks % 3 == 0) {
                KotmFx.zone(this, burn, 3.2, 260, 3, 6, palette());
                lanes.add(burn);
                if (lanes.size() > 60) lanes.remove(0);
                level().playSound(null, burn.x, burn.y, burn.z, net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
            }
            if (d.lengthSqr() < 9 || runTicks > 70 || horizontalCollision) {
                if (--passes > 0) {                       // bank: the next pass goes back over where the target is now
                    Vec3 over = t != null ? t.position() : runFrom, back = new Vec3(over.x - getX(), 0, over.z - getZ()).normalize();
                    runTo = over.add(back.scale(22));
                    runTicks = 0;
                } else { run = 3; runTicks = 0; }
            }
        } else {                                          // down
            setDeltaMovement(0, -1.3, 0);
            if (onGround() || getY() - ground < 0.6 || runTicks > 40) {
                run = 0;
                setNoGravity(false);
                play("k_slam", 20);
                for (LivingEntity e : KotmFx.around(level(), this, position(), 8)) if (KotmFx.hit(this, e, dmg(30), false)) KotmFx.fling(e, position(), 1.6, 0.8);
                KotmFx.crater(server(), position(), 4, 18);
                KotmFx.shake(server(), position(), 44, 1.6F, 18);
                sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
            }
        }
        hasImpulse = true;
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

    /** The wing buffet (k_buffet: the gust goes at 14): everything before her is thrown toward the nearest ground she has set burning, or straight away from her if none burns. */
    private void wingBuffet() {
        play("k_buffet", 30);
        root(26);
        after(14, () -> {
            sound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, 6F, 0.5F);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 20)) {
                if (Math.abs(bearing(v)) > 75) continue;
                KotmFx.hit(this, v, dmg(14), false);
                Vec3 to = lanes.stream().filter(l -> l.distanceToSqr(v.position()) < 30 * 30).min(java.util.Comparator.comparingDouble(l -> l.distanceToSqr(v.position()))).orElse(null);
                Vec3 d = to != null && to.distanceToSqr(v.position()) > 4 ? to.subtract(v.position()).multiply(1, 0, 1).normalize() : v.position().subtract(position()).multiply(1, 0, 1).normalize();
                fling(v, d.x * 2.6, 0.7, d.z * 2.6);
            }
            fx("buffet", position()).send();      // a wall of wind thrown off the wings
        });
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
            after(15, this::slam);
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
        if (beam > 0) beamTick();
        if (run >= 10) snatchTick(target != null && target.isAlive() ? target : null);
        else if (run != 0) runTick(target != null && target.isAlive() ? target : null);
        if (entityData.get(CARRYING) != (carried != null)) entityData.set(CARRYING, carried != null);
        if (entityData.get(STRAFING) != (run == 2)) entityData.set(STRAFING, run == 2);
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

    private void throwFrom(LivingEntity t, double horizontal, double vertical) {
        Vec3 d = t.position().subtract(position()).normalize();
        fling(t, d.x * horizontal * 0.5D, d.y * horizontal * 0.5D + vertical, d.z * horizontal * 0.5D);
    }

    /** attack_2: throws the target. */
    private void sweep() {
        play("attack_2", 40);
        after(10, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive()) return;
            if (t.distanceTo(this) > getBbWidth() * 0.5 + 9) return;      // GROID 0.205: a real blow, in reach only (it used to only shove)
            KotmFx.hit(this, t, dmg(28), false);
            throwFrom(t, 3.0D, 0.5D);
        });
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

    /** attack_3: 12 and thrown to all within 12, 12 ticks in. */
    private void slam() {
        play("attack_3", 25);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6, false, false));
        after(12, () -> {
            for (LivingEntity t : foes(12.0D)) {
                t.hurt(hit(), 12.0F);
                throwFrom(t, 3.0D, 3.0D);
            }
            fx("blast", position()).scale(1.5).send();
        });
    }

    /** attack_4: throws all within 20 skyward. */
    private void quake() {
        play("attack_4", 40);
        for (LivingEntity t : foes(20.0D)) throwFrom(t, 3.0D, 3.0D);
    }

    /** ability_fly (the rider's): small blasts just in front of it for almost four seconds. */
    private void skyBlasts() {
        play("ability_fly", 120);
        root(95);
        after(20, () -> {
            for (int i = 0; i < 75; i += 2) {
                after(i, () -> {
                    Vec3 l = getLookAngle();
                    blast(getX() + l.x * 4.0D, getY() + l.y * 4.0D, getZ() + l.z * 4.0D, 4.0F);
                });
            }
        });
    }

    /** ability (the tamed form's): three seconds of beam, 90 long, 30 magic a touch, burning what it lands on. */
    private void startBeam() {
        play("ability", 120);
        root(60);
        sound(VissiyahReg.ROAR.get(), 1.0F);
        beam = 60;
    }

    private void beamTick() {
        beam--;
        LivingEntity t = getTarget();
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = t != null ? t.getEyePosition(1.0F).subtract(eye).normalize() : getLookAngle().normalize();
        ServerLevel s = server();
        for (double d = 0.0D; d <= 90.0D; d++) {
            Vec3 p = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 0.5D, p.y - 0.5D, p.z - 0.5D, p.x + 0.5D, p.y + 0.5D, p.z + 0.5D), e -> e != this && !(e instanceof KotmBeast))) {
                e.hurt(damageSources().magic(), 30.0F);
            }
            if (d > 6.0D && !level().getBlockState(BlockPos.containing(p)).isAir()) {
                if (beam % 2 == 0) blast(p.x, p.y, p.z, 12.0F);
                break;
            }
        }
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
}
