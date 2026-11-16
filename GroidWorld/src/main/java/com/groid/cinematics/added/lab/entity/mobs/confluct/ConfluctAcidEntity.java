/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes
 *  com.groid.cinematics.added.lab.iron.AttributeRegistry
 *  com.groid.cinematics.added.lab.iron.IAnimatedAttacker
 *  com.groid.cinematics.added.lab.iron.AbstractSpellCastingMob
 *  com.groid.cinematics.added.lab.iron.NotIdioticNavigation
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.DifficultyInstance
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.control.LookControl
 *  net.minecraft.world.entity.ai.control.MoveControl
 *  net.minecraft.world.entity.ai.goal.FloatGoal
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
 *  net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
 *  net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
 *  net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
 *  net.minecraft.world.entity.ai.navigation.PathNavigation
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.storage.loot.LootParams
 *  net.minecraft.world.level.storage.loot.LootParams$Builder
 *  net.minecraft.world.level.storage.loot.LootTable
 *  net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
 *  net.minecraft.world.level.storage.loot.parameters.LootContextParams
 *  org.joml.Vector3f
 *  software.bernie.geckolib.core.animatable.GeoAnimatable
 *  software.bernie.geckolib.core.animation.AnimatableManager$ControllerRegistrar
 *  software.bernie.geckolib.core.animation.AnimationController
 *  software.bernie.geckolib.core.animation.AnimationController$State
 *  software.bernie.geckolib.core.animation.AnimationState
 *  software.bernie.geckolib.core.animation.RawAnimation
 *  software.bernie.geckolib.core.object.PlayState
 */
package com.groid.cinematics.added.lab.entity.mobs.confluct;

import com.groid.cinematics.added.lab.LabMod;
import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidAttackGoal;
import com.groid.cinematics.added.lab.util.TravelopticsTags;
import com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes;
import com.groid.cinematics.added.lab.iron.AttributeRegistry;
import com.groid.cinematics.added.lab.iron.IAnimatedAttacker;
import com.groid.cinematics.added.lab.iron.AbstractSpellCastingMob;
import com.groid.cinematics.added.lab.iron.NotIdioticNavigation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class ConfluctAcidEntity
extends AbstractSpellCastingMob
implements Enemy,
IAnimatedAttacker {
    private boolean collectedLoot = false;
    private final List<ItemStack> deathItems = new ArrayList<ItemStack>();
    private static final EntityDataAccessor<Integer> DIFFICULTY = SynchedEntityData.defineId(ConfluctAcidEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ELEMENT = SynchedEntityData.defineId(ConfluctAcidEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final UUID DIFFICULTY_HEALTH_UUID = UUID.fromString("a38f6d14-0c7b-49b4-bf5e-cdb5dbb79d90");
    private static final UUID DIFFICULTY_DAMAGE_UUID = UUID.fromString("5744405f-8470-4a61-88a1-cb6c5a0f8a47");
    private static final UUID DIFFICULTY_SPELL_POWER_UUID = UUID.fromString("74b2419c-aa71-4e11-9894-615cb394a8ea");
    private boolean lockRotation = false;
    private int rotationLockTimer = 0;
    public boolean isMeleeing;
    private static final int DRIP_BONE_COUNT = 11;
    private static final int DRIP_INTERVAL_MIN = 3;
    private static final int DRIP_INTERVAL_MAX = 6;
    public String pendingDripBone = null;
    ConfluctAcidAttackGoal combatGoalInstance;
    private RawAnimation animationToPlay = null;
    private String lastAnimationId = null;
    private int currentAnimationLength = 0;
    private final AnimationController<ConfluctAcidEntity> mainController = new AnimationController(this, "conflucid_controller", 5, this::animPredicate);

    public ConfluctAcidEntity(EntityType<? extends AbstractSpellCastingMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.xpReward = 15;
        this.setMaxUpStep(1.0f);
        this.noCulling = true;
        this.lookControl = this.createLookControl();
        this.moveControl = this.createMoveControl();
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DIFFICULTY, 1);
        this.entityData.define(DATA_ELEMENT, 0);
    }

    public int getDifficulty() {
        return (Integer)this.entityData.get(DIFFICULTY);
    }

    public void setDifficulty(int difficulty) {
        this.entityData.set(DIFFICULTY, Math.max(1, difficulty));
    }

    public ConfluctElement getElement() {
        return switch ((Integer)this.entityData.get(DATA_ELEMENT)) {
            case 1 -> ConfluctElement.FIRE;
            case 2 -> ConfluctElement.AQUA;
            default -> ConfluctElement.NATURE;
        };
    }

    public void setElement(ConfluctElement element) {
        this.entityData.set(DATA_ELEMENT, element.ordinal());
    }

    public void setElement(int element) {
        ConfluctElement[] values = ConfluctElement.values();
        this.entityData.set(DATA_ELEMENT, (element >= 0 && element < values.length ? element : 0));
    }

    public int getElementColorHex() {
        return switch (this.getElement()) {
            default -> throw new IncompatibleClassChangeError();
            case FIRE -> 16746269;
            case AQUA -> 7787510;
            case NATURE -> 7591680;
        };
    }

    public Vector3f getElementColorVector3f() {
        return TOGeneralUtils.hexToVector3f(this.getElementColorHex());
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 120.0).add(Attributes.ATTACK_DAMAGE, 100.0).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ARMOR, 10.0).add(Attributes.ATTACK_KNOCKBACK, 0.1).add((Attribute)AttributeRegistry.SPELL_POWER.get(), 1.0).add((Attribute)AttributeRegistry.SPELL_RESIST.get(), 0.5).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, dataTag);
        this.applyDifficultyModifiers();
        return data;
    }

    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.6f;
    }

    protected void registerGoals() {
        this.targetSelector.addGoal(1, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
        this.targetSelector.addGoal(2, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.combatGoalInstance = (ConfluctAcidAttackGoal)new ConfluctAcidAttackGoal(this, 1.0, 20, 35, 32.0f).setComboChance(0.3f).setMeleeBias(1.0f, 1.0f).setMeleeAttackInverval(20, 35).setAllowFleeing(false).setSpells(List.of(), List.of(), List.of(), List.of());
        this.goalSelector.addGoal(3, (Goal)this.combatGoalInstance);
        this.goalSelector.addGoal(5, (Goal)new WaterAvoidingRandomStrollGoal((PathfinderMob)this, (double)0.9f));
        this.goalSelector.addGoal(8, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 16.0f));
    }

    public void tick() {
        super.tick();
        this.passiveTick();
    }

    private void passiveTick() {
        if (this.currentAnimationLength > 0) {
            --this.currentAnimationLength;
        }
        if (this.rotationLockTimer > 0) {
            --this.rotationLockTimer;
            if (this.rotationLockTimer == 0) {
                this.lockRotation = false;
            }
        }
        if (this.level().isClientSide) {
            this.tickDripParticles();
        }
    }

    private void tickDripParticles() {
        int interval = 3 + this.getRandom().nextInt(4);
        if (this.tickCount % interval != 0) {
            return;
        }
        int boneIndex = 1 + this.getRandom().nextInt(11);
        this.pendingDripBone = "dripBone" + boneIndex;
    }

    private void applyDifficultyModifiers() {
        AttributeInstance spellPowerAttribute;
        AttributeInstance damageAttribute;
        int diff = this.getDifficulty();
        if (diff <= 1) {
            return;
        }
        double multiplier = (double)(diff - 1) * 0.5;
        AttributeInstance healthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttribute != null && healthAttribute.getModifier(DIFFICULTY_HEALTH_UUID) == null) {
            healthAttribute.addPermanentModifier(new AttributeModifier(DIFFICULTY_HEALTH_UUID, "confluct_difficulty_health", multiplier, AttributeModifier.Operation.MULTIPLY_BASE));
            this.setHealth(this.getMaxHealth());
        }
        if ((damageAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE)) != null && damageAttribute.getModifier(DIFFICULTY_DAMAGE_UUID) == null) {
            damageAttribute.addPermanentModifier(new AttributeModifier(DIFFICULTY_DAMAGE_UUID, "confluct_difficulty_damage", multiplier, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        if ((spellPowerAttribute = this.getAttribute((Attribute)AttributeRegistry.SPELL_POWER.get())) != null && spellPowerAttribute.getModifier(DIFFICULTY_SPELL_POWER_UUID) == null) {
            spellPowerAttribute.addPermanentModifier(new AttributeModifier(DIFFICULTY_SPELL_POWER_UUID, "confluct_difficulty_spell_power", multiplier, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime == 10 && !this.level().isClientSide && !this.collectedLoot) {
            this.populateDeathLootForConfluct();
        }
        if (this.deathTime == 20 && !this.level().isClientSide) {
            for (ItemStack stack : this.deathItems) {
                ItemEntity item = this.spawnAtLocation(stack, 0.0f);
                if (item == null) continue;
                item.setGlowingTag(true);
                item.setExtendedLifetime();
            }
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    private void populateDeathLootForConfluct() {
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
            int diff = this.getDifficulty();
            if (diff >= 2) {
                double multiplier = 1.0 + (double)(diff - 1) * 0.5;
                for (ItemStack stack : this.deathItems) {
                    int scaled = (int)Math.ceil((double)stack.getCount() * multiplier);
                    stack.setCount(Math.min(scaled, stack.getMaxStackSize()));
                }
            }
            this.collectedLoot = true;
        }
    }

    protected void dropFromLootTable(DamageSource damageSource, boolean attackedRecently) {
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

    public boolean canBeAffected(MobEffectInstance effectInstance) {
        return TravelopticsTags.EFFECTIVE_FOR_ELITE_ENEMIES_LOOKUP.contains(effectInstance.getEffect()) && super.canBeAffected(effectInstance);
    }

    public boolean canFreeze() {
        return false;
    }

    public boolean isOnFire() {
        return false;
    }

    public boolean fireImmune() {
        return true;
    }

    public boolean isPushable() {
        return true;
    }

    public boolean isInvulnerableTo(DamageSource source) {
        if (source.isCreativePlayer()) {
            return false;
        }
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.LAVA) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.FALL) || source.is(DamageTypes.FLY_INTO_WALL) || source.is(DamageTypes.DROWN) || source.is(ACDamageTypes.ACID) || source.is(ACDamageTypes.RADIATION)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    protected LookControl createLookControl() {
        return new LookControl((Mob)this){

            protected boolean resetXRotOnTick() {
                return !ConfluctAcidEntity.this.isCasting();
            }
        };
    }

    protected MoveControl createMoveControl() {
        return new MoveControl((Mob)this){

            protected float rotlerp(float pSourceAngle, float pTargetAngle, float pMaximumChange) {
                double d1;
                double d0 = this.wantedX - this.mob.getX();
                if (d0 * d0 + (d1 = this.wantedZ - this.mob.getZ()) * d1 < 0.5) {
                    return pSourceAngle;
                }
                return super.rotlerp(pSourceAngle, pTargetAngle, pMaximumChange * 0.25f);
            }
        };
    }

    protected PathNavigation createNavigation(Level pLevel) {
        return new NotIdioticNavigation((Mob)this, pLevel);
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("LockRotation", this.lockRotation);
        pCompound.putInt("RotationLockTimer", this.rotationLockTimer);
        pCompound.putInt("Difficulty", this.getDifficulty());
        pCompound.putInt("Element", ((Integer)this.entityData.get(DATA_ELEMENT)).intValue());
    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("LockRotation")) {
            this.lockRotation = pCompound.getBoolean("LockRotation");
        }
        if (pCompound.contains("RotationLockTimer")) {
            this.rotationLockTimer = pCompound.getInt("RotationLockTimer");
        }
        if (pCompound.contains("Difficulty")) {
            this.setDifficulty(pCompound.getInt("Difficulty"));
            this.applyDifficultyModifiers();
        }
        if (pCompound.contains("Element")) {
            this.entityData.set(DATA_ELEMENT, pCompound.getInt("Element"));
        }
    }

    public void playAnimation(String animationId) {
        try {
            ConfluctAcidAttackGoal.AttackType attackType = ConfluctAcidAttackGoal.AttackType.valueOf(animationId);
            this.animationToPlay = RawAnimation.begin().thenPlay(attackType.data.animationId);
            this.lastAnimationId = attackType.data.animationId;
            this.currentAnimationLength = attackType.data.lengthInTicks;
        }
        catch (Exception ignored) {
            LabMod.LOGGER.error("Entity {} failed to play animation: {}", this, animationId);
        }
    }

    public void playAnimForConflucid(String animationId, int duration) {
        this.animationToPlay = RawAnimation.begin().thenPlay(animationId);
        this.lastAnimationId = animationId;
        this.currentAnimationLength = duration;
    }

    private PlayState animPredicate(AnimationState<ConfluctAcidEntity> event) {
        AnimationController controller = event.getController();
        if (this.currentAnimationLength > 0) {
            controller.forceAnimationReset();
            controller.setAnimation(this.animationToPlay);
            this.animationToPlay = null;
            return PlayState.CONTINUE;
        }
        this.lastAnimationId = "idle";
        controller.setAnimation(RawAnimation.begin().thenLoop("idle"));
        return PlayState.CONTINUE;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController[]{this.mainController});
        super.registerControllers(controllerRegistrar);
    }

    public boolean isAnimating() {
        return this.mainController.getAnimationState() == AnimationController.State.RUNNING || super.isAnimating();
    }

    public boolean shouldAlwaysAnimateHead() {
        if (this.lastAnimationId == null) {
            return true;
        }
        return this.lastAnimationId.equals("idle");
    }

    public static enum ConfluctElement {
        NATURE,
        FIRE,
        AQUA;

    }
}

