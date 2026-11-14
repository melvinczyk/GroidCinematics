package com.groid.cinematics.added.legend.entity;

import com.groid.cinematics.added.legend.monument.BlackBonePit;
import com.groid.cinematics.added.legend.monument.Legend;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MonumentStatueEntity extends Entity implements GeoEntity {
   private static final EntityDataAccessor<String> DATA_LEGEND = SynchedEntityData.defineId(MonumentStatueEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<CompoundTag> DATA_OFFERED = SynchedEntityData.defineId(MonumentStatueEntity.class, EntityDataSerializers.COMPOUND_TAG);
   private static final EntityDataAccessor<Boolean> DATA_AWAKE = SynchedEntityData.defineId(MonumentStatueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final Map<Legend, RawAnimation> POSES = new EnumMap(Legend.class);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private BlockPos center = BlockPos.ZERO;
   private boolean prisonDug;
   public static final String REMOVABLE_TAG = "legendarybosses.removable";

   public MonumentStatueEntity(EntityType<? extends MonumentStatueEntity> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   public void setup(Legend legend, BlockPos center) {
      this.entityData.set(DATA_LEGEND, legend.id());
      this.center = center.immutable();
   }

   public @Nullable Legend legend() {
      return Legend.byId((String)this.entityData.get(DATA_LEGEND));
   }

   public BlockPos center() {
      return this.center;
   }

   public boolean isAwake() {
      return this.entityData.get(DATA_AWAKE);
   }

   public void setAwake(boolean awake) {
      this.entityData.set(DATA_AWAKE, awake);
   }

   private static String key(Item item) {
      return BuiltInRegistries.ITEM.getKey(item).toString();
   }

   public int offered(Item item) {
      return ((CompoundTag)this.entityData.get(DATA_OFFERED)).getInt(key(item));
   }

   public void setOffered(Item item, int count) {
      CompoundTag tag = ((CompoundTag)this.entityData.get(DATA_OFFERED)).copy();
      tag.putInt(key(item), count);
      this.entityData.set(DATA_OFFERED, tag);
   }

   public void clearOffered() {
      this.entityData.set(DATA_OFFERED, new CompoundTag());
   }

   public CompoundTag offeredTag() {
      return (CompoundTag)this.entityData.get(DATA_OFFERED);
   }

   public boolean offeringComplete() {
      Legend legend = this.legend();
      if (legend == null) {
         return false;
      } else {
         for(Legend.Offering offering : legend.offerings()) {
            if (this.offered(offering.item()) < offering.count()) {
               return false;
            }
         }

         return true;
      }
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND && !this.isAwake() && this.legend() != null) {

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (!this.isAwake() && !this.offeredTag().isEmpty() && this.tickCount % 6 == 0) {
            this.level().addParticle(ParticleTypes.ENCHANT, this.getX() + (this.random.nextDouble() - 0.5D) * 1.6D, this.getY() + this.random.nextDouble() * 2.5D, this.getZ() + (this.random.nextDouble() - 0.5D) * 1.6D, 0.0D, -0.3D, 0.0D);
         }
      } else if (this.isAwake() && this.tickCount % 20 == 0 && !com.groid.cinematics.added.legend.arena.LegendArena.running(this)) {
         this.setAwake(false);
      } else if (!this.prisonDug && this.tickCount % 40 == 0 && this.legend() == Legend.NOTCH) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)var2;
            this.prisonDug = BlackBonePit.dig(server, this.center);
         }
      }

   }

   public boolean isPickable() {
      return !this.isAwake();
   }

   public boolean canBeHitByProjectile() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isAttackable() {
      return false;
   }

   public boolean skipAttackInteraction(Entity attacker) {
      return true;
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public void kill() {
      if (this.getTags().contains("legendarybosses.removable")) {
         super.kill();
      }

   }

   public boolean ignoreExplosion() {
      return true;
   }

   public boolean displayFireAnimation() {
      return false;
   }

   protected void defineSynchedData() {
      this.entityData.define(DATA_LEGEND, "");
      this.entityData.define(DATA_OFFERED, new CompoundTag());
      this.entityData.define(DATA_AWAKE, false);
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.entityData.set(DATA_LEGEND, tag.getString("Legend"));
      this.center = NbtUtils.readBlockPos(tag.getCompound("Center"));
      this.entityData.set(DATA_OFFERED, tag.getCompound("Offered"));
      this.entityData.set(DATA_AWAKE, tag.getBoolean("Awake"));
      this.prisonDug = tag.getBoolean("PrisonDug");
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putString("Legend", (String)this.entityData.get(DATA_LEGEND));
      tag.put("Center", NbtUtils.writeBlockPos(this.center));
      tag.put("Offered", this.offeredTag().copy());
      tag.putBoolean("Awake", this.isAwake());
      tag.putBoolean("PrisonDug", this.prisonDug);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return new ClientboundAddEntityPacket(this);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "pose", 0, (state) -> {
         Legend legend = this.legend();
         return legend == null ? PlayState.STOP : state.setAndContinue((RawAnimation)POSES.get(legend));
      })});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   static {
      for(Legend legend : Legend.values()) {
         POSES.put(legend, RawAnimation.begin().thenLoop("animation.monument_statue." + legend.id()));
      }

   }
}
