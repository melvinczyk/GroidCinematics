package com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import com.groid.cinematics.added.mebahel.draugr.block.block.custom.base.AbstractSpellCasterTrapBlock;
import com.groid.cinematics.added.mebahel.draugr.screen.SpellCasterTrapScreenHandler;
import com.groid.cinematics.added.mebahel.core.item.ModItems;
import com.groid.cinematics.added.mebahel.core.item.SoulGemItem;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;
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

public abstract class AbstractSpellCasterTrapBlockEntity extends BlockEntity implements GeoBlockEntity, Container, ExtendedScreenHandlerFactory {
   protected final List<AbstractSpellCasterTrapBlockEntity.ScheduledTrapShot> scheduledShots = new ArrayList();
   protected static final double CRYSTAL_Y = 1.01D;
   protected static final double MUZZLE_FORWARD_OFFSET = 0.28D;
   protected static final int LOOK_SYNC_INTERVAL = 1;
   protected static final float LOOK_SYNC_THRESHOLD_DEGREES = 0.25F;
   private static final int NO_TARGET_RESET_TICKS = 40;
   protected static final double CRYSTAL_BOX_MIN_X = 0.44D;
   protected static final double CRYSTAL_BOX_MIN_Y = 1.03D;
   protected static final double CRYSTAL_BOX_MIN_Z = 0.44D;
   protected static final double CRYSTAL_BOX_MAX_X = 0.56D;
   protected static final double CRYSTAL_BOX_MAX_Y = 1.4D;
   protected static final double CRYSTAL_BOX_MAX_Z = 0.56D;
   protected final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   protected boolean broken = false;
   protected boolean casting = false;
   protected int attackCooldown;
   protected int castTicksRemaining = 0;
   protected int noTargetTicks = 0;
   protected float crystalYawContinuous = 0.0F;
   protected float crystalYawDegrees = 0.0F;
   protected float crystalPitchDegrees = 0.0F;
   protected float lastSyncedCrystalYawDegrees = 0.0F;
   protected float lastSyncedCrystalPitchDegrees = 0.0F;
   protected int lookSyncCooldown = 0;
   protected boolean channeling = false;
   protected int channelTicksRemaining = 0;
   protected int channelShotCooldown = 0;
   private boolean visualStateInitialized = false;
   protected final NonNullList<ItemStack> inventory;

   protected AbstractSpellCasterTrapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.attackCooldown = this.getModifiedAttackIntervalTicks();
      this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
   }

   protected Set<Item> getAllowedSoulGems() {
      return Set.of(ModItems.COMMON_SOUL_GEM, ModItems.LESSER_SOUL_GEM, ModItems.GREATER_SOUL_GEM, ModItems.SUBLIME_SOUL_GEM);
   }

   public boolean isBroken() {
      BlockState state = this.getBlockState();
      return state.hasProperty(AbstractSpellCasterTrapBlock.ACTIVE) && !state.getValue(AbstractSpellCasterTrapBlock.ACTIVE) ? true : this.broken;
   }

   public boolean isPlayerOwned() {
      BlockState state = this.getBlockState();
      return state.hasProperty(AbstractSpellCasterTrapBlock.PLAYER_OWNED) && state.getValue(AbstractSpellCasterTrapBlock.PLAYER_OWNED);
   }

   public boolean hasTrapInventory() {
      return this.isPlayerOwned();
   }

   public boolean canCrystalBeBrokenByProjectile() {
      return !this.isPlayerOwned();
   }

   public boolean hasVisibleCrystal() {
      BlockState state = this.getBlockState();
      if (!state.getValue(AbstractSpellCasterTrapBlock.ACTIVE)) {
         return false;
      } else if (!this.isPlayerOwned()) {
         return true;
      } else {
         return state.getValue(AbstractSpellCasterTrapBlock.GEM_TYPE) != 0 && !state.getValue(AbstractSpellCasterTrapBlock.GEM_DEPLETED);
      }
   }

   public float getCrystalYawDegrees() {
      return this.crystalYawDegrees;
   }

   public float getCrystalPitchDegrees() {
      return this.crystalPitchDegrees;
   }

   protected abstract double getRange();

   protected abstract int getAttackIntervalTicks();

   protected abstract int getCastWindupTicks();

   protected abstract int getLostSightResetTicks();

   protected abstract int getSoulCostPerShot();

   protected boolean usesChannelingAttack() {
      return false;
   }

   protected int getChannelDurationTicks() {
      return 0;
   }

   protected int getChannelShotIntervalTicks() {
      return 5;
   }

   protected void onChannelStarted() {
   }

   protected void onChannelStopped() {
   }

   protected void stopChanneling() {
      if (this.channeling) {
         this.channeling = false;
         this.channelTicksRemaining = 0;
         this.channelShotCooldown = 0;
         this.onChannelStopped();
      }
   }

   protected abstract boolean isValidTarget(LivingEntity var1);

   protected abstract void spawnProjectile(ServerLevel var1, LivingEntity var2, Vec3 var3);

   protected abstract void playFireSound(ServerLevel var1, Vec3 var2);

   protected float getMaxLookPitch() {
      return 35.0F;
   }

   protected void scheduleExtraShot(LivingEntity target, int delayTicks) {
      if (this.level != null && !this.level.isClientSide && target != null && target.isAlive()) {
         this.scheduledShots.add(new AbstractSpellCasterTrapBlockEntity.ScheduledTrapShot(target, delayTicks));
      }
   }

   protected void tickScheduledShots() {
      Level i = this.level;
      if (i instanceof ServerLevel serverWorld) {
         if (!this.scheduledShots.isEmpty()) {
            for(int i = this.scheduledShots.size() - 1; i >= 0; --i) {
               AbstractSpellCasterTrapBlockEntity.ScheduledTrapShot shot = (AbstractSpellCasterTrapBlockEntity.ScheduledTrapShot)this.scheduledShots.get(i);
               --shot.ticksRemaining;
               if (shot.ticksRemaining <= 0) {
                  LivingEntity target = shot.target;
                  this.scheduledShots.remove(i);
                  if (target != null && target.isAlive() && this.canSee(target) && (!this.hasTrapInventory() || this.canPayShotCost())) {
                     Vec3 spawnPos = this.getDynamicMuzzlePos(target);
                     if (this.hasTrapInventory()) {
                        this.consumeShotCost();
                     }

                     this.spawnSecondaryProjectile(serverWorld, target, spawnPos);
                     this.playFireSound(serverWorld, spawnPos);
                  }
               }
            }

            return;
         }
      }

   }

   protected void spawnSecondaryProjectile(ServerLevel world, LivingEntity target, Vec3 spawnPos) {
      this.spawnProjectile(world, target, spawnPos);
   }

   protected String getIdleAnimationName() {
      return "idle";
   }

   public void breakCrystal() {
      if (this.level != null && !this.level.isClientSide && !this.broken) {
         this.broken = true;
         this.casting = false;
         this.channeling = false;
         this.castTicksRemaining = 0;
         this.channelTicksRemaining = 0;
         this.channelShotCooldown = 0;
         this.attackCooldown = this.getModifiedAttackIntervalTicks();
         this.noTargetTicks = 0;
         this.resetCrystalLook();
         BlockState state = this.getBlockState();
         if (state.hasProperty(AbstractSpellCasterTrapBlock.ACTIVE) && state.getValue(AbstractSpellCasterTrapBlock.ACTIVE)) {
            this.level.setBlock(this.worldPosition, (BlockState)state.setValue(AbstractSpellCasterTrapBlock.ACTIVE, false), 3);
         }

         Level var3 = this.level;
         if (var3 instanceof ServerLevel) {
            ServerLevel serverWorld = (ServerLevel)var3;
            serverWorld.playSound((Player)null, this.worldPosition, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
            serverWorld.sendParticles(ParticleTypes.ENCHANTED_HIT, (double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 1.1D, (double)this.worldPosition.getZ() + 0.5D, 12, 0.1D, 0.15D, 0.1D, 0.03D);
         }

         this.forceSyncLook();
         this.sync();
      }
   }

   public static void tick(Level world, BlockPos pos, BlockState state, AbstractSpellCasterTrapBlockEntity be) {
      if (!world.isClientSide && !be.broken) {
         if (!be.visualStateInitialized) {
            be.syncVisualGemState();
            be.visualStateInitialized = true;
         }

         be.tickScheduledShots();
         if (be.canCrystalBeBrokenByProjectile()) {
            be.checkCrystalProjectileHit();
            if (be.broken) {
               return;
            }
         }

         if (be.lookSyncCooldown > 0) {
            --be.lookSyncCooldown;
         }

         if (be.hasTrapInventory() && !be.canPayShotCost()) {
            be.casting = false;
            be.castTicksRemaining = 0;
            be.stopChanneling();
            be.attackCooldown = be.getModifiedAttackIntervalTicks();
            be.noTargetTicks = 40;
            be.crystalYawContinuous = be.lerpAngle(be.crystalYawContinuous, 0.0F, 0.18F);
            be.crystalYawDegrees = be.crystalYawContinuous;
            if (Math.abs(be.crystalYawContinuous) < 0.05F) {
               be.crystalYawContinuous = 0.0F;
               be.crystalYawDegrees = 0.0F;
            }

            be.crystalPitchDegrees = 0.0F;
            be.syncLookIfNeeded();
         } else {
            LivingEntity target = be.findVisibleTarget();
            if (target == null) {
               be.casting = false;
               be.castTicksRemaining = 0;
               be.stopChanneling();
               be.attackCooldown = Math.min(be.attackCooldown + 1, be.getAttackIntervalTicks());
               ++be.noTargetTicks;
               if (be.noTargetTicks >= 40) {
                  be.returnCrystalLookToIdle();
                  be.syncLookIfNeeded();
               }

            } else {
               be.noTargetTicks = 0;
               be.updateCrystalLook(target);
               be.syncLookIfNeeded();
               if (be.channeling) {
                  if (!be.canSee(target)) {
                     be.stopChanneling();
                     be.attackCooldown = be.getLostSightResetTicks();
                     be.sync();
                  } else {
                     --be.channelTicksRemaining;
                     if (be.channelShotCooldown > 0) {
                        --be.channelShotCooldown;
                     }

                     if (be.channelTicksRemaining <= 0) {
                        be.stopChanneling();
                        be.attackCooldown = be.getModifiedAttackIntervalTicks();
                        be.sync();
                     } else {
                        if (be.channelShotCooldown <= 0) {
                           if (!be.canPayShotCost()) {
                              be.stopChanneling();
                              be.attackCooldown = 20;
                              be.sync();
                              return;
                           }

                           be.fireAt(target);
                           be.channelShotCooldown = be.getChannelShotIntervalTicks();
                           be.sync();
                        }

                     }
                  }
               } else if (be.casting) {
                  if (!be.canSee(target)) {
                     be.casting = false;
                     be.castTicksRemaining = 0;
                     be.attackCooldown = be.getLostSightResetTicks();
                     be.sync();
                  } else {
                     --be.castTicksRemaining;
                     if (be.castTicksRemaining <= 0) {
                        be.casting = false;
                        if (be.usesChannelingAttack()) {
                           if (!be.canPayShotCost()) {
                              be.attackCooldown = 20;
                              be.sync();
                              return;
                           }

                           be.channeling = true;
                           be.channelTicksRemaining = be.getChannelDurationTicks();
                           be.channelShotCooldown = 0;
                           be.onChannelStarted();
                           be.sync();
                           return;
                        }

                        if (!be.canPayShotCost()) {
                           be.attackCooldown = 20;
                           be.sync();
                           return;
                        }

                        be.fireAt(target);
                        be.attackCooldown = be.getModifiedAttackIntervalTicks();
                        be.sync();
                     }

                  }
               } else {
                  --be.attackCooldown;
                  if (be.attackCooldown <= 0) {
                     if (!be.canPayShotCost()) {
                        be.attackCooldown = 20;
                        be.sync();
                        return;
                     }

                     be.casting = true;
                     be.castTicksRemaining = be.getModifiedCastWindupTicks();
                     be.sync();
                  }

               }
            }
         }
      }
   }

   protected int getRemainingGemCharge() {
      if (!this.hasTrapInventory()) {
         return 0;
      } else {
         ItemStack stack = (ItemStack)this.inventory.get(0);
         if (!stack.isEmpty() && this.getAllowedSoulGems().contains(stack.getItem())) {
            Item var3 = stack.getItem();
            if (var3 instanceof SoulGemItem) {
               SoulGemItem soulGemItem = (SoulGemItem)var3;
               return soulGemItem.getStoredSouls(stack);
            }
         }

         return 0;
      }
   }

   protected boolean canPayShotCost() {
      if (!this.hasTrapInventory()) {
         return true;
      } else {
         ItemStack stack = (ItemStack)this.inventory.get(0);
         return !stack.isEmpty() && this.getAllowedSoulGems().contains(stack.getItem()) && stack.getItem() instanceof SoulGemItem && this.getRemainingGemCharge() >= this.getSoulCostPerShot();
      }
   }

   protected void consumeShotCost() {
      if (this.hasTrapInventory() && this.level != null && !this.level.isClientSide) {
         ItemStack stack = (ItemStack)this.inventory.get(0);
         if (!stack.isEmpty() && this.getAllowedSoulGems().contains(stack.getItem())) {
            Item soulCost = stack.getItem();
            if (soulCost instanceof SoulGemItem) {
               SoulGemItem soulGemItem = (SoulGemItem)soulCost;
               int var4 = this.getSoulCostPerShot();
               soulGemItem.removeSouls(stack, var4);
               this.inventory.set(0, stack);
               this.syncVisualGemState();
               this.sync();
               return;
            }
         }

      }
   }

   public boolean isGemDepleted() {
      if (!this.hasTrapInventory()) {
         return false;
      } else if (this.level != null && this.level.isClientSide) {
         BlockState state = this.getBlockState();
         return state.getValue(AbstractSpellCasterTrapBlock.GEM_TYPE) != 0 && state.getValue(AbstractSpellCasterTrapBlock.GEM_DEPLETED);
      } else {
         ItemStack stack = (ItemStack)this.inventory.get(0);
         if (!stack.isEmpty() && this.getAllowedSoulGems().contains(stack.getItem()) && stack.getItem() instanceof SoulGemItem) {
            return this.getRemainingGemCharge() < this.getSoulCostPerShot();
         } else {
            return false;
         }
      }
   }

   private void checkCrystalProjectileHit() {
      if (this.level != null && !this.level.isClientSide && !this.broken) {
         AABB crystalBox = this.getCrystalWorldBox();
         AABB searchBox = crystalBox.inflate(1.5D);

         for(Projectile projectile : this.level.getEntitiesOfClass(Projectile.class, searchBox, (projectilex) -> projectilex.isAlive() && !projectilex.isRemoved())) {
            if (this.hitsCrystal(projectile, crystalBox)) {
               this.breakCrystal();
               projectile.discard();
               break;
            }
         }

      }
   }

   private AABB getCrystalWorldBox() {
      return new AABB((double)this.worldPosition.getX() + 0.44D, (double)this.worldPosition.getY() + 1.03D, (double)this.worldPosition.getZ() + 0.44D, (double)this.worldPosition.getX() + 0.56D, (double)this.worldPosition.getY() + 1.4D, (double)this.worldPosition.getZ() + 0.56D);
   }

   private boolean hitsCrystal(Projectile projectile, AABB crystalBox) {
      AABB currentBox = projectile.getBoundingBox();
      Vec3 velocity = projectile.getDeltaMovement();
      AABB sweptBox = currentBox.expandTowards(velocity).inflate(0.015D);
      return sweptBox.intersects(crystalBox);
   }

   protected @Nullable LivingEntity findVisibleTarget() {
      Level origin = this.level;
      if (origin instanceof ServerLevel serverWorld) {
         Vec3 var12 = this.getCrystalCenterPos();
         AABB searchBox = (new AABB((double)this.worldPosition.getX(), (double)this.worldPosition.getY(), (double)this.worldPosition.getZ(), (double)(this.worldPosition.getX() + 1), (double)(this.worldPosition.getY() + 1), (double)(this.worldPosition.getZ() + 1))).inflate(this.getRange());
         List entities = serverWorld.getEntitiesOfClass(LivingEntity.class, searchBox, (entityx) -> entityx.isAlive() && this.isValidTarget(entityx));
         LivingEntity nearestVisible = null;
         double bestDistSq = this.getRange() * this.getRange();

         for(LivingEntity entity : entities) {
            double distSq = entity.distanceToSqr(var12);
            if (!(distSq > bestDistSq) && this.canSee(entity)) {
               bestDistSq = distSq;
               nearestVisible = entity;
            }
         }

         return nearestVisible;
      } else {
         return null;
      }
   }

   protected boolean canSee(LivingEntity target) {
      if (this.level == null) {
         return false;
      } else {
         Vec3 start = this.getDynamicMuzzlePos(target);
         Vec3 end = target.getEyePosition();
         BlockHitResult hit = this.level.clip(new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, target));
         return hit.getType() == Type.MISS;
      }
   }

   protected void fireAt(LivingEntity target) {
      Level spawnPos = this.level;
      if (spawnPos instanceof ServerLevel serverWorld) {
         Vec3 var4 = this.getDynamicMuzzlePos(target);
         if (this.hasTrapInventory()) {
            this.consumeShotCost();
         }

         this.spawnProjectile(serverWorld, target, var4);
         this.playFireSound(serverWorld, var4);
      }
   }

   protected Vec3 getCrystalCenterPos() {
      return new Vec3((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 1.01D + 0.75D, (double)this.worldPosition.getZ() + 0.5D);
   }

   protected Vec3 getDynamicMuzzlePos(LivingEntity target) {
      Vec3 center = this.getCrystalCenterPos();
      Vec3 toTarget = target.getEyePosition().subtract(center);
      if (toTarget.lengthSqr() < 1.0E-6D) {
         return center;
      } else {
         Vec3 dir = toTarget.normalize();
         return center.add(dir.scale(0.28D));
      }
   }

   protected void resetCrystalLook() {
      this.crystalYawContinuous = 0.0F;
      this.crystalYawDegrees = 0.0F;
      this.crystalPitchDegrees = 0.0F;
   }

   protected void updateCrystalLook(LivingEntity target) {
      Vec3 start = this.getCrystalCenterPos();
      Vec3 targetPos = target.getEyePosition();
      Vec3 delta = targetPos.subtract(start);
      double dx = delta.x;
      double dz = delta.z;
      float worldYaw = (float)Math.toDegrees(Math.atan2(dx, dz));
      float blockBaseYaw = this.getBlockBaseYawDegrees();
      float localYaw = this.wrapDegrees(worldYaw - blockBaseYaw);
      float deltaYaw = this.wrapDegrees(localYaw - this.crystalYawContinuous);
      this.crystalYawContinuous += deltaYaw;
      this.crystalYawDegrees = this.crystalYawContinuous;
      this.crystalPitchDegrees = 0.0F;
   }

   protected float getBlockBaseYawDegrees() {
      BlockState state = this.getBlockState();
      if (state.hasProperty(AbstractSpellCasterTrapBlock.FACING)) {
         float var10000;
         switch ((Direction)state.getValue(AbstractSpellCasterTrapBlock.FACING)) {
            case NORTH:
               var10000 = 180.0F;
               break;
            case SOUTH:
               var10000 = 0.0F;
               break;
            case WEST:
               var10000 = 90.0F;
               break;
            case EAST:
               var10000 = -90.0F;
               break;
            default:
               var10000 = 0.0F;
         }

         return var10000;
      } else {
         return 0.0F;
      }
   }

   protected float wrapDegrees(float degrees) {
      while(degrees > 180.0F) {
         degrees -= 360.0F;
      }

      while(degrees < -180.0F) {
         degrees += 360.0F;
      }

      return degrees;
   }

   protected void syncLookIfNeeded() {
      if (this.level != null && !this.level.isClientSide && this.lookSyncCooldown <= 0) {
         float yawDelta = Math.abs(this.wrapDegrees(this.crystalYawDegrees - this.lastSyncedCrystalYawDegrees));
         float pitchDelta = Math.abs(this.crystalPitchDegrees - this.lastSyncedCrystalPitchDegrees);
         if (!(yawDelta < 0.25F) || !(pitchDelta < 0.25F)) {
            this.lastSyncedCrystalYawDegrees = this.crystalYawDegrees;
            this.lastSyncedCrystalPitchDegrees = this.crystalPitchDegrees;
            this.lookSyncCooldown = 1;
            this.sync();
         }
      }
   }

   protected void forceSyncLook() {
      this.lastSyncedCrystalYawDegrees = this.crystalYawDegrees;
      this.lastSyncedCrystalPitchDegrees = this.crystalPitchDegrees;
      this.lookSyncCooldown = 1;
   }

   private int getVisualGemType() {
      ItemStack stack = (ItemStack)this.inventory.get(0);
      if (stack.isEmpty()) {
         return 0;
      } else if (stack.is(ModItems.COMMON_SOUL_GEM)) {
         return 1;
      } else if (stack.is(ModItems.LESSER_SOUL_GEM)) {
         return 2;
      } else if (stack.is(ModItems.GREATER_SOUL_GEM)) {
         return 3;
      } else {
         return stack.is(ModItems.SUBLIME_SOUL_GEM) ? 4 : 0;
      }
   }

   private void syncVisualGemState() {
      if (this.level instanceof ServerLevel) {
         BlockState state = this.getBlockState();
         if (state.hasProperty(AbstractSpellCasterTrapBlock.GEM_TYPE) && state.hasProperty(AbstractSpellCasterTrapBlock.GEM_DEPLETED)) {
            int gemType = this.getVisualGemType();
            boolean depleted = gemType != 0 && this.isGemDepleted();
            if (state.getValue(AbstractSpellCasterTrapBlock.GEM_TYPE) != gemType || state.getValue(AbstractSpellCasterTrapBlock.GEM_DEPLETED) != depleted) {
               this.level.setBlock(this.worldPosition, (BlockState)((BlockState)state.setValue(AbstractSpellCasterTrapBlock.GEM_TYPE, gemType)).setValue(AbstractSpellCasterTrapBlock.GEM_DEPLETED, depleted), 3);
            }
         }
      }
   }

   protected void sync() {
      this.setChanged();
      Level var2 = this.level;
      if (var2 instanceof ServerLevel serverWorld) {
         serverWorld.getChunkSource().blockChanged(this.worldPosition);
      }

   }

   public void onUseServer(Player player) {
      if (this.broken) {
         player.displayClientMessage(Component.translatable("message.mebahel.spell_trap.crystal_broken"), true);
      } else if (!this.hasTrapInventory()) {
         player.displayClientMessage(Component.translatable("message.mebahel.spell_trap.no_inventory"), true);
      } else {
         player.displayClientMessage(Component.translatable("message.mebahel.spell_trap.has_inventory"), true);
      }
   }

   public Component getDisplayName() {
      return Component.translatable("block.mebahel.spellcaster_trap");
   }

   public @Nullable AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
      return !this.hasTrapInventory() ? null : new SpellCasterTrapScreenHandler(syncId, playerInventory, this);
   }

   public void writeScreenOpeningData(ServerPlayer player, FriendlyByteBuf buf) {
      buf.writeBlockPos(this.worldPosition);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "spell_trap_controller", 0, (state) -> {
         if (this.isBroken()) {
            state.getController().setAnimation(RawAnimation.begin().then("broken", LoopType.LOOP));
            return PlayState.CONTINUE;
         } else {
            state.getController().setAnimation(RawAnimation.begin().then(this.getIdleAnimationName(), LoopType.LOOP));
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

   protected void saveAdditional(CompoundTag nbt) {
      super.saveAdditional(nbt);
      nbt.putBoolean("broken", this.broken);
      nbt.putBoolean("casting", this.casting);
      nbt.putInt("attackCooldown", this.attackCooldown);
      nbt.putInt("castTicksRemaining", this.castTicksRemaining);
      nbt.putInt("noTargetTicks", this.noTargetTicks);
      nbt.putFloat("crystalYawDegrees", this.crystalYawDegrees);
      nbt.putFloat("crystalYawContinuous", this.crystalYawContinuous);
      nbt.putFloat("crystalPitchDegrees", this.crystalPitchDegrees);
      nbt.putBoolean("channeling", this.channeling);
      nbt.putInt("channelTicksRemaining", this.channelTicksRemaining);
      nbt.putInt("channelShotCooldown", this.channelShotCooldown);
      ContainerHelper.saveAllItems(nbt, this.inventory);
   }

   public void load(CompoundTag nbt) {
      super.load(nbt);
      this.broken = nbt.getBoolean("broken");
      this.casting = nbt.getBoolean("casting");
      this.attackCooldown = nbt.getInt("attackCooldown");
      this.castTicksRemaining = nbt.getInt("castTicksRemaining");
      this.noTargetTicks = nbt.getInt("noTargetTicks");
      this.channeling = nbt.getBoolean("channeling");
      this.channelTicksRemaining = nbt.getInt("channelTicksRemaining");
      this.channelShotCooldown = nbt.getInt("channelShotCooldown");
      this.crystalYawDegrees = nbt.getFloat("crystalYawDegrees");
      this.crystalPitchDegrees = nbt.getFloat("crystalPitchDegrees");
      this.crystalYawContinuous = nbt.contains("crystalYawContinuous") ? nbt.getFloat("crystalYawContinuous") : this.crystalYawDegrees;
      this.lastSyncedCrystalYawDegrees = this.crystalYawDegrees;
      this.lastSyncedCrystalPitchDegrees = this.crystalPitchDegrees;
      this.visualStateInitialized = false;
      this.inventory.set(0, ItemStack.EMPTY);
      ContainerHelper.loadAllItems(nbt, this.inventory);
      ItemStack slot = (ItemStack)this.inventory.get(0);
      if (!slot.isEmpty()) {
         if (!this.getAllowedSoulGems().contains(slot.getItem())) {
            this.inventory.set(0, ItemStack.EMPTY);
         } else {
            slot.setCount(1);
         }
      }

      BlockState state = this.getBlockState();
      if (state.hasProperty(AbstractSpellCasterTrapBlock.ACTIVE) && !state.getValue(AbstractSpellCasterTrapBlock.ACTIVE)) {
         this.broken = true;
         this.casting = false;
         this.channeling = false;
         this.castTicksRemaining = 0;
         this.channelTicksRemaining = 0;
         this.channelShotCooldown = 0;
         this.resetCrystalLook();
      }

   }

   public CompoundTag getUpdateTag() {
      return this.saveWithoutMetadata();
   }

   public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public int getContainerSize() {
      return this.hasTrapInventory() ? 1 : 0;
   }

   public boolean isEmpty() {
      return !this.hasTrapInventory() || ((ItemStack)this.inventory.get(0)).isEmpty();
   }

   public ItemStack getItem(int slot) {
      return this.hasTrapInventory() && slot == 0 ? (ItemStack)this.inventory.get(0) : ItemStack.EMPTY;
   }

   public ItemStack removeItem(int slot, int amount) {
      if (this.hasTrapInventory() && slot == 0) {
         ItemStack result = ContainerHelper.removeItem(this.inventory, slot, amount);
         if (!result.isEmpty()) {
            this.syncVisualGemState();
            this.sync();
         }

         return result;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ItemStack removeItemNoUpdate(int slot) {
      if (this.hasTrapInventory() && slot == 0) {
         ItemStack result = ContainerHelper.takeItem(this.inventory, slot);
         if (!result.isEmpty()) {
            this.syncVisualGemState();
            this.sync();
         }

         return result;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public void setItem(int slot, ItemStack stack) {
      if (this.hasTrapInventory() && slot == 0) {
         if (stack.isEmpty() || this.getAllowedSoulGems().contains(stack.getItem())) {
            if (stack.isEmpty()) {
               this.inventory.set(0, ItemStack.EMPTY);
            } else {
               ItemStack copy = stack.copy();
               copy.setCount(1);
               this.inventory.set(0, copy);
            }

            this.syncVisualGemState();
            this.sync();
         }
      }
   }

   public boolean stillValid(Player player) {
      return this.level != null && this.level.getBlockEntity(this.worldPosition) == this && player.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) <= 64.0D;
   }

   public void clearContent() {
      if (!((ItemStack)this.inventory.get(0)).isEmpty()) {
         this.inventory.set(0, ItemStack.EMPTY);
         this.syncVisualGemState();
         this.sync();
      }
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return this.hasTrapInventory() && slot == 0 && this.getAllowedSoulGems().contains(stack.getItem());
   }

   public int getMaxStackSize() {
      return 1;
   }

   public ItemStack getDisplayedGemStack() {
      if (!this.hasTrapInventory()) {
         return ItemStack.EMPTY;
      } else if (this.level != null && this.level.isClientSide) {
         ItemStack var10000;
         switch (this.getBlockState().getValue(AbstractSpellCasterTrapBlock.GEM_TYPE)) {
            case 1:
               var10000 = new ItemStack(ModItems.COMMON_SOUL_GEM);
               break;
            case 2:
               var10000 = new ItemStack(ModItems.LESSER_SOUL_GEM);
               break;
            case 3:
               var10000 = new ItemStack(ModItems.GREATER_SOUL_GEM);
               break;
            case 4:
               var10000 = new ItemStack(ModItems.SUBLIME_SOUL_GEM);
               break;
            default:
               var10000 = ItemStack.EMPTY;
         }

         return var10000;
      } else {
         ItemStack stack = (ItemStack)this.inventory.get(0);
         return stack.isEmpty() ? ItemStack.EMPTY : stack;
      }
   }

   public boolean hasGemInserted() {
      if (!this.hasTrapInventory()) {
         return false;
      } else if (this.level != null && this.level.isClientSide) {
         return this.getBlockState().getValue(AbstractSpellCasterTrapBlock.GEM_TYPE) != 0;
      } else {
         return !((ItemStack)this.inventory.get(0)).isEmpty();
      }
   }

   public void playGemSocketSound(boolean inserted) {
      if (this.level != null && !this.level.isClientSide) {
         this.level.playSound((Player)null, this.worldPosition, inserted ? SoundEvents.AMETHYST_CLUSTER_PLACE : SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 0.65F, inserted ? 1.1F : 0.95F);
      }
   }

   protected void returnCrystalLookToIdle() {
      this.crystalYawContinuous = this.lerpAngle(this.crystalYawContinuous, 0.0F, 0.18F);
      this.crystalYawDegrees = this.crystalYawContinuous;
      this.crystalPitchDegrees = this.lerpLinear(this.crystalPitchDegrees, 0.0F, 0.18F);
      if (Math.abs(this.crystalYawContinuous) < 0.05F) {
         this.crystalYawContinuous = 0.0F;
         this.crystalYawDegrees = 0.0F;
      }

      if (Math.abs(this.crystalPitchDegrees) < 0.05F) {
         this.crystalPitchDegrees = 0.0F;
      }

   }

   protected float lerpLinear(float current, float target, float factor) {
      return current + (target - current) * factor;
   }

   protected float lerpAngle(float current, float target, float factor) {
      float delta;
      for(delta = target - current; delta > 180.0F; delta -= 360.0F) {
      }

      while(delta < -180.0F) {
         delta += 360.0F;
      }

      return current + delta * factor;
   }

   protected ItemStack getInsertedSoulGem() {
      return !this.hasTrapInventory() ? ItemStack.EMPTY : (ItemStack)this.inventory.get(0);
   }

   protected boolean hasValidSoulGem() {
      ItemStack stack = this.getInsertedSoulGem();
      return !stack.isEmpty() && stack.getItem() instanceof SoulGemItem;
   }

   protected float getSoulGemBaseDamageMultiplier() {
      ItemStack stack = this.getInsertedSoulGem();
      return stack.is(ModItems.SUBLIME_SOUL_GEM) ? 1.5F : 1.0F;
   }

   protected float getTrapSpellDamageMultiplier() {
      return this.getSoulGemBaseDamageMultiplier();
   }

   protected int getModifiedAttackIntervalTicks() {
      return Math.max(4, Math.round((float)this.getAttackIntervalTicks()));
   }

   protected int getModifiedCastWindupTicks() {
      return Math.max(1, Math.round((float)this.getCastWindupTicks()));
   }

   protected float applyGemSpellDamageMultiplier(float baseDamage) {
      return baseDamage * this.getTrapSpellDamageMultiplier();
   }

   protected static class ScheduledTrapShot {
      private final LivingEntity target;
      private int ticksRemaining;

      protected ScheduledTrapShot(LivingEntity target, int ticksRemaining) {
         this.target = target;
         this.ticksRemaining = ticksRemaining;
      }
   }
}
