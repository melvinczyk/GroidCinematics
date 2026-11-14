package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Bronze Cicada (Labyrinth of Asterion support): a song-engine of bronze that hangs back over its allies. While it sings (its drum lit,
 * notes rising, a high ringing) every foe within eight blocks mends. Fragile. Answer: kill it first; the ringing tells you where it is.
 */
public class BronzeCicada extends Flier {
    public BronzeCicada(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("sing", "sing", 64, 40, 0, 32, 10, true, e -> hurtAllies(), (tg, t) -> {
            if (t % 8 == 0) {
                sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.0f, 0.8f + t / 64f);
                particles(ParticleTypes.NOTE, position().add(0, 1.2, 0), 2, 0.4, 0.5);
                for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(8), m -> m != this && m.isAlive() && friend(m))) {
                    m.heal(1.5f);
                    particles(ParticleTypes.HAPPY_VILLAGER, m.position().add(0, m.getBbHeight(), 0), 2, 0.3, 0);
                }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 24);
    }

    private boolean hurtAllies() {
        return !level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(8), m -> m != this && friend(m) && m.getHealth() < m.getMaxHealth()).isEmpty();
    }

    @Override
    protected double preferredRange() {
        return 9;
    }

    @Override
    protected int tint() {
        return 0xE0752A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 26;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEE_LOOP_AGGRESSIVE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COPPER_BREAK;
    }
}
