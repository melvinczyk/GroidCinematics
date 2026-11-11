package com.groid.cinematics.added.mebahel.draugr.block.entity.custom;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.groid.cinematics.added.mebahel.draugr.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.config.ModTrapConfig;
import com.groid.cinematics.added.mebahel.draugr.network.FrostTrapSoundNetwork;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class FrostBiteTrapBlockEntity extends AbstractSpellCasterTrapBlockEntity {
   private static final int CAST_WINDUP_TICKS = 12;
   private static final int LOST_SIGHT_RESET_TICKS = 20;
   private static final int CHANNEL_DURATION_TICKS = 76;
   private static final int CHANNEL_SHOT_INTERVAL_TICKS = 5;
   private static final double PROJECTILE_Y_OFFSET = -0.8D;
   private static final double PROJECTILE_FORWARD_OFFSET = 0.2D;
   private final ProjectileUtil projectileUtil = new ProjectileUtil();

   public FrostBiteTrapBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.FROSTBITE_TRAP_BLOCK_ENTITY, pos, state);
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
      return ModTrapConfig.playerFrostbite.soulsPerShot;
   }

   protected boolean usesChannelingAttack() {
      return true;
   }

   protected int getChannelDurationTicks() {
      return 76;
   }

   protected int getChannelShotIntervalTicks() {
      return 5;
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
      Vec3 center = this.getCrystalCenterPos().add(0.0D, -0.8D, 0.0D);
      Vec3 direction = target.getEyePosition().subtract(center);
      Vec3 adjustedSpawnPos = center;
      if (direction.lengthSqr() > 1.0E-6D) {
         adjustedSpawnPos = center.add(direction.normalize().scale(0.2D));
      }

      this.projectileUtil.shootTrapFrostbite(world, target, adjustedSpawnPos, finalDamage);
   }

   protected void playFireSound(ServerLevel world, Vec3 spawnPos) {
   }

   protected void onChannelStarted() {
      Level var2 = this.level;
      if (var2 instanceof ServerLevel serverWorld) {
         this.sendFrostSoundPacket(serverWorld, true);
      }
   }

   protected void onChannelStopped() {
      Level var2 = this.level;
      if (var2 instanceof ServerLevel serverWorld) {
         this.sendFrostSoundPacket(serverWorld, false);
      }
   }

   private void sendFrostSoundPacket(ServerLevel world, boolean start) {
      for(ServerPlayer player : world.players()) {
         if (!(player.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) > 4096.0D)) {
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeBlockPos(this.worldPosition);
            ServerPlayNetworking.send(player, start ? FrostTrapSoundNetwork.START_FROST_TRAP_SOUND : FrostTrapSoundNetwork.STOP_FROST_TRAP_SOUND, buf);
         }
      }

   }

   public Component getDisplayName() {
      return Component.translatable("block.mebahelcreaturesdraugr.spellcaster_trap_frostbite");
   }

   private ModTrapConfig.TrapSettings settings() {
      return (ModTrapConfig.TrapSettings)(this.isPlayerOwned() ? ModTrapConfig.playerFrostbite : ModTrapConfig.dungeonFrostbite);
   }
}
