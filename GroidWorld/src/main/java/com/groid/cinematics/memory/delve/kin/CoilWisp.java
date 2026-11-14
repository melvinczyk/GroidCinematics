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
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Coil Wisp (Copper Works flyer): a spark of the Works' dynamos in a copper body. It flits round you, then draws its arms up and crackles for
 * a second (the tell) and looses a bolt at whoever is nearest; the bolt jumps on to one more foe close by. Fragile. Answer: hit it while it
 * crackles, or keep apart from your allies so the bolt has nowhere to jump.
 */
public class CoilWisp extends Flier {
    public CoilWisp(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("zap", "zap", 28, 50, 0, 8, 10, true, e -> hasLineOfSight(e), (tg, t) -> {
            Vec3 me = position().add(0, 0.4, 0);
            if (t < 20) {
                if (t % 3 == 0) particles(ParticleTypes.ELECTRIC_SPARK, me, 4, 0.25, 0.08);
                if (t == 0) sound(SoundEvents.BEACON_POWER_SELECT, 0.6f, 2.0f);
                return;
            }
            if (t == 20 && tg != null && distanceTo(tg) < 9) {
                line(ParticleTypes.ELECTRIC_SPARK, me, tg.position().add(0, tg.getBbHeight() * 0.6, 0), 0.3);
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4f, 2.0f);
                tg.hurt(damageSources().lightningBolt(), dmg());
                for (LivingEntity e : foes(tg.position(), 4))
                    if (e != tg) {
                        line(ParticleTypes.ELECTRIC_SPARK, tg.position().add(0, 1, 0), e.position().add(0, 1, 0), 0.3);
                        e.hurt(damageSources().lightningBolt(), dmg() * 0.75f);
                        break;
                    }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.FLYING_SPEED, 0.7).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected double hover() {
        return 1.6;
    }

    @Override
    protected double preferredRange() {
        return 4;
    }

    @Override
    protected int tint() {
        return 0x6FB8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }
}
