package com.groid.cinematics.added.kotm.grumpzilla;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Grumpzilla (KOTM Kaiju Chronicles), from its hostile form BossGrumpzilla. The sculk corruption and the night strength are kept (the atomic breath and echo beam are gone, 0.206),
 * every block change under mobGriefing. The rider's roar and sprint are given to the AI. Not ported: taming, riding, sitting, rival targeting, the Grumpy baby and its growth, the hide drop.
 */
public class GrumpzillaEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/grumpzilla/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x2FE6D8; }

    @Override
    public int vfxTint2() { return 0xA8FFF4; }

    private static final double SPRINT_FROM = 24.0D;

    private int sprintTicks;

    public GrumpzillaEntity(EntityType<? extends GrumpzillaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1954;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(4.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1250.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 38.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 10.0D).add(Attributes.ATTACK_KNOCKBACK, 8.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("chorus", () -> { LivingEntity t = getTarget(); if (t != null) chorus(t); });
        moves.put("deafen", () -> { LivingEntity t = getTarget(); if (t != null) deafen(t); });
        moves.put("sculk_bells", () -> { LivingEntity t = getTarget(); if (t != null) sowBells(t); });
        moves.put("shove", this::shove);
        moves.put("roar", this::roar);
        moves.put("bellow", this::bellow);
        moves.put("sprint", () -> sprintTicks = 100);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the thing that hears you, fought with its body. Before it: a claw rake into the lunging bite
     * that takes the quarry in its jaws, wrenches it aside and slings it; the belly slam, its whole bulk thrown down on what is before it (rearing for
     * it is its opening: hurt it enough then and it reels); its tongue for whoever stands off. At its flanks and behind, its tail. Through the ground,
     * lines of sculk spikes driven up from its fists: a wall that rises under whoever made a sound. No breath, no beam: the original's atomic breath
     * and echo beam are gone (they were lines of particles that harmed).
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.06, 3.14}, "chorus_ring", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("maul", "g_maul", 0, 10, 6, 200, new double[] {0.5, 1.28, 2.06, 2.84}, null, false, 0.9F, KotmBeast.GUARD));
        a.add(breath("sonic_beam", 14, 70, 8, 260, 36, 60, 1.7F, 2.0F, 2.0F));
        a.add(Attack.ranged("chorus", 3, 14, 4, 300, 54, this::chorus).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("deafen", 6, 18, 3, 360, 58, this::deafen).tag(KotmBeast.PUNISH));
        a.add(blow("claw_rake", 5, 30, rake()).when(this::ahead).then("lunge_bite"));
        a.add(blow("lunge_bite", 5, 50, lungeBite()).when(this::ahead).tag(KotmBeast.GAP));
        a.add(blow("belly_slam", 3, 120, bellySlam()).when(this::ahead).tag(KotmBeast.PUNISH | KotmBeast.CROWD));
        a.add(blow("tail_right", 5, 40, tail(1)).when(t -> bearing(t) > 60).tag(KotmBeast.CROWD));
        a.add(blow("tail_left", 5, 40, tail(-1)).when(t -> bearing(t) < -60).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("tongue_lash", 7, 19, 6, 110, 36, this::tongue).when(this::ahead).tag(KotmBeast.GAP));
        a.add(Attack.ranged("spike_line", 6, 26, 6, 140, 36, t -> spikeLine(t, 0)).tag(KotmBeast.ANTI_AIR | KotmBeast.GAP));
        a.add(Attack.ranged("sculk_bells", 5, 40, 3, 360, 40, this::sowBells).when(t -> { bells.removeIf(b -> b.isRemoved()); return bells.size() < 2; }));
        a.add(Attack.ranged("blackout", 0, 48, 2, 420, 60, t -> blackout()).when(t -> blackout <= 0).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("sculk_eruption", 0, 30, 6, 260, 40, t -> { spikeLine(t, -22); after(4, () -> spikeLine(t, 0)); after(8, () -> spikeLine(t, 22)); }).rage());
    }

    private int noise, deaf, blackout, rearing, staggered;
    private float rearHurt;

    private boolean ahead(LivingEntity t) {
        return Math.abs(bearing(t)) < 70;
    }

    @Override
    protected boolean brainFree() {
        return staggered <= 0;
    }

    @Override
    protected double engageReach() {
        return 2.5;          // its jaws reach about 8.5 from its middle: it stops with the quarry well inside them
    }

    /** k_rake: the right arm up and back (0-0.4 s), raked down and across its front at 0.5 (tick 10), right to left. */
    private KotmStrike rake() {
        return KotmStrike.of("k_rake", 24, 10).band(45, -45, 0, 9, -1, 9).live(3, true).damage(26).knock(1.0, 0.35, true).track(12, 0)
                .step(0.3, 6, 4).onContact(b -> sound(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F));
    }

    /**
     * k_bite: it sinks back (0-0.45 s), throws itself forward head low (stepping three blocks), the jaws slam at 0.6 (tick 12). What they close on
     * is held in them while it wrenches its head to its left, then slung off that way at 1.05 (tick 21): bitten twice and thrown aside.
     */
    private KotmStrike lungeBite() {
        return KotmStrike.of("k_bite", 32, 12).band(-32, 32, 0, 9.2, -1, 10).live(3, false).damage(30).knock(0, 0, false).track(10, 4)
                .step(0.62, 6, 6).onContact(b -> sound(GrumpzillaReg.HIT.get(), 3F, 0.6F))
                .onHit((b, v) -> {
                    if (holdingAny()) { KotmFx.fling(v, position(), 1.4, 0.5); return; }
                    sound(SoundEvents.EVOKER_FANGS_ATTACK, 5F, 0.4F);
                    grip(v, 9, i -> ahead(5.6, 1.0 + i * 0.12, -Math.min(1, i / 7.0) * 3.2), 40, held -> {
                        if (!v.isAlive()) return;
                        if (held) KotmFx.hit(this, v, dmg(16), true);
                        Vec3 side = ahead(0, 0, -1).subtract(position()).normalize();
                        fling(v, side.x * 2.4, 0.7, side.z * 2.4);
                        KotmFx.shake(server(), position(), 24, 0.8F, 8);
                    });
                });
    }

    /**
     * k_belly: it rears back on its legs, arms high (0-0.85 s), and throws its whole bulk down on its front at 1.05 (tick 21), lies a moment and
     * shoves itself up. Everything before it out to eleven blocks is crushed; the ground breaks. Rearing is the opening: 45 harm done to it then
     * (the first 18 ticks) and it topples back and reels for three seconds, hurt half again.
     */
    private KotmStrike bellySlam() {
        return KotmStrike.of("k_belly", 44, 21).band(-55, 55, 0, 11, -1, 5).live(2, false).damage(46).knock(1.5, 0.9, false).track(6, 0).pierce()
                .step(0.45, 15, 6).impact("blast", 1.6F)
                .onContact(b -> {
                    rearing = 0;
                    Vec3 at = ahead(6, 0, 0);
                    KotmFx.crater(server(), at, 3.5, 16);
                    sound(SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
                    for (int i = -2; i <= 2; i++) {          // the slam drives sculk up along its front
                        Vec3 p = ahead(10 + Math.abs(i) * 0.6, 0, i * 3.0);
                        KotmFx.pillarOf(this, p, 3.4F, 0.9F, 2 + Math.abs(i), dmg(10), Blocks.SCULK.defaultBlockState());
                    }
                });
    }

    /** k_tail_l / k_tail_r: the tail comes round one flank from its side to behind (live 9 to 13: it lands at 10), sixteen blocks of it. */
    private KotmStrike tail(int side) {
        return KotmStrike.of(side > 0 ? "k_tail_r" : "k_tail_l", 30, 9).band(side * 55F, side * 180F, 2.5, 18, -1, 5).live(5, true).damage(34).pierce()
                .knock(2.2, 0.9, true).track(0, 0)
                .onContact(b -> {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
                    Vec3 fwd = Vec3.directionFromRotation(0, yBodyRot);
                    for (int i = 0; i < 9; i++) {
                        double ang = Math.toRadians(yBodyRot + side * (100 + i * 8)), r = 6 + i * 1.2;
                        Vec3 at = position().add(-Math.sin(ang) * r, 0, Math.cos(ang) * r);
                        KotmFx.debris(server(), at.add(0, 0.6, 0), KotmFx.ground(level(), at), new Vec3(fwd.x * 0.4, 0.5 + random.nextDouble() * 0.3, fwd.z * 0.4));
                    }
                    KotmFx.shake(server(), position(), 34, 1.0F, 10);
                });
    }

    /** At its legs: a stamp, the other foot already rising (k_stomp lands at 14). Behind it: the tail, on that side. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        if (behind) {
            strike(t, tail(bearing(t) > 0 ? 1 : -1));
            return;
        }
        strike(t, KotmStrike.of("k_stomp", 26, 13).band(-180, 180, 0, 7.5, -1, 9).track(0, 0).damage(Math.max(30, baseDamage())).knock(1.8, 0.7, false)
                .impact("blast", 1.2F).onContact(b -> {
                    sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
                    KotmFx.wave(this, position(), 10, 0.9, 1.2, 0, palette());      // its shock, shown: the stamp is the blow
                }));
    }

    /**
     * The tongue (k_tongue: out by 13 ticks, reeling from 16 to 26, the jaws shut at 28). It goes down the line to where the target stood when the mouth
     * opened: step off that line and it misses. Caught, the target is drawn in under the jaws and bitten.
     */
    private void tongue(LivingEntity t) {
        faceNow(t);
        play("k_tongue", 36);
        root(34);
        Vec3 mark = lead(t, 11);
        KotmFx.lane(this, position(), getYRot(), Math.min(21, distanceTo(t) + 3), 2.2, 11, palette());
        sound(net.minecraft.sounds.SoundEvents.FROG_TONGUE, 6F, 0.4F);
        after(12, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(mark) > 3.5 * 3.5 || distanceTo(t) > 23) return;
            sound(net.minecraft.sounds.SoundEvents.SLIME_ATTACK, 4F, 0.5F);
            KotmFx.hit(this, t, dmg(10), true);
            Vec3 from = t.position();
            grip(t, 13, i -> { Vec3 to = ahead(6, 0.4, 0); double k = Math.min(1, i / 12.0); return from.add(to.subtract(from).scale(k)).add(0, Math.sin(k * Math.PI) * 2.5, 0); },
                    30, held -> {
                        if (!held || !t.isAlive() || distanceTo(t) > 11) return;
                        KotmFx.hit(this, t, dmg(40), true);
                        KotmFx.fling(t, position(), 1.6, 0.6);
                        sound(net.minecraft.sounds.SoundEvents.EVOKER_FANGS_ATTACK, 5F, 0.4F);
                    });
        });
    }

    /**
     * A line of sculk spikes (k_sow: its fists go into the ground at 12): from before its feet toward where the quarry will be, {@code turn} degrees
     * off, one every 1.6 blocks out to 26, each up a tick after the last (it runs at you at about 30 blocks a second; sidestep it). Each spike throws
     * whoever stands on it into the air and stands solid for a second and a half.
     */
    private void spikeLine(LivingEntity t, float turn) {
        faceNow(t);
        if (turn == 0) {
            play("k_sow", 36);
            root(34);
        }
        Vec3 aim = lead(t, 14);
        sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 5F, 0.5F);
        after(12, () -> {
            float yaw = (float) (Mth.atan2(aim.z - getZ(), aim.x - getX()) * Mth.RAD_TO_DEG) - 90F + turn;
            Vec3 dir = Vec3.directionFromRotation(0, yaw);
            double start = getBbWidth() * 0.5 + 1.5;
            int n = 16;
            for (int i = 0; i < n; i++) {
                Vec3 p = position().add(dir.scale(start + i * 1.6));
                KotmFx.pillarOf(this, p, 3.0F + (i % 3) * 0.6F, 0.8F, i, dmg(22), (i % 4 == 3 ? Blocks.SCULK_CATALYST : Blocks.SCULK).defaultBlockState());
            }
            KotmFx.lane(this, position().add(dir.scale(start)), yaw, n * 1.6, 2.0, 6, palette());
            KotmFx.shake(server(), position(), 24, 0.7F, 10);
        });
    }

    private void stagger() {
        rearing = 0;
        staggered = 60;
        releaseAll();
        play("k_stagger", 60);
        root(60);
        sound(GrumpzillaReg.HURT.get(), 4F, 0.5F);
        sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 3F, 1.4F);
        fx("blast", ahead(2, 8, 0)).scale(1.2).send();
    }

    /** The light goes out for all within 40 for 12 seconds, and for that long it hears twice as well. */
    private void blackout() {
        fxOn("blackout", 0, 4, 0).send();
        play("roar", 60);
        root(40);
        blackout = 240;
        sound(net.minecraft.sounds.SoundEvents.WARDEN_ROAR, 6F, 0.5F);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 40)) v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 240, 0, false, false));
    }

    /**
     * It listens. A target within 40 that sprints, jumps or lands a blow makes noise; sneaking and standing let it fade. Enough of it (a second and a half
     * of running; half that in the blackout) and it turns to the sound and drives a line of sculk spikes at it (it used to answer with a line of
     * particles that harmed: now the ground itself comes up).
     */
    private void listen(LivingEntity t) {
        if (blackout > 0) blackout--;
        if (rearing > 0) rearing--;
        if (staggered > 0) staggered--;
        if (deaf > 0) { deaf--; return; }
        if (t == null || !t.isAlive() || distanceTo(t) > 40) { noise = 0; return; }
        boolean loud = !t.isShiftKeyDown() && (t.isSprinting() || (!t.onGround() && t.getDeltaMovement().y > 0.1) || t.swinging);
        noise = loud ? noise + 1 : Math.max(0, noise - 2);
        if (noise < (blackout > 0 ? 15 : 30) || isActing() || staggered > 0 || !brainFree()) return;
        noise = 0;
        deaf = 120;
        level().playSound(null, t.getX(), t.getY(), t.getZ(), net.minecraft.sounds.SoundEvents.SCULK_CLICKING, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
        spikeLine(t, 0);
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> bells = new java.util.ArrayList<>();

    /**
     * Sculk bells: it drives its fists into the ground (k_sow) and three bells of sculk come up round the target, one between them. Each listens
     * for twenty seconds: whoever runs, jumps or swings within seven blocks of one sets it ringing, and a moment later the ground under them comes up
     * in sculk spikes, and the Grumpzilla turns to the sound. Three blows beside a bell break it; sneaking past one is safe.
     */
    private void sowBells(LivingEntity t) {
        faceNow(t);
        play("k_sow", 36);
        root(36);
        sound(net.minecraft.sounds.SoundEvents.SCULK_SHRIEKER_SHRIEK, 5F, 0.5F);
        after(13, () -> {
            KotmFx.shake(server(), position(), 24, 0.6F, 10);
            Vec3 c = t.position();
            double base = Math.atan2(getZ() - c.z, getX() - c.x);
            for (int i = 0; i < 3; i++) {
                double an = base + Math.PI * 2 * i / 3 + (random.nextDouble() - 0.5) * 0.5, r = i == 0 ? 5 : 8;
                double x = c.x + Math.cos(an) * r, z = c.z + Math.sin(an) * r;
                bell(new Vec3(x, KotmFx.groundY(level(), x, c.y + 2, z), z), i * 4);
            }
        });
    }

    private void bell(Vec3 at, int delay) {
        after(delay, () -> {
            fx("hit", at.add(0, 0.5, 0)).dir(new Vec3(0, 1, 0)).send();
            level().playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.SCULK_CATALYST_BLOOM, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
            int[] st = {3, 0, 0};          // blows left, ringing (ticks to the eruption), rest
            LivingEntity[] heard = {null};
            var b = KotmFx.prop(this, "sculk_bell", at, 2.4F, 400).anim("listen").fixedFacing(random.nextFloat() * 360, 0);
            b.tick(p -> {
                if (p.tickCount % 10 == 0) server().sendParticles(ParticleTypes.SCULK_CHARGE_POP, p.getX(), p.getY() + 0.3, p.getZ(), 4, 1.2, 0.1, 1.2, 0.01);
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.6)) {
                    if (!(v.swinging && v.swingTime == 1)) continue;
                    level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.SCULK_SENSOR_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.8F);
                    if (--st[0] <= 0) {
                        server().sendParticles(ParticleTypes.SCULK_SOUL, p.getX(), p.getY() + 1, p.getZ(), 30, 0.5, 0.8, 0.5, 0.1);
                        bells.remove(p);
                        p.discard();
                        return;
                    }
                    st[1] = 0;
                    p.anim("listen");
                }
                if (st[2] > 0) st[2]--;
                if (st[1] > 0) {
                    if (--st[1] == 0 && heard[0] != null) erupt(p, heard[0]);
                    return;
                }
                if (st[2] > 0) return;
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 7)) {
                    if (v.isShiftKeyDown() || !(v.isSprinting() || (!v.onGround() && v.getDeltaMovement().y > 0.1) || (v.swinging && v.swingTime == 1))) continue;
                    heard[0] = v;
                    st[1] = 14;
                    st[2] = 50;
                    p.anim("ring");
                    level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.SCULK_SHRIEKER_SHRIEK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 1.2F);
                    KotmFx.ring(this, v.position(), 2.2, 14, palette());
                    if (!isActing()) lookAt(v, 180, 90);
                    break;
                }
            }).end(p -> { bells.remove(p); server().sendParticles(ParticleTypes.SCULK_SOUL, p.getX(), p.getY() + 1, p.getZ(), 12, 0.4, 0.6, 0.4, 0.05); p.discard(); });
            bells.add(b);
        });
    }

    /** A bell's answer: a ring of sculk spikes up round where the sound was (warned 14 ticks before by the ring), one in the middle. */
    private void erupt(com.groid.cinematics.added.kotm.fx.KotmPropEntity p, LivingEntity v) {
        p.anim("listen");
        Vec3 c = v.position();
        KotmFx.pillarOf(this, c, 3.4F, 0.9F, 0, dmg(16), Blocks.SCULK.defaultBlockState());
        for (int i = 0; i < 5; i++) {
            double an = Math.PI * 2 * i / 5;
            KotmFx.pillarOf(this, c.add(Math.cos(an) * 2.2, 0, Math.sin(an) * 2.2), 2.6F, 0.7F, 2, dmg(10), Blocks.SCULK.defaultBlockState());
        }
        level().playSound(null, c.x, c.y, c.z, net.minecraft.sounds.SoundEvents.SCULK_SHRIEKER_SHRIEK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.8F);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, staggered > 0 ? amount * 1.5F : amount);
        if (r && !level().isClientSide && rearing > 0 && (rearHurt += amount) >= 45) stagger();
        return r;
    }

    @Override
    public void strike(LivingEntity t, KotmStrike s) {
        super.strike(t, s);
        if ("k_belly".equals(s.anim())) {           // the rear before the slam is its opening
            rearing = 18;
            rearHurt = 0;
            sound(GrumpzillaReg.ROAR.get(), 4F, 0.7F);
        }
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "grumpzilla";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!moving) return idleAnim();
        return isAggressive() || isSprinting() ? "run" : walkAnim();
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected int deathTicks() {
        return 20;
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
    protected BossEvent.BossBarColor barColor() {
        return BossEvent.BossBarColor.BLUE;
    }

    @Override
    protected double meleeSpeed() {
        return 1.4D;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 64.0D;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return GrumpzillaReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return GrumpzillaReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return GrumpzillaReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(GrumpzillaReg.WALK.get(), 0.15F, 1.0F);
    }

    /** The tameable form's entrance (the boss form had none): no root, it walks while it roars, as there. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        play("roar", 80);
        sound(SoundEvents.WARDEN_ROAR, 1.0F);
        return d;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        passives();
        listen(target);
        tickSprint(target);
    }

    /** GrumpIdle and the walking procedure: regeneration, strength by night, dolphin's grace, the body clearing its way, the ground going to sculk. */
    private void passives() {
        if (tickCount % 60 == 0) addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false));
        if (level().isDay()) removeEffect(MobEffects.DAMAGE_BOOST);
        else if (tickCount % 20 == 0 || !hasEffect(MobEffects.DAMAGE_BOOST)) addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, false));
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 3, false, false));
        // the original's grumpair template: 9 wide, 10 tall of air every tick; soft blocks every half second here
        else if (tickCount % 10 == 0) carve(4, 10, 3.0F);
        if (tickCount % 25 == 0) corrupt();
    }

    private boolean griefing() {
        return level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** What none of its sculk may replace. The wither tag holds the bedrock of the original's list and the other blocks that must never go. */
    private static boolean hardened(BlockState s) {
        return s.isAir() || s.is(BlockTags.WITHER_IMMUNE) || s.is(Blocks.OBSIDIAN) || s.is(Blocks.CRYING_OBSIDIAN);
    }

    private void corrupt() {
        if (!griefing()) return;
        ServerLevel s = server();
        BlockPos base = blockPosition();
        for (int i = 0; i < 20; i++) {
            BlockPos p = base.offset(random.nextInt(17) - 8, random.nextInt(3) - 1, random.nextInt(17) - 8);
            BlockState state = s.getBlockState(p);
            if (hardened(state) || !state.getFluidState().isEmpty() || state.is(Blocks.SCULK) || state.is(Blocks.SCULK_CATALYST)) continue;
            // GROID: catalysts kept rare (2 in 100): each one runs vanilla sculk spreading on every death near it, and at the original's 30 in 100 a
            // fought-over field stalled the server for seconds at a time (seen in the kotmall films, 2026-11-10)
            s.setBlock(p, random.nextInt(100) < 98 ? Blocks.SCULK.defaultBlockState() : Blocks.SCULK_CATALYST.defaultBlockState(), 3);
            double px = p.getX() + 0.5D + (random.nextDouble() - 0.5D), py = p.getY() + 0.5D + (random.nextDouble() - 0.5D), pz = p.getZ() + 0.5D + (random.nextDouble() - 0.5D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, px, py, pz, 4, 0.2D, 0.2D, 0.2D, 0.02D);
            s.sendParticles(ParticleTypes.SOUL, px, py, pz, 3, 0.15D, 0.15D, 0.15D, 0.03D);
            if (random.nextFloat() < 0.3F) s.sendParticles(ParticleTypes.ASH, px, py, pz, 3, 0.25D, 0.2D, 0.25D, 0.02D);
        }
    }

    /** The rider's sprint key, given to the AI: its speed V and sprint flag, to close on a far target. */
    private void tickSprint(LivingEntity target) {
        if (target != null && target.isAlive() && isAggressive() && !hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && distanceTo(target) > SPRINT_FROM) sprintTicks = Math.max(sprintTicks, 5);
        if (sprintTicks > 0) {
            sprintTicks--;
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 5, false, false));
            setSprinting(true);
        } else if (isSprinting()) {
            setSprinting(false);
        }
    }

    private void shove() {
        play("attack_4", 25);
        root(20);
        double x = getX(), y = getY(), z = getZ();
        fx("blast", position()).scale(0.8).send();
        sound(GrumpzillaReg.HIT.get(), 1.0F, 0.5F);
        AABB box = new AABB(x - 6.0D, y, z - 6.0D, x + 6.0D, y + 3.0D, z + 6.0D);
        for (LivingEntity t : foes(6.0D)) {
            if (!t.getBoundingBox().intersects(box)) continue;
            Vec3 knock = new Vec3(t.getX() - x, 0.5D, t.getZ() - z).normalize().scale(3.5D);
            fling(t, knock.x, knock.y, knock.z);
        }
    }

    private void roar() {
        play("roar", 80);
        sound(SoundEvents.WARDEN_ROAR, 1.0F, 0.5F);
        LivingEntity t = getTarget();
        if (t != null) {
            t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 1));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        }
    }

    /** The rider's roar key, given to the AI: it plants itself and bellows. */
    private void bellow() {
        play("roar", 80);
        sound(GrumpzillaReg.ROAR.get(), 1.0F);
        root(95);
    }

    /** Chorus: three stomps and the belly, each a ring of sound that runs further and hits harder than the last. (clip g_chorus, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void chorus(LivingEntity t) {
        faceNow(t);
        play("g_chorus", 54);
        root(52);
        after(10, () -> { KotmSig.slam(this, ahead(4, 0, 0), 5, 32, "chorus_ring", 0.9F, 1.0, 0.7); });
        after(26, () -> { KotmSig.slam(this, ahead(7, 0, 0), 7, 36, "chorus_ring", 1.2F, 1.2, 0.8); });
        after(47, () -> { KotmSig.slam(this, ahead(3, 0, 0), 10, 50, "chorus_ring", 1.7F, 1.6, 1.0); });
    }

    /** Deafening Roar: the roar drags everything in, then a cone of sound that throws, blinds and slows. (clip g_deafen, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void deafen(LivingEntity t) {
        faceNow(t);
        play("g_deafen", 58);
        root(56);
        after(26, () -> { KotmSig.pull(this, 18, 0.3); });
        after(32, () -> { KotmSig.pull(this, 18, 0.35); });
        after(43, () -> { KotmSig.cone(this, 16, 55, 46, 2.2, 0.5, 0, "deafen_cone", 4, 3);for (LivingEntity v : com.groid.cinematics.added.kotm.fx.KotmFx.around(level(), this, position(), 16)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 70, 0, false, true));for (LivingEntity v : com.groid.cinematics.added.kotm.fx.KotmFx.around(level(), this, position(), 16)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 70, 2, false, true)); });
    }
}
