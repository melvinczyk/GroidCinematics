package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.SoulBlows;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import com.groid.cinematics.lore.helvar.army.SoulRiders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * What the Soul Riders share (the mounted rider and the knight on foot). They are bosses, and fought like them:
 * <ul>
 * <li><b>The shroud.</b> Their cloak and plate turn most of what comes at them from the front ({@link #shroud}); from the flank or the
 * back it all lands. They turn faster than you do: you have to make them commit.</li>
 * <li><b>Poise.</b> Flank and back hits wear their poise down, front hits barely. Broken, they <b>stagger</b>: helpless for a while,
 * and open ({@link #openMult}x damage) for a while after.</li>
 * <li><b>The recovery.</b> After every big swing they are open for a moment: the opening you are meant to take.</li>
 * <li><b>The drink.</b> At range with a clear line they root and drink your soul: it hurts, pulls you in, takes hearts off your maximum
 * health ({@link SoulRiders#debt}) and heals them. It needs a line of sight and it can be broken: hide, run out of reach, or hurt them
 * hard enough ({@link #interruptAt} damage) and they stagger.</li>
 * <li><b>The hunt.</b> They do not lose you. Out of reach or out of sight, they ride the souls to you ({@link #wraithStep}).</li>
 * <li><b>Shades.</b> At their breaking points they call the dead round them.</li>
 * <li><b>Soul-tearing.</b> What they land is not damage, it is {@link #rend}: a share of the victim's <i>maximum</i> health taken as true damage
 * (armour, Resistance, enchantments do not turn it) after every absorption heart has been destroyed. Near a rider, absorption cannot be held at all.</li>
 * <li><b>The stand.</b> No single blow takes more than {@link #HIT_CAP} of a rider's health, however hard it lands.</li>
 * <li><b>The workings</b> they share: the <b>rain</b> of lances ({@link #soulRain}), the <b>well</b> that drags you in and bursts ({@link #well}), and the
 * <b>brand</b> that detonates unless the rider is staggered ({@link #brand}).</li>
 * </ul>
 */
public abstract class RiderBoss extends KeptMob {
    public static final int S_IDLE = 0, S_CHANNEL = 1, S_GUARD = 2, S_STAGGER = 3, S_CHARGE = 4;
    protected static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(RiderBoss.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> PALE = SynchedEntityData.defineId(RiderBoss.class, EntityDataSerializers.BOOLEAN);
    public static final String PALE_TAG = "GroidPale";
    private static final UUID PALE_HP = UUID.fromString("6c1f3a52-0d7e-4b8a-9a31-5e2d7f0c4a01"), PALE_DMG = UUID.fromString("6c1f3a52-0d7e-4b8a-9a31-5e2d7f0c4a02"),
            PALE_SPD = UUID.fromString("6c1f3a52-0d7e-4b8a-9a31-5e2d7f0c4a03");
    private static final String SHADE = "GroidRiderShade";
    /** The most of its health one blow can take off a rider (fraction of maximum). */
    public static final float HIT_CAP = 0.08F;

    /** A lance of soul fire about to come up out of the ground at {@code at}. */
    private record Spike(Vec3 at, int when, float frac) {}

    /** A pit of cold fire that drags everything near it toward {@code at} until it bursts at {@code when}. */
    private record Well(Vec3 at, int start, int when, float radius, float frac) {}

    protected final ServerBossEvent bar;
    protected float poise;
    protected int openUntil, staggerUntil, nextStep, nextSiphon, nextRoad;
    private final List<Spike> spikes = new ArrayList<>();
    private final List<Well> wells = new ArrayList<>();
    private int brandAt = -1, brandLen;
    private LivingEntity brandOn;
    private int channelEnd = -1, channelSeen, lastDrink;
    private float channelDmg;
    private LivingEntity channelOn;

    protected RiderBoss(EntityType<? extends Monster> type, Level level, String ident, Component title) {
        super(type, level, ident);
        bar = new ServerBossEvent(title, BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
        bar.setDarkenScreen(false);
        setCustomName(title);
        setCustomNameVisible(false);
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, S_IDLE);
        entityData.define(PALE, false);
    }

    // ------------------------------------------------------------------ the Pale Rider

    /** Is this the Pale Rider (the harder, larger rider sent for a player whose heat is past {@code paleRiderMinHeat})? */
    public boolean isPale() {
        return paleForm() || entityData.get(PALE);
    }

    /** True for the Pale Rider and Pale Knight entity types (their own entities); a plain rider can still be made pale by {@link #makePale}. */
    protected boolean paleForm() {
        return false;
    }

    /** What the pale form is called. */
    protected String paleName() {
        return "The Pale Rider";
    }

    /** Makes this rider the Pale Rider: larger, tougher, harder-hitting, quicker to turn on you. Safe to call again (a reload does). */
    public void makePale() {
        boolean fresh = !getPersistentData().getBoolean(PALE_TAG);
        getPersistentData().putBoolean(PALE_TAG, true);
        if (!isPale()) entityData.set(PALE, true);
        paleMod(Attributes.MAX_HEALTH, PALE_HP, com.groid.cinematics.CineConfig.PALE_HEALTH.get() - 1);
        paleMod(Attributes.ATTACK_DAMAGE, PALE_DMG, com.groid.cinematics.CineConfig.PALE_DAMAGE.get() - 1);
        paleMod(Attributes.MOVEMENT_SPEED, PALE_SPD, 0.12);
        Component n = Component.literal(paleName()).withStyle(net.minecraft.ChatFormatting.WHITE, net.minecraft.ChatFormatting.BOLD);
        setCustomName(n);
        bar.setColor(BossEvent.BossBarColor.WHITE);
        if (fresh) setHealth(getMaxHealth());
    }

    private void paleMod(net.minecraft.world.entity.ai.attributes.Attribute a, UUID id, double amount) {
        var inst = getAttribute(a);
        if (inst == null) return;
        inst.removeModifier(id);
        inst.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, "pale_rider", amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
    }

    /** What it tears as a multiple of a Soul Rider's. */
    protected float tearMult() {
        return isPale() ? com.groid.cinematics.CineConfig.PALE_DRAIN.get().floatValue() : 1F;
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        var d = super.getDimensions(pose);
        return isPale() ? d.scale(1.25F) : d;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PALE.equals(key)) refreshDimensions();
    }

    /**
     * It tolls: every player within {@code reach} blocks feels the ground shake and the world goes dark for a moment (see {@code client.PaleOmenFx}).
     * {@code strength} 1 is the full omen of its sending.
     */
    public void toll(float strength, double reach) {
        if (!(level() instanceof ServerLevel l)) return;
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 2.2F, 0.5F);
        for (ServerPlayer p : l.players()) if (!p.isSpectator() && p.distanceToSqr(this) < reach * reach) com.groid.cinematics.net.CineNetwork.send(p, new com.groid.cinematics.net.CineNetwork.PaleOmen(strength));
    }

    /** A pale rider trails ash and soul-light wherever it goes. */
    private void paleAura() {
        if (!(level() instanceof ServerLevel l) || !isPale() || tickCount % 3 != 0) return;
        double w = getBbWidth() * 0.7;
        l.sendParticles(ParticleTypes.ASH, getX(), getY() + getBbHeight() * 0.5, getZ(), 10, w, getBbHeight() * 0.4, w, 0.02);
        l.sendParticles(ParticleTypes.SOUL, getX(), getY() + 0.3, getZ(), 2, w, 0.2, w, 0.03);
        if (tickCount % 12 == 0) l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 4, w, 0.1, w, 0.04);
    }

    protected int state() {
        return entityData.get(STATE);
    }

    protected void setState(int s) {
        if (state() != s) entityData.set(STATE, s);
    }

    // ------------------------------------------------------------------ what each rider is

    /** Damage taken (as a fraction) from the front while its cloak and plate hold. */
    protected abstract float shroud();

    protected abstract float poiseMax();

    protected abstract int staggerTicks();

    /** Damage multiplier while it is open (after a swing, staggered, drinking). */
    protected float openMult() {
        return 1.5F;
    }

    protected float interruptAt() {
        return 60F;
    }

    protected int drinkTicks() {
        return 60;
    }

    /** A move in progress is dropped (it was knocked out of it). */
    protected abstract void cancelMoves();

    protected boolean frenzied() {
        return getHealth() < getMaxHealth() * (isPale() ? 0.7F : 0.5F);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));              // the rest is in tick(): they decide every tick, no goals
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

    @Override
    public void setCustomName(net.minecraft.network.chat.Component name) {
        super.setCustomName(name);
        if (bar != null && name != null) bar.setName(name);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ taking a blow

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide() || isRising() || isDeadOrDying() || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(src, amount);
        float a = amount;
        long now = tickCount;
        boolean open = now < openUntil || state() == S_STAGGER || state() == S_CHANNEL;
        boolean front = false;
        Vec3 from = src.getEntity() != null ? src.getEntity().position() : src.getSourcePosition();
        if (from != null) {
            Vec3 to = from.subtract(position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 1.0E-4) front = Vec3.directionFromRotation(0, yBodyRot).dot(to.normalize()) > 0.34;
        }
        if (open) {
            a *= openMult();
            if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 6, 0.5, 0.6, 0.5, 0.2);
        } else if (front) {
            a *= guarding() ? 0.04F : shroud();
            sound(guarding() ? SoundEvents.ANVIL_LAND : SoundEvents.CHAIN_BREAK, 1.1F, guarding() ? 1.4F : 0.7F);
            if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 8, 0.5, 0.6, 0.5, 0.3);
            if (guarding() && src.getEntity() instanceof LivingEntity by) onGuarded(by);
        }
        poise += a * (open ? 0.5F : front ? 0.3F : 1.4F);
        if (state() == S_CHANNEL) channelDmg += a;
        boolean hit = super.hurt(src, Math.min(a, getMaxHealth() * HIT_CAP));          // no blow, however hard, takes more than the cap
        if (hit && !isDeadOrDying()) {
            if (state() == S_CHANNEL && channelDmg >= interruptAt()) stagger();
            else if (state() != S_STAGGER && poise >= poiseMax()) stagger();
        }
        return hit;
    }

    protected boolean guarding() {
        return state() == S_GUARD;
    }

    /** It parried this blow (the knight answers). */
    protected void onGuarded(LivingEntity by) {}

    /** Its poise gave out, or its drink was broken: helpless, then open. */
    protected void stagger() {
        cancelMoves();
        endChannel(false);
        breakBrand();
        staggerUntil = tickCount + staggerTicks();
        openUntil = staggerUntil + 30;
        busyUntil = staggerUntil;
        poise = 0;
        setState(S_STAGGER);
        act("stagger");
        getNavigation().stop();
        sound(SoundEvents.ANVIL_DESTROY, 1.6F, 0.5F);
        sound(SoundEvents.WARDEN_HURT, 1.4F, 0.6F);
        if (level() instanceof ServerLevel l) {
            l.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.5, getZ(), 40, 0.8, 1.0, 0.8, 0.4);
            l.sendParticles(ParticleTypes.SOUL, getX(), getY() + getBbHeight() * 0.5, getZ(), 24, 0.7, 1.0, 0.7, 0.1);
        }
    }

    // ------------------------------------------------------------------ the common tick

    /** Called first each server tick: the bar, poise, a stagger running out. True if it can act this tick. */
    protected boolean tickBoss() {
        if (!isPale() && getPersistentData().getBoolean(PALE_TAG)) makePale();                  // a reload: the flag is saved, the rest is not
        paleAura();
        bar.setProgress(Math.max(0F, getHealth() / getMaxHealth()));
        if (tickCount % 20 == 0 && level() instanceof ServerLevel) {
            // bar for everyone close even if the tracker has not added them yet
            for (ServerPlayer p : ((ServerLevel) level()).players()) if (distanceToSqr(p) < 100 * 100) bar.addPlayer(p); else bar.removePlayer(p);
        }
        poise = Math.max(0F, poise - 0.6F);
        tickSpikes();
        tickWells();
        tickBrand();
        if (tickCount % 4 == 0) burnAbsorption();
        if (state() == S_STAGGER) {
            if (tickCount < staggerUntil) {
                setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
                return false;
            }
            setState(S_IDLE);
        }
        if (isDeadOrDying() || isRising()) return false;
        return true;
    }

    /** The player it hunts, kept as its target (a rider does not lose you: out of sight, it comes by smell). */
    protected LivingEntity prey() {
        LivingEntity t = getTarget();
        if ((t == null || !t.isAlive() || (t instanceof ServerPlayer p && (p.isSpectator() || p.isCreative()))) && level() instanceof ServerLevel l && tickCount % 10 == 0) {
            t = null;
            UUID id = null;
            try {
                String s = getPersistentData().getString(SoulRiders.TARGET);
                if (!s.isEmpty()) id = UUID.fromString(s);
            } catch (IllegalArgumentException ignored) {
            }
            if (id != null && l.getEntity(id) instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && !p.isCreative()) t = p;
            if (t == null) t = SoulRiders.prey(l, this, 160);
            setTarget(t);
            if (t instanceof ServerPlayer p) {
                getPersistentData().putString(SoulRiders.TARGET, p.getStringUUID());
                SoulRiders.claim(p, this);
            }
        }
        return getTarget();
    }

    /** Ahead of it: within about 60 degrees of where it faces. */
    protected boolean facing(LivingEntity t, double cos) {
        Vec3 to = t.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() < 1.0E-4 || Vec3.directionFromRotation(0, getYRot()).dot(to.normalize()) > cos;
    }

    protected float yawTo(Vec3 at) {
        return (float) Math.toDegrees(Math.atan2(-(at.x - getX()), at.z - getZ()));
    }

    /** Turns toward {@code t} by at most {@code step} degrees (they turn faster than you can circle them, not instantly). */
    protected void turnTo(LivingEntity t, float step) {
        float want = yawTo(t.position());
        float d = net.minecraft.util.Mth.wrapDegrees(want - getYRot());
        float y = getYRot() + net.minecraft.util.Mth.clamp(d, -step, step);
        setYRot(y);
        yBodyRot = y;
        yHeadRot = y;
    }

    // ------------------------------------------------------------------ the wraith step

    /** Out of reach: it rides the souls and comes out of the ground near you. Telegraphed by cold fire at both ends. */
    protected void wraithStep(LivingEntity t, int cooldown) {
        if (tickCount < nextStep || !(level() instanceof ServerLevel l)) return;
        for (int tries = 0; tries < 16; tries++) {
            double a = random.nextDouble() * Math.PI * 2, r = 16 + random.nextDouble() * 8;
            int x = (int) Math.floor(t.getX() + Math.cos(a) * r), z = (int) Math.floor(t.getZ() + Math.sin(a) * r);
            int y = l.dimension() == Level.OVERWORLD ? l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) : t.getBlockY();
            BlockPos at = new BlockPos(x, y, z);
            for (int dy = 0; dy < 12 && l.dimension() != Level.OVERWORLD; dy++) {
                BlockPos b = new BlockPos(x, t.getBlockY() + 6 - dy, z);
                if (!l.getBlockState(b.below()).getCollisionShape(l, b.below()).isEmpty()) {
                    at = b;
                    break;
                }
            }
            if (!l.getBlockState(at.below()).getCollisionShape(l, at.below()).isEmpty() && l.getBlockState(at).getCollisionShape(l, at).isEmpty()) {
                l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(), 50, 0.9, 1.6, 0.9, 0.12);
                l.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 30, 0.9, 1.6, 0.9, 0.2);
                moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yawTo(t.position()), 0);
                getNavigation().stop();
                if (!level().noCollision(this)) {
                    moveTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5);
                }
                l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(), 50, 0.9, 1.6, 0.9, 0.12);
                l.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
                sound(SoundEvents.WARDEN_SONIC_BOOM, 1.5F, 0.6F);
                nextStep = tickCount + cooldown;
                return;
            }
        }
        nextStep = tickCount + 40;
    }

    /** Chases {@code t}: along the path, and by the souls if the path is not there. */
    protected void chase(LivingEntity t, double speed, double stepFrom) {
        double d = distanceTo(t);
        if (tickCount % 6 == 0) getNavigation().moveTo(t, speed);
        getLookControl().setLookAt(t, 40F, 40F);
        boolean stuck = getNavigation().isDone() && d > 8 || (tickCount % 20 == 0 && getDeltaMovement().horizontalDistanceSqr() < 1.0E-3 && d > 6);
        int idle = getPersistentData().getInt("GroidRiderStuck");
        idle = stuck ? idle + 1 : 0;
        getPersistentData().putInt("GroidRiderStuck", idle);
        if (d > stepFrom || idle > 6 && d > 14) wraithStep(t, 20 * 25);
        if (idle > 6 && d > 14) getPersistentData().putInt("GroidRiderStuck", 0);
    }


    // ------------------------------------------------------------------ lances

    /** Marks the ground at {@code at} now (a decal closing in) and brings a lance of soul fire up out of it in {@code delay} ticks, tearing {@code frac} of maximum health. */
    protected void lance(Vec3 at, int delay, float frac) {
        if (!(level() instanceof ServerLevel l)) return;
        SoulFx.decal(l, at, 1.8F, delay);
        spikes.add(new Spike(at, tickCount + delay, frac));
    }

    /** Soul-tearing: {@code frac} of {@code v}'s maximum health as true damage, absorption destroyed first. {@code debt}: it also adds a heart of soul debt. */
    protected float rend(LivingEntity v, float frac, boolean debt) {
        frac *= tearMult();
        float amount = v instanceof net.minecraft.world.entity.player.Player ? v.getMaxHealth() * frac : Math.min(v.getMaxHealth() * frac, 60F);
        float took = SoulBlows.tear(this, v, amount);
        if (took > 0 && debt && level() instanceof ServerLevel l) SoulRiders.debt(v, l.getGameTime());
        return took;
    }

    /** Near a rider no one holds absorption: every few ticks it is burned off whoever is within reach of its cold. */
    private void burnAbsorption() {
        if (!(level() instanceof ServerLevel l) || isRising()) return;
        for (ServerPlayer p : l.players()) {
            if (p.isCreative() || p.isSpectator() || p.distanceToSqr(this) > 48 * 48) continue;
            if (SoulBlows.strip(p)) {
                if (tickCount % 20 < 4) sound(SoundEvents.SOUL_ESCAPE, 0.9F, 1.5F);
                com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.ABSORB);
            }
        }
    }

    /** The rain: {@code n} lances come up over about {@code n * 4} ticks, the first at you and where you are going, the rest all round. */
    protected void soulRain(LivingEntity t, int n, float spread) {
        if (!(level() instanceof ServerLevel)) return;
        Vec3 run = t.getDeltaMovement().multiply(1, 0, 1);
        for (int i = 0; i < n; i++) {
            Vec3 at = i == 0 ? t.position() : i == 1 ? t.position().add(run.scale(20))
                    : t.position().add((random.nextDouble() - 0.5) * 2 * spread, 0, (random.nextDouble() - 0.5) * 2 * spread);
            lance(at, 18 + i * 4, i < 2 ? 0.11F : 0.07F);
        }
    }

    // ------------------------------------------------------------------ wells

    /** A well at {@code at}: for {@code ticks} it drags everything near it toward the middle, then bursts there (tearing {@code frac}). Get out of the ring. */
    protected void well(Vec3 at, float radius, int ticks, float frac) {
        if (!(level() instanceof ServerLevel l)) return;
        SoulFx.decal(l, at, radius, ticks);
        wells.add(new Well(at, tickCount, tickCount + ticks, radius, frac));
        for (ServerPlayer p : l.players()) if (p.distanceToSqr(at.x, at.y, at.z) < 24 * 24) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(p, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.WELL);
        l.playSound(null, BlockPos.containing(at), SoundEvents.SOUL_ESCAPE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.4F);
    }

    private void tickWells() {
        if (wells.isEmpty() || !(level() instanceof ServerLevel l)) return;
        for (var it = wells.iterator(); it.hasNext(); ) {
            Well w = it.next();
            Vec3 at = w.at();
            if (tickCount < w.when()) {
                if (tickCount % 2 == 0) {
                    double a = tickCount * 0.5;
                    for (int i = 0; i < 3; i++) {
                        double aa = a + i * 2.09, r = w.radius() * (1.2 - ((tickCount - w.start()) % 20) / 20.0);
                        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x + Math.cos(aa) * r, at.y + 0.15, at.z + Math.sin(aa) * r, 1, 0, 0.05, 0, 0.02);
                    }
                }
                for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at.x - w.radius() * 2.4, at.y - 2, at.z - w.radius() * 2.4,
                        at.x + w.radius() * 2.4, at.y + 4, at.z + w.radius() * 2.4), v -> v != this && !isAlliedTo(v) && v.isAlive() && !(v instanceof net.minecraft.world.entity.Mob m && m.getPersistentData().contains(SHADE)))) {
                    Vec3 to = at.subtract(v.position()).multiply(1, 0, 1);
                    double len = to.length();
                    if (len < 0.8 || len > w.radius() * 2.4) continue;
                    Vec3 pull = to.normalize().scale(0.09);
                    v.setDeltaMovement(v.getDeltaMovement().add(pull.x, 0, pull.z));
                    v.hurtMarked = true;
                }
                continue;
            }
            it.remove();
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.6, at.z, 90, w.radius() * 0.5, 0.4, w.radius() * 0.5, 0.25);
            l.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.4, at.z, 3, w.radius() * 0.3, 0.2, w.radius() * 0.3, 0);
            l.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y + 1.2, at.z, 1, 0, 0, 0, 0);
            l.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 2.2F, 0.5F);
            l.playSound(null, BlockPos.containing(at), SoundEvents.WARDEN_SONIC_BOOM, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.7F);
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at.x - w.radius(), at.y - 2, at.z - w.radius(), at.x + w.radius(), at.y + 4, at.z + w.radius()),
                    v -> v != this && !isAlliedTo(v) && v.isAlive() && !(v instanceof net.minecraft.world.entity.Mob m && m.getPersistentData().contains(SHADE)))) {
                if (v.position().subtract(at).multiply(1, 0, 1).length() > w.radius()) continue;
                if (v.getY() - at.y > 1.4 && !v.onGround()) {                    // up out of it
                    l.sendParticles(ParticleTypes.CRIT, v.getX(), v.getY(), v.getZ(), 8, 0.3, 0.1, 0.3, 0.1);
                    continue;
                }
                rend(v, w.frac(), true);
                v.push(0, 0.9, 0);
                v.hurtMarked = true;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            }
        }
    }

    // ------------------------------------------------------------------ the brand

    protected boolean branded() {
        return brandAt >= 0;
    }

    /** Burns a brand into {@code t}: in {@code ticks} it detonates for a third of their maximum health, unless the rider is staggered first. */
    protected void brand(LivingEntity t, int ticks) {
        brandOn = t;
        brandLen = ticks;
        brandAt = tickCount + ticks;
        sound(SoundEvents.WARDEN_ROAR, 1.6F, 0.6F);
        if (t instanceof ServerPlayer wp) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(wp, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.BRAND);
        if (t instanceof ServerPlayer p) p.displayClientMessage(Component.literal("A brand burns into you. Break its guard before it bursts.").withStyle(net.minecraft.ChatFormatting.AQUA, net.minecraft.ChatFormatting.ITALIC), true);
    }

    protected void breakBrand() {
        if (brandAt < 0) return;
        brandAt = -1;
        if (brandOn instanceof ServerPlayer p) p.displayClientMessage(Component.literal("The brand breaks.").withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC), true);
        if (level() instanceof ServerLevel l && brandOn != null) l.sendParticles(ParticleTypes.SOUL, brandOn.getX(), brandOn.getY() + 1, brandOn.getZ(), 24, 0.4, 0.8, 0.4, 0.1);
        brandOn = null;
    }

    private void tickBrand() {
        if (brandAt < 0) return;
        LivingEntity t = brandOn;
        if (t == null || !t.isAlive() || t.level() != level() || !(level() instanceof ServerLevel l)) {
            brandAt = -1;
            brandOn = null;
            return;
        }
        int left = brandAt - tickCount;
        double a = tickCount * 0.35;
        for (int i = 0; i < 2; i++) l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, t.getX() + Math.cos(a + i * Math.PI) * 0.7, t.getY() + t.getBbHeight() + 0.3, t.getZ() + Math.sin(a + i * Math.PI) * 0.7, 1, 0, 0.02, 0, 0);
        int beat = left > 60 ? 20 : left > 30 ? 10 : 5;                       // it quickens
        if (left % beat == 0 && left > 0) l.playSound(null, t.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.6F + (1F - left / (float) brandLen) * 0.8F);
        if (left > 0) return;
        brandAt = -1;
        brandOn = null;
        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, t.getX(), t.getY() + 1, t.getZ(), 80, 0.5, 1.0, 0.5, 0.3);
        l.sendParticles(ParticleTypes.SONIC_BOOM, t.getX(), t.getY() + 1, t.getZ(), 1, 0, 0, 0, 0);
        l.playSound(null, t.blockPosition(), SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.6F);
        rend(t, 0.34F, true);
        heal(getMaxHealth() * 0.01F);
    }

    private void tickSpikes() {
        if (spikes.isEmpty() || !(level() instanceof ServerLevel l)) return;
        for (var it = spikes.iterator(); it.hasNext(); ) {
            Spike k = it.next();
            if (tickCount < k.when()) continue;
            it.remove();
            Vec3 at = k.at();
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 1.2, at.z, 36, 0.25, 1.3, 0.25, 0.05);
            l.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.5, at.z, 14, 0.4, 0.8, 0.4, 0.1);
            l.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.3, at.z, 10, 0.5, 0.2, 0.5, 0.3);
            l.playSound(null, BlockPos.containing(at), SoundEvents.WITHER_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 1.1F, 0.6F);
            l.playSound(null, BlockPos.containing(at), SoundEvents.SOUL_ESCAPE, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.3F);
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at.x - 1.7, at.y - 1, at.z - 1.7, at.x + 1.7, at.y + 3, at.z + 1.7),
                    v -> v != this && !isAlliedTo(v) && v.isAlive() && !(v instanceof net.minecraft.world.entity.Mob m && m.getPersistentData().contains(SHADE)))) {
                rend(v, k.frac(), false);
                v.push(0, 0.85, 0);
                v.hurtMarked = true;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            }
        }
    }

    // ------------------------------------------------------------------ the soul road

    /**
     * Far from its prey (past 110 blocks, same dimension) it does not walk: it rides the souls toward you, a hop of up to 120 blocks every
     * twelve seconds, and comes up out of the ground 70 or so off, to be walked the rest. Called each second by {@link SoulRiders}, so a rider
     * finds its player wherever they have run.
     */
    public boolean soulRoad(LivingEntity t) {
        if (!(level() instanceof ServerLevel l) || t.level() != l || tickCount < nextRoad || isDeadOrDying() || isRising() || state() != S_IDLE || channeling() || busy()) return false;
        double d = distanceTo(t);
        if (d < 110) return false;
        Vec3 dir = t.position().subtract(position()).multiply(1, 0, 1).normalize();
        double go = Math.min(d - 60, 160);
        Vec3 from = position();
        for (int tries = 0; tries < 14; tries++) {
            double reach = go * (1 - tries * 0.05), side = tries == 0 ? 0 : (random.nextDouble() - 0.5) * 28;
            int x = (int) Math.floor(getX() + dir.x * reach - dir.z * side), z = (int) Math.floor(getZ() + dir.z * reach + dir.x * side);
            l.getChunk(x >> 4, z >> 4);
            BlockPos at = null;
            if (l.dimension() == Level.OVERWORLD) at = new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            else for (int y = t.getBlockY() + 10; y > t.getBlockY() - 14; y--) {
                BlockPos b = new BlockPos(x, y, z);
                if (!l.getBlockState(b.below()).getCollisionShape(l, b.below()).isEmpty() && l.getBlockState(b).getCollisionShape(l, b).isEmpty()) {
                    at = b;
                    break;
                }
            }
            if (at == null || !l.getFluidState(at.below()).isEmpty() || l.getBlockState(at.below()).getCollisionShape(l, at.below()).isEmpty()) continue;
            moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yawTo(t.position()), 0);
            if (!l.noCollision(this)) {
                moveTo(from.x, from.y, from.z, getYRot(), 0);
                continue;
            }
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, from.x, from.y + 1, from.z, 50, 0.9, 1.6, 0.9, 0.12);
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(), 50, 0.9, 1.6, 0.9, 0.12);
            getNavigation().stop();
            nextRoad = tickCount + 20 * 7;
            return true;
        }
        nextRoad = tickCount + 20 * 3;
        return false;
    }

    // ------------------------------------------------------------------ the drink

    protected boolean channeling() {
        return channelEnd >= 0;
    }

    /** It roots and drinks {@code t} for {@link #drinkTicks()}. */
    protected void beginChannel(LivingEntity t) {
        channelEnd = tickCount + drinkTicks();
        channelOn = t;
        channelSeen = tickCount;
        channelDmg = 0;
        lastDrink = tickCount;
        setState(S_CHANNEL);
        getNavigation().stop();
        sound(SoundEvents.SOUL_ESCAPE, 2.5F, 0.4F);
        sound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.2F, 0.5F);
        if (level() instanceof ServerLevel l) SoulFx.stream(l, t, this, 24);
    }

    protected void endChannel(boolean completed) {
        if (channelEnd < 0) return;
        channelEnd = -1;
        channelOn = null;
        if (state() == S_CHANNEL) setState(S_IDLE);
        if (completed) openUntil = tickCount + 16;
        nextSiphon = tickCount + (frenzied() ? 20 * 8 : 20 * 13);
        busyUntil = tickCount + 10;
    }

    /** The channel, each tick: the pull, the drink every half second, and what ends it. */
    protected void tickChannel() {
        LivingEntity t = channelOn;
        if (!(level() instanceof ServerLevel l) || t == null || !t.isAlive() || distanceTo(t) > 26) {
            endChannel(false);
            return;
        }
        turnTo(t, 20F);
        getNavigation().stop();
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        if (hasLineOfSight(t)) channelSeen = tickCount;
        else if (tickCount - channelSeen > 12) {                       // you hid: the drink is cut
            sound(SoundEvents.SOUL_ESCAPE, 1.5F, 1.4F);
            endChannel(false);
            return;
        }
        // the pull: gentle, but you do not walk out of it at a stroll
        Vec3 toward = position().subtract(t.position()).multiply(1, 0, 1);
        if (toward.lengthSqr() > 9) {
            Vec3 pull = toward.normalize().scale(0.07);
            t.setDeltaMovement(t.getDeltaMovement().add(pull.x, 0, pull.z));
            t.hurtMarked = true;
        }
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 1, false, false));
        if (tickCount % 4 == 0) l.sendParticles(ParticleTypes.SOUL, t.getX(), t.getY() + 1, t.getZ(), 2, 0.3, 0.6, 0.3, 0.02);
        if (tickCount % 22 == 0) SoulFx.stream(l, t, this, 24);
        if (tickCount - lastDrink >= 10) {
            lastDrink = tickCount;
            SoulBlows.tear(this, t, Math.max(1F, t.getMaxHealth() * com.groid.cinematics.CineConfig.RIDER_DRAIN.get().floatValue() * tearMult()));          // true damage; the absorption goes first
            SoulRiders.debt(t, l.getGameTime());
            heal(Math.max(4F, getMaxHealth() * 0.012F));
            sound(SoundEvents.WARDEN_HEARTBEAT, 1.8F, 0.6F);
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + getBbHeight() * 0.6, getZ(), 6, 0.6, 0.8, 0.6, 0.05);
        }
        if (tickCount >= channelEnd) endChannel(true);
    }

    // ------------------------------------------------------------------ shades

    /** Calls the dead round it: {@code n} soul zombies, no more than {@code cap} at a time. They are his, and end with it. */
    protected void summonShades(int n, int cap) {
        if (!(level() instanceof ServerLevel l)) return;
        var type = HostEntities.SOUL_ZOMBIE.get();
        int have = shades().size();
        for (int i = 0; i < n && have < cap; i++, have++) {
            double a = random.nextDouble() * Math.PI * 2, r = 5 + random.nextDouble() * 3;
            BlockPos at = BlockPos.containing(getX() + Math.cos(a) * r, getY(), getZ() + Math.sin(a) * r);
            for (int dy = 3; dy > -4; dy--) {
                BlockPos b = at.above(dy);
                if (!l.getBlockState(b.below()).getCollisionShape(l, b.below()).isEmpty() && l.getBlockState(b).getCollisionShape(l, b).isEmpty()) {
                    at = b;
                    break;
                }
            }
            var z = type.create(l);
            if (z == null) continue;
            z.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360F, 0);
            z.finalizeSpawn(l, l.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null, null);
            z.getPersistentData().putString(SHADE, getStringUUID());
            z.setPersistenceRequired();
            z.setTarget(getTarget());
            l.addFreshEntity(z);
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, z.getX(), z.getY() + 0.3, z.getZ(), 24, 0.4, 0.2, 0.4, 0.08);
        }
        sound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.6F, 0.5F);
    }

    protected List<net.minecraft.world.entity.Mob> shades() {
        List<net.minecraft.world.entity.Mob> out = new ArrayList<>();
        if (level() instanceof ServerLevel l) {
            String me = getStringUUID();
            for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, getBoundingBox().inflate(80), m -> me.equals(m.getPersistentData().getString(SHADE)) && m.isAlive())) out.add(m);
        }
        return out;
    }

    protected void dismissShades() {
        for (var m : shades()) {
            if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 10, 0.3, 0.6, 0.3, 0.05);
            m.discard();
        }
    }

    // ------------------------------------------------------------------ body

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.MOVEMENT_SLOWDOWN && effect.getEffect() != MobEffects.WEAKNESS && super.canBeAffected(effect);
    }

    @Override
    protected void tickDeath() {
        if (deathTime == 0) {
            cancelMoves();
            endChannel(false);
            dismissShades();
            spikes.clear();
            wells.clear();
            breakBrand();
        }
        super.tickDeath();
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }
}
