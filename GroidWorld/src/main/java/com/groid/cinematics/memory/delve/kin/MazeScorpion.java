package com.groid.cinematics.memory.delve.kin;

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
import java.util.UUID;

/**
 * Maze Scorpion (Labyrinth of Asterion skirmisher): its sting glows, a line is drawn on the floor ahead of it, then the tail comes down the
 * line (poison). Three stings within ten seconds and the venom takes you: slowed hard for three seconds. After a sting it skitters back.
 * Answer: step off the line.
 */
public class MazeScorpion extends Kin {
    private static final Map<UUID, int[]> VENOM = new HashMap<>();

    public MazeScorpion(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("sting", "sting", 18, 40, 0, 5, 7, true, e -> true, (tg, t) -> {
            if (t < 7) track(tg);
            if (t < 10) line(dust(1.0f), position().add(0, 0.15, 0), position().add(facing().scale(5)).add(0, 0.15, 0), 0.4);
            if (t == 10) {
                sound(SoundEvents.TRIDENT_HIT, 1.0f, 1.5f);
                for (LivingEntity e : foes(position().add(facing().scale(2.5)), 3))
                    if (onLine(e)) venom(e);
            }
            if (t == 16) dashTowards(facing().scale(-1), 0.5);
        });
        move("pinch", "pinch", 12, 14, 0, 2.6, 5, false, e -> true, (tg, t) -> {
            if (t < 4) track(tg);
            if (t == 6) {
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 1.6f);
                hitArc(2.6, 60, dmg() * 0.8f, 0.2);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 24);
    }

    private boolean onLine(LivingEntity e) {
        Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
        double along = to.dot(facing());
        Vec3 side = to.subtract(facing().scale(along));
        return along > -0.5 && along < 5.3 && side.length() < 0.9 + e.getBbWidth() / 2;
    }

    private void venom(LivingEntity e) {
        if (!e.hurt(damageSources().mobAttack(this), dmg())) return;
        e.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
        int[] v = VENOM.computeIfAbsent(e.getUUID(), k -> new int[2]);
        if (tickCount - v[1] > 200) v[0] = 0;
        v[0]++;
        v[1] = tickCount;
        if (v[0] >= 3) {
            v[0] = 0;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
            sound(SoundEvents.SPIDER_AMBIENT, 1.2f, 0.6f);
        }
    }

    @Override
    protected int tint() {
        return 0xE0752A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 26;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }
}
