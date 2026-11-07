package com.groid.cinematics.added.kotm.titanosalmon;

import com.groid.cinematics.added.kotm.KotmBeast;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Titanosalmon (KOTM Earth and Water by Kody P). It keeps the original's 600 tick attack cycle, its numbers, its chase on land and in water and its digging. Not ported:
 * taming and riding with their effects and swim control, the kelp healing, the Titanoscale drops, the Tidal Armor set bonus (a player's armour, nothing to do with this body).
 */
public class TitanosalmonEntity extends KotmBeast {
    /** The original never sets sprinting, so its sprint loop never played: this gives it to the chase, without the speed bonus real sprinting would add. */
    private static final EntityDataAccessor<Boolean> CHASING = SynchedEntityData.defineId(TitanosalmonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int CYCLE = 600;

    private int clock;

    public TitanosalmonEntity(EntityType<? extends TitanosalmonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 250;
        this.setMaxUpStep(4.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 650.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 25.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D).add(Attributes.KNOCKBACK_RESISTANCE, 2.8D).add(Attributes.ATTACK_KNOCKBACK, 5.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHASING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // the chassis' stroll walks a swimmer out of the water; the original's does not
        goalSelector.removeAllGoals(g -> g instanceof WaterAvoidingRandomStrollGoal);
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8D));
        // the original's second melee goal: takes over at 6 blocks when no path can be found
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, false) {
            @Override
            protected double getAttackReachSqr(LivingEntity target) {
                return 36.0D;
            }
        });
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("lash", this::lash);
        moves.put("gust", this::gust);
        moves.put("slam", this::slam);
        moves.put("dance", this::dance);
    }

    @Override
    protected String defaultTexture() {
        return "titansalmon";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble()) return "swim";   // the original played walk here while moving, so swim only showed when still
        if (moving && entityData.get(CHASING)) return "sprint";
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
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return getBbWidth() * getBbWidth() + target.getBbWidth();
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.LIGHTNING_BOLT);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TitanosalmonReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return TitanosalmonReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return TitanosalmonReg.DEAD.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(TitanosalmonReg.WALK.get(), 10.0F, 1.0F);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        updateSkin();
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 8, false, false));
        dig();
        entityData.set(CHASING, target != null);
        if (target == null) {
            clock = 0;
            return;
        }
        chase(target);
        clock++;
        switch (clock) {
            case 50, 250, 550 -> lash();
            case 150, 450 -> gust();
            case 350 -> slam();
            default -> {}
        }
        if (clock >= CYCLE) clock = 0;
    }

    /** The damage states, on the original's health lines. */
    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "titansalmon" : hp >= 201.0F ? "titansalmon_75" : hp >= 151.0F ? "titansalmon_50" : "titansalmon_25");
    }

    /** The original stamped a 7 cube of air over itself every tick when out of water; here every half second, soft blocks only. */
    private void dig() {
        if (tickCount % 10 != 0 || isInWaterOrBubble()) return;
        if (level().getFluidState(BlockPos.containing(getX(), getY() - 1.0D, getZ())).is(Fluids.WATER)) return;
        carve(3, 7, 3.0F);
    }

    /** It always faces the target and drives straight at it, swimming in 3D in water. As in the original this runs on through the slowness of its own attacks. */
    private void chase(LivingEntity target) {
        lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), target.getEyeY(), target.getZ()));
        boolean water = isInWater();
        double speed = water ? 0.35D : 0.18D;
        double dx = target.getX() - getX(), dy = target.getEyeY() - getEyeY(), dz = target.getZ() - getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist <= 1.5D) return;
        dx /= dist; dy /= dist; dz /= dist;
        setDeltaMovement(dx * speed, water ? dy * speed * 0.5D : getDeltaMovement().y, dz * speed);
        hurtMarked = true;
    }

    private void slow(int ticks) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 255, false, false));
    }

    /** What its moves hit: as the chassis' foes, sparing water life and anyone holding up a shield. */
    private List<LivingEntity> hits(double radius) {
        return foes(radius).stream().filter(t -> !(t instanceof Drowned || t instanceof Guardian || t instanceof AbstractFish || t instanceof Squid || t instanceof Dolphin) && !t.isBlocking()).toList();
    }

    /** Pushes as the original did; hurtMarked so a player feels it even when no damage lands with it. */
    private void shove(LivingEntity t, double x, double y, double z) {
        t.push(x, y, z);
        t.hurtMarked = true;
    }

    private void lash() {
        slow(20);
        play("attack2", 22);
        after(18, () -> {
            for (LivingEntity t : hits(14.0D)) {
                Vec3 d = t.position().subtract(position()).normalize();
                // damage first: a hit from a named attacker halves the speed the target already has
                t.hurt(hit(), 20.0F);
                shove(t, d.x * 2.8D, 0.35D, d.z * 2.8D);
                server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 8, 1.0D, 1.0D, 1.0D, 0.1D);
            }
        });
    }

    private void gust() {
        slow(30);
        play("attack3", 20);
        for (int i = 0; i < 30; i++) {
            after(i, () -> {
                for (LivingEntity t : hits(16.0D)) {
                    Vec3 d = t.position().subtract(position()).normalize();
                    shove(t, d.x * 0.15D, 0.03D, d.z * 0.15D);
                }
                server().sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0D, getZ(), 10, 1.0D, 0.3D, 1.0D, 0.05D);
            });
        }
    }

    private void slam() {
        slow(80);
        play("attack4", 57);
        after(25, () -> {
            for (LivingEntity t : hits(16.0D)) {
                t.hurt(hit(), 40.0F);
                Vec3 d = t.position().subtract(position()).normalize();
                shove(t, d.x * 1.8D, 0.8D, d.z * 1.8D);
            }
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 35, 3.0D, 1.0D, 3.0D, 0.2D);
        });
    }

    /** A record put in a jukebox close by sets it off ({@link TitanosalmonReg}). */
    private void dance() {
        play("dance", 81);
    }
}
