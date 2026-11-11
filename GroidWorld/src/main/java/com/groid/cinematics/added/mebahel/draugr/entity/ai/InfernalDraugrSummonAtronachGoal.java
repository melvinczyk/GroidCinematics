package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.EnumSet;
import java.util.UUID;
import com.groid.cinematics.added.mebahel.draugr.config.ModCombatBalancingConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;

public class InfernalDraugrSummonAtronachGoal extends Goal {
   private final InfernalDraugrEntity draugr;
   private static final int CAST_START = 70;
   private static final int SUMMON_TICK = 18;
   private static final int RESUMMON_DELAY_TICKS = 200;
   private static final double MIN_DIST = 3.0D;
   private static final double MAX_DIST = 4.0D;
   private static final double CONE_DEGREES = 35.0D;
   private boolean summonedThisCycle = false;
   private boolean casting = false;

   public InfernalDraugrSummonAtronachGoal(InfernalDraugrEntity draugr) {
      this.draugr = draugr;
      this.setFlags(EnumSet.noneOf(Goal.Flag.class));
   }

   public boolean canUse() {
      if (this.draugr.level().isClientSide) {
         return false;
      } else {
         LivingEntity target = this.draugr.getTarget();
         if (target != null && target.isAlive() && this.draugr.hasLineOfSight(target) && !this.draugr.isBlocking() && !this.draugr.isUsingPotion()) {
            return !this.hasLivingAtronach();
         } else {
            return false;
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.draugr.level().isClientSide) {
         return false;
      } else {
         LivingEntity target = this.draugr.getTarget();
         if (target != null && target.isAlive() && this.draugr.hasLineOfSight(target) && !this.draugr.isBlocking() && !this.draugr.isUsingPotion()) {
            return !this.hasLivingAtronach();
         } else {
            return false;
         }
      }
   }

   public void start() {
      this.summonedThisCycle = false;
      this.casting = false;
   }

   public void stop() {
      this.casting = false;
      this.summonedThisCycle = false;
      this.draugr.setShooting(false);
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.draugr.getTarget();
      if (target != null && target.isAlive() && this.draugr.hasLineOfSight(target)) {
         if (this.hasLivingAtronach()) {
            this.stop();
         } else {
            int cd = this.draugr.getCooldown();
            if (!this.casting && cd > 0) {
               this.draugr.setCooldown(cd - 1);
            } else {
               if (!this.casting && cd <= 0) {
                  this.casting = true;
                  this.summonedThisCycle = false;
                  this.draugr.setShooting(true);
                  this.draugr.setCooldown(70);
                  cd = 70;
               }

               cd = this.draugr.getCooldown();
               if (this.casting && cd > 0) {
                  this.draugr.getNavigation().stop();
                  this.draugr.lookAt(target, 30.0F, 30.0F);
                  if (cd == 70) {
                     this.draugr.triggerAnim("attacking", "summoning");
                     this.draugr.level().playSound((Player)null, this.draugr.getX(), this.draugr.getY(), this.draugr.getZ(), ModSounds.FLAME_ATRONACH_SUMMON_CHARGE, this.draugr.getSoundSource(), 0.8F, 0.9F + this.draugr.getRandom().nextFloat() * 0.2F);
                  }

                  if (!this.summonedThisCycle && cd == 18) {
                     this.summonedThisCycle = true;
                     boolean ok = this.summonAtronach();
                     this.casting = false;
                     this.draugr.setShooting(false);
                     if (!ok) {
                        this.draugr.setCooldown(20);
                     } else {
                        this.draugr.setCooldown(0);
                     }

                  } else {
                     this.draugr.setCooldown(cd - 1);
                     if (cd - 1 <= 0) {
                        this.casting = false;
                        this.draugr.setShooting(false);
                     }

                  }
               } else {
                  this.stop();
               }
            }
         }
      } else {
         this.stop();
      }
   }

   private boolean hasLivingAtronach() {
      Level id = this.draugr.level();
      if (id instanceof ServerLevel sw) {
         UUID id = this.draugr.getSummonedAtronachUuid();
         if (id == null) {
            return false;
         } else {
            Entity e = sw.getEntity(id);
            if (e instanceof FlameAtronachEntity) {
               FlameAtronachEntity fa = (FlameAtronachEntity)e;
               if (fa.isAlive() && fa.isOwner(this.draugr)) {
                  return true;
               }
            }

            this.draugr.setSummonedAtronachUuid((UUID)null);
            int current = this.draugr.getCooldown();
            if (current < 200) {
               this.draugr.setCooldown(200);
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private boolean summonAtronach() {
      Level spawnPos = this.draugr.level();
      if (spawnPos instanceof ServerLevel sw) {
         if (this.hasLivingAtronach()) {
            return false;
         } else {
            Vec3 spawnPos = this.pickConeSpawnPos(sw);
            FlameAtronachEntity atronach = (FlameAtronachEntity)ModEntities.FLAME_ATRONACH.create(sw);
            if (atronach == null) {
               return false;
            } else {
               atronach.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, this.draugr.getYRot(), 0.0F);
               atronach.finalizeSpawn(sw, sw.getCurrentDifficultyAt(BlockPos.containing(spawnPos)), MobSpawnType.EVENT, (SpawnGroupData)null, (CompoundTag)null);
               atronach.setSummonData(this.draugr.getUUID(), 20 * ModCombatBalancingConfig.flameAtronachSummonDurationInSecond);
               atronach.setHasSpawned(false);
               boolean spawned = sw.addFreshEntity(atronach);
               if (!spawned) {
                  return false;
               } else {
                  this.draugr.setSummonedAtronachUuid(atronach.getUUID());
                  LivingEntity t = this.draugr.getTarget();
                  if (t != null && t.isAlive() && !t.isRemoved() && !atronach.isOwner(t)) {
                     atronach.setTarget(t);
                  }

                  sw.playSound((Player)null, spawnPos.x, spawnPos.y, spawnPos.z, ModSounds.FLAME_ATRONACH_SUMMON, this.draugr.getSoundSource(), 0.9F, 0.9F + this.draugr.getRandom().nextFloat() * 0.2F);
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private Vec3 pickConeSpawnPos(ServerLevel world) {
      float yawRad = (float)Math.toRadians((double)this.draugr.getYRot());
      Vec3 forward = (new Vec3((double)(-Mth.sin(yawRad)), 0.0D, (double)Mth.cos(yawRad))).normalize();
      double halfCone = Math.toRadians(35.0D);
      double angle = (this.draugr.getRandom().nextDouble() * 2.0D - 1.0D) * halfCone;
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      Vec3 dir = (new Vec3(forward.x * cos - forward.z * sin, 0.0D, forward.x * sin + forward.z * cos)).normalize();
      double dist = 3.0D + this.draugr.getRandom().nextDouble() * 1.0D;
      Vec3 candidate = this.draugr.position().add(dir.scale(dist));
      return this.findSafeSpawnPos(world, candidate, this.draugr.getYRot());
   }

   private Vec3 findSafeSpawnPos(ServerLevel world, Vec3 candidate, float yaw) {
      FlameAtronachEntity probe = (FlameAtronachEntity)ModEntities.FLAME_ATRONACH.create(world);
      if (probe == null) {
         return candidate;
      } else {
         BlockPos base = BlockPos.containing(candidate);
         BlockPos[] offsets = new BlockPos[]{base, base.offset(1, 0, 0), base.offset(-1, 0, 0), base.offset(0, 0, 1), base.offset(0, 0, -1), base.offset(1, 0, 1), base.offset(-1, 0, -1), base.offset(1, 0, -1), base.offset(-1, 0, 1)};
         int DOWN = 6;
         int UP = 6;

         for(BlockPos xz : offsets) {
            for(int dy = 0; dy <= 6; ++dy) {
               BlockPos pos = xz.below(dy);
               if (world.getBlockState(pos.below()).isRedstoneConductor(world, pos.below())) {
                  Vec3 p = (new Vec3((double)pos.getX() + 0.5D, (double)pos.getY(), (double)pos.getZ() + 0.5D)).add(0.0D, 0.05D, 0.0D);
                  probe.moveTo(p.x, p.y, p.z, yaw, 0.0F);
                  if (world.noCollision(probe, probe.getBoundingBox())) {
                     return p;
                  }
               }
            }

            for(int dy = 1; dy <= 6; ++dy) {
               BlockPos pos = xz.above(dy);
               if (world.getBlockState(pos.below()).isRedstoneConductor(world, pos.below())) {
                  Vec3 p = (new Vec3((double)pos.getX() + 0.5D, (double)pos.getY(), (double)pos.getZ() + 0.5D)).add(0.0D, 0.05D, 0.0D);
                  probe.moveTo(p.x, p.y, p.z, yaw, 0.0F);
                  if (world.noCollision(probe, probe.getBoundingBox())) {
                     return p;
                  }
               }
            }
         }

         Vec3 fallback = candidate.add(0.0D, 0.05D, 0.0D);
         probe.moveTo(fallback.x, fallback.y, fallback.z, yaw, 0.0F);
         return world.noCollision(probe, probe.getBoundingBox()) ? fallback : candidate;
      }
   }
}
