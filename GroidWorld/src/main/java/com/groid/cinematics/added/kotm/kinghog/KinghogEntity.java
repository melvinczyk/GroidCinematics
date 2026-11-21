package com.groid.cinematics.added.kotm.kinghog;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * GROID: the Kinghog (Hog Kong of KOTM Kaiju Calamity, by kodyd). The original's attack clock, its weakness out of the Nether and its turning of everything nearby are kept. What only a
 * rider or owner could start goes to the AI: the feral beat, the roar key, the mount punch, the sprint, the trample. Not ported: taming, riding, sitting, the netherite skin (an item), the gauntlet drop.
 */
public class KinghogEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/kinghog/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF3B2E; }

    @Override
    public int vfxTint2() { return 0xFFB13B; }

    private static final int CYCLE = 381;
    /** The rider's bar filled by 0.1 a tick to 100: the beat waits as long. */
    private static final int RAGE_READY = 1000;
    private static final double CHARGE_FROM = 24.0D;

    private int clock;
    private int rage;
    private int forcedCharge;

    public KinghogEntity(EntityType<? extends KinghogEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1962;
        this.setMaxUpStep(3.0F);
        this.moveControl = new com.groid.cinematics.added.kotm.SlowRotMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 950.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.ATTACK_DAMAGE, 34.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 12.0D).add(Attributes.ATTACK_KNOCKBACK, 8.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("swing", this::swing);
        moves.put("club", () -> { LivingEntity t = getTarget(); if (t != null) club(t); });
        moves.put("roar", this::roar);
        moves.put("fling", this::fling);
        moves.put("ferral", this::ferral);
        moves.put("bellow", this::bellow);
        moves.put("beat", this::beat);
        moves.put("punch", this::punch);
        moves.put("charge", () -> forcedCharge = 40);
        moves.put("chest_beat", this::chestBeat);
        moves.put("quake_drum", () -> { LivingEntity t = getTarget(); if (t != null) quakeDrum(t); });
        moves.put("anvil_toss", () -> { LivingEntity t = getTarget(); if (t != null) anvilToss(t); });
        moves.put("skullcrack", () -> { LivingEntity t = getTarget(); if (t != null) skullcrack(t); });
        moves.put("nether_rend", () -> { LivingEntity t = getTarget(); if (t != null) netherRend(t); });
    }

    /**
     * GROID: the brawler (docs/beasts/KOTM.md). Everything is its fists and its weight: a jab, cross, overhand chain, each a fist's own hit; a grab that beats
     * the target on the ground twice before throwing it; a bull rush that breaks soft walls and is stopped cold by hard ones (it sits stunned: the opening);
     * a pillar torn from the ground and thrown, which stands where it lands until one of its own blows shatters it; a chest beat that is a stack of rage each
     * time. Enraged, the rampage: three rushes on end.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("pound", "g_pound", 0, 14, 7, 220, new double[] {0.6, 1.1, 1.55, 2.2}, "lava_burst", true, 1.1F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("tantrum", "g_tantrum", 0, 11, 6, 200, new double[] {0.5, 0.8, 1.1, 1.4, 1.7, 2.0}, "quake", false, 0.7F, KotmBeast.CROWD));
        a.add(Attack.melee("jab", 8, 7, 30, 13, this::jab).then("cross"));
        a.add(Attack.melee("cross", 9, 2, 50, 15, this::cross).then("overhand"));
        a.add(Attack.melee("overhand", 10, 3, 70, 36, this::overhand).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("grab_beat", 7, 4, 150, 62, this::grabBeat).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("fling", 7, 2, 80, 16, t -> { faceNow(t); fling(); }).then("bull_rush").tag(KotmBeast.GUARD));     // it throws you, then comes after you
        a.add(blow("backhand", 3, 50, backhand()).when(t -> Math.abs(bearing(t)) < 80));      // GROID 0.206: its second swing hits (it used to wait on a melee goal it no longer has)
        a.add(Attack.melee("chest_beat", 26, 3, 240, 44, t -> chestBeat()).when(t -> stacks < 4));
        a.add(Attack.ranged("bull_rush", 6, 48, 7, 110, 56, this::bullRush).tag(KotmBeast.GAP));
        a.add(Attack.melee("club", 11, 4, 260, 70, this::club).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("pillar_toss", 9, 52, 5, 130, 38, this::pillarToss).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("quake_drum", 3, 40, 6, 300, 66, this::quakeDrum).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("anvil_toss", 8, 52, 5, 260, 56, this::anvilToss).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("skullcrack", 6, 40, 5, 340, 76, this::skullcrack).tag(KotmBeast.GAP));
        a.add(Attack.ranged("nether_rend", 4, 36, 5, 380, 70, this::netherRend));
        a.add(Attack.ranged("rampage", 6, 48, 8, 320, 150, t -> { rampage = 2; bullRush(t); }).rage());
    }

    private int stacks, rush, stunned, rampage;
    private Vec3 rushDir = Vec3.ZERO;
    private final java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> pillars = new java.util.ArrayList<>();

    @Override
    protected boolean brainFree() {
        return stunned <= 0 && rush <= 0;
    }

    /** Every chest beat makes every blow a tenth heavier. */
    @Override
    public float dmg(float base) {
        return super.dmg(base) * (1F + 0.1F * stacks);
    }

    /** Whoever is within {@code r} of a fist at ({@code fwd} ahead, {@code side} to its right, chest high) is struck and thrown ({@code out} along its facing, {@code up}). */
    private boolean fist(double fwd, double side, double r, float damage, double out, double up, double across) {
        Vec3 at = ahead(fwd, 3.5, side), dir = Vec3.directionFromRotation(0, yBodyRot), right = new Vec3(-dir.z, 0, dir.x);
        boolean any = false;
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) {
            if (!KotmFx.hit(this, v, dmg(damage), true)) continue;
            fling(v, dir.x * out + right.x * across, up, dir.z * out + right.z * across);
            fx("punch", v.position().add(0, 1, 0)).dir(v.position().subtract(position())).send();
            any = true;
        }
        sound(KinghogReg.HIT.get(), 1.5F);
        shatterNear(at, r + 1.5);
        return any;
    }

    private void jab(LivingEntity t) {
        faceNow(t);
        play("attack_1", 13);
        after(6, () -> fist(5, 1.5, 4.5, 20, 0.5, 0.15, 0));
    }

    private void cross(LivingEntity t) {
        faceNow(t);
        play("attack_3", 15);
        after(7, () -> fist(5, -1.5, 5, 26, 0.6, 0.3, 1.1));
    }

    /** Both fists from overhead (k_slam: down at 15): the ground breaks where they land, whoever is under them is driven into it. */
    private void overhand(LivingEntity t) {
        faceNow(t);
        play("g_overhand", 36);
        root(30);
        after(15, () -> {
            Vec3 at = ahead(5, 0, 0);
            for (LivingEntity v : KotmFx.around(level(), this, at, 5.5)) {
                if (!KotmFx.hit(this, v, dmg(42), true)) continue;
                fling(v, 0, -1.2, 0);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4, false, false));     // knocked flat
            }
            KotmFx.crater(server(), at, 3.5, 16);
            fx("quake", at).send();      // the third blow breaks the ground
            KotmFx.shake(server(), at, 34, 1.4F, 16);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
            shatterNear(at, 7);
        });
    }

    /**
     * Its grab, no other beast's: within reach it snatches the target up (k_grab), beats it on the ground twice, each a crater, and throws it. Out of
     * reach the hand closes on nothing and it is left open for the length of the move.
     */
    private void grabBeat(LivingEntity t) {
        faceNow(t);
        play("g_grab_beat", 58);
        root(60);
        after(10, () -> {
            if (!t.isAlive() || distanceTo(t) - getBbWidth() * 0.5 > 6.5) return;
            sound(KinghogReg.HIT.get(), 2F);
            for (int i = 0; i < 44; i++) {
                int k = i;
                after(i, () -> {
                    if (!t.isAlive()) return;
                    double cyc = (k % 18) / 18.0;                              // up over 12 ticks, down in 6: twice
                    double up = k >= 36 ? 6 : cyc < 0.66 ? 1 + 6 * (cyc / 0.66) : 7 - 7 * ((cyc - 0.66) / 0.34);
                    Vec3 at = ahead(getBbWidth() * 0.5 + 2, Math.max(0.2, up), 0);
                    if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                    else t.setPos(at);
                    t.setDeltaMovement(Vec3.ZERO);
                    t.fallDistance = 0;
                    if (k == 17 || k == 35) {
                        KotmFx.hit(this, t, dmg(20), true);
                        Vec3 g = ahead(getBbWidth() * 0.5 + 2, 0, 0);
                        KotmFx.crater(server(), g, 2.2, 8);
                        KotmFx.shake(server(), g, 26, 1.1F, 10);
                        sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 2.5F, 0.7F);
                    }
                });
            }
            after(44, () -> {
                if (!t.isAlive()) return;
                play("attack_3", 15);
                KotmFx.hit(this, t, dmg(16), true);
                Vec3 d = Vec3.directionFromRotation(0, yBodyRot);
                fling(t, d.x * 3.2, 1.3, d.z * 3.2);
                sound(KinghogReg.ROAR.get(), 1.5F);
            });
        });
    }

    /** A stack of rage: heavier blows (dmg), a faster stride, and a shove to all who stand near. Four at most. */
    private void chestBeat() {
        fxOn("beat", 1, 0, 0).send();
        play("g_chest_beat", 44);
        root(44);
        sound(KinghogReg.ROAR.get(), 2F);
        for (int i = 0; i < 4; i++) after(7 + i * 8, () -> {
            sound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 5F, 0.5F);
            KotmFx.shake(server(), position(), 30, 0.7F, 6);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 9)) KotmFx.fling(v, position(), 0.9, 0.3);
        });
        after(40, () -> {
            stacks++;
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 600, stacks - 1, false, false));
        });
    }

    /**
     * The bull rush: a lane is warned, then it comes down it at a gallop for up to 44 ticks, turning hardly at all. Soft blocks break before it; whoever it
     * meets is struck and thrown aside; a wall it cannot break stops it, and it sits stunned for four seconds, every blow against it half again.
     */
    private void bullRush(LivingEntity t) {
        fxOn("rush_dust", 0, 0, 0).send();
        faceNow(t);
        rushDir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        play("g_charge_windup", 24);
        root(10);
        KotmFx.lane(this, position(), getYRot(), Math.min(48, distanceTo(t) + 14), 5.5, 10, palette());
        sound(KinghogReg.ROAR.get(), 1.5F);
        after(10, () -> { rush = 44; setSprinting(true); });
    }

    private void tickRush() {
        if (stunned > 0) {
            stunned--;
            root(2);
            if (stunned % 50 == 0) fxOn("stun", 0, 0, 0).send();
            return;
        }
        if (rush <= 0) return;
        rush--;
        LivingEntity t = getTarget();
        if (t != null) {
            Vec3 want = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
            rushDir = rushDir.add(want.subtract(rushDir).scale(0.045)).normalize();
        }
        float yaw = (float) (Mth.atan2(rushDir.z, rushDir.x) * Mth.RAD_TO_DEG) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        carve(3, 9, 3.0F);
        setDeltaMovement(rushDir.x * 1.15, getDeltaMovement().y, rushDir.z * 1.15);
        hasImpulse = true;
        Vec3 right = new Vec3(-rushDir.z, 0, rushDir.x);
        for (LivingEntity v : KotmFx.around(level(), this, ahead(3, 2, 0), 4)) {
            if (!KotmFx.hit(this, v, dmg(34), false)) continue;
            double side = (v.getX() - getX()) * right.x + (v.getZ() - getZ()) * right.z >= 0 ? 1 : -1;
            fling(v, rushDir.x * 1.2 + right.x * side * 1.4, 0.9, rushDir.z * 1.2 + right.z * side * 1.4);
        }
        shatterNear(ahead(3, 2, 0), 5);
        if (rush % 3 == 0) { sound(net.minecraft.sounds.SoundEvents.HOGLIN_STEP, 5F, 0.5F); KotmFx.shake(server(), position(), 22, 0.5F, 4); }
        if (horizontalCollision && rush < 40) {            // a wall the carve could not open
            rush = 0;
            rampage = 0;
            stunned = 80;
            setSprinting(false);
            play("sit", 80);
            sound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 4F, 0.4F);
            sound(KinghogReg.HURT.get(), 2F);
            KotmFx.shake(server(), position(), 40, 1.5F, 16);
            KotmFx.crater(server(), ahead(3.5, 1, 0), 2.5, 14);
            return;
        }
        if (rush == 0) {
            setSprinting(false);
            if (rampage > 0 && t != null && t.isAlive()) { rampage--; after(8, () -> bullRush(t)); }
        }
    }

    /**
     * Tears a pillar of blackstone out of the ground (k_throw: it leaves the hand at 22) and throws it end first. It strikes what it meets and stands where
     * it lands for 15 seconds, until a fist, an overhand or a rush of its own shatters it into shrapnel.
     */
    private void pillarToss(LivingEntity t) {
        faceNow(t);
        play("g_hurl", 38);
        root(30);
        after(4, () -> KotmFx.crater(server(), ahead(3.5, 0, 1.5), 1.8, 10));
        after(22, () -> {
            if (!t.isAlive()) return;
            Vec3 from = ahead(2, 8, 0), to = t.position().subtract(from);
            double flight = Mth.clamp(to.horizontalDistance() / 1.5, 8, 26), g = 0.06;
            KotmFx.ring(this, t.position(), 3.5, (int) flight, palette());
            KotmFx.prop(this, "blackstone_pillar", from, 2.4F, (int) flight + 300).falling(g)
                    .motion(new Vec3(to.x / flight, (to.y + 0.5 * g * flight * flight) / flight, to.z / flight))
                    .hit(1.8, (p, e) -> { if (KotmFx.hit(this, e, dmg(36), false)) KotmFx.fling(e, p.position(), 1.6, 0.6); })
                    .land(p -> {
                        pillars.add(p);
                        for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.5)) if (KotmFx.hit(this, v, dmg(30), false)) KotmFx.fling(v, p.position(), 1.2, 0.5);
                        KotmFx.crater(server(), p.position(), 2, 8);
                        KotmFx.shake(server(), p.position(), 24, 0.9F, 10);
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.4F);
                    });
            sound(KinghogReg.HIT.get(), 2F);
        });
    }

    // ---- the club ------------------------------------------------------------------------------------------------------------------------------

    /** The club's path through k_club, in ticks: {tick, yaw off the body (+ to its right), pitch (+ up)}. Struck at 11, 27 and 45; thrown at 60. */
    private static final double[][] CLUB_PATH = {{0, 120, -40}, {8, 150, 60}, {11, -40, -30}, {20, -60, 0}, {24, -150, 60}, {27, 40, -30}, {36, 10, 40},
            {42, 0, 85}, {45, 0, -55}, {54, 0, -50}, {58, 160, 60}, {60, 0, 20}};

    private static double[] clubAt(int tick) {
        for (int i = 1; i < CLUB_PATH.length; i++) {
            double[] a = CLUB_PATH[i - 1], b = CLUB_PATH[i];
            if (tick <= b[0]) {
                double u = (tick - a[0]) / (b[0] - a[0]), k = u * u * (3 - 2 * u);
                return new double[] {a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k};
            }
        }
        double[] l = CLUB_PATH[CLUB_PATH.length - 1];
        return new double[] {l[1], l[2]};
    }

    /** The club's direction in the world for a yaw off the body and a pitch. */
    private Vec3 clubDir(double yawOff, double pitch) {
        float r = yBodyRot * Mth.DEG_TO_RAD;
        Vec3 f = new Vec3(-Mth.sin(r), 0, Mth.cos(r)), right = new Vec3(-Mth.cos(r), 0, -Mth.sin(r));
        double a = Math.toRadians(yawOff), p = Math.toRadians(pitch), h = Math.cos(p);
        return f.scale(Math.cos(a) * h).add(right.scale(Math.sin(a) * h)).add(0, Math.sin(p), 0);
    }

    /**
     * The club (k_club): it tears a club of gilded blackstone up out of the ground and swings it three times, the club itself the weapon, its
     * whole length striking: a forehand across, a backhand back, an overhead that splits the ground ahead of it in a line and bursts any pillar on
     * that line; then throws it, end over end, at the target. Reach is twice its fists'. Under it, between the swings, is the safe place.
     */
    private void club(LivingEntity t) {
        faceNow(t);
        play("g_club", 68);
        root(68);
        KotmFx.crater(server(), ahead(2.5, 0, 2), 1.5, 8);
        sound(net.minecraft.sounds.SoundEvents.ROOTED_DIRT_BREAK, 4F, 0.5F);
        java.util.Set<Integer> struck = new java.util.HashSet<>();
        var club = KotmFx.prop(this, "kinghog_club", ahead(1.2, 5.2, 1.4), 2.2F, 200).fixedFacing(0, 0);
        int[] k = {0};
        club.tick(p -> {
            int i = k[0]++;
            if (i <= 60) {
                LivingEntity tt = getTarget();
                if (tt != null && (i < 8 || (i > 13 && i < 22) || (i > 29 && i < 40))) faceSlow(tt, 8);
                double[] ya = clubAt(i);
                Vec3 dir = clubDir(ya[0], ya[1]), grip = ahead(1.0, 5.0, ya[0] > 0 ? 1.2 : -1.2);
                p.setPos(grip);
                p.setYRot((float) (Mth.atan2(dir.x, dir.z) * Mth.RAD_TO_DEG));
                p.setXRot((float) (Mth.atan2(dir.y, dir.horizontalDistance()) * Mth.RAD_TO_DEG));
                if (i == 9 || i == 25 || i == 43) struck.clear();
                if ((i >= 9 && i <= 12) || (i >= 25 && i <= 28) || (i >= 43 && i <= 46)) clubHit(grip, dir, struck, i >= 43 ? 26 : 20);
                if (i == 45) clubSplit(grip.add(dir.scale(5)));
                if (i == 11 || i == 27) sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.4F);
                if (i == 60) {                   // thrown, end over end
                    LivingEntity at = getTarget();
                    Vec3 aim = at != null ? at.getBoundingBox().getCenter() : ahead(20, 0, 0), d = aim.subtract(grip);
                    double flight = Mth.clamp(d.horizontalDistance() / 1.4, 6, 24), g = 0.05;
                    p.falling(g).relaunch(new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight));
                    sound(KinghogReg.HIT.get(), 2F);
                }
                return;
            }
            if (!p.landed()) p.setXRot(p.getXRot() + 36);
            else if (p.rested() == 0) {
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.5)) if (KotmFx.hit(this, v, dmg(26), false)) KotmFx.fling(v, p.position(), 1.2, 0.5);
                KotmFx.crater(server(), p.position(), 1.8, 8);
                KotmFx.shake(server(), p.position(), 20, 0.7F, 8);
                level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
            } else if (p.rested() > 60) p.discard();
        }).hit(1.6, (p, v) -> {
            if (k[0] <= 61 || !struck.add(v.getId() + 100000)) return;
            if (KotmFx.hit(this, v, dmg(30), false)) KotmFx.fling(v, p.position().subtract(p.getDeltaMovement()), 1.5, 0.5);
        });
    }

    /** One tick of a swing: everyone near the club's length, from a block and a half out to its head, is struck once a swing. */
    private void clubHit(Vec3 grip, Vec3 dir, java.util.Set<Integer> struck, float damage) {
        Vec3 a = grip.add(dir.scale(1.2)), b = grip.add(dir.scale(5.2));
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(a, b).inflate(1.8), KotmFx.foe(this))) {
            Vec3 c = v.getBoundingBox().getCenter(), ab = b.subtract(a);
            double u = Mth.clamp(c.subtract(a).dot(ab) / ab.lengthSqr(), 0, 1);
            if (c.distanceTo(a.add(ab.scale(u))) > 1.6 + v.getBbWidth() / 2 || !struck.add(v.getId())) continue;
            if (KotmFx.hit(this, v, dmg(damage), false)) KotmFx.fling(v, position(), 1.6, 0.6);
            level().playSound(null, v.blockPosition(), net.minecraft.sounds.SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.6F);
        }
    }

    /** The overhead's split: a line of upheaval eleven blocks on from where the club came down, bursting any pillar on it. */
    private void clubSplit(Vec3 from) {
        float r = yBodyRot * Mth.DEG_TO_RAD;
        Vec3 f = new Vec3(-Mth.sin(r), 0, Mth.cos(r));
        KotmFx.shake(server(), from, 30, 1.2F, 12);
        sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
        for (int i = 0; i < 6; i++) {
            Vec3 at = from.add(f.scale(i * 2.0));
            after(i * 2, () -> {
                Vec3 g = new Vec3(at.x, KotmFx.groundY(level(), at.x, at.y + 3, at.z), at.z);
                KotmFx.crater(server(), g, 1.3, 4);
                for (LivingEntity v : KotmFx.around(level(), this, g, 2.2)) if (KotmFx.hit(this, v, dmg(14), false)) KotmFx.fling(v, g, 0.3, 0.9);
                shatterNear(g, 3);
            });
        }
    }

    // ---- signature moves (docs/beasts/KOTM_OVERHAUL.md): none of them another beast's -------------------------------------------------------------

    /** The ground along a direction: a lane marked for 12 ticks, then a fissure of magma plates marches out of it and erupts, one after another. */
    private void fissureLane(double angle) {
        Vec3 f = Vec3.directionFromRotation(0, yBodyRot);
        Vec3 d = new Vec3(f.x * Math.cos(angle) - f.z * Math.sin(angle), 0, f.x * Math.sin(angle) + f.z * Math.cos(angle));
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        sound(KinghogReg.HIT.get(), 2F);
        KotmFx.shake(server(), position(), 30, 1.0F, 8);
        KotmFx.lane(this, position().add(d.scale(2)), yaw, 24, 3.5, 12, palette());
        for (int j = 0; j < 5; j++) {
            int k = j;
            Vec3 p = position().add(d.scale(5 + k * 4));
            Vec3 g = new Vec3(p.x, KotmFx.groundY(level(), p.x, p.y + 3, p.z), p.z);
            after(3 + j * 3, () -> fx("fissure_crack", g).dir(d).send());      // the ground cracks and glows...
            after(14 + j * 3, () -> {                                           // ...and lava goes up out of it, one after another along the lane
                fx("lava_burst", g).scale(1.2F).send();
                KotmFx.crater(server(), g, 1.8, 6);
                for (LivingEntity v : KotmFx.around(level(), this, g, 2.8)) if (KotmFx.hit(this, v, dmg(30), false)) KotmFx.fling(v, g, 0.4, 1.0);
                level().playSound(null, g.x, g.y, g.z, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.9F);
            });
        }
    }

    /** Quake Drum: up on its hind legs, three drums of its gauntlets each opening a fissure lane (the middle, then to each side), and a crater blow to finish. */
    private void quakeDrum(LivingEntity t) {
        faceNow(t);
        play("g_quake_drum", 60);
        root(58);
        double[] lanes = {0, -0.55, 0.55};
        int[] ticks = {14, 24, 34};
        for (int i = 0; i < 3; i++) {
            double a = lanes[i];
            after(ticks[i], () -> fissureLane(a));
        }
        after(46, () -> {
            Vec3 at = ahead(5, 0, 0);
            KotmFx.crater(server(), at, 4.5, 24);
            KotmFx.shake(server(), at, 40, 1.8F, 20);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
            for (LivingEntity v : KotmFx.around(level(), this, at, 6.5)) if (KotmFx.hit(this, v, dmg(44), true)) {
                KotmFx.fling(v, at, 1.2, 0.8);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false));
            }
            shatterNear(at, 8);
        });
    }

    /**
     * Anvil Toss: wrenches a forge anvil (real blocks: an anvil with gilded blackstone and gold on it) out of the ground and hurls it at the spot it marked; the
     * blocks trail fire, and where they land the gilded shrapnel goes up in gold.
     */
    private void anvilToss(LivingEntity t) {
        faceNow(t);
        play("g_anvil_toss", 52);
        root(46);
        after(8, () -> KotmFx.crater(server(), ahead(3.5, 0, 1.5), 2.2, 12));
        after(28, () -> {
            if (!t.isAlive()) return;
            Vec3 from = ahead(2, 8, 0), mark = t.position(), to = mark.subtract(from);
            double flight = Mth.clamp(to.horizontalDistance() / 1.6, 8, 28), g = 0.04;      // the debris entity's own gravity
            Vec3 v = new Vec3(to.x / flight, (to.y + 0.5 * g * flight * flight) / flight, to.z / flight);
            KotmFx.ring(this, mark, 4, (int) flight, palette());
            net.minecraft.world.level.block.Block[] parts = {net.minecraft.world.level.block.Blocks.ANVIL, net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE,
                    net.minecraft.world.level.block.Blocks.GOLD_BLOCK, net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE};
            for (int i = 0; i < parts.length; i++) {
                var d = KotmFx.debris(server(), from.add(random.nextGaussian() * 0.5, i * 0.4, random.nextGaussian() * 0.5), parts[i].defaultBlockState(), v.add(random.nextGaussian() * 0.03, 0, random.nextGaussian() * 0.03));
                fxOn(d, "anvil_trail", 0, 0.5, 0).send();
            }
            sound(KinghogReg.HIT.get(), 2F);
            after((int) flight + 1, () -> {
                Vec3 at = new Vec3(mark.x, KotmFx.groundY(level(), mark.x, mark.y + 3, mark.z), mark.z);
                fx("anvil_burst", at).scale(1.3F).send();
                for (LivingEntity w : KotmFx.around(level(), this, at, 5.5)) if (KotmFx.hit(this, w, dmg(40), false)) KotmFx.fling(w, at, 1.5, 0.7);
                KotmFx.crater(server(), at, 3, 14);
                KotmFx.shake(server(), at, 30, 1.2F, 12);
                level().playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
                shatterNear(at, 6);
            });
        });
    }

    /** Skullcrack Dive: crouches, leaps high over the field, comes down knuckles first on the spot it marked, and three aftershock rings run out of it. */
    private void skullcrack(LivingEntity t) {
        faceNow(t);
        play("g_skullcrack", 70);
        root(14);
        KotmFx.ring(this, t.position(), 5, 36, palette());
        sound(KinghogReg.ROAR.get(), 2F);
        after(12, () -> {
            Vec3 d = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ());
            double sp = Mth.clamp(d.length() / 28.0, 0.3, 1.5);
            d = d.normalize();
            setDeltaMovement(d.x * sp, 1.05, d.z * sp);
            hasImpulse = true;
            setOnGround(false);
        });
        after(38, () -> {
            Vec3 at = position();
            KotmFx.crater(server(), at, 5, 28);
            KotmFx.shake(server(), at, 44, 2F, 22);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
            for (LivingEntity v : KotmFx.around(level(), this, at, 6)) if (KotmFx.hit(this, v, dmg(46), true)) {
                KotmFx.fling(v, at, 1.3, 0.9);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false));
            }
            shatterNear(at, 8);
            for (int i = 0; i < 3; i++) {       // the aftershocks: a ring each (drawn only: a wave never harms) and a blow on whoever still stands on the ground in reach of it
                double r = 7 + i * 3;
                after(i * 8, () -> {
                    KotmFx.wave(this, position(), 16, 0.8, 2.0, 0, palette());
                    for (LivingEntity v : KotmFx.around(level(), this, position(), r)) if (v.onGround() && KotmFx.hit(this, v, dmg(18), false)) KotmFx.fling(v, position(), 0.8, 0.6);
                });
            }
        });
    }

    /** Nether Rend: both gauntlets rake open a tear in the air in front of it; lava geysers walk out of it along the line to whoever stands beyond, then it rakes again. */
    private void netherRend(LivingEntity t) {
        faceNow(t);
        play("g_nether_rend", 66);
        root(60);
        after(20, () -> {
            Vec3 f = Vec3.directionFromRotation(0, yBodyRot);
            Vec3 r = ahead(9, 0, 0);
            Vec3 g = new Vec3(r.x, KotmFx.groundY(level(), r.x, r.y + 3, r.z), r.z);
            fx("rift", g).send();
            sound(net.minecraft.sounds.SoundEvents.PORTAL_TRIGGER, 3F, 0.5F);
            for (int j = 1; j <= 6; j++) {
                int k = j;
                Vec3 p = g.add(f.scale(k * 3.2));
                Vec3 gg = new Vec3(p.x, KotmFx.groundY(level(), p.x, p.y + 3, p.z), p.z);
                after(k * 4 - 4, () -> fx("fissure_crack", gg).dir(f).send());
                after(k * 4 + 6, () -> {
                    fx("lava_burst", gg).send();
                    KotmFx.crater(server(), gg, 1.6, 6);
                    for (LivingEntity v : KotmFx.around(level(), this, gg, 2.6)) if (KotmFx.hit(this, v, dmg(34), false)) { KotmFx.fling(v, gg, 0.3, 1.1); v.setSecondsOnFire(4); }
                    level().playSound(null, gg.x, gg.y, gg.z, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 1.1F);
                });
            }
        });
    }

    /** A standing pillar within {@code r} of one of its blows bursts: stone thrown all round, shrapnel for whoever sheltered by it. */
    private void shatterNear(Vec3 at, double r) {
        pillars.removeIf(Entity::isRemoved);
        for (var p : new java.util.ArrayList<>(pillars)) {
            if (p.position().distanceToSqr(at) > r * r) continue;
            pillars.remove(p);
            Vec3 c = p.position();
            p.discard();
            BlockState stone = net.minecraft.world.level.block.Blocks.BLACKSTONE.defaultBlockState();
            for (int i = 0; i < 14; i++) KotmFx.debris(server(), c.add(0, 1 + random.nextDouble() * 3, 0), stone, new Vec3(random.nextGaussian() * 0.5, 0.3 + random.nextDouble() * 0.5, random.nextGaussian() * 0.5));
            for (LivingEntity v : KotmFx.around(level(), this, c, 6.5)) if (KotmFx.hit(this, v, dmg(26), true)) KotmFx.fling(v, c, 1.4, 0.5);
            level().playSound(null, c.x, c.y, c.z, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.8F);
        }
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        return super.hurt(s, stunned > 0 ? amount * 1.5F : amount);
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
        return "kinghog";
    }

    @Override
    protected String walkAnim() {
        return "walk2";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isSprinting()) return "run";
        if (!moving) return idleAnim();
        return isAggressive() ? "run" : walkAnim();
    }

    @Override
    protected String stompAnim() {
        return "g_stomp";   // GROID 0.205 (tools/kinghog_anims.py 0.279): its body check for whoever is in under it
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 64.0D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    public SoundEvent getAmbientSound() {
        return KinghogReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return KinghogReg.HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return KinghogReg.ROAR.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(KinghogReg.STEP.get(), 0.15F, 1.0F);
    }

    /** Both sides, as the original's tick event: a player's view only turns from the client. */
    @Override
    public void aiStep() {
        super.aiStep();
        turnNearby();
    }

    /** Everything within 7.5 is turned while it comes on. The original's nextDouble(0.5, -0.5) always gives 0.5, so a steady drift and no shake: kept as it was. */
    private void turnNearby() {
        if (!(getDeltaMovement().x > 0.0D || getLookAngle().z > 0.0D)) return;
        for (Entity e : level().getEntitiesOfClass(Entity.class, new AABB(position(), position()).inflate(7.5D), e -> e != this && !e.isPassenger())) {
            if (e instanceof Player p && p.getAbilities().instabuild) continue;
            e.setYRot(e.getYRot() + 0.5F);
            e.setXRot(e.getXRot() + 0.5F);
            e.setYBodyRot(e.getYRot());
            e.setYHeadRot(e.getYRot());
            e.yRotO = e.getYRot();
            e.xRotO = e.getXRot();
            if (e instanceof LivingEntity l) {
                l.yBodyRotO = l.getYRot();
                l.yHeadRotO = l.getYRot();
            }
        }
    }

    @Override
    protected void combatTick(LivingEntity target) {
        homeGround();
        if (rage < RAGE_READY) rage++;
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 10, 1, false, false));
        tickRush();
        if (rush <= 0) charge(target);
        if (!isAggressive()) return;
        // the rider's hog_air template, 7 by 9 by 8, while it hunts: soft blocks only here
        if (tickCount % 10 == 0 && !isInWaterOrBubble()) carve(3, 9, 3.0F);
        // the original's clock runs while aggressive and holds its place when it is not
        clock = clock + 1 >= CYCLE ? 0 : clock + 1;
        if (legacyClock()) switch (clock) {
            case 48 -> swing();
            case 96 -> roar();
            case 126 -> fling();
            case 160, 360 -> punch();
            case 192 -> ferral();
            case 288 -> { if (rage >= RAGE_READY) beat(); else bellow(); }
            default -> {}
        }
    }

    /** Weak in the Overworld, and clean of weakness, poison and wither in the Nether. */
    private void homeGround() {
        if (level().dimension().equals(Level.OVERWORLD)) {
            addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 3, false, false));
        } else if (level().dimension().equals(Level.NETHER)) {
            removeEffect(MobEffects.WEAKNESS);
            removeEffect(MobEffects.POISON);
            removeEffect(MobEffects.WITHER);
        }
    }

    /** The rider's sprint key, its speed and the run loop: the AI takes it to close a long gap. */
    private void charge(LivingEntity target) {
        if (forcedCharge > 0) forcedCharge--;
        boolean far = isAggressive() && target != null && distanceToSqr(target) > CHARGE_FROM * CHARGE_FROM;
        boolean on = (far || forcedCharge > 0) && !hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (on) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 5, false, false));
        if (on != isSprinting()) setSprinting(on);
    }

    /** The original's second swing is only this: the hit comes from the melee goal. */
    private void swing() {
        play("attack_2", 30);
        after(12, () -> sound(KinghogReg.HIT.get(), 1.0F));
    }

    private void roar() {
        play("roar", 40);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
        sound(KinghogReg.HIT.get(), 1.0F);
        sicken();
    }

    private void fling() {
        play("attack_3", 15);
        after(7, () -> {
            sound(KinghogReg.HIT.get(), 1.0F);
            LivingEntity t = getTarget();
            // the original had no reach check, and missed players (no velocity packet). With the packet the check is needed: its melee reach
            if (t == null || !t.isAlive() || distanceToSqr(t) > 64.0D) return;
            double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dist = Math.sqrt(dx * dx + dz * dz);
            if (dist == 0.0D) dist = 0.1D;
            fling(t, dx * 3.0D / dist, 3.0D, dz * 3.0D / dist);
        });
    }

    private void ferral() {
        play("ferral", 60);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
        sound(KinghogReg.HIT.get(), 1.0F);
        sicken();
        after(10, this::tornado);
    }

    private void tornado() {
        ServerLevel s = server();
        double step = getBbHeight() / 100.0D, base = getBbWidth() / 2.0D;
        for (int i = 0; i < 100; i++) {
            double a = i * Math.PI / 8.0D, r = base + Math.sin(i * 0.3D) * 2.0D;
            s.sendParticles(random.nextBoolean() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + i * step, getZ() + Math.sin(a) * r, 2, 0.0D, 0.0D, 0.0D, 0.01D);
        }
    }

    /** The roar key: the same animation with the real roar, no more than that. */
    private void bellow() {
        play("ferral", 60);
        sound(KinghogReg.ROAR.get(), 1.0F);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 8, false, false));
    }

    /** The owner's feral beat: the rage. Resistance 6 stops all damage for its 15 seconds, so the bar's wait is kept. */
    private void beat() {
        rage = 0;
        play("ferral", 60);
        sound(KinghogReg.ROAR.get(), 1.0F);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 96, 6, false, false));
        after(10, () -> {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 425, 3, false, false));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 5, false, true));
            ServerLevel s = server();
            double step = getBbHeight() / 60.0D;
            for (int i = 0; i < 60; i++) {
                double a = i * Math.PI / 6.0D, r = 3.0D + random.nextDouble() * 3.0D;
                s.sendParticles(random.nextBoolean() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + i * step, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        });
    }

    /** The rider's left click: a light blow to all around that draws other mobs on it. */
    private void punch() {
        play("attack_1", 13);
        for (LivingEntity t : around(10.0D)) {
            t.hurt(hit(), 8.0F);
            if (t instanceof Mob m) m.setTarget(this);
        }
    }

    private void sicken() {
        for (LivingEntity t : around(6.0D)) t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 180, 1, false, false));
    }

    /** The original measures from the body's box, not from its feet as {@link #foes} does. */
    private List<LivingEntity> around(double grow) {
        return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(grow), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive());
    }

    // ---- GROID 0.206: its blows from the body (docs/beasts/KOTM.md "Round five") --------------------------------------------------------------

    /** attack_2: a backhand swept across its front, left to right (its stroke at 15-18). */
    private KotmStrike backhand() {
        return KotmStrike.of("attack_2", 30, 15).band(-60, 50, 0, 7.5, -1, 7).live(4, true).damage(26).knock(1.6, 0.4, true).track(10, 0)
                .onContact(b -> sound(KinghogReg.HIT.get(), 1.5F));
    }

    /** In under it or at its back: both fists hammered into the ground all round it (k_slam lands at 16). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("k_slam", 36, 15).band(-180, 180, 0, 7, -1, 6).live(2, false).damage(Math.max(28, baseDamage())).knock(1.8, 0.7, false).track(0, 0)
                .impact("blast", 1.0F).onContact(b -> { sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 2F, 0.7F); KotmFx.crater(server(), position(), 2.0, 6); }));
    }
}
