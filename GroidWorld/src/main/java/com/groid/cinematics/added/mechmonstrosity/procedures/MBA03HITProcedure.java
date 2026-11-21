package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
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

public class MBA03HITProcedure {
   public static void execute(LevelAccessor world, Entity entity, Entity immediatesourceentity) {
      if (entity != null && immediatesourceentity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double rh = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (!immediatesourceentity.level().isClientSide) {
            ServerLevel _level;
            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.LARGE_SMOKE, immediatesourceentity.getX(), immediatesourceentity.getY() + 0.5, immediatesourceentity.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
            }

            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.LAVA, immediatesourceentity.getX(), immediatesourceentity.getY() + 0.5, immediatesourceentity.getZ(), 6, 0.5, 0.5, 0.5, 0.3);
            }

            if (world instanceof Level) {
               Level _level2 = (Level)world;
               if (!_level2.isClientSide()) {
                  _level2.playSound((Player)null, BlockPos.containing(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 2.0F, 1.0F);
               } else {
                  _level2.playLocalSound(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 2.0F, 1.0F, false);
               }
            }

            if (!immediatesourceentity.level().isClientSide()) {
               immediatesourceentity.discard();
            }

            Vec3 _center = new Vec3(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(2.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var15 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  if (!var15.hasNext()) {
                     return;
                  }

                  entityiterator = (Entity)var15.next();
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

               if (!(entityiterator instanceof MechMonstrosityEntity) && entityiterator instanceof LivingEntity) {
                  entityiterator.setDeltaMovement(new Vec3(0.0, entityiterator.getDeltaMovement().y() - (double)Mth.nextInt(RandomSource.create(), 2, 5), 0.0));
                  ItemStack var10000;
                  LivingEntity _entGetArmor;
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

                  entityiterator.hurt(entity.damageSources().explosion(immediatesourceentity, entity), (float)((double)Mth.nextInt(RandomSource.create(), 7, 10) * entity.getPersistentData().getDouble("MBATAGAA")));
               }
            }
         }
      }
   }
}
