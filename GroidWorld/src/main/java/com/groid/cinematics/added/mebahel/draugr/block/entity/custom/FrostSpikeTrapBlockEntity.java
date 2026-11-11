package com.groid.cinematics.added.mebahel.draugr.block.entity.custom;

import com.groid.cinematics.added.mebahel.draugr.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.config.ModTrapConfig;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;

public class FrostSpikeTrapBlockEntity extends AbstractSpellCasterTrapBlockEntity {
   private static final int CAST_WINDUP_TICKS = 12;
   private static final int LOST_SIGHT_RESET_TICKS = 20;
   private final ProjectileUtil projectileUtil = new ProjectileUtil();

   public FrostSpikeTrapBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.FROST_SPIKE_TRAP_BLOCK_ENTITY, pos, state);
   }

   protected double getRange() {
      return this.settings().range;
   }

   protected int getAttackIntervalTicks() {
      return this.settings().cooldownTicks;
   }

   protected int getCastWindupTicks() {
      return 12;
   }

   protected int getLostSightResetTicks() {
      return 20;
   }

   protected int getSoulCostPerShot() {
      return ModTrapConfig.playerFrostSpike.soulsPerShot;
   }

   protected boolean isValidTarget(LivingEntity entity) {
      if (this.isPlayerOwned()) {
         return entity instanceof Monster;
      } else {
         if (entity instanceof Player) {
            Player player = (Player)entity;
            if (!player.isSpectator() && !player.isCreative()) {
               return true;
            }
         }

         return false;
      }
   }

   protected void spawnProjectile(ServerLevel world, LivingEntity target, Vec3 spawnPos) {
      float finalDamage = this.applyGemSpellDamageMultiplier(this.settings().damage);
      this.projectileUtil.shootTrapIceSpike(world, target, spawnPos, finalDamage);
   }

   protected void spawnSecondaryProjectile(ServerLevel world, LivingEntity target, Vec3 spawnPos) {
      float finalDamage = this.applyGemSpellDamageMultiplier(this.settings().damage);
      this.projectileUtil.shootTrapIceSpike(world, target, spawnPos, finalDamage);
   }

   protected void playFireSound(ServerLevel world, Vec3 spawnPos) {
      world.playSound((Player)null, spawnPos.x, spawnPos.y, spawnPos.z, ModSounds.DRAUGR_ICE_SPIKE, SoundSource.BLOCKS, 0.75F, 1.0F);
   }

   public Component getDisplayName() {
      return Component.translatable("block.mebahelcreaturesdraugr.spellcaster_trap_frost_spike");
   }

   private ModTrapConfig.TrapSettings settings() {
      return (ModTrapConfig.TrapSettings)(this.isPlayerOwned() ? ModTrapConfig.playerFrostSpike : ModTrapConfig.dungeonFrostSpike);
   }
}
