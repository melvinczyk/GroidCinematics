package com.groid.cinematics.added.kotm.fishnectra;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Kaiju Calamity's Nectra by kodyd, the doc's "Nectra (fish)": a flier with a 600 tick clock that only runs while it hunts, a pinning hex, a sting, a double hit and 40 mana rays. It
 * sinks to the ground when it has nothing to fight. Not ported: taming, riding and the rider's buffs, pollinating crops, the honey block drop, the theme.
 */
public class FishNectraEntity extends KotmBeast {
    private int clock;

    public FishNectraEntity(EntityType<? extends FishNectraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(0.6F);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 750.0D).add(Attributes.ARMOR, 4.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 12.0D).add(Attributes.FLYING_SPEED, 0.35D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("hex", this::hex);
        moves.put("sting", this::sting);
        moves.put("roar", this::roar);
        moves.put("double", this::doubleHit);
        moves.put("rays", this::rays);
    }

    /**
     * GROID: the hexer (docs/KOTM_OVERHAUL.md). The same body as the queen, so nothing else is: her own hex, sting, double hit and rays; sigils drawn on
     * the ground that pin whoever stands in one, then the rays down their line as they go off; the two antennae firing beams that cross on the target;
     * and a slip through a gate away from whoever comes at her with a blade, answered with the rays.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("hex", 9, 5, 120, 24, t -> { faceNow(t); hex(); }).then("double"));
        a.add(Attack.melee("double", 8, 3, 70, 30, t -> { faceNow(t); doubleHit(); }));
        a.add(Attack.melee("sting", 7, 3, 60, 26, t -> { faceNow(t); sting(); }));
        a.add(Attack.melee("slip", 8, 8, 120, 30, this::slip).when(t -> t.swinging));
        a.add(Attack.ranged("rays", 6, 50, 4, 200, 60, t -> rays()));
        a.add(Attack.ranged("sigils", 6, 44, 7, 170, 60, this::sigils));
        a.add(Attack.ranged("antenna_cross", 6, 50, 6, 180, 64, t -> {
            faceNow(t);
            play("k_breath", 60);
            root(60);
            for (int s = -1; s <= 1; s += 2) KotmFx.beam(this, 1.5, 4.4, 12, 52, 0.6F, 50, dmg(32), 1.3F, palette()).side(s * 1.5);
            sound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE, 5F, 1.6F);
        }));
    }

    /** Three sigils down the line from her through the target. A sigil pins whoever stands in it; two seconds on the rays fire and the sigils go off. */
    private void sigils(LivingEntity t) {
        faceNow(t);
        play("k_cast", 50);
        root(50);
        Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> drawn = new java.util.ArrayList<>();
        for (int i = -1; i <= 1; i++) {
            Vec3 c = t.position().add(dir.scale(i * 6.5));
            Vec3 at = new Vec3(c.x, KotmFx.groundY(level(), c.x, c.y + 2, c.z) + 0.08, c.z);
            int k = i + 1;
            after(k * 4, () -> {
                drawn.add(KotmFx.prop(this, "hex_sigil", at, 2.2F, 60).fixedFacing(0, 0).anim("spin")
                        .tick(p -> { for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.4)) { v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 10, false, false)); v.setDeltaMovement(0, Math.min(0, v.getDeltaMovement().y), 0); v.hurtMarked = true; } }));
                level().playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
            });
        }
        after(44, this::rays);
        after(48, () -> {
            for (var p : drawn) {
                if (p.isRemoved()) continue;
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3)) if (KotmFx.hit(this, v, dmg(24), true)) KotmFx.fling(v, p.position(), 0.6, 0.9);
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, p.getX(), p.getY() + 0.5, p.getZ(), 50, 1.2, 0.2, 1.2, 0.25);
                level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
                p.discard();
            }
        });
    }

    /** A gate where she is and one 18 blocks off on the far side of the target: she is through it before the blade lands, and the rays answer. */
    private void slip(LivingEntity t) {
        Vec3 away = position().subtract(t.position()).multiply(1, 0, 1).normalize();
        Vec3 out = t.position().add(away.scale(18)).add(0, 5, 0);
        KotmFx.portal(this, position(), getBbHeight() * 1.1F, 24, true);
        KotmFx.portal(this, out, getBbHeight() * 1.1F, 24, true);
        sound(net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, 4F, 1.4F);
        after(4, () -> { teleportTo(out.x, out.y, out.z); if (t.isAlive()) faceNow(t); rays(); });
    }

    private void overhaulTick(LivingEntity t) {}

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "nectra_queen";
    }

    @Override
    protected String loopAnim(boolean moving) {
        return moving || isAggressive() ? "fly" : "idle";
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.LIGHTNING_BOLT) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        if (!isAggressive()) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x, -0.3D, v.z);
            return;
        }
        clock++;
        if (legacyClock()) switch (clock) {
            case 61 -> hex();
            case 159 -> sting();
            case 269 -> roar();
            case 339 -> doubleHit();
            case 359 -> rays();
            case 599 -> clock = 0;
            default -> {}
        }
    }

    private LivingEntity near(double radius) {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() && distanceTo(t) <= radius + getBbWidth() / 2 && !t.isBlocking() ? t : null;
    }

    /** attack2: 25 ticks in, the target is pinned for three seconds. No damage. */
    private void hex() {
        play("attack2", 31);
        LivingEntity t = getTarget();
        after(10, () -> {
            sound(SoundEvents.BEACON_ACTIVATE, 0.6F, 1.0F);
            server().sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY(), getZ(), 5, 0.2D, 0.2D, 0.2D, 0.5D);
        });
        after(25, () -> {
            if (t == null) return;
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
            level().playSound(null, t.blockPosition(), SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 0.6F);
            server().sendParticles(ParticleTypes.WHITE_ASH, t.getX(), t.getY(), t.getZ(), 20, 0.2D, 0.2D, 0.2D, 0.5D);
        });
    }

    /** attack3: poison and slowness on the target within 6, 15 ticks in. */
    private void sting() {
        play("attack3", 25);
        after(15, () -> {
            LivingEntity t = near(6.0D);
            if (t == null) return;
            sound(SoundEvents.BEE_STING, 2.0F, 0.5F);
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 3));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        });
    }

    /** Roars: regeneration and strength. */
    private void roar() {
        play("roar", 40);
        sound(FishNectraReg.ROAR.get(), 1.0F);
        after(22, () -> {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 2, false, true));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 3, false, true));
        });
    }

    /** attack4: 15, then 16 seven ticks after, if still unguarded. */
    private void doubleHit() {
        play("attack4", 16);
        LivingEntity first = near(6.0D);
        if (first == null) return;
        after(5, () -> {
            first.hurt(hit(), 15.0F);
            after(7, () -> {
                if (first.isBlocking()) return;
                first.invulnerableTime = 0;   // the second hit is its own blow
                first.hurt(hit(), 16.0F);
            });
        });
    }

    /** The ability: 40 mana rays down its line of sight, five ticks apart. */
    private void rays() {
        play("ability", 201);
        sound(FishNectraReg.ABILITY_P.get(), 1.0F);
        for (int i = 0; i < 40; i++) {
            after(i * 5, () -> {
                ManaRay ray = new ManaRay(FishNectraReg.MANA_RAY.get(), level());
                ray.setOwner(this);
                ray.setBaseDamage(5.0D);
                ray.setKnockback(1);
                ray.setPos(getX(), getEyeY() - 0.1D, getZ());
                LivingEntity t = getTarget();
                Vec3 d = t != null ? t.getEyePosition().subtract(getEyePosition()).normalize() : getLookAngle();   // a body this big barely tilts: its look alone shoots over a player's head
                ray.shoot(d.x, d.y, d.z, 1.0F, 0.0F);
                level().addFreshEntity(ray);
            });
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return FishNectraReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return FishNectraReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return FishNectraReg.ROAR.get();
    }
}
