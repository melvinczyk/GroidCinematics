package com.groid.cinematics.added.kotm.dragan;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Dragan (KOTM Sharp Sweet by Kody P). Its 900 tick clock, lock-on, guard beyond 15 blocks, teleport behind whoever hits it hard, buzzsaws, impales and shotgun laser are the
 * original's. The rider's roar and flying charge go to the AI. The custom power particle is an electric spark here. Not ported: taming, riding, the worn Dragan Arms (a player's item), repair items, drops.
 */
public class DraganEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> GUARDING = SynchedEntityData.defineId(DraganEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(DraganEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int CYCLE = 900;
    private static final double EYE = 12.5D;

    private int clock;
    private int teleportCooldown;
    private int laserCooldown;
    private boolean charging;
    private int chargeTicks;

    public DraganEntity(EntityType<? extends DraganEntity> type, Level level) {
        super(type, level);
        this.xpReward = 300;
        this.setMaxUpStep(6.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 1100.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.ATTACK_DAMAGE, 26.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 4.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GUARDING, false);
        entityData.define(FLYING, false);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("swipe", this::swipe);
        moves.put("impale", this::impale);
        moves.put("buzzsaw", this::buzzsaw);
        moves.put("whirl", this::whirl);
        moves.put("laser", this::laser);
        moves.put("roar", this::roar);
        moves.put("charge", this::startCharge);
    }

    /**
     * GROID: the duelist (docs/KOTM_OVERHAUL.md). Everything is a blade: its own swipe chained into a cross cut of the lower sabers and the impale; the tail
     * saw for whoever gets behind it; a parry that answers a swing with the blink and a riposte; the saw thrown as a disc that runs the ground and bounces
     * off walls; the upper sabers thrown to come back. While the saw is away it is open. Enraged, the blade dance: three blinks, three cuts.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("swipe", 8, 6, 30, 26, t -> { faceNow(t); swipe(); }).then("cross_cut"));
        a.add(Attack.melee("cross_cut", 9, 2, 60, 24, this::crossCut).then("impale"));
        a.add(Attack.melee("impale", 8, 3, 60, 26, t -> { faceNow(t); impale(); }));
        a.add(Attack.melee("whirl", 8, 3, 90, 40, t -> whirl()));
        a.add(Attack.melee("buzzsaw", 9, 12, 70, 34, t -> buzzsaw()).when(t -> Math.abs(bearing(t)) > 80 && !sawOut));
        a.add(Attack.melee("parry", 10, 3, 160, 40, t -> { play("blocking", 40); root(40); parryUntil = age() + 40; }));
        a.add(Attack.ranged("saw_disc", 6, 40, 6, 200, 30, this::sawDisc).when(t -> !sawOut));
        a.add(Attack.ranged("saber_throw", 6, 36, 6, 120, 30, this::saberThrow).when(t -> sabersOut <= 0));
        a.add(Attack.ranged("laser", 8, 44, 3, 200, 40, t -> { faceNow(t); laser(); }));
        a.add(Attack.ranged("charge", 14, 60, 5, 160, 60, t -> startCharge()));
        a.add(Attack.ranged("blade_dance", 0, 40, 7, 300, 80, t -> {
            for (int i = 0; i < 3; i++) after(i * 24, () -> { LivingEntity tt = getTarget(); if (tt != null) { teleportBehind(tt); faceNow(tt); swipe(); strike(ahead(4, 3, 0), 5, 24, 0.8, 0.3); } });
        }).rage());
    }

    private boolean sawOut;
    private int sabersOut, parryUntil;

    /** The lower pair, one after the other (k_swipe): each a saber's own cut at its side. */
    private void crossCut(LivingEntity t) {
        faceNow(t);
        play("k_swipe", 24);
        after(8, () -> { strike(ahead(4.5, 3, 1.6), 4.5, 22, 0.6, 0.2); sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.7F); });
        after(13, () -> { strike(ahead(4.5, 3, -1.6), 4.5, 22, 0.6, 0.2); sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.9F); });
    }

    /**
     * The tail saw let go as a disc: it runs the ground after the target, cutting whoever it passes, and comes off walls toward the target again, three
     * times; then it is spent. Until then the Dragan has no saw, and is open.
     */
    private void sawDisc(LivingEntity t) {
        faceNow(t);
        play("k_spin", 26);
        sawOut = true;
        expose(150);
        int[] bounces = {0};
        after(10, () -> {
            Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
            sound(net.minecraft.sounds.SoundEvents.TRIDENT_RIPTIDE_3, 4F, 0.6F);
            KotmFx.prop(this, "saw_disc", ahead(3, 0.6, 0), 2.4F, 150).fixedFacing(getYRot(), 0).anim("spin").motion(dir.scale(0.85))
                    .tick(p -> {
                        LivingEntity tt = getTarget();
                        Vec3 v = p.getDeltaMovement();
                        if (tt != null && v.lengthSqr() > 0.01) {
                            Vec3 want = new Vec3(tt.getX() - p.getX(), 0, tt.getZ() - p.getZ()).normalize().scale(0.85);
                            p.setDeltaMovement(v.add(want.subtract(v).scale(0.05)).multiply(1, 0, 1).normalize().scale(0.85));
                        }
                        p.setPos(p.getX(), KotmFx.groundY(level(), p.getX(), p.getY() + 1, p.getZ()) + 0.5, p.getZ());
                        if (p.tickCount % 4 == 0) {
                            for (LivingEntity e : KotmFx.around(level(), this, p.position(), 2.6)) if (KotmFx.hit(this, e, dmg(16), true)) KotmFx.fling(e, p.position(), 0.7, 0.35);
                            level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.GRINDSTONE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 1.6F);
                            server().sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, p.getX(), p.getY(), p.getZ(), 6, 0.8, 0.1, 0.8, 0.2);
                        }
                    })
                    .land(p -> {
                        LivingEntity tt = getTarget();
                        if (++bounces[0] > 3 || tt == null) { sawOut = false; p.discard(); return; }
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.6F);
                        p.setPos(p.getX(), p.getY() + 0.6, p.getZ());
                        p.relaunch(new Vec3(tt.getX() - p.getX(), 0, tt.getZ() - p.getZ()).normalize().scale(0.85));
                    })
                    .end(p -> sawOut = false);
        });
    }

    /** The two upper sabers thrown flat, a little apart, to come back to its hands. */
    private void saberThrow(LivingEntity t) {
        faceNow(t);
        play("k_swipe", 24);
        after(8, () -> {
            sabersOut = 2;
            Vec3 aim = t.getBoundingBox().getCenter();
            for (int s = -1; s <= 1; s += 2) {
                Vec3 from = ahead(1.5, 4.2, s * 2.2);
                boomerang("saber", from, aim.add(ahead(0, 0, s * 3).subtract(position())).subtract(from), 1.15, 18, 2.2F, 22, true, () -> sabersOut--);
            }
            sound(net.minecraft.sounds.SoundEvents.TRIDENT_THROW, 4F, 0.6F);
        });
    }

    /** Runs each tick: in the parry, a swing within its reach is answered at once (the blink behind, the impale). */
    private void overhaulTick(LivingEntity t) {
        if (age() >= parryUntil || t == null || !t.isAlive()) return;
        if (t.swinging && distanceTo(t) < 9) {
            parryUntil = 0;
            sound(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, 4F, 0.7F);
            teleportBehind(t);
            faceNow(t);
            impale();
        }
    }

    @Override
    public FxPalette palette() {
        return FxPalette.PINK;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "dragan";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(FLYING)) return "fly";
        if (entityData.get(GUARDING)) return "blocking";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeSpeed() {
        return 1.2D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || s.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud
                || s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.LIGHTNING_BOLT) || s.is(DamageTypes.DRAGON_BREATH);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, amount);
        if (r && !level().isClientSide && amount >= 20.0F && s.getEntity() != null && teleportCooldown <= 0) {
            teleportBehind(s.getEntity());
            teleportCooldown = 100;
        }
        return r;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        updateSkin();
        if (teleportCooldown > 0) teleportCooldown--;
        if (laserCooldown > 0) laserCooldown--;
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(5, 10, 3.0F);
        boolean alive = target != null && target.isAlive();
        lockOn(alive ? target : null);
        guard(alive ? target : null);
        if (chargeTicks > 0) chargeTick(alive ? target : null);
        if (!alive) {
            clock = Math.max(0, clock - 2);
            return;
        }
        double d = distanceTo(target);
        boolean advance = d <= 8.0D || (d <= 16.0D ? random.nextFloat() < 0.25F : random.nextFloat() < 0.05F);
        if (advance) {
            clock = clock + 1 >= CYCLE ? 0 : clock + 1;
            if (legacyClock()) switch (clock) {
                case 40 -> roar();
                case 80, 200, 500 -> swipe();
                case 140, 260, 320, 400 -> impale();
                case 450 -> buzzsaw();
                case 600 -> whirl();
                case 700 -> startCharge();
                default -> {}
            }
        }
        boolean far = d >= 30.0D && laserCooldown <= 0;
        if (!charging && (clock >= 800 || far)) {
            if (far) laserCooldown = 600;
            laser();
        }
    }

    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "dragan" : hp >= 201.0F ? "dragan_better_75" : hp >= 101.0F ? "dragan_better_50" : "dragan_better_25");
    }

    /** It always faces what it hunts. */
    private void lockOn(LivingEntity t) {
        if (t == null) return;
        float yaw = (float) (Mth.atan2(t.getZ() - getZ(), t.getX() - getX()) * (180D / Math.PI)) - 90.0F;
        setYRot(yaw);
        yRotO = yaw;
        yBodyRot = yaw;
        yHeadRot = yaw;
        setXRot(0.0F);
        xRotO = 0.0F;
    }

    /** Beyond 15 blocks it walks in with its guard up: invulnerable, every effect stripped. */
    private void guard(LivingEntity t) {
        boolean on = t != null && distanceTo(t) > 15.0D;
        if (on) {
            entityData.set(GUARDING, true);
            setInvulnerable(true);
            removeAllEffects();
        } else {
            setInvulnerable(false);
            if (entityData.get(GUARDING)) {
                entityData.set(GUARDING, false);
                play("blocking_stop", 20);
            }
        }
    }

    private void teleportBehind(Entity attacker) {
        Vec3 p = attacker.position().subtract(attacker.getLookAngle().normalize().scale(10.0D));
        server().sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.0D, getZ(), 80, 1.0D, 1.0D, 1.0D, 0.5D);
        server().sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 30, 1.0D, 1.0D, 1.0D, 0.2D);
        sound(SoundEvents.ENDERMAN_TELEPORT, 3.0F, 0.8F);
        teleportTo(p.x, attacker.getY(), p.z);
        server().sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.0D, getZ(), 120, 1.5D, 1.5D, 1.5D, 0.5D);
        server().sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 50, 1.0D, 1.0D, 1.0D, 0.3D);
        sound(SoundEvents.ENDERMAN_TELEPORT, 3.0F, 1.2F);
    }

    private boolean facing(Entity t, double range, double dot) {
        return distanceTo(t) <= range && getLookAngle().normalize().dot(t.position().subtract(position()).normalize()) >= dot;
    }

    private void blocked(LivingEntity t, float volume, float pitch) {
        level().playSound(null, t.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, volume, pitch);
        server().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6D, t.getZ(), 20, 0.4D, 0.4D, 0.4D, 0.1D);
    }

    private void at(LivingEntity t, SoundEvent s, float volume, float pitch) {
        level().playSound(null, t.blockPosition(), s, SoundSource.HOSTILE, volume, pitch);
    }

    private void knock(LivingEntity t, double strength, double lift) {
        Vec3 push = t.position().subtract(position()).normalize();
        t.knockback(strength, -push.x, -push.z);
        t.setDeltaMovement(t.getDeltaMovement().add(0.0D, lift, 0.0D));
        t.hurtMarked = true;
    }

    /** attack2: 15 and a heavy shove, 12 ticks in, within 12 and in front. */
    private void swipe() {
        play("attack2", 34);
        after(12, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || !facing(t, 12.0D, 0.5D)) return;
            if (t.isBlocking()) {
                blocked(t, 2.0F, 0.8F);
                return;
            }
            t.hurt(hit(), 15.0F);
            knock(t, 2.5D, 0.35D);
            at(t, SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.35F);
            at(t, SoundEvents.ANVIL_LAND, 1.5F, 0.8F);
            double y = t.getY() + t.getBbHeight() * 0.6D;
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), y, t.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), y, t.getZ(), 35, 0.5D, 0.5D, 0.5D, 0.2D);
            server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), y, t.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
            server().sendParticles(ParticleTypes.POOF, t.getX(), y, t.getZ(), 15, 0.5D, 0.5D, 0.5D, 0.05D);
        });
    }

    /** attack3 or attack4: 45, slowness and weakness and a throw, 12 ticks in, within 12 and in front. */
    private void impale() {
        play(random.nextBoolean() ? "attack3" : "attack4", 26);
        after(12, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || !facing(t, 12.0D, 0.5D)) return;
            if (t.isBlocking()) {
                blocked(t, 2.0F, 0.8F);
                return;
            }
            t.hurt(hit(), 45.0F);
            at(t, SoundEvents.PLAYER_ATTACK_CRIT, 3.0F, 0.45F);
            at(t, SoundEvents.ANVIL_LAND, 2.0F, 0.7F);
            at(t, SoundEvents.GENERIC_HURT, 2.0F, 0.4F);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2, false, true));
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, true));
            knock(t, 4.0D, 0.45D);
            double y = t.getY() + t.getBbHeight() * 0.5D;
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), y, t.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server().sendParticles(ParticleTypes.CRIMSON_SPORE, t.getX(), y, t.getZ(), 35, 0.5D, 0.5D, 0.5D, 0.1D);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), y, t.getZ(), 30, 0.5D, 0.5D, 0.5D, 0.2D);
            server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), y, t.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
        });
    }

    /** attack5: 8 cuts three ticks apart, 10 each, to a target in front within 16. */
    private void buzzsaw() {
        play("attack5", 45);
        sound(SoundEvents.GRINDSTONE_USE, 4.0F, 0.35F);
        sound(SoundEvents.WITHER_SHOOT, 3.0F, 0.7F);
        for (int i = 0; i < 8; i++) {
            after(i * 3, () -> {
                for (int p = 0; p < 30; p++) {
                    double a = random.nextDouble() * Math.PI * 2.0D, r = 3.5D + random.nextDouble();
                    server().sendParticles(ParticleTypes.CRIT, getX() + Math.cos(a) * r, getY() + 6.0D, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    server().sendParticles(ParticleTypes.SMOKE, getX() + Math.cos(a) * r, getY() + 6.0D, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                LivingEntity t = getTarget();
                if (t == null || !facing(t, 16.0D, 0.35D)) return;
                if (t.isBlocking()) {
                    at(t, SoundEvents.SHIELD_BLOCK, 2.5F, 0.6F);
                    return;
                }
                t.invulnerableTime = 0;   // three ticks apart: vanilla's hit timer would swallow most of the cuts
                t.hurt(hit(), 10.0F);
                at(t, SoundEvents.PLAYER_ATTACK_CRIT, 3.0F, 0.3F);
                server().sendParticles(ParticleTypes.CRIMSON_SPORE, t.getX(), t.getY() + 1.0D, t.getZ(), 35, 0.6D, 0.8D, 0.6D, 0.1D);
                server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY() + 1.0D, t.getZ(), 12, 0.4D, 0.5D, 0.4D, 0.1D);
            });
        }
    }

    /** attack6: the long spin, 35 turns two ticks apart, 16 to all within 6 of its box, each thrown; a blast of flame to end. */
    private void whirl() {
        play("attack6", 102);
        root(70);
        sound(SoundEvents.GRINDSTONE_USE, 5.0F, 0.25F);
        sound(SoundEvents.WITHER_SHOOT, 4.0F, 0.5F);
        for (int i = 0; i < 35; i++) {
            int turn = i;
            after(i * 2, () -> {
                double rot = turn * 0.8D;
                for (int p = 0; p < 24; p++) {
                    double a = rot + p * Math.PI * 2.0D / 24.0D;
                    server().sendParticles(ParticleTypes.FALLING_OBSIDIAN_TEAR, getX() + Math.cos(a) * 5.0D, getY() + 5.0D + Math.sin(rot * 2.0D + p) * 1.2D, getZ() + Math.sin(a) * 5.0D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                server().sendParticles(ParticleTypes.SMOKE, getX(), getY() + 3.0D, getZ(), 60, 5.0D, 2.0D, 5.0D, 0.08D);
                for (LivingEntity t : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0D), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive())) {
                    if (t.isBlocking()) {
                        at(t, SoundEvents.SHIELD_BLOCK, 3.0F, 0.5F);
                        continue;
                    }
                    t.hurt(hit(), 16.0F);
                    knock(t, 3.5D, 0.0D);
                    at(t, SoundEvents.PLAYER_ATTACK_CRIT, 3.5F, 0.3F);
                    double y = t.getY() + t.getBbHeight() / 2.0F;
                    server().sendParticles(ParticleTypes.CRIMSON_SPORE, t.getX(), y, t.getZ(), 30, 0.5D, 0.5D, 0.5D, 0.1D);
                    server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), y, t.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    server().sendParticles(ParticleTypes.CRIT, t.getX(), y, t.getZ(), 20, 0.5D, 0.5D, 0.5D, 0.2D);
                }
            });
        }
        after(70, () -> {
            sound(SoundEvents.ANVIL_LAND, 5.0F, 0.4F);
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 2.0D, getZ(), 15, 3.0D, 2.0D, 3.0D, 0.2D);
            server().sendParticles(ParticleTypes.FLAME, getX(), getY() + 3.0D, getZ(), 100, 4.0D, 3.0D, 4.0D, 0.1D);
            server().sendParticles(ParticleTypes.SMOKE, getX(), getY() + 4.0D, getZ(), 80, 4.0D, 3.0D, 4.0D, 0.08D);
        });
    }

    /** The shotgun laser: 45 ticks of charge, then three beams from the eye, each landing 24 away with a crater and 24 damage in 8. */
    private void laser() {
        charging = true;
        play("ability", 80);
        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + EYE, getZ(), 12, 0.15D, 0.15D, 0.15D, 0.05D);
        server().sendParticles(ParticleTypes.END_ROD, getX(), getY() + EYE, getZ(), 8, 0.1D, 0.1D, 0.1D, 0.01D);
        sound(SoundEvents.BEACON_ACTIVATE, 2.0F, 1.5F);
        sound(DraganReg.BEAM.get(), 1.0F);
        after(45, () -> {
            charging = false;
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive()) return;
            Vec3 eye = new Vec3(getX(), getY() + EYE, getZ());
            Vec3 dir = t.position().subtract(eye).normalize();
            sound(SoundEvents.WITHER_SHOOT, 4.0F, 0.7F);
            sound(SoundEvents.ENDER_DRAGON_SHOOT, 3.0F, 0.8F);
            beam(eye, dir, 0.0D);
            beam(eye, dir, -0.25D);
            beam(eye, dir, 0.25D);
        });
    }

    private void beam(Vec3 origin, Vec3 direction, double spread) {
        Vec3 side = direction.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 d = direction.add(side.scale(spread)).normalize();
        for (int i = 0; i < 35; i++) {
            Vec3 p = origin.add(d.scale(i * 0.7D));
            server().sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 3, 0.08D, 0.08D, 0.08D, 0.02D);
            server().sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
        Vec3 hit = origin.add(d.scale(24.0D));
        BlockPos hitPos = BlockPos.containing(hit);
        level().playSound(null, hitPos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.5F, 0.7F);
        server().sendParticles(ParticleTypes.EXPLOSION, hit.x, hit.y, hit.z, 8, 1.0D, 1.0D, 1.0D, 0.1D);
        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 50, 1.5D, 1.5D, 1.5D, 0.15D);
        crater(hit);
        for (int ring = 1; ring <= 8; ring++) {
            double r = ring * 2;
            for (int p = 0; p < 18; p++) {
                double a = 0.3490658503988659D * p;
                server().sendParticles(ParticleTypes.EXPLOSION, hit.x + Math.cos(a) * r, hit.y + 0.2D, hit.z + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                server().sendParticles(ParticleTypes.SMOKE, hit.x + Math.cos(a) * r, hit.y + 0.5D, hit.z + Math.sin(a) * r, 5, 0.3D, 0.3D, 0.3D, 0.02D);
            }
        }
        after(10, () -> {
            level().playSound(null, hitPos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 5.0F, 0.45F);
            server().sendParticles(ParticleTypes.EXPLOSION, hit.x, hit.y + 1.0D, hit.z, 12, 2.0D, 1.0D, 2.0D, 0.2D);
            server().sendParticles(ParticleTypes.FLAME, hit.x, hit.y + 1.0D, hit.z, 60, 2.0D, 1.0D, 2.0D, 0.05D);
        });
        for (LivingEntity t : level().getEntitiesOfClass(LivingEntity.class, new AABB(hit, hit).inflate(8.0D), e -> e != this && !(e instanceof KotmBeast) && e.isAlive())) {
            if (t.isBlocking()) {
                at(t, SoundEvents.SHIELD_BLOCK, 2.5F, 0.8F);
                continue;
            }
            t.invulnerableTime = 0;   // three beams land at once
            t.hurt(hit(), 24.0F);
            t.knockback(1.8D, hit.x - t.getX(), hit.z - t.getZ());
            t.hurtMarked = true;
            at(t, SoundEvents.GENERIC_EXPLODE, 1.8F, 0.9F);
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 1.0D, t.getZ(), 3, 0.5D, 0.5D, 0.5D, 0.1D);
        }
    }

    /** A radius 6 disc 5 deep, gone with its drops; the mobGriefing rule decides. */
    private void crater(Vec3 c) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                if (Math.sqrt(x * x + z * z) > 6.0D) continue;
                for (int y = -2; y <= 2; y++) {
                    BlockPos p = BlockPos.containing(c.x + x, c.y + y, c.z + z);
                    BlockState s = level().getBlockState(p);
                    if (!s.isAir() && !s.is(BlockTags.WITHER_IMMUNE)) level().destroyBlock(p, true, this);
                }
            }
        }
    }

    /** The rider's roar. */
    private void roar() {
        play("roar", 80);
        sound(DraganReg.ROAR.get(), 3.0F);
    }

    /** The rider's flight, given to the AI: four seconds in the air straight at the target, 10 a touch to its sides and under it. */
    private void startCharge() {
        chargeTicks = 80;
        entityData.set(FLYING, true);
        setNoGravity(true);
    }

    private void chargeTick(LivingEntity t) {
        if (t != null) {
            Vec3 want = t.position().add(0.0D, 3.0D, 0.0D).subtract(position());
            Vec3 d = want.lengthSqr() > 1.0D ? want.normalize().scale(0.8D) : Vec3.ZERO;
            setDeltaMovement(d);
            hasImpulse = true;
        }
        AABB sides = getBoundingBox().inflate(2.0D, 0.0D, 2.0D);
        AABB below = new AABB(getX() - 2.0D, getY() - 10.0D, getZ() - 2.0D, getX() + 2.0D, getY(), getZ() + 2.0D);
        for (AABB box : new AABB[]{sides, below}) {
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator())) v.hurt(hit(), 10.0F);
        }
        if (--chargeTicks <= 0) {
            entityData.set(FLYING, false);
            setNoGravity(false);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DraganReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return DraganReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DraganReg.ROAR.get();
    }
}
