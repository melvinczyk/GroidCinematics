package com.groid.cinematics.added.kotm.vissiyah;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Vissiyah, from Kaiju Calamity's boss form by kodyd: a 500 tick clock while it hunts, regeneration every 12 seconds, the end of the chain {@link VissiyahPhase} hatches. The tamed form's
 * beam and the rider's sky blasts go to the AI. The beam stops at its first solid block (the original set off a power 12 blast on all of its 90 steps each tick, too slow to keep), and aims at the
 * target (it had a rider's look). Not ported: taming, riding, flight (only a rider flew it), the red fog (it read a flag no client ever had), the camera shake, the drops, the theme.
 */
public class VissiyahEntity extends KotmBeast {
    private int clock;
    private int regen;
    private int beam;

    public VissiyahEntity(EntityType<? extends VissiyahEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1995;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1750.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 36.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("sweep", this::sweep);
        moves.put("roar", this::roar);
        moves.put("skyblasts", this::skyBlasts);
        moves.put("slam", this::slam);
        moves.put("beam", this::startBeam);
        moves.put("quake", this::quake);
    }

    /**
     * GROID: the last of her line (docs/KOTM_OVERHAUL.md). A ground fight and an air fight in turns: her own sweep, slam and quake, her tail for whoever is
     * behind her, a wing buffet that only throws; the breath and the sky blasts; the strafing run (she flies the field over the target breathing straight
     * down, the lane left burning, and lands on it); the spines of her tail loosed in a fan and called back through whatever stands between; her brood;
     * and the mending, a heal that 60 damage breaks, leaving her open.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("sweep", 10, 4, 60, 40, t -> { faceNow(t); sweep(); }).when(this::before).then("slam"));
        a.add(Attack.melee("slam", 10, 3, 80, 26, t -> { faceNow(t); slam(); }).when(this::before));
        a.add(Attack.melee("quake", 12, 2, 120, 30, t -> quake()));
        a.add(Attack.melee("tail_lash", 14, 12, 60, 26, t -> { play("attack_3", 25); after(10, () -> { strike(ahead(-8, 1, 0), 8.5, 34, 2.4, 0.8); KotmFx.shake(server(), position(), 30, 0.9F, 8); }); }).when(t -> !before(t)));
        a.add(Attack.melee("wing_buffet", 16, 4, 140, 40, t -> { play("k_brace", 40); after(28, () -> { sound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, 6F, 0.5F); for (LivingEntity v : KotmFx.around(level(), this, position(), 18)) KotmFx.fling(v, position(), 3.2, 0.9); }); }));
        a.add(Attack.ranged("atomic_breath", 6, 64, 6, 220, 92, t -> { play("k_breath", 92); beamAt(3.6, 9.4, 18, 92, 2.0F, 72, 80, 1.3F); sound(VissiyahReg.ROAR.get(), 5F, 0.8F); }));
        a.add(Attack.ranged("sky_blasts", 10, 50, 2, 240, 120, t -> skyBlasts()));
        a.add(Attack.ranged("strafing_run", 8, 60, 7, 200, 80, this::strafe));
        a.add(Attack.ranged("tail_spines", 6, 44, 6, 150, 40, this::tailSpines).when(t -> spines.isEmpty()));
        a.add(Attack.ranged("brood", 0, 50, 3, 500, 40, t -> { play("roar", 40); for (int i = 0; i < 3; i++) after(10 + i * 5, () -> { var h = VissiyahReg.ONE.get().create(level()); if (h != null) { h.moveTo(ahead(3, 0, (random.nextDouble() - 0.5) * 8)); h.setTarget(t); level().addFreshEntity(h); } }); }));
        a.add(Attack.ranged("mending", 0, 64, 6, 600, 84, t -> { mending = 80; mendHurt = 0; play("k_brace", 64); root(80); sound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE, 5F, 0.5F); }).when(t -> getHealth() < getMaxHealth() * 0.7F));
        a.add(Attack.ranged("scorched_sky", 8, 60, 8, 320, 170, t -> { strafe(t); after(84, () -> { LivingEntity tt = getTarget(); if (tt != null) strafe(tt); }); }).rage());
    }

    private int strafe, mending;
    private float mendHurt;
    private Vec3 strafeDir = Vec3.ZERO;
    private final java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> spines = new java.util.ArrayList<>();

    private boolean before(LivingEntity t) {
        return Math.abs(bearing(t)) < 90;
    }

    @Override
    protected boolean brainFree() {
        return strafe <= 0 && mending <= 0;
    }

    private void strafe(LivingEntity t) {
        faceNow(t);
        strafeDir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        strafe = 70;
        play("fly", 40);
        after(38, () -> { if (strafe > 0) play("fly", 40); });
        KotmFx.lane(this, position(), getYRot(), distanceTo(t) + 22, 6, 16, palette());
        sound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, 6F, 0.5F);
        sound(VissiyahReg.ROAR.get(), 4F, 1.1F);
    }

    /** Seven spines of her tail in a fan (attack_4). They stand where they land; three and a half seconds on she calls them back, and they come through whatever is in the way. */
    private void tailSpines(LivingEntity t) {
        faceNow(t);
        play("attack_4", 40);
        after(12, () -> {
            for (int i = -3; i <= 3; i++) {
                Vec3 to = t.position().add(ahead(0, 0, i * 3.2).subtract(position()));
                spines.add(toss("tail_spine", ahead(-2, 7, i * 0.8), to, 1.3, 0.05, 2.6F, 200)
                        .hit(1.2, (p, e) -> KotmFx.hit(this, e, dmg(18), false))
                        .land(p -> level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.TRIDENT_HIT_GROUND, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.6F)));
            }
            sound(net.minecraft.sounds.SoundEvents.TRIDENT_THROW, 5F, 0.5F);
        });
        after(82, () -> {
            sound(VissiyahReg.ROAR.get(), 3F, 1.4F);
            for (var p : spines) {
                if (p.isRemoved()) continue;
                p.setPos(p.getX(), p.getY() + 1.2, p.getZ());
                p.hit(1.6, (q, e) -> { if (KotmFx.hit(this, e, dmg(24), false)) KotmFx.fling(e, q.position(), 0.9, 0.4); })
                        .land(net.minecraft.world.entity.Entity::discard)
                        .tick(q -> { if (q.distanceToSqr(this) < 30 || q.tickCount % 60 == 59) q.discard(); })
                        .falling(0).relaunch(position().add(0, 5, 0).subtract(p.position()).normalize().scale(1.5));
            }
            spines.clear();
        });
    }

    private void overhaulTick(LivingEntity t) {
        spines.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (mending > 0) {
            if (mending % 5 == 0) server().sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, getX(), getY() + 8, getZ(), 3, 2.5, 2.5, 2.5, 0);
            if (--mending == 0) { heal(getMaxHealth() * 0.08F); sound(net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT, 5F, 0.7F); }
        }
        if (strafe <= 0) return;
        strafe--;
        fallDistance = 0;
        if (strafe > 56) {                                  // up
            setNoGravity(true);
            setDeltaMovement(strafeDir.x * 0.2, 0.95, strafeDir.z * 0.2);
        } else if (strafe > 10) {                           // across, breathing down
            setDeltaMovement(strafeDir.x * 1.1, 0, strafeDir.z * 1.1);
            if (strafe % 3 == 0) {
                Vec3 g = new Vec3(getX(), KotmFx.groundY(level(), getX(), getY(), getZ()), getZ());
                KotmFx.zone(this, g, 3.4, 160, 3, 8, palette());
                for (LivingEntity v : KotmFx.around(level(), this, g, 4)) { if (KotmFx.hit(this, v, dmg(18), true)) v.setSecondsOnFire(5); }
                for (double y = g.y; y < getY() + 6; y += 1.5) server().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, getX(), y, getZ(), 8, 0.8, 0.6, 0.8, 0.05);
                sound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 4F, 0.5F);
            }
        } else {                                            // down, and the slam where she lands
            setNoGravity(false);
            setDeltaMovement(strafeDir.x * 0.3, -1.2, strafeDir.z * 0.3);
            if (strafe == 0 || onGround()) { strafe = 0; slam(); strike(position(), 8, 36, 2.0, 0.8); KotmFx.crater(server(), position(), 4, 16); KotmFx.shake(server(), position(), 50, 1.6F, 20); }
        }
        hasImpulse = true;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource s, float amount) {
        boolean r = super.hurt(s, amount);
        if (r && !level().isClientSide && mending > 0 && (mendHurt += amount) >= 60) {      // the mending broken
            mending = 0;
            expose(80);
            play("hurt", 20);
            sound(VissiyahReg.ROAR.get(), 4F, 1.6F);
        }
        return r;
    }

    @Override
    public FxPalette palette() {
        return FxPalette.RED;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "des_four";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!onGround()) return "fly";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String deathAnim() {
        return "hurt";
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.EXPLOSION) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(4, 11, 3.0F);
        if (++regen == 80) {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 3));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 1));
        } else if (regen == 240) {
            regen = 0;
        }
        if (beam > 0) beamTick();
        if (!isAggressive()) return;
        clock++;
        if (legacyClock()) switch (clock) {
            case 144 -> sweep();
            case 192 -> roar();
            case 288 -> slam();
            case 340 -> skyBlasts();
            case 440 -> startBeam();
            case 500 -> {
                quake();
                clock = 0;
            }
            default -> {}
        }
    }

    private void throwFrom(LivingEntity t, double horizontal, double vertical) {
        Vec3 d = t.position().subtract(position()).normalize();
        fling(t, d.x * horizontal * 0.5D, d.y * horizontal * 0.5D + vertical, d.z * horizontal * 0.5D);
    }

    /** attack_2: throws the target. */
    private void sweep() {
        play("attack_2", 40);
        after(10, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive()) return;
            throwFrom(t, 3.0D, 0.5D);
            server().sendParticles(ParticleTypes.ENCHANTED_HIT, t.getX(), t.getY() + 1.0D, t.getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** Roars: wither on the target, regeneration and strength to itself. */
    private void roar() {
        play("roar", 160);
        LivingEntity t = getTarget();
        if (t != null) t.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0));
        after(30, () -> sound(VissiyahReg.ROAR.get(), 1.0F));
    }

    /** attack_3: 12 and thrown to all within 12, 12 ticks in. */
    private void slam() {
        play("attack_3", 25);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6, false, false));
        after(12, () -> {
            for (LivingEntity t : foes(12.0D)) {
                t.hurt(hit(), 12.0F);
                throwFrom(t, 3.0D, 3.0D);
            }
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** attack_4: throws all within 20 skyward. */
    private void quake() {
        play("attack_4", 40);
        for (LivingEntity t : foes(20.0D)) throwFrom(t, 3.0D, 3.0D);
    }

    /** ability_fly (the rider's): small blasts just in front of it for almost four seconds. */
    private void skyBlasts() {
        play("ability_fly", 120);
        root(95);
        after(20, () -> {
            for (int i = 0; i < 75; i += 2) {
                after(i, () -> {
                    Vec3 l = getLookAngle();
                    blast(getX() + l.x * 4.0D, getY() + l.y * 4.0D, getZ() + l.z * 4.0D, 4.0F);
                });
            }
        });
    }

    /** ability (the tamed form's): three seconds of beam, 90 long, 30 magic a touch, burning what it lands on. */
    private void startBeam() {
        play("ability", 120);
        root(60);
        sound(VissiyahReg.ROAR.get(), 1.0F);
        beam = 60;
    }

    private void beamTick() {
        beam--;
        LivingEntity t = getTarget();
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = t != null ? t.getEyePosition(1.0F).subtract(eye).normalize() : getLookAngle().normalize();
        ServerLevel s = server();
        for (double d = 0.0D; d <= 90.0D; d++) {
            Vec3 p = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 0.5D, p.y - 0.5D, p.z - 0.5D, p.x + 0.5D, p.y + 0.5D, p.z + 0.5D), e -> e != this && !(e instanceof KotmBeast))) {
                e.hurt(damageSources().magic(), 30.0F);
            }
            if (d > 6.0D && !level().getBlockState(BlockPos.containing(p)).isAir()) {
                if (beam % 2 == 0) blast(p.x, p.y, p.z, 12.0F);
                break;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return VissiyahReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return VissiyahReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return VissiyahReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(VissiyahReg.WALK.get(), 0.15F, 1.0F);
    }
}
