package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.BariothEntity;
import com.groid.cinematics.added.m3h.entity.WindBallEntity;
import com.groid.cinematics.added.m3h.M3hEntities;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class BariothFireballProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (com.groid.cinematics.added.m3h.BariothMoves.OWNS_FIGHT) return;   // GROID 0.258: Barioth's own kit (BeastKits, tools/barioth_anims.py) is its whole fight
      if (entity != null && sourceentity != null) {
         if (!world.isClientSide()) {
            boolean var10000;
            label42: {
               if (sourceentity instanceof BariothEntity) {
                  BariothEntity _datEntL1 = (BariothEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(BariothEntity.DATA_bariothprojectiletimer)) {
                     var10000 = true;
                     break label42;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label36: {
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntL2 = (BariothEntity)sourceentity;
                     if (_datEntL2.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                        var10000 = true;
                        break label36;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof BariothEntity) {
                     ((BariothEntity)sourceentity).setAnimation("bariothprojectile");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(50), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(25, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.firework_rocket.shoot")), SoundSource.HOSTILE, 3.0F, -0.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.firework_rocket.shoot")), SoundSource.HOSTILE, 3.0F, -0.5F, false);
                        }
                     }

                     sourceentity.lookAt(Anchor.EYES, new Vec3(entity.getX(), entity.getY(), entity.getZ()));
                     Level projectileLevel = sourceentity.level();
                     if (!projectileLevel.isClientSide()) {
                        Projectile _entityToSpawn = ((new Object() {
                           public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                              AbstractArrow entityToSpawn = new WindBallEntity((EntityType)M3hEntities.WIND_BALL.get(), level);
                              entityToSpawn.setOwner(shooter);
                              entityToSpawn.setBaseDamage((double)damage);
                              entityToSpawn.setKnockback(knockback);
                              entityToSpawn.setSilent(true);
                              entityToSpawn.setCritArrow(true);
                              return entityToSpawn;
                           }
                        })).getArrow(projectileLevel, sourceentity, 15.0F, 0);
                        _entityToSpawn.setPos(sourceentity.getX(), sourceentity.getEyeY() - 0.1D, sourceentity.getZ());
                        _entityToSpawn.shoot(sourceentity.getLookAngle().x, sourceentity.getLookAngle().y, sourceentity.getLookAngle().z, 1.0F, 0.5F);
                        projectileLevel.addFreshEntity(_entityToSpawn);
                     }

                  });
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                     _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothprojectiletimer, false);
                  }
               }
            }
         }

      }
   }
}
