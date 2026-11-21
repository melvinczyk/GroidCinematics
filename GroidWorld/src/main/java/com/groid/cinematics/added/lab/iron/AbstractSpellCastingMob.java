package com.groid.cinematics.added.lab.iron;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: in place of Iron's spell-casting mob: a GeckoLib PathfinderMob that casts nothing. Zaevorath and the Confluct fight with their own
 * melee and their attack entities (their goals' melee bias is 1: Iron's spell lists were never used by them).
 */
public abstract class AbstractSpellCastingMob extends PathfinderMob implements GeoEntity, IMagicEntity {
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    protected AbstractSpellCastingMob(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return geoCache; }

    protected net.minecraft.world.entity.ai.control.LookControl createLookControl() { return new net.minecraft.world.entity.ai.control.LookControl(this); }

    public boolean isAnimating() { return false; }

    public boolean shouldAlwaysAnimateHead() { return true; }

    public boolean shouldBeExtraAnimated() { return true; }
}
