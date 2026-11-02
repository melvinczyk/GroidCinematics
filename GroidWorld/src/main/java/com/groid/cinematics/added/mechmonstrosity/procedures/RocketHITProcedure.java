package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class RocketHITProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double mjdis = 0.0;
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (!entity.level().isClientSide) {
            if (!entity.level().isClientSide()) {
               entity.discard();
            }

            ServerLevel _level;
            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.LAVA, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.1, entity.getZ(), 3, 0.3, 0.3, 0.3, 0.2);
            }

            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.1, entity.getZ(), 3, 0.1, 0.1, 0.1, 0.05);
            }

            if (world instanceof Level) {
               Level _level2 = (Level)world;
               if (!_level2.isClientSide()) {
                  _level2.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
               } else {
                  _level2.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
               }
            }

            Vec3 _center = new Vec3(entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.2, entity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(1.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var12 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  if (!var12.hasNext()) {
                     return;
                  }

                  entityiterator = (Entity)var12.next();
               } while((entityiterator instanceof ServerPlayer || entityiterator instanceof Player) && ((new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                     } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                     } else {
                        return false;
                     }
                  }
               }).checkGamemode(entityiterator) || (new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                     } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                     } else {
                        return false;
                     }
                  }
               }).checkGamemode(entityiterator)));

               if (!(entityiterator instanceof RocketEntity) && !(entityiterator instanceof MechMonstrosityEntity) && entityiterator instanceof LivingEntity) {
                  entityiterator.hurt(entity.damageSources().explosion(entity, entity), (float)Mth.nextInt(RandomSource.create(), 1, 3));
                  entityiterator.setDeltaMovement(new Vec3(entityiterator.getLookAngle().x * Mth.nextDouble(RandomSource.create(), -0.1, 0.1), entityiterator.getDeltaMovement().y(), entityiterator.getLookAngle().z * Mth.nextDouble(RandomSource.create(), -0.1, 0.1)));
                  LivingEntity _entGetArmor;
                  ItemStack var10000;
                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.FEET);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  ItemStack _ist = var10000;
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.LEGS);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  _ist = var10000;
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.CHEST);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  _ist = var10000;
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.HEAD);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  _ist = var10000;
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }
               }
            }
         }
      }
   }
}
