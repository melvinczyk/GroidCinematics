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
    // GROID: its own colours for its effects (vfx/kotm/jetoxuwar/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF9A4A; }

    @Override
    public int vfxTint2() { return 0x7FE8FF; }

    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(JetOxuwarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(JetOxuwarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double SPRINT_FROM = 16.0D;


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
        moves.put("grapple_claw", () -> { LivingEntity t = getTarget(); if (t != null && !fistOut[0]) grapple(t); });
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
        entityData.define(MODE, 0);
    }

    /**
     * GROID: the pilot (docs/KOTM_OVERHAUL.md). Hit and run: it skates round the target on its jets and comes in on an afterburner dash that ends in the
     * kick. Its fists are rockets that leave the wrist, fly, and come home (one that meets a wall lies there a while): the arm that is away cannot punch.
     * A gun run from the air, once round the target; a sentry stance with a plated front; a lightning bolt called onto its own copper and carried in its
     * next three blows. Under a fifth of its health the captain bails and the mech fights on without a head: dumb, fast and heavy-handed.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("punch", 8, 4, 30, 20, t -> { faceNow(t); punch(); }).when(t -> !fistOut[0] && !fistOut[1]));
        a.add(Attack.melee("kick", 8, 4, 50, 22, t -> { faceNow(t); kick(12); }));
        a.add(Attack.melee("flurry", 8, 3, 80, 35, t -> { faceNow(t); flurry(); }).when(t -> !fistOut[0] && !fistOut[1]).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("launch", 8, 2, 100, 30, t -> { faceNow(t); launch(); }).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("afterburner", 5, 30, 7, 90, 22, this::afterburner).then("kick").tag(KotmBeast.GAP));
        a.add(Attack.ranged("rocket_fist", 6, 46, 6, 70, 22, this::rocketFist).when(t -> !dumb && (!fistOut[0] || !fistOut[1])).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("grapple_claw", 7, 30, 6, 160, 30, this::grapple).when(t -> !dumb && !fistOut[0]).tag(KotmBeast.GAP));
        a.add(Attack.ranged("gun_run", 6, 50, 4, 260, 104, this::gunRun).when(t -> !dumb).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("sentry", 16, 64, 3, 320, 134, this::sentry).when(t -> !dumb).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("lightning_rod", 0, 40, 3, 300, 34, t -> lightningRod()).when(t -> charge == 0));
        a.add(Attack.ranged("both_fists", 8, 46, 6, 200, 40, t -> { rocketFist(t); after(16, () -> { if (t.isAlive()) rocketFist(t); }); }).when(t -> !dumb && !fistOut[0] && !fistOut[1]).rage());
    }

    private final boolean[] fistOut = new boolean[2];
    private int charge, hover, sentry, dash, slugSide = 1;
    private double hoverAngle;
    private boolean dumb, ejected, orbiting;
    private Vec3 dashDir = Vec3.ZERO;
    private final java.util.Set<Integer> dashHit = new java.util.HashSet<>();

    @Override
    protected boolean brainFree() {
        return hover <= 0 && sentry <= 0 && dash <= 0 && zip <= 0 && swung == null;
    }

    @Override
    protected boolean ownMovement() {
        return orbiting || hover > 0 || dash > 0 || zip > 0 || swung != null;
    }

    @Override
    protected int attackGap() {
        return dumb ? 4 : 10;
    }

    @Override
    public float dmg(float base) {
        return super.dmg(base) * (dumb ? 1.3F : 1F);
    }

    /** A blow that landed on {@code v}: if the copper is charged, the charge goes into them (twice as hard if they are wet) and one of its three is spent. */
    private void shock(LivingEntity v) {
        if (charge <= 0 || v == null || !v.isAlive()) return;
        charge--;
        KotmFx.arc(this, position().add(0, 5, 0), v.getBoundingBox().getCenter(), dmg(v.isInWaterRainOrBubble() ? 24 : 12), 2, FxPalette.BLUE, null);
        level().playSound(null, v.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2F, 1.6F);
    }

    /**
     * The rocket fist (k_fist_r/k_fist_l: it leaves the wrist at 9): the right one if it is home, else the left. It flies at the target, turning after
     * it a little, strikes whatever it meets and goes on; after 34 ticks it turns for home. A wall stops it: it lies there for two and a half seconds.
     */
    private void rocketFist(LivingEntity t) {
        int k = !fistOut[0] ? 0 : 1;
        if (fistOut[k]) return;
        double side = k == 0 ? 1 : -1;
        String wrist = k == 0 ? "right_wrist" : "left_wrist";
        faceNow(t);
        play(k == 0 ? "k_fist_r" : "k_fist_l", 24);
        root(18);
        fistOut[k] = true;
        after(9, () -> {
            hideBone(wrist, true);
            sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.5F);
            Vec3 from = ahead(3.2, 5.6, side * 2.1);
            Vec3[] vel = {t.getBoundingBox().getCenter().subtract(from).normalize().scale(1.5)};
            int[] st = {0, 0};                         // 0 out, 1 lying where a wall stopped it, 2 coming home; the tick it stuck
            java.util.Set<Integer> struck = new java.util.HashSet<>();
            KotmFx.prop(this, "oxuwar_fist", from, 1.0F, 220).anim("fly").end(p -> fistHome(k, wrist)).tick(p -> {
                Vec3 at = p.position();
                if (st[0] == 0) {
                    LivingEntity tt = getTarget();
                    if (tt != null) vel[0] = vel[0].add(tt.getBoundingBox().getCenter().subtract(at).normalize().scale(0.09)).normalize().scale(1.5);
                    var h = level().clip(new net.minecraft.world.level.ClipContext(at, at.add(vel[0]), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
                    if (h.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                        p.setPos(h.getLocation());
                        st[0] = 1;
                        st[1] = p.tickCount;
                        p.anim("rest");
                        KotmFx.crater(server(), h.getLocation(), 1.6, 8);
                        KotmFx.shake(server(), h.getLocation(), 20, 0.8F, 8);
                        level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3F, 0.6F);
                    } else {
                        p.setPos(at.add(vel[0]));
                        if (p.tickCount > 34) st[0] = 2;
                    }
                    for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.4)) {
                        if (!struck.add(v.getId()) || !KotmFx.hit(this, v, dmg(26), true)) continue;
                        fling(v, vel[0].x * 1.1, 0.5, vel[0].z * 1.1);
                        shock(v);
                        level().playSound(null, v.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2F, 0.6F);
                    }
                } else if (st[0] == 1) {
                    if (p.tickCount - st[1] > 50) { st[0] = 2; p.anim("fly"); }
                    return;
                } else {
                    Vec3 d = ahead(1, 5.6, side * 2.1).subtract(at);
                    if (d.lengthSqr() < 9) { p.discard(); fistHome(k, wrist); return; }
                    vel[0] = d.normalize().scale(1.7);
                    p.setPos(at.add(vel[0]));
                }
                p.setYRot((float) (Mth.atan2(vel[0].x, vel[0].z) * Mth.RAD_TO_DEG));
                p.setXRot((float) (Mth.atan2(vel[0].y, vel[0].horizontalDistance()) * Mth.RAD_TO_DEG));
                Vec3 tail = p.position().subtract(vel[0].normalize().scale(1.8));
                if (p.tickCount == 1) fxOn(p, "fist_trail", 0, 0, 0).send();
            });
        });
    }

    // ---- the grapple claw ----------------------------------------------------------------------------------------------------------------------

    private int zip;
    private Vec3 zipTo = Vec3.ZERO;
    private LivingEntity swung;
    private static final net.minecraft.core.particles.DustParticleOptions CABLE = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.75F, 0.45F, 0.28F), 1.2F);

    /**
     * The grapple claw (k_hook): the right hand is a claw on a cable. Shot at the target, it flies straight (it does not turn as the fist does):
     * if it takes the target, the mech winds round twice with it on the end of the line and lets go, hurling it away; if it meets the ground or a
     * wall first, the mech reels itself in to that point on its jets and comes out of it with a kick. Either way, it is somewhere else after.
     */
    private void grapple(LivingEntity t) {
        faceNow(t);
        play("k_hook", 52);
        root(10);
        fistOut[0] = true;
        after(8, () -> {
            hideBone("right_wrist", true);
            sound(SoundEvents.CROSSBOW_SHOOT, 5F, 0.5F);
            Vec3 from = ahead(3.2, 5.6, 2.1);
            Vec3 vel = t.getBoundingBox().getCenter().subtract(from).normalize().scale(1.6);
            KotmFx.prop(this, "oxuwar_claw", from, 2.0F, 90).anim("open").motion(vel)
                    .tick(p -> { cable(p.position()); if (p.tickCount > 18 && swung == null && zip <= 0) clawHome(p); })
                    .hit(1.4, (p, v) -> catchWith(p, v))
                    .land(p -> {
                        p.anim("shut");
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2F, 1.3F);
                        zipTo = p.position();
                        zip = 26;
                        setNoGravity(true);
                        sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 4F, 0.8F);
                        p.tick(q -> { cable(q.position()); if (zip <= 0) clawHome(q); });
                    })
                    .end(this::clawHome);
        });
    }

    private void cable(Vec3 to) {
        Vec3 from = ahead(2.6, 5.6, 2.1), d = to.subtract(from);
        int n = (int) Math.min(40, d.length() / 0.7);
        for (int i = 1; i < n; i++) {
            Vec3 at = from.add(d.scale(i / (double) n)).add(0, -Math.sin(Math.PI * i / n) * 0.4, 0);
            server().sendParticles(CABLE, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    private void clawHome(com.groid.cinematics.added.kotm.fx.KotmPropEntity p) {
        if (!p.isRemoved()) p.discard();
        fistHome(0, "right_wrist");
    }

    /** Caught: wound round twice on the line, eight blocks out and rising, then thrown off the way it was going. */
    private void catchWith(com.groid.cinematics.added.kotm.fx.KotmPropEntity p, LivingEntity v) {
        if (swung != null) return;
        swung = v;
        p.anim("shut");
        p.setDeltaMovement(Vec3.ZERO);
        p.falling(0);
        KotmFx.hit(this, v, dmg(12), false);
        sound(SoundEvents.CHAIN_BREAK, 4F, 0.6F);
        double a0 = Math.atan2(v.getZ() - getZ(), v.getX() - getX());
        int[] k = {0};
        p.tick(q -> {
            LivingEntity w = swung;
            if (w == null || !w.isAlive()) { swung = null; clawHome(q); return; }
            int i = ++k[0];
            double an = a0 + (i < 6 ? 0 : (i - 6) / 32.0 * Math.PI * 4 * Math.min(1, (i - 6) / 8.0 + 0.4)), r = 8, y = getY() + 2 + Math.min(4, i * 0.15);
            Vec3 at = new Vec3(getX() + Math.cos(an) * r, y, getZ() + Math.sin(an) * r);
            if (w instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
            else w.setPos(at);
            w.setDeltaMovement(Vec3.ZERO);
            w.fallDistance = 0;
            q.setPos(at.add(0, 1, 0));
            cable(q.position());
            faceNow(at.x, at.z);
            if (i % 6 == 0) server().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, at.x, at.y + 1, at.z, 3, 0.2, 0.2, 0.2, 0.05);
            if (i >= 38) {                 // let go along the swing
                Vec3 tan = new Vec3(-Math.sin(an), 0, Math.cos(an));
                swung = null;
                KotmFx.hit(this, w, dmg(12), false);
                fling(w, tan.x * 2.6, 0.7, tan.z * 2.6);
                sound(SoundEvents.FIREWORK_ROCKET_BLAST, 4F, 0.6F);
                clawHome(q);
            }
        });
    }

    /** Reeled in to where the claw holds, on its jets; a kick if it comes out of it next to the target. */
    private void zipTick() {
        zip--;
        fallDistance = 0;
        Vec3 d = zipTo.subtract(position().add(0, 1, 0));
        if (d.lengthSqr() < 6 || zip <= 0 || horizontalCollision && d.lengthSqr() < 16) {
            zip = 0;
            setNoGravity(false);
            setDeltaMovement(getDeltaMovement().scale(0.3));
            LivingEntity t = getTarget();
            if (t != null && distanceTo(t) < 10) { faceNow(t); kick(6); }
            return;
        }
        setDeltaMovement(d.normalize().scale(1.4));
        hasImpulse = true;
        if (tickCount % 10 == 0) fxOn("jet", 0, 1, 0).dir(getDeltaMovement().scale(-1)).fixedDir().send();
    }

    private void fistHome(int k, String wrist) {
        if (!fistOut[k]) return;
        fistOut[k] = false;
        hideBone(wrist, false);
        sound(SoundEvents.ANVIL_PLACE, 2.5F, 0.7F);
    }

    /** A round of its guns: a slug flown straight from {@code from} at {@code at}. */
    private void slug(Vec3 from, Vec3 at, float damage) {
        KotmFx.prop(this, "oxuwar_slug", from, 1.6F, 50).motion(at.subtract(from).normalize().scale(2.0))
                .hit(0.9, (p, v) -> { if (KotmFx.hit(this, v, dmg(damage), true)) p.discard(); })
                .land(p -> {
                    fx("hit", p.position()).send();
                    p.discard();
                });
        level().playSound(null, from.x, from.y, from.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 2F, 1.8F);
    }

    /** The gun run: up on its jets (the k_hover loop), once round the target at height, both arms firing down at where it stands; then it drops. */
    private void gunRun(LivingEntity t) {
        hover = 100;
        hoverAngle = Math.atan2(getZ() - t.getZ(), getX() - t.getX());
        entityData.set(MODE, 1);
        setNoGravity(true);
        sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.4F);
    }

    private void hoverTick(LivingEntity t) {
        hover--;
        fallDistance = 0;
        if (t != null && hover > 8) {
            hoverAngle += Math.PI * 2 / 84;
            Vec3 want = new Vec3(t.getX() + Math.cos(hoverAngle) * 13, t.getY() + 10, t.getZ() + Math.sin(hoverAngle) * 13), d = want.subtract(position());
            setDeltaMovement(d.length() > 1.2 ? d.normalize().scale(1.2) : d);
            faceNow(t);
            if (hover < 90 && hover % 3 == 0) {
                slugSide = -slugSide;
                slug(ahead(2.5, 3.4, slugSide * 2.1), t.position().add((random.nextDouble() - 0.5) * 3, 0.3, (random.nextDouble() - 0.5) * 3), 5);
            }
        } else setDeltaMovement(0, -1.1, 0);
        hasImpulse = true;
        for (int i = -1; i <= 1; i += 2) {
            Vec3 j = ahead(-0.5, 0.2, i * 0.8);
            if (tickCount % 10 == 0) fx("jet", j).dir(new Vec3(0, -1, 0)).send();
        }
        if (hover <= 0 || (hover <= 8 && onGround())) {
            hover = 0;
            entityData.set(MODE, 0);
            setNoGravity(false);
            after(4, () -> {                              // it comes down hard
                play("k_slam", 20);
                for (LivingEntity v : KotmFx.around(level(), this, position(), 5)) if (KotmFx.hit(this, v, dmg(20), false)) { KotmFx.fling(v, position(), 1.0, 0.5); shock(v); }
                KotmFx.crater(server(), position(), 2.5, 10);
                KotmFx.shake(server(), position(), 26, 1.0F, 10);
                sound(SoundEvents.ANVIL_LAND, 4F, 0.5F);
            });
        }
    }

    /**
     * The sentry: it folds down into its turret pose and tracks the target, three rounds every half second, for six seconds or until the target is
     * on it. Folded, its front is plate: blows from before it are cut to a quarter, blows from behind count a third again.
     */
    private void sentry(LivingEntity t) {
        fx("sentry", position()).send();
        sentry = 130;
        entityData.set(MODE, 2);
        sound(SoundEvents.PISTON_CONTRACT, 4F, 0.5F);
    }

    private void sentryTick(LivingEntity t) {
        sentry--;
        root(2);
        if (t != null) {
            faceSlow(t, 5);
            if (sentry < 116 && sentry % 12 == 0 && Math.abs(bearing(t)) < 20)
                for (int i = 0; i < 3; i++) after(i * 2, () -> slug(ahead(2.2, 2.6, 0), t.getBoundingBox().getCenter().add((random.nextDouble() - 0.5) * 1.6, 0, (random.nextDouble() - 0.5) * 1.6), 6));
        }
        boolean close = t != null && distanceTo(t) < 6.5;
        if (sentry <= 0 || t == null || close) {
            sentry = 0;
            entityData.set(MODE, 0);
            sound(SoundEvents.PISTON_EXTEND, 4F, 0.5F);
            if (close) after(6, () -> kick(12));
        }
    }

    /** The lightning rod (k_rod: the bolt lands at 14): it calls a bolt onto its own raised fist. Whoever is touching it takes the bolt too; its next three blows carry it. */
    private void lightningRod() {
        fx("bolt", position().add(0, 30, 0)).to(position().add(0, 4, 0)).send(); fxOn("charged", 0, 0, 0).send();
        play("k_rod", 32);
        root(30);
        after(14, () -> {
            var bolt = EntityType.LIGHTNING_BOLT.create(level());
            if (bolt != null) {
                bolt.moveTo(getX(), getY(), getZ());
                bolt.setVisualOnly(true);
                level().addFreshEntity(bolt);
            }
            charge = 3;
            for (LivingEntity v : KotmFx.around(level(), this, position(), 6)) KotmFx.arc(this, position().add(0, 6, 0), v.getBoundingBox().getCenter(), dmg(14), 1, FxPalette.BLUE, null);
            KotmFx.shake(server(), position(), 30, 1.0F, 10);
        });
    }

    /** The afterburner: a lane is warned for 6 ticks, then it is through it on its jets, striking whatever is in the way and leaving the ground burning. */
    private void afterburner(LivingEntity t) {
        fxOn("dash", 0, 2, 0).send();
        faceNow(t);
        dashDir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        play("k_lunge", 24);
        root(6);
        KotmFx.lane(this, position(), getYRot(), Math.min(30, distanceTo(t) + 5), 4, 6, palette());
        after(6, () -> {
            dash = (int) Mth.clamp((distanceTo(t) + 3) / 1.9, 4, 14);
            dashHit.clear();
            sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.7F);
        });
    }

    private void dashTick() {
        dash--;
        setDeltaMovement(dashDir.x * 1.9, getDeltaMovement().y, dashDir.z * 1.9);
        hasImpulse = true;
        for (LivingEntity v : KotmFx.around(level(), this, ahead(2, 2, 0), 3.2)) {
            if (!dashHit.add(v.getId()) || !KotmFx.hit(this, v, dmg(22), false)) continue;
            KotmFx.fling(v, position(), 1.3, 0.6);
            shock(v);
        }
        if (dash % 2 == 0) KotmFx.zone(this, position(), 2.2, 80, 3, 4, palette());
        if (horizontalCollision) dash = 0;
    }

    /** Under a fifth of its health, once (k_eject: the seat goes at 10): the captain's pod leaves the head, and what is left fights without him. */
    private void eject() {
        ejected = true;
        hover = 0;
        sentry = 0;
        entityData.set(MODE, 0);
        setNoGravity(false);
        play("k_eject", 32);
        root(32);
        after(10, () -> {
            hideBone("head", true);
            dumb = true;
            sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 6F, 1.2F);
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 1.4F);
            KotmFx.prop(this, "oxuwar_pod", position().add(0, 7.4, 0), 2.0F, 90).anim("fly").fixedFacing(getYRot(), 0)
                    .motion(new Vec3((random.nextDouble() - 0.5) * 0.3, 0.9, (random.nextDouble() - 0.5) * 0.3))
                    .tick(p -> server().sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX(), p.getY() - 0.5, p.getZ(), 2, 0.1, 0.1, 0.1, 0.01));
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier("kotm pilotless", 0.6, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
        });
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (!level().isClientSide && sentry > 0 && s.getEntity() != null && s.getEntity() != this) {
            net.minecraft.world.entity.Entity e = s.getEntity();
            float want = (float) (Mth.atan2(e.getZ() - getZ(), e.getX() - getX()) * Mth.RAD_TO_DEG) - 90F;
            if (Math.abs(Mth.wrapDegrees(want - yBodyRot)) < 110) {
                amount *= 0.25F;
                sound(SoundEvents.ANVIL_PLACE, 2F, 1.5F);
            } else amount *= 1.33F;
        }
        return super.hurt(s, dumb ? amount * 1.25F : amount);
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
        int mode = entityData.get(MODE);
        if (mode == 1) return "k_hover";
        if (mode == 2) return "sentry";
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
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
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
        boolean inWater = isInWaterOrBubble();
        LivingEntity t = target != null && target.isAlive() ? target : null;
        // the pilot's in water buff
        if (inWater) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 10, 1, false, false));
        if (!ejected && getHealth() < getMaxHealth() * 0.2F) eject();
        if (hover > 0) hoverTick(t);
        if (sentry > 0) sentryTick(t);
        if (dash > 0) dashTick();
        if (zip > 0) zipTick();
        // its stance: round the target on its jets at kicking distance, never still
        orbiting = t != null && !dumb && hover <= 0 && sentry <= 0 && dash <= 0 && zip <= 0 && swung == null && !isActing() && !isRooted() && !inWater && onGround() && distanceTo(t) < getBbWidth() * 0.5 + 6
                && tickCount % 200 < 70;              // GROID 0.205: it circles at kicking distance now and then; the rest of the time it comes on
        if (orbiting) {
            orbit(t, getBbWidth() * 0.5 + 2.5, enraged() ? 0.4 : 0.32);
            faceSlow(t, 14);
            if (tickCount % 2 == 0) server().sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 3, 0.6, 0.1, 0.6, 0.01);
        }
        boolean run = orbiting || (isAggressive() && t != null && !inWater && !isActing() && distanceTo(t) > SPRINT_FROM);
        if (run && !orbiting) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 6, false, false));
        // a flag, not setSprinting: that adds 30% on top of the pilot's numbers
        entityData.set(RUNNING, run);
        // the pilot's oxuwar_air template (6 wide, 10 tall), through the chassis
        if (isAggressive() && !inWater && tickCount % 10 == 0) carve(3, 10, 3.0F);
    }

    /** Slowness 7 stops it dead for the length of the swing, as the original's did. */
    private void plant(int ticks) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false));
    }

    private boolean inReach(LivingEntity t) {
        return t != null && t.isAlive() && distanceTo(t) <= 9.5D;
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
            shock(t);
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
            shock(t);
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
