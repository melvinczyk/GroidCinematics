/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.DustParticleOptions
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.AbstractArrow
 *  net.minecraft.world.entity.projectile.Snowball
 *  net.minecraft.world.entity.projectile.ThrownTrident
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.BaseFireBlock
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.common.ForgeMod
 *  net.minecraftforge.entity.PartEntity
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.Meteor;
import com.groid.cinematics.added.bestiary.beasts.Pillars;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.EventHooks;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import com.groid.cinematics.added.bestiary.world.grand.LairBlocks;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.entity.PartEntity;
import org.joml.Vector3f;

public class EmberHeart
extends Beast {
    public static final String NAME = "ember_heart";
    public static final int WALK = 0;
    public static final int SLAM = 1;
    public static final int ROCKS = 2;
    public static final int ERUPT = 3;
    public static final int COOLED = 4;
    public static final int WAKE = 5;
    public static final int SMOKE = 6;
    public static final int SMOKE_ON = 16;
    public static final int SMOKE_T = 80;
    public static final int FLAME = 7;
    public static final int RUPTURE = 8;
    public static final int FLAME_ON = 16;
    public static final int FLAME_T = 66;
    public static final int RUPTURE_ON = 22;
    public static final int RUPTURE_T = 50;
    public static final int BACKHAND = 9;
    public static final int CHARGE = 10;
    public static final int BACK_HIT = 14;
    public static final int BACK_T = 30;
    public static final int CHARGE_GO = 24;
    public static final int CHARGE_RUN = 30;
    public static final int CHARGE_T = 70;
    public static final int BEAM = 11;
    public static final int BEAM_ON = 34;
    public static final int BEAM_FIRE = 60;
    public static final int BEAM_T = 112;
    public static final int TIDE = 12;
    public static final int TIDE_HIT = 22;
    public static final int TIDE_T = 120;
    public static final int ECLIPSE = 13;
    public static final int ECLIPSE_ON = 24;
    public static final int ECLIPSE_T = 44;
    public static final int ECLIPSE_LAST = 260;
    public static final int ALL_FINGERS = 63;
    public static final int REGROW = 110;
    private float beamYaw;
    private float flameYaw;
    private int forced = -1;
    private int heat = 6;
    public int ventShown = -1;
    private int nextFinger;
    private int regrowAt;
    private final List<Vec3> landing = new ArrayList<Vec3>();
    private final List<double[]> scorched = new ArrayList<double[]>();
    private Vec3 chargeFrom = Vec3.ZERO;
    private final Set<Integer> rammed = new HashSet<Integer>();
    private Vec3 aim = Vec3.ZERO;
    public static final int SLAM_HIT = 24;
    public static final int SLAM_RING = 34;
    public static final int SLAM_T = 46;
    public static final int ROCKS_T = 60;
    public static final int ERUPT_ON = 26;
    public static final int ERUPT_T = 50;
    public static final int COOLED_T = 80;
    public static final int WAKE_T = 40;
    private static final int BLOW = 16738864;
    private static final int FIRE = 16726544;
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(EmberHeart.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FINGERS = SynchedEntityData.defineId(EmberHeart.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> BEAM_END = SynchedEntityData.defineId(EmberHeart.class, (EntityDataSerializer)EntityDataSerializers.VECTOR3);
    private int blows;
    private int chill;
    private int last = -1;
    private int tideAt = -1000;
    private int eclipseAt = -1000;
    private int eclipseUntil = -1;
    private float tideTurn;
    private boolean fedOnce;
    private final List<Vec3> falling = new ArrayList<Vec3>();
    private final BeastPart head = new BeastPart((Mob)this, 1.6f, 1.3f, 2.0f).on("head", 0.0f, -4.0f, -3.8f);
    private final BeastPart trunk = new BeastPart((Mob)this, 3.0f, 3.7f, 1.0f).on("body", 0.0f, -28.5f, -7.4f);
    private final BeastPart armL = new BeastPart((Mob)this, 1.3f, 1.4f, 1.0f).on("arm1", 2.2f, 8.6f, 1.0f);
    private final BeastPart armR = new BeastPart((Mob)this, 1.3f, 1.4f, 1.0f).on("arm-1", -2.2f, 8.6f, 1.0f);
    private final BeastPart fistL = new BeastPart((Mob)this, 1.4f, 2.1f, 1.0f).on("fore1", 3.0f, 16.4f, -5.8f);
    private final BeastPart fistR = new BeastPart((Mob)this, 1.4f, 2.1f, 1.0f).on("fore-1", -3.0f, 16.4f, -5.8f);
    private final BeastPart legL = new BeastPart((Mob)this, 1.4f, 1.6f, 1.0f).on("leg1", 0.7f, 10.1f, -2.3f);
    private final BeastPart legR = new BeastPart((Mob)this, 1.4f, 1.6f, 1.0f).on("leg-1", -0.7f, 10.1f, -2.3f);
    private final BeastPart[] parts = new BeastPart[]{this.head, this.trunk, this.armL, this.armR, this.fistL, this.fistR, this.legL, this.legR};
    private static final double[][] BANDS = new double[][]{{3.0, 6.0}, {8.0, 11.0}, {13.0, 16.5}};

    @Override
    protected void go(int s) {
        if (s != 0) {
            this.last = s;
        }
        super.go(s);
    }

    public EmberHeart(EntityType<? extends EmberHeart> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    protected boolean partsCoverBody() {
        return true;
    }

    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    public void setId(int id) {
        super.setId(id);
        if (this.parts != null) {
            for (int i = 0; i < this.parts.length; ++i) {
                this.parts[i].setId(id + i + 1);
            }
        }
    }

    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        this.head.centre(this.bodyPoint(1.6, 0.0, 3.7));
        this.trunk.centre(this.bodyPoint(0.45, 0.0, 3.2));
        this.armL.centre(this.bodyPoint(0.55, 1.8, 3.0));
        this.armR.centre(this.bodyPoint(0.55, -1.8, 3.0));
        this.fistL.centre(this.bodyPoint(0.85, 2.1, 1.35));
        this.fistR.centre(this.bodyPoint(0.85, -2.1, 1.35));
        this.legL.centre(this.bodyPoint(0.1, 0.75, 0.8));
        this.legR.centre(this.bodyPoint(0.1, -0.75, 0.8));
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 400.0).add(Attributes.ARMOR, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.ATTACK_DAMAGE, 16.0).add(Attributes.MOVEMENT_SPEED, 0.2).add((Attribute)ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.9);
    }

    @Override
    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        super.defineSynchedData();
        b.define(ASLEEP, false);
        b.define(FINGERS, 63);
        b.define(BEAM_END, new Vector3f());
    }

    public boolean asleep() {
        return (Boolean)this.entityData.get(ASLEEP);
    }

    public int fingers() {
        return (Integer)this.entityData.get(FINGERS);
    }

    @Nullable
    public Vec3 beamEnd() {
        Vector3f v = (Vector3f)this.entityData.get(BEAM_END);
        return (double)v.lengthSquared() < 1.0E-6 ? null : new Vec3((double)v.x, (double)v.y, (double)v.z);
    }

    public void sleep() {
        this.entityData.set(ASLEEP, true);
    }

    @Override
    public int woundStyle() {
        return 2;
    }

    @Override
    protected String name() {
        return NAME;
    }

    @Override
    protected ParticleOptions blood() {
        return BeastFx.MAGMA.get().of(16738842, 1.0f);
    }

    @Override
    public float[] portrait() {
        return new float[]{3.6f, 4.4f};
    }

    @Override
    @Nullable
    protected Player hunt(ServerLevel level, double range) {
        if (this.getTags().contains("test")) {
            return level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), range, p -> true);
        }
        return super.hunt(level, range);
    }

    @Override
    protected boolean wanders() {
        return false;
    }

    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (src.getDirectEntity() instanceof Snowball) {
            this.chill += 12;
            amount = Math.max(amount, 2.0f);
        }
        if (this.asleep() && !this.level().isClientSide && src.getEntity() instanceof Player) {
            this.wake();
        }
        if (this.state() == 4) {
            amount *= 2.0f;
        }
        return super.hurt(src, amount);
    }

    @Override
    protected void daze(ServerLevel level, int ticks) {
        if (this.state() == 4 || this.asleep()) {
            return;
        }
        this.voice().bark("dazed", 2);
        this.playSound(SoundEvents.FIRE_EXTINGUISH, 3.0f, 0.6f);
        BeastFx.burst(level, BeastFx.SMOKE, 14210252, 3.0f, this.position().add(0.0, 3.0, 0.0), 20, 1.2, 0.05, 0.08);
        this.go(4);
    }

    private void wake() {
        this.entityData.set(ASLEEP, false);
        this.go(5);
    }

    @Override
    protected void newPhase(ServerLevel level, int phase) {
        this.playSound(BeastSounds.EMBER_ROAR.get(), 5.0f, 0.9f);
        Area.shake(level, this.position(), 1.0f, 24.0f, 30);
        this.go(3);
    }

    @Override
    protected Pillars newPillars() {
        return new Pillars((LivingEntity)this, Blocks.MAGMA_BLOCK.defaultBlockState(), ((Block)LairBlocks.EMBER_WARD.get()).defaultBlockState(), 16742944, SoundEvents.LAVA_POP, SoundEvents.FIRE_EXTINGUISH);
    }

    private void feeders(ServerLevel level) {
        if (this.pillars == null) {
            this.pillars = this.newPillars();
        }
        this.pillars.raise(level, this.position(), 3, 9.0);
    }

    @Override
    protected void step(ServerLevel level, @Nullable LivingEntity target, int t, int ph) {
        if (ph >= 2 && !this.fedOnce && this.pillars == null) {
            this.fedOnce = true;
            this.feeders(level);
        }
        this.tickRocks(level);
        this.tickScorch(level);
        this.eclipse(level);
        this.guard(level);
        if (this.isInWaterOrRain()) {
            this.chill += 2;
        }
        if (this.isInWater() && !this.asleep()) {
            boolean boiled = false;
            for (BlockPos q : BlockPos.betweenClosed((BlockPos)BlockPos.containing((double)(this.getBoundingBox().minX - 1.0), (double)(this.getY() - 1.0), (double)(this.getBoundingBox().minZ - 1.0)), (BlockPos)BlockPos.containing((double)(this.getBoundingBox().maxX + 1.0), (double)(this.getY() + 1.0), (double)(this.getBoundingBox().maxZ + 1.0)))) {
                if (!level.getFluidState(q).is(FluidTags.WATER)) continue;
                level.setBlockAndUpdate(q, Blocks.AIR.defaultBlockState());
                BeastFx.burst(level, BeastFx.THICK, 15263458, 3.0f, Vec3.atCenterOf((Vec3i)q), 3, 0.5, 0.05, 0.15);
                boiled = true;
            }
            if (boiled) {
                level.playSound(null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 4.0f, 0.6f);
                this.chill += 40;
            }
        }
        if (this.chill > 0) {
            --this.chill;
            if (this.chill > 30 && this.state() != 4) {
                this.chill = 0;
                this.playSound(SoundEvents.FIRE_EXTINGUISH, 3.0f, 0.5f);
                BeastFx.burst((ServerLevel)this.level(), BeastFx.SMOKE, 14210252, 3.0f, this.position().add(0.0, 3.0, 0.0), 20, 1.2, 0.05, 0.08);
                this.go(4);
            }
        }
        if (this.asleep()) {
            if (target != null && this.flatDistance(target.position()) < 14.0) {
                this.wake();
            }
            return;
        }
        if (target == null) {
            if (this.state() != 0) {
                this.go(0);
            }
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            return;
        }
        Vec3 tp = target.position();
        switch (this.state()) {
            case 5: {
                if (t == 0) {
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 5.0f, 0.8f);
                }
                if (t < 40) break;
                this.go(0);
                break;
            }
            case 0: {
                boolean behind;
                if (this.forced >= 0) {
                    Vec3 rel0 = tp.subtract(this.position()).multiply(1.0, 0.0, 1.0);
                    this.aim = rel0.lengthSqr() < 0.001 ? Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()) : rel0.normalize();
                    this.face(tp);
                    switch (this.forced) {
                        case 7: {
                            this.flameYaw = this.getYRot();
                            break;
                        }
                        case 11: {
                            this.beamYaw = EmberHeart.yawOf(this.aim) + 40.0f;
                            break;
                        }
                        case 2: {
                            this.rocks(level, tp, ph);
                            break;
                        }
                        case 10: {
                            this.rammed.clear();
                            break;
                        }
                    }
                    this.go(this.forced);
                    this.forced = -1;
                    return;
                }
                this.face(tp);
                double d = this.flatDistance(tp);
                if (d > 4.0) {
                    Vec3 dir = tp.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.13 + 0.03 * (double)ph);
                    this.setDeltaMovement(dir.x, this.getDeltaMovement().y, dir.z);
                    if (this.tickCount % 14 == 0) {
                        this.playSound(BeastSounds.EMBER_STEP.get(), 3.0f, 1.0f);
                        BeastFx.ring(level, 0x4A4244, this.position(), 2.5, 10);
                        Area.shake(level, this.position(), 0.2f, 8.0f, 6);
                    }
                } else {
                    this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                }
                if (t < (ph >= 3 ? 16 : 26)) {
                    return;
                }
                Vec3 rel = tp.subtract(this.position()).multiply(1.0, 0.0, 1.0);
                boolean bl = behind = rel.lengthSqr() > 0.001 && rel.normalize().dot(Vec3.directionFromRotation((float)0.0f, (float)this.getYRot())) < -0.25;
                if (ph >= 2 && d < 18.0 && this.last != 12 && this.tickCount - this.tideAt > 500 && this.random.nextFloat() < 0.2f) {
                    this.tideAt = this.tickCount;
                    this.tideTurn = this.random.nextFloat() * 360.0f;
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 5.0f, 0.7f);
                    this.go(12);
                    break;
                }
                if (ph >= 2 && this.last != 13 && this.tickCount - this.eclipseAt > 900 && this.random.nextFloat() < 0.12f) {
                    this.eclipseAt = this.tickCount;
                    this.playSound(BeastSounds.EMBER_SMOKE.get(), 5.0f, 0.6f);
                    this.go(13);
                    break;
                }
                if (ph >= 3 && !behind && d > 6.0 && d < 26.0 && this.last != 11 && this.random.nextFloat() < 0.3f) {
                    this.beamYaw = EmberHeart.yawOf(rel) + (float)(this.random.nextBoolean() ? 40 : -40);
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 5.0f, 0.6f);
                    this.entityData.set(BEAM_END, new Vector3f());
                    this.go(11);
                    break;
                }
                if (behind && d < 6.5) {
                    Area.cone(this.position(), this.getYRot() + 180.0f, 6.5f, 1.3f).show(level, 14, 16738864);
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 2.5f, 1.4f);
                    this.go(9);
                    break;
                }
                if (ph >= 2 && d > 10.0 && d < 24.0 && this.last != 10 && this.random.nextFloat() < 0.35f) {
                    this.aim = rel.normalize();
                    Area.line(this.position(), EmberHeart.yawOf(this.aim), 22.0f, 3.4f).show(level, 24, 16726544);
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 5.0f, 0.8f);
                    this.rammed.clear();
                    this.go(10);
                    break;
                }
                if (ph >= 2 && d < 10.0 && this.last != 6 && this.random.nextFloat() < 0.22f) {
                    Area.circle(this.position(), 9.0f).show(level, 16, 5261386);
                    this.playSound(BeastSounds.EMBER_SMOKE.get(), 4.0f, 0.8f);
                    this.go(6);
                    break;
                }
                if (d > 9.0 && this.last != 8 && this.random.nextBoolean()) {
                    this.aim = tp.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
                    Area.line(this.position(), EmberHeart.yawOf(this.aim), 20.0f, 2.6f).show(level, 22, 16726544);
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 4.0f, 1.1f);
                    this.special();
                    this.go(8);
                    break;
                }
                if (ph >= 2 && (d > 9.0 || this.blows >= 3)) {
                    this.blows = 0;
                    this.rocks(level, tp, ph);
                    this.go(2);
                    break;
                }
                if (d >= 4.5 && d < 10.0) {
                    Area.cone(this.position(), this.getYRot(), 10.0f, 0.45f).show(level, 16, 16726544);
                    this.flameYaw = this.getYRot();
                    this.playSound(BeastSounds.EMBER_ROAR.get(), 3.0f, 1.3f);
                    this.go(7);
                    break;
                }
                if (!(d < 7.0)) break;
                Area.circle(this.fist(), 3.2f).show(level, 24, 16738864);
                this.go(1);
                break;
            }
            case 12: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                this.tide(level, t, ph);
                if (t < 120) break;
                this.go(0);
                break;
            }
            case 13: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t < 24 && t % 2 == 0) {
                    BeastFx.jet(level, BeastFx.SMOKE, 1972764, 4.0f, this.vent(), new Vec3(0.0, 1.0, 0.0), 4, 0.6, 0.18);
                }
                if (t == 24) {
                    this.eclipseUntil = this.tickCount + 260;
                    level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3.0f, 0.5f);
                    for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
                        if (p.isCreative() || p.isSpectator()) continue;
                        p.addEffect(new MobEffectInstance(V.effect(MobEffects.DARKNESS), 260, 0, false, false));
                    }
                    BeastFx.burst(level, BeastFx.SMOKE, 1709592, 6.0f, this.position().add(0.0, 3.0, 0.0), 40, 6.0, 0.2, 0.06);
                }
                if (t < 44) break;
                this.go(0);
                break;
            }
            case 1: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 24) {
                    this.hit(level, Area.circle(this.fist(), 3.2f), 18 + 4 * ph, 0.6, 0.9, 0);
                    this.burn(level, this.fist(), 3);
                    Area.ring(this.fist(), 3.2f, 7.5f).show(level, 10, 16726544);
                    Area.shake(level, this.fist(), 1.0f, 16.0f, 14);
                    level.playSound(null, BlockPos.containing((Position)this.fist()), BeastSounds.EMBER_SLAM.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
                    BeastFx.ring(level, 3814454, this.fist(), 3.5, 28);
                    BeastFx.burst(level, BeastFx.MAGMA, 16738842, 1.4f, this.fist().add(0.0, 0.4, 0.0), 18, 1.2, 0.18, 0.5);
                    BeastFx.burst(level, BeastFx.SPARK, 16761418, 1.0f, this.fist().add(0.0, 0.5, 0.0), 30, 1.4, 0.25, 0.4);
                    this.fireRing(level, this.fist(), 0.8, 0.42, 40);
                    this.debris(level, this.fist(), 40);
                    this.scorch(this.fist(), 50);
                }
                if (t == 34) {
                    this.hit(level, Area.ring(this.fist(), 3.2f, 7.5f), 10 + 3 * ph, 0.8, 0.6, 0);
                    this.fireRing(level, this.fist(), 3.2, 0.5, 56);
                    ++this.blows;
                }
                if (t > 6 && t < 22) {
                    for (int k = -1; k <= 1; k += 2) {
                        BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.6f, this.hand(k).add(0.0, 1.2 + (double)(t - 6) * 0.22, 0.0), new Vec3(0.0, 0.05, 0.0));
                    }
                }
                if (t < 46) break;
                this.go(0);
                break;
            }
            case 2: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                Vec3 v = this.vent();
                if (t < 20 && t % 3 == 0) {
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 1.1f, v, new Vec3(0.0, 1.0, 0.0), 3, 0.2, 0.12);
                    BeastFx.burst(level, BeastFx.SMOKE, 3814454, 2.6f, v, 2, 0.4, 0.04, 0.12);
                }
                int k = (t - 20) / 5;
                if (t >= 20 && (t - 20) % 5 == 0 && k < this.falling.size()) {
                    Vec3 to = this.falling.get(k);
                    Meteor.launch(level, this, v, to, 30 + this.random.nextInt(6), 11.0 + this.random.nextDouble() * 5.0);
                    this.landing.add(to);
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 1.3f, v, to.subtract(v).multiply(1.0, 0.0, 1.0).normalize().add(0.0, 2.2, 0.0), 8, 0.35, 0.15);
                    BeastFx.jet(level, BeastFx.MAGMA, 16738842, 1.6f, v, new Vec3(0.0, 1.0, 0.0), 6, 0.6, 0.35);
                    BeastFx.burst(level, BeastFx.SMOKE, 3025452, 3.2f, v.add(0.0, 0.6, 0.0), 5, 0.5, 0.05, 0.14);
                    level.playSound(null, BlockPos.containing((Position)v), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3.0f, 0.5f);
                    Area.shake(level, this.position(), 0.25f, 12.0f, 4);
                }
                if (t < 60) break;
                this.go(0);
                break;
            }
            case 9: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 14) {
                    Area back = Area.cone(this.position(), this.getYRot() + 180.0f, 6.5f, 1.3f);
                    this.hit(level, back, 12 + 3 * ph, 0.3, 1.6, 0);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0, 3.0, 7.0))) {
                        if (e == this || !back.contains((Entity)e)) continue;
                        this.breakShield(e);
                    }
                    level.playSound(null, this.blockPosition(), BeastSounds.EMBER_SLAM.get(), SoundSource.HOSTILE, 2.5f, 1.3f);
                    BeastFx.burst(level, BeastFx.SPARK, 16761418, 1.0f, this.position().add(Vec3.directionFromRotation((float)0.0f, (float)(this.getYRot() + 180.0f)).scale(3.0)).add(0.0, 2.0, 0.0), 24, 1.4, 0.25, 0.4);
                    this.setYRot(this.getYRot() + 180.0f);
                    this.setYBodyRot(this.getYRot());
                    ++this.blows;
                }
                if (t < 30) break;
                this.go(0);
                break;
            }
            case 10: {
                if (t < 24) {
                    this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                    this.setYRot(EmberHeart.yawOf(this.aim));
                    this.setYBodyRot(this.getYRot());
                    if (t % 6 == 0) {
                        BeastFx.burst(level, BeastFx.MAGMA, 16738842, 1.3f, this.position().add(0.0, 0.3, 0.0), 6, 1.2, 0.15, 0.2);
                    }
                    if (t == 23) {
                        this.chargeFrom = this.position();
                    }
                    return;
                }
                if (t < 54) {
                    double sp = 0.5 + 0.06 * (double)ph;
                    this.setDeltaMovement(this.aim.x * sp, this.getDeltaMovement().y, this.aim.z * sp);
                    if (t % 2 == 0) {
                        this.burn(level, this.position(), 1);
                    }
                    if (t % 4 == 0) {
                        Area.shake(level, this.position(), 0.35f, 12.0f, 6);
                        this.playSound(BeastSounds.EMBER_STEP.get(), 3.0f, 1.2f);
                    }
                    Vec3 front = this.position().add(this.aim.scale(2.4));
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5, 1.0, 2.5))) {
                        if (e == this || !Area.circle(front, 2.6f).contains((Entity)e) || !this.rammed.add(e.getId())) continue;
                        this.hit(level, Area.circle(e.position(), 0.5f), 14 + 3 * ph, 0.3, 1.8, 0);
                        this.breakShield(e);
                        V.ignite((Entity)e, 4.0f);
                    }
                    if (this.horizontalCollision && t > 27) {
                        Area.shake(level, this.position(), 1.0f, 18.0f, 16);
                        level.playSound(null, this.blockPosition(), BeastSounds.EMBER_SLAM.get(), SoundSource.HOSTILE, 4.0f, 0.7f);
                        BeastFx.burst(level, BeastFx.MAGMA, 16738842, 1.6f, front.add(0.0, 1.5, 0.0), 30, 1.5, 0.3, 0.6);
                        this.setDeltaMovement(-this.aim.x * 0.3, 0.1, -this.aim.z * 0.3);
                        this.go(0);
                        this.daze(level, 80);
                        return;
                    }
                    if (this.position().distanceTo(this.chargeFrom) > 24.0) {
                        this.go(0);
                    }
                    return;
                }
                this.setDeltaMovement(this.aim.x * 0.1, this.getDeltaMovement().y, this.aim.z * 0.1);
                if (t < 70) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 3: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 0) {
                    this.falling.clear();
                }
                if (t == 0) {
                    for (int i = 0; i < 6; ++i) {
                        double a = (double)i * Math.PI / 3.0 + this.random.nextDouble() * 0.4;
                        Vec3 p = EmberHeart.ground(level, this.position().add(Math.cos(a) * 6.0, 0.0, Math.sin(a) * 6.0));
                        Area.circle(p, 2.4f).show(level, 26, 16726544);
                        this.falling.add(p);
                    }
                }
                if (t < 26 && t % 3 == 0) {
                    for (Vec3 p : this.falling) {
                        Vec3 q = p.add((this.random.nextDouble() - 0.5) * 3.0, 0.1, (this.random.nextDouble() - 0.5) * 3.0);
                        BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.0f + (float)t / 26.0f, q, new Vec3(0.0, 0.04 + 0.004 * (double)t, 0.0));
                        if (t % 6 == 0) {
                            BeastFx.one(level, BeastFx.SMOKE, 3814454, 1.6f, q.add(0.0, 0.3, 0.0), new Vec3(0.0, 0.03, 0.0));
                        }
                        if (t % 9 != 0) continue;
                        this.debris(level, p, 6);
                    }
                }
                if (t == 26) {
                    for (Vec3 p : this.falling) {
                        this.hit(level, Area.circle(p, 2.4f), 14 + 3 * ph, 1.0, 0.3, 0);
                        BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 2.4f, p.add(0.0, 0.3, 0.0), new Vec3(0.0, 1.0, 0.0), 22, 0.95, 0.1);
                        BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 3.2f, p.add(0.0, 0.3, 0.0), new Vec3(0.0, 1.0, 0.0), 14, 0.6, 0.2);
                        BeastFx.jet(level, BeastFx.MAGMA, 16742944, 1.5f, p.add(0.0, 0.2, 0.0), new Vec3(0.0, 1.0, 0.0), 14, 0.7, 0.55);
                        BeastFx.burst(level, BeastFx.SMOKE, 2761766, 3.4f, p.add(0.0, 3.0, 0.0), 8, 0.8, 0.03, 0.12);
                        BeastFx.ring(level, 3814454, p, 2.0, 14);
                        this.debris(level, p, 24);
                        this.scorch(p, 60);
                        this.burn(level, p, 2);
                    }
                    this.falling.clear();
                    this.playSound(BeastSounds.EMBER_RUPTURE.get(), 4.0f, 0.8f);
                }
                if (t < 50) break;
                this.go(0);
                break;
            }
            case 6: {
                Vec3 v = this.vent();
                if (t < 16) {
                    this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                    BeastFx.jet(level, BeastFx.THICK, 3025452, 2.6f, v, new Vec3(0.0, 1.0, 0.0), 3, 0.2, 0.3);
                } else {
                    if (t == 16) {
                        this.playSound(BeastSounds.EMBER_SMOKE.get(), 5.0f, 1.0f);
                    }
                    BeastFx.jet(level, BeastFx.THICK, 3814968, 4.5f, v, new Vec3(0.0, 0.5, 0.0), 4, 0.35, 0.9);
                    for (int i = 0; i < 9; ++i) {
                        double a = this.random.nextDouble() * Math.PI * 2.0;
                        double r = Math.sqrt(this.random.nextDouble()) * 9.0;
                        BeastFx.one(level, BeastFx.THICK, 3157037 + this.random.nextInt(4) * 394758, 5.0f + this.random.nextFloat() * 2.5f, new Vec3(this.getX() + Math.cos(a) * r, this.getY() + 0.4 + this.random.nextDouble() * 3.2, this.getZ() + Math.sin(a) * r), new Vec3(-Math.sin(a) * 0.025, 0.004, Math.cos(a) * 0.025));
                    }
                    this.face(tp);
                    if (this.flatDistance(tp) > 3.0) {
                        Vec3 dir = tp.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.2);
                        this.setDeltaMovement(dir.x, this.getDeltaMovement().y, dir.z);
                    } else {
                        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                    }
                }
                if (t < 80) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 7: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                Vec3 mouth = this.position().add(Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()).scale(1.6)).add(0.0, 3.4, 0.0);
                if (t < 16) {
                    for (int i = 0; i < 3; ++i) {
                        Vec3 from = mouth.add(this.random.nextGaussian() * 1.4, this.random.nextGaussian() * 0.8, this.random.nextGaussian() * 1.4);
                        BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 0.9f, from, mouth.subtract(from).scale(0.16));
                    }
                } else if (t < 66) {
                    this.setYRot(this.flameYaw + 14.0f * (float)Math.sin((double)(t - 16) * 0.13));
                    this.setYBodyRot(this.getYRot());
                    this.setYHeadRot(this.getYRot());
                    Vec3 f = Vec3.directionFromRotation((float)10.0f, (float)this.getYRot());
                    mouth = this.position().add(Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()).scale(1.6)).add(0.0, 3.4, 0.0);
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 1.1f, mouth, f, 8, 1.0, 0.05);
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 1.9f, mouth, f, 10, 0.8, 0.12);
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 2.3f, mouth, f, 6, 0.64, 0.2);
                    BeastFx.jet(level, BeastFx.SPARK, 16765024, 0.6f, mouth, f, 4, 0.95, 0.25);
                    if (t % 3 == 0) {
                        BeastFx.one(level, BeastFx.FIERY, 0xFFFFFF, 1.5f, mouth.add(f.scale(6.0 + this.random.nextDouble() * 3.0)).add(0.0, 1.2, 0.0), new Vec3(0.0, 0.07, 0.0));
                    }
                    if (t % 3 == 0) {
                        Vec3 g = EmberHeart.ground(level, this.position().add(f.multiply(1.0, 0.0, 1.0).normalize().yRot((float)((this.random.nextDouble() - 0.5) * 0.7)).scale(3.0 + this.random.nextDouble() * 7.0)));
                        BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 2.2f, g.add(0.0, 0.2, 0.0), new Vec3(0.0, 1.0, 0.0), 4, 0.25, 0.3);
                        if (t % 9 == 0) {
                            this.scorch(g, 40);
                        }
                    }
                    if (t % 5 == 0) {
                        Area cone = Area.cone(this.position(), this.getYRot(), 10.0f, 0.45f);
                        this.hit(level, cone, 4 + ph, 0.0, 0.15, 0);
                        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(11.0))) {
                            if (e == this || !cone.contains((Entity)e)) continue;
                            V.ignite((Entity)e, 4.0f);
                        }
                    }
                    if (t == 16) {
                        this.playSound(BeastSounds.EMBER_FLAME.get(), 5.0f, 1.0f);
                    }
                }
                if (t < 66) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 11: {
                this.beam(level, target, t, ph);
                break;
            }
            case 8: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t > 6 && t < 22 && t % 2 == 0) {
                    Vec3 q = EmberHeart.ground(level, this.position().add(this.aim.scale(2.0 + this.random.nextDouble() * 18.0)));
                    this.debris(level, q, 3);
                    BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.2f, q.add(0.0, 0.1, 0.0), new Vec3(0.0, 0.05, 0.0));
                }
                if (t >= 22 && t < 42 && (t - 22) % 2 == 0) {
                    double dist = 2.0 + (double)(t - 22) * 0.9;
                    Vec3 p = EmberHeart.ground(level, this.position().add(this.aim.scale(dist)));
                    this.hit(level, Area.circle(p, 1.8f), 12 + 3 * ph, 0.9, 0.3, 0);
                    BeastFx.jet(level, BeastFx.MAGMA, 16738842, 1.4f, p.add(0.0, 0.2, 0.0), new Vec3(0.0, 1.0, 0.0), 7, 0.55, 0.25);
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 2.0f, p.add(0.0, 0.2, 0.0), new Vec3(0.0, 1.0, 0.0), 8, 0.75, 0.08);
                    BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 2.8f, p.add(0.0, 0.2, 0.0), new Vec3(0.0, 1.0, 0.0), 10, 0.45, 0.2);
                    if ((t - 22) % 4 == 0) {
                        this.scorch(p, 40);
                    }
                    if (t == 40) {
                        BeastFx.jet(level, BeastFx.MAGMA, 16742944, 1.6f, p.add(0.0, 0.3, 0.0), new Vec3(0.0, 1.0, 0.0), 18, 0.75, 0.5);
                        this.fireRing(level, p, 0.6, 0.35, 28);
                        Area.shake(level, p, 0.6f, 14.0f, 10);
                    }
                    level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()), p.x, p.y + 0.3, p.z, 16, 0.6, 0.4, 0.6, 0.2);
                    if ((t - 22) % 4 == 0) {
                        level.playSound(null, BlockPos.containing((Position)p), BeastSounds.EMBER_RUPTURE.get(), SoundSource.HOSTILE, 1.4f, 0.9f + this.random.nextFloat() * 0.3f);
                    }
                    if ((t - 22) % 6 == 0) {
                        this.burn(level, p, 1);
                    }
                }
                if (t < 50) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 4: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t % 4 == 0) {
                    BeastFx.burst(level, BeastFx.SMOKE, 15262940, 2.4f, this.position().add(0.0, 3.0, 0.0), 3, 1.4, 0.02, 0.08);
                }
                if (t < 80) break;
                this.playSound(BeastSounds.EMBER_ROAR.get(), 4.0f, 1.2f);
                this.go(0);
                break;
            }
            default: {
                this.go(0);
            }
        }
    }

    private static float yawOf(Vec3 d) {
        return (float)(Math.atan2(d.z, d.x) * 57.29577951308232) - 90.0f;
    }

    public Vec3 vent() {
        Vec3 f = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        float[] l = this.lean();
        double a = l[0];
        double fwd = 3.6 * Math.sin(a);
        double up = 1.4 + 3.6 * Math.cos(a) - (double)l[1];
        return this.position().add(f.scale(fwd)).add(0.0, up, 0.0);
    }

    private static float ease(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    private float[] lean() {
        float t = this.tickCount - this.stateStart;
        if (this.asleep()) {
            return new float[]{0.45f, 0.38f};
        }
        switch (this.state()) {
            case 1: {
                float upv = t < 19.0f ? EmberHeart.ease(t / 19.0f) : 1.0f - EmberHeart.ease((t - 24.0f + 5.0f) / 5.0f);
                float down = t < 19.0f ? 0.0f : EmberHeart.ease((t - 24.0f + 5.0f) / 5.0f) * (1.0f - EmberHeart.ease((t - 24.0f - 8.0f) / 12.0f));
                return new float[]{-0.25f * upv + 0.35f * down, 0.0f};
            }
            case 2: {
                if (t < 20.0f) {
                    return new float[]{0.08f * Math.abs((float)Math.sin((double)(t / 20.0f) * Math.PI * 4.0)), 0.0f};
                }
                float upv = EmberHeart.ease((t - 20.0f) / 8.0f) * (1.0f - EmberHeart.ease((t - 44.0f) / 14.0f));
                return new float[]{-0.22f * upv, -0.12f * upv};
            }
            case 3: {
                return new float[]{-0.2f * EmberHeart.ease(t / 15.0f) * (1.0f - EmberHeart.ease((t - 26.0f - 8.0f) / 14.0f)), 0.0f};
            }
            case 7: {
                return new float[]{0.25f * EmberHeart.ease(t / 16.0f) * (1.0f - EmberHeart.ease((t - 66.0f + 8.0f) / 8.0f)), 0.0f};
            }
            case 8: {
                float upv = EmberHeart.ease(t / 18.0f);
                float down = EmberHeart.ease((t - 22.0f + 4.0f) / 4.0f);
                float rel = 1.0f - EmberHeart.ease((t - 50.0f + 10.0f) / 10.0f);
                return new float[]{(-0.2f * upv + 0.75f * down) * rel, 0.4375f * down * rel};
            }
            case 6: {
                float s = EmberHeart.ease(t / 12.0f) * (1.0f - EmberHeart.ease((t - 80.0f + 12.0f) / 12.0f));
                return new float[]{0.75f * s, 0.3125f * s};
            }
            case 4: {
                float s = EmberHeart.ease(t / 10.0f) * (1.0f - EmberHeart.ease((t - 80.0f + 10.0f) / 10.0f));
                return new float[]{0.3f * s, 0.5625f * s};
            }
            case 5: {
                float p = EmberHeart.ease(t / 40.0f);
                return new float[]{0.45f * (1.0f - p) - 0.2f * (float)Math.sin((double)p * Math.PI), 0.375f * (1.0f - p)};
            }
        }
        if (!(this.hunting() || this.mood() != 1 && this.mood() != 2)) {
            return new float[]{0.2f, 0.6875f};
        }
        return new float[]{0.0f, 0.0f};
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void remove(Entity.RemovalReason why) {
        super.remove(why);
    }

    private boolean inTide(Vec3 p, int k) {
        Vec3 rel = p.subtract(this.position());
        double r = Math.sqrt(rel.x * rel.x + rel.z * rel.z);
        if (r < BANDS[k][0] || r > BANDS[k][1]) {
            return false;
        }
        double a = Math.toDegrees(Math.atan2(rel.z, rel.x)) - (double)this.tideTurn - (double)(k * 40);
        return (a = (a % 120.0 + 120.0) % 120.0) > 34.0;
    }

    private void tide(ServerLevel level, int t, int ph) {
        if (t == 22) {
            Area.shake(level, this.position(), 1.1f, 24.0f, 20);
            level.playSound(null, this.blockPosition(), BeastSounds.EMBER_SLAM.get(), SoundSource.HOSTILE, 4.0f, 0.7f);
            BeastFx.ring(level, 3814454, this.position(), 3.0, 30);
        }
        for (int k = 0; k < 3; ++k) {
            Vec3 q;
            double r;
            int show = 22 + k * 18;
            int up = show + 26;
            int end = up + 24;
            if (t < show || t >= end) continue;
            double r0 = BANDS[k][0];
            double r1 = BANDS[k][1];
            int pts = (int)(12.0 + r1 * 4.0);
            if (t < up) {
                if (t % 3 == 0) {
                    for (int n = 0; n < pts; ++n) {
                        double a = this.random.nextDouble() * Math.PI * 2.0;
                        r = r0 + this.random.nextDouble() * (r1 - r0);
                        q = this.position().add(Math.cos(a) * r, 0.1, Math.sin(a) * r);
                        if (!this.inTide(q, k)) continue;
                        BeastFx.one(level, n % 3 == 0 ? BeastFx.EMBER : BeastFx.SMOKE, n % 3 == 0 ? 0xFFFFFF : 3025452, n % 3 == 0 ? 0.8f : 1.2f, q, new Vec3(0.0, 0.03, 0.0));
                    }
                }
                if (t != show) continue;
                level.playSound(null, this.blockPosition(), SoundEvents.LAVA_AMBIENT, SoundSource.HOSTILE, 4.0f, 0.6f);
                continue;
            }
            if (t == up) {
                level.playSound(null, this.blockPosition(), SoundEvents.LAVA_POP, SoundSource.HOSTILE, 5.0f, 0.5f);
            }
            if (t % 2 == 0) {
                for (int n = 0; n < pts; ++n) {
                    double a = this.random.nextDouble() * Math.PI * 2.0;
                    r = r0 + this.random.nextDouble() * (r1 - r0);
                    q = this.position().add(Math.cos(a) * r, 0.2, Math.sin(a) * r);
                    if (!this.inTide(q, k)) continue;
                    if (n % 4 == 0) {
                        BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.4f, q, new Vec3(0.0, 0.12, 0.0));
                        continue;
                    }
                    if (n % 4 == 1) {
                        level.sendParticles((ParticleOptions)ParticleTypes.LAVA, q.x, q.y, q.z, 1, 0.0, 0.0, 0.0, 0.0);
                        continue;
                    }
                    BeastFx.one(level, BeastFx.MAGMA, 16738842, 1.0f, q, new Vec3(0.0, 0.06, 0.0));
                }
            }
            if ((t - up) % 5 != 0) continue;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r1 + 1.0, 3.0, r1 + 1.0))) {
                Player p;
                if (e == this || e instanceof Player && ((p = (Player)e).isCreative() || p.isSpectator()) || !e.onGround() || !this.inTide(e.position(), k)) continue;
                e.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(7 + 2 * ph));
                V.ignite((Entity)e, 4.0f);
            }
        }
    }

    private void eclipse(ServerLevel level) {
        if (this.tickCount >= this.eclipseUntil) {
            return;
        }
        if (this.tickCount % 3 == 0) {
            Vec3 heart = this.position().add(Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()).scale(0.9)).add(0.0, 3.1, 0.0);
            BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.6f, heart, Vec3.ZERO);
            BeastFx.one(level, BeastFx.SPARK, 16761418, 1.2f, heart, new Vec3(this.random.nextGaussian() * 0.03, 0.03, this.random.nextGaussian() * 0.03));
        }
        if (this.tickCount % 4 == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = 4.0 + this.random.nextDouble() * 18.0;
            BeastFx.one(level, BeastFx.SMOKE, 1709592, 5.0f, this.position().add(Math.cos(a) * r, 1.0 + this.random.nextDouble() * 3.0, Math.sin(a) * r), new Vec3(this.random.nextGaussian() * 0.01, 0.005, this.random.nextGaussian() * 0.01));
        }
    }

    private Vec3 fist() {
        return this.position().add(Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()).scale(3.5));
    }

    private void burn(ServerLevel level, Vec3 at, int r) {
        BlockPos c = BlockPos.containing((Position)at);
        for (int i = 0; i < r * 2; ++i) {
            BlockPos p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.offset(this.random.nextInt(2 * r + 1) - r, 0, this.random.nextInt(2 * r + 1) - r));
            if (!level.getBlockState(p).isAir() || !BaseFireBlock.canBePlacedAt((Level)level, (BlockPos)p, (Direction)Direction.UP)) continue;
            level.setBlockAndUpdate(p, BaseFireBlock.getState((BlockGetter)level, (BlockPos)p));
        }
    }

    private void rocks(ServerLevel level, Vec3 at, int ph) {
        this.falling.clear();
        for (int i = 0; i < 3 + ph; ++i) {
            this.falling.add(EmberHeart.ground(level, i == 0 ? at : at.add(this.random.nextGaussian() * 5.0, 0.0, this.random.nextGaussian() * 5.0)));
        }
        this.playSound(BeastSounds.EMBER_ROCKS.get(), 4.0f, 1.0f);
    }

    private void tickRocks(ServerLevel level) {
        if (this.landing.isEmpty() || this.tickCount % 4 != 0) {
            return;
        }
        for (Vec3 to : this.landing) {
            BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.1f, to.add(this.random.nextGaussian() * 0.9, 0.1, this.random.nextGaussian() * 0.9), new Vec3(0.0, 0.03, 0.0));
        }
    }

    void meteorLanded(ServerLevel level, Vec3 at) {
        this.landing.removeIf(q -> q.distanceToSqr(at) < 4.0);
        this.hit(level, Area.circle(at, 2.6f), 10 + 3 * this.phase(), 0.5, 0.6, 0);
        BeastFx.burst(level, BeastFx.MAGMA, 16738842, 1.4f, at.add(0.0, 0.4, 0.0), 18, 0.8, 0.22, 0.55);
        BeastFx.jet(level, BeastFx.FIRE, 0xFFFFFF, 2.6f, at.add(0.0, 0.3, 0.0), new Vec3(0.0, 1.0, 0.0), 14, 0.5, 0.25);
        BeastFx.burst(level, BeastFx.FIERY, 0xFFFFFF, 3.0f, at.add(0.0, 1.0, 0.0), 6, 0.8, 0.04, 0.1);
        this.fireRing(level, at, 0.5, 0.3, 20);
        level.playSound(null, BlockPos.containing((Position)at), BeastSounds.EMBER_SLAM.get(), SoundSource.HOSTILE, 2.0f, 1.2f);
        Area.shake(level, at, 0.5f, 12.0f, 8);
        this.scorch(at, 60);
        this.burn(level, at, 2);
    }

    private void fireRing(ServerLevel level, Vec3 at, double r, double speed, int n) {
        for (int i = 0; i < n; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)n + this.random.nextDouble() * 0.1;
            Vec3 d = new Vec3(Math.cos(a), 0.0, Math.sin(a));
            BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 2.4f, at.add(d.scale(r)).add(0.0, 0.3, 0.0), d.scale(speed).add(0.0, 0.03, 0.0));
        }
    }

    private void debris(ServerLevel level, Vec3 at, int n) {
        BlockPos below = BlockPos.containing((Position)at).below();
        BlockState state = level.getBlockState(below);
        if (state.isAir()) {
            state = Blocks.BASALT.defaultBlockState();
        }
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y + 0.2, at.z, n, 0.7, 0.2, 0.7, 0.25);
    }

    private void scorch(Vec3 at, int ticks) {
        if (this.scorched.size() < 48) {
            this.scorched.add(new double[]{at.x, at.y, at.z, this.tickCount + ticks});
        }
    }

    private void tickScorch(ServerLevel level) {
        if (this.scorched.isEmpty()) {
            return;
        }
        this.scorched.removeIf(p -> p[3] < (double)this.tickCount);
        if (this.tickCount % 3 != 0) {
            return;
        }
        for (double[] p2 : this.scorched) {
            boolean dying;
            Vec3 q = new Vec3(p2[0] + this.random.nextGaussian() * 0.7, p2[1] + 0.1, p2[2] + this.random.nextGaussian() * 0.7);
            boolean bl = dying = p2[3] - (double)this.tickCount < 20.0;
            if (!dying) {
                BeastFx.one(level, BeastFx.FIRE, 0xFFFFFF, 1.3f + this.random.nextFloat(), q, new Vec3(0.0, 0.05, 0.0));
            }
            if (!dying && this.random.nextInt(4) != 0) continue;
            BeastFx.one(level, BeastFx.SMOKE, 3025452, 1.8f, q.add(0.0, 0.3, 0.0), new Vec3(0.0, 0.04, 0.0));
        }
    }

    public Vec3 chest() {
        return this.position().add(Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).scale(1.35)).add(0.0, 2.9, 0.0);
    }

    private Vec3 hand(int side) {
        double x = (double)side * 1.9;
        double y = 0.65;
        double z = -0.8;
        double r = Math.toRadians(180.0f - this.yBodyRot);
        double c = Math.cos(r);
        double sn = Math.sin(r);
        return this.position().add(-x * c + z * sn, y, x * sn + z * c);
    }

    private void guard(ServerLevel level) {
        if (this.heat < 6 && this.tickCount >= this.regrowAt) {
            ++this.heat;
            this.regrowAt = this.tickCount + 110;
        }
        if (this.heat == 0 || this.asleep() || this.state() == 4 || this.isDeadOrDying()) {
            return;
        }
        AABB body = this.getBoundingBox().inflate(1.2);
        AABB near = this.getBoundingBox().inflate(3.5);
        for (AbstractArrow a2 : level.getEntitiesOfClass(AbstractArrow.class, near, a -> !(a instanceof ThrownTrident) && a.getOwner() != this && a.getDeltaMovement().lengthSqr() > 0.25)) {
            Vec3 p = a2.position();
            Vec3 v = a2.getDeltaMovement();
            if (!body.contains(p) && body.clip(p, p.add(v.scale(6.0))).isEmpty()) continue;
            if (this.heat == 6) {
                this.regrowAt = this.tickCount + 110;
            }
            --this.heat;
            BeastFx.burst(level, BeastFx.FIRE, 0xFFFFFF, 0.9f, p, 3, 0.1, 0.04, 0.03);
            level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 2, 0.1, 0.05, 0.1, 0.01);
            for (int i = 0; i < 6; ++i) {
                Vec3 q = p.subtract(v.normalize().scale((double)i * 0.12));
                level.sendParticles((ParticleOptions)ParticleTypes.ASH, q.x, q.y, q.z, 4, 0.04, 0.04, 0.04, 0.0);
                level.sendParticles((ParticleOptions)ParticleTypes.WHITE_ASH, q.x, q.y, q.z, 2, 0.04, 0.04, 0.04, 0.0);
                level.sendParticles((ParticleOptions)new DustParticleOptions(new Vector3f(0.18f, 0.16f, 0.15f), 0.7f), q.x, q.y, q.z, 2, 0.05, 0.03, 0.05, 0.0);
            }
            level.playSound(null, BlockPos.containing((Position)p), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.6f, 1.8f);
            a2.discard();
        }
    }

    private void beam(ServerLevel level, @Nullable LivingEntity target, int t, int ph) {
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        Vec3 chest = this.chest();
        if (t < 34) {
            if (target != null) {
                this.face(target.position());
            }
            for (int i = 0; i < 4; ++i) {
                Vec3 from = chest.add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).normalize().scale(3.0 + this.random.nextDouble() * 2.0));
                BeastFx.one(level, i % 2 == 0 ? BeastFx.SPARK : BeastFx.FIRE, 0xFFFFFF, 1.0f, from, chest.subtract(from).scale(0.12));
            }
            if (t == 4) {
                level.playSound(null, BlockPos.containing((Position)chest), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4.0f, 0.5f);
            }
            if (t == 28) {
                this.playSound(BeastSounds.EMBER_ROAR.get(), 5.0f, 0.7f);
            }
        } else if (t < 94) {
            BlockState st;
            Object q;
            float want = target == null ? this.beamYaw : EmberHeart.yawOf(target.position().subtract(chest));
            this.beamYaw += Mth.clamp((float)Mth.wrapDegrees((float)(want - this.beamYaw)), (float)-2.1f, (float)2.1f);
            this.setYRot(this.beamYaw);
            this.setYBodyRot(this.beamYaw);
            this.setYHeadRot(this.beamYaw);
            Vec3 aimAt = target == null ? chest.add(Vec3.directionFromRotation((float)20.0f, (float)this.beamYaw).scale(20.0)) : target.position().add(0.0, 0.6, 0.0);
            double flat = Math.max(2.0, Math.sqrt((aimAt.x - chest.x) * (aimAt.x - chest.x) + (aimAt.z - chest.z) * (aimAt.z - chest.z)));
            Vec3 dir = Vec3.directionFromRotation((float)0.0f, (float)this.beamYaw).scale(flat).add(0.0, aimAt.y - chest.y, 0.0).normalize();
            BlockHitResult struck = level.clip(new ClipContext(chest, chest.add(dir.scale(32.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
            Vec3 end = struck.getLocation();
            if (t % 4 == 0 && struck.getType() == HitResult.Type.BLOCK && EventHooks.canEntityGrief((Level)level, (Entity)this) && Beasts.soft((BlockGetter)level, (BlockPos)(q = struck.getBlockPos()), st = level.getBlockState((BlockPos)q)) && (this.pillars == null || !this.pillars.holds((BlockPos)q))) {
                level.levelEvent(2001, (BlockPos)q, Block.getId((BlockState)st));
                level.setBlockAndUpdate((BlockPos)q, this.random.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState());
                if (level.getBlockState((BlockPos)q).isAir() && BaseFireBlock.canBePlacedAt((Level)level, (BlockPos)q, (Direction)Direction.UP)) {
                    level.setBlockAndUpdate((BlockPos)q, BaseFireBlock.getState((BlockGetter)level, (BlockPos)q));
                }
            }
            this.entityData.set(BEAM_END, new Vector3f((float)end.x, (float)end.y, (float)end.z));
            if (t % 3 == 0) {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(chest, end).inflate(1.0))) {
                    Player p;
                    if (e == this || e instanceof Player && ((p = (Player)e).isCreative() || p.isSpectator()) || e.getBoundingBox().inflate(0.4).clip(chest, end).isEmpty()) continue;
                    e.hurt(this.damageSources().mobAttack((LivingEntity)this), 5.0f + 1.5f * (float)ph);
                    V.ignite((Entity)e, 5.0f);
                }
            }
            BeastFx.burst(level, BeastFx.FIRE, 0xFFFFFF, 2.2f, end, 5, 0.3, 0.12, 0.2);
            BeastFx.burst(level, BeastFx.MAGMA, 16738842, 1.0f, end, 2, 0.3, 0.15, 0.3);
            if (t % 3 == 0) {
                BeastFx.one(level, BeastFx.SMOKE, 3025452, 2.4f, end.add(0.0, 0.5, 0.0), new Vec3(0.0, 0.06, 0.0));
            }
            for (int i = 0; i < 3; ++i) {
                BeastFx.one(level, BeastFx.SPARK, 16765040, 0.7f, chest.lerp(end, this.random.nextDouble()), new Vec3(this.random.nextGaussian() * 0.04, 0.03, this.random.nextGaussian() * 0.04));
            }
            if (t % 5 == 0) {
                this.scorch(end, 40);
            }
            if (t % 8 == 0) {
                this.burn(level, end, 1);
            }
            if (t % 10 == 0) {
                level.playSound(null, BlockPos.containing((Position)end), SoundEvents.FIRE_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.6f);
            }
            if (t == 34) {
                this.playSound(BeastSounds.EMBER_FLAME.get(), 5.0f, 0.6f);
            }
        } else {
            this.entityData.set(BEAM_END, new Vector3f());
        }
        if (t >= 112) {
            ++this.blows;
            this.go(0);
        }
    }

    private static Vec3 ground(ServerLevel level, Vec3 p) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing((Position)p));
        return new Vec3(p.x, (double)top.getY(), p.z);
    }

    @Override
    protected int deathColour() {
        return 16742954;
    }

    @Override
    protected List<ItemStack> loot() {
        return Beasts.withDisc(List.of(new ItemStack((ItemLike)Beasts.EMBER_CORE.get())), Beasts.DISC_EMBER_HEART, this.random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Asleep", this.asleep());
        tag.putInt("Fingers", this.fingers());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(ASLEEP, tag.getBoolean("Asleep"));
        if (tag.contains("Fingers")) {
            this.entityData.set(FINGERS, tag.getInt("Fingers"));
        }
        if (tag.contains("Force")) {
            this.forced = tag.getInt("Force");
        }
    }

    protected SoundEvent getAmbientSound() {
        return this.asleep() ? null : BeastSounds.EMBER_STEP.get();
    }

    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.4f;
    }
}

