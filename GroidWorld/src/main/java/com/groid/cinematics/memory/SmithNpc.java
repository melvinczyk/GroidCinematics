package com.groid.cinematics.memory;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The blacksmith (the Memory Hall's smith, {@link SmithShop}, and the Delve's, {@code Delve.smith}): Dark Souls Expansion's blacksmith, its GeckoLib model, its
 * hammering idle and Andre's texture (assets/groidcinematics/{geo,animations,textures}/entity/memory/smith; docs/THIRD_PARTY.md). Stands still, cannot be hurt
 * or pushed; villager voice, an anvil clang each time the hammer comes down; a right-click is handled by whoever placed him.
 */
public final class SmithNpc extends Mob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SmithNpc(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        setNoAi(true);
        setInvulnerable(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource src) {
        return true;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource src) {
        return net.minecraft.sounds.SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.VILLAGER_DEATH;
    }

    /** Spoken to (a right-click that opens a shop): a villager's grunt. */
    public void greet() {
        playSound(net.minecraft.sounds.SoundEvents.VILLAGER_TRADE, 1.0F, 0.9F + random.nextFloat() * 0.2F);
        ambientSoundTime = -getAmbientSoundInterval();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<SmithNpc> body = new AnimationController<>(this, "body", 0, state -> state.setAndContinue(IDLE));
        body.setSoundKeyframeHandler(e -> {                                           // the hammer meets the anvil (keyframe "anvil_strike", 1.9 s)
            if (level().isClientSide)
                level().playLocalSound(getX(), getY(), getZ(), net.minecraft.sounds.SoundEvents.ANVIL_USE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.25F, 0.9F + random.nextFloat() * 0.2F, false);
        });
        controllers.add(body);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
