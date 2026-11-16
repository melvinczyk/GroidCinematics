package com.groid.cinematics.memory.delve.kin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Rubble Mimic (Stone Labyrinth, new): a heap of mossy cobble in a corner. It lies still (no name, no sound) until someone comes within four
 * blocks or strikes it; then the top boulders lift on their hinge (a maw, amber eyes) and two boulder arms come out of the heap. Its grab
 * clamps you in place for two seconds and the lid slams down on you (a chomp); it chomps on its own up close too. Answer: a heap that sits
 * where the room has no rubble is suspect; strike it from range, or step back when its arms swing wide.
 */
public class RubbleMimic extends Kin {
    private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(RubbleMimic.class, EntityDataSerializers.BOOLEAN);
    private int wokeAt;

    public RubbleMimic(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("wake", "wake", 16, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 0) { sound(SoundEvents.GRAVEL_BREAK, 1.4f, 0.5f); sound(SoundEvents.RAVAGER_ROAR, 0.6f, 1.6f); }
        });
        move("grab", "grab", 20, 100, 0, 2.8, 10, true, e -> awake(), (tg, t) -> {
            if (tg != null && t < 8) getLookControl().setLookAt(tg);
            if (t == 9 && tg != null && distanceTo(tg) < 3.0) {
                tg.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6, false, false));
                tg.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 128, false, false));        // jump 128: no jump at all
                tg.setDeltaMovement(0, tg.getDeltaMovement().y, 0);
                tg.hurtMarked = true;
                sound(SoundEvents.STONE_PLACE, 1.4f, 0.6f);
            }
            if (t == 19 && tg != null && distanceTo(tg) < 3.2) start("chomp", tg);
        });
        move("chomp", "chomp", 12, 40, 0, 2.6, 6, true, e -> awake(), (tg, t) -> {
            if (t == 6) {
                sound(SoundEvents.ANVIL_LAND, 0.9f, 0.7f);
                hitArc(2.8, 70, dmg() * 1.3f, 0.4);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 20);
    }

    public boolean awake() {
        return entityData.get(AWAKE);
    }

    private void wake() {
        if (awake()) return;
        entityData.set(AWAKE, true);
        wokeAt = tickCount;
        start("wake", getTarget());
    }

    @Override
    public void tick() {
        if (!level().isClientSide && !awake()) {
            getNavigation().stop();
            setDeltaMovement(0, getDeltaMovement().y, 0);
            LivingEntity tg = getTarget();
            if (tg != null && distanceTo(tg) < 4) wake();
        }
        super.tick();
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        return !awake();                                                // asleep: no moves, no walking
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide) wake();
        return hit;
    }

    @Override
    public boolean shouldShowName() {
        return awake() && super.shouldShowName();
    }

    @Override
    protected double preferredRange() {
        return 1.8;
    }

    @Override
    protected int tint() {
        return 0x8A8A7A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(!awake() ? "dormant" : moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return awake() ? SoundEvents.GRAVEL_STEP : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(AWAKE, false);
    }
}
