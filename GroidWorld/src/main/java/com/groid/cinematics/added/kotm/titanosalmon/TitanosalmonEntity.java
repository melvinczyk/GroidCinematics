package com.groid.cinematics.added.kotm.titanosalmon;

import net.minecraft.sounds.SoundEvents;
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
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("lash", this::lash);
        moves.put("gust", this::gust);
        moves.put("slam", this::slam);
        moves.put("dance", this::dance);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): its own lash, gust and slam; a tidal slam, a jaw swipe, a breaching stomp and a whirlpool spin up close; the hydro beam (Ben's Titans' Dagonzilla beam) and a bubble barrage at range; below half health, three tsunami waves and a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("kraken_slam", 6, 44, 8, 140, 50, t -> krakenSlam(t)));
        a.add(Attack.ranged("riptide", 0, 30, 6, 180, 60, t -> riptide()));
        a.add(Attack.ranged("bubble_prison", 6, 44, 5, 180, 40, t -> { play("k_cast", 40); after(10, () -> { t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 30, 2)); });
            after(40, () -> { if (t.isAlive()) { KotmFx.fling(t, t.position().add(0, 3, 0), 0, -3); hitAt(t.position(), 4, dmg(30), 0, 0); prop("salmon/whirlpool", onGround(t.position()), 1.5F, 0, 20, false); } }); }));
        // third wave: water spouts (tornadoes), a frost breath that leaves ice, a grab and a dunk, a tidal charge behind a wall of water.
        a.add(Attack.ranged("water_spouts", 6, 56, 1, 220, 40, t -> { play("k_cast", 40); after(14, () -> tornadoes(2, 2.2F, 14, 150, 24)); }));
        a.add(Attack.ranged("frost_breath", 6, 44, 1, 200, 64, t -> { play("k_breath", 64); beamAt(3.0, 3.2, 14, 64, 1.0F, 44, 40, 2.4F); for (int i = 0; i < 4; i++) after(20 + i * 10, () -> { LivingEntity tt = getTarget(); if (tt != null) KotmFx.zone(this, tt.position(), 4, 140, 4, 4, palette()); }); }));
        a.add(Attack.melee("grab_dunk", 6, 1, 140, 46, t -> { play("k_grab", 44); if (grab(t, 5, 4, 30, 30)) after(31, () -> KotmFx.zone(this, position(), 6, 100, 4, 4, palette())); }));
        a.add(Attack.ranged("tidal_charge", 8, 40, 1, 170, 40, t -> { play("k_lunge", 24); walls(t, 1, 1, 14, 1.4F, 30); after(6, () -> lungeAt(t, 1, 2.6, 4.5, 30)); }));
        // signature: the tide. Geysers of the deep burst up round the target, a tidal wall rolls out, a whirlpool drags everything in.
        a.add(Attack.ranged("geysers", 6, 44, 1, 140, 34, t -> move("k_stomp", 30, 12, () -> { for (int i = 0; i < 6; i++) { double an = random.nextDouble() * Math.PI * 2, rr = 2 + random.nextDouble() * 5;
            KotmFx.pillarOf(this, t.position().add(Math.cos(an) * rr, 0, Math.sin(an) * rr), 7, 1.3F, 8 + i * 4, dmg(24), net.minecraft.world.level.block.Blocks.PRISMARINE.defaultBlockState()); } })));
        a.add(Attack.ranged("tidal_wall", 4, 36, 1, 150, 30, t -> { play("k_slam", 36); walls(t, 2, 10, 18, 0.8F, 32); }));
        a.add(Attack.melee("whirlpool_pull", 16, 1, 220, 70, t -> { play("k_spin", 26); spinFor(26); KotmFx.zone(this, position(), 12, 70, 1, 4, palette()); pullIn(18, 60, 34); }));
        a.add(Attack.melee("lash", 8, 1, 40, 22, t -> { faceNow(t); lash(); }));
        a.add(Attack.melee("gust", 10, 1, 60, 20, t -> { faceNow(t); gust(); }));
        a.add(Attack.melee("slam", 10, 1, 120, 57, t -> { faceNow(t); slam(); }));
        a.add(Attack.melee("tidal_slam", 12, 1, 70, 36, t -> { faceNow(t); play("k_slam", 36); slamAt(ahead(4.5, 0, 0), 15, 5.5, 34, 20); }));
        a.add(Attack.melee("jaw_swipe", 8, 1, 40, 24, t -> move("k_swipe", 24, 9, () -> slashAt(t, 2.5, 9, 10, 24))));
        a.add(Attack.melee("breach_stomp", 14, 1, 110, 30, t -> move("k_stomp", 30, 14, () -> KotmFx.wave(this, position(), 22, 1.1, 3.0, dmg(24), palette()))));
        a.add(Attack.melee("whirlpool", 10, 1, 110, 26, t -> { play("k_spin", 26); after(6, () -> spinFor(14)); after(8, () -> { KotmFx.wave(this, position(), 12, 1.0, 2.0, dmg(20), palette()); KotmFx.wave(this, position(), 20, 0.7, 2.4, dmg(14), palette()); }); }));
        a.add(Attack.ranged("hydro_beam", 6, 56, 1, 200, 64, t -> { play("k_breath", 64); beamAt(3.0, 3.2, 14, 64, 1.3F, 56, 58, 2.0F); }));
        a.add(Attack.ranged("bubble_barrage", 10, 56, 1, 150, 50, t -> { play("k_cast", 50); for (int i = 0; i < 3; i++) after(10 + i * 10, () -> lob(t, ahead(2, 5, 0), 4, 12, 1.0F, 16, 3.5F)); }));
        a.add(Attack.ranged("tsunami", 0, 60, 7, 400, 50, t -> { play("k_cast", 50); for (int i = 0; i < 3; i++) after(10 + i * 12, () -> KotmFx.wave(this, position(), 30, 1.2, 3.5, dmg(26), palette())); after(24, () -> nukeAt(t, ahead(1, 8, 0), 10, 48)); }).rage());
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** Kraken tentacles rise out of the ground round the target and slam down on it one after another. */
    private void krakenSlam(LivingEntity t) {
        play("k_cast", 40);
        Vec3 c = t.position();
        for (int i = 0; i < 3; i++) {
            double a2 = 2 * Math.PI * i / 3 + random.nextDouble();
            Vec3 at = onGround(c.add(Math.cos(a2) * 6, 0, Math.sin(a2) * 6));
            float yaw = (float) (Math.atan2(-(c.x - at.x), c.z - at.z) * 180 / Math.PI);
            after(i * 8, () -> { prop("salmon/tentacle", at, 1.2F, yaw, 60, false); sound(net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_CURSE, 3F, 0.5F); });
            after(i * 8 + 24, () -> { Vec3 hit = at.add(c.subtract(at).scale(0.8)); hitAt(hit, 4, dmg(30), 0.6, 1.2); KotmFx.shake(server(), hit, 30, 1.4F, 10); KotmFx.crater(server(), hit, 2, 10); });
        }
    }

    /** A whirlpool opens round it, everyone dragged into the turn, then thrown out. */
    private void riptide() {
        play("k_spin", 60);
        root(60);
        var w = prop("salmon/whirlpool", position(), 5F, 0, 60, false);
        if (w != null) w.ride(Vec3.ZERO);
        pullIn(26, 50, dmg(2));
        after(52, () -> hitAt(position(), 10, dmg(36), 2.0, 1.0));
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"jaw_snap", "attack", "0.5", "0.5", "bite"},
                {"fin_slap", "attack2", "1.1", "0.5", "swipe"},
                {"headbutt", "attack3", "1.0", "0.5", "slam"},
                {"thrash", "attack4", "2.8", "0.45", "around"}
        };
    }
}
