package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.HashSet;
import java.util.Set;

/**
 * Quillback (Toxic Caves, new; tools/copper_redesign/quillback.py): a mutated cave porcupine. It <b>bristles</b> (its quills stand, five
 * lanes of acid dust mark where they will fly; hitting it in melee now pricks you) and looses a <b>volley</b> down those lanes (poison).
 * Up close it whips round with its club tail (<b>swipe</b>). Answer: step between the lanes, or hit it from range while it bristles.
 */
public class Quillback extends Kin {
    private static final double[] LANES = {-26, -13, 0, 13, 26};
    private static final double REACH = 13;
    private float aimYaw;

    public Quillback(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("volley", "volley", 28, 70, 3.5, 13, 9, true, e -> true, (tg, t) -> {
            if (t < 16 && tg != null) {
                track(tg);
                aimYaw = getYRot();
            }
            if (t == 1) sound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.0f, 0.8f);
            if (t < 19 && t % 2 == 0) {
                for (double a : LANES) line(dust(0.7f), eye(), eye().add(lane(a).scale(REACH * Math.min(1, t / 12.0))), 0.9);
            }
            if (t == 19) fire();
        });
        move("swipe", "swipe", 18, 30, 0, 2.6, 7, true, e -> true, (tg, t) -> {
            if (t == 4) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 0.6f);
            if (t == 9 || t == 12) {
                for (LivingEntity e : foes(position(), 2.9))
                    if (strike(e, dmg(), 0.9)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
            }
        });
    }

    private Vec3 eye() {
        return position().add(0, 0.7, 0);
    }

    private Vec3 lane(double deg) {
        double y = Math.toRadians(aimYaw + deg);
        return new Vec3(-Math.sin(y), 0, Math.cos(y));
    }

    private void fire() {
        sound(SoundEvents.ARROW_SHOOT, 1.4f, 0.6f);
        sound(SoundEvents.TRIDENT_THROW, 1.0f, 1.4f);
        Set<LivingEntity> hit = new HashSet<>();
        for (double a : LANES) {
            Vec3 d = lane(a);
            line(ParticleTypes.ITEM_SLIME, eye(), eye().add(d.scale(REACH)), 0.6);
            for (double s = 0.8; s <= REACH; s += 0.5) {
                Vec3 at = eye().add(d.scale(s));
                if (!level().getBlockState(net.minecraft.core.BlockPos.containing(at)).getCollisionShape(level(), net.minecraft.core.BlockPos.containing(at)).isEmpty()) break;
                boolean stop = false;
                for (LivingEntity e : foes(at, 0.8)) {
                    if (hit.add(e) && e.hurt(damageSources().mobProjectile(this, this), 5)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                    stop = true;
                }
                if (stop) break;
            }
        }
    }

    private boolean bristling() {
        return doing().equals("volley") && moveTick() < 20;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean r = super.hurt(src, amount);
        if (r && bristling() && src.getDirectEntity() instanceof LivingEntity a && a.distanceToSqr(this) < 16 && !friend(a)) {
            a.hurt(damageSources().thorns(this), 3);
            sound(SoundEvents.THORNS_HIT, 1.0f, 0.8f);
        }
        return r;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 3).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected double preferredRange() {
        return 7.0;
    }

    @Override
    protected int tint() {
        return 0x6AD83A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
