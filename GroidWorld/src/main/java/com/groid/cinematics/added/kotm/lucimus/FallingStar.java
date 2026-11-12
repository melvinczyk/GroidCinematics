package com.groid.cinematics.added.kotm.lucimus;

import com.groid.cinematics.added.kotm.KotmBeast;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** GROID: a star the Lucimus calls down (Kaiju Calamity by kodyd): it drifts down and bursts on landing, or far harder if shot out of the air or after 25 seconds. */
public class FallingStar extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/fallingstar/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFFF2B0; }

    @Override
    public int vfxTint2() { return 0x6A7BFF; }

    private int age;

    public FallingStar(EntityType<? extends FallingStar> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.0D).add(Attributes.MAX_HEALTH, 500.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {}

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {}

    @Override
    protected boolean hasBossBar() {
        return false;
    }

    @Override
    protected String defaultTexture() {
        return "star";
    }

    @Override
    protected String loopAnim(boolean moving) {
        return "falling";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.LIGHTNING_BOLT) || s.is(DamageTypes.EXPLOSION)
                || s.is(DamageTypes.TRIDENT) || s.is(DamageTypes.FALLING_ANVIL) || s.is(DamageTypes.DRAGON_BREATH) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 1, false, false));
        server().sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, getX(), getY() + 1.0D, getZ(), 2, 0.05D, 0.1D, 0.05D, 0.01D);
        if (!level().getBlockState(BlockPos.containing(getX(), getY() - 0.1D, getZ())).isAir()) {
            blast(getX(), getY(), getZ(), 3.0F);
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 10, 0.5D, 0.5D, 0.5D, 0.1D);
            discard();
        } else if (++age >= 500) {
            kill();
        }
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (!level().isClientSide) blast(getX(), getY(), getZ(), 12.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return LucimusReg.STAR_IDLE.get();
    }
}
