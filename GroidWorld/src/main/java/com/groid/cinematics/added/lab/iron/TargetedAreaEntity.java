package com.groid.cinematics.added.lab.iron;
import com.groid.cinematics.added.lab.LabEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** GROID: in place of Iron's targeted-area marker: a ring of coloured dust on the ground where an attack will land, gone after {duration}. */
public class TargetedAreaEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(TargetedAreaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(TargetedAreaEntity.class, EntityDataSerializers.INT);
    private int duration = 20;
    private Entity owner;
    private boolean fade;

    public TargetedAreaEntity(EntityType<? extends TargetedAreaEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static TargetedAreaEntity createTargetAreaEntity(Level level, Vec3 center, float radius, int color) {
        TargetedAreaEntity e = new TargetedAreaEntity(LabEntities.TARGET_AREA.get(), level);
        e.setPos(center);
        e.entityData.set(DATA_RADIUS, radius);
        e.entityData.set(DATA_COLOR, color);
        level.addFreshEntity(e);
        return e;
    }

    public static TargetedAreaEntity createTargetAreaEntity(Level level, Vec3 center, float radius, int color, Entity owner) {
        TargetedAreaEntity e = createTargetAreaEntity(level, center, radius, color);
        e.setOwner(owner);
        return e;
    }

    public void setDuration(int d) { this.duration = d; }

    public void setOwner(Entity owner) { this.owner = owner; }

    public void setShouldFade(boolean fade) { this.fade = fade; }

    public float getRadius() { return this.entityData.get(DATA_RADIUS); }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.tickCount > duration || (owner != null && owner.isRemoved())) this.discard();
            return;
        }
        int c = this.entityData.get(DATA_COLOR);
        Vector3f col = new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f);
        float r = getRadius();
        int n = Math.max(8, (int) (r * 6));
        for (int i = 0; i < n; i++) {
            if (this.random.nextInt(3) != 0) continue;
            double a = (Math.PI * 2 * i) / n;
            this.level().addParticle(new DustParticleOptions(col, 1.2f), this.getX() + Math.cos(a) * r, this.getY() + 0.1, this.getZ() + Math.sin(a) * r, 0, 0, 0);
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_RADIUS, 1.0f);
        this.entityData.define(DATA_COLOR, 0xFFFFFF);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) { this.discard(); }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
