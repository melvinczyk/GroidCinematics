package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Snowflake Spider (Frozen Prison skirmisher; More Critters' Snowflake Spider, ported whole), two to a nest. It crouches and leaps at where
 * you stand; a ring of frost closes there while it is in the air, and it lands in a burst of rime (hurt, frozen, slowed). After a leap it
 * scuttles back. Answer: step out of the ring while it flies; it is fragile on the ground.
 */
public class SnowflakeSpider extends Kin {
    private Vec3 mark;

    public SnowflakeSpider(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("leap", "leap", 18, 50, 3, 9, 7, false, e -> onGround(), (tg, t) -> {
            if (t == 0 && tg != null) {
                track(tg);
                mark = tg.position();
            }
            if (mark == null) return;
            if (t < 14) ring(mark, 1.5, t / 14.0);
            if (t == 5) {
                Vec3 d = mark.subtract(position());
                double h = d.horizontalDistance();
                setDeltaMovement(d.x / h * Math.min(1.1, h / 8), 0.55, d.z / h * Math.min(1.1, h / 8));
                hasImpulse = true;
                sound(SoundEvents.SPIDER_AMBIENT, 1.0f, 1.6f);
            }
            if (t == 14) {
                particles(ParticleTypes.SNOWFLAKE, mark.add(0, 0.3, 0), 30, 0.8, 0.08);
                sound(SoundEvents.POWDER_SNOW_BREAK, 1.4f, 1.0f);
                for (LivingEntity e : foes(mark, 1.7)) {
                    e.hurt(damageSources().mobAttack(this), dmg());
                    e.setTicksFrozen(Math.max(e.getTicksFrozen(), 140));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                }
                mark = null;
            }
        });
        move("bite", "bite", 9, 16, 0, 1.8, 6, true, e -> true, (tg, t) -> {
            if (t < 3) track(tg);
            if (t == 5) hitArc(1.8, 55, dmg() * 0.8f, 0.2);
            if (t == 8 && tg != null) dashTowards(position().subtract(tg.position()), 0.6);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor lvl, DifficultyInstance diff, MobSpawnType type, SpawnGroupData data, net.minecraft.nbt.CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(lvl, diff, type, data, tag);
        if (type != MobSpawnType.MOB_SUMMONED && lvl instanceof ServerLevel s) {
            SnowflakeSpider m = KinFoes.SNOWFLAKE_SPIDER.get().create(s);
            if (m != null) {
                m.moveTo(getX() + random.nextGaussian(), getY(), getZ() + random.nextGaussian(), random.nextFloat() * 360, 0);
                m.finalizeSpawn(lvl, diff, MobSpawnType.MOB_SUMMONED, null, null);
                m.getTags().addAll(getTags());
                s.addFreshEntity(m);
            }
        }
        return d;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 3 && !ready("leap")) super.approach(target, dist);
        else if (dist > 6) getNavigation().moveTo(target, 1.0);
        else getNavigation().stop();
    }

    @Override
    protected double preferredRange() {
        return 1.4;
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    protected int tint() {
        return 0x9FD8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? (getTarget() != null ? "chase" : "walk") : "idle");
    }

    @Override
    protected int deathTicks() {
        return 22;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return 1.6f;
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
