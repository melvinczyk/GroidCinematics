package com.groid.cinematics.added.kotm.titanosalmon;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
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
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1100.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 2.8D).add(Attributes.ATTACK_KNOCKBACK, 5.0D);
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

    /**
     * GROID: the tide (docs/KOTM_OVERHAUL.md). It brings the water with it: a tide spreads from where it stands (others wade, it runs), and it is left
     * stranded and open when the tide drains. Its own lash, gust and slam; its tail for whoever is behind; the breach (it goes under and comes up beneath
     * the target); a jet that does no harm but drives everything before it; a wall of water; the whirlpool.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("lash", 8, 5, 40, 22, t -> { faceNow(t); lash(); }).when(this::before).then("slam"));
        a.add(Attack.melee("slam", 9, 3, 80, 30, t -> { faceNow(t); slam(); }).when(this::before));
        a.add(Attack.melee("gust", 9, 3, 70, 26, t -> { faceNow(t); gust(); }));
        a.add(Attack.melee("tail_slap", 12, 12, 60, 24, t -> { play("attack3", 20); after(9, () -> { strike(ahead(-6, 1, 0), 7, 30, 2.2, 0.7); sound(net.minecraft.sounds.SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 5F, 0.5F); }); }).when(t -> !before(t)));
        a.add(Attack.melee("whirlpool", 16, 3, 220, 70, t -> { play("k_spin", 26); spinFor(26); pullIn(18, 60, 34); }));
        a.add(Attack.ranged("tide", 0, 60, 8, 600, 30, t -> { tide = 400; tideAt = position(); play("k_slam", 36); root(24); sound(net.minecraft.sounds.SoundEvents.AMBIENT_UNDERWATER_ENTER, 6F, 0.5F); }).when(t -> tide <= 0));
        a.add(Attack.ranged("breach", 6, 44, 7, 150, 46, this::breach));
        a.add(Attack.ranged("jet", 5, 30, 5, 140, 50, this::jet));
        a.add(Attack.ranged("tidal_wall", 4, 36, 5, 150, 36, t -> { faceNow(t); play("k_slam", 36); walls(t, 2, 10, 18, 0.8F, 32); }));
    }

    private int tide;
    private Vec3 tideAt = Vec3.ZERO;

    private boolean before(LivingEntity t) {
        return Math.abs(bearing(t)) < 90;
    }

    /** Under, gone for a second and a quarter while the water boils along its way, and up beneath the target (attack4). */
    private void breach(LivingEntity t) {
        play("k_lunge", 20);
        root(40);
        Vec3 from = position();
        after(8, () -> { setInvisible(true); sound(net.minecraft.sounds.SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 6F, 0.5F); server().sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 200, 2, 1, 2, 0.5); });
        for (int i = 1; i <= 24; i++) {
            int k = i;
            after(8 + i, () -> {
                Vec3 at = from.add(t.position().subtract(from).scale(k / 24.0));
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.BUBBLE_POP, at.x, KotmFx.groundY(level(), at.x, at.y + 2, at.z) + 0.2, at.z, 25, 1.5, 0.1, 1.5, 0.05);
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, at.x, at.y + 0.3, at.z, 20, 1.5, 0.1, 1.5, 0.2);
                if (k == 16) KotmFx.ring(this, t.position(), 6, 9, palette());
            });
        }
        after(33, () -> {
            Vec3 d = t.isAlive() ? t.position() : from;
            teleportTo(d.x, KotmFx.groundY(level(), d.x, d.y + 2, d.z), d.z);
            setInvisible(false);
            play("attack4", 56);
            setDeltaMovement(0, 0.9, 0);
            hasImpulse = true;
            strike(position(), 6.5, 38, 1.0, 1.4);
            server().sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 400, 3, 2, 3, 0.8);
            KotmFx.crater(server(), position(), 3, 12);
            KotmFx.shake(server(), position(), 34, 1.3F, 14);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_SPLASH, 6F, 0.4F);
        });
        after(40, () -> setInvisible(false));
    }

    /** A stream from its mouth for two seconds down the line it faced: no harm in it, but everything in it is driven back. */
    private void jet(LivingEntity t) {
        faceNow(t);
        play("k_breath", 64);
        root(54);
        float yaw = getYRot();
        Vec3 dir = Vec3.directionFromRotation(0, yaw);
        KotmFx.lane(this, position(), yaw, 24, 4, 12, palette());
        for (int i = 12; i < 52; i++)
            after(i, () -> {
                Vec3 m = ahead(3, 3, 0);
                for (double d = 0; d < 24; d += 1.5) server().sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, m.x + dir.x * d, m.y - d * 0.1, m.z + dir.z * d, 6, 0.5, 0.4, 0.5, 0.3);
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, m.x, m.y, m.z, 0, dir.x, 0, dir.z, 1.6);
                for (LivingEntity v : foes(27)) {
                    Vec3 r = v.position().subtract(position());
                    double fwd = r.x * dir.x + r.z * dir.z, side = Math.abs(r.x * dir.z - r.z * dir.x);
                    if (fwd < 1 || fwd > 25 || side > 2.4) continue;
                    v.setDeltaMovement(v.getDeltaMovement().scale(0.5).add(dir.x * 0.5, 0.06, dir.z * 0.5));
                    v.hurtMarked = true;
                }
                if (tickCount % 5 == 0) sound(net.minecraft.sounds.SoundEvents.GENERIC_SPLASH, 4F, 1.2F);
            });
    }

    private void overhaulTick(LivingEntity t) {
        if (tide <= 0) return;
        tide--;
        boolean in = position().distanceToSqr(tideAt) < 18 * 18;
        if (tide == 0) { if (in) expose(80); sound(net.minecraft.sounds.SoundEvents.BUCKET_EMPTY, 6F, 0.4F); return; }        // the water goes and it is a fish on dry ground
        if (tide % 10 == 0) {
            KotmFx.ring(this, tideAt, 18, 11, palette());
            for (int i = 0; i < 40; i++) {
                double an = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * 18;
                double x = tideAt.x + Math.cos(an) * r, z = tideAt.z + Math.sin(an) * r;
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, x, KotmFx.groundY(level(), x, tideAt.y + 2, z) + 0.15, z, 4, 0.4, 0.05, 0.4, 0.1);
            }
            for (LivingEntity v : KotmFx.around(level(), this, tideAt, 18)) if (v.onGround()) v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
            if (in) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 2, false, false));
        }
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected String defaultTexture() {
        return "titansalmon";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble()) return "swim";   // the original played walk here while moving, so swim only showed when still
        if (moving && (entityData.get(CHASING) || isAggressive())) return "run";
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
        overhaulTick(target);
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
        if (legacyClock()) switch (clock) {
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
