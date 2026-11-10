package com.groid.cinematics.added.antarchy.lib.forge.multipart;

import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartEntityOwner;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartFramework;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartPartAccess;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartPartDefinition;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;

public class MultipartPartEntity extends PartEntity<Entity> implements OwnableEntity, MultipartPartAccess {
   private final MultipartEntityOwner owner;
   private final int partIndex;
   private final MultipartPartDefinition definition;

   public MultipartPartEntity(Entity parent, MultipartEntityOwner owner, int partIndex, MultipartPartDefinition definition) {
      super(parent);
      this.owner = owner;
      this.partIndex = partIndex;
      this.definition = definition;
      this.setNoGravity(true);
      this.refreshDimensions();
      this.anthology$syncFromParent();
   }

   public int getPartIndex() {
      return this.partIndex;
   }

   public String getPartName() {
      return this.definition.name();
   }

   public float getDamageMultiplier() {
      return this.definition.damageMultiplier();
   }

   public MultipartPartDefinition getPartDefinition() {
      return this.definition;
   }

   public @Nullable UUID getOwnerUUID() {
      Entity parent = this.getParent();
      UUID var10000;
      if (parent instanceof OwnableEntity ownable) {
         var10000 = ownable.getOwnerUUID();
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public EntityDimensions getDimensions(Pose pose) {
      return EntityDimensions.scalable(this.definition.width(), this.definition.height());
   }

   public void anthology$syncFromParent() {
      Entity parent = this.getParent();
      if (parent != null && !parent.isRemoved()) {
         GravityApi.applySyncedState(this, GravityApi.getGravityDirection(parent), GravityApi.getPrevGravityDirection(parent), GravityApi.isGravityForced(parent), GravityApi.getTransitionDuration(parent), GravityApi.getTransitionRemaining(parent));
         double oldX = this.getX();
         double oldY = this.getY();
         double oldZ = this.getZ();
         double yawRadians = Math.toRadians((double)parent.getYRot());
         Vec3 forward = new Vec3(-Math.sin(yawRadians), 0.0D, Math.cos(yawRadians));
         Vec3 right = new Vec3(forward.z, 0.0D, -forward.x);
         Vec3 localOffset = new Vec3(forward.x * this.definition.forwardOffset() + right.x * this.definition.lateralOffset(), this.definition.yOffset(), forward.z * this.definition.forwardOffset() + right.z * this.definition.lateralOffset());
         Vec3 offset = GravityRotationUtil.vecPlayerToWorld(localOffset, GravityApi.getGravityDirection(parent));
         Vec3 position = parent.position().add(offset);
         this.setPos(position.x, position.y, position.z);
         this.setRot(parent.getYRot(), parent.getXRot());
         this.xo = oldX;
         this.yo = oldY;
         this.zo = oldZ;
         this.xOld = oldX;
         this.yOld = oldY;
         this.zOld = oldZ;
      }
   }

   public boolean is(Entity entity) {
      return entity == this || entity == this.getParent();
   }

   public boolean isPickable() {
      return true;
   }

   public boolean isAttackable() {
      return true;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return !this.isRemoved();
   }

   public boolean canCollideWith(Entity entity) {
      if (!this.definition.collisionEnabled()) {
         return false;
      } else {
         Entity parent = this.getParent();
         if (entity == parent) {
            return false;
         } else {
            if (entity instanceof PartEntity) {
               PartEntity<?> otherPart = (PartEntity)entity;
               if (otherPart.getParent() == parent) {
                  return false;
               }
            }

            return entity.canBeCollidedWith() && !this.isPassengerOfSameVehicle(entity);
         }
      }
   }

   public boolean shouldBeSaved() {
      return false;
   }

   public ItemStack getPickResult() {
      Entity parent = this.getParent();
      return parent == null ? ItemStack.EMPTY : parent.getPickResult();
   }

   public boolean hurt(DamageSource source, float amount) {
      Entity parent = this.getParent();
      if (parent != null && !parent.isRemoved()) {
         if (this.level().isClientSide()) {
            if (source.getEntity() instanceof Player) {
               MultipartFramework.sendMultipartAttack(parent.getUUID(), this.partIndex, amount * this.definition.damageMultiplier());
            }

            return true;
         } else {
            return this.owner.anthology$hurtMultipartPart(this, source, amount * this.definition.damageMultiplier());
         }
      } else {
         return false;
      }
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return false;
   }

   public InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
      Entity parent = this.getParent();
      if (parent != null && !parent.isRemoved()) {
         if (this.level().isClientSide()) {
            MultipartFramework.sendMultipartInteract(parent.getUUID(), this.partIndex, hand.ordinal());
            return InteractionResult.SUCCESS;
         } else {
            return this.owner.anthology$interactMultipartPart(this, player, vec, hand);
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   protected void defineSynchedData() {
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
