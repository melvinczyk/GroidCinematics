package com.groid.cinematics.added.infinitygolem.procedures;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import com.groid.cinematics.added.infinitygolem.entity.MagmaBlastEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class MagmaBlastOnEntityTickUpdateProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        Entity owner = null;
        if (!world.isClientSide()) {
            Entity _ent = entity;
            _ent.setYRot(entity.getYRot() + (float)Mth.nextInt((RandomSource)RandomSource.create(), (int)-10, (int)20));
            _ent.setXRot(0.0f);
            _ent.setYBodyRot(_ent.getYRot());
            _ent.setYHeadRot(_ent.getYRot());
            _ent.yRotO = _ent.getYRot();
            _ent.xRotO = _ent.getXRot();
            if (_ent instanceof LivingEntity) {
                LivingEntity _entity = (LivingEntity)_ent;
                _entity.yBodyRotO = _entity.getYRot();
                _entity.yHeadRotO = _entity.getYRot();
            }
            entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * 0.5, -5.0, entity.getLookAngle().z * 0.5));
            entity.setInvulnerable(true);
            if (entity.tickCount % 3 == 0) {
                int n;
                int n2;
                ServerLevel _level;
                MagmaBlastEntity _datEntI;
                if (entity instanceof MagmaBlastEntity) {
                    int n3;
                    MagmaBlastEntity _datEntSetI = (MagmaBlastEntity)entity;
                    SynchedEntityData synchedEntityData = _datEntSetI.getEntityData();
                    if (entity instanceof MagmaBlastEntity) {
                        _datEntI = (MagmaBlastEntity)entity;
                        n3 = (Integer)_datEntI.getEntityData().get(MagmaBlastEntity.DATA_lifeTime);
                    } else {
                        n3 = 0;
                    }
                    synchedEntityData.set(MagmaBlastEntity.DATA_lifeTime, (n3 + 1));
                }
                if (world instanceof ServerLevel) {
                    _level = (ServerLevel)world;
                    _level.sendParticles((ParticleOptions)ParticleTypes.LAVA, x, y, z, 5, 0.5, 0.5, 0.5, 1.0);
                }
                if (world instanceof Level) {
                    Level _level2 = (Level)world;
                    if (!_level2.isClientSide()) {
                        _level2.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie_villager.cure")), SoundSource.HOSTILE, 1.0f, 2.0f);
                    } else {
                        _level2.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie_villager.cure")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                    }
                }
                owner = new BiFunction<LevelAccessor, String, Entity>(){

                    @Override
                    public Entity apply(LevelAccessor levelAccessor, String uuid) {
                        if (levelAccessor instanceof ServerLevel) {
                            ServerLevel serverLevel = (ServerLevel)levelAccessor;
                            try {
                                return serverLevel.getEntity(UUID.fromString(uuid));
                            }
                            catch (Exception exception) {
                                // empty catch block
                            }
                        }
                        return null;
                    }
                }.apply(world, entity.getPersistentData().getString("owneruuid"));
                Vec3 _center = new Vec3(x, y, z);
                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(1.0), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                for (Entity entityiterator : _entfound) {
                    if (entityiterator == entity) continue;
                    if (owner != null) {
                        if (entityiterator == owner) continue;
                        entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), owner), (float)entity.getPersistentData().getDouble("attackDamage"));
                        continue;
                    }
                    entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), (float)entity.getPersistentData().getDouble("attackDamage"));
                }
                if (entity instanceof MagmaBlastEntity) {
                    MagmaBlastEntity _datEntI2 = (MagmaBlastEntity)entity;
                    n2 = (Integer)_datEntI2.getEntityData().get(MagmaBlastEntity.DATA_lifeTime);
                } else {
                    n2 = 0;
                }
                if (entity instanceof MagmaBlastEntity) {
                    _datEntI = (MagmaBlastEntity)entity;
                    n = (Integer)_datEntI.getEntityData().get(MagmaBlastEntity.DATA_maxLifeTime);
                } else {
                    n = 0;
                }
                if (n2 >= n) {
                    Level _level2;
                    if (owner != null) {
                        if (world instanceof Level && !(_level2 = (Level)world).isClientSide()) {
                            _level2.explode(owner, new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION), owner), null, x, y, z, 2.0f, true, Level.ExplosionInteraction.MOB);
                        }
                    } else if (world instanceof Level && !(_level2 = (Level)world).isClientSide()) {
                        _level2.explode(entity, new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION), entity), null, x, y, z, 2.0f, true, Level.ExplosionInteraction.MOB);
                    }
                    if (!entity.level().isClientSide()) {
                        entity.discard();
                    }
                }
            }
        }
    }
}

