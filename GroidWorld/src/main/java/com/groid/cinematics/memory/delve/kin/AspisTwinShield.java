package com.groid.cinematics.memory.delve.kin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Aspis Twin-Shield (Labyrinth of Asterion defender, elite): it walks in behind both bronze shields turned to you. From the front a blow does
 * a fifth and an arrow glances off; it bashes with both. A heavy blow (8+) knocks the shields wide: it reels. Answer: get behind it, or
 * break its guard with a heavy blow and punish.
 */
public class AspisTwinShield extends Kin {
    public AspisTwinShield(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("bash", "bash", 16, 26, 0, 3.0, 6, true, e -> true, (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 8) {
                sound(SoundEvents.SHIELD_BLOCK, 1.4f, 0.6f);
                hitArc(3.0, 55, dmg(), 1.3);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected int tint() {
        return 0xE0752A;
    }

    private boolean guarding() {
        return getTarget() != null && !staggered() && !busy();
    }

    private boolean fromFront(Entity by) {
        if (by == null) return false;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() > 0.01 && to.normalize().dot(facing()) > 0.35;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || !guarding() || !fromFront(src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity()))
            return super.hurt(src, amount);
        if (src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) {
            sound(SoundEvents.SHIELD_BLOCK, 1.2f, 1.3f);
            return false;
        }
        if (amount >= 8) {
            sound(SoundEvents.SHIELD_BREAK, 1.4f, 0.8f);
            boolean hit = super.hurt(src, amount * 0.5f);
            stagger(40);
            return hit;
        }
        sound(SoundEvents.SHIELD_BLOCK, 1.2f, 0.9f);
        return super.hurt(src, amount * 0.2f);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (!staggered()) super.approach(target, dist);
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (getTarget() != null && !staggered()) return raw(moving ? "guard_walk" : "guard");
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.ANVIL_LAND;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }
}
