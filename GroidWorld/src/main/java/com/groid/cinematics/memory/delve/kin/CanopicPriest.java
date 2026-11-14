package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.List;

/**
 * Canopic Priest (Cursed Tomb support): an embalmer with four canopic jars on a yoke, each holding a gift (its knob's colour): swiftness,
 * mending, strength, warding. It hangs back and pours a jar's gift on a hurt or fighting ally. An arrow, or a blow of 4+, knocks a jar off
 * the yoke: it shatters and its gift spills as a cloud that anyone standing in it takes, you included. Answer: break the jars, use the
 * spilled gifts, or kill it before its allies are blessed.
 */
public class CanopicPriest extends Kin {
    private static final EntityDataAccessor<Integer> JARS = SynchedEntityData.defineId(CanopicPriest.class, EntityDataSerializers.INT);
    private static final List<MobEffect> GIFTS = List.of(MobEffects.MOVEMENT_SPEED, MobEffects.REGENERATION, MobEffects.DAMAGE_BOOST, MobEffects.DAMAGE_RESISTANCE);
    private static final int[] COLOURS = {0x4FA88A, 0xB04A3A, 0xC8A040, 0x8A8F96};

    public CanopicPriest(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("pour", "pour", 20, 70, 0, 20, 10, true, e -> intact() > 0 && ally() != null, (tg, t) -> {
            if (t == 12) {
                Mob m = ally();
                int j = pickJar();
                if (m == null || j < 0) return;
                m.addEffect(new MobEffectInstance(GIFTS.get(j), 200, 0));
                line(dustOf(COLOURS[j]), position().add(0, 1.4, 0), m.position().add(0, m.getBbHeight(), 0), 0.4);
                particles(dustOf(COLOURS[j]), m.position().add(0, m.getBbHeight() * 0.6, 0), 12, 0.4, 0);
                sound(SoundEvents.BREWING_STAND_BREW, 0.9f, 1.3f);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22).add(Attributes.ARMOR, 2).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.FOLLOW_RANGE, 24);
    }

    private static net.minecraft.core.particles.DustParticleOptions dustOf(int c) {
        return new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), 1.0f);
    }

    /** Whether jar i (0 swiftness, 1 mending, 2 strength, 3 warding) has been knocked off. */
    public boolean broken(int i) {
        return (entityData.get(JARS) & 1 << i) != 0;
    }

    private int intact() {
        return 4 - Integer.bitCount(entityData.get(JARS));
    }

    private int pickJar() {
        int n = intact();
        if (n == 0) return -1;
        int k = random.nextInt(n);
        for (int i = 0; i < 4; i++) if (!broken(i) && k-- == 0) return i;
        return -1;
    }

    private Mob ally() {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(9), m -> m != this && m.isAlive() && friend(m) && m.getTarget() != null)
                .stream().min((a, b) -> Float.compare(a.getHealth() / a.getMaxHealth(), b.getHealth() / b.getMaxHealth())).orElse(null);
    }

    private void shatter(int j) {
        entityData.set(JARS, entityData.get(JARS) | 1 << j);
        sound(SoundEvents.DECORATED_POT_SHATTER, 1.3f, 1.0f);
        Vec3 at = position().add(0, 0.2, 0);
        AreaEffectCloud cloud = new AreaEffectCloud(level(), at.x, at.y, at.z);
        cloud.setRadius(2.5f);
        cloud.setDuration(140);
        cloud.setRadiusPerTick(-0.005f);
        cloud.setFixedColor(COLOURS[j]);
        cloud.addEffect(new MobEffectInstance(GIFTS.get(j), 200, 0));
        level().addFreshEntity(cloud);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && !isDeadOrDying() && intact() > 0 && (src.getDirectEntity() instanceof Projectile || amount >= 4))
            shatter(pickJar());
        return hit;
    }

    @Override
    protected double preferredRange() {
        return 7;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 5) {
            Vec3 away = position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(4);
            getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.1);
            return;
        }
        super.approach(target, dist);
    }

    @Override
    protected int tint() {
        return 0x4A6FB0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(JARS, 0);
    }
}
