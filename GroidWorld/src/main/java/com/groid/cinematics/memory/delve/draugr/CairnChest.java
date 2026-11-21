package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.vfx.Vfx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Cairnbearer's burial chest, set down open (Mebahel's barrow chest: its model, painting and animations). Within five blocks it mends the
 * dead (4% of their health every second) and chills the living. It does nothing else: smash it.
 */
public class CairnChest extends Monster implements GeoEntity {
    private static final RawAnimation OPEN = RawAnimation.begin().thenPlay("open").thenLoop("isOpened");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int ownerId = -1;

    public CairnChest(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoAi(true);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 45).add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, 0);
    }

    void setOwner(Cairnbearer c) {
        ownerId = c.getId();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount % 40 == 1 && level() instanceof ServerLevel s) {
            Vfx.at(s, "delve/draugr/grave_mist", position()).tint(Barrow.FROST, Barrow.DEEP).send();
            playSound(ModSounds.FROST_SPELL_3, 0.6f, 0.5f);
        }
        if (tickCount % 20 == 0) {
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5), e -> e != this && e.isAlive())) {
                if (e instanceof Monster m && m.getMobType() == MobType.UNDEAD) m.heal(m.getMaxHealth() * 0.04f);
                else if (e instanceof Player p && !p.isCreative()) {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
                    p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 20, p.getTicksFrozen() + 25));
                }
            }
        }
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        playSound(SoundEvents.WOOD_BREAK, 1.5f, 0.6f);
        if (level() instanceof ServerLevel s) Vfx.at(s, "delve/draugr/slam", position()).tint(Barrow.FROST, Barrow.DEEP).scale(0.6).send();
        if (level().getEntity(ownerId) instanceof Cairnbearer c) c.chestBroken();
    }

    @Override
    protected void tickDeath() {
        if (++deathTime >= 10 && !level().isClientSide) remove(RemovalReason.KILLED);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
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
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    public void push(double x, double y, double z) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "main", 0, s -> s.setAndContinue(OPEN)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
