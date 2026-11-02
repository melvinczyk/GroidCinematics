package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.entity.TestOneEntity;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateDistanceFlatProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorXProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorZProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateVectorXProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateVectorZProcedure;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class IGFireFallMegaProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionProgress, double actionTicks) {
        if (entity == null) {
            return;
        }
        LivingEntity target = null;
        double xVector = 0.0;
        double zVector = 0.0;
        double damage = 0.0;
        double knockback = 0.0;
        double viewX = 0.0;
        double viewY = 0.0;
        double viewZ = 0.0;
        double distanceFlat = 0.0;
        if (actionTicks == 4.0 && actionProgress == 0.0) {
            Level _level;
            entity.getPersistentData().putDouble("actionProgress", 1.0);
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.soul_sand_valley.additions")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.soul_sand_valley.additions")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.armor.equip_iron")), SoundSource.HOSTILE, 1.0f, 0.5f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.armor.equip_iron")), SoundSource.HOSTILE, 1.0f, 0.5f, false);
                }
            }
        } else if (actionTicks == 8.0 && actionProgress == 1.0) {
            entity.getPersistentData().putDouble("actionProgress", 2.0);
            if (world instanceof Level) {
                Level _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.repair")), SoundSource.HOSTILE, 1.0f, 0.5f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.repair")), SoundSource.HOSTILE, 1.0f, 0.5f, false);
                }
            }
            if (entity instanceof Mob) {
                Mob _mobEnt = (Mob)entity;
                target = _mobEnt.getTarget();
            } else {
                target = null;
            }
            if (target != null) {
                distanceFlat = CalculateDistanceFlatProcedure.execute(x, target.getX(), z, target.getZ());
                viewX = target.getX() - x;
                viewY = distanceFlat * 0.2 + target.getY() - y;
                viewZ = target.getZ() - z;
                entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), y + (double)entity.getEyeHeight(), target.getZ()));
                knockback = Math.cbrt(target.getY() - (y - (double)entity.getBbHeight()));
            } else {
                distanceFlat = 4.0;
                viewX = entity.getLookAngle().x;
                viewY = entity.getLookAngle().y;
                viewZ = entity.getLookAngle().z;
                knockback = 1.0;
            }
            entity.setDeltaMovement(new Vec3((-1.5 + Math.pow(distanceFlat, 0.6) * 0.6) * CalculateVectorXProcedure.execute(viewX, viewY, viewZ), 0.5 + Math.max(knockback * 0.3, 0.0), (-1.5 + Math.pow(distanceFlat, 0.6) * 0.6) * CalculateVectorZProcedure.execute(viewX, viewY, viewZ)));
        } else if (actionTicks == 20.0 && actionProgress == 2.0) {
            LivingEntity _livingEntity28;
            entity.getPersistentData().putDouble("actionProgress", 3.0);
            entity.push(-1.0 * entity.getLookAngle().x, 1.0, -1.0 * entity.getLookAngle().z);
            xVector = CalculateFlatViewVectorXProcedure.execute(entity.getYRot());
            zVector = CalculateFlatViewVectorZProcedure.execute(entity.getYRot());
            damage = (entity instanceof LivingEntity && (_livingEntity28 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity28.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0) * 1.5;
            if (world instanceof Level) {
                Level _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.end_portal.spawn")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.end_portal.spawn")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
            viewY = target != null ? Math.sqrt(y - target.getY()) : -1.0;
            for (int index0 = 0; index0 < 25; ++index0) {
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
                _entityToSpawn.setPos(x + (double)entity.getBbWidth() * xVector * 0.333, y + (double)entity.getBbWidth() * 1.1667, z + (double)entity.getBbWidth() * zVector * 0.333);
                _entityToSpawn.shoot(entity.getLookAngle().x, viewY, entity.getLookAngle().z, 0.5f, 40.0f);
                projectileLevel.addFreshEntity((Entity)_entityToSpawn);
            }
        } else if (actionTicks == 37.0 && actionProgress == 3.0) {
            LivingEntity _livingEntity41;
            entity.getPersistentData().putDouble("actionProgress", 0.0);
            entity.getPersistentData().putDouble("actionTicks", 0.0);
            if (entity instanceof LivingEntity && (_livingEntity41 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                _livingEntity41.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
            }
        }
    }
}

