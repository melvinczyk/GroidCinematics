package com.groid.cinematics.added.lab.iron;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** GROID: in place of Iron's magic projectile: flies straight at its speed, hits the first thing in its way, expires after 15 s. */
public abstract class AbstractMagicProjectile extends Projectile implements AntiMagicSusceptible {
    protected static final int EXPIRE_TIME = 300;
    protected float damage;
    protected float explosionRadius;
    protected int age;

    protected AbstractMagicProjectile(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    public abstract void trailParticles();

    public abstract void impactParticles(double x, double y, double z);

    public abstract float getSpeed();

    public abstract Optional<Supplier<SoundEvent>> getImpactSound();

    public void shoot(Vec3 rotation) { this.setDeltaMovement(rotation.scale(this.getSpeed())); }

    /** Iron's: a projectile that hit something is gone. */
    protected void discardHelper(HitResult hit) {
        if (!this.level().isClientSide) this.discard();
    }

    public float getDamage() { return damage; }

    public void setDamage(float damage) { this.damage = damage; }

    public float getExplosionRadius() { return explosionRadius; }

    public void setExplosionRadius(float r) { this.explosionRadius = r; }

    public boolean respectsGravity() { return false; }

    @Override
    protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        if (++age > EXPIRE_TIME) { this.discard(); return; }
        if (!this.level().isClientSide) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) this.onHit(hit);
        } else {
            this.trailParticles();
        }
        Vec3 d = this.getDeltaMovement();
        this.setPos(this.getX() + d.x, this.getY() + d.y, this.getZ() + d.z);
        ProjectileUtil.rotateTowardsMovement(this, 1.0f);
        if (!this.isNoGravity() && respectsGravity()) this.setDeltaMovement(d.add(0, -0.05, 0));
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        Vec3 p = hit.getLocation();
        if (!this.level().isClientSide) {
            getImpactSound().ifPresent(s -> this.level().playSound(null, p.x, p.y, p.z, s.get(), SoundSource.NEUTRAL, 2.0f, 0.9f + this.random.nextFloat() * 0.2f));
        } else {
            impactParticles(p.x, p.y, p.z);
        }
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && e != this.getOwner() && !(this.getOwner() != null && e.isAlliedTo(this.getOwner()));
    }

    @Override
    public void onAntiMagic(MagicData magicData) { this.discard(); }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
        tag.putFloat("ExplosionRadius", explosionRadius);
        tag.putInt("Age", age);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
        explosionRadius = tag.getFloat("ExplosionRadius");
        age = tag.getInt("Age");
    }
}
