package com.groid.cinematics.added.kotm.anguirus;

import com.groid.cinematics.added.kotm.KotmBeast;
import java.util.Map;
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
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.ARMOR, 25.0D).add(Attributes.ATTACK_DAMAGE, 20.0D)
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

    @Override
    protected String defaultTexture() {
        return "snifferous";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(ASLEEP)) return "cave";
        if (isSprinting()) return "ball";
        return moving ? "walk" : "idle";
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
        if (far) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 3, false, false));
        if (target != null && !hasRoared) {
            // the first time it sets on a target it stops to roar at it
            hasRoared = true;
            play("roar", 134);
            root(160);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 75, 3));
        }
        if (!isAggressive()) return;
        clock++;
        switch (clock) {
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
}
