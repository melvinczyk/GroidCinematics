package com.groid.cinematics.added.kotm.nectra;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Nectra (KOTM Sharp Sweet by Kody P): a flier. Its 800 tick clock, scratch, sting, spin, the poison cloud and the last laugh at its killer are the original's. Not ported: taming,
 * riding, the hive and honey blocks, healing items, the Royal Nectar drops, the theme. Its "invincible" flag was never read by anything in the original, so the cloud grants no invincibility.
 */
public class NectraEntity extends KotmBeast {
    private static final int CYCLE = 800;
    private static final int CLOUD_TICKS = 240;

    private int clock;
    private int cloud;
    private Entity killer;

    public NectraEntity(EntityType<? extends NectraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 800.0D).add(Attributes.ARMOR, 5.0D).add(Attributes.ATTACK_DAMAGE, 28.0D)
                .add(Attributes.FOLLOW_RANGE, 82.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 12.0D).add(Attributes.FLYING_SPEED, 0.3D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FlyAtTarget());
    }

    /** Flies straight at the target's eyes and hits on touching it. */
    private final class FlyAtTarget extends Goal {
        FlyAtTarget() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null && !getMoveControl().hasWanted() && !isRooted();
        }

        @Override
        public boolean canContinueToUse() {
            return getMoveControl().hasWanted() && getTarget() != null && getTarget().isAlive() && !isRooted();
        }

        @Override
        public void start() {
            Vec3 v = getTarget().getEyePosition(1.0F);
            moveControl.setWantedPosition(v.x, v.y, v.z, 4.0D);
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (getBoundingBox().intersects(t.getBoundingBox())) {
                doHurtTarget(t);
            } else if (distanceToSqr(t) < 38.0D) {
                Vec3 v = t.getEyePosition(1.0F);
                moveControl.setWantedPosition(v.x, v.y, v.z, 4.0D);
            }
        }
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("scratch", this::scratch);
        moves.put("sting", this::sting);
        moves.put("spin", this::spin);
        moves.put("cloud", this::cloud);
        moves.put("roar", this::roar);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): her own scratch, sting, spin, poison cloud and roar; wing gales of crescents up close; a honey beam, a dive strike and homing stingers at range; below half health, a royal nova as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("stinger_lance", 6, 40, 8, 100, 30, t -> { play("k_dive", 30); diveAt(t, 10, 1.6, 3, 26); after(16, () -> { if (t.isAlive() && distanceTo(t) < 6) t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100, 2)); }); }));
        a.add(Attack.ranged("honey_trap", 6, 44, 7, 150, 30, t -> honeyTrap(t)));
        a.add(Attack.ranged("hive_call", 0, 60, 4, 300, 30, t -> { play("k_cast", 30); swarm(t, 6); }));
        a.add(Attack.ranged("queens_wrath", 0, 64, 7, 420, 70, t -> queensWrath(t)).rage());
        // third wave: a honey tornado, chain lightning from her antennae, three dives in a row, a royal guard (shield).
        a.add(Attack.ranged("honey_tornado", 6, 50, 1, 220, 40, t -> { play("k_cast", 40); after(14, () -> tornadoes(1, 2.2F, 12, 150, 22)); }));
        a.add(Attack.ranged("antenna_arcs", 4, 30, 1, 140, 36, t -> { play("k_cast", 36); for (int i = 0; i < 3; i++) after(8 + i * 8, () -> { LivingEntity tt = getTarget(); if (tt != null) KotmFx.arc(this, ahead(1.5, 3.2, 0), tt.getBoundingBox().getCenter(), dmg(18), 2, palette(), null); }); }));
        a.add(Attack.ranged("dive_chain", 8, 44, 1, 200, 70, t -> { play("k_dive", 32); for (int i = 0; i < 3; i++) after(i * 22, () -> { LivingEntity tt = getTarget(); if (tt != null) { play("k_dive", 32); diveAt(tt, 6, 1.7, 4, 28); } }); }));
        a.add(Attack.ranged("royal_guard", 0, 64, 2, 400, 64, t -> { play("k_brace", 64); root(64); shield(60, 22); swarm(t, 3); }).rage());
        // signature: the hive queen. Her guard swarms out, honey pools rain down and stick, stingers fall from the sky.
        a.add(Attack.ranged("royal_swarm", 0, 40, 1, 300, 30, t -> { play("k_rise", 30); after(10, () -> swarm(t, 5)); }));
        a.add(Attack.ranged("honey_pools", 6, 50, 1, 160, 50, t -> { play("k_cast", 50); for (int i = 0; i < 4; i++) after(10 + i * 8, () -> { var o = KotmFx.orb(this, ahead(1, 2.5, 0), Vec3.ZERO, 1.0F, dmg(12), 3, palette()); lobOrb(o, t, 8); o.pool(1); }); }));
        a.add(Attack.ranged("stinger_rain", 6, 50, 1, 150, 40, t -> { play("k_rise", 40); skyRain(t, 12, 7, 30, 0.6F, 12, 2.5F, null, -1); }));
        a.add(Attack.melee("scratch", 8, 1, 40, 31, t -> { faceNow(t); scratch(); }));
        a.add(Attack.melee("sting", 7, 1, 40, 25, t -> { faceNow(t); sting(); }));
        a.add(Attack.melee("spin", 7, 1, 60, 16, t -> spin()));
        a.add(Attack.melee("wing_gale", 10, 1, 60, 24, t -> { play("k_swipe", 24); after(8, () -> slashFan(t, 3, 36, 2.5, 7, 22)); }));
        a.add(Attack.ranged("cloud", 0, 40, 1, 400, 60, t -> cloud()));
        a.add(Attack.ranged("honey_beam", 6, 56, 1, 200, 60, t -> { play("k_breath", 60); beamAt(2.0, 2.4, 14, 60, 1.0F, 56, 52, 2.4F); }));
        a.add(Attack.ranged("dive", 10, 44, 1, 150, 32, t -> { play("k_dive", 32); diveAt(t, 8, 1.6, 5, 34); }));
        a.add(Attack.ranged("homing_stingers", 8, 60, 1, 140, 50, t -> { play("k_cast", 50); for (int i = 0; i < 6; i++) { int k = i; after(8 + i * 5, () -> shoot(t, ahead(0.5, 2.2, (k % 3 - 1) * 1.2), 0.85F, 0.6F, 13, 2.5F, 0.07)); } }));
        a.add(Attack.ranged("roar", 0, 40, 1, 400, 40, t -> roar()));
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
        return "nectra";
    }

    @Override
    protected String loopAnim(boolean moving) {
        return moving ? "fly" : "idle";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || s.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud
                || s.is(DamageTypes.FALL) || s.is(DamageTypes.DRAGON_BREATH);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 5 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(3, 6, 1.0F);
        if (cloud > 0) cloudTick();
        if (target == null || !target.isAlive()) {
            clock = Math.max(0, clock - 2);
            return;
        }
        double d = distanceTo(target);
        boolean advance = d <= 8.0D || (d <= 16.0D ? random.nextFloat() < 0.25F : random.nextFloat() < 0.05F);
        if (!advance) return;
        clock = clock + 1 >= CYCLE ? 0 : clock + 1;
        if (legacyClock()) switch (clock) {
            case 40, 120, 400 -> scratch();
            case 100, 200, 320 -> spin();
            case 160, 240, 340 -> sting();
            case 440 -> cloud();
            case 280 -> roar();
            default -> {}
        }
    }

    /** The original lifts every player it does not hit a little: the wind of the blow. */
    private void lift(Entity target, double range, double others, double self) {
        for (Player p : server().players()) {
            if (p == target) p.setDeltaMovement(p.getDeltaMovement().x, self, p.getDeltaMovement().z);
            else if (p.distanceTo(this) <= range) p.setDeltaMovement(p.getDeltaMovement().x, others, p.getDeltaMovement().z);
            else continue;
            p.hurtMarked = true;
        }
    }

    /** The rider's roar (the original plays the Dragan's roar for it), given to the AI like the Dragan's. */
    private void roar() {
        play("roar", 40);
        sound(com.groid.cinematics.added.kotm.dragan.DraganReg.ROAR.get(), 3.0F);
    }

    private void scratch() {
        play("attack2", 31);
        sound(SoundEvents.ENDER_DRAGON_GROWL, 3.0F, 1.2F);
        server().sendParticles(ParticleTypes.ENCHANT, getX(), getY() + 2.0D, getZ(), 40, 2.0D, 1.0D, 2.0D, 0.2D);
        after(8, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.hurt(hit(), 12.0F);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 40, 1.0D, 1.0D, 1.0D, 0.3D);
            level().playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 4.0F, 0.5F);
            lift(t, 20.0D, 0.3D, 1.2D);
        });
    }

    private void sting() {
        play("attack3", 25);
        server().sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 2.0D, getZ(), 40, 1.0D, 1.0D, 1.0D, 0.1D);
        sound(SoundEvents.SPIDER_AMBIENT, 3.0F, 0.6F);
        after(16, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.hurt(hit(), 18.0F);
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2, false, true));
            server().sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, t.getX(), t.getY() + 1.0D, t.getZ(), 60, 1.0D, 1.0D, 1.0D, 0.2D);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.2D);
            level().playSound(null, t.blockPosition(), SoundEvents.GENERIC_HURT, SoundSource.HOSTILE, 4.0F, 0.5F);
            lift(t, 18.0D, 0.25D, 1.0D);
        });
    }

    private void spin() {
        play("attack4", 16);
        sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.6F);
        server().sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0D, getZ(), 80, 3.0D, 1.0D, 3.0D, 0.2D);
        after(6, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.hurt(hit(), 8.0F);
            Vec3 d = t.position().subtract(position()).normalize();
            fling(t, d.x * 2.5D, 0.8D, d.z * 2.5D);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3));
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 1.0D, t.getZ(), 5, 1.0D, 1.0D, 1.0D, 0.0D);
            server().sendParticles(ParticleTypes.CLOUD, t.getX(), t.getY(), t.getZ(), 60, 2.0D, 1.0D, 2.0D, 0.2D);
            level().playSound(null, t.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4.0F, 0.8F);
            lift(t, 25.0D, 0.35D, 1.0D);
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 2));
        });
    }

    /** The ability: a 25 block poison cloud for 12 seconds; strength, resistance, regeneration to itself. */
    private void cloud() {
        play("ability", 201);
        sound(SoundEvents.BEACON_ACTIVATE, 5.0F, 0.6F);
        sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.5F);
        sound(NectraReg.ROAR.get(), 1.0F, 0.8F);
        sound(NectraReg.ABILITY.get(), 1.0F);
        cloud = CLOUD_TICKS;
        after(22, () -> {
            cloudParticles(800, 0.4D, 0.8D, 0.05D, 3);
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 6.0F, 0.5F);
            removeAllEffects();
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 2));
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
            addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 240, 0));
            for (LivingEntity t : foes(25.0D)) {
                t.addEffect(new MobEffectInstance(MobEffects.POISON, 240, 2));
                t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 3));
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 240, 3));
                t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160, 0));
                t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 240, 3));
                t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
                t.addEffect(new MobEffectInstance(MobEffects.HUNGER, 240, 2));
                t.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
            }
        });
    }

    private void cloudTick() {
        cloud--;
        cloudParticles(40, 0.3D, 0.5D, 0.03D, 2);
        for (LivingEntity t : foes(25.0D)) {
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 2, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 1, false, false));
        }
    }

    private void cloudParticles(int n, double spread, double rise, double speed, int count) {
        ServerLevel s = server();
        for (int i = 0; i < n; i++) {
            double a = Math.random() * Math.PI * 2.0D, r = Math.random() * 25.0D;
            double x = getX() + Math.cos(a) * r, y = getY() + Math.random() * 20.0D, z = getZ() + Math.sin(a) * r;
            s.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 2, spread, spread, spread, speed);
            s.sendParticles(ParticleTypes.END_ROD, x, y, z, count, spread, rise, spread, 0.05D);
        }
    }

    @Override
    public void die(DamageSource source) {
        killer = source.getEntity();
        super.die(source);
    }

    /** The last laugh: a second after it dies a line of flame runs to whoever killed it, and half a second on a blast and 100 damage land on them. */
    @Override
    protected int deathTicks() {
        return killer != null ? 31 : 20;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (level().isClientSide || killer == null) return;
        if (deathTime == 20) {
            sound(NectraReg.ROAR.get(), 3.0F, 0.5F);
            Vec3 start = new Vec3(getX(), getY() + 2.0D, getZ());
            Vec3 d = killer.position().subtract(start).normalize();
            ServerLevel s = server();
            for (int i = 0; i < 45; i++) {
                Vec3 b = start.add(d.scale(i));
                s.sendParticles(ParticleTypes.FLAME, b.x, b.y, b.z, 60, 1.3D, 1.3D, 1.3D, 0.15D);
                s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y, b.z, 30, 0.8D, 0.8D, 0.8D, 0.1D);
                s.sendParticles(ParticleTypes.LARGE_SMOKE, b.x - d.x, b.y, b.z - d.z, 20, 0.8D, 0.8D, 0.8D, 0.05D);
                s.sendParticles(ParticleTypes.CRIT, b.x, b.y, b.z, 10, 1.0D, 1.0D, 1.0D, 0.1D);
            }
        } else if (deathTime == 30) {
            level().explode(null, killer.getX(), killer.getY(), killer.getZ(), 20.0F, Level.ExplosionInteraction.MOB);
            killer.hurt(damageSources().mobAttack(this), 100.0F);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.EXPLOSION_EMITTER, killer.getX(), killer.getY(), killer.getZ(), 3, 0.0D, 0.0D, 0.0D, 0.0D);
            s.sendParticles(ParticleTypes.FLAME, killer.getX(), killer.getY(), killer.getZ(), 150, 2.0D, 2.0D, 2.0D, 0.3D);
            s.sendParticles(ParticleTypes.ASH, killer.getX(), killer.getY(), killer.getZ(), 100, 2.0D, 2.0D, 2.0D, 0.2D);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return NectraReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return NectraReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return NectraReg.HURT.get();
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
                {"spin_sting", "you_spin_me_right_round", "0.8", "0.5", "around"}
        };
    }
}
