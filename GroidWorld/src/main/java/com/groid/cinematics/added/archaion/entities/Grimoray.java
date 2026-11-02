package com.groid.cinematics.added.archaion.entities;

import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.GrimorayType;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.ai.actions.GrimorayShootAction;
import com.groid.cinematics.added.archaion.entities.ai.controls.move.ACMoveControl;
import com.groid.cinematics.added.archaion.entities.ai.goals.GrimorayFlightGoal;
import com.groid.cinematics.added.archaion.registry.ACEntityDataSerializers;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class Grimoray
extends Monster
implements ACEntity<Grimoray> {
    public static final EntityDataAccessor<GrimorayType> GRIMORAY_TYPE = SynchedEntityData.defineId(Grimoray.class, (EntityDataSerializer)((EntityDataSerializer)ACEntityDataSerializers.GRIMORAY_TYPE.get()));
    public static final float SHOOT_RANGE = 16.0f;
    public static final float MIN_SHOOT_RANGE = 3.0f;
    public final EntityAnimationManager animationManager = new EntityAnimationManager((Entity)this);
    public final ActionManager<Grimoray> attackManager = new ActionManager<Grimoray>(this);
    public final ACAnimation shootAnim = new ACAnimation((Entity)this);
    private int spellCooldown;

    public Grimoray(EntityType<? extends Grimoray> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
        this.moveControl = new ACMoveControl<Grimoray>(this);
        this.navigation = new FlyingPathNavigation((Mob)this, level);
        this.attackManager.addAction((ManagedAction<Grimoray>)new GrimorayShootAction(this), 100);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(GRIMORAY_TYPE, GrimorayType.POISON_CLOUD);
    }

    public GrimorayType getGrimorayType() {
        return (GrimorayType)((Object)this.entityData.get(GRIMORAY_TYPE));
    }

    public void setGrimorayType(GrimorayType type) {
        this.entityData.set(GRIMORAY_TYPE, type);
    }

    public int getSpellCooldown() {
        return this.spellCooldown;
    }

    public void setSpellCooldown(int ticks) {
        this.spellCooldown = ticks;
    }

    public int getSpellCDDuration() {
        return switch (this.getGrimorayType()) {
            default -> throw new IllegalStateException();
            case POISON_CLOUD -> 70;
            case HARMING -> 60;
            case HEALING -> 80;
        };
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.spellCooldown > 0) {
            --this.spellCooldown;
        }
    }

    public void readAdditionalSaveData(CompoundTag input) {
        int num;
        super.readAdditionalSaveData(input);
        if (input.contains("grimorayType") && (num = input.getInt("grimorayType")) >= 0 && num < GrimorayType.values().length) {
            this.setGrimorayType(GrimorayType.values()[num]);
        }
    }

    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putInt("grimorayType", this.getGrimorayType().ordinal());
    }

    public boolean isNoGravity() {
        return true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.FLYING_SPEED, 0.4).add(Attributes.FOLLOW_RANGE, 64.0);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, (Goal)new GrimorayFlightGoal(this, 0.35, 3.0, 6.0));
        this.goalSelector.addGoal(2, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 8.0f));
        this.targetSelector.addGoal(2, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData groupData, @Nullable net.minecraft.nbt.CompoundTag tag) {
        SpawnGroupData spawnGroupData = super.finalizeSpawn(level, difficulty, spawnReason, groupData, tag);
        GrimorayType[] types = GrimorayType.values();
        this.entityData.set(GRIMORAY_TYPE, types[this.random.nextInt(types.length)]);
        return spawnGroupData;
    }

    @Override
    public EntityAnimationManager getAnimationManager() {
        return this.animationManager;
    }

    @Override
    public List<ActionManager<Grimoray>> getActionManagers() {
        return List.of(this.attackManager);
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BOOK_PAGE_TURN;
    }

    protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
    }

    protected void playBlockFallSound() {
    }

    /** GROID: 1.21's EntityType eyeHeight, which 1.20.1 has no builder call for. */
    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return 1.6f;
    }
}
