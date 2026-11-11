package com.groid.cinematics.added.mebahel.draugr.block.entity.custom;

import java.util.UUID;
import com.groid.cinematics.added.mebahel.draugr.block.block.ModBlocks;
import com.groid.cinematics.added.mebahel.draugr.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import com.groid.cinematics.added.mebahel.draugr.event.util.AltarProtectionManager;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

public class DraugrAltarBlockEntity extends BlockEntity implements GeoBlockEntity {
   private static final int UNLOCK_ANIMATION_DURATION_TICKS = 340;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean unlocking = false;
   private boolean unlocked = false;
   private boolean bossSpawned = false;
   private boolean bossDefeated = false;
   private int unlockTicks = 0;
   private @Nullable UUID activatorUuid;
   private @Nullable UUID bossUuid;
   private @Nullable BlockPos bossSpawnPos;
   private boolean clientUnlockAnimStarted = false;

   public DraugrAltarBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.DRAUGR_ALTAR_BLOCK_ENTITY, pos, state);
   }

   public boolean isUnlocking() {
      return this.unlocking;
   }

   public boolean isUnlocked() {
      return this.unlocked;
   }

   public boolean isBossDefeated() {
      return this.bossDefeated;
   }

   public boolean isProtectionActive() {
      return !this.bossDefeated;
   }

   public void startUnlock(@Nullable Player activator) {
      if (this.level != null && !this.level.isClientSide) {
         if (!this.unlocking && !this.unlocked && !this.bossDefeated) {
            this.unlocking = true;
            this.unlocked = false;
            this.bossSpawned = false;
            this.unlockTicks = 0;
            this.clientUnlockAnimStarted = false;
            this.activatorUuid = activator != null ? activator.getUUID() : null;
            this.bossUuid = null;
            this.bossSpawnPos = null;
            this.setChanged();
            this.sync();
         }
      }
   }

   public static void tick(Level world, BlockPos pos, BlockState state, DraugrAltarBlockEntity be) {
      if (!world.isClientSide) {
         if (world instanceof ServerLevel) {
            ServerLevel serverWorld = (ServerLevel)world;
            if (be.unlocking) {
               ++be.unlockTicks;
               int unlockEndTick = 240;
               int startRaidSoundTick = unlockEndTick - 20;
               if (be.unlockTicks == startRaidSoundTick) {
                  startBossFightSound(serverWorld, pos);
               }

               if (be.unlockTicks >= unlockEndTick) {
                  be.unlocking = false;
                  be.unlocked = true;
                  be.unlockTicks = 0;
                  if (!be.bossSpawned) {
                     boolean spawned = be.summonBoss(serverWorld, pos, state);
                     be.bossSpawned = spawned;
                     if (!spawned) {
                        be.unlocked = false;
                        be.bossUuid = null;
                        be.bossSpawnPos = null;
                     }
                  }

                  be.setChanged();
                  be.sync();
               }
            }

            if (!be.bossDefeated && be.bossUuid != null) {
               Entity entity = serverWorld.getEntity(be.bossUuid);
               if (!(entity instanceof DraugrOverlordEntity) || !entity.isAlive()) {
                  be.onBossDefeated(serverWorld);
               }
            }

         }
      }
   }

   private void onBossDefeated(ServerLevel world) {
      if (!this.bossDefeated) {
         this.bossDefeated = true;
         this.bossUuid = null;
         AltarProtectionManager.setProtected(world, this.worldPosition, false);
         this.spawnRewardChest(world);
         this.setChanged();
         this.sync();
      }
   }

   private void spawnRewardChest(ServerLevel world) {
      if (this.bossSpawnPos != null) {
         BlockPos chestPos = this.bossSpawnPos;
         if (!world.getBlockState(chestPos).canBeReplaced()) {
            chestPos = chestPos.above();
         }

         Direction altarFacing = (Direction)this.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
         BlockState chestState = ModBlocks.DRAUGR_CHEST.defaultBlockState();
         if (chestState.hasProperty(HorizontalDirectionalBlock.FACING)) {
            chestState = (BlockState)chestState.setValue(HorizontalDirectionalBlock.FACING, altarFacing);
         }

         world.setBlock(chestPos, chestState, 3);
         BlockEntity blockEntity = world.getBlockEntity(chestPos);
         if (blockEntity instanceof DraugrChestBlockEntity) {
            DraugrChestBlockEntity draugrChest = (DraugrChestBlockEntity)blockEntity;
            draugrChest.setLootTable(new ResourceLocation("mebahelcreaturesdraugr", "chests/draugr_crypt_boss_room"), world.getRandom().nextLong());
            draugrChest.setShouldDoSpawnAnimation(true);
            draugrChest.setChanged();
            world.getChunkSource().blockChanged(chestPos);
            world.sendBlockUpdated(chestPos, chestState, chestState, 3);
            this.endBossFightSound(world);
         }

      }
   }

   private boolean summonBoss(ServerLevel world, BlockPos altarPos, BlockState state) {
      Direction facing = (Direction)state.getValue(HorizontalDirectionalBlock.FACING);
      BlockPos baseSearchPos = altarPos.relative(facing.getOpposite(), 7);
      BlockPos spawnBlockPos = this.findValidSpawnBlock(world, baseSearchPos);
      if (spawnBlockPos == null) {
         return false;
      } else {
         Vec3 spawnVec = new Vec3((double)spawnBlockPos.getX() + 0.5D, (double)(spawnBlockPos.getY() + 1), (double)spawnBlockPos.getZ() + 0.5D);
         DraugrOverlordEntity boss = (DraugrOverlordEntity)ModEntities.DRAUGR_OVERLORD.create(world);
         if (boss == null) {
            return false;
         } else {
            float yaw = facing.toYRot();
            boss.setRaidSpawnIntro(true);
            boss.finalizeSpawn(world, world.getCurrentDifficultyAt(spawnBlockPos), MobSpawnType.EVENT, (SpawnGroupData)null, (CompoundTag)null);
            boss.setHasSpawned(false);
            boss.moveTo(spawnVec.x, spawnVec.y, spawnVec.z, yaw, 0.0F);
            boss.setYBodyRot(yaw);
            boss.setYHeadRot(yaw);
            if (!world.addFreshEntity(boss)) {
               return false;
            } else {
               this.bossUuid = boss.getUUID();
               this.bossSpawnPos = spawnBlockPos;
               return true;
            }
         }
      }
   }

   private @Nullable BlockPos findValidSpawnBlock(ServerLevel world, BlockPos centerPos) {
      int minY = Math.max(world.getMinBuildHeight(), centerPos.getY() - 8);
      int maxY = Math.min(world.getMaxBuildHeight() - 3, centerPos.getY() + 8);

      for(int y = maxY; y >= minY; --y) {
         BlockPos candidate = new BlockPos(centerPos.getX(), y, centerPos.getZ());
         if (this.isValidSpawnBlock(world, candidate)) {
            return candidate;
         }
      }

      return null;
   }

   private boolean isValidSpawnBlock(ServerLevel world, BlockPos blockPos) {
      BlockState floorState = world.getBlockState(blockPos);
      if (floorState.isAir()) {
         return false;
      } else if (floorState.getCollisionShape(world, blockPos).isEmpty()) {
         return false;
      } else if (!this.hasTwoAirAbove(world, blockPos)) {
         return false;
      } else {
         for(int dx = -1; dx <= 1; ++dx) {
            for(int dz = -1; dz <= 1; ++dz) {
               if (dx != 0 || dz != 0) {
                  BlockPos neighbor = blockPos.offset(dx, 0, dz);
                  if (!this.hasTwoAirAbove(world, neighbor)) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   private boolean hasTwoAirAbove(ServerLevel world, BlockPos blockPos) {
      return world.getBlockState(blockPos.above()).isAir() && world.getBlockState(blockPos.above(2)).isAir();
   }

   private void sync() {
      Level var2 = this.level;
      if (var2 instanceof ServerLevel serverWorld) {
         serverWorld.getChunkSource().blockChanged(this.worldPosition);
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }

   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "altar_controller", 0, (state) -> {
         AnimationController<?> controller = state.getController();
         if (this.unlocking) {
            if (!this.clientUnlockAnimStarted) {
               this.clientUnlockAnimStarted = true;
               controller.forceAnimationReset();
               controller.setAnimation(RawAnimation.begin().then("golden_claw_unlock", LoopType.PLAY_ONCE));
            }

            return PlayState.CONTINUE;
         } else if (this.bossDefeated) {
            this.clientUnlockAnimStarted = false;
            controller.setAnimation(RawAnimation.begin().then("unlock_finished", LoopType.LOOP));
            return PlayState.CONTINUE;
         } else if (this.unlocked) {
            this.clientUnlockAnimStarted = false;
            controller.setAnimation(RawAnimation.begin().then("unlock_finished", LoopType.LOOP));
            return PlayState.CONTINUE;
         } else {
            this.clientUnlockAnimStarted = false;
            controller.setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
            return PlayState.CONTINUE;
         }
      })});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public double getTick(Object blockEntity) {
      return RenderUtils.getCurrentTick();
   }

   public void saveAdditional(CompoundTag nbt) {
      super.saveAdditional(nbt);
      nbt.putBoolean("unlocking", this.unlocking);
      nbt.putBoolean("unlocked", this.unlocked);
      nbt.putBoolean("bossSpawned", this.bossSpawned);
      nbt.putBoolean("bossDefeated", this.bossDefeated);
      nbt.putInt("unlockTicks", this.unlockTicks);
      if (this.activatorUuid != null) {
         nbt.putUUID("activatorUuid", this.activatorUuid);
      }

      if (this.bossUuid != null) {
         nbt.putUUID("bossUuid", this.bossUuid);
      }

      if (this.bossSpawnPos != null) {
         nbt.putInt("bossSpawnPosX", this.bossSpawnPos.getX());
         nbt.putInt("bossSpawnPosY", this.bossSpawnPos.getY());
         nbt.putInt("bossSpawnPosZ", this.bossSpawnPos.getZ());
      }

   }

   public void load(CompoundTag nbt) {
      super.load(nbt);
      this.unlocking = nbt.getBoolean("unlocking");
      this.unlocked = nbt.getBoolean("unlocked");
      this.bossSpawned = nbt.getBoolean("bossSpawned");
      this.bossDefeated = nbt.getBoolean("bossDefeated");
      this.unlockTicks = nbt.getInt("unlockTicks");
      if (nbt.hasUUID("activatorUuid")) {
         this.activatorUuid = nbt.getUUID("activatorUuid");
      } else {
         this.activatorUuid = null;
      }

      if (nbt.hasUUID("bossUuid")) {
         this.bossUuid = nbt.getUUID("bossUuid");
      } else {
         this.bossUuid = null;
      }

      if (nbt.contains("bossSpawnPosX") && nbt.contains("bossSpawnPosY") && nbt.contains("bossSpawnPosZ")) {
         this.bossSpawnPos = new BlockPos(nbt.getInt("bossSpawnPosX"), nbt.getInt("bossSpawnPosY"), nbt.getInt("bossSpawnPosZ"));
      } else {
         this.bossSpawnPos = null;
      }

   }

   public CompoundTag getUpdateTag() {
      return this.saveWithoutMetadata();
   }

   public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   private static void startBossFightSound(ServerLevel world, BlockPos pos) {
      world.playSound((Player)null, pos, ModSounds.STARTING_RAID_1, SoundSource.BLOCKS, 0.1F, 1.0F);
   }

   private void endBossFightSound(ServerLevel world) {
      world.playSound((Player)null, this.worldPosition, ModSounds.WINNING_RAID_1, SoundSource.BLOCKS, 0.1F, 1.0F);
   }
}
