package com.groid.cinematics.added.legend.entity;

import com.groid.cinematics.added.legend.entity.boss.NaeusEntity;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class DreadSkeletonEntity extends Skeleton {
   private static final int FOLLOWER_LIFE = 1200;
   private static final int MASTER_CHECK_INTERVAL = 20;
   private DreadSkeletonEntity.Role role = DreadSkeletonEntity.Role.ARCHER;
   private @Nullable UUID master;
   private int life = -1;
   private boolean fromDisk;

   public DreadSkeletonEntity(EntityType<? extends DreadSkeletonEntity> type, Level level) {
      super(type, level);
      this.xpReward = 0;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Skeleton.createAttributes().add(Attributes.MAX_HEALTH, 24.0D).add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.FOLLOW_RANGE, 40.0D);
   }

   public void serve(NaeusEntity boss, DreadSkeletonEntity.Role role) {
      this.role = role;
      this.master = boss.getUUID();
      this.equip(role);
      this.setPersistenceRequired();
      if (role == DreadSkeletonEntity.Role.BANNER) {
         this.goalSelector.removeAllGoals((goal) -> true);
         this.targetSelector.removeAllGoals((goal) -> true);
         this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 16.0F));
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
         this.setHealth(40.0F);
         this.setGlowingTag(true);
      }

   }

   public void follow(Player owner) {
      this.role = DreadSkeletonEntity.Role.FOLLOWER;
      this.master = owner.getUUID();
      this.life = 1200;
      this.equip(DreadSkeletonEntity.Role.FOLLOWER);
      this.setPersistenceRequired();
      this.goalSelector.removeAllGoals((goal) -> true);
      this.targetSelector.removeAllGoals((goal) -> true);
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
      this.goalSelector.addGoal(2, new DreadSkeletonEntity.FollowOwnerGoal());
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.targetSelector.addGoal(1, new DreadSkeletonEntity.DefendOwnerGoal());
   }

   private void equip(DreadSkeletonEntity.Role role) {
      this.setItemSlot(EquipmentSlot.MAINHAND, role == DreadSkeletonEntity.Role.BANNER ? ItemStack.EMPTY : new ItemStack(role == DreadSkeletonEntity.Role.ARCHER ? Items.BOW : (role == DreadSkeletonEntity.Role.SWORDSMAN ? Items.IRON_SWORD : Items.STONE_SWORD)));
      if (role == DreadSkeletonEntity.Role.BANNER) {
         this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.PURPLE_BANNER));
      }

      if (role == DreadSkeletonEntity.Role.SWORDSMAN) {
         this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
      }

      for(EquipmentSlot slot : EquipmentSlot.values()) {
         this.setDropChance(slot, 0.0F);
      }

      this.reassessWeaponGoal();
   }

   public DreadSkeletonEntity.Role role() {
      return this.role;
   }

   public @Nullable UUID master() {
      return this.master;
   }

   public boolean isFollowerOf(Player player) {
      return this.role == DreadSkeletonEntity.Role.FOLLOWER && player.getUUID().equals(this.master);
   }

   protected boolean isSunBurnTick() {
      return false;
   }

   public void tick() {
      super.tick();
      Level _pm1 = this.level();
      if (_pm1 instanceof ServerLevel level) {
         if (this.fromDisk) {
            this.discard();
         } else {
            if (this.tickCount % 6 == 0) {
               level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getEyeY() - 0.1D, this.getZ(), 1, 0.15D, 0.1D, 0.15D, 0.0D);
            }

            if (this.role == DreadSkeletonEntity.Role.FOLLOWER) {
               Player owner = this.owner();
               if (--this.life <= 0 || owner == null || !owner.isAlive() || owner.distanceToSqr(this) > 4096.0D) {
                  this.crumble();
               }

            } else {
               if (this.tickCount % 20 == 0) {
                  Entity boss = this.master != null ? level.getEntity(this.master) : null;
                  if (boss instanceof NaeusEntity) {
                     NaeusEntity naeus = (NaeusEntity)boss;
                     if (naeus.isAlive() && !(naeus.distanceToSqr(this) > 9216.0D)) {
                        return;
                     }
                  }

                  this.crumble();
               }

            }
         }
      }
   }

   public void crumble() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel level) {
         if (this.isAlive()) {
            level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0D, this.getZ(), 8, 0.25D, 0.5D, 0.25D, 0.02D);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.8D, this.getZ(), 10, 0.25D, 0.6D, 0.25D, 0.02D);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BONE)), this.getX(), this.getY() + 1.0D, this.getZ(), 12, 0.25D, 0.5D, 0.25D, 0.08D);
            level.playSound((Player)null, this.blockPosition(), SoundEvents.SKELETON_DEATH, SoundSource.HOSTILE, 0.8F, 0.6F);
         }
      }

      this.discard();
   }

   public boolean hurt(DamageSource source, float amount) {
      Entity attacker = source.getEntity();
      return attacker != null && this.isFriend(attacker) ? false : super.hurt(source, amount);
   }

   public boolean canAttack(LivingEntity target) {
      return !this.isFriend(target) && super.canAttack(target);
   }

   private boolean isFriend(Entity other) {
      if (other == this) {
         return true;
      } else if (this.role == DreadSkeletonEntity.Role.FOLLOWER) {
         if (!other.getUUID().equals(this.master)) {
            if (other instanceof DreadSkeletonEntity) {
               DreadSkeletonEntity skeleton = (DreadSkeletonEntity)other;
               if (skeleton.role == DreadSkeletonEntity.Role.FOLLOWER && this.master != null && this.master.equals(skeleton.master)) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else if (!(other instanceof NaeusEntity)) {
         if (other instanceof DreadSkeletonEntity) {
            DreadSkeletonEntity skeleton = (DreadSkeletonEntity)other;
            if (skeleton.role != DreadSkeletonEntity.Role.FOLLOWER) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public boolean isAlliedTo(Entity other) {
      return this.isFriend(other) || super.isAlliedTo(other);
   }

   protected boolean shouldDropLoot() {
      return false;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putString("DreadRole", this.role.name());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.fromDisk = true;
   }

   private @Nullable Player owner() {
      return this.master != null ? this.level().getPlayerByUUID(this.master) : null;
   }

   private final class DefendOwnerGoal extends TargetGoal {
      private LivingEntity candidate;

      DefendOwnerGoal() {
         super(DreadSkeletonEntity.this, false);
         this.setFlags(EnumSet.of(Flag.TARGET));
      }

      public boolean canUse() {
         Player owner = DreadSkeletonEntity.this.owner();
         if (owner == null) {
            return false;
         } else {
            LivingEntity attacker = owner.getLastHurtByMob();
            LivingEntity attacked = owner.getLastHurtMob();
            this.candidate = attacker != null && owner.tickCount - owner.getLastHurtByMobTimestamp() < 200 ? attacker : (attacked != null && owner.tickCount - owner.getLastHurtMobTimestamp() < 200 ? attacked : null);
            if (this.candidate == null) {
               this.candidate = DreadSkeletonEntity.this.level().getNearestEntity(DreadSkeletonEntity.this.level().getEntitiesOfClass(LivingEntity.class, DreadSkeletonEntity.this.getBoundingBox().inflate(12.0D), (e) -> e instanceof Enemy && !(e instanceof DreadSkeletonEntity)), TargetingConditions.forCombat(), DreadSkeletonEntity.this, DreadSkeletonEntity.this.getX(), DreadSkeletonEntity.this.getY(), DreadSkeletonEntity.this.getZ());
            }

            return this.candidate != null && this.candidate.isAlive() && !DreadSkeletonEntity.this.isFriend(this.candidate) && !(this.candidate instanceof Player);
         }
      }

      public void start() {
         this.mob.setTarget(this.candidate);
         super.start();
      }
   }

   private final class FollowOwnerGoal extends Goal {
      FollowOwnerGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         Player owner = DreadSkeletonEntity.this.owner();
         return owner != null && DreadSkeletonEntity.this.getTarget() == null && DreadSkeletonEntity.this.distanceToSqr(owner) > 16.0D;
      }

      public void tick() {
         Player owner = DreadSkeletonEntity.this.owner();
         if (owner != null) {
            if (DreadSkeletonEntity.this.distanceToSqr(owner) > 576.0D) {
               DreadSkeletonEntity.this.teleportTo(owner.getX(), owner.getY(), owner.getZ());
               DreadSkeletonEntity.this.getNavigation().stop();
            } else {
               DreadSkeletonEntity.this.getNavigation().moveTo(owner, 1.25D);
            }

         }
      }
   }

   public static enum Role {
      ARCHER,
      SWORDSMAN,
      BANNER,
      FOLLOWER;

      // $FF: synthetic method
      private static DreadSkeletonEntity.Role[] $values() {
         return new DreadSkeletonEntity.Role[]{ARCHER, SWORDSMAN, BANNER, FOLLOWER};
      }
   }
}
