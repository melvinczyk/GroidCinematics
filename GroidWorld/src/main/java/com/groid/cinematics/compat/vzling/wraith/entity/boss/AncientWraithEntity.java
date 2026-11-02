package com.groid.cinematics.compat.vzling.wraith.entity.boss;

import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.DoubleAttackSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.GroundShakeSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.JumpGroundShakeSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.JumpSmashSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.RoarSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.SmashSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.SpinSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.SummonSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.wraith.SwingSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.lib.LivingEntitySquashAccessor;
import com.groid.cinematics.compat.vzling.wraith.init.ModItem;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.ISkillEntity;
import vzling.lib.entity.mob.ai.VzlingPathNavigateGround;
import vzling.lib.entity.mob.ai.goal.FreezeGoal;
import vzling.lib.entity.mob.ai.goal.MoveToTargetGoal;
import vzling.lib.entity.mob.ai.skill.SkillManager;
import vzling.lib.entity.mob.boss.BossEntity;
import vzling.lib.init.VLMobEffect;
import vzling.lib.particle.HorizontalRippleParticleOptions;
import vzling.lib.particle.VerticalRippleParticleOptions;
import vzling.lib.util.CameraUtil;
import vzling.lib.util.EntityUtil;
import vzling.lib.util.MiscUtil;
import vzling.lib.util.VecUtil;

public class AncientWraithEntity extends BossEntity {
    public static final EntityDataAccessor<Boolean> RETIRING = SynchedEntityData.defineId(AncientWraithEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> OFFERED_ITEM = SynchedEntityData.defineId(AncientWraithEntity.class, EntityDataSerializers.INT);
    public int retireTick = 0;
    public boolean updateRetire = false;
    private static final int OFFER_NONE = 0;
    private static final int OFFER_DIAMOND = 1;
    private static final int OFFER_IRON = 2;
    public final VzlingAnimation IDLE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_idle"));
    public final VzlingAnimation HOLD_MACE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_hold_mace"));
    public final VzlingAnimation TAKE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_take"));
    public final VzlingAnimation BACK = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_back"));
    public final VzlingAnimation P2HOLD_MACE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_hold_mace_p2"));
    public final VzlingAnimation P2TAKE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_take_p2"));
    public final VzlingAnimation P2BACK = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_back_p2"));
    public final VzlingAnimation SMASH = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_smash"));
    public final VzlingAnimation DOUBLE_ATTACK = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_double_attack"));
    public final VzlingAnimation SWING = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_swing"));
    public final VzlingAnimation HEART_IDLE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_heart_idle"));
    public final VzlingAnimation BLOCK = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_block"));
    public final VzlingAnimation PHASE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_phase"));
    public final VzlingAnimation SUMMON = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_summon"));
    public final VzlingAnimation SPIN = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_spin"));
    public final VzlingAnimation DEAD = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_dead"));
    public final VzlingAnimation GROUNDSHAKE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_groundshake"));
    public final VzlingAnimation ROAR = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_roar"));
    public final VzlingAnimation JUMP_SMASH = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_jump_smash"));
    public final VzlingAnimation JUMP_GROUNDSHAKE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "ancient_wraith_jump_groundshake"));
    private int waitTick;
    private final ServerBossEvent bossEvent;
    private boolean lockActive;
    private float lockYaw;
    private static final double SUMMON_LIMIT_RADIUS = 12.0D;
    private final SkillManager<AncientWraithEntity> skillManager = new SkillManager(this, List.of(new SmashSkill(), new DoubleAttackSkill(), new SwingSkill(), new SummonSkill(), new SpinSkill(), new RoarSkill(), new GroundShakeSkill(), new JumpGroundShakeSkill(), new JumpSmashSkill()));

    public AncientWraithEntity(EntityType<AncientWraithEntity> type, Level world) {
        super(type, world);
        this.setPathfindingMalus(BlockPathTypes.UNPASSABLE_RAIL, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.bossEvent = (ServerBossEvent)(new ServerBossEvent(this.getDisplayName(), BossBarColor.WHITE, BossBarOverlay.PROGRESS) {
            public UUID getId() {
                return AncientWraithEntity.this.getUUID();
            }
        }).setDarkenScreen(true);
        // GROID: their client kept a set of these for a custom boss bar; the vanilla bar is used here

    }

    public boolean isPushable() {
        return false;
    }

    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor levelAccessor, @NotNull DifficultyInstance instance, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData groupData, @Nullable CompoundTag tag) {
        if (this.random.nextBoolean()) {
            this.setItemInHand(InteractionHand.MAIN_HAND, ((Item)ModItem.WRAITH_MACE.get()).getDefaultInstance());
        } else {
            this.setItemInHand(InteractionHand.MAIN_HAND, ((Item)ModItem.WRAITH_GREATSWORD.get()).getDefaultInstance());
        }

        return super.finalizeSpawn(levelAccessor, instance, spawnType, groupData, tag);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(RETIRING, false);
        this.entityData.define(OFFERED_ITEM, 0);
    }

    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Retiring", this.isRetiring());
        tag.putInt("OfferedItem", this.getOfferedItem());
    }

    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.bossEvent.setName(this.getName());
        if (tag.contains("Retiring")) {
            this.setRetiring(tag.getBoolean("Retiring"));
        }

        if (tag.contains("OfferedItem")) {
            this.setOfferedItem(tag.getInt("OfferedItem"));
        }

    }

    public void aiStep() {
        super.aiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (!this.level().isClientSide && !this.isNoAi() && this.isAlive()) {
            if (this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
                if (this.getPhase() > 1) {
                    this.heal(this.level().dimension() == Level.NETHER ? 2.0F : 1.5F);
                } else {
                    this.heal(this.level().dimension() == Level.NETHER ? 1.5F : 1.0F);
                }
            }

            if (this.getTarget() == null) {
                if (this.waitTick < 600) {
                    ++this.waitTick;
                } else if (this.tickCount % 20 == 0) {
                    this.heal(5.0F);
                }
            } else {
                this.waitTick = 0;
                if (!this.isUsingSkill() && (Math.abs(this.getY() - this.getTarget().getY()) > 3.0D || this.distanceToSqr(this.getTarget()) >= 256.0D)) {
                    double random = this.random.nextDouble();
                    if (random <= 0.4D) {
                        this.setSkillType(7);
                    } else if (random <= 0.6D) {
                        this.setSkillType(8);
                    }
                }
            }
        }

    }

    public void startSeenByPlayer(@NotNull ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    public void stopSeenByPlayer(@NotNull ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    public void tick() {
        super.tick();
        if (this.isUsingSkill()) {
            if (this.getSkillType() == 0 && this.getSkillTick() >= 10) {
                if (!this.lockActive) {
                    this.lockActive = true;
                    this.lockYaw = this.getYRot();
                }

                this.setYRot(this.lockYaw);
                this.yRotO = this.lockYaw;
                this.yBodyRot = this.lockYaw;
                this.yBodyRotO = this.lockYaw;
                this.yHeadRot = this.lockYaw;
                this.yHeadRotO = this.lockYaw;
            } else {
                this.lockActive = false;
                if (this.getTarget() != null) {
                    instantLook(this, this.getTarget().position());
                }
            }
        }

        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D, this.getY() + 0.5D + (this.random.nextDouble() - 0.5D), this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.05D, 0.0D);

            for(int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.SOUL, this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D, this.getY() + 0.5D + (this.random.nextDouble() - 0.5D), this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.1D, 0.0D);
            }
        }

        if (this.updateRetire) {
            this.setUsingSkill(false);
            this.setSkillTick(0);
            boolean legacy = AnkaMobsConfig.LEGACY_MODEL.get();
            VzlingAnimation take = legacy ? this.P2TAKE : this.TAKE;
            if (legacy) {
                VzlingAnimation var10000 = this.P2BACK;
            } else {
                VzlingAnimation var21 = this.BACK;
            }

            if (this.retireTick == 0) {
                this.stopAllAnimStates();
                this.playAnimationIfStopped(this.SUMMON);
                if (this.getPhase() > 1) {
                    MiscUtil.sendAnimationPacket(this, 0, this.P2TAKE.getId());
                } else {
                    MiscUtil.sendAnimationPacket(this, 0, take.getId());
                }
            }

            if (this.retireTick == 25) {
                BlockPos blockPosition = BlockPos.containing(VecUtil.offsetForward(this.position().add(0.0D, -1.0D, 0.0D), 0.0F, this.yBodyRot, 1.0D));
                Vec3 position = VecUtil.offsetForward(this.position().add(0.0D, 0.25D, 0.0D), 0.0F, this.yBodyRot, 1.0D);
                this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 3.0F, 0.8F);
                EntityUtil.spawnFallingBlocks(this.level(), this, blockPosition, 2, 0.5D, 0.0F);
                CameraUtil.sendCameraShakePacket(this.level(), this.getX(), this.getY(), this.getZ(), 16.0D, 1.0F, 5);
                if (this.level() instanceof ServerLevel slevel) {
                    slevel.sendParticles(new HorizontalRippleParticleOptions(6.0F, 10), position.x(), position.y(), position.z(), 0, 0.0D, 0.0D, 0.0D, 0.0D);

                    for(int i = 0; i < 40; ++i) {
                        double angle = this.getRandom().nextDouble() * Math.PI * 2.0D;
                        slevel.sendParticles(ParticleTypes.SOUL, position.x(), position.y() + 0.5D, position.z(), 0, Math.cos(angle) * 0.3D, 0.1D, Math.sin(angle) * 0.3D, 1.0D);
                    }
                }
            }

            if (this.retireTick == 65 && !this.level().isClientSide() && !this.isRemoved()) {
                this.level().broadcastEntityEvent(this, (byte)60);
                if (this.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                    LocalDate date = LocalDate.now();
                    if (date.getMonthValue() == 9 && date.getDayOfMonth() == 13) {
                        ItemEntity cake = new ItemEntity(this.level(), this.getX(), this.getY() + 1.5D, this.getZ(), Items.CAKE.getDefaultInstance());
                        cake.setGlowingTag(true);
                        cake.setNoGravity(true);
                        cake.setDeltaMovement(0.0D, 0.0D, 0.0D);
                        cake.setPickUpDelay(40);
                        this.level().addFreshEntity(cake);
                    }

                    if (this.getOfferedItem() == 1 && !this.getMainHandItem().isEmpty()) {
                        ItemStack mainHandItem = this.getMainHandItem().copy();
                        ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY() + 1.5D, this.getZ(), mainHandItem);
                        itemEntity.setGlowingTag(true);
                        itemEntity.setNoGravity(true);
                        itemEntity.setDeltaMovement(0.0D, 0.0D, 0.0D);
                        itemEntity.setPickUpDelay(40);
                        this.level().addFreshEntity(itemEntity);
                    }
                }

                if (this.level() instanceof ServerLevel slevel) {
                    slevel.sendParticles(new HorizontalRippleParticleOptions(6.0F, 10), this.getX(), this.getY() + 0.25D, this.getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
                }

                // GROID: he left a treasure chest (their loot tables) where he fell; a memory boss drops nothing

                this.remove(RemovalReason.KILLED);
            }

            ++this.retireTick;
        }

        this.updateWeaponAnimation();
    }

    private void updateWeaponAnimation() {
        this.playAnimationIfStopped(this.IDLE);
        this.playAnimationIfStopped(this.HEART_IDLE);
        int duration = this.getSkillManager().getSkill().getDuration();
        boolean legacy = AnkaMobsConfig.LEGACY_MODEL.get();
        VzlingAnimation hold = legacy ? this.P2HOLD_MACE : this.HOLD_MACE;
        VzlingAnimation take = legacy ? this.P2TAKE : this.TAKE;
        VzlingAnimation back = legacy ? this.P2BACK : this.BACK;
        if (!this.getMainHandItem().isEmpty()) {
            if (this.phaseTransitioning || this.updateRetire || this.isUsingSkill() && this.getSkillTick() < duration || this.hasSpawnProcess() && !this.isSpawned()) {
                if (this.getPhase() > 1) {
                    MiscUtil.sendAnimationPacket(this, 2, this.P2HOLD_MACE.getId());
                } else {
                    MiscUtil.sendAnimationPacket(this, 2, this.P2HOLD_MACE.getId());
                    MiscUtil.sendAnimationPacket(this, 2, hold.getId());
                }
            } else if (this.isDeadOrDying()) {
                if (this.getPhase() > 1) {
                    MiscUtil.sendAnimationPacket(this, 2, this.P2HOLD_MACE.getId());
                } else {
                    MiscUtil.sendAnimationPacket(this, 2, this.P2HOLD_MACE.getId());
                    MiscUtil.sendAnimationPacket(this, 2, hold.getId());
                }
            } else if (this.getPhase() > 1) {
                MiscUtil.sendAnimationPacket(this, 0, this.P2HOLD_MACE.getId());
            } else {
                MiscUtil.sendAnimationPacket(this, 0, hold.getId());
            }
        } else {
            MiscUtil.sendAnimationPacket(this, 2, this.P2HOLD_MACE.getId());
            MiscUtil.sendAnimationPacket(this, 2, hold.getId());
        }

        if (this.isUsingSkill() && !this.getMainHandItem().isEmpty()) {
            if (this.getSkillTick() == 0) {
                if (this.getPhase() > 1) {
                    MiscUtil.sendAnimationPacket(this, 0, this.P2TAKE.getId());
                } else {
                    MiscUtil.sendAnimationPacket(this, 0, take.getId());
                }
            } else if (this.getSkillTick() == 10) {
                MiscUtil.sendAnimationPacket(this, 2, this.P2TAKE.getId());
                MiscUtil.sendAnimationPacket(this, 2, take.getId());
            }

            if (duration - this.getSkillTick() == 10 && this.getSkillTick() < duration) {
                if (this.getPhase() > 1) {
                    MiscUtil.sendAnimationPacket(this, 0, this.P2BACK.getId());
                } else {
                    MiscUtil.sendAnimationPacket(this, 0, back.getId());
                }
            }
        }

        if ((!this.isUsingSkill() || this.getSkillTick() >= duration) && (!this.hasSpawnProcess() || this.isSpawned()) && !this.phaseTransitioning && !this.updateRetire) {
            MiscUtil.sendAnimationPacket(this, 2, take.getId());
            MiscUtil.sendAnimationPacket(this, 2, back.getId());
            MiscUtil.sendAnimationPacket(this, 2, this.P2BACK.getId());
            MiscUtil.sendAnimationPacket(this, 2, this.P2TAKE.getId());
        }

    }

    public static void instantLook(LivingEntity entity, Vec3 pos) {
        if (entity instanceof Mob mob) {
            mob.getLookControl().setLookAt(pos.x, pos.y, pos.z, 360.0F, 360.0F);
        }

        entity.lookAt(Anchor.EYES, pos);
        entity.yBodyRot = entity.getYRot();
        entity.yBodyRotO = entity.getYRot();
        entity.yHeadRot = entity.getYRot();
        entity.yHeadRotO = entity.getYRot();
    }

    public boolean canPlayAnimation(VzlingAnimation animation) {
        if (animation == this.DEAD) {
            return true;
        } else {
            return super.canPlayAnimation(animation) && this.isSpawned();
        }
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    public void transitionPhase() {
        boolean legacy = AnkaMobsConfig.LEGACY_MODEL.get();
        VzlingAnimation take = legacy ? this.P2TAKE : this.TAKE;
        VzlingAnimation back = legacy ? this.P2BACK : this.BACK;
        super.transitionPhase();
        if (this.phaseTransitioning) {
            if (this.phaseTick == 0) {
                this.getAnimations().forEach((animation) -> MiscUtil.sendAnimationPacket(this, 2, animation.getId()));
                this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.8F);
                MiscUtil.sendAnimationPacket(this, 0, this.PHASE.getId());
                if (!this.getMainHandItem().isEmpty()) {
                    if (this.getPhase() > 1) {
                        MiscUtil.sendAnimationPacket(this, 0, this.P2TAKE.getId());
                    } else {
                        MiscUtil.sendAnimationPacket(this, 0, take.getId());
                    }
                }
            }

            if (this.phaseTick == 22 || this.phaseTick == 42) {
                if (this.phaseTick == 22) {
                    this.setPhase(2);
                    this.selectSkillType();
                    this.playSound(SoundEvents.TOTEM_USE, 3.0F, 0.8F);
                    this.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.8F);
                    CameraUtil.sendCameraShakePacket(this.level(), this.getX(), this.getY(), this.getZ(), 32.0D, 3.0F, 20);
                }

                CameraUtil.sendCameraShakePacket(this.level(), this.getX(), this.getY(), this.getZ(), 32.0D, 8.0F, 20);
                ParticleOptions particleType = this.phaseTick == 25 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL;

                for(float i = -5.0F; i <= 5.0F; ++i) {
                    for(float j = -5.0F; j <= 5.0F; ++j) {
                        for(float k = -5.0F; k <= 5.0F; ++k) {
                            double d0 = (double)j + (this.random.nextDouble() - this.random.nextDouble()) * 0.5D;
                            double d1 = (double)i + (this.random.nextDouble() - this.random.nextDouble()) * 0.5D;
                            double d2 = (double)k + (this.random.nextDouble() - this.random.nextDouble()) * 0.5D;
                            double d3 = (double)Mth.sqrt((float)(d0 * d0 + d1 * d1 + d2 * d2)) / 0.5D + this.random.nextDouble() - this.random.nextDouble() * 0.05D;
                            this.level().addParticle(particleType, this.getX(), this.getY() + 1.0D, this.getZ(), d0 / d3, d1 / d3, d2 / d3);
                            if (i != -5.0F && i != 5.0F && j != -5.0F && j != 5.0F) {
                                k += 9.0F;
                            }
                        }
                    }
                }
            }

            if (this.phaseTick == 90) {
                MiscUtil.sendAnimationPacket(this, 0, this.SUMMON.getId());
            }

            if (this.phaseTick == 115) {
                BlockPos blockPosition = BlockPos.containing(VecUtil.offsetForward(this.position().add(0.0D, -1.0D, 0.0D), 0.0F, this.yBodyRot, 1.0D));
                Vec3 position = VecUtil.offsetForward(this.position().add(0.0D, 0.25D, 0.0D), 0.0F, this.yBodyRot, 1.0D);

                for(LivingEntity rangeTarget : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(position.x(), position.y(), position.z(), position.x(), position.y(), position.z())).inflate(2.5D), EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
                    if (rangeTarget != this && !this.isAlliedTo(rangeTarget) && EntityUtil.doForceHurtTarget(this, rangeTarget, false, 1.4F, 0.0F)) {
                        EntityUtil.forceAddEffect(rangeTarget, new MobEffectInstance((MobEffect)VLMobEffect.VERTIGO.get(), 20, 0, false, false));
                        if (AnkaMobsConfig.SQUASH_EFFECT.get()) {
                            LivingEntitySquashAccessor.of(rangeTarget).setSquashTicks(AnkaMobsConfig.SQUASH_DURATION.get());
                        }
                    }
                }

                this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 3.0F, 0.8F);
                EntityUtil.spawnFallingBlocks(this.level(), this, blockPosition, 2, 0.5D, 1.0F);
                CameraUtil.sendCameraShakePacket(this.level(), this.getX(), this.getY(), this.getZ(), 16.0D, 1.2F, 5);
                if (this.level() instanceof ServerLevel slevel) {
                    slevel.sendParticles(new HorizontalRippleParticleOptions(6.0F, 10), position.x(), position.y(), position.z(), 0, 0.0D, 0.0D, 0.0D, 0.0D);

                    for(int i = 0; i < 40; ++i) {
                        double angle = this.getRandom().nextDouble() * Math.PI * 2.0D;
                        slevel.sendParticles(ParticleTypes.SOUL, position.x(), position.y() + 0.5D, position.z(), 0, Math.cos(angle) * 0.3D, 0.1D, Math.sin(angle) * 0.3D, 1.0D);
                    }
                }

                if (!this.level().isClientSide) {
                    int[][] offsets = new int[][]{{4, 4}, {-4, 4}, {-4, -4}, {4, -4}};

                    for(int[] offset : offsets) {
                        BlockPos spawnPos = this.findSpawnPosition(this.getBlockX() + offset[0], this.getBlockY(), this.getBlockZ() + offset[1]);
                        SoulSkeletonEntity skeleton = new SoulSkeletonEntity(this.level(), true);
                        if (skeleton != null) {
                            skeleton.setPos((double)spawnPos.getX() + 0.5D, (double)spawnPos.getY(), (double)spawnPos.getZ() + 0.5D);
                            skeleton.setOwner(this);
                            if (this.getTarget() != null) {
                                skeleton.setTarget(this.getTarget());
                            }

                            skeleton.applyRandomEquipment();
                            skeleton.setPersistenceRequired();
                            skeleton.lookAt(Anchor.EYES, this.position());
                            skeleton.yBodyRot = skeleton.getYRot();
                            skeleton.yBodyRotO = skeleton.getYRot();
                            skeleton.yHeadRot = skeleton.getYRot();
                            skeleton.yHeadRotO = skeleton.getYRot();
                            this.level().addFreshEntity(skeleton);
                            this.level().playSound((Player)null, spawnPos, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.0F, 1.0F);
                        }
                    }
                }
            }

            if (this.phaseTick == 145 && !this.getMainHandItem().isEmpty()) {
                if (this.getPhase() > 1) {
                    MiscUtil.sendAnimationPacket(this, 0, this.P2BACK.getId());
                } else {
                    MiscUtil.sendAnimationPacket(this, 0, back.getId());
                }
            }

            if (this.phaseTick >= 155) {
                if (!this.getMainHandItem().isEmpty()) {
                    MiscUtil.sendAnimationPacket(this, 2, this.P2BACK.getId());
                }

                this.phaseTransitioning = false;
            }
        }

    }

    protected void tickDeath() {
        this.playAnimationIfStopped(this.DEAD);
        this.setUsingSkill(false);
        this.setSkillTick(0);
        ++this.deathTime;
        if (this.deathTime == 1) {
            this.playSound(SoundEvents.IRON_GOLEM_DEATH, 3.0F, 0.6F);
            this.playSound(SoundEvents.WARDEN_DEATH, 2.0F, 0.3F);

            for(VzlingAnimation animation : this.getAnimations()) {
                if (!this.canPlayAnimation(animation)) {
                    this.stopAnimation(animation);
                }
            }
        }

        if (this.deathTime == 25) {
            this.playSound(SoundEvents.WITHER_SHOOT, 3.0F, 0.6F);
            CameraUtil.sendCameraShakePacket(this.level(), this.getX(), this.getY(), this.getZ(), 32.0D, 1.75F, 85);

            for(float i = -5.0F; i <= 5.0F; ++i) {
                for(float j = -5.0F; j <= 5.0F; ++j) {
                    for(float k = -5.0F; k <= 5.0F; ++k) {
                        double d0 = (double)j + (this.random.nextDouble() - this.random.nextDouble()) * 0.5D;
                        double d1 = (double)i + (this.random.nextDouble() - this.random.nextDouble()) * 0.5D;
                        double d2 = (double)k + (this.random.nextDouble() - this.random.nextDouble()) * 0.5D;
                        double d3 = (double)Mth.sqrt((float)(d0 * d0 + d1 * d1 + d2 * d2)) / 0.5D + this.random.nextDouble() - this.random.nextDouble() * 0.05D;
                        this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1.0D, this.getZ(), d0 / d3, d1 / d3, d2 / d3);
                        if (i != -5.0F && i != 5.0F && j != -5.0F && j != 5.0F) {
                            k += 9.0F;
                        }
                    }
                }
            }
        }

        if (this.deathTime >= 100 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte)60);
            if (!this.getMainHandItem().isEmpty() && this.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                ItemStack mainHandItem = this.getMainHandItem().copy();
                ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY() + 1.5D, this.getZ(), mainHandItem);
                itemEntity.setGlowingTag(true);
                itemEntity.setNoGravity(true);
                itemEntity.setDeltaMovement(0.0D, 0.0D, 0.0D);
                itemEntity.setPickUpDelay(40);
                this.level().addFreshEntity(itemEntity);
                LocalDate date = LocalDate.now();
                if (date.getMonthValue() == 9 && date.getDayOfMonth() == 13) {
                    ItemEntity cake = new ItemEntity(this.level(), this.getX(), this.getY() + 1.5D, this.getZ(), Items.CAKE.getDefaultInstance());
                    cake.setGlowingTag(true);
                    cake.setNoGravity(true);
                    cake.setDeltaMovement(0.0D, 0.0D, 0.0D);
                    cake.setPickUpDelay(40);
                    this.level().addFreshEntity(cake);
                }
            }

            if (this.level() instanceof ServerLevel slevel) {
                slevel.sendParticles(new HorizontalRippleParticleOptions(6.0F, 10), this.getX(), this.getY() + 0.25D, this.getZ(), 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            // GROID: he left a treasure chest (their loot tables) where he fell; a memory boss drops nothing

            this.remove(RemovalReason.KILLED);
        }

    }

    protected boolean shouldTransitionPhase() {
        return this.getHealth() <= this.getMaxHealth() / 2.0F && this.getPhase() != 2;
    }

    public BlockPos findSpawnPosition(int x, int y, int z) {
        for(int yOffset = 0; yOffset < 10; ++yOffset) {
            BlockPos checkPos = new BlockPos(x, y + yOffset, z);
            if (this.level().isEmptyBlock(checkPos) && this.level().isEmptyBlock(checkPos.above())) {
                return checkPos;
            }
        }

        return new BlockPos(x, y, z);
    }

    public void spawn() {
    }

    public boolean hasSpawnProcess() {
        return false;
    }

    public void playHurtSound(@NotNull DamageSource source) {
        this.ambientSoundTime = -this.getAmbientSoundInterval();          // GROID: Mob#resetAmbientSoundTime is private in 1.20.1
        this.playSound(SoundEvents.WITHER_HURT, this.getSoundVolume(), Mth.nextFloat(this.getRandom(), 0.5F, 0.7F));
        this.playSound(SoundEvents.ANVIL_PLACE, this.getSoundVolume(), Mth.nextFloat(this.getRandom(), 1.0F, 0.6F));
    }

    public int getDamageTime() {
        return 30;
    }

    public float getDamageCap() {
        return 35.0F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 480.0D).add(Attributes.ATTACK_DAMAGE, 10.0D).add(Attributes.ARMOR, 7.5D).add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.FOLLOW_RANGE, 1024.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new VzlingPathNavigateGround(this, level);
    }

    public boolean hurt(DamageSource source, float amount) {
        if (!this.isRetiring() && !this.updateRetire) {
            if (!source.is(DamageTypeTags.IS_FALL) && !source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.IS_FREEZING) && !source.is(DamageTypeTags.IS_EXPLOSION)) {
                if (source.getEntity() instanceof LivingEntity livingAttacker) {
                    if (livingAttacker instanceof SoulSkeletonEntity) {
                        SoulSkeletonEntity soulSkeleton = (SoulSkeletonEntity)livingAttacker;
                        LivingEntity skeletonOwner = soulSkeleton.getOwner();
                        if (skeletonOwner != null && skeletonOwner.getUUID().equals(this.getUUID())) {
                            return false;
                        }
                    }
                }

                if (source.is(DamageTypeTags.IS_PROJECTILE) && this.getRandom().nextInt(2) == 0 && this.canBlock(source)) {
                    this.playSound(SoundEvents.ANVIL_LAND, 2.0F, 0.8F);
                    if (!this.isUsingSkill()) {
                        MiscUtil.sendAnimationPacket(this, 0, this.BLOCK.getId());
                    }

                    if (this.level() instanceof ServerLevel slevel) {
                        Vec3 position = VecUtil.offsetForward(this.position().add(0.0D, 0.25D, 0.0D), 0.0F, this.yBodyRot, 2.0D);
                        Vec3 direction = Vec3.directionFromRotation(-this.getXRot(), this.yHeadRot).scale(0.25D);
                        slevel.sendParticles(new VerticalRippleParticleOptions(0.0F, -this.yBodyRot, 0.0F, 8.5F, 10), position.x(), position.y() + 2.5D, position.z(), 0, direction.x(), direction.y(), direction.z(), 1.0D);
                    }

                    if (this.getPhase() < 2) {
                        this.heal(this.level().dimension() == Level.NETHER ? 8.0F : 4.0F);
                    } else {
                        this.heal(this.level().dimension() == Level.NETHER ? 6.0F : 3.0F);
                    }

                    return false;
                } else {
                    return super.hurt(source, amount);
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public boolean canBlock(DamageSource source) {
        boolean flag = false;
        if (source.getDirectEntity() instanceof AbstractArrow abstractarrow) {
            if (abstractarrow.getPierceLevel() > 0) {
                flag = true;
            }
        }

        if (!source.is(DamageTypeTags.BYPASSES_SHIELD) && !flag) {
            Vec3 vec32 = source.getSourcePosition();
            if (vec32 != null) {
                Vec3 vec3 = this.getViewVector(1.0F);
                Vec3 vec31 = vec32.vectorTo(this.position()).normalize();
                vec31 = new Vec3(vec31.x, 0.0D, vec31.z);
                if (vec31.dot(vec3) < 0.0D) {
                    return true;
                }
            }
        }

        return false;
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FreezeGoal(() -> !this.isSpawned() || this.phaseTransitioning || this.updateRetire || this.isRetiring()));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MoveToTargetGoal(this, 1.0D, false));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, false));
    }

    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    private void stopAllAnimStates() {
        this.stopAnimation(this.HOLD_MACE);
        this.stopAnimation(this.P2HOLD_MACE);
        this.stopAnimation(this.SMASH);
        this.stopAnimation(this.DOUBLE_ATTACK);
        this.stopAnimation(this.SWING);
        this.stopAnimation(this.BLOCK);
        this.stopAnimation(this.TAKE);
        this.stopAnimation(this.BACK);
        this.stopAnimation(this.P2TAKE);
        this.stopAnimation(this.P2BACK);
        this.stopAnimation(this.SUMMON);
        this.stopAnimation(this.SPIN);
    }

    public List<Integer> getSkillPool() {
        List<Integer> pool = this.getPhase() > 1 ? List.of(0, 1, 2, 4, 6, 5, 3) : List.of(0, 1, 2, 4, 6);
        if (this.getPhase() > 1 && this.countOwnedSkeletonsNearby() > 2) {
            pool = pool.stream().filter((id) -> id != 3).toList();
        }

        return pool;
    }

    private int countOwnedSkeletonsNearby() {
        return this.level().isClientSide ? 0 : this.level().getEntitiesOfClass(SoulSkeletonEntity.class, this.getBoundingBox().inflate(12.0D), (skeleton) -> this.getUUID().equals(skeleton.getOwnerUUID())).size();
    }

    protected void playStepSound(@NotNull BlockPos pPos, @NotNull BlockState pState) {
    }

    public SkillManager<? extends ISkillEntity> getSkillManager() {
        return this.skillManager;
    }

    public boolean isRetiring() {
        return this.entityData.get(RETIRING);
    }

    public void setRetiring(boolean retiring) {
        this.entityData.set(RETIRING, retiring);
    }

    public int getOfferedItem() {
        return this.entityData.get(OFFERED_ITEM);
    }

    public void setOfferedItem(int offeredItem) {
        this.entityData.set(OFFERED_ITEM, offeredItem);
    }

    public boolean canAcceptOffer() {
        return this.isAlive() && this.isSpawned() && !this.phaseTransitioning && !this.isRetiring() && !this.updateRetire && this.getOfferedItem() == 0;
    }

    // GROID: he could be offered a Wraith Token or an Ancient Relic to end the fight in peace; neither is ported, so no offer is taken
    public boolean acceptOffer(ItemStack stack, Player player) {
        return false;
    }

    public @NotNull InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.acceptOffer(stack, player)) {
            this.updateRetire = true;
            return InteractionResult.SUCCESS;
        } else {
            return super.interactAt(player, vec, hand);
        }
    }
}
