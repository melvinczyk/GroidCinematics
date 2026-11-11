package com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.IABossMonsters;

import com.groid.cinematics.added.dodo.client.particle.RingParticle;
import com.groid.cinematics.added.dodo.config.DoConfig;
import com.groid.cinematics.added.dodo.entity.AI.EntityAINearestTarget3D;
import com.groid.cinematics.added.dodo.entity.AI.HurtByNearestTargetGoal;
import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.AI.InternalAttackGoal;
import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.AI.InternalMoveGoal;
import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.AI.InternalStateGoal;
import com.groid.cinematics.added.dodo.entity.effect.Cm_Falling_Block_Entity;
import com.groid.cinematics.added.dodo.entity.effect.EntityWitherBreath;
import com.groid.cinematics.added.dodo.entity.effect.ScreenShake_Entity;
import net.minecraft.server.level.ServerBossEvent;
import com.groid.cinematics.added.dodo.entity.etc.IHoldEntity;
import com.groid.cinematics.added.dodo.entity.etc.SmartBodyHelper2;
import com.groid.cinematics.added.dodo.entity.etc.path.CMPathNavigateGround;
import com.groid.cinematics.added.dodo.init.ModSounds;
import com.groid.cinematics.added.dodo.init.ModTag;
import com.google.common.collect.UnmodifiableIterator;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.ForgeEventFactory;

public class Dead_Horn_Entity extends IABoss_monster implements IHoldEntity {
   public AnimationState idleAnimationState = new AnimationState();
   public AnimationState L_BiteAnimationState = new AnimationState();
   public AnimationState R_BiteAnimationState = new AnimationState();
   public AnimationState Try_ComboAnimationState = new AnimationState();
   public AnimationState Head_StompAnimationState = new AnimationState();
   public AnimationState Left_Hand_SweepAnimationState = new AnimationState();
   public AnimationState Right_Hand_SweepAnimationState = new AnimationState();
   public AnimationState Charge_AnimationState = new AnimationState();
   public AnimationState Back_step_1_AnimationState = new AnimationState();
   public AnimationState Roar_AnimationState = new AnimationState();
   public AnimationState Tail_Spin_AnimationState = new AnimationState();
   public AnimationState Two_Bite_AnimationState = new AnimationState();
   public AnimationState Left_Hand_Sweep2AnimationState = new AnimationState();
   public AnimationState Right_Hand_Sweep2AnimationState = new AnimationState();
   public AnimationState Head_Stomp2AnimationState = new AnimationState();
   public AnimationState DeadAnimationState = new AnimationState();
   public AnimationState BreathAnimationState = new AnimationState();
   public AnimationState Scratch_ComboAnimationState = new AnimationState();
   public AnimationState Back_step_2_AnimationState = new AnimationState();
   public AnimationState Bite_Grab_StartAnimationState = new AnimationState();
   public AnimationState Bite_GrabAnimationState = new AnimationState();
   public AnimationState Bite_Grab_failAnimationState = new AnimationState();
   public AnimationState Bite_Grab_fail2AnimationState = new AnimationState();
   private int blockBreakCounter;
   private boolean grab;
   private boolean onLava = false;
   private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(Dead_Horn_Entity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> EYE = SynchedEntityData.defineId(Dead_Horn_Entity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> COMBO = SynchedEntityData.defineId(Dead_Horn_Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> STANDING = SynchedEntityData.defineId(Dead_Horn_Entity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> ACT = SynchedEntityData.defineId(Dead_Horn_Entity.class, EntityDataSerializers.BOOLEAN);
   private int bite_cooldown = 40;
   public static final int BITE_COOLDOWN = 40;
   private boolean counter = false;
   private int head_stomp_cooldown = 180;
   public static final int HEAD_STOMP_COOLDOWN = 180;
   private int try_combo_cooldown = 220;
   public static final int TRY_COMBO_COOLDOWN = 220;
   private int charge_cooldown = 320;
   public static final int CHARGE_COOLDOWN = 320;
   private int back_step_cooldown = 220;
   public static final int BACK_STEP_COOLDOWN = 220;
   private int breathcooldown = 800;
   public static final int BREATHCOOLDOWN = 800;
   public static final int NATURE_HEAL_COOLDOWN = 2000;
   private int timeWithoutTarget;
   private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossBarColor.BLUE, net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS);   // GROID: vanilla bar (was its CMBossInfoServer, a custom bar over its own packets)

   public Dead_Horn_Entity(EntityType entity, Level world) {
      super(entity, world);
      this.xpReward = 35;
      this.setMaxUpStep(1.25F);
      this.setPathfindingMalus(BlockPathTypes.UNPASSABLE_RAIL, 0.0F);
      this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
      setConfigattribute(this, DoConfig.Dead_Horn_HealthMultiplier, DoConfig.Dead_Horn_DamageMultiplier);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByNearestTargetGoal(this));
      this.targetSelector.addGoal(2, new EntityAINearestTarget3D(this, Player.class, false));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.goalSelector.addGoal(4, new InternalMoveGoal(this, false, 1.0D));
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 1, 0, 45, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 40.0F && Dead_Horn_Entity.this.bite_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.bite_cooldown = 40;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 2, 0, 45, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 40.0F && Dead_Horn_Entity.this.bite_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.bite_cooldown = 40;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 3, 0, 85, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 50.0F && Dead_Horn_Entity.this.try_combo_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.try_combo_cooldown = 220;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 17, 0, 60, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 50.0F && Dead_Horn_Entity.this.try_combo_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.try_combo_cooldown = 220;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 20, 22, 17, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 100.0F && Dead_Horn_Entity.this.charge_cooldown <= 0;
         }

         public void stop() {
            if (Dead_Horn_Entity.this.grab) {
               this.entity.setAttackState(21);
               Dead_Horn_Entity.this.grab = false;
            } else {
               super.stop();
            }

            Dead_Horn_Entity.this.charge_cooldown = 320;
         }
      });
      this.goalSelector.addGoal(2, new InternalStateGoal(this, 22, 22, 0, 35, 0));
      this.goalSelector.addGoal(2, new Dead_Horn_Entity.MaledictusSuccessState(this, 21, 21, 23, 150, 0, 30, 3, 3, 2.0D));
      this.goalSelector.addGoal(2, new InternalStateGoal(this, 23, 23, 0, 35, 0));
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 9, 0, 85, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 50.0F && Dead_Horn_Entity.this.head_stomp_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.head_stomp_cooldown = 180;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 4, 0, 90, 0, 0.0F) {
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 13, 0, 85, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 50.0F && Dead_Horn_Entity.this.head_stomp_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.head_stomp_cooldown = 180;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 6, 0, 65, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 60.0F;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 7, 0, 65, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 60.0F;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 14, 0, 80, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 40.0F;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 15, 0, 80, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 40.0F;
         }
      });
      this.goalSelector.addGoal(3, new Dead_Horn_Entity.ShoulderCheck(this, 0, 8, 0, 90, 19, 36.0F, 19, 77, 12.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding();
         }
      });
      this.goalSelector.addGoal(3, new Dead_Horn_Entity.ShoulderCheck(this, 0, 8, 0, 90, 19, 66.0F, 19, 77, 12.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding();
         }
      });
      this.goalSelector.addGoal(3, new Dead_Horn_Entity.Back_StepGoal(this, 0, 5, 0, 60, 16, 8.0F, 50.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.back_step_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.back_step_cooldown = 220;
         }
      });
      this.goalSelector.addGoal(3, new Dead_Horn_Entity.Back_StepGoal(this, 0, 18, 0, 90, 16, 8.0F, 50.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.back_step_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.back_step_cooldown = 220;
         }
      });
      this.goalSelector.addGoal(0, new Dead_Horn_Entity.DeadPhaseChangeGoal(this, 0, 10, 0, 120));
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 11, 0, 55, 10, 8.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 50.0F;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 12, 0, 65, 20, 7.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 60.0F && Dead_Horn_Entity.this.bite_cooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.bite_cooldown = 40;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 16, 0, 110, 90, 80.0F) {
         public boolean canUse() {
            return super.canUse() && Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 60.0F && Dead_Horn_Entity.this.breathcooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.breathcooldown = 800;
         }
      });
      this.goalSelector.addGoal(3, new InternalAttackGoal(this, 0, 24, 0, 110, 90, 80.0F) {
         public boolean canUse() {
            return super.canUse() && !Dead_Horn_Entity.this.getStanding() && Dead_Horn_Entity.this.getRandom().nextFloat() * 100.0F < 80.0F && Dead_Horn_Entity.this.breathcooldown <= 0;
         }

         public void stop() {
            super.stop();
            Dead_Horn_Entity.this.breathcooldown = 800;
         }
      });
   }

   public static AttributeSupplier.Builder deadhorn() {
      return Monster.createMonsterAttributes().add(Attributes.FOLLOW_RANGE, 90.0D).add(Attributes.MOVEMENT_SPEED, (double)0.23F).add(Attributes.ATTACK_DAMAGE, 18.0D).add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.ARMOR_TOUGHNESS, 4.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   public ItemEntity spawnAtLocation(ItemStack stack) {
      ItemEntity itementity = this.spawnAtLocation(stack, 0.0F);
      if (itementity != null) {
         itementity.setGlowingTag(true);
         itementity.setExtendedLifetime();
      }

      return itementity;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean hurt(DamageSource source, float damage) {
      if (!source.is(DamageTypeTags.BYPASSES_SHIELD) && !this.isNoAi() && this.getAttackState() == 5) {
         Vec3 vector3d2 = source.getSourcePosition();
         if (vector3d2 != null) {
            Vec3 vector3d = this.getViewVector(1.0F);
            Vec3 vector3d1 = vector3d2.vectorTo(this.position()).normalize();
            vector3d1 = new Vec3(vector3d1.x, 0.0D, vector3d1.z);
            if (vector3d1.dot(vector3d) < 0.0D) {
               if (this.attackTicks >= 35 && this.attackTicks <= 55) {
                  this.counter = true;
                  return false;
               }

               return super.hurt(source, damage);
            }
         }
      }

      return this.getAttackState() != 21 && this.getAttackState() != 22 ? super.hurt(source, damage) : false;
   }

   public void setStanding(boolean isPower) {
      this.entityData.set(STANDING, isPower);
   }

   public boolean getStanding() {
      return this.entityData.get(STANDING);
   }

   public void handleDamageEvent(DamageSource damageSource) {
      this.walkAnimation.setSpeed(0.0F);
      this.invulnerableTime = 20;
      this.hurtDuration = 10;
      this.hurtTime = this.hurtDuration;
      SoundEvent soundevent = this.getHurtSound(damageSource);
      if (soundevent != null) {
         this.playSound(soundevent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
      }

      this.hurt(this.damageSources().generic(), 0.0F);
      // GROID: the original reached these through an access transformer; Groid World has none, so reflection (SRG names).
      net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(LivingEntity.class, this, damageSource, "f_20958_");
      net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(LivingEntity.class, this, this.level().getGameTime(), "f_20930_");
   }

   public boolean doHurtTarget(Entity target) {
      boolean success = super.doHurtTarget(target);
      if (success && target instanceof LivingEntity livingTarget) {
         if (this.getAttackState() == 10) {
            this.knockBackTarget(livingTarget);
         }
      }

      return success;
   }

   private void knockBackTarget(LivingEntity target) {
      double dx = target.getX() - this.getX();
      double dz = target.getZ() - this.getZ();
      double dist = Math.sqrt(dx * dx + dz * dz);
      if (dist == 0.0D) {
         dist = 0.1D;
      }

      double knockbackPower = 2.5D;
      target.setDeltaMovement(dx / dist * knockbackPower, 0.6D, dz / dist * knockbackPower);
      target.hurtMarked = true;
      this.level().broadcastEntityEvent(this, (byte)4);
   }

   protected int decreaseAirSupply(int air) {
      return air;
   }

   public boolean causeFallDamage(float p_148711_, float p_148712_, DamageSource p_148713_) {
      return false;
   }

   public AnimationState getAnimationState(String input) {
      if (input == "idle") {
         return this.idleAnimationState;
      } else if (input == "l_bite") {
         return this.L_BiteAnimationState;
      } else if (input == "r_bite") {
         return this.R_BiteAnimationState;
      } else if (input == "try_combo") {
         return this.Try_ComboAnimationState;
      } else if (input == "head_stomp") {
         return this.Head_StompAnimationState;
      } else if (input == "left_hand_sweep") {
         return this.Left_Hand_SweepAnimationState;
      } else if (input == "right_hand_sweep") {
         return this.Right_Hand_SweepAnimationState;
      } else if (input == "charge") {
         return this.Charge_AnimationState;
      } else if (input == "back_step_1") {
         return this.Back_step_1_AnimationState;
      } else if (input == "roar") {
         return this.Roar_AnimationState;
      } else if (input == "tail_spin") {
         return this.Tail_Spin_AnimationState;
      } else if (input == "two_bite") {
         return this.Two_Bite_AnimationState;
      } else if (input == "left_hand_sweep2") {
         return this.Left_Hand_Sweep2AnimationState;
      } else if (input == "right_hand_sweep2") {
         return this.Right_Hand_Sweep2AnimationState;
      } else if (input == "head_stomp2") {
         return this.Head_Stomp2AnimationState;
      } else if (input == "dead") {
         return this.DeadAnimationState;
      } else if (input == "breath") {
         return this.BreathAnimationState;
      } else if (input == "scratch_combo") {
         return this.Scratch_ComboAnimationState;
      } else if (input == "back_step_2") {
         return this.Back_step_2_AnimationState;
      } else if (input == "bite_grab_start") {
         return this.Bite_Grab_StartAnimationState;
      } else if (input == "bite_grab2") {
         return this.Bite_GrabAnimationState;
      } else if (input == "bite_grab_fail") {
         return this.Bite_Grab_failAnimationState;
      } else {
         return input == "bite_grab_fail2" ? this.Bite_Grab_fail2AnimationState : new AnimationState();
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(COMBO, 0);
      this.entityData.define(STANDING, false);
      this.entityData.define(FLYING, false);
   }

   public int getCombo() {
      return this.entityData.get(COMBO);
   }

   public void setEye(boolean weapon) {
      this.entityData.set(EYE, weapon);
   }

   public boolean getAct() {
      return this.entityData.get(ACT);
   }

   public boolean getOnLava() {
      return this.onLava;
   }

   public void setCustomName(@Nullable Component name) {
      super.setCustomName(name);
      this.bossEvent.setName(this.getDisplayName());
   }

   public boolean isFlying() {
      return this.entityData.get(FLYING);
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossEvent.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor p29678, DifficultyInstance p29679, MobSpawnType p29680, @Nullable SpawnGroupData p29681, @Nullable CompoundTag p29682) {
      return super.finalizeSpawn(p29678, p29679, p29680, p29681, p29682);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> p_21104_) {
      if (ATTACK_STATE.equals(p_21104_)) {
         switch (this.getAttackState()) {
            case 0:
               this.stopAllAnimationStates();
               break;
            case 1:
               this.stopAllAnimationStates();
               this.L_BiteAnimationState.startIfStopped(this.tickCount);
               break;
            case 2:
               this.stopAllAnimationStates();
               this.R_BiteAnimationState.startIfStopped(this.tickCount);
               break;
            case 3:
               this.stopAllAnimationStates();
               this.Try_ComboAnimationState.startIfStopped(this.tickCount);
               break;
            case 4:
               this.stopAllAnimationStates();
               this.DeadAnimationState.startIfStopped(this.tickCount);
               break;
            case 5:
               this.stopAllAnimationStates();
               this.Back_step_1_AnimationState.startIfStopped(this.tickCount);
               break;
            case 6:
               this.stopAllAnimationStates();
               this.Left_Hand_SweepAnimationState.startIfStopped(this.tickCount);
               break;
            case 7:
               this.stopAllAnimationStates();
               this.Right_Hand_SweepAnimationState.startIfStopped(this.tickCount);
               break;
            case 8:
               this.stopAllAnimationStates();
               this.Charge_AnimationState.startIfStopped(this.tickCount);
               break;
            case 9:
               this.stopAllAnimationStates();
               this.Head_StompAnimationState.startIfStopped(this.tickCount);
               break;
            case 10:
               this.stopAllAnimationStates();
               this.Roar_AnimationState.startIfStopped(this.tickCount);
               break;
            case 11:
               this.stopAllAnimationStates();
               this.Tail_Spin_AnimationState.startIfStopped(this.tickCount);
               break;
            case 12:
               this.stopAllAnimationStates();
               this.Two_Bite_AnimationState.startIfStopped(this.tickCount);
               break;
            case 13:
               this.stopAllAnimationStates();
               this.Head_Stomp2AnimationState.startIfStopped(this.tickCount);
               break;
            case 14:
               this.stopAllAnimationStates();
               this.Left_Hand_Sweep2AnimationState.startIfStopped(this.tickCount);
               break;
            case 15:
               this.stopAllAnimationStates();
               this.Right_Hand_Sweep2AnimationState.startIfStopped(this.tickCount);
               break;
            case 16:
               this.stopAllAnimationStates();
               this.BreathAnimationState.startIfStopped(this.tickCount);
               break;
            case 17:
               this.stopAllAnimationStates();
               this.Scratch_ComboAnimationState.startIfStopped(this.tickCount);
               break;
            case 18:
               this.stopAllAnimationStates();
               this.Back_step_2_AnimationState.startIfStopped(this.tickCount);
            case 19:
            default:
               break;
            case 20:
               this.stopAllAnimationStates();
               this.Bite_Grab_StartAnimationState.startIfStopped(this.tickCount);
               break;
            case 21:
               this.stopAllAnimationStates();
               this.Bite_GrabAnimationState.startIfStopped(this.tickCount);
               break;
            case 22:
               this.stopAllAnimationStates();
               this.Bite_Grab_failAnimationState.startIfStopped(this.tickCount);
               break;
            case 23:
               this.stopAllAnimationStates();
               this.Bite_Grab_fail2AnimationState.startIfStopped(this.tickCount);
               break;
            case 24:
               this.stopAllAnimationStates();
               this.BreathAnimationState.startIfStopped(this.tickCount);
         }
      }

      super.onSyncedDataUpdated(p_21104_);
   }

   public void stopAllAnimationStates() {
      this.L_BiteAnimationState.stop();
      this.R_BiteAnimationState.stop();
      this.Try_ComboAnimationState.stop();
      this.Head_StompAnimationState.stop();
      this.Left_Hand_SweepAnimationState.stop();
      this.Right_Hand_SweepAnimationState.stop();
      this.Charge_AnimationState.stop();
      this.Back_step_1_AnimationState.stop();
      this.Roar_AnimationState.stop();
      this.Tail_Spin_AnimationState.stop();
      this.Two_Bite_AnimationState.stop();
      this.Left_Hand_Sweep2AnimationState.stop();
      this.Right_Hand_Sweep2AnimationState.stop();
      this.Head_Stomp2AnimationState.stop();
      this.DeadAnimationState.stop();
      this.BreathAnimationState.stop();
      this.Scratch_ComboAnimationState.stop();
      this.Back_step_2_AnimationState.stop();
      this.Bite_Grab_StartAnimationState.stop();
      this.Bite_GrabAnimationState.stop();
      this.Bite_Grab_failAnimationState.stop();
      this.Bite_Grab_fail2AnimationState.stop();
   }

   public void die(DamageSource p_21014_) {
      super.die(p_21014_);
      this.setAttackState(4);
      this.setFlying(false);
   }

   public int deathtimer() {
      return 90;
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.idleAnimationState.animateWhen(this.getAttackState() == 0, this.tickCount);
      } else {
         if (this.timeWithoutTarget > 0) {
            --this.timeWithoutTarget;
         }

         LivingEntity target = this.getTarget();
         if (target != null) {
            this.timeWithoutTarget = 2000;
         }

         if (this.timeWithoutTarget <= 0 && !this.isNoAi() && this.tickCount % 20 == 0) {
            this.heal(this.getMaxHealth() / 10.0F);
         }
      }

      this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
      if (this.bite_cooldown > 0) {
         --this.bite_cooldown;
      }

      if (this.head_stomp_cooldown > 0) {
         --this.head_stomp_cooldown;
      }

      if (this.try_combo_cooldown > 0) {
         --this.try_combo_cooldown;
      }

      if (this.charge_cooldown > 0) {
         --this.charge_cooldown;
      }

      if (this.back_step_cooldown > 0) {
         --this.back_step_cooldown;
      }

      if (this.breathcooldown > 0) {
         --this.breathcooldown;
      }

      if (!this.getPassengers().isEmpty() && ((Entity)this.getPassengers().get(0)).isShiftKeyDown() && this.getAttackState() == 4) {
         ((Entity)this.getPassengers().get(0)).setShiftKeyDown(false);
      }

   }

   public void aiStep() {
      super.aiStep();
      if (this.getAttackState() == 1 && this.attackTicks == 15) {
         this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
      }

      if (this.getAttackState() == 2 && this.attackTicks == 15) {
         this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
      }

      if (this.getAttackState() == 3) {
         if (this.attackTicks == 15) {
            this.AreaAttack(10.4F, 5.75F, 120.0F, 0.8F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
         }

         if (this.attackTicks == 35) {
            this.AreaAttack(10.4F, 5.75F, 120.0F, 0.8F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
         }

         if (this.attackTicks == 62) {
            this.AreaAttack(10.4F, 5.75F, 120.0F, 1.0F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 20.0F, 0.08F, 0, 20);
         }
      }

      if (this.getAttackState() == 17) {
         if (this.attackTicks == 13) {
            this.AreaAttack(10.4F, 5.75F, 120.0F, 0.8F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
         }

         if (this.attackTicks == 42) {
            this.AreaAttack(10.4F, 5.75F, 120.0F, 0.8F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
         }
      }

      if (this.getAttackState() == 9) {
         if (this.attackTicks == 45) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 1.0F, 0, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 20.0F, 0.08F, 0, 20);
         }

         if (this.attackTicks == 60) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 1.0F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 20.0F, 0.06F, 0, 20);
         }
      }

      if (this.getAttackState() == 13) {
         for(int l = 21; l <= 52; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 36;
               int d2 = l - 35;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
               this.StompDamage(2.0F, d, 6, 0.9F, 5.0F, 0.0F, 80, 0.6F, 0.05F);
               this.StompDamage(2.0F, d2, 6, 0.9F, 5.0F, 0.0F, 80, 0.6F, 0.05F);
            }
         }

         if (this.attackTicks == 37) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 1.0F, 0, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 20.0F, 0.08F, 0, 20);
         }

         if (this.attackTicks == 50) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 1.0F, 120, false);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 20.0F, 0.06F, 0, 20);
         }
      }

      if (this.getAttackState() == 6) {
         if (this.attackTicks == 10) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }

         if (this.attackTicks == 25) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }
      }

      if (this.getAttackState() == 7) {
         if (this.attackTicks == 10) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }

         if (this.attackTicks == 25) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }
      }

      if (this.getAttackState() == 21) {
         if (this.attackTicks == 125) {
            this.playSound(SoundEvents.GENERIC_EXPLODE, 0.5F, 1.0F + this.getRandom().nextFloat() * 0.1F);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 15.0F, 0.2F, 0, 40);
            this.AreaAttack(5.4F, 5.75F, 360.0F, 1.8F, 0, false);
         }

         if (this.attackTicks == 20) {
            this.playSound((SoundEvent)ModSounds.FLAP1.get(), 1.0F, 0.8F);
         }

         if (this.attackTicks == 45) {
            this.playSound((SoundEvent)ModSounds.FLAP2.get(), 1.0F, 0.8F);
         }

         if (this.attackTicks == 65) {
            this.playSound((SoundEvent)ModSounds.FLAP3.get(), 1.0F, 0.8F);
         }

         if (this.attackTicks == 70) {
            this.playSound((SoundEvent)ModSounds.ELYTRA.get(), 0.2F, 0.8F);
         }

         for(int l = 110; l <= 155; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 125;
               int d2 = l - 124;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
               this.StompDamage(2.0F, d, 6, 3.9F, 5.0F, 0.0F, 80, 0.9F, 0.05F);
               this.StompDamage(2.0F, d2, 6, 3.9F, 5.0F, 0.0F, 80, 0.9F, 0.05F);
            }
         }

         if (this.attackTicks == 125) {
            this.AreaAttack(5.4F, 5.75F, 360.0F, 0.8F, 0, false);
         }
      }

      if (this.getAttackState() == 8) {
         if (this.attackTicks == 22 || this.attackTicks == 27 || this.attackTicks == 32 || this.attackTicks == 37 || this.attackTicks == 42 || this.attackTicks == 47 || this.attackTicks == 52 || this.attackTicks == 57 || this.attackTicks == 62 || this.attackTicks == 67 || this.attackTicks == 72 || this.attackTicks == 77) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 20.0F, 0.15F, 0, 6);
         }

         if (this.attackTicks > 19 && this.attackTicks < 77) {
            if (!this.level().isClientSide && ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
               this.ChargeBlockBreaking();
            }

            double yaw = Math.toRadians((double)(this.getYRot() + 90.0F));
            double xExpand = 2.0D * Math.cos(yaw);
            double zExpand = 2.0D * Math.sin(yaw);
            AABB attackRange = this.getBoundingBox().inflate(0.75D, 0.75D, 0.75D).expandTowards(xExpand, 0.0D, zExpand);

            for(LivingEntity Lentity : this.level().getEntitiesOfClass(LivingEntity.class, attackRange)) {
               if (!this.isAlliedTo(Lentity) && !(Lentity instanceof Dead_Horn_Entity) && Lentity != this) {
                  boolean flag = Lentity.hurt(this.damageSources().mobAttack(this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.0F);
                  if (flag) {
                     double theta = (double)this.yBodyRot * (Math.PI / 180D);
                     ++theta;
                     double vec = -2.5D;
                     double vecX = Math.cos(theta);
                     double vecZ = Math.sin(theta);
                     double d0 = Lentity.getX() - (this.getX() + vec * vecX);
                     double d1 = Lentity.getZ() - (this.getZ() + vec * vecZ);
                     double d2 = Math.max(d0 * d0 + d1 * d1, 0.05D);
                     double vel = 4.0D;
                     Lentity.push(d0 / d2 * vel, 0.3D, d1 / d2 * vel);
                  }
               }
            }
         }
      }

      if (this.getAttackState() == 11 && this.attackTicks == 36) {
         this.AreaAttack(10.0F, 5.0F, 360.0F, 1.0F, 160, true);
         ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
      }

      if (this.getAttackState() == 12) {
         if (this.attackTicks == 15) {
            this.AreaAttack(10.0F, 5.0F, 360.0F, 1.0F, 0, true);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
         }

         if (this.attackTicks == 41) {
            this.AreaAttack(10.0F, 5.0F, 360.0F, 1.0F, 0, true);
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
         }
      }

      if (this.getAttackState() == 16) {
         if (this.attackTicks == 37 || this.attackTicks == 40 || this.attackTicks == 42 || this.attackTicks == 45 || this.attackTicks == 47 || this.attackTicks == 50 || this.attackTicks == 52 || this.attackTicks == 55 || this.attackTicks == 57 || this.attackTicks == 60 || this.attackTicks == 62 || this.attackTicks == 65 || this.attackTicks == 67 || this.attackTicks == 70 || this.attackTicks == 72 || this.attackTicks == 75 || this.attackTicks == 77 || this.attackTicks == 80 || this.attackTicks == 82 || this.attackTicks == 85 && this.getTarget() != null) {
            this.shootFanBreaths(16, 40.0F, 0.6D);
            this.level().playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F);
         }

         if (this.attackTicks == 105) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 130.0F, 0.06F, 0, 10);
         }
      }

      if (this.getAttackState() == 24) {
         if (this.attackTicks == 37 || this.attackTicks == 40 || this.attackTicks == 42 || this.attackTicks == 45 || this.attackTicks == 47 || this.attackTicks == 50 || this.attackTicks == 52 || this.attackTicks == 55 || this.attackTicks == 57 || this.attackTicks == 60 || this.attackTicks == 62 || this.attackTicks == 65 || this.attackTicks == 67 || this.attackTicks == 70 || this.attackTicks == 72 || this.attackTicks == 75 || this.attackTicks == 77 || this.attackTicks == 80 || this.attackTicks == 82 || this.attackTicks == 85 && this.getTarget() != null) {
            this.shootFanBreaths(8, 30.0F, 0.6D);
            this.level().playSound((Player)null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F);
         }

         if (this.attackTicks == 105) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 130.0F, 0.06F, 0, 10);
         }
      }

      if (this.getAttackState() == 10) {
         if (this.attackTicks == 25) {
            this.playSound((SoundEvent)ModSounds.DEAD_HORN_ROAR.get(), 2.0F, 0.5F);
         }

         if (this.attackTicks == 40) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 130.0F, 0.03F, 0, 40);
            this.AreaAttack(15.4F, 5.75F, 360.0F, 0.1F, 0, true);
         }

         if (this.attackTicks == 88) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
         }
      }

      if (this.getAttackState() == 5) {
         if (this.attackTicks == 15) {
            this.playSound((SoundEvent)ModSounds.FLAP1.get(), 1.0F, 1.0F);
         }

         if (this.attackTicks == 35) {
            this.playSound((SoundEvent)ModSounds.FLAP2.get(), 1.0F, 1.0F);
         }

         if (this.attackTicks == 45) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
         }
      }

      if (this.getAttackState() == 18) {
         for(int l = 50; l <= 85; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 54;
               int d2 = l - 53;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.04F, 0, 20);
               this.StompDamage(2.0F, d, 6, 0.9F, 2.0F, 0.0F, 0, 0.6F, 0.05F);
               this.StompDamage(2.0F, d2, 6, 0.9F, 2.0F, 0.0F, 0, 0.6F, 0.05F);
            }
         }

         if (this.attackTicks == 15) {
            this.playSound((SoundEvent)ModSounds.FLAP1.get(), 1.0F, 1.0F);
         }

         if (this.attackTicks == 35) {
            this.playSound((SoundEvent)ModSounds.FLAP2.get(), 1.0F, 1.0F);
         }

         if (this.attackTicks == 50) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.04F, 0, 10);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 0.5F, 1.0F + this.getRandom().nextFloat() * 0.1F);
         }
      }

      if (this.getAttackState() == 4 && this.attackTicks == 75) {
         ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
      }

      if (this.getAttackState() == 20 && this.attackTicks == 15) {
         this.Grab(80.0D, 3.0D, 1.0D, 1.0F, 160, true);
         ScreenShake_Entity.ScreenShake(this.level(), this.position(), 30.0F, 0.02F, 0, 10);
      }

      if (this.getAttackState() == 14) {
         for(int l = 21; l <= 46; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 24;
               int d2 = l - 23;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.04F, 0, 20);
               this.StompDamage(0.5F, d, 6, 0.9F, 2.0F, 2.5F, 0, 0.6F, 0.05F);
               this.StompDamage(0.5F, d2, 6, 0.9F, 2.0F, 2.5F, 0, 0.6F, 0.05F);
            }
         }

         for(int l = 21; l <= 72; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 56;
               int d2 = l - 55;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.04F, 0, 20);
               this.StompDamage(0.5F, d, 6, 0.9F, 2.0F, 2.5F, 0, 0.6F, 0.05F);
               this.StompDamage(0.5F, d2, 6, 0.9F, 2.0F, 2.5F, 0, 0.6F, 0.05F);
            }
         }

         if (this.attackTicks == 10) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }

         if (this.attackTicks == 25) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }

         if (this.attackTicks == 25) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
         }
      }

      if (this.getAttackState() == 15) {
         for(int l = 21; l <= 46; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 24;
               int d2 = l - 23;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.04F, 0, 20);
               this.StompDamage(0.5F, d, 6, 0.9F, 2.0F, -2.5F, 0, 0.6F, 0.05F);
               this.StompDamage(0.5F, d2, 6, 0.9F, 2.0F, -2.5F, 0, 0.6F, 0.05F);
            }
         }

         for(int l = 21; l <= 72; l += 2) {
            if (this.attackTicks == l) {
               int d = l - 56;
               int d2 = l - 55;
               ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.04F, 0, 20);
               this.StompDamage(0.5F, d, 6, 0.9F, 2.0F, -2.5F, 0, 0.6F, 0.05F);
               this.StompDamage(0.5F, d2, 6, 0.9F, 2.0F, -2.5F, 0, 0.6F, 0.05F);
            }
         }

         if (this.attackTicks == 10) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }

         if (this.attackTicks == 25) {
            this.AreaAttack(8.4F, 5.75F, 120.0F, 0.8F, 0, false);
         }

         if (this.attackTicks == 25) {
            ScreenShake_Entity.ScreenShake(this.level(), this.position(), 10.0F, 0.06F, 0, 20);
         }
      }

   }

   private void Makeparticle(float size, float vec, float math) {
      if (this.level().isClientSide) {
         float f = Mth.cos(this.yBodyRot * ((float)Math.PI / 180F));
         float f1 = Mth.sin(this.yBodyRot * ((float)Math.PI / 180F));
         double theta = (double)this.yBodyRot * (Math.PI / 180D);
         ++theta;
         double vecX = Math.cos(theta);
         double vecZ = Math.sin(theta);

         for(int i1 = 0; i1 < 80 + this.random.nextInt(12); ++i1) {
            double DeltaMovementX = this.getRandom().nextGaussian() * 0.07D;
            double DeltaMovementY = this.getRandom().nextGaussian() * 0.07D;
            double DeltaMovementZ = this.getRandom().nextGaussian() * 0.07D;
            float angle = ((float)Math.PI / 180F) * this.yBodyRot + (float)i1;
            double extraX = (double)(size * Mth.sin((float)(Math.PI + (double)angle)));
            double extraY = (double)0.3F;
            double extraZ = (double)(size * Mth.cos(angle));
            int hitX = Mth.floor(this.getX() + (double)vec * vecX + extraX);
            int hitY = Mth.floor(this.getY());
            int hitZ = Mth.floor(this.getZ() + (double)vec * vecZ + extraZ);
            BlockPos hit = new BlockPos(hitX, hitY, hitZ);
            BlockState block = this.level().getBlockState(hit.below());
            if (block.getRenderShape() != RenderShape.INVISIBLE) {
               this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, block), this.getX() + (double)vec * vecX + extraX + (double)(f * math), this.getY() + extraY, this.getZ() + (double)vec * vecZ + extraZ + (double)(f1 * math), DeltaMovementX, DeltaMovementY, DeltaMovementZ);
            }
         }

         this.level().addParticle(new RingParticle.RingData(0.0F, ((float)Math.PI / 2F), 30, 1.0F, 1.0F, 1.0F, 1.0F, 20.0F, false, RingParticle.EnumRingBehavior.GROW_THEN_SHRINK), this.getX() + (double)vec * vecX + (double)(f * math), this.getY() + (double)0.2F, this.getZ() + (double)vec * vecZ + (double)(f1 * math), 0.0D, 0.0D, 0.0D);
      }

   }

   private void UpperAreaAttack(float range, float height, float arc, float damage, int shieldbreakticks, boolean knockback) {
      List<LivingEntity> entitiesHit = this.getEntityLivingBaseNearby((double)range, (double)height, (double)range, (double)range);
      if (!this.level().isClientSide) {
         for(LivingEntity entityHit : entitiesHit) {
            float entityHitAngle = (float)((Math.atan2(entityHit.getZ() - this.getZ(), entityHit.getX() - this.getX()) * (180D / Math.PI) - 90.0D) % 360.0D);
            float entityAttackingAngle = this.yBodyRot % 360.0F;
            if (entityHitAngle < 0.0F) {
               entityHitAngle += 360.0F;
            }

            if (entityAttackingAngle < 0.0F) {
               entityAttackingAngle += 360.0F;
            }

            float entityRelativeAngle = entityHitAngle - entityAttackingAngle;
            float entityHitDistance = (float)Math.sqrt((entityHit.getZ() - this.getZ()) * (entityHit.getZ() - this.getZ()) + (entityHit.getX() - this.getX()) * (entityHit.getX() - this.getX()));
            if ((entityHitDistance <= range && entityRelativeAngle <= arc / 2.0F && entityRelativeAngle >= -arc / 2.0F || entityRelativeAngle >= 360.0F - arc / 2.0F || entityRelativeAngle <= -360.0F + arc / 2.0F) && !this.isAlliedTo(entityHit) && !(entityHit instanceof Dead_Horn_Entity) && entityHit != this) {
               DamageSource damagesource = this.damageSources().mobAttack(this);
               boolean hurt = entityHit.hurt(damagesource, (float)(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)damage));
               if (entityHit.isDamageSourceBlocked(damagesource) && entityHit instanceof Player) {
                  Player player = (Player)entityHit;
                  if (shieldbreakticks > 0) {
                     this.disableShield(player, shieldbreakticks);
                  }
               }

               double d0 = entityHit.getX() - this.getX();
               double d1 = entityHit.getZ() - this.getZ();
               double d2 = Math.max(d0 * d0 + d1 * d1, 0.001D);
               if (hurt && knockback) {
                  entityHit.setDeltaMovement(entityHit.getDeltaMovement().add(0.0D, (double)0.8F, 0.0D));
               }
            }
         }
      }

   }

   public void setFlying(boolean flying) {
      this.entityData.set(FLYING, flying);
   }

   private void AreaAttack(float range, float height, float arc, float damage, int shieldbreakticks, boolean knockback) {
      for(LivingEntity entityHit : this.getEntityLivingBaseNearby((double)range, (double)height, (double)range, (double)range)) {
         float entityHitAngle = (float)((Math.atan2(entityHit.getZ() - this.getZ(), entityHit.getX() - this.getX()) * (180D / Math.PI) - 90.0D) % 360.0D);
         float entityAttackingAngle = this.yBodyRot % 360.0F;
         if (entityHitAngle < 0.0F) {
            entityHitAngle += 360.0F;
         }

         if (entityAttackingAngle < 0.0F) {
            entityAttackingAngle += 360.0F;
         }

         float entityRelativeAngle = entityHitAngle - entityAttackingAngle;
         float entityHitDistance = (float)Math.sqrt((entityHit.getZ() - this.getZ()) * (entityHit.getZ() - this.getZ()) + (entityHit.getX() - this.getX()) * (entityHit.getX() - this.getX()));
         if ((entityHitDistance <= range && entityRelativeAngle <= arc / 2.0F && entityRelativeAngle >= -arc / 2.0F || entityRelativeAngle >= 360.0F - arc / 2.0F || entityRelativeAngle <= -360.0F + arc / 2.0F) && !this.isAlliedTo(entityHit) && !(entityHit instanceof Dead_Horn_Entity) && entityHit != this) {
            DamageSource damagesource = this.damageSources().mobAttack(this);
            boolean hurt = entityHit.hurt(damagesource, (float)(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)damage));
            if (entityHit.isDamageSourceBlocked(damagesource) && entityHit instanceof Player) {
               Player player = (Player)entityHit;
               if (shieldbreakticks > 0) {
                  this.disableShield(player, shieldbreakticks);
               }
            }

            double d0 = entityHit.getX() - this.getX();
            double d1 = entityHit.getZ() - this.getZ();
            double d2 = Math.max(d0 * d0 + d1 * d1, 0.001D);
            if (hurt && knockback) {
               entityHit.push(d0 / d2 * 2.75D, 0.15D, d1 / d2 * 2.75D);
            }
         }
      }

   }

   private void StompDamage(float spreadarc, int distance, int height, float mxy, float vec, float math, int shieldbreakticks, float damage, float hpdamage) {
      double perpFacing = (double)this.yBodyRot * (Math.PI / 180D);
      double facingAngle = perpFacing + (Math.PI / 2D);
      int hitY = Mth.floor(this.getBoundingBox().minY - 0.5D);
      double spread = Math.PI * (double)spreadarc;
      int arcLen = Mth.ceil((double)distance * spread);
      float f = Mth.cos(this.yBodyRot * ((float)Math.PI / 180F));
      float f1 = Mth.sin(this.yBodyRot * ((float)Math.PI / 180F));

      for(int i = 0; i < arcLen; ++i) {
         double theta = ((double)i / ((double)arcLen - 1.0D) - 0.5D) * spread + facingAngle;
         double vx = Math.cos(theta);
         double vz = Math.sin(theta);
         double px = this.getX() + vx * (double)distance + (double)vec * Math.cos((double)(this.yBodyRot + 90.0F) * Math.PI / 180.0D) + (double)(f * math);
         double pz = this.getZ() + vz * (double)distance + (double)vec * Math.sin((double)(this.yBodyRot + 90.0F) * Math.PI / 180.0D) + (double)(f1 * math);
         int hitX = Mth.floor(px);
         int hitZ = Mth.floor(pz);
         BlockPos pos = new BlockPos(hitX, hitY + height, hitZ);
         BlockState block = this.level().getBlockState(pos);
         int maxDepth = 30;

         for(int depthCount = 0; depthCount < maxDepth && block.getRenderShape() != RenderShape.MODEL; ++depthCount) {
            pos = pos.below();
            block = this.level().getBlockState(pos);
         }

         if (block.getRenderShape() != RenderShape.MODEL) {
            block = Blocks.AIR.defaultBlockState();
         }

         this.spawnBlocks(hitX, hitY + height, hitZ, (int)(this.getY() - (double)height), block, px, pz, mxy, shieldbreakticks, damage, hpdamage);
      }

   }

   private void spawnBlocks(int hitX, int hitY, int hitZ, int lowestYCheck, BlockState blockState, double px, double pz, float mxy, int shieldbreakticks, float damage, float hpdamage) {
      BlockPos blockpos = new BlockPos(hitX, hitY, hitZ);
      BlockState block = this.level().getBlockState(blockpos);
      double d0 = 0.0D;

      do {
         BlockPos blockpos1 = blockpos.below();
         BlockState blockstate = this.level().getBlockState(blockpos1);
         if (blockstate.isFaceSturdy(this.level(), blockpos1, Direction.UP)) {
            if (!this.level().isEmptyBlock(blockpos)) {
               BlockState blockstate1 = this.level().getBlockState(blockpos);
               VoxelShape voxelshape = blockstate1.getCollisionShape(this.level(), blockpos);
               if (!voxelshape.isEmpty()) {
                  d0 = voxelshape.max(Axis.Y);
               }
            }
            break;
         }

         blockpos = blockpos.below();
      } while(blockpos.getY() >= Mth.floor((float)lowestYCheck) - 1);

      Cm_Falling_Block_Entity fallingBlockEntity = new Cm_Falling_Block_Entity(this.level(), (double)hitX + 0.5D, (double)blockpos.getY() + d0 + 0.5D, (double)hitZ + 0.5D, blockState, 10);
      fallingBlockEntity.push(0.0D, 0.2D + this.getRandom().nextGaussian() * 0.04D, 0.0D);
      this.level().addFreshEntity(fallingBlockEntity);
      AABB selection = new AABB(px - 0.5D, (double)blockpos.getY() + d0 - 1.0D, pz - 0.5D, px + 0.5D, (double)blockpos.getY() + d0 + (double)mxy, pz + 0.5D);

      for(LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, selection)) {
         if (!this.isAlliedTo(entity) && entity != this) {
            DamageSource damagesource = this.damageSources().mobAttack(this);
            entity.hurt(damagesource, (float)(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * (double)damage + (double)(entity.getMaxHealth() * hpdamage)));
            if (entity.isDamageSourceBlocked(damagesource) && entity instanceof Player) {
               Player player = (Player)entity;
               if (shieldbreakticks > 0) {
                  this.disableShield(player, shieldbreakticks);
               }
            }
         }
      }

   }

   public void shootFanBreaths(int count, float spreadAngleDeg, double baseSpeed) {
      Vec3 look = this.getLookAngle();
      double baseYaw = Math.toDegrees(Math.atan2(look.x, look.z));
      double pitch = Math.toDegrees(Math.asin(look.y));
      float startAngle = (float)baseYaw - spreadAngleDeg / 2.0F;
      float angleStep = spreadAngleDeg / (float)(count - 1);
      RandomSource rand = this.getRandom();

      for(int i = 0; i < count; ++i) {
         float angle = startAngle + (float)i * angleStep;
         double yawRad = Math.toRadians((double)angle);
         double pitchRandom = Math.toRadians(pitch + (double)(rand.nextFloat() * 10.0F - 5.0F));
         double speedRandom = baseSpeed + rand.nextDouble() * 0.2D - 0.1D;
         double dx = Math.sin(yawRad) * Math.cos(pitchRandom) * speedRandom;
         double dy = Math.sin(pitchRandom) * speedRandom;
         double dz = Math.cos(yawRad) * Math.cos(pitchRandom) * speedRandom;
         Vec3 velocity = new Vec3(dx, dy, dz);
         Vec3 eye = this.position().add(0.0D, (double)this.getEyeHeight(), 0.0D);
         Vec3 offset = look.normalize().scale(7.0D);
         Vec3 startPos = eye.add(offset);
         EntityWitherBreath breath = new EntityWitherBreath(this.level(), this, startPos, velocity);
         this.level().addFreshEntity(breath);
      }

   }

   public void positionRider(Entity passenger, Entity.MoveFunction moveFunc) {
      double theta = (double)this.yBodyRot * (Math.PI / 180D);
      ++theta;
      double vecX = Math.cos(theta);
      double vecZ = Math.sin(theta);
      double px = this.getX() + (double)3.7F * vecX;
      double pz = this.getZ() + (double)3.7F * vecZ;
      double y = this.getY() + passenger.getMyRidingOffset() + 1.6D;
      if (this.hasPassenger(passenger)) {
         if (this.getAttackState() == 6) {
            if (this.attackTicks == 1) {
               if (passenger instanceof LivingEntity) {
                  LivingEntity living = (LivingEntity)passenger;
                  DamageSource damagesource = this.damageSources().mobAttack(this);
                  boolean flag = living.hurt(damagesource, (float)(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5D));
                  if (flag) {
                     this.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.0F, 0.9F);
                  }
               }

               if (!this.level().isClientSide) {
                  passenger.stopRiding();
               }
            }
         } else if (this.getAttackState() == 21) {
            if (this.attackTicks == 125 && !this.level().isClientSide) {
               passenger.stopRiding();
               boolean var19 = true;
            }
         } else if (this.getAttackState() != 20 && !this.level().isClientSide) {
            passenger.stopRiding();
         }

         moveFunc.accept(passenger, px, y, pz);
      }

   }

   private void ChargeBlockBreaking() {
      boolean flag = false;
      AABB aabb = this.getBoundingBox().inflate(0.5D, 0.2D, 0.5D);

      for(BlockPos blockpos : BlockPos.betweenClosed(Mth.floor(aabb.minX), Mth.floor(this.getY()), Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ))) {
         BlockState blockstate = this.level().getBlockState(blockpos);
         if (!blockstate.isAir() && blockstate.canEntityDestroy(this.level(), blockpos, this) && !blockstate.is(ModTag.NETHERITE_MONSTROSITY_IMMUNE) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, blockstate)) {
            if (this.random.nextInt(6) == 0 && !blockstate.hasBlockEntity()) {
               Cm_Falling_Block_Entity fallingBlockEntity = new Cm_Falling_Block_Entity(this.level(), (double)blockpos.getX() + 0.5D, (double)blockpos.getY() + 0.5D, (double)blockpos.getZ() + 0.5D, blockstate, 20);
               flag = this.level().destroyBlock(blockpos, false, this) || flag;
               fallingBlockEntity.setDeltaMovement(fallingBlockEntity.getDeltaMovement().add(this.position().subtract(fallingBlockEntity.position()).multiply((-1.2D + this.random.nextDouble()) / 3.0D, 0.2D + this.getRandom().nextGaussian() * 0.15D, (-1.2D + this.random.nextDouble()) / 3.0D)));
               this.level().addFreshEntity(fallingBlockEntity);
            } else {
               flag = this.level().destroyBlock(blockpos, false, this) || flag;
            }
         }
      }

   }

   private boolean notLavaCliff(double distance) {
      double theta = (double)this.yBodyRot * (Math.PI / 180D);
      ++theta;
      double vecX = Math.cos(theta);
      double vecZ = Math.sin(theta);
      double px = this.getX() + vecX * distance;
      double pz = this.getZ() + vecZ * distance;
      double checkHeight = -2.5D;
      Vec3 forwardPosition = new Vec3(px, this.getY() + checkHeight, pz);
      BlockState blockStateBelow = this.level().getBlockState(BlockPos.containing(forwardPosition));
      return !blockStateBelow.isAir();
   }

   private void BlockBreaking() {
      if (!this.isNoAi() && !this.level().isClientSide && this.blockBreakCounter == 0 && ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
         for(int a = (int)Math.round(this.getBoundingBox().minX); a <= (int)Math.round(this.getBoundingBox().maxX); ++a) {
            for(int b = (int)Math.round(this.getBoundingBox().minY); b <= (int)Math.round(this.getBoundingBox().maxY) + 1 && b <= 127; ++b) {
               for(int c = (int)Math.round(this.getBoundingBox().minZ); c <= (int)Math.round(this.getBoundingBox().maxZ); ++c) {
                  BlockPos blockpos = new BlockPos(a, b, c);
                  BlockState block = this.level().getBlockState(blockpos);
                  BlockEntity tileEntity = this.level().getBlockEntity(blockpos);
                  if (!block.isAir() && !block.is(ModTag.NETHERITE_MONSTROSITY_IMMUNE)) {
                     boolean flag = this.level().destroyBlock(new BlockPos(a, b, c), this.shouldDropItem(tileEntity));
                     if (flag) {
                        this.blockBreakCounter = 10;
                     }
                  }
               }
            }
         }
      }

   }

   private boolean shouldDropItem(BlockEntity tileEntity) {
      if (tileEntity == null) {
         return this.random.nextInt(3) + 1 == 3;
      } else {
         return true;
      }
   }

   public boolean isPower() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   public void travel(Vec3 travelVector) {
      super.travel(travelVector);
   }

   @Nullable
   public LivingEntity getControllingPassenger() {
      return null;
   }

   public boolean canRiderInteract() {
      return true;
   }

   private void Grab(double inflateXZ, double inflateY, double range, float damage, int shieldbreakticks, boolean maledictio) {
      double yaw = Math.toRadians((double)(this.getYRot() + 3.0F));
      double xExpand = range * Math.cos(yaw);
      double zExpand = range * Math.sin(yaw);
      AABB attackRange = this.getBoundingBox().inflate(inflateXZ, inflateY, inflateXZ).expandTowards(xExpand, 0.0D, zExpand);
      if (!this.level().isClientSide) {
         for(LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, attackRange)) {
            if (!this.isAlliedTo(entity) && entity != this && this.getPassengers().isEmpty()) {
               DamageSource damagesource = this.damageSources().mobAttack(this);
               boolean flag = entity.hurt(damagesource, damage);
               if (entity.isDamageSourceBlocked(damagesource) && entity instanceof Player) {
                  Player player = (Player)entity;
                  if (shieldbreakticks > 0) {
                     this.disableShield(player, shieldbreakticks);
                  }
               }

               if (flag) {
                  this.grab = true;
                  if (!entity.getType().is(ModTag.DEAD_CANT_POKE) && entity.isAlive()) {
                     if (entity.isShiftKeyDown()) {
                        entity.setShiftKeyDown(false);
                     }

                     entity.startRiding(this, true);
                  }
               }
            }
         }
      }

   }

   public Vec3 getDismountLocationForPassenger(LivingEntity p_29487_) {
      Direction direction = this.getMotionDirection();
      if (direction.getAxis() == Axis.Y) {
         return super.getDismountLocationForPassenger(p_29487_);
      } else {
         int[][] aint = DismountHelper.offsetsForDirection(direction);
         BlockPos blockpos = this.blockPosition();
         BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();
         UnmodifiableIterator var6 = p_29487_.getDismountPoses().iterator();

         while(var6.hasNext()) {
            Pose pose = (Pose)var6.next();
            AABB aabb = p_29487_.getLocalBoundsForPose(pose);

            for(int[] aint1 : aint) {
               blockpos$mutableblockpos.set(blockpos.getX() + aint1[0], blockpos.getY(), blockpos.getZ() + aint1[1]);
               double d0 = this.level().getBlockFloorHeight(blockpos$mutableblockpos);
               if (DismountHelper.isBlockFloorValid(d0)) {
                  Vec3 vec3 = Vec3.upFromBottomCenterOf(blockpos$mutableblockpos, d0);
                  if (DismountHelper.canDismountTo(this.level(), p_29487_, aabb.move(vec3))) {
                     p_29487_.setPose(pose);
                     return vec3;
                  }
               }
            }
         }

         return super.getDismountLocationForPassenger(p_29487_);
      }
   }

   public boolean shouldRiderSit() {
      return false;
   }

   public boolean isAlliedTo(Entity entityIn) {
      if (entityIn == this) {
         return true;
      } else if (super.isAlliedTo(entityIn)) {
         return true;
      } else if (!entityIn.getType().is(ModTag.TEAM_MALEDICTUS)) {
         return false;
      } else {
         return this.getTeam() == null && entityIn.getTeam() == null;
      }
   }

   protected BodyRotationControl createBodyControl() {
      return new SmartBodyHelper2(this);
   }

   protected PathNavigation createNavigation(Level worldIn) {
      return new CMPathNavigateGround(this, worldIn);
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

   static class Back_StepGoal extends InternalAttackGoal {
      private final float random;
      private final Dead_Horn_Entity entity;
      private final int getattackstate;

      public Back_StepGoal(Dead_Horn_Entity entity, int attackstate, int attackgetstate, int attackendstate, int attackMaxtick, int attackseetick, float attackrange, float random) {
         super(entity, attackstate, attackgetstate, attackendstate, attackMaxtick, attackseetick, attackrange);
         this.random = random;
         this.entity = entity;
         this.getattackstate = attackgetstate;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      public boolean canUse() {
         LivingEntity target = this.entity.getTarget();
         return super.canUse() && target != null && this.entity.getRandom().nextFloat() * 100.0F < this.random && this.entity.back_step_cooldown <= 0 || this.entity.getAttackState() == this.getattackstate;
      }

      public void start() {
         super.start();
         float speed = -2.5F;
         float dodgeYaw = (float)Math.toRadians((double)(this.entity.getYRot() + 90.0F + this.entity.getRandom().nextFloat() * 120.0F - 60.0F));
         Vec3 m = this.entity.getDeltaMovement().add((double)speed * Math.cos((double)dodgeYaw), 0.0D, (double)speed * Math.sin((double)dodgeYaw));
         this.entity.setDeltaMovement(m.x, 0.8D, m.z);
      }

      public void stop() {
         super.stop();
         this.entity.back_step_cooldown = 220;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }
   }

   static class DeadPhaseChangeGoal extends Goal {
      protected final Dead_Horn_Entity entity;
      private final int getattackstate;
      private final int attackstate;
      private final int attackendstate;
      private final int attackMaxtick;

      public DeadPhaseChangeGoal(Dead_Horn_Entity entity, int getattackstate, int attackstate, int attackendstate, int attackMaxtick) {
         this.entity = entity;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
         this.getattackstate = getattackstate;
         this.attackstate = attackstate;
         this.attackendstate = attackendstate;
         this.attackMaxtick = attackMaxtick;
      }

      public boolean canUse() {
         return !this.entity.getStanding() && this.entity.getAttackState() == this.getattackstate && this.entity.getHealth() <= this.entity.getMaxHealth() * 0.5F;
      }

      public void start() {
         if (this.getattackstate != this.attackstate) {
            this.entity.setAttackState(this.attackstate);
         }

      }

      public void stop() {
         this.entity.setStanding(true);
         this.entity.setAttackState(this.attackendstate);
      }

      public boolean canContinueToUse() {
         return this.attackMaxtick > 0 ? this.entity.attackTicks <= this.attackMaxtick : this.canUse();
      }

      public boolean requiresUpdateEveryTick() {
         return false;
      }
   }

   static class MaledictusSuccessState extends InternalStateGoal {
      private final Dead_Horn_Entity entity;
      private final int startweapon;
      private final int stopweapon;
      private final int attackstrike;
      private final double dropspeed;

      public MaledictusSuccessState(Dead_Horn_Entity entity, int getAttackState, int attackstate, int attackendstate, int attackMaxtick, int attackseetick, int attackstrike, int startbow, int stopbow, double dropspeed) {
         super(entity, getAttackState, attackstate, attackendstate, attackMaxtick, attackseetick);
         this.entity = entity;
         this.attackstrike = attackstrike;
         this.startweapon = startbow;
         this.stopweapon = stopbow;
         this.dropspeed = dropspeed;
      }

      public void start() {
         super.start();
      }

      public void tick() {
         if (this.entity.attackTicks == 19) {
            this.entity.setDeltaMovement(0.0D, 5.2D, 0.0D);
            this.entity.setFlying(true);
         }

         this.entity.setDeltaMovement(0.0D, this.entity.getDeltaMovement().y, 0.0D);
         if (this.entity.attackTicks == this.attackstrike) {
            this.entity.setFlying(false);
         }

      }

      public void stop() {
         super.stop();
      }
   }

   static class ShoulderCheck extends InternalAttackGoal {
      private final Dead_Horn_Entity entity;
      private final int attackshot;
      private final int attackendshot;
      private final float random;

      public ShoulderCheck(Dead_Horn_Entity entity, int getAttackState, int attackstate, int attackendstate, int attackMaxtick, int attackseetick, float attackrange, int attackshot, int attackendshot, float random) {
         super(entity, getAttackState, attackstate, attackendstate, attackMaxtick, attackseetick, attackrange);
         this.entity = entity;
         this.attackshot = attackshot;
         this.attackendshot = attackendshot;
         this.random = random;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      public boolean canUse() {
         LivingEntity target = this.entity.getTarget();
         return super.canUse() && target != null && this.entity.distanceTo(target) >= 5.75F && this.entity.getRandom().nextFloat() * 150.0F < this.random && this.entity.getSensing().hasLineOfSight(target) && this.entity.charge_cooldown <= 0;
      }

      public void start() {
         super.start();
      }

      public void stop() {
         super.stop();
         this.entity.charge_cooldown = 320;
      }

      public void tick() {
         super.tick();
         if (this.entity.attackTicks > this.attackshot && this.entity.attackTicks < this.attackendshot && (this.entity.onGround() || this.entity.getOnLava()) && this.entity.notLavaCliff(2.0D)) {
            Vec3 vector3d = this.entity.getDeltaMovement();
            float f = this.entity.getYRot() * ((float)Math.PI / 180F);
            Vec3 vector3d1 = (new Vec3((double)(-Mth.sin(f)), this.entity.getDeltaMovement().y, (double)Mth.cos(f))).scale(0.5D).add(vector3d.scale(1.0D));
            this.entity.setDeltaMovement(vector3d1.x, this.entity.getDeltaMovement().y, vector3d1.z);
         }

      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }
   }
}
