package com.groid.cinematics.added.specialmobs.util;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public class ExplosionHelper {
   public final Entity source;
   public final Level level;
   public final float radius;
   public final Explosion.BlockInteraction mode;
   public final ExplosionDamageCalculator damageCalculator;
   public final Explosion explosion;

   public static Explosion.BlockInteraction getMode(Entity entity) {
      return ForgeEventFactory.getMobGriefingEvent(entity.level(), entity) ? BlockInteraction.DESTROY : BlockInteraction.KEEP;
   }

   public static Explosion explode(Entity entity, float power, boolean damageBlocks, boolean fiery) {
      return explode(entity, entity.getX(), entity.getY(), entity.getZ(), power, damageBlocks, fiery);
   }

   public static Explosion explode(Entity entity, double x, double y, double z, float power, boolean damageBlocks, boolean fiery) {
      Explosion.BlockInteraction explosionMode = damageBlocks ? getMode(entity) : BlockInteraction.KEEP;
      Level.ExplosionInteraction interaction;
      switch (explosionMode) {
         case KEEP:
            interaction = ExplosionInteraction.NONE;
            break;
         default:
            interaction = ExplosionInteraction.MOB;
      }

      return entity.level().explode(entity, x, y, z, power, fiery, interaction);
   }

   public static void spawnLightning(Level level, double x, double y, double z) {
      LightningBolt lightning = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
      if (lightning != null) {
         lightning.moveTo(x, y, z);
         level.addFreshEntity(lightning);
      }

   }

   public ExplosionHelper(Entity entity, float power, boolean damageBlocks, boolean fiery) {
      this(entity, entity.getX(), entity.getY(), entity.getZ(), power, damageBlocks, fiery);
   }

   public ExplosionHelper(Entity entity, float power, Explosion.BlockInteraction explosionMode, boolean fiery) {
      this(entity, entity.getX(), entity.getY(), entity.getZ(), power, explosionMode, fiery);
   }

   public ExplosionHelper(Entity entity, double x, double y, double z, float power, boolean damageBlocks, boolean fiery) {
      this(entity, x, y, z, power, damageBlocks ? getMode(entity) : BlockInteraction.KEEP, fiery);
   }

   public ExplosionHelper(Entity entity, double x, double y, double z, float power, Explosion.BlockInteraction explosionMode, boolean fiery) {
      this.source = entity;
      this.level = entity.level();
      this.radius = power;
      this.mode = explosionMode;
      this.damageCalculator = new ExplosionDamageCalculator();
      this.explosion = new Explosion(this.level, entity, (DamageSource)null, this.damageCalculator, x, y, z, power, fiery, explosionMode);
   }

   public Vec3 getPos() {
      return this.explosion.getPosition();
   }

   public List<BlockPos> getHitBlocks() {
      return this.explosion.getToBlow();
   }

   public boolean tryExplodeBlock(BlockPos pos, BlockState block, float power) {
      return this.tryExplodeBlock(pos, block, this.level.getFluidState(pos), power);
   }

   public boolean tryExplodeBlock(BlockPos pos, BlockState block, FluidState fluid, float power) {
      float blockDamage = power * (0.7F + this.level.random.nextFloat() * 0.6F);
      Optional<Float> optional = this.getBlockExplosionResistance(pos, block, fluid);
      if (optional.isPresent()) {
         blockDamage -= (optional.get() + 0.3F) * 0.3F;
      }

      return blockDamage > 0.0F && this.shouldBlockExplode(pos, block, blockDamage);
   }

   public Optional<Float> getBlockExplosionResistance(BlockPos pos, BlockState block) {
      return this.damageCalculator.getBlockExplosionResistance(this.explosion, this.level, pos, block, this.level.getFluidState(pos));
   }

   public Optional<Float> getBlockExplosionResistance(BlockPos pos, BlockState block, FluidState fluid) {
      return this.damageCalculator.getBlockExplosionResistance(this.explosion, this.level, pos, block, fluid);
   }

   public boolean shouldBlockExplode(BlockPos pos, BlockState block, float blockDamage) {
      return this.damageCalculator.shouldBlockExplode(this.explosion, this.level, pos, block, blockDamage);
   }

   public boolean initializeExplosion() {
      if (ForgeEventFactory.onExplosionStart(this.level, this.explosion)) {
         return false;
      } else {
         this.explosion.explode();
         return true;
      }
   }

   public void finalizeExplosion() {
      if (this.level instanceof ServerLevel serverLevel) {
         this.explosion.finalizeExplosion(false);
         if (this.mode == BlockInteraction.KEEP) {
            this.explosion.clearToBlow();
         }

         Vec3 pos = this.getPos();

         for(ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(pos.x, pos.y, pos.z) < 4096.0D) {
               player.connection.send(new ClientboundExplodePacket(pos.x, pos.y, pos.z, this.radius, this.explosion.getToBlow(), (Vec3)this.explosion.getHitPlayers().get(player)));
            }
         }
      } else {
         this.explosion.finalizeExplosion(true);
      }

   }
}
