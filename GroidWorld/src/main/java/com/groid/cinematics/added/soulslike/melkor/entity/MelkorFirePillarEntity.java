package com.groid.cinematics.added.soulslike.melkor.entity;

import com.groid.cinematics.added.soulslike.melkor.client.MelkorEffectFrames;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.UUID;
import net.minecraft.core.BlockPos;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MelkorFirePillarEntity
extends Entity
implements GeoAnimatable {
    public static final int VARIANT_SMALL = 0;
    public static final int VARIANT_BIG = 1;
    public static final int VARIANT_DEATH = 2;
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(MelkorFirePillarEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_AGE = SynchedEntityData.defineId(MelkorFirePillarEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final int[] DAMAGE_FROM = new int[]{18, 32, 32};
    private static final int[] DAMAGE_TO = new int[]{155, 172, 87};
    private static final double[] RADIUS = new double[]{2.0, 5.0, 5.0};
    private static final double PLAYER_DAMAGE = 8.0;
    private static final double MOB_DAMAGE = 50.0;
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    @Nullable
    private UUID ownerId;
    private double ownerDamage;
    private boolean burstShown;
    private static final RawAnimation SMALL = RawAnimation.begin().thenPlay("small");
    private static final RawAnimation BIG = RawAnimation.begin().thenPlay("big");
    private static final RawAnimation DEATH = RawAnimation.begin().thenPlay("death");

    public MelkorFirePillarEntity(EntityType<? extends MelkorFirePillarEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_VARIANT, 0);
        this.entityData.define(DATA_AGE, 0);
    }

    public int variant() {
        return (Integer)this.entityData.get(DATA_VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(DATA_VARIANT, variant);
    }

    public int age() {
        return (Integer)this.entityData.get(DATA_AGE);
    }

    public void setPlayerOwner(Player owner, double damage) {
        this.ownerId = owner.getUUID();
        this.ownerDamage = damage;
    }

    private DamageSource hitSource() {
        Player owner = this.ownerId == null ? null : this.level().getPlayerByUUID(this.ownerId);
        return owner != null ? this.damageSources().playerAttack(owner) : this.damageSources().onFire();
    }

    public int[] pillarFrames() {
        return switch (this.variant()) {
            case 1 -> MelkorEffectFrames.PILLAR_BIG;
            case 2 -> MelkorEffectFrames.PILLAR_DEATH;
            default -> MelkorEffectFrames.PILLAR_SMALL;
        };
    }

    public int[] cracksFrames() {
        return switch (this.variant()) {
            case 1 -> MelkorEffectFrames.CRACKS_BIG;
            case 2 -> MelkorEffectFrames.CRACKS_DEATH;
            default -> MelkorEffectFrames.CRACKS_SMALL;
        };
    }

    private void tickSounds(int age) {
        int burstTick;
        int variant = this.variant();
        boolean small = variant == 0;
        int n = burstTick = small ? 17 : 31;
        if (age == 0) {
            this.playCue("slb.te.fire_cracks");
        } else if (age == burstTick) {
            this.playCue(small ? "slb.te.small_fire_burst" : "slb.te.big_fire_burst");
        } else if (age == burstTick + 1) {
            this.playCue("slb.te.fire_pillar");
        }
    }

    private void playCue(String soundId) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 0.9f);
        }
    }

    public void tick() {
        super.tick();
        int age = (Integer)this.entityData.get(DATA_AGE);
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_AGE, (age + 1));
            this.tickSounds(age);
            this.applyDamage(age);
            if (age >= this.pillarFrames().length) {
                this.discard();
            }
        } else {
            this.tickParticles(age);
        }
    }

    private void tickParticles(int age) {
        int burstTick;
        int v = this.variant();
        boolean small = v == 0;
        int n = burstTick = small ? 17 : 31;
        if (age < burstTick || age > DAMAGE_TO[v]) {
            return;
        }
        double scale = small ? 1.0 : 3.0;
        double radius = 1.3 * scale;
        RandomSource random = this.random;
        if (!this.burstShown) {
            int i;
            this.burstShown = true;
            int flames = small ? 40 : 240;
            double lift = small ? 0.45 : 1.1;
            for (i = 0; i < flames; ++i) {
                double ox = (random.nextDouble() * 2.0 - 1.0) * radius;
                double oz = (random.nextDouble() * 2.0 - 1.0) * radius;
                this.level().addParticle((ParticleOptions)ParticleTypes.FLAME, this.getX() + ox, this.getY() + 0.2, this.getZ() + oz, ox * 0.05, lift * (0.5 + random.nextDouble()), oz * 0.05);
            }
            for (i = 0; i < (small ? 8 : 40); ++i) {
                this.level().addParticle((ParticleOptions)ParticleTypes.LAVA, this.getX() + (random.nextDouble() * 2.0 - 1.0) * radius * 0.5, this.getY() + 0.3, this.getZ() + (random.nextDouble() * 2.0 - 1.0) * radius * 0.5, 0.0, 0.0, 0.0);
            }
            for (i = 0; i < (small ? 6 : 36); ++i) {
                this.level().addParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, this.getX() + (random.nextDouble() * 2.0 - 1.0) * radius, this.getY() + 0.5, this.getZ() + (random.nextDouble() * 2.0 - 1.0) * radius, 0.0, 0.15 * scale, 0.0);
            }
            return;
        }
        int perTick = small ? 1 : 7;
        for (int i = 0; i < perTick; ++i) {
            this.level().addParticle((ParticleOptions)ParticleTypes.FLAME, this.getX() + (random.nextDouble() * 2.0 - 1.0) * radius, this.getY() + 0.1, this.getZ() + (random.nextDouble() * 2.0 - 1.0) * radius, 0.0, (0.06 + random.nextDouble() * 0.12) * scale, 0.0);
        }
        if (random.nextInt(small ? 12 : 2) == 0) {
            this.level().addParticle((ParticleOptions)ParticleTypes.LAVA, this.getX() + (random.nextDouble() * 2.0 - 1.0) * radius * 0.5, this.getY() + 0.2, this.getZ() + (random.nextDouble() * 2.0 - 1.0) * radius * 0.5, 0.0, 0.0, 0.0);
        }
    }

    private void applyDamage(int age) {
        int v = this.variant();
        if (age < DAMAGE_FROM[v] || age > DAMAGE_TO[v]) {
            return;
        }
        double radius = RADIUS[v];
        double playerDamage = 8.0 * (Double)MelkorConfig.DAMAGE_MULTIPLIER.get();
        boolean fromPlayer = this.ownerId != null;
        DamageSource source = fromPlayer ? this.hitSource() : this.damageSources().onFire();
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius + 1.0))) {
            if (!victim.isAlive() || victim instanceof MelkorEntity || (double)victim.distanceTo((Entity)this) > radius) continue;
            if (fromPlayer) {
                if (victim instanceof Player) continue;
                victim.hurt(source, (float)this.ownerDamage);
                continue;
            }
            if (victim instanceof Player) {
                Player player = (Player)victim;
                if (player.isCreative() || player.isSpectator()) continue;
                victim.hurt(this.damageSources().onFire(), (float)playerDamage);
                continue;
            }
            if (v != 0) {
                victim.hurt(this.damageSources().onFire(), 50.0f);
                continue;
            }
            victim.hurt(this.damageSources().onFire(), (float)playerDamage);
        }
    }

    public void snapToGround(Level level, double x, double y, double z) {
        BlockPos below;
        BlockPos pos = BlockPos.containing((double)x, (double)y, (double)z);
        for (int i = 0; i < 12 && level.getBlockState(below = pos.below()).isAir(); ++i) {
            pos = below;
        }
        this.setPos(x, pos.getY(), z);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(DATA_VARIANT, tag.getInt("Variant"));
        this.entityData.set(DATA_AGE, tag.getInt("Age"));
        if (tag.hasUUID("Owner")) {
            this.ownerId = tag.getUUID("Owner");
            this.ownerDamage = tag.getDouble("OwnerDamage");
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Variant", this.variant());
        tag.putInt("Age", this.age());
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
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 0, this::predicate)});
    }

    private PlayState predicate(AnimationState<MelkorFirePillarEntity> state) {
        return state.setAndContinue(switch (this.variant()) {
            case 1 -> BIG;
            case 2 -> DEATH;
            default -> SMALL;
        });
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animatableCache;
    }

    public double getTick(Object entity) {
        return this.tickCount;
    }
}

