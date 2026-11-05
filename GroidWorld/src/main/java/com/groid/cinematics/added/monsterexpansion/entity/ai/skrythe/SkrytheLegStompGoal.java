package com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.SkrytheEntity;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.network.ScreenShakePacket;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;

public class SkrytheLegStompGoal extends Goal {
   private SkrytheEntity skrythe;
   private int tickCount = 0;
   private boolean isExecuting = false;

   public SkrytheLegStompGoal(SkrytheEntity skrythe) {
      this.skrythe = skrythe;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
   }

   public boolean canUse() {
      return this.skrythe.getTarget() != null && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.LEG_STOMP;
   }

   public boolean canContinueToUse() {
      return this.isExecuting && this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.LEG_STOMP;
   }

   public void start() {
      this.tickCount = 0;
      this.isExecuting = true;
      this.skrythe.getNavigation().stop();
      this.skrythe.resetPartOffsets();
   }

   public void stop() {
      this.isExecuting = false;
      if (this.skrythe.getCurrentAbility() == SkrytheEntity.Ability.LEG_STOMP) {
         this.skrythe.setCurrentAbility(SkrytheEntity.Ability.NONE);
      }

   }

   public void tick() {
      ++this.tickCount;
      if (this.tickCount == 4) {
         this.skrythe.setDeltaMovement(this.skrythe.getDeltaMovement().add(new Vec3(0.0D, 1.0D, 0.0D)));
      }

      if (this.tickCount > 4 && this.tickCount <= 10) {
         this.skrythe.setDeltaMovement(new Vec3(0.0D, 0.2D, 0.0D));
      }

      if (this.tickCount > 10 && this.tickCount <= 15) {
         this.skrythe.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
      }

      if (this.tickCount == 15) {
         this.skrythe.setPartOffset(this.skrythe.getHeadPart(), new Vec3(0.0D, -2.5D, 0.0D));
         this.skrythe.level().playSound((Player)null, this.skrythe.getX(), this.skrythe.getY(), this.skrythe.getZ(), (SoundEvent)ModSounds.GENERIC_LARGE_STOMP.get(), this.skrythe.getSoundSource(), 1.0F, 1.0F);
         this.skrythe.spawnSmashedGroundEffect(new Vec3(1.0D, 0.0D, 0.0D), 3.0F, 240);
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(2.0F).knockback(AbstractLargeMonster.KnockbackType.UPWARD, 1.0D).breakShield(100).stun(45).build();
         this.skrythe.dealDamageInOrientedBox(this.skrythe.position(), new Vec3(0.0D, 0.0D, 0.0D), 10.0D, 6.0D, 10.0D, attackDefinition);
         this.skrythe.spawnGroundEffects(new Vec3(0.0D, 0.0D, 0.0D), 7.0F, 50, 5, 10);
         ModNetwork.sendToClientsTracking(new ScreenShakePacket(10, 5.0F), this.skrythe);
      }

      if (this.tickCount > 15 && this.tickCount <= 22) {
         this.skrythe.addPartOffset(this.skrythe.getHeadPart(), new Vec3(0.0D, 0.25D, 0.0D));
      }

      if (this.tickCount > 22) {
         this.isExecuting = false;
      }

   }
}
