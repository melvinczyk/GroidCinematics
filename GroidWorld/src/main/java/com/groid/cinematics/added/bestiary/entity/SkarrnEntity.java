/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerBossEvent
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.BossEvent$BossBarOverlay
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.control.BodyRotationControl
 *  net.minecraft.world.entity.ai.goal.FloatGoal
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
 *  net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.LeavesBlock
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  net.minecraftforge.common.ForgeMod
 *  net.minecraftforge.entity.PartEntity
 */
package com.groid.cinematics.added.bestiary.entity;

import com.groid.cinematics.added.bestiary.SkarrnConfig;
import com.groid.cinematics.added.bestiary.SkarrnMod;
import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.BossVoice;
import com.groid.cinematics.added.bestiary.block.AshLayerBlock;
import com.groid.cinematics.added.bestiary.block.SkarrnBlocks;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnCorpseEntity;
import com.groid.cinematics.added.bestiary.entity.ai.DeerBehaviorGoal;
import com.groid.cinematics.added.bestiary.entity.ai.FindFootingGoal;
import com.groid.cinematics.added.bestiary.entity.ai.SkarrnMoveControl;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnCombatGoal;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.entity.PartEntity;

public class SkarrnEntity
extends Monster
implements BeastPart.Host {
    private final BeastPart headPart = new BeastPart((Mob)this, 1.2f, 1.2f, 1.0f).on("head", 0.0f, -2.0f, 6.0f);
    private final BeastPart neckPart = new BeastPart((Mob)this, 1.0f, 1.0f, 1.0f).on("neck", 0.0f, 0.0f, 4.0f);
    private final BeastPart[] parts = new BeastPart[]{this.headPart, this.neckPart};
    private static final EntityDataAccessor<Byte> ACTION = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> ACTION_START = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_LEN = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_SEED = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_PARAM = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> GAIT = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> PHASE = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> BROKEN = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> FIGHTING = SynchedEntityData.defineId(SkarrnEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public static final int GAIT_WALK = 0;
    public static final int GAIT_TROT = 1;
    public static final int GAIT_GALLOP = 2;
    public static final double AMBLE_SPEED = 0.72;
    public static final double WALK_SPEED = 0.85;
    public static final double TROT_SPEED = 1.35;
    public static final double GALLOP_SPEED = 1.9;
    public double gaitDist;
    public double gaitDistO;
    public float gaitSpeed;
    public float gaitSpeedO;
    public float trotAmt;
    public float trotAmtO;
    public float gallopAmt;
    public float gallopAmtO;
    public double turnDist;
    public double turnDistO;
    public float turnRate;
    public float turnRateO;
    public volatile Vec3[] antlerTips;
    public volatile Vec3[] antlerStumps;
    public final float[] legY = new float[4];
    public final float[] legYO = new float[4];
    public static final double HOOF_FWD = 0.81;
    public static final double HOOF_BACK = -1.37;
    public static final double HOOF_SIDE = 0.34;
    public int dyingTicks;
    public int antlerTipsTick;
    public SkarrnAction prevAction = SkarrnAction.NONE;
    public int prevStart;
    public int prevLen;
    public int prevSeed;
    public int prevParam;
    public long switchTime = Long.MIN_VALUE;
    private SkarrnAction seenAction = SkarrnAction.NONE;
    private int seenStart;
    private int actionAge;
    public DeerBehaviorGoal behavior;
    public SkarrnCombatGoal combat;
    public float pressure;
    private final ServerBossEvent bossBar = (ServerBossEvent)new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10).setDarkenScreen(true);
    private final List<Strike> strikes = new ArrayList<Strike>();
    private final ArrayDeque<BlockPos> felling = new ArrayDeque();
    public static final String NAME = "skarrn";
    private final BossVoice voice = new BossVoice((LivingEntity)this, "skarrn");
    private static final ResourceLocation PARTY = new ResourceLocation("opus", "party");
    private int party;
    private static final double[] WALK_OFF = new double[]{0.25, 0.75, 0.0, 0.5};
    private static final double[] TROT_OFF = new double[]{0.0, 0.5, 0.52, 0.02};
    private static final double[] GAL_OFF = new double[]{-0.42, -0.6, 0.0, -0.2};
    private static final double[] TURN_OFF = new double[]{0.0, 0.5, 0.75, 0.25};
    private final boolean[] stepLate = new boolean[4];
    private final int[] stepLateGait = new int[4];
    private int seenLen;
    private int seenSeed;
    private int seenParam;

    public boolean isMultipartEntity() {
        return true;
    }

    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.parts.length; ++i) {
            this.parts[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean hurtPart(BeastPart part, DamageSource src, float amount) {
        return this.hurt(src, amount);
    }

    private void placeParts() {
        float r = this.yBodyRot * ((float)Math.PI / 180);
        Vec3 f = new Vec3((double)(-Mth.sin((float)r)), 0.0, (double)Mth.cos((float)r));
        SkarrnAction a = this.action();
        boolean low = a == SkarrnAction.LYING || a == SkarrnAction.LIE_DOWN;
        this.headPart.centre(this.position().add(f.scale(1.9)).add(0.0, low ? 1.3 : 2.7, 0.0));
        this.neckPart.centre(this.position().add(f.scale(1.3)).add(0.0, low ? 1.2 : 2.3, 0.0));
    }

    public SkarrnEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        AttributeInstance hp;
        this.xpReward = 200;
        this.moveControl = new SkarrnMoveControl(this);
        double scale = SkarrnConfig.health();
        if (scale != 1.0 && (hp = this.getAttribute(Attributes.MAX_HEALTH)) != null) {
            hp.setBaseValue(hp.getBaseValue() * scale);
            this.setHealth(this.getMaxHealth());
        }
    }

    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl((Mob)this){
            private boolean turning;

            public void clientTick() {
                double dz;
                SkarrnEntity e = SkarrnEntity.this;
                double dx = e.getX() - e.xo;
                boolean moving = dx * dx + (dz = e.getZ() - e.zo) * dz > 2.5E-7;
                SkarrnAction a = e.action();
                if (a.resting() || a == SkarrnAction.GRAZE) {
                    this.turning = false;
                } else if (moving) {
                    e.yBodyRot += Mth.clamp((float)Mth.wrapDegrees((float)(e.getYRot() - e.yBodyRot)), (float)-7.0f, (float)7.0f);
                    this.turning = false;
                } else {
                    float diff = Mth.wrapDegrees((float)(e.yHeadRot - e.yBodyRot));
                    if (Math.abs(diff) > 36.0f) {
                        this.turning = true;
                    } else if (Math.abs(diff) < 4.0f) {
                        this.turning = false;
                    }
                    if (this.turning) {
                        e.yBodyRot += Mth.clamp((float)diff, (float)-3.5f, (float)3.5f);
                    }
                }
                float lim = e.getMaxHeadYRot();
                float h = Mth.wrapDegrees((float)(e.yHeadRot - e.yBodyRot));
                if (Math.abs(h) > lim) {
                    e.yHeadRot = e.yBodyRot + Math.copySign(lim, h);
                }
            }
        };
    }

    public int gait() {
        return ((Byte)this.entityData.get(GAIT)).byteValue();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 288.0).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ARMOR, 8.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.FOLLOW_RANGE, 48.0).add((Attribute)ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.9);
    }

    protected void defineSynchedData() {
        SyncBuilder builder = new SyncBuilder(this.entityData);
        super.defineSynchedData();
        builder.define(ACTION, (byte)0);
        builder.define(ACTION_START, 0);
        builder.define(ACTION_LEN, 0);
        builder.define(ACTION_SEED, 0);
        builder.define(ACTION_PARAM, 0);
        builder.define(GAIT, (byte)0);
        builder.define(PHASE, (byte)1);
        builder.define(BROKEN, (byte)0);
        builder.define(FIGHTING, false);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.combat = new SkarrnCombatGoal(this);
        this.goalSelector.addGoal(2, (Goal)this.combat);
        this.goalSelector.addGoal(3, (Goal)new FindFootingGoal(this));
        this.behavior = new DeerBehaviorGoal(this);
        this.goalSelector.addGoal(4, (Goal)this.behavior);
        this.goalSelector.addGoal(6, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 20.0f));
        this.goalSelector.addGoal(7, (Goal)new RandomLookAroundGoal((Mob)this));
    }

    public SkarrnAction action() {
        return SkarrnAction.byId(((Byte)this.entityData.get(ACTION)).byteValue());
    }

    public int actionStart() {
        return (Integer)this.entityData.get(ACTION_START);
    }

    public int actionLen() {
        return (Integer)this.entityData.get(ACTION_LEN);
    }

    public int actionSeed() {
        return (Integer)this.entityData.get(ACTION_SEED);
    }

    public int actionParam() {
        return (Integer)this.entityData.get(ACTION_PARAM);
    }

    public void setGait(int g) {
        this.entityData.set(GAIT, ((byte)g));
    }

    public int actionAge() {
        return this.actionAge;
    }

    public void startAction(SkarrnAction a, int len) {
        this.startAction(a, len, 0);
    }

    public void startAction(SkarrnAction a, int len, int param) {
        if (a.ticks > 0) {
            len = a.ticks;
        }
        this.entityData.set(ACTION_PARAM, param);
        this.actionAge = 0;
        this.entityData.set(ACTION_START, ((int)this.level().getGameTime()));
        this.entityData.set(ACTION_LEN, len);
        this.entityData.set(ACTION_SEED, this.random.nextInt());
        this.entityData.set(ACTION, ((byte)a.ordinal()));
        if (a != SkarrnAction.NONE) {
            this.getNavigation().stop();
        }
    }

    public void interruptAction() {
        SkarrnAction a = this.action();
        if (a == SkarrnAction.LIE_DOWN || a == SkarrnAction.LYING) {
            this.startAction(SkarrnAction.STAND_UP, 0);
        } else if (a != SkarrnAction.NONE && a != SkarrnAction.STAND_UP) {
            this.startAction(SkarrnAction.NONE, 0);
        }
    }

    public boolean busy() {
        return this.action() != SkarrnAction.NONE;
    }

    private void tickActionServer() {
        SkarrnAction a = this.action();
        if (a == SkarrnAction.NONE) {
            return;
        }
        ++this.actionAge;
        this.actionEvents(a, this.actionAge);
        if (this.actionAge < this.actionLen()) {
            return;
        }
        switch (a) {
            case LIE_DOWN: {
                this.startAction(SkarrnAction.LYING, 20 * (60 + this.random.nextInt(90)));
                break;
            }
            case LYING: {
                this.startAction(SkarrnAction.STAND_UP, 0);
                break;
            }
            default: {
                this.startAction(SkarrnAction.NONE, 0);
            }
        }
    }

    private void actionEvents(SkarrnAction a, int age) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel sl = (ServerLevel)level;
        switch (a) {
            case GRAZE: {
                int n = age - 30;
                int bites = (this.actionLen() - 30 - 26) / 30;
                if (n < 0 || n / 30 >= bites || n % 30 != 9) {
                    return;
                }
                Vec3 m = this.mouth(2.3, 0.2);
                BlockPos at = BlockPos.containing((Position)m);
                BlockState plant = this.level().getBlockState(at);
                BlockState ground = this.level().getBlockState(at.below());
                BlockState shown = plant.is(BlockTags.REPLACEABLE_BY_TREES) ? plant : ground;
                sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, shown), m.x, m.y + 0.1, m.z, 10, 0.18, 0.05, 0.18, 0.12);
                this.level().playSound(null, m.x, m.y, m.z, SoundEvents.GRASS_BREAK, SoundSource.NEUTRAL, 0.7f, 0.7f + 0.2f * this.random.nextFloat());
                if (n / 30 != bites - 1 || !sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) break;
                if (plant.is(Blocks.GRASS) || plant.is(Blocks.FERN)) {
                    this.level().destroyBlock(at, false);
                    break;
                }
                if (!ground.is(Blocks.GRASS_BLOCK)) break;
                this.level().levelEvent(2001, at.below(), Block.getId((BlockState)ground));
                this.level().setBlock(at.below(), Blocks.DIRT.defaultBlockState(), 2);
                break;
            }
            case BROWSE: {
                int n = age - 28;
                int pulls = (this.actionLen() - 28 - 24) / 26;
                if (n < 0 || n / 26 >= pulls || n % 26 != 10) {
                    return;
                }
                Vec3 m = this.mouth(2.5, SkarrnEntity.browseMouthHeight(this.actionParam()));
                BlockState leaves = this.findLeaves(BlockPos.containing((Position)m));
                sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, leaves), m.x, m.y, m.z, 14, 0.3, 0.25, 0.3, 0.1);
                this.level().playSound(null, m.x, m.y, m.z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 0.8f, 0.8f + 0.2f * this.random.nextFloat());
                break;
            }
            case REAR: {
                if (age == 4) {
                    this.level().playSound(null, this.getX(), this.getY() + 2.5, this.getZ(), SkarrnSounds.GROAN.get(), SoundSource.HOSTILE, 3.2f, 0.72f);
                    return;
                }
                if (age != 44) {
                    return;
                }
                Vec3 vec3 = this.mouth(1.2, 0.0);
                BlockState ground = this.level().getBlockState(BlockPos.containing((Position)vec3).below());
                if (ground.isAir()) {
                    ground = Blocks.DIRT.defaultBlockState();
                }
                sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ground), vec3.x, vec3.y + 0.1, vec3.z, 40, 0.8, 0.05, 0.8, 0.25);
                this.level().playSound(null, vec3.x, vec3.y, vec3.z, SkarrnSounds.STOMP.get(), SoundSource.HOSTILE, 2.6f, 0.78f);
                this.level().playSound(null, vec3.x, vec3.y, vec3.z, SkarrnSounds.THUNDER.get(), SoundSource.HOSTILE, 1.3f, 1.35f);
                break;
            }
            case STAMP: 
            case STOMP: {
                if (age == 18 || age == 30) {
                    Vec3 vec3 = this.hoof(true);
                    BlockState ground = this.level().getBlockState(BlockPos.containing((Position)vec3).below());
                    if (ground.isAir()) {
                        ground = Blocks.DIRT.defaultBlockState();
                    }
                    boolean hard = age == 30;
                    sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ground), vec3.x, vec3.y + 0.05, vec3.z, hard ? 18 : 8, 0.25, 0.02, 0.25, 0.15);
                    this.level().playSound(null, vec3.x, vec3.y, vec3.z, hard ? SkarrnSounds.STOMP.get() : SkarrnSounds.STEP.get(), SoundSource.HOSTILE, hard ? 1.4f : 1.0f, 0.9f);
                }
                if (age != 36) break;
                this.snort(sl);
                break;
            }
            case VIGIL: {
                if (this.actionParam() != 1 || age != 12) break;
                this.snort(sl);
                break;
            }
            case CHARGE_WINDUP: {
                if (age == 12 || age == 21) {
                    Vec3 vec3 = this.hoof(false);
                    BlockState ground = this.groundAt(vec3);
                    sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ground), vec3.x, vec3.y + 0.1, vec3.z, 16, 0.2, 0.05, 0.4, 0.12);
                    this.level().playSound(null, vec3.x, vec3.y, vec3.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.2f, 0.55f);
                }
                if (age != 28) break;
                this.snort(sl);
                break;
            }
            case CHARGE_STOP: {
                if (age < 14 && age % 2 == 0) {
                    for (boolean left : new boolean[]{true, false}) {
                        Vec3 f = this.hoof(left);
                        sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, this.groundAt(f)), f.x, f.y + 0.1, f.z, 5, 0.2, 0.05, 0.2, 0.1);
                    }
                    if (age % 6 == 0) {
                        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GRAVEL_STEP, SoundSource.HOSTILE, 1.2f, 0.5f);
                    }
                }
                if (age != 20) break;
                this.snort(sl);
                break;
            }
            case STAGGER: {
                if (age > 6 && age < 50 && age % 5 == 0) {
                    Vec3 vec3 = this.mouth(2.2, 3.2);
                    sl.sendParticles((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, vec3.x, vec3.y, vec3.z, 4, 0.5, 0.4, 0.5, 0.05);
                }
                if (age != 56) break;
                this.snort(sl);
                break;
            }
        }
    }

    private void snort(ServerLevel sl) {
        Vec3 n = this.mouth(2.9, 2.5);
        Vec3 d = this.mouth(4.0, 2.3).subtract(n).normalize();
        for (int i = 0; i < 6; ++i) {
            sl.sendParticles((ParticleOptions)ParticleTypes.POOF, n.x, n.y, n.z, 0, d.x, d.y - 0.1, d.z, 0.12 + 0.05 * this.random.nextDouble());
        }
        this.level().playSound(null, n.x, n.y, n.z, SkarrnSounds.SNORT.get(), SoundSource.HOSTILE, 1.8f, 0.8f + 0.2f * this.random.nextFloat());
    }

    private BlockState groundAt(Vec3 p) {
        BlockState g = this.level().getBlockState(BlockPos.containing((Position)p).below());
        return g.isAir() ? Blocks.DIRT.defaultBlockState() : g;
    }

    public static double browseMouthHeight(int h) {
        return Math.min(4.25, Math.max(1.6, (double)h + 0.4));
    }

    public Vec3 hoof(boolean left) {
        float yaw = this.yBodyRot * ((float)Math.PI / 180);
        double side = left ? 0.35 : -0.35;
        double fwd = 0.85;
        return new Vec3(this.getX() - (double)Mth.sin((float)yaw) * fwd + (double)Mth.cos((float)yaw) * side, this.getY(), this.getZ() + (double)Mth.cos((float)yaw) * fwd + (double)Mth.sin((float)yaw) * side);
    }

    private BlockState findLeaves(BlockPos around) {
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)around.offset(-1, -1, -1), (BlockPos)around.offset(1, 1, 1))) {
            BlockState s = this.level().getBlockState(p);
            if (!s.is(BlockTags.LEAVES)) continue;
            return s;
        }
        return Blocks.OAK_LEAVES.defaultBlockState();
    }

    public Vec3 mouth(double forward, double up) {
        float yaw = this.yBodyRot * ((float)Math.PI / 180);
        return new Vec3(this.getX() - (double)Mth.sin((float)yaw) * forward, this.getY() + up, this.getZ() + (double)Mth.cos((float)yaw) * forward);
    }

    public int phase() {
        return ((Byte)this.entityData.get(PHASE)).byteValue();
    }

    public void setPhase(int p) {
        this.entityData.set(PHASE, ((byte)p));
    }

    public boolean breakDue() {
        float hp = this.getHealth() / this.getMaxHealth();
        int want = hp > 0.6f ? 1 : (hp > 0.25f ? 2 : 3);
        return want > this.phase() && this.isAlive();
    }

    public int broken() {
        return ((Byte)this.entityData.get(BROKEN)).byteValue();
    }

    public void breakAntler(int side) {
        this.entityData.set(BROKEN, ((byte)(this.broken() | side)));
    }

    public boolean fighting() {
        return (Boolean)this.entityData.get(FIGHTING);
    }

    public Vec3 claimStrike(Vec3 want, double r, int ticks) {
        long now = this.level().getGameTime();
        this.strikes.removeIf(s -> s.until < now);
        Vec3 spot = this.free(want, r) ? want : null;
        for (double d = r * 1.2; spot == null && d <= r * 3.6; d += r * 0.6) {
            for (int i = 0; i < 12 && spot == null; ++i) {
                double a = ((double)i + d / r * 0.37) / 12.0 * Math.PI * 2.0;
                Vec3 c = want.add(Math.cos(a) * d, 0.0, Math.sin(a) * d);
                if (!this.free(c, r)) continue;
                spot = c;
            }
        }
        if (spot != null) {
            this.strikes.add(new Strike(spot, r, now + (long)ticks + 4L));
        }
        return spot;
    }

    private boolean free(Vec3 p, double r) {
        for (Strike s : this.strikes) {
            if (!(s.p.subtract(p).horizontalDistance() < s.r + r)) continue;
            return false;
        }
        return true;
    }

    public void releaseStrike(Vec3 p) {
        this.strikes.removeIf(s -> s.p.equals(p));
    }

    public boolean strikesPending() {
        long now = this.level().getGameTime();
        this.strikes.removeIf(s -> s.until < now);
        return !this.strikes.isEmpty();
    }

    public boolean inCombat() {
        return this.getTarget() != null;
    }

    public boolean hurt(DamageSource source, float amount) {
        boolean hit;
        SkarrnAction act;
        if (!this.level().isClientSide) {
            this.voice.struck(source);
        }
        if (!((act = this.action()) != SkarrnAction.ANTLER_BREAK && act != SkarrnAction.DEATH || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
            return false;
        }
        if (act == SkarrnAction.STAGGER) {
            amount *= 1.5f;
        }
        if ((hit = super.hurt(source, amount)) && !this.level().isClientSide) {
            Player p;
            LivingEntity attacker;
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity && (attacker = (LivingEntity)entity) != this && (!(attacker instanceof Player) || !(p = (Player)attacker).isCreative() && !p.isSpectator())) {
                this.setTarget(attacker);
            }
            if (!this.action().combat()) {
                this.interruptAction();
            }
            if (this.inCombat()) {
                this.pressure += 1.0f;
            }
        }
        return hit;
    }

    protected void customServerAiStep() {
        ServerLevel sl;
        Level level;
        super.customServerAiStep();
        if (this.fighting() != this.inCombat()) {
            this.entityData.set(FIGHTING, this.inCombat());
        }
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        this.pressure = Math.max(0.0f, this.pressure - 0.02f);
        if (this.tickCount % 10 == 0) {
            this.syncBossBar();
        }
        if (this.inCombat() && this.tickCount % 100 == 0 && (level = this.level()) instanceof ServerLevel) {
            sl = (ServerLevel)level;
            this.party(sl);
        }
        if ((level = this.level()) instanceof ServerLevel) {
            sl = (ServerLevel)level;
            this.smashTrees(sl);
        }
        if ((level = this.level()) instanceof ServerLevel) {
            sl = (ServerLevel)level;
            this.voice.look(sl);
        }
        this.voice.waitForAnswer();
    }

    public void answer(Player p, int choice) {
        this.voice.answer(p, choice);
    }

    public float[] portrait() {
        return new float[]{3.0f, this.getBbHeight() * 0.8f};
    }

    private void party(ServerLevel level) {
        int n = level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0), p -> !p.isSpectator() && !p.isCreative()).size();
        if (n <= this.party) {
            return;
        }
        float frac = this.getHealth() / this.getMaxHealth();
        AttributeInstance attr = this.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) {
            return;
        }
        attr.removeModifier(V.uuid(PARTY));
        attr.addPermanentModifier(V.modifier(PARTY, 0.5 * (double)(n - 1), AttributeModifier.Operation.MULTIPLY_BASE));
        this.setHealth(frac * this.getMaxHealth());
        this.party = n;
    }

    private void syncBossBar() {
        Object object;
        boolean on = this.inCombat() && this.isAlive();
        for (ServerPlayer p : List.copyOf(this.bossBar.getPlayers())) {
            if (on && !(p.distanceToSqr((Entity)this) > 2304.0) && p.isAlive()) continue;
            this.bossBar.removePlayer(p);
        }
        if (on && (object = this.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)object;
            for (ServerPlayer p : sl.players()) {
                if (!(p.distanceToSqr((Entity)this) < 2304.0)) continue;
                this.bossBar.addPlayer(p);
            }
        }
    }

    protected SoundEvent getAmbientSound() {
        return SkarrnSounds.AMBIENT.get();
    }

    public int getAmbientSoundInterval() {
        return 140;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SkarrnSounds.HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return SkarrnSounds.DEATH.get();
    }

    protected float getSoundVolume() {
        return 2.0f;
    }

    private static boolean naturalLeaves(BlockState s) {
        return s.is(BlockTags.LEAVES) && (!s.hasProperty((Property)LeavesBlock.PERSISTENT) || (Boolean)s.getValue((Property)LeavesBlock.PERSISTENT) == false);
    }

    private void smashTrees(ServerLevel sl) {
        double dz;
        boolean fighting;
        for (int i = 0; i < 14 && !this.felling.isEmpty(); ++i) {
            BlockPos p = this.felling.poll();
            BlockState st = sl.getBlockState(p);
            if (!st.is(BlockTags.LOGS) && !SkarrnEntity.naturalLeaves(st)) continue;
            sl.destroyBlock(p, false, (Entity)this);
        }
        boolean charging = this.action() == SkarrnAction.CHARGE;
        boolean bl = fighting = this.inCombat() || charging;
        if (!this.isAlive() || !sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        if (!fighting && !this.horizontalCollision) {
            return;
        }
        double dx = this.getX() - this.xo;
        double sp = Math.sqrt(dx * dx + (dz = this.getZ() - this.zo) * dz);
        if (sp < 0.03 && !this.horizontalCollision) {
            return;
        }
        Vec3 fwd = sp >= 0.03 ? new Vec3(dx / sp, 0.0, dz / sp) : this.mouth(1.0, 0.0).subtract(this.position()).normalize();
        AABB box = this.getBoundingBox().move(fwd.scale(0.4 + sp * 2.5)).inflate(0.1, 0.0, 0.1);
        box = new AABB(box.minX, this.getY() + 0.6, box.minZ, box.maxX, box.maxY + 1.2, box.maxZ);
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)BlockPos.containing((double)box.minX, (double)box.minY, (double)box.minZ), (BlockPos)BlockPos.containing((double)box.maxX, (double)box.maxY, (double)box.maxZ))) {
            BlockState st = sl.getBlockState(p);
            if (SkarrnEntity.brittle(st)) {
                sl.destroyBlock(p, false, (Entity)this);
                continue;
            }
            if (!fighting) continue;
            if (st.is(BlockTags.LOGS)) {
                this.fell(sl, p.immutable());
                continue;
            }
            if (!SkarrnEntity.naturalLeaves(st)) continue;
            sl.destroyBlock(p, false, (Entity)this);
        }
    }

    public static boolean brittle(BlockState st) {
        return st.is((Block)SkarrnBlocks.CHARRED_LOG.get()) || st.is((Block)SkarrnBlocks.SMOULDERING_LOG.get()) || st.is((Block)SkarrnBlocks.ASH.get()) || st.is((Block)SkarrnBlocks.ASH_LAYER.get()) || st.is((Block)SkarrnBlocks.CHARCOAL_BLOCK.get()) || st.is(Blocks.DEAD_BUSH);
    }

    public boolean blockedHard(Vec3 dir) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel sl = (ServerLevel)level;
        AABB b = this.getBoundingBox().move(dir.scale(0.6));
        AABB box = new AABB(b.minX + 0.1, this.getY() + 1.0, b.minZ + 0.1, b.maxX - 0.1, this.getY() + 2.6, b.maxZ - 0.1);
        boolean hard = false;
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)BlockPos.containing((double)box.minX, (double)box.minY, (double)box.minZ), (BlockPos)BlockPos.containing((double)box.maxX, (double)box.maxY, (double)box.maxZ))) {
            BlockState st = sl.getBlockState(p);
            if (SkarrnEntity.brittle(st)) {
                sl.destroyBlock(p, false, (Entity)this);
                continue;
            }
            if (st.isAir() || SkarrnEntity.naturalLeaves(st) || st.getCollisionShape((BlockGetter)sl, p).isEmpty()) continue;
            hard = true;
        }
        return hard;
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    private void fell(ServerLevel sl, BlockPos hit) {
        BlockPos k;
        HashSet<BlockPos> logs = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> q = new ArrayDeque<BlockPos>();
        logs.add(hit);
        q.add(hit);
        boolean natural = false;
        while (!q.isEmpty() && logs.size() < 160) {
            BlockPos p2 = (BlockPos)q.poll();
            for (BlockPos n : BlockPos.betweenClosed((BlockPos)p2.offset(-1, -1, -1), (BlockPos)p2.offset(1, 1, 1))) {
                BlockState blockState = sl.getBlockState(n);
                if (blockState.is(BlockTags.LOGS)) {
                    k = n.immutable();
                    if (!logs.add(k)) continue;
                    q.add(k);
                    continue;
                }
                if (natural || !SkarrnEntity.naturalLeaves(blockState)) continue;
                natural = true;
            }
        }
        if (!natural) {
            return;
        }
        HashSet<BlockPos> leaves = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> lq = new ArrayDeque<BlockPos>();
        for (BlockPos blockPos : logs) {
            Direction[] kd = Direction.values();
            int n = kd.length;
            for (int i = 0; i < n; ++i) {
                Direction d = kd[i];
                BlockPos n2 = blockPos.relative(d);
                if (logs.contains(n2) || !SkarrnEntity.naturalLeaves(sl.getBlockState(n2)) || !leaves.add(n2)) continue;
                lq.add(n2);
            }
        }
        while (!lq.isEmpty() && leaves.size() < 600) {
            BlockPos p3 = (BlockPos)lq.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p3.relative(d);
                if (Math.abs(n.getX() - hit.getX()) > 7 || Math.abs(n.getZ() - hit.getZ()) > 7 || n.getY() < hit.getY() - 2 || leaves.contains(n) || !SkarrnEntity.naturalLeaves(sl.getBlockState(n))) continue;
                leaves.add(n);
                lq.add(n);
            }
        }
        BlockState trunk = sl.getBlockState(hit);
        sl.destroyBlock(hit, false, (Entity)this);
        logs.remove(hit);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(logs);
        arrayList.addAll(leaves);
        arrayList.removeAll(this.felling);
        arrayList.sort(Comparator.comparingDouble(p -> p.distSqr((Vec3i)hit)));
        this.felling.addAll(arrayList);
        Vec3 c = Vec3.atCenterOf((Vec3i)hit);
        sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, trunk), c.x, c.y, c.z, 40, 0.5, 0.8, 0.5, 0.25);
        this.level().playSound(null, c.x, c.y, c.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.8f, 0.5f + 0.1f * this.random.nextFloat());
    }

    private void footfalls() {
        double a1;
        double a0;
        double[] off;
        int g;
        for (int leg = 0; leg < 4; ++leg) {
            if (!this.stepLate[leg]) continue;
            this.stepLate[leg] = false;
            this.footfall(leg, this.stepLateGait[leg]);
        }
        if (this.isDeadOrDying() || this.action().resting()) {
            return;
        }
        if ((double)this.gaitSpeed > 0.012) {
            double stride;
            g = this.gallopAmt > 0.5f ? 2 : this.trotAmt > 0.5f ? 1 : 0;
            stride = g == 2 ? 5.5 : g == 1 ? 3.8 : 2.8;
            off = g == 2 ? GAL_OFF : (g == 1 ? TROT_OFF : WALK_OFF);
            a0 = this.gaitDistO / stride;
            a1 = this.gaitDist / stride;
        } else if (Math.abs(this.turnRate) > 0.6f) {
            g = -1;
            off = TURN_OFF;
            a0 = this.turnDistO / 60.0;
            a1 = this.turnDist / 60.0;
        } else {
            return;
        }
        for (int leg = 0; leg < 4; ++leg) {
            double p0 = a0 + off[leg];
            double p1 = a1 + off[leg];
            if (Math.floor(p1) <= Math.floor(p0)) continue;
            double f = (Math.floor(p1) - p0) / Math.max(1.0E-6, p1 - p0);
            if (f > 0.5) {
                this.stepLate[leg] = true;
                this.stepLateGait[leg] = g;
                continue;
            }
            this.footfall(leg, g);
        }
    }

    private void feelGround() {
        boolean grounded = this.onGround() && !this.isDeadOrDying();
        for (int i = 0; i < 4; ++i) {
            this.legYO[i] = this.legY[i];
            float want = 0.0f;
            if (grounded) {
                float yaw = this.yBodyRot * ((float)Math.PI / 180);
                double fwd = i < 2 ? 0.81 : -1.37;
                double side = i % 2 == 0 ? 0.34 : -0.34;
                double x = this.getX() - (double)Mth.sin((float)yaw) * fwd + (double)Mth.cos((float)yaw) * side;
                double z = this.getZ() + (double)Mth.cos((float)yaw) * fwd + (double)Mth.sin((float)yaw) * side;
                want = (float)Mth.clamp((double)(this.groundUnder(x, z) - this.getY()), (double)-1.6, (double)1.0);
            }
            int n = i;
            this.legY[n] = this.legY[n] + (want - this.legY[i]) * 0.14f;
        }
    }

    public int hoovesOn(double x, double z) {
        float yaw = this.yBodyRot * ((float)Math.PI / 180);
        int firm = 0;
        for (int i = 0; i < 4; ++i) {
            double oz;
            double fwd = i < 2 ? 0.81 : -1.37;
            double side = i % 2 == 0 ? 0.34 : -0.34;
            double ox = (double)(-Mth.sin((float)yaw)) * fwd + (double)Mth.cos((float)yaw) * side;
            if (!(this.groundUnder(x + ox, z + (oz = (double)Mth.cos((float)yaw) * fwd + (double)Mth.sin((float)yaw) * side)) > this.getY() - 0.55)) continue;
            ++firm;
        }
        return firm;
    }

    double groundUnder(double x, double z) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int top = Mth.floor((double)(this.getY() + 1.05));
        int bottom = Mth.floor((double)(this.getY() - 2.5));
        for (int y = top; y >= bottom; --y) {
            double face;
            m.set(Mth.floor((double)x), y, Mth.floor((double)z));
            BlockState st = this.level().getBlockState((BlockPos)m);
            VoxelShape shape = st.getCollisionShape((BlockGetter)this.level(), (BlockPos)m);
            if (shape.isEmpty()) continue;
            double d = face = st.getBlock() instanceof AshLayerBlock ? (double)y : (double)y + shape.max(Direction.Axis.Y);
            if (!(face <= this.getY() + 1.05)) continue;
            return face;
        }
        return this.getY() - 2.5;
    }

    public Vec3 hoofPos(int leg) {
        float yaw = this.yBodyRot * ((float)Math.PI / 180);
        double fwd = leg < 2 ? 1.05 : -1.15;
        double side = leg % 2 == 0 ? 0.4 : -0.4;
        return new Vec3(this.getX() - (double)Mth.sin((float)yaw) * fwd + (double)Mth.cos((float)yaw) * side, this.getY(), this.getZ() + (double)Mth.cos((float)yaw) * fwd + (double)Mth.sin((float)yaw) * side);
    }

    private void footfall(int leg, int g) {
        int dirt;
        boolean charging;
        boolean front = leg < 2;
        float yaw = this.yBodyRot * ((float)Math.PI / 180);
        Vec3 h = this.hoofPos(leg);
        double x = h.x;
        double z = h.z;
        boolean bl = charging = this.action() == SkarrnAction.CHARGE;
        float vol = charging ? 1.5f : (g == 2 ? 1.15f : (g == 1 ? 0.8f : (g == 0 ? 0.5f : 0.3f)));
        this.level().playLocalSound(x, this.getY(), z, SkarrnSounds.STEP.get(), SoundSource.HOSTILE, vol * (front ? 0.9f : 1.0f), (front ? 0.95f : 0.85f) + 0.1f * this.random.nextFloat(), false);
        dirt = charging ? 8 : (g == 2 ? 5 : g == 1 ? 2 : 0);
        if (dirt > 0) {
            BlockState ground = this.level().getBlockState(BlockPos.containing((double)x, (double)(this.getY() - 0.2), (double)z));
            if (ground.isAir() || ground.getRenderShape() == RenderShape.INVISIBLE) {
                return;
            }
            BlockParticleOption p = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            for (int i = 0; i < dirt; ++i) {
                this.level().addParticle((ParticleOptions)p, x + this.random.nextGaussian() * 0.2, this.getY() + 0.1, z + this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.08 + (double)Mth.sin((float)yaw) * 0.1, 0.1 + this.random.nextDouble() * 0.15, this.random.nextGaussian() * 0.08 - (double)Mth.cos((float)yaw) * 0.1);
            }
        }
    }

    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide) {
            if (source.getEntity() instanceof ServerPlayer) {
            }
            this.startAction(SkarrnAction.DEATH, 0);
            this.setTarget(null);
            this.bossBar.removeAllPlayers();
        }
    }

    protected void tickDeath() {
        Level level;
        ++this.dyingTicks;
        if (!this.level().isClientSide && (level = this.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            if (this.dyingTicks == 150) {
                SkarrnFx.impact(sl, this.position(), 2.5f, this.random);
            }
            if (this.dyingTicks >= 200 && !this.isRemoved()) {
                SkarrnCorpseEntity body = (SkarrnCorpseEntity)SkarrnMod.SKARRN_CORPSE.get().create((Level)sl);
                if (body != null) {
                    body.moveTo(this.getX(), this.getY(), this.getZ(), this.yBodyRot, 0.0f);
                    body.setBroken(this.broken());
                    if (this.hasCustomName()) {
                        body.setCustomName(this.getCustomName());
                    }
                    sl.addFreshEntity((Entity)body);
                }
                this.remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.inCombat() && this.isAlive()) {
            this.bossBar.addPlayer(player);
        }
    }

    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    public void setCustomName(Component name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.action() == SkarrnAction.LYING) {
            tag.putBoolean("Lying", true);
        }
        tag.putByte("Broken", (byte)this.broken());
        tag.putByte("Phase", (byte)this.phase());
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Lying")) {
            this.startAction(SkarrnAction.LYING, 600);
        }
        this.entityData.set(BROKEN, tag.getByte("Broken"));
        this.entityData.set(PHASE, ((byte)Math.max(1, tag.getByte("Phase"))));
    }

    public float clipTime(int start, float partialTick) {
        return ((float)((int)this.level().getGameTime() - start) + partialTick) / 20.0f;
    }

    private void tickActionClient() {
        SkarrnAction a = this.action();
        int start = this.actionStart();
        if (a != this.seenAction || start != this.seenStart) {
            this.prevAction = this.seenAction;
            this.prevStart = this.seenStart;
            this.prevLen = this.seenLen;
            this.prevSeed = this.seenSeed;
            this.prevParam = this.seenParam;
            this.switchTime = this.level().getGameTime();
            this.seenAction = a;
            this.seenStart = start;
        }
        this.seenLen = this.actionLen();
        this.seenSeed = this.actionSeed();
        this.seenParam = this.actionParam();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACTION.equals(key)) {
            this.refreshDimensions();
        }
    }

    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions d = super.getDimensions(pose);
        SkarrnAction a = this.action();
        return a == SkarrnAction.LYING || a == SkarrnAction.LIE_DOWN ? d.scale(1.0f, 0.62f) : d;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide || this.tickCount - this.antlerTipsTick > 2) {
            this.placeParts();
        }
        if (this.level().isClientSide) {
            this.gaitDistO = this.gaitDist;
            this.gaitSpeedO = this.gaitSpeed;
            double dx = this.getX() - this.xo;
            double dz = this.getZ() - this.zo;
            double d = Math.sqrt(dx * dx + dz * dz);
            this.gaitDist += d;
            this.gaitSpeed += (float)((d - (double)this.gaitSpeed) * 0.35);
            this.trotAmtO = this.trotAmt;
            this.gallopAmtO = this.gallopAmt;
            byte g = d > 0.02 ? (Byte)this.entityData.get(GAIT) : (byte)0;
            this.trotAmt = Mth.approach((float)this.trotAmt, (float)(g == 1 ? 1.0f : 0.0f), (float)0.12f);
            this.gallopAmt = Mth.approach((float)this.gallopAmt, (float)(g == 2 ? 1.0f : 0.0f), (float)0.12f);
            this.turnDistO = this.turnDist;
            this.turnRateO = this.turnRate;
            float dyaw = Mth.wrapDegrees((float)(this.yBodyRot - this.yBodyRotO));
            this.turnDist += (double)Math.abs(dyaw);
            this.turnRate += (-dyaw - this.turnRate) * 0.3f;
            this.tickActionClient();
            this.footfalls();
            this.feelGround();
        } else {
            this.tickActionServer();
        }
    }

    public boolean isPushable() {
        return !this.busy() && super.isPushable();
    }

    public int getMaxHeadYRot() {
        return 45;
    }

    public int getMaxHeadXRot() {
        return 30;
    }

    public int getHeadRotSpeed() {
        return 4;
    }

    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(2.0, 1.5, 2.0);
    }

    private record Strike(Vec3 p, double r, long until) {
    }
}

