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

import java.util.HashMap;
import java.util.Map;

/**
 * Pillar Sentinel (Stone Labyrinth, new): a coiling temple pillar that never moves, with a stone sweep arm round its middle ending in a spiked
 * maul (reach two blocks, knee to hip high). With someone near, the arm turns like a turnstile (a turn every three seconds); every eight
 * seconds it grinds to a stop (the pillar shudders), then turns the other way, faster, for four seconds. The arm strikes whoever it passes
 * through unless they are in the air over it. Answer: jump the arm, time your way in, hit the pillar's face; or stay out of its reach.
 * The arm's angle is synced and drawn by the renderer (no clip touches the arm bone), so the blow lands where the arm is seen.
 */
public class PillarSentinel extends Kin {
    private static final EntityDataAccessor<Float> ANGLE = SynchedEntityData.defineId(PillarSentinel.class, EntityDataSerializers.FLOAT);
    private float prevAngle, dir = 1, speed = 1.5f;
    private int fastUntil, nextWind = 160;
    private float homeYaw = Float.NaN;
    private final Map<LivingEntity, Integer> struck = new HashMap<>();

    public PillarSentinel(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("wind", "wind", 20, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 0) sound(SoundEvents.GRINDSTONE_USE, 1.4f, 0.5f);
            if (t == 19) { dir = -dir; fastUntil = tickCount + 80; sound(SoundEvents.PISTON_EXTEND, 1.0f, 0.5f); }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44).add(Attributes.ARMOR, 12).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 16);
    }

    /** The arm's angle (degrees about y, model frame), smoothed between ticks for the renderer. */
    public float armAngle(float partialTick) {
        return prevAngle + (entityData.get(ANGLE) - prevAngle) * partialTick;
    }

    /** The arm's direction in the world: the model's +x turned by the arm angle, then by the body yaw (as the renderer draws it). */
    private Vec3 armDir() {
        double t = Math.toRadians(entityData.get(ANGLE)), f = Math.toRadians(180 - yBodyRot);
        double vx = -Math.cos(t), vz = Math.sin(t);                     // GeckoLib bakes file +x at model -x; bone Y turn (x' = x cos + z sin)
        return new Vec3(vx * Math.cos(f) + vz * Math.sin(f), 0, -vx * Math.sin(f) + vz * Math.cos(f));   // then the body turn, 180 - yaw
    }

    @Override
    public void tick() {
        if (Float.isNaN(homeYaw)) homeYaw = getYRot();
        setYRot(homeYaw); yBodyRot = homeYaw; yHeadRot = homeYaw; yBodyRotO = homeYaw;
        prevAngle = entityData.get(ANGLE);
        super.tick();
        if (level().isClientSide || isDeadOrDying()) return;
        LivingEntity tg = getTarget();
        boolean near = tg != null && distanceTo(tg) < 10;
        float want = !near ? 1.5f : tickCount < fastUntil ? 13f : 6f;
        speed += (want - speed) * 0.15f;
        if ("wind".equals(doing())) speed *= 0.6f;
        float a = entityData.get(ANGLE) + dir * speed;
        entityData.set(ANGLE, a % 360f);
        if (near && !busy() && --nextWind <= 0) { start("wind", tg); nextWind = 160; }
        Vec3 d = armDir(), base = position();
        if (speed > 2) particles(dust(0.9f), base.add(d.scale(1.75)).add(0, 0.7, 0), 1, 0.1, 0);
        if (speed < 2) return;
        struck.values().removeIf(t -> t < tickCount);
        for (LivingEntity e : foes(base, 2.3)) {
            if (struck.containsKey(e)) continue;
            Vec3 to = e.position().subtract(base).multiply(1, 0, 1);
            double r = to.length();
            if (r < 0.35 || r > 2.2) continue;
            double cos = to.normalize().dot(d);
            if (cos < Math.cos(Math.toRadians(14 + speed))) continue;
            if (e.getY() > getY() + 0.85) continue;                     // over the arm: a clean jump
            Vec3 tan = new Vec3(-d.z, 0, d.x).scale(dir);
            if (e.hurt(damageSources().mobAttack(this), dmg() * (speed > 9 ? 1.4f : 1f))) {
                e.push(tan.x * 1.1, 0.35, tan.z * 1.1);
                e.hurtMarked = true;
                sound(SoundEvents.STONE_HIT, 1.2f, 0.6f);
                particles(ParticleTypes.CRIT, e.position().add(0, 0.6, 0), 8, 0.3, 0.1);
            }
            struck.put(e, tickCount + 12);
        }
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        return true;                                                    // never walks; its moves are its own clock
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected int tint() {
        return 0x9A90B0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GRINDSTONE_USE;
    }

    @Override
    protected float getSoundVolume() {
        return 0.3f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ANGLE, 0f);
    }
}
