package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
 * Resonant Custodian (Ancient Keep defender, the custodian's advanced form): it soaks blows into its tuning fork (a third of their damage
 * gets through; its core and fork hum brighter with each), and at the third it rings: a shockwave round it (jump it). Then it stands open for
 * four seconds, its core bare: blows land double. Answer: stop at two and let it come to you, or take the ring and punish the open core.
 */
public class ResonantCustodian extends Kin {
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(ResonantCustodian.class, EntityDataSerializers.INT);
    private int openUntil;

    public ResonantCustodian(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("slam", "slam", 20, 24, 0, 3.2, 6, true, e -> !open(), (tg, t) -> {
            if (t < 7) track(tg);
            if (t == 10) {
                play(SoundEvents.IRON_GOLEM_ATTACK, 1.2f, 0.7f);
                hitArc(3.2, 60, dmg(), 0.8);
            }
        });
        move("release", "release", 20, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t < 6) ring(position(), 5, t / 6.0);
            if (t == 6) {
                play(SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.4f);
                particles(ParticleTypes.SONIC_BOOM, position().add(0, 1, 0), 1, 0, 0);
                ring(position(), 2.5, 1);
                ring(position(), 5, 1);
                for (LivingEntity e : foes(position(), 5.2)) if (e.onGround() && e.getY() < getY() + 1.2) strikeAway(e, dmg() * 1.5f);
                entityData.set(CHARGE, 0);
                openUntil = tickCount + 80;
            }
        });
        move("close", "close", 30, 0, 0, 64, 0, true, e -> true, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 24);
    }

    private void strikeAway(LivingEntity e, float d) {
        if (!e.hurt(damageSources().mobAttack(this), d)) return;
        Vec3 away = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(1.1);
        e.push(away.x, 0.5, away.z);
        e.hurtMarked = true;
    }

    public boolean open() {
        return tickCount < openUntil;
    }

    @Override
    protected int tint() {
        return 0x2FB8B0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (openUntil > 0 && tickCount == openUntil) start("close", getTarget());
        if (entityData.get(CHARGE) > 0 && tickCount % 6 == 0)
            particles(ParticleTypes.SCULK_CHARGE_POP, position().add(0, getBbHeight() * 0.9, 0), entityData.get(CHARGE) * 2, 0.4, 0.02);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (open()) getNavigation().stop();
        else super.approach(target, dist);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || src.getEntity() == null || "release".equals(doing())) return super.hurt(src, amount);
        if (open()) return super.hurt(src, amount * 2f);
        boolean hit = super.hurt(src, amount * 0.33f);
        if (hit && isAlive()) {
            int c = entityData.get(CHARGE) + 1;
            entityData.set(CHARGE, c);
            play(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4f, 0.6f + c * 0.25f);
            if (c >= 3) start("release", getTarget());
        }
        return hit;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHARGE, 0);
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (open()) return raw("idle_open");
        return raw(moving ? "walk" : "idle_close");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SCULK_CLICKING;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.DEEPSLATE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DEEPSLATE_BREAK;
    }
}
