package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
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
 * Observer Array (Magnetic Caves miniboss): the magnet works' watch, three camera eyes on a galena ring that turns where it stands. From each
 * side eye a line of lightning runs out across the floor, knee high, eight blocks long; as the ring turns they sweep the room (jump them).
 * The top eye aims (it leans and crackles for a second) and fires a bolt at you. Every third of its health lost blows out an eye: first the
 * right sweep goes, then the left; with both side eyes gone the ring turns faster and the top eye fires twice as often.
 * Answer: read the sweep and jump it; strike between bolts.
 */
public class ObserverArray extends Kin {
    private static final EntityDataAccessor<Integer> EYES = SynchedEntityData.defineId(ObserverArray.class, EntityDataSerializers.INT);
    private static final double SCALE = 3.0 / 16, SWEEP = 8;
    private final Map<Integer, Integer> shocked = new HashMap<>();

    public ObserverArray(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("bolt", "charge", 26, 70, 0, 20, 10, true, e -> hasLineOfSight(e), (tg, t) -> {
            Vec3 eye = eyePos(0);
            if (t < 20 && t % 3 == 0) particles(ParticleTypes.ELECTRIC_SPARK, eye, 4, 0.2, 0.05);
            if (t == 0) sound(SoundEvents.BEACON_POWER_SELECT, 1.2f, 1.4f);
            if (t == 20 && tg != null && hasLineOfSight(tg)) {
                Vec3 at = tg.position().add(0, tg.getBbHeight() * 0.5, 0);
                line(ParticleTypes.ELECTRIC_SPARK, eye, at, 0.3);
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0f, 1.6f);
                tg.hurt(damageSources().lightningBolt(), dmg());
            }
        });
        move("bolt_fast", "charge", 26, 30, 0, 20, 0, true, e -> eyes() == 1 && hasLineOfSight(e), (tg, t) -> {
            Vec3 eye = eyePos(0);
            if (t < 20 && t % 3 == 0) particles(ParticleTypes.ELECTRIC_SPARK, eye, 4, 0.2, 0.05);
            if (t == 20 && tg != null && hasLineOfSight(tg)) {
                line(ParticleTypes.ELECTRIC_SPARK, eye, tg.position().add(0, tg.getBbHeight() * 0.5, 0), 0.3);
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0f, 1.6f);
                tg.hurt(damageSources().lightningBolt(), dmg());
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 240).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 32);
    }

    /** Eyes left: 3 all, 2 the right side eye gone, 1 only the top eye. */
    public int eyes() {
        return entityData.get(EYES);
    }

    /** An eye's place in the world: 0 top, 1 left, 2 right (the ring's own yaw turns them). */
    private Vec3 eyePos(int i) {
        double[][] local = {{0, 22}, {9, 8}, {-9, 8}};
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        double x = local[i][0] * SCALE;
        return position().add(-Mth.cos(yaw) * x, local[i][1] * SCALE, -Mth.sin(yaw) * x);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isDeadOrDying()) return;
        if (getTarget() == null) return;
        float yaw = getYRot() + (eyes() == 1 ? 2.2f : 1.3f);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        for (int i = 1; i <= 2; i++) {
            if (i == 2 && eyes() < 3 || i == 1 && eyes() < 2) continue;
            Vec3 from = eyePos(i), dir = from.subtract(position()).multiply(1, 0, 1).normalize();
            Vec3 a = new Vec3(from.x, getY() + 0.45, from.z), b = a.add(dir.scale(SWEEP));
            if (tickCount % 2 == 0) line(ParticleTypes.ELECTRIC_SPARK, a, b, 0.6);
            for (LivingEntity e : foes(a.add(b).scale(0.5), SWEEP / 2 + 1)) {
                Vec3 c = e.position();
                double k = Mth.clamp(c.subtract(a).multiply(1, 0, 1).dot(dir), 0, SWEEP);
                Vec3 near = a.add(dir.scale(k));
                if (near.multiply(1, 0, 1).distanceTo(c.multiply(1, 0, 1)) > 0.5 + e.getBbWidth() / 2) continue;
                if (e.getY() > a.y + 0.15) continue;                                            // jumped it
                Integer last = shocked.get(e.getId());
                if (last != null && tickCount - last < 10) continue;
                shocked.put(e.getId(), tickCount);
                if (e.hurt(damageSources().lightningBolt(), 4)) {
                    e.push(dir.x * 0.5, 0.3, dir.z * 0.5);
                    e.hurtMarked = true;
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (!hit || level().isClientSide || isDeadOrDying()) return hit;
        float f = getHealth() / getMaxHealth();
        int want = f > 2 / 3f ? 3 : f > 1 / 3f ? 2 : 1;
        if (want < eyes()) {
            entityData.set(EYES, want);
            Vec3 at = eyePos(want == 2 ? 2 : 1);
            sound(SoundEvents.GENERIC_EXPLODE, 1.0f, 1.4f);
            particles(ParticleTypes.EXPLOSION, at, 1, 0, 0);
            particles(ParticleTypes.ELECTRIC_SPARK, at, 30, 0.5, 0.2);
        }
        return hit;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        getNavigation().stop();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    protected int tint() {
        return 0x4F8CF0;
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
        return SoundEvents.BEACON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BEACON_DEACTIVATE;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(EYES, 3);
    }
}
