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
     * GROID: the combat brain's moves (KotmBeast.Attack): her own hex, sting, double hit and mana rays; wing gales of crescents up close; a mana beam, a dive strike and homing stingers at range; below half health, a royal nova as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("stinger_lance", 6, 40, 8, 100, 30, t -> { play("k_dive", 30); diveAt(t, 10, 1.6, 3, 26); after(16, () -> { if (t.isAlive() && distanceTo(t) < 6) t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100, 2)); }); }));
        a.add(Attack.ranged("honey_trap", 6, 44, 7, 150, 30, t -> honeyTrap(t)));
        a.add(Attack.ranged("hive_call", 0, 60, 4, 300, 30, t -> { play("k_cast", 30); swarm(t, 6); }));
        a.add(Attack.ranged("queens_wrath", 0, 64, 7, 420, 70, t -> queensWrath(t)).rage());
        // third wave: a mana tornado, chain lightning from her antennae, three dives in a row, a royal guard (shield).
        a.add(Attack.ranged("mana_tornado", 6, 50, 1, 220, 40, t -> { play("k_cast", 40); after(14, () -> tornadoes(1, 2.2F, 12, 150, 22)); }));
        a.add(Attack.ranged("antenna_arcs", 4, 30, 1, 140, 36, t -> { play("k_cast", 36); for (int i = 0; i < 3; i++) after(8 + i * 8, () -> { LivingEntity tt = getTarget(); if (tt != null) KotmFx.arc(this, ahead(1.5, 3.5, 0), tt.getBoundingBox().getCenter(), dmg(18), 2, palette(), null); }); }));
        a.add(Attack.ranged("dive_chain", 8, 44, 1, 200, 70, t -> { play("k_dive", 32); for (int i = 0; i < 3; i++) after(i * 22, () -> { LivingEntity tt = getTarget(); if (tt != null) { play("k_dive", 32); diveAt(tt, 6, 1.7, 4, 26); } }); }));
        a.add(Attack.ranged("royal_guard", 0, 64, 2, 400, 64, t -> { play("k_brace", 64); root(64); shield(60, 22); swarm(t, 3); }).rage());
        // signature: the hive queen. Her guard swarms out, mana pools rain down and stick, stingers fall from the sky.
        a.add(Attack.ranged("royal_swarm", 0, 40, 1, 300, 30, t -> { play("k_rise", 30); after(10, () -> swarm(t, 5)); }));
        a.add(Attack.ranged("mana_pools", 6, 50, 1, 160, 50, t -> { play("k_cast", 50); for (int i = 0; i < 4; i++) after(10 + i * 8, () -> { var o = KotmFx.orb(this, ahead(1, 2.5, 0), Vec3.ZERO, 1.0F, dmg(12), 3, palette()); lobOrb(o, t, 8); o.pool(1); }); }));
        a.add(Attack.ranged("stinger_rain", 6, 50, 1, 150, 40, t -> { play("k_rise", 40); skyRain(t, 12, 7, 30, 0.6F, 12, 2.5F, null, -1); }));
        a.add(Attack.melee("hex", 8, 1, 70, 31, t -> { faceNow(t); hex(); }));
        a.add(Attack.melee("sting", 7, 1, 40, 25, t -> { faceNow(t); sting(); }));
        a.add(Attack.melee("double", 7, 1, 50, 16, t -> { faceNow(t); doubleHit(); }));
        a.add(Attack.melee("wing_gale", 10, 1, 60, 24, t -> { play("k_swipe", 24); after(8, () -> slashFan(t, 3, 36, 2.5, 7, 20)); }));
        a.add(Attack.ranged("rays", 8, 50, 1, 300, 120, t -> rays()));
        a.add(Attack.ranged("mana_beam", 6, 56, 1, 200, 60, t -> { play("k_breath", 60); beamAt(2.0, 2.6, 14, 60, 1.0F, 56, 50, 2.4F); }));
        a.add(Attack.ranged("dive", 10, 44, 1, 150, 32, t -> { play("k_dive", 32); diveAt(t, 8, 1.6, 5, 32); }));
        a.add(Attack.ranged("homing_stingers", 8, 60, 1, 140, 50, t -> { play("k_cast", 50); for (int i = 0; i < 6; i++) { int k = i; after(8 + i * 5, () -> shoot(t, ahead(0.5, 2.5, (k % 3 - 1) * 1.2), 0.85F, 0.6F, 12, 2.5F, 0.07)); } }));
    }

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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** Honey floods under the target and crystals of honey burst up round it, holding it fast. */
    private void honeyTrap(LivingEntity t) {
        play("k_cast", 30);
        Vec3 c = onGround(t.position());
        KotmFx.zone(this, c, 4, 160, 0, dmg(3), palette());
        for (int i = 0; i < 6; i++) { double a2 = Math.PI / 3 * i; Vec3 at = onGround(c.add(Math.cos(a2) * 3.2, 0, Math.sin(a2) * 3.2)); after(10 + i, () -> prop("nectra/honey_spike", at, 1.8F, (float) (-a2 * 180 / Math.PI), 50, false)); }
        after(12, () -> hitAt(c, 3.5, dmg(16), 0, 0.6));
    }

    /** The hive pours out; rings of honey crystals burst up round the target, closing in. */
    private void queensWrath(LivingEntity t) {
        play("k_rise", 60);
        swarm(t, 8);
        Vec3 c = onGround(t.position());
        for (int r = 2; r >= 0; r--) { int rr = r; after((2 - rr) * 12, () -> { int n = 6 + rr * 4; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n; prop("nectra/honey_spike", onGround(c.add(Math.cos(a2) * (3 + rr * 4), 0, Math.sin(a2) * (3 + rr * 4))), 2F, random.nextFloat() * 360, 40, false); } hitAt(c, 3 + rr * 4, dmg(20), 0.2, 1.0); }); }
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"mandible", "attack", "0.8", "0.5", "bite"},
                {"sting", "attack2", "1.5", "0.55", "slam"},
                {"wing_swat", "attack3", "1.2", "0.5", "swipe"},
                {"fin_spin", "attack4", "0.8", "0.5", "around"}
        };
    }
}
