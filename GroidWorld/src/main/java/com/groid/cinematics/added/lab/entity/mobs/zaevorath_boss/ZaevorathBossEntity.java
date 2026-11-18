/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.gametechbc.spelllib.entity.IKeepInventoryEntity
 *  com.groid.cinematics.added.lab.iron.MagicData
 *  com.groid.cinematics.added.lab.iron.IClientEventEntity
 *  com.groid.cinematics.added.lab.iron.AttributeRegistry
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  com.groid.cinematics.added.lab.iron.AntiMagicSusceptible
 *  com.groid.cinematics.added.lab.iron.IAnimatedAttacker
 *  com.groid.cinematics.added.lab.iron.AbstractSpellCastingMob
 *  com.groid.cinematics.added.lab.iron.TargetedAreaEntity
 *  com.groid.cinematics.added.lab.iron.EntityEventPacket
 *  com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions
 *  com.groid.cinematics.added.lab.iron.PacketDistributor
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.DifficultyInstance
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.storage.loot.LootParams
 *  net.minecraft.world.level.storage.loot.LootParams$Builder
 *  net.minecraft.world.level.storage.loot.LootTable
 *  net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
 *  net.minecraft.world.level.storage.loot.parameters.LootContextParams
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.IEntityAdditionalSpawnData
 *  net.minecraftforge.network.NetworkHooks
 *  net.minecraftforge.network.PlayMessages$SpawnEntity
 *  org.joml.Vector3f
 *  software.bernie.geckolib.core.animatable.GeoAnimatable
 *  software.bernie.geckolib.core.animation.AnimatableManager$ControllerRegistrar
 *  software.bernie.geckolib.core.animation.AnimationController
 *  software.bernie.geckolib.core.animation.AnimationController$State
 *  software.bernie.geckolib.core.animation.AnimationState
 *  software.bernie.geckolib.core.animation.RawAnimation
 *  software.bernie.geckolib.core.object.PlayState
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.LabMod;
import com.groid.cinematics.added.lab.api.entity.IDamageCappedEntity;
import com.groid.cinematics.added.lab.api.entity.TravelopticsBossInfo;
import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackGoal;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackHelper;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathHurtByTargetGoal;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathNearestTargetGoal;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathShieldInteractionRegistry;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese.ZaevorathAntiCheatHealingHandler;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese.ZaevorathAntiCheeseHandler;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese.ZaevorathContainmentHandler;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese.ZaevorathReturnHomeHandler;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.ZaevorathMusicManager;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEntity;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabMessages;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarLunaParticleOptions;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorParticleOptions;
import com.groid.cinematics.added.lab.particle.reverse_blastwave.ReverseBlastwaveParticleOptions;
import com.groid.cinematics.added.lab.render.ZaevorathBarBreakEffect;
import com.groid.cinematics.added.lab.util.TravelopticsColors;
import com.groid.cinematics.added.lab.util.TravelopticsTags;
import com.groid.cinematics.added.lab.iron.MagicData;
import com.groid.cinematics.added.lab.iron.IClientEventEntity;
import com.groid.cinematics.added.lab.iron.AttributeRegistry;
import com.groid.cinematics.added.lab.iron.MagicManager;
import com.groid.cinematics.added.lab.iron.AntiMagicSusceptible;
import com.groid.cinematics.added.lab.iron.IAnimatedAttacker;
import com.groid.cinematics.added.lab.iron.AbstractSpellCastingMob;
import com.groid.cinematics.added.lab.iron.TargetedAreaEntity;
import com.groid.cinematics.added.lab.iron.EntityEventPacket;
import com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions;
import com.groid.cinematics.added.lab.iron.PacketDistributor;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class ZaevorathBossEntity
extends AbstractSpellCastingMob
implements Enemy,
IAnimatedAttacker,
IClientEventEntity,
IEntityAdditionalSpawnData,
AntiMagicSusceptible,
IDamageCappedEntity {
    private final TravelopticsBossInfo bossEvent = new TravelopticsBossInfo((Component)Component.translatable((String)"entity.traveloptics.zaevorath_name"), BossEvent.BossBarColor.GREEN, true, 2);
    private final TravelopticsBossInfo bossEvent1 = new TravelopticsBossInfo((Component)Component.translatable((String)"entity.traveloptics.zaevorath.shield"), BossEvent.BossBarColor.GREEN, false, 3);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHIELD_ELEMENT = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SHIELD_AMOUNT = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_ROARING = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_CHARGING_BREATH = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_HIDDEN_MODEL = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_DEVOUR_INTERRUPTED = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CAN_INTERRUPT_DEVOUR = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> AFFECT_SALIVA = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_MOUTH_OPEN = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SUCCESSFUL_DEVOURS = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ONLY_HEAD_DAMAGE = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_LUNAR_COLOR = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LUNAR_FLICKER_TICK = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_DEVOUR_ACTIVE = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> HOME_POS = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> PHASE1_SHIELD_LAYER_BROKEN = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PHASE2_SHIELD_LAYER_BROKEN = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PHASE3_SHIELD_LAYER_BROKEN = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_LUNAR_DEATH_TEXTURE = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_EMISSIVE_ENABLED = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> STORED_YROT = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DIFFICULTY = SynchedEntityData.defineId(ZaevorathBossEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public boolean isMeleeing;
    private TargetedAreaEntity safeZoneMarker;
    private final ZaevorathReturnHomeHandler returnHomeHandler = new ZaevorathReturnHomeHandler();
    private final ZaevorathAntiCheatHealingHandler antiCheatHealingHandler = new ZaevorathAntiCheatHealingHandler();
    private final ZaevorathContainmentHandler containmentHandler = new ZaevorathContainmentHandler();
    public static final byte CLIENT_BREAK_ANIMATION = 1;
    public static final byte CLIENT_SHIELD_LAYER_BROKEN = 2;
    public static final byte CLIENT_START_MUSIC = 3;
    public static final byte CLIENT_STOP_MUSIC = 4;
    private int transitionElapsed = 0;
    private int transitionTime = 135;
    private static final int TRANSITION_DURATION = 135;
    private int spawnAnimTick = 0;
    public static final int SPAWN_ANIM_TIME = 135;
    private int shieldCooldown = 0;
    private static final int SHIELD_COOLDOWN_DURATION = 12;
    private static final float SHIELD_DAMAGE_CAP = 40.0f;
    private static final float HEALTH_DAMAGE_CAP = 50.0f;
    private static final float WRONG_ELEMENT_DAMAGE_REDUCTION = 0.7f;
    private static final float SHIELD_LAYER_DAMAGE_REDUCTION = 0.7f;
    private static final float SHIELD_COOLDOWN_DAMAGE_REDUCTION = 0.97f;
    private int roaringTimer = 0;
    private int breathChargeTimer = 0;
    private int hiddenModelTimer = 0;
    private int affectSalivaTimer = 0;
    private int mouthOpenTimer = 0;
    private int onlyHeadDamageTimer = 0;
    private int devourActiveTimer = 0;
    private int lunarConstantDuration = 0;
    private int lunarFlickerDuration = 0;
    private int lunarElapsed = 0;
    private boolean lunarActive = false;
    private int emissiveOffConstantDuration = 0;
    private int emissiveOffFlickerDuration = 0;
    private int emissiveOffElapsed = 0;
    private boolean emissiveOffActive = false;
    private boolean lockRotation = false;
    private int rotationLockTimer = 0;
    private int devourCooldown = 0;
    private static final int DEVOUR_COOLDOWN_DURATION = 1800;
    private int devourInterruptionElapsed = 0;
    private static final int DEVOUR_INTERRUPTION_DURATION = 50;
    private int devourInterruptWindowTimer = 0;
    private int miniUltimateCooldown = 0;
    private static final int MINI_ULTIMATE_COOLDOWN_DURATION = 1200;
    private static final int MINI_ULTIMATE_INITIAL_COOLDOWN_DURATION = 600;
    private int delugeBeneathHeavensCooldown = 0;
    private static final int DELUGE_BENEATH_HEAVENS_COOLDOWN_DURATION = 1200;
    private int burrowStrikeCooldown = 0;
    private static final int BURROW_STRIKE_COOLDOWN_DURATION = 600;
    private int tracingLaserBreathCooldown = 0;
    private static final int TRACING_LASER_BREATH_COOLDOWN_DURATION = 600;
    private int antiMagicCooldown = 0;
    private static final int ANTI_MAGIC_ICD_DURATION = 40;
    private boolean hasShownWrongElementWarning = false;
    private boolean hasShownAbsorbWarning = false;
    private boolean hasShownShieldLayerAvailableWarning = false;
    private boolean hasShownShieldDepletedWarning = false;
    private boolean hasShownMiniUltimateWarning = false;
    private boolean collectedLoot = false;
    private final List<ItemStack> deathItems = new ArrayList<ItemStack>();
    private static final double PLAYER_PRIORITY_RANGE = 32.0;
    private static final AttributeModifier HARD_HEALTH_MODIFIER = new AttributeModifier(UUID.fromString("2db9472a-62a2-4525-91af-909a118f931b"), "hard_difficulty_health", 0.75, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier HARD_DAMAGE_MODIFIER = new AttributeModifier(UUID.fromString("affce49d-ca82-479f-a8e6-ec46ae5aaf81"), "hard_difficulty_damage", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier HARD_SPELL_POWER_MODIFIER = new AttributeModifier(UUID.fromString("dd6a267b-6e37-47f2-b50d-dd779463fab4"), "hard_difficulty_spell_power", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier APOTH_HEALTH_MODIFIER = new AttributeModifier(UUID.fromString("37c1e874-2631-479c-a0a5-c63889c2694c"), "overdose_difficulty_health", 25.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier APOTH_DAMAGE_MODIFIER = new AttributeModifier(UUID.fromString("e1a885ba-785d-4d67-9f8e-b873f230bc62"), "overdose_difficulty_damage", 2.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final AttributeModifier APOTH_SPELL_POWER_MODIFIER = new AttributeModifier(UUID.fromString("12e216c2-ef5c-4bd4-abd3-8fd6298844bd"), "overdose_difficulty_spell_power", 3.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    ZaevorathAttackGoal combatGoalInstance;
    private RawAnimation animationToPlay = null;
    private String lastAnimationId = null;
    private int currentAnimationLength = 0;
    private final AnimationController<ZaevorathBossEntity> mainController = new AnimationController(this, "zaevorath_controller", 5, this::animPredicate);
    private final RawAnimation phaseChangeAnimation = RawAnimation.begin().thenPlay("zaevorath_phase_change");
    private final RawAnimation spawnAnimation = RawAnimation.begin().thenPlay("zaevorath_intro");
    private final RawAnimation roarAnimation = RawAnimation.begin().thenPlay("zaevorath_roar_normal");
    private final RawAnimation devourInterruptionAnimation = RawAnimation.begin().thenPlay("zaevorath_devour_interruption");
    private final RawAnimation deathAnimation = RawAnimation.begin().thenPlay("zaevorath_death");

    public ZaevorathBossEntity(Level pLevel) {
        this((EntityType<? extends AbstractSpellCastingMob>)((EntityType)LabEntities.ZAEVORATH_BOSS.get()), pLevel);
        this.setPersistenceRequired();
        this.noCulling = true;
        if (!pLevel.isClientSide) {
            this.setShieldAmount(this.getMaxShieldValue());
        }
    }

    public ZaevorathBossEntity(PlayMessages.SpawnEntity packet, Level world) {
        this((EntityType<? extends AbstractSpellCastingMob>)((EntityType)LabEntities.ZAEVORATH_BOSS.get()), world);
    }

    public ZaevorathBossEntity(EntityType<? extends AbstractSpellCastingMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setPersistenceRequired();
        this.xpReward = 60;
        this.setMaxUpStep(2.0f);
        this.noCulling = true;
        this.lookControl = this.createLookControl();
        if (!pLevel.isClientSide) {
            this.setShieldAmount(this.getMaxShieldValue());
        }
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 600.0).add(Attributes.ATTACK_DAMAGE, 100.0).add(Attributes.FOLLOW_RANGE, 70.0).add(Attributes.MOVEMENT_SPEED, 0.0).add(Attributes.ATTACK_KNOCKBACK, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 100.0);
    }

    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.7f;
    }

    public void handleClientEvent(byte eventId) {
        switch (eventId) {
            case 1: {
                this.animationToPlay = null;
                this.currentAnimationLength = 0;
                this.lastAnimationId = null;
                break;
            }
            case 2: {
                ZaevorathBarBreakEffect.triggerBreak();
                break;
            }
            case 3: {
                if (this.playsMusic()) ZaevorathMusicManager.createOrResumeInstance(this);
                break;
            }
            case 4: {
                ZaevorathMusicManager.stop(this);
            }
        }
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeInt(this.spawnAnimTick);
    }

    public void readSpawnData(FriendlyByteBuf additionalData) {
        float y;
        this.spawnAnimTick = additionalData.readInt();
        this.yBodyRot = y = this.getYRot();
        this.yBodyRotO = y;
        this.yHeadRot = y;
        this.yHeadRotO = y;
        this.yRotO = y;
    }

    public boolean shouldKeepExperience() {
        return false;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PHASE, Phase.FIRST.value);
        this.entityData.define(IS_ROARING, false);
        this.entityData.define(IS_CHARGING_BREATH, false);
        this.entityData.define(IS_HIDDEN_MODEL, false);
        this.entityData.define(SHIELD_ELEMENT, ShieldElement.NATURE.value);
        this.entityData.define(SHIELD_AMOUNT, Float.valueOf(150.0f));
        this.entityData.define(IS_DEVOUR_INTERRUPTED, false);
        this.entityData.define(CAN_INTERRUPT_DEVOUR, false);
        this.entityData.define(AFFECT_SALIVA, false);
        this.entityData.define(IS_MOUTH_OPEN, false);
        this.entityData.define(SUCCESSFUL_DEVOURS, 0);
        this.entityData.define(ONLY_HEAD_DAMAGE, false);
        this.entityData.define(IS_LUNAR_COLOR, false);
        this.entityData.define(LUNAR_FLICKER_TICK, -1);
        this.entityData.define(IS_DEVOUR_ACTIVE, false);
        this.entityData.define(HOME_POS, BlockPos.ZERO);
        this.entityData.define(PHASE1_SHIELD_LAYER_BROKEN, false);
        this.entityData.define(PHASE2_SHIELD_LAYER_BROKEN, false);
        this.entityData.define(PHASE3_SHIELD_LAYER_BROKEN, false);
        this.entityData.define(IS_LUNAR_DEATH_TEXTURE, false);
        this.entityData.define(IS_EMISSIVE_ENABLED, true);
        this.entityData.define(STORED_YROT, Float.valueOf(0.0f));
        this.entityData.define(DIFFICULTY, 0);
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("Phase", ((Integer)this.entityData.get(PHASE)).intValue());
        pCompound.putInt("TransitionElapsed", this.transitionElapsed);
        pCompound.putBoolean("IsRoaring", ((Boolean)this.entityData.get(IS_ROARING)).booleanValue());
        pCompound.putBoolean("IsChargingBreath", ((Boolean)this.entityData.get(IS_CHARGING_BREATH)).booleanValue());
        pCompound.putInt("ShieldElement", ((Integer)this.entityData.get(SHIELD_ELEMENT)).intValue());
        pCompound.putFloat("ShieldAmount", ((Float)this.entityData.get(SHIELD_AMOUNT)).floatValue());
        pCompound.putInt("ShieldCooldown", this.shieldCooldown);
        pCompound.putInt("SpawnAnimTick", this.spawnAnimTick);
        pCompound.putInt("RoaringTimer", this.roaringTimer);
        pCompound.putInt("BreathChargeTimer", this.breathChargeTimer);
        pCompound.putInt("HiddenModelTimer", this.hiddenModelTimer);
        pCompound.putBoolean("LockRotation", this.lockRotation);
        pCompound.putInt("RotationLockTimer", this.rotationLockTimer);
        pCompound.putInt("DevourCooldown", this.devourCooldown);
        pCompound.putBoolean("IsDevourInterrupted", ((Boolean)this.entityData.get(IS_DEVOUR_INTERRUPTED)).booleanValue());
        pCompound.putInt("DevourInterruptionElapsed", this.devourInterruptionElapsed);
        pCompound.putBoolean("CanInterruptDevour", ((Boolean)this.entityData.get(CAN_INTERRUPT_DEVOUR)).booleanValue());
        pCompound.putInt("DevourInterruptWindowTimer", this.devourInterruptWindowTimer);
        pCompound.putBoolean("AffectSaliva", ((Boolean)this.entityData.get(AFFECT_SALIVA)).booleanValue());
        pCompound.putInt("AffectSalivaTimer", this.affectSalivaTimer);
        pCompound.putBoolean("IsMouthOpen", ((Boolean)this.entityData.get(IS_MOUTH_OPEN)).booleanValue());
        pCompound.putInt("MouthOpenTimer", this.mouthOpenTimer);
        pCompound.putInt("SuccessfulDevours", ((Integer)this.entityData.get(SUCCESSFUL_DEVOURS)).intValue());
        pCompound.putBoolean("OnlyHeadDamage", ((Boolean)this.entityData.get(ONLY_HEAD_DAMAGE)).booleanValue());
        pCompound.putInt("OnlyHeadDamageTimer", this.onlyHeadDamageTimer);
        pCompound.putInt("MiniUltimateCooldown", this.miniUltimateCooldown);
        pCompound.putBoolean("Phase1ShieldLayerBroken", this.isPhase1ShieldLayerBroken());
        pCompound.putBoolean("Phase2ShieldLayerBroken", this.isPhase2ShieldLayerBroken());
        pCompound.putBoolean("Phase3ShieldLayerBroken", this.isPhase3ShieldLayerBroken());
        pCompound.putBoolean("IsLunarDeathTexture", this.isLunarDeathTexture());
        pCompound.putBoolean("IsEmissiveEnabled", this.isEmissiveEnabled());
        pCompound.putInt("DelugeBeneathHeavensCooldown", this.delugeBeneathHeavensCooldown);
        pCompound.putInt("BurrowStrikeCooldown", this.burrowStrikeCooldown);
        pCompound.putInt("TracingLaserBreathCooldown", this.tracingLaserBreathCooldown);
        pCompound.putInt("AntiMagicCooldown", this.antiMagicCooldown);
        pCompound.putFloat("StoredYRot", this.getStoredYRot());
        pCompound.putInt("Difficulty", this.getDifficulty());
        BlockPos home = this.getHomePos();
        pCompound.putInt("HomePosX", home.getX());
        pCompound.putInt("HomePosY", home.getY());
        pCompound.putInt("HomePosZ", home.getZ());
    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
        int savedPhase = pCompound.getInt("Phase");
        this.setPhase(Phase.values()[savedPhase]);
        if (pCompound.contains("TransitionElapsed")) {
            this.transitionElapsed = pCompound.getInt("TransitionElapsed");
        }
        if (pCompound.contains("IsRoaring")) {
            this.setRoaring(pCompound.getBoolean("IsRoaring"));
        }
        if (pCompound.contains("IsChargingBreath")) {
            this.setChargingBreath(pCompound.getBoolean("IsChargingBreath"));
        }
        int savedShieldElement = pCompound.getInt("ShieldElement");
        this.setShieldElement(ShieldElement.values()[savedShieldElement]);
        if (pCompound.contains("ShieldAmount")) {
            this.setShieldAmount(pCompound.getFloat("ShieldAmount"));
        }
        if (pCompound.contains("ShieldCooldown")) {
            this.shieldCooldown = pCompound.getInt("ShieldCooldown");
        }
        if (pCompound.contains("SpawnAnimTick")) {
            this.spawnAnimTick = pCompound.getInt("SpawnAnimTick");
        }
        if (pCompound.contains("RoaringTimer")) {
            this.roaringTimer = pCompound.getInt("RoaringTimer");
        }
        if (pCompound.contains("BreathChargeTimer")) {
            this.breathChargeTimer = pCompound.getInt("BreathChargeTimer");
        }
        if (pCompound.contains("HiddenModelTimer")) {
            this.hiddenModelTimer = pCompound.getInt("HiddenModelTimer");
        }
        if (pCompound.contains("LockRotation")) {
            this.lockRotation = pCompound.getBoolean("LockRotation");
        }
        if (pCompound.contains("RotationLockTimer")) {
            this.rotationLockTimer = pCompound.getInt("RotationLockTimer");
        }
        if (pCompound.contains("DevourCooldown")) {
            this.devourCooldown = pCompound.getInt("DevourCooldown");
        }
        if (pCompound.contains("IsDevourInterrupted")) {
            this.setDevourInterrupted(pCompound.getBoolean("IsDevourInterrupted"));
        }
        if (pCompound.contains("DevourInterruptionElapsed")) {
            this.devourInterruptionElapsed = pCompound.getInt("DevourInterruptionElapsed");
        }
        if (pCompound.contains("CanInterruptDevour")) {
            this.setCanInterruptDevour(pCompound.getBoolean("CanInterruptDevour"));
        }
        if (pCompound.contains("DevourInterruptWindowTimer")) {
            this.devourInterruptWindowTimer = pCompound.getInt("DevourInterruptWindowTimer");
        }
        if (pCompound.contains("AffectSaliva")) {
            this.setAffectSaliva(pCompound.getBoolean("AffectSaliva"));
        }
        if (pCompound.contains("AffectSalivaTimer")) {
            this.affectSalivaTimer = pCompound.getInt("AffectSalivaTimer");
        }
        if (pCompound.contains("IsMouthOpen")) {
            this.setMouthOpen(pCompound.getBoolean("IsMouthOpen"));
        }
        if (pCompound.contains("MouthOpenTimer")) {
            this.mouthOpenTimer = pCompound.getInt("MouthOpenTimer");
        }
        if (pCompound.contains("SuccessfulDevours")) {
            this.setSuccessfulDevours(pCompound.getInt("SuccessfulDevours"));
        }
        if (pCompound.contains("OnlyHeadDamage")) {
            this.setOnlyHeadDamageActive(pCompound.getBoolean("OnlyHeadDamage"));
        }
        if (pCompound.contains("OnlyHeadDamageTimer")) {
            this.onlyHeadDamageTimer = pCompound.getInt("OnlyHeadDamageTimer");
        }
        if (pCompound.contains("MiniUltimateCooldown")) {
            this.miniUltimateCooldown = pCompound.getInt("MiniUltimateCooldown");
        }
        if (pCompound.contains("Phase1ShieldLayerBroken")) {
            this.entityData.set(PHASE1_SHIELD_LAYER_BROKEN, pCompound.getBoolean("Phase1ShieldLayerBroken"));
        }
        if (pCompound.contains("Phase2ShieldLayerBroken")) {
            this.entityData.set(PHASE2_SHIELD_LAYER_BROKEN, pCompound.getBoolean("Phase2ShieldLayerBroken"));
        }
        if (pCompound.contains("Phase3ShieldLayerBroken")) {
            this.entityData.set(PHASE3_SHIELD_LAYER_BROKEN, pCompound.getBoolean("Phase3ShieldLayerBroken"));
        }
        if (pCompound.contains("IsLunarDeathTexture")) {
            this.setLunarDeathTexture(pCompound.getBoolean("IsLunarDeathTexture"));
        }
        if (pCompound.contains("IsEmissiveEnabled")) {
            this.setEmissiveEnabled(pCompound.getBoolean("IsEmissiveEnabled"));
        }
        if (pCompound.contains("DelugeBeneathHeavensCooldown")) {
            this.delugeBeneathHeavensCooldown = pCompound.getInt("DelugeBeneathHeavensCooldown");
        }
        if (pCompound.contains("BurrowStrikeCooldown")) {
            this.burrowStrikeCooldown = pCompound.getInt("BurrowStrikeCooldown");
        }
        if (pCompound.contains("TracingLaserBreathCooldown")) {
            this.tracingLaserBreathCooldown = pCompound.getInt("TracingLaserBreathCooldown");
        }
        if (pCompound.contains("AntiMagicCooldown")) {
            this.antiMagicCooldown = pCompound.getInt("AntiMagicCooldown");
        }
        if (pCompound.contains("StoredYRot")) {
            this.setStoredYRot(pCompound.getFloat("StoredYRot"));
        }
        if (pCompound.contains("Difficulty")) {
            this.setDifficulty(pCompound.getInt("Difficulty"));
            this.applyDifficultyModifiers();
        }
        if (pCompound.contains("HomePosX")) {
            int x = pCompound.getInt("HomePosX");
            int y = pCompound.getInt("HomePosY");
            int z = pCompound.getInt("HomePosZ");
            this.setHomePos(new BlockPos(x, y, z));
        }
    }

    public boolean isPhaseOneTransitioning() {
        return this.isPhase(Phase.TRANSITION_1);
    }

    public boolean isPhaseTwoTransitioning() {
        return this.isPhase(Phase.TRANSITION_2);
    }

    public boolean isPhaseTransitioning() {
        return this.isPhaseOneTransitioning() || this.isPhaseTwoTransitioning() || this.isPhase(Phase.DEATH);
    }

    private void setPhase(int phase) {
        this.entityData.set(PHASE, phase);
    }

    private void setPhase(Phase phase) {
        this.entityData.set(PHASE, phase.value);
    }

    public boolean isPhase(Phase phase) {
        return (Integer)this.entityData.get(PHASE) == phase.value;
    }

    /** Zaevorath's own boss music; the Dungeon Guardian has none. */
    protected boolean playsMusic() {
        return true;
    }

    /** An attack's weight in this boss's pools; the Dungeon Guardian reweighs them by its dungeon (0 bans one). */
    public int attackWeight(ZaevorathAttackGoal.AttackType attack, int weight) {
        return weight;
    }

    /** Names both boss bars (health and shield). */
    public void renameBars(Component name) {
        this.bossEvent.setName(name);
    }

    public boolean isNaturePhase() {
        return this.isPhase(Phase.FIRST);
    }

    public boolean isFirePhase() {
        return this.isPhase(Phase.SECOND);
    }

    public boolean isAquaPhase() {
        return this.isPhase(Phase.THIRD);
    }

    public Phase getCurrentPhase() {
        int phaseValue = (Integer)this.entityData.get(PHASE);
        for (Phase phase : Phase.values()) {
            if (phase.value != phaseValue) continue;
            return phase;
        }
        return Phase.FIRST;
    }

    private float getPhaseOneHealthThreshold() {
        return this.getMaxHealth() * 0.6667f;
    }

    private float getPhaseTwoHealthThreshold() {
        return this.getMaxHealth() * 0.3333f;
    }

    private float getPhaseHealthProgress() {
        if (this.isPhase(Phase.DEATH)) {
            return 0.0f;
        }
        return Mth.clamp((float)(this.getHealth() / this.getMaxHealth()), (float)0.0f, (float)1.0f);
    }

    private float getPhaseShieldProgress() {
        if (this.isPhase(Phase.TRANSITION_1) || this.isPhase(Phase.TRANSITION_2)) {
            int chargeDelay = 40;
            if (this.transitionElapsed <= chargeDelay) {
                return 0.0f;
            }
            return Mth.clamp((float)((float)(this.transitionElapsed - chargeDelay) / (float)(135 - chargeDelay)), (float)0.0f, (float)1.0f);
        }
        if (this.isPhase(Phase.DEATH)) {
            return 0.0f;
        }
        return Mth.clamp((float)(this.getShieldAmount() / this.getMaxShieldValue()), (float)0.0f, (float)1.0f);
    }

    public ShieldElement getShieldElement() {
        int shieldValue = (Integer)this.entityData.get(SHIELD_ELEMENT);
        for (ShieldElement element : ShieldElement.values()) {
            if (element.value != shieldValue) continue;
            return element;
        }
        return ShieldElement.NATURE;
    }

    public void setShieldElement(ShieldElement element) {
        this.entityData.set(SHIELD_ELEMENT, element.value);
    }

    public void setShieldElement(int elementValue) {
        this.entityData.set(SHIELD_ELEMENT, elementValue);
    }

    public boolean isShieldElement(ShieldElement element) {
        return (Integer)this.entityData.get(SHIELD_ELEMENT) == element.value;
    }

    public float getShieldAmount() {
        return ((Float)this.entityData.get(SHIELD_AMOUNT)).floatValue();
    }

    public float getMaxShieldValue() {
        return this.getMaxHealth();
    }

    public void setShieldAmount(float amount) {
        this.entityData.set(SHIELD_AMOUNT, Float.valueOf(Math.max(0.0f, Math.min(amount, this.getMaxShieldValue()))));
    }

    public void addShieldAmount(float amount) {
        this.setShieldAmount(this.getShieldAmount() + amount);
    }

    public void removeShieldAmount(float amount) {
        this.setShieldAmount(this.getShieldAmount() - amount);
    }

    public boolean hasShield() {
        return this.getShieldAmount() > 0.0f;
    }

    public void setElementalShield(ShieldElement element, float amount) {
        this.setShieldElement(element);
        this.setShieldAmount(amount);
    }

    public void removeElementalShield() {
        this.setShieldAmount(0.0f);
    }

    public void healShield(float amount) {
        this.addShieldAmount(amount);
        this.getShieldAmount();
    }

    public boolean isShieldOnCooldown() {
        return this.shieldCooldown > 0;
    }

    public void triggerShieldCooldown() {
        this.shieldCooldown = 12;
    }

    public int getShieldCooldown() {
        return this.shieldCooldown;
    }

    public int getShieldColorHex() {
        if (this.isLunarColor()) {
            return 12172772;
        }
        return switch (this.getShieldElement()) {
            default -> throw new IncompatibleClassChangeError();
            case AQUA -> 7787510;
            case FIRE -> 16746269;
            case NATURE -> 7591680;
        };
    }

    public Vector3f getShieldColorVector3f() {
        if (this.isLunarColor()) {
            return TOGeneralUtils.hexToVector3f(12172772);
        }
        return switch (this.getShieldElement()) {
            default -> throw new IncompatibleClassChangeError();
            case AQUA -> TOGeneralUtils.hexToVector3f(7787510);
            case FIRE -> TOGeneralUtils.hexToVector3f(16746269);
            case NATURE -> TOGeneralUtils.hexToVector3f(7591680);
        };
    }

    private Vector3f getNextPhaseShieldColor() {
        if (this.isPhase(Phase.TRANSITION_1)) {
            return TOGeneralUtils.hexToVector3f(16746269);
        }
        if (this.isPhase(Phase.TRANSITION_2)) {
            return TOGeneralUtils.hexToVector3f(7787510);
        }
        return this.getShieldColorVector3f();
    }

    public int getNextPhaseShieldColorHex() {
        if (this.isPhase(Phase.TRANSITION_1)) {
            return 16746269;
        }
        if (this.isPhase(Phase.TRANSITION_2)) {
            return 7787510;
        }
        return this.getShieldColorHex();
    }

    public boolean isCurrentShieldLayerBroken() {
        if (this.isPhase(Phase.FIRST)) {                // by phase, not by element: the Dungeon Guardian reorders its elements
            return this.isPhase1ShieldLayerBroken();
        }
        if (this.isPhase(Phase.SECOND)) {
            return this.isPhase2ShieldLayerBroken();
        }
        if (this.isPhase(Phase.THIRD)) {
            return this.isPhase3ShieldLayerBroken();
        }
        return true;
    }

    public boolean canBreakShieldLayer() {
        return !this.isCurrentShieldLayerBroken() && !this.isPhaseTransitioning() && this.getShieldAmount() <= this.getMaxShieldValue() * 0.1f;
    }

    public void breakShieldLayer() {
        if (!this.canBreakShieldLayer()) {
            return;
        }
        this.removeElementalShield();
        if (this.isPhase(Phase.FIRST)) {
            this.entityData.set(PHASE1_SHIELD_LAYER_BROKEN, true);
        } else if (this.isPhase(Phase.SECOND)) {
            this.entityData.set(PHASE2_SHIELD_LAYER_BROKEN, true);
        } else if (this.isPhase(Phase.THIRD)) {
            this.entityData.set(PHASE3_SHIELD_LAYER_BROKEN, true);
        }
        this.serverTriggerEvent((byte)2);
    }

    public boolean isPhase1ShieldLayerBroken() {
        return (Boolean)this.entityData.get(PHASE1_SHIELD_LAYER_BROKEN);
    }

    public boolean isPhase2ShieldLayerBroken() {
        return (Boolean)this.entityData.get(PHASE2_SHIELD_LAYER_BROKEN);
    }

    public boolean isPhase3ShieldLayerBroken() {
        return (Boolean)this.entityData.get(PHASE3_SHIELD_LAYER_BROKEN);
    }

    public boolean isRoaring() {
        return (Boolean)this.entityData.get(IS_ROARING);
    }

    public void setRoaring(boolean roaring) {
        this.entityData.set(IS_ROARING, roaring);
    }

    public void setTimedRoaring(int durationTicks, boolean affectSaliva) {
        this.entityData.set(IS_ROARING, true);
        this.roaringTimer = durationTicks;
        this.entityData.set(AFFECT_SALIVA, affectSaliva);
        this.affectSalivaTimer = durationTicks;
    }

    public boolean isChargingBreath() {
        return (Boolean)this.entityData.get(IS_CHARGING_BREATH);
    }

    public void setChargingBreath(boolean charging) {
        this.entityData.set(IS_CHARGING_BREATH, charging);
    }

    public void setTimedBreathCharge(int durationTicks) {
        this.entityData.set(IS_CHARGING_BREATH, true);
        this.breathChargeTimer = durationTicks;
    }

    public boolean isHiddenModel() {
        return (Boolean)this.entityData.get(IS_HIDDEN_MODEL);
    }

    public void setHiddenModel(boolean hidden) {
        this.entityData.set(IS_HIDDEN_MODEL, hidden);
    }

    public void setTimedHiddenModel(int durationTicks) {
        this.entityData.set(IS_HIDDEN_MODEL, true);
        this.hiddenModelTimer = durationTicks;
    }

    public boolean shouldAffectSaliva() {
        return (Boolean)this.entityData.get(AFFECT_SALIVA);
    }

    public void setAffectSaliva(boolean affect) {
        this.entityData.set(AFFECT_SALIVA, affect);
    }

    public boolean isMouthOpen() {
        return (Boolean)this.entityData.get(IS_MOUTH_OPEN);
    }

    public void setMouthOpen(boolean open) {
        this.entityData.set(IS_MOUTH_OPEN, open);
    }

    public void setTimedMouthOpen(int durationTicks) {
        this.entityData.set(IS_MOUTH_OPEN, true);
        this.mouthOpenTimer = durationTicks;
    }

    public void setLockRotation(boolean locked) {
        this.lockRotation = locked;
    }

    public boolean isRotationLocked() {
        return this.lockRotation;
    }

    public void setTimedRotationLock(int durationTicks) {
        this.lockRotation = true;
        this.rotationLockTimer = durationTicks;
    }

    public boolean isOnlyHeadDamageActive() {
        return (Boolean)this.entityData.get(ONLY_HEAD_DAMAGE);
    }

    public void setOnlyHeadDamageActive(boolean active) {
        this.entityData.set(ONLY_HEAD_DAMAGE, active);
        this.refreshDimensions();
    }

    public void setTimedOnlyHeadDamage(int durationTicks) {
        this.entityData.set(ONLY_HEAD_DAMAGE, true);
        this.onlyHeadDamageTimer = durationTicks;
        this.refreshDimensions();
    }

    public boolean isLunarDeathTexture() {
        return (Boolean)this.entityData.get(IS_LUNAR_DEATH_TEXTURE);
    }

    public void setLunarDeathTexture(boolean lunarDeathTexture) {
        this.entityData.set(IS_LUNAR_DEATH_TEXTURE, lunarDeathTexture);
    }

    public void setYRot(float yRot) {
        if (!this.lockRotation) {
            super.setYRot(yRot);
        }
    }

    public void setXRot(float xRot) {
        if (!this.lockRotation) {
            super.setXRot(xRot);
        }
    }

    public float getShieldDamageCap() {
        return 40.0f;
    }

    public float getHealthDamageCap() {
        return 50.0f;
    }

    @Override
    public float getDamageCap(DamageSource source) {
        return this.getHealthDamageCap();
    }

    public int getDevourCooldown() {
        return this.devourCooldown;
    }

    public boolean isDevourOnCooldown() {
        return this.devourCooldown > 0;
    }

    public void putDevourOnCooldown(boolean wasInterrupted) {
        this.devourCooldown = wasInterrupted ? 1800 : 600;
    }

    public void setDevourCooldown(int ticks) {
        this.devourCooldown = ticks;
    }

    private void tickDevourCooldown() {
        if (this.devourCooldown > 0) {
            --this.devourCooldown;
        }
    }

    public boolean isDevourInterrupted() {
        return (Boolean)this.entityData.get(IS_DEVOUR_INTERRUPTED);
    }

    public void setDevourInterrupted(boolean interrupted) {
        this.entityData.set(IS_DEVOUR_INTERRUPTED, interrupted);
    }

    public boolean canInterruptDevour() {
        return (Boolean)this.entityData.get(CAN_INTERRUPT_DEVOUR);
    }

    public void setCanInterruptDevour(boolean canInterrupt) {
        this.entityData.set(CAN_INTERRUPT_DEVOUR, canInterrupt);
    }

    public void setTimedDevourInterruptWindow(int durationTicks) {
        this.entityData.set(CAN_INTERRUPT_DEVOUR, true);
        this.devourInterruptWindowTimer = durationTicks;
    }

    public int getSuccessfulDevours() {
        return (Integer)this.entityData.get(SUCCESSFUL_DEVOURS);
    }

    public void setSuccessfulDevours(int count) {
        this.entityData.set(SUCCESSFUL_DEVOURS, count);
    }

    public void incrementSuccessfulDevours() {
        this.setSuccessfulDevours(this.getSuccessfulDevours() + 1);
    }

    public float getDevourScaledPostAttack(float damage) {
        int devours = this.getSuccessfulDevours();
        return damage * (1.0f + (float)devours * 0.5f);
    }

    public boolean isDevourActive() {
        return (Boolean)this.entityData.get(IS_DEVOUR_ACTIVE);
    }

    public void setDevourActive(boolean active) {
        this.entityData.set(IS_DEVOUR_ACTIVE, active);
    }

    public void setTimedDevourActive(int durationTicks) {
        this.entityData.set(IS_DEVOUR_ACTIVE, true);
        this.devourActiveTimer = durationTicks;
    }

    public int getMiniUltimateCooldown() {
        return this.miniUltimateCooldown;
    }

    public boolean isMiniUltimateOnCooldown() {
        return this.miniUltimateCooldown > 0;
    }

    public void putMiniUltimateOnCooldown() {
        this.miniUltimateCooldown = 1200;
    }

    public void setMiniUltimateCooldown(int ticks) {
        this.miniUltimateCooldown = ticks;
    }

    public boolean hasShownMiniUltimateWarning() {
        return this.hasShownMiniUltimateWarning;
    }

    public void setHasShownMiniUltimateWarning(boolean value) {
        this.hasShownMiniUltimateWarning = value;
    }

    public int getDelugeBeneathHeavensCooldown() {
        return this.delugeBeneathHeavensCooldown;
    }

    public boolean isDelugeBeneathHeavensOnCooldown() {
        return this.delugeBeneathHeavensCooldown > 0;
    }

    public void putDelugeBeneathHeavensOnCooldown() {
        this.delugeBeneathHeavensCooldown = 1200;
    }

    public void setDelugeBeneathHeavensCooldown(int ticks) {
        this.delugeBeneathHeavensCooldown = ticks;
    }

    public int getBurrowStrikeCooldown() {
        return this.burrowStrikeCooldown;
    }

    public boolean isBurrowStrikeOnCooldown() {
        return this.burrowStrikeCooldown > 0;
    }

    public void putBurrowStrikeOnCooldown() {
        this.burrowStrikeCooldown = 600;
    }

    public void setBurrowStrikeCooldown(int ticks) {
        this.burrowStrikeCooldown = ticks;
    }

    public int getTracingLaserBreathCooldown() {
        return this.tracingLaserBreathCooldown;
    }

    public boolean isTracingLaserBreathOnCooldown() {
        return this.tracingLaserBreathCooldown > 0;
    }

    public void putTracingLaserBreathOnCooldown() {
        this.tracingLaserBreathCooldown = 600;
    }

    public void setTracingLaserBreathCooldown(int ticks) {
        this.tracingLaserBreathCooldown = ticks;
    }

    public void setTimedLunarColor(int constantDuration, int flickerDuration) {
        this.lunarConstantDuration = constantDuration;
        this.lunarFlickerDuration = flickerDuration;
        this.lunarElapsed = 0;
        this.lunarActive = true;
        this.entityData.set(IS_LUNAR_COLOR, false);
        this.entityData.set(LUNAR_FLICKER_TICK, 0);
    }

    public void interruptLunarColor(int interruptFlickerDuration) {
        this.lunarConstantDuration = 0;
        this.lunarFlickerDuration = interruptFlickerDuration;
        this.lunarElapsed = 0;
        this.lunarActive = true;
        this.entityData.set(IS_LUNAR_COLOR, false);
        this.entityData.set(LUNAR_FLICKER_TICK, 0);
    }

    public void stopLunarColor() {
        this.lunarActive = false;
        this.lunarElapsed = 0;
        this.entityData.set(IS_LUNAR_COLOR, false);
        this.entityData.set(LUNAR_FLICKER_TICK, -1);
    }

    public boolean isLunarColor() {
        return (Boolean)this.entityData.get(IS_LUNAR_COLOR);
    }

    public int getLunarFlickerTick() {
        return (Integer)this.entityData.get(LUNAR_FLICKER_TICK);
    }

    private void tickLunarColorSystem() {
        boolean isLunar;
        int halfFlicker = this.lunarFlickerDuration / 2;
        int totalDuration = this.lunarFlickerDuration + this.lunarConstantDuration;
        if (this.lunarConstantDuration == 0) {
            isLunar = this.lunarElapsed % 2 == 0;
        } else if (this.lunarElapsed < halfFlicker) {
            isLunar = this.lunarElapsed % 2 == 0;
        } else if (this.lunarElapsed < halfFlicker + this.lunarConstantDuration) {
            isLunar = true;
        } else if (this.lunarElapsed < totalDuration) {
            int flickerOffset = this.lunarElapsed - (halfFlicker + this.lunarConstantDuration);
            isLunar = flickerOffset % 2 == 0;
        } else {
            this.lunarActive = false;
            this.entityData.set(IS_LUNAR_COLOR, false);
            this.entityData.set(LUNAR_FLICKER_TICK, -1);
            return;
        }
        this.entityData.set(IS_LUNAR_COLOR, isLunar);
        this.entityData.set(LUNAR_FLICKER_TICK, this.lunarElapsed);
        ++this.lunarElapsed;
    }

    public boolean isEmissiveEnabled() {
        return (Boolean)this.entityData.get(IS_EMISSIVE_ENABLED);
    }

    public void setEmissiveEnabled(boolean enabled) {
        this.entityData.set(IS_EMISSIVE_ENABLED, enabled);
    }

    public void setTimedEmissiveOff(int constantDuration, int flickerDuration) {
        this.emissiveOffConstantDuration = constantDuration;
        this.emissiveOffFlickerDuration = flickerDuration;
        this.emissiveOffElapsed = 0;
        this.emissiveOffActive = true;
        this.entityData.set(IS_EMISSIVE_ENABLED, true);
    }

    public void interruptEmissiveOff(int interruptFlickerDuration) {
        this.emissiveOffConstantDuration = 0;
        this.emissiveOffFlickerDuration = interruptFlickerDuration;
        this.emissiveOffElapsed = 0;
        this.emissiveOffActive = true;
        this.entityData.set(IS_EMISSIVE_ENABLED, true);
    }

    public void stopEmissiveOff() {
        this.emissiveOffActive = false;
        this.emissiveOffElapsed = 0;
        this.entityData.set(IS_EMISSIVE_ENABLED, true);
    }

    private void tickEmissiveOffSystem() {
        boolean emissiveEnabled;
        int halfFlicker = this.emissiveOffFlickerDuration / 2;
        int totalDuration = this.emissiveOffFlickerDuration + this.emissiveOffConstantDuration;
        if (this.emissiveOffConstantDuration == 0) {
            emissiveEnabled = this.emissiveOffElapsed % 2 == 0;
        } else if (this.emissiveOffElapsed < halfFlicker) {
            emissiveEnabled = this.emissiveOffElapsed % 2 == 0;
        } else if (this.emissiveOffElapsed < halfFlicker + this.emissiveOffConstantDuration) {
            emissiveEnabled = false;
        } else if (this.emissiveOffElapsed < totalDuration) {
            int flickerOffset = this.emissiveOffElapsed - halfFlicker - this.emissiveOffConstantDuration;
            emissiveEnabled = flickerOffset % 2 == 0;
        } else {
            this.emissiveOffActive = false;
            this.entityData.set(IS_EMISSIVE_ENABLED, true);
            return;
        }
        this.entityData.set(IS_EMISSIVE_ENABLED, emissiveEnabled);
        ++this.emissiveOffElapsed;
    }

    public void setHomePos(BlockPos homePos) {
        this.entityData.set(HOME_POS, homePos);
    }

    public BlockPos getHomePos() {
        return (BlockPos)this.entityData.get(HOME_POS);
    }

    public float getStoredYRot() {
        return ((Float)this.entityData.get(STORED_YROT)).floatValue();
    }

    public void setStoredYRot(float yRot) {
        this.entityData.set(STORED_YROT, Float.valueOf(yRot));
    }

    public int getDifficulty() {
        return (Integer)this.entityData.get(DIFFICULTY);
    }

    public void setDifficulty(int difficulty) {
        this.entityData.set(DIFFICULTY, difficulty);
    }

    public boolean isHardMode() {
        return this.getDifficulty() == 1;
    }

    public boolean isOverdoseMode() {
        return this.getDifficulty() == 2;
    }

    private void applyDifficultyModifiers() {
        if (this.isHardMode()) {
            AttributeInstance spellPowerAttribute;
            AttributeInstance damageAttribute;
            AttributeInstance healthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttribute != null && !healthAttribute.hasModifier(HARD_HEALTH_MODIFIER)) {
                healthAttribute.addPermanentModifier(HARD_HEALTH_MODIFIER);
                this.setHealth(this.getMaxHealth());
            }
            if ((damageAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE)) != null && !damageAttribute.hasModifier(HARD_DAMAGE_MODIFIER)) {
                damageAttribute.addPermanentModifier(HARD_DAMAGE_MODIFIER);
            }
            if ((spellPowerAttribute = this.getAttribute((Attribute)AttributeRegistry.SPELL_POWER.get())) != null && !spellPowerAttribute.hasModifier(HARD_SPELL_POWER_MODIFIER)) {
                spellPowerAttribute.addPermanentModifier(HARD_SPELL_POWER_MODIFIER);
            }
        } else if (this.isOverdoseMode()) {
            AttributeInstance spellPowerAttribute;
            AttributeInstance damageAttribute;
            AttributeInstance healthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttribute != null && !healthAttribute.hasModifier(APOTH_HEALTH_MODIFIER)) {
                healthAttribute.addPermanentModifier(APOTH_HEALTH_MODIFIER);
                this.setHealth(this.getMaxHealth());
            }
            if ((damageAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE)) != null && !damageAttribute.hasModifier(APOTH_DAMAGE_MODIFIER)) {
                damageAttribute.addPermanentModifier(APOTH_DAMAGE_MODIFIER);
            }
            if ((spellPowerAttribute = this.getAttribute((Attribute)AttributeRegistry.SPELL_POWER.get())) != null && !spellPowerAttribute.hasModifier(APOTH_SPELL_POWER_MODIFIER)) {
                spellPowerAttribute.addPermanentModifier(APOTH_SPELL_POWER_MODIFIER);
            }
        }
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag dataTag) {
        this.setHomePos(this.blockPosition());
        if (this.isHardMode() || this.isOverdoseMode()) {
            this.applyDifficultyModifiers();
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, dataTag);
    }

    protected void registerGoals() {
        this.targetSelector.addGoal(1, (Goal)new ZaevorathHurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(2, (Goal)new ZaevorathNearestTargetGoal(this, Player.class, true));
        this.combatGoalInstance = (ZaevorathAttackGoal)new ZaevorathAttackGoal(this, 1.0, 15, 30, 50.0f).setComboChance(1.0f).setMeleeBias(1.0f, 1.0f).setMeleeAttackInverval(30, 50).setAllowFleeing(false).setSpellQuality(0.3f, 0.5f).setSpells(List.of(), List.of(), List.of(), List.of());
        this.goalSelector.addGoal(1, (Goal)this.combatGoalInstance);
        this.goalSelector.addGoal(8, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 20.0f));
    }

    public void tick() {
        super.tick();
        this.passiveTick();
        if (this.isSpawning()) {
            --this.spawnAnimTick;
            int elapsed = 135 - this.spawnAnimTick;
            this.handleSpawnAnimationKeyframes(elapsed);
        }
        if (this.isDevourInterrupted()) {
            ++this.devourInterruptionElapsed;
            this.handleDevourInterruptionKeyframes(this.devourInterruptionElapsed);
            if (this.devourInterruptionElapsed >= 50) {
                this.setDevourInterrupted(false);
                this.devourInterruptionElapsed = 0;
            }
        }
        float phaseOneThreshold = this.getPhaseOneHealthThreshold();
        float phaseTwoThreshold = this.getPhaseTwoHealthThreshold();
        if (!this.level().isClientSide) {
            if (this.isPhase(Phase.FIRST)) {
                if (this.getHealth() <= phaseOneThreshold) {
                    if (!this.isDeadOrDying()) {
                        this.setHealth(phaseOneThreshold);
                    }
                    if (this.combatGoalInstance != null) {
                        this.combatGoalInstance.forceStopAttack();
                    }
                    this.setPhase(Phase.TRANSITION_1);
                    this.setHiddenModel(false);
                    this.transitionTime = 135;
                    this.transitionElapsed = 0;
                    this.triggerPhaseChangeAnimation();
                    this.hasShownWrongElementWarning = false;
                    this.hasShownAbsorbWarning = false;
                    this.hasShownShieldLayerAvailableWarning = false;
                    this.hasShownShieldDepletedWarning = false;
                    this.hasShownMiniUltimateWarning = false;
                    this.setOnlyHeadDamageActive(false);
                    ZaevorathAttackHelper.clearZaevorathEntitiesInRange(this);
                    this.playSound((SoundEvent)LabSounds.BOSS_BREAK.get(), 4.0f, 1.0f);
                    LabMessages.sendBossBreakToRange(this, 0.5f, 64.0);
                }
            } else if (this.isPhase(Phase.TRANSITION_1)) {
                ++this.transitionElapsed;
                this.handlePhaseTransitionKeyframes(this.transitionElapsed);
                if (this.transitionElapsed % 3 == 0) {
                    float firstThreshold = 67.5f;
                    if ((float)this.transitionElapsed < firstThreshold) {
                        LabMessages.sendBossMessageToRange(this, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.transition_fire.1"), TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f), 100, 32.0, false);
                    } else {
                        LabMessages.sendBossMessageToRange(this, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.transition_fire.2"), TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f), 100, 32.0, false);
                    }
                }
                if (this.transitionElapsed >= 135) {
                    this.setPhase(Phase.SECOND);
                    this.setElementalShield(ShieldElement.FIRE, this.getMaxShieldValue());
                    this.setMiniUltimateCooldown(600);
                    if (this.combatGoalInstance != null) {
                        this.combatGoalInstance.setNextAttack(ZaevorathAttackGoal.AttackType.SWEEPING_LASER_BREATH);
                    }
                    this.putTracingLaserBreathOnCooldown();
                }
            } else if (this.isPhase(Phase.SECOND)) {
                if (this.getHealth() <= phaseTwoThreshold) {
                    if (!this.isDeadOrDying()) {
                        this.setHealth(phaseTwoThreshold);
                    }
                    if (this.combatGoalInstance != null) {
                        this.combatGoalInstance.forceStopAttack();
                    }
                    this.setPhase(Phase.TRANSITION_2);
                    this.setHiddenModel(false);
                    this.transitionTime = 135;
                    this.transitionElapsed = 0;
                    this.triggerPhaseChangeAnimation();
                    this.hasShownWrongElementWarning = false;
                    this.hasShownAbsorbWarning = false;
                    this.hasShownShieldLayerAvailableWarning = false;
                    this.hasShownShieldDepletedWarning = false;
                    this.hasShownMiniUltimateWarning = false;
                    this.setOnlyHeadDamageActive(false);
                    ZaevorathAttackHelper.clearZaevorathEntitiesInRange(this);
                    this.playSound((SoundEvent)LabSounds.BOSS_BREAK.get(), 4.0f, 1.0f);
                    LabMessages.sendBossBreakToRange(this, 0.5f, 64.0);
                }
            } else if (this.isPhase(Phase.TRANSITION_2)) {
                ++this.transitionElapsed;
                this.handlePhaseTransitionKeyframes(this.transitionElapsed);
                if (this.transitionElapsed % 3 == 0) {
                    float firstThreshold = 67.5f;
                    if ((float)this.transitionElapsed < firstThreshold) {
                        LabMessages.sendBossMessageToRange(this, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.transition_aqua.1"), TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f), 100, 32.0, false);
                    } else {
                        LabMessages.sendBossMessageToRange(this, (Component)Component.translatable((String)"entity.traveloptics.message.zaevorath.transition_aqua.2"), TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f), 100, 32.0, false);
                    }
                }
                if (this.transitionElapsed >= 135) {
                    this.setPhase(Phase.THIRD);
                    this.setElementalShield(ShieldElement.AQUA, this.getMaxShieldValue());
                    this.setMiniUltimateCooldown(600);
                    if (this.combatGoalInstance != null) {
                        this.combatGoalInstance.setNextAttack(ZaevorathAttackGoal.AttackType.DELUGE_BENEATH_THE_HEAVENS);
                    }
                    this.putDelugeBeneathHeavensOnCooldown();
                }
            } else if (this.isPhase(Phase.THIRD)) {
                // empty if block
            }
        }
    }

    private void passiveTick() {
        this.bossEvent.setProgress(this.getPhaseHealthProgress());
        this.bossEvent1.setProgress(this.getPhaseShieldProgress());
        if (!this.level().isClientSide && this.tickCount % 2 == 0) {
            this.forceNoRide();
            this.returnHomeHandler.tick(this, this.getHomePos());
        }
        if (!this.level().isClientSide && this.tickCount % 5 == 0) {
            this.antiCheatHealingHandler.tick(this);
        }
        ZaevorathAntiCheeseHandler.tick(this);
        this.containmentHandler.tick(this);
        this.tickDevourCooldown();
        this.tickNoFlyZone();
        this.tickHitboxForcefield();
        if (this.lunarActive) {
            this.tickLunarColorSystem();
        }
        if (this.emissiveOffActive) {
            this.tickEmissiveOffSystem();
        }
        if (this.miniUltimateCooldown > 0) {
            --this.miniUltimateCooldown;
        }
        if (this.delugeBeneathHeavensCooldown > 0) {
            --this.delugeBeneathHeavensCooldown;
        }
        if (this.burrowStrikeCooldown > 0) {
            --this.burrowStrikeCooldown;
        }
        if (this.tracingLaserBreathCooldown > 0) {
            --this.tracingLaserBreathCooldown;
        }
        if (this.shieldCooldown > 0) {
            --this.shieldCooldown;
        }
        if (this.currentAnimationLength > 0) {
            --this.currentAnimationLength;
        }
        if (this.roaringTimer > 0) {
            --this.roaringTimer;
            if (this.roaringTimer == 0) {
                this.entityData.set(IS_ROARING, false);
            }
        }
        if (this.affectSalivaTimer > 0) {
            --this.affectSalivaTimer;
            if (this.affectSalivaTimer == 0) {
                this.entityData.set(AFFECT_SALIVA, false);
            }
        }
        if (this.mouthOpenTimer > 0) {
            --this.mouthOpenTimer;
            if (this.mouthOpenTimer == 0) {
                this.entityData.set(IS_MOUTH_OPEN, false);
            }
        }
        if (this.breathChargeTimer > 0) {
            --this.breathChargeTimer;
            if (this.breathChargeTimer == 0) {
                this.entityData.set(IS_CHARGING_BREATH, false);
            }
        }
        if (this.hiddenModelTimer > 0) {
            --this.hiddenModelTimer;
            if (this.hiddenModelTimer == 0) {
                this.entityData.set(IS_HIDDEN_MODEL, false);
            }
        }
        if (this.rotationLockTimer > 0) {
            --this.rotationLockTimer;
            if (this.rotationLockTimer == 0) {
                this.lockRotation = false;
            }
        }
        if (this.devourInterruptWindowTimer > 0) {
            --this.devourInterruptWindowTimer;
            if (this.devourInterruptWindowTimer == 0) {
                this.entityData.set(CAN_INTERRUPT_DEVOUR, false);
            }
        }
        if (this.onlyHeadDamageTimer > 0) {
            --this.onlyHeadDamageTimer;
            if (this.onlyHeadDamageTimer == 0) {
                this.entityData.set(ONLY_HEAD_DAMAGE, false);
                this.refreshDimensions();
            }
        }
        if (this.devourActiveTimer > 0) {
            --this.devourActiveTimer;
            if (this.devourActiveTimer == 0) {
                this.entityData.set(IS_DEVOUR_ACTIVE, false);
            }
        }
        if (this.antiMagicCooldown > 0) {
            --this.antiMagicCooldown;
        }
        if (!this.level().isClientSide) {
            if (this.isPhase(Phase.FIRST)) {
                if (!this.isPhase1ShieldLayerBroken()) {
                    this.bossEvent.setRenderType(8);
                    this.bossEvent1.setRenderType(9);
                } else {
                    this.bossEvent.setRenderType(2);
                    this.bossEvent1.setRenderType(3);
                }
            } else if (this.isPhase(Phase.SECOND)) {
                if (!this.isPhase2ShieldLayerBroken()) {
                    this.bossEvent.setRenderType(8);
                    this.bossEvent1.setRenderType(9);
                } else {
                    this.bossEvent.setRenderType(4);
                    this.bossEvent1.setRenderType(5);
                }
            } else if (this.isPhase(Phase.THIRD)) {
                if (!this.isPhase3ShieldLayerBroken()) {
                    this.bossEvent.setRenderType(8);
                    this.bossEvent1.setRenderType(9);
                } else {
                    this.bossEvent.setRenderType(6);
                    this.bossEvent1.setRenderType(7);
                }
            }
        }
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime == 1) {
            this.setPhase(Phase.DEATH);
            if (this.combatGoalInstance != null) {
                this.combatGoalInstance.forceStopAttack();
            }
            ZaevorathAttackHelper.clearZaevorathEntitiesInRange(this);
            this.playAnimForZaevorath("zaevorath_death", 136);
        }
        if (this.deathTime == 10 && !this.level().isClientSide && !this.collectedLoot) {
            this.populateDeathLootForZaevorath();
        }
        this.handleDeathKeyframes(this.deathTime);
        if (this.deathTime >= 136) {
            if (!this.level().isClientSide) {
                if (!this.deathItems.isEmpty()) {
                    ItemStack currentStack = ItemStack.EMPTY;
                    while (!this.deathItems.isEmpty() || !currentStack.isEmpty()) {
                        if (currentStack.isEmpty()) {
                            currentStack = this.deathItems.remove(0);
                        }
                        if (currentStack.getCount() <= 0) continue;
                        ItemStack one = currentStack.copy();
                        one.setCount(1);
                        currentStack.shrink(1);
                        this.spawnAtLocation(one);
                    }
                }
                LabMessages.sendChallengeCompleteToRange(this, (Component)Component.translatable((String)"gui.overlay.traveloptics.challenge_complete.challenge"), (Component)Component.translatable((String)"gui.overlay.traveloptics.challenge_complete.complete"), this.tickCount, 12172772, 200, 64.0);
            }
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        Entity directEntity;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (this.isSpawning() || this.isPhaseTransitioning() || this.isDevourActive()) {
            return false;
        }
        if (this.isOnlyHeadDamageActive() && !((directEntity = source.getDirectEntity()) instanceof ZaevorathHeadEntity)) {
            return false;
        }
        if (ZaevorathShieldInteractionRegistry.isEnvironmentalDamage(source)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null) {
            float distance = attacker.distanceTo(this);
            if (distance > 30.0f) {
                return false;
            }
            if (distance > 24.0f) {
                float delta = (distance - 24.0f) / 6.0f;
                amount *= Mth.clampedLerp((float)1.0f, (float)0.0f, (float)delta);
            }
        }
        this.containmentHandler.onBossDamaged(this, source);
        if (source.is(TravelopticsTags.IGNORES_ZAEVORATH_SHIELDS)) {
            return super.hurt(source, amount);
        }
        if (this.hasShield()) {
            float overflowDamage;
            ShieldElement currentShield;
            float shieldDamage;
            float baseShieldDamage = Math.min(this.getShieldDamageCap(), amount);
            boolean shieldOnCooldown = this.isShieldOnCooldown();
            float f = shieldDamage = shieldOnCooldown ? baseShieldDamage * 0.029999971f : baseShieldDamage;
            if (!shieldOnCooldown) {
                this.triggerShieldCooldown();
            }
            if (ZaevorathShieldInteractionRegistry.canDamageShield(currentShield = this.getShieldElement(), source)) {
                float overflowDamage2;
                float preShieldAmount = this.getShieldAmount();
                this.removeShieldAmount(shieldDamage);
                if (this.canBreakShieldLayer()) {
                    this.handleShieldLayerBreakMessage();
                }
                if (this.getShieldAmount() <= 0.0f && (overflowDamage2 = shieldDamage - preShieldAmount) > 0.0f) {
                    if (ZaevorathShieldInteractionRegistry.canDamageHealth(source)) {
                        return super.hurt(source, this.applyShieldLayerReduction(overflowDamage2));
                    }
                    return super.hurt(source, this.applyShieldLayerReduction(overflowDamage2 * 0.3f));
                }
                super.hurt(source, 0.0f);
                return true;
            }
            if (ZaevorathShieldInteractionRegistry.canHealShield(currentShield, source)) {
                this.addShieldAmount(shieldDamage);
                this.handleAbsorbMessage();
                return false;
            }
            float wrongElementDamage = shieldDamage * 0.3f;
            float preShieldAmount = this.getShieldAmount();
            this.removeShieldAmount(wrongElementDamage);
            this.handleWrongElementMessage();
            if (this.canBreakShieldLayer()) {
                this.handleShieldLayerBreakMessage();
            }
            if (this.getShieldAmount() <= 0.0f && (overflowDamage = wrongElementDamage - preShieldAmount) > 0.0f) {
                if (ZaevorathShieldInteractionRegistry.canDamageHealth(source)) {
                    return super.hurt(source, this.applyShieldLayerReduction(overflowDamage));
                }
                return super.hurt(source, this.applyShieldLayerReduction(overflowDamage * 0.3f));
            }
            super.hurt(source, 0.0f);
            return true;
        }
        boolean isHeadHit = source.getDirectEntity() instanceof ZaevorathHeadEntity;
        if (isHeadHit) {
            ShieldElement currentShield = this.getShieldElement();
            if (ZaevorathShieldInteractionRegistry.canHealShield(currentShield, source)) {
                this.heal(amount);
                this.handleAbsorbMessage();
                return false;
            }
            if (ZaevorathShieldInteractionRegistry.canDamageShield(currentShield, source)) {
                return super.hurt(source, this.applyShieldLayerReduction(amount));
            }
        }
        if (ZaevorathShieldInteractionRegistry.canDamageHealth(source)) {
            return super.hurt(source, this.applyShieldLayerReduction(amount));
        }
        if (this.hasShownShieldLayerAvailableWarning) {
            this.handleShieldDepletedMessage();
        }
        return super.hurt(source, this.applyShieldLayerReduction(amount * 0.3f));
    }

    private float applyShieldLayerReduction(float damage) {
        if (this.isCurrentShieldLayerBroken()) {
            return damage;
        }
        return damage * 0.3f;
    }

    private void handleWrongElementMessage() {
        String key;
        ShieldElement currentShield = this.getShieldElement();
        int color = TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f);
        switch (currentShield) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case NATURE: {
                String string = "entity.traveloptics.message.zaevorath.wrong_element_nature";
                break;
            }
            case FIRE: {
                String string = "entity.traveloptics.message.zaevorath.wrong_element_fire";
                break;
            }
            case AQUA: {
                String string = key = "entity.traveloptics.message.zaevorath.wrong_element_aqua";
            }
        }
        if (!this.hasShownWrongElementWarning) {
            LabMessages.sendBossMessageToRange(this, (Component)Component.empty(), color, 160, 32.0, false);
            this.hasShownWrongElementWarning = true;
        } else if (this.getRandom().nextFloat() < 0.01f) {
            TOGeneralUtils.notifyPlayersInRange(this, (Component)Component.empty(), 32.0);
        }
    }

    private void handleAbsorbMessage() {
        String key;
        ShieldElement currentShield = this.getShieldElement();
        int color = TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f);
        switch (currentShield) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case NATURE: {
                String string = "entity.traveloptics.message.zaevorath.absorb_nature";
                break;
            }
            case FIRE: {
                String string = "entity.traveloptics.message.zaevorath.absorb_fire";
                break;
            }
            case AQUA: {
                String string = key = "entity.traveloptics.message.zaevorath.absorb_aqua";
            }
        }
        if (!this.hasShownAbsorbWarning) {
            LabMessages.sendBossMessageToRange(this, (Component)Component.empty(), color, 160, 32.0, false);
            this.hasShownAbsorbWarning = true;
        } else if (this.getRandom().nextFloat() < 0.01f) {
            TOGeneralUtils.notifyPlayersInRange(this, (Component)Component.empty(), 32.0);
        }
    }

    private void handleShieldLayerBreakMessage() {
        int color = TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f);
        MutableComponent message = Component.translatable((String)"entity.traveloptics.message.zaevorath.shield_layer_break_available");
        if (!this.hasShownShieldLayerAvailableWarning) {
            LabMessages.sendBossMessageToRange(this, (Component)message, color, 160, 32.0, false);
            this.hasShownShieldLayerAvailableWarning = true;
        } else if (this.getRandom().nextFloat() < 0.01f) {
            TOGeneralUtils.notifyPlayersInRange(this, (Component)message, 32.0);
        }
    }

    private void handleShieldDepletedMessage() {
        int color = TravelopticsColors.rgbToARGB(this.getShieldColorHex(), 0.5f);
        MutableComponent message = Component.translatable((String)"entity.traveloptics.message.zaevorath.shield_depleted");
        if (!this.hasShownShieldDepletedWarning) {
            LabMessages.sendBossMessageToRange(this, (Component)message, color, 160, 32.0, false);
            this.hasShownShieldDepletedWarning = true;
        } else if (this.getRandom().nextFloat() < 0.05f) {
            TOGeneralUtils.notifyPlayersInRange(this, (Component)message, 32.0);
        }
    }

    public void onAntiMagic(MagicData magicData) {
        if (this.antiMagicCooldown > 0) {
            return;
        }
        this.antiMagicCooldown = 40;
        if (this.canInterruptDevour()) {
            this.forceStopDevour();
            this.playSound((SoundEvent)LabSounds.BOSS_BREAK.get(), 4.0f, 1.0f);
            LabMessages.sendBossBreakToRange(this, 1.0f, 64.0);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.03f, 5, 0, 2, false);
        } else if (this.canBreakShieldLayer()) {
            this.breakShieldLayer();
            this.playSound((SoundEvent)LabSounds.BOSS_BREAK.get(), 4.0f, 1.0f);
            this.setTimedEmissiveOff(2, 8);
            LabMessages.sendBossBreakToRange(this, 0.5f, 64.0);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.03f, 5, 0, 2, false);
        }
    }

    protected void dropFromLootTable(DamageSource damageSource, boolean b) {
    }

    private void populateDeathLootForZaevorath() {
        ResourceLocation resourcelocation = this.getLootTable();
        DamageSource damageSource = this.getLastDamageSource();
        if (damageSource != null) {
            LootTable loottable = this.level().getServer().getLootData().getLootTable(resourcelocation);
            LootParams.Builder lootparamsbuilder = new LootParams.Builder((ServerLevel)this.level()).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.DAMAGE_SOURCE, damageSource).withOptionalParameter(LootContextParams.KILLER_ENTITY, damageSource.getEntity()).withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, damageSource.getDirectEntity());
            if (this.lastHurtByPlayer != null) {
                lootparamsbuilder = lootparamsbuilder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, this.lastHurtByPlayer).withLuck(this.lastHurtByPlayer.getLuck());
            }
            LootParams lootparams = lootparamsbuilder.create(LootContextParamSets.ENTITY);
            loottable.getRandomItems(lootparams, this.getLootTableSeed(), this.deathItems::add);
            if (this.isHardMode()) {
                loottable.getRandomItems(lootparams, this.getLootTableSeed() + 1L, this.deathItems::add);
            } else if (this.isOverdoseMode()) {
                loottable.getRandomItems(lootparams, this.getLootTableSeed() + 1L, this.deathItems::add);
                int currentCount = this.deathItems.size();
                int bonusCount = Math.max(1, (int)Math.ceil((double)currentCount * 0.25));
                ArrayList bonusLoot = new ArrayList();
                loottable.getRandomItems(lootparams, this.getLootTableSeed() + 2L, bonusLoot::add);
                for (int i = 0; i < Math.min(bonusCount, bonusLoot.size()); ++i) {
                    this.deathItems.add((ItemStack)bonusLoot.get(i));
                }
            }
            this.collectedLoot = true;
        }
    }

    public ItemEntity spawnAtLocation(ItemStack stack) {
        ItemEntity itementity = this.spawnAtLocation(stack, 0.0f);
        if (itementity != null) {
            itementity.setDeltaMovement(itementity.getDeltaMovement().multiply(0.0, 1.5, 0.0));
            itementity.setGlowingTag(true);
            itementity.setExtendedLifetime();
        }
        return itementity;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> pKey) {
        super.onSyncedDataUpdated(pKey);
        if (ONLY_HEAD_DAMAGE.equals(pKey)) {
            this.refreshDimensions();
        }
    }

    public boolean canBeAffected(MobEffectInstance effectInstance) {
        return TravelopticsTags.EFFECTIVE_FOR_ZAEVORATH_LOOKUP.contains(effectInstance.getEffect()) && super.canBeAffected(effectInstance);
    }

    public boolean isAlliedTo(Entity pEntity) {
        return super.isAlliedTo(pEntity) || pEntity.getType().is(TravelopticsTags.TEAM_ZAEVORATH);
    }

    public boolean canBeCollidedWith() {
        if (this.combatGoalInstance != null && this.combatGoalInstance.isCurrentAttack(ZaevorathAttackGoal.AttackType.BURROWED_STRIKE)) {
            return false;
        }
        return super.canBeCollidedWith();
    }

    public EntityDimensions getDimensions(Pose pose) {
        if (this.isOnlyHeadDamageActive()) {
            return EntityDimensions.fixed((float)0.1f, (float)0.1f);
        }
        return super.getDimensions(pose);
    }

    public boolean canFreeze() {
        return false;
    }

    public void setSecondsOnFire(int pSeconds) {
    }

    public boolean isOnFire() {
        return false;
    }

    public boolean canBreatheUnderwater() {
        return true;
    }

    public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
        return false;
    }

    public boolean removeWhenFarAway(double p_21542_) {
        return false;
    }

    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    protected boolean canRide(Entity p_31508_) {
        return false;
    }

    public boolean startRiding(Entity entity) {
        return false;
    }

    public boolean startRiding(Entity entity, boolean force) {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean ignoreExplosion() {
        return true;
    }

    public boolean isPushedByFluid() {
        return false;
    }

    protected boolean isImmobile() {
        return this.isPhaseTransitioning() || this.isSpawning() || this.isDevourInterrupted() || super.isImmobile();
    }

    public boolean isInvulnerable() {
        return this.isDevourActive() || this.isSpawning() || this.isPhaseTransitioning() || super.isInvulnerable();
    }

    public void knockback(double strength, double x, double z) {
    }

    public void push(Entity entity) {
    }

    public void setDeltaMovement(Vec3 motion) {
        super.setDeltaMovement(Vec3.ZERO);
    }

    public void move(MoverType type, Vec3 pos) {
        if (type == MoverType.PISTON) {
            return;
        }
        super.move(type, pos);
    }

    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity current = this.getTarget();
        if (this.isDevourActive() && current != null && current.isAlive() && !current.isRemoved() && target != current) {
            return;
        }
        super.setTarget(target);
    }

    public boolean isValidPlayerTarget(Player player) {
        return player.isAlive() && !player.isRemoved() && !player.isCreative() && !player.isSpectator();
    }

    @Nullable
    public Player findNearestValidPlayer() {
        var players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0), this::isValidPlayerTarget);
        Player nearest = null;
        double nearestDistance = 1024.0;
        for (Player player : players) {
            double distance = this.distanceToSqr(player);
            if (!(distance < nearestDistance)) continue;
            nearestDistance = distance;
            nearest = player;
        }
        return nearest;
    }

    private void tickNoFlyZone() {
        if (!this.level().isClientSide && this.tickCount % 2 == 0) {
            var nearbyPlayers = this.level().getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(32.0));
            for (ServerPlayer player : nearbyPlayers) {
                if (player.distanceTo(this) > 32.0f || player.isCreative() || player.isSpectator()) continue;
                if (player.isFallFlying()) {
                    player.stopFallFlying();
                }
                if (!player.getAbilities().flying) continue;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }
    }

    private void tickHitboxForcefield() {
        if (this.isOnlyHeadDamageActive()) {
            return;
        }
        if (!this.level().isClientSide && this.tickCount % 2 == 0) {
            var overlapping = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
            for (LivingEntity entity : overlapping) {
                Player player;
                boolean isSpectator = entity instanceof Player && (player = (Player)entity).isSpectator();
                boolean isExempt = entity == this || isSpectator;
                if (isExempt) continue;
                Vec3 diff = entity.position().subtract(this.position());
                if (diff.x == 0.0 && diff.z == 0.0) {
                    diff = new Vec3(0.1, diff.y, 0.1);
                }
                if (this.getTarget() != null) {
                    Vec3 pushDir = new Vec3(diff.x, 0.0, diff.z).normalize();
                    entity.setDeltaMovement(pushDir.x * 1.2, entity.getDeltaMovement().y, pushDir.z * 1.2);
                } else {
                    Vec3 pushDir = diff.normalize();
                    pushDir = new Vec3(pushDir.x, Math.max(pushDir.y, 0.3), pushDir.z).normalize();
                    entity.setDeltaMovement(pushDir.scale((double)1.2f));
                }
                entity.hurtMarked = true;
            }
        }
    }

    private void forceNoRide() {
        if (this.isPassenger()) {
            this.stopRiding();
        }
        if (this.getVehicle() != null) {
            this.stopRiding();
        }
        if (!this.getPassengers().isEmpty()) {
            this.ejectPassengers();
        }
    }

    public void setCustomName(@Nullable Component pName) {
        super.setCustomName(pName);
        this.bossEvent.setName(this.getDisplayName());
    }

    public void startSeenByPlayer(ServerPlayer pPlayer) {
        super.startSeenByPlayer(pPlayer);
        this.bossEvent.addPlayer(pPlayer);
        this.bossEvent1.addPlayer(pPlayer);
        PacketDistributor.sendToPlayer((ServerPlayer)pPlayer, new EntityEventPacket(this, 3));
    }

    public void stopSeenByPlayer(ServerPlayer pPlayer) {
        super.stopSeenByPlayer(pPlayer);
        this.bossEvent.removePlayer(pPlayer);
        this.bossEvent1.removePlayer(pPlayer);
        PacketDistributor.sendToPlayer((ServerPlayer)pPlayer, new EntityEventPacket(this, 4));
    }

    public void forceStopDevour() {
        if (!this.level().isClientSide) {
            this.putDevourOnCooldown(true);
            ZaevorathAttackGoal goal = this.combatGoalInstance;
            if (goal != null) {
                goal.forceInterruptDevour();
            }
            this.devourInterruptionElapsed = 0;
            this.setDevourInterrupted(true);
            this.setDevourActive(false);
            this.animationToPlay = null;
            this.currentAnimationLength = 0;
            this.lastAnimationId = null;
            this.serverTriggerEvent((byte)1);
            ZaevorathAttackHelper.clearDevourEffectInRange(this);
            this.triggerDevourInterruptionAnimation();
        }
    }

    public void triggerSpawnAnimation() {
        this.spawnAnimTick = 135;
        this.triggerAnim("zaevorath_trigger_controller", "spawn");
    }

    public boolean isSpawning() {
        return this.spawnAnimTick > 0;
    }

    public void triggerPhaseChangeAnimation() {
        this.triggerAnim("zaevorath_trigger_controller", "phase_change");
    }

    public void triggerDevourInterruptionAnimation() {
        this.triggerAnim("zaevorath_trigger_controller", "devour_interrupted");
    }

    public void playAnimation(String animationId) {
        try {
            ZaevorathAttackGoal.AttackType attackType = ZaevorathAttackGoal.AttackType.valueOf(animationId);
            this.playAnimForZaevorath(attackType.data.animationId, attackType.data.lengthInTicks);
        }
        catch (Exception ignored) {
            LabMod.LOGGER.error("Entity {} Failed to play animation: {}", this, animationId);
        }
    }

    private PlayState animPredicate(AnimationState<ZaevorathBossEntity> event) {
        AnimationController controller = event.getController();
        if (this.currentAnimationLength > 0) {
            controller.forceAnimationReset();
            controller.setAnimation(this.animationToPlay);
            this.animationToPlay = null;
            return PlayState.CONTINUE;
        }
        if (this.isDeadOrDying()) {
            controller.setAnimation(this.deathAnimation);
            return PlayState.CONTINUE;
        }
        this.lastAnimationId = "zaevorath_idle_loop";
        controller.setAnimation(RawAnimation.begin().thenLoop("zaevorath_idle_loop"));
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController[]{this.mainController});
        controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "zaevorath_trigger_controller", 0, state -> PlayState.STOP).triggerableAnim("phase_change", this.phaseChangeAnimation).triggerableAnim("spawn", this.spawnAnimation).triggerableAnim("roar", this.roarAnimation).triggerableAnim("devour_interrupted", this.devourInterruptionAnimation)});
        super.registerControllers(controllerRegistrar);
    }

    public boolean isAnimating() {
        return this.mainController.getAnimationState() == AnimationController.State.RUNNING || this.isSpawning() || this.isPhaseTransitioning() || super.isAnimating();
    }

    public boolean shouldAlwaysAnimateHead() {
        if (this.lastAnimationId == null) {
            return true;
        }
        return this.lastAnimationId.equals("zaevorath_laser_breath") || this.lastAnimationId.equals("zaevorath_idle_loop") || this.lastAnimationId.equals("zaevorath_basic_ranged");
    }

    public void triggerAnim(String controllerName, String animName) {
        super.triggerAnim(controllerName, animName);
        switch (animName) {
            case "phase_change": {
                this.lastAnimationId = "zaevorath_phase_change";
                break;
            }
            case "roar": {
                this.lastAnimationId = "zaevorath_roar_normal";
                break;
            }
            case "spawn": {
                this.lastAnimationId = "zaevorath_intro";
                break;
            }
            case "devour_interrupted": {
                this.lastAnimationId = "zaevorath_devour_interrupted";
            }
        }
    }

    public void playAnimForZaevorath(String animationId, int duration) {
        this.animationToPlay = RawAnimation.begin().thenPlay(animationId);
        this.lastAnimationId = animationId;
        this.currentAnimationLength = duration;
    }

    private void handleSpawnAnimationKeyframes(int elapsed) {
        if (!this.level().isClientSide) {
            if (elapsed == 12) {
                this.spawnSpawnImpactEffects(true);
                this.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SLAM.get(), 4.0f, 1.0f);
                TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.05f, 15, 0, 10, false);
                LabMessages.sendExplosionBurstToRange(this.level(), this.position(), 64.0, 20.0f, 10, this.getShieldColorHex(), false, 30.0f, this.getShieldColorHex());
                MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new BlastwaveParticleOptions(this.getShieldColorVector3f(), 26.0f), (double)this.getX(), (double)(this.getY() + (double)0.165f), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            }
            if (elapsed == 15) {
                this.playSound((SoundEvent)LabSounds.ZAEVORATH_SHORT_GROWL_TENSE.get(), 2.5f, 0.8f);
            }
            if (elapsed == 60) {
                this.playSound((SoundEvent)LabSounds.ZAEVORATH_VERY_SHORT_GROWL.get(), 10.0f, 1.0f);
            }
            if (elapsed == 68) {
                this.playSound((SoundEvent)LabSounds.ZAEVORATH_LONG_ROAR_V2.get(), 4.0f, 1.0f);
                LabMessages.sendRadialBlurToRange(this, this.position(), 64.0f, 1.0f, 15, 35, 15, false);
                TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.02f, 35, 15, 25, false);
                this.setTimedRoaring(50, true);
            }
            if (elapsed >= 68 && elapsed <= 118 && (elapsed - 68) % 1 == 0) {
                this.spawnChargingTrailSphere(3, 6.0, 16.0);
            }
            if (elapsed >= 68 && elapsed <= 118 && (elapsed - 68) % 3 == 0) {
                MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new BlastwaveParticleOptions(this.getShieldColorVector3f(), 20.0f), (double)this.getX(), (double)(this.getY() + (double)0.165f), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            }
            if (elapsed == 130) {
                this.setMiniUltimateCooldown(600);
            }
        }
    }

    private void handlePhaseTransitionKeyframes(int elapsed) {
        float radius;
        if (elapsed == 1) {
            this.setTimedRotationLock(144);
            this.playSound((SoundEvent)LabSounds.ZAEVORATH_DEVOUR_INTERRUPTED.get(), 2.5f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.02f, 25, 5, 20, false);
            LabMessages.sendRadialBlurToRange(this, this.position(), 64.0f, 1.0f, 5, 20, 20, false);
        }
        if (elapsed == 4) {
            this.setTimedRoaring(23, false);
        }
        if (elapsed == 33) {
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new BlastwaveParticleOptions(this.getShieldColorVector3f(), 24.0f), (double)this.getX(), (double)(this.getY() + (double)0.165f), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            if (this.isPhase(Phase.TRANSITION_1)) {
                LabMessages.sendHeatHazeToRange(this, this.position(), 64.0f, 1.0f, 15, 62, 25, false);
            } else if (this.isPhase(Phase.TRANSITION_2)) {
                LabMessages.sendWaterDistortionToRange(this, this.position(), 64.0f, 1.0f, 15, 62, 25, false);
            }
        }
        if (elapsed == 35) {
            this.playSound((SoundEvent)LabSounds.ZAEVORATH_PHASE_CHANGE.get(), 2.5f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.02f, 8, 0, 5, false);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.008f, 80, 10, 10, false);
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new BlastwaveParticleOptions(this.getShieldColorVector3f(), 24.0f), (double)this.getX(), (double)(this.getY() + (double)0.165f), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            this.spawnSpawnImpactEffects(false);
        }
        if (elapsed >= 35 && elapsed <= 120) {
            float t = (float)(elapsed - 35) / 85.0f;
            Vector3f current = this.getShieldColorVector3f();
            Vector3f next = this.getNextPhaseShieldColor();
            Vector3f blended = new Vector3f(current.x + (next.x - current.x) * t, current.y + (next.y - current.y) * t, current.z + (next.z - current.z) * t);
            ZaevorathAttackHelper.spawnInwardChargingTrailSphere(this, this.position(), 5, 2.0, 18.0, blended);
            if (elapsed >= 50 && (elapsed - 50) % 10 == 0) {
                MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new ReverseBlastwaveParticleOptions(blended, 26.0f), (double)this.getX(), (double)(this.getY() + (double)0.165f), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            }
        }
        if (elapsed == 91) {
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.01f, 5, 0, 2, false);
            LabMessages.sendExplosionBurstToRange(this.level(), this.position(), 64.0, 24.0f, 12, this.getShieldColorHex(), true, 32.0f, this.getShieldColorHex());
        }
        if (elapsed == 105) {
            radius = 30.0f;
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.01f, 5, 0, 2, false);
            this.level().playSound(null, BlockPos.containing((Position)this.position()), (SoundEvent)LabSounds.BOSS_ATTACK_WARNING.get(), this.getSoundSource(), 4.0f, 1.0f);
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new JumpIndicatorParticleOptions(5.0f, 6, 3, 5.0f), (double)this.getX(), (double)(this.getY() + 5.5), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), this.level());
            indicator.setPos(this.getX(), this.getY(), this.getZ());
            indicator.setRadius(radius);
            indicator.setDuration(13);
            indicator.setColor(this.getNextPhaseShieldColorHex());
            indicator.setReverse(true);
            indicator.setFading(true, true);
            this.level().addFreshEntity(indicator);
        }
        if (elapsed == 112) {
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new AnimatedStarLunaParticleOptions(12.5f, 8), (double)this.getX(), (double)(this.getY() + 8.0), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        }
        if (elapsed == 115) {
            radius = 30.0f;
            this.setTimedLunarColor(2, 15);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.035f, 10, 0, 5, false);
            this.doTransitionJumpDamage(radius);
            this.spawnSpawnImpactEffects(true);
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new BlastwaveParticleOptions(this.getNextPhaseShieldColor(), radius), (double)this.getX(), (double)(this.getY() + (double)0.165f), (double)this.getZ(), (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
            this.level().playSound(null, BlockPos.containing((Position)this.position()), (SoundEvent)LabSounds.ZAEVORATH_STOMP.get(), this.getSoundSource(), 5.0f, 1.0f);
            LabMessages.sendExplosionBurstToRange(this.level(), this.position(), 64.0, 24.0f, 12, this.getNextPhaseShieldColorHex(), true, 32.0f, this.getNextPhaseShieldColorHex());
        }
    }

    private void handleDevourInterruptionKeyframes(int elapsed) {
        if (elapsed == 1) {
            this.setTimedRotationLock(50);
            this.playSound((SoundEvent)LabSounds.ZAEVORATH_DEVOUR_INTERRUPTED.get(), 2.5f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.015f, 25, 5, 10, false);
            LabMessages.sendRadialBlurToRange(this, this.position(), 64.0f, 0.8f, 5, 20, 15, false);
        }
        if (elapsed == 4) {
            this.setTimedRoaring(23, false);
        }
        if (elapsed == 28) {
            this.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0f, 0.015f, 10, 0, 5, false);
            ZaevorathAttackHelper.spawnInvisParticles(this);
        }
        if (elapsed == 45) {
            this.playSound((SoundEvent)LabSounds.SPECTRAL_BLINK_SUCCESS.get(), 4.0f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 32.0f, 0.015f, 10, 0, 5, false);
            ZaevorathAttackHelper.spawnInvisParticles(this);
        }
    }

    private void handleDeathKeyframes(int elapsed) {
        if (elapsed == 1) {
            this.setTimedRotationLock(145);
            this.setTimedLunarColor(45, 15);
            this.playSound((SoundEvent)LabSounds.ZAEVORATH_DEVOUR_INTERRUPTED.get(), 2.5f, 1.0f);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0f, 0.015f, 25, 5, 10, false);
            LabMessages.sendRadialBlurToRange(this, this.position(), 64.0f, 0.8f, 5, 20, 15, false);
        }
        if (elapsed == 3) {
            this.setTimedRoaring(25, false);
        }
        if (elapsed == 30) {
            this.playSound((SoundEvent)LabSounds.ZAEVORATH_HEAD_SLAM.get(), 5.0f, 1.0f);
        }
        if (elapsed == 33) {
            ZaevorathAttackHelper.spawnHeadSlamFlyingBlocks(this);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 24.0f, 0.045f, 10, 0, 5, false);
        }
        if (elapsed == 44) {
            this.setLunarDeathTexture(true);
        }
        if (elapsed == 70) {
            this.setTimedEmissiveOff(120, 25);
        }
        // GROID: no snow fox (Travel Optics' respawn); Groid World stages the fight
    }

    private void doTransitionJumpDamage(float radius) {
        AABB checkBox = new AABB(this.getX() - (double)radius, this.getY() - 1.0, this.getZ() - (double)radius, this.getX() + (double)radius, this.getY() + 8.0, this.getZ() + (double)radius);
        var nearbyEntities = this.level().getEntitiesOfClass(LivingEntity.class, checkBox, entity -> entity != this && entity.isAlive());
        for (LivingEntity entity2 : nearbyEntities) {
            double heightDifference = entity2.getY() - this.getY();
            if (!(heightDifference < 0.45)) continue;
            float attackDamage = this.getDevourScaledPostAttack((float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
            float hpBasedDamage = entity2.getMaxHealth();
            entity2.hurt(this.damageSources().mobAttack((LivingEntity)this), this.getDevourScaledPostAttack(attackDamage + hpBasedDamage));
        }
    }

    private void spawnSpawnImpactEffects(boolean spawnFlyingBlocks) {
        double angle;
        int i;
        if (this.level().isClientSide) {
            return;
        }
        Vec3 bossPos = this.position();
        for (i = 0; i < 38; ++i) {
            angle = 0.2617993877991494 * (double)i;
            double spawnX = bossPos.x + Math.cos(angle) * 12.0;
            double spawnZ = bossPos.z + Math.sin(angle) * 12.0;
            int particleCount = 5 + this.random.nextInt(6);
            for (int p = 0; p < particleCount; ++p) {
                float size = 3.5f + this.random.nextFloat() * 3.5f;
                float gravity = 0.008f + this.random.nextFloat() * 0.02f;
                int age = 50 + this.random.nextInt(50);
                double velX = Math.cos(angle) * (0.25 + this.random.nextDouble() * 0.35) + (this.random.nextDouble() - 0.5) * 0.12;
                double velY = 0.06 + this.random.nextDouble() * 0.18;
                double velZ = Math.sin(angle) * (0.25 + this.random.nextDouble() * 0.35) + (this.random.nextDouble() - 0.5) * 0.12;
                MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(spawnX + (this.random.nextDouble() - 0.5) * 3.0), (double)(bossPos.y + 0.3), (double)(spawnZ + (this.random.nextDouble() - 0.5) * 3.0), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
            }
        }
        for (i = 0; i < 42; ++i) {
            angle = this.random.nextDouble() * 2.0 * Math.PI;
            double dist = this.random.nextDouble() * 8.0;
            float size = 4.5f + this.random.nextFloat() * 4.5f;
            float gravity = 0.007f + this.random.nextFloat() * 0.015f;
            int age = 60 + this.random.nextInt(60);
            double velX = Math.cos(angle) * (0.08 + this.random.nextDouble() * 0.15);
            double velY = 0.06 + this.random.nextDouble() * 0.14;
            double velZ = Math.sin(angle) * (0.08 + this.random.nextDouble() * 0.15);
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(bossPos.x + Math.cos(angle) * dist), (double)(bossPos.y + 0.3), (double)(bossPos.z + Math.sin(angle) * dist), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
        if (spawnFlyingBlocks) {
            ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
            BlockPos centerPos = new BlockPos((int)this.getX(), (int)this.getY(), (int)this.getZ());
            for (int x = -5; x <= 5; ++x) {
                for (int z = -5; z <= 5; ++z) {
                    BlockPos checkPos = centerPos.offset(x, -1, z);
                    BlockState blockState = this.level().getBlockState(checkPos);
                    if (blockState.isAir() || blockState.liquid()) continue;
                    nearbyBlocks.add(blockState);
                }
            }
            if (!nearbyBlocks.isEmpty()) {
                TOFlyingBlockVisualEntity flyingBlock;
                int i2;
                for (i2 = 0; i2 < 36; ++i2) {
                    BlockState randomBlock = (BlockState)nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
                    flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), this.level(), 50 + this.random.nextInt(40), randomBlock, true, 1, 1);
                    double angle2 = this.random.nextDouble() * 2.0 * Math.PI;
                    double spawnDist = 0.5 + this.random.nextDouble() * 3.5;
                    flyingBlock.setPos(bossPos.x + Math.cos(angle2) * spawnDist, bossPos.y + 0.5 + this.random.nextDouble() * 2.0, bossPos.z + Math.sin(angle2) * spawnDist);
                    flyingBlock.setDeltaMovement(Math.cos(angle2) * (0.3 + this.random.nextDouble() * 0.4) + (this.random.nextDouble() - 0.5) * 0.15, 1.2 + this.random.nextDouble() * 1.4, Math.sin(angle2) * (0.3 + this.random.nextDouble() * 0.4) + (this.random.nextDouble() - 0.5) * 0.15);
                    this.level().addFreshEntity(flyingBlock);
                }
                for (i2 = 0; i2 < 36; ++i2) {
                    BlockState randomBlock = (BlockState)nearbyBlocks.get(this.random.nextInt(nearbyBlocks.size()));
                    flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), this.level(), 45 + this.random.nextInt(35), randomBlock, true, 1, 1);
                    double angle3 = this.random.nextDouble() * 2.0 * Math.PI;
                    double spawnDist = 0.5 + this.random.nextDouble() * 3.5;
                    flyingBlock.setPos(bossPos.x + Math.cos(angle3) * spawnDist, bossPos.y + 0.3 + this.random.nextDouble(), bossPos.z + Math.sin(angle3) * spawnDist);
                    flyingBlock.setDeltaMovement(Math.cos(angle3) * (0.9 + this.random.nextDouble()) + (this.random.nextDouble() - 0.5) * 0.25, 0.35 + this.random.nextDouble() * 0.5, Math.sin(angle3) * (0.9 + this.random.nextDouble()) + (this.random.nextDouble() - 0.5) * 0.25);
                    this.level().addFreshEntity(flyingBlock);
                }
            }
        }
    }

    private void spawnChargingTrailSphere(int particleCount, double innerRadius, double outerRadius) {
        if (this.level().isClientSide) {
            return;
        }
        Vector3f shieldColor = this.getShieldColorVector3f();
        float r = shieldColor.x;
        float g = shieldColor.y;
        float b = shieldColor.z;
        Vec3 center = this.position().add(0.0, (double)this.getBbHeight() * 0.5, 0.0);
        for (int i = 0; i < particleCount; ++i) {
            double theta = this.random.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * this.random.nextDouble() - 1.0);
            double sinPhi = Math.sin(phi);
            double spawnX = center.x + innerRadius * sinPhi * Math.cos(theta);
            double spawnY = center.y + innerRadius * sinPhi * Math.sin(theta);
            double spawnZ = center.z + innerRadius * Math.cos(phi);
            double destX = center.x + outerRadius * sinPhi * Math.cos(theta);
            double destY = center.y + outerRadius * sinPhi * Math.sin(theta);
            double destZ = center.z + outerRadius * Math.cos(phi);
            MagicManager.spawnParticles((Level)this.level(), (ParticleOptions)new ChargingTrailParticleOptions(r, g, b, 6, true, false, 1.8f), (double)spawnX, (double)spawnY, (double)spawnZ, (int)0, (double)destX, (double)destY, (double)destZ, (double)1.0, (boolean)false);
        }
    }

    public static enum Phase {
        FIRST(0),
        TRANSITION_1(1),
        SECOND(2),
        TRANSITION_2(3),
        THIRD(4),
        DEATH(5);

        final int value;

        private Phase(int value) {
            this.value = value;
        }
    }

    public static enum ShieldElement {
        NATURE(0),
        FIRE(1),
        AQUA(2);

        final int value;

        private ShieldElement(int value) {
            this.value = value;
        }
    }
}

