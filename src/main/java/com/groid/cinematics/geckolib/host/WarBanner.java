package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.Camps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A War Banner of Helvar's camp: a pole with his flag, a skull at its head and a soul brazier burning at its foot. It does not move or
 * fight. While any of a camp's banners stands, its Standard cannot be harmed (army/Camps#warded); strike one and the garrison comes for you.
 * It rises out of the ground when the camp is planted, and topples when it falls (and his ledger takes what burned in its brazier).
 */
public class WarBanner extends KeptMob {
    public WarBanner(EntityType<? extends Monster> type, Level level) {
        super(type, level, "war_banner");
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(90, 8, 0, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {}                       // a pole in the ground

    @Override
    protected String[] moves() {
        return new String[0];
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, src.getEntity() instanceof LivingEntity ? Math.min(amount, 22F) : amount);      // no felling one in a stroke
        if (hit && level() instanceof ServerLevel level && src.getEntity() instanceof LivingEntity by) {
            Camps.bannerStruck(level, this, by);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.6, getZ(), 8, 0.3, 0.3, 0.3, 0.03);
        }
        return hit;
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level() instanceof ServerLevel level) {
            Camps.bannerFell(level, this);
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 30, 0.4, 0.8, 0.4, 0.06);
        }
    }

    @Override
    protected void clientFx() {
        if (isDeadOrDying() || isRising()) return;
        if (random.nextInt(2) == 0)                         // the brazier at its foot
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() + (random.nextDouble() - 0.5) * 0.6, getY() + 0.9, getZ() + (random.nextDouble() - 0.5) * 0.6, 0, 0.03, 0);
        if (random.nextInt(9) == 0)
            level().addParticle(ParticleTypes.SOUL, getX(), getY() + 1.1, getZ(), 0, 0.05, 0);
        if (random.nextInt(5) == 0)                         // the skull at its head
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 4.3, getZ(), 0, 0.02, 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CHAIN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SOUL_ESCAPE;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
