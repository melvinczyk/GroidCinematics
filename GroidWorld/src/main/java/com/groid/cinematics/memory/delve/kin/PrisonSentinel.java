package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Prison Sentinel (Frozen Prison miniboss; Ember &amp; Icicle's Ice Sentinel model, as ported for the Memory Hall, made smaller and given the
 * prison's own kit): the gaol's last warden, an ice-cased construct. It hammers ahead (slow, wide), stomps (a ring of frost closes round it
 * first) and spins its arms after you, after which it reels dizzy for two seconds. It raises a shield of ice: from the front nothing gets
 * through, from behind blows land half again. At half health it rains spikes: rings close where you stand and round it, then ice bursts up.
 * Answer: punish the dizzy spin, get behind the shield, keep moving through the spikes.
 */
public class PrisonSentinel extends Kin {
    private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(PrisonSentinel.class, EntityDataSerializers.BOOLEAN);
    private final List<Vec3> spikes = new ArrayList<>();

    public PrisonSentinel(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("swing", "melee_right_swing", 50, 20, 0, 4.0, 8, true, e -> true, (tg, t) -> {
            if (t < 18) track(tg);
            if (t == 25) {
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f, 0.5f);
                hitArc(4.0, 80, dmg(), 0.9);
            }
        });
        move("stomp", "melee_stomp", 50, 70, 0, 4.5, 6, true, e -> true, (tg, t) -> {
            if (t < 33) ring(position(), 4.5, t / 33.0);
            if (t == 35) {
                sound(SoundEvents.GLASS_BREAK, 1.6f, 0.5f);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), position(), 50, 2.0, 0.2);
                for (LivingEntity e : foes(position(), 4.5)) {
                    e.hurt(damageSources().mobAttack(this), dmg() * 1.1f);
                    e.setTicksFrozen(Math.max(e.getTicksFrozen(), 160));
                }
            }
        });
        move("spin_start", "melee_double_spin_start", 25, 160, 2, 10, 5, true, e -> true, (tg, t) -> track(tg), "spin");
        move("spin", "melee_double_spin", 60, 0, 0, 99, 0, false, e -> false, (tg, t) -> {
            if (tg != null) {
                turnTowards(tg.position(), 6);
                dashTowards(facing(), 0.16);
            }
            if (t % 10 == 5) {
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 0.8f);
                hitAround(position(), 3.0, dmg() * 0.6f, 0.7);
            }
        }, "spin_end");
        move("spin_end", "melee_double_spin_end", 13, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 12) stagger(40);                                                  // dizzy: the opening
        });
        move("shield", "cast_shield_start", 40, 300, 0, 16, 4, true, e -> true, (tg, t) -> {
            if (t < 20) track(tg);
            if (t == 20) {
                entityData.set(SHIELD, true);
                sound(SoundEvents.AMETHYST_BLOCK_PLACE, 1.6f, 0.6f);
            }
        }, "guard");
        move("guard", "cast_shield_loop", 100, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 0) entityData.set(SHIELD, true);
            if (tg != null) turnTowards(tg.position(), 3);                             // it turns slowly: get round it
            if (t == 99) entityData.set(SHIELD, false);
        });
        move("spikes", "cast_spikes_rain", 60, 140, 0, 20, 7, true, e -> getHealth() < getMaxHealth() / 2, (tg, t) -> {
            if (t == 8 && tg != null) {
                spikes.clear();
                spikes.add(tg.position());
                for (int i = 0; i < 4; i++) spikes.add(tg.position().add(random.nextGaussian() * 3, 0, random.nextGaussian() * 3));
                sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6f, 0.5f);
            }
            if (t > 8 && t < 35) for (Vec3 p : spikes) ring(p, 1.4, (t - 8) / 27.0);
            if (t == 35) {
                for (Vec3 p : spikes) {
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), p.add(0, 0.8, 0), 25, 0.5, 0.3);
                    for (LivingEntity e : foes(p, 1.5)) {
                        e.hurt(damageSources().mobAttack(this), dmg() * 0.8f);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                    }
                }
                sound(SoundEvents.GLASS_BREAK, 1.6f, 0.8f);
                spikes.clear();
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 220).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 32);
    }

    public boolean shielded() {
        return entityData.get(SHIELD);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && shielded()) {
            Entity by = src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity();
            if (by != null) {
                Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.01 && to.normalize().dot(facing()) > 0.2) {
                    sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4f, 0.6f);
                    return false;
                }
                amount *= 1.5f;
            }
        }
        return super.hurt(src, amount);
    }

    @Override
    protected void stopMove() {
        super.stopMove();
        if (!level().isClientSide && shielded()) entityData.set(SHIELD, false);
    }

    @Override
    protected double preferredRange() {
        return 3.0;
    }

    @Override
    protected int tint() {
        return 0x9FD8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "Walking" : "Idle");
    }

    @Override
    protected int deathTicks() {
        return 70;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.IRON_GOLEM_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.GLASS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SHIELD, false);
    }
}
