package com.groid.cinematics.memory.delve.kin;

import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Rad Tick (Toxic Caves, new): a tick swollen with waste. It leaps at you and, if it lands, clings to your back: it drains a heart's
 * worth every second and a half and nothing knocks it loose. Shake it off by sprinting or crouching for a second (or any blow on it);
 * it lets go after eight seconds anyway and lands stunned. Answer: sidestep the leap, or shake it off at once.
 */
public class RadTick extends Kin {
    private static final EntityDataAccessor<Boolean> LATCHED = SynchedEntityData.defineId(RadTick.class, EntityDataSerializers.BOOLEAN);
    private LivingEntity host;
    private int latchedAt, shake;

    public RadTick(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("leap", "leap", 12, 50, 0, 6, 10, false, e -> !latched(), (tg, t) -> {
            if (tg == null) return;
            if (t == 2) {
                Vec3 d = tg.position().subtract(position()).multiply(1, 0, 1).normalize();
                setDeltaMovement(d.x * 0.75, 0.42, d.z * 0.75);
                sound(SoundEvents.SPIDER_AMBIENT, 0.8f, 1.8f);
            }
            if (t > 3 && !latched() && tg.isAlive() && distanceTo(tg) < 1.4) latch(tg);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.ATTACK_DAMAGE, 2).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    public boolean latched() {
        return entityData.get(LATCHED);
    }

    private void latch(LivingEntity tg) {
        host = tg; latchedAt = tickCount; shake = 0;
        entityData.set(LATCHED, true);
        stopMove();
        setNoGravity(true); noPhysics = true;
        sound(SoundEvents.SLIME_ATTACK, 1.0f, 1.6f);
        if (tg instanceof Player p) p.displayClientMessage(Component.literal("A Rad Tick latched on! Sprint or crouch to shake it off."), true);
    }

    private void drop(boolean stunned) {
        if (!latched()) return;
        entityData.set(LATCHED, false);
        setNoGravity(false); noPhysics = false;
        if (host != null) setPos(host.getX() + (random.nextDouble() - 0.5), host.getY(), host.getZ() + (random.nextDouble() - 0.5));
        host = null;
        if (stunned) stagger(40);
        sound(SoundEvents.SLIME_SQUISH_SMALL, 1.0f, 1.4f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !latched()) return;
        if (host == null || !host.isAlive() || tickCount - latchedAt > 160) { drop(true); return; }
        Vec3 back = Vec3.directionFromRotation(0, host.getYRot()).scale(-0.3);
        setPos(host.getX() + back.x, host.getY() + host.getBbHeight() * 0.55, host.getZ() + back.z);
        setYRot(host.getYRot()); yBodyRot = getYRot();
        setDeltaMovement(Vec3.ZERO);
        if ((tickCount - latchedAt) % 30 == 29) {
            host.hurt(damageSources().indirectMagic(this, this), 2);
            particles(dust(0.8f), position(), 6, 0.3, 0.02);
        }
        if (host.isSprinting() || host.isShiftKeyDown()) { if (++shake >= 20) drop(true); }
        else shake = Math.max(0, shake - 1);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide) drop(true);
        return hit;
    }

    @Override
    public void remove(RemovalReason r) {
        if (!level().isClientSide) { entityData.set(LATCHED, false); host = null; }
        super.remove(r);
    }

    @Override
    public boolean isPushable() {
        return !latched() && super.isPushable();
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        return latched();
    }

    @Override
    protected double preferredRange() {
        return 3.0;
    }

    @Override
    protected int tint() {
        return 0x48B020;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(latched() ? "latched" : moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LATCHED, false);
    }
}
