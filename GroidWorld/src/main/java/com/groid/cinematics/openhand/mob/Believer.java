package com.groid.cinematics.openhand.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * A Believer of the congregation (the Cult of Azazel's own Believer, its body and prayer; MIT, see NOTICE-occult.txt). It climbs out of the ground at the altar,
 * bows to it and never stops praying: it does not fight, does not run, does not look up. Its prayer is what the Calling feeds on, and the Calling says what it buys
 * (a quicker rite, a warded Bell-Ringer, a mended Hierophant). Killing them is the quiet way to slow the cult down.
 */
public final class Believer extends OccultMob {
    public Believer(EntityType<? extends Monster> type, Level level) {
        super(type, level, "believer", "rise", 20, null, 24);
        idle = RawAnimation.begin().thenLoop("animation.believer.pray_loop");
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(40, 2, 0, 0.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected boolean isImmobile() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide() && isAlive()) act("hurt");
        return hit;
    }

    @Override
    protected String[] moves() {
        return new String[]{"hurt"};
    }

    @Override
    protected void work(ServerLevel level, LivingEntity target) {}

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 220;
    }
}
