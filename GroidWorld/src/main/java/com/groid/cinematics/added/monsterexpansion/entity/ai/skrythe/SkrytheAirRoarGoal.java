package com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.client.ShakeEasing;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class SkrytheAirRoarGoal extends Goal {
   private final SkrytheEntity skrythe;
   private int tickCount = 0;
   private final AbstractLargeMonster.KnockbackType KNOCKBACK_TYPE = AbstractLargeMonster.KnockbackType.STANDARD;
   private final int STRENGTH = 5;
   private boolean isExecuting = false;

   public SkrytheAirRoarGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.LOOK, Flag.JUMP));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_ROAR;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.skrythe.getLookControl().setLookAt(this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ());
      this.skrythe.resetPartOffsets();
   }

   public void stop() {
      this.isExecuting = false;
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_ROAR) {
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

      this.skrythe.resetPartOffsets();
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.AIR_ROAR;
   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount == 10) {
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.SKRYTHE_ROAR.get(), this.skrythe.getSoundSource(), 5.0F, 1.0F);
         ModNetwork.sendToClientsTracking(new ScreenShakePacket(80, 1.0F, ShakeEasing.EASE_OUT_QUAD), this.skrythe);
         this.skrythe.inflictRoar(30.0D, 40);
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.NONE, 1.0D).breakShield(200).stun(55).build();
         this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 0.0D), 15.0D, 30.0D, 15.0D, attackDefinition);
      }

      if (this.tickCount > 10 && this.tickCount <= 27) {
         ModNetwork.sendToClientsTracking(new GenericParticlePacket(ParticleTypes.FLASH, this.skrythe.getHeadPart().position(), Vec3.ZERO, true), this.skrythe);
      }

      if (this.tickCount > 31) {
         this.isExecuting = false;
      }

   }
}
