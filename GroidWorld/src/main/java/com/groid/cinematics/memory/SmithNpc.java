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
 * or pushed; a right-click is handled by whoever placed him.
 */
public final class SmithNpc extends Mob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SmithNpc(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        setNoAi(true);
        setInvulnerable(true);
        setSilent(true);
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
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 0, state -> state.setAndContinue(IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
