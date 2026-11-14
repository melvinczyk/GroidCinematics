/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.AcidSplat;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.TrapCrown;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AcidBlob
extends Entity {
    private int life = 60;
    private int owner = -1;

    public AcidBlob(EntityType<? extends AcidBlob> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    static AcidBlob spit(ServerLevel level, TrapCrown crown, Vec3 at, Vec3 v, int life) {
        AcidBlob b = new AcidBlob(Beasts.ACID_BLOB.get(), (Level)level);
        b.setPos(at.x, at.y, at.z);
        b.setDeltaMovement(v);
        b.life = life;
        b.owner = crown.getId();
        b.aim();
        level.addFreshEntity((Entity)b);
        return b;
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
    }

    private void aim() {
        Vec3 v = this.getDeltaMovement();
        if (v.lengthSqr() < 1.0E-6) {
            return;
        }
        this.setYRot((float)(Mth.atan2((double)v.x, (double)v.z) * 57.29577951308232));
        this.setXRot((float)(Mth.atan2((double)v.y, (double)v.horizontalDistance()) * 57.29577951308232));
    }

    public void tick() {
        super.tick();
        Vec3 v = this.getDeltaMovement().add(0.0, -0.04, 0.0);
        this.setDeltaMovement(v);
        Vec3 next = this.position().add(v);
        float yr = this.getYRot();
        float xr = this.getXRot();
        boolean blocked = !this.level().getBlockState(BlockPos.containing((Position)next)).getCollisionShape((BlockGetter)this.level(), BlockPos.containing((Position)next)).isEmpty();
        this.setPos(next.x, next.y, next.z);
        this.aim();
        this.yRotO = yr;
        this.xRotO = xr;
        if (this.level().isClientSide) {
            if (this.tickCount % 2 == 0) {
                this.level().addParticle((ParticleOptions)ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), -v.x * 0.1, -0.05, -v.z * 0.1);
            }
            if (this.tickCount % 3 == 0) {
                this.level().addParticle((ParticleOptions)BeastFx.SPRAY.get().of(12380232, 0.7f), this.getX() - v.x, this.getY() - v.y, this.getZ() - v.z, 0.0, -0.08, 0.0);
            }
            return;
        }
        ServerLevel sl = (ServerLevel)this.level();
        Iterator iterator = sl.getEntitiesOfClass(Projectile.class, new AABB(next, next).inflate(0.9), p -> p.isAlive() && p.getDeltaMovement().lengthSqr() > 0.04 && !(p.getOwner() instanceof TrapCrown)).iterator();
        if (iterator.hasNext()) {
            Projectile p2 = (Projectile)iterator.next();
            this.pop(sl, false);
            return;
        }
        boolean hit = blocked || --this.life <= 0;
        for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, new AABB(next, next).inflate(0.6), e -> {
            Player p;
            return e.isAlive() && !(e instanceof TrapCrown) && (!(e instanceof Player) || !(p = (Player)e).isCreative() && !p.isSpectator());
        })) {
            Player p3;
            if (e2 instanceof Player && (p3 = (Player)e2).isBlocking() && p3.getLookAngle().dot(this.position().subtract(p3.getEyePosition()).normalize()) > 0.2) {
                ItemStack stack = p3.getUseItem();
                stack.hurtAndBreak(4, (LivingEntity)p3, x_ -> x_.broadcastBreakEvent(p3.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
                p3.getCooldowns().addCooldown(stack.getItem(), 80);
                p3.stopUsingItem();
                sl.playSound(null, p3.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 0.8f);
                this.pop(sl, true);
                return;
            }
            hit = true;
        }
        if (hit) {
            TrapCrown c;
            Entity entity = this.level().getEntity(this.owner);
            if (entity instanceof TrapCrown && (c = (TrapCrown)entity).isAlive()) {
                c.burst((ServerLevel)this.level(), this.position(), c.phase());
            } else {
                AcidSplat.lay((ServerLevel)this.level(), AcidSplat.floor((ServerLevel)this.level(), this.position()), 90, 2.6f);
            }
            this.discard();
        }
    }

    private void pop(ServerLevel level, boolean shield) {
        level.sendParticles((ParticleOptions)BeastFx.SPRAY.get().of(12380232, 1.0f), this.getX(), this.getY(), this.getZ(), shield ? 10 : 16, 0.3, 0.3, 0.3, shield ? 0.05 : 0.15);
        level.sendParticles((ParticleOptions)ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), 8, 0.25, 0.25, 0.25, 0.1);
        level.playSound(null, this.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.2f, shield ? 0.8f : 1.3f);
        this.discard();
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 9216.0;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}

