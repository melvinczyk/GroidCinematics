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
     * GROID: the hive (docs/KOTM_OVERHAUL.md). She does not fight alone or clean: her own scratch, sting, spin and poison cloud, her swarm; a comb cell
     * that seals the target where it stands until it is struck open from inside (five swings) and the dive that follows; the sting dive itself, which
     * leaves her stinger in the ground seeping poison. Until she goes back for it she cannot sting, and she is open.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("scratch", 7, 5, 40, 20, t -> { faceNow(t); scratch(); }).then("spin"));
        a.add(Attack.melee("sting", 7, 5, 60, 26, t -> { faceNow(t); sting(); }).when(t -> stinger == null));
        a.add(Attack.melee("spin", 8, 3, 70, 16, t -> spin()));
        a.add(Attack.ranged("cloud", 0, 30, 2, 400, 40, t -> cloud()));
        a.add(Attack.ranged("royal_swarm", 6, 50, 5, 260, 40, t -> { play("k_rise", 50); swarm(t, 5); }));
        a.add(Attack.ranged("comb_cell", 5, 36, 6, 220, 30, this::combCell).then("sting_dive"));
        a.add(Attack.ranged("sting_dive", 6, 44, 7, 150, 40, this::stingDive).when(t -> stinger == null));
    }

    private com.groid.cinematics.added.kotm.fx.KotmPropEntity stinger, cell;
    private LivingEntity celled;
    private int cellSwings;
    private boolean cellSwing;

    private void combCell(LivingEntity t) {
        faceNow(t);
        play("k_cast", 30);
        Vec3 at = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 1, t.getZ()), t.getZ());
        KotmFx.ring(this, at, 1.8, 10, palette());
        after(10, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(at) > 9) return;       // stepped out before it closed
            cell = KotmFx.prop(this, "honey_cell", at, 1.4F, 90).fixedFacing(0, 0);
            celled = t;
            cellSwings = 0;
            level().playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.HONEY_BLOCK_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
        });
    }

    /** Straight down onto the target (k_dive), and the stinger stays where it struck: poison seeps from it for 12 seconds, or until she takes it back. */
    private void stingDive(LivingEntity t) {
        faceNow(t);
        play("k_dive", 32);
        Vec3 aim = t.position();
        KotmFx.ring(this, aim, 3.5, 16, palette());
        after(8, () -> {
            Vec3 d = aim.subtract(position());
            int n = (int) Mth.clamp(d.length() / 1.7, 3, 22);
            for (int i = 0; i < n; i++) after(i, () -> { setDeltaMovement(d.scale(1.0 / n)); hasImpulse = true; });
            after(n, () -> {
                for (LivingEntity v : KotmFx.around(level(), this, position(), 3.8)) if (KotmFx.hit(this, v, dmg(32), true)) v.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1));
                Vec3 g = new Vec3(getX(), KotmFx.groundY(level(), getX(), getY() + 1, getZ()) + 1.2, getZ());
                stinger = KotmFx.prop(this, "stinger", g, 2.4F, 240).fixedFacing(getYRot(), -80)
                        .tick(p -> {
                            if (p.tickCount % 20 != 0) return;
                            server().sendParticles(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, p.getX(), p.getY(), p.getZ(), 30, 2.5, 0.3, 2.5, 0.05);
                            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 4.5)) v.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1));
                        })
                        .end(p -> stinger = null);
                expose(120);
                setDeltaMovement(0, 0.8, 0);
                sound(net.minecraft.sounds.SoundEvents.TRIDENT_HIT_GROUND, 5F, 0.5F);
            });
        });
    }

    private void overhaulTick(LivingEntity t) {
        if (stinger != null) {
            if (stinger.isRemoved()) stinger = null;
            else if (stinger.tickCount > 90) {                  // she goes back for it
                if (distanceToSqr(stinger) < 20) { stinger.discard(); stinger = null; sound(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 4F, 0.5F); }
                else if (!isActing()) getMoveControl().setWantedPosition(stinger.getX(), stinger.getY() + 1, stinger.getZ(), 1.3);
            }
        }
        if (cell == null) return;
        if (cell.isRemoved() || celled == null || !celled.isAlive()) { cell = null; celled = null; return; }
        hold(celled, cell.position().add(0, 0.1, 0));
        if (celled.swinging && !cellSwing && ++cellSwings >= 5) {       // struck open from inside
            level().playSound(null, cell.getX(), cell.getY(), cell.getZ(), net.minecraft.sounds.SoundEvents.HONEY_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
            server().sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_HONEY, cell.getX(), cell.getY() + 1.5, cell.getZ(), 60, 0.8, 1, 0.8, 0);
            cell.discard();
        }
        cellSwing = celled.swinging;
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
        overhaulTick(target);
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
}
