package com.groid.cinematics.memory.delve.kin;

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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Blistered Brute (Toxic Caves elite): a beast broken out in three glowing waste boils, one on its back and one on each flank. It lowers its
 * head, paws, and charges in a straight line (a wall stuns it); close up it snaps. A boil bursts when it is hit: an arrow anywhere pops one,
 * a blow of 5+ to a flank pops that side's. A burst boil sprays waste round the brute (its own escort too), it rears, and its hide is the
 * weaker by a third for each boil gone. Answer: shoot the boils, dodge the charge sideways.
 */
public class BlisteredBrute extends Kin {
    private static final EntityDataAccessor<Integer> BOILS = SynchedEntityData.defineId(BlisteredBrute.class, EntityDataSerializers.INT);
    private Vec3 charge;

    public BlisteredBrute(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("gore", "gore", 40, 90, 4, 14, 8, true, e -> true, (tg, t) -> {
            if (t < 15) {
                track(tg);
                if (t % 3 == 0) particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, position(), 2, 0.4, 0.01);
                if (t == 1) sound(SoundEvents.RAVAGER_ROAR, 1.2f, 1.2f);
                return;
            }
            if (t == 15) charge = facing();
            if (charge == null) return;
            dashTowards(charge, 0.85);
            if (horizontalCollision) {
                sound(SoundEvents.ANVIL_LAND, 1.0f, 0.6f);
                stagger(40);
                return;
            }
            if (hitArc(1.8, 70, dmg() * 1.25f, 1.6) > 0) stopMove();
        });
        move("snap", "devolved.aggressive", 12, 16, 0, 2.8, 8, true, e -> true, (tg, t) -> {
            if (t < 4) track(tg);
            if (t == 6) hitArc(2.8, 55, dmg(), 0.6);
        });
        move("pop", "pop", 24, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70).add(Attributes.ARMOR, 9).add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 24);
    }

    /** Whether boil i (0 back, 1 left, 2 right) has burst. */
    public boolean burst(int i) {
        return (entityData.get(BOILS) & 1 << i) != 0;
    }

    private int burstCount() {
        return Integer.bitCount(entityData.get(BOILS));
    }

    private void pop(int i) {
        entityData.set(BOILS, entityData.get(BOILS) | 1 << i);
        sound(SoundEvents.SLIME_BLOCK_BREAK, 1.6f, 0.6f);
        Vec3 at = position().add(0, 1.4, 0);
        particles(ParticleTypes.ITEM_SLIME, at, 30, 0.8, 0.2);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.5), e -> e != this && e.isAlive()))
            if (e.hurt(damageSources().magic(), 4)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        stopMove();
        start("pop", getTarget());
    }

    /** Which flank a hit came from: 1 left, 2 right, -1 front or behind. */
    private int flank(Entity by) {
        if (by == null) return -1;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        if (to.lengthSqr() < 0.01) return -1;
        Vec3 f = facing();
        double side = to.normalize().dot(new Vec3(f.z, 0, -f.x));
        return side > 0.5 ? 1 : side < -0.5 ? 2 : -1;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide) return super.hurt(src, amount);
        amount *= 1f + burstCount() / 3f;
        boolean hit = super.hurt(src, amount);
        if (!hit || isDeadOrDying()) return hit;
        if (src.getDirectEntity() instanceof Projectile) {
            for (int i = 0; i < 3; i++) if (!burst(i)) { pop(i); break; }
        } else if (amount >= 5) {
            int s = flank(src.getEntity());
            if (s > 0 && !burst(s)) pop(s);
        }
        return hit;
    }

    @Override
    protected boolean hasClip(String move) {
        return false;
    }

    @Override
    protected int tint() {
        return 0x8FD13A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "devolved.walk" : "devolved.idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HOGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BOILS, 0);
    }
}
