package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WRSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ShriekerTotem extends Monster implements GeoEntity {
   private static final RawAnimation RISE = RawAnimation.begin().thenPlayAndHold("rise");
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("death");
   private static final RawAnimation SHRIEK = RawAnimation.begin().then("shriek", LoopType.PLAY_ONCE);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private AbyssalWarden owner;
   private int life;
   private int shriekAt = -1;
   private float damage = 10.0F;

   public ShriekerTotem(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.setNoAi(true);
      this.xpReward = 2;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.MOVEMENT_SPEED, 0.0D);
   }

   public void setup(AbyssalWarden owner, float damage, int offset) {
      this.owner = owner;
      this.damage = damage;
      this.life = -offset;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.isDeadOrDying()) {
         ++this.life;
         if (this.owner != null && this.owner.isAlive() && this.life <= 600) {
            if (this.life > 20 && this.life % 70 == 0) {
               Player p = this.level().getNearestPlayer(this, 22.0D);
               if (p != null && !p.isCreative() && !p.isSpectator()) {
                  this.triggerAnim("shriek", "shriek");
                  this.playSound((SoundEvent)WRSounds.BOSS_SONIC_CHARGE.get(), 2.0F, 1.5F);
                  this.shriekAt = this.life + 6;
               }
            }

            if (this.life == this.shriekAt) {
               Player p = this.level().getNearestPlayer(this, 22.0D);
               if (p != null) {
                  Vec3 core = this.position().add(0.0D, 1.4D, 0.0D);
                  Vec3 dir = p.getEyePosition().subtract(core).normalize();
                  this.level().addFreshEntity(new SonicWave(this.level(), this.owner, core.add(dir), dir, this.damage));
                  this.playSound((SoundEvent)WRSounds.BOSS_SONIC_BOOM.get(), 2.0F, 1.6F);
               }
            }

         } else {
            this.kill();
         }
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      return !(source.getEntity() instanceof AbyssalWarden) && !(source.getEntity() instanceof SculkSpawn) ? super.hurt(source, amount) : false;
   }

   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         this.level().addFreshEntity(new EchoPulse(this.level(), this.position(), 3.0F, 10));
      }

   }

   protected boolean shouldDropLoot() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean shouldBeSaved() {
      return false;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return (SoundEvent)WRSounds.SPAWN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)WRSounds.SPAWN_DEATH.get();
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "main", 2, (state) -> this.isDeadOrDying() ? state.setAndContinue(DEATH) : state.setAndContinue(this.tickCount < 20 ? RISE : IDLE))});
      controllers.add(new AnimationController[]{(new AnimationController(this, "shriek", 0, (state) -> PlayState.STOP)).triggerableAnim("shriek", SHRIEK)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
