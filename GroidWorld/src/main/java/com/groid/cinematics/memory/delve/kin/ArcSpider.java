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

import java.util.HashMap;
import java.util.Map;

/**
 * Arc Spider (Dwemer Ruin disruptor): a worker spider with a coil mast. Two of them plant and string a crackling arc between their masts:
 * sparks run along the line for a second first, then whoever crosses it is shocked and slowed. Alone, it sparks at you from close by.
 * Answer: go round the line, or kill one end of it (the arc dies with either spider).
 */
public class ArcSpider extends Kin {
    private static final double MAST = 1.55;
    private ArcSpider partner;
    private final Map<Integer, Integer> shocked = new HashMap<>();

    public ArcSpider(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("jab", "attack", 15, 20, 0, 2.4, 6, true, e -> true, (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 8) hitArc(2.4, 50, dmg(), 0.4);
        });
        move("arc", "charge", 90, 50, 0, 18, 9, true, e -> partner() != null, (tg, t) -> {
            ArcSpider p = partner();
            if (p == null || p.isDeadOrDying()) {
                stopMove();
                return;
            }
            if (t == 0 && !p.busy()) p.start("held", tg);
            Vec3 a = position().add(0, MAST, 0), b = p.position().add(0, MAST, 0);
            if (t < 20) {
                if (t % 4 == 0) line(ParticleTypes.ELECTRIC_SPARK, a, b, 1.2);
                if (t == 0) sound(SoundEvents.BEACON_POWER_SELECT, 0.8f, 1.8f);
                return;
            }
            if (t % 2 == 0) line(ParticleTypes.ELECTRIC_SPARK, a, b, 0.35);
            if (t % 10 == 0) sound(SoundEvents.BEACON_AMBIENT, 1.0f, 1.9f);
            zap(a, b);
        });
        move("held", "charge", 90, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (partner() == null || !partner().busy()) stopMove();
        });
        move("spark", "charge", 24, 50, 0, 6, 5, true, e -> partner() == null, (tg, t) -> {
            if (tg == null) return;
            track(tg);
            Vec3 a = position().add(0, MAST, 0);
            if (t < 18 && t % 3 == 0) particles(ParticleTypes.ELECTRIC_SPARK, a, 3, 0.25, 0.05);
            if (t == 18 && distanceTo(tg) < 7 && hasLineOfSight(tg)) {
                line(ParticleTypes.ELECTRIC_SPARK, a, tg.position().add(0, tg.getBbHeight() * 0.6, 0), 0.3);
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.5f, 1.8f);
                if (tg.hurt(damageSources().lightningBolt(), 4)) tg.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.FOLLOW_RANGE, 24);
    }

    /** The nearest other Arc Spider within 12 blocks that is free or already ours. */
    private ArcSpider partner() {
        if (partner != null && (!partner.isAlive() || partner.distanceTo(this) > 14 || partner.staggered())) partner = null;
        if (partner == null && tickCount % 10 == 0) {
            ArcSpider best = null;
            for (ArcSpider s : level().getEntitiesOfClass(ArcSpider.class, getBoundingBox().inflate(12), s -> s != this && s.isAlive()))
                if ((s.partner == null || s.partner == this) && (best == null || s.distanceTo(this) < best.distanceTo(this))) best = s;
            if (best != null) {
                partner = best;
                best.partner = this;
            }
        }
        return partner;
    }

    /** Shocks whatever stands across the line a-b (from a little over the floor to the masts' height). */
    private void zap(Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double len2 = Math.max(1e-4, ab.lengthSqr());
        for (LivingEntity e : foes(a.add(b).scale(0.5), Math.sqrt(len2) / 2 + 2)) {
            Vec3 c = e.position().add(0, Math.min(e.getBbHeight(), MAST) * 0.9, 0);
            double k = Math.max(0, Math.min(1, c.subtract(a).dot(ab) / len2));
            Vec3 near = a.add(ab.scale(k));
            if (near.multiply(1, 0, 1).distanceTo(c.multiply(1, 0, 1)) > 0.55 + e.getBbWidth() / 2) continue;
            if (e.getY() > near.y || e.getY() + e.getBbHeight() < near.y - 0.4) continue;
            Integer last = shocked.get(e.getId());
            if (last != null && tickCount - last < 12) continue;
            shocked.put(e.getId(), tickCount);
            if (e.hurt(damageSources().lightningBolt(), 3)) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                particles(ParticleTypes.ELECTRIC_SPARK, near, 10, 0.3, 0.2);
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4f, 2.0f);
            }
        }
    }

    @Override
    protected boolean hasClip(String move) {
        return false;
    }

    @Override
    protected int tint() {
        return 0x6FB8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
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
