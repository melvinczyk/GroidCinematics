package com.groid.cinematics.added.mebahel.api.block.entity.base;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import com.groid.cinematics.added.mebahel.api.screenhandler.ModChestScreenHandler;
import com.groid.cinematics.added.mebahel.api.util.ChestOpenSync;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.RenderUtils;

public abstract class BaseChestBlockEntity extends ChestBlockEntity implements GeoBlockEntity, ExtendedScreenHandlerFactory {
   protected final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
   private boolean spawnAnimationPlaying = false;
   public boolean isOpened = false;
   public boolean hasBeenOpened = false;
   public boolean shouldDoSpawnAnimation = false;
   public int closeCooldown = 0;
   public int age = 0;
   protected int viewerCount = 0;
   protected int viewers = 0;
   public final Map<UUID, NonNullList<ItemStack>> personalLoots = new HashMap();
   protected final Set<UUID> generatedLootPlayers = new HashSet();
   protected @Nullable ResourceLocation baseLootTableId;
   protected @Nullable ResourceLocation customLootTableId = null;
   private final int chestSize;

   protected BaseChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int chestSize) {
      super(type, pos, state);
      this.chestSize = chestSize;
      this.setItems(NonNullList.withSize(chestSize, ItemStack.EMPTY));
   }

   protected abstract Component getChestTitle();

   protected abstract String getLogPrefix();

   protected boolean isMultiplayerEnabled() {
      return true;
   }

   public boolean isSharedChest() {
      if (!this.isMultiplayerEnabled()) {
         return true;
      } else {
         return this.baseLootTableId == null && this.lootTable == null;
      }
   }

   public void handlePlayerLoot(Player player) {
      if (this.level != null && !this.level.isClientSide) {
         if (this.isMultiplayerEnabled()) {
            UUID id = player.getUUID();
            if (this.baseLootTableId != null || this.lootTable != null) {
               if (!this.generatedLootPlayers.contains(id)) {
                  this.generateLootFor(player);
                  this.generatedLootPlayers.add(id);
                  this.setChanged();
               }

            }
         }
      }
   }

   private NonNullList<ItemStack> copyInv(NonNullList<ItemStack> src) {
      NonNullList<ItemStack> out = NonNullList.withSize(src.size(), ItemStack.EMPTY);

      for(int i = 0; i < src.size(); ++i) {
         out.set(i, ((ItemStack)src.get(i)).copy());
      }

      return out;
   }

   private void generateLootFor(Player player) {
      Level seed = this.level;
      if (seed instanceof ServerLevel serverWorld) {
         if (this.isMultiplayerEnabled()) {
            if (this.baseLootTableId == null) {
               if (this.lootTable == null) {
                  return;
               }

               this.baseLootTableId = this.lootTable;
               this.lootTable = null;
               this.setChanged();
            }

            long seed = this.level.getGameTime() ^ player.getUUID().getMostSignificantBits() ^ this.worldPosition.asLong() ^ this.level.random.nextLong();
            NonNullList<ItemStack> backup = this.copyInv(this.getItems());
            NonNullList<ItemStack> temp = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
            this.setItems(temp);
            ResourceLocation prevLootId = this.lootTable;
            long prevSeed = this.lootTableSeed;
            this.lootTable = this.baseLootTableId;
            this.lootTableSeed = seed;

            try {
               this.unpackLootTable(player);
            } finally {
               NonNullList<ItemStack> loot = this.copyInv(this.getItems());
               this.personalLoots.put(player.getUUID(), loot);
               this.setItems(backup);
               this.lootTable = prevLootId;
               this.lootTableSeed = prevSeed;
            }

         }
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "openController", 0, this::openPredicate)});
      controllerRegistrar.add(new AnimationController[]{new AnimationController(this, "spawnController", 0, this::spawnPredicate)});
   }

   private <T extends GeoAnimatable> PlayState openPredicate(AnimationState<T> event) {
      AnimationController<?> controller = event.getController();
      if (this.shouldDoSpawnAnimation) {
         return PlayState.STOP;
      } else {
         if (this.isOpened) {
            controller.setAnimation(RawAnimation.begin().then("open", LoopType.PLAY_ONCE).then("isOpened", LoopType.LOOP));
         } else if (this.hasBeenOpened) {
            controller.setAnimation(RawAnimation.begin().then("close", LoopType.PLAY_ONCE).then("isClosed", LoopType.LOOP));
         } else {
            controller.setAnimation(RawAnimation.begin().then("isClosed", LoopType.LOOP));
         }

         return PlayState.CONTINUE;
      }
   }

   private <T extends GeoAnimatable> PlayState spawnPredicate(AnimationState<T> event) {
      AnimationController<?> controller = event.getController();
      if (this.shouldDoSpawnAnimation && !this.spawnAnimationPlaying) {
         this.spawnAnimationPlaying = true;
         controller.forceAnimationReset();
         controller.setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
      }

      if (this.spawnAnimationPlaying) {
         if (controller.getAnimationState() != State.STOPPED) {
            this.spawnChestParticles();
         }

         if (controller.hasAnimationFinished()) {
            this.spawnAnimationPlaying = false;
            this.shouldDoSpawnAnimation = false;
         }

         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public double getTick(Object blockEntity) {
      return RenderUtils.getCurrentTick();
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void serverTick() {
      if (this.viewerCount <= 0 && this.isOpened) {
         --this.closeCooldown;
         if (this.closeCooldown <= 0) {
            this.isOpened = false;
            this.hasBeenOpened = false;
            this.setChanged();
         }
      }

      if (this.shouldDoSpawnAnimation) {
         this.shouldDoSpawnAnimation = false;
         this.setChanged();
      }

   }

   @OnlyIn(Dist.CLIENT)
   public void clientTick() {
      ++this.age;
      if (this.age < 10) {
         this.hasBeenOpened = false;
      }

      if (this.closeCooldown > 0) {
         --this.closeCooldown;
      }

   }

   public void sync() {
      Level var2 = this.level;
      if (var2 instanceof ServerLevel serverWorld) {
         serverWorld.getChunkSource().blockChanged(this.worldPosition);
      }

   }

   protected Component getDefaultName() {
      return this.getChestTitle();
   }

   public int getContainerSize() {
      return this.chestSize;
   }

   public void startOpen(Player player) {
      if (!this.level.isClientSide) {
         if (!player.isSpectator()) {
            int oldViewers = this.viewers++;
            if (oldViewers == 0) {
               this.isOpened = true;
               this.hasBeenOpened = true;
               this.setChanged();
               ChestOpenSync.sendToAll((ServerLevel)this.level, this.worldPosition, true);
            }

         }
      }
   }

   public void stopOpen(Player player) {
      if (!this.level.isClientSide) {
         if (!player.isSpectator()) {
            int oldViewers = this.viewers--;
            if (oldViewers == 1) {
               this.isOpened = false;
               this.setChanged();
               ChestOpenSync.sendToAll((ServerLevel)this.level, this.worldPosition, false);
            }

            if (this.viewers < 0) {
               this.viewers = 0;
            }

         }
      }
   }

   public void load(CompoundTag tag) {
      super.load(tag);
      if (tag.contains("LootTable", 8) && !tag.getString("LootTable").isEmpty()) {
         ResourceLocation vanillaLoot = new ResourceLocation(tag.getString("LootTable"));
         if (this.customLootTableId == null) {
            this.customLootTableId = vanillaLoot;
         }
      }

      if (tag.contains("CustomLootTable", 8)) {
         this.customLootTableId = new ResourceLocation(tag.getString("CustomLootTable"));
      }

      this.isOpened = tag.getBoolean("isOpened");
      this.hasBeenOpened = tag.getBoolean("hasBeenOpened");
      this.shouldDoSpawnAnimation = tag.getBoolean("shouldDoSpawnAnimation");
      this.closeCooldown = tag.getInt("closeCooldown");
      this.viewerCount = tag.getInt("viewers");
      this.generatedLootPlayers.clear();
      this.personalLoots.clear();
      if (this.isMultiplayerEnabled()) {
         ListTag list = tag.getList("GeneratedLootPlayers", 8);

         for(int i = 0; i < list.size(); ++i) {
            this.generatedLootPlayers.add(UUID.fromString(list.getString(i)));
         }

         if (tag.contains("BaseLootTable", 8)) {
            this.baseLootTableId = new ResourceLocation(tag.getString("BaseLootTable"));
         }

         if (tag.contains("PersonalLoots", 9)) {
            ListTag lootsList = tag.getList("PersonalLoots", 10);

            for(int i = 0; i < lootsList.size(); ++i) {
               CompoundTag playerLootTag = lootsList.getCompound(i);
               UUID playerId = UUID.fromString(playerLootTag.getString("Player"));
               NonNullList<ItemStack> items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
               if (playerLootTag.contains("Items", 10)) {
                  ContainerHelper.loadAllItems(playerLootTag.getCompound("Items"), items);
               }

               this.personalLoots.put(playerId, items);
            }
         }
      } else if (tag.contains("BaseLootTable", 8)) {
         this.baseLootTableId = new ResourceLocation(tag.getString("BaseLootTable"));
      }

   }

   public void saveAdditional(CompoundTag tag) {
      super.saveAdditional(tag);
      if (this.customLootTableId != null) {
         tag.putString("CustomLootTable", this.customLootTableId.toString());
      }

      tag.putBoolean("isOpened", this.isOpened);
      tag.putBoolean("hasBeenOpened", this.hasBeenOpened);
      tag.putBoolean("shouldDoSpawnAnimation", this.shouldDoSpawnAnimation);
      tag.putInt("closeCooldown", this.closeCooldown);
      tag.putInt("viewers", this.viewerCount);
      if (!this.isMultiplayerEnabled()) {
         if (this.baseLootTableId != null) {
            tag.putString("BaseLootTable", this.baseLootTableId.toString());
         }

      } else {
         ListTag list = new ListTag();

         for(UUID id : this.generatedLootPlayers) {
            list.add(StringTag.valueOf(id.toString()));
         }

         tag.put("GeneratedLootPlayers", list);
         if (this.baseLootTableId != null) {
            tag.putString("BaseLootTable", this.baseLootTableId.toString());
         }

         ListTag lootsList = new ListTag();

         for(Map.Entry<UUID, NonNullList<ItemStack>> entry : this.personalLoots.entrySet()) {
            CompoundTag playerLootTag = new CompoundTag();
            playerLootTag.putString("Player", ((UUID)entry.getKey()).toString());
            CompoundTag itemsTag = new CompoundTag();
            ContainerHelper.saveAllItems(itemsTag, (NonNullList)entry.getValue());
            playerLootTag.put("Items", itemsTag);
            lootsList.add(playerLootTag);
         }

         tag.put("PersonalLoots", lootsList);
      }
   }

   public void setShouldDoSpawnAnimation(boolean value) {
      this.shouldDoSpawnAnimation = value;
      this.setChanged();
      this.sync();
   }

   public NonNullList<ItemStack> getInternalInventory() {
      return this.getItems();
   }

   @OnlyIn(Dist.CLIENT)
   public void playChestSound(SoundEvent soundEvent) {
      if (this.level != null) {
         double x = (double)this.worldPosition.getX() + 0.5D;
         double y = (double)this.worldPosition.getY() + 0.5D;
         double z = (double)this.worldPosition.getZ() + 0.5D;
         this.level.playLocalSound(x, y, z, soundEvent, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void playOpenSound() {
      this.playChestSound(SoundEvents.CHEST_OPEN);
   }

   @OnlyIn(Dist.CLIENT)
   public void playCloseSound() {
      this.playChestSound(SoundEvents.CHEST_CLOSE);
   }

   public void spawnChestParticles() {
      if (this.level != null) {
         double posX = (double)this.worldPosition.getX() + 0.5D;
         double posY = (double)this.worldPosition.getY();
         double posZ = (double)this.worldPosition.getZ() + 0.5D;
         BlockPos blockPos = this.worldPosition.below();
         BlockState blockState = this.level.getBlockState(blockPos);
         if (!blockState.isAir()) {
            for(int i = 0; i < 6; ++i) {
               double offsetX = (this.level.random.nextDouble() - 0.5D) * 0.3D;
               double offsetZ = (this.level.random.nextDouble() - 0.5D) * 0.3D;
               double velocityY = 0.15D;
               this.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), posX + offsetX, posY, posZ + offsetZ, 0.0D, velocityY, 0.0D);
            }
         }

      }
   }

   public void writeScreenOpeningData(ServerPlayer player, FriendlyByteBuf buf) {
      buf.writeBlockPos(this.getBlockPos());
   }

   public Component getDisplayName() {
      return this.getChestTitle();
   }

   public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
      if (!this.isMultiplayerEnabled()) {
         return new ModChestScreenHandler(syncId, playerInventory, this);
      } else if (this.isSharedChest()) {
         return new ModChestScreenHandler(syncId, playerInventory, this);
      } else {
         NonNullList<ItemStack> loot = (NonNullList)this.personalLoots.get(player.getUUID());
         if (loot == null) {
            loot = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
            this.personalLoots.put(player.getUUID(), loot);
         }

         return new ModChestScreenHandler(syncId, playerInventory, loot, this.worldPosition);
      }
   }

   public CompoundTag getUpdateTag() {
      return this.saveWithoutMetadata();
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this, (be) -> be.getUpdateTag());
   }

   public void setChanged() {
      super.setChanged();
   }

   public boolean hasLootTable() {
      return this.baseLootTableId != null || this.lootTable != null;
   }
}
