package com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RakothEntity;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class RakothSpinGoal extends Goal {
   private RakothEntity rakoth;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public RakothSpinGoal(RakothEntity rakoth) {
      this.rakoth = rakoth;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      return this.rakoth.getTarget() != null && this.rakoth.getCurrentAbility() == RakothEntity.Ability.SPIN;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.rakoth.getCurrentAbility() == RakothEntity.Ability.SPIN;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.rakoth.getNavigation().stop();
      this.rakoth.setDeltaMovement(Vec3.ZERO);
      this.rakoth.setRotationManual(true);
   }

   public void stop() {
      this.isExecuting = false;
      this.rakoth.setDeltaMovement(Vec3.ZERO);
      if (this.rakoth.getCurrentAbility() == RakothEntity.Ability.SPIN) {
         this.rakoth.setCurrentAbility(RakothEntity.Ability.NONE);
      }

      this.rakoth.setRotationManual(false);
      this.rakoth.clearHitEntities();
      this.rakoth.clearActiveDamageParts();
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount == 7) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.STANDARD, 2.0D).breakShield(200).stun(35).build();
         this.rakoth.setActivePartAttack(attackDefinition);
         this.rakoth.activateTailParts();
         this.rakoth.level().playSound((Player)null, this.rakoth.getX(), this.rakoth.getY(), this.rakoth.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_WHOOSH.get(), this.rakoth.getSoundSource(), 2.0F, 1.0F);
      }

      if (this.tickCount == 30) {
         this.rakoth.clearHitEntities();
         this.rakoth.clearActiveDamageParts();
      }

      if (this.tickCount == 35) {
         this.isExecuting = false;
      }

   }
}
