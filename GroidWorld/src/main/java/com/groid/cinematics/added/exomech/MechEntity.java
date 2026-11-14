/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.NonNullList
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerBossEvent
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.server.level.TicketType
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.BossEvent$BossBarOverlay
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.OwnableEntity
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.IEntityAdditionalSpawnData
 *  net.minecraftforge.network.NetworkHooks
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.BossHealthRules;
import com.groid.cinematics.added.exomech.BossLootEvents;
import com.groid.cinematics.added.exomech.CombatRuntimeRules;
import com.groid.cinematics.added.exomech.DialogueRules;
import com.groid.cinematics.added.exomech.EncounterRules;
import com.groid.cinematics.added.exomech.ExoProjectileEntity;
import com.groid.cinematics.added.exomech.FarViewRules;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.GeometryEffectEntity;
import com.groid.cinematics.added.exomech.MechConfig;
import com.groid.cinematics.added.exomech.MechHealthConfig;
import com.groid.cinematics.added.exomech.MechMotionRules;
import com.groid.cinematics.added.exomech.MechPart;
import com.groid.cinematics.added.exomech.ModelHitboxes;
import com.groid.cinematics.added.exomech.NativeModelBindings;
import com.groid.cinematics.added.exomech.PressureRules;
import com.groid.cinematics.added.exomech.SelectionNetwork;
import com.groid.cinematics.added.exomech.ShowcaseRules;
import com.groid.cinematics.added.exomech.SiegeRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.StormNetwork;
import com.groid.cinematics.added.exomech.ThanatosBeamRules;
import com.groid.cinematics.added.exomech.ThanatosMotionRules;
import com.groid.cinematics.added.exomech.VictoryRewardRules;
import com.groid.cinematics.added.exomech.WrathArmRules;
import com.groid.cinematics.added.exomech.WrathAttack;
import com.groid.cinematics.added.exomech.WrathCombat;
import com.groid.cinematics.added.exomech.WrathGeometry;
import com.groid.cinematics.added.exomech.WrathRules;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Matrix4f;

public final class MechEntity
extends LivingEntity
implements IEntityAdditionalSpawnData {
    private final NonNullList<ItemStack> equipment = NonNullList.withSize((int)6, ItemStack.EMPTY);
    private boolean deathInProgress;
    private AttributeInstance mechMaxHealth;
    private int appliedHealthConfig = -1;
    private final Map<UUID, Double> sweepDistances = new HashMap<UUID, Double>();
    private final Set<UUID> sweepWarned = new HashSet<UUID>();
    private final Map<UUID, Long> escapeCooldowns = new HashMap<UUID, Long>();
    private boolean victoryDialogueSent;
    public static final int READY = 0;
    public static final int COMBO = 1;
    public static final int DISABLED = 2;
    public static final int DYING = 5;
    private static final EntityDataAccessor<Integer> VARIANT = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> STATE = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> PHASE = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> ATTACK = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> MODE = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> HIT = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> MASK = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> INTRO = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> PRELUDE = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> TRANSFORM = MechEntity.dataInt();
    public final Vec3[] visualTrail = new Vec3[28];
    private static final EntityDataAccessor<Float> BAR_A = MechEntity.dataFloat();
    private static final EntityDataAccessor<Float> BAR_B = MechEntity.dataFloat();
    private static final EntityDataAccessor<Float> BAR_C = MechEntity.dataFloat();
    private static final EntityDataAccessor<Float> BANK = MechEntity.dataFloat();
    private static final EntityDataAccessor<Float> PITCH = MechEntity.dataFloat();
    private static final EntityDataAccessor<CompoundTag> PART_POSES = SynchedEntityData.defineId(MechEntity.class, (EntityDataSerializer)EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> WRATH_ATTACK = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> WRATH_TICK = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> WRATH_FORM = MechEntity.dataInt();
    private static final EntityDataAccessor<Integer> DEFEAT_TICK = MechEntity.dataInt();
    private Vec3 defeatStart = Vec3.ZERO;
    private Vec3 defeatCenter = Vec3.ZERO;
    private static final EntityDataAccessor<CompoundTag> ARM_AIMS = SynchedEntityData.defineId(MechEntity.class, (EntityDataSerializer)EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<CompoundTag> WARP = SynchedEntityData.defineId(MechEntity.class, (EntityDataSerializer)EntityDataSerializers.COMPOUND_TAG);
    private int receivedWarp;
    private boolean warpedThisTick;
    private final Vec3[] pendingArmAims = new Vec3[4];
    private boolean aimingArms;
    private final WrathCombat wrath = new WrathCombat(this);
    private final ServerBossEvent bossBar = new ServerBossEvent((Component)Component.translatable((String)"boss.starmech.phase", (Object[])new Object[]{1}), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    public static final int BODY_PART = 101;
    private final MechPart[] parts = new MechPart[102];
    private static final TicketType<UUID> BATTLE_TICKET = TicketType.create("starmech_battle", Comparator.<UUID>naturalOrder(), 80);
    private final Set<ChunkPos> heldChunks = new HashSet<ChunkPos>();
    private final BlockPos[] partnerPositions = new BlockPos[]{BlockPos.ZERO, BlockPos.ZERO, BlockPos.ZERO};
    private final Map<Integer, ExoProjectileEntity> beamChannels = new HashMap<Integer, ExoProjectileEntity>();
    private long lastTicketRefresh = -100L;
    private BlockPos arena = BlockPos.ZERO;
    private UUID leaderId;
    private UUID ownerId;
    private final UUID[] partners = new UUID[3];
    private UUID targetId;
    private final Set<UUID> participants = new HashSet<UUID>();
    private LivingEntity flightTarget;
    @Nullable
    private TargetFilter targetFilter;
    private boolean customTargeting;
    private UUID combatOwnerId;
    private int targetTicks;
    private int metalCooldown;
    private double terrainFloor = Double.NaN;
    private int terrainX = Integer.MIN_VALUE;
    private int terrainZ = Integer.MIN_VALUE;
    private Vec3 flightVelocity = Vec3.ZERO;
    private Vec3 lastFrameMotion = Vec3.ZERO;
    private float lastFrameTurn;
    private float oldBank;
    private float oldPitch;
    private float visualBank;
    private float visualPitch;
    private int saveVersion = 3;
    private final Vec3[] spinePath = new Vec3[512];
    private int spineCursor;
    private final float[] ventPose = new float[102];
    private final float[] oldVentPose = new float[102];
    private int first;
    private int solo = -1;
    private int encounterTimer;
    private int idleTicks;
    private int missingTicks;
    private int grace = 60;
    private int deathTicks;
    private int lastKilled;
    private boolean paid;
    private boolean partsReady;
    private boolean legacy;
    private final ThanatosMotionRules.PoseBuffer dragonPose = new ThanatosMotionRules.PoseBuffer();
    private Vec3 locked = Vec3.ZERO;
    private Vec3 dash = Vec3.ZERO;
    private Vec3 deathrayDirection = Vec3.ZERO;
    private final Vec3[] cannonLocks = new Vec3[]{Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO};
    private final Vec3[] segmentLocks = new Vec3[101];
    private final int[] segmentChargeTicks = new int[101];
    private boolean transformed;
    private float sweepStart;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private float lerpYaw;
    private float formProgress;
    private float oldFormProgress;
    private final Map<UUID, float[]> pendingFeedback = new HashMap<UUID, float[]>();
    private long lastFeedback = -100L;
    private long sharedDamageTick = Long.MIN_VALUE;
    private final Set<DamageSource> sharedTwinHits = Collections.newSetFromMap(new IdentityHashMap());
    private long damageTick = Long.MIN_VALUE;
    private final IdentityHashMap<DamageSource, Set<Integer>> multipartHits = new IdentityHashMap();

    public Iterable<ItemStack> getArmorSlots() {
        return this.equipment.subList(2, 6);
    }

    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return (ItemStack)this.equipment.get(slot.ordinal());
    }

    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        this.equipment.set(slot.ordinal(), stack);
    }

    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    public boolean canBeAffected(MobEffectInstance effect) {
        return true;
    }

    public boolean isInvulnerableTo(DamageSource source) {
        return false;
    }

    public void travel(Vec3 input) {
        if (!this.level().isClientSide && this.isAlive()) {
            Vec3 impulse = this.getDeltaMovement();
            if (this.hasEffect(MobEffects.LEVITATION)) {
                impulse = impulse.add(0.0, 0.05 * (double)(this.getEffect(MobEffects.LEVITATION).getAmplifier() + 1), 0.0);
            }
            if (impulse.lengthSqr() > 1.0E-5) {
                Vec3 next = this.position().add(impulse);
                this.setPos(this.wrathEnabled() ? new Vec3(next.x, Mth.clamp((double)next.y, (double)(this.level().getMinBuildHeight() + 4), (double)(this.level().getMaxBuildHeight() - 12)), next.z) : this.constrain(next));
            }
            this.setDeltaMovement(impulse.scale(0.8));
        }
    }

    protected void tickDeath() {
        this.deathTime = Math.min(Short.MAX_VALUE, this.deathTime + 1);
    }

    public boolean defeated() {
        return this.dead || this.state() == 5;
    }

    public boolean isAlive() {
        return super.isAlive() && !this.defeated();
    }

    public boolean isDeadOrDying() {
        return super.isDeadOrDying() || this.defeated();
    }

    public void setHealth(float value) {
        super.setHealth(this.dead ? 0.0f : value);
    }

    public void die(DamageSource source) {
        if (this.isRemoved() || this.deathInProgress || this.defeated()) {
            return;
        }
        this.deathInProgress = true;
        try {
            super.die(source);
            if (!this.dead) {
                return;
            }
            this.setHealth(0.0f);
            if (!this.level().isClientSide) {
                this.beginDefeat();
            }
        }
        finally {
            this.deathInProgress = false;
        }
    }

    private void beginDefeat() {
        this.clearBeamChannels();
        this.entityData.set(STATE, 5);
        MechEntity l = this.leader();
        if (l != null) {
            l.lastKilled = this.groupIndex();
        }
        if (this.wrathEnabled()) {
            this.entityData.set(DEFEAT_TICK, 0);
            this.defeatStart = this.position();
            this.defeatCenter = this.position();
            this.setDeltaMovement(Vec3.ZERO);
            this.flightVelocity = Vec3.ZERO;
            this.entityData.set(INTRO, 0);
            if (l != null) {
                MechEntity twin;
                l.wrath.reset(l.team());
                twin = this.isTwin() ? l.peer(this.variant() == 1 ? 2 : 0) : null;
                if (twin != null && twin.state() == 5 && twin.defeatTick() < WrathRules.deathBurst(this.variant())) {
                    Vec3 center;
                    this.defeatCenter = center = this.position().lerp(twin.position(), 0.5);
                    twin.defeatCenter = center;
                    twin.defeatStart = twin.position();
                    twin.entityData.set(DEFEAT_TICK, 0);
                }
            }
            this.syncParts();
        } else {
            this.entityData.set(DEFEAT_TICK, WrathRules.deathDuration(this.variant()));
            GeometryEffectEntity.spawn(this.level(), this.position().add(0.0, 1.0, 0.0), 2, 35, 0.0f, 3.0f, this.variant() == 3 ? 1 : this.variant());
        }
        this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 1.8f, 0.6f);
    }

    private void maximum(float value) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue((double)value);
    }

    private void applyHealthConfig() {
        if (this.level().isClientSide || this.saveVersion < 3 || this.legacy) {
            return;
        }
        int configured = MechHealthConfig.maximum(this.variant());
        if (this.appliedHealthConfig == configured) {
            return;
        }
        float previousHealth = this.health();
        float previousMaximum = this.maxHealth();
        this.maximum(configured);
        this.setHealth(this.state() == 5 ? 0.0f : BossHealthRules.preserveHealth(previousHealth, previousMaximum, this.maxHealth()));
        this.appliedHealthConfig = configured;
    }

    public double getAttributeValue(Attribute attribute) {
        if (attribute != Attributes.MAX_HEALTH || this.mechMaxHealth == null) {
            return super.getAttributeValue(attribute);
        }
        AttributeInstance instance = this.mechMaxHealth;
        double base = instance.getBaseValue();
        for (AttributeModifier modifier : instance.getModifiers(AttributeModifier.Operation.ADDITION)) {
            base += modifier.getAmount();
        }
        double value = base;
        for (AttributeModifier modifier : instance.getModifiers(AttributeModifier.Operation.MULTIPLY_BASE)) {
            value += base * modifier.getAmount();
        }
        for (AttributeModifier modifier : instance.getModifiers(AttributeModifier.Operation.MULTIPLY_TOTAL)) {
            value *= 1.0 + modifier.getAmount();
        }
        return Double.isFinite(value) ? Mth.clamp((double)value, (double)1.0, (double)1.0E8) : 1800.0;
    }

    private double movementFactor() {
        return Mth.clamp((double)(this.getAttributeValue(Attributes.MOVEMENT_SPEED) / 0.3), (double)0.0, (double)4.0) * MechConfig.PHASES.movement(this.phase());
    }

    public float outgoingDamage(float value) {
        return value * (float)Math.max(0.0, this.getAttributeValue(Attributes.ATTACK_DAMAGE) / 5.0) * (this.isFinal() ? ((Double)MechConfig.PHASES.finalDamage.get()).floatValue() : 1.0f);
    }

    public int aresNormal() {
        return Math.max(1, (int)Math.round((double)MechConfig.ARES_SWEEP.interval() * (this.isFinal() ? (Double)MechConfig.PHASES.finalInterval.get() : 1.0)));
    }

    public boolean reducedArsenal() {
        return this.phase() == 3;
    }

    public int aresCycle() {
        return this.aresNormal() + (this.berserk() && MechConfig.ARES_SWEEP.on() ? MechConfig.ARES_SWEEP.warning() + MechConfig.ARES_SWEEP.duration() : 0);
    }

    public int aresStage() {
        int t = Math.floorMod(this.attackTick(), this.aresCycle());
        return t < this.aresNormal() ? 0 : (t < this.aresNormal() + MechConfig.ARES_SWEEP.warning() ? 1 : 2);
    }

    public int defeatTick() {
        return (Integer)this.entityData.get(DEFEAT_TICK);
    }

    public boolean defeatPlaying() {
        return this.state() == 5 && this.defeatTick() < WrathRules.deathDuration(this.variant());
    }

    public boolean visibleMech() {
        return this.active() || this.state() == 5 && WrathRules.deathVisible(this.variant(), this.defeatTick());
    }

    public boolean cyclone() {
        return this.variant() == 0 && this.wrathAttack() == WrathAttack.KATANA_CYCLONE_DASHES && MechConfig.ARES_SWEEP.on();
    }

    public Matrix4f cycloneMatrix(float tick) {
        float pivot = (float)(7.0 / (double)this.modelScale());
        return new Matrix4f().translate(0.0f, pivot, 0.0f).rotateX(-0.7853982f).rotateY((float)(-WrathRules.cycloneAngle(tick))).translate(0.0f, -pivot, 0.0f);
    }

    public Vec3 armDirection(int arm) {
        return this.armDirection(arm, 1.0f);
    }

    public Vec3 armDirection(int arm, float partial) {
        if (arm < 0 || arm >= 4) {
            return null;
        }
        CompoundTag tag = (CompoundTag)this.entityData.get(ARM_AIMS);
        String key = "A" + arm;
        if (!this.level().isClientSide && this.pendingArmAims[arm] != null) {
            return this.pendingArmAims[arm];
        }
        if (!tag.contains(key + "X")) {
            return null;
        }
        Vec3 now = MechEntity.readAim(tag, key);
        return this.level().isClientSide && tag.contains(key + "PX") ? WrathArmRules.interpolate(MechEntity.readAim(tag, key + "P"), now, partial) : now;
    }

    private static Vec3 readAim(CompoundTag tag, String key) {
        return new Vec3((double)tag.getFloat(key + "X"), (double)tag.getFloat(key + "Y"), (double)tag.getFloat(key + "Z"));
    }

    private static void putAim(CompoundTag tag, String key, Vec3 d) {
        tag.putFloat(key + "X", (float)d.x);
        tag.putFloat(key + "Y", (float)d.y);
        tag.putFloat(key + "Z", (float)d.z);
    }

    public float armAimWeight(int arm, float partial) {
        CompoundTag tag = (CompoundTag)this.entityData.get(ARM_AIMS);
        String key = "A" + arm;
        float weight = tag.getFloat(key + "W");
        if (!this.level().isClientSide && this.aimingArms) {
            return WrathArmRules.aimWeight(weight, this.pendingArmAims[arm] != null);
        }
        return this.level().isClientSide ? Mth.lerp((float)partial, (float)tag.getFloat(key + "PW"), (float)weight) : weight;
    }

    void wrathAimArm(int arm, Vec3 direction) {
        if (direction.lengthSqr() < 1.0E-6) {
            return;
        }
        this.pendingArmAims[arm] = direction.normalize();
        NativeModelBindings.invalidate(this);
    }

    void wrathAimArmsBegin() {
        this.aimingArms = true;
        Arrays.fill(this.pendingArmAims, null);
        NativeModelBindings.invalidate(this);
    }

    void wrathAimArmsEnd() {
        CompoundTag previous = (CompoundTag)this.entityData.get(ARM_AIMS);
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < 4; ++i) {
            String key = "A" + i;
            Vec3 d = this.pendingArmAims[i];
            float old = previous.getFloat(key + "W");
            float weight = WrathArmRules.aimWeight(old, d != null);
            if (d == null && previous.contains(key + "X")) {
                d = MechEntity.readAim(previous, key);
            }
            if (d == null || weight <= 0.0f && old <= 0.0f) continue;
            MechEntity.putAim(tag, key, d);
            MechEntity.putAim(tag, key + "P", previous.contains(key + "X") ? MechEntity.readAim(previous, key) : d);
            tag.putFloat(key + "W", weight);
            tag.putFloat(key + "PW", old);
        }
        this.aimingArms = false;
        this.entityData.set(ARM_AIMS, tag);
        Arrays.fill(this.pendingArmAims, null);
        NativeModelBindings.invalidate(this);
    }

    public boolean wrathEnabled() {
        return (Boolean)MechConfig.WRATH.enabled.get();
    }

    public WrathAttack wrathAttack() {
        return WrathAttack.byId((Integer)this.entityData.get(WRATH_ATTACK));
    }

    public int wrathTick() {
        return (Integer)this.entityData.get(WRATH_TICK);
    }

    public boolean wrathDangerousSegment(int index) {
        return this.wrathEnabled() && this.variant() == 2 && this.active() && index % 3 == 0 && WrathRules.bodyContact(this.wrathAttack(), this.wrathTick()) && (this.wrathAttack() != WrathAttack.PULSE_CANNON_CAGE || index % 18 < 12);
    }

    WrathCombat wrathController() {
        MechEntity l;
        return ((l = this.leader()) == null ? this : l).wrath;
    }

    void wrathSync(WrathAttack attack, int tick, int mode) {
        this.entityData.set(WRATH_ATTACK, attack.ordinal());
        this.entityData.set(WRATH_TICK, tick);
        this.entityData.set(ATTACK, tick);
        this.entityData.set(MODE, mode);
    }

    void wrathClear() {
        this.clearBeamChannels();
        this.deathrayDirection = Vec3.ZERO;
        this.entityData.set(WRATH_ATTACK, 0);
        this.entityData.set(WRATH_TICK, 0);
        this.aimingArms = false;
        Arrays.fill(this.pendingArmAims, null);
        this.entityData.set(ARM_AIMS, new CompoundTag());
        NativeModelBindings.invalidate(this);
    }

    void wrathClearProjectiles() {
        this.clearEncounterProjectiles();
    }

    void wrathTransform(int remaining, boolean done) {
        this.entityData.set(TRANSFORM, remaining);
        if (done) {
            this.transformed = true;
            this.entityData.set(WRATH_FORM, 1);
        }
    }

    boolean wrathTransformed() {
        return this.transformed;
    }

    Vec3 wrathMuzzle() {
        if (this.variant() == 0) {
            return this.local(0.0, 3.5, -1.0);
        }
        Vec3 p = NativeModelBindings.headMuzzle(this);
        return this.local(p.x, p.y, p.z);
    }

    void wrathFace(Vec3 point) {
        if (this.variant() != 2) {
            this.face(point);
        }
    }

    private void faceFlight() {
        Vec3 heading = ThanatosMotionRules.flightHeading(this.flightVelocity, this.forward());
        this.face(this.position().add(heading));
        if (this.flightVelocity.lengthSqr() > 0.01) {
            this.entityData.set(PITCH, Float.valueOf(MechMotionRules.approachAngle(((Float)this.entityData.get(PITCH)).floatValue(), MechMotionRules.bodyPitch(heading.y, heading.horizontalDistance()), 3.0f)));
        }
    }

    Vec3 wrathHeadAim(Vec3 point) {
        Vec3 muzzle = NativeModelBindings.headMuzzle(this);
        return ThanatosBeamRules.aimFromPivot(point.subtract(this.position().add(0.0, 0.875 * (double)this.modelScale(), 0.0)), this.forward(), (muzzle.y - 0.875) * (double)this.modelScale());
    }

    Vec3 wrathHeading() {
        double pitch = Math.toRadians(((Float)this.entityData.get(PITCH)).floatValue());
        return this.forward().scale(Math.cos(pitch)).add(0.0, Math.sin(pitch), 0.0);
    }

    void wrathWarningAim(Vec3 direction) {
        this.wrathBeamAim(this.variant() == 2 ? ThanatosMotionRules.warningHeading(this.wrathHeading(), direction) : direction);
    }

    void wrathBeamAim(Vec3 direction) {
        this.deathrayDirection = direction;
        if (direction.horizontalDistanceSqr() > 1.0E-6) {
            this.setYRot((float)Math.toDegrees(Math.atan2(-direction.x, direction.z)));
        }
        if (this.variant() != 0) {
            this.entityData.set(PITCH, Float.valueOf(MechMotionRules.bodyPitch(direction.y, direction.horizontalDistance())));
            this.entityData.set(BANK, Float.valueOf(0.0f));
        }
        NativeModelBindings.invalidate(this);
    }

    double wrathSpeed(double requested) {
        return WrathGeometry.dashSpeed(requested, this.movementFactor() * (this.variant() == 2 ? (Double)MechConfig.PRESSURE.dashBoost.get() : 1.2));
    }

    void wrathDash(Vec3 delta) {
        Vec3 next = this.position().add(delta);
        this.setPos(next.x, Mth.clamp((double)next.y, (double)(this.level().getMinBuildHeight() + 4), (double)(this.level().getMaxBuildHeight() - 12)), next.z);
        this.flightVelocity = delta;
    }

    void wrathMove(Vec3 desired, double speed) {
        Vec3 delta = desired.subtract(this.position());
        double length = delta.length();
        double pursuit = this.flightTarget == null ? 1.0 : WrathGeometry.pursuit(this.distanceTo((Entity)this.flightTarget), MechConfig.PRESSURE.maximum());
        double limit = WrathGeometry.dashSpeed(speed, this.movementFactor() * MechConfig.PRESSURE.flight(this.variant()) * pursuit);
        Vec3 velocity = this.variant() == 2 ? ThanatosMotionRules.cruise(this.flightVelocity, delta, limit) : (length < 0.001 ? Vec3.ZERO : delta.scale(Math.min(limit, length) / length));
        Vec3 before = this.position();
        Vec3 next = before.add(velocity);
        this.setPos(next.x, Mth.clamp((double)next.y, (double)(this.level().getMinBuildHeight() + 4), (double)(this.level().getMaxBuildHeight() - 12)), next.z);
        this.flightVelocity = this.position().subtract(before);
        if (this.variant() == 2) {
            this.faceFlight();
        }
    }

    void wrathTeleport(Vec3 point) {
        this.setPos(point.x, Mth.clamp((double)point.y, (double)(this.level().getMinBuildHeight() + 4), (double)(this.level().getMaxBuildHeight() - 12)), point.z);
        this.setOldPosAndRot();
        this.flightVelocity = Vec3.ZERO;
        this.lastFrameMotion = Vec3.ZERO;
        this.lastFrameTurn = 0.0f;
        this.warpedThisTick = true;
        CompoundTag warp = new CompoundTag();
        warp.putInt("Sequence", ((CompoundTag)this.entityData.get(WARP)).getInt("Sequence") + 1);
        warp.putDouble("X", this.getX());
        warp.putDouble("Y", this.getY());
        warp.putDouble("Z", this.getZ());
        this.entityData.set(WARP, warp);
        this.partsReady = false;
        Arrays.fill(this.spinePath, null);
        this.updateParts();
        this.syncParts();
    }

    private void receiveWarp() {
        CompoundTag warp = (CompoundTag)this.entityData.get(WARP);
        int sequence = warp.getInt("Sequence");
        if (sequence == 0 || sequence == this.receivedWarp) {
            return;
        }
        this.receivedWarp = sequence;
        if (this.tickCount == 0 || this.variant() == 2) {
            return;
        }
        this.setPos(warp.getDouble("X"), warp.getDouble("Y"), warp.getDouble("Z"));
        this.setOldPosAndRot();
        this.lerpX = this.getX();
        this.lerpY = this.getY();
        this.lerpZ = this.getZ();
        this.lerpSteps = 0;
        Arrays.fill(this.visualTrail, null);
        Arrays.fill(this.spinePath, null);
        this.partsReady = false;
        NativeModelBindings.invalidate(this);
    }

    private static EntityDataAccessor<Integer> dataInt() {
        return SynchedEntityData.defineId(MechEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    }

    private static EntityDataAccessor<Float> dataFloat() {
        return SynchedEntityData.defineId(MechEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    }

    public UUID encounterId() {
        return this.isLeader() ? this.getUUID() : this.leaderId;
    }

    public ExoProjectileEntity beamChannel(int channel) {
        return this.beamChannels.get(channel);
    }

    public void beamChannel(int channel, ExoProjectileEntity beam) {
        this.beamChannels.put(channel, beam);
    }

    private void clearBeamChannels() {
        for (ExoProjectileEntity beam : this.beamChannels.values()) {
            beam.discard();
        }
        this.beamChannels.clear();
    }

    private MechEntity targetingController() {
        MechEntity controller = this.leader();
        return controller == null ? this : controller;
    }

    public boolean hasCustomTargets() {
        return this.targetingController().customTargeting;
    }

    @Nullable
    public TargetFilter getTargetFilter() {
        return this.targetingController().targetFilter;
    }

    @Nullable
    public UUID getCombatOwnerUUID() {
        MechEntity controller = this.targetingController();
        return controller.combatOwnerId != null ? controller.combatOwnerId : (controller.customTargeting ? controller.ownerId : null);
    }

    public void setTargetFilter(@Nullable TargetFilter filter) {
        if (this.level().isClientSide) {
            throw new IllegalStateException("\u76ee\u6807\u8fc7\u6ee4\u5668\u53ea\u80fd\u5728\u670d\u52a1\u7aef\u8bbe\u7f6e");
        }
        MechEntity controller = this.targetingController();
        if (controller.targetFilter == filter && controller.customTargeting == (filter != null)) {
            return;
        }
        for (MechEntity member : controller.team()) {
            member.targetFilter = filter;
            member.customTargeting = filter != null;
            member.targetId = null;
            member.targetTicks = 0;
            member.flightTarget = null;
            member.entityData.set(ATTACK, 0);
            member.entityData.set(MODE, 0);
            Arrays.fill(member.cannonLocks, Vec3.ZERO);
            Arrays.fill(member.segmentLocks, null);
            Arrays.fill(member.segmentChargeTicks, 0);
            member.deathrayDirection = Vec3.ZERO;
            member.sweepDistances.clear();
            member.sweepWarned.clear();
            member.clearBeamChannels();
        }
        controller.wrath.reset(controller.team());
        controller.clearEncounterProjectiles();
        controller.grace = Math.max(controller.grace, 40);
    }

    public void setCombatOwner(@Nullable UUID owner) {
        if (this.level().isClientSide) {
            throw new IllegalStateException("\u6218\u6597\u5f52\u5c5e\u53ea\u80fd\u5728\u670d\u52a1\u7aef\u8bbe\u7f6e");
        }
        MechEntity controller = this.targetingController();
        for (MechEntity member : controller.team()) {
            member.combatOwnerId = owner;
        }
    }

    private LivingEntity combatOwnerEntity() {
                UUID id = this.getCombatOwnerUUID();
        return id != null && this.level() instanceof ServerLevel server && server.getEntity(id) instanceof LivingEntity living ? living : null;
    }

    public boolean canDamageTarget(LivingEntity candidate) {
        MechEntity mech;
        OwnableEntity owned;
        UUID owner;
        Player player;
        if (candidate == null || candidate == this || candidate.level() != this.level() || candidate.isRemoved() || !candidate.isAlive() || !candidate.isAttackable() || candidate.isSpectator()) {
            return false;
        }
        if (candidate instanceof Player && (player = (Player)candidate).isCreative()) {
            return false;
        }
        if (candidate instanceof MechEntity) {
            MechEntity mech2 = (MechEntity)candidate;
            if (Objects.equals(this.encounterId(), mech2.encounterId())) {
                return false;
            }
        }
        if (this.isAlliedTo((Entity)candidate) || candidate.isAlliedTo((Entity)this)) {
            return false;
        }
        MechEntity controller = this.targetingController();
        if (!controller.customTargeting) {
            return candidate instanceof Player;
        }
        if (controller.targetFilter == null) {
            return false;
        }
        UUID uUID = owner = controller.combatOwnerId != null ? controller.combatOwnerId : controller.ownerId;
        if (owner != null && (owner.equals(candidate.getUUID()) || candidate instanceof OwnableEntity && owner.equals((owned = (OwnableEntity)candidate).getOwnerUUID()) || candidate instanceof MechEntity && (mech = (MechEntity)candidate).hasCustomTargets() && owner.equals(mech.getCombatOwnerUUID()))) {
            return false;
        }
        LivingEntity summoner = this.combatOwnerEntity();
        if (summoner != null && (summoner.isAlliedTo((Entity)candidate) || candidate.isAlliedTo((Entity)summoner))) {
            return false;
        }
        return controller.targetFilter.accept(candidate);
    }

    public float ventProgress(int index, float partial) {
        return Mth.lerp((float)partial, (float)this.oldVentPose[index + 1], (float)this.ventPose[index + 1]);
    }

    public float formProgress(float partial) {
        return Mth.lerp((float)partial, (float)this.oldFormProgress, (float)this.formProgress);
    }

    public MechEntity(EntityType<? extends MechEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
        this.mechMaxHealth = Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH));
        this.setHealth(this.getMaxHealth());
        for (int i = 0; i < this.parts.length; ++i) {
            this.parts[i] = new MechPart(this, i);
        }
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1));
    }

    public void setId(int id) {
        super.setId(id);
        if (this.parts != null) {
            for (int i = 0; i < this.parts.length; ++i) {
                if (this.parts[i] == null) continue;
                this.parts[i].setId(id + i + 1);
            }
        }
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
        this.entityData.define(STATE, 2);
        this.entityData.define(PHASE, 1);
        this.entityData.define(ATTACK, 0);
        this.entityData.define(MODE, 0);
        this.entityData.define(HIT, 0);
        this.entityData.define(MASK, 1);
        this.entityData.define(INTRO, 0);
        this.entityData.define(PRELUDE, 0);
        this.entityData.define(TRANSFORM, 0);
        this.entityData.define(WRATH_ATTACK, 0);
        this.entityData.define(WRATH_TICK, 0);
        this.entityData.define(WRATH_FORM, 0);
        this.entityData.define(DEFEAT_TICK, 0);
        this.entityData.define(BAR_A, Float.valueOf(1.0f));
        this.entityData.define(BAR_B, Float.valueOf(1.0f));
        this.entityData.define(BAR_C, Float.valueOf(1.0f));
        this.entityData.define(BANK, Float.valueOf(0.0f));
        this.entityData.define(PITCH, Float.valueOf(0.0f));
        this.entityData.define(PART_POSES, new CompoundTag());
        this.entityData.define(ARM_AIMS, new CompoundTag());
        this.entityData.define(WARP, new CompoundTag());
    }

    public void initialize(int variant, BlockPos origin, UUID leader, UUID owner, float hp) {
        this.entityData.set(VARIANT, variant);
        this.arena = origin.immutable();
        this.leaderId = leader;
        this.ownerId = owner;
        this.maximum(hp);
        this.setHealth(hp);
        this.refreshDimensions();
    }

    public void setPartners(MechEntity b, MechEntity c, MechEntity d) {
        MechEntity[] peers = new MechEntity[]{b, c, d};
        for (int i = 0; i < 3; ++i) {
            this.partners[i] = peers[i].getUUID();
            this.partnerPositions[i] = peers[i].blockPosition();
        }
    }

    public void maintainBattleChunks() {
        ServerLevel server;
        block11: {
            block10: {
                Level level = this.level();
                if (!(level instanceof ServerLevel)) break block10;
                server = (ServerLevel)level;
                if (this.isLeader()) break block11;
            }
            return;
        }
        long now = this.level().getGameTime();
        if (now - this.lastTicketRefresh < 8L) {
            return;
        }
        this.lastTicketRefresh = now;
        HashSet<ChunkPos> wanted = new HashSet<ChunkPos>();
        for (int i = -1; i < 3; ++i) {
            MechEntity mech;
            MechEntity mechEntity = mech = i < 0 ? this : this.peer(i);
            if (i >= 0 && mech != null) {
                this.partnerPositions[i] = mech.blockPosition();
            }
            BlockPos pos = mech != null ? mech.blockPosition() : this.partnerPositions[i];
            int cx = pos.getX() >> 4;
            int cz = pos.getZ() >> 4;
            for (int x = -1; x <= 1; ++x) {
                for (int z = -1; z <= 1; ++z) {
                    wanted.add(new ChunkPos(cx + x, cz + z));
                }
            }
        }
        for (ChunkPos old : this.heldChunks) {
            if (wanted.contains(old)) continue;
            server.getChunkSource().removeRegionTicket(BATTLE_TICKET, old, 2, this.getUUID(), true);
        }
        for (ChunkPos chunk : wanted) {
            server.getChunkSource().addRegionTicket(BATTLE_TICKET, chunk, 2, this.getUUID(), true);
        }
        this.heldChunks.clear();
        this.heldChunks.addAll(wanted);
    }

    private void releaseBattleChunks() {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            for (ChunkPos chunk : this.heldChunks) {
                server.getChunkSource().removeRegionTicket(BATTLE_TICKET, chunk, 2, this.getUUID(), true);
            }
        }
        this.heldChunks.clear();
    }

    public void chooseFirst(int selected) {
        this.first = Mth.clamp((int)selected, (int)0, (int)2);
        this.announce(1);
        for (MechEntity m : this.team()) {
            m.entityData.set(PRELUDE, 140);
            m.entityData.set(STATE, 2);
            m.entityData.set(MASK, (1 << this.first));
        }
    }

    public int preludeTicks() {
        return (Integer)this.entityData.get(PRELUDE);
    }

    public int transformTicks() {
        return (Integer)this.entityData.get(TRANSFORM);
    }

    public MechConfig.Skill cannonSkill(int index) {
        return switch (index) {
            case 0 -> MechConfig.ARES_LASER;
            case 1 -> MechConfig.ARES_PLASMA;
            case 2 -> MechConfig.ARES_TESLA;
            default -> MechConfig.ARES_NUKE;
        };
    }

    public int cannonWarning(int index) {
        return index < 2 ? this.cannonSkill(index).warning() : MechConfig.ARES_LASER.warning();
    }

    public int cannonInterval(int index) {
        return Math.max(this.cannonWarning(index) + (index == 0 ? this.cannonSkill(index).duration() : 1) + 1, MechConfig.PRESSURE.interval(this.cannonSkill(index).interval(this.phase(), this.berserk())));
    }

    public MechMotionRules.Arm armPose(int index, double tick) {
        return this.wrathEnabled() ? WrathArmRules.pose(this.wrathAttack(), tick, index) : MechMotionRules.arm(tick, index, this.cannonInterval(index), this.cannonWarning(index), this.aresNormal(), this.aresCycle(), this.berserk() && MechConfig.ARES_SWEEP.on(), this.cannonSkill(index).on() && (!this.reducedArsenal() || index < 2));
    }

    public Vec3 cannonLocal(int index, float tick) {
        return NativeModelBindings.muzzle(this, index, tick);
    }

    public Vec3 cannonPosition(int index) {
        Vec3 p = this.cannonLocal(index, this.attackTick());
        return this.local(p.x, p.y, p.z);
    }

    Vec3 cannonAimOrigin(int index) {
        Vec3 p = NativeModelBindings.aimOrigin(this, index, this.attackTick());
        return this.local(p.x, p.y, p.z);
    }

    public boolean isTwin() {
        return MechMotionRules.twin(this.variant());
    }

    public int groupIndex() {
        return MechMotionRules.group(this.variant());
    }

    public float bank(float partial) {
        return this.level().isClientSide ? Mth.lerp((float)partial, (float)this.oldBank, (float)this.visualBank) : ((Float)this.entityData.get(BANK)).floatValue();
    }

    public float bodyPitch(float partial) {
        return this.level().isClientSide ? Mth.lerp((float)partial, (float)this.oldPitch, (float)this.visualPitch) : ((Float)this.entityData.get(PITCH)).floatValue();
    }

    public int variant() {
        return (Integer)this.entityData.get(VARIANT);
    }

    public int state() {
        return (Integer)this.entityData.get(STATE);
    }

    public int phase() {
        return (Integer)this.entityData.get(PHASE);
    }

    public int attackTick() {
        return (Integer)this.entityData.get(ATTACK);
    }

    public int mode() {
        return (Integer)this.entityData.get(MODE);
    }

    public int activeMask() {
        return (Integer)this.entityData.get(MASK);
    }

    public int hitFlash() {
        return (Integer)this.entityData.get(HIT);
    }

    public int introTicks() {
        return (Integer)this.entityData.get(INTRO);
    }

    public float health() {
        return this.getHealth();
    }

    public float maxHealth() {
        return this.getMaxHealth();
    }

    public float ratio() {
        return Mth.clamp((float)(this.health() / this.maxHealth()), (float)0.0f, (float)1.0f);
    }

    public float bar(int i) {
        return ((Float)this.entityData.get(i == 0 ? BAR_A : (i == 1 ? BAR_B : BAR_C))).floatValue();
    }

    public boolean isLeader() {
        return this.variant() == 0;
    }

    public boolean active() {
        return this.isAlive() && this.state() != 2 && this.state() != 5;
    }

    public boolean isFinal() {
        return this.phase() == 7;
    }

    public boolean berserk() {
        return this.phase() == 4 || this.phase() == 6 || this.phase() == 7;
    }

    public boolean secondForm() {
        return this.isTwin() && (this.transformed || (Integer)this.entityData.get(WRATH_FORM) > 0 || (Integer)this.entityData.get(TRANSFORM) > 0 || !this.wrathEnabled() && (this.ratio() <= 0.6f || this.berserk()));
    }

    public float modelScale() {
        return SiegeRules.scale(this.variant());
    }

    public BlockPos arena() {
        return this.arena;
    }

    public UUID owner() {
        return this.ownerId;
    }

    public int partCount() {
        return this.variant() == 2 ? 101 : (this.isTwin() ? 0 : 4);
    }

    public MechPart part(int i) {
        return this.parts[i];
    }

    public boolean isMultipartEntity() {
        return true;
    }

    public MechPart[] getParts() {
        return this.parts;
    }

    public EntityDimensions getDimensions(Pose pose) {
        if (this.entityData == null) {
            return EntityDimensions.scalable((float)3.0f, (float)4.0f);
        }
        float s = this.modelScale();
        return this.variant() == 2 ? EntityDimensions.scalable((float)(2.0f * s), (float)(2.5f * s)) : (this.isTwin() ? EntityDimensions.scalable((float)(2.5f * s), (float)(2.65f * s)) : EntityDimensions.scalable((float)(4.6f * s), (float)(6.75f * s)));
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ARM_AIMS != null && (ARM_AIMS.equals(key) || WRATH_ATTACK.equals(key) || WRATH_TICK.equals(key))) {
            NativeModelBindings.invalidate(this);
        }
        if (WARP != null && WARP.equals(key) && this.level().isClientSide && this.visualTrail != null) {
            this.receiveWarp();
        }
        if (VARIANT.equals(key)) {
            this.refreshDimensions();
            if (this.parts != null) {
                for (MechPart p : this.parts) {
                    if (p == null) continue;
                    p.refreshDimensions();
                }
            }
        }
        if (PART_POSES.equals(key) && this.level().isClientSide && this.dragonPose != null && this.variant() == 2) {
            BlockPos anchor;
            CompoundTag poses = (CompoundTag)this.entityData.get(PART_POSES);
            int[] data = poses.getIntArray("P");
            BlockPos blockPos = anchor = poses.contains("Anchor") ? BlockPos.of((long)poses.getLong("Anchor")) : this.arena;
            if (data.length == 303) {
                Vec3[] body = new Vec3[101];
                for (int i = 0; i < 101; ++i) {
                    body[i] = new Vec3((double)anchor.getX() + (double)data[i * 3] / 256.0, (double)anchor.getY() + (double)data[i * 3 + 1] / 256.0, (double)anchor.getZ() + (double)data[i * 3 + 2] / 256.0);
                }
                Vec3 head = poses.contains("HeadX") ? new Vec3(poses.getDouble("HeadX"), poses.getDouble("HeadY"), poses.getDouble("HeadZ")) : this.position();
                boolean initial = !this.dragonPose.ready();
                this.dragonPose.offer(poses.getLong("Tick"), poses.getInt("Warp"), head, body, poses.getFloat("Yaw"), poses.getFloat("Pitch"), poses.getFloat("Bank"));
                if (initial) {
                    this.applyDragonPose();
                }
            }
        }
    }

    private void syncParts() {
        if (this.variant() != 2) {
            return;
        }
        int[] data = new int[this.partCount() * 3];
        BlockPos anchor = this.blockPosition();
        for (int i = 0; i < this.partCount(); ++i) {
            data[i * 3] = (int)Math.round((this.parts[i].getX() - (double)anchor.getX()) * 256.0);
            data[i * 3 + 1] = (int)Math.round((this.parts[i].getY() - (double)anchor.getY()) * 256.0);
            data[i * 3 + 2] = (int)Math.round((this.parts[i].getZ() - (double)anchor.getZ()) * 256.0);
        }
        CompoundTag tag = new CompoundTag();
        tag.putLong("Anchor", anchor.asLong());
        tag.putIntArray("P", data);
        tag.putLong("Tick", this.level().getGameTime());
        tag.putInt("Warp", ((CompoundTag)this.entityData.get(WARP)).getInt("Sequence"));
        tag.putDouble("HeadX", this.getX());
        tag.putDouble("HeadY", this.getY());
        tag.putDouble("HeadZ", this.getZ());
        tag.putFloat("Yaw", this.getYRot());
        tag.putFloat("Pitch", ((Float)this.entityData.get(PITCH)).floatValue());
        tag.putFloat("Bank", ((Float)this.entityData.get(BANK)).floatValue());
        this.entityData.set(PART_POSES, tag);
    }

    private void applyDragonPose() {
        boolean snap = this.dragonPose.advance();
        this.setPos(this.dragonPose.position(0));
        this.setYRot(this.dragonPose.yaw());
        this.lerpSteps = 0;
        this.visualPitch = this.dragonPose.pitch();
        this.visualBank = this.dragonPose.bank();
        Vec3 previous = this.position();
        for (int i = 0; i < 101; ++i) {
            MechPart part = this.parts[i];
            this.orientSegment(part, this.dragonPose.position(i + 1), previous);
            if (snap) {
                part.setOldPosAndRot();
            }
            previous = part.position();
        }
        if (snap) {
            this.setOldPosAndRot();
            this.oldPitch = this.visualPitch;
            this.oldBank = this.visualBank;
            Arrays.fill(this.visualTrail, null);
        }
    }

    public boolean isPickable() {
        return this.active();
    }

    public boolean isAttackable() {
        return this.active();
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canChangeDimensions() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return FarViewRules.inRange(d);
    }

    public void applyFarViewMetadata(BlockPos origin, float maximum) {
        if (!this.level().isClientSide) {
            return;
        }
        this.arena = origin;
        this.maximum(maximum);
        this.partsReady = true;
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (this.variant() == 2 && this.dragonPose.ready()) {
            return;
        }
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYaw = yaw;
        if (ThanatosMotionRules.hardCorrection(this.distanceToSqr(x, y, z))) {
            this.setPos(x, y, z);
            this.setYRot(yaw);
            this.setOldPosAndRot();
            this.lerpSteps = 0;
        } else {
            this.lerpSteps = Math.max(1, Math.min(3, steps));
        }
    }

    public Vec3 cannonDirection(int arm, float partial) {
        if (this.variant() != 0 || arm < 0 || arm >= 4) {
            return null;
        }
        float tick = this.level().isClientSide ? Math.max(0.0f, (float)(this.attackTick() - 1) + partial) : (float)this.attackTick();
        float yaw = this.level().isClientSide ? Mth.rotLerp((float)partial, (float)this.yRotO, (float)this.getYRot()) : this.getYRot();
        Vec3 local = NativeModelBindings.muzzleDirection(this, arm, tick);
        double[] world = CombatRuntimeRules.local(local.x, local.y, local.z, 1.0, yaw);
        return new Vec3(world[0], world[1], world[2]).normalize();
    }

    public Vec3 visualBeamSource(int channel, float partial) {
        double z;
        double y;
        if (channel >= 100) {
            int index = (channel - 100) / 2;
            return index < this.partCount() ? this.parts[index].getPosition(partial).add(0.0, 0.875 * (double)this.modelScale() * (double)SiegeRules.tailScale(index), 0.0) : null;
        }
        Vec3 q;
        double x = 0.0;
        if (this.variant() == 0 && WrathArmRules.cannon(channel) >= 0) {
            q = this.cannonLocal(WrathArmRules.cannon(channel), Math.max(0.0f, (float)(this.attackTick() - 1) + partial));
            x = q.x;
            y = q.y;
            z = q.z;
        } else if (this.variant() == 0 && channel == 71) {
            y = 3.5;
            z = -1.0;
        } else if (this.isTwin() && (channel == 20 || channel == 21) || this.variant() == 2 && (channel >= 30 && channel <= 36 || channel == 37)) {
            q = this.wrathEnabled() ? NativeModelBindings.headMuzzle(this) : (this.isTwin() ? new Vec3(0.0, 1.375, NativeModelBindings.twinMuzzleZ(this)) : new Vec3(0.0, 0.875, -1.75));
            x = q.x;
            y = q.y;
            z = q.z;
        } else {
            return null;
        }
        double[] tilted = this.tiltLocal(x, y, z, this.bodyPitch(partial), this.bank(partial));
        double[] p = CombatRuntimeRules.local(tilted[0], tilted[1], tilted[2], this.modelScale(), Mth.rotLerp((float)partial, (float)this.yRotO, (float)this.getYRot()));
        return this.getPosition(partial).add(p[0], p[1], p[2]);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private MechEntity leader() {
        MechEntity m;
        if (this.isLeader()) {
            return this;
        }
        Level level = this.level();
        if (!(level instanceof ServerLevel)) return null;
        ServerLevel s = (ServerLevel)level;
        if (this.leaderId == null) return null;
        Entity _ent = s.getEntity(this.leaderId);
        if (!(_ent instanceof MechEntity)) return null;
        MechEntity mechEntity = m = (MechEntity)_ent;
        return mechEntity;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private MechEntity peer(int i) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) return null;
        ServerLevel s = (ServerLevel)level;
        if (this.partners[i] == null) return null;
        Entity _ent = s.getEntity(this.partners[i]);
        if (!(_ent instanceof MechEntity)) return null;
        MechEntity m = (MechEntity)_ent;
        if (m.isRemoved()) return null;
        MechEntity mechEntity = m;
        return mechEntity;
    }

    public List<MechEntity> team() {
        ArrayList<MechEntity> list = new ArrayList<MechEntity>();
        list.add(this);
        for (int i = 0; i < 3; ++i) {
            MechEntity m = this.peer(i);
            if (m == null) continue;
            list.add(m);
        }
        return list;
    }

    public void tick() {
        this.applyHealthConfig();
        super.tick();
        if (this.level().isClientSide) {
            int i;
            for (i = 0; i < this.partCount(); ++i) {
                this.parts[i].setOldPosAndRot();
            }
            this.oldBank = this.visualBank;
            this.oldPitch = this.visualPitch;
            this.visualBank = Mth.lerp((float)0.55f, (float)this.visualBank, (float)((Float)this.entityData.get(BANK)).floatValue());
            this.visualPitch = Mth.lerp((float)0.55f, (float)this.visualPitch, (float)((Float)this.entityData.get(PITCH)).floatValue());
            this.oldFormProgress = this.formProgress;
            this.formProgress = Mth.clamp((float)(this.formProgress + (this.secondForm() ? 0.05f : -0.05f)), (float)0.0f, (float)1.0f);
            if (this.variant() == 2) {
                for (i = -1; i < 101; ++i) {
                    this.oldVentPose[i + 1] = this.ventPose[i + 1];
                    this.ventPose[i + 1] = Mth.lerp((float)0.22f, (float)this.ventPose[i + 1], (float)(this.ventOpen(i) ? 1.0f : 0.0f));
                }
            }
            if (this.lerpSteps > 0) {
                this.setPos(this.getX() + (this.lerpX - this.getX()) / (double)this.lerpSteps, this.getY() + (this.lerpY - this.getY()) / (double)this.lerpSteps, this.getZ() + (this.lerpZ - this.getZ()) / (double)this.lerpSteps);
                this.setYRot(this.getYRot() + Mth.wrapDegrees((float)(this.lerpYaw - this.getYRot())) / (float)this.lerpSteps);
                --this.lerpSteps;
            }
            if (this.variant() == 2 && this.dragonPose.ready()) {
                this.applyDragonPose();
            } else if (this.variant() == 0) {
                this.updateParts();
            }
            if (this.visibleMech() && (this.isTwin() || this.cyclone() || this.variant() == 2)) {
                System.arraycopy(this.visualTrail, 0, this.visualTrail, 1, this.visualTrail.length - 1);
                this.visualTrail[0] = this.position().add(0.0, 1.35 * (double)this.modelScale(), 0.0);
            } else {
                Arrays.fill(this.visualTrail, null);
            }
            this.refreshCombatBounds();
            return;
        }
        this.flushHitFeedback();
        if (this.legacy) {
            this.abort();
            return;
        }
        if (this.health() <= 0.0f && !this.defeated()) {
            this.die(this.damageSources().generic());
        }
        if (this.defeatPlaying()) {
            this.setOldPosAndRot();
            this.clearBeamChannels();
            this.setDeltaMovement(Vec3.ZERO);
            for (int i = 0; i < this.partCount(); ++i) {
                this.parts[i].setOldPosAndRot();
            }
            this.tickDefeat();
        }
        if (this.isLeader()) {
            this.tickEncounter();
        } else if (this.leader() != null) {
            this.missingTicks = 0;
        } else if (++this.missingTicks > 600) {
            this.discard();
        }
    }

    private List<ServerPlayer> players(boolean combatOnly) {
        List<MechEntity> group = this.team();
        return ((ServerLevel)this.level()).getPlayers(p -> {
            boolean eligible;
            if (!p.isAlive() || p.isSpectator() || combatOnly && p.isCreative()) {
                return false;
            }
            boolean bl = eligible = this.participants.contains(p.getUUID()) || p.getUUID().equals(this.ownerId) || p.distanceToSqr(Vec3.atCenterOf((Vec3i)this.arena)) < 25600.0 || group.stream().anyMatch(m -> p.distanceToSqr((Entity)m) < 9216.0);
            if (eligible) {
                this.participants.add(p.getUUID());
            }
            return eligible;
        });
    }

    public List<LivingEntity> targets(boolean combatOnly) {
        if (!(this.level() instanceof ServerLevel)) {
            return List.of();
        }
        MechEntity controller = this.targetingController();
        if (!controller.customTargeting) {
            return new ArrayList<LivingEntity>(controller.players(combatOnly));
        }
        if (controller.targetFilter == null) {
            return List.of();
        }
        LinkedHashMap<UUID, LivingEntity> candidates = new LinkedHashMap<UUID, LivingEntity>();
        ArrayList<Vec3> centers = new ArrayList<Vec3>();
        for (MechEntity member : controller.team()) {
            centers.add(member.position());
        }
        LivingEntity summoner = this.combatOwnerEntity();
        if (summoner != null) {
            centers.add(summoner.position());
        }
        for (Vec3 center : centers) {
            for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(160.0))) {
                if (!(living.distanceToSqr(center) < 25600.0)) continue;
                candidates.putIfAbsent(living.getUUID(), living);
            }
        }
        return candidates.values().stream().filter(this::canDamageTarget).toList();
    }

    private void tickEncounter() {
        EncounterRules.Result result;
        boolean defeated;
        this.migrateLegacyTwins();
        ++this.encounterTimer;
        this.maintainBattleChunks();
        List<ServerPlayer> spectators = this.players(false);
        List<LivingEntity> combatants = this.targets(true);
        List<LivingEntity> candidates = this.hasCustomTargets() ? combatants : (combatants.isEmpty() ? new ArrayList<LivingEntity>(spectators) : combatants);
        List<MechEntity> group = this.team();
        for (MechEntity mech : group) {
            if (!(mech.health() <= 0.0f) || mech.defeated()) continue;
            mech.die(mech.damageSources().generic());
        }
        boolean deathScene = group.stream().anyMatch(MechEntity::defeatPlaying);
        if (deathScene) {
            if (this.wrath.running()) {
                this.wrath.reset(group);
            }
            for (MechEntity mech : group) {
                mech.clearBeamChannels();
                mech.setDeltaMovement(Vec3.ZERO);
            }
            if (group.size() == 4) {
                this.updateBar(group);
            }
            return;
        }
        if (group.stream().anyMatch(m -> m.health() <= 0.0f && !m.defeated())) {
            return;
        }
        boolean bl = defeated = group.size() == 4 && group.stream().allMatch(MechEntity::defeated);
        if (spectators.isEmpty() && candidates.isEmpty() && !defeated) {
            if (this.idleTicks++ == 0) {
                for (MechEntity mech : this.team()) {
                    mech.clearBeamChannels();
                }
            }
            if (this.idleTicks >= 600) {
                this.abort();
            }
            return;
        }
        if (this.idleTicks > 0) {
            this.grace = Math.max(this.grace, 40);
        }
        this.idleTicks = 0;
        for (MechEntity mech : group) {
            mech.applyHealthConfig();
        }
        if (group.size() != 4) {
            if (this.missingTicks++ == 0) {
                for (MechEntity mech : group) {
                    mech.clearBeamChannels();
                }
                this.clearEncounterProjectiles();
            }
            if (this.missingTicks == 20) {
                for (ServerPlayer player : spectators) {
                }
            }
            if (this.missingTicks > 600) {
                for (ServerPlayer player : spectators) {
                }
                this.abort();
            }
            return;
        }
        if (this.missingTicks > 0) {
            this.grace = Math.max(this.grace, 40);
        }
        this.missingTicks = 0;
        if (this.preludeTicks() > 0) {
            int remaining = this.preludeTicks() - 1;
            for (MechEntity m2 : group) {
                m2.entityData.set(PRELUDE, remaining);
            }
            if (remaining == 0) {
                this.applyPhase(new EncounterRules.Result(1, 1 << this.first, -1));
            }
            return;
        }
        if (this.phase() == 8) {
            if (++this.deathTicks >= 50) {
                this.abort();
            }
            return;
        }
        if (this.wrathEnabled() && ((Boolean)MechConfig.WRATH.sharedTwins.get()).booleanValue()) {
            MechEntity a = group.get(1);
            MechEntity b = group.get(3);
            if (a.isAlive() && b.isAlive()) {
                float shared = WrathRules.sharedRatio(a.health(), a.maxHealth(), b.health(), b.maxHealth());
                a.setHealth(shared * a.maxHealth());
                b.setHealth(shared * b.maxHealth());
            }
        }
        float[] hp = new float[]{group.get(0).ratio(), MechMotionRules.twinsRatio(group.get(1).health(), group.get(1).maxHealth(), group.get(3).health(), group.get(3).maxHealth()), group.get(2).ratio()};
        EncounterRules.Result result2 = result = this.wrathEnabled() ? EncounterRules.advanceWrath(this.phase(), this.first, this.solo, hp) : EncounterRules.advance(this.phase(), this.first, this.solo, hp);
        if (result.phase() != this.phase() || result.activeMask() != this.activeMask()) {
            this.applyPhase(result);
        } else {
            this.solo = result.solo();
        }
        this.updateBar(group);
        if (this.grace > 0) {
            --this.grace;
        }
        if (this.wrathEnabled()) {
            this.wrath.prepare(group, candidates, this.grace > 0);
        } else if (this.wrath.running()) {
            this.wrath.reset(group);
        }
        for (MechEntity m3 : group) {
            LivingEntity target;
            for (int i = 0; i < m3.partCount(); ++i) {
                m3.parts[i].setOldPosAndRot();
            }
            if (m3.metalCooldown > 0) {
                --m3.metalCooldown;
            }
            m3.setOldPosAndRot();
            if (m3.introTicks() > 0) {
                m3.entityData.set(INTRO, (m3.introTicks() - 1));
            }
            if (m3.hitFlash() > 0) {
                m3.entityData.set(HIT, (m3.hitFlash() - 1));
            }
            if (!m3.active()) {
                m3.flightTarget = null;
                LivingEntity anchor = (this.hasCustomTargets() ? candidates : new ArrayList<ServerPlayer>(spectators)).stream().min(Comparator.comparingDouble(arg_0 -> ((MechEntity)m3).distanceToSqr(arg_0))).orElse(null);
                if (anchor != null && m3.distanceToSqr((Entity)anchor) > 4096.0) {
                    m3.setPos(anchor.position().add(0.0, 24.0, 0.0));
                    m3.partsReady = false;
                }
                m3.updateParts();
                continue;
            }
            LivingEntity livingEntity = target = this.wrathEnabled() ? this.wrath.target() : m3.selectTarget(candidates);
            if (target == null) {
                m3.flightTarget = null;
                m3.clearBeamChannels();
                m3.entityData.set(ATTACK, 0);
                m3.entityData.set(MODE, 0);
                Arrays.fill(m3.cannonLocks, Vec3.ZERO);
                Arrays.fill(m3.segmentLocks, null);
                Arrays.fill(m3.segmentChargeTicks, 0);
                m3.updateParts();
                m3.refreshCombatBounds();
                continue;
            }
            m3.flightTarget = target;
            if (!this.wrathEnabled() && this.grace == 0 && m3.variant() == 0 && m3.berserk() && MechConfig.ARES_SWEEP.on() && m3.aresStage() > 0) {
                m3.checkSweepEscape();
            }
            if (!this.wrathEnabled()) {
                m3.setPos(m3.constrain(m3.position()));
            }
            Vec3 before = m3.position();
            float oldYaw = m3.getYRot();
            m3.warpedThisTick = false;
            m3.updateAttitude(m3.lastFrameMotion, m3.lastFrameTurn);
            double redeployDistance = Math.max(160.0, MechConfig.PRESSURE.maximum() + 48.0);
            if (m3.distanceToSqr((Entity)target) > redeployDistance * redeployDistance) {
                for (MechEntity mechEntity : group) {
                    mechEntity.clearBeamChannels();
                    mechEntity.entityData.set(ATTACK, 0);
                    mechEntity.entityData.set(MODE, 0);
                    Arrays.fill(mechEntity.cannonLocks, Vec3.ZERO);
                    Arrays.fill(mechEntity.segmentLocks, null);
                    Arrays.fill(mechEntity.segmentChargeTicks, 0);
                }
                this.clearEncounterProjectiles();
                if (this.wrathEnabled()) {
                    this.wrath.reset(group);
                }
                m3.wrathTeleport(m3.constrain(target.position().add(MechConfig.PRESSURE.maximum() - 6.0, MechConfig.PRESSURE.altitude(), 0.0)));
                this.grace = Math.max(this.grace, 40);
            }
            if (this.grace == 0) {
                if (this.wrathEnabled()) {
                    this.wrath.tickMember(m3);
                } else {
                    m3.combat(target);
                }
            } else {
                if (this.wrathEnabled() && m3.variant() == 2) {
                    Vec3 away = m3.position().subtract(target.position());
                    away = new Vec3(away.x, 0.0, away.z);
                    if (away.lengthSqr() < 0.001) {
                        away = m3.forward();
                    }
                    double d = Mth.clamp((double)away.length(), (double)MechConfig.PRESSURE.minimum(), (double)(MechConfig.PRESSURE.maximum() - 3.0));
                    m3.wrathMove(target.position().add(away.normalize().scale(d)).add(0.0, MechConfig.PRESSURE.altitude(), 0.0), (Double)MechConfig.boss((int)2).flightSpeed.get());
                } else {
                    m3.flyAround(m3.position(), target, MechConfig.PRESSURE.minimum(), (Double)MechConfig.boss((int)m3.variant()).flightSpeed.get());
                }
                m3.face(target.position());
            }
            m3.lastFrameMotion = m3.warpedThisTick ? Vec3.ZERO : m3.position().subtract(before);
            m3.lastFrameTurn = m3.warpedThisTick ? 0.0f : Mth.wrapDegrees((float)(m3.getYRot() - oldYaw));
            m3.oldFormProgress = m3.formProgress;
            m3.formProgress = Mth.clamp((float)(m3.formProgress + (m3.secondForm() ? 0.05f : -0.05f)), (float)0.0f, (float)1.0f);
            if (m3.variant() == 2) {
                for (int i = -1; i < 101; ++i) {
                    m3.oldVentPose[i + 1] = m3.ventPose[i + 1];
                    m3.ventPose[i + 1] = Mth.lerp((float)0.22f, (float)m3.ventPose[i + 1], (float)(m3.ventOpen(i) ? 1.0f : 0.0f));
                }
            }
            m3.updateParts();
            m3.refreshCombatBounds();
            if (this.grace == 0 && m3.variant() == 2) {
                if (this.wrathEnabled()) {
                    this.wrath.tickSegments(m3);
                } else if (m3.attackTick() > 0) {
                    m3.segmentVolley(target, m3.attackTick() - 1);
                }
            }
            if (this.level().getGameTime() % 2L == 0L || m3.warpedThisTick) {
                m3.syncParts();
            }
            if (this.grace != 0) continue;
            for (LivingEntity livingEntity2 : combatants) {
                m3.contact(livingEntity2);
            }
        }
        if (this.wrathEnabled() && this.grace == 0) {
            this.wrath.finishTick();
        }
        boolean moved = false;
        for (MechEntity mech : group) {
            if (this.heldChunks.contains(new ChunkPos(mech.blockPosition()))) continue;
            moved = true;
            break;
        }
        if (moved) {
            this.lastTicketRefresh = -100L;
            this.maintainBattleChunks();
        }
    }

    private void tickDefeat() {
        int t = this.defeatTick();
        int burst = WrathRules.deathBurst(this.variant());
        if (this.variant() == 2) {
            if (!this.partsReady) {
                this.updateParts();
                this.syncParts();
            }
            int from = WrathRules.destroyedSegments(t);
            int to = WrathRules.destroyedSegments(t + 1);
            for (int i = from; i < to; ++i) {
                Vec3 at = this.parts[i].position().add(0.0, 0.875 * (double)this.modelScale() * (double)SiegeRules.tailScale(i), 0.0);
                if (i % 3 == 0 || i == 100) {
                    GeometryEffectEntity.spawn(this.level(), at, 9, 24, 0.0f, 2.7f, 5);
                }
                if (i % 18 != 0) continue;
                this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 1.1f, 0.65f);
            }
        } else if (this.isTwin() && t < burst) {
            Vec3 destination;
            double sign = this.variant() == 1 ? 1.0 : -1.0;
            double angle = (double)t * 0.065 + sign * Math.PI * 0.5;
            Vec3 orbit = this.defeatCenter.add(Math.cos(angle) * 16.0, Math.sin((double)t * 0.035) * 5.0 + 3.0, Math.sin(angle) * 16.0);
            if (t < 32) {
                destination = this.defeatStart.lerp(orbit, (double)t / 32.0);
            } else if (t < 112) {
                destination = orbit;
            } else if (t < 140) {
                double release = 7.28 + sign * Math.PI * 0.5;
                Vec3 from = this.defeatCenter.add(Math.cos(release) * 16.0, Math.sin(3.9200000000000004) * 5.0 + 3.0, Math.sin(release) * 16.0);
                destination = from.lerp(this.defeatCenter.add(sign * 27.2, 5.0, 0.0), (double)(t - 112) / 28.0);
            } else {
                destination = this.defeatCenter.add(sign * 27.2 * (1.0 - (double)(t - 140) / 19.0), 5.0, 0.0);
            }
            Vec3 before = this.position();
            this.setPos(destination);
            this.face(t < 140 ? destination.add(destination.subtract(before)) : this.defeatCenter.add(0.0, 5.0, 0.0));
            this.updateAttitude(this.position().subtract(before), Mth.wrapDegrees((float)(this.getYRot() - this.yRotO)));
            this.updateParts();
        }
        if (t == burst) {
            MechEntity other;
            Vec3 center = this.variant() == 0 ? this.position().add(0.0, 7.0, 0.0) : (this.isTwin() ? this.defeatCenter.add(0.0, 5.0 + 1.375 * (double)this.modelScale(), 0.0) : this.position().add(0.0, 3.0, 0.0));
            MechEntity l = this.leader();
            other = l == null || !this.isTwin() ? null : l.peer(this.variant() == 1 ? 2 : 0);
            if (!this.isTwin() || this.variant() == 1 || other == null || other.state() != 5 || Math.abs(other.defeatTick() - t) > 2) {
                GeometryEffectEntity.spawn(this.level(), center, 10, 40, 0.0f, this.variant() == 0 ? 14.0f : 12.0f, this.variant() == 2 ? 5 : (this.variant() == 0 ? 5 : 2));
                this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 3.0f, 0.45f);
            }
        }
        this.entityData.set(DEFEAT_TICK, (t + 1));
    }

    private void migrateLegacyTwins() {
        if (this.saveVersion >= 3 || this.partners[2] != null) {
            return;
        }
        MechEntity artemis = this.peer(0);
        MechEntity dragon = this.peer(1);
        if (artemis == null || dragon == null) {
            return;
        }
        MechEntity apollo = (MechEntity)((EntityType)GeneratedMod.MECH.get()).create(this.level());
        if (apollo == null) {
            return;
        }
        apollo.initialize(3, this.arena, this.getUUID(), this.ownerId, artemis.maxHealth() * 0.5f);
        apollo.setHealth(artemis.health() * 0.5f);
        apollo.entityData.set(STATE, artemis.state());
        apollo.entityData.set(PHASE, this.phase());
        apollo.entityData.set(MASK, this.activeMask());
        apollo.entityData.set(PRELUDE, this.preludeTicks());
        apollo.moveTo(artemis.getX() + 18.0, artemis.getY(), artemis.getZ() + 12.0, artemis.getYRot(), 0.0f);
        if (!this.level().addFreshEntity((Entity)apollo)) {
            return;
        }
        float oldHealth = artemis.health();
        artemis.maximum(artemis.maxHealth() * 0.5f);
        artemis.setHealth(oldHealth * 0.5f);
        artemis.entityData.set(ATTACK, 0);
        artemis.entityData.set(MODE, 0);
        artemis.clearBeamChannels();
        artemis.saveVersion = 3;
        dragon.saveVersion = 3;
        this.partners[2] = apollo.getUUID();
        this.partnerPositions[2] = apollo.blockPosition();
        this.saveVersion = 3;
        this.grace = Math.max(this.grace, 60);
    }

    private LivingEntity selectTarget(List<LivingEntity> candidates) {
        MechEntity l;
        candidates = candidates.stream().filter(p -> p.isAlive() && !p.isRemoved() && p.level() == this.level() && !p.isSpectator() && (!this.hasCustomTargets() || this.canDamageTarget((LivingEntity)p))).toList();
        if (this.targetTicks-- > 0 && this.targetId != null) {
            for (LivingEntity p2 : candidates) {
                if (!p2.getUUID().equals(this.targetId)) continue;
                return p2;
            }
        }
        MechEntity other = (l = this.leader()) == null || !this.isTwin() ? null : l.peer(this.variant() == 1 ? 2 : 0);
        LivingEntity target = candidates.stream().min(Comparator.comparingDouble(p -> this.distanceToSqr((Entity)p) + (double)(other != null && p.getUUID().equals(other.targetId) ? 625 : 0))).orElse(null);
        this.targetId = target == null ? null : target.getUUID();
        this.targetTicks = 45 + this.variant() * 11;
        return target;
    }

    private void updateAttitude(Vec3 movement, float yawStep) {
        if (this.variant() == 0) {
            return;
        }
        float pitch = MechMotionRules.bodyPitch(movement.y, movement.horizontalDistance());
        float roll = MechMotionRules.bank(yawStep, movement.length());
        if (movement.lengthSqr() < 0.005) {
            pitch = 0.0f;
        }
        if (this.variant() == 2 && this.mode() == 3 && this.deathrayDirection.lengthSqr() > 0.5) {
            pitch = MechMotionRules.bodyPitch(this.deathrayDirection.y, this.deathrayDirection.horizontalDistance());
        }
        this.entityData.set(PITCH, Float.valueOf(Mth.lerp((float)0.18f, (float)((Float)this.entityData.get(PITCH)).floatValue(), (float)pitch)));
        this.entityData.set(BANK, Float.valueOf(Mth.lerp((float)0.18f, (float)((Float)this.entityData.get(BANK)).floatValue(), (float)roll)));
    }

    private void announce(int event) {
        for (ServerPlayer player : this.players(false)) {
            SelectionNetwork.dialogue(player, this.getUUID(), event);
        }
    }

    private void applyPhase(EncounterRules.Result result) {
        boolean changed;
        this.wrath.reset(this.team());
        boolean bl = changed = result.phase() != this.phase();
        if (changed && result.phase() >= 2 && result.phase() <= 8) {
            this.announce(result.phase());
            if (result.phase() == 8) {
                this.victoryDialogueSent = true;
            }
        }
        this.solo = result.solo();
        this.grace = this.wrathEnabled() ? WrathRules.phaseGrace(result.phase()) : (result.phase() == 1 ? 90 : 60);
        for (MechEntity m : this.team()) {
            LivingEntity anchor;
            boolean continuing = this.wrathEnabled() && m.active() && result.phase() != 1;
            m.clearBeamChannels();
            m.entityData.set(PHASE, result.phase());
            m.entityData.set(MASK, result.activeMask());
            boolean enabled = (result.activeMask() & 1 << m.groupIndex()) != 0;
            m.entityData.set(STATE, (m.defeated() ? 5 : (enabled ? 0 : 2)));
            m.entityData.set(ATTACK, 0);
            m.entityData.set(MODE, 0);
            m.entityData.set(INTRO, (enabled ? (result.phase() == 1 ? 70 : (this.wrathEnabled() ? 0 : 60)) : 0));
            Arrays.fill(m.segmentLocks, null);
            Arrays.fill(m.segmentChargeTicks, 0);
            Arrays.fill(m.cannonLocks, Vec3.ZERO);
            m.sweepDistances.clear();
            m.sweepWarned.clear();
            m.targetTicks = 0;
            if (!continuing) {
                m.flightVelocity = Vec3.ZERO;
                m.lastFrameMotion = Vec3.ZERO;
                m.lastFrameTurn = 0.0f;
                m.entityData.set(BANK, Float.valueOf(0.0f));
                m.entityData.set(PITCH, Float.valueOf(0.0f));
            }
            if (!enabled || continuing) continue;
            m.flightTarget = anchor = m.selectTarget(this.targets(false));
            Vec3 center = anchor == null ? Vec3.atCenterOf((Vec3i)this.arena) : anchor.position();
            double angle = (double)m.variant() * Math.PI / 2.0 + 0.4;
            m.wrathTeleport(m.constrain(center.add(Math.cos(angle) * m.orbitRadius(), MechConfig.PRESSURE.altitude(), Math.sin(angle) * m.orbitRadius())));
        }
        this.bossBar.setName((Component)Component.translatable((String)"boss.starmech.phase", (Object[])new Object[]{result.phase()}));
        this.bossBar.setColor(result.phase() == 7 ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.YELLOW);
        this.clearEncounterProjectiles();
        this.sound((SoundEvent)GeneratedMod.ASSEMBLY.get(), 1.3f, 1.0f);
    }

    private void updateBar(List<MechEntity> group) {
        this.entityData.set(BAR_A, Float.valueOf(group.get(0).ratio()));
        this.entityData.set(BAR_B, Float.valueOf(MechMotionRules.twinsRatio(group.get(1).health(), group.get(1).maxHealth(), group.get(3).health(), group.get(3).maxHealth())));
        this.entityData.set(BAR_C, Float.valueOf(group.get(2).ratio()));
        this.bossBar.setProgress((this.bar(0) + this.bar(1) + this.bar(2)) / 3.0f);
        if (this.encounterTimer % 10 == 0) {
            List<ServerPlayer> list = this.players(false);
            for (ServerPlayer old : new ArrayList<ServerPlayer>(this.bossBar.getPlayers())) {
                if (list.contains(old)) continue;
                this.bossBar.removePlayer(old);
            }
            for (ServerPlayer p : list) {
                this.bossBar.addPlayer(p);
            }
        }
    }

    public Vec3 barrageTarget() {
        return this.flightTarget == null ? this.position().add(this.forward().scale(30.0)) : this.flightTarget.getEyePosition();
    }

    private void clearEncounterProjectiles() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel server = (ServerLevel)level;
        ArrayList<Entity> stale = new ArrayList<Entity>();
        for (Entity entity : server.getAllEntities()) {
            if (!(entity instanceof ExoProjectileEntity)) continue;
            ExoProjectileEntity shot = (ExoProjectileEntity)entity;
            if (!this.getUUID().equals(shot.encounter())) continue;
            stale.add(entity);
        }
        stale.forEach(Entity::discard);
    }

    public Vec3 forward() {
        double r = (double)this.getYRot() * Math.PI / 180.0;
        return new Vec3(-Math.sin(r), 0.0, Math.cos(r));
    }

    private double[] tiltLocal(double x, double y, double z, float pitch, float bank) {
        if (this.variant() == 0) {
            return new double[]{x, y, z};
        }
        double pivot = this.isTwin() ? 1.375 : 0.875;
        double[] p = MechMotionRules.rotate(x, y - pivot, z, pitch, 0.0, bank);
        p[1] = p[1] + pivot;
        return p;
    }

    private Vec3 local(double x, double y, double z) {
        double[] q = this.tiltLocal(x, y, z, ((Float)this.entityData.get(PITCH)).floatValue(), ((Float)this.entityData.get(BANK)).floatValue());
        double[] p = CombatRuntimeRules.local(q[0], q[1], q[2], this.modelScale(), this.getYRot());
        return this.position().add(p[0], p[1], p[2]);
    }

    private void face(Vec3 target) {
        Vec3 d = target.subtract(this.position());
        if (d.horizontalDistanceSqr() < 0.001) {
            return;
        }
        float desired = (float)(Mth.atan2((double)(-d.x), (double)d.z) * 180.0 / Math.PI);
        this.setYRot(MechMotionRules.approachAngle(this.getYRot(), desired, this.variant() == 0 ? 3.0f : (this.isTwin() ? 6.0f : 7.0f)));
    }

    private Vec3 constrain(Vec3 desired) {
        if (this.flightTarget != null && this.flightTarget.isAlive()) {
            Vec3 center = this.flightTarget.position();
            Vec3 offset = desired.subtract(center);
            double d = offset.horizontalDistance();
            double min = MechConfig.PRESSURE.minimum();
            double max = MechConfig.PRESSURE.maximum();
            double radius = PressureRules.boundedRadius(d, this.position().subtract(center).horizontalDistance(), min, max);
            if (d < 0.001) {
                offset = this.forward();
                d = 1.0;
            }
            desired = new Vec3(center.x + offset.x * radius / d, Math.max(desired.y, center.y + MechConfig.PRESSURE.clearance()), center.z + offset.z * radius / d);
        }
        int x = Mth.floor((double)desired.x);
        int z = Mth.floor((double)desired.z);
        if (x != this.terrainX || z != this.terrainZ || this.encounterTimer % 10 == 0 || !Double.isFinite(this.terrainFloor)) {
            this.terrainX = x;
            this.terrainZ = z;
            this.terrainFloor = this.level().isLoaded(BlockPos.containing((Position)desired)) ? (double)this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + MechConfig.PRESSURE.clearance() : desired.y;
        }
        return new Vec3(desired.x, Mth.clamp((double)Math.max(desired.y, this.terrainFloor), (double)(this.level().getMinBuildHeight() + 8), (double)(this.level().getMaxBuildHeight() - 16)), desired.z);
    }

    private void fly(Vec3 desired, double speed) {
        if (this.flightTarget != null) {
            this.flyAround(desired, this.flightTarget, MechConfig.PRESSURE.minimum(), speed);
            return;
        }
        Vec3 delta = this.constrain(desired).subtract(this.position());
        double distance = delta.length();
        Vec3 wanted = distance < 0.001 ? Vec3.ZERO : delta.scale(Math.min(speed *= this.movementFactor() * MechConfig.PRESSURE.flight(this.variant()), distance * 0.12) / distance);
        this.flightVelocity = this.flightVelocity.lerp(wanted, this.variant() == 0 ? 0.075 : 0.14);
        this.setPos(this.constrain(this.position().add(this.flightVelocity)));
    }

    private void flyAround(Vec3 desired, LivingEntity player, double minimum, double speed) {
        Vec3 delta;
        double length;
        Vec3 wanted;
        minimum = Math.max(MechConfig.PRESSURE.minimum(), Math.min(minimum, MechConfig.PRESSURE.maximum() - 8.0));
        speed *= this.movementFactor() * MechConfig.PRESSURE.flight(this.variant());
        Vec3 away = this.position().subtract(player.position());
        away = new Vec3(away.x, 0.0, away.z);
        double distance = away.length();
        if (distance > MechConfig.PRESSURE.maximum()) {
            speed *= ((Double)MechConfig.PRESSURE.pursuitBoost.get()).doubleValue();
            desired = player.position().add(away.normalize().scale(MechConfig.PRESSURE.maximum() - 10.0)).add(0.0, MechConfig.PRESSURE.altitude(), 0.0);
        }
        Vec3 vec3 = wanted = (length = (delta = this.constrain(this.keepRange(desired, player, minimum)).subtract(this.position())).length()) < 0.001 ? Vec3.ZERO : delta.scale(Math.min(speed, length * 0.12) / length);
        if (distance < minimum + 5.0 && distance > 0.001) {
            Vec3 radial = away.scale(1.0 / distance);
            double inward = wanted.dot(radial);
            if (inward < 0.0) {
                wanted = wanted.subtract(radial.scale(inward));
            }
            if ((wanted = wanted.add(radial.scale(speed * MechMotionRules.clamp((minimum + 3.0 - distance) / 6.0, 0.0, 1.0)))).lengthSqr() > speed * speed) {
                wanted = wanted.normalize().scale(speed);
            }
        }
        this.flightVelocity = this.flightVelocity.lerp(wanted, distance < minimum || distance > MechConfig.PRESSURE.maximum() ? 0.3 : (this.variant() == 0 ? 0.12 : (this.variant() == 2 ? 0.23 : 0.18)));
        this.setPos(this.constrain(this.position().add(this.flightVelocity)));
    }

    private Vec3 keepRange(Vec3 desired, LivingEntity player, double minimum) {
        Vec3 from = desired.subtract(player.position());
        double d = from.horizontalDistance();
        double radius = Mth.clamp((double)d, (double)minimum, (double)(MechConfig.PRESSURE.maximum() - 3.0));
        if (d < 0.01) {
            from = this.position().subtract(player.position());
            d = from.horizontalDistance();
        }
        if (d < 0.01) {
            return player.position().add(minimum, MechConfig.PRESSURE.altitude(), 0.0);
        }
        return new Vec3(player.getX() + from.x * radius / d, Math.max(desired.y, player.getY() + MechConfig.PRESSURE.clearance()), player.getZ() + from.z * radius / d);
    }

    private void dive(Entity body, Vec3 velocity) {
        if (this.flightTarget != null) {
            Vec3 away = body.position().subtract(this.flightTarget.position());
            away = new Vec3(away.x, 0.0, away.z);
            double d = away.length();
            if (d < MechConfig.PRESSURE.minimum() + 6.0 && d > 0.001) {
                Vec3 radial = away.scale(1.0 / d);
                double inward = velocity.dot(radial);
                if (inward < 0.0) {
                    velocity = velocity.subtract(radial.scale(inward));
                }
                Vec3 tangent = new Vec3(-radial.z, 0.0, radial.x).scale(this.variant() == 3 ? -1.0 : 1.0);
                velocity = velocity.add(tangent.scale(this.dash.length() * 0.65)).normalize().scale(this.dash.length() * this.movementFactor());
            }
        }
        body.setPos(this.constrain(body.position().add(velocity)));
    }

    private void combat(LivingEntity p) {
        int t = this.attackTick();
        if (this.position().subtract(p.position()).horizontalDistance() > MechConfig.PRESSURE.maximum() + 2.0) {
            this.clearBeamChannels();
            Arrays.fill(this.cannonLocks, Vec3.ZERO);
            Arrays.fill(this.segmentLocks, null);
            Arrays.fill(this.segmentChargeTicks, 0);
            this.flyAround(p.position().add(0.0, MechConfig.PRESSURE.altitude(), 0.0), p, MechConfig.PRESSURE.minimum(), (Double)MechConfig.boss((int)this.variant()).flightSpeed.get());
            this.face(p.getEyePosition());
            this.entityData.set(ATTACK, 0);
            this.entityData.set(MODE, 0);
            return;
        }
        if (this.variant() == 0) {
            this.ares(p, t);
        } else if (this.isTwin()) {
            this.twins(p, t);
        } else {
            this.thanatos(p, t);
        }
        this.entityData.set(ATTACK, (this.attackTick() + 1));
    }

    private void shoot(Vec3 start, Vec3 target, int kind, float damage, double speed) {
        ExoProjectileEntity.shoot((Entity)this, start, target.subtract(start).normalize().scale(speed), kind, damage);
        if (this.attackTick() % 4 == 0) {
            this.sound((SoundEvent)GeneratedMod.HYDRAULIC.get(), 0.45f, kind == 3 ? 0.65f : 1.4f);
        }
    }

    private double orbitRadius() {
        return MechConfig.PRESSURE.orbit((Double)MechConfig.boss((int)this.variant()).orbitRadius.get());
    }

    private double motionClock(int tick) {
        return (double)tick * MechConfig.PHASES.movement(this.phase());
    }

    private Vec3 elevated(Vec3 point, LivingEntity player) {
        return new Vec3(point.x, Math.max(point.y, player.getY() + MechConfig.PRESSURE.altitude()), point.z);
    }

    private void fan(Vec3 start, Vec3 target, int count, double spacing, int kind, float damage, double speed) {
        Vec3 aim = target.subtract(start).normalize();
        Vec3 side = aim.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        if (side.lengthSqr() < 0.001) {
            side = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 up = side.cross(aim).normalize();
        for (int i = 0; i < count; ++i) {
            double[] offset = PressureRules.fan(i, count, spacing);
            this.shoot(start, target.add(side.scale(offset[0])).add(up.scale(offset[1])), kind, damage, speed);
        }
    }

    private void beam(int channel, Vec3 start, Vec3 end, int tint, float damage, float width, boolean warning) {
        ExoProjectileEntity.beam(this, channel, start, end, tint, damage, width, warning);
    }

    private void checkSweepEscape() {
        long now = this.level().getGameTime();
        for (ServerPlayer player : this.players(false)) {
            if (this.hasCustomTargets() && !this.canDamageTarget((LivingEntity)player)) continue;
            double distance = Double.POSITIVE_INFINITY;
            for (int cannon = 0; cannon < 4; ++cannon) {
                distance = Math.min(distance, player.getEyePosition().distanceTo(this.cannonPosition(cannon)));
            }
            UUID id = player.getUUID();
            Double before = this.sweepDistances.put(id, distance);
            if (this.aresStage() != 2 || before == null || !DialogueRules.escaped(before, distance, MechConfig.ARES_SWEEP.range()) || this.sweepWarned.contains(id) || now < this.escapeCooldowns.getOrDefault(id, 0L)) continue;
            SelectionNetwork.dialogue(player, this.getUUID(), 9);
            this.sweepWarned.add(id);
            this.escapeCooldowns.put(id, now + 200L);
        }
    }

    private void ares(LivingEntity p, int t) {
        MechConfig.Skill sweep = MechConfig.ARES_SWEEP;
        MechConfig.Skill strike = MechConfig.ARES_STRIKE;
        int cycle = Math.floorMod(t, this.aresCycle());
        int stage = this.aresStage();
        double radius = this.orbitRadius();
        double speed = (Double)MechConfig.ARES.flightSpeed.get();
        double motion = this.motionClock(t);
        this.entityData.set(MODE, (stage == 0 ? 0 : 1));
        if (stage == 0) {
            Vec3 orbit = new Vec3(Math.sin(motion * 0.018) * radius, MechConfig.PRESSURE.altitude() + Math.sin(motion * 0.025) * 2.0, Math.cos(motion * 0.018) * radius);
            this.flyAround(p.position().add(orbit), p, radius - 7.0, speed);
            this.face(p.position());
            if (!this.reducedArsenal() && strike.on() && Math.floorMod(t, strike.interval(this.phase(), this.berserk())) == strike.interval(this.phase(), this.berserk()) * 3 / 4) {
                int count = MechConfig.PRESSURE.shots(strike.count(), 12);
                Vec3 side = this.forward().cross(new Vec3(0.0, 1.0, 0.0)).scale((double)(strike.range() * 3.0f));
                for (int i = 0; i < count; ++i) {
                    ExoProjectileEntity.strike(this, p.position().add(side.scale((double)i - (double)(count - 1) / 2.0)));
                }
            }
            this.cannonVolley(p, t, false);
        } else {
            boolean warning;
            if (cycle == this.aresNormal()) {
                this.locked = this.keepRange(this.position(), p, radius - 5.0);
                this.sweepStart = this.getYRot();
                this.clearBeamChannels();
                this.sweepDistances.clear();
                this.sweepWarned.clear();
                this.checkSweepEscape();
                this.sound((SoundEvent)GeneratedMod.GEARS.get(), 2.0f, 0.55f);
            }
            this.flyAround(this.elevated(this.locked, p), p, radius - 7.0, speed);
            this.face(p.getEyePosition());
            int s = cycle - this.aresNormal();
            boolean bl = warning = stage == 1;
            if (s == sweep.warning()) {
                this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 2.2f, 0.6f);
                StormNetwork.attack((Entity)this, 2);
            }
            double elapsed = warning ? 0.0 : (double)(s - sweep.warning());
            double angular = sweep.speed() * (Double)MechConfig.PRESSURE.sweepSpeed.get();
            int rays = MechConfig.PRESSURE.shots(sweep.count() + (this.isFinal() ? 2 : 0), 16);
            for (int i = 0; i < rays; ++i) {
                Vec3 start = this.cannonPosition(i % 4);
                double base = Math.toDegrees(Math.atan2(p.getEyeY() - start.y, Math.max(18.0, this.position().subtract(p.position()).horizontalDistance())));
                double pitch = PressureRules.sweepPitch(i, rays, elapsed, angular, base, (Double)MechConfig.PRESSURE.sweepTilt.get());
                double[] direction = PressureRules.direction((double)this.sweepStart + elapsed * angular + (double)i * 360.0 / (double)rays, pitch);
                Vec3 dir = new Vec3(direction[0], direction[1], direction[2]);
                this.beam(10 + i, start, start.add(dir.scale((double)sweep.range())), 4, sweep.damage(), sweep.width(), warning);
            }
            if (!warning) {
                this.cannonVolley(p, t, true);
            }
        }
    }

    private void cannonVolley(LivingEntity p, int t, boolean sweep) {
        for (int i = 0; i < 4; ++i) {
            int tint;
            MechConfig.Skill skill = this.cannonSkill(i);
            if (!skill.on() || sweep && i == 3 || this.reducedArsenal() && i >= 2) continue;
            int warning = this.cannonWarning(i);
            int interval = this.cannonInterval(i);
            int localTick = Math.floorMod(t - i * 16, interval);
            Vec3 start = this.cannonPosition(i);
            if (localTick == 0 || this.cannonLocks[i].equals(Vec3.ZERO)) {
                this.cannonLocks[i] = p.getEyePosition();
            }
            tint = i == 0 ? 4 : i == 2 ? 2 : 1;
            if (localTick < warning) {
                if (i == 0 && !sweep) {
                    this.beam(0, start, start.add(this.cannonLocks[i].subtract(start).normalize().scale((double)skill.range())), 4, 0.0f, 0.04f, true);
                }
                if (localTick == 0) {
                    GeometryEffectEntity.spawn(this.level(), start, 3, Math.min(100, warning), this.getYRot(), 1.5f, tint);
                }
            }
            if (i == 0 && localTick >= warning && localTick < warning + skill.duration() && !sweep) {
                this.beam(0, start, start.add(this.cannonLocks[i].subtract(start).normalize().scale((double)skill.range())), 4, skill.damage(), skill.width(), false);
            }
            if (localTick != warning) continue;
            if (i == 0 && sweep) {
                this.fan(start, p.getEyePosition(), MechConfig.PRESSURE.shots(3, 12), 1.7, 0, skill.damage(), skill.speed());
            }
            if (i > 0) {
                ExoProjectileEntity.aimed(this, start, p, i == 1 ? 5 : i, skill.damage(), skill.speed());
            }
            GeometryEffectEntity.spawn(this.level(), start, 1, 14, this.getYRot(), 1.3f, tint);
            this.sound((SoundEvent)GeneratedMod.HYDRAULIC.get(), 0.7f, 0.75f + (float)i * 0.15f);
        }
    }

    private void twins(LivingEntity p, int t) {
        boolean apollo;
        boolean bl = apollo = this.variant() == 3;
        if (this.secondForm() && !this.transformed) {
            this.transformed = true;
            this.entityData.set(TRANSFORM, 40);
            this.entityData.set(ATTACK, 0);
            t = 0;
            this.clearBeamChannels();
            this.sound((SoundEvent)GeneratedMod.ASSEMBLY.get(), 1.6f, apollo ? 0.8f : 0.65f);
            GeometryEffectEntity.spawn(this.level(), this.position().add(0.0, 2.0, 0.0), 4, 40, 0.0f, 4.0f, apollo ? 1 : 0);
        }
        if (this.transformTicks() > 0) {
            this.entityData.set(TRANSFORM, (this.transformTicks() - 1));
            this.entityData.set(MODE, 3);
            this.face(p.position());
            return;
        }
        MechConfig.Boss config = MechConfig.boss(this.variant());
        MechConfig.Skill dive = apollo ? MechConfig.APOLLO_DASH : MechConfig.ARTEMIS_DASH;
        MechConfig.Skill thermal = MechConfig.ARTEMIS_SWEEP;
        boolean phase2 = this.secondForm();
        boolean sweeping = !this.reducedArsenal() && !apollo && phase2 && thermal.on();
        int cruise = Math.max(20, (int)Math.round((double)(sweeping ? thermal.interval() : ((Integer)config.cruiseTicks.get()).intValue()) * (this.isFinal() ? (Double)MechConfig.PHASES.finalInterval.get() : 1.0)));
        int dashPeriod = Math.max(dive.interval(this.phase(), this.berserk()), 12 + dive.warning() + dive.duration() + 8);
        int special = this.reducedArsenal() ? 0 : (sweeping ? thermal.warning() + thermal.duration() : (dive.on() ? dashPeriod * dive.count() : 0));
        int cycle = Math.floorMod(t, cruise + special);
        double radius = this.orbitRadius();
        double speed = (Double)config.flightSpeed.get();
        double motion = this.motionClock(t);
        if (cycle < cruise) {
            Vec3 separation;
            MechEntity other;
            this.entityData.set(MODE, 0);
            double angle = motion * (apollo ? -0.025 : 0.022) + (apollo ? Math.PI : 0.35);
            Vec3 goal = p.position().add(Math.cos(angle) * radius, MechConfig.PRESSURE.altitude() + Math.sin(motion * 0.031 + (double)(apollo ? 2 : 0)) * 3.0, Math.sin(angle) * radius);
            MechEntity l = this.leader();
            other = l == null ? null : l.peer(apollo ? 0 : 2);
            if (other != null && other.active() && this.distanceToSqr((Entity)other) < 196.0 && (separation = this.position().subtract(other.position())).lengthSqr() > 0.001) {
                goal = goal.add(separation.normalize().scale(10.0));
            }
            this.flyAround(goal, p, radius - 5.0, speed);
            this.face(p.getEyePosition());
            MechConfig.Skill shot = apollo ? MechConfig.APOLLO_PLASMA : MechConfig.ARTEMIS_LASER;
            Vec3 start = this.local(0.0, 1.375, NativeModelBindings.twinMuzzleZ(this));
            if (shot.on() && cycle % MechConfig.PRESSURE.interval(shot.interval(this.phase(), this.berserk())) == 0) {
                if (apollo) {
                    ExoProjectileEntity.aimed(this, start, p, 6, shot.damage(), shot.speed());
                } else {
                    Vec3 predicted = p.getEyePosition().add(p.getDeltaMovement().scale(7.0));
                    this.fan(start, predicted, MechConfig.PRESSURE.shots(shot.count(), 24), shot.range(), 0, shot.damage(), shot.speed());
                }
            }
            MechConfig.Skill rocket = MechConfig.APOLLO_ROCKET;
            if (!this.reducedArsenal() && apollo && phase2 && rocket.on() && cycle % MechConfig.PRESSURE.interval(rocket.interval(this.phase(), this.berserk())) == 0) {
                ExoProjectileEntity.aimed(this, start, p, 7, rocket.damage(), rocket.speed());
            }
        } else if (sweeping) {
            int s = cycle - cruise;
            this.entityData.set(MODE, 2);
            this.flyAround(this.elevated(this.position(), p), p, radius - 5.0, speed);
            if (s == 0) {
                this.locked = p.getEyePosition();
                Vec3 d = this.locked.subtract(this.position());
                this.sweepStart = (float)Math.toDegrees(Math.atan2(-d.x, d.z)) - 60.0f;
                this.flightVelocity = Vec3.ZERO;
            }
            float angle = this.sweepStart + (float)((double)Math.max(0, s - thermal.warning()) * thermal.speed());
            this.setYRot(MechMotionRules.approachAngle(this.getYRot(), angle, 6.0f));
            Vec3 start = this.local(0.0, 1.375, NativeModelBindings.twinMuzzleZ(this));
            double a = Math.toRadians(this.getYRot());
            Vec3 dir = new Vec3(-Math.sin(a), Mth.clamp((double)((this.locked.y - start.y) / 30.0), (double)-0.45, (double)0.45), Math.cos(a)).normalize();
            this.beam(20, start, start.add(dir.scale((double)thermal.range())), 0, thermal.damage(), thermal.width(), s < thermal.warning());
            if (s == thermal.warning()) {
                StormNetwork.attack((Entity)this, 1);
            }
        } else {
            this.entityData.set(MODE, 1);
            int s = (cycle - cruise) % dashPeriod;
            int fire = 12 + dive.warning();
            int end = fire + dive.duration();
            if (s < 12) {
                double a = motion * (apollo ? -0.014 : 0.014) + (apollo ? 2.4 : 0.2);
                this.flyAround(p.position().add(Math.cos(a) * radius, 5.0, Math.sin(a) * radius), p, radius - 5.0, speed);
                this.face(p.position());
            }
            if (s == 12) {
                this.locked = this.elevated(p.position().add(p.getDeltaMovement().scale(6.0)), p);
                this.dash = this.locked.subtract(this.position()).normalize().scale(dive.speed() * (phase2 ? 1.12 : 1.0));
                this.flightVelocity = Vec3.ZERO;
            }
            if (s >= 12 && s < fire) {
                this.face(this.position().add(this.dash));
                Vec3 start = this.local(0.0, 1.375, NativeModelBindings.twinMuzzleZ(this));
                this.beam(apollo ? 21 : 20, start, this.locked.add(this.dash.normalize().scale(13.0)), apollo ? 1 : 0, 0.0f, 0.04f, true);
            }
            if (s == fire) {
                if (apollo) {
                    StormNetwork.attack((Entity)this, 0);
                }
                this.sound((SoundEvent)GeneratedMod.HYDRAULIC.get(), 1.5f, apollo ? 0.9f : 1.2f);
                MechConfig.Skill ring = MechConfig.APOLLO_RING;
                if (apollo && phase2 && ring.on() && (cycle - cruise) / dashPeriod % ring.interval() == 0) {
                    ExoProjectileEntity.radial(this, this.local(0.0, 1.375, NativeModelBindings.twinMuzzleZ(this)), MechConfig.PRESSURE.shots(ring.count() + (this.berserk() ? 2 : 0), 24), 1, ring.speed(), ring.damage());
                }
            }
            if (s >= fire && s < end) {
                MechConfig.Skill shot;
                this.dive((Entity)this, this.dash.scale(this.movementFactor()));
                this.face(this.position().add(this.dash));
                this.flightVelocity = this.dash.scale(0.65);
                MechConfig.Skill skill = shot = apollo ? MechConfig.APOLLO_PLASMA : MechConfig.ARTEMIS_LASER;
                if (shot.on() && (s - fire) % MechConfig.PRESSURE.interval(shot.interval(this.phase(), this.berserk())) == 0) {
                    Vec3 start = this.local(0.0, 1.375, NativeModelBindings.twinMuzzleZ(this));
                    if (apollo) {
                        ExoProjectileEntity.aimed(this, start, p, 6, shot.damage(), shot.speed());
                    } else {
                        this.fan(start, p.getEyePosition(), MechConfig.PRESSURE.shots(shot.count(), 24), shot.range(), 0, shot.damage(), shot.speed());
                    }
                }
            }
            if (s >= end) {
                Vec3 away = new Vec3(this.getX() - p.getX(), 0.0, this.getZ() - p.getZ());
                if (away.lengthSqr() < 1.0) {
                    away = this.forward();
                }
                this.fly(p.position().add(away.normalize().scale(MechConfig.PRESSURE.orbit(dive.range()))).add(0.0, MechConfig.PRESSURE.altitude(), 0.0), speed);
                this.face(p.position());
            }
        }
    }

    private void thanatos(LivingEntity p, int t) {
        int mode;
        MechConfig.Skill deathray;
        int deathrayStage;
        int beamStage;
        int segmentStage;
        MechConfig.Skill dive = MechConfig.DRAGON_DASH;
        MechConfig.Skill segment = MechConfig.DRAGON_SEGMENT;
        MechConfig.Skill beam = MechConfig.DRAGON_BEAM;
        double motion = this.motionClock(t);
        if (this.reducedArsenal()) {
            this.entityData.set(MODE, 1);
            double radius = this.orbitRadius();
            double angle = motion * 0.036;
            this.flyAround(p.position().add(Math.cos(angle) * radius, MechConfig.PRESSURE.altitude() + 4.0, Math.sin(angle) * radius), p, radius - 6.0, (Double)MechConfig.THANATOS.flightSpeed.get());
            this.face(this.position().add(this.flightVelocity.scale(10.0)));
            return;
        }
        int runPeriod = Math.max(dive.interval(this.phase(), this.berserk()), dive.warning() + dive.duration() + 1);
        int cruise = Math.max(20, (int)Math.round((double)((Integer)MechConfig.THANATOS.cruiseTicks.get()).intValue() * (this.isFinal() ? (Double)MechConfig.PHASES.finalInterval.get() : 1.0)));
        int dashStage = (cruise + runPeriod - 1) / runPeriod * runPeriod;
        int cycle = Math.floorMod(t, dashStage + (segmentStage = Math.max(cruise, segment.warning() + segment.duration())) + (beamStage = this.berserk() && beam.on() ? Math.max(beam.interval(), 40 + beam.warning() + beam.duration()) : 0) + (deathrayStage = (deathray = MechConfig.DRAGON_DEATHRAY).on() ? Math.max(deathray.interval(this.phase(), this.berserk()), 40 + deathray.warning() + deathray.duration() + 30) : 0));
        mode = cycle < dashStage ? 0 : (cycle < dashStage + segmentStage ? 1 : cycle < dashStage + segmentStage + beamStage ? 2 : 3);
        if (mode != this.mode()) {
            Arrays.fill(this.segmentLocks, null);
            Arrays.fill(this.segmentChargeTicks, 0);
        }
        this.entityData.set(MODE, mode);
        double radius = this.orbitRadius();
        double speed = (Double)MechConfig.THANATOS.flightSpeed.get();
        if (mode == 0) {
            int run;
            int n2 = run = cycle < dashStage ? cycle % runPeriod : (cycle - dashStage - segmentStage) % runPeriod;
            if (!dive.on()) {
                this.flyAround(p.position().add(Math.sin(motion * 0.036) * radius, MechConfig.PRESSURE.altitude() + 3.0, Math.cos(motion * 0.036) * radius), p, radius - 6.0, speed);
                this.face(p.position());
                return;
            }
            if (run < dive.warning()) {
                this.flyAround(p.position().add(Math.sin(motion * 0.036) * radius, MechConfig.PRESSURE.altitude() + 3.0, Math.cos(motion * 0.036) * radius), p, radius - 6.0, speed);
                this.face(p.position());
                if (run == 0) {
                    this.locked = this.elevated(p.position().add(p.getDeltaMovement().scale(10.0)), p);
                }
                Vec3 start = this.local(0.0, 0.875, -1.75);
                this.beam(30, start, this.locked.add(0.0, 1.0, 0.0), 4, 0.0f, 0.04f, true);
            }
            if (run == dive.warning()) {
                this.dash = this.locked.subtract(this.position()).normalize().scale(dive.speed() * (Double)MechConfig.PRESSURE.dashBoost.get() * (this.berserk() ? 1.1875 : 1.0));
                if (MechConfig.DRAGON_WAVE.on() && cycle / runPeriod % MechConfig.DRAGON_WAVE.interval() == 0) {
                    ExoProjectileEntity.wave(this, new Vec3(this.locked.x, p.getY(), this.locked.z));
                }
                this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 2.4f, 0.55f);
            }
            if (run >= dive.warning() && run < dive.warning() + dive.duration()) {
                this.dive((Entity)this, this.dash.scale(this.movementFactor()));
                this.face(this.position().add(this.dash));
                this.flightVelocity = this.dash.scale(0.7);
            }
            if (run >= dive.warning() + dive.duration()) {
                double recovery = MechConfig.PRESSURE.orbit(dive.range());
                this.fly(p.position().add(Math.sin(motion * 0.023) * recovery, MechConfig.PRESSURE.altitude(), Math.cos(motion * 0.023) * recovery), speed);
                this.face(this.position().add(this.flightVelocity.scale(10.0)));
            }
        } else if (mode == 1) {
            double angle = motion * 0.043;
            this.flyAround(p.position().add(Math.cos(angle) * radius, MechConfig.PRESSURE.altitude() + 4.0 + Math.sin(angle * 1.5) * 4.0, Math.sin(angle) * radius), p, radius - 6.0, speed);
            this.face(this.position().add(this.flightVelocity.scale(10.0)));
        } else if (mode == 3) {
            this.annihilationLaser(p, cycle - dashStage - segmentStage - beamStage, radius, speed);
        } else {
            int s = cycle - dashStage - segmentStage;
            if (s < 40) {
                this.fly(p.position().add(0.0, 5.0, -radius), speed);
                this.face(p.position());
                this.locked = p.getEyePosition();
            }
            if (s == 40) {
                this.sound((SoundEvent)GeneratedMod.GEARS.get(), 2.0f, 0.5f);
            }
            if (s >= 40 && s < 40 + beam.warning() + beam.duration()) {
                boolean warning;
                this.flyAround(this.elevated(this.position(), p), p, radius - 6.0, speed);
                Vec3 start = this.local(0.0, 0.875, -1.75);
                boolean bl = warning = s < 40 + beam.warning();
                if (s == 40 + beam.warning()) {
                    this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 2.4f, 0.5f);
                    StormNetwork.attack((Entity)this, 4);
                }
                if (!warning) {
                    this.locked = this.locked.lerp(p.getEyePosition(), beam.speed() * (p.distanceToSqr((Entity)this) < 100.0 ? 0.25 : 1.0));
                }
                Vec3 direction = this.locked.subtract(start).normalize();
                Vec3 end = start.add(direction.scale((double)beam.range()));
                this.beam(31, start, end, 4, beam.damage(), beam.width(), warning);
                if (warning) {
                    double spread = (1.0 - (double)(s - 40) / (double)beam.warning()) * 6.0;
                    Vec3 side = direction.cross(new Vec3(0.0, 1.0, 0.0)).normalize().scale(spread);
                    Vec3 vertical = side.lengthSqr() < 1.0E-4 ? new Vec3(0.0, spread, 0.0) : direction.cross(side).normalize().scale(spread * 0.7);
                    this.beam(32, start, end.add(side), 2, 0.0f, 0.04f, true);
                    this.beam(33, start, end.subtract(side), 2, 0.0f, 0.04f, true);
                    this.beam(34, start, end.add(vertical), 2, 0.0f, 0.04f, true);
                    this.beam(35, start, end.subtract(vertical), 2, 0.0f, 0.04f, true);
                }
            }
        }
    }

    private void annihilationLaser(LivingEntity p, int tick, double radius, double speed) {
        MechConfig.Skill skill = MechConfig.DRAGON_DEATHRAY;
        int fire = 40 + skill.warning();
        int end = fire + skill.duration();
        if (tick < 40) {
            this.flyAround(p.position().add(0.0, MechConfig.PRESSURE.altitude() + 6.0, -radius), p, radius - 6.0, speed);
            this.face(p.getEyePosition());
            this.deathrayDirection = p.getEyePosition().subtract(this.local(0.0, 0.875, -1.75)).normalize();
            return;
        }
        if (tick >= end) {
            this.deathrayDirection = Vec3.ZERO;
            this.flyAround(p.position().add(Math.cos((double)tick * 0.025) * radius, MechConfig.PRESSURE.altitude() + 6.0, Math.sin((double)tick * 0.025) * radius), p, radius - 6.0, speed);
            this.face(p.position());
            return;
        }
        Vec3 away = this.position().subtract(p.position());
        double angle = Math.atan2(away.z, away.x) + 0.035;
        Vec3 hover = p.position().add(Math.cos(angle) * radius, MechConfig.PRESSURE.altitude() + 3.0 + Math.sin((double)tick * 0.09) * 1.6, Math.sin(angle) * radius);
        this.flyAround(hover, p, radius - 6.0, speed * 0.55);
        boolean warning = tick < fire;
        Vec3 velocity = p.getDeltaMovement();
        if (velocity.lengthSqr() > 1.0) {
            velocity = velocity.normalize();
        }
        Vec3 target = p.getEyePosition().add(velocity.scale(warning ? 0.0 : 3.0));
        Vec3 start = this.local(0.0, 0.875, -1.75);
        Vec3 desired = target.subtract(start);
        double limit = warning ? 0.1 : StormCombatRules.trackingRadians(skill.speed());
        double[] turned = StormCombatRules.steer(this.deathrayDirection.x, this.deathrayDirection.y, this.deathrayDirection.z, desired.x, desired.y, desired.z, limit);
        this.deathrayDirection = new Vec3(turned[0], turned[1], turned[2]);
        this.face(this.position().add(this.deathrayDirection.scale(30.0)));
        start = this.local(0.0, 0.875, -1.75);
        Vec3 direction = this.deathrayDirection;
        this.beam(36, start, start.add(direction.scale((double)(skill.range() * 1.5f))), 5, skill.damage(), skill.width() * 1.5f, warning);
        if (tick == 40) {
            this.sound((SoundEvent)GeneratedMod.GEARS.get(), 4.0f, 0.5f);
        }
        if (tick == fire) {
            this.sound((SoundEvent)GeneratedMod.IMPACT.get(), 5.0f, 0.5f);
            GeometryEffectEntity.spawn(this.level(), start, 7, 26, this.getYRot(), 9.0f, 5);
            StormNetwork.attack((Entity)this, 4);
        }
        if (!warning && (tick - fire) % 22 == 0) {
            this.sound((SoundEvent)GeneratedMod.HYDRAULIC.get(), 3.0f, 0.55f);
        }
    }

    private void segmentVolley(LivingEntity p, int tick) {
        MechConfig.Skill skill = MechConfig.DRAGON_SEGMENT;
        if (!skill.on() || this.mode() == 3) {
            return;
        }
        int interval = this.segmentInterval();
        int spacing = this.segmentSpacing();
        for (int index = 0; index < 101; index += spacing) {
            int charge;
            Vec3 start = this.parts[index].position().add(0.0, 0.875 * (double)this.modelScale() * (double)SiegeRules.tailScale(index), 0.0);
            if (Math.floorMod(tick - index * 3, interval) == 0) {
                this.segmentLocks[index] = p.getEyePosition().add(p.getDeltaMovement().scale(5.0));
                this.segmentChargeTicks[index] = 0;
            }
            if (this.segmentLocks[index] == null) continue;
            charge = this.segmentChargeTicks[index]++;
            if (charge >= skill.warning() + skill.duration()) {
                this.segmentLocks[index] = null;
                continue;
            }
            Vec3 aim = this.segmentLocks[index];
            Vec3 direction = aim.subtract(start).normalize();
            Vec3 side = direction.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
            Vec3 up = side.cross(direction).normalize();
            double roll = (double)index * 0.63 + (double)tick * 0.015;
            Vec3 spread = side.scale(Math.cos(roll) * (double)skill.range()).add(up.scale(Math.sin(roll) * (double)skill.range()));
            this.beam(100 + index * 2, start, aim.add(spread), 2, skill.damage(), skill.width(), charge < skill.warning());
            this.beam(101 + index * 2, start, aim.subtract(spread), 2, skill.damage(), skill.width(), charge < skill.warning());
        }
    }

    private int segmentInterval() {
        MechConfig.Skill skill = MechConfig.DRAGON_SEGMENT;
        return Math.max(MechConfig.PRESSURE.interval(skill.interval(this.phase(), this.berserk())), skill.warning() + skill.duration() + 4);
    }

    private int segmentSpacing() {
        return Math.max(3, (int)Math.round((double)(MechConfig.DRAGON_SEGMENT.count() * (this.reducedArsenal() ? 2 : 1)) / (Double)MechConfig.PRESSURE.density.get()));
    }

    public boolean ventOpen(int index) {
        if (this.wrathEnabled()) {
            return this.variant() == 2 && this.active() && WrathRules.segmentOpen(this.wrathAttack(), this.wrathTick(), index);
        }
        MechConfig.Skill segment = MechConfig.DRAGON_SEGMENT;
        return this.variant() == 2 && this.active() && (this.mode() == 2 || this.mode() == 3 || index >= 0 && segment.on() && index % this.segmentSpacing() == 0 && Math.floorMod(this.attackTick() - index * 3, this.segmentInterval()) < segment.warning() + segment.duration() + 12);
    }

    private void orientSegment(MechPart part, Vec3 next, Vec3 previous) {
        Vec3 d = previous.subtract(next);
        part.setPos(next);
        if (d.horizontalDistanceSqr() > 1.0E-5) {
            part.setYRot((float)Math.toDegrees(Math.atan2(-d.x, d.z)));
        }
        part.setXRot(MechMotionRules.bodyPitch(d.y, d.horizontalDistance()));
    }

    private void updateParts() {
        int i;
        boolean initial;
        if (this.parts == null || this.isTwin()) {
            return;
        }
        boolean bl = initial = !this.partsReady;
        if (this.variant() == 0) {
            for (i = 0; i < 4; ++i) {
                double[] point = MechMotionRules.armPoint(i, ShowcaseRules.cannonX(i), ShowcaseRules.cannonY(i) - 0.35, -0.65, this.armPose(i, Math.max(0, this.attackTick() - 1)));
                this.parts[i].setPos(this.local(point[0], point[1], point[2]));
            }
        } else {
            if (this.spinePath[this.spineCursor] == null || initial) {
                this.spineCursor = 0;
                Vec3 back = this.forward().scale(-1.0);
                Vec3 side = back.cross(new Vec3(0.0, 1.0, 0.0));
                for (int i2 = 0; i2 < this.spinePath.length; ++i2) {
                    double radius = 90.0;
                    double angle = (double)i2 / radius;
                    this.spinePath[Math.floorMod((int)(-i2), (int)this.spinePath.length)] = this.position().add(back.scale(Math.sin(angle) * radius)).add(side.scale((1.0 - Math.cos(angle)) * radius));
                }
            }
            Vec3 head = this.position();
            Vec3 sample = this.spinePath[this.spineCursor];
            double distance = head.distanceTo(sample);
            for (int n = 0; n < 8 && distance >= 1.0; ++n) {
                sample = sample.add(head.subtract(sample).scale(1.0 / distance));
                this.spineCursor = (this.spineCursor + 1) % this.spinePath.length;
                this.spinePath[this.spineCursor] = sample;
                distance = head.distanceTo(sample);
            }
            double pitch = Math.toRadians(((Float)this.entityData.get(PITCH)).floatValue());
            Vec3 neckForward = this.forward().scale(Math.cos(pitch)).add(0.0, Math.sin(pitch), 0.0);
            Vec3 previous = head;
            double along = 0.0;
            for (int i3 = 0; i3 < 101; ++i3) {
                Vec3 next;
                if ((along += SiegeRules.segmentSpacing(i3)) <= distance && distance > 1.0E-4) {
                    next = head.lerp(sample, along / distance);
                } else {
                    double path = Math.max(0.0, along - distance);
                    int index = (int)path;
                    double f = path - (double)index;
                    Vec3 a = this.spinePath[Math.floorMod(this.spineCursor - index, this.spinePath.length)];
                    Vec3 b = this.spinePath[Math.floorMod(this.spineCursor - index - 1, this.spinePath.length)];
                    next = a.lerp(b, f);
                }
                next = ThanatosMotionRules.neckPoint(previous, next, neckForward, i3);
                neckForward = previous.subtract(next).normalize();
                this.orientSegment(this.parts[i3], next, previous);
                previous = next;
            }
        }
        if (initial) {
            for (i = 0; i < this.partCount(); ++i) {
                this.parts[i].refreshDimensions();
                this.parts[i].setOldPosAndRot();
            }
        }
        this.partsReady = true;
    }

    private void refreshCombatBounds() {
        AABB body = ModelHitboxes.bounds(this, -1);
        this.setBoundingBox(body);
        this.parts[101].setOldPosAndRot();
        this.parts[101].setPos(this.position());
        this.parts[101].setBoundingBox(body);
        for (int i = 0; i < this.partCount(); ++i) {
            this.parts[i].setBoundingBox(ModelHitboxes.bounds(this, i));
        }
    }

    private void contact(LivingEntity p) {
        MechConfig.Skill dashSkill;
        MechConfig.Skill skill;
        if (this.wrathEnabled()) {
            this.wrathController().contact(this, p);
            return;
        }
        if (this.variant() == 0 || this.transformTicks() > 0 || !this.canDamageTarget(p)) {
            return;
        }
        skill = this.variant() == 2 ? MechConfig.DRAGON_CONTACT : this.variant() == 1 ? MechConfig.ARTEMIS_CONTACT : MechConfig.APOLLO_CONTACT;
        dashSkill = this.variant() == 2 ? MechConfig.DRAGON_DASH : this.variant() == 1 ? MechConfig.ARTEMIS_DASH : MechConfig.APOLLO_DASH;
        if ((this.isTwin() && this.mode() == 1 || this.variant() == 2 && this.mode() == 0) && dashSkill.on()) {
            skill = dashSkill;
        }
        if (skill.on() && this.getBoundingBox().intersects(p.getBoundingBox())) {
            p.hurt(this.damageSources().mobAttack((LivingEntity)this), this.outgoingDamage(skill.damage()));
        }
        if (this.variant() == 2 && MechConfig.DRAGON_BODY.on()) {
            for (int i = 0; i < 101; ++i) {
                if (!this.parts[i].getBoundingBox().intersects(p.getBoundingBox())) continue;
                p.hurt(this.damageSources().mobAttack((LivingEntity)this), this.outgoingDamage(MechConfig.DRAGON_BODY.damage()));
                break;
            }
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        return this.hurtPart(-1, source, amount);
    }

    public boolean hurtPart(int index, DamageSource source, float amount) {
        Entity attacker;
        Set seen;
        long now;
        boolean shared;
        if (this.level().isClientSide || this.isRemoved() || !this.isAlive() || !Float.isFinite(amount) || amount <= 0.0f || index >= this.partCount() && index != 101 || index < -1) {
            return false;
        }
        MechEntity l = this.leader();
        MechEntity twin = l == null || !this.isTwin() ? null : l.peer(this.variant() == 1 ? 2 : 0);
        boolean bl = shared = this.wrathEnabled() && (Boolean)MechConfig.WRATH.sharedTwins.get() != false && twin != null && twin.isAlive();
        if (shared) {
            if (l.sharedDamageTick != this.level().getGameTime()) {
                l.sharedDamageTick = this.level().getGameTime();
                l.sharedTwinHits.clear();
            }
            if (l.sharedTwinHits.contains(source)) {
                return false;
            }
            amount = WrathRules.twinDamage(amount, this.maxHealth(), twin.maxHealth());
        }
        if (this.wrathEnabled() && this.variant() == 2 && index >= 0 && index < this.partCount() && ((Boolean)MechConfig.WRATH.segmentArmor.get()).booleanValue()) {
            amount *= WrathRules.armorMultiplier(this.ventPose[index + 1]);
        }
        if (this.wrathEnabled() && this.isTwin() && this.wrathAttack() == WrathAttack.ENTER_SECOND_PHASE) {
            amount *= 0.2f;
        }
        if ((now = this.level().getGameTime()) != this.damageTick) {
            this.damageTick = now;
            this.multipartHits.clear();
        }
        if (!(seen = this.multipartHits.computeIfAbsent(source, k -> new HashSet())).isEmpty() && !seen.contains(index)) {
            return false;
        }
        seen.add(index);
        this.invulnerableTime = 0;
        float before = this.getHealth();
        float shield = this.getAbsorptionAmount();
        boolean accepted = super.hurt(source, amount);
        float lost = Math.max(0.0f, before - this.getHealth());
        float absorbed = Math.max(0.0f, shield - this.getAbsorptionAmount());
        if (shared && accepted) {
            l.sharedTwinHits.add(source);
            Entity entity = source.getEntity();
            if (entity instanceof Player) {
                Player attacker2 = (Player)entity;
                twin.setLastHurtByPlayer(attacker2);
            } else {
                entity = source.getEntity();
                if (entity instanceof LivingEntity) {
                    attacker = (LivingEntity)entity;
                    twin.setLastHurtByMob((LivingEntity)attacker);
                }
            }
            float next = this.health() <= 0.0f ? 0.0f : Math.max(0.0f, twin.health() - lost / this.maxHealth() * twin.maxHealth());
            twin.setHealth(next);
            if (next <= 0.0f) {
                twin.die(source);
            } else if (lost > 0.0f) {
                twin.entityData.set(HIT, 7);
            }
        }
        if (accepted && (lost > 0.0f || absorbed > 0.0f)) {
            this.entityData.set(HIT, 7);
            this.metalFeedback(index, source, false);
            attacker = source.getEntity();
            if (attacker instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer)attacker;
                float[] totals = this.pendingFeedback.computeIfAbsent(player.getUUID(), k -> new float[2]);
                totals[0] = Math.min(Float.MAX_VALUE, totals[0] + lost);
                totals[1] = Math.min(Float.MAX_VALUE, totals[1] + absorbed);
            }
        }
        return accepted;
    }

    private void flushHitFeedback() {
        ServerLevel sl;
        block6: {
            block5: {
                Level level = this.level();
                if (!(level instanceof ServerLevel)) break block5;
                sl = (ServerLevel)level;
                if (!this.pendingFeedback.isEmpty() && sl.getGameTime() - this.lastFeedback >= 2L) break block6;
            }
            return;
        }
        this.lastFeedback = sl.getGameTime();
        for (Map.Entry entry : this.pendingFeedback.entrySet()) {
            ServerPlayer player = sl.getServer().getPlayerList().getPlayer((UUID)entry.getKey());
            float[] totals = (float[])entry.getValue();
            if (player == null || player.level() != sl) continue;
            if (totals[0] > 0.0f) {
                SelectionNetwork.hit(player, this, totals[0], false);
            }
            if (!(totals[1] > 0.0f)) continue;
            SelectionNetwork.hit(player, this, totals[1], true);
        }
        this.pendingFeedback.clear();
    }

    private void metalFeedback(int index, DamageSource source, boolean ricochet) {
        if (this.metalCooldown > 0) {
            return;
        }
        this.metalCooldown = ricochet ? 7 : 5;
        Entity body = index >= 0 ? this.parts[index] : this;
        Vec3 center = body.getBoundingBox().getCenter();
        Vec3 attacker = source.getDirectEntity() != null ? source.getDirectEntity().position() : (source.getEntity() != null ? source.getEntity().position() : center.add(0.0, 1.0, 0.0));
        Vec3 direction = attacker.subtract(center);
        if (direction.lengthSqr() < 0.001) {
            direction = new Vec3(0.0, 0.0, 1.0);
        }
        Vec3 point = body.getBoundingBox().clip(attacker, center).orElse(center.add(direction.normalize().scale((double)body.getBbWidth() * 0.5)));
        this.level().playSound(null, point.x, point.y, point.z, ricochet ? (SoundEvent)GeneratedMod.ARMOR_RICOCHET.get() : (SoundEvent)GeneratedMod.ARMOR_HIT.get(), SoundSource.HOSTILE, ricochet ? 0.8f : 1.15f, 0.9f + this.random.nextFloat() * 0.2f);
        GeometryEffectEntity.spawn(this.level(), point, 6, 9, this.getYRot(), ricochet ? 0.55f : 0.85f, ricochet ? 2 : 0);
    }

    @Nullable
    public ItemEntity spawnAtLocation(ItemStack stack, float offset) {
        ItemEntity drop = super.spawnAtLocation(stack, offset);
        if (drop != null) {
            BossLootEvents.applyGlow(drop);
        }
        return drop;
    }

    public ResourceLocation getLootTable() {
        return this.getType().getDefaultLootTable();
    }

    protected void dropFromLootTable(DamageSource source, boolean recentlyHit) {
                if (!(this.level() instanceof ServerLevel)) {
            return;
        }
        MechEntity controller = this.leader();
        List<MechEntity> group = controller == null ? List.of() : controller.team();
        if (!VictoryRewardRules.shouldDrop(controller != null, controller != null && controller.paid, group.size(), group.stream().allMatch(MechEntity::defeated))) {
            return;
        }
        controller.paid = true;
        super.dropFromLootTable(source, recentlyHit);
    }

    public void abort() {
        MechEntity l = this.leader();
        if (l != null && l != this) {
            l.abort();
            return;
        }
        ExoBoot.ended(this, this.victoryDialogueSent || this.phase() == 8);   // GROID: tell the Memory Hall whether this was a win
        if (!this.victoryDialogueSent) {
            this.announce(0);
        }
        this.bossBar.removeAllPlayers();
        this.clearEncounterProjectiles();
        for (int i = 0; i < 3; ++i) {
            MechEntity m = this.peer(i);
            if (m == null) continue;
            m.discard();
        }
        this.discard();
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    public void remove(Entity.RemovalReason reason) {
        this.bossBar.removeAllPlayers();
        this.clearBeamChannels();
        this.releaseBattleChunks();
        super.remove(reason);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        int i;
        super.addAdditionalSaveData(tag);
        tag.putInt("WrathSequence", this.wrath.sequence());
        tag.putInt("DefeatTick", this.defeatTick());
        tag.putDouble("DefeatStartX", this.defeatStart.x);
        tag.putDouble("DefeatStartY", this.defeatStart.y);
        tag.putDouble("DefeatStartZ", this.defeatStart.z);
        tag.putDouble("DefeatCenterX", this.defeatCenter.x);
        tag.putDouble("DefeatCenterY", this.defeatCenter.y);
        tag.putDouble("DefeatCenterZ", this.defeatCenter.z);
        if (this.state() == 5 && this.variant() == 2) {
            tag.put("DefeatParts", (Tag)((CompoundTag)this.entityData.get(PART_POSES)).copy());
        }
        tag.putInt("Version", this.saveVersion);
        tag.putInt("Variant", this.variant());
        tag.putInt("State", this.state());
        tag.putInt("Phase", this.phase());
        tag.putInt("Mask", this.activeMask());
        tag.putInt("Attack", this.attackTick());
        tag.putInt("Mode", this.mode());
        tag.putFloat("Health", this.health());
        tag.putFloat("Maximum", this.maxHealth());
        tag.putLong("Arena", this.arena.asLong());
        if (this.leaderId != null) {
            tag.putUUID("Leader", this.leaderId);
        }
        if (this.ownerId != null) {
            tag.putUUID("Owner", this.ownerId);
        }
        for (i = 0; i < 3; ++i) {
            if (this.partners[i] == null) continue;
            tag.putUUID("Partner" + i, this.partners[i]);
        }
        for (i = 0; i < 3; ++i) {
            tag.putLong("PartnerPosition" + i, this.partnerPositions[i].asLong());
        }
        tag.putBoolean("CustomTargeting", this.hasCustomTargets());
        UUID combatOwner = this.getCombatOwnerUUID();
        if (combatOwner != null) {
            tag.putUUID("CombatOwner", combatOwner);
        }
        tag.putInt("Prelude", this.preludeTicks());
        tag.putInt("Transform", this.transformTicks());
        tag.putBoolean("Transformed", this.transformed);
        int participantIndex = 0;
        for (UUID id : this.participants) {
            if (participantIndex >= 256) break;
            tag.putUUID("Participant" + participantIndex++, id);
        }
        tag.putInt("Participants", participantIndex);
        tag.putInt("First", this.first);
        tag.putInt("Solo", this.solo);
        tag.putInt("Timer", this.encounterTimer);
        tag.putInt("Grace", this.grace);
        tag.putInt("Death", this.deathTicks);
        tag.putInt("LastKilled", this.lastKilled);
        tag.putBoolean("Paid", this.paid);
        tag.putDouble("LockX", this.locked.x);
        tag.putDouble("LockY", this.locked.y);
        tag.putDouble("LockZ", this.locked.z);
        tag.putDouble("DashX", this.dash.x);
        tag.putDouble("DashY", this.dash.y);
        tag.putDouble("DashZ", this.dash.z);
        tag.putFloat("Sweep", this.sweepStart);
    }

    private void restoreDefeat() {
        if (this.state() != 5) {
            return;
        }
        this.dead = true;
        this.setHealth(0.0f);
        this.deathTime = Math.max(1, this.deathTime);
        this.setPose(Pose.DYING);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        CompoundTag poses;
        int[] data;
        int i;
        float hp;
        super.readAdditionalSaveData(tag);
        this.appliedHealthConfig = -1;
        this.wrath.sequence(tag.getInt("WrathSequence"));
        this.entityData.set(WRATH_ATTACK, 0);
        this.entityData.set(WRATH_TICK, 0);
        this.customTargeting = tag.getBoolean("CustomTargeting");
        this.targetFilter = null;
        this.combatOwnerId = tag.hasUUID("CombatOwner") ? tag.getUUID("CombatOwner") : null;
        this.targetId = null;
        this.targetTicks = 0;
        this.flightTarget = null;
        this.saveVersion = tag.getInt("Version");
        this.legacy = this.saveVersion < 2 || this.saveVersion > 3;
        this.entityData.set(VARIANT, Mth.clamp((int)tag.getInt("Variant"), (int)0, (int)3));
        this.entityData.set(STATE, tag.getInt("State"));
        this.entityData.set(PHASE, Mth.clamp((int)tag.getInt("Phase"), (int)1, (int)8));
        this.entityData.set(MASK, (tag.getInt("Mask") & 7));
        this.entityData.set(ATTACK, Math.max(0, tag.getInt("Attack")));
        this.entityData.set(MODE, tag.getInt("Mode"));
        float maximum = tag.getFloat("Maximum");
        if (!Float.isFinite(maximum) || maximum < 1.0f) {
            maximum = 600.0f;
        }
        if (!tag.contains("Attributes")) {
            this.maximum(maximum);
        }
        this.setHealth(Float.isFinite(hp = tag.getFloat("Health")) ? Mth.clamp((float)hp, (float)0.0f, (float)this.getMaxHealth()) : this.getMaxHealth());
        this.restoreDefeat();
        this.arena = BlockPos.of((long)tag.getLong("Arena"));
        this.leaderId = tag.hasUUID("Leader") ? tag.getUUID("Leader") : null;
        this.ownerId = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        for (i = 0; i < 3; ++i) {
            this.partners[i] = tag.hasUUID("Partner" + i) ? tag.getUUID("Partner" + i) : null;
        }
        this.entityData.set(PRELUDE, Mth.clamp((int)tag.getInt("Prelude"), (int)0, (int)140));
        this.entityData.set(TRANSFORM, Mth.clamp((int)tag.getInt("Transform"), (int)0, (int)40));
        this.transformed = tag.getBoolean("Transformed");
        this.entityData.set(WRATH_FORM, (this.transformed ? 1 : 0));
        this.participants.clear();
        for (i = 0; i < Mth.clamp((int)tag.getInt("Participants"), (int)0, (int)256); ++i) {
            if (!tag.hasUUID("Participant" + i)) continue;
            this.participants.add(tag.getUUID("Participant" + i));
        }
        this.first = Mth.clamp((int)tag.getInt("First"), (int)0, (int)2);
        this.solo = tag.getInt("Solo");
        this.encounterTimer = tag.getInt("Timer");
        this.grace = Math.max(40, tag.getInt("Grace"));
        this.deathTicks = tag.getInt("Death");
        this.lastKilled = Mth.clamp((int)tag.getInt("LastKilled"), (int)0, (int)2);
        this.paid = tag.getBoolean("Paid");
        this.victoryDialogueSent = this.phase() == 8;
        this.locked = new Vec3(tag.getDouble("LockX"), tag.getDouble("LockY"), tag.getDouble("LockZ"));
        this.dash = new Vec3(tag.getDouble("DashX"), tag.getDouble("DashY"), tag.getDouble("DashZ"));
        this.sweepStart = tag.getFloat("Sweep");
        for (i = 0; i < 3; ++i) {
            this.partnerPositions[i] = tag.contains("PartnerPosition" + i) ? BlockPos.of((long)tag.getLong("PartnerPosition" + i)) : this.arena;
        }
        this.bossBar.setName((Component)Component.translatable((String)"boss.starmech.phase", (Object[])new Object[]{this.phase()}));
        this.partsReady = false;
        this.refreshDimensions();
        this.entityData.set(DEFEAT_TICK, (tag.contains("DefeatTick") ? Mth.clamp((int)tag.getInt("DefeatTick"), (int)0, (int)WrathRules.deathDuration(this.variant())) : (this.state() == 5 ? WrathRules.deathDuration(this.variant()) : 0)));
        this.defeatStart = tag.contains("DefeatStartX") ? new Vec3(tag.getDouble("DefeatStartX"), tag.getDouble("DefeatStartY"), tag.getDouble("DefeatStartZ")) : this.position();
        Vec3 vec3 = this.defeatCenter = tag.contains("DefeatCenterX") ? new Vec3(tag.getDouble("DefeatCenterX"), tag.getDouble("DefeatCenterY"), tag.getDouble("DefeatCenterZ")) : this.position();
        if (this.state() == 5 && this.variant() == 2 && tag.contains("DefeatParts") && (data = (poses = tag.getCompound("DefeatParts")).getIntArray("P")).length == 303) {
            BlockPos anchor = BlockPos.of((long)poses.getLong("Anchor"));
            Vec3 previous = this.position();
            for (int i2 = 0; i2 < 101; ++i2) {
                Vec3 point = new Vec3((double)anchor.getX() + (double)data[i2 * 3] / 256.0, (double)anchor.getY() + (double)data[i2 * 3 + 1] / 256.0, (double)anchor.getZ() + (double)data[i2 * 3 + 2] / 256.0);
                this.orientSegment(this.parts[i2], point, previous);
                this.parts[i2].setOldPosAndRot();
                previous = point;
            }
            this.partsReady = true;
            this.entityData.set(PART_POSES, poses);
            this.syncParts();
        }
    }

    public void writeSpawnData(FriendlyByteBuf buffer) {
        if (!this.partsReady) {
            this.updateParts();
        }
        buffer.writeInt(this.variant());
        buffer.writeBlockPos(this.arena);
        for (int i = 0; i < this.partCount(); ++i) {
            MechPart p = this.parts[i];
            buffer.writeDouble(p.getX());
            buffer.writeDouble(p.getY());
            buffer.writeDouble(p.getZ());
        }
    }

    public void readSpawnData(FriendlyByteBuf buffer) {
        this.entityData.set(VARIANT, buffer.readInt());
        this.arena = buffer.readBlockPos();
        for (int i = 0; i < this.partCount(); ++i) {
            MechPart p = this.parts[i];
            p.setPos(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
            p.refreshDimensions();
            p.setOldPosAndRot();
        }
        this.partsReady = true;
        if (this.variant() == 2 && this.dragonPose.ready()) {
            this.applyDragonPose();
        }
    }

    @FunctionalInterface
    public static interface TargetFilter {
        public boolean accept(LivingEntity var1);
    }
}

