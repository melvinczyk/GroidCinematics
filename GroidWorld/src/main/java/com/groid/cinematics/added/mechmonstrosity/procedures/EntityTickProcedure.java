package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import com.groid.cinematics.added.mechmonstrosity.MechmonstrosityMod;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EntityTickProcedure {
   @SubscribeEvent
   public static void onEntityTick(LivingEvent.LivingTickEvent event) {
      execute(event, event.getEntity().level(), event.getEntity());
   }

   public static void execute(LevelAccessor world, Entity entity) {
      execute((Event)null, world, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (entity instanceof MechMonstrosityEntity) {
            entity.stopRiding();
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               _entity.removeAllEffects();
            }
         }

         if (entity.getPersistentData().getDouble("MBA02HIT") > 0.0) {
            entity.invulnerableTime = 0;
            entity.getPersistentData().putDouble("MBA02HIT", entity.getPersistentData().getDouble("MBA02HIT") - 1.0);
         }

         if (entity.getPersistentData().getDouble("MBA04HIT") > 0.0) {
            entity.getPersistentData().putDouble("MBA04HIT", entity.getPersistentData().getDouble("MBA04HIT") - 1.0);
         }

         if (entity.getPersistentData().getDouble("MBENTITYHIT03") > 0.0) {
            entity.getPersistentData().putDouble("MBENTITYHIT03", entity.getPersistentData().getDouble("MBENTITYHIT03") - 1.0);
         }

         if (entity.getPersistentData().getDouble("MBNEWHIT") > 0.0) {
            dis = -3.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            ServerPlayer _serverPlayer;
            if (world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.7, DZ)).getBlock() == Blocks.AIR && world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).getBlock() == Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.5, DZ)).createLegacyBlock().getBlock() == Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).createLegacyBlock().getBlock() == Blocks.AIR) {
               dis = -2.0;
               DX = entity.getX() + entity.getLookAngle().x * dis;
               DZ = entity.getZ() + entity.getLookAngle().z * dis;
               if (world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.7, DZ)).getBlock() == Blocks.AIR && world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).getBlock() == Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.5, DZ)).createLegacyBlock().getBlock() == Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).createLegacyBlock().getBlock() == Blocks.AIR) {
                  entity.teleportTo(DX, entity.getY(), DZ);
                  if (entity instanceof ServerPlayer) {
                     _serverPlayer = (ServerPlayer)entity;
                     _serverPlayer.connection.teleport(DX, entity.getY(), DZ, entity.getYRot(), entity.getXRot());
                  }
               }
            } else {
               dis = 0.5;
               DX = entity.getX() + entity.getLookAngle().x * dis;
               DZ = entity.getZ() + entity.getLookAngle().z * dis;
               entity.teleportTo(DX, entity.getY() + 0.1, DZ);
               if (entity instanceof ServerPlayer) {
                  _serverPlayer = (ServerPlayer)entity;
                  _serverPlayer.connection.teleport(DX, entity.getY() + 0.1, DZ, entity.getYRot(), entity.getXRot());
               }
            }

            entity.getPersistentData().putDouble("MBNEWHIT", entity.getPersistentData().getDouble("MBNEWHIT") - 1.0);
         }

         if (entity.getPersistentData().getDouble("MBA10HIT") > 0.0) {
            entity.getPersistentData().putDouble("MBA10HIT", entity.getPersistentData().getDouble("MBA10HIT") - 1.0);
            Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(75.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var11 = _entfound.iterator();

            label68:
            while(true) {
               Entity entityiterator;
               do {
                  if (!var11.hasNext()) {
                     break label68;
                  }

                  entityiterator = (Entity)var11.next();
               } while(!(entityiterator instanceof Player) && !(entityiterator instanceof ServerPlayer));

               dis = 1.0;

               for(int index0 = 0; index0 < 8; ++index0) {
                  final Entity fe = entityiterator;
                  MechmonstrosityMod.queueServerWork((int)dis, () -> {
                     LivingEntity _entity;
                     if (fe.getPersistentData().getBoolean("player_shake_set")) {
                        fe.setYRot(fe.getYRot());
                        fe.setXRot((float)((double)fe.getXRot() + Mth.nextDouble(RandomSource.create(), 4.0, 10.0)));
                        fe.setYBodyRot(fe.getYRot());
                        fe.setYHeadRot(fe.getYRot());
                        fe.yRotO = fe.getYRot();
                        fe.xRotO = fe.getXRot();
                        if (fe instanceof LivingEntity) {
                           _entity = (LivingEntity)fe;
                           _entity.yBodyRotO = _entity.getYRot();
                           _entity.yHeadRotO = _entity.getYRot();
                        }

                        fe.getPersistentData().putBoolean("player_shake_set", false);
                     } else {
                        fe.setYRot(fe.getYRot());
                        fe.setXRot((float)((double)fe.getXRot() - Mth.nextDouble(RandomSource.create(), 4.0, 11.0)));
                        fe.setYBodyRot(fe.getYRot());
                        fe.setYHeadRot(fe.getYRot());
                        fe.yRotO = fe.getYRot();
                        fe.xRotO = fe.getXRot();
                        if (fe instanceof LivingEntity) {
                           _entity = (LivingEntity)fe;
                           _entity.yBodyRotO = _entity.getYRot();
                           _entity.yHeadRotO = _entity.getYRot();
                        }

                        fe.getPersistentData().putBoolean("player_shake_set", true);
                     }

                  });
                  ++dis;
               }
            }
         }

         if (entity.getPersistentData().getDouble("MBTarget") > 0.0) {
            entity.getPersistentData().putDouble("MBTarget", entity.getPersistentData().getDouble("MBTarget") - 1.0);
         }

      }
   }
}
