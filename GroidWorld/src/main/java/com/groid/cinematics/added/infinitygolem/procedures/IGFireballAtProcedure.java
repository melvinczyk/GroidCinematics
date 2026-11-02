package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.entity.TestOneEntity;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorXProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorZProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class IGFireballAtProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionProgress, double actionTicks) {
        if (entity == null) {
            return;
        }
        double xVector = 0.0;
        double zVector = 0.0;
        double damage = 0.0;
        double knockback = 0.0;
        if (actionTicks == 4.0 && actionProgress == 0.0) {
            Level _level;
            entity.getPersistentData().putDouble("actionProgress", 1.0);
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.iron_door.close")), SoundSource.HOSTILE, 1.0f, 0.5f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.iron_door.close")), SoundSource.HOSTILE, 1.0f, 0.5f, false);
                }
            }
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_charge")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_charge")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
        } else if (actionTicks == 14.0 && actionProgress == 1.0) {
            Level _level;
            entity.getPersistentData().putDouble("actionProgress", 2.0);
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.campfire.crackle")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.campfire.crackle")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
        } else if (actionTicks < 25.0 && actionProgress == 2.0) {
            LivingEntity _livingEntity9;
            if (world instanceof Level) {
                Level _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.soul_sand.step")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.soul_sand.step")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
            knockback = actionTicks - 15.0;
            xVector = CalculateFlatViewVectorXProcedure.execute(entity.getYRot());
            zVector = CalculateFlatViewVectorZProcedure.execute(entity.getYRot());
            damage = entity instanceof LivingEntity && (_livingEntity9 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity9.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0;
            for (int index0 = 0; index0 < 4; ++index0) {
                if (!(world instanceof ServerLevel)) continue;
                ServerLevel projectileLevel = (ServerLevel)world;
                Projectile _entityToSpawn = new Object(){

                    public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                        TestOneEntity entityToSpawn = new TestOneEntity((EntityType<? extends TestOneEntity>)((EntityType)InfinitygolemModEntities.TEST_ONE.get()), level);
                        entityToSpawn.setOwner(shooter);
                        entityToSpawn.setBaseDamage(damage);
                        entityToSpawn.setKnockback(knockback);
                        entityToSpawn.setSilent(true);
                        entityToSpawn.setSecondsOnFire(100);
                        return entityToSpawn;
                    }
                }.getArrow((Level)projectileLevel, entity, (float)damage, 0);
                _entityToSpawn.setPos(x - (double)entity.getBbWidth() * xVector * 0.2333, y + (double)entity.getBbWidth() * 1.2333, z - (double)entity.getBbWidth() * zVector * 0.2333);
                _entityToSpawn.shoot(entity.getLookAngle().x, 1.0, entity.getLookAngle().z, (float)(0.1 + knockback * 0.1), (float)(15.0 + knockback));
                projectileLevel.addFreshEntity((Entity)_entityToSpawn);
            }
        } else if (actionTicks == 47.0 && actionProgress == 2.0) {
            LivingEntity _livingEntity19;
            entity.getPersistentData().putDouble("actionProgress", 0.0);
            entity.getPersistentData().putDouble("actionTicks", 0.0);
            if (entity instanceof LivingEntity && (_livingEntity19 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                _livingEntity19.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
            }
        }
    }
}

