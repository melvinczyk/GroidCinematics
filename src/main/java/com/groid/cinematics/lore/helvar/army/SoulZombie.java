package com.groid.cinematics.lore.helvar.army;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * A Soul Zombie: one of the host's rank and file, a dead man whose flesh has gone to soul sand, cracked with the light of the soul still
 * in it (the game's own zombie in Helvar's colours). It does not burn in the sun and does not drown. Its blows leave you sinking
 * (slowed, withering, as if wading soul sand); on soul sand or soul soil it is quicker. Struck down, it may <b>return</b>: once, a
 * breath later, it stands up out of its own sand (half as strong).
 */
public class SoulZombie extends Zombie {
    public static final String RETURNED = "GroidReturned";

    public SoulZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        xpReward = 6;
    }

    public static AttributeSupplier.Builder attributes() {
        return Zombie.createAttributes().add(Attributes.MAX_HEALTH, 32).add(Attributes.ARMOR, 5).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other.getPersistentData().contains(Units.HOST) || other instanceof SoulZombie || other instanceof HostEntities.Acts
                || other.getPersistentData().getBoolean(com.groid.cinematics.lore.helvar.Bearers.KEPT) || super.isAlliedTo(other);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        boolean hit = super.doHurtTarget(e);
        if (hit && e instanceof LivingEntity le) {
            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            le.addEffect(new MobEffectInstance(MobEffects.WITHER, 50, 0));
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(8) == 0) level().addParticle(ParticleTypes.SOUL, getRandomX(0.5), getY() + 1 + random.nextDouble() * 0.8, getRandomZ(0.5), 0, 0.03, 0);
            return;
        }
        if (tickCount % 20 == 0 && level().getBlockState(blockPosition().below()).is(BlockTags.SOUL_SPEED_BLOCKS))
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, true, false));
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level().isClientSide() || getPersistentData().getBoolean(RETURNED) || random.nextFloat() > 0.3F) return;
        // it returns: once, out of its own sand
        SoulZombie back = new SoulZombie((EntityType<? extends Zombie>) getType(), level());
        back.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        back.getPersistentData().merge(getPersistentData().copy());
        back.getPersistentData().putBoolean(RETURNED, true);
        back.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16);
        back.setHealth(16);
        back.setTarget(getTarget());
        back.setPersistenceRequired();
        level().addFreshEntity(back);
        level().playSound(null, blockPosition(), SoundEvents.SOUL_SAND_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
        ((net.minecraft.server.level.ServerLevel) level()).sendParticles(ParticleTypes.SOUL, getX(), getY() + 0.5, getZ(), 16, 0.4, 0.4, 0.4, 0.05);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getStepSound() {
        return SoundEvents.SOUL_SAND_STEP;
    }

    @Override
    public float getVoicePitch() {
        return 0.65F + random.nextFloat() * 0.1F;
    }
}
