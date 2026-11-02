package com.groid.cinematics.added.soulslike.melkor.entity;

import com.groid.cinematics.added.soulslike.melkor.MelkorRegistry;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorEffectFrames;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MelkorFireWaveEntity
extends Entity
implements GeoAnimatable {
    private static final EntityDataAccessor<Integer> DATA_AGE = SynchedEntityData.defineId(MelkorFireWaveEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final int[][] HIT_POINTS = new int[22][];
    private static final double HIT_RADIUS = 1.5;
    private static final double DAMAGE = 8.0;
    private static final int SPAWN_TICK = 8;
    private static final double SEGMENT_DISTANCE = 12.0;
    private static final int MAX_SEGMENTS = 4;
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private int segment;
    @Nullable
    private UUID ownerId;
    private double ownerDamage;
    private static final RawAnimation WAVE;

    public MelkorFireWaveEntity(EntityType<? extends MelkorFireWaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_AGE, 0);
    }

    public int age() {
        return (Integer)this.entityData.get(DATA_AGE);
    }

    public void setSegment(int segment) {
        this.segment = segment;
    }

    public void setPlayerOwner(Player owner, double damage) {
        this.ownerId = owner.getUUID();
        this.ownerDamage = damage;
    }

    private DamageSource hitSource() {
        Player owner = this.ownerId == null ? null : this.level().getPlayerByUUID(this.ownerId);
        return owner != null ? this.damageSources().playerAttack(owner) : this.damageSources().onFire();
    }

    private void tickSound(int age) {
        if (age != 2) {
            return;
        }
        SoundEvent sound = ModSounds.get("slb.te.small_fire_burst");
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 0.9f);
        }
    }

    private void tickParticles(int age) {
        if (age < 2 || age > 13) {
            return;
        }
        int[] points = HIT_POINTS[age].length > 0 ? HIT_POINTS[age] : HIT_POINTS[age - 1];
        Vec3 dir = this.forward();
        Vec3 side = new Vec3(-dir.z, 0.0, dir.x);
        for (int distance : points) {
            Vec3 at = this.position().add(dir.scale((double)distance));
            for (int i = 0; i < 2; ++i) {
                double across = (this.random.nextDouble() * 2.0 - 1.0) * 1.5;
                this.level().addParticle((ParticleOptions)ParticleTypes.FLAME, at.x + side.x * across, at.y + 0.1, at.z + side.z * across, 0.0, 0.04 + this.random.nextDouble() * 0.08, 0.0);
            }
        }
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.tickParticles(this.age());
            return;
        }
        int age = (Integer)this.entityData.get(DATA_AGE);
        this.entityData.set(DATA_AGE, (age + 1));
        this.tickSound(age);
        this.hitAlongWave(age);
        if (age == 8 && this.segment < 4) {
            this.spawnNextSegment();
        }
        if (age >= MelkorEffectFrames.WAVE.length) {
            this.discard();
        }
    }

    private void hitAlongWave(int age) {
        if (age < 0 || age >= HIT_POINTS.length) {
            return;
        }
        int[] points = HIT_POINTS[age];
        if (points.length == 0) {
            return;
        }
        boolean fromPlayer = this.ownerId != null;
        double damage = fromPlayer ? this.ownerDamage : 8.0 * (Double)MelkorConfig.DAMAGE_MULTIPLIER.get();
        DamageSource source = fromPlayer ? this.hitSource() : this.damageSources().onFire();
        Vec3 dir = this.forward();
        for (int distance : points) {
            Vec3 probe = this.position().add(dir.scale((double)distance));
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().move(dir.scale((double)distance)).inflate(2.5))) {
                if (!victim.isAlive() || victim instanceof MelkorEntity) continue;
                if (victim instanceof Player) {
                    Player player = (Player)victim;
                    if (fromPlayer || player.isCreative() || player.isSpectator()) continue;
                }
                if (!(victim.position().distanceTo(probe) <= 1.5)) continue;
                victim.hurt(source, (float)damage);
            }
        }
    }

    private void spawnNextSegment() {
        MelkorFireWaveEntity next = (MelkorFireWaveEntity)((EntityType)MelkorRegistry.MELKOR_FIRE_WAVE.get()).create(this.level());
        if (next == null) {
            return;
        }
        Vec3 to = this.position().add(this.forward().scale(12.0));
        next.moveTo(to.x, to.y, to.z, this.getYRot(), 0.0f);
        next.yRotO = this.getYRot();
        next.setSegment(this.segment + 1);
        next.ownerId = this.ownerId;
        next.ownerDamage = this.ownerDamage;
        this.level().addFreshEntity((Entity)next);
    }

    private Vec3 forward() {
        double yaw = Math.toRadians(this.getYRot());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(DATA_AGE, tag.getInt("Age"));
        this.segment = tag.getInt("Segment");
        if (tag.hasUUID("Owner")) {
            this.ownerId = tag.getUUID("Owner");
            this.ownerDamage = tag.getDouble("OwnerDamage");
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", this.age());
        tag.putInt("Segment", this.segment);
        if (this.ownerId != null) {
            tag.putUUID("Owner", this.ownerId);
            tag.putDouble("OwnerDamage", this.ownerDamage);
        }
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    public boolean isPickable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 0, state -> state.setAndContinue(WAVE))});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animatableCache;
    }

    public double getTick(Object entity) {
        return this.tickCount;
    }

    static {
        for (int i = 0; i < HIT_POINTS.length; ++i) {
            MelkorFireWaveEntity.HIT_POINTS[i] = new int[0];
        }
        MelkorFireWaveEntity.HIT_POINTS[2] = new int[]{2};
        MelkorFireWaveEntity.HIT_POINTS[4] = new int[]{4, 6, 8};
        MelkorFireWaveEntity.HIT_POINTS[6] = new int[]{7, 9};
        MelkorFireWaveEntity.HIT_POINTS[8] = new int[]{7, 9, 11, 13, 15};
        MelkorFireWaveEntity.HIT_POINTS[10] = new int[]{8, 10, 12, 14, 16};
        MelkorFireWaveEntity.HIT_POINTS[12] = new int[]{12};
        WAVE = RawAnimation.begin().thenPlay("animation");
    }
}

