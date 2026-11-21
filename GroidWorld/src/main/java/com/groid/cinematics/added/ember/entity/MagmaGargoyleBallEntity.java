package com.groid.cinematics.added.ember.entity;

import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import com.groid.cinematics.added.ember.EiParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MagmaGargoyleBallEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(MagmaGargoyleBallEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(MagmaGargoyleBallEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(MagmaGargoyleBallEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   private int lifeSpan = 0;

   public MagmaGargoyleBallEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.MAGMA_GARGOYLE_BALL.get(), world);
   }

   public MagmaGargoyleBallEntity(EntityType<MagmaGargoyleBallEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(true);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "magmagargoyleballtexture");
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return true;
   }

   public boolean causeFallDamage(float l, float d, DamageSource source) {
      return false;
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean doHurtTarget(Entity entityIn) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
   }

   private boolean isValidTarget(Entity e) {
      return e instanceof LivingEntity && !(e instanceof FireGargoyleEntity) && !(e instanceof FireTornadoFGAEntity) && !(e instanceof AFGmeteorEntity) && !(e instanceof AncientFlameCircleEntity) && !(e instanceof MagmaGargoyleBallEntity);
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         ++this.lifeSpan;
         if (this.lifeSpan > 100) {
            this.discard();
            return;
         }

         Vec3 movement = this.getDeltaMovement();
         this.setPos(this.getX() + movement.x, this.getY() + movement.y, this.getZ() + movement.z);
         boolean hasHit = false;
         AABB hitbox = this.getBoundingBox().inflate(0.2D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, hitbox, this::isValidTarget)) {
            e.hurt(this.damageSources().mobAttack(this), 25.0F);
            e.setSecondsOnFire(10);
            e.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.ETERNAL_FLAME.get(), 80, 0));
            hasHit = true;
         }

         if (!this.level().noCollision(this, this.getBoundingBox()) || hasHit) {
            this.explodeAndDiscard();
         }
      }

   }

   private void explodeAndDiscard() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel sLevel) {
         sLevel.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 1.0F);
         sLevel.sendParticles((SimpleParticleType)EiParticles.EXPLOSIONDIFERENTPARTICLE.get(), this.getX(), this.getY(), this.getZ(), 3, 0.5D, 0.5D, 0.5D, 0.0D);
         sLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 20, 0.5D, 0.5D, 0.5D, 0.1D);
      }

      this.discard();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return event.setAndContinue(RawAnimation.begin().thenLoop("idlenorm"));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public static void init() {
   }
}
