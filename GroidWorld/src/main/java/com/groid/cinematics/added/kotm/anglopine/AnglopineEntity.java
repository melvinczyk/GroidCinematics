package com.groid.cinematics.added.kotm.anglopine;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Anglopine (KOTM Earth and Water by Kody P). The attack clock and the 10 second roll at tick 300 are the original's. Its clock only counted within reach for the hits, so the roll
 * is what reaches a player at range. Not ported: taming, riding, the rider's own roll key (its momentum roll is the same roll), sand healing, the spike drops, rival targets.
 */
public class AnglopineEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> ROLLING = SynchedEntityData.defineId(AnglopineEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int ROLL_TICKS = 200;
    private static final double ROLL_SPEED = 0.35D;

    private int clock;
    private int rollTime;
    private int roarCooldown;
    private boolean busy;

    public AnglopineEntity(EntityType<? extends AnglopineEntity> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 15.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 4.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ROLLING, false);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("burst", this::burst);
        moves.put("flurry", this::flurry);
        moves.put("roll", this::startRoll);
        moves.put("roar", this::roar);
    }

    /**
     * GROID: the lure in the dark (docs/KOTM_OVERHAUL.md). Its own burst and flurry, its tail for whoever is behind; the roll, which now sheds quills that
     * stand in its track like caltrops, and a roar that fires every one of them at the target; the lure (the light goes out, a false light stands
     * elsewhere, and the target is drawn to the true one and the burst); a bristle that costs whoever strikes it. When a roll ends it is open.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("burst", 7, 5, 40, 30, t -> { faceNow(t); burst(); }).when(this::before).then("flurry"));
        a.add(Attack.melee("flurry", 7, 4, 60, 39, t -> { faceNow(t); flurry(); }).when(this::before));
        a.add(Attack.melee("tail_club", 9, 12, 60, 24, t -> { play("attack3", 38); after(12, () -> strike(ahead(-4.5, 1, 0), 5.5, 28, 2.0, 0.6)); }).when(t -> !before(t)));
        a.add(Attack.melee("bristle", 12, 3, 220, 20, t -> { play("aggressive", 20); bristleUntil = age() + 120; sound(net.minecraft.sounds.SoundEvents.THORNS_HIT, 4F, 0.5F); }));
        a.add(Attack.ranged("roll", 8, 60, 7, 320, 40, t -> startRoll()));
        a.add(Attack.ranged("quill_volley", 0, 60, 14, 90, 50, this::quillVolley).when(t -> quills.size() >= 4));
        a.add(Attack.ranged("lure", 8, 40, 5, 260, 80, this::lure));
    }

    private final java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> quills = new java.util.ArrayList<>();
    private int bristleUntil;
    private boolean wasRolling;

    private boolean before(LivingEntity t) {
        return Math.abs(bearing(t)) < 90;
    }

    /** Its roar, and every quill standing in the ground tears loose at the target. */
    private void quillVolley(LivingEntity t) {
        roar();
        int i = 0;
        for (var q : quills) {
            if (q.isRemoved()) continue;
            after(14 + (i++ % 8) * 2, () -> {
                if (q.isRemoved() || !t.isAlive()) return;
                q.setPos(q.getX(), q.getY() + 1.5, q.getZ());
                q.tick(p -> {}).alongFlight().hit(0.9, (p, e) -> { KotmFx.hit(this, e, dmg(14), true); p.discard(); }).land(net.minecraft.world.entity.Entity::discard)
                        .relaunch(t.getBoundingBox().getCenter().subtract(q.position()).normalize().scale(1.7));
                level().playSound(null, q.getX(), q.getY(), q.getZ(), net.minecraft.sounds.SoundEvents.ARROW_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.6F);
            });
        }
        after(40, quills::clear);
    }

    /** Dark for seven seconds; a false light stands off to one side; for three seconds the target is drawn toward the true one, and it bursts when they arrive. */
    private void lure(LivingEntity t) {
        faceNow(t);
        play("roar", 50);
        root(70);
        t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0, false, false));
        double an = random.nextDouble() * Math.PI * 2;
        Vec3 off = t.position().add(Math.cos(an) * 12, 0, Math.sin(an) * 12);
        KotmFx.prop(this, "lure_light", new Vec3(off.x, KotmFx.groundY(level(), off.x, t.getY(), off.z), off.z), 2.0F, 140).fixedFacing(0, 0).anim("spin");
        sound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 6F, 0.5F);
        for (int i = 10; i < 70; i++)
            after(i, () -> {
                if (!t.isAlive() || distanceTo(t) > 44 || distanceTo(t) < 6) return;
                Vec3 d = position().subtract(t.position()).normalize();
                t.setDeltaMovement(t.getDeltaMovement().scale(0.7).add(d.x * 0.17, 0, d.z * 0.17));
                t.hurtMarked = true;
            });
        after(70, () -> { if (t.isAlive() && distanceTo(t) < 10) { faceNow(t); burst(); } });
    }

    private void overhaulTick(LivingEntity t) {
        quills.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        boolean rolling = entityData.get(ROLLING);
        if (wasRolling && !rolling) expose(70);           // it comes out of the ball winded
        wasRolling = rolling;
        if (rolling && tickCount % 6 == 0 && quills.size() < 18) {
            Vec3 at = position().add(random.nextGaussian() * 1.4, 0, random.nextGaussian() * 1.4);
            quills.add(KotmFx.prop(this, "quill", new Vec3(at.x, KotmFx.groundY(level(), at.x, getY() + 1, at.z) + 0.5, at.z), 2.4F, 500)
                    .fixedFacing(random.nextFloat() * 360, 68 + random.nextFloat() * 18)
                    .tick(p -> { if (p.tickCount % 10 == 0) for (LivingEntity e : KotmFx.around(level(), this, p.position(), 1.3)) KotmFx.hit(this, e, dmg(6), true); }));
        }
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource s, float amount) {
        boolean r = super.hurt(s, amount);
        if (r && !level().isClientSide && age() < bristleUntil && s.getDirectEntity() instanceof LivingEntity l && distanceTo(l) < 9) l.hurt(damageSources().thorns(this), 8F);
        return r;
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GOLD;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "the_anglopine";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(ROLLING)) return "roll";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String birthAnim() {
        return "transform_monster";
    }

    @Override
    protected int birthAnimTicks() {
        return 28;
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return getBbWidth() * 2.0F * getBbWidth() * 2.0F + target.getBbWidth();
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        updateSkin();
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition().below()).isEmpty()) carve(3, entityData.get(ROLLING) ? 6 : 7, 3.0F);
        if (entityData.get(ROLLING)) {
            rollTick(target);
            return;
        }
        if (target == null || !target.isAlive()) {
            clock = 0;
            busy = false;
            idleRoar();
            return;
        }
        if (busy) return;
        clock++;
        if (clock == 90 || clock == 130 || clock == 190) sound(SoundEvents.GENERIC_EXPLODE, 2.0F, 0.2F);
        if (clock == 150 || clock == 230) for (int i = 0; i < 5; i++) sound(SoundEvents.THORNS_HIT, 1.0F, 0.2F);
        if (distanceTo(target) <= 5.0D + getBbWidth() / 2) {
            // the original's 5, from the centre, could not be met by anything but a body inside this one
            if (legacyClock()) switch (clock) {
                case 80, 120, 180 -> burst();
                case 140, 220 -> flurry();
                default -> {}
            }
        }
        if (legacyClock() && clock == 300) startRoll();
        if (clock >= 600) clock = 0;
    }

    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "the_anglopine" : hp >= 201.0F ? "the_anglopine_75" : hp >= 151.0F ? "the_anglopine_50" : "the_anglopine_25");
    }

    /** Out of a fight it roars now and then. */
    private void idleRoar() {
        if (roarCooldown <= 0) roarCooldown = 400 + random.nextInt(801);
        if (--roarCooldown <= 0) roar();
    }

    private void roar() {
        play("roar", 50);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 57, 5, false, false, false));
        sound(AnglopineReg.ROAR.get(), 3.0F);
    }

    /** attack2: everything within 6 of it, 26 ticks in, an explosion of particles on each. */
    private void burst() {
        busy = true;
        play("attack2", 30);
        root(26);
        after(26, () -> {
            for (LivingEntity t : foes(6.0D + getBbWidth() / 2)) {
                t.hurt(hit(), 25.0F);
                server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 20, 1.0D, 1.0D, 1.0D, 0.3D);
                level().playSound(null, t.blockPosition(), SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.8F);
            }
            busy = false;
        });
    }

    /** attack3: from 26 ticks in, 15 stabs at the target two ticks apart; a shield stops each. */
    private void flurry() {
        busy = true;
        play("attack3", 39);
        root(71);
        after(26, () -> {
            for (int i = 0; i < 15; i++) after(i * 2, this::stab);
            after(45, () -> busy = false);
        });
    }

    private void stab() {
        LivingEntity t = getTarget();
        if (t == null || distanceTo(t) > 7.0F + getBbWidth() / 2 || t.isBlocking()) return;
        t.invulnerableTime = 0;   // the original's 5 a stab, which vanilla's hit timer would turn into two stabs out of 15
        t.hurt(hit(), 5.0F);
        server().sendParticles(ParticleTypes.ENCHANTED_HIT, t.getX(), t.getY() + 1.0D, t.getZ(), 5, 0.3D, 0.3D, 0.3D, 0.1D);
        level().playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F + random.nextFloat() * 0.3F);
    }

    private void startRoll() {
        busy = true;
        rollTime = 0;
        getNavigation().stop();
        play("transform_roll", 27);
        after(20, () -> entityData.set(ROLLING, true));
    }

    /** Ten seconds rolling at the target, 2 damage a tick to all it touches. */
    private void rollTick(LivingEntity target) {
        rollTime++;
        getNavigation().stop();
        if (target != null) {
            Vec3 d = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ()).normalize();
            setDeltaMovement(d.x * ROLL_SPEED, getDeltaMovement().y, d.z * ROLL_SPEED);
            setYRot((float) (Math.atan2(d.z, d.x) * 180.0D / Math.PI) - 90.0F);
            yBodyRot = getYRot();
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.2D), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator())) {
            v.hurt(hit(), 2.0F);
            v.push((v.getX() - getX()) * 0.5D, 0.4D, (v.getZ() - getZ()) * 0.5D);
            v.hurtMarked = true;
        }
        if (rollTime >= ROLL_TICKS) {
            entityData.set(ROLLING, false);
            busy = false;
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            play("transform_monster", 28);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AnglopineReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return AnglopineReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AnglopineReg.DEAD.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(AnglopineReg.WALK.get(), 10.0F, 1.0F);
    }
}
