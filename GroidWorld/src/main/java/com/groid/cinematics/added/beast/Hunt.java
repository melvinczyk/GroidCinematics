package com.groid.cinematics.added.beast;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

/**
 * GROID: the Hunt (docs/beasts/HUNT.md): a beast fights as a body. One system for every gem-fed beast; each beast adds its own {@link Theme}.
 * <ul>
 * <li><b>Wounds</b>: every part ({@link BeastParts}) has its own wound points; it goes fresh, hurt, wounded, broken. The client draws the wounds on that
 * part's skin ({@code client/HuntWounds}).</li>
 * <li><b>Stance</b>: hits fill a meter, weighted by the part and the zone; full is a stagger, full from the legs a knockdown (the long opening). Each
 * stagger raises the next one's bar.</li>
 * <li><b>Reactions</b>: a heavy blow flinches it by where it landed (front, flanks, rear, head); a part broken reels it. Reactions interrupt its moves.</li>
 * <li><b>Breaks by kind</b>: a broken leg makes it limp (no leaps or dashes), a broken head loses its mouth's ranged moves, a broken tail its tail's,
 * a broken wing grounds it; armor broken is gone for good (as before).</li>
 * <li><b>Acts</b>: enraged at 40% (a roar), at 25% it flees to its den (or away), lies down and sleeps there healing a little (never its breaks);
 * an ambush on a sleeper lands double; under 10% (or flushed out again) it makes its last stand and never runs again. Death plays its own clip.</li>
 * </ul>
 * Every clip is the beast's generated reaction set (tools/hunt_anims.py); the hit zones follow them ({@link BeastParts} poses its parts from the clip
 * the Hunt or the gait plays, on the server too).
 */
public final class Hunt {
    private Hunt() {}

    // ------------------------------------------------------------------------------------------------------------------------ registry

    /** A beast's hook into the Hunt: its theme's own mechanics. Every method is optional. */
    public interface Theme {
        /** Server, each tick of a beast in a fight state. */
        default void tick(ServerLevel level, Mob mob, State s) {}

        /** Server, after a hit has been counted (part may be null: a hit on the body as a whole). */
        default void hit(ServerLevel level, Mob mob, State s, BeastParts.Spec part, BeastParts.Zone zone, float dealt, DamageSource src) {}

        /** Server, a part broken. */
        default void broke(ServerLevel level, Mob mob, State s, BeastParts.Spec part) {}

        /** Damage multiplier for a hit on this part (1: as dealt). */
        default float taken(Mob mob, State s, BeastParts.Spec part, BeastParts.Zone zone) {
            return 1F;
        }

        /** Stance multiplier for a hit on this part. */
        default float stance(Mob mob, State s, BeastParts.Spec part) {
            return 1F;
        }

        /** Server, the moment one of its kit moves lands. */
        default void impact(ServerLevel level, Mob mob, State s, BeastKit.Def def, Vec3 spot) {}

        /** Whether the kit may pick this move now. */
        default boolean allows(Mob mob, State s, BeastKit.Def def) {
            return true;
        }

        /** Server: a move of its own that comes before the kit's pick (a charge-up): true if it started one. */
        default boolean choose(ServerLevel level, Mob mob, State s, LivingEntity target) {
            return false;
        }

        /** Client: theme flags (sent with the state), drawn by the theme's own effects. */
        default int flags(Mob mob, State s) {
            return 0;
        }
    }

    /** Per beast: its clip prefix ({@code animation.zinogre.}), its blood, its theme, its procedure tempo. */
    public record Profile(String pre, int blood, Theme theme, double tempo, boolean light) {}

    private static final Map<Class<?>, Profile> PROFILES = new IdentityHashMap<>();

    public static void enable(Class<?> c, String pre, int blood, Theme theme, double tempo) {
        PROFILES.put(c, new Profile(pre, blood, theme == null ? new Theme() {} : theme, tempo, false));
    }

    /**
     * GROID: a calamity's Hunt, the light one: its parts take wounds, break, bleed and weaken it (BeastBreaks) and are drawn wounded (HuntWounds), but it
     * never reels, staggers, flees or sleeps: its own fight is its own (docs/proposals/ENDGAME_REWARDS.md section 16).
     */
    public static void enableLight(Class<?> c, int blood) {
        PROFILES.put(c, new Profile("", blood, new Theme() {}, 1.0, true));
    }

    public static Profile profile(Entity e) {
        return e == null ? null : PROFILES.get(e.getClass());
    }

    public static boolean enabled(Entity e) {
        return profile(e) != null;
    }

    // ------------------------------------------------------------------------------------------------------------------------ state

    public enum Act { FIGHT, REACT, STAGGER, DOWN, GETUP, ROAR, FLEE, BED, SLEEP, WAKE, THEME }

    /** One beast's hunt. Server copy is the truth; the client holds act, limp, part states and theme flags (from {@link Sync}). */
    public static final class State {
        public Act act = Act.FIGHT;
        public int actEnd, actStart;
        /** Wound points taken per part (index of its layout's specs). */
        public float[] wound = new float[0];
        public float stance, legStance;
        public int staggers, lastHit = -9999, reactReady, flees;
        public boolean roared, lastStand, ambushReady;
        /** 0 none, 1 fore left, 2 fore right, 3 hind left, 4 hind right. */
        public int limp;
        public float healed;
        public BlockPos fleeTo;
        public int fleeStart, stuck;
        public Vec3 lastPos = Vec3.ZERO;
        /** The one-shot it plays and when (server: for the zones, and for its own end). */
        public String clip;
        public int clipStart;
        /** Theme's own numbers (a charge meter...). */
        public float meter;
        public int themeT;
        public boolean themeOn;
        /** Client: part states (0 fresh .. 3 broken), theme flags. */
        public byte[] parts = new byte[0];
        public int flags;
        byte[] sent;
        int sentAct = -1, sentLimp = -1, sentFlags = -1;
    }

    private static final Map<Entity, State> STATES = BeastMaps.weak();

    public static State state(Entity e) {
        return STATES.computeIfAbsent(e, k -> new State());
    }

    public static State peek(Entity e) {
        return STATES.get(e);
    }

    /** Server and client: true while the Hunt holds the beast (a reaction, stagger, knockdown, roar, flight, rest): its kit and its fight goal wait. */
    public static boolean holds(Entity e) {
        State s = STATES.get(e);
        return s != null && s.act != Act.FIGHT;
    }

    /** Fleeing, bedding down or asleep: no fighting, no Temper. */
    public static boolean away(Entity e) {
        State s = STATES.get(e);
        return s != null && (s.act == Act.FLEE || s.act == Act.BED || s.act == Act.SLEEP);
    }

    // ------------------------------------------------------------------------------------------------------------------------ parts

    enum Kind { HEAD, LEG_FORE, LEG_HIND, WING, TAIL, BODY }

    static Kind kind(String n) {
        if (n.contains("head") || n.contains("tusk") || n.contains("chin") || n.contains("horn") || n.contains("jaw")) return Kind.HEAD;
        if (n.contains("wing") || n.contains("blade") || n.contains("fin")) return Kind.WING;
        if (n.contains("tail")) return Kind.TAIL;
        if (n.contains("front") || n.contains("arm") || n.contains("claw") || n.contains("fore")) return Kind.LEG_FORE;
        if (n.contains("leg") || n.contains("hind")) return Kind.LEG_HIND;
        return Kind.BODY;
    }

    static int side(String n) {
        return n.contains("left") ? -1 : n.contains("right") ? 1 : 0;
    }

    private static float pool(Mob mob, BeastParts.Spec s) {
        if (s.breakAt() > 0) return s.breakAt() * mob.getMaxHealth();
        return mob.getMaxHealth() * switch (kind(s.name())) {
            case HEAD -> 0.12F;
            case LEG_FORE, LEG_HIND, WING -> 0.10F;
            case TAIL -> 0.10F;
            case BODY -> 0.22F;
        };
    }

    private static float stanceWeight(BeastParts.Spec s, BeastParts.Zone z) {
        float w = switch (kind(s.name())) {
            case HEAD -> 1.6F;
            case LEG_FORE, LEG_HIND -> 1.3F;
            case WING -> 1.1F;
            case TAIL -> 0.8F;
            case BODY -> 0.6F;
        };
        return w * (z == BeastParts.Zone.WEAK ? 1.2F : z == BeastParts.Zone.ARMORED ? 0.7F : 1F);
    }

    /** A part's state: 0 fresh, 1 hurt, 2 wounded, 3 broken. */
    static byte partState(Mob mob, BeastParts bp, int i, State s) {
        BeastParts.Spec sp = bp.spec(i);
        if (bp.broken(sp)) return 3;
        float f = i < s.wound.length ? s.wound[i] / pool(mob, sp) : 0F;
        return (byte) (f >= 0.6F ? 2 : f >= 0.25F ? 1 : 0);
    }

    // ------------------------------------------------------------------------------------------------------------------------ hits

    /** Set by {@link BeastParts#hit} for the length of the hurt it passes on: the part that took the blow. */
    static final ThreadLocal<BeastPart> PART = new ThreadLocal<>();

    /** Before a part passes a blow on: the multiplier (an ambush on a sleeper, an opening, the theme). */
    static float incoming(Mob mob, BeastPart part) {
        Profile p = profile(mob);
        if (p == null) return 1F;
        State s = state(mob);
        float k = p.theme().taken(mob, s, part.spec, part.zone());
        if (s.act == Act.SLEEP && s.ambushReady) k *= 2.0F;
        if (s.act == Act.STAGGER || s.act == Act.DOWN || s.act == Act.GETUP) k *= 1.25F;
        return k;
    }

    /** Every blow the beast takes, after armor (what it really loses): counted to its part, its stance, its acts. */
    public static void damaged(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide() || !(mob.level() instanceof ServerLevel level)) return;
        Profile p = profile(mob);
        if (p == null || !mob.isAlive()) return;
        State s = state(mob);
        BeastParts bp = BeastParts.get(mob);
        BeastPart part = PART.get();
        float dealt = Math.min(event.getAmount(), mob.getHealth());
        if (dealt <= 0) return;
        if (bp != null && s.wound.length != bp.size()) load(mob, bp, s);
        BeastParts.Spec spec = part != null ? part.spec : null;
        BeastParts.Zone zone = part != null ? part.zone() : BeastParts.Zone.NORMAL;
        int idx = spec == null || bp == null ? -1 : bp.index(spec);
        byte before = idx < 0 ? 0 : partState(mob, bp, idx, s);
        if (idx >= 0) s.wound[idx] += dealt;
        s.lastHit = mob.tickCount;
        if (p.light()) {   // a calamity keeps only the wounds
            if (bp != null && idx >= 0 && partState(mob, bp, idx, s) != before) dirty(mob);
            return;
        }
        Entity by = event.getSource().getEntity();
        // stance
        float w = spec == null ? 0.5F : stanceWeight(spec, zone);
        if (spec != null) w *= p.theme().stance(mob, s, spec);
        float add = dealt * w;
        s.stance += add;
        if (spec != null && (kind(spec.name()) == Kind.LEG_FORE || kind(spec.name()) == Kind.LEG_HIND)) s.legStance += add;
        // woken
        if (s.act == Act.SLEEP || s.act == Act.BED) {
            s.ambushReady = false;
            wake(level, mob, s, by);
        }
        p.theme().hit(level, mob, s, spec, zone, dealt, event.getSource());
        // a limb, wing or tail breaks only on a full rupture meter (BeastParts.fillRupture), not when its wounds run out
        byte after = idx < 0 ? 0 : partState(mob, bp, idx, s);
        float max = stanceMax(mob, s);
        if (s.stance >= max && s.act != Act.STAGGER && s.act != Act.DOWN && s.act != Act.GETUP) {
            boolean legs = s.legStance >= s.stance * 0.4F;
            s.stance = 0;
            s.legStance = 0;
            s.staggers++;
            if (legs) knockdown(level, mob, s);
            else stagger(level, mob, s);
        } else if ((after > before && after < 3) || dealt >= mob.getMaxHealth() * 0.05F) {
            flinch(level, mob, s, spec, by, after > before || dealt >= mob.getMaxHealth() * 0.07F);
        }
        dirty(mob);
    }

    private static float stanceMax(Mob mob, State s) {
        return mob.getMaxHealth() * 0.09F * (1F + 0.5F * s.staggers);
    }

    /** A part broke ({@link BeastParts}): reel, limp, lose moves. */
    static void broke(Mob mob, BeastParts.Spec spec) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Profile p = profile(mob);
        if (p == null) return;
        State s = state(mob);
        Kind k = kind(spec.name());
        if (k == Kind.LEG_FORE || k == Kind.LEG_HIND) s.limp = (k == Kind.LEG_FORE ? 0 : 2) + (side(spec.name()) > 0 ? 2 : 1);
        p.theme().broke(level, mob, s, spec);
        BeastBreaks.gush(level, BeastParts.get(mob) == null ? null : BeastParts.get(mob).at(spec.name()));
        if (p.light()) {
            dirty(mob);
            return;
        }
        if (s.act == Act.FIGHT || s.act == Act.REACT) {
            BeastKit.cancel(mob);
            // GROID 0.255: a part's own break where it has one (a blade snapping, the tail cut), a trip when a leg goes at speed
            String own = "g_break_" + spec.name();
            boolean fast = mob.getDeltaMovement().horizontalDistance() > 0.35;
            String clip = (k == Kind.LEG_FORE || k == Kind.LEG_HIND) && fast && has(mob, "g_trip") ? "g_trip" : has(mob, own) ? own : "g_break_reel";
            act(level, mob, s, Act.REACT, clip);
        }
        dirty(mob);
    }

    private static void flinch(ServerLevel level, Mob mob, State s, BeastParts.Spec spec, Entity by, boolean interrupts) {
        if (s.act != Act.FIGHT || mob.tickCount < s.reactReady) return;
        if (BeastKit.active(mob) && !interrupts) return;
        String clip;
        if (spec != null && kind(spec.name()) == Kind.HEAD) clip = "g_head_toss";
        else clip = "g_flinch_" + bearing(mob, by, spec);
        BeastKit.cancel(mob);
        act(level, mob, s, Act.REACT, clip);
        s.reactReady = mob.tickCount + 50;
    }

    /** Where the blow came from: front, left, right, rear (its own left is +x in the models: struck there it recoils right). */
    static String bearing(Mob mob, Entity by, BeastParts.Spec spec) {
        Vec3 from = by != null ? by.position() : null;
        if (from == null) return "front";
        Vec3 f = BeastBody.forward(mob), to = from.subtract(mob.position()).multiply(1, 0, 1);
        if (to.lengthSqr() < 1.0E-4) return "front";
        to = to.normalize();
        double dot = f.dot(to);
        if (dot > 0.55) return "front";
        if (dot < -0.55) return "rear";
        double cross = f.x * to.z - f.z * to.x;   // > 0: to its right in Minecraft's frame
        return cross > 0 ? "right" : "left";
    }

    private static void stagger(ServerLevel level, Mob mob, State s) {
        BeastKit.cancel(mob);
        act(level, mob, s, Act.STAGGER, "g_stagger");
        level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 1.4F, 0.7F);
        com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.RING, mob.position().add(0, 0.2, 0), 0xFFE07A,
                mob.getBbWidth() * 1.6F, 0);
    }

    private static void knockdown(ServerLevel level, Mob mob, State s) {
        BeastKit.cancel(mob);
        act(level, mob, s, Act.DOWN, "g_knockdown");
        s.actEnd = mob.tickCount + ticks(mob, "g_knockdown") + 70;   // the fall, then down on its side
        level.playSound(null, mob.blockPosition(), SoundEvents.GENERIC_BIG_FALL, SoundSource.HOSTILE, 2.0F, 0.5F);
        BeastKit.shake(level, mob.position(), 0.8F);
    }

    // ------------------------------------------------------------------------------------------------------------------------ acts

    /** Ticks a one-shot of this beast lasts in game (its file is authored at its procedure tempo: tools/hunt_anims.py). */
    public static int ticks(Mob mob, String clip) {
        Profile p = profile(mob);
        float secs = BeastParts.clipSeconds(mob, p == null ? clip : p.pre() + clip);
        return secs <= 0 ? 20 : Math.max(4, Math.round(secs * 20F / (float) (p == null ? 1.0 : p.tempo())));
    }

    /** Starts an act with its one-shot (null: none) and holds the beast for it. */
    public static void act(ServerLevel level, Mob mob, State s, Act a, String clip) {
        s.act = a;
        s.actStart = mob.tickCount;
        int len = clip == null ? 20 : ticks(mob, clip);
        s.actEnd = mob.tickCount + len;
        if (clip != null) play(mob, s, clip);
        if (a != Act.FLEE) {
            mob.getNavigation().stop();
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, len + 2, 12, false, false));
        }
        dirty(mob);
    }

    /** Plays one of its one-shots (its procedure controller; the zones follow it). */
    public static void play(Mob mob, State s, String clip) {
        Profile p = profile(mob);
        if (p == null) return;
        s.clip = clip;
        s.clipStart = mob.tickCount;
        BeastAnim.action(mob, p.pre() + clip);   // the state machine: the client plays it, the zones follow it
    }

    /** Whether this beast has this clip of its own (its prefix added). */
    public static boolean has(Entity mob, String clip) {
        Profile p = profile(mob);
        return p != null && BeastParts.clipSeconds(mob, p.pre() + clip) > 0;
    }

    private static String p0(Mob mob) {
        Profile p = profile(mob);
        return p == null ? "" : p.pre();
    }

    private static void end(ServerLevel level, Mob mob, State s) {
        var slow = mob.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (slow != null && slow.getAmplifier() == 12) mob.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        s.act = Act.FIGHT;
        String was = s.clip == null ? null : p0(mob) + s.clip;
        s.clip = null;
        if (was != null && was.equals(BeastAnim.current(mob))) BeastAnim.stop(mob);   // its own reaction only, never a move begun since
        dirty(mob);
    }

    private static void wake(ServerLevel level, Mob mob, State s, Entity by) {
        act(level, mob, s, Act.WAKE, "g_wake");
        if (by instanceof LivingEntity le && !(by instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) mob.setTarget(le);
        s.lastStand = true;   // flushed out: it will not run again
        level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.6F, 0.8F);
    }

    /** Server tick: each act's clock, the fight's thresholds, the flight, the rest, the limp, the sync. */
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide() || !(e instanceof Mob mob) || !(e.level() instanceof ServerLevel level)) return;
        Profile p = profile(mob);
        if (p == null) return;
        State s = state(mob);
        BeastParts bp = BeastParts.get(mob);
        if (bp != null && s.wound.length != bp.size()) load(mob, bp, s);
        if (!mob.isAlive()) return;
        int now = mob.tickCount;
        // stance drains once it has not been hit for three seconds
        if (now - s.lastHit > 60 && s.stance > 0) {
            float d = stanceMax(mob, s) * 0.012F;
            s.stance = Math.max(0, s.stance - d);
            s.legStance = Math.max(0, s.legStance - d);
        }
        float hp = mob.getHealth() / mob.getMaxHealth();
        // limp: a broken leg, or badly hurt (on its worst leg)
        if (s.limp == 0 && hp < 0.35F && !p.light()) s.limp = worstLeg(mob, bp, s);
        limpSpeed(mob, s.limp != 0);
        BeastBreaks.tick(level, mob, bp);
        BeastBreaks.bleed(level, mob, bp, s);
        if (p.light()) {
            if (now % 20 == 0) dirty(mob);
            sync(mob, s, bp, p);
            return;
        }
        if (s.act != Act.FIGHT && s.act != Act.FLEE) {   // held: no drifting on its feet (a hop, a push) through a reaction, a fall, a rest
            Vec3 v = mob.getDeltaMovement();
            mob.setDeltaMovement(v.x * 0.3, v.y, v.z * 0.3);
            mob.getNavigation().stop();
        }
        switch (s.act) {
            case REACT, STAGGER, ROAR, WAKE, GETUP, THEME -> {
                if (now >= s.actEnd) end(level, mob, s);
            }
            case DOWN -> {
                if (now >= s.actEnd) {
                    act(level, mob, s, Act.GETUP, "g_get_up");
                } else if (now - s.actStart > ticks(mob, "g_knockdown")) {
                    s.clip = "g_down_struggle";   // (the movement controller loops it; the zones follow)
                }
            }
            case FLEE -> flee(level, mob, s, p);
            case BED -> {
                if (now >= s.actEnd) {
                    s.act = Act.SLEEP;
                    s.clip = "g_sleep";
                    s.ambushReady = true;
                    dirty(mob);
                }
            }
            case SLEEP -> sleep(level, mob, s);
            case FIGHT -> fight(level, mob, s, p, hp);
        }
        p.theme().tick(level, mob, s);   // every state: a theme keeps its own clocks (and stands down what it should)
        if (now % 20 == 0) dirty(mob);
        sync(mob, s, bp, p);
    }

    private static void fight(ServerLevel level, Mob mob, State s, Profile p, float hp) {
        if (BeastKit.active(mob)) return;
        if (!s.roared && hp < 0.4F) {
            s.roared = true;
            act(level, mob, s, Act.ROAR, "g_enrage_roar");
            mob.getPersistentData().putInt("BeastRage", BeastParts.RAGE);
            level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5F, 0.6F);
            BeastKit.shake(level, mob.position(), 0.6F);
            return;
        }
        if (!s.lastStand && hp < 0.1F) {
            s.lastStand = true;
            act(level, mob, s, Act.ROAR, "g_last_stand");
            level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5F, 0.45F);
            return;
        }
        if (!s.lastStand && s.flees < 1 && hp < 0.25F && mob.getTarget() != null && !(mob instanceof HuntActor)) {   // GROID: the Antarchy beasts stand and fight (their lairs are theirs)
            s.flees++;
            s.themeOn = false;   // whatever it had gathered, it spends running
            s.meter = 0;
            s.fleeTo = refuge(mob);
            s.fleeStart = mob.tickCount;
            s.healed = 0;
            BeastKit.cancel(mob);
            play(mob, s, "g_flee_start");
            s.act = Act.FLEE;
            s.actStart = mob.tickCount;
            mob.setTarget(null);
            mob.setAggressive(false);
            dirty(mob);
            return;
        }
        LivingEntity t = mob.getTarget();
        if (t != null && t.isAlive() && mob.tickCount % 10 == 0 && p.theme().choose(level, mob, s, t)) dirty(mob);
    }

    /** Home if it has a den near enough, else a spot well away from whoever hurt it. */
    private static BlockPos refuge(Mob mob) {
        var d = mob.getPersistentData();
        if (d.contains(com.groid.cinematics.ecology.Temper.HOME)) {
            BlockPos home = BlockPos.of(d.getLong(com.groid.cinematics.ecology.Temper.HOME));
            if (home.distSqr(mob.blockPosition()) < 128 * 128) return home;
        }
        LivingEntity t = mob.getLastHurtByMob();
        Vec3 away = t == null ? BeastBody.forward(mob).scale(-1) : mob.position().subtract(t.position()).multiply(1, 0, 1).normalize();
        Vec3 to = mob.position().add(away.scale(40));
        return BlockPos.containing(to.x, mob.getY(), to.z);
    }

    private static void flee(ServerLevel level, Mob mob, State s, Profile p) {
        int t = mob.tickCount - s.fleeStart;
        if (s.clip != null && s.clip.equals("g_flee_start") && t > ticks(mob, "g_flee_start")) s.clip = null;
        if (t < ticks(mob, "g_flee_start") / 2) return;
        Vec3 goal = Vec3.atBottomCenterOf(s.fleeTo);
        double far = mob.position().distanceTo(goal);
        if (t % 10 == 0) {
            if (!mob.getNavigation().moveTo(goal.x, goal.y, goal.z, BeastGait.chase(mob, 1.2) * 0.85))
                mob.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, BeastGait.chase(mob, 1.2) * 0.85);
            if (mob.position().distanceToSqr(s.lastPos) < 0.5) s.stuck += 10;
            else s.stuck = 0;
            s.lastPos = mob.position();
        }
        if (t % 6 == 0) {   // a trail of blood to follow
            Vec3 c = mob.position().add(0, mob.getBbHeight() * 0.35, 0);
            level.sendParticles(new DustParticleOptions(rgb(p.blood()), 2.2F), c.x, c.y, c.z, 6, mob.getBbWidth() * 0.3, 0.3, mob.getBbWidth() * 0.3, 0);
            level.sendParticles(new DustParticleOptions(rgb(p.blood()), 1.4F), c.x, mob.getY() + 0.05, c.z, 3, 0.4, 0, 0.4, 0);
        }
        if (far < 5 || s.stuck > 60 || t > 600) {
            mob.getNavigation().stop();
            act(level, mob, s, Act.BED, "g_rest_down");
        }
    }

    private static void sleep(ServerLevel level, Mob mob, State s) {
        float max = mob.getMaxHealth();
        if (mob.tickCount % 20 == 0 && s.healed < max * 0.15F) {   // a little health back while it sleeps: never its breaks
            float h = max * 0.004F;
            s.healed += h;
            mob.heal(h);
            BeastParts bp = BeastParts.get(mob);
            if (bp != null)
                for (int i = 0; i < s.wound.length; i++)
                    if (!bp.broken(bp.spec(i))) s.wound[i] = Math.max(0, s.wound[i] - pool(mob, bp.spec(i)) * 0.01F);
            if (mob.tickCount % 80 == 0) level.playSound(null, mob.blockPosition(), SoundEvents.FOX_SLEEP, SoundSource.HOSTILE, 2.0F, 0.4F);
        }
        // a player who walks up on it upright wakes it; one who creeps (sneaks) gets the ambush
        if (mob.tickCount % 10 == 0)
            for (Player pl : level.players()) {
                if (pl.isCreative() || pl.isSpectator() || !pl.isAlive()) continue;
                double d = pl.distanceTo(mob);
                if (d < mob.getBbWidth() + 4 && !pl.isShiftKeyDown() || d < mob.getBbWidth() + 1) {
                    wake(level, mob, s, pl);
                    return;
                }
            }
    }

    private static int worstLeg(Mob mob, BeastParts bp, State s) {
        if (bp == null) return 3;
        int best = 3;
        float most = -1;
        for (int i = 0; i < s.wound.length; i++) {
            Kind k = kind(bp.spec(i).name());
            if (k != Kind.LEG_FORE && k != Kind.LEG_HIND) continue;
            float f = s.wound[i] / pool(mob, bp.spec(i));
            int sd = side(bp.spec(i).name());
            if (f > most && sd != 0) {
                most = f;
                best = (k == Kind.LEG_FORE ? 0 : 2) + (sd > 0 ? 2 : 1);
            }
        }
        return best;
    }

    private static final UUID LIMP = UUID.fromString("6b1c1e1a-6f0e-4d2b-9d7d-2b7c4c1a7e01");

    private static void limpSpeed(Mob mob, boolean on) {
        AttributeInstance a = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        boolean has = a.getModifier(LIMP) != null;
        if (on && !has) a.addTransientModifier(new AttributeModifier(LIMP, "groid hunt limp", -0.22, AttributeModifier.Operation.MULTIPLY_TOTAL));
        else if (!on && has) a.removeModifier(LIMP);
    }

    // ------------------------------------------------------------------------------------------------------------------------ the kit

    /** Whether its kit may pick a move: broken parts take theirs away, the theme has its say. */
    public static boolean allows(Mob mob, BeastKit.Def d) {
        Profile p = profile(mob);
        if (p == null) return true;
        State s = state(mob);
        BeastParts bp = BeastParts.get(mob);
        if (bp != null) {
            boolean head = false, tail = false, legs = false, wing = false;
            for (int i = 0; i < bp.size(); i++) {
                BeastParts.Spec sp = bp.spec(i);
                if (!bp.broken(sp)) continue;
                switch (kind(sp.name())) {
                    case HEAD -> head = true;
                    case TAIL -> tail = true;
                    case LEG_FORE, LEG_HIND -> legs = true;
                    case WING -> wing = true;
                    default -> {}
                }
            }
            if (s.limp != 0) legs = true;
            if (head && d.ranged && d.origin == BeastKit.Origin.MOUTH) return false;
            if (tail && d.origin == BeastKit.Origin.TAIL && d.ranged) return false;
            if (legs && (d.kind == BeastKit.Kind.LEAP || d.kind == BeastKit.Kind.DASH)) return false;
            if (wing && d.flag) return false;
        }
        return p.theme().allows(mob, s, d);
    }

    /** A kit move landed. */
    static void impact(ServerLevel level, Mob mob, BeastKit.Def d, Vec3 spot) {
        Profile p = profile(mob);
        if (p != null) p.theme().impact(level, mob, state(mob), d, spot);
    }

    // ------------------------------------------------------------------------------------------------------------------------ the zones and the gait

    /**
     * Both sides: the clip the zones should follow for the Hunt, or null (then the move or the gait). A one-shot plays from its start; a loop by the
     * beast's clock.
     */
    static String zoneClip(Mob mob) {
        State s = STATES.get(mob);
        Profile p = profile(mob);
        if (s == null || p == null) return null;
        if (!mob.level().isClientSide()) return s.clip == null ? null : p.pre() + s.clip;
        return null;
    }

    static int zoneClipStart(Mob mob) {
        State s = STATES.get(mob);
        return s == null ? 0 : s.clipStart;
    }

    static boolean zoneLoop(Mob mob) {
        State s = STATES.get(mob);
        return s != null && s.clip != null && (s.clip.equals("g_down_struggle") || s.clip.equals("g_sleep"));
    }

    /**
     * Both sides: the movement loop the Hunt wants instead of the gait's (lying on its side, asleep, limping, hurt), or null. {@code moving}: the
     * gait's state is a walk, trot or run.
     */
    public static String loop(Mob mob, boolean moving, boolean running) {
        State s = STATES.get(mob);
        Profile p = profile(mob);
        if (s == null || p == null) return null;
        String c = switch (s.act) {
            case DOWN -> "g_down_struggle";
            case SLEEP, BED -> "g_sleep";
            default -> null;
        };
        if (c == null && s.limp != 0 && moving)
            c = running || s.act == Act.FLEE ? "g_limp_run" : switch (s.limp) {
                case 1 -> "g_limp_fore_l";
                case 2 -> "g_limp_fore_r";
                case 3 -> "g_limp_hind_l";
                default -> "g_limp_hind_r";
            };
        if (c != null && c.startsWith("g_limp_") && !c.equals("g_limp_run") && mob.getHealth() < mob.getMaxHealth() * 0.15F && has(mob, "g_limp_heavy")) c = "g_limp_heavy";
        if (c == null && !moving && s.limp != 0 && mob.getHealth() < mob.getMaxHealth() * 0.35F && s.act == Act.FIGHT) c = "g_bleed_idle";
        // GROID 0.255: spent (badly hurt, no limp): it stands panting, head hanging, where it has the clip
        if (c == null && !moving && s.limp == 0 && mob.getHealth() < mob.getMaxHealth() * 0.2F && s.act == Act.FIGHT && has(mob, "g_exhausted")) c = "g_exhausted";
        return c == null ? null : p.pre() + c;
    }

    /** Death: its own clip (held), and how long the body stays to play it. */
    public static String death(Entity e) {
        Profile p = profile(e);
        return p == null ? null : p.pre() + "g_death";
    }

    public static int deathTicks(Mob mob, int fallback) {
        return enabled(mob) ? Math.max(fallback, ticksLoop(mob, "g_death") + 16) : fallback;
    }

    private static int ticksLoop(Mob mob, String clip) {
        Profile p = profile(mob);
        float secs = BeastParts.clipSeconds(mob, p.pre() + clip);
        return secs <= 0 ? 40 : Math.round(secs * 20F);
    }

    // ------------------------------------------------------------------------------------------------------------------------ saving

    private static void load(Mob mob, BeastParts bp, State s) {
        s.wound = new float[bp.size()];
        CompoundTag t = mob.getPersistentData().getCompound("HuntWound");
        for (int i = 0; i < bp.size(); i++) s.wound[i] = t.getFloat(bp.spec(i).name());
        s.flees = mob.getPersistentData().getInt("HuntFlees");
        s.roared = mob.getPersistentData().getBoolean("HuntRoared");
    }

    private static void save(Mob mob, BeastParts bp, State s) {
        CompoundTag t = new CompoundTag();
        for (int i = 0; i < Math.min(bp.size(), s.wound.length); i++) t.putFloat(bp.spec(i).name(), s.wound[i]);
        mob.getPersistentData().put("HuntWound", t);
        mob.getPersistentData().putInt("HuntFlees", s.flees);
        mob.getPersistentData().putBoolean("HuntRoared", s.roared);
    }

    // ------------------------------------------------------------------------------------------------------------------------ sync

    private static final java.util.Set<Entity> DIRTY = BeastMaps.weakSet();

    public static void markDirty(Entity e) {
        dirty(e);
    }

    static void dirty(Entity e) {
        DIRTY.add(e);
    }

    private static void sync(Mob mob, State s, BeastParts bp, Profile p) {
        if (!DIRTY.remove(mob)) return;
        byte[] parts = new byte[bp == null ? 0 : bp.size()];
        for (int i = 0; i < parts.length; i++) parts[i] = partState(mob, bp, i, s);
        int flags = p.theme().flags(mob, s);
        if (bp != null) save(mob, bp, s);
        boolean same = s.sent != null && java.util.Arrays.equals(s.sent, parts) && s.sentAct == s.act.ordinal() && s.sentLimp == s.limp && s.sentFlags == flags;
        if (same && mob.tickCount % 100 != 0) return;
        s.sent = parts;
        s.sentAct = s.act.ordinal();
        s.sentLimp = s.limp;
        s.sentFlags = flags;
        com.groid.cinematics.core.net.CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> mob),
                new com.groid.cinematics.core.net.CineNetwork.HuntSync(mob.getId(), s.act.ordinal(), s.limp, parts, flags));
    }

    /** Client: a beast's hunt state arrived. */
    public static void received(int id, int act, int limp, byte[] parts, int flags) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) return;
        Entity e = level.getEntity(id);
        if (e == null) return;
        State s = state(e);
        Act a = Act.values()[Mth.clamp(act, 0, Act.values().length - 1)];
        if (a != s.act) s.actStart = e.tickCount;
        s.act = a;
        s.limp = limp;
        s.parts = parts;
        s.flags = flags;
    }

    static Vector3f rgb(int c) {
        return new Vector3f(((c >> 16) & 255) / 255F, ((c >> 8) & 255) / 255F, (c & 255) / 255F);
    }

    /** For the test log: act, stance, wounds, limp. */
    public static String describe(Mob mob) {
        State s = STATES.get(mob);
        BeastParts bp = BeastParts.get(mob);
        if (s == null) return "-";
        StringBuilder b = new StringBuilder(String.format(java.util.Locale.ROOT, "%s stance %.0f/%.0f staggers %d limp %d meter %.0f%s parts ", s.act,
                s.stance, stanceMax(mob, s), s.staggers, s.limp, s.meter, s.themeOn ? " ON" : ""));
        if (bp != null)
            for (int i = 0; i < Math.min(bp.size(), s.wound.length); i++)
                b.append(bp.spec(i).name()).append('=').append(partState(mob, bp, i, s)).append(' ');
        return b.toString();
    }

    public static List<Class<?>> beasts() {
        return new ArrayList<>(PROFILES.keySet());
    }
}
