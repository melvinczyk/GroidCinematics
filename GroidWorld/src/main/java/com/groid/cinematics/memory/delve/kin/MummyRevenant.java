package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Mummy Revenant (Cursed Tomb elite; wave 2's model, docs/delve/WAVE2.md): a temple guard dried in its wrappings, blades bound to its
 * forearms. It slashes and lunges. At half health it falls as if dead, but the scarab on its chest keeps glowing: strike it three times while
 * it lies there and it stays down; leave it and in four seconds it rises, healed. Answer: do not turn your back on a fallen mummy.
 */
public class MummyRevenant extends Kin {
    private boolean fell;
    private int strikes;

    public MummyRevenant(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("slash", "attack", 12, 16, 0, 2.8, 8, true, e -> true, (tg, t) -> {
            if (t < 4) track(tg);
            if (t == 6) {
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 0.8f);
                hitArc(2.8, 60, dmg(), 0.5);
            }
        });
        move("lunge", "running", 20, 80, 4, 9, 5, false, e -> true, (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 6 && tg != null) dashTowards(tg.position().subtract(position()), 0.8);
            if (t > 6 && t < 14 && hitArc(1.8, 60, dmg(), 0.6) > 0) stopMove();
        });
        move("down", "fake_death", 80, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t % 10 == 0) particles(ParticleTypes.SOUL_FIRE_FLAME, position().add(0, 0.4, 0), 3, 0.3, 0.01);
            if (t == 79) {
                heal(getMaxHealth() * 0.3f);
                sound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.2f, 0.7f);
            }
        }, "rise");
        move("rise", "reanimate", 40, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        if (!fell && getHealth() <= getMaxHealth() * 0.5f) {
            fell = true;
            strikes = 0;
            sound(SoundEvents.HUSK_DEATH, 1.2f, 0.8f);
            start("down", target);
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && "down".equals(doing())) {
            if (!(src.getEntity() instanceof LivingEntity)) return false;
            strikes++;
            sound(SoundEvents.BONE_BLOCK_BREAK, 1.2f, 0.8f);
            particles(ParticleTypes.SOUL, position().add(0, 0.5, 0), 6, 0.3, 0.02);
            if (strikes >= 3) {
                stopMove();
                return super.hurt(src, getHealth() + 100);
            }
            return false;
        }
        return super.hurt(src, amount);
    }

    @Override
    protected int tint() {
        return 0xD8B060;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }
}
