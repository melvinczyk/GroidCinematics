package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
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
 * </ul>
 */
public abstract class RiderBoss extends KeptMob {
    public static final int S_IDLE = 0, S_CHANNEL = 1, S_GUARD = 2, S_STAGGER = 3, S_CHARGE = 4;
    protected static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(RiderBoss.class, EntityDataSerializers.INT);
    private static final String SHADE = "GroidRiderShade";

    /** A lance of soul fire about to come up out of the ground at {@code at}. */
    private record Spike(Vec3 at, int when, float damage) {}

    protected final ServerBossEvent bar;
    protected float poise;
    protected int openUntil, staggerUntil, nextStep, nextSiphon, nextRoad;
    private final List<Spike> spikes = new ArrayList<>();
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
        return getHealth() < getMaxHealth() * 0.5F;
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
        boolean hit = super.hurt(src, a);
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
        bar.setProgress(Math.max(0F, getHealth() / getMaxHealth()));
        if (tickCount % 20 == 0 && level() instanceof ServerLevel) {
            // bar for everyone close even if the tracker has not added them yet
            for (ServerPlayer p : ((ServerLevel) level()).players()) if (distanceToSqr(p) < 100 * 100) bar.addPlayer(p); else bar.removePlayer(p);
        }
        poise = Math.max(0F, poise - 0.6F);
        tickSpikes();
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

    /** Marks the ground at {@code at} now (a decal closing in) and brings a lance of soul fire up out of it in {@code delay} ticks. */
    protected void lance(Vec3 at, int delay, float damage) {
        if (!(level() instanceof ServerLevel l)) return;
        SoulFx.decal(l, at, 1.8F, delay);
        spikes.add(new Spike(at, tickCount + delay, damage));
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
                v.hurt(damageSources().indirectMagic(this, this), k.damage());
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
        double go = Math.min(d - 70, 120);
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
            nextRoad = tickCount + 20 * 12;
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
            t.hurt(damageSources().indirectMagic(this, this), Math.max(1F, t.getMaxHealth() * com.groid.cinematics.CineConfig.RIDER_DRAIN.get().floatValue()));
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
        }
        super.tickDeath();
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }
}
