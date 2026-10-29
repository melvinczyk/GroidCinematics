package com.groid.cinematics.dragon;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.betterendisland.EndIslandCompat;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * One Ender Dragon's mind: bbv's dragon, rewritten on the game's own dragon (so it is still {@code minecraft:ender_dragon} to every
 * other mod). It sleeps curled on the exit portal until a player comes within {@code dragon_wake_range}, then the Waking plays
 * ({@link DragonWaking}). Then, as bbv fights it:
 * <ol>
 * <li><b>On the ground</b> for a minute: it walks after the nearest player and smacks, stomps and whips its tail. Its crystals are warded.</li>
 * <li><b>In the air</b>: it flies a circuit past the pillars, breaking off for strafing runs and the moves of ours; the pillars' sigils open
 *     their crystals ({@link DragonCrystals}). With half the crystals down it hovers over the portal and breathes (the shorter pillars'
 *     sigils answer from the start, the taller ones' after that). Until every crystal is down it regenerates and cannot be brought below
 *     half health.</li>
 * <li><b>On the ground for good</b> when no crystal stands: it dives onto the island and fights on foot (bbv's six attacks, the leap a real
 *     leap) until it dies.</li>
 * </ol>
 * It moves as a body: on the ground it walks with gravity and collision, turning a few degrees a tick; in the air it flies forward and
 * banks round. Its moves are {@link DragonMoves}.
 */
public final class DragonBrain {
    private static final Map<EnderDragon, DragonBrain> BRAINS = new WeakHashMap<>();
    static final String AWAKE = "GroidDragonAwake";
    static final String PHASE_TAG = "GroidDragonPhase";
    static final String MIDDLE_TAG = "GroidDragonMiddle";
    static final int GROUND = 1, AIR = 2, FINAL = 3;
    /** Ticks of the opening ground fight before it takes to the air (bbv: 60 s). */
    static final int GROUND_TICKS = 1200;
    static final Vector3f VOID = new Vector3f(0.62F, 0.18F, 0.85F);
    static final Vector3f PALE = new Vector3f(0.92F, 0.8F, 1.0F);
    /** One beat of the bbv Fly clip (3 s at 1.3×): a flap sound on each downstroke. */
    static final int WINGBEAT = 46;

    enum Stage { ASLEEP, WAKING, FIGHT }

    final EnderDragon dragon;
    final ServerLevel level;
    /** Where it sleeps: on top of the exit portal. */
    final Vec3 home;
    final DragonCrystals crystals;
    final DragonVoid light = new DragonVoid(this);
    Stage stage;
    int phase;
    /** The middle breath has been done (the taller pillars' sigils answer). */
    boolean middleDone;
    boolean grounded;
    boolean eyes;
    Vec3 vel = Vec3.ZERO;
    @Nullable DragonMoves.Move move;
    int rest = 60;
    /** Ticks into the current phase. */
    int phaseT;
    int roarIn = 700;
    long lastHurt;
    private long flinchAt;
    private int idleIn = 120;
    private int rangedIn = 200;
    /** Walking after someone: where it was a few seconds ago, and for how long it has walked since (to notice it is stuck). */
    @Nullable private Vec3 walkedFrom;
    private int walkT;
    private boolean lastStandShown;
    /** Damage taken in the current window (a latch broken). */
    float windowDamage;
    int age;

    private DragonBrain(EnderDragon dragon, ServerLevel level) {
        this.dragon = dragon;
        this.level = level;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(BlockPos.ZERO));
        this.home = Vec3.atBottomCenterOf(top);
        this.crystals = new DragonCrystals(this);
        boolean awake = dragon.getPersistentData().getBoolean(AWAKE);
        this.stage = awake ? Stage.FIGHT : Stage.ASLEEP;
        this.phase = Mth.clamp(dragon.getPersistentData().getInt(PHASE_TAG), GROUND, FINAL);
        this.middleDone = dragon.getPersistentData().getBoolean(MIDDLE_TAG);
        this.eyes = awake;
        this.lastHurt = level.getGameTime();
    }

    @Nullable
    public static DragonBrain of(EnderDragon d) {
        return BRAINS.get(d);
    }

    static boolean enabled() {
        return CineConfig.on(CineConfig.DRAGON) && DragonPhase.PHASE != null;
    }

    /** The dragon entered the End: it is ours from now on. */
    static void adopt(EnderDragon d, ServerLevel level, boolean fresh) {
        if (BRAINS.containsKey(d) || d.isDeadOrDying()) return;
        DragonBrain b = new DragonBrain(d, level);
        BRAINS.put(d, b);
        b.ownStats();
        d.setMaxUpStep(2.5F);
        if (b.stage == Stage.ASLEEP) b.settle();
        else b.grounded = b.phase != AIR;
        // Better End Island's ritual is the dragon's waking (a dragon that was not there before is one the ritual called): no sleeping on the tower
        if (b.stage == Stage.ASLEEP && fresh && EndIslandCompat.loaded()) {
            GroidCinematics.LOG.info("[dragon] called by Better End Island's ritual: waking it");
            b.wake(null);
        }
        d.getPhaseManager().setPhase(DragonPhase.PHASE);
        GroidCinematics.LOG.info("[dragon] adopted {} ({}, phase {}), home {}", d.getId(), b.stage, b.phase, b.home);
    }

    /**
     * Its numbers are ours: {@code dragon_health}, no armor, and none of the pack's boss layers (Auto Leveling's bonus, AttributeSetter,
     * Multiplayer Boss Fight's scaling, the permanent Resistance III and Regeneration II), which made it a 120,000 hp wall. Checked every
     * second, since those mods put theirs back when it loads. Its share of health is kept.
     */
    public void ownStats() {
        boolean changed = false;
        float share = dragon.getMaxHealth() > 0 ? dragon.getHealth() / dragon.getMaxHealth() : 1;
        for (var a : List.of(Attributes.MAX_HEALTH, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS)) {
            var inst = dragon.getAttribute(a);
            if (inst == null) continue;
            double want = a == Attributes.MAX_HEALTH ? CineConfig.DRAGON_HEALTH.get() : a.getDefaultValue();
            if (inst.getBaseValue() != want || !inst.getModifiers().isEmpty()) {
                inst.removeModifiers();
                inst.setBaseValue(want);
                changed = true;
            }
        }
        for (var fx : List.copyOf(dragon.getActiveEffects())) {
            if (fx.getEffect().isBeneficial()) {
                dragon.removeEffect(fx.getEffect());
                changed = true;
            }
        }
        if (dragon.getAbsorptionAmount() > 0) dragon.setAbsorptionAmount(0);
        if (changed) {
            float hp = stage == Stage.ASLEEP ? dragon.getMaxHealth() : Math.max(1, dragon.getMaxHealth() * share);
            com.groid.cinematics.boss.BossFights.quietly(() -> com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> dragon.setHealth(hp)));
        }
    }

    static void forget(EnderDragon d) {
        DragonBrain b = BRAINS.remove(d);
        if (b != null) b.crystals.release();
    }

    /** The dragons fighting in this level. */
    public static List<DragonBrain> in(ServerLevel level) {
        List<DragonBrain> out = new ArrayList<>();
        for (DragonBrain b : BRAINS.values()) if (b.level == level && b.dragon.isAlive()) out.add(b);
        return out;
    }

    public EnderDragon dragon() {
        return dragon;
    }

    public Vec3 home() {
        return home;
    }

    boolean grounded() {
        return grounded;
    }

    /** Asleep on the portal, facing the way players come from (the spawn platform). */
    void settle() {
        grounded = true;
        eyes = false;
        vel = Vec3.ZERO;
        dragon.setPos(home.x, home.y, home.z);
        faceInstant(home.add(100, 0, 0));
        anim("ground_idle", 0.35F);
    }

    // ----------------------------------------------------------------------------------------------------------------------- ticking

    /** The phase's server tick (the game calls it inside the dragon's own aiStep). */
    void tick() {
        age++;
        if (age % 20 == 0) ownStats();
        crystals.tick();
        light.tick();
        dragon.noPhysics = !grounded;
        switch (stage) {
            case ASLEEP -> sleep();
            case WAKING -> {}
            case FIGHT -> fight();
        }
        dragon.setDeltaMovement(vel);
        if (!grounded && stage != Stage.ASLEEP && age % WINGBEAT == 0) sound(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.55F);
    }

    private void sleep() {
        dragon.setPos(home.x, home.y, home.z);
        vel = Vec3.ZERO;
        if (age % 40 == 0) {
            Vec3 snout = head();
            level.sendParticles(ParticleTypes.DRAGON_BREATH, snout.x, snout.y - 1, snout.z, 6, 0.4, 0.2, 0.4, 0.01);
        }
        if (age % 200 == 0) sound(SoundEvents.ENDER_DRAGON_AMBIENT, 2F, 0.5F);
        double r = CineConfig.DRAGON_WAKE_RANGE.get();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (p.distanceToSqr(dragon) <= r * r) {
                wake(p);
                return;
            }
        }
    }

    /** Woken: the Waking plays (if scenes are on), then the fight. */
    void wake(@Nullable Player by) {
        if (stage != Stage.ASLEEP) return;
        stage = Stage.WAKING;
        Vec3 toward = by != null ? by.position() : home.add(100, 0, 0);
        if (!DragonWaking.start(this, toward)) begin();
    }

    /** The fight starts (the Waking over, or no Waking): on the ground, as bbv's does. */
    void begin() {
        stage = Stage.FIGHT;
        eyes = true;
        grounded = true;
        setPhase(GROUND);
        lastHurt = level.getGameTime();
        move = null;
        rest = 20;
        anim("-", 1);
    }

    void setPhase(int p) {
        phase = p;
        phaseT = 0;
        dragon.getPersistentData().putBoolean(AWAKE, true);
        dragon.getPersistentData().putInt(PHASE_TAG, p);
    }

    private void fight() {
        phaseT++;
        if (lastStand()) {
            if (age % 3 == 0) particles(ParticleTypes.REVERSE_PORTAL, pos().add(0, 7, 0), 14, 6, 0.1);
            if (!lastStandShown) {
                lastStandShown = true;
                sound(SoundEvents.ENDER_DRAGON_GROWL, 16F, 0.35F);
                shake(pos(), 1.6F);
                anim("roar", 0.7F);
            }
        }
        // it roars now and then whatever it is doing (its crystals heal it the game's way; bbv's own heal, 20 hp a second, is gone)
        if (--roarIn <= 0) {
            roarIn = 670 + level.random.nextInt(300);
            if (move == null || move.quietRoarOk()) {
                sound(SoundEvents.ENDER_DRAGON_GROWL, 12F, 0.5F);
                if (move == null) anim("roar", 1);
            }
        }
        if (move != null) {
            boolean done;
            try {
                done = move.tick();
            } catch (Throwable e) {
                GroidCinematics.LOG.error("[dragon] move {} failed; dropping it", move.name, e);
                done = true;
            }
            if (done) {
                DragonMoves.Move was = move;
                move = null;
                was.end();
                if (move == null) {
                    DragonMoves.Move next = DragonMoves.follow(this, was);
                    if (next != null) start(next);
                    else rest = restTicks();
                }
            }
            return;
        }
        switch (phase) {
            case GROUND -> {
                if (phaseT >= GROUND_TICKS) {
                    start(new DragonMoves.TakeOff(this, true));
                    return;
                }
                groundFight();
            }
            case AIR -> {
                if (crystals.alive() == 0 && crystals.scanned()) {
                    start(new DragonMoves.FinalDive(this));
                    return;
                }
                if (!middleDone && crystals.down() * 2 >= crystals.total() && crystals.total() > 0) {
                    start(new DragonMoves.MiddleBreath(this));
                    return;
                }
                if (grounded) {
                    start(new DragonMoves.TakeOff(this, false));
                    return;
                }
                circuit();
                if (--rest <= 0) {
                    DragonMoves.Move m = DragonMoves.chooseAir(this);
                    if (m != null) start(m);
                    else rest = 40;
                }
            }
            default -> groundFight();
        }
    }

    /** bbv's ground step: walk after the nearest player, and with them in reach (and the cooldown over) pick a blow. */
    private void groundFight() {
        Player p = nearest();
        if (p == null) {
            stand();
            return;
        }
        double d = flatDistance(p.position());
        if (--rest > 0) {
            // the cooldown after a blow: it snaps at anyone close, and looks down at them
            stand();
            face(p.position(), 2F);
            if (d < 26 && rest % 20 == 0) start(new DragonMoves.Snap(this, p));
            return;
        }
        if (phase == FINAL && d >= 70) {
            start(new DragonMoves.Leap(this, p));
            return;
        }
        // its reach is from its head, some 16 blocks ahead of its middle
        if (d <= 24) {
            DragonMoves.Move m = DragonMoves.chooseGround(this, p, d);
            start(m);
            return;
        }
        // out of reach: the beam or the bullets, now and then, rather than only walking at them
        if (d > 30 && d < 90 && --rangedIn <= 0) {
            rangedIn = (lastStand() ? 80 : 160) + level.random.nextInt(120);
            start(level.random.nextFloat() < 0.7F ? new DragonMoves.VoidBeam(this, p) : new DragonMoves.ShulkerVolley(this));
            return;
        }
        if (d > 60 && --idleIn <= 0) {
            // nobody near: it keeps watch, as a living thing does
            idleIn = 140 + level.random.nextInt(160);
            String[] idles = {"look_around", "sniff", "wing_stretch"};
            anim(idles[level.random.nextInt(idles.length)], 1);
        }
        if (d < 36 && --idleIn <= 0) {
            idleIn = 160 + level.random.nextInt(120);
            anim("growl", 1);
            sound(SoundEvents.ENDER_DRAGON_GROWL, 3F, 0.4F);
        }
        walk(p.position(), walkSpeed());
        // stuck (against the tower, a pillar, a ledge): it leaps to them rather than walking in place
        if (++walkT >= 100) {
            if (walkedFrom != null && pos().distanceTo(walkedFrom) < 3 && d > 24) {
                GroidCinematics.LOG.info("[dragon] stuck at {}: leaping to {}", BlockPos.containing(pos()).toShortString(), p.getGameProfile().getName());
                start(new DragonMoves.Leap(this, p));
                return;
            }
            walkT = 0;
            walkedFrom = pos();
        }
    }

    double walkSpeed() {
        if (phase != FINAL) return 0.45;
        float hp = dragon.getHealth() / dragon.getMaxHealth();
        return (hp < 0.25F ? 0.6 : hp < 0.5F ? 0.55 : 0.45) * (enraged() ? 1.25 : 1);
    }

    int restTicks() {
        if (phase == AIR) {
            int base = middleDone ? 20 + level.random.nextInt(70) : 40 + level.random.nextInt(110);
            return enraged() ? base / 2 : base;
        }
        // bbv's ground cooldown is 80 ticks; it shortens as it weakens
        float hp = dragon.getHealth() / dragon.getMaxHealth();
        int base = lastStand() ? 10 : phase == FINAL && hp < 0.25F ? 25 : phase == FINAL ? 35 : 50;
        return enraged() ? base * 2 / 3 : base;
    }

    /** Below 15% in the final phase: a void aura, its beams quicker, hardly a rest between blows. */
    boolean lastStand() {
        return phase == FINAL && dragon.getHealth() < dragon.getMaxHealth() * 0.15F;
    }

    /** Untouched for 30 seconds: it gives up waiting and comes faster. */
    boolean enraged() {
        return level.getGameTime() - lastHurt > 600;
    }

    // ---------------------------------------------------------------------------------------------------------------- the circuit

    /** bbv's flight between strafing runs: from pillar to pillar round the island, banking, high over their tops. */
    private int waypoint;

    private void circuit() {
        List<DragonCrystals.Pillar> ps = crystals.pillars();
        Vec3 target;
        if (ps.isEmpty()) {
            double a = waypoint * Math.PI / 4;
            target = home.add(Math.cos(a) * 60, 40, Math.sin(a) * 60);
        } else {
            DragonCrystals.Pillar p = ps.get(Math.floorMod(waypoint, ps.size()));
            Vec3 out = p.top.subtract(home).multiply(1, 0, 1).normalize();
            target = new Vec3(p.top.x, cruiseY(), p.top.z).add(out.scale(22));
        }
        fly(target, 1.25 * speedScale(), 2.2F);
        if (flatDistance(target) < 10) waypoint++;
    }

    double cruiseY() {
        return Math.max(home.y + 38, crystals.highestTop() + 14);
    }

    float speedScale() {
        return (middleDone ? 1.15F : 1F) * (enraged() ? 1.2F : 1F);
    }

    // ------------------------------------------------------------------------------------------------------------------- being hurt

    float onHurt(DamageSource source, float amount) {
        if (stage != Stage.FIGHT) {
            if (stage == Stage.ASLEEP && source.getEntity() instanceof Player p) wake(p);
            return 0;
        }
        if (move != null) amount *= move.damageTaken();
        // every blow lands: one dragon fought by a party, not one blow per half second (the damage cap still holds it to 320 a second)
        dragon.invulnerableTime = 0;
        // until its crystals are all down it cannot be brought below half health
        if (phase != FINAL) {
            float floor = dragon.getMaxHealth() * 0.5F;
            amount = Math.min(amount, Math.max(0, dragon.getHealth() - floor));
        }
        if (amount > 0) {
            if (move == null && amount >= dragon.getMaxHealth() * 0.012F && level.getGameTime() - flinchAt > 50) {
                flinchAt = level.getGameTime();
                anim("flinch", 1);
                sound(SoundEvents.ENDER_DRAGON_HURT, 4F, 0.6F);
            }
            lastHurt = level.getGameTime();
            windowDamage += amount;
            if (dragon.getHealth() - amount <= 0) grounded = false; // the game's death runs only for a dragon in the air
        }
        return amount;
    }

    /** Someone went for a pillar's sigil: it comes for them, unless it is busy with something it will not drop. */
    void defend(Player p) {
        if (stage != Stage.FIGHT || phase != AIR || grounded) return;
        if (move != null && !move.interruptible()) return;
        if (move instanceof DragonMoves.GuardianDive) return;
        start(new DragonMoves.GuardianDive(this, p));
    }

    private long bellAt = -100000;

    /**
     * The bell at the portal rung (Better End Island's): once every 90 seconds, a dragon in the air within 70 blocks falls out of it and
     * lies stunned for 7 seconds. Asleep, it wakes it.
     */
    public boolean bellStruck(Player by) {
        if (stage == Stage.ASLEEP) {
            wake(by);
            return true;
        }
        long now = level.getGameTime();
        if (stage != Stage.FIGHT || now - bellAt < 1800 || grounded || pos().distanceTo(home) > 90) return false;
        if (move != null && !move.interruptible() && !(move instanceof DragonMoves.PillarLatch)) return false;
        bellAt = now;
        start(new DragonMoves.Stagger(this, 140));
        return true;
    }

    /** Starts a move now, cutting short whatever was on (its {@code cancel}, never its {@code end}, which may chain another). */
    void start(DragonMoves.Move m) {
        DragonMoves.Move old = move;
        move = m;
        windowDamage = 0;
        walkT = 0;
        walkedFrom = null;
        if (old != null && old != m) {
            old.cancel();
            light.beamOff();
        }
        m.begin();
    }

    // ----------------------------------------------------------------------------------------------------------------- movement

    Vec3 pos() {
        return dragon.position();
    }

    /** The way the dragon faces, flat (its yaw faces backwards in the game's convention). */
    Vec3 forward() {
        float y = dragon.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(Mth.sin(y), 0, -Mth.cos(y));
    }

    Vec3 right() {
        Vec3 f = forward();
        return new Vec3(-f.z, 0, f.x);
    }

    /** Its mouth, roughly (the bbv body is huge: the head some 16 blocks ahead of its middle, 8 up). */
    Vec3 head() {
        return pos().add(forward().scale(16)).add(0, 8, 0);
    }

    static float yawTo(Vec3 dir) {
        return (float) (Mth.atan2(dir.x, -dir.z) * Mth.RAD_TO_DEG);
    }

    double flatDistance(Vec3 p) {
        return Math.hypot(p.x - dragon.getX(), p.z - dragon.getZ());
    }

    void faceInstant(Vec3 at) {
        Vec3 d = at.subtract(pos());
        if (d.horizontalDistanceSqr() < 1e-4) return;
        float y = yawTo(d);
        dragon.setYRot(y);
        dragon.yRotO = y;
        dragon.yBodyRot = y;
    }

    /** Turns toward {@code at} by at most {@code maxTurn} degrees; returns how far it still has to turn. */
    float face(Vec3 at, float maxTurn) {
        Vec3 d = at.subtract(pos());
        if (d.horizontalDistanceSqr() < 1e-4) return 0;
        return turnTo(yawTo(d), maxTurn);
    }

    float turnTo(float want, float maxTurn) {
        float now = dragon.getYRot();
        float diff = Mth.wrapDegrees(want - now);
        float d = Mth.clamp(diff, -maxTurn, maxTurn);
        dragon.setYRot(Mth.wrapDegrees(now + d));
        return diff - d;
    }

    /** On its feet, walking toward {@code at}: it turns 2° a tick (on the spot, if it has far to turn), with gravity and collision. */
    void walk(Vec3 at, double speed) {
        grounded = true;
        float left = face(at, 2.5F);
        double go = Math.abs(left) > 45 ? 0 : speed;
        Vec3 f = forward();
        Vec3 step = pos().add(f.scale(go + 1.5));
        if (!overGround(step.add(f.scale(10)))) go = 0;   // it does not walk off the island
        stepBody(f.scale(go));
        if (go > 0 && age % 11 == 0) sound(SoundEvents.RAVAGER_STEP, 4F, 0.45F);
    }

    /** Standing (a blow, a cooldown): gravity only. */
    void stand() {
        grounded = true;
        stepBody(Vec3.ZERO);
    }

    private void stepBody(Vec3 horizontal) {
        dragon.noPhysics = false;
        double vy = dragon.onGround() ? -0.08 : Math.max(-2.5, vel.y - 0.08);
        vel = new Vec3(horizontal.x, vy, horizontal.z);
        dragon.move(MoverType.SELF, vel);
        if (dragon.onGround()) vel = new Vec3(vel.x, 0, vel.z);
        // fallen off the island: back up into the air
        if (dragon.getY() < level.getMinBuildHeight() + 20) {
            grounded = false;
            dragon.noPhysics = true;
        }
    }

    /**
     * In the air, toward {@code target}: it turns at most {@code turn} degrees a tick and flies on along its facing (so it banks round,
     * never slides sideways), climbing or sinking toward the target's height.
     */
    void fly(Vec3 target, double speed, float turn) {
        grounded = false;
        dragon.noPhysics = true;
        face(target, turn);
        Vec3 f = forward();
        double dist = flatDistance(target);
        double s = Math.min(speed, 0.25 + dist * 0.08);
        double h = Mth.clamp((target.y - dragon.getY()) * 0.06, -0.9, 0.7);
        Vec3 want = new Vec3(f.x * s, h, f.z * s);
        vel = vel.add(want.subtract(vel).scale(0.15));
        moveBy(vel);
    }

    /** In the air, holding still over {@code at} (slowing to it), turned toward {@code look}. */
    void hover(Vec3 at, Vec3 look) {
        grounded = false;
        dragon.noPhysics = true;
        face(look, 3F);
        Vec3 want = at.subtract(pos()).scale(0.05);
        if (want.length() > 0.6) want = want.normalize().scale(0.6);
        vel = vel.add(want.subtract(vel).scale(0.12));
        moveBy(vel);
    }

    void moveBy(Vec3 v) {
        Vec3 p = pos().add(v);
        dragon.setPos(p.x, p.y, p.z);
    }

    /** The top of the ground at x z, or NaN over the void. */
    double groundY(double x, double z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
        return y <= level.getMinBuildHeight() + 1 ? Double.NaN : y;
    }

    boolean overGround(Vec3 p) {
        return !Double.isNaN(groundY(p.x, p.z));
    }

    // ------------------------------------------------------------------------------------------------------------------- targets

    /** Players in the fight: in the End, alive, within 180 blocks of the portal; survival first (creative ones only if no one else). */
    List<Player> fighters() {
        List<Player> out = new ArrayList<>();
        List<Player> creative = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive() || p.position().distanceToSqr(home) > 180 * 180) continue;
            (p.isCreative() ? creative : out).add(p);
        }
        return out.isEmpty() ? creative : out;
    }

    @Nullable
    Player nearest() {
        return fighters().stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(dragon))).orElse(null);
    }

    @Nullable
    Player target() {
        List<Player> all = fighters();
        if (all.isEmpty()) return null;
        // usually the nearest, sometimes anyone (so ranged players hiding at the edge are hunted too)
        if (level.random.nextFloat() < 0.35F) return all.get(level.random.nextInt(all.size()));
        return nearest();
    }

    // ------------------------------------------------------------------------------------------------------------------ effects

    void anim(String clip, float speed) {
        DragonNet.anim(dragon, clip, grounded, eyes, speed);
    }

    void sound(SoundEvent s, float vol, float pitch) {
        level.playSound(null, dragon.getX(), dragon.getY(), dragon.getZ(), s, SoundSource.HOSTILE, vol, pitch);
    }

    void sound(Vec3 at, SoundEvent s, float vol, float pitch) {
        level.playSound(null, at.x, at.y, at.z, s, SoundSource.HOSTILE, vol, pitch);
    }

    void particles(ParticleOptions p, Vec3 at, int n, double spread, double speed) {
        level.sendParticles(p, at.x, at.y, at.z, n, spread, spread, spread, speed);
    }

    /** A ring of dust on the ground: {@code k} of it drawn (a telegraph closing, a seal filling). */
    void ring(Vec3 c, double radius, float k, Vector3f colour, float size) {
        int n = Math.max(8, (int) (radius * 5));
        DustParticleOptions dust = new DustParticleOptions(colour, size);
        for (int i = 0; i < n * k; i++) {
            double a = i * Math.PI * 2 / n;
            level.sendParticles(dust, c.x + Math.cos(a) * radius, c.y + 0.15, c.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    void shake(Vec3 at, float strength) {
        for (ServerPlayer p : level.players()) {
            if (p.position().distanceToSqr(at) < 64 * 64) CineNetwork.send(p, new CineNetwork.TitanStomp(at.x, at.y, at.z, strength));
        }
    }

    /** One of its blows: the damage times {@code dragon_damage}, from the dragon (armor counts). */
    boolean hit(LivingEntity e, float damage, Vec3 push) {
        if (e == dragon || !e.isAlive()) return false;
        boolean hurt = e.hurt(dragon.damageSources().mobAttack(dragon), (float) (damage * CineConfig.DRAGON_DAMAGE.get()));
        if (hurt && push.lengthSqr() > 0) {
            double resist = e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            Vec3 k = push.scale(Math.max(0.25, 1 - resist));
            e.setDeltaMovement(e.getDeltaMovement().add(k));
            e.hurtMarked = true;
        }
        return hurt;
    }

    /** Players within {@code r} of {@code c}. */
    List<Player> near(Vec3 c, double r) {
        List<Player> out = new ArrayList<>();
        for (Player p : fighters()) if (p.position().distanceToSqr(c) <= r * r) out.add(p);
        return out;
    }

    /** Whether the phase manager has been taken from us (the game's own takeoff after heavy damage on the ground): put it back. */
    void watch() {
        var pm = dragon.getPhaseManager();
        var cur = pm.getCurrentPhase().getPhase();
        if (cur != DragonPhase.PHASE && cur != EnderDragonPhase.DYING && !dragon.isDeadOrDying()) pm.setPhase(DragonPhase.PHASE);
    }
}
