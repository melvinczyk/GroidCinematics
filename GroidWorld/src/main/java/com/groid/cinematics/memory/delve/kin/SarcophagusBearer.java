package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Sarcophagus Bearer (Cursed Tomb defender): a tomb guard carrying a sarcophagus lid before it as a tower shield. From the front the lid
 * takes the blow (an arrow stops in it) and cracks; after enough it breaks and the bearer reels, then fights bare and faster. It drives the
 * lid into you: a shove that throws you back, and pins you a moment if a wall stops you. Answer: crack the lid, or get round it.
 */
public class SarcophagusBearer extends Kin {
    private static final EntityDataAccessor<Boolean> LID = SynchedEntityData.defineId(SarcophagusBearer.class, EntityDataSerializers.BOOLEAN);
    private float lidHealth = 30;
    private LivingEntity shoved;
    private int shovedAt;

    public SarcophagusBearer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("press", "press", 16, 30, 0, 2.8, 8, true, e -> hasLid(), (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 9) {
                sound(SoundEvents.STONE_BREAK, 1.2f, 0.6f);
                for (LivingEntity e : foes(position(), 3.3))
                    if (strike(e, dmg(), 1.8)) {
                        shoved = e;
                        shovedAt = tickCount;
                    }
            }
        });
        move("swing", "attack", 14, 18, 0, 2.6, 8, true, e -> !hasLid(), (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 7) hitArc(2.6, 60, dmg(), 0.5);
        });
        move("stagger", "stagger", 50, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 24);
    }

    public boolean hasLid() {
        return entityData.get(LID);
    }

    private boolean fromFront(Entity by) {
        if (by == null) return false;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() > 0.01 && to.normalize().dot(facing()) > 0.35;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || shoved == null) return;
        if (tickCount - shovedAt > 8) {
            shoved = null;
            return;
        }
        if (shoved.horizontalCollision) {                                            // stopped by a wall: pinned a moment
            shoved.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 3));
            sound(SoundEvents.ANVIL_LAND, 0.8f, 0.8f);
            shoved = null;
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || !hasLid() || staggered() || !fromFront(src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity()))
            return super.hurt(src, amount);
        lidHealth -= amount;
        particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()), position().add(0, 1.2, 0).add(facing().scale(0.7)), 8, 0.3, 0.1);
        if (lidHealth <= 0) {
            entityData.set(LID, false);
            sound(SoundEvents.STONE_BREAK, 1.6f, 0.5f);
            particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()), position().add(0, 1.2, 0).add(facing().scale(0.7)), 40, 0.6, 0.2);
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27);
            stagger(50);
            return super.hurt(src, amount * 0.5f);
        }
        sound(SoundEvents.STONE_HIT, 1.2f, 0.8f);
        if (src.getDirectEntity() instanceof Projectile) return false;
        return super.hurt(src, amount * 0.15f);
    }

    @Override
    protected boolean hasClip(String move) {
        return "stagger".equals(move);
    }

    @Override
    protected int tint() {
        return 0xD8B060;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LID, true);
    }
}
