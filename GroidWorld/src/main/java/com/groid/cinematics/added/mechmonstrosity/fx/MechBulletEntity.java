package com.groid.cinematics.added.mechmonstrosity.fx;

import com.groid.cinematics.added.mechmonstrosity.combat.MechFx;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** GROID: one gatling round: a fast tracer bolt that flies straight (a hair of drop), hurts the first thing it meets and bursts on a block. Drawn by client/fx/MechBulletRenderer. */
public class MechBulletEntity extends Projectile {
    public float damage = 3.5f;

    public MechBulletEntity(EntityType<? extends MechBulletEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public static MechBulletEntity fire(ServerLevel level, MechMonstrosityEntity owner, Vec3 from, Vec3 dir, double speed, float damage) {
        MechBulletEntity b = new MechBulletEntity(MechmonstrosityModEntities.MECH_BULLET.get(), level);
        b.setOwner(owner);
        b.setPos(from);
        b.setDeltaMovement(dir.normalize().scale(speed));
        b.damage = damage;
        b.setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
        b.setXRot((float) -Math.toDegrees(Math.asin(dir.normalize().y)));
        level.addFreshEntity(b);
        return b;
    }

    protected void defineSynchedData() {}

    public void tick() {
        super.tick();
        Vec3 v = this.getDeltaMovement();
        if (!this.level().isClientSide) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                this.onHit(hit);
                return;
            }
            if (this.tickCount > 50) {
                this.discard();
                return;
            }
        }
        this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
        this.setDeltaMovement(v.x, v.y - 0.012, v.z);
    }

    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof MechBulletEntity) && !e.getType().toString().contains("mech_") && (!(e instanceof LivingEntity l) || MechFx.hittable(l));
    }

    protected void onHitEntity(EntityHitResult hit) {
        if (this.getOwner() instanceof MechMonstrosityEntity boss && hit.getEntity() instanceof LivingEntity v) MechFx.hurt(boss, v, damage);
        burst(hit.getLocation());
    }

    protected void onHitBlock(BlockHitResult hit) {
        burst(hit.getLocation());
    }

    private void burst(Vec3 at) {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 6, 0.15, 0.15, 0.15, 0.3);
            level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 2, 0.1, 0.1, 0.1, 0.02);
            MechFx.sound(level, at, SoundEvents.ARROW_HIT, 0.6f, 1.8f);
        }
        this.discard();
    }

    protected void readAdditionalSaveData(CompoundTag tag) {}

    protected void addAdditionalSaveData(CompoundTag tag) {}

    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
