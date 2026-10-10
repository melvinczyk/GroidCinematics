package com.groid.cinematics.lore.helvar.wisp;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.UUID;

/**
 * The Wisp: a small light the ledger never wrote down, and means to stay that way. It is on the player's side and is their little helper
 * against Helvar. It is called up (out of a spiral of blue light) when something of his stirs near its player, says what it is in a speech bubble
 * over its head ({@link Wisps}), points out what matters (it marks the Standard-Bearer, the Binder, the Clerk), spots the player's way back to
 * their grave, spares a spark when they are nearly dead, and tells them how warm Helvar's attention is when clicked. Sneak-click and it leaves
 * them be. It cannot be hurt, hurts nothing and is nobody's target. It hovers ahead of its player and to the right, where they can see it.
 */
public final class Wisp extends PathfinderMob {
    /** The tick it pops into being (the light has gathered), and the tick it may begin to speak. */
    public static final int POP = 34, RISE = 46;
    /** Ticks of the farewell. */
    public static final int LEAVE = 26;
    private static final EntityDataAccessor<Integer> LEAVING = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> SAY = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SAY_N = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LISTEN = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);
    /** How long it keeps listening after its player last did something to it (ticks). */
    public static final int LISTEN_FOR = 20 * 25;

    private UUID owner;
    private long lifeUntil;                       // tickCount at which it takes its leave
    private int say;                              // ticks the line in its bubble has left (server)
    private int gap;                              // quiet ticks before the next line (server)
    private int nextChat;                         // tickCount of its next idle remark (server)
    private boolean bye;                          // it is on its way out once the last line is said
    private boolean brief;                        // it said its one thing and goes (its player sent it away): no ceremony, no staying
    private boolean engaged;                      // its player has clicked it or spoken to it this visit
    private int chatty;                           // idle remarks it still has in it this visit (a player who likes it gets a few)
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
        entityData.define(SAY, "");
        entityData.define(SAY_N, 0);
        entityData.define(LISTEN, false);
    }

    public void setOwner(Player p, int stayTicks) {
        owner = p.getUUID();
        lifeUntil = stayTicks + RISE;
        nextChat = RISE + 20 * 150;
    }

    public UUID owner() {
        return owner;
    }

    /** More time with its player (a warning, a click). A brief visit never gets more than a few seconds. */
    public void stay(int ticks) {
        if (brief) ticks = Math.min(ticks, 20 * 6);
        lifeUntil = Math.max(lifeUntil, tickCount + ticks);
        bye = false;
    }

    public void setBrief(boolean b) {
        brief = b;
    }

    public boolean brief() {
        return brief;
    }

    public boolean engaged() {
        return engaged;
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
        if (say > 1) say = 1;
        for (String l : said) if (lines.size() < 5) lines.addLast(l);
        listenUntil = tickCount + LISTEN_FOR;
        entityData.set(LISTEN, true);
        lifeUntil = Math.max(lifeUntil, tickCount + 20 * 40);
        bye = false;
    }

    public boolean leaving() {
        return entityData.get(LEAVING) > 0;
    }

    /** Where it hovers for {@code p}: ahead and to the right, at about eye height, where they can see it. */
    public static Vec3 spot(Player p, double bob) {
        Vec3 right = Vec3.directionFromRotation(0, p.getYRot() + 90), ahead = Vec3.directionFromRotation(0, p.getYRot());
        return p.position().add(right.scale(1.15)).add(ahead.scale(2.6)).add(0, p.getEyeHeight() - 0.2 + bob, 0);
    }

    // ---------------------------------------------------------------- the bubble (client reads these)

    public String said() {
        return entityData.get(SAY);
    }

    /** How long a line stays up: the same sum on the server (when to clear) and the client (when to fade). */
    public static int duration(String text) {
        return 40 + text.length() * 2;
    }

    /** Ticks the current line has been up, with the partial tick. */
    public float bubbleAge(float partial) {
        return bubble + partial;
    }

    /** 0..~1.15: how big it is drawn now: nothing until it pops, then up with a little overshoot; and back to nothing as it leaves. */
    public float size(float partial) {
        float t = Math.max(0F, Math.min(1F, (tickCount + partial - POP) / 14F));
        float up = t < 1F ? 1F + 2.7F * (float) Math.pow(t - 1F, 3) + 1.7F * (float) Math.pow(t - 1F, 2) : 1F;
        if (tickCount + partial < POP) up = 0F;
        float away = leaving() ? Math.max(0F, (entityData.get(LEAVING) - partial) / LEAVE) : 1F;
        return Math.max(0F, up * away);
    }

    /** Queues a line. {@code first}: ahead of what already waits. At most a few wait: it never builds up a backlog of talk. It stays until they are said. */
    public void tell(String text, boolean first) {
        if (first) lines.addFirst(text);
        else if (lines.size() < 5) lines.addLast(text);
        bye = false;
    }

    public boolean idleQuiet() {
        return say <= 0 && lines.isEmpty() && gap <= 0;
    }

    /** Sent away: it says one last thing and goes. */
    public void dismiss(String line) {
        lines.clear();
        lines.add(line);
        lifeUntil = 0;
        bye = true;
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
        if (listenUntil > 0 && tickCount >= listenUntil) {
            listenUntil = 0;
            entityData.set(LISTEN, false);
        }
        if (leaving()) {
            int left = entityData.get(LEAVING) - 1;
            entityData.set(LEAVING, left);
            if (left <= 0) discard();
            return;
        }
        if (p == null) return;
        follow(sl, p);
        talk(p);
    }

    private void startLeaving() {
        entityData.set(LEAVING, LEAVE);
        entityData.set(SAY, "");
        playSound(SoundEvents.ALLAY_ITEM_TAKEN, 0.7F, 1.6F);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.5F, 1.8F);
    }

    private void follow(ServerLevel sl, Player p) {
        Vec3 goal = spot(p, Math.sin(tickCount * 0.09) * 0.14 + Math.sin(tickCount * 0.23) * 0.04);
        if (tickCount < POP) {
            // the light gathers where it will stand; it keeps to its player's side while they move
            setPos(position().add(goal.subtract(position()).scale(0.25)));
            if (tickCount == 2) level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 0.8F, 1.3F);
            if (tickCount == 18) level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.6F, 1.1F);
            if (tickCount == POP) {
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.5F);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 2.0F);
            }
            faceOwner(p);
            return;
        }
        if (p.isShiftKeyDown() && distanceToSqr(p) < 4.2 * 4.2) {
            // sneaking holds it still, so it is easy to click (a sneak-click sends it away); it only moves again if they sneak off out of reach
            setDeltaMovement(Vec3.ZERO);
            faceOwner(p);
            return;
        }
        Vec3 here = position();
        if (here.distanceToSqr(goal) > 28 * 28) here = goal;
        Vec3 next = here.add(goal.subtract(here).scale(0.18));
        setDeltaMovement(next.subtract(position()));
        setPos(next);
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
        if (tickCount < RISE) return;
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
        } else if (tickCount >= nextChat && !brief) {
            nextChat = tickCount + 20 * 90;
            if (chatty > 0) chatty--;
            speak(Wisps.idle(random, p));
        }
    }

    /** Puts a line in the bubble over its head (every player nearby sees it). */
    private void speak(String text) {
        entityData.set(SAY, text);
        entityData.set(SAY_N, entityData.get(SAY_N) + 1);
        say = duration(text);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.NEUTRAL, 0.55F, 1.6F + random.nextFloat() * 0.3F);
    }

    // ---------------------------------------------------------------- client: bubble clock and light

    private void clientTick() {
        int n = entityData.get(SAY_N);
        if (n != seenN) {
            seenN = n;
            bubble = 0;
        } else if (!said().isEmpty()) bubble++;
        double x = getX(), y = getY() + 0.4, z = getZ();
        var rnd = random;
        if (tickCount < POP) {
            // the summoning: a ring of soul-light opens on the ground, two helixes of blue flame wind up and in, and it pops out of the point they meet at
            Player near = level().getNearestPlayer(this, 12);
            double ground = near != null ? near.getY() + 0.05 : y - 1.6;
            double t = tickCount / (double) POP;
            if (tickCount < 20 && tickCount % 2 == 0)
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3 + tickCount * 0.2, r = 0.25 + tickCount * 0.055;
                    level().addParticle(ParticleTypes.SOUL, x + Math.cos(a) * r, ground, z + Math.sin(a) * r, 0, 0.02, 0);
                }
            for (int k = 0; k < 2; k++) {
                double a = tickCount * 0.6 + k * Math.PI, r = 1.25 * Math.pow(1 - t, 1.4) + 0.04, h = ground + (y - ground) * (0.15 + 0.85 * t * t);
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(a) * r, h, z + Math.sin(a) * r, 0, 0.01, 0);
                if (tickCount % 5 == k) level().addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * r, h, z + Math.sin(a) * r, 0, 0.02, 0);
            }
        } else if (tickCount == POP) {
            for (int i = 0; i < 22; i++) {
                double a = i / 22.0 * Math.PI * 2, sp = 0.09 + rnd.nextDouble() * 0.09;
                level().addParticle(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME, x, y, z, Math.cos(a) * sp, (rnd.nextDouble() - 0.4) * 0.08, Math.sin(a) * sp);
            }
        } else if (leaving()) {
            int left = entityData.get(LEAVING);
            double a = left * 0.7;
            level().addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * 0.4, y + (LEAVE - left) * 0.05, z + Math.sin(a) * 0.4, 0, 0.04, 0);
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, x - Math.cos(a) * 0.4, y + (LEAVE - left) * 0.05, z - Math.sin(a) * 0.4, 0, 0.03, 0);
            if (left == 1)
                for (int i = 0; i < 14; i++)
                    level().addParticle(ParticleTypes.END_ROD, x, y + 0.6, z, (rnd.nextDouble() - 0.5) * 0.2, rnd.nextDouble() * 0.12, (rnd.nextDouble() - 0.5) * 0.2);
        } else {
            if (listening() && tickCount % 3 == 0) {
                // listening: a small ring of light turns over its head
                double a = tickCount * 0.35;
                level().addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * 0.32, y + 0.62, z + Math.sin(a) * 0.32, 0, 0, 0);
            }
            // a small trail, so it is easy to find with the eye
            if (tickCount % 6 == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + (rnd.nextDouble() - 0.5) * 0.3, y - 0.2, z + (rnd.nextDouble() - 0.5) * 0.3, 0, -0.01, 0);
            if (tickCount % 14 == 0) level().addParticle(ParticleTypes.END_ROD, x + (rnd.nextDouble() - 0.5) * 0.4, y + 0.1, z + (rnd.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
        }
    }

    // ---------------------------------------------------------------- being clicked, being harmless

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level().isClientSide && player instanceof ServerPlayer sp && !leaving() && tickCount >= RISE) {
            if (sp.isShiftKeyDown()) Wisps.dismissed(this, sp);
            else Wisps.clicked(this, sp);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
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
