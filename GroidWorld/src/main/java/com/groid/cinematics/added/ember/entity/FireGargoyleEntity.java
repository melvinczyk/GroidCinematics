package com.groid.cinematics.added.ember.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import com.groid.cinematics.added.ember.EmberCCManager;
import com.groid.cinematics.added.ember.EiAttributes;
import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import com.groid.cinematics.added.ember.EiParticles;
import com.groid.cinematics.added.ember.potion.BlizzardBlindnessPotionEffectMobEffect;
import com.groid.cinematics.added.ember.utils.BossCombatUtils;
import com.groid.cinematics.added.ember.utils.BossMusicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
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
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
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

public class FireGargoyleEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Integer> DATA_FGAultimateCharge = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Float> DATA_SHIELD = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Integer> DATA_SHIELD_TIMER = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> SCREEN_SHAKE = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> ANIM_SEQ = SynchedEntityData.defineId(FireGargoyleEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   String prevAnim = "empty";
   public boolean isPerformingAction = false;
   private int actionTick = 0;
   private String currentAction = "none";
   private String lastAction = "none";
   private String lastAttackChoice = "none";
   private int globalCooldown = 0;
   private int shieldCooldown = 0;
   private int magmaAssaultCooldown = 0;
   private int passiveUltiTimer = 0;
   private int noTargetTimer = 0;
   private int smartTargetTimer = 0;
   private int wingFlapTimer = 0;
   private int musicTimer = 0;
   private int maxPlayersSeen = 1;
   private final List<Entity> activeBeamEntities = new ArrayList();
   private double tornadoSpawnX = 0.0D;
   private double tornadoSpawnY = 0.0D;
   private double tornadoSpawnZ = 0.0D;
   private int puddleTimer = 0;
   private double puddleX = 0.0D;
   private double puddleY = 0.0D;
   private double puddleZ = 0.0D;
   private Vec3 lockedTargetPos = null;
   private Vec3 lockedDashDir = null;
   private static final UUID ETERNAL_FLAME_ARMOR_UUID = UUID.fromString("3b6d142e-8054-347e-b933-e9e9dfe72b6f");
   private static final UUID ETERNAL_FLAME_ATTACK_UUID = UUID.fromString("b7757a26-a837-38b9-a2d8-6d72b8a8f793");
   private static final UUID ETERNAL_FLAME_CC_UUID = UUID.fromString("a84b2e10-859b-3a8b-8489-07b77eb1fd6c");
   private static final String REWARD_SAVED_DATA_NAME = "ember_and_icicle_fire_gargoyle_rewards";
   private static final long SIMULTANEOUS_DEATH_GRACE_TICKS = 100L;
   private static final long BOSS_DEATH_ANIMATION_TICKS = 40L;
   private static final long FULL_INVENTORY_NOTICE_COOLDOWN_TICKS = 200L;
   private static final double REWARD_ELIGIBILITY_RADIUS = 128.0D;
   private static final int REWARD_FRAGMENT_COUNT = 8;
   private static final int REWARD_PRIMORDIAL_EMBER_COUNT = 1;
   private static final int REWARD_LESSER_FLAME_COUNT = 5;
   private static final ResourceLocation FRAGMENT_ITEM_ID = new ResourceLocation("groidcinematics", "ei_gargoyle_fragment");
   private static final ResourceLocation PRIMORDIAL_EMBER_ITEM_ID = new ResourceLocation("groidcinematics", "ei_primordial_ember_item");
   private static final ResourceLocation LESSER_FLAME_ITEM_ID = new ResourceLocation("groidcinematics", "ei_lesserancestralflame");
   private static final Set<UUID> PLAYERS_WITH_PENDING_REWARDS = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, Long> LAST_FULL_INVENTORY_NOTICE_TICK = new ConcurrentHashMap();
   private final Map<UUID, Long> activeCombatParticipants = new LinkedHashMap();
   private final Map<UUID, Long> deceasedParticipantsInCurrentAttempt = new LinkedHashMap();
   private boolean rewardsQueuedForThisDeath = false;
   private int lastSeq = -1;

   private static FireGargoyleEntity.FireGargoyleRewardSavedData getRewardSavedData(ServerLevel level) {
      return (FireGargoyleEntity.FireGargoyleRewardSavedData)level.getDataStorage().computeIfAbsent(FireGargoyleEntity.FireGargoyleRewardSavedData::load, FireGargoyleEntity.FireGargoyleRewardSavedData::new, "ember_and_icicle_fire_gargoyle_rewards");
   }

   private static String buildRewardKey(UUID bossUuid, UUID playerUuid) {
      return (bossUuid != null ? bossUuid.toString() : "UNKNOWN_GARGOYLE") + "#" + (playerUuid != null ? playerUuid.toString() : "UNKNOWN_PLAYER");
   }

   @Nullable
   private static ServerPlayer resolveAttackingServerPlayer(@Nullable DamageSource source) {
      if (source == null) {
         return null;
      } else {
         Entity causer = source.getEntity();
         if (causer instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)causer;
            return sp;
         } else {
            if (causer instanceof OwnableEntity) {
               OwnableEntity ownable = (OwnableEntity)causer;
               LivingEntity _pm1 = ownable.getOwner();
               if (_pm1 instanceof ServerPlayer) {
                  ServerPlayer spOwner = (ServerPlayer)_pm1;
                  return spOwner;
               }
            }

            Entity direct = source.getDirectEntity();
            if (direct instanceof ServerPlayer) {
               ServerPlayer spDirect = (ServerPlayer)direct;
               return spDirect;
            } else {
               if (direct instanceof Projectile) {
                  Projectile proj = (Projectile)direct;
                  Entity var5 = proj.getOwner();
                  if (var5 instanceof ServerPlayer) {
                     ServerPlayer spProjOwner = (ServerPlayer)var5;
                     return spProjOwner;
                  }
               }

               if (direct instanceof OwnableEntity) {
                  OwnableEntity ownableDirect = (OwnableEntity)direct;
                  LivingEntity var13 = ownableDirect.getOwner();
                  if (var13 instanceof ServerPlayer) {
                     ServerPlayer spDirectOwner = (ServerPlayer)var13;
                     return spDirectOwner;
                  }
               }

               return null;
            }
         }
      }
   }

   private void recordCombatParticipant(@Nullable Player player, long now) {
      if (player instanceof ServerPlayer sp) {
         if (sp.isAlive() && !sp.isSpectator() && !sp.isCreative()) {
            UUID uuid = sp.getUUID();
            this.deceasedParticipantsInCurrentAttempt.remove(uuid);
            this.activeCombatParticipants.put(uuid, now);
            return;
         }
      }

   }

   private void updateCombatParticipantsOnTick(ServerLevel sLevel) {
      long now = sLevel.getGameTime();
      LivingEntity _pm2 = this.getTarget();
      if (_pm2 instanceof ServerPlayer targetPlayer) {
         this.recordCombatParticipant(targetPlayer, now);
      }

      if ((this.tickCount + this.getId()) % 10 == 0) {
         AABB rewardBox = this.getBoundingBox().inflate(128.0D);
         if (this.getTarget() != null && this.getTarget().isAlive()) {
            for(ServerPlayer sp : sLevel.getEntitiesOfClass(ServerPlayer.class, rewardBox)) {
               if (sp.isAlive() && !sp.isSpectator() && !sp.isCreative()) {
                  this.recordCombatParticipant(sp, now);
               }
            }
         }

         Iterator<Map.Entry<UUID, Long>> it = this.activeCombatParticipants.entrySet().iterator();

         while(it.hasNext()) {
            Map.Entry<UUID, Long> entry = (Map.Entry)it.next();
            UUID pUuid = (UUID)entry.getKey();
            ServerPlayer online = sLevel.getServer().getPlayerList().getPlayer(pUuid);
            if (online != null) {
               if (!online.isAlive()) {
                  if (!online.isSpectator() && !online.isCreative()) {
                     this.deceasedParticipantsInCurrentAttempt.put(pUuid, now);
                  } else {
                     this.deceasedParticipantsInCurrentAttempt.remove(pUuid);
                  }

                  it.remove();
               } else if (!online.isSpectator() && !online.isCreative() && online.level() == sLevel && rewardBox.intersects(online.getBoundingBox())) {
                  entry.setValue(now);
               } else {
                  this.deceasedParticipantsInCurrentAttempt.remove(pUuid);
                  it.remove();
               }
            }
         }
      }

   }

   private void queuePendingRewardsOnDefeat(ServerLevel sLevel, @Nullable DamageSource killingSource) {
      if (true) return;   // GROID: cut (see tools/port_memory_mobs.py)
      if (!this.rewardsQueuedForThisDeath) {
         FireGargoyleEntity.FireGargoyleRewardSavedData data = getRewardSavedData(sLevel);
         UUID currentBossUuid = this.getUUID();
         if (data.isBossAlreadyRewarded(currentBossUuid)) {
            this.rewardsQueuedForThisDeath = true;
         } else {
            long now = sLevel.getGameTime();
            ServerPlayer killer = resolveAttackingServerPlayer(killingSource);
            if (killer != null && killer.isAlive() && !killer.isSpectator() && !killer.isCreative() && killer.level() == sLevel && this.getBoundingBox().inflate(128.0D).intersects(killer.getBoundingBox())) {
               this.recordCombatParticipant(killer, now);
            }

            Set<UUID> eligiblePlayerUuids = new LinkedHashSet();
            AABB rewardBox = this.getBoundingBox().inflate(128.0D);

            for(Player p : sLevel.getEntitiesOfClass(Player.class, rewardBox)) {
               if (p instanceof ServerPlayer) {
                  ServerPlayer sp = (ServerPlayer)p;
                  if (sp.isAlive() && !sp.isSpectator()) {
                     eligiblePlayerUuids.add(sp.getUUID());
                  }
               }
            }

            for(UUID participantUuid : this.activeCombatParticipants.keySet()) {
               ServerPlayer online = sLevel.getServer().getPlayerList().getPlayer(participantUuid);
               if (online == null) {
                  eligiblePlayerUuids.add(participantUuid);
               } else if (!online.isSpectator() && (!online.isAlive() || online.level() == sLevel && rewardBox.intersects(online.getBoundingBox()))) {
                  eligiblePlayerUuids.add(participantUuid);
               }
            }

            for(Map.Entry<UUID, Long> deceasedEntry : this.deceasedParticipantsInCurrentAttempt.entrySet()) {
               UUID deceasedUuid = (UUID)deceasedEntry.getKey();
               Long deathTime = (Long)deceasedEntry.getValue();
               if (deceasedUuid != null && deathTime != null && now >= deathTime && now - deathTime <= 100L) {
                  eligiblePlayerUuids.add(deceasedUuid);
               }
            }

            this.rewardsQueuedForThisDeath = true;
            this.activeCombatParticipants.clear();
            this.deceasedParticipantsInCurrentAttempt.clear();
            if (!eligiblePlayerUuids.isEmpty()) {
               data.markBossRewarded(currentBossUuid);
               String dimId = sLevel.dimension().location().toString();
               long unlockTime = now + 40L;

               for(UUID eligibleUuid : eligiblePlayerUuids) {
                  String rewardKey = buildRewardKey(currentBossUuid, eligibleUuid);
                  if (!data.isRewardClaimedOrPending(rewardKey)) {
                     FireGargoyleEntity.MutablePendingGargoyleReward pending = new FireGargoyleEntity.MutablePendingGargoyleReward(rewardKey, eligibleUuid, dimId, currentBossUuid, 8, 1, 5, now, unlockTime, false);
                     data.putPendingReward(pending);
                  }
               }
            }

         }
      }
   }

   private void deliverRewardsForThisBossNow(ServerLevel sLevel) {
      if (true) return;   // GROID: cut (see tools/port_memory_mobs.py)
      this.queuePendingRewardsOnDefeat(sLevel, (DamageSource)null);
      FireGargoyleEntity.FireGargoyleRewardSavedData data = getRewardSavedData(sLevel);
      UUID targetBossUuid = this.getUUID();
      List<UUID> playersToDeliver = new ArrayList();
      boolean dirty = false;

      for(FireGargoyleEntity.MutablePendingGargoyleReward pending : data.allPendingRewards()) {
         if (pending != null && !pending.isFullyDelivered() && targetBossUuid.equals(pending.bossUuid)) {
            if (!pending.unlockedForImmediateDelivery) {
               pending.unlockedForImmediateDelivery = true;
               dirty = true;
            }

            playersToDeliver.add(pending.playerUuid);
         }
      }

      if (dirty) {
         data.setDirty();
      }

      for(UUID pUuid : playersToDeliver) {
         ServerPlayer onlinePlayer = sLevel.getServer().getPlayerList().getPlayer(pUuid);
         if (onlinePlayer != null) {
            tryDeliverPendingRewardsForPlayer(onlinePlayer);
         }
      }

   }

   private static boolean isPlayerReadyForRewardDelivery(ServerPlayer player) {
      return player != null && !player.level().isClientSide() && player.isAlive() && !player.isDeadOrDying() && player.getHealth() > 0.0F && !player.isSpectator() && !player.hasDisconnected();
   }

   private static ServerLevel resolveEncounterServerLevel(MinecraftServer server, ServerLevel fallbackLevel, String dimensionId) {
      if (server != null && dimensionId != null && !dimensionId.isEmpty()) {
         for(ServerLevel candidate : server.getAllLevels()) {
            if (candidate.dimension().location().toString().equals(dimensionId)) {
               return candidate;
            }
         }
      }

      return fallbackLevel;
   }

   private static boolean isPendingRewardUnlocked(MinecraftServer server, ServerLevel storageLevel, FireGargoyleEntity.MutablePendingGargoyleReward pending) {
      if (pending == null) {
         return false;
      } else if (pending.unlockedForImmediateDelivery) {
         return true;
      } else {
         ServerLevel bossLevel = resolveEncounterServerLevel(server, storageLevel, pending.dimensionId);
         if (bossLevel != null && bossLevel.getGameTime() >= pending.unlockGameTime) {
            return true;
         } else {
            if (bossLevel != null && pending.bossUuid != null) {
               Entity bossEntity = bossLevel.getEntity(pending.bossUuid);
               if (bossEntity instanceof FireGargoyleEntity) {
                  FireGargoyleEntity gargoyle = (FireGargoyleEntity)bossEntity;
                  if ((long)gargoyle.deathTime >= 40L || gargoyle.getRemovalReason() == RemovalReason.KILLED) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   public static void tryDeliverPendingRewardsForPlayer(ServerPlayer player) {
      if (isPlayerReadyForRewardDelivery(player) && player.getServer() != null) {
         Item fragmentItem = (Item)ForgeRegistries.ITEMS.getValue(FRAGMENT_ITEM_ID);
         Item emberItem = (Item)ForgeRegistries.ITEMS.getValue(PRIMORDIAL_EMBER_ITEM_ID);
         Item lesserFlameItem = (Item)ForgeRegistries.ITEMS.getValue(LESSER_FLAME_ITEM_ID);
         if (fragmentItem != null && emberItem != null) {
            MinecraftServer server = player.getServer();
            UUID playerUuid = player.getUUID();
            boolean stillHasPendingForPlayer = false;
            boolean inventoryWasFullForAnyItem = false;
            boolean insertedAnythingTotal = false;

            for(ServerLevel lvl : server.getAllLevels()) {
               FireGargoyleEntity.FireGargoyleRewardSavedData data = getRewardSavedData(lvl);

               for(FireGargoyleEntity.MutablePendingGargoyleReward pending : new ArrayList<FireGargoyleEntity.MutablePendingGargoyleReward>(data.allPendingRewards())) {
                  if (pending != null && playerUuid.equals(pending.playerUuid)) {
                     if (pending.isFullyDelivered()) {
                        data.markRewardFullyDelivered(pending.rewardKey);
                     } else if (!isPendingRewardUnlocked(server, lvl, pending)) {
                        stillHasPendingForPlayer = true;
                     } else {
                        if (!pending.unlockedForImmediateDelivery) {
                           pending.unlockedForImmediateDelivery = true;
                           data.setDirty();
                        }

                        int insertedFragments = 0;
                        int insertedEmber = 0;
                        int insertedLesser = 0;
                        if (pending.fragmentCount > 0) {
                           int before = pending.fragmentCount;
                           ItemStack fragmentStack = new ItemStack(fragmentItem, before);
                           player.getInventory().add(fragmentStack);
                           int remaining = fragmentStack.isEmpty() ? 0 : fragmentStack.getCount();
                           insertedFragments = before - remaining;
                           pending.fragmentCount = remaining;
                        }

                        if (pending.primordialEmberCount > 0) {
                           int before = pending.primordialEmberCount;
                           ItemStack emberStack = new ItemStack(emberItem, before);
                           player.getInventory().add(emberStack);
                           int remaining = emberStack.isEmpty() ? 0 : emberStack.getCount();
                           insertedEmber = before - remaining;
                           pending.primordialEmberCount = remaining;
                        }

                        if (pending.lesserFlameCount > 0) {
                           if (lesserFlameItem != null) {
                              int before = pending.lesserFlameCount;
                              ItemStack lesserStack = new ItemStack(lesserFlameItem, before);
                              player.getInventory().add(lesserStack);
                              int remaining = lesserStack.isEmpty() ? 0 : lesserStack.getCount();
                              insertedLesser = before - remaining;
                              pending.lesserFlameCount = remaining;
                           } else {
                              pending.lesserFlameCount = 0;
                           }
                        }

                        if (insertedFragments > 0 || insertedEmber > 0 || insertedLesser > 0) {
                           insertedAnythingTotal = true;
                           data.setDirty();
                        }

                        if (pending.isFullyDelivered()) {
                           data.markRewardFullyDelivered(pending.rewardKey);
                        } else {
                           stillHasPendingForPlayer = true;
                           inventoryWasFullForAnyItem = true;
                           data.setDirty();
                        }
                     }
                  }
               }
            }

            if (insertedAnythingTotal) {
               player.containerMenu.broadcastChanges();
            }

            if (stillHasPendingForPlayer) {
               PLAYERS_WITH_PENDING_REWARDS.add(playerUuid);
               if (inventoryWasFullForAnyItem) {
                  long now = player.serverLevel().getGameTime();
                  Long lastNotice = (Long)LAST_FULL_INVENTORY_NOTICE_TICK.get(playerUuid);
                  if (lastNotice == null || now - lastNotice >= 200L) {
                     LAST_FULL_INVENTORY_NOTICE_TICK.put(playerUuid, now);
                     player.displayClientMessage(Component.literal("§e[Ember and Icicle] Inventory full! Free up space to receive your remaining Fire Gargoyle rewards."), true);
                  }
               }
            } else {
               PLAYERS_WITH_PENDING_REWARDS.remove(playerUuid);
               LAST_FULL_INVENTORY_NOTICE_TICK.remove(playerUuid);
            }

         }
      }
   }

   public FireGargoyleEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.FIRE_GARGOYLE.get(), world);
   }

   public FireGargoyleEntity(EntityType<FireGargoyleEntity> type, Level world) {
      super(type, world);
      this.xpReward = 1000;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
      this.moveControl = new FlyingMoveControl(this, 10, true);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FireGargoyleEntity.BossDoNothingGoal(this));
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 32.0F));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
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

   private void playBossMusic(String soundName, float volume, float pitch) {
      SoundEvent sound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_" + soundName));
      if (sound != null) {
         Level var6 = this.level();
         if (var6 instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)var6;
            sLevel.playSound((Player)null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.RECORDS, volume, pitch);
         }
      }

   }

   private boolean hasEternalFlameTarget(LivingEntity e) {
      return e.hasEffect((MobEffect)EiMobEffects.ETERNAL_FLAME.get()) || e.getPersistentData().getInt("EternalFlameTagDuration") > 0;
   }

   private void applyEternalFlameEffect(LivingEntity target, int duration, int amplifier) {
      boolean isApplied = target.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.ETERNAL_FLAME.get(), duration, amplifier, false, true));
      if (!isApplied || !target.hasEffect((MobEffect)EiMobEffects.ETERNAL_FLAME.get())) {
         target.getPersistentData().putInt("EternalFlameTagDuration", duration);
         target.getPersistentData().putInt("EternalFlameTagAmplifier", amplifier);
      }

   }

   public void die(DamageSource cause) {
      super.die(cause);
      Level var3 = this.level();
      if (var3 instanceof ServerLevel sLevel) {
         this.queuePendingRewardsOnDefeat(sLevel, cause);
      }

   }

   public void remove(Entity.RemovalReason reason) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel sLevel) {
         if (reason == RemovalReason.KILLED || reason == RemovalReason.DISCARDED && this.isDeadOrDying()) {
            this.deliverRewardsForThisBossNow(sLevel);
         }
      }

      this.clearBeamEntities();
      Object _pm3 = this.level();
      if (_pm3 instanceof ServerLevel sLevel) {
         if (this.musicTimer > 0 || this.musicTimer < 0) {
            sLevel.getServer().getCommands().performPrefixedCommand(this.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "stopsound @a record ember_and_icicle:fgbossmusic");
         }
      }

      BossMusicManager.releaseMusic(this.level(), this);
      this.removeTag("BossMusicPlaying");
      super.remove(reason);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "empty");
      this.entityData.define(TEXTURE, "firegargoylebosstexture");
      this.entityData.define(DATA_FGAultimateCharge, 0);
      this.entityData.define(DATA_SHIELD, 0.0F);
      this.entityData.define(DATA_SHIELD_TIMER, 0);
      this.entityData.define(SCREEN_SHAKE, 0);
      this.entityData.define(ANIM_SEQ, 0);
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public boolean doHurtTarget(Entity entityIn) {
      return false;
   }

   public boolean isBlockedStatusEffect(@Nullable MobEffect effect) {
      if (effect == null) {
         return true;
      } else if (effect == EiMobEffects.CRYO_EFFECT.get()) {
         return false;
      } else if (effect != EiMobEffects.ETERNAL_FLAME.get() && effect != BlizzardBlindnessPotionEffectMobEffect.INSTANCE) {
         if (effect.getCategory() == MobEffectCategory.HARMFUL) {
            return true;
         } else if (effect != MobEffects.MOVEMENT_SLOWDOWN && effect != MobEffects.DIG_SLOWDOWN && effect != MobEffects.HARM && effect != MobEffects.CONFUSION && effect != MobEffects.BLINDNESS && effect != MobEffects.HUNGER && effect != MobEffects.WEAKNESS && effect != MobEffects.POISON && effect != MobEffects.WITHER && effect != MobEffects.LEVITATION && effect != MobEffects.DARKNESS && effect != MobEffects.UNLUCK && effect != MobEffects.BAD_OMEN) {
            ResourceLocation effectId = ForgeRegistries.MOB_EFFECTS.getKey(effect);
            if (effectId != null && "ember_and_icicle".equals(effectId.getNamespace())) {
               String path = effectId.getPath();
               if ("cryo_effect".equals(path) || "cryo".equals(path)) {
                  return false;
               }

               if (effect.getCategory() != MobEffectCategory.BENEFICIAL || path.contains("eternal_flame") || path.contains("bind") || path.contains("dissonance") || path.contains("wet") || path.contains("bleed") || path.contains("grievous") || path.contains("slow") || path.contains("stun") || path.contains("blind") || path.contains("weak") || path.contains("poison") || path.contains("wither") || path.contains("curse") || path.contains("debuff") || path.contains("harm") || path.contains("paraly") || path.contains("silence") || path.contains("root") || path.contains("snare") || path.contains("burn")) {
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
         if (persistent.contains("EternalFlameTagDuration") || persistent.contains("EternalFlameTagAmplifier")) {
            persistent.remove("EternalFlameTagDuration");
            persistent.remove("EternalFlameTagAmplifier");
         }

         AttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
         if (armorAttr != null && armorAttr.getModifier(ETERNAL_FLAME_ARMOR_UUID) != null) {
            armorAttr.removeModifier(ETERNAL_FLAME_ARMOR_UUID);
         }

         AttributeInstance attackAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (attackAttr != null && attackAttr.getModifier(ETERNAL_FLAME_ATTACK_UUID) != null) {
            attackAttr.removeModifier(ETERNAL_FLAME_ATTACK_UUID);
         }

         AttributeInstance ccAttr = this.getAttribute((Attribute)EiAttributes.CCRESISTANCE.get());
         if (ccAttr != null && ccAttr.getModifier(ETERNAL_FLAME_CC_UUID) != null) {
            ccAttr.removeModifier(ETERNAL_FLAME_CC_UUID);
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

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      if (effectInstance == null) {
         return false;
      } else {
         MobEffect effect = effectInstance.getEffect();
         if (effect == EiMobEffects.CRYO_EFFECT.get()) {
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
      if (!(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud) && !this.isInstantDamageEffectSource(source) && !source.is(DamageTypes.IN_FIRE) && !source.is(DamageTypes.FALL) && !source.is(DamageTypes.DROWN) && !source.is(DamageTypes.EXPLOSION) && !source.is(DamageTypes.DRAGON_BREATH) && !source.is(DamageTypes.WITHER)) {
         if (!(source.getEntity() instanceof AFGmeteorEntity) && !(source.getEntity() instanceof FireTornadoFGAEntity) && !(source.getEntity() instanceof MagmaGargoyleBallEntity) && !(source.getEntity() instanceof AncientFlameCircleEntity)) {
            if (this.isDeadOrDying()) {
               return false;
            } else {
               Level _pm4 = this.level();
               if (_pm4 instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)_pm4;
                  if (amount > 0.0F) {
                     ServerPlayer attackingPlayer = resolveAttackingServerPlayer(source);
                     if (attackingPlayer != null) {
                        this.recordCombatParticipant(attackingPlayer, sLevel.getGameTime());
                     }
                  }
               }

               if (this.isPerformingAction) {
                  if (this.currentAction.equals("meteor_invocation")) {
                     if (this.actionTick > 50) {
                        return false;
                     }
                  } else {
                     if (this.actionTick <= 20) {
                        return false;
                     }

                     if (this.currentAction.startsWith("ultimate_beam") || this.currentAction.startsWith("magma_assault")) {
                        return false;
                     }
                  }
               }

               float currentShield = this.entityData.get(DATA_SHIELD);
               if (currentShield > 0.0F) {
                  Level _pm5 = this.level();
                  if (_pm5 instanceof ServerLevel) {
                     ServerLevel sLevel = (ServerLevel)_pm5;
                     sLevel.sendParticles((SimpleParticleType)EiParticles.SHIELDIMPACT_FG.get(), this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ(), 10, (double)(this.getBbWidth() / 2.0F), (double)(this.getBbHeight() / 2.0F), (double)(this.getBbWidth() / 2.0F), 0.1D);
                  }

                  if (amount <= currentShield) {
                     this.entityData.set(DATA_SHIELD, currentShield - amount);
                     this.playModSound("fgshieldblock", 3.0F, 1.0F);
                     return false;
                  }

                  amount -= currentShield;
                  this.entityData.set(DATA_SHIELD, 0.0F);
                  this.entityData.set(DATA_SHIELD_TIMER, 0);
                  this.playModSound("fgshieldblock", 3.0F, 0.8F);
                  _pm5 = this.level();
                  if (_pm5 instanceof ServerLevel) {
                     ServerLevel serverLvl = (ServerLevel)_pm5;
                     serverLvl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                     this.playModSound("fgmeteorexplom", 2.0F, 1.0F);
                     this.entityData.set(SCREEN_SHAKE, 15);
                     AABB explosionBox = this.getBoundingBox().inflate(6.0D);

                     for(Player p : serverLvl.getEntitiesOfClass(Player.class, explosionBox)) {
                        if (p.isAlive() && !p.isCreative() && !p.isSpectator()) {
                           Vec3 preShieldBreakVel = p.getDeltaMovement();
                           boolean hurtAccepted = p.hurt(this.damageSources().mobAttack(this), 15.0F);
                           p.setSecondsOnFire(5);
                           if (hurtAccepted) {
                              EmberCCManager.applyPostHurtKnockback(this, p, preShieldBreakVel, 2.0D, 0.4D, EmberCCManager.CCPolicy.IGNORE_CC);
                           }
                        }
                     }
                  }
               }

               float finalDamage = BossCombatUtils.applyDamageCap(this, amount, BossCombatUtils.BossTier.EASY);
               Entity attacker = source.getEntity();
               if (attacker instanceof LivingEntity) {
                  LivingEntity livingAttacker = (LivingEntity)attacker;
                  if (livingAttacker.isOnFire() && Math.random() <= (double)0.3F) {
                     livingAttacker.hurt(this.damageSources().mobAttack(this), amount * 0.1F);
                  }
               }

               this.playModSound("fghurt", 3.0F, 1.0F);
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
         Player bestTarget = null;
         double bestScore = Double.MAX_VALUE;

         for(Player p : players) {
            if (!p.isCreative() && !p.isSpectator() && p.isAlive()) {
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
         Level _pm6 = this.level();
         if (_pm6 instanceof ServerLevel) {
            ServerLevel sLevelTick = (ServerLevel)_pm6;
            if (this.isAlive()) {
               this.updateCombatParticipantsOnTick(sLevelTick);
            }
         }

         this.purgeBlockedStatusEffects();
         int currentShake = this.entityData.get(SCREEN_SHAKE);
         if (currentShake > 0) {
            this.entityData.set(SCREEN_SHAKE, currentShake - 1);
         }

         if (this.tickCount % 250 == 0) {
            this.maxPlayersSeen = BossCombatUtils.updateBossHealthScaling(this, 300.0D, this.maxPlayersSeen, 0.4D);
         }

         BossCombatUtils.handlePassiveHealing(this, this.tickCount, 30, 1.0F);
         if (this.tickCount % 100 == 0 && !this.currentAction.equals("ultimate_beam_loop")) {
            for(FGAMagmaBeamEntity beam : this.level().getEntitiesOfClass(FGAMagmaBeamEntity.class, this.getBoundingBox().inflate(128.0D))) {
               beam.discard();
            }
         }

         if (this.puddleTimer > 0) {
            --this.puddleTimer;
            Level var26 = this.level();
            if (var26 instanceof ServerLevel) {
               ServerLevel sLevel = (ServerLevel)var26;

               for(int i = 0; i < 5; ++i) {
                  double theta = Math.random() * 2.0D * Math.PI;
                  double r = Math.sqrt(Math.random()) * 3.0D;
                  double px = this.puddleX + r * Math.cos(theta);
                  double pz = this.puddleZ + r * Math.sin(theta);
                  BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos(px, this.puddleY + 3.0D, pz);
                  boolean foundGround = false;
                  double surfaceY = this.puddleY;

                  for(int dy = 0; dy < 6; ++dy) {
                     BlockState state = sLevel.getBlockState(testPos);
                     if (!state.getCollisionShape(sLevel, testPos).isEmpty()) {
                        foundGround = true;
                        double blockHeight = state.getCollisionShape(sLevel, testPos).max(Axis.Y);
                        surfaceY = (double)testPos.getY() + blockHeight + 0.25D;
                        break;
                     }

                     testPos.move(Direction.DOWN);
                  }

                  if (foundGround) {
                     try {
                        sLevel.sendParticles((SimpleParticleType)EiParticles.EMBERPARTICLE.get(), px, surfaceY, pz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                        if (Math.random() < 0.25D) {
                           sLevel.sendParticles((SimpleParticleType)EiParticles.ANCIENT_FLAME_PARTICLESP.get(), px, surfaceY, pz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                        }
                     } catch (Exception var20) {
                        sLevel.sendParticles(ParticleTypes.FLAME, px, surfaceY, pz, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                     }

                     if (Math.random() < 0.3D) {
                        sLevel.sendParticles(ParticleTypes.LAVA, px, surfaceY, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                     }
                  }
               }

               if (this.tickCount % 10 == 0) {
                  AABB puddleBox = new AABB(this.puddleX - 3.0D, this.puddleY - 1.0D, this.puddleZ - 3.0D, this.puddleX + 3.0D, this.puddleY + 2.0D, this.puddleZ + 3.0D);

                  for(LivingEntity e : sLevel.getEntitiesOfClass(LivingEntity.class, puddleBox, this::isValidTarget)) {
                     if (e.distanceToSqr(this.puddleX, e.getY(), this.puddleZ) <= 9.0D) {
                        this.applyEternalFlameEffect(e, 60, 1);
                     }
                  }
               }
            }
         }
      }

      if (!this.level().isClientSide()) {
         if (this.isDeadOrDying()) {
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            this.isPerformingAction = false;
            this.setAnimation("deadgargo");
            this.animationprocedure = "deadgargo";
            this.clearBeamEntities();
         } else {
            if (!this.isPerformingAction) {
               ++this.wingFlapTimer;
               if (this.wingFlapTimer >= 40) {
                  this.playModSound("fgwingsflapingsfx", 2.0F, 1.0F);
                  this.wingFlapTimer = 0;
               }
            } else {
               this.wingFlapTimer = 0;
            }

            if (!this.isPerformingAction && (int)(Math.random() * 300.0D) == 0) {
               this.playModSound("fggrowl", 2.5F, 1.0F);
            }

            LivingEntity target = this.getTarget();
            if (target != null && !target.isAlive()) {
               this.setTarget((LivingEntity)null);
               target = null;
            }

            ++this.smartTargetTimer;
            if (this.smartTargetTimer >= 135 && !this.isPerformingAction) {
               this.evaluateSmartTarget();
               this.smartTargetTimer = 0;
               target = this.getTarget();
            }

            int shieldTimer = this.entityData.get(DATA_SHIELD_TIMER);
            float shieldAmt = this.entityData.get(DATA_SHIELD);
            if (shieldAmt > 0.0F) {
               if (this.tickCount % 10 == 0) {
                  AABB auraBox = this.getBoundingBox().inflate(3.0D);

                  for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, auraBox, this::isValidTarget)) {
                     this.applyEternalFlameEffect(e, 60, 1);
                  }
               }

               if (shieldTimer > 0) {
                  this.entityData.set(DATA_SHIELD_TIMER, shieldTimer - 1);
                  if (shieldTimer % 10 == 0) {
                     Level var36 = this.level();
                     if (var36 instanceof ServerLevel) {
                        ServerLevel sLevel = (ServerLevel)var36;

                        for(int i = 0; i < 35; ++i) {
                           double theta = Math.random() * 2.0D * Math.PI;
                           double phi = Math.random() * Math.PI;
                           double r = 3.0D;
                           double px = this.getX() + r * Math.sin(phi) * Math.cos(theta);
                           double py = this.getY() + (double)(this.getBbHeight() / 2.0F) + r * Math.cos(phi);
                           double pz = this.getZ() + r * Math.sin(phi) * Math.sin(theta);
                           sLevel.sendParticles((SimpleParticleType)EiParticles.SHIELD_FGA.get(), px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                           if (Math.random() < (double)0.3F) {
                              sLevel.sendParticles(ParticleTypes.DRIPPING_LAVA, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                           }

                           if (Math.random() < 0.5D) {
                              sLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 1, 0.1D, 0.1D, 0.1D, 0.02D);
                           }
                        }
                     }
                  }
               } else {
                  this.heal(shieldAmt);
                  this.entityData.set(DATA_SHIELD, 0.0F);
               }
            }

            boolean hasTarget = target != null && target.isAlive();
            if (hasTarget) {
               this.noTargetTimer = 0;
               ++this.passiveUltiTimer;
               int playersNearby = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0D)).size();
               int ticksNeeded = 25;
               if (playersNearby > 1) {
                  ticksNeeded = Math.max(12, 25 - (playersNearby - 1) * 2);
               }

               if (this.passiveUltiTimer >= ticksNeeded) {
                  this.addUltimateCharge(1);
                  this.passiveUltiTimer = 0;
               }
            } else {
               ++this.noTargetTimer;
               if (this.noTargetTimer >= 400) {
                  if (this.getHealth() < this.getMaxHealth()) {
                     this.setHealth(this.getMaxHealth());
                  }

                  this.noTargetTimer = 0;
                  this.activeCombatParticipants.clear();
                  this.deceasedParticipantsInCurrentAttempt.clear();
               }
            }

            this.musicTimer = BossCombatUtils.handleBossMusic(this, this.musicTimer, 2780, "fgbossmusic", this.noTargetTimer);
            if (this.globalCooldown > 0) {
               --this.globalCooldown;
            }

            if (this.shieldCooldown > 0) {
               --this.shieldCooldown;
            }

            if (this.magmaAssaultCooldown > 0) {
               --this.magmaAssaultCooldown;
            }

            if (this.isPerformingAction) {
               ++this.actionTick;
               this.handleActionFrame();
            } else {
               if (target != null) {
                  double dist = (double)this.distanceTo(target);
                  float healthPct = this.getHealth() / this.getMaxHealth();
                  if (healthPct <= 0.5F) {
                     if (dist > 2.5D && dist < 40.0D) {
                        this.getMoveControl().setWantedPosition(target.getX(), target.getY() + 0.5D, target.getZ(), 3.0D);
                     }
                  } else if (dist > 5.0D && dist < 40.0D) {
                     this.getMoveControl().setWantedPosition(target.getX(), target.getY() + (double)target.getEyeHeight() + 1.5D, target.getZ(), 2.5D);
                  }
               }

               if (this.globalCooldown <= 0 && target != null && (double)this.distanceTo(target) < 30.0D) {
                  this.decideNextAttack(target);
               }
            }

         }
      }
   }

   private void decideNextAttack(LivingEntity target) {
      double distance = (double)this.distanceTo(target);
      int ultiCharge = this.entityData.get(DATA_FGAultimateCharge);
      if (ultiCharge >= 100) {
         this.startAction("ultimate_beam_prep", "empty");
         this.entityData.set(DATA_FGAultimateCharge, 0);
      } else if (this.getHealth() < this.getMaxHealth() * 0.5F && this.entityData.get(DATA_SHIELD) <= 0.0F && this.shieldCooldown <= 0 && Math.random() < (double)0.1F) {
         this.startAction("shield_cast", "Invocation");
      } else {
         if (this.magmaAssaultCooldown <= 0 && !this.lastAttackChoice.equals("magma_assault_start") && target != null) {
            int magRand = (int)(Math.random() * 100.0D) + 1;
            if (magRand <= 20) {
               this.magmaAssaultCooldown = 400;
               this.lastAttackChoice = "magma_assault_start";
               this.startAction("magma_assault_start", "startmagmaassault");
               return;
            }
         }

         boolean tornadoExists = !this.level().getEntitiesOfClass(FireTornadoFGAEntity.class, this.getBoundingBox().inflate(100.0D)).isEmpty();
         boolean canInvokeMeteors = true;
         String nextAction = "none";
         String anim = "empty";
         int rand = (int)(Math.random() * 100.0D) + 1;
         if (distance <= 8.0D) {
            if (rand <= 30 && !this.lastAttackChoice.equals("atk1")) {
               nextAction = "atk1";
               anim = "atk1";
            } else if (rand <= 60 && !this.lastAttackChoice.equals("dive_bomb_start")) {
               nextAction = "dive_bomb_start";
               anim = "startuppingandattack";
            } else if (rand <= 80 && !this.lastAttackChoice.equals("absorb_repel")) {
               nextAction = "absorb_repel";
               anim = "specialrotate";
            } else {
               nextAction = "repel_up";
               anim = "upping";
            }
         } else if (rand <= 10 && !this.lastAttackChoice.equals("fireball")) {
            nextAction = "fireball";
            anim = "gargoylefireball";
         } else if (rand <= 20 && !this.lastAttackChoice.equals("fireball_triple")) {
            nextAction = "fireball_triple";
            anim = "gargoylefireball";
         } else if (rand <= 30 && !this.lastAttackChoice.equals("fireball_shotgun")) {
            nextAction = "fireball_shotgun";
            anim = "gargoylefireball";
         } else if (rand <= 55 && !this.lastAttackChoice.equals("tornado_summon") && !tornadoExists) {
            nextAction = "tornado_summon";
            anim = "Invocation";
         } else if (rand <= 70 && !this.lastAttackChoice.equals("meteor_shower")) {
            nextAction = "meteor_shower";
            anim = "Invocation";
         } else if (rand <= 80 && canInvokeMeteors && !this.lastAttackChoice.equals("meteor_invocation")) {
            nextAction = "meteor_invocation";
            anim = "Invocation2";
         } else {
            nextAction = "dive_bomb_start";
            anim = "startuppingandattack";
         }

         if (!nextAction.equals("none")) {
            this.lastAttackChoice = nextAction;
            this.startAction(nextAction, anim);
         }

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

   private boolean isValidTarget(Entity e) {
      return e.isAlive() && !(e instanceof FireGargoyleEntity) && !(e instanceof FireTornadoFGAEntity) && !(e instanceof AFGmeteorEntity) && !(e instanceof MagmaGargoyleBallEntity) && !(e instanceof AncientFlameCircleEntity) && e.getType() != EiEntities.FGA_MAGMA_BEAM.get();
   }

   private void forceLookAtTarget(Vec3 pos) {
      if (pos != null) {
         double dX = pos.x - this.getX();
         double dZ = pos.z - this.getZ();
         double dY = pos.y - (this.getY() + (double)this.getEyeHeight());
         float yaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
         float pitch = (float)(-(Math.atan2(dY, Math.sqrt(dX * dX + dZ * dZ)) * (180D / Math.PI)));
         this.setYRot(yaw);
         this.yRotO = yaw;
         this.yBodyRot = yaw;
         this.yBodyRotO = yaw;
         this.yHeadRot = yaw;
         this.yHeadRotO = yaw;
         this.setXRot(pitch);
         this.xRotO = pitch;
         this.getLookControl().setLookAt(pos.x, pos.y, pos.z, 360.0F, 360.0F);
      }

   }

   private void handleActionFrame() {
      LivingEntity target = this.getTarget();
      Level world = this.level();
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      switch (this.currentAction) {
         case "magma_assault_start":
            if (this.actionTick == 1) {
               this.playModSound("fgcasting", 3.5F, 0.9F);
               this.lockedTargetPos = target != null ? target.position() : null;
               this.lockedDashDir = null;
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.AGRO_FIRE_PARTICLE.get(), x, y + 0.2D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (this.actionTick <= 15) {
               this.setDeltaMovement(0.0D, 0.8D, 0.0D);
               if (target != null) {
                  this.forceLookAtTarget(target.position());
               }
            } else if (this.actionTick <= 30) {
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               if (target != null && (this.actionTick == 16 || this.lockedTargetPos == null)) {
                  this.lockedTargetPos = target.position();
               }

               if (this.actionTick >= 20 && world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;

                  for(int i = 0; i < 6; ++i) {
                     double angle = Math.random() * 2.0D * Math.PI;
                     double radius = 3.0D + Math.random() * 2.0D;
                     double px = x + Math.cos(angle) * radius;
                     double py = y + (Math.random() - 0.5D) * 4.0D;
                     double pz = z + Math.sin(angle) * radius;
                     double dx = (x - px) * 0.15D;
                     double dy = (y + (double)(this.getBbHeight() / 2.0F) - py) * 0.15D;
                     double dz = (z - pz) * 0.15D;
                     sLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 0, dx, dy, dz, 1.0D);
                  }
               }
            }

            if (this.actionTick >= 30) {
               this.lockedDashDir = null;
               this.startAction("magma_assault_loop", "loopmagmaassault");
            }
            break;
         case "magma_assault_loop":
            if (this.actionTick == 1) {
               this.playModSound("fgwhoosmovement", 4.0F, 0.6F);
               Vec3 dashTarget = this.lockedTargetPos != null ? this.lockedTargetPos : (target != null ? target.position() : new Vec3(x, y - 5.0D, z));
               Vec3 rawDir = dashTarget.subtract(this.position());
               if (rawDir.lengthSqr() > 1.0E-4D) {
                  this.lockedDashDir = rawDir.normalize();
               } else {
                  Vec3 lookDir = this.getLookAngle();
                  this.lockedDashDir = lookDir.lengthSqr() > 1.0E-4D ? lookDir.normalize() : new Vec3(0.0D, -1.0D, 0.0D);
               }
            }

            Vec3 dashDir = this.lockedDashDir != null ? this.lockedDashDir : new Vec3(0.0D, -1.0D, 0.0D);
            float dashYaw = (float)(Math.atan2(dashDir.z, dashDir.x) * (180D / Math.PI)) - 90.0F;
            float dashPitch = (float)(-(Math.atan2(dashDir.y, Math.sqrt(dashDir.x * dashDir.x + dashDir.z * dashDir.z)) * (180D / Math.PI)));
            this.setYRot(dashYaw);
            this.yRotO = dashYaw;
            this.yBodyRot = dashYaw;
            this.yBodyRotO = dashYaw;
            this.yHeadRot = dashYaw;
            this.yHeadRotO = dashYaw;
            this.setXRot(dashPitch);
            this.xRotO = dashPitch;
            if (world instanceof ServerLevel sLevel) {
               for(int i = 0; i < 10; ++i) {
                  double theta = Math.random() * 2.0D * Math.PI;
                  double r = 1.5D;
                  sLevel.sendParticles(ParticleTypes.LAVA, x + Math.cos(theta) * r, y + Math.random() * (double)this.getBbHeight(), z + Math.sin(theta) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  sLevel.sendParticles(ParticleTypes.FLAME, x + Math.cos(theta) * r, y + Math.random() * (double)this.getBbHeight(), z + Math.sin(theta) * r, 2, 0.2D, 0.2D, 0.2D, 0.05D);
               }
            }

            AABB dashHitbox = this.getBoundingBox().inflate(1.5D);
            if (this.actionTick > 1) {
               dashHitbox = dashHitbox.minmax(this.getBoundingBox().move(this.xo - x, this.yo - y, this.zo - z).inflate(1.2D));
            }

            boolean hitEntityDuringDash = !world.getEntitiesOfClass(LivingEntity.class, dashHitbox, this::isValidTarget).isEmpty();
            boolean hitSolidBlock = this.actionTick > 1 && (this.onGround() || this.horizontalCollision || this.verticalCollision);
            if (!hitSolidBlock) {
               Vec3 currentCenter = this.getBoundingBox().getCenter();
               Vec3 nextCenter = currentCenter.add(dashDir.scale(0.75D));
               HitResult blockHit = world.clip(new ClipContext(currentCenter, nextCenter, Block.COLLIDER, Fluid.NONE, this));
               if (blockHit.getType() == Type.BLOCK) {
                  hitSolidBlock = true;
               }
            }

            if (!hitEntityDuringDash && !hitSolidBlock) {
               if (this.actionTick > 50) {
                  this.setDeltaMovement(0.0D, 0.0D, 0.0D);
                  this.resetAction();
               } else {
                  this.setDeltaMovement(dashDir.x * 3.5D, dashDir.y * 3.5D, dashDir.z * 3.5D);
               }
            } else {
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               this.startAction("magma_assault_end", "endmagmaassault");
            }
            break;
         case "magma_assault_end":
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            if (this.actionTick == 5) {
               this.playModSound("fgdiveonhitfloor", 5.0F, 0.7F);
               this.entityData.set(SCREEN_SHAKE, 50);
               this.puddleX = x;
               this.puddleY = y;
               this.puddleZ = z;
               this.puddleTimer = 100;
               List<LivingEntity> alreadyHit = new ArrayList();
               AABB centerBox = new AABB(x - 6.0D, y - 2.0D, z - 6.0D, x + 6.0D, y + 2.0D, z + 6.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, centerBox, this::isValidTarget)) {
                  Vec3 preAssaultVel = e.getDeltaMovement();
                  if (e.hurt(this.damageSources().mobAttack(this), 35.0F)) {
                     e.setSecondsOnFire(10);
                     this.applyEternalFlameEffect(e, 120, 0);
                     EmberCCManager.applyPostHurtKnockback(this, e, preAssaultVel, 3.0D, 0.4D, EmberCCManager.CCPolicy.IGNORE_CC);
                     alreadyHit.add(e);
                  }
               }

               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.EXPLOSIONDIFERENTPARTICLE.get(), x, y + 0.5D, z, 10, 2.0D, 1.0D, 2.0D, 0.0D);
                  sLevel.sendParticles((SimpleParticleType)EiParticles.SHIELD_FGA.get(), x, y + 1.0D, z, 25, 2.5D, 1.5D, 2.5D, 0.1D);
                  sLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  sLevel.sendParticles(ParticleTypes.LAVA, x, y, z, 60, 3.0D, 1.5D, 3.0D, 0.2D);
                  double[] angles = new double[]{0.0D, 45.0D, 90.0D, 135.0D, 180.0D, 225.0D, 270.0D, 315.0D};

                  for(double ang : angles) {
                     double rad = Math.toRadians(ang);

                     for(double d = 1.0D; d <= 5.0D; d += 0.5D) {
                        double lx = x + Math.cos(rad) * d;
                        double lz = z + Math.sin(rad) * d;
                        sLevel.sendParticles(ParticleTypes.FLAME, lx, y + 0.2D, lz, 5, 0.1D, 0.2D, 0.1D, 0.05D);
                        sLevel.sendParticles(ParticleTypes.LAVA, lx, y + 0.2D, lz, 1, 0.1D, 0.1D, 0.1D, 0.1D);
                        AABB lineBox = new AABB(lx - 1.0D, y - 1.0D, lz - 1.0D, lx + 1.0D, y + 2.0D, lz + 1.0D);

                        for(LivingEntity le : world.getEntitiesOfClass(LivingEntity.class, lineBox, this::isValidTarget)) {
                           if (!alreadyHit.contains(le) && le.hurt(this.damageSources().mobAttack(this), 10.0F)) {
                              le.setSecondsOnFire(10);
                              this.applyEternalFlameEffect(le, 120, 0);
                              alreadyHit.add(le);
                           }
                        }
                     }
                  }
               }
            }

            if (this.actionTick >= 15) {
               this.resetAction();
            }
            break;
         case "shield_cast":
            if (this.actionTick == 1) {
               this.playModSound("fgcasting", 3.0F, 1.0F);
            }

            if (this.actionTick == 25) {
               this.entityData.set(DATA_SHIELD, this.getMaxHealth() * 0.15F);
               this.entityData.set(DATA_SHIELD_TIMER, 600);
               this.shieldCooldown = 1000;
            }

            if (this.actionTick >= 50) {
               this.resetAction();
            }
            break;
         case "atk1":
            if (this.actionTick == 1) {
               this.playModSound("fgwhoosmovement", 3.0F, 1.0F);
            }

            if (this.actionTick < 12 && target != null) {
               this.forceLookAtTarget(target.position());
               if ((double)this.distanceTo(target) > 3.0D) {
                  Vec3 dir = target.position().subtract(this.position()).normalize();
                  this.setDeltaMovement(dir.x * 1.5D, dir.y * 1.5D, dir.z * 1.5D);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles(ParticleTypes.CLOUD, x, y + (double)(this.getBbHeight() / 2.0F), z, 5, 0.5D, 0.5D, 0.5D, 0.05D);
                  if (this.actionTick >= 10) {
                     Vec3 look = this.getLookAngle();
                     sLevel.sendParticles((SimpleParticleType)EiParticles.WHOOSH_FG_PARTICLE.get(), x - look.x * 1.5D, y + (double)(this.getBbHeight() / 2.0F), z - look.z * 1.5D, 1, 0.2D, 0.2D, 0.2D, 0.0D);
                  }
               }
            }

            if (this.actionTick == 13) {
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               if (target != null && (double)this.distanceTo(target) <= 6.0D) {
                  Vec3 preAtk1Vel = target.getDeltaMovement();
                  if (this.applyDamageAndBurn(target, 20.0F, 8)) {
                     EmberCCManager.applyPostHurtKnockback(this, target, preAtk1Vel, 1.12D, 0.4D, EmberCCManager.CCPolicy.IGNORE_CC);
                  }
               }
            }

            if (this.actionTick >= 35) {
               this.resetAction();
            }
            break;
         case "dive_bomb_start":
            if (this.actionTick == 1) {
               this.playModSound("fgwhoosmovement", 3.0F, 1.0F);
               this.lockedTargetPos = target != null ? target.position() : null;
               this.lockedDashDir = null;
            }

            if (this.actionTick < 30) {
               if (this.actionTick > 10) {
                  this.setDeltaMovement(0.0D, 0.9D, 0.0D);
               }

               if (target != null) {
                  this.lockedTargetPos = target.position();
                  this.forceLookAtTarget(this.lockedTargetPos);
               }

               if (this.actionTick == 15 && world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.AGRO_FIRE_PARTICLE.get(), x, y + 0.2D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (this.actionTick >= 30) {
               if (target != null) {
                  this.lockedTargetPos = target.position();
                  this.forceLookAtTarget(this.lockedTargetPos);
               }

               this.startAction("dive_bomb_loop", "loopuppingandattack");
            }
            break;
         case "dive_bomb_loop":
            if (this.actionTick == 1) {
               this.playModSound("fgwhoosmovement", 3.5F, 0.8F);
               Vec3 diveTarget = this.lockedTargetPos != null ? this.lockedTargetPos : (target != null ? target.position() : null);
               if (diveTarget != null) {
                  this.forceLookAtTarget(diveTarget);
                  Vec3 dir = diveTarget.subtract(this.position());
                  if (dir.lengthSqr() > 1.0E-4D) {
                     Vec3 normDir = dir.normalize();
                     this.lockedDashDir = new Vec3(normDir.x * 1.8D, -1.5D, normDir.z * 1.8D);
                  } else {
                     this.lockedDashDir = new Vec3(0.0D, -1.5D, 0.0D);
                  }
               } else {
                  this.lockedDashDir = new Vec3(0.0D, -1.5D, 0.0D);
               }
            }

            if (this.lockedDashDir != null) {
               this.setDeltaMovement(this.lockedDashDir);
            } else {
               this.setDeltaMovement(0.0D, -1.5D, 0.0D);
            }

            if (world instanceof ServerLevel sLevel) {
               sLevel.sendParticles(ParticleTypes.CLOUD, x, y + 1.0D, z, 3, 0.5D, 0.5D, 0.5D, 0.0D);
               Vec3 look = this.getLookAngle();
               sLevel.sendParticles((SimpleParticleType)EiParticles.WHOOSH_FG_PARTICLE.get(), x - look.x * 2.0D, y + 1.0D, z - look.z * 2.0D, 1, 0.2D, 0.2D, 0.2D, 0.0D);
            }

            if (this.onGround() || this.actionTick > 60) {
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               this.startAction("dive_bomb_end", "enduppingandattack");
            }
            break;
         case "dive_bomb_end":
            if (this.actionTick == 1) {
               this.playModSound("fgdiveonhitfloor", 4.0F, 1.0F);
               this.entityData.set(SCREEN_SHAKE, 35);
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               AABB aabb = new AABB(x - 5.0D, y - 2.0D, z - 5.0D, x + 5.0D, y + 2.0D, z + 5.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, aabb, this::isValidTarget)) {
                  Vec3 preDiveVel = e.getDeltaMovement();
                  if (this.applyDamageAndBurn(e, 30.0F, 8)) {
                     EmberCCManager.applyPostHurtKnockback(this, e, preDiveVel, 1.05D, 0.4D, EmberCCManager.CCPolicy.IGNORE_CC);
                  }
               }

               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 10, 1.5D, 0.5D, 1.5D, 0.0D);
               }
            }

            if (this.actionTick >= 23) {
               this.resetAction();
            }
            break;
         case "repel_up":
            if (this.actionTick == 1) {
               this.playModSound("fgwhoosmovement", 3.0F, 1.0F);
            }

            if (this.actionTick < 10) {
               this.setDeltaMovement(0.0D, 0.6D, 0.0D);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles(ParticleTypes.CLOUD, x, y, z, 8, 1.0D, 0.2D, 1.0D, 0.05D);
               }
            }

            if (this.actionTick == 5) {
               AABB aabb = new AABB(x - 4.0D, y - 3.0D, z - 4.0D, x + 4.0D, y + 3.0D, z + 4.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, aabb, this::isValidTarget)) {
                  double dX = e.getX() - x;
                  double dZ = e.getZ() - z;
                  double horizStrength = Math.hypot(dX, dZ) * 0.7D;
                  EmberCCManager.applyDirectionalPush(this, e, dX, dZ, horizStrength, 0.7D, EmberCCManager.VelocityMode.ADD, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
               }
            }

            if (this.actionTick >= 15) {
               this.resetAction();
            }
            break;
         case "absorb_repel":
            if (this.actionTick == 1) {
               this.playModSound("fgwhoosmovement", 3.0F, 1.0F);
            }

            if (this.actionTick >= 1 && this.actionTick <= 10 && world instanceof ServerLevel sLevel) {
               for(int i = 0; i < 5; ++i) {
                  double angle = (double)(this.actionTick * 30 + i * 72) * (Math.PI / 180D);
                  double radius = 3.0D;
                  double px = x + Math.cos(angle) * radius;
                  double pz = z + Math.sin(angle) * radius;
                  sLevel.sendParticles(ParticleTypes.CLOUD, px, y + 0.5D, pz, 1, 0.2D, 0.5D, 0.2D, 0.05D);
                  if (this.actionTick == 10) {
                     sLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, px, y + 1.0D, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  }
               }
            }

            if (this.actionTick >= 1 && this.actionTick <= 6) {
               AABB aabb = new AABB(x - 6.0D, y - 4.0D, z - 6.0D, x + 6.0D, y + 4.0D, z + 6.0D);
               Vec3 bossPos = new Vec3(x, y, z);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, aabb, this::isValidTarget)) {
                  EmberCCManager.applyPullTowards3D(this, e, bossPos, 0.15D, true, false, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC);
               }
            }

            if (this.actionTick == 10) {
               AABB aabb = new AABB(x - 6.0D, y - 4.0D, z - 6.0D, x + 6.0D, y + 4.0D, z + 6.0D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, aabb, this::isValidTarget)) {
                  Vec3 preRepelVel = e.getDeltaMovement();
                  if (e.hurt(this.damageSources().mobAttack(this), 10.0F)) {
                     e.setDeltaMovement(preRepelVel);
                     e.hurtMarked = true;
                  }

                  double dX = e.getX() - x;
                  double dZ = e.getZ() - z;
                  double horizStrength = Math.hypot(dX, dZ) * 1.12D;
                  EmberCCManager.applyDirectionalPush(this, e, dX, dZ, horizStrength, 1.2D, EmberCCManager.VelocityMode.ADD, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
               }
            }

            if (this.actionTick >= 30) {
               this.resetAction();
            }
            break;
         case "fireball":
            if (this.actionTick < 12 && target != null) {
               this.forceLookAtTarget(target.position());
               if (this.actionTick == 5 && world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.AGRO_FIRE_PARTICLE.get(), x, y + 0.2D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (this.actionTick == 12) {
               this.playModSound("fgmagmaball", 3.0F, 1.0F);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  if (target != null) {
                     Entity _pm7 = ((EntityType)EiEntities.MAGMA_GARGOYLE_BALL.get()).spawn(sLevel, BlockPos.containing(x, y + 1.5D, z), MobSpawnType.MOB_SUMMONED);
                     if (_pm7 != null) {
                        Vec3 shootVec = target.position().add(0.0D, (double)(target.getBbHeight() / 2.0F), 0.0D).subtract(x, y + 1.5D, z).normalize().scale(1.5D);
                        _pm7.setDeltaMovement(shootVec);
                     }
                  }
               }
            }

            if (this.actionTick >= 25) {
               this.resetAction();
            }
            break;
         case "fireball_triple":
            if (this.actionTick < 12 && target != null) {
               this.forceLookAtTarget(target.position());
               if (this.actionTick == 5 && world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.AGRO_FIRE_PARTICLE.get(), x, y + 0.2D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (this.actionTick == 12) {
               this.playModSound("fgmagmaball", 3.0F, 1.0F);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  if (target != null) {
                     Vec3 baseDir = target.position().add(0.0D, (double)(target.getBbHeight() / 2.0F), 0.0D).subtract(x, y + 1.5D, z).normalize();

                     for(int i = -1; i <= 1; ++i) {
                        Entity _pm8 = ((EntityType)EiEntities.MAGMA_GARGOYLE_BALL.get()).spawn(sLevel, BlockPos.containing(x, y + 1.5D, z), MobSpawnType.MOB_SUMMONED);
                        if (_pm8 != null) {
                           double angle = (double)i * Math.toRadians(15.0D);
                           double nx = baseDir.x * Math.cos(angle) - baseDir.z * Math.sin(angle);
                           double nz = baseDir.x * Math.sin(angle) + baseDir.z * Math.cos(angle);
                           _pm8.setDeltaMovement((new Vec3(nx, baseDir.y, nz)).scale(1.5D));
                        }
                     }
                  }
               }
            }

            if (this.actionTick >= 25) {
               this.resetAction();
            }
            break;
         case "fireball_shotgun":
            if (this.actionTick < 12 && target != null) {
               this.forceLookAtTarget(target.position());
               if (this.actionTick == 5 && world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.AGRO_FIRE_PARTICLE.get(), x, y + 0.2D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
               }
            }

            if (this.actionTick == 12) {
               this.playModSound("fgmagmaball", 3.5F, 0.8F);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  if (target != null) {
                     Vec3 baseDir = target.position().add(0.0D, (double)(target.getBbHeight() / 2.0F), 0.0D).subtract(x, y + 1.5D, z).normalize();

                     for(int i = 0; i < 5; ++i) {
                        Entity fireball = ((EntityType)EiEntities.MAGMA_GARGOYLE_BALL.get()).spawn(sLevel, BlockPos.containing(x, y + 1.5D, z), MobSpawnType.MOB_SUMMONED);
                        if (fireball != null) {
                           double spreadX = (Math.random() - 0.5D) * 0.5D;
                           double spreadY = (Math.random() - 0.5D) * 0.5D;
                           double spreadZ = (Math.random() - 0.5D) * 0.5D;
                           fireball.setDeltaMovement(baseDir.add(spreadX, spreadY, spreadZ).normalize().scale(1.2D));
                        }
                     }
                  }
               }
            }

            if (this.actionTick >= 25) {
               this.resetAction();
            }
            break;
         case "tornado_summon":
            if (this.actionTick == 1) {
               this.playModSound("fgcasting", 3.0F, 1.0F);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  double spawnX = x;
                  double spawnY = y;
                  double spawnZ = z;
                  AABB searchBox = this.getBoundingBox().inflate(40.0D);
                  List<Player> nearbyPlayers = sLevel.getEntitiesOfClass(Player.class, searchBox);
                  Player secondaryTarget = null;

                  for(Player p : nearbyPlayers) {
                     if (p.isAlive() && !p.isCreative() && !p.isSpectator() && p != target) {
                        secondaryTarget = p;
                        break;
                     }
                  }

                  LivingEntity chosenTarget = (LivingEntity)(secondaryTarget != null ? secondaryTarget : target);
                  if (chosenTarget != null) {
                     double offsetAngle = Math.random() * 2.0D * Math.PI;
                     double distance = 8.0D + Math.random() * 4.0D;
                     spawnX = chosenTarget.getX() + Math.cos(offsetAngle) * distance;
                     spawnY = chosenTarget.getY();
                     spawnZ = chosenTarget.getZ() + Math.sin(offsetAngle) * distance;
                  }

                  BlockPos groundPos;
                  for(groundPos = BlockPos.containing(spawnX, spawnY, spawnZ); world.getBlockState(groundPos.below()).isAir() && groundPos.getY() > -60; groundPos = groundPos.below()) {
                  }

                  this.tornadoSpawnX = (double)groundPos.getX() + 0.5D;
                  this.tornadoSpawnY = (double)groundPos.getY();
                  this.tornadoSpawnZ = (double)groundPos.getZ() + 0.5D;
               }
            }

            if (this.actionTick < 25 && world instanceof ServerLevel sLevel) {
               double radius = 1.5D;
               double angle = (double)(this.actionTick * 20) * (Math.PI / 180D);
               double px = x + Math.cos(angle) * radius;
               double pz = z + Math.sin(angle) * radius;
               sLevel.sendParticles(ParticleTypes.FLAME, px, y + 0.5D, pz, 2, 0.1D, 0.5D, 0.1D, 0.05D);
               sLevel.sendParticles(ParticleTypes.LAVA, this.tornadoSpawnX, this.tornadoSpawnY + 0.1D, this.tornadoSpawnZ, 1, 0.3D, 0.0D, 0.3D, 0.0D);
               sLevel.sendParticles(ParticleTypes.FLAME, this.tornadoSpawnX, this.tornadoSpawnY + 0.5D, this.tornadoSpawnZ, 3, 0.5D, 0.5D, 0.5D, 0.05D);
               sLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.tornadoSpawnX, this.tornadoSpawnY + 0.5D, this.tornadoSpawnZ, 2, 0.4D, 0.5D, 0.4D, 0.02D);
            }

            if (this.actionTick == 25 && world instanceof ServerLevel sLevel) {
               ((EntityType)EiEntities.FIRE_TORNADO_FGA.get()).spawn(sLevel, BlockPos.containing(this.tornadoSpawnX, this.tornadoSpawnY, this.tornadoSpawnZ), MobSpawnType.MOB_SUMMONED);
            }

            if (this.actionTick >= 50) {
               this.resetAction();
            }
            break;
         case "meteor_shower":
            if (this.actionTick == 1) {
               this.playModSound("fgcasting", 3.0F, 1.0F);
            }

            if (this.actionTick < 25 && world instanceof ServerLevel sLevel) {
               sLevel.sendParticles(ParticleTypes.LAVA, x + (Math.random() - 0.5D) * 3.0D, y + 2.0D, z + (Math.random() - 0.5D) * 3.0D, 1, 0.0D, 0.5D, 0.0D, 0.1D);
               if (this.actionTick % 3 == 0) {
                  sLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 2.0D, z, 3, 0.8D, 0.2D, 0.8D, 0.05D);
               }
            }

            if (this.actionTick == 25) {
               this.entityData.set(SCREEN_SHAKE, 10);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  int meteorsAmount = 10 + (int)(Math.random() * 6.0D);
                  List<Vec3> spawnedPositions = new ArrayList();

                  for(int i = 0; i < meteorsAmount; ++i) {
                     double offsetX = 0.0D;
                     double offsetY = 0.0D;
                     double offsetZ = 0.0D;
                     boolean validPos = false;

                     for(int attempt = 0; attempt < 15; ++attempt) {
                        offsetX = x + (Math.random() - 0.5D) * 48.0D;
                        offsetZ = z + (Math.random() - 0.5D) * 48.0D;
                        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos(offsetX, y, offsetZ);
                        if (!sLevel.getBlockState(mutPos).isAir() && !sLevel.getBlockState(mutPos).canBeReplaced()) {
                           validPos = false;
                        } else {
                           int highestAirY = mutPos.getY();

                           for(int h = 1; h < 45; ++h) {
                              mutPos.setY((int)y + h);
                              if (!sLevel.getBlockState(mutPos).isAir() && !sLevel.getBlockState(mutPos).canBeReplaced()) {
                                 break;
                              }

                              highestAirY = mutPos.getY();
                           }

                           offsetY = (double)highestAirY - 2.5D;
                           validPos = true;

                           for(Vec3 p : spawnedPositions) {
                              if (p.distanceToSqr(offsetX, offsetY, offsetZ) < 4.0D) {
                                 validPos = false;
                                 break;
                              }
                           }

                           if (validPos) {
                              break;
                           }
                        }
                     }

                     if (validPos) {
                        spawnedPositions.add(new Vec3(offsetX, offsetY, offsetZ));
                        ((EntityType)EiEntities.AF_GMETEOR.get()).spawn(sLevel, BlockPos.containing(offsetX, offsetY, offsetZ), MobSpawnType.MOB_SUMMONED);
                     }
                  }
               }
            }

            if (this.actionTick >= 50) {
               this.resetAction();
            }
            break;
         case "meteor_invocation":
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            if (this.actionTick == 1) {
               this.playModSound("fgshieldblock", 3.0F, 1.0F);
               this.entityData.set(SCREEN_SHAKE, 10);
            }

            if (this.actionTick == 60) {
               this.setAnimation("empty");
               this.animationprocedure = "empty";
            }

            if (target != null) {
               this.forceLookAtTarget(target.position());
            }

            float bossYaw = (float)Math.toRadians((double)this.getYRot());
            double[][] offsets = new double[][]{{10.0D, 5.0D, -4.0D}, {5.0D, 8.0D, -6.0D}, {0.0D, 11.0D, -8.0D}, {-5.0D, 8.0D, -6.0D}, {-10.0D, 5.0D, -4.0D}};
            if (world instanceof ServerLevel sLevel) {
               for(int i = 0; i < offsets.length; ++i) {
                  double nx = offsets[i][0] * Math.cos((double)bossYaw) - offsets[i][2] * Math.sin((double)bossYaw);
                  double nz = offsets[i][0] * Math.sin((double)bossYaw) + offsets[i][2] * Math.cos((double)bossYaw);
                  double desiredHeight = offsets[i][1];
                  BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos(x + nx, y, z + nz);
                  double finalYOffset = 0.0D;

                  for(int h = 1; (double)h <= desiredHeight; ++h) {
                     mutPos.setY((int)y + h);
                     if (!sLevel.getBlockState(mutPos).isAir() && !sLevel.getBlockState(mutPos).canBeReplaced()) {
                        finalYOffset = Math.max(0.0D, (double)h - 1.5D);
                        break;
                     }

                     finalYOffset = (double)h;
                  }

                  offsets[i][1] = finalYOffset;
               }

               for(int i = 0; i < offsets.length; ++i) {
                  int spawnTick = 0;
                  if (i == 2) {
                     spawnTick = 20;
                  } else if (i != 1 && i != 3) {
                     if (i == 0 || i == 4) {
                        spawnTick = 50;
                     }
                  } else {
                     spawnTick = 35;
                  }

                  double nx = offsets[i][0] * Math.cos((double)bossYaw) - offsets[i][2] * Math.sin((double)bossYaw);
                  double nz = offsets[i][0] * Math.sin((double)bossYaw) + offsets[i][2] * Math.cos((double)bossYaw);
                  if (this.actionTick > 1 && this.actionTick < spawnTick) {
                     sLevel.sendParticles(ParticleTypes.FLAME, x + nx, y + offsets[i][1], z + nz, 3, 0.2D, 0.2D, 0.2D, 0.05D);
                     sLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + nx, y + offsets[i][1], z + nz, 1, 0.1D, 0.1D, 0.1D, 0.02D);
                  }

                  if (this.actionTick == spawnTick) {
                     sLevel.playSound((Player)null, x + nx, y + offsets[i][1], z + nz, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.8F);
                     Entity circle = ((EntityType)EiEntities.ANCIENT_FLAME_CIRCLE.get()).spawn(sLevel, BlockPos.containing(x + nx, y + offsets[i][1], z + nz), MobSpawnType.MOB_SUMMONED);
                     if (circle != null && target != null) {
                        double dX = target.getX() - circle.getX();
                        double dY = target.getY() + (double)(target.getBbHeight() / 2.0F) - circle.getY();
                        double dZ = target.getZ() - circle.getZ();
                        float cYaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
                        float cPitch = (float)(-(Math.atan2(dY, Math.sqrt(dX * dX + dZ * dZ)) * (180D / Math.PI)));
                        circle.setYRot(cYaw);
                        circle.setXRot(cPitch);
                     }
                  }
               }
            }

            if (this.actionTick >= 110) {
               this.resetAction();
            }
            break;
         case "ultimate_beam_prep":
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            if (this.actionTick == 1) {
               this.playModSound("fgcasting", 4.0F, 1.3F);
               if (world instanceof ServerLevel) {
                  ServerLevel sLevel = (ServerLevel)world;
                  sLevel.sendParticles((SimpleParticleType)EiParticles.AGRO_FIRE_PARTICLE.get(), x, y + (double)this.getBbHeight() / 2.0D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                  sLevel.sendParticles(ParticleTypes.LAVA, x, y + (double)this.getBbHeight() / 2.0D, z, 15, 1.0D, 1.0D, 1.0D, 0.1D);
               }
            }

            if (target != null && target.isAlive()) {
               double dX = target.getX() - this.getX();
               double dZ = target.getZ() - this.getZ();
               float yaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
               this.setYRot(yaw);
               this.yRotO = yaw;
               this.yBodyRot = yaw;
               this.yHeadRot = yaw;
            }

            if (this.actionTick <= 30 && world instanceof ServerLevel sLevel) {
               double progress = (double)(this.actionTick - 1) / 29.0D;
               double currentRadius = 4.5D - 3.7D * progress;
               double centerY = y + (double)this.getBbHeight() * 0.55D;
               double baseAngle = (double)this.actionTick * 0.35D;
               int vortexPoints = 8;

               for(int i = 0; i < vortexPoints; ++i) {
                  double angle = baseAngle + (double)i * ((Math.PI * 2D) / (double)vortexPoints);
                  double r = currentRadius + (this.random.nextDouble() - 0.5D) * 0.35D * (1.0D - progress * 0.5D);
                  double heightOffset = Math.sin(angle * 2.0D + (double)this.actionTick * 0.25D) * 1.2D * (1.0D - progress * 0.6D);
                  double px = x + Math.cos(angle) * r;
                  double py = centerY + heightOffset;
                  double pz = z + Math.sin(angle) * r;
                  double radialX = x - px;
                  double radialY = centerY - py;
                  double radialZ = z - pz;
                  double tangentX = -Math.sin(angle) * r * 0.35D;
                  double tangentZ = Math.cos(angle) * r * 0.35D;
                  double vx = (radialX + tangentX) * 0.15D;
                  double vy = radialY * 0.15D;
                  double vz = (radialZ + tangentZ) * 0.15D;
                  sLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 0, vx, vy, vz, 1.0D);
               }
            }

            if (this.actionTick >= 30) {
               this.startAction("ultimate_beam_start", "startgargoylefirebean");
            }
            break;
         case "ultimate_beam_start":
            if (this.actionTick == 1) {
               this.playModSound("fgmagmabeam", 5.0F, 1.0F);
               this.getNavigation().stop();
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               this.entityData.set(SCREEN_SHAKE, 40);
            }

            if (target != null && target.isAlive()) {
               double dX = target.getX() - this.getX();
               double dZ = target.getZ() - this.getZ();
               float yaw = (float)(Math.atan2(dZ, dX) * (180D / Math.PI)) - 90.0F;
               this.setYRot(yaw);
               this.yRotO = yaw;
               this.yBodyRot = yaw;
               this.yHeadRot = yaw;
            }

            if (this.actionTick >= 15) {
               this.startAction("ultimate_beam_loop", "loopgargoylefirebean");
            }
            break;
         case "ultimate_beam_loop":
            if (target != null && target.isAlive()) {
               this.getNavigation().stop();
               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               this.executeUltimateBeam(world, x, y, z);
               if (this.actionTick >= 80) {
                  this.clearBeamEntities();
                  this.startAction("ultimate_beam_end", "endgargoylefirebean");
               }
            } else {
               this.clearBeamEntities();
               this.startAction("ultimate_beam_end", "endgargoylefirebean");
            }
            break;
         case "ultimate_beam_end":
            if (this.actionTick >= 20) {
               this.resetAction();
            }
      }

   }

   private void executeUltimateBeam(Level world, double x, double y, double z) {
      LivingEntity target = this.getTarget();
      if (target != null && target.isAlive()) {
         Vec3 targetPos = target.position().add(0.0D, (double)(target.getBbHeight() / 2.0F), 0.0D);
         double heightOffset = (double)this.getEyeHeight() - 0.6D;
         Vec3 eyeVec = new Vec3(this.getX(), this.getY() + heightOffset, this.getZ());
         Vec3 dir = targetPos.subtract(eyeVec).normalize();
         Vec3 actualStart = eyeVec.add(dir.scale(1.0D));
         float beamYaw = (float)(Math.atan2(dir.z, dir.x) * (180D / Math.PI)) - 90.0F;
         float beamPitch = (float)(-(Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * (180D / Math.PI)));
         this.setYRot(beamYaw);
         this.yRotO = beamYaw;
         this.yBodyRot = beamYaw;
         this.yBodyRotO = beamYaw;
         this.yHeadRot = beamYaw;
         this.yHeadRotO = beamYaw;
         this.setXRot(beamPitch);
         this.xRotO = beamPitch;
         HitResult hitResult = world.clip(new ClipContext(actualStart, actualStart.add(dir.scale(64.0D)), Block.COLLIDER, Fluid.NONE, this));
         double hitDistance = hitResult.getLocation().distanceTo(actualStart);
         if (world instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)world;
            sLevel.sendParticles(ParticleTypes.FLAME, actualStart.x, actualStart.y, actualStart.z, 8, 0.3D, 0.3D, 0.3D, 0.05D);
            sLevel.sendParticles(ParticleTypes.LARGE_SMOKE, actualStart.x, actualStart.y, actualStart.z, 2, 0.1D, 0.1D, 0.1D, 0.0D);
            if (this.actionTick % 5 == 0) {
               Vec3 hitLoc = hitResult.getLocation();
               sLevel.sendParticles((SimpleParticleType)EiParticles.EXPLOSIONDIFERENTPARTICLE.get(), hitLoc.x, hitLoc.y, hitLoc.z, 2, 0.5D, 0.5D, 0.5D, 0.0D);
               sLevel.playSound((Player)null, hitLoc.x, hitLoc.y, hitLoc.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.5F, 0.5F);
            }

            this.activeBeamEntities.removeIf(Entity::isRemoved);
            if (this.activeBeamEntities.isEmpty()) {
               Entity _pm9 = ((EntityType)EiEntities.FGA_MAGMA_BEAM.get()).spawn(sLevel, BlockPos.containing(actualStart.x, actualStart.y, actualStart.z), MobSpawnType.MOB_SUMMONED);
               if (_pm9 != null) {
                  _pm9.setYRot(beamYaw);
                  _pm9.setXRot(beamPitch);
                  _pm9.yRotO = beamYaw;
                  _pm9.xRotO = beamPitch;
                  this.activeBeamEntities.add(_pm9);
               }
            }

            if (!this.activeBeamEntities.isEmpty()) {
               Entity beam = (Entity)this.activeBeamEntities.get(0);
               beam.moveTo(actualStart.x, actualStart.y, actualStart.z, beamYaw, beamPitch);
               beam.setDeltaMovement(dir.scale(0.1D));
               if (beam instanceof FGAMagmaBeamEntity) {
                  FGAMagmaBeamEntity myBeam = (FGAMagmaBeamEntity)beam;
                  myBeam.setYRot(beamYaw);
                  myBeam.setXRot(beamPitch);
                  myBeam.yRotO = beamYaw;
                  myBeam.xRotO = beamPitch;
                  myBeam.yBodyRot = beamYaw;
                  myBeam.yBodyRotO = beamYaw;
                  myBeam.yHeadRot = beamYaw;
                  myBeam.yHeadRotO = beamYaw;
                  myBeam.setBeamLength((float)hitDistance + 1.0F);
                  myBeam.setBeamPitch(beamPitch);
               }
            }
         }

         if (this.actionTick % 10 == 0) {
            for(double i = 1.0D; i <= hitDistance; ++i) {
               Vec3 checkPos = actualStart.add(dir.scale(i));
               AABB hitbox = new AABB(checkPos.x - 1.5D, checkPos.y - 1.5D, checkPos.z - 1.5D, checkPos.x + 1.5D, checkPos.y + 1.5D, checkPos.z + 1.5D);

               for(LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, hitbox, this::isValidTarget)) {
                  e.hurt(this.damageSources().mobAttack(this), 30.0F);
                  e.setSecondsOnFire(20);
                  this.applyEternalFlameEffect(e, 100, 1);
               }
            }
         }

      } else {
         this.clearBeamEntities();
         this.resetAction();
      }
   }

   private void clearBeamEntities() {
      for(Entity e : this.activeBeamEntities) {
         if (e != null && !e.isRemoved()) {
            e.discard();
         }
      }

      this.activeBeamEntities.clear();
   }

   private boolean applyDamageAndBurn(LivingEntity target, float damage, int burnSeconds) {
      boolean wasBurning = target.isOnFire();
      if (target.hurt(this.damageSources().mobAttack(this), damage)) {
         target.setSecondsOnFire(burnSeconds);
         if (wasBurning) {
            this.addUltimateCharge(5);
         }

         return true;
      } else {
         return false;
      }
   }

   private void addUltimateCharge(int amount) {
      int current = this.entityData.get(DATA_FGAultimateCharge);
      int newCharge = Math.min(100, current + amount);
      this.entityData.set(DATA_FGAultimateCharge, newCharge);
   }

   private void resetAction() {
      this.clearBeamEntities();
      this.lockedTargetPos = null;
      this.lockedDashDir = null;
      this.isPerformingAction = false;
      this.currentAction = "none";
      this.actionTick = 0;
      this.setAnimation("empty");
      this.animationprocedure = "empty";
      this.globalCooldown = 20;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected PathNavigation createNavigation(Level world) {
      return new FlyingPathNavigation(this, world);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean causeFallDamage(float l, float d, DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public void aiStep() {
      super.aiStep();
      this.setNoGravity(true);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putInt("DataFGAultimateCharge", this.entityData.get(DATA_FGAultimateCharge));
      compound.putFloat("DataShield", this.entityData.get(DATA_SHIELD));
      compound.putInt("DataShieldTimer", this.entityData.get(DATA_SHIELD_TIMER));
      compound.putInt("MaxPlayersSeen", this.maxPlayersSeen);
      compound.putBoolean("RewardsQueuedForThisDeath", this.rewardsQueuedForThisDeath);
      ListTag activeList = new ListTag();

      for(Map.Entry<UUID, Long> entry : this.activeCombatParticipants.entrySet()) {
         if (entry.getKey() != null && entry.getValue() != null) {
            CompoundTag pTag = new CompoundTag();
            pTag.putUUID("PlayerUUID", (UUID)entry.getKey());
            pTag.putLong("LastSeenTime", entry.getValue());
            activeList.add(pTag);
         }
      }

      compound.put("ActiveCombatParticipants", activeList);
      ListTag deceasedList = new ListTag();

      for(Map.Entry<UUID, Long> entry : this.deceasedParticipantsInCurrentAttempt.entrySet()) {
         if (entry.getKey() != null && entry.getValue() != null) {
            CompoundTag dTag = new CompoundTag();
            dTag.putUUID("PlayerUUID", (UUID)entry.getKey());
            dTag.putLong("DeathTime", entry.getValue());
            deceasedList.add(dTag);
         }
      }

      compound.put("DeceasedCombatParticipants", deceasedList);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataFGAultimateCharge")) {
         this.entityData.set(DATA_FGAultimateCharge, compound.getInt("DataFGAultimateCharge"));
      }

      if (compound.contains("DataShield")) {
         this.entityData.set(DATA_SHIELD, compound.getFloat("DataShield"));
      }

      if (compound.contains("DataShieldTimer")) {
         this.entityData.set(DATA_SHIELD_TIMER, compound.getInt("DataShieldTimer"));
      }

      if (compound.contains("MaxPlayersSeen")) {
         this.maxPlayersSeen = compound.getInt("MaxPlayersSeen");
      }

      if (compound.contains("RewardsQueuedForThisDeath")) {
         this.rewardsQueuedForThisDeath = compound.getBoolean("RewardsQueuedForThisDeath");
      }

      this.activeCombatParticipants.clear();
      if (compound.contains("ActiveCombatParticipants", 9)) {
         ListTag activeList = compound.getList("ActiveCombatParticipants", 10);

         for(int i = 0; i < activeList.size(); ++i) {
            CompoundTag pTag = activeList.getCompound(i);
            if (pTag.hasUUID("PlayerUUID")) {
               this.activeCombatParticipants.put(pTag.getUUID("PlayerUUID"), pTag.getLong("LastSeenTime"));
            }
         }
      }

      this.deceasedParticipantsInCurrentAttempt.clear();
      if (compound.contains("DeceasedCombatParticipants", 9)) {
         ListTag deceasedList = compound.getList("DeceasedCombatParticipants", 10);

         for(int i = 0; i < deceasedList.size(); ++i) {
            CompoundTag dTag = deceasedList.getCompound(i);
            if (dTag.hasUUID("PlayerUUID")) {
               this.deceasedParticipantsInCurrentAttempt.put(dTag.getUUID("PlayerUUID"), dTag.getLong("DeathTime"));
            }
         }
      }

      this.purgeBlockedStatusEffects();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.4D).add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.ARMOR, 15.0D).add(Attributes.ARMOR_TOUGHNESS, 3.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 300.0D).add(Attributes.FLYING_SPEED, 0.5D).add((Attribute)EiAttributes.ABSOLUTE_RESISTANCE.get());
   }

   private PlayState movementPredicate(AnimationState event) {
      String networkAnim = (String)this.entityData.get(ANIMATION);
      if (networkAnim != null && !networkAnim.equals("undefined")) {
         this.animationprocedure = networkAnim;
      }

      String anim = this.animationprocedure;
      if (anim.equals("empty")) {
         return this.isDeadOrDying() ? event.setAndContinue(RawAnimation.begin().thenPlay("deadgargo")) : event.setAndContinue(RawAnimation.begin().thenLoop("idlegargoyle"));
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
            String animName = anim.toLowerCase();
            if (animName.contains("loop")) {
               event.getController().setAnimation(RawAnimation.begin().thenLoop(anim));
            } else {
               event.getController().setAnimation(RawAnimation.begin().thenPlay(anim));
            }

            this.prevAnim = anim;
            this.lastSeq = currentSeq;
         }

         return PlayState.CONTINUE;
      }
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel sLevelDeath = (ServerLevel)var2;
            this.queuePendingRewardsOnDefeat(sLevelDeath, (DamageSource)null);
         }
      }

      if (this.deathTime == 40) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel sLevelReward = (ServerLevel)var4;
            this.deliverRewardsForThisBossNow(sLevelReward);
         }

         this.remove(RemovalReason.KILLED);
         this.dropExperience();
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

   public class BossDoNothingGoal extends Goal {
      private final FireGargoyleEntity mob;

      public BossDoNothingGoal(FireGargoyleEntity mob) {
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

   public static final class FireGargoyleRewardSavedData extends SavedData {
      private final Map<String, FireGargoyleEntity.MutablePendingGargoyleReward> pendingRewardsByKey = new ConcurrentHashMap();
      private final Set<String> claimedRewardKeys = ConcurrentHashMap.newKeySet();
      private final Set<UUID> rewardedBossUuids = ConcurrentHashMap.newKeySet();

      public static FireGargoyleEntity.FireGargoyleRewardSavedData load(CompoundTag tag) {
         FireGargoyleEntity.FireGargoyleRewardSavedData data = new FireGargoyleEntity.FireGargoyleRewardSavedData();
         if (tag != null) {
            if (tag.contains("PendingRewards", 9)) {
               ListTag pList = tag.getList("PendingRewards", 10);

               for(int i = 0; i < pList.size(); ++i) {
                  FireGargoyleEntity.MutablePendingGargoyleReward pending = FireGargoyleEntity.MutablePendingGargoyleReward.load(pList.getCompound(i));
                  if (pending != null) {
                     data.pendingRewardsByKey.put(pending.rewardKey, pending);
                     FireGargoyleEntity.PLAYERS_WITH_PENDING_REWARDS.add(pending.playerUuid);
                  }
               }
            }

            if (tag.contains("ClaimedRewardKeys", 9)) {
               ListTag cList = tag.getList("ClaimedRewardKeys", 8);

               for(int i = 0; i < cList.size(); ++i) {
                  String key = cList.getString(i);
                  if (key != null && !key.isEmpty()) {
                     data.claimedRewardKeys.add(key);
                  }
               }
            }

            if (tag.contains("RewardedBossUUIDs", 9)) {
               ListTag bList = tag.getList("RewardedBossUUIDs", 8);

               for(int i = 0; i < bList.size(); ++i) {
                  try {
                     data.rewardedBossUuids.add(UUID.fromString(bList.getString(i)));
                  } catch (Exception var5) {
                  }
               }
            }
         }

         return data;
      }

      public CompoundTag save(CompoundTag tag) {
         ListTag pList = new ListTag();

         for(FireGargoyleEntity.MutablePendingGargoyleReward pending : this.pendingRewardsByKey.values()) {
            if (pending != null && !pending.isFullyDelivered()) {
               pList.add(pending.save());
            }
         }

         tag.put("PendingRewards", pList);
         ListTag cList = new ListTag();

         for(String key : this.claimedRewardKeys) {
            if (key != null && !key.isEmpty()) {
               cList.add(StringTag.valueOf(key));
            }
         }

         tag.put("ClaimedRewardKeys", cList);
         ListTag bList = new ListTag();

         for(UUID bossUuid : this.rewardedBossUuids) {
            if (bossUuid != null) {
               bList.add(StringTag.valueOf(bossUuid.toString()));
            }
         }

         tag.put("RewardedBossUUIDs", bList);
         return tag;
      }

      boolean isBossAlreadyRewarded(UUID bossUuid) {
         return bossUuid != null && this.rewardedBossUuids.contains(bossUuid);
      }

      void markBossRewarded(UUID bossUuid) {
         if (bossUuid != null) {
            this.rewardedBossUuids.add(bossUuid);
            this.setDirty();
         }

      }

      boolean isRewardClaimedOrPending(String rewardKey) {
         return rewardKey != null && (this.claimedRewardKeys.contains(rewardKey) || this.pendingRewardsByKey.containsKey(rewardKey));
      }

      void putPendingReward(FireGargoyleEntity.MutablePendingGargoyleReward reward) {
         if (reward != null && !reward.isFullyDelivered()) {
            this.pendingRewardsByKey.put(reward.rewardKey, reward);
            FireGargoyleEntity.PLAYERS_WITH_PENDING_REWARDS.add(reward.playerUuid);
            this.setDirty();
         }
      }

      Collection<FireGargoyleEntity.MutablePendingGargoyleReward> allPendingRewards() {
         return this.pendingRewardsByKey.values();
      }

      void markRewardFullyDelivered(String rewardKey) {
         if (rewardKey != null) {
            this.pendingRewardsByKey.remove(rewardKey);
            this.claimedRewardKeys.add(rewardKey);
            this.setDirty();
         }
      }
   }

   private static final class MutablePendingGargoyleReward {
      final String rewardKey;
      final UUID playerUuid;
      final String dimensionId;
      final UUID bossUuid;
      int fragmentCount;
      int primordialEmberCount;
      int lesserFlameCount;
      final long createdGameTime;
      final long unlockGameTime;
      boolean unlockedForImmediateDelivery;

      MutablePendingGargoyleReward(String rewardKey, UUID playerUuid, String dimensionId, UUID bossUuid, int fragmentCount, int primordialEmberCount, int lesserFlameCount, long createdGameTime, long unlockGameTime, boolean unlockedForImmediateDelivery) {
         this.rewardKey = rewardKey;
         this.playerUuid = playerUuid;
         this.dimensionId = dimensionId != null && !dimensionId.isEmpty() ? dimensionId : "minecraft:overworld";
         this.bossUuid = bossUuid;
         this.fragmentCount = Math.max(0, fragmentCount);
         this.primordialEmberCount = Math.max(0, primordialEmberCount);
         this.lesserFlameCount = Math.max(0, lesserFlameCount);
         this.createdGameTime = createdGameTime;
         this.unlockGameTime = unlockGameTime;
         this.unlockedForImmediateDelivery = unlockedForImmediateDelivery;
      }

      boolean isFullyDelivered() {
         return this.fragmentCount <= 0 && this.primordialEmberCount <= 0 && this.lesserFlameCount <= 0;
      }

      CompoundTag save() {
         CompoundTag tag = new CompoundTag();
         tag.putString("RewardKey", this.rewardKey);
         tag.putUUID("PlayerUUID", this.playerUuid);
         tag.putString("DimensionId", this.dimensionId);
         if (this.bossUuid != null) {
            tag.putUUID("BossUUID", this.bossUuid);
         }

         tag.putInt("FragmentCount", this.fragmentCount);
         tag.putInt("PrimordialEmberCount", this.primordialEmberCount);
         tag.putInt("LesserFlameCount", this.lesserFlameCount);
         tag.putLong("CreatedTime", this.createdGameTime);
         tag.putLong("UnlockTime", this.unlockGameTime);
         tag.putBoolean("UnlockedImmediate", this.unlockedForImmediateDelivery);
         return tag;
      }

      static FireGargoyleEntity.MutablePendingGargoyleReward load(CompoundTag tag) {
         if (tag != null && tag.hasUUID("PlayerUUID")) {
            String rewardKey = tag.getString("RewardKey");
            if (rewardKey != null && !rewardKey.isEmpty()) {
               UUID playerUuid = tag.getUUID("PlayerUUID");
               String dimensionId = tag.getString("DimensionId");
               UUID bossUuid = tag.hasUUID("BossUUID") ? tag.getUUID("BossUUID") : null;
               int fragments = tag.getInt("FragmentCount");
               int ember = tag.getInt("PrimordialEmberCount");
               int lesser = tag.getInt("LesserFlameCount");
               long created = tag.getLong("CreatedTime");
               long unlock = tag.contains("UnlockTime") ? tag.getLong("UnlockTime") : created + 40L;
               boolean unlockedImmediate = tag.getBoolean("UnlockedImmediate");
               FireGargoyleEntity.MutablePendingGargoyleReward loaded = new FireGargoyleEntity.MutablePendingGargoyleReward(rewardKey, playerUuid, dimensionId, bossUuid, fragments, ember, lesser, created, unlock, unlockedImmediate);
               return loaded.isFullyDelivered() ? null : loaded;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   @EventBusSubscriber
   public static class StatusImmunityEventHandler {
      @SubscribeEvent(
         priority = EventPriority.LOWEST
      )
      public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
         LivingEntity _pm10 = event.getEntity();
         if (_pm10 instanceof FireGargoyleEntity gargoyle) {
            MobEffectInstance instance = event.getEffectInstance();
            if (instance != null && !gargoyle.isBlockedStatusEffect(instance.getEffect())) {
               if (instance.getEffect() == EiMobEffects.CRYO_EFFECT.get()) {
                  event.setResult(Result.ALLOW);
               }
            } else {
               event.setResult(Result.DENY);
            }
         }

      }

      @SubscribeEvent
      public static void onLivingDeath(LivingDeathEvent event) {
         LivingEntity _pm11 = event.getEntity();
         if (_pm11 instanceof ServerPlayer player) {
            if (!player.level().isClientSide()) {
               ServerLevel level = player.serverLevel();
               UUID pUuid = player.getUUID();
               long now = level.getGameTime();
               AABB searchBox = player.getBoundingBox().inflate(160.0D);

               for(FireGargoyleEntity gargoyle : level.getEntitiesOfClass(FireGargoyleEntity.class, searchBox)) {
                  if (gargoyle.isAlive() && gargoyle.activeCombatParticipants.remove(pUuid) != null && !player.isSpectator() && !player.isCreative()) {
                     gargoyle.deceasedParticipantsInCurrentAttempt.put(pUuid, now);
                  }
               }

               return;
            }
         }

      }

      @SubscribeEvent
      public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
         Player var2 = event.getEntity();
         if (var2 instanceof ServerPlayer player) {
            if (!player.level().isClientSide()) {
               FireGargoyleEntity.tryDeliverPendingRewardsForPlayer(player);
               return;
            }
         }

      }

      @SubscribeEvent
      public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
         Player var2 = event.getEntity();
         if (var2 instanceof ServerPlayer player) {
            if (!player.level().isClientSide()) {
               FireGargoyleEntity.tryDeliverPendingRewardsForPlayer(player);
               return;
            }
         }

      }

      @SubscribeEvent
      public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
         if (event.phase == Phase.END) {
            Player var2 = event.player;
            if (var2 instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)var2;
               if (!player.level().isClientSide()) {
                  if (player.tickCount % 20 != 0) {
                     return;
                  }

                  if (!FireGargoyleEntity.PLAYERS_WITH_PENDING_REWARDS.isEmpty() && FireGargoyleEntity.PLAYERS_WITH_PENDING_REWARDS.contains(player.getUUID())) {
                     FireGargoyleEntity.tryDeliverPendingRewardsForPlayer(player);
                     return;
                  }

                  return;
               }
            }
         }

      }

      @SubscribeEvent
      public static void onServerStopped(ServerStoppedEvent event) {
         FireGargoyleEntity.PLAYERS_WITH_PENDING_REWARDS.clear();
         FireGargoyleEntity.LAST_FULL_INVENTORY_NOTICE_TICK.clear();
      }
   }
}
