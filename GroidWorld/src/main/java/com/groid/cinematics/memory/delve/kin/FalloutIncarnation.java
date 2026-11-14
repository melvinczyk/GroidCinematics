package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Fallout Incarnation (Toxic Caves miniboss; wave 2's model, docs/delve/WAVE2.md): the waste given a body, its core rods lit inside a lead
 * frame. It lobs globs of waste (each lands on a tightening ring and leaves a pool), calls Fallout Flies out of the fumes, and swipes.
 * <b>Meltdown</b> (at 70% and 35% health): it roots and its core flares while a ring closes on it from seven blocks. Deal it 8% of its
 * health before the ring closes and the meltdown breaks: it reels, open (blows x1.4). Fail, and it detonates (get out of the ring).
 */
public class FalloutIncarnation extends Kin {
    private static final String P = "animation.incarnation.";
    private final Pools pools = new Pools(this, ParticleTypes.ITEM_SLIME);
    private final List<Vec3> marks = new ArrayList<>();
    private int meltdowns;
    private float meltDamage;

    public FalloutIncarnation(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("rise", P + "aggression", 30, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 6) sound(SoundEvents.WITHER_AMBIENT, 1.4f, 0.6f);
        });
        move("windup", P + "aggression", 12, 50, 0, 4.2, 8, true, e -> true, (tg, t) -> {
            track(tg);
            if (t % 3 == 0) particles(dust(1.2f), position().add(facing().scale(2.5)).add(0, 0.2, 0), 6, 1.0, 0);
        }, "swipe");
        move("swipe", P + "attack", 8, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 3) {
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.6f);
                hitArc(4.2, 70, dmg(), 1.0);
            }
        });
        move("lob", P + "shoot", 86, 120, 3, 20, 7, true, e -> true, (tg, t) -> {
            if (tg != null && t < 70) track(tg);
            if ((t == 20 || t == 40 || t == 60) && tg != null) {
                marks.add(new Vec3(tg.getX() + tg.getDeltaMovement().x * 8, tg.getY(), tg.getZ() + tg.getDeltaMovement().z * 8));
                sound(SoundEvents.SLIME_JUMP, 1.4f, 0.5f);
                line(ParticleTypes.ITEM_SLIME, position().add(0, 3.0, 0), marks.get(marks.size() - 1).add(0, 2.5, 0), 0.8);
            }
            for (int i = 0; i < marks.size(); i++) {
                int age = t - (20 + 20 * i);
                if (age >= 0 && age < 16) ring(marks.get(i), 2.0, age / 16.0);
                if (age == 16) splash(marks.get(i));
            }
            if (t == 85) marks.clear();
        });
        move("call", P + "summon", 62, 300, 0, 24, 4, true, e -> flies() < 3, (tg, t) -> {
            if (t == 10) sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.2f, 0.6f);
            if (t == 40 && level() instanceof ServerLevel s)
                for (int i = 0; i < 2 && flies() < 3; i++) {
                    FalloutFly f = KinFoes.FALLOUT_FLY.get().create(s);
                    if (f == null) continue;
                    f.moveTo(getX() + random.nextGaussian() * 1.5, getY() + 3.5, getZ() + random.nextGaussian() * 1.5, random.nextFloat() * 360, 0);
                    f.finalizeSpawn(s, s.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                    if (getTarget() != null) f.setTarget(getTarget());
                    s.addFreshEntity(f);
                    particles(ParticleTypes.ITEM_SLIME, f.position(), 12, 0.4, 0.05);
                }
        });
        move("meltdown", P + "explosion", 115, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 0) {
                meltDamage = 0;
                sound(SoundEvents.BEACON_ACTIVATE, 2.0f, 0.5f);
            }
            if (t < 100) {
                ring(position(), 7.0, t / 100.0);
                if (t % 5 == 0) particles(ParticleTypes.HAPPY_VILLAGER, position().add(0, 2.5, 0), 6, 0.6, 0.1);
                if (t % 20 == 0) sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0f, 0.5f + t / 200f);
                if (meltDamage >= getMaxHealth() * 0.08f) {
                    sound(SoundEvents.BEACON_DEACTIVATE, 2.0f, 0.6f);
                    particles(ParticleTypes.CLOUD, position().add(0, 2.0, 0), 30, 1.0, 0.1);
                    stagger(80);
                }
                return;
            }
            if (t == 100) {
                sound(SoundEvents.GENERIC_EXPLODE, 2.5f, 0.7f);
                particles(ParticleTypes.EXPLOSION_EMITTER, position().add(0, 1.0, 0), 1, 0, 0);
                for (LivingEntity e : foes(position(), 7.0))
                    if (strike(e, 16, 1.6)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * 2 * i / 6;
                    pools.add(position().add(Math.cos(a) * 4, 0, Math.sin(a) * 4), 1.6, 160, 2, e -> !friend(e) && e != this);
                }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 260).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 32);
    }

    private int flies() {
        return level().getEntitiesOfClass(FalloutFly.class, getBoundingBox().inflate(24), LivingEntity::isAlive).size();
    }

    private void splash(Vec3 at) {
        sound(SoundEvents.SLIME_BLOCK_FALL, 1.6f, 0.5f);
        particles(ParticleTypes.ITEM_SLIME, at.add(0, 0.3, 0), 24, 1.0, 0.15);
        for (LivingEntity e : foes(at, 2.0))
            if (e.hurt(damageSources().mobAttack(this), 6)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        pools.add(at, 1.8, 120, 2, e -> !friend(e) && e != this);
    }

    @Override
    protected String intro() {
        return "rise";
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        float frac = getHealth() / getMaxHealth();
        if (meltdowns == 0 && frac <= 0.7f || meltdowns == 1 && frac <= 0.35f) {
            meltdowns++;
            start("meltdown", target);
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && "meltdown".equals(doing())) meltDamage += amount;
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) pools.tick();
    }

    @Override
    protected int tint() {
        return 0x8FD13A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(P + (moving ? "walk" : "idle"));
    }

    @Override
    protected String deathAnim() {
        return P + "death";
    }

    @Override
    protected int deathTicks() {
        return 34;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }
}
