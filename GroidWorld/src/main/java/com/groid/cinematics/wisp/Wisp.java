package com.groid.cinematics.wisp;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.UUID;

/**
 * The Wisp: a small light the ledger never wrote down, and means to stay that way. It is on the player's side and is their little helper
 * against Helvar. It is called up (out of a spiral of blue light) when something of his stirs near its player, says what it is in a speech bubble
 * over its head ({@link Wisps}), points out what matters (it marks the Standard-Bearer, the Binder, the Clerk), spots the player's way back to
 * their grave, spares a spark when they are nearly dead, and tells them how warm Helvar's attention is when clicked. Sneak-click and it leaves
 * them be. It cannot be hurt, hurts nothing and is nobody's target. It hovers ahead of its player and to the left, where they can see it.
 */
public final class Wisp extends PathfinderMob {
    /** The tick it pops into being (the light has gathered), and the tick it may begin to speak. */
    public static final int POP = 18, RISE = 24;
    /** Ticks of the farewell. */
    public static final int LEAVE = 8;
    private static final int APPEAR_T = 12;
    /** A rushed wisp (it came to help, or was called back) gathers and may speak far sooner. */
    private static final int POP_FAST = 4, RISE_FAST = 8;
    private static final EntityDataAccessor<Integer> LEAVING = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> APPEAR = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> SAY = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SAY_N = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> INSIDE = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LISTEN = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    /** Who it is held in orbit around (empty while it is off on a task or still gathering): the client draws it at that player's side, exactly, however they move. */
    private static final EntityDataAccessor<java.util.Optional<UUID>> ORBIT = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> CARRY = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> RUSH = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    /** How it feels about its player, as its face shows it: 1 fond (happy eyes, a lively entrance), -1 cold (narrowed eyes, a small mouth, a slow one), 0 neither. */
    private static final EntityDataAccessor<Integer> FACE = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    /** Where its player wants it ({@link WispSpot}), so every client draws it there. */
    private static final EntityDataAccessor<Float> SPOT_S = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.FLOAT), SPOT_A = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.FLOAT),
            SPOT_H = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.FLOAT);
    /** A little bit of body language (see {@link #emote}): kind in the low byte, a counter above it so the same one can play twice. */
    private static final EntityDataAccessor<Integer> EMOTE = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    /** Raised in alarm: in front of its player's face, its words red and short. */
    private static final EntityDataAccessor<Boolean> ALARM = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    /** The alarm is far off (the Eye's): it hangs a few blocks out in front of them, shaking with fear, so its words can be read whole. */
    private static final EntityDataAccessor<Boolean> FAR = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    /** Battle mode ({@link WispBattle}): its face goes hard, the glow turns hot, and it keeps its player between itself and the fight. */
    private static final EntityDataAccessor<Boolean> BATTLE = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    /** How long it keeps listening after its player last did something to it (ticks). */
    public static final int LISTEN_FOR = 20 * 25;

    private UUID owner;
    private long lifeUntil;                       // tickCount at which it takes its leave
    private int say;                              // ticks the line in its bubble has left (server)
    private int gap;                              // quiet ticks before the next line (server)
    private int nextChat;                         // tickCount of its next idle remark (server)
    private boolean bye;                          // it is on its way out once the last line is said
    private boolean brief;                        // it said its one thing and goes (its player sent it away): no ceremony, no staying
    private boolean extra;                        // a test wisp: not the one the game keeps for its player
    private boolean engaged;                      // its player has clicked it or spoken to it this visit
    private int chatty;                           // idle remarks it still has in it this visit (a player who likes it gets a few)
    /** What it is doing besides keeping its player company. */
    private enum Task { NONE, ERRAND, BRING, SEARCH, DIVE, INSIDE, STASH, GUIDE, MEET, TRICK, PHOTO, DELIVER }
    /** One place to go on an errand: a chest (it takes up to {@code count} of what {@code want} accepts) or a dropped item ({@code ground}; {@code count} < 0: all of it). {@code sweep}: and what lies near it. */
    public record Stop(BlockPos chest, UUID ground, java.util.function.Predicate<ItemStack> want, int count, boolean sweep) {}
    private static final int HAUL_MAX = 12;
    private Task task = Task.NONE;
    private final java.util.ArrayDeque<Stop> stops = new java.util.ArrayDeque<>();
    private Stop cur;
    private final java.util.List<ItemStack> haul = new java.util.ArrayList<>();
    private java.util.function.Predicate<ItemStack> want;
    private int gatherUntil, gatherLeft, searching;
    private boolean selfStarted;                  // it began gathering on its own: skips what the player dropped, and is quiet about it
    private float sprint, sprintO;                // client: 0..1, how far out to the side it sits while its player sprints (the wider view would put it in the way)
    private int taskTicks, insideTicks;
    private double diveSpeed = 0.35;
    private int sStage, sWait;                    // the stash trip: where it is in it, and ticks to wait where it is
    private final java.util.ArrayDeque<net.minecraft.world.item.Item> stashTypes = new java.util.ArrayDeque<>();     // the kinds still to put away, one at a time
    private boolean stashStarted;
    private String trickName = "";
    private int trickT;
    private Vec3 trickAt = Vec3.ZERO, trickFwd = new Vec3(0, 0, 1);
    private final java.util.ArrayDeque<WispStash.Deposit> deposits = new java.util.ArrayDeque<>();
    private final java.util.List<WispStash.Move> moves = new java.util.ArrayList<>();
    private Vec3 gTo;                             // the guide trip: where it is leading them, the chest to open there (or null), what it says on arriving
    private BlockPos gChest;
    private String gLine = "";
    private int gStage, gWait, gLost;
    private BlockPos lidOpen;                     // a chest it has open and must close
    private boolean catching;                     // it is flying back to its player's side, not pinned to it
    private Vec3 ownerPrev = Vec3.ZERO;           // where its player was when it last looked, and how fast they are going (blocks per tick, smoothed)
    private int ownerPrevTick = -1;
    private double ownerSpeed;
    private int spokeAt = -9999;                  // tickCount of its last line (server)
    private int byeIn = -1;                       // ticks until it goes, once its farewell is up (server)
    private Runnable onExit;
    private float fade = 1F, fadeO = 1F;          // client: how much of it shows (it vanishes into its player)
    private long listenUntil;                     // tickCount until which it is listening (server)
    private final ArrayDeque<String> lines = new ArrayDeque<>();
    private int bubble, seenN;                    // client: how long this line has been up

    public Wisp(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.FLYING_SPEED, 0.6);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LEAVING, 0);
        entityData.define(APPEAR, 0);
        entityData.define(SAY, "");
        entityData.define(SAY_N, 0);
        entityData.define(LISTEN, false);
        entityData.define(INSIDE, false);
        entityData.define(RUSH, false);
        entityData.define(SPOT_S, (float) WispSpot.SIDE);
        entityData.define(SPOT_A, (float) WispSpot.AHEAD);
        entityData.define(SPOT_H, (float) WispSpot.HEIGHT);
        entityData.define(EMOTE, 0);
        entityData.define(ALARM, false);
        entityData.define(FAR, false);
        entityData.define(BATTLE, false);
        entityData.define(CARRY, ItemStack.EMPTY);
        entityData.define(FACE, 0);
        entityData.define(COLOR, 0);
        entityData.define(ORBIT, java.util.Optional.empty());
    }

    public WispColor color() {
        return WispColor.of(entityData.get(COLOR));
    }

    public void setColor(WispColor c) {
        entityData.set(COLOR, c.ordinal());
    }

    /** A flame in its colour: the soul fire it always had when blue, a dust of the colour otherwise. In battle mode it burns dark red, whatever colour they chose. */
    private net.minecraft.core.particles.ParticleOptions flame() {
        WispColor c = color();
        if (inBattle()) return new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.5F, 0.04F, 0.04F), 1.1F);
        return c == WispColor.BLUE ? ParticleTypes.SOUL_FIRE_FLAME : new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(c.r, c.g, c.b), 1.1F);
    }

    private static net.minecraft.core.particles.ParticleOptions wispMote;
    private static boolean lookedForMote;

    /** What it sheds below: the Nether Expansion's own wisp mote when that mod is here and it is its own blue, else its flame; in battle mode it always burns the flame, dark red. */
    private net.minecraft.core.particles.ParticleOptions trail() {
        if (!lookedForMote) {
            lookedForMote = true;
            if (net.minecraftforge.registries.ForgeRegistries.PARTICLE_TYPES.getValue(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("netherexp", "wisp")) instanceof net.minecraft.core.particles.SimpleParticleType t) wispMote = t;
        }
        return wispMote != null && color() == WispColor.BLUE && !inBattle() ? wispMote : flame();
    }

    /** It comes in a blink (it was called back, or came to help): no long gathering of light. */
    public void rush() {
        entityData.set(RUSH, true);
    }

    public boolean rushed() {
        return entityData.get(RUSH);
    }

    /** The tick it pops into being, and the tick it may begin to speak. */
    public int pop() {
        return rushed() ? POP_FAST : POP;
    }

    public int rise() {
        return rushed() ? RISE_FAST : RISE;
    }

    public void setOwner(Player p, int stayTicks) {
        owner = p.getUUID();
        if (p instanceof net.minecraft.server.level.ServerPlayer sp) entityData.set(FACE, faceFor(sp));
        setSpot(WispSpot.of(p));
        lifeUntil = stayTicks + RISE;
        nextChat = RISE + 20 * 150;
        byeIn = -1;
    }

    public UUID owner() {
        return owner;
    }

    /** Where its player wants it: {side, ahead, height}. */
    public void setSpot(double[] spot) {
        entityData.set(SPOT_S, (float) spot[0]);
        entityData.set(SPOT_A, (float) spot[1]);
        entityData.set(SPOT_H, (float) spot[2]);
    }

    /** More time with its player (a warning, a click). A brief visit never gets more than a few seconds. */
    public void stay(int ticks) {
        if (brief) ticks = Math.min(ticks, 20 * 6);
        lifeUntil = Math.max(lifeUntil, tickCount + ticks);
        bye = false;
        byeIn = -1;
    }

    public void setBrief(boolean b) {
        brief = b;
    }

    public boolean brief() {
        return brief;
    }

    public void markExtra() {
        extra = true;
    }

    public boolean isExtra() {
        return extra;
    }

    public boolean engaged() {
        return engaged;
    }

    private boolean held;                         // its player asked it to stay: battle mode does not send it off

    public boolean held() {
        return held;
    }

    public void hold() {
        held = true;
    }

    public void markEngaged() {
        engaged = true;
    }

    public void setChatty(int lines) {
        chatty = Math.max(chatty, lines);
        nextChat = Math.min(nextChat, tickCount + 20 * 12);
    }

    /** Its player did something to it on purpose: it is no longer brief, stays at least {@code ticks}, and listens for what they say. */
    public void engage(int ticks) {
        brief = false;
        stay(ticks);
        listenUntil = tickCount + LISTEN_FOR;
        entityData.set(LISTEN, true);
    }

    public boolean listening() {
        return entityData.get(LISTEN);
    }

    /** Answers: what is in the bubble now is cut short and these (a few) are said next. */
    public void reply(java.util.List<String> said) {
        lines.clear();
        cutShort();
        byeIn = -1;
        for (String l : said) if (lines.size() < 5) lines.addLast(l);
        listenUntil = tickCount + LISTEN_FOR;
        entityData.set(LISTEN, true);
        lifeUntil = Math.max(lifeUntil, tickCount + 20 * 40);
        bye = false;
    }

    /** What it was saying stops now and nothing holds the next line back: it answers at once. */
    private void cutShort() {
        if (say > 0 || !entityData.get(SAY).isEmpty()) entityData.set(SAY, "");
        say = 0;
        gap = 0;
    }

    /** How many items it is carrying for its player right now. */
    public int carrying() {
        int n = 0;
        for (ItemStack st : haul) n += st.getCount();
        return n;
    }

    /** Stops whatever it is doing: the errand, the gathering, being inside its player. What it carried is handed over. True if it was doing something. */
    public boolean halt() {
        boolean was = task != Task.NONE || gathering() || inside();
        preset = null;
        if (level() instanceof ServerLevel sl0) closeLid(sl0);
        if (!haul.isEmpty() && level() instanceof ServerLevel sl && owner != null) {
            Player p = sl.getPlayerByUUID(owner);
            if (p != null) {
                if (task == Task.STASH) {
                    if (p instanceof net.minecraft.server.level.ServerPlayer sp) WispStash.remember(sp, sl, moves);
                    giveBack(p);
                } else if (task == Task.DELIVER) giveBack(p);                     // a gift it did not get to hand over goes back to the giver
                else drop(p);
            }
        }
        deposits.clear();
        stashTypes.clear();
        moves.clear();
        task = Task.NONE;
        stops.clear();
        cur = null;
        gatherUntil = 0;
        selfStarted = false;
        onExit = null;
        entityData.set(INSIDE, false);
        return was;
    }

    /** How far from its player it will go for anything, and how fast it flies when it does (blocks a tick): it is a helper, not a courier. */
    public static final int REACH = 20;
    private static final double FETCH_SPEED = 0.3, STASH_SPEED = 0.26, BRING_SPEED = 0.34, CATCH_MAX = 0.7;

    /** Goes to each stop in turn, takes what it was sent for and brings it all to its player in one trip. */
    public void errand(java.util.List<Stop> list) {
        stops.clear();
        stops.addAll(list);
        cur = null;
        task = Task.ERRAND;
        taskTicks = 0;
        brief = false;
        stay(20 * 40);
    }

    /** For {@code ticks}, keeps bringing what matches {@code wanted} from the ground near its player (at most {@code stacks}). */
    public void gather(java.util.function.Predicate<ItemStack> wanted, int ticks, int stacks) {
        gather(wanted, ticks, stacks, false);
    }

    /** {@code self}: it decided to do this itself (after a kill): it leaves what its player threw down, and says nothing when it is done. */
    public void gather(java.util.function.Predicate<ItemStack> wanted, int ticks, int stacks, boolean self) {
        selfStarted = self;
        want = wanted;
        gatherUntil = tickCount + ticks;
        gatherLeft = stacks;
        searching = 0;
        stops.clear();
        cur = null;
        task = Task.SEARCH;
        brief = false;
        stay(ticks + 20 * 10);
    }

    /** Could {@code p} take this stack into their inventory (a free slot, or a stack of it with space)? */
    private static boolean roomFor(Player p, ItemStack st) {
        var inv = p.getInventory();
        return inv.getFreeSlot() >= 0 || inv.getSlotWithRemainingSpace(st) >= 0;
    }

    public boolean gathering() {
        return gatherUntil > tickCount;
    }

    /** Flies into its player and stays there {@code ticks}, then comes out ({@code onExit}: whatever it should do then). */
    public void dive(int ticks, Runnable onExit) {
        task = Task.DIVE;
        insideTicks = ticks;
        diveSpeed = 0.35;
        this.onExit = onExit;
        taskTicks = 0;
        brief = false;
        stay(ticks + 20 * 20);
    }

    /** As {@link #dive}, but at once: it streaks into its player ({@code speed}: blocks a tick). */
    public void dive(int ticks, double speed, Runnable onExit) {
        dive(ticks, onExit);
        diveSpeed = speed;
    }

    /** Where a scene holds it (WispFarewell), or null: it keeps there, does nothing of its own, and does not leave. */
    @org.jetbrains.annotations.Nullable private Vec3 heldAt;

    public void hold(@org.jetbrains.annotations.Nullable Vec3 at) {
        heldAt = at;
        if (at != null) stay(20 * 30);
    }

    public boolean leaving() {
        return entityData.get(LEAVING) > 0;
    }

    /** Where it hovers for {@code p}: ahead and to the left, at about eye height, where they can see it. */
    public static Vec3 spot(Player p, double bob) {
        double[] s = WispSpot.of(p);
        return spotAt(p.position(), p.getYRot(), p.getEyeHeight(), bob, p.isSprinting() ? 1F : 0F, s[0], s[1], s[2]);
    }

    /** Where it hovers for a player at {@code pos} facing {@code yRot}: off to the left, ahead, a little below their eyes. */
    public static Vec3 spotAt(Vec3 pos, float yRot, float eye, double bob, float sprint, double side, double ahead, double height) {
        Vec3 left = Vec3.directionFromRotation(0, yRot - 90), fwd = Vec3.directionFromRotation(0, yRot);
        return pos.add(left.scale(side + Math.copySign(0.7 * sprint, side))).add(fwd.scale(ahead)).add(0, eye + height + bob, 0);
    }

    private static double bobAt(double t) {
        return Math.sin(t * 0.09) * 0.05 + Math.sin(t * 0.23) * 0.015;
    }

    /**
     * Client: how far the drawn wisp must move from where the server last put it to sit exactly where it belongs at its player's side this frame
     * (the server's position is a few ticks behind a player who walks backwards or turns, and the wisp would swing about). Null if it is not in orbit.
     */
    public Player orbitPlayer() {
        var o = entityData.get(ORBIT);
        return o.isEmpty() ? null : level().getPlayerByUUID(o.get());
    }

    public net.minecraft.world.phys.Vec3 orbitShift(float partial) {
        if (!level().isClientSide) return null;
        var o = entityData.get(ORBIT);
        if (o.isEmpty()) return null;
        Player p = level().getPlayerByUUID(o.get());
        if (p == null) return null;
        if (alarmed()) {                                                                      // right in front of their eyes
            Vec3 eye = p.getEyePosition(partial), look = p.getViewVector(partial);
            Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize().scale(-1);                  // up in the corner of the view, never over the crosshair
            Vec3 goal = alarmedFar() ? eye.add(look.scale(4.8)).add(right.scale(2.4)).add(0, 1.4, 0) : eye.add(look.scale(2.6)).add(right.scale(1.5)).add(0, 0.95, 0);
            return goal.subtract(Mth.lerp(partial, xo, getX()), Mth.lerp(partial, yo, getY()), Mth.lerp(partial, zo, getZ()));
        }
        Vec3 goal = spotAt(p.getPosition(partial), Mth.rotLerp(partial, p.yRotO, p.getYRot()), p.getEyeHeight(), bobAt(tickCount + partial), Mth.lerp(partial, sprintO, sprint), entityData.get(SPOT_S), entityData.get(SPOT_A), entityData.get(SPOT_H));
        return goal.subtract(Mth.lerp(partial, xo, getX()), Mth.lerp(partial, yo, getY()), Mth.lerp(partial, zo, getZ()));
    }

    // ---------------------------------------------------------------- the bubble (client reads these)

    public String said() {
        return entityData.get(SAY);
    }

    /** How long a line stays up: the same sum on the server (when to clear) and the client (when to fade). */
    public static int duration(String text) {
        return 40 + (int) (text.length() * 1.7);
    }

    /** Ticks the current line has been up, with the partial tick. */
    public float bubbleAge(float partial) {
        return bubble + partial;
    }

    /** Shows this face (1 happy, -1 sad) while a scene holds it; its own feelings set it again once it is let go. */
    public void showFace(int f) {
        entityData.set(FACE, f);
    }

    /** Its face: 1 fond, -1 cold, 0 neither (see {@link #FACE}). */
    public int face() {
        return entityData.get(FACE);
    }

    private static int faceFor(net.minecraft.server.level.ServerPlayer p) {
        return switch (WispHeart.band(p, p.level().getGameTime())) {
            case VPOS, POS -> 1;
            case NEG, VNEG -> -1;
            default -> 0;
        };
    }

    /**
     * 0..~1.3: how big it is drawn now: nothing until it pops, then up with a little overshoot; and back to nothing as it leaves. Fond, it bursts out with a big
     * bounce; cold, it swells slowly, with none.
     */
    public float size(float partial) {
        int f = face();
        float t = Math.max(0F, Math.min(1F, (tickCount + partial - pop()) / (f < 0 ? 22F : f > 0 ? 7F : 8F)));
        float up = f < 0 ? t * t * (3 - 2 * t) : t < 1F ? 1F + (f > 0 ? 4.2F : 2.7F) * (float) Math.pow(t - 1F, 3) + (f > 0 ? 3.0F : 1.7F) * (float) Math.pow(t - 1F, 2) : 1F;
        if (tickCount + partial < pop()) up = 0F;
        float away = leaving() ? Math.max(0F, (entityData.get(LEAVING) - partial) / LEAVE) : 1F;
        int ap = entityData.get(APPEAR);
        if (ap > 0) {                                                                       // blinking in (a delivery): it swells from a spark, overshoots, settles
            float a = Math.max(0F, Math.min(1F, (APPEAR_T - ap + partial) / APPEAR_T));
            away *= 1F + 2.2F * (float) Math.pow(a - 1F, 3) + 1.2F * (float) Math.pow(a - 1F, 2);
        }
        return Math.max(0F, up * away * (fadeO + (fade - fadeO) * partial));
    }

    /** Gone into its player (a glow, a gift): it is not drawn, nor its bubble. */
    public boolean inside() {
        return entityData.get(INSIDE);
    }

    public boolean busy() {
        return task != Task.NONE;
    }

    /** Only waiting for drops to sweep up (not on an errand): a new job may interrupt that. */
    public boolean sweeping() {
        return task == Task.SEARCH;
    }

    /** Queues a line. {@code first}: ahead of what already waits. At most a few wait: it never builds up a backlog of talk. It stays until they are said. */
    public void tell(String text, boolean first) {
        if (System.getProperty("groidcine.autoshot") != null) org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info("[wisp] tells '{}'", text);
        if (first) lines.addFirst(text);
        else if (lines.size() < 5) lines.addLast(text);
        bye = false;
        byeIn = -1;
    }

    /** Has it said something in the last {@code ticks}, or is a line still up? (So a short "thanks" or "shut up" can be for it.) */
    public boolean spokeWithin(int ticks) {
        return say > 0 || tickCount - spokeAt < ticks;
    }

    public boolean idleQuiet() {
        return say <= 0 && lines.isEmpty() && gap <= 0;
    }

    /** Sent away: it says one last thing and goes. */
    public void dismiss(String line) {
        lines.clear();
        cutShort();                                 // what it was saying is cut short: it was told to go
        halt();
        lifeUntil = 0;
        bye = true;
        held = false;
        if (line == null || line.isEmpty()) {
            byeIn = 0;
            return;
        }
        speak(line);
        byeIn = Math.max(20, Math.min(40, duration(line) / 2));   // long enough to read it, then it is gone
    }

    // ---------------------------------------------------------------- behaviour

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            clientTick();
            return;
        }
        if (!(level() instanceof ServerLevel sl)) return;
        Player p = owner == null ? null : sl.getPlayerByUUID(owner);
        if ((p == null || !p.isAlive() || p.isSpectator() || p.level() != level()) && !leaving()) startLeaving();
        syncCarry();
        if (listenUntil > 0 && tickCount >= listenUntil) {
            listenUntil = 0;
            entityData.set(LISTEN, false);
        }
        if (entityData.get(APPEAR) > 0) entityData.set(APPEAR, entityData.get(APPEAR) - 1);
        if (leaving()) {
            int left = entityData.get(LEAVING) - 1;
            entityData.set(LEAVING, left);
            if (left <= 0) {
                if (dHop) {
                    dHop = false;
                    hop(sl, p);
                } else discard();
            }
            return;
        }
        if (p == null) return;
        if (heldAt != null) {
            setDeltaMovement(Vec3.ZERO);
            setPos(heldAt.x, heldAt.y, heldAt.z);
            lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
            return;
        }
        if (tickCount % 40 == 0 && p instanceof net.minecraft.server.level.ServerPlayer sp) entityData.set(FACE, faceFor(sp));
        if (entityData.get(BATTLE) && tickCount % 3 == 0) aura(sl);
        if (task == Task.NONE || !taskStep(sl, p)) follow(sl, p);
        else if (entityData.get(ORBIT).isPresent()) entityData.set(ORBIT, java.util.Optional.empty());
        talk(p);
        if (alarmUntil > 0 && tickCount >= alarmUntil) {
            alarmUntil = 0;
            entityData.set(ALARM, false);
            entityData.set(FAR, false);
        }
        if (task == Task.NONE && alarmUntil == 0) fidget(p);
    }

    // ---------------------------------------------------------------- body language

    /** The little things it does with itself (drawn by the renderer from {@link #emoteKind}). */
    public static final int SPIN = 1, NOD = 2, SHAKE = 3, HOP = 4, WIGGLE = 5, LOOK = 6, DROOP = 7, TWIRL = 8, BOUNCE = 9, FLIP = 10, SCARED = 11;

    /** Plays one: every client sees it from the moment it is sent. */
    public void emote(int kind) {
        entityData.set(EMOTE, kind | (((entityData.get(EMOTE) >> 8) + 1) << 8));
    }

    private int idleFor, nextFidget = 20 * 40;

    /** Left to itself it gets bored: now and then it spins slowly, looks about, wiggles, hops, or (at night) droops sleepily. Never while it talks or works. */
    private void fidget(Player p) {
        if (!idleQuiet()) {
            idleFor = 0;
            return;
        }
        if (++idleFor < nextFidget) return;
        idleFor = 0;
        nextFidget = 20 * (35 + random.nextInt(60));
        long day = level().getDayTime() % 24000;
        boolean night = day >= 13000 && day < 23000;
        int[] pick = night ? new int[]{SPIN, LOOK, DROOP, DROOP, WIGGLE} : new int[]{SPIN, SPIN, LOOK, WIGGLE, HOP, BOUNCE, TWIRL};
        emote(pick[random.nextInt(pick.length)]);
    }

    // ---------------------------------------------------------------- alarm

    private int alarmUntil;

    /** Danger: it is right in front of their face, says one short line in red, and goes back to its place. */
    public void alarm(String text) {
        entityData.set(ALARM, true);
        alarmUntil = tickCount + duration(text) + 6;
        reply(java.util.List.of(text));
        lifeUntil = Math.max(lifeUntil, tickCount + duration(text) + 40);
    }

    /** As {@link #alarm}, but out at a distance where the whole bubble can be read, and trembling with fear. */
    public void alarmScared(String text) {
        alarm(text);
        entityData.set(FAR, true);
        emote(SCARED);
    }

    public boolean alarmedFar() {
        return entityData.get(FAR);
    }

    public boolean alarmed() {
        return entityData.get(ALARM);
    }

    /** In battle mode: drawn with its war face and a hot glow. */
    public boolean inBattle() {
        return entityData.get(BATTLE);
    }

    /** Turns battle mode's look on or off (the state itself lives with {@link WispBattle}). */
    public void setBattle(boolean on) {
        entityData.set(BATTLE, on);
    }

    /** Client-side only: how long the body takes to cross-fade to and from its war look (ticks). */
    private static final float BATTLE_FADE = 12F;
    private boolean battleWas;
    private float battleAt = -1000F;

    /** 0..1 how far into the war face it is, eased over {@link #BATTLE_FADE} so the body fades rather than snaps. {@code age} is ticks incl. partial. */
    public float battleFade(float age) {
        boolean on = inBattle();
        if (on != battleWas) {
            battleWas = on;
            battleAt = age;
        }
        float f = net.minecraft.util.Mth.clamp((age - battleAt) / BATTLE_FADE, 0F, 1F);
        return on ? f : 1F - f;
    }

    /** A dark red ring of motes while it is in battle mode. */
    private void aura(ServerLevel sl) {
        sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.52F, 0.05F, 0.05F), 0.95F), getX(), getY() + 0.55, getZ(), 2, 0.28, 0.32, 0.28, 0.0);
    }

    /** One tick of a task; false if it has finished (so it keeps its player company again). */
    private boolean taskStep(ServerLevel sl, Player p) {
        lifeUntil = Math.max(lifeUntil, tickCount + 60);
        taskTicks++;
        switch (task) {
            case ERRAND -> {
                if (cur == null) {
                    cur = stops.pollFirst();
                    taskTicks = 0;
                    if (cur == null) {                                          // every stop is done: take it all to them
                        if (haul.isEmpty()) return endTrip(gathering() ? null : "There was nothing to bring.");
                        task = Task.BRING;
                        return true;
                    }
                }
                if (taskTicks > 20 * 25) {                                      // could not get there: on to the next
                    cur = null;
                    return true;
                }
                if (cur.chest() != null) {
                    if (flyTo(Vec3.atCenterOf(cur.chest()).add(0, 0.8, 0), 0.9)) {
                        if (p instanceof net.minecraft.server.level.ServerPlayer sp) {
                            java.util.List<ItemStack> got = WispItems.take(sl, cur.chest(), sp, cur.want().and(st -> roomFor(sp, st)), cur.count());
                            if (!got.isEmpty()) {
                                WispStash.fetched(sp, sl, cur.chest(), got);              // so "put it back" knows where it came from
                                haul.addAll(got);
                                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 0.8F, 1.5F);
                            }
                        }
                        cur = null;
                    }
                } else if (!(sl.getEntity(cur.ground()) instanceof ItemEntity it) || !it.isAlive() || it.distanceToSqr(p) > (double) (REACH + 4) * (REACH + 4)) {
                    cur = null;                                                  // gone before it got there
                } else if (flyTo(it.position().add(0, 0.35, 0), 0.5)) {
                    pick(sl, it, cur);
                    cur = null;
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 0.8F, 1.5F);
                }
            }
            case BRING -> {
                if (flyTo(p.position().add(0, 1.0, 0), 1.3, BRING_SPEED) || taskTicks > 20 * 25) {
                    gatherLeft -= haul.size();
                    drop(p);
                    return endTrip(gathering() ? null : DONE[random.nextInt(DONE.length)]);
                }
            }
            case STASH -> {
                return stashStep(sl, p);
            }
            case TRICK -> {
                return trickStep(sl, p);
            }
            case PHOTO -> {
                return photoStep(sl, p);
            }
            case DELIVER -> {
                return deliverStep(sl, p);
            }
            case GUIDE -> {
                return guideStep(sl, p);
            }
            case MEET -> {
                return meetStep(sl, p);
            }
            case SEARCH -> {
                if (tickCount >= gatherUntil || gatherLeft <= 0 || searching > (selfStarted ? 20 * 6 : 20 * 60)) {
                    task = Task.NONE;
                    if (!selfStarted) tell(gatherLeft <= 0 ? "That's my limit. My arms are tired. I don't have arms." : "That's all I can see.", true);
                    return false;
                }
                if (tickCount % 10 == 0) {
                    ItemEntity best = null;
                    boolean full = false;
                    for (ItemEntity it : sl.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(REACH), it -> it.isAlive() && it.tickCount > 5 && want.test(it.getItem()) && (!selfStarted || it.getOwner() == null))) {
                        if (!roomFor(p, it.getItem())) {                          // nowhere to put it: it stops (once they make room, ask again)
                            full = true;
                            continue;
                        }
                        if (best == null || it.distanceToSqr(p) < best.distanceToSqr(p)) best = it;
                    }
                    if (best == null && full) {
                        task = Task.NONE;
                        gatherUntil = 0;
                        tell("Your inventory's full. I'll stop picking up.", true);
                        return false;
                    }
                    if (best != null) {
                        stops.clear();
                        stops.add(new Stop(null, best.getUUID(), want, -1, true));
                        cur = null;
                        task = Task.ERRAND;
                        taskTicks = 0;
                        searching = 0;
                        return true;
                    }
                }
                searching++;
                return false;
            }
            case DIVE -> {
                if (flyTo(p.position().add(0, p.getBbHeight() * 0.55, 0), 0.3, diveSpeed) || taskTicks > 30) {
                    task = Task.INSIDE;
                    taskTicks = 0;
                    entityData.set(INSIDE, true);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.8F, 1.9F);
                }
            }
            case INSIDE -> {
                setPos(p.position().add(0, p.getBbHeight() * 0.55, 0));
                faceOwner(p);
                if (taskTicks >= insideTicks) {
                    entityData.set(INSIDE, false);
                    task = Task.NONE;
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 1.7F);
                    if (onExit != null) onExit.run();
                    onExit = null;
                    return false;
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Sets off to put its player's things away: to them, takes what goes into their chests, carries it to each chest, opens it, puts it in, closes it, and goes back. */
    public void stash() {
        stash(null);
    }

    /** What a put-away trip carries when it is not the usual "everything that has a place" ({@link WispStash#putBack}): worked out when it reaches them. */
    private java.util.function.Supplier<WispStash.Plan> preset;

    /** A stash trip carrying only what {@code plan} picks (null: the usual stash). */
    public void stash(java.util.function.Supplier<WispStash.Plan> plan) {
        halt();
        preset = plan;
        deposits.clear();
        stashTypes.clear();
        stashStarted = false;
        moves.clear();
        task = Task.STASH;
        sStage = 0;
        sWait = 0;
        taskTicks = 0;
        brief = false;
        stay(20 * 90);
    }

    // ---------------------------------------------------------------- tricks and the camera

    public static final java.util.List<String> TRICKS = java.util.List.of("flip", "spin", "dance", "sing", "wave", "bow", "fireworks", "jig", "waltz", "disco", "breakdance", "figure8", "hop", "zoom", "juggle", "highfive");
    /** The dances "dance" picks from. */
    public static final java.util.List<String> DANCES = java.util.List.of("dance", "jig", "waltz", "disco", "breakdance");

    /** Does a trick in front of its player: flies out to a spot ahead of them, then performs it (a flip, a spin, a dance, a song, a wave, a bow, fireworks). */
    public void trick(String name) {
        halt();
        task = Task.TRICK;
        trickName = name;
        trickT = 0;
        taskTicks = 0;
        brief = false;
        stay(20 * 12);
    }

    private static final int[] SONG = {0, 4, 7, 12, 7, 4, 9, 7, 5, 4, 2, 0};

    private boolean trickStep(ServerLevel sl, Player p) {
        trickT++;
        if (trickT == 1) {
            Vec3 look = p.getLookAngle(), fwd = new Vec3(look.x, 0, look.z);
            fwd = fwd.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : fwd.normalize();
            trickFwd = fwd;
            trickAt = p.getEyePosition().add(fwd.scale(2.4)).add(0, -0.2, 0);
        }
        if (trickT < 14) {                                                                         // out to its spot first
            flyTo(trickAt, 0.25, 0.4);
            return true;
        }
        int t = trickT - 14;
        Vec3 right = new Vec3(-trickFwd.z, 0, trickFwd.x), up = new Vec3(0, 1, 0), pos = trickAt, center = p.position().add(0, 1.4, 0);
        int dur;
        switch (trickName) {
            case "flip" -> {
                dur = 56;
                if (t == 0 || t == 28) emote(FLIP);
                double a = Math.PI * 4 * t / dur;                                                     // two loops
                pos = trickAt.add(up.scale(1.0 - Math.cos(a))).add(trickFwd.scale(Math.sin(a) * 1.0));
                if (t % 4 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, getX(), getY(), getZ(), 1, 0.05, 0.05, 0.05, 0.0);
            }
            case "spin" -> {
                dur = 60;
                if (t == 0 || t == 30) emote(SPIN);
                double a = Math.PI * 4 * t / dur;                                                     // twice round them
                pos = center.add(Math.cos(a) * 1.8, 0.2 * Math.sin(a * 3), Math.sin(a) * 1.8);
                if (t % 3 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 1, 0.05, 0.05, 0.05, 0.0);
            }
            case "dance" -> {
                dur = 90;
                if (t % 30 == 0) emote(BOUNCE);
                pos = trickAt.add(right.scale(Math.sin(t * 0.2) * 1.3)).add(trickFwd.scale(Math.sin(t * 0.4) * 0.6)).add(up.scale(Math.sin(t * 0.55) * 0.3));
                if (t % 5 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, getX(), getY() + 0.5, getZ(), 1, 0.3, 0.2, 0.3, 1.0);
                if (t % 10 == 0) level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 0.5F, 0.8F + 0.1F * ((t / 10) % 4));
            }
            case "sing" -> {
                dur = 12 * 9;
                pos = trickAt.add(up.scale(Math.sin(t * 0.12) * 0.25));
                if (t % 9 == 0) {
                    int note = SONG[(t / 9) % SONG.length];
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.7F, (float) Math.pow(2.0, (note - 6) / 12.0));
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, getX(), getY() + 0.6, getZ(), 1, 0.2, 0.1, 0.2, note / 24.0);
                }
            }
            case "wave" -> {
                dur = 44;
                pos = trickAt.add(right.scale(Math.sin(t * 0.4) * 0.9));
                if (t % 6 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.3, getZ(), 2, 0.2, 0.2, 0.2, 0.0);
            }
            case "bow" -> {
                dur = 36;
                if (t == 4) emote(NOD);
                pos = trickAt.add(up.scale(-0.7 * Math.sin(Math.PI * t / dur)));
            }
            case "jig" -> {                                                                          // quick side-hops, a bounce on every beat
                dur = 80;
                double side = (t / 10) % 2 == 0 ? -0.6 : 0.6, k = (t % 10) / 10.0;
                pos = trickAt.add(right.scale(side * Math.sin(Math.PI * k))).add(up.scale(Math.abs(Math.sin(Math.PI * k)) * 0.45));
                if (t % 10 == 0) {
                    emote(HOP);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BANJO.value(), SoundSource.NEUTRAL, 0.5F, 0.9F + 0.15F * ((t / 10) % 3));
                }
            }
            case "waltz" -> {                                                                        // slow circles, turning as it goes: one-two-three
                dur = 120;
                double a = Math.PI * 2 * t / 60;
                pos = trickAt.add(right.scale(Math.cos(a) * 0.8)).add(trickFwd.scale(Math.sin(a) * 0.5)).add(up.scale(Math.sin(a * 3) * 0.12));
                if (t % 20 == 0) emote(SPIN);
                if (t % 20 == 0) level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.NEUTRAL, 0.5F, new float[]{0.8F, 1.0F, 1.2F}[(t / 20) % 3]);
            }
            case "disco" -> {                                                                        // every colour at once
                dur = 90;
                pos = trickAt.add(right.scale(Math.sin(t * 0.3) * 0.5)).add(up.scale(Math.abs(Math.sin(t * 0.3)) * 0.3));
                if (t % 2 == 0) {
                    float hue = (t % 30) / 30F;
                    int rgb = java.awt.Color.HSBtoRGB(hue, 0.9F, 1F);
                    sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F), 1.2F),
                            getX(), getY() + 0.3, getZ(), 3, 0.5, 0.4, 0.5, 0.0);
                }
                if (t % 15 == 0) emote(TWIRL);
                if (t % 8 == 0) level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.NEUTRAL, 0.5F, 1.0F);
            }
            case "breakdance" -> {                                                                   // spins, a flip, more spins
                dur = 80;
                pos = trickAt.add(up.scale(-0.3 + 0.2 * Math.sin(t * 0.25)));
                if (t == 0 || t == 50) emote(TWIRL);
                if (t == 25) emote(FLIP);
                if (t % 6 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, getX(), getY() - 0.2, getZ(), 1, 0.2, 0.0, 0.2, 0.01);
            }
            case "figure8" -> {
                dur = 80;
                double a = Math.PI * 2 * t / dur;
                pos = trickAt.add(right.scale(Math.sin(a) * 1.2)).add(trickFwd.scale(Math.sin(a * 2) * 0.5));
                if (t % 3 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, getX(), getY(), getZ(), 1, 0.02, 0.02, 0.02, 0.0);
            }
            case "hop" -> {
                dur = 60;
                pos = trickAt.add(up.scale(Math.abs(Math.sin(Math.PI * t / 15)) * 0.8));
                if (t % 15 == 0) emote(HOP);
            }
            case "zoom" -> {                                                                         // a lap round them, fast, and back
                dur = 40;
                double a = Math.PI * 2 * t / dur;
                pos = center.add(Math.cos(a) * 3.0, 0.4 * Math.sin(a * 2), Math.sin(a) * 3.0);
                if (t % 2 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            }
            case "juggle" -> {                                                                       // three little lights, up and over
                dur = 90;
                pos = trickAt.add(up.scale(Math.sin(t * 0.2) * 0.08));
                for (int b = 0; b < 3; b++) {
                    double ph = (t * 0.12 + b * Math.PI * 2 / 3) % (Math.PI * 2);
                    Vec3 ball = trickAt.add(right.scale(Math.cos(ph) * 0.45)).add(up.scale(0.4 + Math.abs(Math.sin(ph)) * 0.9));
                    if (t % 2 == 0) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, ball.x, ball.y, ball.z, 1, 0, 0, 0, 0);
                }
            }
            case "highfive" -> {                                                                     // to their hand, a tap, back
                dur = 40;
                Vec3 hand = p.getEyePosition().add(trickFwd.scale(0.8)).add(right.scale(-0.4)).add(0, -0.1, 0);
                double k = t < 16 ? t / 16.0 : t < 24 ? 1.0 : 1.0 - (t - 24) / 16.0;
                pos = trickAt.add(hand.subtract(trickAt).scale(k));
                if (t == 16) {
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, hand.x, hand.y, hand.z, 12, 0.15, 0.15, 0.15, 0.2);
                    level().playSound(null, hand.x, hand.y, hand.z, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.NEUTRAL, 0.9F, 1.4F);
                    emote(WIGGLE);
                }
            }
            default -> {                                                                             // fireworks
                dur = 70;
                pos = trickAt.add(up.scale(0.5 + 0.15 * Math.sin(t * 0.2)));
                if (t == 6 || t == 26 || t == 46) {
                    Vec3 b = trickAt.add(up.scale(2.2 + (t == 26 ? 0.6 : 0.0))).add(right.scale(t == 6 ? -0.9 : t == 46 ? 0.9 : 0.0));
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FIREWORK, b.x, b.y, b.z, 40, 0.5, 0.5, 0.5, 0.12);
                    level().playSound(null, b.x, b.y, b.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 0.8F, 1.1F);
                }
            }
        }
        setDeltaMovement(pos.subtract(position()));
        setPos(pos);
        float face = (float) (Math.toDegrees(Math.atan2(p.getZ() - getZ(), p.getX() - getX())) - 90.0);      // it performs for them: it keeps its face on them
        setYRot(face);
        yRotO = face;
        yBodyRot = yBodyRotO = yHeadRot = yHeadRotO = face;
        if (t >= dur) {
            task = Task.NONE;
            tell(TRICK_DONE[random.nextInt(TRICK_DONE.length)], true);
            return false;
        }
        return true;
    }

    private static final String[] TRICK_DONE = {"Ta-da.", "Thank you, thank you.", "I've been practicing.", "That's all I've got. For now.", "Tip jar's on the left. I don't have a jar."};

    /** Counts down, tells its player's game to take a picture, and goes back. */
    public void photo() {
        halt();
        task = Task.PHOTO;
        sStage = 0;
        sWait = 0;
        taskTicks = 0;
        brief = false;
        stay(20 * 14);
    }

    private boolean photoStep(ServerLevel sl, Player p) {
        Vec3 look = p.getLookAngle(), fwd = new Vec3(look.x, 0, look.z);
        fwd = fwd.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : fwd.normalize();
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x), spot = p.position().add(fwd.scale(1.0)).add(right.scale(0.95)).add(0, 1.55, 0);
        switch (sStage) {
            case 0 -> {                                                                            // to its spot beside them
                if (flyTo(spot, 0.15, 0.4) || taskTicks > 20 * 6) {
                    sStage = 1;
                    sWait = 0;
                }
            }
            case 1 -> {                                                                            // 3, 2, 1
                setDeltaMovement(spot.subtract(position()).scale(0.3));
                setPos(position().add(spot.subtract(position()).scale(0.3)));
                if (sWait % 20 == 0 && sWait < 60) {
                    speak(sWait == 0 ? "Hold still. 3" : sWait == 20 ? "2" : "1");
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.NEUTRAL, 0.7F, 1.2F);
                }
                if (++sWait >= 66) {
                    if (p instanceof net.minecraft.server.level.ServerPlayer sp) com.groid.cinematics.core.net.CineNetwork.send(sp, new com.groid.cinematics.core.net.CineNetwork.WispPhoto());
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FLASH, getX(), getY() + 0.3, getZ(), 1, 0, 0, 0, 0);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.8F);
                    sStage = 2;
                    sWait = 0;
                }
            }
            default -> {                                                                           // hold the pose until the shot is taken
                setPos(position().add(spot.subtract(position()).scale(0.3)));
                if (++sWait >= 24) {
                    task = Task.NONE;
                    tell("Got it. It's in your screenshots folder.", true);
                    return false;
                }
            }
        }
        return true;
    }

    /** Leads its player to a place: flies ahead at a pace they can follow, waits when they fall behind, and at the end (opening {@code chest} if there is one) says {@code arrive}. */
    public void guide(Vec3 to, BlockPos chest, String arrive) {
        halt();
        gTo = to;
        gChest = chest;
        gLine = arrive;
        gStage = 0;
        gWait = 0;
        gLost = 0;
        task = Task.GUIDE;
        taskTicks = 0;
        brief = false;
        stay(20 * 60 * 6);
    }

    private boolean guideStep(ServerLevel sl, Player p) {
        if (taskTicks > 20 * 60 * 6) {
            closeLid(sl);
            task = Task.NONE;
            return false;
        }
        switch (gStage) {
            case 0 -> {
                double away = distanceTo(p);
                if (away > 22) {                                                            // they are not keeping up: it waits, bobbing, and gives up after a while
                    setPos(getX(), getY() + Math.sin(tickCount * 0.2) * 0.01, getZ());
                    faceOwner(p);
                    if (++gLost > 20 * 40) {
                        task = Task.NONE;
                        tell("I've lost you. Ask me again when you're ready.", true);
                        return false;
                    }
                } else {
                    gLost = 0;
                    if (flyTo(gTo, 1.4, away > 10 ? 0.07 : 0.2)) {
                        gStage = 1;
                        gWait = gChest != null ? 18 : 6;
                        if (gChest != null) {
                            WispStash.lid(sl, gChest, true);
                            lidOpen = gChest;
                        }
                    }
                }
            }
            case 1 -> {
                faceOwner(p);
                if (--gWait <= 0) {
                    tell(gLine, true);
                    gStage = 2;
                    gWait = gChest != null ? 100 : 40;
                }
            }
            default -> {
                faceOwner(p);
                if (--gWait <= 0) {
                    closeLid(sl);
                    task = Task.NONE;
                    return false;
                }
            }
        }
        return true;
    }

    private UUID mPartner;
    private int mUntil;

    /** Floats over to meet another player's wisp halfway between their players, and circles it, face to face, for {@code ticks} (it talks meanwhile): the two of them, side by side in the air. */
    public void meet(Wisp other, int ticks) {
        halt();
        mPartner = other.getUUID();
        mUntil = tickCount + ticks;
        task = Task.MEET;
        taskTicks = 0;
        stay(ticks + 40);
    }

    private boolean meetStep(ServerLevel sl, Player p) {
        Wisp o = mPartner != null && sl.getEntity(mPartner) instanceof Wisp w2 ? w2 : null;
        Player po = o == null || o.owner == null ? null : sl.getPlayerByUUID(o.owner);
        if (o == null || po == null || !o.isAlive() || o.leaving() || tickCount >= mUntil || p.distanceTo(po) > 40) {
            task = Task.NONE;
            return false;
        }
        Vec3 mid = spot(p, 0).add(spot(po, 0)).scale(0.5).add(0, 0.15, 0);
        double ang = tickCount * 0.06 + (getUUID().compareTo(o.getUUID()) < 0 ? 0 : Math.PI);
        Vec3 goal = mid.add(Math.cos(ang) * 1.1, Math.sin(tickCount * 0.11) * 0.18, Math.sin(ang) * 1.1);
        if (position().distanceTo(goal) > 2.5) flyTo(goal, 0.3, 0.2);
        else {
            Vec3 next = position().add(goal.subtract(position()).scale(0.25));
            setDeltaMovement(next.subtract(position()));
            setPos(next);
        }
        double dx = o.getX() - getX(), dz = o.getZ() - getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        return true;
    }

    private void closeLid(ServerLevel sl) {
        if (lidOpen != null) WispStash.lid(sl, lidOpen, false);
        lidOpen = null;
    }

    /** What it is carrying is shown beside it (one item of the first stack): the icon follows the haul. */
    private void syncCarry() {
        if (tickCount < showUntil && haul.isEmpty()) return;                    // holding up a gift a moment longer
        ItemStack show = ItemStack.EMPTY;
        for (ItemStack st : haul) if (!st.isEmpty()) {
            show = st;
            break;
        }
        ItemStack cur = entityData.get(CARRY);
        if (show.isEmpty() ? cur.isEmpty() : ItemStack.isSameItemSameTags(cur, show)) return;
        ItemStack c = show.copy();
        c.setCount(1);
        entityData.set(CARRY, c);
    }

    private int showUntil;

    /** Holds this up over its head for a moment, so everyone sees what it was given or took (a gift, a junk item). */
    public void show(ItemStack st, int ticks) {
        if (st.isEmpty()) return;
        ItemStack c = st.copy();
        c.setCount(1);
        entityData.set(CARRY, c);
        showUntil = tickCount + ticks;
    }

    /** The item it is carrying, for its icon (empty if none). */
    public ItemStack carried() {
        return entityData.get(CARRY);
    }

    /** Gives everything it carries back into its player's pack (what does not fit is dropped at their feet: never lost). */
    private void giveBack(Player p) {
        for (ItemStack st : haul) {
            if (st.isEmpty()) continue;
            if (!p.getInventory().add(st) && !st.isEmpty()) {
                ItemEntity e = new ItemEntity(level(), p.getX(), p.getY() + 0.6, p.getZ(), st);
                e.setPickUpDelay(0);
                level().addFreshEntity(e);
            }
        }
        haul.clear();
    }

    // ------------------------------------------------------------------ a gift from its player to another
    // 0: floats before the giver with the gift over its head and says what it is doing; 1: vanishes; 2: blinks in before the receiver, hands it over, says
    // who it is from and waits a moment to be thanked; 3: vanishes; 4 (hop): blinks in beside the giver again and reports.

    private UUID dTo;
    private String dFrom = "", dWhat = "", dMsg;
    private ItemStack dIcon = ItemStack.EMPTY;
    private int dStage, dWait;
    private boolean dHop, dReplied, dThanked, dFull;

    /** Carries {@code items} (already taken from its player) to {@code to} and hands them over, saying who they are from ({@link WispGive}). */
    public void deliver(Player to, java.util.List<ItemStack> items, String fromName, String what) {
        haul.clear();
        haul.addAll(items);
        dIcon = ItemStack.EMPTY;
        for (ItemStack st : items) if (!st.isEmpty()) {
            dIcon = st.copy();
            dIcon.setCount(1);
            break;
        }
        dTo = to.getUUID();
        dFrom = fromName;
        dWhat = what;
        dStage = 0;
        dWait = 0;
        dHop = dReplied = dThanked = dFull = false;
        dMsg = null;
        task = Task.DELIVER;
        taskTicks = 0;
        stay(20 * 120);
    }

    /** Carries just a spoken message to {@code to}: no item, it blinks in and says it ({@link WispGive#relay}). */
    public void relay(Player to, String fromName, String msg) {
        deliver(to, java.util.List.of(), fromName, msg);
        dMsg = msg;
    }

    /** In front of {@code x}, well below their eyes and a few blocks out, so its bubble and the gift over its head stay on screen. */
    private static Vec3 before(Player x) {
        return x.getEyePosition().add(Vec3.directionFromRotation(0, x.getYRot()).scale(2.4)).add(0, -0.85, 0);
    }

    private void vanish(ServerLevel sl) {
        lines.clear();
        say = 0;
        gap = 0;
        entityData.set(SAY, "");
        entityData.set(LEAVING, LEAVE);
        dHop = true;
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.2, getZ(), 14, 0.25, 0.25, 0.25, 0.06);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.NEUTRAL, 0.8F, 1.7F);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.6F, 1.9F);
    }

    private void blinkIn(ServerLevel sl, boolean warm) {
        entityData.set(APPEAR, APPEAR_T);
        sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.2, getZ(), 18, 0.3, 0.3, 0.3, 0.05);
        if (warm) sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.6, getZ(), 4, 0.3, 0.2, 0.3, 0.02);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 0.9F, warm ? 1.5F : 1.1F);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, warm ? 1.9F : 1.2F);
    }

    /** The vanish is over: it is at the receiver's side (and hands it over), or back at the giver's. */
    private void hop(ServerLevel sl, Player p) {
        Player to = dTo == null ? null : sl.getPlayerByUUID(dTo);
        if (dStage == 1) {
            if (to == null || !to.isAlive() || to.level() != level()) {              // they left while it was on its way: the gift goes back to the giver
                if (p != null) giveBack(p);
                else discard();
                dStage = 3;
                dHop = true;
                entityData.set(LEAVING, 1);
                return;
            }
            setPos(before(to));
            faceOwner(to);
            for (ItemStack st : haul) {
                if (st.isEmpty()) continue;
                if (!to.getInventory().add(st) && !st.isEmpty()) {
                    dFull = true;
                    ItemEntity e = new ItemEntity(level(), to.getX(), to.getY() + 0.6, to.getZ(), st);
                    e.setPickUpDelay(0);
                    level().addFreshEntity(e);
                }
            }
            haul.clear();
            show(dIcon, 40);
            boolean warm = to instanceof net.minecraft.server.level.ServerPlayer t && WispLines.temper(t) > 0;
            blinkIn(sl, warm);
            emote(warm ? TWIRL : HOP);
            String line = dMsg == null && to instanceof net.minecraft.server.level.ServerPlayer t ? WispLines.say(t, "give_arrive", "from", dFrom, "to", to.getGameProfile().getName(), "item", dWhat) : null;
            if (dMsg != null) line = dMsg;
            else if (line == null) line = dFrom + " is giving you " + dWhat + "!";
            speak(line);
            to.displayClientMessage(net.minecraft.network.chat.Component.literal(dMsg != null ? dFrom + " says: " + line : dFrom + "'s Wisp: " + line).withStyle(net.minecraft.ChatFormatting.AQUA), false);
            dStage = 2;
            dWait = 0;
            return;
        }
        if (p == null || !p.isAlive() || p.level() != level()) {
            discard();
            return;
        }
        setPos(Wisp.spot(p, 0));
        faceOwner(p);
        showUntil = 0;
        blinkIn(sl, true);
        task = Task.NONE;
        if (p instanceof net.minecraft.server.level.ServerPlayer sp) {
            String done = dMsg != null ? "Told " + (to == null ? "them" : to.getGameProfile().getName()) + "." : WispLines.say(sp, dFull ? "give_full" : dThanked ? "give_thanked" : "give_done", "to", dTo == null || to == null ? "them" : to.getGameProfile().getName(), "item", dWhat);
            if (done != null && dFull) tell(done, true);                                    // back quietly; only a full pack is worth a word
        }
    }

    /** Is it standing before {@code who}, waiting to be thanked for a gift? */
    boolean awaitsThanks(Player who) {
        return task == Task.DELIVER && dStage == 2 && who.getUUID().equals(dTo);
    }

    /** The receiver says something to it before it leaves: thanks, a hello, a snub, or just words. False if that was not for it. */
    boolean replyTo(net.minecraft.server.level.ServerPlayer who, String msg) {
        if (!awaitsThanks(who)) return false;
        WispTalk.Intent in = WispTalk.parse(msg).intent();
        String id = switch (in) {
            case THANKS -> "give_welcome";
            case INSULT -> "give_rude";
            case HELLO -> "give_hi";
            case LAUGH, ACK, YES, HOWRU, GOODBYE, SORRY -> "give_chat";
            default -> WispTalk.addressed(msg) ? "give_chat" : null;
        };
        if (id == null) return false;
        String line = WispLines.say(who, id, "from", dFrom, "to", who.getGameProfile().getName(), "item", dWhat);
        if (line == null) return false;
        if (in == WispTalk.Intent.THANKS) {
            dThanked = true;
            WispFeelings.kindness(who, 1, who.serverLevel().getGameTime());
            emote(WIGGLE);
        } else emote(in == WispTalk.Intent.INSULT ? DROOP : NOD);
        dReplied = true;
        dWait = 0;
        tell(line, true);
        return true;
    }

    /** One tick of a delivery; false when it is over. */
    private boolean deliverStep(ServerLevel sl, Player p) {
        Player to = sl.getPlayerByUUID(dTo);
        if (taskTicks > 20 * 90) {                                                          // stuck: whatever it still holds goes back to the giver
            giveBack(p);
            task = Task.NONE;
            return false;
        }
        if (dStage == 0) {
            if (to == null || !to.isAlive() || to.level() != level()) {                      // gone, dead or elsewhere before it set out
                giveBack(p);
                task = Task.NONE;
                if (p instanceof net.minecraft.server.level.ServerPlayer sp) tell(WispLines.say(sp, "give_far", "to", to == null ? "them" : to.getGameProfile().getName(), "item", dWhat), true);
                return false;
            }
            flyTo(before(p), 0.1, 0.35);
            faceOwner(p);
            if (taskTicks % 20 == 0) show(dIcon, 30);
            if (taskTicks >= 14 || taskTicks > 20 * 12) {
                dStage = 1;
                vanish(sl);
            }
            return true;
        }
        if (dStage != 2) return true;
        if (to == null || !to.isAlive() || to.level() != level()) {                          // they are gone: it goes home
            dStage = 3;
            vanish(sl);
            return true;
        }
        flyTo(before(to), 0.1, 0.3);
        faceOwner(to);
        if (taskTicks % 20 == 0) show(dIcon, 30);
        if (say > 0 || !lines.isEmpty() || gap > 0) {
            dWait = 0;
            return true;
        }
        dWait++;
        if (dWait >= (dReplied ? 28 : 26)) {
            dStage = 3;
            vanish(sl);
        }
        return true;
    }

    /** One tick of the stash trip; false when it is over. */
    private boolean stashStep(ServerLevel sl, Player p) {
        if (!(p instanceof net.minecraft.server.level.ServerPlayer sp)) return false;
        if (taskTicks > 20 * 75 || distanceTo(p) > 96) return abortStash(sl, sp, "That was taking too long. I've given everything back.");
        switch (sStage) {
            case 0 -> {                                                                    // to the player
                if (flyTo(p.position().add(0, 1.0, 0), 1.6, STASH_SPEED) || taskTicks > 20 * 20) sStage = 1;
            }
            case 1 -> {                                                                    // take one kind of item, the next in the pack, and nothing else
                String why = WispStash.check(sl, sp);
                WispStash.Plan plan = null;
                if (why == null && preset != null) {                                   // a put-back: only these things, in one go
                    WispStash.Plan pre = preset.get();
                    preset = null;
                    stashStarted = true;
                    if (pre.deposits().isEmpty()) why = pre.why();
                    else plan = pre;
                }
                if (why == null && !stashStarted) {
                    stashStarted = true;
                    stashTypes.addAll(WispStash.types(sl, sp));
                    if (stashTypes.isEmpty()) why = WispStash.NOTHING;
                }
                while (why == null && plan == null && !stashTypes.isEmpty()) {
                    WispStash.Plan next = WispStash.plan(sl, sp, stashTypes.pollFirst());
                    if (!next.deposits().isEmpty()) plan = next;                           // nothing fitted this kind any more: on to the next
                }
                if (why != null || plan == null && moves.isEmpty()) {
                    task = Task.NONE;
                    stashTypes.clear();
                    tell(why != null ? why : WispStash.NOTHING, true);
                    return false;
                }
                if (plan == null) {                                                        // that was the last kind
                    sStage = 5;
                    taskTicks = 0;
                    return true;
                }
                for (WispStash.Deposit d : plan.deposits()) haul.addAll(d.stacks());
                deposits.addAll(plan.deposits());
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.NEUTRAL, 0.8F, 1.4F);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 6, 0.3, 0.3, 0.3, 0.02);
                sStage = 2;
                taskTicks = 0;
            }
            case 2 -> {                                                                    // to the next chest
                WispStash.Deposit d = deposits.peekFirst();
                if (d == null) {
                    sStage = 6;                                                            // this kind is done: back to them for the next
                    taskTicks = 0;
                } else if (flyTo(Vec3.atCenterOf(d.pos()).add(0, 0.9, 0), 1.1, STASH_SPEED)) {
                    WispStash.lid(sl, d.pos(), true);
                    lidOpen = d.pos();
                    sStage = 3;
                    sWait = 12;
                } else if (taskTicks > 20 * 25) deposits.pollFirst();                      // could not get there: what was for it goes back to them
            }
            case 3 -> {                                                                    // the lid is up: put it in
                if (--sWait <= 0) {
                    WispStash.Deposit d = deposits.peekFirst();
                    if (d != null) WispStash.deposit(sl, sp, d, moves);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 0.8F, 1.5F);
                    sStage = 4;
                    sWait = 10;
                }
            }
            case 4 -> {                                                                    // and close it
                if (--sWait <= 0) {
                    closeLid(sl);
                    deposits.pollFirst();
                    sStage = 2;
                    taskTicks = 0;
                }
            }
            case 6 -> {                                                                    // back to them with what of this kind did not fit, then the next kind
                if (flyTo(p.position().add(0, 1.0, 0), 1.6, STASH_SPEED) || taskTicks > 20 * 20) {
                    giveBack(sp);
                    sStage = stashTypes.isEmpty() ? 5 : 1;
                    taskTicks = 0;
                }
            }
            default -> {                                                                   // all done: say what went where
                {
                    giveBack(sp);
                    WispStash.remember(sp, sl, moves);
                    String line = moves.isEmpty() ? "None of it would fit. Everything's back in your pack." : "Put away " + WispStash.summary(moves) + ". Say 'undo' within five minutes to take it back.";
                    moves.clear();
                    task = Task.NONE;
                    tell(line, true);
                    return false;
                }
            }
        }
        return true;
    }

    private boolean abortStash(ServerLevel sl, net.minecraft.server.level.ServerPlayer sp, String line) {
        closeLid(sl);
        WispStash.remember(sp, sl, moves);
        moves.clear();
        deposits.clear();
        stashTypes.clear();
        giveBack(sp);
        task = Task.NONE;
        tell(line, true);
        return false;
    }

    /** Moves toward {@code goal}; true once within {@code reach}. */
    private boolean flyTo(Vec3 goal, double reach) {
        return flyTo(goal, reach, FETCH_SPEED);
    }

    private boolean flyTo(Vec3 goal, double reach, double step) {
        Vec3 here = position(), d = goal.subtract(here);
        double len = d.length();
        if (len <= reach) return true;
        Vec3 next = here.add(d.scale(Math.min(1.0, step / len)));
        setDeltaMovement(next.subtract(here));
        setPos(next);
        return false;
    }

    /** A trip is over: on with the search if it is gathering, else done (and it says {@code line}, if any). */
    private boolean endTrip(String line) {
        cur = null;
        stops.clear();
        if (gathering() && gatherLeft > 0) {
            task = Task.SEARCH;
            searching = 0;
        } else {
            task = Task.NONE;
            gatherUntil = 0;
        }
        if (line != null) tell(line, true);
        return false;
    }

    private static final String[] DONE = {"Delivery.", "Here you go.", "Got 'em.", "Special delivery.", "There. All yours."};

    /** Takes what it came for off a dropped item (and, when sweeping, the matching items lying near it too, up to a full armful). */
    private void pick(ServerLevel sl, ItemEntity it, Stop s) {
        take(it, s.count());
        if (!s.sweep()) return;
        for (ItemEntity o : sl.getEntitiesOfClass(ItemEntity.class, it.getBoundingBox().inflate(3.5), o -> o != it && o.isAlive() && o.tickCount > 5 && s.want().test(o.getItem()) && (!selfStarted || o.getOwner() == null)))
            if (haul.size() < HAUL_MAX) take(o, -1);
    }

    private void take(ItemEntity it, int count) {
        ItemStack st = it.getItem();
        int n = count < 0 ? st.getCount() : Math.min(count, st.getCount());
        if (n <= 0) return;
        haul.add(st.split(n));
        if (st.isEmpty()) it.discard();
        else it.setItem(st);
    }

    private void drop(Player p) {
        for (ItemStack st : haul) {
            if (st.isEmpty()) continue;
            ItemEntity e = new ItemEntity(level(), p.getX(), p.getY() + 0.6, p.getZ(), st);
            e.setPickUpDelay(0);
            WispJunk.handed(e);                                                              // asked for: never kept from them as junk
            e.setDeltaMovement((random.nextDouble() - 0.5) * 0.1, 0.12, (random.nextDouble() - 0.5) * 0.1);
            level().addFreshEntity(e);
        }
        haul.clear();
    }

    /** It never takes what it was carrying with it. */
    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && !haul.isEmpty() && reason.shouldDestroy()) {
            for (ItemStack st : haul) if (!st.isEmpty()) level().addFreshEntity(new ItemEntity(level(), getX(), getY(), getZ(), st));
            haul.clear();
        }
        if (!level().isClientSide && reason == RemovalReason.KILLED && owner != null && !extra && !leaving()) Wisps.fell(this, owner);   // die() can be bypassed
        super.remove(reason);
    }

    private void startLeaving() {
        if (task == Task.STASH && level() instanceof ServerLevel sl) {                  // it never leaves with their things: they go back before it goes
            closeLid(sl);
            Player p = owner == null ? null : sl.getPlayerByUUID(owner);
            if (p != null) giveBack(p);
            deposits.clear();
            moves.clear();
        }
        entityData.set(LEAVING, LEAVE);
        entityData.set(INSIDE, false);
        task = Task.NONE;
        entityData.set(SAY, "");
        playSound(SoundEvents.ALLAY_ITEM_TAKEN, 0.7F, 1.6F);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.5F, 1.8F);
    }

    private void follow(ServerLevel sl, Player p) {
        Vec3 goal = spot(p, bobAt(tickCount));
        if (tickCount <= pop()) {
            // the light gathers where it will stand; it keeps to its player's side while they move
            setPos(position().add(goal.subtract(position()).scale(0.4)));
            if (tickCount == 1) level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 0.8F, 1.3F);
            if (tickCount == 9) level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.6F, 1.1F);
            if (tickCount == pop()) {
                int f = face();
                if (f < 0) {                                                                       // cold: it arrives because it has to, with a sigh of a sound and a droop
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.5F, 0.7F);
                    emote(DROOP);
                } else {
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.5F);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 2.0F);
                    if (f > 0) {                                                                   // fond: a happy little fanfare and a twirl
                        level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.7F, 1.6F);
                        level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 0.6F, 2.0F);
                        emote(random.nextBoolean() ? TWIRL : BOUNCE);
                    }
                }
            }
            faceOwner(p);
            return;
        }
        // far from its place (a task took it away, or they ran off): it flies back at a sensible speed instead of snapping to them, slowing as it nears, and only
        // appears beside them if they are really far away. Close to its place it is held in orbit: it keeps its side however they move.
        Vec3 here = position();
        double dist = here.distanceTo(goal);
        // a player going fast (elytra, a sprint-jump chain, a fast mount) moves the goal further each tick than it can keep to: it is held to their side for a wider reach, flies back
        // faster than they go, and is simply put beside them if they have outrun it altogether
        if (ownerPrevTick >= 0 && tickCount > ownerPrevTick) {
            double v = p.position().distanceTo(ownerPrev) / (tickCount - ownerPrevTick);
            ownerSpeed += (Math.min(v, 6.0) - ownerSpeed) * 0.4;
        }
        ownerPrev = p.position();
        ownerPrevTick = tickCount;
        double sp = ownerSpeed;
        if (dist > 80 || (sp > 0.8 && dist > 14 + sp * 10)) {
            setPos(goal);
            catching = false;
        } else if (catching || dist > 3.0 + sp * 5) {
            catching = dist > 0.6 + sp * 2;
            if (entityData.get(ORBIT).isPresent()) entityData.set(ORBIT, java.util.Optional.empty());
            double step = Math.min(dist, Math.max(0.12, Math.min(CATCH_MAX + sp * 1.6, dist * 0.1 + 0.15 + sp * 1.2)));
            Vec3 next = here.add(goal.subtract(here).scale(step / Math.max(dist, 1.0E-4)));
            setDeltaMovement(next.subtract(here));
            setPos(next);
            faceOwner(p);
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        setPos(goal);
        if (!p.getUUID().equals(entityData.get(ORBIT).orElse(null))) entityData.set(ORBIT, java.util.Optional.of(p.getUUID()));
        faceOwner(p);
    }

    private void faceOwner(Player p) {
        double dx = p.getX() - getX(), dz = p.getZ() - getZ();
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    private void talk(Player p) {
        if (tickCount < rise()) return;
        if (byeIn >= 0) {                                   // its farewell is up: it goes when the time is
            if (byeIn-- == 0) startLeaving();
            return;
        }
        if (say > 0) {
            if (--say == 0) {
                entityData.set(SAY, "");
                gap = 30;
                nextChat = tickCount + (chatty > 0 ? 20 * (14 + random.nextInt(10)) : 20 * (120 + random.nextInt(120)));
            }
            return;
        }
        if (gap > 0) {
            gap--;
            return;
        }
        if (!lines.isEmpty()) {
            speak(lines.pollFirst());
        } else if (bye) {
            startLeaving();
        } else if (tickCount >= lifeUntil) {
            bye = true;
            String g = Wisps.goodbye(this, p);
            if (g == null) startLeaving();
            else speak(g);
        } else if (tickCount >= nextChat && !brief && chatty > 0) {
            nextChat = tickCount + 20 * 90;
            if (p instanceof net.minecraft.server.level.ServerPlayer sp && WispBrain.paused(sp, WispBrain.CHATTER, sp.serverLevel().getGameTime())) return;
            if (chatty > 0) chatty--;
            speak(Wisps.idle(random, p));
        }
    }

    /** Puts a line in the bubble over its head (every player nearby sees it). */
    private void speak(String text) {
        spokeAt = tickCount;
        entityData.set(SAY, text);
        entityData.set(SAY_N, entityData.get(SAY_N) + 1);
        say = duration(text);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.NEUTRAL, 0.55F, 1.6F + random.nextFloat() * 0.3F);
    }

    // ---------------------------------------------------------------- client: bubble clock and light

    private int emoteSeen, emoteKind, emoteStart;

    /** Client: the body language playing now (0 none), and how long it has played. */
    public int emoteKind() {
        return emoteKind;
    }

    public float emoteAge(float partial) {
        return tickCount + partial - emoteStart;
    }

    private void clientTick() {
        int e = entityData.get(EMOTE);
        if (e != emoteSeen) {
            emoteSeen = e;
            emoteKind = e & 0xFF;
            emoteStart = tickCount;
        }
        sprintO = sprint;
        var orb = entityData.get(ORBIT);
        Player who = orb.isPresent() ? level().getPlayerByUUID(orb.get()) : null;
        sprint += ((who != null && who.isSprinting() ? 1F : 0F) - sprint) * 0.2F;
        int n = entityData.get(SAY_N);
        if (n != seenN) {
            seenN = n;
            bubble = 0;
        } else if (!said().isEmpty()) bubble++;
        fadeO = fade;
        fade = inside() ? Math.max(0F, fade - 0.12F) : Math.min(1F, fade + 0.12F);
        double x = getX(), y = getY() + 0.4, z = getZ();
        var rnd = random;
        // light, blue and sparing: no white sparks (they hid its words)
        if (tickCount < pop()) {
            // the summoning: a ring of soul-light opens on the ground, a helix of blue flame winds up and in, and it pops out of the point they meet at
            Player near = level().getNearestPlayer(this, 12);
            double ground = near != null ? near.getY() + 0.05 : y - 1.6;
            double t = tickCount / (double) pop();
            if (tickCount < 11 && tickCount % 2 == 0 && !rushed())
                for (int i = 0; i < 4; i++) {
                    double a = i * Math.PI / 2 + tickCount * 0.2, r = 0.25 + tickCount * 0.1;
                    level().addParticle(ParticleTypes.SOUL, x + Math.cos(a) * r, ground, z + Math.sin(a) * r, 0, 0.02, 0);
                }
            if (tickCount % 2 == 0) {
                double a = tickCount * 1.1, r = 1.25 * Math.pow(1 - t, 1.4) + 0.04, h = ground + (y - ground) * (0.15 + 0.85 * t * t);
                level().addParticle(flame(), x + Math.cos(a) * r, h, z + Math.sin(a) * r, 0, 0.01, 0);
            }
        } else if (tickCount == pop()) {
            int f = face();
            if (f > 0)                                                                             // fond: a burst of sparkles and hearts
                for (int i = 0; i < 10; i++) {
                    double a = i / 10.0 * Math.PI * 2, sp = 0.12 + rnd.nextDouble() * 0.06;
                    level().addParticle(i % 3 == 0 ? ParticleTypes.HEART : ParticleTypes.END_ROD, x, y, z, Math.cos(a) * sp, 0.04 + rnd.nextDouble() * 0.05, Math.sin(a) * sp);
                }
            for (int i = 0; i < (f < 0 ? 3 : 8); i++) {
                double a = i / 8.0 * Math.PI * 2, sp = 0.06 + rnd.nextDouble() * 0.05;
                level().addParticle(flame(), x, y, z, Math.cos(a) * sp, (rnd.nextDouble() - 0.4) * 0.05, Math.sin(a) * sp);
            }
        } else if (leaving()) {
            int left = entityData.get(LEAVING);
            if (left % 2 == 0) level().addParticle(flame(), x + Math.cos(left * 0.7) * 0.35, y + (LEAVE - left) * 0.11, z + Math.sin(left * 0.7) * 0.35, 0, 0.03, 0);
        } else if (inside()) {
            // glowing within its player: a little blue light now and then at their middle
            Player near = level().getNearestPlayer(this, 6);
            if (near != null && tickCount % 10 == 0)
                level().addParticle(flame(), near.getX() + (rnd.nextDouble() - 0.5) * 0.7, near.getY() + 0.3 + rnd.nextDouble() * 1.4, near.getZ() + (rnd.nextDouble() - 0.5) * 0.7, 0, 0.02, 0);
        } else {
            // wisps of itself drifting down from under its tail, as the Nether Expansion wisp sheds them; drawn where the body is drawn (beside its player)
            Vec3 o = orbitShift(1F);
            double bx = getX() + (o == null ? 0 : o.x), by = getY() + (o == null ? 0 : o.y), bz = getZ() + (o == null ? 0 : o.z);
            if (tickCount % 2 == 0)
                level().addParticle(trail(), bx + (rnd.nextDouble() - 0.5) * 0.25, by - 0.4 + rnd.nextDouble() * 0.1, bz + (rnd.nextDouble() - 0.5) * 0.25, (rnd.nextDouble() - 0.5) * 0.01, -0.02 - rnd.nextDouble() * 0.015, (rnd.nextDouble() - 0.5) * 0.01);
            if (tickCount % 5 == 0)
                level().addParticle(flame(), bx + (rnd.nextDouble() - 0.5) * 0.2, by - 0.5, bz + (rnd.nextDouble() - 0.5) * 0.2, 0, -0.025, 0);
        }
    }

    // ---------------------------------------------------------------- being clicked, being harmless

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer sp) click(sp);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** A player clicked it (sneak-click sends it away). It is not pickable, so the crosshair never lands on it (health-bar mods list what the crosshair is on): the client's own ray finds it and sends {@code WispClick}. */
    public void click(ServerPlayer sp) {
        if (level().isClientSide || leaving() || tickCount < rise()) return;
        if (sp.isShiftKeyDown()) Wisps.dismissed(this, sp);
        else Wisps.clicked(this, sp);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    /** It can be killed only by the void or a command; it comes back all the same, after a rest. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide && owner != null && !extra && !leaving()) Wisps.fell(this, owner);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    /** Nothing can hit it: not a sword (it is never the crosshair's target), not an arrow, not a blast, and so it is never "hit". */
    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean skipAttackInteraction(net.minecraft.world.entity.Entity attacker) {
        return true;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity e) {}

    @Override
    public boolean canBeLeashed(Player p) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    protected void registerGoals() {}

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }
}
