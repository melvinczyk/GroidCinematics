package com.groid.cinematics.added.kotm;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: the chassis of the ported KOTM mobs (docs/THIRD_PARTY.md). The originals are MCreator {@code TamableAnimal}s driven by global tick events and a static work queue; here each
 * is a plain {@link Monster} hostile to players, with no owner, taming, riding, items or drops. A mob supplies its numbers, {@link #registerMoves} and {@link #combatTick}; this holds
 * what all of them share: a synced one-shot animation, delayed hits tied to this entity, the boss bar, target goals and damage helpers.
 */
public abstract class KotmBeast extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ANIMATION_SEQ = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);

    private record Later(int at, Runnable work) {}

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossBar;
    private final List<Later> later = new ArrayList<>();
    private final Map<String, Runnable> moves = new LinkedHashMap<>();
    private int age;
    private int rootedUntil;
    private int actingUntil;
    private int seenSeq;
    private boolean actionPlaying;
    private final List<Attack> attacks = new ArrayList<>();
    private final Map<String, Integer> readyAt = new java.util.HashMap<>();
    private int nextAttackAt = 40;
    private int rangedReadyAt = 0;
    private boolean enraged;
    private static final java.util.UUID ENRAGE_SPEED = java.util.UUID.fromString("6c1f2b7e-6a0e-4c8f-9f63-1a7a2d0c4e11");

    protected KotmBeast(EntityType<? extends KotmBeast> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setMaxUpStep(2.0F);
        this.setPersistenceRequired();
        this.bossBar = new ServerBossEvent(getDisplayName(), barColor(), BossEvent.BossBarOverlay.PROGRESS);
        registerMoves(moves);
        registerAttacks(attacks);
        for (String[] b : bodyBlows()) {
            int ticks = Math.round(Float.parseFloat(b[2]) * 20), at = Math.round(ticks * Float.parseFloat(b[3]));
            attacks.add(Attack.melee(b[0], meleeRange() + 2, 10, 20 + ticks, ticks, t -> bodyBlow(b[1], ticks, at, b[4], t)));
        }
        for (Attack a : attacks) moves.putIfAbsent(a.name(), () -> { LivingEntity t = getTarget(); if (t != null) a.run().accept(t); });
    }

    // ---- what a mob supplies ----------------------------------------------------------------------------------------------------------

    /** Its moves by name, as {@code moves.put("smash", this::smash)}: {@link #combatTick} runs them on the original's timing and {@code /groid kotm move} runs one to test it. */
    protected abstract void registerMoves(Map<String, Runnable> moves);

    /** Runs once a server tick while alive, with the target if there is one: the original's attack cycle goes here. */
    protected abstract void combatTick(LivingEntity target);

    /** The texture's file name without {@code .png} ({@link #setTexture} changes it later). Called from the constructor: a constant only. */
    protected abstract String defaultTexture();

    protected String idleAnim() { return "idle"; }
    protected String walkAnim() { return "walk"; }

    private double animRate = 1.0;

    /** Ground speed (blocks a tick) at which its walk loop's feet match the ground; the loop plays faster or slower to keep them planted. */
    protected double strideSpeed() {
        var a = getAttribute(Attributes.MOVEMENT_SPEED);
        return Math.max(0.06, (a == null ? 0.25 : a.getBaseValue()) * 0.95);
    }

    /** How many times faster than the walk its run loop covers ground. */
    protected double runStride() { return 1.9; }
    /** The looping animation to play while no one-shot runs; override for flight, swimming, a sprint. */
    protected String loopAnim(boolean moving) { return moving ? walkAnim() : idleAnim(); }
    /** Played while dying, or null for the vanilla fall over. */
    protected String deathAnim() { return null; }
    /** How long the body stays before it goes: the length of {@link #deathAnim}. */
    protected int deathTicks() { return 20; }
    /** Played once when it spawns, or null. */
    protected String birthAnim() { return null; }
    protected int birthAnimTicks() { return 0; }
    /** The plain melee swing: picks an animation for a landed hit, or null for none. */
    protected String meleeAnim() { return null; }
    protected BossEvent.BossBarColor barColor() { return BossEvent.BossBarColor.RED; }
    /** False for a helper or a small phase: no bar on the screen. */
    protected boolean hasBossBar() { return true; }
    protected double meleeSpeed() { return 1.0D; }

    /** Its pace closing on a target (the speed attribute times this): quicker than it was, the gait loop speeds up to match. */
    public double chaseSpeed() { return meleeSpeed() * 1.7D; }
    /** Squared reach of the melee goal; big bodies need much more than vanilla's. */
    protected double meleeReachSqr(LivingEntity target) { return getBbWidth() * getBbWidth() * 2.0D + target.getBbWidth(); }
    /** Damage this body ignores (the original's {@code hurt} filter). */
    protected boolean immuneTo(DamageSource source) { return false; }

    // ---- the combat brain ---------------------------------------------------------------------------------------------------------------

    /**
     * One of a beast's attacks for the brain: used when the target is between {@code min} and {@code max} blocks off (from the body's edge), picked by
     * {@code weight}, not again for {@code cooldown} ticks, holding the brain for {@code busy} ticks. {@code ranged} ones are favoured when the target
     * cannot be reached (up a tower, over water, behind walls); {@code enraged} ones only come once it is below half health.
     */
    public record Attack(String name, double min, double max, int weight, int cooldown, int busy, boolean ranged, boolean enraged, Consumer<LivingEntity> run) {
        public static Attack melee(String name, double max, int weight, int cooldown, int busy, Consumer<LivingEntity> run) {
            return new Attack(name, 0, max, weight, cooldown, busy, false, false, run);
        }

        public static Attack ranged(String name, double min, double max, int weight, int cooldown, int busy, Consumer<LivingEntity> run) {
            return new Attack(name, min, max, weight, cooldown, busy, true, false, run);
        }

        public Attack rage() {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, true, run);
        }
    }

    /** The beast's attacks (the brain picks among them); none keeps the old clock in {@link #combatTick}. */
    protected void registerAttacks(List<Attack> attacks) {}

    /** Ticks of breath between two attacks (shorter once enraged). */
    protected int attackGap() { return 14; }

    /** What it does on falling below half health, once (a roar by default). */
    protected void onEnrage() {
        String r = roarAnim();
        if (r != null) {
            play(r, 40);
            root(30);
        }
        sound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 5F, 0.5F);
        KotmFx.shake(server(), position(), 40, 1.2F, 30);
        KotmFx.wave(this, position(), 18, 0.8, 2.5, 12F, palette());
    }

    /** Its roar's animation, or null. */
    protected String roarAnim() { return null; }

    /** The colour of its power (its beams, waves, blasts). */
    public FxPalette palette() { return FxPalette.RED; }

    public boolean enraged() { return enraged; }

    /** A multiplier for its blows: up a fifth once enraged. */
    public float dmg(float base) { return base * (enraged ? 1.2F : 1F); }

    // ---- a beast's own art ---------------------------------------------------------------------------------------------------------------

    /** One of its own props (tools/port_kotm_props.py): kind, where, size, facing, life; glowing ones fullbright. */
    public com.groid.cinematics.added.kotm.fx.KotmPropEntity prop(String kind, Vec3 at, float scale, float yaw, int ticks, boolean glow) {
        return KotmFx.prop(this, kind, at, scale, yaw, 0, glow, ticks);
    }

    /** Harm (through armour, as all its blows) and throw everyone of its foes within r of a point. */
    public void hitAt(Vec3 at, double r, float damage, double out, double up) {
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) {
            KotmFx.hit(this, v, damage, true);
            if (out != 0 || up != 0) KotmFx.fling(v, at, out, up);
        }
    }

    /** A prop flown from a point to where the target stands now, at speed blocks a tick; then the hit, at the spot it lands. */
    public void propShot(String kind, Vec3 from, LivingEntity t, double speed, float scale, boolean glow, java.util.function.Consumer<Vec3> land) {
        Vec3 to = t.position().add(0, 0.5, 0);
        Vec3 d = to.subtract(from);
        int ticks = (int) Math.max(4, Math.min(60, d.length() / speed));
        var e = KotmFx.prop(this, kind, from, scale, (float) (Math.atan2(-d.x, d.z) * 180 / Math.PI), 0, glow, ticks + 1);
        if (e != null) e.drift(d.scale(1.0 / ticks));
        after(ticks, () -> land.accept(to));
    }

    /** The ground's height under a point (props stand on it). */
    public Vec3 onGround(Vec3 at) {
        return new Vec3(at.x, KotmFx.groundY(level(), at.x, at.y + 4, at.z), at.z);
    }

    /** Dev only (-Pautoshot=kotmwalk): the brain picks no attacks, so the beasts just chase and their gaits can be watched. */
    public static boolean devNoAttacks;

    private void brainTick(LivingEntity t) {
        if (devNoAttacks) return;
        if (!enraged && getHealth() < getMaxHealth() * 0.5F) {
            enraged = true;
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && speed.getModifier(ENRAGE_SPEED) == null)
                speed.addPermanentModifier(new AttributeModifier(ENRAGE_SPEED, "kotm enraged", 0.1, AttributeModifier.Operation.MULTIPLY_BASE));
            onEnrage();
            nextAttackAt = age + 40;
            return;
        }
        if (attacks.isEmpty() || t == null || !t.isAlive() || isActing() || age < nextAttackAt) return;
        double d = Math.max(0, distanceTo(t) - getBbWidth() * 0.5 - t.getBbWidth() * 0.5);
        boolean stuck = t.getY() - getY() > 5 || (getNavigation().isDone() && d > meleeRange() + 2) || (t.isInWater() && !isInWater());
        int total = 0;
        List<Attack> ok = new ArrayList<>();
        for (Attack a : attacks) {
            if (a.enraged() && !enraged) continue;
            if (d < a.min() || d > a.max()) continue;
            if (readyAt.getOrDefault(a.name(), 0) > age) continue;
            if (a.ranged() && !a.enraged() && age < rangedReadyAt && !stuck) continue;    // between ranged moves it closes in on foot
            ok.add(a);
            total += weightNow(a, d, stuck);
        }
        if (ok.isEmpty()) return;
        int roll = random.nextInt(total);
        Attack pick = ok.get(0);
        for (Attack a : ok) {
            roll -= weightNow(a, d, stuck);
            if (roll < 0) {
                pick = a;
                break;
            }
        }
        lookAt(t, 180, 90);
        if (devNoAttacks || System.getProperty("kotm.logmoves") != null) com.groid.cinematics.GroidCinematics.LOG.info("[kotm] {} uses {} at {}", getType().getDescriptionId(), pick.name(), String.format("%.1f", d));
        pick.run().accept(t);
        readyAt.put(pick.name(), age + (int) (pick.cooldown() * (enraged ? 0.7F : 1F)));
        if (pick.ranged()) rangedReadyAt = age + pick.busy() + (enraged ? 70 : 120);
        nextAttackAt = age + pick.busy() + (int) (attackGap() * (enraged ? 0.55F : 1F));
        actingUntil = Math.max(actingUntil, age + pick.busy());
    }

    /** A move's weight now: far-off targets it cannot reach favour ranged moves; up close its body blows win most of the time. */
    private int weightNow(Attack a, double d, boolean stuck) {
        if (stuck && a.ranged()) return a.weight() * 4;
        if (d <= meleeRange() + 1.5) return a.ranged() ? a.weight() : a.weight() * 5;
        return a.weight();
    }

    /**
     * Its own body blows, each one of the original model's attack animations: {name, animation, length (s), hit at (0..1 of it), kind}; kind is
     * "bite" (a narrow hit straight ahead), "swipe" (a wide arc ahead), "slam" (heavy, ahead, knocks up and shakes), "around" (all round it: tail, spin, stomp).
     */
    protected String[][] bodyBlows() { return new String[0][]; }

    private void bodyBlow(String anim, int ticks, int at, String kind, LivingEntity t) {
        faceNow(t);
        play(anim, ticks);
        float base = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        after(at, () -> {
            double w = getBbWidth() * 0.5;
            switch (kind) {
                case "bite" -> { hitAt(ahead(w + 1.5, 1, 0), Math.max(2.5, w * 0.5), dmg(base * 0.9F), 0.8, 0.3); sound(net.minecraft.sounds.SoundEvents.RAVAGER_ATTACK, 3F, 0.6F); }
                case "swipe" -> { for (int s = -1; s <= 1; s++) hitAt(ahead(w + 1.5, 1, s * (w * 0.6 + 1.5)), Math.max(2.5, w * 0.5), dmg(base * 0.75F), 1.2, 0.4); sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.5F); }
                case "slam" -> { hitAt(ahead(w + 2, 0.5, 0), Math.max(3.5, w * 0.7), dmg(base * 1.25F), 0.6, 1.4); KotmFx.shake(server(), position(), 30, 1.4F, 10); KotmFx.crater(server(), ahead(w + 2, 0, 0), 2, 10); sound(net.minecraft.sounds.SoundEvents.IRON_GOLEM_ATTACK, 4F, 0.5F); }
                default -> { hitAt(position(), w + 4, dmg(base * 0.8F), 1.6, 0.6); KotmFx.shake(server(), position(), 24, 1.0F, 8); sound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 4F, 0.5F); }
            }
        });
    }

    /** About how far its plain blows reach (from its edge). */
    protected double meleeRange() { return Math.max(3, getBbWidth() * 0.7); }

    // ---- moves the beasts build from -------------------------------------------------------------------------------------------------------

    /** A point {@code fwd} ahead of it and {@code up} above its feet, {@code side} to its right. */
    public Vec3 ahead(double fwd, double up, double side) {
        float r = yBodyRot * Mth.DEG_TO_RAD;
        double sx = -Mth.sin(r), sz = Mth.cos(r);
        return position().add(sx * fwd - sz * side, up, sz * fwd + sx * side);
    }

    /** Turns toward the target at most {@code deg} degrees (a gun traverses). */
    public void faceSlow(LivingEntity t, float deg) {
        double dx = t.getX() - getX(), dz = t.getZ() - getZ();
        float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
        float yaw = getYRot() + Mth.clamp(Mth.wrapDegrees(want - getYRot()), -deg, deg);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Sends an orb already made on a lobbed arc onto the target, landing within {@code spread}. */
    public void lobOrb(com.groid.cinematics.added.kotm.fx.KotmOrbEntity o, LivingEntity t, double spread) {
        Vec3 aim = t.position().add((random.nextDouble() - 0.5) * spread, 0, (random.nextDouble() - 0.5) * spread);
        Vec3 d = aim.subtract(o.position());
        double flight = Mth.clamp(d.horizontalDistance() / 1.1, 14, 40), g = 0.05;
        o.setDeltaMovement(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight);
        o.falling(g);
    }

    /** Faces the target at once (a move begins facing it). */
    public void faceNow(LivingEntity t) {
        double dx = t.getX() - getX(), dz = t.getZ() - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /**
     * A blow that comes down at {@code at} after a warning ring of {@code warn} ticks: a blast of {@code radius}, a shockwave out to
     * {@code waveRadius} (0 for none), the ground blown out.
     */
    public void slamAt(Vec3 at, int warn, double radius, float damage, double waveRadius) {
        KotmFx.ring(this, at, radius, warn, palette());
        after(warn, () -> {
            Vec3 g = new Vec3(at.x, KotmFx.groundY(level(), at.x, at.y, at.z), at.z);
            KotmFx.blast(this, g, radius, dmg(damage), false, palette());
            if (waveRadius > 0) KotmFx.wave(this, g, waveRadius, 0.85, 2.2, dmg(damage * 0.45F), palette());
            KotmFx.crater(server(), g, Math.min(4, radius * 0.5), 10);
            KotmFx.shake(server(), g, (float) radius * 4 + 10, 1.0F, 14);
        });
    }

    /** A line of spikes from its feet to the target and past, one after another ({@code every} ticks apart), {@code count} of them. */
    public void spikeLine(LivingEntity t, int count, double spacing, int every, float height, float damage) {
        Vec3 from = position(), dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        double start = getBbWidth() * 0.6 + 1;
        for (int i = 0; i < count; i++) {
            Vec3 at = from.add(dir.scale(start + i * spacing));
            KotmFx.pillar(this, at, height * (0.8F + 0.4F * i / count), 1.0F + 0.6F * i / count, 8 + i * every, dmg(damage));
        }
    }

    /** Spikes round the target where it stands, a ring of {@code count} closing on it, and one under it. */
    public void spikeCage(LivingEntity t, int count, double radius, float height, float damage) {
        Vec3 c = t.position();
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            KotmFx.pillar(this, c.add(Math.cos(a) * radius, 0, Math.sin(a) * radius), height, 1.2F, 14, dmg(damage));
        }
        KotmFx.pillar(this, c, height * 1.3F, 1.6F, 22, dmg(damage * 1.3F));
    }

    /** {@code n} balls of power from {@code from}, spread {@code spread} degrees, at {@code speed}, falling onto the target (lobbed). */
    public void lob(LivingEntity t, Vec3 from, int n, float spread, float size, float damage, float blastRadius) {
        for (int i = 0; i < n; i++) {
            Vec3 aim = t.position().add((random.nextDouble() - 0.5) * spread, 0, (random.nextDouble() - 0.5) * spread);
            Vec3 d = aim.subtract(from);
            double flight = Mth.clamp(d.horizontalDistance() / 1.1, 14, 40);
            double g = 0.05;
            Vec3 v = new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight);
            KotmFx.orb(this, from, v, size, dmg(damage), blastRadius, palette()).falling(g);
        }
    }

    /** One ball of power straight at the target, turning after it a little. */
    public void shoot(LivingEntity t, Vec3 from, float speed, float size, float damage, float blastRadius, double homing) {
        Vec3 v = t.getBoundingBox().getCenter().subtract(from).normalize().scale(speed);
        KotmFx.orb(this, from, v, size, dmg(damage), blastRadius, palette()).homing(homing);
    }

    /** A crescent from in front of it at chest height toward the target. */
    public void slashAt(LivingEntity t, double up, float span, float roll, float damage) {
        faceNow(t);
        KotmFx.slash(this, ahead(getBbWidth() * 0.4, up, 0), getYRot(), span, roll, 1.4F, 40, dmg(damage), palette());
    }

    /**
     * A leap that lands on the target: up in a {@code apex}-high arc, a warning ring where it will land, and a slam there (blast and shockwave) when it
     * comes down.
     */
    public void leapAt(LivingEntity t, double apex, double radius, float damage) {
        Vec3 land = t.position();
        Vec3 d = land.subtract(position());
        double g = 0.08, vy = Math.sqrt(2 * g * apex);
        double flight = (vy + Math.sqrt(Math.max(0, vy * vy + 2 * g * (d.y)))) / g;
        flight = Math.max(10, flight);
        faceNow(t);
        KotmFx.ring(this, land, radius, (int) flight, palette());
        setDeltaMovement(d.x / flight, vy, d.z / flight);
        hasImpulse = true;
        leapLanding = (int) flight + 1;
        leapRadius = radius;
        leapDamage = damage;
    }

    /** Whether the original mod's fixed attack clock still runs (false: the combat brain picks the moves; a mob's combatTick checks it before its switch). */
    protected boolean legacyClock() {
        return false;
    }

    /** A lunge: after {@code windup} ticks it is thrown at the target, and {@code 4} ticks later the blow lands just ahead of it (a blast of {@code radius}). */
    public void lungeAt(LivingEntity t, int windup, double power, double radius, float damage) {
        faceNow(t);
        KotmFx.lane(this, position(), getYRot(), Math.min(distanceTo(t) + 4, power * 9), getBbWidth() * 0.9, windup, palette());
        after(windup, () -> {
            faceNow(t);
            Vec3 d = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
            int max = (int) Mth.clamp((distanceTo(t) + 3) / power, 4, 16);
            dash(t, d, power, radius, damage, 0, max);
        });
    }

    /** One tick of a lunge: drives along the ground and goes off where it meets the target (or a wall, or runs out), not at a fixed time. */
    private void dash(LivingEntity t, Vec3 d, double power, double radius, float damage, int i, int max) {
        if (!isAlive()) return;
        boolean hit = t.isAlive() && getBoundingBox().inflate(0.8, 0.5, 0.8).intersects(t.getBoundingBox());
        if (!hit && !horizontalCollision && i < max) {
            setDeltaMovement(d.x * power, Math.min(getDeltaMovement().y, 0.0), d.z * power);
            hasImpulse = true;
            after(1, () -> dash(t, d, power, radius, damage, i + 1, max));
            return;
        }
        // the impact: at the front of the body where it struck, on the ground
        Vec3 at = hit ? new Vec3((getX() + t.getX()) * 0.5 + d.x * getBbWidth() * 0.25, getY(), (getZ() + t.getZ()) * 0.5 + d.z * getBbWidth() * 0.25)
                : position().add(d.scale(getBbWidth() * 0.5 + 0.5));
        setDeltaMovement(getDeltaMovement().multiply(0.1, 1.0, 0.1));
        if (hit) {
            t.hurt(damageSources().mobAttack(this), dmg(damage));
            t.setDeltaMovement(t.getDeltaMovement().add(d.x * 1.6, 0.7, d.z * 1.6));
            t.hurtMarked = true;
        }
        KotmFx.blast(this, at.add(0, 1, 0), radius, dmg(damage * (hit ? 0.5F : 1F)), false, palette());
        KotmFx.wave(this, at, radius * 2.0, 0.8, 1.5, dmg(damage * 0.3F), palette());
        KotmFx.crater(server(), at, Math.min(3.0, radius * 0.5), 10);
        KotmFx.shake(server(), at, 30, 0.9F, 10);
    }

    /** A flier's dive: straight at the target at {@code speed} blocks a tick, going off where it arrives. */
    public void diveAt(LivingEntity t, int windup, double speed, double radius, float damage) {
        faceNow(t);
        Vec3 aim = t.position();
        KotmFx.ring(this, aim, radius, windup + 10, palette());
        after(windup, () -> {
            Vec3 d = aim.subtract(position());
            int ticks = (int) Math.max(4, Math.min(30, d.length() / speed));
            setDeltaMovement(d.scale(1.0 / ticks));
            hasImpulse = true;
            after(ticks, () -> {
                KotmFx.blast(this, position(), radius, dmg(damage), false, palette());
                KotmFx.wave(this, position(), radius * 2.5, 0.9, 2.0, dmg(damage * 0.4F), palette());
                KotmFx.crater(server(), position(), Math.min(3.5, radius * 0.5), 10);
                setDeltaMovement(getDeltaMovement().scale(0.2).add(0, 0.6, 0));
            });
        });
    }

    /** Crescents fanned out ahead: {@code n} of them across {@code fan} degrees, at chest height {@code up}. */
    public void slashFan(LivingEntity t, int n, float fan, double up, float span, float damage) {
        faceNow(t);
        for (int i = 0; i < n; i++) {
            float yaw = getYRot() + (n == 1 ? 0 : -fan / 2 + fan * i / (n - 1));
            KotmFx.slash(this, ahead(getBbWidth() * 0.4, up, 0), yaw, span, (i % 2 == 0 ? 15 : -15) + (i - n / 2) * 10, 1.3F, 40, dmg(damage), palette());
        }
    }

    /** Crescents flung out all round it (a spin's edge). */
    public void slashRing(int n, double up, float span, float damage) {
        for (int i = 0; i < n; i++)
            KotmFx.slash(this, ahead(0, up, 0), getYRot() + 360F * i / n, span, 0, 1.1F, 26, dmg(damage), palette());
    }

    /** Spike lines from its feet in {@code n} directions round it. */
    public void spikeStar(int n, int count, double spacing, float height, float damage) {
        for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n + random.nextDouble() * 0.3;
            Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
            for (int i = 0; i < count; i++) {
                Vec3 at = position().add(dir.scale(getBbWidth() * 0.6 + 1.5 + i * spacing));
                KotmFx.pillar(this, at, height * (0.7F + 0.5F * i / count), 1.0F + 0.5F * i / count, 8 + i * 2, dmg(damage));
            }
        }
    }

    /** {@code n} beams straight down from the sky onto and round the target, {@code every} ticks apart, each warned by a ring first. */
    public void skyBeams(LivingEntity t, int n, double spread, int every, float width, float dps, int ticks) {
        for (int i = 0; i < n; i++) {
            int k = i;
            after(i * every, () -> {
                Vec3 at = k == 0 ? t.position() : t.position().add((random.nextDouble() - 0.5) * spread * 2, 0, (random.nextDouble() - 0.5) * spread * 2);
                KotmFx.skyBeam(this, at, 30, 18, ticks, width, dps, palette());
            });
        }
    }

    /**
     * {@code n} things falling from the sky round the target over {@code over} ticks: balls of power, or boulders of {@code block} (null for none), leaving
     * a pool of {@code pool} (-1 for none) where they land. Each is warned by a ring.
     */
    public void skyRain(LivingEntity t, int n, double spread, int over, float size, float damage, float blastRadius, net.minecraft.world.level.block.state.BlockState block, int pool) {
        for (int i = 0; i < n; i++) {
            after(random.nextInt(Math.max(1, over)), () -> {
                Vec3 at = t.position().add((random.nextDouble() - 0.5) * spread * 2, 0, (random.nextDouble() - 0.5) * spread * 2);
                double gy = KotmFx.groundY(level(), at.x, at.y, at.z);
                KotmFx.ring(this, new Vec3(at.x, gy, at.z), blastRadius, 24, palette());
                var o = KotmFx.orb(this, new Vec3(at.x, gy + 34, at.z), new Vec3(0, -1.4, 0), size, dmg(damage), blastRadius, palette()).falling(0.0);
                if (block != null) o.boulder(block);
                if (pool >= 0) o.pool(pool);
            });
        }
    }

    /** A wall of force: a crescent stood on its edge, {@code span} wide, rolling out at the target; {@code n} of them, {@code gap} ticks apart. */
    public void walls(LivingEntity t, int n, int gap, float span, float speed, float damage) {
        for (int i = 0; i < n; i++)
            after(i * gap, () -> {
                faceNow(t);
                KotmFx.slash(this, ahead(getBbWidth() * 0.5 + 1, span * 0.35, 0), getYRot(), span, 90, speed, 44, dmg(damage), palette());
            });
    }

    /** Tears a boulder of {@code block} from the ground and hurls it at the target after {@code at} ticks (its arm's throw). */
    public void boulderAt(LivingEntity t, int at, double up, float size, float damage, float radius, net.minecraft.world.level.block.state.BlockState block) {
        after(at, () -> {
            Vec3 from = ahead(1, up, 0);
            Vec3 d = t.position().subtract(from);
            double flight = Mth.clamp(d.horizontalDistance() / 1.3, 10, 30), g = 0.06;
            Vec3 v = new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight);
            KotmFx.orb(this, from, v, size, dmg(damage), radius, palette()).falling(g).boulder(block);
            KotmFx.ring(this, t.position(), radius, (int) flight, palette());
            sound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 3F, 0.4F);
        });
    }

    /** Draws everything within {@code radius} in toward it for {@code ticks} (a whirlpool, a vacuum), then lets go with a shockwave. */
    public void pullIn(double radius, int ticks, float damage) {
        for (int i = 0; i < ticks; i += 2)
            after(i, () -> {
                for (LivingEntity v : KotmFx.around(level(), this, position(), radius)) {
                    Vec3 d = position().subtract(v.position());
                    if (d.lengthSqr() < 4) continue;
                    v.setDeltaMovement(v.getDeltaMovement().scale(0.6).add(d.normalize().scale(0.22)));
                    v.hurtMarked = true;
                }
            });
        after(ticks, () -> {
            KotmFx.blast(this, position(), getBbWidth() + 3, dmg(damage), false, palette());
            KotmFx.wave(this, position(), radius, 1.0, 2.6, dmg(damage * 0.5F), palette());
        });
    }

    /** A line of spikes of {@code block} from its feet to the target. */
    public void spikeLineOf(LivingEntity t, int count, double spacing, int every, float height, float damage, net.minecraft.world.level.block.state.BlockState block) {
        Vec3 from = position(), dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        for (int i = 0; i < count; i++) {
            Vec3 at = from.add(dir.scale(getBbWidth() * 0.6 + 1 + i * spacing));
            KotmFx.pillarOf(this, at, height * (0.8F + 0.4F * i / count), 1.0F + 0.6F * i / count, 8 + i * every, dmg(damage), block);
        }
    }

    /** A ring of spikes of {@code block} closing on the target, and one under it. */
    public void spikeCageOf(LivingEntity t, int count, double radius, float height, float damage, net.minecraft.world.level.block.state.BlockState block) {
        Vec3 c = t.position();
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            KotmFx.pillarOf(this, c.add(Math.cos(a) * radius, 0, Math.sin(a) * radius), height, 1.2F, 14, dmg(damage), block);
        }
        KotmFx.pillarOf(this, c, height * 1.3F, 1.6F, 22, dmg(damage * 1.3F), block);
    }

    /** Calls {@code n} bees, angry at the target (vanilla bees: they sting and die). */
    public void swarm(LivingEntity t, int n) {
        for (int i = 0; i < n; i++) {
            var b = net.minecraft.world.entity.EntityType.BEE.create(level());
            if (b == null) continue;
            b.moveTo(getX() + random.nextGaussian(), getY() + getBbHeight() * 0.6, getZ() + random.nextGaussian(), random.nextFloat() * 360, 0);
            b.setPersistentAngerTarget(t.getUUID());
            b.setRemainingPersistentAngerTime(400);
            b.setTarget(t);
            level().addFreshEntity(b);
        }
        sound(net.minecraft.sounds.SoundEvents.BEEHIVE_EXIT, 3F, 0.6F);
    }

    /** A beam swept round a full circle from the mouth, {@code degPerTick} a tick, pitched {@code pitch} down to rake the ground. */
    public void spinBeam(double fwd, double up, int charge, int ticks, float width, float range, float dps, float degPerTick) {
        KotmFx.beam(this, fwd, up, charge, ticks, width, range, dmg(dps), 0, palette()).spinning(degPerTick);
        root(ticks);
    }

    /** {@code n} tornadoes born round it, drifting after the target. */
    public void tornadoes(int n, float radius, float height, int ticks, float dps) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + random.nextDouble();
            KotmFx.vortex(this, position().add(Math.cos(a) * (getBbWidth() + 4), 0, Math.sin(a) * (getBbWidth() + 4)), radius, height, 0.22F, ticks, dmg(dps), palette());
        }
    }

    /** {@code n} lightning strikes from the sky onto and round the target, {@code every} ticks apart, each chaining on {@code chains} times. */
    public void lightning(LivingEntity t, int n, double spread, int every, float damage, int chains) {
        for (int i = 0; i < n; i++) {
            int k = i;
            after(i * every, () -> {
                Vec3 at = k == 0 ? t.position() : t.position().add((random.nextDouble() - 0.5) * spread * 2, 0, (random.nextDouble() - 0.5) * spread * 2);
                double gy = KotmFx.groundY(level(), at.x, at.y, at.z);
                KotmFx.ring(this, new Vec3(at.x, gy, at.z), 2, 10, palette());
                after(10, () -> {
                    KotmFx.arc(this, new Vec3(at.x, gy + 28, at.z), new Vec3(at.x, gy + 0.5, at.z), dmg(damage), chains, palette(), null);
                    KotmFx.blast(this, new Vec3(at.x, gy, at.z), 2.5, dmg(damage * 0.5F), false, palette());
                });
            });
        }
    }

    /** Arcs from {@code from} to every foe within {@code radius} (a tesla burst), each chaining on once. */
    public void teslaBurst(Vec3 from, double radius, float damage) {
        for (LivingEntity v : KotmFx.around(level(), this, from, radius)) KotmFx.arc(this, from, v.getBoundingBox().getCenter(), dmg(damage), 1, palette(), null);
        sound(net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER, 3F, 1.4F);
    }

    /**
     * Grabs the target if it is within {@code reach} ahead: holds it up before it ({@code up} blocks) for {@code hold} ticks, then hurls it forward and up
     * for {@code damage}. Returns false (and does nothing) if it is out of reach.
     */
    public boolean grab(LivingEntity t, double reach, double up, int hold, float damage) {
        if (distanceTo(t) - getBbWidth() * 0.5 > reach) return false;
        faceNow(t);
        root(hold + 10);
        for (int i = 0; i < hold; i++) {
            int k = i;
            after(i, () -> {
                if (!t.isAlive()) return;
                Vec3 at = ahead(getBbWidth() * 0.6 + 1, up + Math.sin(k * 0.3) * 0.3, 0);
                if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                else t.setPos(at);
                t.setDeltaMovement(Vec3.ZERO);
                t.fallDistance = 0;
                if (k % 8 == 0) KotmFx.hit(this, t, dmg(damage * 0.15F), true);
            });
        }
        after(hold, () -> {
            if (!t.isAlive()) return;
            KotmFx.hit(this, t, dmg(damage), true);
            Vec3 d = ahead(1, 0, 0).subtract(position()).normalize();
            t.setDeltaMovement(d.x * 2.6, 1.1, d.z * 2.6);
            t.hurtMarked = true;
            sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.5F);
        });
        return true;
    }

    /** Steps through a gate: a portal opens where it stands and another behind the target; it comes out there {@code delay} ticks later facing it. */
    public void blink(LivingEntity t, int delay, Runnable then) {
        KotmFx.portal(this, position(), getBbHeight() * 1.1F, delay + 14, false);
        Vec3 behind = t.position().add(t.getLookAngle().multiply(1, 0, 1).normalize().scale(-(getBbWidth() + 3)));
        Vec3 out = new Vec3(behind.x, KotmFx.groundY(level(), behind.x, t.getY(), behind.z), behind.z);
        KotmFx.portal(this, out, getBbHeight() * 1.1F, delay + 14, false);
        after(delay, () -> {
            teleportTo(out.x, out.y, out.z);
            faceNow(t);
            sound(net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, 3F, 0.5F);
            if (then != null) then.run();
        });
    }

    /** A fissure: a lane cracks from it to the target and {@code warn} ticks later the ground along it erupts, spike after spike. */
    public void fissure(LivingEntity t, double len, int warn, float damage, net.minecraft.world.level.block.state.BlockState block) {
        faceNow(t);
        Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        KotmFx.lane(this, position(), getYRot(), len, 3, warn, palette());
        for (int i = 0; i * 1.6 < len; i++) {
            Vec3 at = position().add(dir.scale(getBbWidth() * 0.5 + 1 + i * 1.6)).add(new Vec3(-dir.z, 0, dir.x).scale((random.nextDouble() - 0.5) * 1.6));
            var p = block == null ? KotmFx.pillar(this, at, 3.5F + random.nextFloat() * 2, 0.9F, warn + i, dmg(damage)) : KotmFx.pillarOf(this, at, 3.5F + random.nextFloat() * 2, 0.9F, warn + i, dmg(damage), block);
        }
    }

    /** Slams marching from it to the target and on: {@code n} of them, {@code spacing} apart, each {@code every} ticks after the last. */
    public void march(LivingEntity t, int n, double spacing, int every, double radius, float damage) {
        Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        for (int i = 0; i < n; i++) {
            Vec3 at = position().add(dir.scale(getBbWidth() * 0.5 + 3 + i * spacing));
            int k = i;
            after(k * every, () -> slamAt(at, 12, radius, damage, radius * 2));
        }
    }

    private int spinLeft;
    private float spinStep;

    /** Turns the whole body one full circle over {@code ticks} (a spin attack's turn; its animation holds the pose). */
    public void spinFor(int ticks) {
        spinLeft = ticks;
        spinStep = 360F / ticks;
        root(ticks);
    }

    private void spinTick() {
        if (spinLeft <= 0) return;
        spinLeft--;
        float y = getYRot() + spinStep;
        setYRot(y);
        yBodyRot = y;
        yBodyRotO = y - spinStep;
        yHeadRot = y;
    }

    /** {@code play} and the hit {@code at} ticks in, in one: the usual shape of an attack. */
    public void move(String anim, int ticks, int at, Runnable hit) {
        play(anim, ticks);
        if (at >= 0) after(at, hit);
    }

    private int leapLanding;
    private double leapRadius;
    private float leapDamage;

    private void leapTick() {
        if (leapLanding <= 0) return;
        leapLanding--;
        if ((onGround() && leapLanding < 40) || leapLanding == 0) {
            leapLanding = 0;
            KotmFx.blast(this, position(), leapRadius, dmg(leapDamage), false, palette());
            KotmFx.wave(this, position(), leapRadius * 2.5, 0.9, 2.4, dmg(leapDamage * 0.5F), palette());
            KotmFx.crater(server(), position(), Math.min(4, leapRadius * 0.5), 12);
            KotmFx.shake(server(), position(), (float) leapRadius * 5, 1.4F, 18);
        }
    }

    /** A breath beam from the mouth ({@code fwd} ahead, {@code up} above its feet) after the target. */
    public void beamAt(double fwd, double up, int charge, int ticks, float width, float range, float dps, float turn) {
        KotmFx.beam(this, fwd, up, charge, ticks, width, range, dmg(dps), turn, palette());
        root(ticks);
    }

    /** The great blast: a ball of power that goes off as a mushroom cloud where it lands. */
    public void nukeAt(LivingEntity t, Vec3 from, float radius, float damage) {
        Vec3 aim = t.position();
        Vec3 d = aim.subtract(from);
        double flight = Mth.clamp(d.horizontalDistance() / 0.9, 24, 50), g = 0.04;
        Vec3 v = new Vec3(d.x / flight, (d.y + 0.5 * g * flight * flight) / flight, d.z / flight);
        KotmFx.ring(this, aim, radius, (int) flight, palette());
        KotmFx.orb(this, from, v, 2.2F, dmg(damage), radius, palette()).falling(g).nuke();
    }

    // ---- goals: hostile to players, nothing owned ---------------------------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new KotmChaseGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // ---- one-shots -----------------------------------------------------------------------------------------------------------------------

    /** Plays a one-shot on every client (the same one again restarts it) and marks this busy for {@code ticks}. */
    public void play(String animation, int ticks) {
        if (level().isClientSide) return;
        entityData.set(ANIMATION, animation);
        entityData.set(ANIMATION_SEQ, entityData.get(ANIMATION_SEQ) + 1);
        actingUntil = Math.max(actingUntil, age + ticks);
    }

    /** Whether a move is under way: the cycle should not start another. */
    public boolean isActing() {
        return age < actingUntil;
    }

    /** Stands still for {@code ticks}: the melee goal lets go, the path stops. */
    public void root(int ticks) {
        rootedUntil = Math.max(rootedUntil, age + ticks);
        getNavigation().stop();
    }

    public boolean isRooted() {
        return age < rootedUntil;
    }

    /** Runs {@code work} in {@code ticks} ticks on this entity if it is still alive then (the original's static {@code queueServerWork}, which ran on dead mobs too). */
    public void after(int ticks, Runnable work) {
        later.add(new Later(age + ticks, work));
    }

    public Set<String> moveNames() {
        return moves.keySet();
    }

    /** {@code /groid kotm move}: runs a move now. */
    public boolean runMove(String name) {
        Runnable m = moves.get(name);
        if (m == null) return false;
        m.run();
        return true;
    }

    // ---- ticking ---------------------------------------------------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        age++;
        if (isActing() && !isRooted()) getNavigation().stop();   // no walking under an attack pose: the legs would freeze and the body glide (lunges and leaps move it themselves)
        if (isRooted()) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
        }
        if (isAlive()) {
            for (Iterator<Later> it = new ArrayList<>(later).iterator(); it.hasNext(); ) {
                Later l = it.next();
                if (l.at <= age) {
                    later.remove(l);
                    l.work.run();
                }
            }
            leapTick();
            spinTick();
            brainTick(getTarget());
            combatTick(getTarget());
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossBar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime >= deathTicks() && !isRemoved() && !level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        if (birthAnim() != null) {
            play(birthAnim(), birthAnimTicks());
            root(birthAnimTicks());
        }
        return d;
    }

    private int shieldedUntil;

    /** Raises a shield dome for {@code ticks}: no harm comes to it while it stands; it bursts for {@code burst} when it ends. */
    public void shield(int ticks, float burst) {
        shieldedUntil = age + ticks;
        KotmFx.shield(this, getBbWidth() * 0.9F + 2.5F, ticks, dmg(burst), palette());
        sound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE, 4F, 0.6F);
    }

    public boolean shielded() {
        return age < shieldedUntil;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (immuneTo(source)) return false;
        if (shielded() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (!level().isClientSide) sound(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, 2F, 0.6F);
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION) && source.getEntity() == this) return false;  // its own blasts
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !isActing()) {
            String a = meleeAnim();
            if (a != null) play(a, 10);
        }
        return hit;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (hasBossBar()) bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ANIMATION, "");
        entityData.define(ANIMATION_SEQ, 0);
        entityData.define(TEXTURE, defaultTexture());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("KotmTexture", getTexture());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("KotmTexture")) setTexture(tag.getString("KotmTexture"));
    }

    public String getTexture() {
        return entityData.get(TEXTURE);
    }

    public void setTexture(String texture) {
        if (!getTexture().equals(texture)) entityData.set(TEXTURE, texture);
    }

    // ---- helpers for moves -----------------------------------------------------------------------------------------------------------------

    /** Everything a sweep can hit: living, not this, not another KOTM mob, no spectators. */
    public List<LivingEntity> foes(double radius) {
        return foes(position().x, position().y, position().z, radius);
    }

    public List<LivingEntity> foes(double x, double y, double z, double radius) {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(x, y, z, x, y, z).inflate(radius),
                e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive());
    }

    public DamageSource hit() {
        return damageSources().mobAttack(this);
    }

    /** At the given volume; pitch 1. */
    public void sound(SoundEvent s, float volume) {
        sound(s, volume, 1.0F);
    }

    public void sound(SoundEvent s, float volume, float pitch) {
        level().playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, volume, pitch);
    }

    /** A blast that answers to the mobGriefing rule; its damage never hurts this. */
    public void blast(double x, double y, double z, float power) {
        level().explode(this, x, y, z, power, Level.ExplosionInteraction.MOB);
    }

    public ServerLevel server() {
        return (ServerLevel) level();
    }

    /** Throws {@code target} off its feet and makes the client see it. */
    public void fling(LivingEntity target, double x, double y, double z) {
        target.setDeltaMovement(x, y, z);
        target.hurtMarked = true;
        target.hasImpulse = true;
    }

    /**
     * The originals' "kaiju breaks stuff": clears soft blocks from a box around the body as it walks through. Only with mobGriefing, never blocks the wither cannot break, nor any over
     * {@code maxHardness}.
     */
    public void carve(int radius, int height, float maxHardness) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-radius, 1, -radius), o.offset(radius, height, radius))) {
            BlockState s = level().getBlockState(p);
            if (s.isAir() || s.is(BlockTags.WITHER_IMMUNE)) continue;
            float h = s.getDestroySpeed(level(), p);
            if (h >= 0 && h <= maxHardness && s.getFluidState().isEmpty()) level().destroyBlock(p, false, this);
        }
    }

    // ---- GeckoLib ----------------------------------------------------------------------------------------------------------------------------

    private PlayState movement(AnimationState<KotmBeast> e) {
        if (isDeadOrDying() && deathAnim() != null) return e.setAndContinue(RawAnimation.begin().thenPlayAndHold(deathAnim()));
        if (actionPlaying) return PlayState.STOP;
        boolean moving = e.isMoving() || Mth.abs(e.getLimbSwingAmount()) > 0.15F;
        String loop = loopAnim(moving);
        // the feet keep pace with the ground: the loop plays at the rate the body actually moves (no sliding when it hurries, no
        // treadmill when it creeps); smoothed so a stop or a burst eases in
        double v = Math.sqrt((getX() - xo) * (getX() - xo) + (getZ() - zo) * (getZ() - zo));
        if (loop.equals("run") && moving && v < strideSpeed() * 1.3) loop = walkAnim();   // a run loop at walking pace reads as a treadmill: walk
        double ref = strideSpeed() * (loop.contains("run") ? runStride() : 1.0);
        boolean gait = loop.contains("walk") || loop.contains("run") || loop.equals("sneak");
        double want = !moving || !gait ? 1.0 : Mth.clamp(v / ref, 0.55, 2.6);
        animRate += (want - animRate) * 0.25;
        e.getController().setAnimationSpeed(animRate);
        return e.setAndContinue(RawAnimation.begin().thenLoop(loop));
    }

    private PlayState action(AnimationState<KotmBeast> e) {
        int seq = entityData.get(ANIMATION_SEQ);
        if (seq != seenSeq) {
            seenSeq = seq;
            String name = entityData.get(ANIMATION);
            e.getController().forceAnimationReset();
            if (!name.isEmpty()) {
                e.getController().setAnimation(RawAnimation.begin().thenPlay(name));
                actionPlaying = true;
                return PlayState.CONTINUE;
            }
        }
        if (actionPlaying && e.getController().getAnimationState() == AnimationController.State.STOPPED) {
            actionPlaying = false;
            return PlayState.STOP;
        }
        return actionPlaying ? PlayState.CONTINUE : PlayState.STOP;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "movement", 7, this::movement));
        data.add(new AnimationController<>(this, "action", 4, this::action));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
