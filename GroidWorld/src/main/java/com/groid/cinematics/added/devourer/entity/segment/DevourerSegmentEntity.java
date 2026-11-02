package com.groid.cinematics.added.devourer.entity.segment;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.DogGlowColor;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import com.groid.cinematics.added.devourer.network.DogHitTracker;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DevourerSegmentEntity
extends LivingEntity
implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    protected static final double CONTACT_KNOCKBACK = 1.2;
    private static final int HEAD_LOST_GRACE_TICKS = 20;
    private static final double FOLLOW_LERP_FACTOR = 1.0;
    private static final float CLIENT_ROTATION_SMOOTHING = 0.5f;
    private static final int CLIENT_LERP_MAX_STEPS = 2;
    private static final byte EVENT_HURT_FLASH = 60;
    private int hurtFlashTicks;
    private static final EntityDataAccessor<Integer> SEGMENT_INDEX = SynchedEntityData.defineId(DevourerSegmentEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    @Nullable
    protected UUID headUUID;
    @Nullable
    private transient Entity cachedHead;
    private int ticksWithoutHead = 0;
    @Nullable
    private Vec3 followTargetPos;
    private float followTargetYRot;
    private float followTargetXRot;
    private boolean hasFollowTarget = false;
    private int clientLerpSteps;
    private double clientLerpX;
    private double clientLerpY;
    private double clientLerpZ;

    public DevourerSegmentEntity(EntityType<? extends DevourerSegmentEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes();
    }

    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return true;
    }

    public boolean isAlwaysTicking() {
        return true;
    }

    public Iterable<ItemStack> getArmorSlots() {
        return Collections.emptyList();
    }

    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    public boolean addEffect(MobEffectInstance instance, @Nullable Entity source) {
        LivingEntity livingHead;
        Entity head = this.resolveHead();
        return head instanceof LivingEntity && (livingHead = (LivingEntity)head).addEffect(instance, source);
    }

    public boolean canBeAffected(MobEffectInstance instance) {
        return false;
    }

    public Collection<MobEffectInstance> getActiveEffects() {
        return List.of();
    }

    public boolean hasEffect(MobEffect effect) {
        return false;
    }

    @Nullable
    public MobEffectInstance getEffect(MobEffect effect) {
        return null;
    }

    public void heal(float amount) {
    }

    public boolean canChangeDimensions() {
        return false;
    }

    public boolean shouldShowName() {
        return false;
    }

    public float getHealth() {
        float f;
        Entity head = this.resolveHead();
        if (head instanceof LivingEntity) {
            LivingEntity livingHead = (LivingEntity)head;
            f = livingHead.getHealth();
        } else {
            f = super.getHealth();
        }
        return f;
    }

    public ResourceLocation getGeoModelResource() {
        return new ResourceLocation("groidcinematics", "geo/devourer/devourer_segment.geo.json");
    }

    public ResourceLocation getGeoTextureResource() {
        return new ResourceLocation("groidcinematics", "textures/devourer/entity/devourer_of_gods.png");
    }

    public ResourceLocation getGeoAnimationResource() {
        return new ResourceLocation("groidcinematics", "animations/devourer/devourer_segment.animation.json");
    }

    public void setSegmentIndex(int index) {
        this.entityData.set(SEGMENT_INDEX, index);
    }

    public int getSegmentIndex() {
        return (Integer)this.entityData.get(SEGMENT_INDEX);
    }

    public void setHeadUUID(@Nullable UUID uuid) {
        this.headUUID = uuid;
        this.cachedHead = null;
        this.ticksWithoutHead = 0;
    }

    public void setFollowTarget(Vec3 pos, float yRot, float xRot) {
        this.followTargetPos = pos;
        this.followTargetYRot = yRot;
        this.followTargetXRot = xRot;
        this.hasFollowTarget = true;
    }

    public void applyFollowNow() {
        if (!this.hasFollowTarget || this.followTargetPos == null || this.level().isClientSide) {
            return;
        }
        this.setPos(this.followTargetPos.x, this.followTargetPos.y, this.followTargetPos.z);
        this.setYRot(this.followTargetYRot);
        this.setXRot(this.followTargetXRot);
        this.syncBodyRotation();
    }

    @Nullable
    protected Entity resolveHead() {
        Entity found;
        if (this.headUUID == null) {
            return null;
        }
        if (this.cachedHead != null && this.cachedHead.isAlive()) {
            return this.cachedHead;
        }
        if (!this.level().isClientSide && (found = ((ServerLevel)this.level()).getEntity(this.headUUID)) != null && found.isAlive()) {
            this.cachedHead = found;
            return found;
        }
        return null;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SEGMENT_INDEX, 0);
    }

    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        this.clientLerpX = x;
        this.clientLerpY = y;
        this.clientLerpZ = z;
        this.clientLerpSteps = Math.min(steps, 2);
    }

    public void tick() {
        ++this.tickCount;
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.yBodyRotO = this.yBodyRot;
        this.yHeadRotO = this.yHeadRot;
        if (this.level().isClientSide) {
            this.tickClientInterpolation();
            this.syncBodyRotation();
            return;
        }
        if (this.hasFollowTarget && this.followTargetPos != null) {
            Vec3 current = this.position();
            Vec3 next = current.add(this.followTargetPos.subtract(current).scale(1.0));
            this.setPos(next.x, next.y, next.z);
            this.setYRot(this.followTargetYRot);
            this.setXRot(this.followTargetXRot);
        }
        this.syncBodyRotation();
        Entity head = this.resolveHead();
        if (head == null) {
            ++this.ticksWithoutHead;
            if (this.ticksWithoutHead > 20) {
                this.discard();
            }
        } else {
            this.ticksWithoutHead = 0;
        }
        this.doContactDamage();
    }

    private void doContactDamage() {
        DamageSource source;
        DevourerHeadEntity devourer;
        if (!((Boolean)DogConfig.COMMON.contactDamageEnabled.get()).booleanValue()) {
            return;
        }
        Entity head = this.resolveHead();
        if (head instanceof DevourerHeadEntity && (devourer = (DevourerHeadEntity)head).getPhase() == DevourerPhase.TRANSITION) {
            return;
        }
        DamageSource damageSource = source = head instanceof LivingEntity ? ModDamageTypes.devour(this.level(), head) : this.level().damageSources().generic();
        List<LivingEntity> candidates;
        if (head instanceof DevourerHeadEntity) {
            DevourerHeadEntity owner = (DevourerHeadEntity)head;
            candidates = owner.contactCandidates();
        } else {
            candidates = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(), e -> !DevourerHeadEntity.isBossPart((Entity)e));
        }
        if (candidates.isEmpty()) {
            return;
        }
        AABB mine = this.getBoundingBox();
        for (LivingEntity victim : candidates) {
            float f;
            if (!mine.intersects(victim.getBoundingBox())) continue;
            float contactDamage = ((Double)DogConfig.COMMON.segmentContactDamage.get()).floatValue();
            if (head instanceof DevourerHeadEntity) {
                DevourerHeadEntity devourer2 = (DevourerHeadEntity)head;
                f = devourer2.damageMultiplier();
            } else {
                f = DevourerHeadEntity.globalDamageMultiplier();
            }
            if (!victim.hurt(source, contactDamage *= f)) continue;
            double kb = (Double)DogConfig.COMMON.contactKnockback.get();
            if (kb > 0.0) {
                victim.knockback(kb, this.getX() - victim.getX(), this.getZ() - victim.getZ());
            }
            if (!(victim instanceof Player) || !(head instanceof DevourerHeadEntity)) continue;
            DevourerHeadEntity devourerHead = (DevourerHeadEntity)head;
            devourerHead.onDealtPlayerDamage();
        }
    }

    private void syncBodyRotation() {
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private void tickClientInterpolation() {
        Vec3 delta;
        if (this.hurtFlashTicks > 0) {
            --this.hurtFlashTicks;
        }
        Vec3 before = this.position();
        if (this.clientLerpSteps > 0) {
            double nx = this.getX() + (this.clientLerpX - this.getX()) / (double)this.clientLerpSteps;
            double ny = this.getY() + (this.clientLerpY - this.getY()) / (double)this.clientLerpSteps;
            double nz = this.getZ() + (this.clientLerpZ - this.getZ()) / (double)this.clientLerpSteps;
            --this.clientLerpSteps;
            this.setPos(nx, ny, nz);
        }
        if ((delta = this.position().subtract(before)).lengthSqr() > 1.0E-6) {
            float targetYaw = (float)(Math.atan2(delta.z, delta.x) * 57.29577951308232) - 90.0f;
            double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            float targetPitch = (float)(-(Math.atan2(delta.y, horizontal) * 57.29577951308232));
            this.setYRot(Mth.rotLerp((float)0.5f, (float)this.getYRot(), (float)targetYaw));
            this.setXRot(Mth.lerp((float)0.5f, (float)this.getXRot(), (float)targetPitch));
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        boolean fromPlayer;
        DevourerHeadEntity dogHead;
        if (this.level().isClientSide || this.isRemoved()) {
            return false;
        }
        Entity entity = this.resolveHead();
        if (entity instanceof DevourerHeadEntity && (dogHead = (DevourerHeadEntity)entity).isCinematicallyInvulnerable()) {
            return false;
        }
        boolean counts = DogHitTracker.claim(source, (Entity)this);
        boolean bl = fromPlayer = DogHitTracker.responsiblePlayer(source) != null;
        if (!counts) {
            if (fromPlayer) {
                this.showHitFeedback();
            }
            return fromPlayer;
        }
        Entity head = this.resolveHead();
        if (head instanceof LivingEntity) {
            boolean damaged;
            LivingEntity livingHead = (LivingEntity)head;
            float forwarded = (float)((double)amount * (Double)DogConfig.COMMON.segmentDamageToHeadRatio.get());
            if (livingHead instanceof DevourerHeadEntity) {
                DevourerHeadEntity dog = (DevourerHeadEntity)livingHead;
                damaged = dog.acceptSegmentHit(source, forwarded);
            } else {
                damaged = livingHead.hurt(source, forwarded);
            }
            if (damaged) {
                this.showHitFeedback();
            }
            return damaged;
        }
        return false;
    }

    private void showHitFeedback() {
        this.level().broadcastEntityEvent((Entity)this, (byte)60);
        ((ServerLevel)this.level()).sendParticles((ParticleOptions)ParticleTypes.CRIT, this.getX(), this.getY(0.5), this.getZ(), 8, (double)this.getBbWidth() * 0.4, (double)this.getBbHeight() * 0.4, (double)this.getBbWidth() * 0.4, 0.1);
        this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.SEGMENT_BREAK.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
    }

    public void handleEntityEvent(byte id) {
        if (id == 60) {
            this.hurtFlashTicks = 10;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public int getHurtFlashTicks() {
        return this.hurtFlashTicks;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPickable() {
        return true;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("SegmentIndex", this.getSegmentIndex());
        if (this.headUUID != null) {
            tag.putUUID("HeadUUID", this.headUUID);
        }
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("SegmentIndex")) {
            this.setSegmentIndex(tag.getInt("SegmentIndex"));
        }
        if (tag.hasUUID("HeadUUID")) {
            this.headUUID = tag.getUUID("HeadUUID");
        }
    }

    public ItemStack getPickResult() {
        return ItemStack.EMPTY;
    }

    public int getTeamColor() {
        if (this.level().isClientSide) {
            return DogGlowColor.get();
        }
        return super.getTeamColor();
    }
}

