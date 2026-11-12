package com.groid.cinematics.added.kotm.anguirus;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * GROID: the Anguirus, Kaiju Calamity's Snifferous by kodyd, from its boss form: it sleeps in its cave pose until hit, wakes, and answers hits with thorns half the time. The 500 tick clock is
 * the original's, with the pit it opens under the target. The tameable form's ability (pits under all around it) and the rider's ball roll go to the AI. Not ported: taming, riding, the saddle, the scale drops.
 */
public class AnguirusEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(AnguirusEntity.class, EntityDataSerializers.BOOLEAN);

    private int clock;
    private boolean hasRoared;
    private int waking;

    public AnguirusEntity(EntityType<? extends AnguirusEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1955;
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 850.0D).add(Attributes.ARMOR, 25.0D).add(Attributes.ATTACK_DAMAGE, 28.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 20.0D).add(Attributes.ATTACK_KNOCKBACK, 4.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASLEEP, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Asleep", entityData.get(ASLEEP));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ASLEEP, tag.getBoolean("Asleep"));
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("wake", this::wake);
        moves.put("stomp", this::stomp);
        moves.put("roar", this::roar);
        moves.put("bash", this::bash);
        moves.put("pit", this::pit);
        moves.put("pits", this::pits);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): its own stomp, bash and pits; a shell spin of crescents and a body slam up close; crystal spike lines fanned at the target, a rolling charge and a crystal volley at range; below half health, a crystal nova as a violet mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("ball_rush", 6, 44, 8, 120, 50, t -> { setSprinting(true); for (int i = 0; i < 3; i++) after(i * 15, () -> { LivingEntity tt = getTarget(); if (tt != null) lungeAt(tt, 4, 2.6, 4, 28); }); after(48, () -> setSprinting(false)); }));
        a.add(Attack.ranged("geode_burst", 0, 20, 6, 160, 40, t -> geodeBurst()));
        a.add(Attack.ranged("crystal_march", 6, 44, 7, 130, 36, t -> crystalMarch(t)));
        a.add(Attack.ranged("geode_heart", 0, 60, 7, 420, 80, t -> geodeHeart(t)).rage());
        // third wave: its shell as a shield that bursts in crystal, an amethyst fissure, a marching quake, a crystal tornado.
        a.add(Attack.ranged("shell_shield", 0, 64, 3, 360, 64, t -> { play("k_brace", 64); root(64); shield(60, 26); after(60, () -> spikeStar(6, 4, 2.4, 5, 20)); }));
        a.add(Attack.ranged("amethyst_fissure", 6, 40, 1, 140, 34, t -> move("k_stomp", 30, 6, () -> fissure(t, 30, 12, 24, net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK.defaultBlockState()))));
        a.add(Attack.ranged("marching_quake", 8, 44, 1, 170, 50, t -> { play("k_stomp", 30); march(t, 5, 5, 6, 4, 28); }));
        a.add(Attack.ranged("crystal_tornado", 6, 50, 1, 220, 40, t -> { play("k_cast", 40); after(14, () -> tornadoes(1, 2.4F, 12, 160, 24)); }));
        // signature: the amethyst shell. Crystals rain from the sky, it bowls itself at the target three times, an amethyst prison closes round the target.
        a.add(Attack.ranged("crystal_rain", 6, 50, 1, 160, 40, t -> { play("k_cast", 40); skyRain(t, 10, 7, 36, 0.8F, 18, 3, net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK.defaultBlockState(), -1); }));
        a.add(Attack.ranged("shell_bowling", 4, 30, 1, 150, 50, t -> { play("k_lunge", 24); for (int i = 0; i < 3; i++) after(i * 15, () -> { LivingEntity tt = getTarget(); if (tt != null) lungeAt(tt, 4, 2.6, 4, 26); }); }));
        a.add(Attack.ranged("amethyst_prison", 4, 40, 1, 170, 30, t -> move("k_stomp", 30, 12, () -> spikeCageOf(t, 8, 3.2F, 6, 24, net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK.defaultBlockState()))));
        a.add(Attack.melee("stomp", 6, 1, 40, 16, t -> { faceNow(t); stomp(); }));
        a.add(Attack.melee("bash", 7, 1, 60, 30, t -> { faceNow(t); bash(); }));
        a.add(Attack.ranged("pits", 4, 30, 1, 160, 30, t -> pits()));
        a.add(Attack.melee("shell_spin", 9, 1, 80, 26, t -> { play("k_spin", 26); after(6, () -> spinFor(14)); after(9, () -> { slashRing(8, 1.5, 7, 22); KotmFx.wave(this, position(), 12, 1.0, 2.0, dmg(18), palette()); }); }));
        a.add(Attack.ranged("crystal_spikes", 6, 40, 1, 120, 30, t -> move("k_stomp", 30, 13, () -> { spikeLine(t, 9, 2.8, 2, 5.5F, 24); faceNow(t); setYRot(getYRot() + 25); spikeStar(2, 6, 2.8, 5, 20); })));
        a.add(Attack.ranged("rolling_charge", 4, 26, 1, 90, 24, t -> { play("k_lunge", 24); lungeAt(t, 7, 2.4, 4, 30); }));
        a.add(Attack.ranged("body_slam", 10, 40, 1, 160, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 9, 6, 36))));
        a.add(Attack.ranged("crystal_volley", 8, 56, 1, 150, 50, t -> { play("k_cast", 50); for (int i = 0; i < 3; i++) after(10 + i * 10, () -> lob(t, ahead(0, 4, 0), 4, 12, 0.9F, 16, 3.5F)); }));
    }

    @Override
    public FxPalette palette() {
        return FxPalette.VIOLET;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "snifferous";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(ASLEEP)) return "cave";
        if (isSprinting()) return "ball";
        return moving ? (isAggressive() ? "run" : "walk") : "idle";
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
    protected double meleeSpeed() {
        return 0.8D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, amount);
        if (r && !level().isClientSide && s.getEntity() != null) {
            if (entityData.get(ASLEEP)) wake();
            else if (waking <= 0 && random.nextFloat() < 0.5F) s.getEntity().hurt(damageSources().thorns(this), 1.0F + random.nextFloat() * 4.0F);
        }
        return r;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (entityData.get(ASLEEP)) {
            root(5);
            return;
        }
        if (waking > 0) {
            if (--waking == 0) sound(SoundEvents.GENERIC_EXPLODE, 1.5F);
            root(1);
            return;
        }
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(3, 5, 3.0F);
        boolean far = target != null && distanceTo(target) > 16.0D && !isActing();
        setSprinting(far);
        if (far) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 1, false, false));
        if (target != null && !hasRoared) {
            // the first time it sets on a target it stops to roar at it
            hasRoared = true;
            play("roar", 134);
            root(160);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 75, 3));
        }
        if (!isAggressive()) return;
        clock++;
        if (legacyClock()) switch (clock) {
            case 180 -> stomp();
            case 250 -> roar();
            case 340 -> pits();
            case 425 -> bash();
            case 500 -> {
                pit();
                clock = 0;
            }
            default -> {}
        }
    }

    private void wake() {
        entityData.set(ASLEEP, false);
        waking = 50;
        play("awaken", 40);
    }

    private LivingEntity near(double radius) {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() && distanceTo(t) <= radius + getBbWidth() / 2 && !t.isBlocking() ? t : null;
    }

    /** attack2: 12 to the target within reach, 15 ticks in. */
    private void stomp() {
        play("attack2", 16);
        root(20);
        after(12, () -> sound(AnguirusReg.WALK.get(), 1.0F, 1.2F));
        after(15, () -> {
            LivingEntity t = near(4.0D);
            if (t != null) t.hurt(hit(), 12.0F);
            server().sendParticles(ParticleTypes.ASH, getX(), getY(), getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** Roars: weakness and slowness on the target. */
    private void roar() {
        play("roar", 134);
        root(160);
        after(15, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        });
        after(28, () -> sound(AnguirusReg.ROAR.get(), 1.0F, 1.2F));
    }

    /** attack3: 15 to the target within reach, 22 ticks in. */
    private void bash() {
        play("attack3", 30);
        after(18, () -> sound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.2F));
        after(22, () -> {
            LivingEntity t = near(4.0D);
            if (t != null) t.hurt(hit(), 15.0F);
            server().sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, getX(), getY(), getZ(), 20, 0.5D, 0.5D, 0.5D, 1.0D);
        });
    }

    /** attack2 again: the ground opens under the target. */
    private void pit() {
        play("attack2", 31);
        root(20);
        after(12, () -> sound(AnguirusReg.WALK.get(), 1.0F, 1.2F));
        after(22, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            level().playSound(null, t.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 1.0F);
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 20, 0.5D, 0.5D, 0.5D, 1.0D);
            hole(t);
        });
    }

    /** The tamed form's ability: everything within 20 falls into its own pit. */
    private void pits() {
        play("attack3", 30);
        root(30);
        after(10, () -> {
            sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F);
            for (LivingEntity t : foes(20.0D)) {
                after(5, () -> {
                    server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 2.0D, t.getZ(), 20, 0.5D, 0.5D, 0.5D, 0.2D);
                    hole(t);
                });
            }
        });
    }

    /** The kaiju_hole template: 8 by 8, from 20 below the feet to 3 above. Answers to mobGriefing. */
    private void hole(LivingEntity t) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = BlockPos.containing(t.getX() - 4.0D, t.getY() - 20.0D, t.getZ() - 4.0D);
        for (BlockPos p : BlockPos.betweenClosed(o, o.offset(7, 23, 7))) {
            BlockState s = level().getBlockState(p);
            if (!s.isAir() && !s.is(BlockTags.WITHER_IMMUNE) && s.getBlock().getExplosionResistance() < 1200.0F) level().setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return entityData.get(ASLEEP) ? null : AnguirusReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return AnguirusReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AnguirusReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(AnguirusReg.WALK.get(), 0.15F, 1.0F);
    }

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** Amethyst clusters erupt round it in two rings. */
    private void geodeBurst() {
        play("k_brace", 40);
        for (int r = 0; r < 2; r++) { int rr = r; after(8 + rr * 8, () -> { int n = 8 + rr * 4; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n + rr; Vec3 at = onGround(position().add(Math.cos(a2) * (getBbWidth() * 0.5 + 2 + rr * 4), 0, Math.sin(a2) * (getBbWidth() * 0.5 + 2 + rr * 4))); prop("angu/crystal", at, 2.2F, random.nextFloat() * 360, 50, false); }
            sound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK, 6F, 0.5F); hitAt(position(), getBbWidth() * 0.5 + 3 + rr * 4, dmg(22), 1.0, 1.2); }); }
    }

    /** A line of amethyst clusters marches out at the target, each bigger than the last. */
    private void crystalMarch(LivingEntity t) {
        faceNow(t);
        play("k_stomp", 30);
        Vec3 d = t.position().subtract(position()).multiply(1, 0, 1).normalize();
        for (int i = 0; i < 8; i++) { int n = i; after(8 + n * 3, () -> { Vec3 at = onGround(position().add(d.scale(getBbWidth() * 0.5 + 2 + n * 3))); prop("angu/crystal", at, 1.6F + n * 0.25F, random.nextFloat() * 360, 50, false); hitAt(at, 2.2, dmg(20), 0.3, 1.3); sound(net.minecraft.sounds.SoundEvents.AMETHYST_CLUSTER_BREAK, 3F, 0.6F); }); }
    }

    /** Curls into a geode: a crystal dome, clusters caging the target, a rising chime, then rings of clusters bursting outward. */
    private void geodeHeart(LivingEntity t) {
        play("k_brace", 80); root(80); shield(60, dmg(40));
        for (int i = 0; i < 6; i++) after(i * 10, () -> sound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, 6F, 0.5F + 0.15F * (tickCount % 6)));
        Vec3 c = onGround(t.position());
        for (int i = 0; i < 8; i++) { double a2 = Math.PI / 4 * i; prop("angu/crystal", onGround(c.add(Math.cos(a2) * 4, 0, Math.sin(a2) * 4)), 2.6F, (float) (-a2 * 180 / Math.PI), 70, false); }
        for (int r = 0; r < 3; r++) { int rr = r; after(62 + rr * 5, () -> { int n = 10 + rr * 4; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n; prop("angu/crystal", onGround(position().add(Math.cos(a2) * (6 + rr * 6), 0, Math.sin(a2) * (6 + rr * 6))), 2.4F, random.nextFloat() * 360, 40, false); } hitAt(position(), 6 + rr * 6, dmg(26), 1.2, 1.2); }); }
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"shell_bite", "attack", "0.7", "0.5", "bite"},
                {"claw_swipe", "attack2", "0.8", "0.5", "swipe"},
                {"shell_slam", "attack3", "1.5", "0.55", "slam"}
        };
    }
}
