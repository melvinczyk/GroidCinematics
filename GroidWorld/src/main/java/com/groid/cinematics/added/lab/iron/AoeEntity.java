package com.groid.cinematics.added.lab.iron;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** GROID: in place of Iron's area-of-effect entity: a disc of {radius} that applies its effect to the living in it every {reapplicationDelay}. */
public abstract class AoeEntity extends Projectile implements AntiMagicSusceptible {
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AoeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_CIRCULAR = SynchedEntityData.defineId(AoeEntity.class, EntityDataSerializers.BOOLEAN);
    protected final HashMap<Entity, Integer> victims = new HashMap<>();
    protected int duration = 600;
    protected int reapplicationDelay = 10;
    protected int durationOnUse;
    protected float radiusOnUse;
    protected float radiusPerTick;
    protected int effectDuration;
    protected float damage;

    protected AoeEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.blocksBuilding = false;
    }

    public abstract void applyEffect(LivingEntity target);

    public abstract Optional<ParticleOptions> getParticle();

    public float getParticleCount() { return 4.0f * getRadius() * getRadius(); }

    protected float particleYOffset() { return 0.25f; }

    protected float getParticleSpeedModifier() { return 1.0f; }

    protected boolean canHitTargetForGroundContext(LivingEntity target) { return target.onGround() || target.getY() - this.getY() < 0.5; }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_RADIUS, 0.5f);
        this.entityData.define(DATA_CIRCULAR, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > duration) { this.discard(); return; }
        if (!this.level().isClientSide) {
            if (this.tickCount % 5 == 0) checkHits();
            if (radiusPerTick != 0) setRadius(getRadius() + radiusPerTick);
        } else {
            ambientParticles();
        }
        this.setPos(this.position().add(this.getDeltaMovement()));
    }

    public void checkHits() {
        if (this.level().isClientSide) return;
        victims.entrySet().removeIf(e -> e.getValue() < this.tickCount);
        float r = getRadius();
        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
        boolean hit = false;
        for (LivingEntity t : targets) {
            if (!t.isAlive() || t.isSpectator() || victims.containsKey(t)) continue;
            if (isCircular() && t.distanceToSqr(this.getX(), t.getY(), this.getZ()) > r * r) continue;
            if (!canHitEntity(t) || !canHitTargetForGroundContext(t)) continue;
            applyEffect(t);
            victims.put(t, this.tickCount + reapplicationDelay);
            hit = true;
        }
        if (hit) {
            if (radiusOnUse != 0) setRadius(getRadius() + radiusOnUse);
            if (durationOnUse != 0) duration += durationOnUse;
        }
    }

    public void ambientParticles() {
        getParticle().ifPresent(p -> {
            float r = getRadius();
            int n = (int) Math.min(80, getParticleCount() * 0.1f);
            for (int i = 0; i < n; i++) {
                double a = this.random.nextDouble() * Math.PI * 2, d = Math.sqrt(this.random.nextDouble()) * r;
                this.level().addParticle(p, this.getX() + Math.cos(a) * d, this.getY() + particleYOffset(), this.getZ() + Math.sin(a) * d, 0, 0.02 * getParticleSpeedModifier(), 0);
            }
        });
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        Entity owner = this.getOwner();
        return e != owner && !(owner != null && e.isAlliedTo(owner)) && super.canHitEntity(e);
    }

    public void setRadius(float r) {
        if (!this.level().isClientSide) this.entityData.set(DATA_RADIUS, Math.min(r, 64.0f));
    }

    public float getRadius() { return this.entityData.get(DATA_RADIUS); }

    public void setCircular() { this.entityData.set(DATA_CIRCULAR, true); }

    public boolean isCircular() { return this.entityData.get(DATA_CIRCULAR); }

    public void setDuration(int d) { this.duration = d; }

    public int getDuration() { return duration; }

    public void setDamage(float d) { this.damage = d; }

    public float getDamage() { return damage; }

    public void setEffectDuration(int d) { this.effectDuration = d; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_RADIUS.equals(key)) this.refreshDimensions();
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) { return EntityDimensions.scalable(getRadius() * 2.0f, 0.8f); }

    @Override
    public void onAntiMagic(MagicData magicData) { this.discard(); }

    @Override
    public boolean isPickable() { return false; }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Age", this.tickCount);
        tag.putInt("Duration", duration);
        tag.putFloat("Radius", getRadius());
        tag.putFloat("Damage", damage);
        tag.putBoolean("Circular", isCircular());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.tickCount = tag.getInt("Age");
        duration = tag.getInt("Duration");
        setRadius(tag.getFloat("Radius"));
        damage = tag.getFloat("Damage");
        if (tag.getBoolean("Circular")) setCircular();
    }

    AABB unusedBox() { return getBoundingBox(); }
}
