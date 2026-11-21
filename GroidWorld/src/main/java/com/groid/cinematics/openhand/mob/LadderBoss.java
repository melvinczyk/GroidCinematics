package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.calling.Calling;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A body of the altar's ladder (docs/AGE_OF_THE_OPEN_HAND.md 9.2): what a rite between the Hierophant's and Paimon's strength calls. On top of every cult body's rules
 * ({@link OccultMob}) each one:
 * <ul>
 * <li>keeps the altar's rules as the Hierophant does: it takes a fraction of every blow while a seal stands ({@link Calling#wardFactor}), and the Calling keeps it on
 *     the altar's ground and mends it while the congregation prays;</li>
 * <li>is capped like the Apex bosses ({@code core/caps/CapBosses}), so players' scale decides nothing and the fight is in what they do;</li>
 * <li>strikes with its workings through armour ({@link #WORKING}, in {@code minecraft:bypasses_armor}); its plain blows are blows;</li>
 * <li>works fast, Paimon's way at a smaller scale: one {@link Working} at a time, each shown on the ground first, chosen among those ready, a short breath between;</li>
 * <li>at half its life it <b>awakens</b> (its own working, untouchable while it lasts): quicker on its feet, shorter wind-ups, shorter breaths, and workings of its own
 *     it only uses then;</li>
 * <li>has its own bar, and no experience of its own: the altar pays for its fall ({@code Calling.Rung}).</li>
 * </ul>
 */
public abstract class LadderBoss extends OccultMob {
    /** The cult's workings: damage armour does not stop (protection still counts). */
    public static final ResourceKey<DamageType> WORKING = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "cult_working"));
    private static final UUID AWAKE_SPEED = UUID.fromString("0f6b2b8e-4c51-4e7a-9a1d-6d2f3c8e5a41");
    private final ServerBossEvent bar;
    private final List<Working> workings = new ArrayList<>();
    @Nullable private Working current, last;
    private int at, gcdUntil = 40;
    @Nullable private String forced;
    /** Past half its life: see {@link #awakening()}. */
    protected boolean awakened;

    protected LadderBoss(EntityType<? extends Monster> type, Level level, String ident, @Nullable String riseAnim, int riseTicks, @Nullable String deathAnim, int deathTicks) {
        super(type, level, ident, riseAnim, riseTicks, deathAnim, deathTicks);
        bar = new ServerBossEvent(Component.translatable(type.getDescriptionId()), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        xpReward = 0;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
    }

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

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putBoolean("Awakened", awakened);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        awakened = t.getBoolean("Awakened");
        if (awakened) bar.setColor(BossEvent.BossBarColor.YELLOW);
        setNoGravity(false);                                                  // saved mid-leap: the working that held it up is not saved, so neither is that
        setInvisible(false);
    }

    // ------------------------------------------------------------------ the ward

    @Override
    protected float wardFactor(DamageSource source) {
        float f = Calling.wardFactor(this);
        if (f < 1F && level() instanceof ServerLevel sl) {
            sl.sendParticles(HandFx.GOLD, getX(), getY() + getBbHeight() * 0.5, getZ(), 10, 0.6, 0.9, 0.6, 0.02);
            if (tickCount % 6 == 0) sound(SoundEvents.ANVIL_LAND, 0.5F, 1.6F);
        }
        return Math.min(super.wardFactor(source), f);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return current != null && current.untouchable && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    // ------------------------------------------------------------------ the workings

    /**
     * One of its workings. {@link #tick} is called every tick from 0 until it returns true. Wind-ups are written through {@link #w} so they shorten once it is awake;
     * a working may change {@link #at} by returning false and keeping its own count.
     */
    protected abstract class Working {
        final String name;
        final int cooldown;
        final boolean late;
        /** Nothing hurts it while this runs (its awakening). */
        boolean untouchable;
        int readyAt;

        protected Working(String name, int cooldown, boolean late) {
            this.name = name;
            this.cooldown = cooldown;
            this.late = late;
        }

        /** May it be used now, against {@code t} at {@code d} blocks? */
        protected boolean can(LivingEntity t, double d) {
            return true;
        }

        /** How often it is picked among those that may be used. */
        protected int weight() {
            return 10;
        }

        protected abstract void start(ServerLevel level, LivingEntity t);

        /** True when it is done. */
        protected abstract boolean tick(ServerLevel level, LivingEntity t, int i);

        /** Cleared away, done or cut short: anything it left (gravity, sight) put back. */
        protected void end() {}
    }

    /** Registers a working (in the constructor, in no particular order). */
    protected final <W extends Working> W add(W w) {
        workings.add(w);
        return w;
    }

    /** Its awakening: played once at half its life, untouchable while it runs. */
    protected abstract Working awakening();

    /** A wind-up of {@code ticks}, shortened by a quarter once it is awake. */
    protected int w(int ticks) {
        return awakened ? Math.max(4, ticks * 3 / 4) : ticks;
    }

    /** The breath between two workings. */
    protected int breath() {
        return awakened ? 6 + random.nextInt(8) : 14 + random.nextInt(14);
    }

    /** Dev: its next working is this one, whatever it is doing ({@code /groid altar move}). */
    public boolean force(String name) {
        if (name.equals(awakening().name)) {
            forced = name;
            return true;
        }
        for (Working wk : workings) if (wk.name.equals(name)) {
            forced = name;
            gcdUntil = 0;
            return true;
        }
        return false;
    }

    public List<String> workingNames() {
        List<String> out = new ArrayList<>();
        for (Working wk : workings) out.add(wk.name);
        out.add(awakening().name);
        return out;
    }

    @Nullable
    public String workingNow() {
        return current == null ? null : current.name;
    }

    @Override
    protected final void work(ServerLevel level, LivingEntity t) {
        if (!awakened && (getHealth() <= getMaxHealth() * 0.5F || awakening().name.equals(forced))) {
            forced = null;
            if (current != null) stop();
            awakened = true;
            AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && speed.getModifier(AWAKE_SPEED) == null)
                speed.addPermanentModifier(new AttributeModifier(AWAKE_SPEED, "groid_ladder_awake", 0.3, AttributeModifier.Operation.MULTIPLY_BASE));
            bar.setColor(BossEvent.BossBarColor.YELLOW);
            begin(level, t, awakening());
            current.untouchable = true;
            return;
        }
        if (current != null) {
            getNavigation().stop();
            if (current.tick(level, t, at++)) stop();
            return;
        }
        if (tickCount < gcdUntil && forced == null) return;
        Working pick = pick(t);
        if (pick != null) begin(level, t, pick);
    }

    private void begin(ServerLevel level, LivingEntity t, Working wk) {
        current = wk;
        at = 0;
        getNavigation().stop();
        wk.start(level, t);
    }

    @Nullable
    private Working pick(LivingEntity t) {
        if (forced != null) {
            String f = forced;
            forced = null;
            for (Working wk : workings) if (wk.name.equals(f)) return wk;
        }
        double d = distanceTo(t);
        List<Working> ok = new ArrayList<>();
        int total = 0;
        for (Working wk : workings)
            if ((!wk.late || awakened) && tickCount >= wk.readyAt && wk != last && wk.can(t, d)) {
                ok.add(wk);
                total += wk.weight();
            }
        if (ok.isEmpty() && last != null && (!last.late || awakened) && tickCount >= last.readyAt && last.can(t, d)) return last;   // the only one that fits: twice is better than never
        if (ok.isEmpty()) return null;
        int r = random.nextInt(total);
        for (Working wk : ok) {
            r -= wk.weight();
            if (r < 0) return wk;
        }
        return ok.get(0);
    }

    private void stop() {
        Working wk = current;
        current = null;
        if (wk == null) return;
        wk.end();
        wk.untouchable = false;
        wk.readyAt = tickCount + (int) (wk.cooldown * (awakened ? 0.7 : 1.0));
        last = wk;
        gcdUntil = tickCount + breath();
        setInvisible(false);
        setNoGravity(false);
    }

    /** Its quarry gone in the middle of a working: the working ends. */
    @Override
    protected void idleWork(ServerLevel level) {
        if (current != null) stop();
    }

    /** No plain blows in the middle of a working. */
    @Override
    public boolean doHurtTarget(Entity target) {
        return current == null && super.doHurtTarget(target);
    }

    @Override
    protected void tickDeath() {
        if (isInvisible()) setInvisible(false);
        super.tickDeath();
    }

    // ------------------------------------------------------------------ what its workings use

    protected float dmg(double mult) {
        return (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * mult);
    }

    /** Players (never creative or spectator) within {@code r} of it, any height within 30. */
    protected List<Player> players(double r) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(r, 30, r), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    /** A working lands on every player within {@code r} of {@code c}: through armour, thrown up by {@code up}, set alight for {@code fire} seconds. */
    protected List<Player> strike(Vec3 c, double r, double mult, double up, int fire) {
        List<Player> hit = playersNear(c, r);
        for (Player p : hit) {
            p.hurt(working(), dmg(mult));
            if (up > 0) p.setDeltaMovement(p.getDeltaMovement().add(0, up, 0));
            p.hurtMarked = true;
            if (fire > 0) p.setSecondsOnFire(fire);
        }
        return hit;
    }

    /** A cut over a fan: every player within {@code r} of {@code c} and within {@code half} radians of {@code dir}. */
    protected List<Player> fanHit(Vec3 c, Vec3 dir, double r, double half, double mult) {
        List<Player> hit = new ArrayList<>();
        for (Player p : playersNear(c, r)) {
            Vec3 to = p.position().subtract(c).multiply(1, 0, 1);
            if (to.lengthSqr() > 0.25 && Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(dir)))) > half) continue;
            p.hurt(working(), dmg(mult));
            hit.add(p);
        }
        return hit;
    }

    /** A cut along the ground line from {@code a} to {@code b}, {@code width} either side. */
    protected List<Player> lineHit(Vec3 a, Vec3 b, double width, double mult) {
        List<Player> hit = new ArrayList<>();
        for (Player p : level().getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(a, b).inflate(width + 1, 3, width + 1),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && Occultore.onLine(p.position(), a, b, width))) {
            p.hurt(working(), dmg(mult));
            hit.add(p);
        }
        return hit;
    }

    /** Thrown along {@code dir} (flat) by {@code h} and up by {@code up}. */
    protected static void knock(Player p, Vec3 dir, double h, double up) {
        Vec3 d = dir.multiply(1, 0, 1);
        d = d.lengthSqr() < 1e-4 ? Vec3.ZERO : d.normalize();
        p.setDeltaMovement(d.x * h, up, d.z * h);
        p.hasImpulse = true;
        p.hurtMarked = true;
    }

    /** The flat direction from it to {@code to} (its own look if they stand on it). */
    protected Vec3 toward(Vec3 to) {
        Vec3 d = to.subtract(position()).multiply(1, 0, 1);
        if (d.lengthSqr() < 1e-4) d = getLookAngle().multiply(1, 0, 1);
        return d.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : d.normalize();
    }

    /** Where {@code t} will be in {@code ticks}, on the ground it stands on. */
    protected static Vec3 lead(LivingEntity t, double ticks) {
        Vec3 v = t.getDeltaMovement().multiply(1, 0, 1);
        return new Vec3(t.getX() + v.x * ticks, t.getY(), t.getZ() + v.z * ticks);
    }

    /** Turned to face {@code dir} at once. */
    protected void face(Vec3 dir) {
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
    }

    /** Stands at {@code to} if it fits there (a column of the cult's fire where it left and where it stands); false if it does not fit. */
    protected boolean blink(Vec3 to) {
        if (!(level() instanceof ServerLevel sl) || !sl.noCollision(this, getBoundingBox().move(to.subtract(position())))) return false;
        HandFx.column(sl, position(), 0.9, 3);
        teleportTo(to.x, to.y, to.z);
        HandFx.column(sl, to, 0.9, 3);
        return true;
    }

    /** Somewhere it fits beside {@code c}, {@code r} blocks off at angle {@code a} (tried round the circle), or {@code c} itself. */
    protected Vec3 beside(Vec3 c, double r, double a) {
        for (int k = 0; k < 8; k++) {
            double ang = a + k * Math.PI / 4;
            Vec3 to = c.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
            if (level().noCollision(this, getBoundingBox().move(to.subtract(position())))) return to;
        }
        return c;
    }

    /** Someone standing 3.5+ blocks above it within {@code r}, out of its reach (for its answer to the air), or null. */
    @Nullable
    protected Player above(double r) {
        for (Player p : players(r)) if (p.getY() - getY() > 3.5 && !p.onGround()) return p;
        return null;
    }

    /**
     * Its answer to the air (Paimon's Crown Breaker at its scale): whoever hangs 3.5+ blocks over it within 18 is shown a gold line, then it is beside them in the air
     * and strikes them back down, hard. Then it falls.
     */
    protected Working snatch(String name, String clip) {
        return new Working(name, 70, false) {
            Player prey;

            @Override
            protected boolean can(LivingEntity t, double d) {
                return above(18) != null;
            }

            @Override
            protected int weight() {
                return 40;
            }

            @Override
            protected void start(ServerLevel level, LivingEntity t) {
                prey = above(18);
                act(clip);
                sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.6F, 0.6F);
            }

            @Override
            protected boolean tick(ServerLevel level, LivingEntity t, int i) {
                if (prey == null || !prey.isAlive()) return true;
                int warn = w(8);
                if (i < warn) {
                    HandFx.line(level, position().add(0, getBbHeight() * 0.6, 0), prey.position().add(0, 1, 0), HandFx.GOLD);
                    face(toward(prey.position()));
                    return false;
                }
                if (i == warn) {
                    Vec3 to = prey.position().add(toward(prey.position()).scale(-1.6));
                    if (level.noCollision(LadderBoss.this, getBoundingBox().move(to.subtract(position())))) teleportTo(to.x, to.y, to.z);
                    HandFx.column(level, prey.position(), 1.2, 2);
                    prey.hurt(working(), dmg(1.3));
                    prey.setDeltaMovement(prey.getDeltaMovement().x * 0.2, -1.6, prey.getDeltaMovement().z * 0.2);
                    prey.hurtMarked = true;
                    sound(SoundEvents.ANVIL_LAND, 1.4F, 0.5F);
                }
                return i >= warn + 10;
            }
        };
    }
}
