package com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;

public class RhyzaRightStaggerGoal extends Goal {
   private final RhyzaEntity rhyza;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public RhyzaRightStaggerGoal(RhyzaEntity rhyza) {
      this.rhyza = rhyza;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rhyza.getCurrentStaggerState() == RhyzaEntity.StaggerState.RIGHT_STAGGER;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rhyza.getCurrentStaggerState() == RhyzaEntity.StaggerState.RIGHT_STAGGER;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rhyza.setCurrentAbility(RhyzaEntity.Ability.STAGGER);
      this.rhyza.getNavigation().stop();
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      this.rhyza.setRotationManual(true);
      this.rhyza.resetPartOffsets();
      this.rhyza.level().playSound((Player)null, this.rhyza.getX(), this.rhyza.getY(), this.rhyza.getZ(), (SoundEvent)ModSounds.RHYZA_STAGGER.get(), this.rhyza.getSoundSource(), 2.0F, 1.0F);
   }

   public void stop() {
      this.isExecuting = false;
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      if (this.rhyza.getCurrentStaggerState() == RhyzaEntity.StaggerState.RIGHT_STAGGER) {
         this.rhyza.setCurrentStaggerState(RhyzaEntity.StaggerState.NONE);
         this.rhyza.setCurrentAbility(RhyzaEntity.Ability.NONE);
      }

      this.rhyza.setRotationManual(false);
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount >= 1 && this.tickCount <= 5) {
         this.rhyza.setDeltaMovement(this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).scale(1.2D));
      }

      if (this.tickCount > 5 && this.tickCount <= 10) {
         this.rhyza.setDeltaMovement(this.rhyza.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).scale(0.5D));
      }

      if (this.tickCount == 25) {
         this.isExecuting = false;
      }

   }
}
