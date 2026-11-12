package com.groid.cinematics.added.kotm.grugantuar;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Grugantuar (KOTM Grugantuar by Kody P). The original's AI timer, its numbers and its beam are kept; the moves only a rider could start (the three heavy sweeps, the jump, the
 * block) are given to the AI, so no animation is lost. Not ported: taming, riding, the totem, the upgrades (Anglopine skins), the iron and iron block healing.
 */
public class GrugantuarEntity extends KotmBeast {
    private static final int CYCLE = 519;
    private static final float MAX_HEALTH = 900.0F;

    private int clock;
    private int blockCooldown;
    private int blocking;

    public GrugantuarEntity(EntityType<? extends GrugantuarEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.moveControl = new com.groid.cinematics.added.kotm.SlowRotMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.22D).add(Attributes.MAX_HEALTH, MAX_HEALTH).add(Attributes.ARMOR, 12.0D).add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.ATTACK_DAMAGE, 34.0D).add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.ATTACK_KNOCKBACK, 0.5D).add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("smash", this::smash);
        moves.put("uppercut", this::uppercut);
        moves.put("push", this::push);
        moves.put("beam", this::beam);
        moves.put("sweep", () -> sweep(40, false, false, false, "attack5"));
        moves.put("launch", () -> sweep(30, true, false, false, "attack6"));
        moves.put("drive", () -> sweep(45, false, true, false, "attack7"));
        moves.put("shove", () -> sweep(25, false, false, true, "attack7"));
        moves.put("jump", this::jump);
        moves.put("block", this::block);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): its own smash, uppercut, push, rail sweeps, jump and eye beam; a ground pound, a shock stomp of spikes and a piston lunge up close; the rail cannon (a green Tremorzilla beam from its eyes), a missile volley and a rocket leap at range; below half health, a reactor overload called down as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.melee("piston_uppercut", 9, 8, 80, 30, t -> move("k_swipe", 28, 12, () -> { if (distanceTo(t) < getBbWidth() * 0.5 + 6) { KotmFx.hit(this, t, dmg(30), true); KotmFx.fling(t, position(), 0.6, 2.4); KotmFx.blast(this, t.position().add(0, 1, 0), 3.5, 0, false, palette()); sound(net.minecraft.sounds.SoundEvents.PISTON_EXTEND, 6F, 0.5F); } })));
        a.add(Attack.ranged("tesla_cage", 6, 40, 6, 160, 40, t -> { play("k_cast", 40); Vec3 c = t.position(); for (int i = 0; i < 4; i++) { double a2 = Math.PI / 2 * i; Vec3 p = c.add(Math.cos(a2) * 6, 0, Math.sin(a2) * 6); KotmFx.pillar(this, p, 6, 1.2F, 10, dmg(10)); after(14 + i * 3, () -> teslaBurst(p.add(0, 5, 0), 7, dmg(18))); } }));
        a.add(Attack.ranged("reactor_vent", 0, 24, 5, 200, 50, t -> { play("k_brace", 50); root(40); for (int i = 0; i < 6; i++) after(6 + i * 6, () -> { double a2 = random.nextDouble() * Math.PI * 2; KotmFx.zone(this, position().add(Math.cos(a2) * 8, 0, Math.sin(a2) * 8), 4, 140, 1, dmg(4), palette()); KotmFx.blast(this, position().add(0, getBbHeight(), 0), 3, dmg(10), false, palette()); }); }));
        a.add(Attack.ranged("missile_storm", 10, 64, 7, 160, 56, t -> missileStorm(t)));
        // third wave: tesla arcs off its reactor, homing missiles out of the rails, a grab-and-slam, an energy shield that bursts.
        a.add(Attack.melee("tesla_burst", 16, 1, 120, 30, t -> { play("k_cast", 30); after(10, () -> teslaBurst(ahead(0, 5, 0), 18, 22)); after(18, () -> teslaBurst(ahead(0, 5, 0), 18, 16)); }));
        a.add(Attack.ranged("homing_missiles", 8, 64, 1, 160, 48, t -> { play("k_mortar", 48); root(48); for (int i = 0; i < 8; i++) { int k = i; after(10 + i * 4, () -> shoot(t, ahead(-1.5, 9.5, k % 2 == 0 ? 1.3 : -1.3), 0.7F, 0.55F, 14, 2.5F, 0.09)); } }));
        a.add(Attack.melee("grab_slam", 6, 1, 140, 46, t -> { play("k_grab", 44); if (!grab(t, 5, 6, 30, 30)) return; after(31, () -> KotmFx.wave(this, position(), 14, 1.0, 2.2, dmg(18), palette())); }));
        a.add(Attack.ranged("energy_shield", 0, 64, 2, 400, 64, t -> { play("k_brace", 64); root(64); shield(60, 30); }).rage());
        // signature: the guns on its back. The rails swing over its shoulders and fire twin green beams; tilted up, they shell the target;
        // it tears up the ground and hurls it; its reactor bursts, leaving the ground poisoned round it.
        a.add(Attack.ranged("rail_lasers", 6, 60, 1, 200, 80, t -> {
            faceNow(t);
            play("k_rails", 80);
            root(80);
            after(12, () -> {
                KotmFx.beam(this, 1.7, 5.6, 6, 66, 0.9F, 60, dmg(45), 1.8F, palette()).side(1.3);
                KotmFx.beam(this, 1.7, 5.6, 6, 66, 0.9F, 60, dmg(45), 1.8F, palette()).side(-1.3);
            });
            for (int i = 12; i < 78; i += 2) after(i, () -> { LivingEntity tt = getTarget(); if (tt != null) faceSlow(tt, 2.2F); });
        }));
        a.add(Attack.ranged("rail_mortar", 8, 56, 1, 160, 48, t -> {
            play("k_mortar", 48);
            root(48);
            for (int i = 0; i < 8; i++) { int k = i; after(10 + i * 4, () -> lob(t, ahead(-1.5, 9, k % 2 == 0 ? 1.3 : -1.3), 1, 9, 0.9F, 20, 3.5F)); }
        }));
        a.add(Attack.ranged("boulder_hurl", 6, 44, 1, 140, 38, t -> { faceNow(t); play("k_throw", 38); root(30); boulderAt(t, 22, 7, 1.6F, 34, 5, KotmFx.ground(level(), position())); }));
        a.add(Attack.melee("reactor_burst", 12, 1, 220, 50, t -> {
            play("k_cast", 50);
            root(50);
            after(20, () -> { KotmFx.zone(this, position(), 10, 200, 1, 8, palette()); for (int i = 0; i < 3; i++) { int k = i; after(k * 8, () -> KotmFx.wave(this, position(), 14 + k * 6, 1.0, 2.4, dmg(20), palette())); } });
        }));
        a.add(Attack.melee("smash", 7, 1, 40, 16, t -> { faceNow(t); smash(); }));
        a.add(Attack.melee("uppercut", 7, 1, 60, 36, t -> { faceNow(t); uppercut(); }));
        a.add(Attack.melee("push", 7, 1, 70, 31, t -> { faceNow(t); push(); }));
        a.add(Attack.melee("launch", 8, 1, 90, 30, t -> { faceNow(t); sweep(30, true, false, false, "attack6"); }));
        a.add(Attack.melee("ground_pound", 10, 1, 70, 36, t -> { faceNow(t); play("k_slam", 36); slamAt(ahead(4, 0, 0), 15, 4.5, 34, 14); }));
        a.add(Attack.melee("shock_stomp", 12, 1, 110, 30, t -> move("k_stomp", 30, 14, () -> { KotmFx.wave(this, position(), 18, 1.0, 2.4, dmg(24), palette()); spikeLine(t, 7, 2.6, 2, 5, 22); })));
        a.add(Attack.ranged("piston_lunge", 4, 20, 1, 90, 24, t -> { play("k_lunge", 24); lungeAt(t, 8, 1.9, 4, 32); }));
        a.add(Attack.ranged("eye_beam", 8, 40, 1, 260, 121, t -> beam()));
        a.add(Attack.ranged("rail_cannon", 6, 56, 1, 200, 64, t -> { play("k_breath", 64); beamAt(1.4, 5.3, 14, 64, 1.1F, 56, 55, 2.2F); }));
        a.add(Attack.ranged("missile_volley", 10, 56, 1, 160, 50, t -> { play("k_cast", 50); for (int i = 0; i < 3; i++) after(10 + i * 10, () -> lob(t, ahead(0, 6.5, 0), 3, 10, 0.9F, 18, 3.5F)); }));
        a.add(Attack.ranged("rocket_leap", 14, 44, 1, 180, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 9, 6, 38))));
        a.add(Attack.ranged("overload", 0, 64, 7, 400, 52, t -> { play("k_cast", 50); after(20, () -> nukeAt(t, ahead(1, 8, 0), 11, 55)); }).rage());
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GREEN;
    }

    @Override
    protected String roarAnim() {
        return "summoned";
    }

    @Override
    protected String defaultTexture() {
        return "grugantuar";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (blocking > 0) return moving ? "block_walk" : "block";
        if (moving && isAggressive()) return "run";
        return super.loopAnim(moving);
    }

    @Override
    protected String deathAnim() {
        return "dead";
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected String birthAnim() {
        return "summoned";
    }

    @Override
    protected int birthAnimTicks() {
        return 65;
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) sound(GrugantuarReg.ATTACK.get(), 1.5F);
        return hit;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 36.0D;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || s.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud
                || s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.EXPLOSION)
                || s.is(DamageTypes.DRAGON_BREATH) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, amount);
        // the rider's block, given to the AI: a heavy hit below half health raises the guard
        if (r && amount >= 15.0F && blockCooldown <= 0 && getHealth() < getMaxHealth() / 2 && !level().isClientSide) block();
        return r;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        updateSkin();
        tickGuard();
        if (blockCooldown > 0) blockCooldown--;
        carve();
        if (target == null || !target.isAlive()) {
            clock = Math.max(0, clock - 2);
            return;
        }
        // the original's clock: fast in reach, slowly at a distance; each move fires once on its tick
        double d = distanceTo(target);
        boolean advance = d <= 8.0D || (d <= 16.0D ? random.nextFloat() < 0.25F : random.nextFloat() < 0.05F);
        if (!advance) return;
        clock = clock + 1 >= CYCLE ? 0 : clock + 1;
        if (legacyClock()) switch (clock) {
            case 84, 393 -> smash();
            case 120, 471 -> uppercut();
            case 144, 435 -> push();
            case 223 -> beam();
            case 40, 300 -> sweepRoll();
            case 340 -> { if (d > 8.0D) jump(); }
            default -> {}
        }
    }

    /** The damage states, on the original's health lines. */
    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 300.0F ? "grugantuar" : hp >= 101.0F ? "grugantuar75" : hp >= 51.0F ? "grugantuar50" : "grugantuar25");
    }

    /** The original's grugair template: every half second it clears 5 wide, soft blocks only here. */
    private void carve() {
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(2, 7, 3.0F);
    }

    private void smash() {
        play("attack2", 15);
        sound(GrugantuarReg.SMASH.get(), 1.0F);
        after(11, () -> {
            double x = getX(), y = getY(), z = getZ();
            sound(SoundEvents.GENERIC_EXPLODE, 1.5F);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.EXPLOSION, x, y + 0.1D, z, 80, 2.5D, 0.2D, 2.5D, 0.05D);
            s.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), x, y + 0.1D, z, 120, 3.0D, 0.4D, 3.0D, 0.15D);
            for (int i = 0; i < 40; i++) {
                double a = Math.toRadians(i * 9);
                s.sendParticles(ParticleTypes.CLOUD, x + Math.cos(a) * 6.0D, y + 0.1D, z + Math.sin(a) * 6.0D, 2, 0.1D, 0.05D, 0.1D, 0.01D);
            }
            for (LivingEntity t : foes(6.0D)) {
                t.hurt(hit(), 40.0F);
                double dx = t.getX() - x, dz = t.getZ() - z, dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 0.0D) fling(t, dx / dist * 1.8D, 0.6D, dz / dist * 1.8D);
                s.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
            }
        });
    }

    private void uppercut() {
        play("attack3", 36);
        root(30);
        sound(GrugantuarReg.UPPERCUT.get(), 1.5F);
        after(30, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            double dx = getX() - t.getX(), dz = getZ() - t.getZ();
            if (Math.sqrt(dx * dx + dz * dz) > 6.0D) return;   // the original's 4, from its centre: too short for a body this wide
            sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.5F);
            sound(SoundEvents.GENERIC_EXPLODE, 0.7F);
            t.hurt(hit(), 40.0F);
            fling(t, t.getDeltaMovement().x, 1.15D, t.getDeltaMovement().z);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 35, 0.6D, 0.8D, 0.6D, 0.2D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, t.getX(), t.getY() + 1.0D, t.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.15D);
        });
    }

    private void push() {
        play("attack4", 31);
        sound(GrugantuarReg.PUSH.get(), 1.5F);
        after(22, () -> {
            LivingEntity t = getTarget();
            if (t == null || distanceTo(t) > 6.0D) return;
            sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F);
            sound(SoundEvents.GENERIC_EXPLODE, 0.7F);
            t.hurt(hit(), 15.0F);
            double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 0.0D) fling(t, dx / dist * 6.3D, 1.3D, dz / dist * 6.3D);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.CLOUD, t.getX(), t.getY() + 1.0D, t.getZ(), 40, 0.8D, 0.6D, 0.8D, 0.2D);
            s.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.15D);
        });
    }

    /** The rider's left-click sweeps: picked with its odds. */
    private void sweepRoll() {
        double r = random.nextDouble() * 100.0D;
        if (r < 55.0D) sweep(40, false, false, false, "attack5");
        else if (r < 70.0D) sweep(30, true, false, false, "attack6");
        else if (r < 85.0D) sweep(45, false, true, false, "attack7");
        else sweep(25, false, false, true, "attack7");
    }

    private void sweep(int damage, boolean knockup, boolean drive, boolean shove, String anim) {
        play(anim, anim.equals("attack5") ? 15 : 31);
        sound(anim.equals("attack5") ? GrugantuarReg.SMASH.get() : anim.equals("attack6") ? GrugantuarReg.UPPERCUT.get() : GrugantuarReg.PUSH.get(), 1.5F);
        after(10, () -> {
            for (LivingEntity t : foes(5.0D)) {
                if (t.isBlocking()) continue;
                t.hurt(hit(), damage);
                server().sendParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getY(), t.getZ(), 5, 1.0D, 1.0D, 1.0D, 0.6D);
                Vec3 look = getLookAngle();
                if (knockup) fling(t, 0.0D, 0.8D, 0.0D);
                if (drive) fling(t, look.x * 2.0D, look.y * 2.0D + 0.3D, look.z * 2.0D);
                if (shove) fling(t, look.x * 4.0D, look.y * 4.0D, look.z * 4.0D);
            }
        });
    }

    private void jump() {
        if (!onGround()) return;
        play("jump", 48);
        setDeltaMovement(getDeltaMovement().add(0.0D, 1.6D, 0.0D));
        hasImpulse = true;
    }

    /** The original's block: armour 50 and toughness 50, resistance, in the block loop; three seconds here (a rider held it). */
    private void block() {
        blocking = 60;
        blockCooldown = 400;
        setGuard(50.0D, 50.0D);
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 5, false, false));
    }

    private void tickGuard() {
        if (blocking > 0 && --blocking == 0) setGuard(12.0D, 0.0D);
    }

    private void setGuard(double armor, double toughness) {
        getAttribute(Attributes.ARMOR).setBaseValue(armor);
        getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(toughness);
    }

    /** The beam: 5 seconds of charge, then a triple line to the target, poison and wither along it, explosions along it and a crater where it lands. */
    private void beam() {
        LivingEntity first = getTarget();
        if (first == null) return;
        play("ability", 121);
        root(100);
        sound(GrugantuarReg.ABILITY.get(), 1.0F);
        after(100, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            double bx = getX(), by = getY() + 8.0D, bz = getZ();
            double tx = t.getX(), ty = t.getY(), tz = t.getZ();
            double dx = tx - bx, dy = ty + 1.0D - by, dz = tz - bz;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist == 0.0D) return;
            dx /= dist; dy /= dist; dz /= dist;
            double sx = -dz * 2.5D, sz = dx * 2.5D;
            sound(SoundEvents.WARDEN_SONIC_BOOM, 4.0F);
            ServerLevel s = server();
            for (double i = 0.0D; i <= 22.0D; i += 0.5D) {
                double cx = bx + dx * i, cy = by + dy * i, cz = bz + dz * i;
                s.sendParticles(ParticleTypes.END_ROD, cx + sx, cy, cz + sz, 8, 0.4D, 0.4D, 0.4D, 0.02D);
                s.sendParticles(ParticleTypes.END_ROD, cx - sx, cy, cz - sz, 8, 0.4D, 0.4D, 0.4D, 0.02D);
                s.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 14, 0.8D, 0.8D, 0.8D, 0.03D);
                s.sendParticles(ParticleTypes.GLOW, cx, cy, cz, 5, 0.6D, 0.6D, 0.6D, 0.01D);
                if (i >= 8.0D) {
                    s.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 15, 1.2D, 1.2D, 1.2D, 0.03D);
                    s.sendParticles(ParticleTypes.LAVA, cx, cy, cz, 10, 0.8D, 0.8D, 0.8D, 0.02D);
                }
                if (i > 6.0D && i % 3.0D == 0.0D) blast(cx, cy, cz, 2.5F);
                if (i <= 18.0D) {
                    for (LivingEntity l : foes(cx, cy, cz, 2.5D)) {
                        l.addEffect(new MobEffectInstance(MobEffects.POISON, 140, 2));
                        l.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                    }
                }
            }
            blast(tx, ty, tz, 16.0F);
            blast(tx, ty, tz, 12.0F);
            blast(tx + 4.0D, ty, tz, 7.0F);
            blast(tx - 4.0D, ty, tz, 7.0F);
            blast(tx, ty, tz + 4.0D, 7.0F);
            blast(tx, ty, tz - 4.0D, 7.0F);
            s.sendParticles(ParticleTypes.EXPLOSION_EMITTER, tx, ty, tz, 10, 2.0D, 2.0D, 2.0D, 0.01D);
            s.sendParticles(ParticleTypes.FLAME, tx, ty, tz, 500, 5.0D, 3.0D, 5.0D, 0.08D);
            s.sendParticles(ParticleTypes.END_ROD, tx, ty, tz, 250, 4.0D, 4.0D, 4.0D, 0.04D);
            s.sendParticles(ParticleTypes.LAVA, tx, ty, tz, 250, 3.0D, 3.0D, 3.0D, 0.05D);
        });
    }

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** The rails open: eight missiles climb out of its back, turn over and dive onto the target in a ripple of blasts. */
    private void missileStorm(LivingEntity t) {
        faceNow(t);
        play("k_mortar", 56);
        root(50);
        for (int i = 0; i < 8; i++) {
            int n = i;
            after(6 + n * 4, () -> {
                Vec3 from = ahead(-1, getBbHeight() + 1, (n % 2 == 0 ? -1 : 1) * 1.8);
                var m = KotmFx.prop(this, "grug/missile", from, 1.6F, getYRot(), -90, false, 12);
                if (m != null) m.drift(new Vec3(0, 0.9, 0));
                sound(net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH, 4F, 0.6F);
                after(12, () -> { LivingEntity tt = getTarget(); if (tt == null) return;
                    Vec3 top = from.add(0, 10.8, 0);
                    Vec3 aim = tt.position().add((random.nextDouble() - 0.5) * 6, 0, (random.nextDouble() - 0.5) * 6);
                    Vec3 d = aim.subtract(top); int ticks = (int) Math.max(6, d.length() / 1.6);
                    var m2 = KotmFx.prop(this, "grug/missile", top, 1.6F, (float) (Math.atan2(-d.x, d.z) * 180 / Math.PI), 60, false, ticks + 1);
                    if (m2 != null) m2.drift(d.scale(1.0 / ticks));
                    after(ticks, () -> { KotmFx.blast(this, aim.add(0, 1, 0), 4, dmg(22), false, palette()); KotmFx.crater(server(), aim, 2, 10); }); });
            });
        }
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"piston_jab", "attack", "0.5", "0.5", "bite"},
                {"cross", "attack2", "0.8", "0.5", "swipe"},
                {"hammer_fist", "attack3", "1.5", "0.55", "slam"},
                {"backhand", "attack5", "0.8", "0.5", "swipe"},
                {"quake_stomp", "attack6", "1.5", "0.55", "around"}
        };
    }
}
