package com.groid.cinematics.added.kotm.jetoxuwar;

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
 * GROID: Jet Oxuwar (Kaiju Calamity). Its numbers are kept. What a pilot did is given to the AI: the sprint, the punch, the swim, breaking through blocks. The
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
        moves.put("barrage", () -> { LivingEntity t = getTarget(); if (t != null) barrage(t); });
        moves.put("orbital", () -> { LivingEntity t = getTarget(); if (t != null) orbital(t); });
        moves.put("grapple_claw", () -> { LivingEntity t = getTarget(); if (t != null && !fistOut[0]) grapple(t); });
        moves.put("battle_cry", () -> play("battle_cry", 40));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(RUNNING, false);
        entityData.define(MODE, 0);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the pilot, up close. It comes straight on (it used to skate round its quarry and never
     * arrive) and fights with its fists and feet, each landing on its pose's own contact frame: a jab into a cross, a kick, an uppercut that throws
     * the quarry into the air, a flurry; a punch with its elbow jet lit behind it that steps it in and throws whatever it meets across the field; a
     * boost to the quarry's flank that comes out of the jets swinging; a jet-boosted leap that brings its whole weight down on the quarry. The
     * afterburner dash, the rocket fists (modelled, they fly and come home) and the grapple claw close any distance. Under a fifth of its health the
     * captain bails and what is left fights headless, faster and heavier. The lightning rod, the gun run and the sentry are gone.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.16}, "rocket_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("haymaker", "g_haymaker", 0, 10, 6, 200, new double[] {0.45, 1.73, 2.51}, null, false, 1.0F, KotmBeast.PUNISH));
        a.add(breath("jet_beam", 14, 70, 7, 240, 26, 56, 1.6F, 2.0F, 2.8F));
        a.add(Attack.ranged("barrage", 3, 10, 4, 260, 60, this::barrage).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("orbital", 8, 36, 3, 400, 48, this::orbital).tag(KotmBeast.CROWD));
        a.add(blow("jab", 6, 20, jab()).when(t -> !fistOut[1] && Math.abs(bearing(t)) < 60).then("cross"));
        a.add(blow("cross", 3, 30, cross()).when(t -> !fistOut[0] && Math.abs(bearing(t)) < 60).then("uppercut"));
        a.add(blow("kick", 5, 30, kick()).when(t -> Math.abs(bearing(t)) < 70));
        a.add(blow("uppercut", 4, 70, uppercut()).when(t -> Math.abs(bearing(t)) < 50).tag(KotmBeast.ANTI_AIR | KotmBeast.PUNISH));
        a.add(Attack.melee("flurry", jabReach(), 3, 90, 35, this::flurry).when(t -> !fistOut[0] && !fistOut[1] && Math.abs(bearing(t)) < 45).tag(KotmBeast.PUNISH));
        a.add(blow("jet_punch", 5, 80, jetPunch()).when(t -> !fistOut[0] && Math.abs(bearing(t)) < 40).tag(KotmBeast.GAP | KotmBeast.PUNISH));
        a.add(Attack.melee("flank_boost", 12, 4, 90, 24, this::flankBoost).when(t -> !fistOut[0] && !fistOut[1]).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("jet_slam", 3, 30, 5, 140, 40, this::jetSlam).tag(KotmBeast.GAP | KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("afterburner", 5, 30, 6, 90, 22, this::afterburner).then("kick").tag(KotmBeast.GAP));
        a.add(Attack.ranged("rocket_fist", 8, 46, 4, 90, 22, this::rocketFist).when(t -> !dumb && (!fistOut[0] || !fistOut[1])).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("grapple_claw", 7, 30, 5, 160, 30, this::grapple).when(t -> !dumb && !fistOut[0]).tag(KotmBeast.GAP));
        a.add(Attack.ranged("both_fists", 8, 46, 5, 200, 40, t -> { rocketFist(t); after(16, () -> { if (t.isAlive()) rocketFist(t); }); }).when(t -> !dumb && !fistOut[0] && !fistOut[1]).rage());
        a.add(Attack.ranged("twin_slam", 0, 30, 6, 200, 40, t -> { slamsLeft = 2; jetSlam(t); }).rage());
    }

    @Override
    protected double engageReach() {
        return 1.6;
    }

    /** attack_1: the jab (the fist goes out at tick 10, stepping in half a block). */
    private KotmStrike jab() {
        return KotmStrike.of("attack_1", 18, 10).band(-28, 28, 0, 7, -1, 8).live(2, false).damage(18).knock(0.7, 0.2, false).track(16, 4).step(0.25, 5, 4)
                .onContact(b -> sound(SoundEvents.IRON_GOLEM_ATTACK, 2F, 0.8F));
    }

    private double jabReach() {
        return jab().reachFromEdge(getBbWidth() * 0.5);
    }

    /** k_cross: the other fist across behind the turn of its torso (tick 9). */
    private KotmStrike cross() {
        return KotmStrike.of("k_cross", 20, 9).band(35, -25, 0, 7.4, -1, 8).live(3, true).damage(24).knock(1.3, 0.35, true).track(14, 4).step(0.3, 4, 4)
                .onContact(b -> sound(SoundEvents.IRON_GOLEM_ATTACK, 2.5F, 0.6F));
    }

    /** attack_3: the kick (tick 9). */
    private KotmStrike kick() {
        return KotmStrike.of("attack_3", 20, 9).band(-40, 40, 0, 6.8, -1, 4.5).live(2, false).damage(22).knock(2.0, 0.55, false).track(12, 0).step(0.2, 4, 4)
                .onContact(b -> sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.5F, 0.6F));
    }

    /** attack_4: the uppercut: up from under (tick 15); what it meets goes up into the air. */
    private KotmStrike uppercut() {
        return KotmStrike.of("attack_4", 30, 15).band(-30, 30, 0, 6.5, -1, 11).live(2, false).damage(26).knock(0.5, 1.7, false).track(12, 0).step(0.25, 10, 4)
                .onContact(b -> sound(SoundEvents.IRON_GOLEM_ATTACK, 3F, 0.5F));
    }

    /** attack_2: five jabs from tick 12, one every four ticks; each a light blow that finds its way past the grace of the last. */
    private void flurry(LivingEntity t) {
        play("attack_2", 35);
        root(32);
        sound(SoundEvents.IRON_GOLEM_ATTACK, 1.5F, 0.9F);
        for (int i = 0; i < 5; i++)
            strike(t, KotmStrike.of(null, 1, 12 + i * 4).band(-30, 30, 0, 6.8, -1, 8).live(1, false).damage(7).pierce().knock(0.25, 0.1, false).track(10, 0));
    }

    /**
     * k_jetpunch: the right fist drawn back with its elbow jet lit (0-0.55 s), then fired forward on the jet, the mech stepping in two and a half
     * blocks behind it (contact 0.65, tick 13): what it meets is thrown far.
     */
    private KotmStrike jetPunch() {
        return KotmStrike.of("k_jetpunch", 28, 13).band(-24, 24, 0, 7.6, -1, 8).live(2, false).damage(34).knock(3.0, 0.7, false).track(10, 0).step(0.85, 9, 4).pierce()
                .impact("hit", 0.9F).onContact(b -> {
                    sound(SoundEvents.FIREWORK_ROCKET_BLAST, 4F, 0.6F);
                    fxOn("jet", -0.5, 5.5, 2.4).dir(Vec3.directionFromRotation(0, yBodyRot).scale(-1)).fixedDir().send();
                });
    }

    /**
     * The flank boost: its jets throw it sideways round the quarry (a quarter turn about it, eight ticks), it comes out of the boost turning and
     * swings the cross into the quarry's side.
     */
    private void flankBoost(LivingEntity t) {
        double side = random.nextBoolean() ? 1 : -1;
        Vec3 c = t.position(), from = position().subtract(c);
        double r = Math.max(getBbWidth() * 0.5 + 3, Math.min(from.horizontalDistance(), 8)), a0 = Math.atan2(from.z, from.x);
        play("k_hover", 10);
        sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 4F, 1.2F);
        for (int i = 1; i <= 8; i++) {
            int k = i;
            after(i, () -> {
                double an = a0 + side * Math.PI / 2 * k / 8;
                Vec3 to = new Vec3(c.x + Math.cos(an) * r, getY(), c.z + Math.sin(an) * r);
                setDeltaMovement(to.subtract(position()).multiply(1, 0, 1).add(0, getDeltaMovement().y, 0));
                hasImpulse = true;
                faceNow(t);
                if (k % 3 == 0) fx("jet", position().add(0, 0.5, 0)).dir(new Vec3(Math.cos(an), 0, Math.sin(an)).scale(-side)).send();
            });
        }
        after(9, () -> { if (t.isAlive()) strike(t, cross()); });
    }

    private int slamsLeft;

    /**
     * The jet slam: up on its jets (MODE 1, the k_hover loop) and across to above where the quarry is going, then down on it under thrust: all within
     * six of where it lands is crushed and thrown (k_slam lands as it does); the ground breaks. Twice in a row enraged.
     */
    private void jetSlam(LivingEntity t) {
        hover = 30;
        hoverTo = lead(t, 18);
        entityData.set(MODE, 1);
        setNoGravity(true);
        setDeltaMovement(0, 1.1, 0);
        hasImpulse = true;
        KotmFx.ring(this, hoverTo, 6.5, 30, palette());
        sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 5F, 0.4F);
    }

    private Vec3 hoverTo = Vec3.ZERO;

    private void hoverTick(LivingEntity t) {
        hover--;
        fallDistance = 0;
        if (hover > 8) {
            if (t != null && hover % 5 == 0) hoverTo = hoverTo.lerp(lead(t, 10), 0.4);
            Vec3 want = new Vec3(hoverTo.x, KotmFx.groundY(level(), hoverTo.x, hoverTo.y, hoverTo.z) + 9, hoverTo.z), d = want.subtract(position());
            setDeltaMovement(d.length() > 1.5 ? d.normalize().scale(1.5) : d);
            if (t != null) faceNow(t);
        } else setDeltaMovement(0, -2.2, 0);
        if (hover == 20) play("k_slam", 36);       // its landing pose strikes 16 ticks in: about when it meets the ground
        hasImpulse = true;
        if (tickCount % 4 == 0) for (int i = -1; i <= 1; i += 2) fx("jet", ahead(-0.5, 0.2, i * 0.8)).dir(new Vec3(0, -1, 0)).send();
        if (hover <= 0 || (hover <= 8 && onGround())) {
            hover = 0;
            entityData.set(MODE, 0);
            setNoGravity(false);
            setDeltaMovement(Vec3.ZERO);
            root(20);
            strike(t, KotmStrike.of(null, 1, 0).band(-180, 180, 0, 6.5, -2, 9).live(2, false).damage(34).pierce().knock(1.8, 0.8, false).track(0, 0).impact("blast", 1.3F));
            KotmFx.crater(server(), position(), 2.8, 12);
            sound(SoundEvents.ANVIL_LAND, 4F, 0.5F);
            if (--slamsLeft > 0 && t != null && t.isAlive()) after(18, () -> jetSlam(t));
            else after(12, () -> { if (t != null && t.isAlive() && distanceTo(t) < 9) strike(t, kick()); });
        }
    }

    /** In under it or at its legs: its foot jets fire as it stamps (k_stomp lands at 14), a blast of heat and force all round it. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("k_stomp", 24, 13).band(-180, 180, 0, 6, -1, 9).track(0, 0).damage(Math.max(24, baseDamage())).knock(2.2, 0.8, false)
                .impact("blast", 1.0F).onContact(b -> {
                    sound(SoundEvents.FIREWORK_ROCKET_BLAST, 4F, 0.5F);
                    for (int i = -1; i <= 1; i += 2) fx("jet", ahead(0, 0.2, i * 1.2)).dir(new Vec3(0, -1, 0)).send();
                    for (LivingEntity v : KotmFx.around(level(), this, position(), getBbWidth() * 0.5 + 6)) v.setSecondsOnFire(3);
                }));
    }

    private final boolean[] fistOut = new boolean[2];
    private int hover, dash;
    private boolean dumb, ejected;
    private Vec3 dashDir = Vec3.ZERO;
    private final java.util.Set<Integer> dashHit = new java.util.HashSet<>();

    @Override
    protected boolean brainFree() {
        return hover <= 0 && dash <= 0 && zip <= 0 && swung == null;
    }

    @Override
    protected boolean ownMovement() {
        return hover > 0 || dash > 0 || zip > 0 || swung != null;
    }

    @Override
    protected int attackGap() {
        return dumb ? 4 : 10;
    }

    @Override
    public float dmg(float base) {
        return super.dmg(base) * (dumb ? 1.3F : 1F);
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
            if (t != null && distanceTo(t) < 10) strike(t, kick());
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
        }
        if (dash % 2 == 0) KotmFx.zone(this, position(), 2.2, 80, 3, 0, palette());      // its jets' scorch, harmless: the body is the blow
        if (horizontalCollision) dash = 0;
    }

    /** Under a fifth of its health, once (k_eject: the seat goes at 10): the captain's pod leaves the head, and what is left fights without him. */
    private void eject() {
        ejected = true;
        hover = 0;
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
        if (dash > 0) dashTick();
        if (zip > 0) zipTick();
        // GROID 0.206: no stance of circling: it comes on, sprinting from afar on its jets
        boolean run = isAggressive() && t != null && !inWater && !isActing() && distanceTo(t) > SPRINT_FROM;
        if (run) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 4, false, false));
        // a flag, not setSprinting: that adds 30% on top of the pilot's numbers
        entityData.set(RUNNING, run);
        // the pilot's oxuwar_air template (6 wide, 10 tall), through the chassis
        if (isAggressive() && !inWater && tickCount % 10 == 0) carve(3, 10, 3.0F);
    }

    /** Rocket Barrage: four jet punches, each landing further out and harder, the last a full burst. (clip g_barrage, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void barrage(LivingEntity t) {
        faceNow(t);
        play("g_barrage", 60);
        root(58);
        after(9, () -> { KotmSig.slam(this, ahead(4.5, 0, 0), 4, 24, "jet_blast", 0.9F, 1.0, 0.6); });
        after(24, () -> { KotmSig.slam(this, ahead(5.7, 0, 0), 4, 28, "jet_blast", 1.0F, 1.1, 0.6); });
        after(37, () -> { KotmSig.slam(this, ahead(6.9, 0, 0), 4.5, 32, "jet_blast", 1.1F, 1.2, 0.7); });
        after(53, () -> { KotmSig.slam(this, ahead(8, 0, 0), 6, 44, "jet_blast", 1.6F, 1.8, 0.9); });
    }

    /** Orbital Drop: it lights its jets and calls down eight rockets on the quarry, marked on the ground first, then one great one. (clip g_orbital, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void orbital(LivingEntity t) {
        faceNow(t);
        play("g_orbital", 48);
        root(46);
        after(8, () -> { fxOn("jet_flare", 0, 2, 0).send(); });
        after(14, () -> { KotmSig.rain(this, t.position(), 8, 9, 0, 3, "rocket_mark", "rocket_burst", 1.0F, 3.5, 30); });
        after(38, () -> { KotmSig.slam(this, t.position(), 8, 40, "rocket_burst", 1.6F, 1.5, 1.0); });
    }
}
