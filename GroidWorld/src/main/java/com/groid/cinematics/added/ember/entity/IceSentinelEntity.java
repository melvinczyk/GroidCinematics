package com.groid.cinematics.added.ember.entity;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import com.groid.cinematics.added.ember.EmberCCManager;
import com.groid.cinematics.added.ember.EiAttributes;
import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import com.groid.cinematics.added.ember.potion.BlizzardBlindnessPotionEffectMobEffect;
import com.groid.cinematics.added.ember.utils.BossCombatUtils;
import com.groid.cinematics.added.ember.utils.BossMusicManager;
import com.groid.cinematics.added.ember.utils.CryosCombatScope;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class IceSentinelEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_ULTIMATE_CHARGE = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Float> DATA_SHIELD = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Integer> SCREEN_SHAKE = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> ANIM_SEQ = SynchedEntityData.defineId(IceSentinelEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   String prevAnim = "empty";
   public boolean isPerformingAction = false;
   private int actionTick = 0;
   private String currentAction = "none";
   private String lastAction = "none";
   private String lastAttackChoice = "none";
   private int rayExtraAttack = 0;
   private int globalCooldown = 0;
   private LivingEntity lockedTarget = null;
   private Vec3 lockedTargetPos = null;
   private float lockedYaw = 0.0F;
   private final List<Entity> activeBeamEntities = new ArrayList();
   private boolean isWaveActive = false;
   private float waveRadius = 0.0F;
   private int maxPlayersSeen = 1;
   private int smartTargetTimer = 0;
   private int passiveUltiTimer = 0;
   private int noTargetTimer = 0;
   private int stepTimer = 0;
   private int idleAudioTimer = 100;
   private int musicTimer = 0;
   private static final UUID CRYO_ARMOR_MODIFIER_UUID = UUID.fromString("dc446845-136b-3868-88f5-a472009b9fc2");
   private int lastSeq = -1;

   public IceSentinelEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.ICE_SENTINEL.get(), world);
   }

   public IceSentinelEntity(EntityType<IceSentinelEntity> type, Level world) {
      super(type, world);
      this.xpReward = 1500;
      this.setNoAi(false);
      this.setMaxUpStep(1.5F);
      this.setPersistenceRequired();
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new IceSentinelEntity.BossDoNothingGoal(this));
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
      this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
      this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 32.0F));
      this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::canSelectPlayerAsTarget));
   }

   private boolean canSelectPlayerAsTarget(LivingEntity candidate) {
      if (candidate instanceof Player player) {
         if (player.isAlive() && !player.isCreative() && !player.isSpectator()) {
            Level var4 = this.level();
            if (var4 instanceof ServerLevel) {
               ServerLevel sLevel = (ServerLevel)var4;
               return CryosCombatScope.isPlayerEligibleForBossTargetSelection(sLevel, this, player);
            }

            return true;
         }
      }

      return false;
   }

   public void die(DamageSource cause) {
      super.die(cause);
      Level var3 = this.level();
      if (var3 instanceof ServerLevel sLevel) {
         CryosCombatScope.onOfficialBossDefeated(sLevel, this, cause);
      }

   }

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel sLevel) {
         CryosCombatScope.onOfficialBossRemoved(sLevel, this, reason);
      }

      this.clearBeamEntities();
      Object _pm1 = this.level();
      if (_pm1 instanceof ServerLevel sLevel) {
         if (this.musicTimer > 0 || this.musicTimer < 0) {
            sLevel.getServer().getCommands().performPrefixedCommand(this.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "stopsound @a record ember_and_icicle:ismusicbossfight");
         }
      }

      BossMusicManager.releaseMusic(this.level(), this);
      this.removeTag("BossMusicPlaying");
      super.remove(reason);
   }

   private void playModSound(String soundName, float volume, float pitch) {
      SoundEvent sound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_" + soundName));
      if (sound != null) {
         Level var6 = this.level();
         if (var6 instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)var6;
            sLevel.playSound((Player)null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
         }
      }

   }

   private void playRandomActionSound() {
      int r = (int)(Math.random() * 3.0D);
      if (r == 0) {
         this.playModSound("isaction1", 2.0F, 1.0F);
      } else if (r == 1) {
         this.playModSound("isaction2", 2.0F, 1.0F);
      } else {
         this.playModSound("isaction3", 2.0F, 1.0F);
      }

   }

   private void playLightImpact() {
      if (Math.random() < 0.5D) {
         this.playModSound("isimpact1", 2.5F, 1.0F);
      } else {
         this.playModSound("isimpact3", 2.5F, 1.0F);
      }

   }

   private void playHeavyImpact() {
      if (Math.random() < 0.5D) {
         this.playModSound("isimpact2", 3.0F, 1.0F);
      } else {
         this.playModSound("isimpact4", 3.0F, 1.0F);
      }

   }

   private boolean hasCryoTarget(LivingEntity e) {
      return e.hasEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get()) || e.getPersistentData().getInt("CryoTagDuration") > 0;
   }

   private void applyCryoEffect(LivingEntity target, int baseDuration, int amplifier) {
      int finalDuration = baseDuration;
      int finalAmplifier = amplifier;
      MobEffectInstance currentCryo = target.getEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get());
      if (currentCryo != null) {
         finalAmplifier = Math.max(amplifier, currentCryo.getAmplifier());
         finalDuration = Math.max(baseDuration, currentCryo.getDuration());
         if (this.entityData.get(DATA_SHIELD) > 0.0F) {
            finalDuration += 20;
            this.playSound(SoundEvents.PLAYER_HURT_FREEZE, 1.0F, 1.0F);
         }
      }

      target.removeEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get());
      boolean isApplied = target.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.CRYO_EFFECT.get(), finalDuration, finalAmplifier, false, true));
      if (!isApplied || !target.hasEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get())) {
         target.getPersistentData().putInt("CryoTagDuration", finalDuration);
         target.getPersistentData().putInt("CryoTagAmplifier", finalAmplifier);
      }

   }

   private void spawnAgroParticle() {
      Level _pm2 = this.level();
      if (_pm2 instanceof ServerLevel sLevel) {
         SimpleParticleType agro = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_agro_ice_particle"));
         if (agro != null) {
            float bodyYaw = this.yBodyRot * ((float)Math.PI / 180F);
            double cos = Math.cos((double)bodyYaw);
            double sin = Math.sin((double)bodyYaw);
            double forwardOffset = 1.2D;
            double agroX = this.getX() - sin * forwardOffset;
            double agroZ = this.getZ() + cos * forwardOffset;
            double agroY = this.getY() + (double)this.getBbHeight() * 0.7D;
            sLevel.sendParticles(agro, agroX, agroY, agroZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   private void spawnSuctionParticles(int count, double radius) {
      Level _pm3 = this.level();
      if (_pm3 instanceof ServerLevel sLevel) {
         SimpleParticleType energy = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_cryo_energy_particle"));
         double targetX = this.getX();
         double targetY = this.getY() + (double)this.getBbHeight() / 2.0D;
         double targetZ = this.getZ();

         for(int i = 0; i < count; ++i) {
            double theta = Math.random() * 2.0D * Math.PI;
            double phi = Math.acos(2.0D * Math.random() - 1.0D);
            double r = radius * (0.6D + Math.random() * 0.4D);
            double pX = targetX + r * Math.sin(phi) * Math.cos(theta);
            double pY = targetY + r * Math.cos(phi);
            double pZ = targetZ + r * Math.sin(phi) * Math.sin(theta);
            double vX = (targetX - pX) * 0.5D;
            double vY = (targetY - pY) * 0.5D;
            double vZ = (targetZ - pZ) * 0.5D;
            if (energy != null) {
               sLevel.sendParticles(energy, pX, pY, pZ, 0, vX, vY, vZ, 1.0D);
            }

            sLevel.sendParticles(ParticleTypes.SNOWFLAKE, pX, pY, pZ, 0, vX, vY, vZ, 1.0D);
         }
      }

   }

   private void spawnTelegraphCircle(double radius) {
      Level _pm4 = this.level();
      if (_pm4 instanceof ServerLevel sLevel) {
         if (radius > 0.5D) {
            SimpleParticleType steam = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_steam_particle"));
            SimpleParticleType cryo = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_cryo_particle"));
            int particles = (int)(radius * 8.0D);

            for(int i = 0; i < particles; ++i) {
               double angle = (Math.PI * 2D) * (double)i / (double)particles;
               double pX = this.getX() + radius * Math.cos(angle);
               double pZ = this.getZ() + radius * Math.sin(angle);
               if (steam != null && i % 2 == 0) {
                  sLevel.sendParticles(steam, pX, this.getY() + 0.1D, pZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }

               if (cryo != null && i % 3 == 0) {
                  sLevel.sendParticles(cryo, pX, this.getY() + 0.15D, pZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }
         }
      }

   }

   private void spawnCryoAt(double px, double py, double pz, int count, double dx, double dy, double dz, double speed) {
      Level _pm5 = this.level();
      if (_pm5 instanceof ServerLevel sLevel) {
         SimpleParticleType cryo = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_cryo_particle"));
         if (cryo != null) {
            sLevel.sendParticles(cryo, px, py, pz, count, dx, dy, dz, speed);
         }
      }

   }

   private void spawnPistonParticles(int steamAmount, int cryoAmount, double speed) {
      Level _pm6 = this.level();
      if (_pm6 instanceof ServerLevel sLevel) {
         float bodyYaw = this.yBodyRot * ((float)Math.PI / 180F);
         double cos = Math.cos((double)bodyYaw);
         double sin = Math.sin((double)bodyYaw);
         double yOffset = (double)this.getBbHeight() * 0.9D;
         double forwardOffset = -0.5D;
         double sideOffset = 0.8D;
         double rX = this.getX() - sin * forwardOffset - cos * sideOffset;
         double rZ = this.getZ() + cos * forwardOffset - sin * sideOffset;
         double lX = this.getX() - sin * forwardOffset + cos * sideOffset;
         double lZ = this.getZ() + cos * forwardOffset + sin * sideOffset;
         SimpleParticleType steam = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_steam_particle"));
         if (steam != null && steamAmount > 0) {
            sLevel.sendParticles(steam, rX, this.getY() + yOffset, rZ, steamAmount, 0.1D, 0.1D, 0.1D, speed);
            sLevel.sendParticles(steam, lX, this.getY() + yOffset, lZ, steamAmount, 0.1D, 0.1D, 0.1D, speed);
         }

         if (cryoAmount > 0) {
            this.spawnCryoAt(rX, this.getY() + yOffset, rZ, cryoAmount, 0.1D, 0.1D, 0.1D, speed);
            this.spawnCryoAt(lX, this.getY() + yOffset, lZ, cryoAmount, 0.1D, 0.1D, 0.1D, speed);
         }
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "empty");
      this.entityData.define(TEXTURE, "icesentinelbosstextu");
      this.entityData.define(DATA_ULTIMATE_CHARGE, 0);
      this.entityData.define(DATA_SHIELD, 0.0F);
      this.entityData.define(SCREEN_SHAKE, 0);
      this.entityData.define(ANIM_SEQ, 0);
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
   }

   public boolean doHurtTarget(Entity entityIn) {
      return false;
   }

   public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
      return false;
   }

   public boolean isBlockedStatusEffect(@Nullable MobEffect effect) {
      if (effect == null) {
         return true;
      } else if (effect == EiMobEffects.ETERNAL_FLAME.get()) {
         return false;
      } else if (effect != EiMobEffects.CRYO_EFFECT.get() && effect != BlizzardBlindnessPotionEffectMobEffect.INSTANCE) {
         if (effect.getCategory() == MobEffectCategory.HARMFUL) {
            return true;
         } else if (effect != MobEffects.MOVEMENT_SLOWDOWN && effect != MobEffects.DIG_SLOWDOWN && effect != MobEffects.HARM && effect != MobEffects.CONFUSION && effect != MobEffects.BLINDNESS && effect != MobEffects.HUNGER && effect != MobEffects.WEAKNESS && effect != MobEffects.POISON && effect != MobEffects.WITHER && effect != MobEffects.LEVITATION && effect != MobEffects.DARKNESS && effect != MobEffects.UNLUCK && effect != MobEffects.BAD_OMEN) {
            ResourceLocation effectId = ForgeRegistries.MOB_EFFECTS.getKey(effect);
            if (effectId != null && "ember_and_icicle".equals(effectId.getNamespace())) {
               String path = effectId.getPath();
               if ("eternal_flame".equals(path)) {
                  return false;
               }

               if (effect.getCategory() != MobEffectCategory.BENEFICIAL || path.contains("cryo") || path.contains("slow") || path.contains("stun") || path.contains("freeze") || path.contains("frost") || path.contains("chill") || path.contains("blind") || path.contains("weak") || path.contains("poison") || path.contains("wither") || path.contains("curse") || path.contains("bleed") || path.contains("debuff") || path.contains("harm") || path.contains("paraly") || path.contains("silence") || path.contains("root") || path.contains("snare")) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private void purgeBlockedStatusEffects() {
      if (!this.level().isClientSide()) {
         if (!this.getActiveEffectsMap().isEmpty()) {
            List<MobEffect> toRemove = null;

            for(MobEffect activeEffect : this.getActiveEffectsMap().keySet()) {
               if (this.isBlockedStatusEffect(activeEffect)) {
                  if (toRemove == null) {
                     toRemove = new ArrayList();
                  }

                  toRemove.add(activeEffect);
               }
            }

            if (toRemove != null) {
               for(MobEffect blocked : toRemove) {
                  this.removeEffect(blocked);
               }
            }
         }

         CompoundTag persistent = this.getPersistentData();
         if (persistent.contains("CryoTagDuration") || persistent.contains("CryoTagAmplifier")) {
            persistent.remove("CryoTagDuration");
            persistent.remove("CryoTagAmplifier");
         }

         AttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
         if (armorAttr != null && armorAttr.getModifier(CRYO_ARMOR_MODIFIER_UUID) != null) {
            armorAttr.removeModifier(CRYO_ARMOR_MODIFIER_UUID);
         }

         if (this.getTicksFrozen() > 0) {
            this.setTicksFrozen(0);
         }

      }
   }

   private boolean isInstantDamageEffectSource(DamageSource source) {
      if (source == null) {
         return false;
      } else {
         Entity direct = source.getDirectEntity();
         if (direct instanceof ThrownPotion) {
            ThrownPotion thrownPotion = (ThrownPotion)direct;

            for(MobEffectInstance inst : PotionUtils.getMobEffects(thrownPotion.getItem())) {
               if (inst != null && inst.getEffect() == MobEffects.HARM) {
                  return true;
               }
            }
         }

         if (!(direct instanceof AreaEffectCloud) || !source.is(DamageTypes.INDIRECT_MAGIC) && !source.is(DamageTypes.MAGIC)) {
            return !source.is(DamageTypes.MAGIC) && !source.is(DamageTypes.INDIRECT_MAGIC) ? false : StackWalker.getInstance().walk((frames) -> frames.limit(12L).anyMatch((frame) -> {
                  String cls = frame.getClassName();
                  String method = frame.getMethodName();
                  return "applyInstantenousEffect".equals(method) || "applyInstantenousEffect".equals(method) || cls.contains("MobEffect") && ("applyEffectTick".equals(method) || "applyEffectTick".equals(method));
               }));
         } else {
            return true;
         }
      }
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      if (effectInstance == null) {
         return false;
      } else {
         MobEffect effect = effectInstance.getEffect();
         if (effect == EiMobEffects.ETERNAL_FLAME.get()) {
            return true;
         } else {
            return this.isBlockedStatusEffect(effect) ? false : super.canBeAffected(effectInstance);
         }
      }
   }

   public boolean addEffect(MobEffectInstance effectInstance, @Nullable Entity source) {
      return effectInstance != null && !this.isBlockedStatusEffect(effectInstance.getEffect()) ? super.addEffect(effectInstance, source) : false;
   }

   public void forceAddEffect(MobEffectInstance effectInstance, @Nullable Entity source) {
      if (effectInstance != null && !this.isBlockedStatusEffect(effectInstance.getEffect())) {
         super.forceAddEffect(effectInstance, source);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud) && !this.isInstantDamageEffectSource(source) && !source.is(DamageTypes.FALL) && !source.is(DamageTypes.CACTUS) && !source.is(DamageTypes.DROWN)) {
         if (source.getEntity() != this && source.getDirectEntity() != this && !(source.getEntity() instanceof ISMissileProjectileEntity) && !(source.getEntity() instanceof ISSpikeBombProjectileEntity) && !(source.getEntity() instanceof ISIceSpikeEntity) && !CryosCombatScope.isCryosFriendlyDamageSource(this, source)) {
            if (this.isDeadOrDying()) {
               return false;
            } else {
               ServerPlayer attackingPlayer = !this.level().isClientSide() ? CryosCombatScope.resolveAttackingServerPlayer(source) : null;
               float currentShield = this.entityData.get(DATA_SHIELD);
               if (this.isPerformingAction) {
                  if (this.actionTick <= 20) {
                     if (attackingPlayer != null) {
                        Level var15 = this.level();
                        if (var15 instanceof ServerLevel) {
                           ServerLevel sLevel = (ServerLevel)var15;
                           CryosCombatScope.onPlayerAttackedBoss(sLevel, this, attackingPlayer, amount, currentShield > 0.0F);
                        }
                     }

                     return false;
                  }

                  if (this.currentAction.startsWith("spin_") || this.currentAction.startsWith("jump_stomp_") || this.currentAction.startsWith("ray_") || this.currentAction.startsWith("ultimate")) {
                     if (attackingPlayer != null) {
                        Level var14 = this.level();
                        if (var14 instanceof ServerLevel) {
                           ServerLevel sLevel = (ServerLevel)var14;
                           CryosCombatScope.onPlayerAttackedBoss(sLevel, this, attackingPlayer, amount, currentShield > 0.0F);
                        }
                     }

                     return false;
                  }
               }

               if (attackingPlayer != null) {
                  Level shieldDamage = this.level();
                  if (shieldDamage instanceof ServerLevel) {
                     ServerLevel sLevel = (ServerLevel)shieldDamage;
                     CryosCombatScope.onPlayerAttackedBoss(sLevel, this, attackingPlayer, amount, currentShield > 0.0F);
                  }
               }

               if (this.getHealth() < this.getMaxHealth() * 0.5F && source.getDirectEntity() instanceof Projectile) {
                  amount *= 0.75F;
                  Level var13 = this.level();
                  if (var13 instanceof ServerLevel) {
                     ServerLevel sLevel = (ServerLevel)var13;
                     sLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ(), 10, 0.5D, 0.5D, 0.5D, 0.1D);
                  }
               }

               if (currentShield > 0.0F) {
                  boolean isFireDamage = source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE) || "eternal_flame_damage".equals(source.getMsgId());
                  if (isFireDamage) {
                     float var10000 = amount * 2.0F;
                  }

                  if (amount <= currentShield) {
                     this.entityData.set(DATA_SHIELD, currentShield - amount);
                     this.playModSound("isshieldhit", 2.0F, 1.0F);
                     return false;
                  }

                  float remainingShieldDamage = amount - currentShield;
                  this.entityData.set(DATA_SHIELD, 0.0F);
                  this.playModSound("isshieldhit", 2.0F, 1.0F);
                  this.playSound(SoundEvents.GLASS_BREAK, 3.0F, 0.5F);
                  this.spawnCryoAt(this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ(), 30, 1.0D, 1.0D, 1.0D, 0.2D);
                  amount = remainingShieldDamage;
               }

               float finalDamage = BossCombatUtils.applyDamageCap(this, amount, BossCombatUtils.BossTier.EASY);
               return super.hurt(source, finalDamage);
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void evaluateSmartTarget() {
      List<Player> players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D));
      if (!players.isEmpty()) {
         Level _pm7 = this.level();
         ServerLevel var10000;
         if (_pm7 instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)_pm7;
            var10000 = sl;
         } else {
            var10000 = null;
         }

         ServerLevel sLevel = var10000;
         Player bestTarget = null;
         double bestScore = Double.MAX_VALUE;

         for(Player p : players) {
            if (!p.isCreative() && !p.isSpectator() && p.isAlive() && (sLevel == null || CryosCombatScope.isPlayerEligibleForBossTargetSelection(sLevel, this, p))) {
               double dist = this.distanceToSqr(p);
               double hp = (double)p.getHealth();
               double score = dist + hp * 10.0D;
               if (score < bestScore) {
                  bestScore = score;
                  bestTarget = p;
               }
            }
         }

         if (bestTarget != null && this.getTarget() != bestTarget) {
            this.setTarget(bestTarget);
         }

      }
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         Level _pm8 = this.level();
         if (_pm8 instanceof ServerLevel) {
            ServerLevel sLevelTick = (ServerLevel)_pm8;
            CryosCombatScope.onBossServerTick(sLevelTick, this);
         }

         if (this.tickCount % 3 == 0) {
            AABB crushBox = this.getBoundingBox().inflate(0.5D);

            for(ISHighspikeatkEntity spike : this.level().getEntitiesOfClass(ISHighspikeatkEntity.class, crushBox)) {
               Level _pm9 = this.level();
               if (_pm9 instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)_pm9;
                  SimpleParticleType cryo = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_cryo_particle"));
                  if (cryo != null) {
                     sLevel.sendParticles(cryo, spike.getX(), spike.getY() + 0.5D, spike.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.1D);
                  }

                  sLevel.playSound((Player)null, spike.getX(), spike.getY(), spike.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.8F, 1.5F);
               }

               spike.discard();
            }
         }

         this.purgeBlockedStatusEffects();
         int currentShake = this.entityData.get(SCREEN_SHAKE);
         if (currentShake > 0) {
            this.entityData.set(SCREEN_SHAKE, currentShake - 1);
         }

         if (!this.isPerformingAction) {
            --this.idleAudioTimer;
            if (this.idleAudioTimer <= 0) {
               this.playModSound("isidle", 1.5F, 1.0F);
               this.idleAudioTimer = 100 + (int)(Math.random() * 100.0D);
            }
         } else {
            this.idleAudioTimer = 100;
         }

         if (this.tickCount % 5 == 0 && this.isAlive()) {
            this.spawnPistonParticles(1, 0, 0.02D);
         }

         if (this.tickCount % 15 == 0 && this.isAlive()) {
            this.spawnPistonParticles(0, 1, 0.01D);
         }

         boolean isWalking = !this.getNavigation().isDone() || this.getDeltaMovement().horizontalDistanceSqr() > 0.001D;
         if (!this.isPerformingAction && isWalking) {
            if (this.stepTimer == 0 || this.stepTimer == 30) {
               this.entityData.set(SCREEN_SHAKE, 6);
               this.playModSound("isfootstepssfx", 3.0F, 1.0F);
               this.playSound(SoundEvents.IRON_GOLEM_STEP, 2.0F, 0.5F);
            }

            ++this.stepTimer;
            if (this.stepTimer >= 60) {
               this.stepTimer = 0;
            }
         } else {
            this.stepTimer = 0;
         }

         if (this.tickCount % 250 == 0) {
            this.maxPlayersSeen = BossCombatUtils.updateBossHealthScaling(this, 300.0D, this.maxPlayersSeen, 0.4D);
         }

         BossCombatUtils.handlePassiveHealing(this, this.tickCount, 40, 1.0F);
         if (this.tickCount % 100 == 0 && !this.currentAction.equals("ray_loop")) {
            for(ISIceBeamATKEntity beam : this.level().getEntitiesOfClass(ISIceBeamATKEntity.class, this.getBoundingBox().inflate(128.0D))) {
               beam.discard();
            }
         }

         ++this.smartTargetTimer;
         if (this.smartTargetTimer >= 135 && !this.isPerformingAction) {
            this.evaluateSmartTarget();
            this.smartTargetTimer = 0;
         }

         if (this.getTarget() != null && this.getTarget().isAlive()) {
            this.noTargetTimer = 0;
            ++this.passiveUltiTimer;
            int playersNearby = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0D)).size();
            float currentShield = this.entityData.get(DATA_SHIELD);
            int playerReduction = playersNearby > 1 ? (playersNearby - 1) * 4 : 0;
            int shieldReduction = Math.round(15.0F * (currentShield / 80.0F));
            int calculatedTicks = 30 - playerReduction - shieldReduction;
            int ticksNeeded = Math.max(15, calculatedTicks);
            if (this.passiveUltiTimer >= ticksNeeded) {
               this.addUltimateCharge(1);
               this.passiveUltiTimer = 0;
            }
         } else {
            ++this.noTargetTimer;
            if (this.noTargetTimer >= 400) {
               label215: {
                  Level var20 = this.level();
                  if (var20 instanceof ServerLevel) {
                     ServerLevel sLevelReset = (ServerLevel)var20;
                     if (!CryosCombatScope.canOfficialBossResetNow(sLevelReset, this)) {
                        this.evaluateSmartTarget();
                        this.noTargetTimer = 300;
                        break label215;
                     }
                  }

                  if (this.getHealth() < this.getMaxHealth()) {
                     this.setHealth(this.getMaxHealth());
                  }

                  this.noTargetTimer = 0;
                  Level var24 = this.level();
                  if (var24 instanceof ServerLevel) {
                     ServerLevel sLevelReset = (ServerLevel)var24;
                     CryosCombatScope.onOfficialBossReset(sLevelReset, this);
                  }
               }
            }
         }

         this.musicTimer = BossCombatUtils.handleBossMusic(this, this.musicTimer, 2320, "ismusicbossfight", this.noTargetTimer);
         if (this.isWaveActive) {
            ++this.waveRadius;
            if (this.waveRadius >= 10.0F) {
               this.isWaveActive = false;
            } else {
               this.processShockwave();
            }
         }

         if (this.isDeadOrDying()) {
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.isPerformingAction = false;
            this.setAnimation("death");
            this.animationprocedure = "death";
            this.clearBeamEntities();
            return;
         }

         if (this.globalCooldown > 0) {
            --this.globalCooldown;
         }

         if (this.isPerformingAction) {
            ++this.actionTick;
            this.handleActionFrame();
            boolean shouldLockYaw = false;
            if (this.currentAction.equals("ray_loop")) {
               shouldLockYaw = true;
            }

            if (this.currentAction.equals("ray_start") && this.actionTick >= 45) {
               shouldLockYaw = true;
            }

            if (this.currentAction.equals("hammer") && this.actionTick >= 15) {
               shouldLockYaw = true;
            }

            if (shouldLockYaw) {
               this.setYRot(this.lockedYaw);
               this.yRotO = this.lockedYaw;
               this.yBodyRot = this.lockedYaw;
               this.yBodyRotO = this.lockedYaw;
               this.yHeadRot = this.lockedYaw;
               this.yHeadRotO = this.lockedYaw;
            }
         } else {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && this.globalCooldown <= 0) {
               this.decideNextAttack(target);
            }
         }
      } else {
         String syncAnim = this.getSyncedAnimation();
         if (!syncAnim.equals("undefined") && !syncAnim.equals("empty")) {
            this.animationprocedure = syncAnim;
         } else if (syncAnim.equals("empty")) {
            this.animationprocedure = "empty";
         }

         if (syncAnim.equals("cast_ice_ray_loop") || syncAnim.equals("cast_ice_ray_start") || syncAnim.equals("melee_hammer_down")) {
            this.yHeadRot = this.yBodyRot;
            this.yHeadRotO = this.yBodyRotO;
         }
      }

   }

   private void decideNextAttack(LivingEntity target) {
      double distance = (double)this.distanceTo(target);
      int ultiCharge = this.entityData.get(DATA_ULTIMATE_CHARGE);
      if (ultiCharge >= 100) {
         this.startAction("ultimate", "cast_ultimate");
         this.entityData.set(DATA_ULTIMATE_CHARGE, 0);
      } else {
         List<String> pool = new ArrayList();
         if (distance <= 6.0D) {
            pool.add("melee_right");
            pool.add("melee_left");
            pool.add("stomp");
            pool.add("hammer");
            pool.add("combo");
         } else if (distance > 6.0D && distance <= 15.0D) {
            pool.add("spin_start");
            pool.add("jump_stomp_start");
            pool.add("jump_stomp_start");
            pool.add("jump_stomp_start");
            pool.add("cast_spikes");
            pool.add("cast_spikes");
         } else {
            pool.add("ray_start");
            pool.add("jump_stomp_start");
            pool.add("jump_stomp_start");
            pool.add("jump_stomp_start");
            pool.add("cast_missiles");
            pool.add("cast_missiles");
         }

         pool.removeIf((action) -> action.equals(this.lastAttackChoice));
         if (pool.isEmpty()) {
            pool.add("jump_stomp_start");
         }

         String nextAction = (String)pool.get((int)(Math.random() * (double)pool.size()));
         this.lastAttackChoice = nextAction;
         String anim = "empty";
         switch (nextAction) {
            case "melee_right":
               anim = "melee_right_swing";
               break;
            case "melee_left":
               anim = "melee_left_swing";
               break;
            case "stomp":
               anim = "melee_stomp";
               break;
            case "hammer":
               anim = "melee_hammer_down";
               break;
            case "combo":
               anim = "melee_combo";
               break;
            case "spin_start":
               anim = "melee_double_spin_start";
               break;
            case "jump_stomp_start":
               anim = "Jump_Stomp_Start";
               break;
            case "cast_spikes":
               anim = "cast_spikes_rain";
               break;
            case "ray_start":
               anim = "cast_ice_ray_start";
               break;
            case "cast_missiles":
               anim = "cast_spikes_rain";
         }

         this.startAction(nextAction, anim);
      }
   }

   private void startAction(String actionName, String animationName) {
      this.isPerformingAction = true;
      this.currentAction = actionName;
      this.lastAction = actionName;
      this.actionTick = 0;
      this.prevAnim = "empty";
      this.setAnimation(animationName);
      this.animationprocedure = animationName;
      this.entityData.set(ANIM_SEQ, this.entityData.get(ANIM_SEQ) + 1);
   }

   private void forceLookAtTarget(Vec3 pos) {
      if (pos != null) {
         this.getLookControl().setLookAt(pos.x, pos.y + 1.0D, pos.z, 30.0F, 30.0F);
      }

   }

   private void handleActionFrame() {
      LivingEntity target = this.getTarget();
      Level world = this.level();
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      switch (this.currentAction) {
         case "melee_right":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
            }

            if (this.actionTick == 10) {
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick < 20 && target != null) {
               this.forceLookAtTarget(target.position());
            }

            if (this.actionTick == 25) {
               this.playLightImpact();
               this.applyMeleeDamage(30.0F, 0.0F, 4.8D, 0.4D, false);
            }

            if (this.actionTick >= 60) {
               this.resetAction(10);
            }
            break;
         case "melee_left":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
            }

            if (this.actionTick == 15) {
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick < 25 && target != null) {
               this.forceLookAtTarget(target.position());
            }

            if (this.actionTick == 30) {
               this.playLightImpact();
               this.applyMeleeDamage(30.0F, 5.0F, 4.8D, 0.4D, true);
            }

            if (this.actionTick >= 60) {
               this.resetAction(10);
            }
            break;
         case "stomp":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
            }

            if (this.actionTick == 20) {
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick < 30 && target != null) {
               this.forceLookAtTarget(target.position());
            }

            if (this.actionTick == 35) {
               this.playModSound("isstomp", 3.0F, 1.0F);
               this.entityData.set(SCREEN_SHAKE, 15);
               this.applyMeleeDamage(30.0F, 5.0F, 1.6D, 1.8D, false);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;

                  for(int i = 0; i < 30; ++i) {
                     double angulo = (Math.PI * 2D) * (double)i / 30.0D;
                     double px = x + 4.0D * Math.cos(angulo);
                     double pz = z + 4.0D * Math.sin(angulo);
                     this.spawnCryoAt(px, y + 0.1D, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                     sLevel.sendParticles(ParticleTypes.CLOUD, px, y + 0.5D, pz, 1, 0.0D, 0.0D, 0.0D, 0.05D);
                  }
               }

               AABB waveBox = this.getBoundingBox().inflate(6.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, waveBox, this::isValidTarget)) {
                  this.breakPlayerShield(e);
                  Vec3 preWaveVel = e.getDeltaMovement();
                  if (e.hurt(this.damageSources().mobAttack(this), 10.0F)) {
                     e.setDeltaMovement(preWaveVel);
                     e.hurtMarked = true;
                  }

                  Vec3 push = e.position().subtract(this.position()).normalize();
                  double currentY = preWaveVel.y;
                  double finalLift = currentY > 1.0D ? currentY : 1.2D;
                  double horizStrength = Math.hypot(push.x, push.z) * 2.4D;
                  EmberCCManager.applyDirectionalPush(this, e, push.x, push.z, horizStrength, finalLift, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
               }
            }

            if (this.actionTick >= 60) {
               this.resetAction(15);
            }
            break;
         case "hammer":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
               this.lockedTarget = target;
            }

            if (this.actionTick == 10) {
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick < 15) {
               if (this.lockedTarget != null && this.lockedTarget.isAlive()) {
                  this.forceLookAtTarget(this.lockedTarget.position());
                  double dX = this.lockedTarget.getX() - this.getX();
                  double dZ = this.lockedTarget.getZ() - this.getZ();
                  this.lockedYaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
               } else {
                  this.lockedYaw = this.getYRot();
               }
            }

            if (this.actionTick == 25) {
               this.playHeavyImpact();
               this.entityData.set(SCREEN_SHAKE, 20);
               this.applyMeleeDamage(30.0F, 10.0F, 6.4D, 1.0D, true);
            }

            if (this.actionTick >= 25 && this.actionTick <= 45 && (this.actionTick - 25) % 5 == 0) {
               int r = 2 + (this.actionTick - 25) / 5;
               if (world instanceof ServerLevel) {
                  float yaw = this.lockedYaw * ((float)Math.PI / 180F);
                  Vec3 forward = (new Vec3(-Math.sin((double)yaw), 0.0D, Math.cos((double)yaw))).normalize();
                  int count = r * 2 - 1;
                  double angleSpread = 1.2566370614359172D;
                  double startAngle = -angleSpread / 2.0D;
                  double step = angleSpread / (double)(count - 1);

                  for(int i = 0; i < count; ++i) {
                     double currentAngle = startAngle + (double)i * step;
                     double rotatedX = forward.x * Math.cos(currentAngle) - forward.z * Math.sin(currentAngle);
                     double rotatedZ = forward.x * Math.sin(currentAngle) + forward.z * Math.cos(currentAngle);
                     double px = x + rotatedX * (double)r * 1.25D;
                     double pz = z + rotatedZ * (double)r * 1.25D;
                     ISHighspikeatkEntity spike = new ISHighspikeatkEntity((EntityType)EiEntities.IS_HIGHSPIKEATK.get(), world);
                     spike.setPos(px, y, pz);
                     world.addFreshEntity(spike);
                  }
               }
            }

            if (this.actionTick >= 70) {
               this.resetAction(20);
            }
            break;
         case "combo":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
            }

            if (this.actionTick < 70 && target != null) {
               this.forceLookAtTarget(target.position());
            }

            if (this.actionTick == 10) {
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick == 25) {
               this.playLightImpact();
               this.applyMeleeDamage(25.0F, 0.0F, 0.8D, 0.3D, false);
            }

            if (this.actionTick == 30) {
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick == 45) {
               this.playLightImpact();
               this.applyMeleeDamage(30.0F, 0.0F, 0.8D, 1.2D, true);
            }

            if (this.actionTick == 65) {
               this.playModSound("iswoosh", 2.0F, 1.0F);
            }

            if (this.actionTick == 80) {
               this.playHeavyImpact();
               this.entityData.set(SCREEN_SHAKE, 25);
               this.applyMeleeDamage(30.0F, 0.0F, 8.0D, 0.6D, false);
            }

            if (this.actionTick >= 120) {
               this.resetAction(30);
            }
            break;
         case "spin_start":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
               this.playModSound("iswoosh", 1.5F, 1.0F);
            }

            if (this.actionTick >= 25) {
               this.startAction("spin_loop", "melee_double_spin");
            }
            break;
         case "spin_loop":
            if (target != null && target.isAlive()) {
               this.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.5D);
               if (this.actionTick % 60 == 0 || this.actionTick % 60 == 30) {
                  this.entityData.set(SCREEN_SHAKE, 6);
                  this.playModSound("isfootstepssfx", 3.0F, 1.0F);
                  this.playSound(SoundEvents.IRON_GOLEM_STEP, 2.0F, 0.5F);
               }

               if (this.actionTick % 20 == 0) {
                  this.playModSound("iswoosh", 1.5F, 1.0F);
               }

               if (this.actionTick % 2 == 0) {
                  this.spawnPistonParticles(3, 1, 0.1D);
               }

               if (this.actionTick % 10 == 0) {
                  AABB hitboxSpin = this.getBoundingBox().inflate(4.0D);

                  for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, hitboxSpin, this::isValidTarget)) {
                     this.breakPlayerShield(e);
                     boolean hasCryo = this.hasCryoTarget(e);
                     Vec3 preSpinVel = e.getDeltaMovement();
                     if (e.hurt(this.damageSources().mobAttack(this), 20.0F)) {
                        e.setDeltaMovement(preSpinVel);
                        e.hurtMarked = true;
                        this.playLightImpact();
                        this.spawnCryoAt(e.getX(), e.getY() + (double)(e.getBbHeight() / 2.0F), e.getZ(), 5, 0.3D, 0.3D, 0.3D, 0.1D);
                        if (hasCryo) {
                           this.gainShield(20.0F);
                        }
                     }

                     Vec3 pushDir = e.position().subtract(this.position()).normalize();
                     double horizStrength = Math.hypot(pushDir.x, pushDir.z) * 0.8D;
                     EmberCCManager.applyDirectionalPush(this, e, pushDir.x, pushDir.z, horizStrength, 0.2D, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
                  }
               }

               AABB deflectBox = this.getBoundingBox().inflate(4.0D);

               for(Projectile proj : this.level().getEntitiesOfClass(Projectile.class, deflectBox)) {
                  if (proj.getOwner() != this && proj.getDeltaMovement().lengthSqr() > 0.5D && !proj.onGround()) {
                     Vec3 projMotion = proj.getDeltaMovement();
                     proj.setDeltaMovement(projMotion.scale(-1.5D));
                     proj.hasImpulse = true;
                     if (world instanceof ServerLevel) {
                        ServerLevel sl = (ServerLevel)world;
                        sl.sendParticles(ParticleTypes.ENCHANTED_HIT, proj.getX(), proj.getY(), proj.getZ(), 5, 0.2D, 0.2D, 0.2D, 0.1D);
                     }
                  }
               }

               if (this.actionTick >= 120) {
                  this.startAction("spin_end", "melee_double_spin_end");
               }
            } else {
               this.resetAction(10);
            }
            break;
         case "spin_end":
            if (this.actionTick >= 13) {
               this.resetAction(20);
            }
            break;
         case "cast_spikes":
         case "cast_missiles":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
            }

            if (this.actionTick < 30 && target != null) {
               this.forceLookAtTarget(target.position());
            }

            if (this.actionTick == 35 && target != null && world instanceof ServerLevel sLevel) {
               if (this.currentAction.equals("cast_spikes")) {
                  this.playModSound("iswoosh", 2.0F, 1.0F);
                  double spawnY = y + (double)this.getBbHeight() + 1.0D;
                  ISSpikeBombProjectileEntity bomb = new ISSpikeBombProjectileEntity((EntityType)EiEntities.IS_SPIKE_BOMB_PROJECTILE.get(), world);
                  bomb.setPos(x, spawnY, z);
                  bomb.owner = this;
                  Vec3 dir = target.position().add(0.0D, (double)(target.getBbHeight() / 2.0F), 0.0D).subtract(bomb.position()).normalize();
                  bomb.setDeltaMovement(dir.x * 1.2D, 0.8D, dir.z * 1.2D);
                  world.addFreshEntity(bomb);
               } else {
                  this.playModSound("ismissileshot", 2.0F, 1.0F);
                  double missileSpawnY = y + (double)this.getBbHeight() - 0.2D;
                  Vec3 look = this.getLookAngle();
                  Vec3 rightVec = (new Vec3(-look.z, 0.0D, look.x)).normalize();

                  for(int i = -2; i <= 2; ++i) {
                     ISMissileProjectileEntity missile = new ISMissileProjectileEntity((EntityType)EiEntities.IS_MISSILE_PROJECTILE.get(), world);
                     missile.setPos(x + rightVec.x * (double)i * 1.0D, missileSpawnY, z + rightVec.z * (double)i * 1.0D);
                     missile.owner = this;
                     Vec3 initialDir = look.add(0.0D, 1.2D, 0.0D).add(rightVec.scale((double)i * 0.4D)).normalize();
                     missile.setDeltaMovement(initialDir.scale(1.2D));
                     world.addFreshEntity(missile);
                  }
               }
            }

            if (this.actionTick >= 70) {
               this.resetAction(60);
            }
            break;
         case "jump_stomp_start":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playRandomActionSound();
            }

            if (this.actionTick < 20 && target != null) {
               this.forceLookAtTarget(target.position());
            }

            if (this.actionTick == 25 && target != null) {
               this.playModSound("iswoosh", 2.5F, 1.0F);
               this.spawnPistonParticles(20, 10, 0.2D);
               Vec3 dir = target.position().subtract(this.position()).normalize();
               double dist = (double)this.distanceTo(target);
               double jumpForce = 1.4D;
               if (dist > 12.0D) {
                  jumpForce = 2.6D;
               } else if (dist > 8.0D) {
                  jumpForce = 2.0D;
               }

               this.setDeltaMovement(dir.x * jumpForce, 1.6D, dir.z * jumpForce);
            }

            if (this.actionTick >= 30) {
               this.startAction("jump_stomp_loop", "Jump_Stomp_AirLoop");
            }
            break;
         case "jump_stomp_loop":
            if (this.onGround() && this.actionTick > 5) {
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               this.startAction("jump_stomp_end", "Jump_Stomp_end");
            }
            break;
         case "jump_stomp_end":
            if (this.actionTick == 5) {
               this.playModSound("isfallstomp", 3.0F, 1.0F);
               this.entityData.set(SCREEN_SHAKE, 30);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  SimpleParticleType iceExplosion = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_iceexplomparticlebig"));
                  if (iceExplosion != null) {
                     sLevel.sendParticles(iceExplosion, x, y + 0.1D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  }
               }

               this.spawnPistonParticles(30, 20, 0.3D);
               AABB box = this.getBoundingBox().inflate(5.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, box, this::isValidTarget)) {
                  this.breakPlayerShield(e);
                  boolean hasCryo = this.hasCryoTarget(e);
                  Vec3 preStompVel = e.getDeltaMovement();
                  if (e.hurt(this.damageSources().mobAttack(this), 40.0F)) {
                     e.setDeltaMovement(preStompVel);
                     e.hurtMarked = true;
                     this.spawnCryoAt(e.getX(), e.getY() + (double)(e.getBbHeight() / 2.0F), e.getZ(), 15, 0.5D, 0.5D, 0.5D, 0.2D);
                     if (hasCryo) {
                        this.gainShield(40.0F);
                     }

                     Vec3 pushDir = e.position().subtract(this.position()).normalize();
                     double horizStrength = Math.hypot(pushDir.x, pushDir.z) * 2.5D;
                     EmberCCManager.applyDirectionalPush(this, e, pushDir.x, pushDir.z, horizStrength, 1.2D, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
                  }
               }

               this.isWaveActive = true;
               this.waveRadius = 0.0F;
            }

            if (this.entityData.get(DATA_SHIELD) > 0.0F && this.actionTick >= 5 && this.actionTick <= 25 && (this.actionTick - 5) % 5 == 0) {
               int r = 2 + (this.actionTick - 5) / 5;
               if (world instanceof ServerLevel) {
                  int numSpikes = r * 6;

                  for(int i = 0; i < numSpikes; ++i) {
                     double angle = (Math.PI * 2D) * (double)i / (double)numSpikes;
                     double px = x + (double)r * 1.25D * Math.cos(angle);
                     double pz = z + (double)r * 1.25D * Math.sin(angle);
                     ISHighspikeatkEntity spike = new ISHighspikeatkEntity((EntityType)EiEntities.IS_HIGHSPIKEATK.get(), world);
                     spike.setPos(px, y, pz);
                     world.addFreshEntity(spike);
                  }

                  float yaw = this.getYRot() * ((float)Math.PI / 180F);
                  Vec3 forward = (new Vec3(-Math.sin((double)yaw), 0.0D, Math.cos((double)yaw))).normalize();
                  int count = r * 2 - 1;
                  double angleSpread = 1.2566370614359172D;
                  double startAngle = -angleSpread / 2.0D;
                  double step = angleSpread / (double)(count - 1);

                  for(int i = 0; i < count; ++i) {
                     double currentAngle = startAngle + (double)i * step;
                     double rotatedX = forward.x * Math.cos(currentAngle) - forward.z * Math.sin(currentAngle);
                     double rotatedZ = forward.x * Math.sin(currentAngle) + forward.z * Math.cos(currentAngle);
                     double px = x + rotatedX * (double)r * 1.25D;
                     double pz = z + rotatedZ * (double)r * 1.25D;
                     ISHighspikeatkEntity spike = new ISHighspikeatkEntity((EntityType)EiEntities.IS_HIGHSPIKEATK.get(), world);
                     spike.setPos(px, y, pz);
                     world.addFreshEntity(spike);
                  }
               }
            }

            if (this.actionTick >= 40) {
               this.resetAction(20);
            }
            break;
         case "ray_start":
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playModSound("iscast", 3.0F, 1.0F);
               this.lockedTarget = target;
            }

            if (this.actionTick < 40) {
               this.spawnSuctionParticles(15, 6.0D);
            }

            if (this.actionTick < 45) {
               if (this.lockedTarget != null && this.lockedTarget.isAlive()) {
                  this.lockedTargetPos = this.lockedTarget.position().add(0.0D, (double)(this.lockedTarget.getBbHeight() / 2.0F), 0.0D);
                  this.forceLookAtTarget(this.lockedTarget.position());
               } else {
                  this.lockedTargetPos = this.position().add(this.getLookAngle().scale(10.0D));
               }

               double dX = this.lockedTargetPos.x - this.getX();
               double dZ = this.lockedTargetPos.z - this.getZ();
               this.lockedYaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
            }

            if (this.actionTick >= 45) {
               this.setYRot(this.lockedYaw);
               this.yRotO = this.lockedYaw;
               this.yBodyRot = this.lockedYaw;
               this.yHeadRot = this.lockedYaw;
            }

            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            if (this.actionTick >= 50) {
               this.startAction("ray_loop", "cast_ice_ray_loop");
               int rng = (int)(Math.random() * 100.0D);
               if (rng < 20) {
                  this.rayExtraAttack = 1;
               } else if (rng < 40) {
                  this.rayExtraAttack = 2;
               } else {
                  this.rayExtraAttack = 0;
               }
            }
            break;
         case "ray_loop":
            if (target != null && target.isAlive()) {
               this.setYRot(this.lockedYaw);
               this.yRotO = this.lockedYaw;
               this.yBodyRot = this.lockedYaw;
               this.yHeadRot = this.lockedYaw;
               this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
               if (this.actionTick % 20 == 0) {
                  this.playModSound("isbeam", 4.0F, 1.0F);
                  this.playSound(SoundEvents.PLAYER_HURT_FREEZE, 3.0F, 0.6F);
                  this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 2.0F, 0.5F);
                  if (this.rayExtraAttack != 1) {
                     if (this.rayExtraAttack == 2) {
                        ISSpikeBombProjectileEntity bomb = new ISSpikeBombProjectileEntity((EntityType)EiEntities.IS_SPIKE_BOMB_PROJECTILE.get(), world);
                        bomb.setPos(x, y + (double)this.getBbHeight() + 1.0D, z);
                        bomb.owner = this;
                        if (this.lockedTargetPos != null) {
                           Vec3 dir = this.lockedTargetPos.subtract(bomb.position()).normalize();
                           bomb.setDeltaMovement(dir.x * 1.2D, 0.8D, dir.z * 1.2D);
                        } else {
                           bomb.setDeltaMovement(this.getLookAngle().x, 0.8D, this.getLookAngle().z);
                        }

                        world.addFreshEntity(bomb);
                        this.rayExtraAttack = 0;
                     }
                  } else {
                     Vec3 rightVec = (new Vec3(-this.getLookAngle().z, 0.0D, this.getLookAngle().x)).normalize();

                     for(int i = -1; i <= 1; i += 2) {
                        ISMissileProjectileEntity missile = new ISMissileProjectileEntity((EntityType)EiEntities.IS_MISSILE_PROJECTILE.get(), world);
                        missile.setPos(x + rightVec.x * (double)i * 2.0D, y + (double)this.getBbHeight(), z + rightVec.z * (double)i * 2.0D);
                        missile.owner = this;
                        missile.setDeltaMovement(this.getLookAngle().scale(1.5D));
                        world.addFreshEntity(missile);
                     }

                     this.rayExtraAttack = 0;
                  }
               }

               this.executeIceBeam(world, x, y, z);
               if (this.actionTick >= 120) {
                  this.clearBeamEntities();
                  this.startAction("ray_end", "cast_ice_ray_end");
               }
            } else {
               this.resetAction(10);
            }
            break;
         case "ray_end":
            if (this.actionTick >= 20) {
               this.resetAction(60);
            }
            break;
         case "ultimate":
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            if (this.actionTick == 1) {
               this.spawnAgroParticle();
               this.playModSound("iscastulti", 3.0F, 1.0F);
            }

            if (this.actionTick >= 1 && this.actionTick < 160 && this.actionTick % 10 == 1) {
               int remainingTicks = 160 - this.actionTick;
               AABB arenaBox = this.getBoundingBox().inflate(64.0D);

               for(Player p : world.getEntitiesOfClass(Player.class, arenaBox)) {
                  if (p.isAlive() && !p.isSpectator() && !p.isCreative()) {
                     p.addEffect(new MobEffectInstance(BlizzardBlindnessPotionEffectMobEffect.INSTANCE, remainingTicks, 2, false, false, false));
                  }
               }
            }

            if (this.actionTick < 50) {
               double progressRadius = 15.0D * ((double)this.actionTick / 50.0D);
               this.spawnTelegraphCircle(progressRadius);
               this.spawnSuctionParticles(30, 12.0D);
               AABB pullArea = this.getBoundingBox().inflate(27.0D);
               double pullStrength = 0.02D + 0.18D * ((double)this.actionTick / 50.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, pullArea, this::isValidTarget)) {
                  Vec3 pullDir = this.position().subtract(e.position()).normalize();
                  double horizPull = Math.hypot(pullDir.x, pullDir.z) * pullStrength;
                  EmberCCManager.applyDirectionalPush(this, e, pullDir.x, pullDir.z, horizPull, 0.0D, EmberCCManager.VelocityMode.ADD, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
               }
            }

            if (this.actionTick == 50) {
               this.playModSound("isblizzardulti", 3.0F, 1.0F);
               this.entityData.set(SCREEN_SHAKE, 40);
            }

            if (this.actionTick >= 50 && this.actionTick < 160) {
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  SimpleParticleType cryo = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_cryo_particle"));
                  if (cryo != null) {
                     for(int i = 0; i < 8; ++i) {
                        double angleExt = (double)this.actionTick * 0.3D + (double)i * Math.PI / 4.0D;
                        double angleInt = (double)(-this.actionTick) * 0.4D + (double)i * Math.PI / 4.0D;
                        double pXExt = x + Math.cos(angleExt) * 8.0D;
                        double pZExt = z + Math.sin(angleExt) * 8.0D;
                        double pXInt = x + Math.cos(angleInt) * 3.0D;
                        double pZInt = z + Math.sin(angleInt) * 3.0D;
                        double pY = y + Math.random() * 6.0D;
                        sLevel.sendParticles(cryo, pXExt, pY, pZExt, 2, 0.2D, 0.2D, 0.2D, 0.01D);
                        sLevel.sendParticles(cryo, pXInt, pY, pZInt, 2, 0.2D, 0.2D, 0.2D, 0.05D);
                     }

                     for(int i = 0; i < 20; ++i) {
                        double rx = x + (Math.random() - 0.5D) * 30.0D;
                        double ry = y + Math.random() * 15.0D;
                        double rz = z + (Math.random() - 0.5D) * 30.0D;
                        sLevel.sendParticles(ParticleTypes.SNOWFLAKE, rx, ry, rz, 1, 0.5D, 0.5D, 0.5D, 0.05D);
                        if (Math.random() < 0.5D) {
                           sLevel.sendParticles(ParticleTypes.WHITE_ASH, rx, ry, rz, 1, 0.5D, 0.5D, 0.5D, 0.05D);
                        }
                     }

                     sLevel.sendParticles(cryo, x, y + 2.0D, z, 10, 1.0D, 2.0D, 1.0D, 0.1D);
                  }
               }

               AABB damageArea = this.getBoundingBox().inflate(15.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, damageArea, this::isValidTarget)) {
                  double distToBoss = (double)this.distanceTo(e);
                  if (this.actionTick == 158) {
                     if (distToBoss <= 11.0D) {
                        Vec3 flingDir = e.position().subtract(this.position()).normalize();
                        double horizFling = Math.hypot(flingDir.x, flingDir.z) * 2.5D;
                        EmberCCManager.applyDirectionalPush(this, e, flingDir.x, flingDir.z, horizFling, 1.8D, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
                     }
                  } else if (distToBoss <= 7.0D) {
                     double dX = x - e.getX();
                     double dZ = z - e.getZ();
                     Vec3 tangent = (new Vec3(-dZ, 0.0D, dX)).normalize().scale(0.6D);
                     Vec3 pull = (new Vec3(dX, 0.0D, dZ)).normalize().scale(0.1D);
                     Vec3 vortexHoriz = pull.add(tangent);
                     double lift = -0.05D;
                     if (e.getY() < y + 6.0D) {
                        lift = 0.15D;
                     }

                     if (EmberCCManager.applyDirectionalPush(this, e, vortexHoriz.x, vortexHoriz.z, vortexHoriz.horizontalDistance(), lift, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false)) {
                        e.fallDistance = 0.0F;
                     }
                  } else {
                     Vec3 pullDir = this.position().subtract(e.position()).normalize();
                     double horizPull = Math.hypot(pullDir.x, pullDir.z) * 0.15D;
                     EmberCCManager.applyDirectionalPush(this, e, pullDir.x, pullDir.z, horizPull, 0.0D, EmberCCManager.VelocityMode.ADD, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
                  }

                  if (this.actionTick % 10 == 0) {
                     this.breakPlayerShield(e);
                     boolean hasCryo = this.hasCryoTarget(e);
                     Vec3 postVortexVel = e.getDeltaMovement();
                     if (e.hurt(this.damageSources().mobAttack(this), 25.0F)) {
                        e.setDeltaMovement(postVortexVel);
                        e.hurtMarked = true;
                        this.spawnCryoAt(e.getX(), e.getY() + (double)(e.getBbHeight() / 2.0F), e.getZ(), 10, 0.5D, 0.5D, 0.5D, 0.2D);
                        if (hasCryo) {
                           this.gainShield(25.0F);
                        }
                     }

                     this.applyCryoEffect(e, 80, 1);
                  }
               }
            }

            if (this.actionTick >= 160) {
               this.startAction("ultimate_end", "cast_ultimate_end");
            }
            break;
         case "ultimate_end":
            if (this.actionTick >= 20) {
               this.resetAction(30);
            }
      }

   }

   private void breakPlayerShield(LivingEntity target) {
      if (target instanceof Player player) {
         if (player.isBlocking()) {
            player.stopUsingItem();
            this.level().playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
         }

         player.getCooldowns().addCooldown(Items.SHIELD, 80);
      }

   }

   private void applyMeleeDamage(float baseDmg, float cryoBonus, double knockback, double launch, boolean applyCryo) {
      AABB hitbox = this.getBoundingBox().inflate(5.0D).move(this.getLookAngle().scale(3.0D));

      for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, hitbox, this::isValidTarget)) {
         this.breakPlayerShield(e);
         float finalDamage = baseDmg;
         boolean hasCryo = this.hasCryoTarget(e);
         if (hasCryo) {
            finalDamage = baseDmg + cryoBonus;
         }

         Vec3 preHitVel = e.getDeltaMovement();
         if (e.hurt(this.damageSources().mobAttack(this), finalDamage)) {
            e.setDeltaMovement(preHitVel);
            e.hurtMarked = true;
            this.spawnCryoAt(e.getX(), e.getY() + (double)(e.getBbHeight() / 2.0F), e.getZ(), 10, 0.5D, 0.5D, 0.5D, 0.1D);
            if (hasCryo) {
               this.gainShield(finalDamage);
            }

            if (applyCryo) {
               this.applyCryoEffect(e, 120, 0);
            }

            Vec3 pushDir = e.position().subtract(this.position()).normalize();
            double horizStrength = Math.hypot(pushDir.x, pushDir.z) * knockback;
            EmberCCManager.applyDirectionalPush(this, e, pushDir.x, pushDir.z, horizStrength, launch, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
         }
      }

   }

   private void processShockwave() {
      Level _pm10 = this.level();
      if (_pm10 instanceof ServerLevel _level) {
         int numParticulas = (int)(this.waveRadius * 15.0F);

         for(int i = 0; i < numParticulas; ++i) {
            double angulo = (Math.PI * 2D) * (double)i / (double)numParticulas;
            double px = this.getX() + (double)this.waveRadius * Math.cos(angulo);
            double pz = this.getZ() + (double)this.waveRadius * Math.sin(angulo);
            this.spawnCryoAt(px, this.getY() + 0.1D, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (i % 2 == 0) {
               ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.CLOUD, px, this.getY() + 0.5D, pz, 1, 0.0D, 0.0D, 0.0D, 0.05D);
            }
         }

         AABB searchArea = new AABB(this.getX() - (double)this.waveRadius - 1.0D, this.getY(), this.getZ() - (double)this.waveRadius - 1.0D, this.getX() + (double)this.waveRadius + 1.0D, this.getY() + 1.5D, this.getZ() + (double)this.waveRadius + 1.0D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, searchArea, this::isValidTarget)) {
            double distH = Math.sqrt(Math.pow(e.getX() - this.getX(), 2.0D) + Math.pow(e.getZ() - this.getZ(), 2.0D));
            boolean isNotJumpingHigh = e.getY() < this.getY() + 1.0D;
            if (distH >= (double)this.waveRadius - 1.0D && distH <= (double)this.waveRadius + 0.5D && isNotJumpingHigh) {
               this.breakPlayerShield(e);
               boolean hasCryo = this.hasCryoTarget(e);
               if (e.hurt(this.damageSources().mobAttack(this), 20.0F)) {
                  this.spawnCryoAt(e.getX(), e.getY() + (double)(e.getBbHeight() / 2.0F), e.getZ(), 10, 0.5D, 0.5D, 0.5D, 0.1D);
                  if (hasCryo) {
                     this.gainShield(20.0F);
                  }

                  this.applyCryoEffect(e, 80, 0);
               }
            }
         }
      }

   }

   private void executeIceBeam(Level world, double x, double y, double z) {
      Vec3 targetPos = this.lockedTargetPos != null ? this.lockedTargetPos : this.position().add(this.getLookAngle().scale(10.0D));
      double heightOffset = (double)this.getEyeHeight() - 1.5D;
      Vec3 eyeVec = new Vec3(this.getX(), this.getY() + heightOffset, this.getZ());
      Vec3 dir = targetPos.subtract(eyeVec).normalize();
      Vec3 actualStart = eyeVec.add(dir.scale(1.0D));
      float beamYaw = this.lockedYaw;
      float beamPitch = (float)(-(Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * (180D / Math.PI)));
      HitResult hitResult = world.clip(new ClipContext(actualStart, actualStart.add(dir.scale(64.0D)), Block.COLLIDER, Fluid.NONE, this));
      double hitDistance = hitResult.getLocation().distanceTo(actualStart);
      if (world instanceof ServerLevel sLevel) {
         SimpleParticleType energy = (SimpleParticleType)ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("groidcinematics", "ei_cryo_energy_particle"));
         if (this.actionTick % 5 == 0) {
            Vec3 hitLoc = hitResult.getLocation();
            this.spawnCryoAt(hitLoc.x, hitLoc.y + 0.85D, hitLoc.z, 5, 0.5D, 0.5D, 0.5D, 0.1D);
         }

         this.activeBeamEntities.removeIf(Entity::isRemoved);
         if (this.activeBeamEntities.isEmpty()) {
            Entity _pm11 = ((EntityType)EiEntities.IS_ICE_BEAM_ATK.get()).spawn(sLevel, BlockPos.containing(actualStart.x, actualStart.y, actualStart.z), (MobSpawnType)null);
            if (_pm11 != null) {
               this.activeBeamEntities.add(_pm11);
            }
         }

         if (!this.activeBeamEntities.isEmpty()) {
            Entity beam = (Entity)this.activeBeamEntities.get(0);
            beam.moveTo(actualStart.x, actualStart.y, actualStart.z, beamYaw, beamPitch);
            if (beam instanceof ISIceBeamATKEntity) {
               ISIceBeamATKEntity myBeam = (ISIceBeamATKEntity)beam;
               myBeam.setBeamLength((float)hitDistance + 1.0F);
               myBeam.setBeamPitch(beamPitch);
               myBeam.setBeamYaw(beamYaw);
            }
         }

         if (energy != null) {
            for(double i = 1.0D; i <= hitDistance; ++i) {
               Vec3 linePos = actualStart.add(dir.scale(i));
               double visualParticleY = linePos.y + 0.85D;
               double vX = (Math.random() - 0.5D) * 2.0D;
               double vY = (Math.random() - 0.5D) * 2.0D;
               double vZ = (Math.random() - 0.5D) * 2.0D;
               sLevel.sendParticles(energy, linePos.x, visualParticleY, linePos.z, 0, vX, vY, vZ, 1.0D);
               if (Math.random() < 0.5D) {
                  sLevel.sendParticles(ParticleTypes.SNOWFLAKE, linePos.x, visualParticleY, linePos.z, 1, 0.4D, 0.4D, 0.4D, 0.05D);
               }
            }
         }
      }

      if (this.actionTick % 10 == 0) {
         for(double i = 1.0D; i <= hitDistance + 2.0D; ++i) {
            Vec3 checkPos = actualStart.add(dir.scale(i));
            AABB hitbox = new AABB(checkPos.x - 3.0D, checkPos.y - 3.0D, checkPos.z - 3.0D, checkPos.x + 3.0D, checkPos.y + 3.0D, checkPos.z + 3.0D);

            for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, hitbox, this::isValidTarget)) {
               this.breakPlayerShield(e);
               boolean hasCryo = this.hasCryoTarget(e);
               if (e.hurt(this.damageSources().mobAttack(this), 15.0F)) {
                  this.spawnCryoAt(e.getX(), e.getY() + (double)(e.getBbHeight() / 2.0F), e.getZ(), 10, 0.5D, 0.5D, 0.5D, 0.1D);
                  if (hasCryo) {
                     this.gainShield(15.0F);
                  }
               }

               MobEffectInstance currentCryo = e.getEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get());
               int amp = currentCryo != null ? Math.min(3, currentCryo.getAmplifier() + 1) : 0;
               this.applyCryoEffect(e, 120, amp);
            }
         }
      }

   }

   private void gainShield(float amount) {
      float actualGain = amount * 0.7F;
      float currentShield = this.entityData.get(DATA_SHIELD);
      this.entityData.set(DATA_SHIELD, Math.min(80.0F, currentShield + actualGain));
   }

   private void clearBeamEntities() {
      for(Entity e : this.activeBeamEntities) {
         if (e != null && !e.isRemoved()) {
            e.discard();
         }
      }

      this.activeBeamEntities.clear();
      this.rayExtraAttack = 0;
   }

   private boolean isValidTarget(Entity e) {
      if (e.isAlive() && e != this && !(e instanceof ISIceBeamATKEntity) && !CryosCombatScope.isFriendlyCryosTarget(this, e)) {
         if (e instanceof Player) {
            Player player = (Player)e;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void addUltimateCharge(int amount) {
      int current = this.entityData.get(DATA_ULTIMATE_CHARGE);
      this.entityData.set(DATA_ULTIMATE_CHARGE, Math.min(100, current + amount));
   }

   private void resetAction(int cooldownTicks) {
      this.clearBeamEntities();
      this.isPerformingAction = false;
      this.currentAction = "none";
      this.actionTick = 0;
      this.lockedTargetPos = null;
      this.setAnimation("empty");
      this.animationprocedure = "empty";
      this.globalCooldown = cooldownTicks;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("DataUltimateCharge", this.entityData.get(DATA_ULTIMATE_CHARGE));
      compound.putFloat("DataShield", this.entityData.get(DATA_SHIELD));
      compound.putInt("MaxPlayersSeen", this.maxPlayersSeen);
      CryosCombatScope.saveBossEncounterTags(this, compound);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataUltimateCharge")) {
         this.entityData.set(DATA_ULTIMATE_CHARGE, compound.getInt("DataUltimateCharge"));
      }

      if (compound.contains("DataShield")) {
         this.entityData.set(DATA_SHIELD, compound.getFloat("DataShield"));
      }

      if (compound.contains("MaxPlayersSeen")) {
         this.maxPlayersSeen = compound.getInt("MaxPlayersSeen");
      }

      CryosCombatScope.loadBossEncounterTags(this, compound);
      this.purgeBlockedStatusEffects();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ARMOR_TOUGHNESS, 2.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 300.0D).add((Attribute)EiAttributes.ABSOLUTE_RESISTANCE.get());
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
   }

   private PlayState movementPredicate(AnimationState event) {
      String networkAnim = (String)this.entityData.get(ANIMATION);
      if (networkAnim != null && !networkAnim.equals("undefined")) {
         this.animationprocedure = networkAnim;
      }

      String anim = this.animationprocedure;
      if (anim.equals("empty")) {
         if (!event.isMoving() && event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F) {
            return this.isDeadOrDying() ? event.setAndContinue(RawAnimation.begin().thenPlay("death")) : event.setAndContinue(RawAnimation.begin().thenLoop("Idle"));
         } else {
            return event.setAndContinue(RawAnimation.begin().thenLoop("Walking"));
         }
      } else {
         return PlayState.STOP;
      }
   }

   private PlayState procedurePredicate(AnimationState event) {
      String networkAnim = (String)this.entityData.get(ANIMATION);
      int currentSeq = this.entityData.get(ANIM_SEQ);
      if (networkAnim != null && !networkAnim.equals("undefined")) {
         this.animationprocedure = networkAnim;
      }

      String anim = this.animationprocedure;
      if (anim.equals("empty")) {
         this.prevAnim = "empty";
         return PlayState.STOP;
      } else {
         if (!anim.equals(this.prevAnim) || currentSeq != this.lastSeq) {
            event.getController().forceAnimationReset();
            event.getController().setAnimation(RawAnimation.begin().thenPlay(anim));
            this.prevAnim = anim;
            this.lastSeq = currentSeq;
         }

         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 0, this::procedurePredicate)});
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

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1) {
         Level _pm12 = this.level();
         if (_pm12 instanceof ServerLevel) {
            ServerLevel sLevelDeath = (ServerLevel)_pm12;
            CryosCombatScope.onOfficialBossDefeated(sLevelDeath, this);
         }

         this.playModSound("isdeath", 3.0F, 1.0F);
      }

      if (this.deathTime == 70) {
         if (!this.level().isClientSide()) {
            label60: {
               Level var11 = this.level();
               if (var11 instanceof ServerLevel) {
                  ServerLevel sLevelReward = (ServerLevel)var11;
                  if (CryosCombatScope.isOfficialEncounterBoss(this)) {
                     CryosCombatScope.deliverOfficialBossRewardsNow(sLevelReward, this);
                     break label60;
                  }
               }

               Item relicItem = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation("groidcinematics", "ei_mechanical_glacial_core_relic"));
               Item mourniteItem = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation("groidcinematics", "ei_mournite_ingot"));
               Item cryoCrystalItem = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation("groidcinematics", "ei_cryo_crystal"));
               if (relicItem != null) {
                  for(Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(128.0D))) {
                     if (p.isAlive() && !p.isSpectator()) {
                        ItemStack relicStack = new ItemStack(relicItem, 1);
                        p.getInventory().add(relicStack);
                        if (!relicStack.isEmpty()) {
                           p.drop(relicStack, false);
                        }

                        if (mourniteItem != null) {
                           ItemStack mourniteStack = new ItemStack(mourniteItem, 5);
                           p.getInventory().add(mourniteStack);
                           if (!mourniteStack.isEmpty()) {
                              p.drop(mourniteStack, false);
                           }
                        }

                        if (cryoCrystalItem != null) {
                           ItemStack cryoCrystalStack = new ItemStack(cryoCrystalItem, 10);
                           p.getInventory().add(cryoCrystalStack);
                           if (!cryoCrystalStack.isEmpty()) {
                              p.drop(cryoCrystalStack, false);
                           }
                        }
                     }
                  }
               }
            }
         }

         this.remove(RemovalReason.KILLED);
         this.dropExperience();
      }

   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_executionerhurt"));
   }

   public class BossDoNothingGoal extends Goal {
      private final IceSentinelEntity mob;

      public BossDoNothingGoal(IceSentinelEntity mob) {
         this.mob = mob;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      public boolean canUse() {
         return this.mob.isPerformingAction;
      }

      public boolean canContinueToUse() {
         return this.mob.isPerformingAction;
      }

      public void start() {
         this.mob.getNavigation().stop();
      }
   }

   @EventBusSubscriber
   public static class StatusImmunityEventHandler {
      @SubscribeEvent(
         priority = EventPriority.LOWEST
      )
      public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
         LivingEntity _pm13 = event.getEntity();
         if (_pm13 instanceof IceSentinelEntity sentinel) {
            MobEffectInstance instance = event.getEffectInstance();
            if (instance != null && !sentinel.isBlockedStatusEffect(instance.getEffect())) {
               if (instance.getEffect() == EiMobEffects.ETERNAL_FLAME.get()) {
                  event.setResult(Result.ALLOW);
               }
            } else {
               event.setResult(Result.DENY);
            }
         }

      }
   }
}
