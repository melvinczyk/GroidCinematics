package com.groid.cinematics.added.legend.entity.boss;

import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class LegendExecution {
   public static final int TICKS = 46;
   public static final int FREEZE = 6;
   public static final int CINEMA_OFF = 28;
   public static final float OPEN_DAMAGE = 1.5F;
   private final Mob boss;
   public final LegendExecution.Tier tier;
   private boolean used;
   private Player executioner;
   private boolean landed;

   public LegendExecution(Mob boss, LegendExecution.Tier tier) {
      this.boss = boss;
      this.tier = tier;
   }

   public void open() {
      this.used = false;
   }

   public Player finisher(DamageSource source, boolean opening, int openTick) {
      if (opening && !this.used && openTick >= 2 && source.is(DamageTypes.PLAYER_ATTACK)) {
         Entity var5 = source.getEntity();
         if (var5 instanceof Player) {
            Player player = (Player)var5;
            if (source.getDirectEntity() == player) {
               return player;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public float finishingDamage(float amount) {
      return Math.max(amount * 1.5F, Math.min(amount * this.tier.multiplier, this.boss.getMaxHealth() * this.tier.maxShare));
   }

   public void begin(Player player) {
      this.used = true;
      this.executioner = player;
      this.landed = false;
   }

   public void end() {
      this.executioner = null;
   }

   public Vec3 away() {
      Vec3 away = this.executioner != null ? this.boss.position().subtract(this.executioner.position()) : Vec3.ZERO;
      away = new Vec3(away.x, 0.0D, away.z);
      if (away.lengthSqr() < 1.0E-4D) {
         float yaw = this.boss.getYRot() * ((float)Math.PI / 180F);
         return new Vec3(Math.sin((double)yaw), 0.0D, -Math.cos((double)yaw));
      } else {
         return away.normalize();
      }
   }

   public LegendExecution.Step tick(ServerLevel level, int k) {
      if (k < 6) {
         this.boss.setNoGravity(true);
         this.boss.setDeltaMovement(Vec3.ZERO);
         return LegendExecution.Step.FREEZE;
      } else if (k == 6) {
         Vec3 away = this.away();
         this.boss.setNoGravity(false);
         this.boss.setDeltaMovement(away.x * 0.9D, this.boss.onGround() ? 0.35D : -1.3D, away.z * 0.9D);
         this.boss.hasImpulse = true;
         level.playSound((Player)null, this.boss.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.5F, 0.5F);
         return LegendExecution.Step.HURL;
      } else if (this.landed || (k <= 7 || !this.boss.onGround()) && k < 18) {
         return this.landed ? LegendExecution.Step.DOWN : LegendExecution.Step.FALLING;
      } else {
         this.landed = true;
         this.boss.setDeltaMovement(Vec3.ZERO);
         level.playSound((Player)null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.7F);
         level.playSound((Player)null, this.boss.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2F, 0.4F);
         return LegendExecution.Step.LANDED;
      }
   }

   public void retaliate(ServerLevel level, double radius, Predicate<LivingEntity> canHarm) {
      if (this.tier.retaliates) {
         level.playSound((Player)null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 1.2F);

         for(LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, this.boss.getBoundingBox().inflate(radius), canHarm)) {
            Vec3 out = victim.position().subtract(this.boss.position());
            out = new Vec3(out.x, 0.0D, out.z);
            out = out.lengthSqr() < 1.0E-4D ? this.away() : out.normalize();
            victim.setDeltaMovement(out.x * 1.4D, 0.5D, out.z * 1.4D);
            victim.hurtMarked = true;
         }

      }
   }

   public static enum Step {
      FREEZE,
      HURL,
      FALLING,
      LANDED,
      DOWN;

      // $FF: synthetic method
      private static LegendExecution.Step[] $values() {
         return new LegendExecution.Step[]{FREEZE, HURL, FALLING, LANDED, DOWN};
      }
   }

   public static enum Tier {
      ENTITY_303(70, 3.0F, 0.05F, false),
      NULL(60, 3.0F, 0.045F, false),
      NAEUS(55, 2.75F, 0.04F, false),
      BLACKBONE(50, 2.5F, 0.04F, false),
      HEROBRINE(45, 2.5F, 0.035F, true),
      NOTCH(40, 2.25F, 0.03F, true);

      public final int window;
      public final float multiplier;
      public final float maxShare;
      public final boolean retaliates;

      private Tier(int window, float multiplier, float maxShare, boolean retaliates) {
         this.window = window;
         this.multiplier = multiplier;
         this.maxShare = maxShare;
         this.retaliates = retaliates;
      }

      // $FF: synthetic method
      private static LegendExecution.Tier[] $values() {
         return new LegendExecution.Tier[]{ENTITY_303, NULL, NAEUS, BLACKBONE, HEROBRINE, NOTCH};
      }
   }
}
