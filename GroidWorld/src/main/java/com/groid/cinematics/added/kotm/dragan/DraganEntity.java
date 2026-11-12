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
     * GROID: the combat brain's moves (KotmBeast.Attack): its own swipe, impale, buzzsaw, whirl, shotgun laser and flying charge; saber crescents, a blade storm of crescents all round and an impaling lunge up close; its pink beam (Ben's Titans' evolved Dagonzilla beam), a dive bomb and homing orbs at range; below half health, a pink mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.melee("saber_dance", 10, 9, 70, 40, t -> { for (int i = 0; i < 3; i++) { int n = i; after(n * 10, () -> { faceNow(t); play("k_swipe", 12); slashFan(t, 3, 40, 2.5, 7, 22); if (n == 2) lungeAt(t, 2, 1.6, 3, 20); }); } }));
        a.add(Attack.ranged("rift_cut", 8, 48, 7, 150, 40, t -> riftCut(t)));
        a.add(Attack.ranged("thousand_cuts", 0, 66, 7, 420, 90, t -> thousandCuts(t)).rage());
        // third wave: through a portal to strike from behind, the pink beam swept round, pink lightning, a guard that bursts.
        a.add(Attack.ranged("portal_strike", 8, 60, 1, 180, 50, t -> { play("k_brace", 30); blink(t, 18, () -> { play("k_swipe", 24); after(8, () -> slashFan(t, 3, 50, 4, 10, 30)); }); }));
        a.add(Attack.ranged("pink_sweep", 0, 36, 1, 240, 60, t -> { play("k_breath", 60); spinBeam(2.4, 7.0, 14, 60, 1.1F, 36, 50, 6.5F); }));
        a.add(Attack.ranged("pink_storm", 8, 60, 1, 180, 40, t -> { play("k_rise", 40); lightning(t, 6, 7, 5, 26, 2); }));
        a.add(Attack.ranged("saber_guard", 0, 64, 2, 400, 64, t -> { play("k_brace", 64); root(64); shield(60, 32); }).rage());
        // signature: the saber dragon. Its sabers flung out and back, a fan of beams that grids the ground, and pink beams called down from the sky.
        a.add(Attack.ranged("saber_boomerang", 6, 40, 1, 120, 40, t -> {
            play("k_swipe", 24);
            after(8, () -> slashFan(t, 2, 16, 4, 10, 26));
            after(30, () -> { LivingEntity tt = getTarget(); if (tt != null) { Vec3 back = tt.position().add(tt.position().subtract(position()).normalize().scale(4)).add(0, 3, 0);
                float yaw = (float) (Mth.atan2(getZ() - back.z, getX() - back.x) * Mth.RAD_TO_DEG) - 90F;
                KotmFx.slash(this, back, yaw, 10, 70, 1.4F, 40, dmg(24), palette()); KotmFx.slash(this, back, yaw, 10, -70, 1.4F, 40, dmg(24), palette()); } });
        }));
        a.add(Attack.ranged("laser_grid", 6, 50, 1, 180, 46, t -> {
            faceNow(t);
            play("k_breath", 60);
            root(46);
            after(10, () -> { for (int i = -2; i <= 2; i++) KotmFx.beam(this, 2.0, 6.0, 4, 34, 0.55F, 50, dmg(30), 0.4F, palette()).fixed(ahead(2, 6, 0), getYRot() + i * 16, 22); });
        }));
        a.add(Attack.ranged("pink_sky", 8, 60, 1, 200, 50, t -> { play("k_rise", 50); skyBeams(t, 5, 7, 7, 1.3F, 48, 36); }));
        a.add(Attack.melee("swipe", 8, 1, 40, 34, t -> { faceNow(t); swipe(); }));
        a.add(Attack.melee("impale", 8, 1, 50, 30, t -> { faceNow(t); impale(); }));
        a.add(Attack.melee("buzzsaw", 8, 1, 100, 45, t -> { faceNow(t); buzzsaw(); }));
        a.add(Attack.melee("whirl", 10, 1, 220, 102, t -> whirl()));
        a.add(Attack.melee("saber_crescents", 12, 1, 60, 24, t -> { play("k_swipe", 24); after(8, () -> slashFan(t, 3, 40, 4, 9, 24)); }));
        a.add(Attack.melee("blade_storm", 10, 1, 110, 26, t -> { play("k_spin", 26); after(6, () -> spinFor(14)); after(9, () -> slashRing(10, 3, 8, 24)); }));
        a.add(Attack.ranged("impale_lunge", 4, 22, 1, 90, 24, t -> { play("k_lunge", 24); lungeAt(t, 8, 2.0, 4, 30); }));
        a.add(Attack.ranged("pink_beam", 8, 56, 1, 200, 60, t -> { play("k_breath", 60); beamAt(2.4, 7.0, 14, 60, 1.3F, 60, 60, 2.0F); }));
        a.add(Attack.ranged("laser", 14, 60, 1, 260, 80, t -> laser()));
        a.add(Attack.ranged("dive_bomb", 14, 46, 1, 180, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 12, 6, 40))));
        a.add(Attack.ranged("homing_orbs", 10, 60, 1, 160, 50, t -> { play("k_cast", 50); for (int i = 0; i < 5; i++) { int k = i; after(8 + i * 6, () -> shoot(t, ahead(1, 9, (k - 2) * 1.2), 0.8F, 0.8F, 16, 3, 0.06)); } }));
        a.add(Attack.ranged("charge", 18, 70, 1, 240, 40, t -> startCharge()));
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
        return 1.0D;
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** An annihilation gate opens on it and another behind the target; it steps through and cuts down. */
    private void riftCut(LivingEntity t) {
        prop("dragan/portal", position().add(0, getBbHeight() * 0.5, 0), getBbHeight() * 0.7F, getYRot(), 30, true);
        Vec3 behind = t.position().add(t.getLookAngle().multiply(-1, 0, -1).normalize().scale(4));
        prop("dragan/portal", behind.add(0, getBbHeight() * 0.5, 0), getBbHeight() * 0.7F, t.getYRot(), 30, true);
        after(10, () -> { teleportTo(behind.x, behind.y, behind.z); faceNow(t); play("k_slam", 30);
            after(8, () -> { KotmFx.slash(this, ahead(1, 3, 0), getYRot(), 14, 90, 1.5F, 40, dmg(40), palette()); hitAt(ahead(3, 1, 0), 4, dmg(30), 1.2, 0.8); }); });
    }

    /** Four gate-steps round the target, a fan of sabers from each, then it falls on it from a gate above. */
    private void thousandCuts(LivingEntity t) {
        for (int i = 0; i < 4; i++) {
            int n = i;
            after(n * 16, () -> { LivingEntity tt = getTarget(); if (tt == null) return;
                double a2 = Math.PI / 2 * n; Vec3 at = tt.position().add(Math.cos(a2) * 7, 0, Math.sin(a2) * 7);
                prop("dragan/portal", at.add(0, getBbHeight() * 0.5, 0), getBbHeight() * 0.7F, 0, 20, true);
                after(4, () -> { teleportTo(at.x, at.y, at.z); faceNow(tt); play("k_swipe", 12); slashFan(tt, 5, 80, 2.5, 8, 24); }); });
        }
        after(68, () -> { LivingEntity tt = getTarget(); if (tt == null) return; Vec3 top = tt.position().add(0, 14, 0);
            prop("dragan/portal", top, getBbHeight(), 0, 30, true);
            after(6, () -> { teleportTo(top.x, top.y, top.z); setDeltaMovement(0, -3, 0); hasImpulse = true; });
            after(14, () -> { hitAt(position(), 8, dmg(55), 1.6, 1.2); KotmFx.crater(server(), position(), 4, 24); KotmFx.shake(server(), position(), 60, 2F, 20); }); });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"saber_thrust", "attack", "1.3", "0.5", "bite"},
                {"saber_cleave", "attack2", "1.7", "0.55", "slam"},
                {"saber_sweep", "attack3", "1.3", "0.5", "swipe"},
                {"twin_slash", "attack4", "1.3", "0.5", "swipe"},
                {"whirl", "attack5", "2.2", "0.5", "around"}
        };
    }
}
