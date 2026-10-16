package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>Paimon</b>, Azazel's lieutenant, the last gatekeeper of his mind (docs/PAIMON.md). Body and clips from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT,
 * NOTICE-paimon.txt), rebuilt by tools/gen_paimon_assets.py; the fight and its effects are ours.
 * <ul>
 * <li><b>The True Paimon</b> ({@link #isTrue}) holds the Nether Mansion's door ({@link PaimonGate}). He does not die: he breaks to <i>ash</i> and the door opens until he
 *     is reborn. In the fight, at a third of his life, he falls to ash and stands up out of it (the third phase).</li>
 * <li><b>An Echo</b>: what a strong enough Calling raises in the Hierophant's place ({@link Calling}): less life, slower wind-ups, two phases, no rising from the ash;
 *     warded by the altar's seals as the Hierophant is.</li>
 * </ul>
 * He is a demon: he never walks. He <b>floats</b> about a body's height off the ground (no gravity, flying movement), drifting after his quarry and closing in by his
 * workings (dashes, blinks, dives). Everything he does is shown first and lands after, and every effect is geometry drawn by {@code client/PaimonFx} from one
 * {@link PaimonCast} packet per effect: no particles.
 */
public class Paimon extends OccultMob {
    private static final EntityDataAccessor<Boolean> TRUE = SynchedEntityData.defineId(Paimon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(Paimon.class, EntityDataSerializers.INT);
    public static final String[] MOVES = {"slash_left", "slash_right", "spin_slash", "royal_a", "royal_b", "royal_finisher", "horizon", "rush_charge", "rush",
            "teleport_out", "teleport_in", "aerial_charge", "dive", "halo_cast", "phantom_cast", "awaken", "stagger", "kneel", "ash", "ash_rise"};
    public static final float TRUE_HP = 3200, ECHO_HP = 1100, TRUE_SCALE = 2.0F, ECHO_SCALE = 1.6F;
    /** How high he hangs over the ground, in blocks. */
    private static final double HOVER = 1.4;
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.paimon.idle"), FLY = RawAnimation.begin().thenLoop("animation.paimon.fly"),
            RISE = RawAnimation.begin().thenPlay("animation.paimon.rise"), ASH = RawAnimation.begin().thenPlayAndHold("animation.paimon.ash");

    public static SoundEvent sfx(String name) {
        return SoundEvent.createVariableRangeEvent(GroidCinematics.id("paimon." + name));
    }

    private record Step(int at, Runnable run) {}

    private final List<Step> steps = new ArrayList<>();
    private final ServerBossEvent bar = new ServerBossEvent(net.minecraft.network.chat.Component.translatable("entity.groidcinematics.paimon"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
    private int combo, nextRush, nextComet, nextHalo, nextKneel, nextPhantom, nextBlink, nextHorizon;
    private boolean ashed;

    public Paimon(EntityType<? extends Monster> type, Level level) {
        super(type, level, "paimon", "rise", 24, "ash", 60);
        xpReward = 400;
        setPersistenceRequired();
        setNoGravity(true);
        moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(ECHO_HP, 18, 20, 0.36).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64).add(Attributes.FLYING_SPEED, 1.1);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    // ------------------------------------------------------------------ what he is

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TRUE, false);
        entityData.define(PHASE, 1);
    }

    public boolean isTrue() {
        return entityData.get(TRUE);
    }

    public int phase() {
        return entityData.get(PHASE);
    }

    public void makeTrue() {
        entityData.set(TRUE, true);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(TRUE_HP);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(28);
        getAttribute(Attributes.ARMOR).setBaseValue(22);
        getAttribute(Attributes.FLYING_SPEED).setBaseValue(1.35);
        harden(this);
        refreshDimensions();
        trueBar();
    }

    private void trueBar() {
        bar.setName(net.minecraft.network.chat.Component.translatable("entity.groidcinematics.paimon.true"));
        bar.setColor(BossEvent.BossBarColor.RED);
    }

    public float scale() {
        return isTrue() ? TRUE_SCALE : ECHO_SCALE;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(scale() / ECHO_SCALE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (TRUE.equals(key)) refreshDimensions();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("TruePaimon", isTrue());
        tag.putInt("PaimonPhase", phase());
        tag.putBoolean("Ashed", ashed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TRUE, tag.getBoolean("TruePaimon"));
        entityData.set(PHASE, Math.max(1, tag.getInt("PaimonPhase")));
        ashed = tag.getBoolean("Ashed");
        if (isTrue()) trueBar();
    }

    @Override
    protected String[] moves() {
        return MOVES;
    }

    @Override
    protected boolean ambientFlames() {
        return false;
    }

    /** He floats: idle is a hover, moving is flight; he rises out of ash and dies into it. */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 5, s -> {
            if (isDeadOrDying()) return s.setAndContinue(ASH);
            if (isRising()) return s.setAndContinue(RISE);
            return s.setAndContinue(getDeltaMovement().horizontalDistanceSqr() > 0.012 ? FLY : IDLE);
        }));
        var act = new AnimationController<>(this, "act", 2, s -> PlayState.STOP);
        for (String m : moves()) act.triggerableAnim(m, RawAnimation.begin().thenPlay("animation.paimon." + m));
        controllers.add(act);
    }

    // ------------------------------------------------------------------ the boss bar

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        bar.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    // ------------------------------------------------------------------ ticking

    private float slow() {
        if (!isTrue()) return phase() >= 2 ? 0.85F : 0.95F;
        return phase() >= 3 ? 0.55F : phase() == 2 ? 0.68F : 0.8F;
    }

    private int ticks(int base) {
        return Math.max(2, Math.round(base * slow()));
    }

    private float dmg(float mult) {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * mult;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        bar.setProgress(getHealth() / getMaxHealth());
        if (!steps.isEmpty()) {
            getNavigation().stop();
            for (Step s : new ArrayList<>(steps)) if (tickCount >= s.at) {
                steps.remove(s);
                if (isAlive()) s.run.run();
            }
        }
        hover();
        Vec3 c = Calling.centre(this);                                  // an Echo is held to its altar
        if (c != null && position().subtract(c).multiply(1, 0, 1).length() > Calling.radius(this) + 4 && tickCount % 20 == 0) teleportTo(c.x, c.y + HOVER, c.z);
        phaseCheck();
    }

    /** Holds him about {@link #HOVER} over the ground below (a short scan down; at most once a tick, cheap), with a slow bob, unless a working has him in the air. */
    private void hover() {
        if (!isAlive() || isRising()) return;
        int ground = level().getMinBuildHeight();
        BlockPos.MutableBlockPos m = blockPosition().mutable();
        for (int i = 0; i < 8; i++, m.move(0, -1, 0)) if (!level().getBlockState(m).getCollisionShape(level(), m).isEmpty()) {
            ground = m.getY() + 1;
            break;
        }
        double want = ground + HOVER + Math.sin(tickCount * 0.08) * 0.15;
        Vec3 v = getDeltaMovement();
        if (steps.isEmpty()) {
            LivingEntity t = getTarget();
            if (t != null && t.isAlive() && tickCount >= busyUntil) {         // drift after the quarry, keeping a little off
                Vec3 to = t.position().subtract(position()).multiply(1, 0, 1);
                if (to.length() > 2.4) getMoveControl().setWantedPosition(t.getX(), want, t.getZ(), 1.6);
            }
        }
        setDeltaMovement(v.x, v.y + (want - getY()) * 0.08, v.z);
    }

    @Override
    public boolean causeFallDamage(float distance, float mult, DamageSource source) {
        return false;
    }

    private void at(int delay, Runnable r) {
        steps.add(new Step(tickCount + delay, r));
        busyUntil = Math.max(busyUntil, tickCount + delay + 2);
    }

    private void phaseCheck() {
        float f = getHealth() / getMaxHealth();
        if (phase() == 1 && f < 0.66F) {
            entityData.set(PHASE, 2);
            steps.clear();
            play("awaken", 34);
            sound(sfx("verdict"), 3F, 0.8F);
            cast(PaimonCast.SUN, position().add(0, getBbHeight() * 0.7, 0), position(), 1.6, 30);
            at(20, () -> shockwave(9, dmg(0.6F)));
        } else if (isTrue() && phase() == 2 && f < 0.33F && !ashed) {
            ashed = true;
            steps.clear();
            fallToAsh();
        }
    }

    private void cast(int kind, Vec3 a, Vec3 b, double size, int life) {
        PaimonCast.send(this, kind, a, b, size, life);
    }

    private void cast(int kind, Vec3 a, Vec3 b, double size, int life, int seed) {
        PaimonCast.send(this, kind, a, b, size, life, seed);
    }

    /** The ground under a point (a short scan down), for effects drawn on it. */
    private Vec3 floor(Vec3 p) {
        BlockPos.MutableBlockPos m = BlockPos.containing(p).mutable();
        for (int i = 0; i < 10; i++, m.move(0, -1, 0))
            if (!level().getBlockState(m).getCollisionShape(level(), m).isEmpty()) return new Vec3(p.x, m.getY() + 1, p.z);
        return p;
    }

    // ------------------------------------------------------------------ choosing what to do

    public static final String[] WORKINGS = {"royal", "rush", "horizon", "blink", "comet", "halo", "kneel", "phantoms", "ash"};

    public boolean perform(String working, LivingEntity t) {
        if (!(level() instanceof ServerLevel level)) return false;
        steps.clear();
        busyUntil = 0;
        switch (working) {
            case "royal" -> { combo = 2; royal(level, t); }
            case "rush" -> rush(level, t);
            case "horizon" -> horizon(level, t);
            case "blink" -> blink(level, t);
            case "comet" -> comet(level, t);
            case "halo" -> halo(level, t);
            case "kneel" -> kneel(level);
            case "phantoms" -> phantoms(level, t);
            case "ash" -> { ashed = true; fallToAsh(); }
            default -> { return false; }
        }
        return true;
    }

    public void forcePhase(int p) {
        entityData.set(PHASE, Math.max(1, Math.min(isTrue() ? 3 : 2, p)));
        if (p >= 3) ashed = true;
        setHealth(getMaxHealth() * (p >= 3 ? 0.3F : p == 2 ? 0.6F : 1F));
    }

    @Override
    protected void work(ServerLevel level, LivingEntity t) {
        if (!steps.isEmpty()) return;
        double d = distanceTo(t);
        lookAt(t, 60, 60);
        int p = phase();
        if (p >= 2 && tickCount >= nextKneel && d < 12 && random.nextInt(4) == 0) kneel(level);
        else if (isTrue() && p >= 3 && tickCount >= nextPhantom && random.nextInt(3) == 0) phantoms(level, t);
        else if (p >= 2 && tickCount >= nextComet && d > 7 && d < 34) comet(level, t);
        else if (p >= 2 && tickCount >= nextHalo && d > 5 && random.nextInt(3) == 0) halo(level, t);
        else if (tickCount >= nextRush && d > 6 && d < 26) rush(level, t);
        else if (tickCount >= nextHorizon && d < 9 && random.nextInt(3) == 0) horizon(level, t);
        else if (tickCount >= nextBlink && d > 4 && d < 30) blink(level, t);
        else if (d < 7) royal(level, t);
        else if (tickCount >= nextRush - 30 && d < 26) rush(level, t);              // never idle at range: run at you early
    }

    // ------------------------------------------------------------------ the blade

    /** Cuts: the half-circle he will cut is drawn at the ground, then he lunges through it and a crescent of light follows the blade. Every third is the Royal chain. */
    private void royal(ServerLevel level, LivingEntity t) {
        combo++;
        String[] cuts = combo % 2 == 0 ? new String[]{"royal_a", "royal_b", "royal_finisher"} : random.nextBoolean() ? new String[]{"slash_left", "slash_right", "slash_left"} : new String[]{"slash_right", "spin_slash"};
        int when = 0;
        for (int i = 0; i < cuts.length; i++) {
            String cut = cuts[i];
            boolean last = cut.equals("royal_finisher"), spin = cut.equals("spin_slash");
            int side = cut.endsWith("right") || cut.equals("royal_b") ? 1 : 0;
            int warn = ticks(last ? 7 : 4);
            double reach = spin ? 4.8 : last ? 6 : 5.2;
            at(when, () -> {
                Vec3 dir = facing(t);
                play(cut, warn + 6);
                sound(sfx("blade_draw"), 1.2F, 0.9F + random.nextFloat() * 0.2F);
                cast(PaimonCast.HORIZON, floor(position()), floor(position()).add(dir), reach, warn);
            });
            at(when + warn, () -> {
                Vec3 dir = facing(t);
                Vec3 step = dir.scale(last ? 3.0 : 2.0);
                if (level.noCollision(this, getBoundingBox().move(step))) setPos(getX() + step.x, getY(), getZ() + step.z);
                cast(PaimonCast.SLASH, floor(position()), floor(position()).add(dir), reach, 12, side | (spin ? 2 : 0) | (random.nextInt(16) << 2));
                sound(sfx("slash"), 1.6F, 0.8F + random.nextFloat() * 0.3F);
                for (Player p : inFan(dir, reach + 0.3, spin ? Math.PI : Math.PI / 2)) {
                    p.hurt(damageSources().mobAttack(this), dmg(last ? 1.5F : 0.9F));
                    if (last) p.push(dir.x * 0.6, 1.1, dir.z * 0.6);
                    p.hurtMarked = true;
                }
                if (last) cast(PaimonCast.IMPACT, floor(position().add(dir.scale(2))), position(), 3, 20);
            });
            when += warn + (last ? 6 : 2);
        }
    }

    /** Heavenbreaker Rush: a line is laid to you, and he runs it as a beam; the True Paimon turns and runs it again (three times in his last phase). */
    private void rush(ServerLevel level, LivingEntity t) {
        nextRush = tickCount + ticks(isTrue() ? 70 : 100);
        int runs = isTrue() ? (phase() >= 3 ? 4 : 3) : 2;
        play("rush_charge", ticks(14));
        sound(sfx("rush"), 1.6F, 1F);
        int when = 0;
        for (int i = 0; i < runs; i++) {
            int warn = ticks(i == 0 ? 11 : 7);
            final Vec3[] line = new Vec3[2];
            at(when, () -> {
                Vec3 dir = t.position().subtract(position()).multiply(1, 0, 1).normalize();
                line[0] = position();
                line[1] = position().add(dir.scale(distanceTo(t) + 4));
                cast(PaimonCast.LINE, floor(line[0]), floor(line[1]), 2.4, warn);
            });
            at(when + warn, () -> {
                act("rush");
                sound(sfx("impact"), 1.4F, 1.2F);
                cast(PaimonCast.BEAM, line[0].add(0, 1.2, 0), line[1].add(0, 1.2, 0), 1.2, 10);
                for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(line[0], line[1]).inflate(1.5, 2.5, 1.5),
                        p -> live(p) && onLine(p.position(), line[0], line[1], 1.4))) {
                    p.hurt(damageSources().mobAttack(this), dmg(1.2F));
                    p.setSecondsOnFire(3);
                }
                Vec3 land = line[1];
                if (!level.noCollision(this, getBoundingBox().move(land.subtract(position())))) land = line[0].add(line[1].subtract(line[0]).scale(0.5));
                teleportTo(land.x, getY(), land.z);
            });
            when += warn + 4;
        }
    }

    /** Crimson Horizon: a half-circle nine blocks wide is drawn before him at the ground, then a wall of light cuts along it. Jump it. */
    private void horizon(ServerLevel level, LivingEntity t) {
        nextHorizon = tickCount + ticks(90);
        int warn = ticks(16);
        Vec3 dir = facing(t);
        play("horizon", warn + 8);
        sound(sfx("fire_cast"), 2F, 0.8F);
        cast(PaimonCast.HORIZON, floor(position()), floor(position()).add(dir), 9, warn);
        at(warn, () -> {
            sound(sfx("slash"), 2.4F, 0.6F);
            cast(PaimonCast.HORIZON, floor(position()), floor(position()).add(dir), 9, 14, 1);
            for (Player p : inFan(dir, 9.3, Math.PI / 2)) if (p.onGround()) {
                p.hurt(damageSources().mobAttack(this), dmg(1.4F));
                p.setSecondsOnFire(5);
            }
        });
    }

    /** He is gone, and a sigil opens behind you; then he is there, already cutting. */
    private void blink(ServerLevel level, LivingEntity t) {
        nextBlink = tickCount + ticks(isTrue() ? 40 : 60);
        Vec3 to = t.position().add(t.getLookAngle().multiply(1, 0, 1).normalize().scale(-2.6)).add(0, HOVER, 0);
        if (!level.noCollision(this, getBoundingBox().move(to.subtract(position())))) return;
        int warn = ticks(8);
        play("teleport_out", warn);
        sound(sfx("teleport"), 1.3F, 1F);
        cast(PaimonCast.SIGIL, floor(to), to, 1.6, warn);
        at(warn, () -> {
            teleportTo(to.x, to.y, to.z);
            act("teleport_in");
        });
        at(warn + 3, () -> royal(level, t));
    }

    // ------------------------------------------------------------------ the halo (second phase on)

    /** Seraphic Comet: he rises out of reach; a sigil follows you and stops, and he comes down in it like a falling blade. */
    private void comet(ServerLevel level, LivingEntity t) {
        nextComet = tickCount + ticks(isTrue() ? 120 : 170);
        play("aerial_charge", ticks(16));
        sound(sfx("comet"), 2F, 0.9F);
        setDeltaMovement(0, 1.2, 0);
        hurtMarked = true;
        int follow = ticks(18), lock = ticks(12);
        final Vec3[] spot = {t.position()};
        for (int k = 0; k < follow; k += 6) at(k, () -> {
            spot[0] = t.position();
            cast(PaimonCast.SIGIL, floor(spot[0]), spot[0], 4, 7);
        });
        at(follow, () -> {
            spot[0] = t.position();
            cast(PaimonCast.SIGIL, floor(spot[0]), spot[0], 4, lock);
            cast(PaimonCast.BLADE, floor(spot[0]).add(0, 16, 0), floor(spot[0]), 7, lock + 24);
        });
        at(follow + lock, () -> {
            Vec3 g = floor(spot[0]);
            teleportTo(g.x, g.y + HOVER, g.z);
            act("dive");
            sound(sfx("impact"), 2.6F, 0.6F);
            shockwave(4.2, dmg(1.6F));
        });
    }

    /** Imperial Halo Barrage: sigils open where you are going, one after another; out of each a blade falls and a column of light stands. */
    private void halo(ServerLevel level, LivingEntity t) {
        nextHalo = tickCount + ticks(140);
        int n = isTrue() ? 7 : 5, warn = ticks(14);
        play("halo_cast", ticks(18));
        sound(sfx("halo"), 2F, 1F);
        for (int i = 0; i < n; i++) {
            int start = i * ticks(6);
            final Vec3[] spot = new Vec3[1];
            at(start, () -> {
                spot[0] = floor(t.position().add(t.getDeltaMovement().multiply(10, 0, 10)));
                cast(PaimonCast.SIGIL, spot[0], spot[0], 2, warn);
                cast(PaimonCast.BLADE, spot[0].add(0, 12, 0), spot[0], 4.5, warn + 20);
            });
            at(start + warn, () -> {
                cast(PaimonCast.PILLAR, spot[0], spot[0], 1.3, 22);
                level.playSound(null, BlockPos.containing(spot[0]), sfx("beam"), SoundSource.HOSTILE, 1.4F, 1.1F);
                for (Player p : near(spot[0], 2.0)) {
                    p.hurt(damageSources().indirectMagic(this, this), dmg(0.8F));
                    p.setSecondsOnFire(4);
                }
            });
        }
    }

    /** Kneel: a great sigil closes about him while his hand goes down, and seven blades hang over its rim. Whoever kneels (crouches) is spared and slowed; whoever stands is struck. */
    private void kneel(ServerLevel level) {
        nextKneel = tickCount + ticks(isTrue() ? 240 : 340);
        int warn = ticks(26);
        double r = isTrue() ? 13 : 10;
        play("kneel", warn + 10);
        sound(sfx("edict"), 3F, 0.7F);
        Vec3 c = floor(position());
        cast(PaimonCast.SIGIL, c, c, r, warn);
        for (int i = 0; i < 7; i++) {
            double ang = i * Math.PI * 2 / 7;
            Vec3 at = floor(c.add(Math.cos(ang) * r * 0.8, 0, Math.sin(ang) * r * 0.8));
            cast(PaimonCast.BLADE, at.add(0, 14, 0), at, 5, warn + 22);
        }
        at(warn, () -> {
            sound(sfx("verdict"), 3F, 0.6F);
            cast(PaimonCast.IMPACT, c, c, r, 26);
            for (Player p : near(position(), r)) {
                if (p.isCrouching()) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                else {
                    p.hurt(damageSources().indirectMagic(this, this), dmg(isTrue() ? 2.2F : 1.6F));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4));
                    p.push(0, -1, 0);
                    p.hurtMarked = true;
                }
            }
        });
    }

    // ------------------------------------------------------------------ the ash (the True Paimon's third phase)

    /** At a third of his life he falls to ash under a black sun and stands up out of it in a column of light: untouchable a moment, a little mended, faster after. */
    private void fallToAsh() {
        play("ash", 60);
        sound(sfx("soul"), 3F, 0.6F);
        setInvulnerable(true);
        cast(PaimonCast.SUN, position().add(0, getBbHeight() + 2, 0), position(), 1.8, 85);
        at(50, () -> {
            play("ash_rise", 40);
            sound(sfx("rebirth"), 3F, 0.8F);
            cast(PaimonCast.PILLAR, floor(position()), position(), 2.2, 36);
        });
        at(85, () -> {
            setInvulnerable(false);
            heal(getMaxHealth() * 0.12F);
            entityData.set(PHASE, 3);
            shockwave(10, dmg(0.8F));
        });
    }

    /** Phantom Procession: lines are laid across the ground through where you stand, and the ghosts of his cuts run them as beams. */
    private void phantoms(ServerLevel level, LivingEntity t) {
        nextPhantom = tickCount + ticks(180);
        play("phantom_cast", ticks(20));
        sound(sfx("phantom"), 2.2F, 0.9F);
        int warn = ticks(14);
        for (int i = 0; i < 4; i++) {
            int start = i * ticks(7);
            final Vec3[] line = new Vec3[2];
            at(start, () -> {
                double a = random.nextDouble() * Math.PI * 2;
                Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(12);
                line[0] = t.position().subtract(d);
                line[1] = t.position().add(d);
                cast(PaimonCast.LINE, floor(line[0]), floor(line[1]), 2, warn);
            });
            at(start + warn, () -> {
                cast(PaimonCast.BEAM, line[0].add(0, 1, 0), line[1].add(0, 1, 0), 0.9, 9);
                level.playSound(null, BlockPos.containing(line[1]), sfx("slash"), SoundSource.HOSTILE, 1.4F, 0.6F);
                for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(line[0], line[1]).inflate(1.5, 2.5, 1.5),
                        p -> live(p) && onLine(p.position(), line[0], line[1], 1.2))) p.hurt(damageSources().indirectMagic(this, this), dmg(0.9F));
            });
        }
    }

    // ------------------------------------------------------------------ helpers

    private void shockwave(double r, float damage) {
        cast(PaimonCast.IMPACT, floor(position()), position(), r, 24);
        for (Player p : near(position(), r)) {
            p.hurt(damageSources().mobAttack(this), damage);
            Vec3 away = p.position().subtract(position()).multiply(1, 0, 1).normalize();
            p.push(away.x * 1.4, 0.6, away.z * 1.4);
            p.hurtMarked = true;
        }
    }

    private Vec3 facing(LivingEntity t) {
        Vec3 d = t.position().subtract(position()).multiply(1, 0, 1);
        return d.lengthSqr() < 1e-4 ? getLookAngle().multiply(1, 0, 1).normalize() : d.normalize();
    }

    private static boolean live(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    private List<Player> near(Vec3 c, double r) {
        return playersNear(c, r);
    }

    private List<Player> inFan(Vec3 dir, double r, double half) {
        List<Player> out = new ArrayList<>();
        for (Player p : near(position(), r)) {
            Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
            if (to.lengthSqr() < 1 || Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(dir)))) <= half) out.add(p);
        }
        return out;
    }

    static boolean onLine(Vec3 p, Vec3 a, Vec3 b, double width) {
        Vec3 ab = b.subtract(a).multiply(1, 0, 1), ap = p.subtract(a).multiply(1, 0, 1);
        double len = ab.lengthSqr();
        double k = len < 1e-6 ? 0 : Math.max(0, Math.min(1, ap.dot(ab) / len));
        return ap.subtract(ab.scale(k)).length() <= width;
    }

    // ------------------------------------------------------------------ what a blow takes, and the end

    @Override
    protected float wardFactor(DamageSource source) {
        return super.wardFactor(source) * Calling.wardFactor(this);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) amount = Math.min(amount, getMaxHealth() * 0.06F);
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        setNoGravity(false);
        super.die(source);
        if (level() instanceof ServerLevel sl) {
            cast(PaimonCast.SUN, position().add(0, getBbHeight() * 0.6, 0), position(), 1.4, 60);
            if (isTrue()) PaimonGate.ashed(sl.getServer(), this);
        }
        bar.removeAllPlayers();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {}

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }
}
