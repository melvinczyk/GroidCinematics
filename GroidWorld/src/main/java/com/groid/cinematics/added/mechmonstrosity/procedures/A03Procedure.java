package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA03Entity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraftforge.registries.ForgeRegistries;

public class A03Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (entity.isAlive()) {
            dis = -0.5;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DY = entity.getY() + entity.getLookAngle().y * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;

            for(int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 2, 5); ++index0) {
               Level _level;
               if (world instanceof Level) {
                  _level = (Level)world;
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a03fire")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a03fire")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

               if (world instanceof Level) {
                  _level = (Level)world;
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a03fire02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a03fire02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

               ServerLevel projectileLevel;
               if (world instanceof ServerLevel) {
                  projectileLevel = (ServerLevel)world;
                  projectileLevel.sendParticles(ParticleTypes.LARGE_SMOKE, DX - 2.8 * Math.cos(Math.toRadians((double)entity.getYRot())), DY + (double)entity.getBbHeight() * 1.1, DZ - 2.8 * Math.sin(Math.toRadians((double)entity.getYRot())), 2, 0.5, 0.8, 0.5, 0.1);
               }

               if (world instanceof ServerLevel) {
                  projectileLevel = (ServerLevel)world;
                  projectileLevel.sendParticles(ParticleTypes.LARGE_SMOKE, DX + 2.7 * Math.cos(Math.toRadians((double)entity.getYRot())), DY + (double)entity.getBbHeight() * 1.1, DZ + 2.7 * Math.sin(Math.toRadians((double)entity.getYRot())), 2, 0.5, 0.8, 0.5, 0.1);
               }

               entity.setYRot(entity.getYRot());
               entity.setXRot((float)Mth.nextInt(RandomSource.create(), -6, 20));
               entity.setYBodyRot(entity.getYRot());
               entity.setYHeadRot(entity.getYRot());
               entity.yRotO = entity.getYRot();
               entity.xRotO = entity.getXRot();
               LivingEntity _entity;
               if (entity instanceof LivingEntity) {
                  _entity = (LivingEntity)entity;
                  _entity.yBodyRotO = _entity.getYRot();
                  _entity.yHeadRotO = _entity.getYRot();
               }

               Projectile _entityToSpawn;
               if (world instanceof ServerLevel) {
                  projectileLevel = (ServerLevel)world;
                  _entityToSpawn = (new Object() {
                     public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                        AbstractArrow entityToSpawn = new MBA03Entity((EntityType)MechmonstrosityModEntities.MBA_03.get(), level);
                        entityToSpawn.setOwner(shooter);
                        entityToSpawn.setBaseDamage((double)damage);
                        entityToSpawn.setKnockback(knockback);
                        entityToSpawn.setSilent(true);
                        return entityToSpawn;
                     }
                  }).getArrow(projectileLevel, entity, 0.0F, 0);
                  _entityToSpawn.setPos(DX + 2.9 * Math.cos(Math.toRadians((double)entity.getYRot())), DY + (double)entity.getBbHeight() * 1.2, DZ + 2.9 * Math.sin(Math.toRadians((double)entity.getYRot())));
                  _entityToSpawn.shoot((double)(entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(10.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX() - entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX()), (double)(entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(10.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY() - entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY()), (double)(entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(10.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ() - entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ()), 0.85F, 20.0F);
                  projectileLevel.addFreshEntity(_entityToSpawn);
               }

               entity.setYRot(entity.getYRot());
               entity.setXRot((float)Mth.nextInt(RandomSource.create(), -6, 20));
               entity.setYBodyRot(entity.getYRot());
               entity.setYHeadRot(entity.getYRot());
               entity.yRotO = entity.getYRot();
               entity.xRotO = entity.getXRot();
               if (entity instanceof LivingEntity) {
                  _entity = (LivingEntity)entity;
                  _entity.yBodyRotO = _entity.getYRot();
                  _entity.yHeadRotO = _entity.getYRot();
               }

               if (world instanceof ServerLevel) {
                  projectileLevel = (ServerLevel)world;
                  _entityToSpawn = (new Object() {
                     public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                        AbstractArrow entityToSpawn = new MBA03Entity((EntityType)MechmonstrosityModEntities.MBA_03.get(), level);
                        entityToSpawn.setOwner(shooter);
                        entityToSpawn.setBaseDamage((double)damage);
                        entityToSpawn.setKnockback(knockback);
                        entityToSpawn.setSilent(true);
                        return entityToSpawn;
                     }
                  }).getArrow(projectileLevel, entity, 0.0F, 0);
                  _entityToSpawn.setPos(DX - 2.9 * Math.cos(Math.toRadians((double)entity.getYRot())), DY + (double)entity.getBbHeight() * 1.2, DZ - 2.9 * Math.sin(Math.toRadians((double)entity.getYRot())));
                  _entityToSpawn.shoot((double)(entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(10.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX() - entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getX()), (double)(entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(10.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY() - entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getY()), (double)(entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(10.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ() - entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(0.0)), Block.VISUAL, Fluid.NONE, entity)).getBlockPos().getZ()), 0.85F, 20.0F);
                  projectileLevel.addFreshEntity(_entityToSpawn);
               }
            }
         }

      }
   }
}
