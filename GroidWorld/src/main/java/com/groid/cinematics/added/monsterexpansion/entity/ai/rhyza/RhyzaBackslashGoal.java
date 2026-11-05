package com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class RhyzaBackslashGoal extends Goal {
   private RhyzaEntity rhyza;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public RhyzaBackslashGoal(RhyzaEntity rhyza) {
      this.rhyza = rhyza;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rhyza.getTarget() != null && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.BACKSLASH;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.BACKSLASH;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rhyza.getNavigation().stop();
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      this.rhyza.setRotationManual(true);
      this.rhyza.level().playSound((Player)null, this.rhyza.getX(), this.rhyza.getY(), this.rhyza.getZ(), (SoundEvent)ModSounds.RHYZA_BACKSLASH.get(), this.rhyza.getSoundSource(), 1.0F, 1.0F);
   }

   public void stop() {
      this.isExecuting = false;
      this.rhyza.setDeltaMovement(Vec3.ZERO);
      if (this.rhyza.getCurrentAbility() == RhyzaEntity.Ability.BACKSLASH) {
         this.rhyza.setCurrentAbility(RhyzaEntity.Ability.NONE);
      }

      this.rhyza.setRotationManual(false);
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount == 6) {
         this.rhyza.setTargetRotation(this.rhyza.yBodyRot + 180.0F, 0.0F, 17, AbstractLargeMonster.TurnDirection.RIGHT, true);
         this.rhyza.setDeltaMovement(this.rhyza.getPredictedHorizontalDirection(1).scale(1.0D).add(new Vec3(0.0D, 0.5D, 0.0D)));
      }

      if (this.tickCount > 6 && this.tickCount < 13) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.FORWARD, 2.0D).breakShield(200).build();
         this.rhyza.dealDamageInOrientedBox(this.rhyza.position(), new Vec3(0.0D, 6.0D, 0.0D), 6.0D, 6.0D, 6.0D, attackDefinition);
      }

      if (this.tickCount == 13) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 0.5D).breakShield(100).stun(25).build();
         this.rhyza.dealDamageInOrientedBox(this.rhyza.position(), new Vec3(-1.0D, 0.0D, 2.0D), 6.0D, 8.0D, 6.0D, attackDefinition);
         this.rhyza.spawnGroundEffects(new Vec3(1.0D, 0.0D, 2.0D), 2.0F, 5, 10, 3);
         this.rhyza.spawnSmashedGroundEffect(new Vec3(1.0D, 0.0D, 2.0D), 1.0F, 240);
         this.rhyza.level().playSound((Player)null, this.rhyza.getX(), this.rhyza.getY(), this.rhyza.getZ(), (SoundEvent)ModSounds.SKRYTHE_LEG_STOMP.get(), this.rhyza.getSoundSource(), 2.0F, 1.0F);
      }

      if (this.tickCount == 16) {
         this.rhyza.resetPartOffsets();
      }

      if (this.tickCount == 22) {
         this.isExecuting = false;
      }

   }
}
