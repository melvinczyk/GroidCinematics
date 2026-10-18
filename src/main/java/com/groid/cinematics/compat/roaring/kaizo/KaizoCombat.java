package com.groid.cinematics.compat.roaring.kaizo;

import java.lang.reflect.Method;
import java.util.Locale;
import net.mcreator.roaring.entity.BeamEntity;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.mcreator.roaring.entity.BulletEntity;
import net.mcreator.roaring.entity.DarkCrystalEntity;
import net.mcreator.roaring.entity.DarkPrismEntity;
import net.mcreator.roaring.entity.StarCrystalEntity;
import net.mcreator.roaring.entity.StarShardEntity;
import net.mcreator.roaring.init.RoaringModEntities;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.mcreator.roaring.procedures.RoaringKnightOnEntityTickUpdateProcedure;
import net.mcreator.roaring.procedures.RoaringKnightRappidCutAnimationPlayerProcedure;
import net.mcreator.roaring.procedures.RoaringKnightStarWaveProcedure;
import net.mcreator.roaring.procedures.RoaringKnightStopAnimationProcedure;
import net.mcreator.roaring.procedures.RoaringKnightSummonAnimationPlayerProcedure;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public final class KaizoCombat {
   static final String KAIZO_PROJECTILE = "groidKaizoProjectile";
   private static final String KAIZO_EXTRA = "groidKaizoExtra";
   private static final String KAIZO_PROCESSED = "groidKaizoProcessed";
   private static final String KAIZO_PRISM_BLAST = "groidKaizoPrismBlast";
   private static final String RAPID_SECOND_WAVES = "groidKaizoRapidSecondWaves";
   private static final String PHASE_TWO_PROJECTILE_SPEED = "groidKaizoPhaseTwoSpeed";
   private static final int RAPID_SECOND_WAVE_DELAY = 11;
   private static final String[] ACTIVE_FLAGS = new String[]{"crystalBarrageActive", "prismRainActive", "knifeDanceActive", "rappidCutActive", "airCutActive", "homingPrismActive", "starWaveActive", "isSlashing", "preparingStarWave"};
   private static final String[] TIMER_KEYS = new String[]{"crystal_timer", "prismRainTimer", "knifeDanceTimer", "rappidCutTimer", "airCutTimer", "homing_timer", "starWaveTimer", "slash_timer", "starWavePrepTimer"};
   private static final ResourceLocation[] BLADE_TYPES = new ResourceLocation[]{id("roaring_blade"), id("roaring_blade_north"), id("roaring_blade_west"), id("roaring_blade_east"), id("roaring_blade_northeast"), id("roaring_blade_northwest"), id("roaring_blade_southeast"), id("roaring_blade_southwest")};
   private static final ResourceLocation[] QUICK_SLASH_TYPES = new ResourceLocation[]{id("north_to_south_quick_slash"), id("west_to_east_quick_slash"), id("northwest_to_southeast_quick_slash"), id("northeast_to_southwest_quickslash"), id("between_quick_slash_north_to_north_west"), id("between_quick_slash_northwest_to_west"), id("between_quick_slash_west_to_southwest"), id("between_quick_slash_southwest_to_south")};

   private KaizoCombat() {
   }

   static void augmentOriginalAttack(RoaringKnightEntity knight) {
      Level world = knight.level();
      if (world instanceof ServerLevel level) {
         LivingEntity target = knight.getTarget();
         if (target != null) {
            CompoundTag data = knight.getPersistentData();
            if (data.getBoolean("crystalBarrageActive")) {
               int timer = data.getInt("crystal_timer");
               if (timer >= 40 && timer <= 105 && timer % 5 == 0) {
                  spawnCrystalVolley(level, knight, target, 2);
               }
            }

            if (data.getBoolean("prismRainActive")) {
               int timer = data.getInt("prismRainTimer");
               if (timer > 20 && timer < 210 && timer % 4 == 0) {
                  spawnPrism(level, knight, target, 14.0D);
                  spawnPrism(level, knight, target, 18.0D);
               }
            }

            if (data.getBoolean("isSlashing") && data.getInt("slash_timer") == 20) {
               for(int i = 0; i < 3; ++i) {
                  spawnBlade(level, knight, target, (double)i * Math.PI * 2.0D / 3.0D, 2);
               }
            }

         }
      }
   }

   static void tickPhaseTwoAcceleration(RoaringKnightEntity knight) {
      if (KaizoPhase.isPhaseTwo(knight) && !KaizoPhase.suppressesRoaringCombat(knight)) {
         if (KaizoController.consumeExtraStep(knight)) {
            RoaringKnightOnEntityTickUpdateProcedure.execute(knight);
            augmentOriginalAttack(knight);
            maintainOwnedAttacks(knight);
         }

      }
   }

   static void maintainOwnedAttacks(RoaringKnightEntity knight) {
      Level world = knight.level();
      if (world instanceof ServerLevel level) {
         LivingEntity var3 = KaizoController.lastTarget(knight, level);
         processOwnedEntities(level, knight, var3);
         if (var3 != null) {
            tickRapidSecondWaves(level, knight, var3);
            tickKaizoShards(level, knight, var3);
         }

      }
   }

   static void startUltra(RoaringKnightEntity knight) {
      cancelAllOriginalAttacks(knight);
      knight.getPersistentData().putBoolean("isBusy", true);
      RoaringKnightStarWaveProcedure.execute(knight);
   }

   static boolean tickUltra(RoaringKnightEntity knight, int tick) {
      Level world = knight.level();
      if (world instanceof ServerLevel level) {
         LivingEntity var6 = KaizoController.lastTarget(knight, level);
         knight.setDeltaMovement(Vec3.ZERO);
         knight.getPersistentData().putBoolean("isBusy", true);
         if (tick <= 401 && knight.getPersistentData().getBoolean("starWaveActive")) {
            RoaringKnightStarWaveProcedure.tick(knight);
         }

         if (var6 != null && tick <= 200 && tick % 4 == 0) {
            spawnUltraCrystalRing(level, knight, var6, 5, (double)tick * 0.075D, 0.46D);
         } else if (var6 != null && tick <= 400 && tick % 3 == 0) {
            double acceleration = 0.11D + (double)(tick - 200) / 200.0D * 0.17D;
            spawnSwirl(level, knight, var6, tick, acceleration);
         } else if (tick <= 800) {
            if (tick == 401) {
               RoaringKnightSummonAnimationPlayerProcedure.execute(knight);
               level.playSound((Player)null, knight.blockPosition(), sound("entity.knight.summoning_loop"), SoundSource.HOSTILE, 1.4F, 0.8F);
            }

            if (tick == 601) {
               RoaringKnightRappidCutAnimationPlayerProcedure.execute(knight);
            }

            if (var6 != null && tick % 8 == 0) {
               spawnUltraCrystalRing(level, knight, var6, 3, level.random.nextDouble() * Math.PI * 2.0D, 0.72D);
            }

            if (var6 != null && tick % 15 == 0) {
               spawnPrism(level, knight, var6, 20.0D);
               spawnPrism(level, knight, var6, 24.0D);
            }

            if (var6 != null && tick % 20 == 0) {
               spawnQuickSlash(level, knight, var6, level.random.nextInt(QUICK_SLASH_TYPES.length), false);
               spawnQuickSlash(level, knight, var6, level.random.nextInt(QUICK_SLASH_TYPES.length), true);
            }
         }

         processOwnedEntities(level, knight, var6);
         if (var6 != null) {
            tickKaizoShards(level, knight, var6);
         }

         if (tick == 800) {
            for(DarkCrystalEntity crystal : level.getEntitiesOfClass(DarkCrystalEntity.class, knight.getBoundingBox().inflate(96.0D), (entity) -> ownedBy(entity, knight))) {
               crystal.getPersistentData().putBoolean("pullingBack", true);
               crystal.getPersistentData().putInt("pullTimer", 0);
            }

            level.playSound((Player)null, knight.blockPosition(), sound("entity.knight.reverse_charge"), SoundSource.HOSTILE, 2.5F, 0.7F);
         }

         if (tick >= 840) {
            KaizoSync.novaFinish(knight);
            cancelAllOriginalAttacks(knight);
            RoaringKnightStopAnimationProcedure.execute(knight);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   static void abortUltra(RoaringKnightEntity knight) {
      cancelAllOriginalAttacks(knight);
      RoaringKnightStopAnimationProcedure.execute(knight);
   }

   static boolean hasActiveOriginalAttack(RoaringKnightEntity knight) {
      CompoundTag data = knight.getPersistentData();

      for(String flag : ACTIVE_FLAGS) {
         if (data.getBoolean(flag)) {
            return true;
         }
      }

      return data.getBoolean("isBusy");
   }

   static void cancelAllOriginalAttacks(RoaringKnightEntity knight) {
      CompoundTag data = knight.getPersistentData();

      for(String flag : ACTIVE_FLAGS) {
         data.putBoolean(flag, false);
      }

      for(String timer : TIMER_KEYS) {
         data.putInt(timer, 0);
      }

      data.putBoolean("isBusy", false);
      data.putBoolean("starWaveFieldActive", false);
      data.putBoolean("rappidCutFieldActive", false);
      data.remove("groidKaizoRapidSecondWaves");
      knight.setNoGravity(false);
   }

   public static boolean isKaizoProjectile(Entity entity) {
      return entity != null && entity.getPersistentData().getBoolean("groidKaizoProjectile");
   }

   private static void processOwnedEntities(ServerLevel level, RoaringKnightEntity knight, LivingEntity target) {
      for(Entity entity : level.getEntities(knight, knight.getBoundingBox().inflate(96.0D), (entityx) -> ownedBy(entityx, knight))) {
         CompoundTag tag = entity.getPersistentData();
         boolean first = !tag.getBoolean("groidKaizoProcessed");
         tag.putBoolean("groidKaizoProjectile", true);
         tag.putBoolean("groidKaizoProcessed", true);
         applyKaizoTexture(entity);
         ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
         if (typeId != null) {
            String path = typeId.getPath();
            if (first && KaizoPhase.isPhaseTwo(knight)) {
               accelerateProjectile(entity);
            }

            if (path.contains("roaring_blade")) {
               if (first) {
                  tag.putInt("shootDelay", Math.min(5, Math.max(1, tag.getInt("shootDelay"))));
                  if (target == null) {
                     Vec3 direction = entity.getLookAngle();
                     if (direction.lengthSqr() < 1.0E-6D) {
                        direction = knight.getLookAngle();
                     }

                     if (direction.lengthSqr() < 1.0E-6D) {
                        direction = new Vec3(0.0D, 0.0D, 1.0D);
                     }

                     Vec3 fallback = entity.position().add(direction.normalize().scale(32.0D));
                     tag.putDouble("dashTargetX", fallback.x);
                     tag.putDouble("dashTargetY", fallback.y);
                     tag.putDouble("dashTargetZ", fallback.z);
                     tag.putBoolean("stoppedLocking", true);
                     continue;
                  }

                  tag.putUUID("targetUUID", target.getUUID());
                  tag.putDouble("dashTargetX", target.getX());
                  tag.putDouble("dashTargetY", target.getY() + 1.0D);
                  tag.putDouble("dashTargetZ", target.getZ());
                  tag.putBoolean("stoppedLocking", false);
                  int side = bladeSideForType(typeId);
                  double[] offsets = canonicalBladeOffset(side, 4.0D);
                  if (!tag.contains("lockOffsetX")) {
                     tag.putDouble("lockOffsetX", offsets[0]);
                  }

                  if (!tag.contains("lockOffsetZ")) {
                     tag.putDouble("lockOffsetZ", offsets[1]);
                  }

                  double ox = tag.getDouble("lockOffsetX");
                  double oz = tag.getDouble("lockOffsetZ");
                  entity.setPos(target.getX() + ox, target.getY() + 1.0D, target.getZ() + oz);
               }

               if (first && !tag.getBoolean("groidKaizoExtra")) {
                  spawnBlade(level, knight, target, level.random.nextDouble() * Math.PI * 2.0D, 5);
               }
            } else if ((path.contains("quick_slash") || path.contains("quickslash")) && first && !tag.getBoolean("groidKaizoExtra") && target != null) {
               int originalDirection = quickSlashIndex(typeId);
               Vec3 originalOffset = quickSlashOffset(originalDirection, 2.15D);
               entity.setPos(target.getX() + originalOffset.x, target.getY() + 0.8D, target.getZ() + originalOffset.z);
               int secondDirection = separatedQuickSlashIndex(level, knight, target, originalDirection);
               queueRapidSecondWave(level, knight, secondDirection);
               int knives = 1 + level.random.nextInt(2);

               for(int i = 0; i < knives; ++i) {
                  spawnBlade(level, knight, target, level.random.nextDouble() * Math.PI * 2.0D, 5 + i * 2);
               }
            } else if ((path.contains("quick_slash") || path.contains("quickslash")) && first && !tag.getBoolean("groidKaizoExtra")) {
               tag.putBoolean("groidKaizoProcessed", false);
            } else if (entity instanceof DarkPrismEntity && tag.getBoolean("detonationPending") && tag.getInt("detonationDelay") >= 4 && !tag.getBoolean("groidKaizoPrismBlast")) {
               tag.putBoolean("groidKaizoPrismBlast", true);
               explodePrism(level, knight, entity);
            }
         }
      }

   }

   private static void accelerateProjectile(Entity entity) {
      CompoundTag tag = entity.getPersistentData();
      if (!tag.getBoolean("groidKaizoPhaseTwoSpeed")) {
         tag.putBoolean("groidKaizoPhaseTwoSpeed", true);
         Vec3 motion = entity.getDeltaMovement();
         if (motion.lengthSqr() > 1.0E-8D) {
            entity.setDeltaMovement(motion.scale(1.7D));
         }

         if (tag.contains("vx", 6)) {
            tag.putDouble("vx", tag.getDouble("vx") * 1.7D);
         }

         if (tag.contains("vy", 6)) {
            tag.putDouble("vy", tag.getDouble("vy") * 1.7D);
         }

         if (tag.contains("vz", 6)) {
            tag.putDouble("vz", tag.getDouble("vz") * 1.7D);
         }

         if (tag.contains("shootDelay", 3)) {
            tag.putInt("shootDelay", Math.max(1, Mth.ceil((float)tag.getInt("shootDelay") / 1.7F)));
         }

      }
   }

   private static void spawnCrystalVolley(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, int extraMultipliers) {
      float ratio = knight.getHealth() / knight.getMaxHealth();
      int min = ratio > 0.75F ? 3 : (ratio > 0.25F ? 3 : 4);
      int max = ratio > 0.75F ? 5 : (ratio > 0.25F ? 6 : 7);
      double spread = ratio > 0.25F ? 0.25D : 0.26D;
      double speed = ratio > 0.75F ? 0.35D : 0.39D;

      for(int multiplier = 0; multiplier < extraMultipliers; ++multiplier) {
         int shots = min + level.random.nextInt(max - min + 1);

         for(int i = 0; i < shots; ++i) {
            Vec3 forward = knight.getLookAngle();
            Vec3 muzzle = knight.position().add(forward.x * 1.5D, 1.5D, forward.z * 1.5D);
            Vec3 aim = target.position().add(0.0D, (double)target.getBbHeight() * 0.6D, 0.0D).subtract(muzzle).normalize();
            Vec3 jitter = new Vec3(level.random.nextGaussian() * spread, level.random.nextGaussian() * spread * 0.8D, level.random.nextGaussian() * spread);
            spawnDarkCrystal(level, knight, muzzle, aim.add(jitter).normalize().scale(speed));

            for(int particle = 0; particle < 5; ++particle) {
               Vec3 energy = aim.add(level.random.nextGaussian() * spread, level.random.nextGaussian() * spread * 0.8D, level.random.nextGaussian() * spread).normalize().scale(0.8D + level.random.nextDouble() * 0.3D);
               level.sendParticles((SimpleParticleType)RoaringModParticleTypes.ENERGY.get(), muzzle.x, muzzle.y, muzzle.z, 1, energy.x, energy.y, energy.z, 0.0D);
            }
         }
      }

   }

   private static void spawnUltraCrystalRing(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, int count, double offset, double speed) {
      Vec3 center = knight.position().add(0.0D, 1.4D, 0.0D);
      Vec3 targetPos = target.position().add(0.0D, (double)target.getBbHeight() * 0.55D, 0.0D);

      for(int i = 0; i < count; ++i) {
         double angle = offset + (Math.PI * 2D) * (double)i / (double)count;
         Vec3 origin = center.add(Math.cos(angle) * 2.6D, 0.35D + (double)i * 0.22D, Math.sin(angle) * 2.6D);
         spawnDarkCrystal(level, knight, origin, targetPos.subtract(origin).normalize().scale(speed));
      }

   }

   private static void spawnSwirl(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, int tick, double acceleration) {
      Vec3 center = knight.position().add(0.0D, 1.4D, 0.0D);

      for(int i = 0; i < 4; ++i) {
         double angle = (Math.PI / 2D) * (double)i + (double)tick * acceleration;
         Vec3 origin = center.add(Math.cos(angle) * 5.0D, Math.sin((double)tick * 0.07D + (double)i) * 2.0D, Math.sin(angle) * 5.0D);
         Vec3 tangent = (new Vec3(-Math.sin(angle), 0.05D, Math.cos(angle))).normalize().scale(0.72D + acceleration * 2.0D);
         spawnDarkCrystal(level, knight, origin, tangent);
      }

   }

   private static void spawnDarkCrystal(ServerLevel level, RoaringKnightEntity knight, Vec3 position, Vec3 velocity) {
      Entity raw = ((EntityType)RoaringModEntities.DARK_CRYSTAL.get()).create(level);
      if (raw instanceof DarkCrystalEntity crystal) {
         Vec3 launchVelocity = KaizoPhase.isPhaseTwo(knight) ? velocity.scale(1.7D) : velocity;
         crystal.moveTo(position.x, position.y, position.z, knight.getYRot(), 0.0F);
         crystal.setNoGravity(true);
         crystal.noPhysics = true;
         crystal.setDeltaMovement(launchVelocity);
         CompoundTag tag = crystal.getPersistentData();
         tag.putUUID("ownerUUID", knight.getUUID());
         tag.putInt("life", 0);
         tag.putDouble("vx", launchVelocity.x);
         tag.putDouble("vy", launchVelocity.y);
         tag.putDouble("vz", launchVelocity.z);
         if (KaizoPhase.isPhaseTwo(knight)) {
            tag.putBoolean("groidKaizoPhaseTwoSpeed", true);
         }

         tag.putBoolean("groidKaizoProjectile", true);
         tag.putBoolean("groidKaizoProcessed", true);
         tag.putBoolean("groidKaizoExtra", true);
         applyKaizoTexture(crystal);
         level.addFreshEntity(crystal);
      }
   }

   private static void spawnPrism(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, double spread) {
      Entity prism = ((EntityType)RoaringModEntities.DARK_PRISM.get()).create(level);
      if (prism != null) {
         double px = target.getX() + (level.random.nextDouble() - 0.5D) * spread;
         double py = target.getY() + 8.0D + level.random.nextDouble() * 3.0D;
         double pz = target.getZ() + (level.random.nextDouble() - 0.5D) * spread;
         prism.moveTo(px, py, pz, 0.0F, 0.0F);
         prism.setDeltaMovement(Vec3.ZERO);
         prism.setNoGravity(true);
         CompoundTag tag = prism.getPersistentData();
         tag.putUUID("ownerUUID", knight.getUUID());
         tag.putInt("lifetime", 0);
         tag.putBoolean("groidKaizoProjectile", true);
         tag.putBoolean("groidKaizoProcessed", true);
         tag.putBoolean("groidKaizoExtra", true);
         applyKaizoTexture(prism);
         level.addFreshEntity(prism);
      }
   }

   private static void spawnBlade(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, double angle, int delay) {
      int side = bladeSideForAngle(angle);
      Entity blade = create(level, BLADE_TYPES[side]);
      if (blade instanceof Monster) {
         double radius = 4.0D;
         double diagonal = radius * 0.7071067811865476D;
         double[] oxBySide = new double[]{0.0D, 0.0D, radius, -radius, diagonal, -diagonal, diagonal, -diagonal};
         double[] ozBySide = new double[]{-radius, radius, 0.0D, 0.0D, -diagonal, -diagonal, diagonal, diagonal};
         double ox = oxBySide[side];
         double oz = ozBySide[side];
         blade.moveTo(target.getX() + ox, target.getY() + 1.0D, target.getZ() + oz, 0.0F, 0.0F);
         blade.setNoGravity(true);
         blade.setDeltaMovement(Vec3.ZERO);
         CompoundTag tag = blade.getPersistentData();
         tag.putUUID("ownerUUID", knight.getUUID());
         tag.putDouble("lockOffsetX", ox);
         tag.putDouble("lockOffsetZ", oz);
         tag.putInt("shootDelay", Math.max(5, delay));
         tag.putBoolean("hasLaunched", false);
         tag.putBoolean("stoppedLocking", false);
         tag.putUUID("targetUUID", target.getUUID());
         tag.putBoolean("groidKaizoProjectile", true);
         tag.putBoolean("groidKaizoProcessed", true);
         tag.putBoolean("groidKaizoExtra", true);
         applyKaizoTexture(blade);
         level.addFreshEntity(blade);
      }
   }

   private static int bladeSideForAngle(double angle) {
      double x = Math.cos(angle);
      double z = Math.sin(angle);
      if (Math.abs(x) < 0.3827D) {
         return z < 0.0D ? 0 : 1;
      } else if (Math.abs(z) < 0.3827D) {
         return x > 0.0D ? 2 : 3;
      } else if (x > 0.0D) {
         return z < 0.0D ? 4 : 6;
      } else {
         return z < 0.0D ? 5 : 7;
      }
   }

   private static int bladeSideForType(ResourceLocation typeId) {
      for(int i = 0; i < BLADE_TYPES.length; ++i) {
         if (BLADE_TYPES[i].equals(typeId)) {
            return i;
         }
      }

      return 0;
   }

   private static double[] canonicalBladeOffset(int side, double radius) {
      double diagonal = radius * 0.7071067811865476D;
      double[] ox = new double[]{0.0D, 0.0D, radius, -radius, diagonal, -diagonal, diagonal, -diagonal};
      double[] oz = new double[]{-radius, radius, 0.0D, 0.0D, -diagonal, -diagonal, diagonal, diagonal};
      return new double[]{ox[Math.floorMod(side, ox.length)], oz[Math.floorMod(side, oz.length)]};
   }

   private static int quickSlashIndex(ResourceLocation typeId) {
      for(int i = 0; i < QUICK_SLASH_TYPES.length; ++i) {
         if (QUICK_SLASH_TYPES[i].equals(typeId)) {
            return i;
         }
      }

      return 0;
   }

   private static void spawnQuickSlash(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, int index, boolean extra) {
      Entity slash = create(level, QUICK_SLASH_TYPES[Math.floorMod(index, QUICK_SLASH_TYPES.length)]);
      if (slash != null) {
         double radius = extra ? 3.15D : 2.15D;
         Vec3 offset = quickSlashOffset(index, radius);
         slash.moveTo(target.getX() + offset.x, target.getY() + 0.8D, target.getZ() + offset.z, 0.0F, 0.0F);
         CompoundTag tag = slash.getPersistentData();
         tag.putUUID("ownerUUID", knight.getUUID());
         tag.putInt("slashTimer", 0);
         tag.putBoolean("groidKaizoProjectile", true);
         tag.putBoolean("groidKaizoProcessed", true);
         tag.putBoolean("groidKaizoExtra", extra);
         applyKaizoTexture(slash);
         level.addFreshEntity(slash);
      }
   }

   private static Vec3 quickSlashOffset(int index, double radius) {
      double angle = (Math.PI * 2D) * (double)Math.floorMod(index, QUICK_SLASH_TYPES.length) / (double)QUICK_SLASH_TYPES.length;
      return new Vec3(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
   }

   private static void queueRapidSecondWave(ServerLevel level, RoaringKnightEntity knight, int direction) {
      CompoundTag data = knight.getPersistentData();
      ListTag queued = data.getList("groidKaizoRapidSecondWaves", 10);
      CompoundTag wave = new CompoundTag();
      wave.putLong("due", level.getGameTime() + 11L);
      wave.putInt("direction", direction);
      queued.add(wave);
      data.put("groidKaizoRapidSecondWaves", queued);
   }

   private static void tickRapidSecondWaves(ServerLevel level, RoaringKnightEntity knight, LivingEntity target) {
      CompoundTag data = knight.getPersistentData();
      ListTag queued = data.getList("groidKaizoRapidSecondWaves", 10);
      if (!queued.isEmpty()) {
         long now = level.getGameTime();
         ListTag remaining = new ListTag();

         for(int i = 0; i < queued.size(); ++i) {
            CompoundTag wave = queued.getCompound(i);
            if (wave.getLong("due") <= now && target.isAlive()) {
               spawnQuickSlash(level, knight, target, wave.getInt("direction"), true);
            } else {
               remaining.add(wave.copy());
            }
         }

         data.put("groidKaizoRapidSecondWaves", remaining);
      }
   }

   private static int separatedQuickSlashIndex(ServerLevel level, RoaringKnightEntity knight, LivingEntity target, int originalDirection) {
      boolean[] occupied = new boolean[QUICK_SLASH_TYPES.length];

      for(Entity nearby : level.getEntities(knight, target.getBoundingBox().inflate(32.0D), (entity) -> entity != knight)) {
         ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(nearby.getType());
         if (id != null && (id.getPath().contains("quick_slash") || id.getPath().contains("quickslash"))) {
            occupied[quickSlashIndex(id)] = true;
         }
      }

      int start = Math.floorMod(originalDirection + 4, QUICK_SLASH_TYPES.length);

      for(int offset = 0; offset < QUICK_SLASH_TYPES.length; ++offset) {
         int candidate = Math.floorMod(start + offset, QUICK_SLASH_TYPES.length);
         if (candidate != originalDirection && !occupied[candidate]) {
            return candidate;
         }
      }

      return start;
   }

   private static void explodePrism(ServerLevel level, RoaringKnightEntity knight, Entity prism) {
      for(LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, prism.getBoundingBox().inflate(2.25D), (living) -> living != knight && living.isAlive())) {
         victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
         KaizoPhase.hurtIgnoringIframes(victim, level.damageSources().mobAttack(knight), 12.0F);
      }

      level.sendParticles((SimpleParticleType)RoaringModParticleTypes.EXPLOSION.get(), prism.getX(), prism.getY(), prism.getZ(), 20, 1.0D, 0.6D, 1.0D, 0.08D);
   }

   private static void tickKaizoShards(ServerLevel level, RoaringKnightEntity knight, LivingEntity target) {
      int sequence = knight.getPersistentData().getInt("groidKaizoShardSequence");

      for(StarShardEntity shard : level.getEntitiesOfClass(StarShardEntity.class, knight.getBoundingBox().inflate(96.0D), (entity) -> entity.getOwner() == knight || entity.getPersistentData().getBoolean("groidKaizoProjectile"))) {
         CompoundTag tag = shard.getPersistentData();
         if (!tag.getBoolean("groidKaizoShardInitialized")) {
            Vec3 snapshot = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
            tag.putBoolean("groidKaizoShardInitialized", true);
            tag.putBoolean("groidKaizoProjectile", true);
            tag.putDouble("groidKaizoShardX", snapshot.x);
            tag.putDouble("groidKaizoShardY", snapshot.y);
            tag.putDouble("groidKaizoShardZ", snapshot.z);
            tag.putInt("groidKaizoShardDelay", sequence++ % 6 * 2);
            applyKaizoTexture(shard);
         }

         int delay = tag.getInt("groidKaizoShardDelay");
         if (delay > 0) {
            tag.putInt("groidKaizoShardDelay", delay - 1);
            shard.setDeltaMovement(Vec3.ZERO);
         } else if (!tag.getBoolean("groidKaizoShardRedirected")) {
            Vec3 snapshot = new Vec3(tag.getDouble("groidKaizoShardX"), tag.getDouble("groidKaizoShardY"), tag.getDouble("groidKaizoShardZ"));
            Vec3 direction = snapshot.subtract(shard.position());
            if (direction.lengthSqr() < 1.0E-5D) {
               direction = target.position().subtract(shard.position());
            }

            tag.putBoolean("groidKaizoShardRedirected", true);
            shard.setNoGravity(true);
            shard.setDeltaMovement(direction.normalize().scale(1.2D));
            shard.hasImpulse = true;
         }
      }

      knight.getPersistentData().putInt("groidKaizoShardSequence", sequence);
   }

   private static boolean ownedBy(Entity entity, RoaringKnightEntity knight) {
      CompoundTag tag = entity.getPersistentData();
      if (tag.hasUUID("ownerUUID") && knight.getUUID().equals(tag.getUUID("ownerUUID"))) {
         return true;
      } else {
         if (entity instanceof BeamEntity) {
            CompoundTag saved = new CompoundTag();
            entity.saveWithoutId(saved);
            if (saved.hasUUID("OwnerUUID") && knight.getUUID().equals(saved.getUUID("OwnerUUID"))) {
               return true;
            }
         }

         if (entity instanceof StarShardEntity) {
            StarShardEntity shard = (StarShardEntity)entity;
            if (shard.getOwner() == knight) {
               return true;
            }
         }

         return entity instanceof BulletEntity && tag.getBoolean("groidKaizoProjectile") || entity instanceof StarCrystalEntity && tag.hasUUID("ownerUUID") && knight.getUUID().equals(tag.getUUID("ownerUUID"));
      }
   }

   private static void applyKaizoTexture(Entity entity) {
      ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
      if (id != null) {
         String path = id.getPath().toLowerCase(Locale.ROOT);
         String texture;
         if (!path.contains("dark_crystal") && !path.contains("star_crystal")) {
            if (!path.contains("prism") && !path.equals("bullet")) {
               if (path.contains("blade")) {
                  texture = "kaizo_roaring_knife";
               } else if (path.contains("slash")) {
                  texture = "kaizo_slash";
               } else {
                  if (!path.equals("beam")) {
                     return;
                  }

                  texture = "kaizo_knight_beam";
               }
            } else {
               texture = "kaizo_dark_prism";
            }
         } else {
            texture = "kaizo_dark_crystal";
         }

         try {
            Method setter = entity.getClass().getMethod("setTexture", String.class);
            setter.invoke(entity, texture);
         } catch (ReflectiveOperationException var5) {
         }

      }
   }

   private static Entity create(ServerLevel level, ResourceLocation id) {
      EntityType<?> type = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(id);
      return type == null ? null : type.create(level);
   }

   private static ResourceLocation id(String path) {
      return new ResourceLocation("roaring", path);
   }

   private static SoundEvent sound(String path) {
      return SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring", path));
   }
}
