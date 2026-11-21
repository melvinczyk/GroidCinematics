package com.groid.cinematics.added.specialmobs.entity.witherskeleton;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SkeletonSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.ai.INinja;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.NinjaGoal;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@SpecialMob
public class NinjaWitherSkeletonEntity extends _SpecialWitherSkeletonEntity implements INinja {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<NinjaWitherSkeletonEntity> SPECIES;
   private static final EntityDataAccessor<Boolean> IS_HIDING = SynchedEntityData.defineId(NinjaWitherSkeletonEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Optional<BlockState>> HIDING_BLOCK = SynchedEntityData.defineId(NinjaWitherSkeletonEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
   private boolean canHide = true;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(3355494).modBaseTexture("textures/entity/wither_skeleton/base_wither_skeleton.png").uniqueOverlayTexture().addExperience(2).pressurePlateImmune().multiplyRangedCooldown(0.5F).rangedMaxRange(9.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.2D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new SkeletonSpeciesConfig(manager, species, 0.5D, 0.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<NinjaWitherSkeletonEntity> getVariantFactory() {
      return NinjaWitherSkeletonEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends NinjaWitherSkeletonEntity> getSpecies() {
      return SPECIES;
   }

   public NinjaWitherSkeletonEntity(EntityType<? extends _SpecialWitherSkeletonEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void registerVariantGoals() {
      this.goalSelector.addGoal(-9, new NinjaGoal(this));
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      this.setCanPickUpLoot(true);
   }

   protected void onVariantAttack(LivingEntity target) {
      this.revealTo(target, true);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (super.hurt(source, amount)) {
         if (source.getEntity() instanceof LivingEntity) {
            this.revealTo((LivingEntity)source.getEntity(), false);
         }

         return true;
      } else {
         return false;
      }
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (!this.level().isClientSide() && this.getHiddenDragon() != null) {
         this.revealTo(player, true);
      }

      return super.mobInteract(player, hand);
   }

   public void playerTouch(Player player) {
      if (!this.level().isClientSide() && this.getHiddenDragon() != null && !player.isCreative()) {
         this.revealTo(player, true);
      }

      super.playerTouch(player);
   }

   public void tick() {
      if (!this.level().isClientSide()) {
         if (this.canHide) {
            this.setHiddenDragon(NinjaGoal.pickDisguise(this));
         } else if (this.onGround() && this.getHiddenDragon() == null) {
            label19: {
               if (this.getTarget() != null) {
                  LivingEntity var2 = this.getTarget();
                  if (!(var2 instanceof Player)) {
                     break label19;
                  }

                  Player player = (Player)var2;
                  if (!player.isCreative()) {
                     break label19;
                  }
               }

               this.canHide = true;
            }
         }
      }

      super.tick();
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
   }

   protected SoundEvent getAmbientSound() {
      return this.isCrouchingTiger() ? null : super.getAmbientSound();
   }

   public void moveTo(double x, double y, double z, float yaw, float pitch) {
      if (!this.isCrouchingTiger()) {
         super.moveTo(x, y, z, yaw, pitch);
      }

   }

   public void setDeltaMovement(Vec3 vec) {
      if (!this.isCrouchingTiger()) {
         super.setDeltaMovement(vec);
      }

   }

   public boolean isPushable() {
      return super.isPushable() && !this.isCrouchingTiger();
   }

   public void setRemainingFireTicks(int ticks) {
      if (!this.isCrouchingTiger()) {
         super.setRemainingFireTicks(ticks);
      }

   }

   public void revealTo(LivingEntity target, boolean ambush) {
      if (this.getHiddenDragon() != null) {
         this.setHiddenDragon((BlockState)null);
         if (target instanceof Player) {
            Player player = (Player)target;
            if (player.isCreative()) {
               return;
            }
         }

         this.setTarget(target);
         if (ambush) {
            MobHelper.applyEffect(target, MobEffects.POISON);
            MobHelper.applyEffect(target, MobEffects.MOVEMENT_SLOWDOWN);
            MobHelper.applyEffect(target, MobEffects.BLINDNESS);
            MobHelper.removeNightVision(target);
         }

      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(IS_HIDING, false);
      this.entityData.define(HIDING_BLOCK, Optional.empty());
   }

   public boolean isCrouchingTiger() {
      return this.getEntityData().get(IS_HIDING);
   }

   public void setCrouchingTiger(boolean value) {
      if (value != this.isCrouchingTiger()) {
         this.getEntityData().set(IS_HIDING, value);
      }

   }

   @Nullable
   public BlockState getHiddenDragon() {
      return this.isAlive() ? (BlockState)((Optional)this.getEntityData().get(HIDING_BLOCK)).orElse(null) : null;
   }

   public void setHiddenDragon(@Nullable BlockState block) {
      this.getEntityData().set(HIDING_BLOCK, Optional.ofNullable(block));
      this.canHide = false;
      if (block == null) {
         this.spawnAnim();
      }

   }
}
