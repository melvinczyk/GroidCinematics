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
public abstract class KotmBeast extends Monster implements GeoEntity, com.groid.cinematics.added.beast.BeastGait.OwnLoop {
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ANIMATION_SEQ = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> HIDDEN = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);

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
    private int nextAttackAt = 20;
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
    /** The looping animation to play while no one-shot runs; override for flight, swimming, a sprint. */
    protected String loopAnim(boolean moving) { return moving ? walkAnim() : idleAnim(); }
    /**
     * A loop that stands in for the gait (flight, swimming), or null: with a gait ({@code BeastGait}, a beast given generated clips) the gait chooses
     * walk, trot, run, turns, steps and idles by how the body really moves; this wins over it while it returns a clip.
     */
    public String ownLoop() { return null; }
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
    protected double meleeSpeed() { return 1.2D; }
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
    public record Attack(String name, double min, double max, int weight, int cooldown, int busy, boolean ranged, boolean enraged, Consumer<LivingEntity> run,
                         java.util.function.Predicate<LivingEntity> when, String then, int tags) {
        public static Attack melee(String name, double max, int weight, int cooldown, int busy, Consumer<LivingEntity> run) {
            return new Attack(name, 0, max, weight, cooldown, busy, false, false, run, null, null, 0);
        }

        public static Attack ranged(String name, double min, double max, int weight, int cooldown, int busy, Consumer<LivingEntity> run) {
            return new Attack(name, min, max, weight, cooldown, busy, true, false, run, null, null, 0);
        }

        public Attack rage() {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, true, run, when, then, tags);
        }

        /** Only picked while this holds for the target (it is behind, at the flank, in the air; the beast is in some state of its own). */
        public Attack when(java.util.function.Predicate<LivingEntity> p) {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, enraged, run, p, then, tags);
        }

        /** A combo: when this ends, the attack of that name follows at once if the target is still in its reach (its cooldown does not count). */
        public Attack then(String next) {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, enraged, run, when, next, tags);
        }

        /** What the move is good for ({@link #GAP}, {@link #ANTI_AIR}, {@link #CROWD}, {@link #PUNISH}, {@link #GUARD}): the brain favours it when that fits. */
        public Attack tag(int t) {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, enraged, run, when, then, tags | t);
        }
    }

    /** Closes distance (a charge, a leap, a dive, a pull): favoured when the quarry backs off or keeps out of reach. */
    public static final int GAP = 1;
    /** Reaches what is up in the air or on a ledge: favoured when the quarry jumps, flies or stands above. */
    public static final int ANTI_AIR = 2;
    /** Hits all round: favoured when several foes are near. */
    public static final int CROWD = 4;
    /** Breaks a guard or catches a heavy swing: favoured against a raised shield, or right after the quarry landed a big blow. */
    public static final int PUNISH = 8;
    /** Protects it or makes room (a guard, a vent, a retreat, a heal): favoured after it has taken a lot in a short time. */
    public static final int GUARD = 16;

    /** The beast's attacks (the brain picks among them); none keeps the old clock in {@link #combatTick}. */
    protected void registerAttacks(List<Attack> attacks) {}

    /** Ticks of breath between two attacks (shorter once enraged). */
    protected int attackGap() { return 10; }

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
        fxOn("enrage", 0, getBbHeight() * 0.5, 0).scale(fxScale()).send();
    }

    /** Its roar's animation, or null. */
    protected String roarAnim() { return null; }

    /** The colour of its power (its beams, waves, blasts). */
    public FxPalette palette() { return FxPalette.RED; }

    // ---- its effects (vfx/Vfx, docs/VFX.md; files under assets/groidcinematics/vfx/kotm/<key>/) -------------------------------------------

    /** Its folder of effects: {@code kotm/<key>/hit}, {@code /blast}, {@code /death}, {@code /enrage} and its moves' own. */
    public String vfxKey() { return getClass().getSimpleName().replace("Entity", "").toLowerCase(java.util.Locale.ROOT); }

    /** Its two colours (the {@code tint} and {@code tint2} of its effect files): its own, never another beast's. */
    public int vfxTint() { return palette().rgb; }

    public int vfxTint2() { return 0xFFFFFF; }

    /** One of its effects at {@code at}, facing the way it faces, in its colours. */
    public com.groid.cinematics.vfx.Vfx.Play fx(String name, Vec3 at) {
        return com.groid.cinematics.vfx.Vfx.at(server(), "kotm/" + vfxKey() + "/" + name, at).yaw(yBodyRot).tint(vfxTint(), vfxTint2());
    }

    /** One of its effects on its body ({@code fwd} ahead, {@code up} above its feet, {@code right} to its right), turning with it. */
    public com.groid.cinematics.vfx.Vfx.Play fxOn(String name, double fwd, double up, double right) {
        return com.groid.cinematics.vfx.Vfx.on(this, "kotm/" + vfxKey() + "/" + name, fwd, up, right).tint(vfxTint(), vfxTint2());
    }

    /** One of its effects riding another entity (a prop it threw, a shell, a spine): follows it, turns with it. */
    public com.groid.cinematics.vfx.Vfx.Play fxOn(net.minecraft.world.entity.Entity on, String name, double fwd, double up, double right) {
        return com.groid.cinematics.vfx.Vfx.on(on, "kotm/" + vfxKey() + "/" + name, fwd, up, right).tint(vfxTint(), vfxTint2());
    }

    /** Its size for effects: about its width in blocks over 4 (a 4-block beast plays them at their authored size). */
    public float fxScale() { return Math.max(0.6F, getBbWidth() / 4F); }

    public boolean enraged() { return enraged; }

    /** A multiplier for its blows: up a fifth once enraged. */
    public float dmg(float base) { return base * (enraged ? 1.2F : 1F); }

    private String lastPick, chained;

    /**
     * True while the beast steers itself (its stance: circling, holding a range, flying a pattern): the walk-at-the-target goal lets go, and unlike
     * {@link #root} its motion is left alone.
     */
    protected boolean ownMovement() { return false; }

    private int orbitDir = 1, orbitFlip;

    /**
     * One tick of going round the target at about {@code radius} (centre to centre) at {@code speed} blocks a tick, changing its way every few
     * seconds or when something is in its path. The caller keeps it facing where it wants and reports {@link #ownMovement} while this runs.
     */
    public void orbit(LivingEntity t, double radius, double speed) {
        getNavigation().stop();
        if (--orbitFlip <= 0 || horizontalCollision) {
            orbitDir = -orbitDir;
            orbitFlip = 60 + random.nextInt(80);
        }
        Vec3 to = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize(), side = new Vec3(-to.z, 0, to.x).scale(orbitDir);
        double d = distanceTo(t), in = d > radius + 1.5 ? 0.6 : d < radius - 1.5 ? -0.6 : 0;
        Vec3 v = side.add(to.scale(in)).normalize().scale(speed);
        setDeltaMovement(v.x, getDeltaMovement().y, v.z);
        hasImpulse = true;
    }

    /** False while a state of the beast's own holds the brain (a vent, a stun): no attack is picked. */
    protected boolean brainFree() { return true; }

    /** The target's bearing off the way the body faces, in degrees: 0 ahead, 180 behind, positive to its right. */
    public float bearing(LivingEntity t) {
        float want = (float) (Mth.atan2(t.getZ() - getZ(), t.getX() - getX()) * Mth.RAD_TO_DEG) - 90F;
        return Mth.wrapDegrees(want - yBodyRot);
    }

    private double reachTo(LivingEntity t) {
        return Math.max(0, distanceTo(t) - getBbWidth() * 0.5 - t.getBbWidth() * 0.5);
    }

    /** Dev (the kotmall autoshot): no beast picks a move of its own, so a forced one is filmed alone. */
    public static volatile boolean brainOff;

    private void brainTick(LivingEntity t) {
        if (brainOff) return;
        if (!enraged && getHealth() < getMaxHealth() * 0.5F) {
            enraged = true;
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && speed.getModifier(ENRAGE_SPEED) == null)
                speed.addPermanentModifier(new AttributeModifier(ENRAGE_SPEED, "kotm enraged", 0.25, AttributeModifier.Operation.MULTIPLY_BASE));
            onEnrage();
            nextAttackAt = age + 40;
            return;
        }
        if (attacks.isEmpty() || t == null || !t.isAlive() || isActing() || !brainFree()) return;
        if (chained != null) {
            String c = chained;
            chained = null;
            for (Attack a : attacks)
                if (a.name().equals(c) && reachTo(t) <= a.max() * 1.4) {
                    fire(a, t);
                    return;
                }
        }
        double d = reachTo(t);
        // GROID 0.205: in reach it presses: half the breath between blows, its own blows favoured over anything from afar
        boolean close = d <= meleeRange() + 1.5;
        if (hugged(t) && age >= reflexReady) {     // in under it or hacking at its legs: it answers with its body, now
            bodyCheck(t);
            return;
        }
        if (age < nextAttackAt - (close ? attackGap() / 2 : 0)) return;
        boolean stuck = t.getY() - getY() > 5 || (getNavigation().isDone() && d > meleeRange() + 2) || (t.isInWater() && !isInWater());
        // GROID: a read of the fight (docs/KOTM_OVERHAUL.md "Brain, round three"), taken only when a move is picked: is the quarry backing off, up in
        // the air, behind a shield, has it just hurt this badly, are there several foes; each favours the moves tagged for it
        boolean fleeing = d > meleeRange() + 1 && d - distWas > 1.5, airborne = !t.onGround() && t.getY() - getY() > 1.5 || t.getY() - getY() > 4;
        boolean guarded = t.isBlocking(), hurtBad = harmLately > getMaxHealth() * 0.08F, punish = guarded || age - bigBlowAt < 30;
        int crowd = 0;
        if (d < 14) for (LivingEntity e : KotmFx.around(level(), this, position(), getBbWidth() + 10)) if (e instanceof Player || e instanceof net.minecraft.world.entity.Mob) crowd++;
        float total = 0;
        List<Attack> ok = new ArrayList<>();
        List<Float> score = new ArrayList<>();
        for (Attack a : attacks) {
            if (a.enraged() && !enraged) continue;
            if (d < a.min() || d > a.max()) continue;
            if (readyAt.getOrDefault(a.name(), 0) > age) continue;
            if (a.when() != null && !a.when().test(t)) continue;
            if (ok.size() > 0 && a.name().equals(lastPick)) continue;           // never the same move twice running while another is ready
            float w = a.weight() * (stuck && a.ranged() ? 4 : 1);
            if (close) w *= a.ranged() && a.min() > 0 ? 0.25F : 2F;               // up close: claws, jaws, fists, tails; not the long game
            // a move is best near the middle of its reach, not at its very edge
            double mid = (a.min() + a.max()) * 0.5, half = Math.max(1, (a.max() - a.min()) * 0.5);
            w *= 0.7F + 0.6F * (float) Math.max(0, 1 - Math.abs(d - mid) / half);
            if (a.name().equals(pickedBefore)) w *= 0.55F;                       // and seldom the one before that: no A-B-A-B
            int g = a.tags();
            if ((g & GAP) != 0 && (fleeing || stuck)) w *= 2.5F;
            if ((g & ANTI_AIR) != 0 && airborne) w *= 3F;
            if ((g & CROWD) != 0 && crowd >= 2) w *= 1.5F + 0.5F * Math.min(4, crowd);
            if ((g & PUNISH) != 0 && punish) w *= 2.2F;
            if ((g & GUARD) != 0) w *= hurtBad ? 2.6F : 0.6F;
            ok.add(a);
            score.add(w);
            total += w;
        }
        if (ok.size() > 1 && ok.get(0).name().equals(lastPick)) {                 // the first was the last pick: drop it (the rest skipped it)
            total -= score.get(0);
            ok.remove(0);
            score.remove(0);
        }
        if (ok.isEmpty() || total <= 0) return;
        float roll = random.nextFloat() * total;
        Attack pick = ok.get(ok.size() - 1);
        for (int i = 0; i < ok.size(); i++) {
            roll -= score.get(i);
            if (roll < 0) {
                pick = ok.get(i);
                break;
            }
        }
        fire(pick, t);
    }

    // ---- GROID 0.205: the chase and the body (docs/KOTM_OVERHAUL.md "Round four") -------------------------------------------------------

    /** Its walk speed's multiple when chasing: it closes like a predator, faster from afar (a charge), faster still enraged. */
    protected double chaseSpeed(double reach) {
        return (reach > 10 ? 1.9 : 1.5) * (enraged ? 1.15 : 1.0);
    }

    /** How near (edge to edge) it walks before it stops to fight: inside its own blows' reach. */
    protected double engageReach() {
        return Math.max(0.8, meleeRange() * 0.35);
    }

    /** Its body-check pose for one in under it (a stomp; its plain blow's pose when it has none). */
    protected String stompAnim() {
        String m = meleeAnim();
        return m != null ? m : idleAnim();
    }

    private int reflexReady, huggedTicks;
    private int playerBlowsAt0, playerBlows;

    /** In under it, at its legs, or the one who keeps landing blows from up close (three in three seconds): it will not stand for it. */
    private boolean hugged(LivingEntity t) {
        double h = Math.sqrt(Mth.square(t.getX() - getX()) + Mth.square(t.getZ() - getZ()));
        boolean under = h < getBbWidth() * 0.5 + 1.8;
        huggedTicks = under ? huggedTicks + 1 : 0;
        return huggedTicks > 6 || (age - playerBlowsAt0 < 60 && playerBlows >= 3);
    }

    /**
     * Its body answers whoever is in under it or hacking at it: a stomp (its pose), and on the stamp everyone within its footprint and three blocks
     * more is struck hard and thrown clear. Telegraphed (about two thirds of a second) so it can be dodged; on a short clock, shorter enraged.
     */
    protected void bodyCheck(LivingEntity t) {
        reflexReady = age + (enraged ? 45 : 70);
        playerBlows = 0;
        huggedTicks = 0;
        play(stompAnim(), 22);
        root(20);
        nextAttackAt = age + 22;
        float base = (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        after(13, () -> {
            double r = getBbWidth() * 0.5 + 3.0;
            for (LivingEntity v : KotmFx.around(level(), this, position(), r)) {
                if (Math.abs(v.getY() - getY()) > getBbHeight()) continue;
                KotmFx.hit(this, v, dmg(Math.max(10, base * 0.9F)), false);
                KotmFx.fling(v, position(), 1.7, 0.65);
            }
            KotmFx.shake(server(), position(), 30, 1.0F, 10);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 2F, 0.6F);
            fx("blast", position()).scale(fxScale() * 0.8).send();
        });
    }

    /**
     * The chase (in place of vanilla's melee goal, which gave up whenever a whole path could not be found, so a 5-10 block body stood still with a
     * target it could see): with a target it always comes on; with no path, straight at it; stuck a second, it hops. It stops inside its own reach and
     * turns to face. While a move plays it stands (the move moves it if it should); while its own stance steers it (a flier, a circle), it lets go.
     */
    private class Engage extends net.minecraft.world.entity.ai.goal.Goal {
        private int repath;
        private Vec3 lastPos = Vec3.ZERO;

        Engage() {
            setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean ok() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive() && !t.isSpectator() && !(t instanceof Player p && p.isCreative()) && !isRooted() && !ownMovement();
        }

        @Override
        public boolean canUse() {
            return ok();
        }

        @Override
        public boolean canContinueToUse() {
            return ok();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            if (isActing()) {
                getNavigation().stop();
                return;
            }
            double d = reachTo(t);
            if (d > engageReach()) {
                double sp = chaseSpeed(d);
                boolean sight = getSensing().hasLineOfSight(t);
                if (d < 30 && sight && Math.abs(t.getY() - getY()) < 4) {
                    getNavigation().stop();
                    getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), sp);
                } else if (--repath <= 0 || getNavigation().isDone()) {
                    repath = 5 + random.nextInt(6);
                    if (!getNavigation().moveTo(t, sp)) getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), sp);
                }
                if (tickCount % 20 == 0) {
                    if (position().distanceToSqr(lastPos) < 0.25 && onGround()) getJumpControl().jump();
                    lastPos = position();
                }
            } else {
                getNavigation().stop();
                faceSlow(t, 18F);
            }
        }
    }

    /** The reach to the quarry when the last move was picked; harm taken lately (fades); when it last took a big blow. */
    private double distWas;
    private float harmLately;
    private int bigBlowAt = -1000;
    private String pickedBefore;

    private void fire(Attack pick, LivingEntity t) {
        lookAt(t, 180, 90);
        pickedBefore = lastPick;
        distWas = reachTo(t);
        lastPick = pick.name();
        chained = pick.then();
        pick.run().accept(t);
        readyAt.put(pick.name(), age + (int) (pick.cooldown() * (enraged ? 0.7F : 1F)));
        nextAttackAt = age + pick.busy() + (chained != null ? 2 : (int) (attackGap() * (enraged ? 0.55F : 1F)));
        actingUntil = Math.max(actingUntil, age + pick.busy());
    }

    /** The beast's own clock (ticks alive, server side): what {@link #after} counts in. */
    public int age() { return age; }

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

    /** Faces a point at once. */
    public void faceNow(double x, double z) {
        float yaw = (float) (Mth.atan2(z - getZ(), x - getX()) * Mth.RAD_TO_DEG) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Faces the target at once (a move begins facing it). */
    public void faceNow(LivingEntity t) {
        double dx = t.getX() - getX(), dz = t.getZ() - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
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
            Vec3 d = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize().scale(power);
            setDeltaMovement(d.x, 0.25, d.z);
            hasImpulse = true;
        });
        after(windup + 5, () -> {
            KotmFx.blast(this, ahead(getBbWidth() * 0.7 + 1, 1, 0), radius, dmg(damage), false, palette());
            KotmFx.shake(server(), position(), 30, 0.9F, 10);
        });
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


    /** {@code play} and the hit {@code at} ticks in, in one: the usual shape of an attack. */
    public void move(String anim, int ticks, int at, Runnable hit) {
        play(anim, ticks);
        if (at >= 0) after(at, hit);
    }


    /** A breath beam from the mouth ({@code fwd} ahead, {@code up} above its feet) after the target. */
    public void beamAt(double fwd, double up, int charge, int ticks, float width, float range, float dps, float turn) {
        KotmFx.beam(this, fwd, up, charge, ticks, width, range, dmg(dps), turn, palette());
        root(ticks);
    }

    // ---- goals: hostile to players, nothing owned ---------------------------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new Engage());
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
        if (isRooted()) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
        }
        harmLately *= 0.985F;                         // about half gone in two seconds
        if (isAlive()) {
            for (Iterator<Later> it = new ArrayList<>(later).iterator(); it.hasNext(); ) {
                Later l = it.next();
                if (l.at <= age) {
                    later.remove(l);
                    l.work.run();
                }
            }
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
        if (deathTime == 1 && !level().isClientSide)          // its own end: what it was made of goes out of it
            fx("death", position().add(0, getBbHeight() * 0.4, 0)).scale(fxScale()).send();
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
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide) {
            harmLately += amount;
            if (source.getDirectEntity() instanceof Player pl && pl.distanceTo(this) < getBbWidth() * 0.5 + 5) {   // blows from someone at its legs
                if (age - playerBlowsAt0 > 60) {
                    playerBlowsAt0 = age;
                    playerBlows = 0;
                }
                playerBlows++;
            }
            if (amount >= getMaxHealth() * 0.03F) bigBlowAt = age;
        }
        // GROID: a heavy blow (a twentieth of its health) between moves staggers it: its flinch, a second rooted (an opening), not more than every 5 s
        if (hit && !level().isClientSide && isAlive() && !isActing() && amount >= getMaxHealth() * 0.05F && age >= flinchReady
                && com.groid.cinematics.added.beast.BeastGait.of(this) != null) {
            flinchReady = age + 100;
            play("g_flinch", 18);
            root(18);
        }
        return hit;
    }

    private int flinchReady;
    private LivingEntity alerted;

    /** GROID: a new quarry: it snaps round to it with a snarl first (its generated g_alert), then comes on. */
    @Override
    public void setTarget(LivingEntity t) {
        super.setTarget(t);
        if (t != null && t != alerted && !level().isClientSide && isAlive() && !isActing() && ownLoop() == null
                && com.groid.cinematics.added.beast.BeastGait.of(this) != null) {
            play("g_alert", 14);
            root(10);
        }
        alerted = t;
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
        entityData.define(HIDDEN, "");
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

    /** The bones not drawn now, comma separated: a weapon that has left the hand and flies as a prop (KotmModel hides them). */
    public String hiddenBones() {
        return entityData.get(HIDDEN);
    }

    /** Hides or shows a bone of the model on every client (a thrown saber, a fist that is away). */
    public void hideBone(String bone, boolean hide) {
        java.util.Set<String> set = new java.util.TreeSet<>(java.util.Arrays.asList(hiddenBones().split(",")));
        set.remove("");
        if (hide ? set.add(bone) : set.remove(bone)) entityData.set(HIDDEN, String.join(",", set));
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
        var gait = com.groid.cinematics.added.beast.BeastGait.of(this);
        String own = ownLoop();
        if (own == null && gait != null) {   // GROID: its own loop choice (flight, a siege stance, a roll...) wins; its plain walk, run or idle go to the gait
            String l = loopAnim(moving);
            lastOwn = l.equals(walkAnim()) || l.equals(idleAnim()) || l.equals("run") || l.equals(gait.walk()) || l.equals(gait.idle()) ? null : l;
            own = lastOwn;
        }
        if (own != null) return e.setAndContinue(RawAnimation.begin().thenLoop(own));
        if (gait != null) return com.groid.cinematics.added.beast.BeastGait.gait(this, e);   // it moves as it walks
        return e.setAndContinue(RawAnimation.begin().thenLoop(loopAnim(moving)));
    }

    /** Client: the loop of its own it chose last (null while the gait has it), so the gait's rate leaves that loop at its own speed. */
    private String lastOwn;

    /** For the gait's rate: a loop of its own it is playing (see {@link #ownLoop}). */
    public String ownLoopPlaying() {
        String o = ownLoop();
        return o != null ? o : lastOwn;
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
        if (com.groid.cinematics.added.beast.BeastGait.of(this) != null)   // GROID: its legs at its body's speed, integrated tick by tick
            data.add(new com.groid.cinematics.added.beast.BeastGait.Controller<>(this, "movement", 7, this::movement));
        else data.add(new AnimationController<>(this, "movement", 7, this::movement));
        data.add(new AnimationController<>(this, "action", 4, this::action));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
